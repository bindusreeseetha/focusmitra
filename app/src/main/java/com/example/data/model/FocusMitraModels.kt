package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class MainNavTab(val label: String) {
    HOME("Home"),
    MY_DAY("My Day"),
    STUDY_PLANNER("Study Planner"),
    ANALYTICS("Analytics"),
    PROFILE("Profile & Settings"),
}

enum class ActivityCategory(val label: String) {
    STUDY("Study"),
    DSA("DSA"),
    CODING("Coding"),
    PROJECT("Projects"),
    REVISION("Revision"),
    COLLEGE("College"),
    COMMUTE("Commute"),
    MEAL("Meals"),
    BREAK("Break"),
    SLEEP("Sleep"),
    PERSONAL("Personal"),
    EXERCISE("Exercise"),
    ASSIGNMENT("Assignment"),
    FREE_TIME("Free Time"),
    PLANNING("Planning"),
    OTHER("Other"),
}

enum class PriorityLevel(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low"),
}

enum class ActivityStatus(val label: String) {
    PLANNED("Planned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    SKIPPED("Skipped"),
    RESCHEDULED("Rescheduled"),
}

enum class CommitmentType(val label: String) {
    FIXED("Fixed"),
    FLEXIBLE("Flexible"),
    FREE("Free Time"),
}

enum class DistractionCategory(val label: String) {
    PHONE("Phone"),
    CONVERSATION("Conversation"),
    UNEXPECTED_WORK("Unexpected work"),
    TIREDNESS("Tiredness"),
    OTHER("Other"),
}

enum class LearningStatus(val label: String) {
    NOT_STARTED("Not started"),
    LEARNING("Learning"),
    PRACTICED("Practiced"),
    UNDERSTOOD("Understood"),
}

enum class FocusRating(val label: String) {
    GREAT("Great"),
    GOOD("Good"),
    OKAY("Okay"),
    TOUGH("Tough"),
}

enum class DsaTimeRating(val label: String) {
    YES("Yes"),
    PARTIALLY("Partially"),
    NO("No"),
}

inline fun <reified T : Enum<T>> safeEnum(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val college: String = "",
    val educationLevel: String = "",
    val course: String = "",
    val branch: String = "",
    val academicYear: String = "",
    val semester: String = "",
    val wakeTime: String = "06:30",
    val sleepTime: String = "23:00",
    val collegeStart: String = "09:00",
    val collegeEnd: String = "16:00",
    val commuteMinutes: Int = 30,
    val mealTimes: String = "Breakfast 7:30 AM · Lunch 1:00 PM · Dinner 8:30 PM",
    val personalTime: String = "9:00 PM – 10:00 PM",
    val goals: List<String> = listOf("DSA and coding", "Academics", "Placements"),
    val focusDurationMinutes: Int = 45,
    val breakDurationMinutes: Int = 10,
    val dailyFocusTargetMinutes: Int = 240,
    val dailyReviewTime: String = "21:30",
    val themeMode: String = "LIGHT",
    val remindersEnabled: Boolean = true,
    val focusCheckInsEnabled: Boolean = true,
    val reviewRemindersEnabled: Boolean = true,
    val aiApprovalRequired: Boolean = true,
    val aiUseHistory: Boolean = true,
    val onboardingDone: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PlannerActivity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = todayDateKey(),
    val title: String = "",
    val description: String = "",
    val category: String = ActivityCategory.STUDY.name,
    val startMinute: Int = 540,
    val endMinute: Int = 600,
    val plannedMinutes: Int = 60,
    val actualMinutes: Int = 0,
    val priority: String = PriorityLevel.MEDIUM.name,
    val status: String = ActivityStatus.PLANNED.name,
    val commitmentType: String = CommitmentType.FLEXIBLE.name,
    val aiPlanned: Boolean = false,
    val aiExplanation: String = "",
    val checklist: List<String> = emptyList(),
    val completedChecklist: List<String> = emptyList(),
    val subjectName: String = "",
    val notes: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    val categoryEnum: ActivityCategory get() = safeEnum(category, ActivityCategory.OTHER)
    val priorityEnum: PriorityLevel get() = safeEnum(priority, PriorityLevel.MEDIUM)
    val statusEnum: ActivityStatus get() = safeEnum(status, ActivityStatus.PLANNED)
    val commitmentEnum: CommitmentType get() = safeEnum(commitmentType, CommitmentType.FLEXIBLE)
}

@Keep
@IgnoreExtraProperties
data class ProposedActivityItem(
    val title: String = "",
    val category: String = ActivityCategory.STUDY.name,
    val startMinute: Int = 540,
    val endMinute: Int = 600,
    val priority: String = PriorityLevel.MEDIUM.name,
    val commitmentType: String = CommitmentType.FLEXIBLE.name,
    val reason: String = "",
    val subjectName: String = "",
    val checklist: List<String> = emptyList(),
)

@Keep
@IgnoreExtraProperties
data class ScheduleProposal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = todayDateKey(),
    val title: String = "",
    val explanation: String = "",
    val conflictWarning: String = "",
    val status: String = "PENDING",
    val items: List<Map<String, Any>> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun parsedItems(): List<ProposedActivityItem> = items.map { map ->
        val rawChecklist = map["checklist"]
        val checklist = if (rawChecklist is List<*>) {
            rawChecklist.filterIsInstance<String>()
        } else {
            emptyList()
        }
        ProposedActivityItem(
            title = (map["title"] as? String).orEmpty().ifBlank { "Planned activity" },
            category = (map["category"] as? String).orEmpty().ifBlank { ActivityCategory.STUDY.name },
            startMinute = (map["startMinute"] as? Number)?.toInt()?.coerceIn(0, 1439) ?: 540,
            endMinute = (map["endMinute"] as? Number)?.toInt()?.coerceIn(1, 1440) ?: 600,
            priority = (map["priority"] as? String).orEmpty().ifBlank { PriorityLevel.MEDIUM.name },
            commitmentType = (map["commitmentType"] as? String).orEmpty().ifBlank { CommitmentType.FLEXIBLE.name },
            reason = (map["reason"] as? String).orEmpty(),
            subjectName = (map["subjectName"] as? String).orEmpty(),
            checklist = checklist,
        )
    }.sortedBy { it.startMinute }
}

