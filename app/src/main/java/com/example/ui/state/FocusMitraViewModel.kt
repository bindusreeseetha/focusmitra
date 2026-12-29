package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.FocusMitraAiService
import com.example.data.ai.GeneratedReviewSummary
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityStatus
import com.example.data.model.DailyReviewRecord
import com.example.data.model.DistractionCategory
import com.example.data.model.DistractionLog
import com.example.data.model.FocusSession
import com.example.data.model.MainNavTab
import com.example.data.model.PlannerActivity
import com.example.data.model.PlannerChatMessage
import com.example.data.model.ProposedActivityItem
import com.example.data.model.ScheduleProposal
import com.example.data.model.StudyRecord
import com.example.data.model.StudySubject
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.shiftDateKey
import com.example.data.model.todayDateKey
import com.example.data.repository.FocusMitraRepository
import com.example.ui.theme.ThemeMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "FocusMitraVM"

enum class TimerPhase { IDLE, RUNNING, PAUSED }

data class FocusTimerState(
    val activityId: String = "",
    val activityTitle: String = "",
    val category: String = ActivityCategory.DSA.name,
    val targetSeconds: Int = 90 * 60,
    val elapsedSeconds: Int = 0,
    val sessionStartedAtMs: Long = 0L,
    val lastResumedAtMs: Long = 0L,
    val accumulatedSeconds: Int = 0,
    val phase: TimerPhase = TimerPhase.IDLE,
)

enum class OverlayScreen { NONE, PROPOSAL, DAILY_REVIEW }

