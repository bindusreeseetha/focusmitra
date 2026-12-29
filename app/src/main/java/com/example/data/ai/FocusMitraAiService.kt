package com.example.data.ai

import android.util.Log
import com.example.data.model.ActivityCategory
import com.example.data.model.CommitmentType
import com.example.data.model.DailyReviewRecord
import com.example.data.model.DistractionLog
import com.example.data.model.PlannerActivity
import com.example.data.model.PriorityLevel
import com.example.data.model.ProposedActivityItem
import com.example.data.model.StudyRecord
import com.example.data.model.UserProfile
import com.example.data.model.formatMinuteOfDay
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FocusMitraAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded",
)

data class GeneratedProposalResult(
    val title: String,
    val explanation: String,
    val conflictWarning: String,
    val items: List<ProposedActivityItem>,
)

data class GeneratedReviewSummary(
    val summary: String,
    val tomorrowSuggestions: List<String>,
)

class FocusMitraAiService {

    private fun createTextModel(modelName: String, level: ThinkingLevel, systemPrompt: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPrompt) },
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val plannerSystemPrompt = """
        You are FocusMitra's warm, encouraging, realistic Personal AI Planner for a student.
        Help plan a healthy 24-hour day (sleep, meals, commute, college, study, breaks, personal time).
        Never pressure the user to work every minute. Keep replies concise (2-4 sentences), friendly, and actionable.
        When the user shares a learning goal (e.g., Java DSA Hashing), acknowledge it, confirm how to divide the session
        (watching lessons, notes, revision, LeetCode, coding practice), and ask if extra buffer time is helpful.
        Never claim to monitor other phone apps or auto-publish to Google Calendar.
    """.trimIndent()

    private val primaryChatModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, plannerSystemPrompt)
    }

    private val fallbackChatModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, plannerSystemPrompt)
    }

    private val proposalSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short friendly title for the proposed day plan"),
            "explanation" to Schema.string(description = "Why this schedule fits the user's goals, routine, and energy"),
            "conflictWarning" to Schema.string(description = "Empty string if no conflict, else clear warning and alternative"),
            "items" to Schema.array(
                description = "Chronological list covering 12:00 AM (0) to 11:59 PM (1440) without overlaps",
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Concise activity name"),
                        "category" to Schema.enumeration(
                            values = ActivityCategory.entries.map { it.name },
                            description = "Activity category"
                        ),
                        "startMinute" to Schema.integer(description = "Start minute of day 0..1439"),
                        "endMinute" to Schema.integer(description = "End minute of day 1..1440, strictly > startMinute"),
                        "priority" to Schema.enumeration(values = listOf("HIGH", "MEDIUM", "LOW")),
                        "commitmentType" to Schema.enumeration(values = listOf("FIXED", "FLEXIBLE", "FREE")),
                        "reason" to Schema.string(description = "Short explanation for this slot"),
                        "subjectName" to Schema.string(description = "Optional subject name or empty string"),
                        "checklist" to Schema.array(items = Schema.string(), description = "Up to 4 short action steps"),
                    )
                )
            )
        )
    )

    private fun createProposalModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are FocusMitra's scheduling architect. Produce a realistic, non-overlapping 24-hour " +
                        "schedule from minute 0 (12:00 AM) to 1440 (11:59 PM). Respect sleep, meals, commute, " +
                        "college/work, intentional breaks, and free time. Never fill every waking hour with work."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = proposalSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryProposalModel by lazy {
        createProposalModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackProposalModel by lazy {
        createProposalModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val reviewSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Warm, non-judgmental evening summary grounded strictly in provided data"),
            "tomorrowSuggestions" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 concrete, supportive suggestions for tomorrow"
            )
        )
    )

    private fun createReviewModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are FocusMitra's gentle evening reflection coach. Never judge, never invent reasons for " +
                        "incomplete tasks (say unknown if unstated), and celebrate showing up."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = reviewSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryReviewModel by lazy {
        createReviewModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackReviewModel by lazy {
        createReviewModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamPlannerReply(
        userMessage: String,
        historyPairs: List<Pair<Boolean, String>>,
        profile: UserProfile?,
        onChunk: (String) -> Unit,
    ): String {
        val profileContext = buildString {
            if (profile != null) {
                append("User: ${profile.fullName.ifBlank { "Student" }}, ")
                append("Wake: ${profile.wakeTime}, Sleep: ${profile.sleepTime}, ")
                append("College/Work: ${profile.collegeStart}-${profile.collegeEnd}, ")
                append("Commute: ${profile.commuteMinutes}m, ")
                append("Goals: ${profile.goals.joinToString(", ")}.")
            }
        }
        val chatHistory = historyPairs.takeLast(8).map { (isUser, text) ->
            content(if (isUser) "user" else "model") { text(text) }
        }
        val prompt = if (profileContext.isNotBlank()) "$profileContext\nUser says: $userMessage" else userMessage
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateScheduleProposal(
        dateKey: String,
        goalPrompt: String,
        selectedModes: List<String>,
        extraTimeLabel: String,
        extraTimeReason: String,
        profile: UserProfile?,
        existingActivities: List<PlannerActivity>,
        recentRecords: List<StudyRecord>,
    ): GeneratedProposalResult {
        val fixedContext = existingActivities
            .filter { it.commitmentType == CommitmentType.FIXED.name }
            .joinToString("; ") { "${it.title} (${formatMinuteOfDay(it.startMinute)}-${formatMinuteOfDay(it.endMinute)})" }
        val studyContext = recentRecords.take(4)
            .joinToString("; ") { "${it.subjectName}: ${it.topicName} (${it.status})" }

        val prompt = """
            Date: $dateKey
            User planning goal: ${goalPrompt.ifBlank { "Balanced productive student day with focused study and rest" }}
            Requested learning divisions: ${selectedModes.ifEmpty { listOf("Watch lessons", "Write notes", "Practice coding") }.joinToString(", ")}
            Extra time requested: ${extraTimeLabel.ifBlank { "None" }}
            Reason for extra time: ${extraTimeReason.ifBlank { "Not specified" }}
            Routine: Wake ${profile?.wakeTime ?: "06:30"}, Sleep ${profile?.sleepTime ?: "23:00"}, College/Work ${profile?.collegeStart ?: "09:00"}-${profile?.collegeEnd ?: "16:00"}, Commute ${profile?.commuteMinutes ?: 30} min.
            Goals: ${profile?.goals?.joinToString(", ") ?: "DSA, Academics, Personal growth"}.
            Existing fixed commitments: ${fixedContext.ifBlank { "None recorded yet" }}.
            Recent study history: ${studyContext.ifBlank { "None recorded yet" }}.
            Create a complete, non-overlapping 24-hour schedule starting at minute 0 and ending at minute 1440 (10 to 16 clear blocks).
            Include Sleep, Wake/Morning, Meals, Commute, College/Work, Rest/Breaks, the requested study session with checklist steps, Revision, and Personal Time.
        """.trimIndent()

        val jsonText = runWithFallback(primaryProposalModel, fallbackProposalModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val json = JSONObject(jsonText)
        val rawItems = json.getJSONArray("items")
        val items = (0 until rawItems.length()).map { idx ->
            val obj = rawItems.getJSONObject(idx)
            val start = obj.optInt("startMinute", 540).coerceIn(0, 1439)
            val end = obj.optInt("endMinute", start + 30).coerceIn(start + 1, 1440)
            val checklistArr = obj.optJSONArray("checklist")
            val checklist = if (checklistArr != null) {
                (0 until checklistArr.length()).map { checklistArr.getString(it) }
            } else emptyList()
            ProposedActivityItem(
                title = obj.optString("title", "Planned Activity"),
                category = obj.optString("category", ActivityCategory.STUDY.name),
                startMinute = start,
                endMinute = end,
                priority = obj.optString("priority", PriorityLevel.MEDIUM.name),
                commitmentType = obj.optString("commitmentType", CommitmentType.FLEXIBLE.name),
                reason = obj.optString("reason", ""),
                subjectName = obj.optString("subjectName", ""),
                checklist = checklist.take(6),
            )
        }.sortedBy { it.startMinute }

        return GeneratedProposalResult(
            title = json.optString("title", "Your Balanced Day Plan"),
            explanation = json.optString("explanation", "Built around your routine, goals, and rest windows."),
            conflictWarning = json.optString("conflictWarning", ""),
            items = items,
        )
    }

    suspend fun generateDailyInsight(
        activities: List<PlannerActivity>,
        distractions: List<DistractionLog>,
        records: List<StudyRecord>,
    ): String {
        val completedCount = activities.count { it.status == "COMPLETED" }
        val focusMins = activities.sumOf { it.actualMinutes }
        val distractionMins = distractions.sumOf { it.durationMinutes }
        val topDistraction = distractions.groupBy { it.category }.maxByOrNull { it.value.size }?.key ?: "None logged"
        val recentTopics = records.take(3).joinToString(", ") { "${it.topicName} (${it.status})" }

        val prompt = """
            Provide ONE concise, warm, evidence-based productivity insight (maximum 2 sentences) for FocusMitra.
            Data: planned=${activities.size}, completed=$completedCount, focusMinutes=$focusMins,
            distractionMinutes=$distractionMins, topDistraction=$topDistraction,
            recentTopics=${recentTopics.ifBlank { "none yet" }}.
            Never invent statistics or claim fake progress. If data is sparse, offer a gentle planning tip.
        """.trimIndent()

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString().trim()
        }
    }

    suspend fun generateDailyReviewSummary(
        review: DailyReviewRecord,
        activities: List<PlannerActivity>,
        distractions: List<DistractionLog>,
    ): GeneratedReviewSummary {
        val completed = activities.count { it.status == "COMPLETED" }
        val pending = activities.size - completed
        val focusMins = activities.sumOf { it.actualMinutes }
        val distractionMins = distractions.sumOf { it.durationMinutes }

        val prompt = """
            Summarize this student's day warmly and honestly:
            Date: ${review.dateKey}
            Planned: ${activities.size}, Completed: $completed, Remaining: $pending,
            Recorded Focus: ${focusMins}m, Logged Distractions: ${distractionMins}m.
            Completed reflection: ${review.completedReflection.ifBlank { "Not specified" }}
            Difficulties: ${review.difficultReflection.ifBlank { "Not specified" }}
            Postponed reason: ${review.postponedReason.ifBlank { "Unknown (not provided)" }}
            Focus rating: ${review.focusRating}, Enough DSA time: ${review.dsaTimeEnough}
            Wants to improve tomorrow: ${review.improveTomorrow.ifBlank { "Not specified" }}
            Never invent reasons for incomplete tasks. Include 2-3 practical, gentle suggestions for tomorrow.
        """.trimIndent()

        val jsonText = runWithFallback(primaryReviewModel, fallbackReviewModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val json = JSONObject(jsonText)
        val arr = json.optJSONArray("tomorrowSuggestions")
        val suggestions = if (arr != null) {
            (0 until arr.length()).map { arr.getString(it) }
        } else emptyList()
        return GeneratedReviewSummary(
            summary = json.optString("summary", "You showed up and reflected on your day—every step counts."),
            tomorrowSuggestions = suggestions.take(4),
        )
    }
}