@Keep
@IgnoreExtraProperties
data class FocusSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = todayDateKey(),
    val activityId: String = "",
    val activityTitle: String = "",
    val category: String = ActivityCategory.STUDY.name,
    val startedAtMs: Long = 0L,
    val endedAtMs: Long = 0L,
    val durationMinutes: Int = 0,
    val status: String = "COMPLETED",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DistractionLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = todayDateKey(),
    val activityId: String = "",
    val activityTitle: String = "",
    val category: String = DistractionCategory.PHONE.name,
    val durationMinutes: Int = 10,
    val reason: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    val categoryEnum: DistractionCategory get() = safeEnum(category, DistractionCategory.OTHER)
}

@Keep
@IgnoreExtraProperties
data class StudySubject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val categoryKey: String = "STUDY",
    val priority: String = PriorityLevel.MEDIUM.name,
    val topicCount: Int = 0,
    val completedCount: Int = 0,
    val latestActivity: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    val progressFraction: Float
        get() = if (topicCount <= 0) 0f else (completedCount.toFloat() / topicCount.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class StudyRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = todayDateKey(),
    val subjectId: String = "",
    val subjectName: String = "",
    val topicName: String = "",
    val resourceName: String = "",
    val resourceUrl: String = "",
    val plannedMinutes: Int = 60,
    val actualMinutes: Int = 0,
    val notes: String = "",
    val problemsSolved: Int = 0,
    val leetcodeUrl: String = "",
    val understandingRating: Int = 3,
    val revisionRequired: Boolean = false,
    val status: String = LearningStatus.LEARNING.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    val statusEnum: LearningStatus get() = safeEnum(status, LearningStatus.LEARNING)
}