class FocusMitraViewModel(
    private val userId: String,
    private val repository: FocusMitraRepository,
    private val aiService: FocusMitraAiService,
    private val initialDisplayName: String,
    private val initialEmail: String,
) : ViewModel() {

    private fun <T> Flow<T>.toSafeUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = UiState.Loading,
            )

    // --- Real-time Firestore Streams ---
    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile().toSafeUiState("profile")

    val activitiesState: StateFlow<UiState<List<PlannerActivity>>> =
        repository.observeActivities().toSafeUiState("activities")

    val proposalsState: StateFlow<UiState<List<ScheduleProposal>>> =
        repository.observeProposals().toSafeUiState("proposals")

    val focusSessionsState: StateFlow<UiState<List<FocusSession>>> =
        repository.observeFocusSessions().toSafeUiState("focus sessions")

    val distractionsState: StateFlow<UiState<List<DistractionLog>>> =
        repository.observeDistractions().toSafeUiState("distractions")

    val subjectsState: StateFlow<UiState<List<StudySubject>>> =
        repository.observeSubjects().toSafeUiState("subjects")

    val studyRecordsState: StateFlow<UiState<List<StudyRecord>>> =
        repository.observeStudyRecords().toSafeUiState("study records")

    val dailyReviewsState: StateFlow<UiState<List<DailyReviewRecord>>> =
        repository.observeDailyReviews().toSafeUiState("daily reviews")

    // --- Navigation & Shell UI State ---
    private val _activeTab = MutableStateFlow(MainNavTab.MY_DAY)
    val activeTab: StateFlow<MainNavTab> = _activeTab.asStateFlow()

    private val _overlay = MutableStateFlow(OverlayScreen.NONE)
    val overlay: StateFlow<OverlayScreen> = _overlay.asStateFlow()

    private val _selectedDateKey = MutableStateFlow(todayDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _localThemeOverride = MutableStateFlow<ThemeMode?>(null)
    val themeMode: StateFlow<ThemeMode> = combine(profileState, _localThemeOverride) { state, override ->
        override ?: run {
            val raw = (state as? UiState.Success)?.data?.themeMode
            when (raw) {
                "DARK" -> ThemeMode.DARK
                "SYSTEM" -> ThemeMode.SYSTEM
                else -> ThemeMode.LIGHT
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.LIGHT)

    // --- AI Personal Planner State ---
    private val _plannerMessages = MutableStateFlow(
        listOf(
            PlannerChatMessage(
                id = "welcome",
                isUser = false,
                text = "What would you like to accomplish today? Tell me your goal, and I'll help divide your session around college, breaks, and rest."
            )
        )
    )
    val plannerMessages: StateFlow<List<PlannerChatMessage>> = _plannerMessages.asStateFlow()

    private val _selectedLearningModes = MutableStateFlow(setOf("Watch YouTube lessons", "Write notes", "Solve LeetCode problems"))
    val selectedLearningModes: StateFlow<Set<String>> = _selectedLearningModes.asStateFlow()

    private val _selectedExtraTime = MutableStateFlow("30 min")
    val selectedExtraTime: StateFlow<String> = _selectedExtraTime.asStateFlow()

    private val _extraTimeReason = MutableStateFlow("")
    val extraTimeReason: StateFlow<String> = _extraTimeReason.asStateFlow()

    private val _aiChatLoading = MutableStateFlow(false)
    val aiChatLoading: StateFlow<Boolean> = _aiChatLoading.asStateFlow()

    private val _aiChatError = MutableStateFlow<String?>(null)
    val aiChatError: StateFlow<String?> = _aiChatError.asStateFlow()

    private val _proposalGenerating = MutableStateFlow(false)
    val proposalGenerating: StateFlow<Boolean> = _proposalGenerating.asStateFlow()

    private val _proposalError = MutableStateFlow<String?>(null)
    val proposalError: StateFlow<String?> = _proposalError.asStateFlow()

    private val _activeProposal = MutableStateFlow<ScheduleProposal?>(null)
    val activeProposal: StateFlow<ScheduleProposal?> = _activeProposal.asStateFlow()

    private val _editableProposalItems = MutableStateFlow<List<ProposedActivityItem>>(emptyList())
    val editableProposalItems: StateFlow<List<ProposedActivityItem>> = _editableProposalItems.asStateFlow()

    private val _aiInsightText = MutableStateFlow<String?>(null)
    val aiInsightText: StateFlow<String?> = _aiInsightText.asStateFlow()

    private val _aiInsightLoading = MutableStateFlow(false)
    val aiInsightLoading: StateFlow<Boolean> = _aiInsightLoading.asStateFlow()

    private val _aiInsightError = MutableStateFlow<String?>(null)
    val aiInsightError: StateFlow<String?> = _aiInsightError.asStateFlow()

    private val _reviewAiState = MutableStateFlow<UiState<GeneratedReviewSummary>?>(null)
    val reviewAiState: StateFlow<UiState<GeneratedReviewSummary>?> = _reviewAiState.asStateFlow()

    // --- Focus Timer (Timestamp-backed) ---
    private val _timerState = MutableStateFlow(FocusTimerState())
    val timerState: StateFlow<FocusTimerState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    private val _selectedActivityId = MutableStateFlow<String?>(null)
    val selectedActivityId: StateFlow<String?> = _selectedActivityId.asStateFlow()

    private val _showOnboardingOverride = MutableStateFlow(false)
    val showOnboardingOverride: StateFlow<Boolean> = _showOnboardingOverride.asStateFlow()

    val defaultUserName: String get() = initialDisplayName.ifBlank { "Bindu" }
    val defaultEmail: String get() = initialEmail

    // --- Navigation Helpers ---
    fun selectTab(tab: MainNavTab) {
        _activeTab.value = tab
        _overlay.value = OverlayScreen.NONE
    }

    fun openProposalOverlay(proposal: ScheduleProposal? = null) {
        val target = proposal ?: _activeProposal.value ?: (proposalsState.value as? UiState.Success)?.data?.firstOrNull { it.status == "PENDING" }
        if (target != null) {
            _activeProposal.value = target
            _editableProposalItems.value = target.parsedItems()
        }
        _overlay.value = OverlayScreen.PROPOSAL
    }

    fun openDailyReviewOverlay() {
        _reviewAiState.value = null
        _overlay.value = OverlayScreen.DAILY_REVIEW
    }

    fun closeOverlay() {
        _overlay.value = OverlayScreen.NONE
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun selectDate(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun shiftSelectedDate(deltaDays: Int) {
        _selectedDateKey.value = shiftDateKey(_selectedDateKey.value, deltaDays)
    }

    fun selectActivity(activityId: String?) {
        _selectedActivityId.value = activityId
    }

    fun setThemeMode(mode: ThemeMode) {
        _localThemeOverride.value = mode
        viewModelScope.launch {
            repository.updateThemeMode(mode.name).onFailure {
                _snackbarMessage.value = "Couldn't save theme preference."
            }
        }
    }

    fun toggleThemeQuick() {
        val next = if (themeMode.value == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun reopenOnboarding() {
        _showOnboardingOverride.value = true
    }

    fun dismissOnboarding() {
        _showOnboardingOverride.value = false
    }

    // --- Profile & Onboarding ---
    fun saveProfile(profile: UserProfile, completeOnboarding: Boolean = false) {
        viewModelScope.launch {
            val payload = profile.copy(
                userId = userId,
                onboardingDone = if (completeOnboarding) true else profile.onboardingDone,
            )
            repository.saveProfile(payload)
                .onSuccess {
                    if (completeOnboarding) {
                        _showOnboardingOverride.value = false
                    }
                    _snackbarMessage.value = "Profile saved."
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to save profile."
                }
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            val current = (profileState.value as? UiState.Success)?.data
            val fallback = (current ?: UserProfile(
                userId = userId,
                fullName = defaultUserName,
                email = defaultEmail,
            )).copy(onboardingDone = true)
            repository.saveProfile(fallback).onSuccess {
                _showOnboardingOverride.value = false
            }
        }
    }

    // --- Activities CRUD ---
    fun addActivity(activity: PlannerActivity) {
        viewModelScope.launch {
            repository.addActivity(activity.copy(userId = userId))
                .onSuccess { _snackbarMessage.value = "Added \"${activity.title}\"" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not add activity." }
        }
    }

    fun toggleActivityCompleted(activity: PlannerActivity) {
        val nextStatus = if (activity.statusEnum == ActivityStatus.COMPLETED) {
            ActivityStatus.PLANNED.name
        } else {
            ActivityStatus.COMPLETED.name
        }
        viewModelScope.launch {
            repository.updateActivity(activity.id, mapOf("status" to nextStatus))
                .onFailure { _snackbarMessage.value = "Couldn't update activity." }
        }
    }

    fun toggleChecklistItem(activity: PlannerActivity, item: String) {
        val updated = activity.completedChecklist.toMutableSet().apply {
            if (contains(item)) remove(item) else add(item)
        }.toList()
        viewModelScope.launch {
            repository.updateActivity(activity.id, mapOf("completedChecklist" to updated))
                .onFailure { _snackbarMessage.value = "Couldn't update checklist." }
        }
    }

    fun extendActivity(activity: PlannerActivity, extraMinutes: Int) {
        val newEnd = (activity.endMinute + extraMinutes).coerceAtMost(1440)
        val newPlanned = (newEnd - activity.startMinute).coerceAtLeast(1)
        viewModelScope.launch {
            repository.updateActivity(
                activity.id,
                mapOf("endMinute" to newEnd, "plannedMinutes" to newPlanned)
            ).onSuccess {
                _snackbarMessage.value = "Extended by ${extraMinutes} min."
            }.onFailure {
                _snackbarMessage.value = "Couldn't extend activity."
            }
        }
    }

    fun rescheduleActivity(activity: PlannerActivity, newStartMinute: Int) {
        val duration = (activity.endMinute - activity.startMinute).coerceAtLeast(15)
        val safeStart = newStartMinute.coerceIn(0, 1440 - duration)
        val safeEnd = (safeStart + duration).coerceAtMost(1440)
        viewModelScope.launch {
            repository.updateActivity(
                activity.id,
                mapOf(
                    "startMinute" to safeStart,
                    "endMinute" to safeEnd,
                    "status" to ActivityStatus.RESCHEDULED.name,
                )
            ).onSuccess {
                _snackbarMessage.value = "Rescheduled \"${activity.title}\"."
            }.onFailure {
                _snackbarMessage.value = "Couldn't reschedule activity."
            }
        }
    }

    fun updateActivityDetails(activityId: String, title: String, notes: String, priority: String, status: String) {
        viewModelScope.launch {
            repository.updateActivity(
                activityId,
                mapOf(
                    "title" to title.trim().take(120),
                    "notes" to notes.take(1000),
                    "priority" to priority,
                    "status" to status,
                )
            ).onSuccess {
                _snackbarMessage.value = "Activity updated."
            }.onFailure {
                _snackbarMessage.value = "Couldn't save changes."
            }
        }
    }

    fun deleteActivity(activityId: String) {
        viewModelScope.launch {
            repository.deleteActivity(activityId)
                .onSuccess {
                    if (_selectedActivityId.value == activityId) _selectedActivityId.value = null
                    _snackbarMessage.value = "Activity deleted."
                }
                .onFailure { _snackbarMessage.value = "Couldn't delete activity." }
        }
    }

    fun loadSampleDayTemplate() {
        val date = _selectedDateKey.value
        val existing = ((activitiesState.value as? UiState.Success)?.data ?: emptyList()).filter { it.dateKey == date }
        if (existing.isNotEmpty()) {
            _snackbarMessage.value = "This day already has scheduled activities."
            return
        }
        viewModelScope.launch {
            repository.seedSampleDayTemplate(date, existing)
                .onSuccess { _snackbarMessage.value = "Starter 24-hour template loaded." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Couldn't load template." }
        }
    }

    // --- Focus Timer (Timestamp-backed) ---
    fun startFocusTimer(activity: PlannerActivity) {
        val current = _timerState.value
        val now = System.currentTimeMillis()
        if (current.phase == TimerPhase.PAUSED && current.activityId == activity.id) {
            _timerState.value = current.copy(phase = TimerPhase.RUNNING, lastResumedAtMs = now)
        } else {
            _timerState.value = FocusTimerState(
                activityId = activity.id,
                activityTitle = activity.title,
                category = activity.category,
                targetSeconds = (activity.plannedMinutes.coerceAtLeast(15)) * 60,
                elapsedSeconds = 0,
                sessionStartedAtMs = now,
                lastResumedAtMs = now,
                accumulatedSeconds = 0,
                phase = TimerPhase.RUNNING,
            )
            viewModelScope.launch {
                repository.updateActivity(activity.id, mapOf("status" to ActivityStatus.IN_PROGRESS.name))
            }
        }
        startTicker()
    }

    fun pauseFocusTimer() {
        val current = _timerState.value
        if (current.phase != TimerPhase.RUNNING) return
        val delta = ((System.currentTimeMillis() - current.lastResumedAtMs) / 1000L).toInt().coerceAtLeast(0)
        val total = current.accumulatedSeconds + delta
        timerJob?.cancel()
        _timerState.value = current.copy(
            phase = TimerPhase.PAUSED,
            accumulatedSeconds = total,
            elapsedSeconds = total,
        )
    }

    fun resumeFocusTimer() {
        val current = _timerState.value
        if (current.phase != TimerPhase.PAUSED) return
        _timerState.value = current.copy(
            phase = TimerPhase.RUNNING,
            lastResumedAtMs = System.currentTimeMillis(),
        )
        startTicker()
    }

    fun extendTimerTarget(extraMinutes: Int) {
        _timerState.update { it.copy(targetSeconds = it.targetSeconds + extraMinutes * 60) }
    }

    fun finishFocusTimer(markActivityCompleted: Boolean = true) {
        timerJob?.cancel()
        val current = _timerState.value
        if (current.phase == TimerPhase.IDLE) return
        val extra = if (current.phase == TimerPhase.RUNNING) {
            ((System.currentTimeMillis() - current.lastResumedAtMs) / 1000L).toInt().coerceAtLeast(0)
        } else 0
        val totalSeconds = current.accumulatedSeconds + extra
        val minutesRecorded = (totalSeconds / 60).coerceAtLeast(1)
        val now = System.currentTimeMillis()
        _timerState.value = FocusTimerState()

        viewModelScope.launch {
            repository.saveFocusSession(
                FocusSession(
                    userId = userId,
                    dateKey = _selectedDateKey.value,
                    activityId = current.activityId,
                    activityTitle = current.activityTitle,
                    category = current.category,
                    startedAtMs = current.sessionStartedAtMs.takeIf { it > 0L } ?: (now - totalSeconds * 1000L),
                    endedAtMs = now,
                    durationMinutes = minutesRecorded,
                    status = "COMPLETED",
                )
            )
            if (current.activityId.isNotBlank()) {
                val activities = (activitiesState.value as? UiState.Success)?.data ?: emptyList()
                val existing = activities.firstOrNull { it.id == current.activityId }
                val newActual = (existing?.actualMinutes ?: 0) + minutesRecorded
                val updates = mutableMapOf<String, Any>("actualMinutes" to newActual.coerceAtMost(1440))
                if (markActivityCompleted) updates["status"] = ActivityStatus.COMPLETED.name
                repository.updateActivity(current.activityId, updates)
            }
            _snackbarMessage.value = "Saved ${minutesRecorded}m focus session."
        }
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val state = _timerState.value
                if (state.phase != TimerPhase.RUNNING) break
                val delta = ((System.currentTimeMillis() - state.lastResumedAtMs) / 1000L).toInt().coerceAtLeast(0)
                _timerState.value = state.copy(elapsedSeconds = state.accumulatedSeconds + delta)
            }
        }
    }

    // --- Distraction Logging ---
    fun logDistraction(category: DistractionCategory, durationMinutes: Int, reason: String) {
        val activeId = _timerState.value.activityId
        val activeTitle = _timerState.value.activityTitle
        viewModelScope.launch {
            repository.logDistraction(
                DistractionLog(
                    userId = userId,
                    dateKey = _selectedDateKey.value,
                    activityId = activeId,
                    activityTitle = activeTitle,
                    category = category.name,
                    durationMinutes = durationMinutes.coerceIn(1, 600),
                    reason = reason.trim().take(300),
                )
            ).onSuccess {
                _snackbarMessage.value = "Logged ${durationMinutes}m (${category.label})."
            }.onFailure {
                _snackbarMessage.value = "Couldn't log distraction."
            }
        }
    }

    // --- Personal AI Planner ---
    fun toggleLearningModeChip(label: String) {
        _selectedLearningModes.update { current ->
            if (label in current) current - label else current + label
        }
    }

    fun selectExtraTime(option: String) {
        _selectedExtraTime.value = option
    }

    fun updateExtraTimeReason(reason: String) {
        _extraTimeReason.value = reason
    }

    fun sendPlannerChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank() || _aiChatLoading.value) return
        _aiChatError.value = null
        val userMsg = PlannerChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = trimmed)
        val streamId = UUID.randomUUID().toString()
        val historyPairs = _plannerMessages.value.map { it.isUser to it.text }
        _plannerMessages.update { it + userMsg + PlannerChatMessage(id = streamId, isUser = false, text = "", isStreaming = true) }
        _aiChatLoading.value = true

        viewModelScope.launch {
            try {
                val profile = (profileState.value as? UiState.Success)?.data
                val reply = aiService.streamPlannerReply(
                    userMessage = trimmed,
                    historyPairs = historyPairs,
                    profile = profile,
                    onChunk = { partial ->
                        _plannerMessages.update { list ->
                            list.map { if (it.id == streamId) it.copy(text = partial) else it }
                        }
                    }
                )
                _plannerMessages.update { list ->
                    list.map {
                        if (it.id == streamId) {
                            it.copy(text = reply.ifBlank { "I'm ready to plan! Tell me what you'd like to focus on." }, isStreaming = false)
                        } else it
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI planner chat timed out", e)
                _plannerMessages.update { list -> list.filterNot { it.id == streamId } }
                _aiChatError.value = "The AI planner timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI planner chat failed", e)
                _plannerMessages.update { list -> list.filterNot { it.id == streamId } }
                _aiChatError.value = e.localizedMessage ?: "Couldn't reach AI planner."
            } finally {
                _aiChatLoading.value = false
            }
        }
    }

    fun generateScheduleProposal(goalOverride: String? = null) {
        if (_proposalGenerating.value) return
        _proposalGenerating.value = true
        _proposalError.value = null
        val dateKey = _selectedDateKey.value
        val goalPrompt = goalOverride?.takeIf { it.isNotBlank() }
            ?: _plannerMessages.value.filter { it.isUser }.joinToString(" | ") { it.text }
                .ifBlank { "Balanced student day with Java DSA Hashing study, college, breaks, and rest" }

        viewModelScope.launch {
            try {
                val profile = (profileState.value as? UiState.Success)?.data
                val existing = ((activitiesState.value as? UiState.Success)?.data ?: emptyList())
                    .filter { it.dateKey == dateKey }
                val records = (studyRecordsState.value as? UiState.Success)?.data ?: emptyList()

                val generated = aiService.generateScheduleProposal(
                    dateKey = dateKey,
                    goalPrompt = goalPrompt,
                    selectedModes = _selectedLearningModes.value.toList(),
                    extraTimeLabel = _selectedExtraTime.value,
                    extraTimeReason = _extraTimeReason.value,
                    profile = profile,
                    existingActivities = existing,
                    recentRecords = records,
                )

                val savedId = repository.createProposal(
                    dateKey = dateKey,
                    title = generated.title,
                    explanation = generated.explanation,
                    conflictWarning = generated.conflictWarning,
                    items = generated.items,
                ).getOrNull().orEmpty()

                val proposal = ScheduleProposal(
                    id = savedId,
                    userId = userId,
                    dateKey = dateKey,
                    title = generated.title,
                    explanation = generated.explanation,
                    conflictWarning = generated.conflictWarning,
                    status = "PENDING",
                )
                _activeProposal.value = proposal
                _editableProposalItems.value = generated.items
                _overlay.value = OverlayScreen.PROPOSAL
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Schedule proposal timed out", e)
                _proposalError.value = "Schedule generation timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Schedule proposal failed", e)
                _proposalError.value = e.localizedMessage ?: "Couldn't generate schedule proposal."
            } finally {
                _proposalGenerating.value = false
            }
        }
    }

    fun removeProposalItem(index: Int) {
        _editableProposalItems.update { list -> list.filterIndexed { i, _ -> i != index } }
    }

    fun updateProposalItem(index: Int, updated: ProposedActivityItem) {
        _editableProposalItems.update { list ->
            list.mapIndexed { i, item -> if (i == index) updated else item }.sortedBy { it.startMinute }
        }
    }

    fun approveActiveProposal(replaceExisting: Boolean = true) {
        val proposal = _activeProposal.value ?: return
        val items = _editableProposalItems.value
        if (items.isEmpty()) {
            _snackbarMessage.value = "Add at least one activity before approving."
            return
        }
        viewModelScope.launch {
            repository.approveProposal(proposal, items, replaceExisting)
                .onSuccess {
                    _overlay.value = OverlayScreen.NONE
                    _activeProposal.value = null
                    _editableProposalItems.value = emptyList()
                    _activeTab.value = MainNavTab.MY_DAY
                    _snackbarMessage.value = "Your day is approved and saved!"
                }
                .onFailure {
                    _snackbarMessage.value = it.localizedMessage ?: "Couldn't approve schedule."
                }
        }
    }

    fun discardActiveProposal() {
        val proposal = _activeProposal.value
        _overlay.value = OverlayScreen.NONE
        _activeProposal.value = null
        _editableProposalItems.value = emptyList()
        if (proposal != null && proposal.id.isNotBlank()) {
            viewModelScope.launch {
                repository.updateProposalStatus(proposal.id, "DISCARDED")
            }
        }
    }

    fun refreshAiInsight() {
        if (_aiInsightLoading.value) return
        _aiInsightLoading.value = true
        _aiInsightError.value = null
        viewModelScope.launch {
            try {
                val dateKey = _selectedDateKey.value
                val acts = ((activitiesState.value as? UiState.Success)?.data ?: emptyList()).filter { it.dateKey == dateKey }
                val dist = ((distractionsState.value as? UiState.Success)?.data ?: emptyList()).filter { it.dateKey == dateKey }
                val recs = (studyRecordsState.value as? UiState.Success)?.data ?: emptyList()
                _aiInsightText.value = aiService.generateDailyInsight(acts, dist, recs)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI insight timed out", e)
                _aiInsightError.value = "Insight timed out. Tap refresh to try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI insight failed", e)
                _aiInsightError.value = e.localizedMessage ?: "Couldn't load AI insight."
            } finally {
                _aiInsightLoading.value = false
            }
        }
    }

    // --- Study Planner ---
    fun initStarterSubjects() {
        val existing = (subjectsState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            repository.seedStarterSubjectsIfEmpty(existing)
                .onSuccess { _snackbarMessage.value = "Starter subjects created!" }
                .onFailure { _snackbarMessage.value = "Couldn't create starter subjects." }
        }
    }

    fun addStudySubject(subject: StudySubject) {
        viewModelScope.launch {
            repository.addSubject(subject.copy(userId = userId))
                .onSuccess { _snackbarMessage.value = "Added subject \"${subject.name}\"" }
                .onFailure { _snackbarMessage.value = "Couldn't add subject." }
        }
    }

    fun addStudyRecord(record: StudyRecord) {
        viewModelScope.launch {
            repository.addStudyRecord(record.copy(userId = userId))
                .onSuccess { _snackbarMessage.value = "Learning record saved!" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Couldn't save learning record." }
        }
    }

    fun updateStudyRecordStatus(recordId: String, status: String, revisionRequired: Boolean) {
        viewModelScope.launch {
            repository.updateStudyRecordStatus(recordId, status, revisionRequired)
                .onSuccess { _snackbarMessage.value = "Topic updated." }
                .onFailure { _snackbarMessage.value = "Couldn't update topic." }
        }
    }

    fun scheduleRevisionToMyDay(record: StudyRecord, durationMinutes: Int = 45) {
        val dateKey = _selectedDateKey.value
        val existing = ((activitiesState.value as? UiState.Success)?.data ?: emptyList()).filter { it.dateKey == dateKey }
        val suggestedStart = if (existing.any { it.startMinute in 1200..1300 }) 1260 else 1200
        addActivity(
            PlannerActivity(
                userId = userId,
                dateKey = dateKey,
                title = "Revise: ${record.topicName}",
                description = "Scheduled from Study Planner revision centre.",
                category = ActivityCategory.REVISION.name,
                startMinute = suggestedStart,
                endMinute = (suggestedStart + durationMinutes).coerceAtMost(1440),
                plannedMinutes = durationMinutes,
                priority = "HIGH",
                commitmentType = "FLEXIBLE",
                aiPlanned = false,
                subjectName = record.subjectName,
            )
        )
        _activeTab.value = MainNavTab.MY_DAY
    }

    // --- Daily Review ---
    fun generateAndSaveDailyReview(review: DailyReviewRecord, generateWithAi: Boolean) {
        viewModelScope.launch {
            if (!generateWithAi) {
                repository.saveDailyReview(review.copy(userId = userId))
                    .onSuccess {
                        _snackbarMessage.value = "Daily review saved."
                        _overlay.value = OverlayScreen.NONE
                    }
                    .onFailure { _snackbarMessage.value = "Couldn't save review." }
                return@launch
            }
            _reviewAiState.value = UiState.Loading
            try {
                val acts = ((activitiesState.value as? UiState.Success)?.data ?: emptyList())
                    .filter { it.dateKey == review.dateKey }
                val dist = ((distractionsState.value as? UiState.Success)?.data ?: emptyList())
                    .filter { it.dateKey == review.dateKey }
                val summary = aiService.generateDailyReviewSummary(review, acts, dist)
                val enriched = review.copy(
                    userId = userId,
                    aiSummary = summary.summary,
                    aiTomorrowSuggestions = summary.tomorrowSuggestions,
                    aiGenerated = true,
                )
                repository.saveDailyReview(enriched)
                _reviewAiState.value = UiState.Success(summary)
                _snackbarMessage.value = "Evening reflection saved!"
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Daily review AI timed out", e)
                _reviewAiState.value = UiState.Error("Reflection summary timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Daily review AI failed", e)
                _reviewAiState.value = UiState.Error(e.localizedMessage ?: "Couldn't generate AI summary.")
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