@Keep
@IgnoreExtraProperties
data class DailyReviewRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = todayDateKey(),
    val completedReflection: String = "",
    val difficultReflection: String = "",
    val postponedReason: String = "",
    val focusRating: String = FocusRating.GOOD.name,
    val dsaTimeEnough: String = DsaTimeRating.YES.name,
    val improveTomorrow: String = "",
    val aiSummary: String = "",
    val aiTomorrowSuggestions: List<String> = emptyList(),
    val aiGenerated: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

data class PlannerChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
)

data class TimelineConflict(
    val firstTitle: String,
    val secondTitle: String,
    val overlapRange: String,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

// --- Date & Time Formatting Helpers ---

fun todayDateKey(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

fun shiftDateKey(dateKey: String, deltaDays: Int): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = try { sdf.parse(dateKey) ?: Date() } catch (_: Exception) { Date() }
    cal.add(Calendar.DAY_OF_YEAR, deltaDays)
    return sdf.format(cal.time)
}

fun formatReadableDate(dateKey: String): String {
    val parse = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val out = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)
    return try { out.format(parse.parse(dateKey) ?: Date()) } catch (_: Exception) { dateKey }
}

fun formatShortDay(dateKey: String): Pair<String, String> {
    val parse = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayOfWeek = SimpleDateFormat("EEE", Locale.US)
    val dayNum = SimpleDateFormat("d", Locale.US)
    val date = try { parse.parse(dateKey) ?: Date() } catch (_: Exception) { Date() }
    return dayOfWeek.format(date) to dayNum.format(date)
}

fun weekDateKeys(anchorDateKey: String): List<String> {
    val parse = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = try { parse.parse(anchorDateKey) ?: Date() } catch (_: Exception) { Date() }
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val diffToMonday = if (dayOfWeek == Calendar.SUNDAY) -6 else Calendar.MONDAY - dayOfWeek
    cal.add(Calendar.DAY_OF_YEAR, diffToMonday)
    return (0..6).map { offset ->
        val dayCal = cal.clone() as Calendar
        dayCal.add(Calendar.DAY_OF_YEAR, offset)
        parse.format(dayCal.time)
    }
}

fun formatMinuteOfDay(minute: Int): String {
    val clamped = minute.coerceIn(0, 1440)
    if (clamped == 1440) return "11:59 PM"
    val h24 = clamped / 60
    val m = clamped % 60
    val suffix = if (h24 < 12) "AM" else "PM"
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    return String.format(Locale.US, "%d:%02d %s", h12, m, suffix)
}

fun formatDuration(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}

fun greetingForCurrentHour(firstName: String): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val namePart = if (firstName.isNotBlank()) ", $firstName" else ""
    return when (hour) {
        in 4..11 -> "Good morning$namePart!"
        in 12..16 -> "Good afternoon$namePart!"
        in 17..20 -> "Good evening$namePart!"
        else -> "Winding down$namePart!"
    }
}

fun currentMinuteOfDay(): Int {
    val cal = Calendar.getInstance()
    return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
}

fun detectConflicts(items: List<ProposedActivityItem>): List<TimelineConflict> {
    val sorted = items.sortedBy { it.startMinute }
    val conflicts = mutableListOf<TimelineConflict>()
    for (i in 0 until sorted.size - 1) {
        val a = sorted[i]
        val b = sorted[i + 1]
        if (a.endMinute > b.startMinute) {
            conflicts.add(
                TimelineConflict(
                    firstTitle = a.title,
                    secondTitle = b.title,
                    overlapRange = "${formatMinuteOfDay(b.startMinute)} – ${formatMinuteOfDay(minOf(a.endMinute, b.endMinute))}"
                )
            )
        }
    }
    return conflicts
}
