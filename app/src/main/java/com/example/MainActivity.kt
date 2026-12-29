package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.FocusMitraAiService
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.signOutUser
import com.example.data.model.MainNavTab
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.todayDateKey
import com.example.data.repository.FocusMitraRepository
import com.example.ui.components.ResponsiveAppShell
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DailyReviewScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyDayScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ScheduleProposalScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.state.FocusMitraViewModel
import com.example.ui.state.OverlayScreen
import com.example.ui.theme.FocusMitraTheme
import com.example.ui.theme.ThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute before enableEdgeToEdge(), setContent(), ViewModels, or any Firebase call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            FocusMitraAppRoot()
        }
    }
}

@Composable
private fun FocusMitraAppRoot() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        FocusMitraTheme(themeMode = ThemeMode.LIGHT) {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = auth.currentUser
                }
            )
        }
    } else {
        key(user.uid) {
            val context = LocalContext.current
            val appContext = context.applicationContext
            val credentialManager = remember(context) { CredentialManager.create(context) }
            val scope = rememberCoroutineScope()

            val vm: FocusMitraViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        FocusMitraViewModel(
                            userId = user.uid,
                            repository = FocusMitraRepository(appContext),
                            aiService = FocusMitraAiService(),
                            initialDisplayName = user.displayName.orEmpty(),
                            initialEmail = user.email.orEmpty(),
                        )
                    }
                }
            )

            AuthenticatedFocusMitraApp(
                userId = user.uid,
                vm = vm,
                onSignOut = {
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null },
                    )
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedFocusMitraApp(
    userId: String,
    vm: FocusMitraViewModel,
    onSignOut: () -> Unit,
) {
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val overlay by vm.overlay.collectAsStateWithLifecycle()
    val selectedDateKey by vm.selectedDateKey.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val activitiesState by vm.activitiesState.collectAsStateWithLifecycle()
    val proposalsState by vm.proposalsState.collectAsStateWithLifecycle()
    val distractionsState by vm.distractionsState.collectAsStateWithLifecycle()
    val subjectsState by vm.subjectsState.collectAsStateWithLifecycle()
    val studyRecordsState by vm.studyRecordsState.collectAsStateWithLifecycle()
    val dailyReviewsState by vm.dailyReviewsState.collectAsStateWithLifecycle()

    val plannerMessages by vm.plannerMessages.collectAsStateWithLifecycle()
    val selectedLearningModes by vm.selectedLearningModes.collectAsStateWithLifecycle()
    val selectedExtraTime by vm.selectedExtraTime.collectAsStateWithLifecycle()
    val extraTimeReason by vm.extraTimeReason.collectAsStateWithLifecycle()
    val aiChatLoading by vm.aiChatLoading.collectAsStateWithLifecycle()
    val aiChatError by vm.aiChatError.collectAsStateWithLifecycle()
    val proposalGenerating by vm.proposalGenerating.collectAsStateWithLifecycle()
    val proposalError by vm.proposalError.collectAsStateWithLifecycle()
    val activeProposal by vm.activeProposal.collectAsStateWithLifecycle()
    val editableProposalItems by vm.editableProposalItems.collectAsStateWithLifecycle()
    val aiInsightText by vm.aiInsightText.collectAsStateWithLifecycle()
    val aiInsightLoading by vm.aiInsightLoading.collectAsStateWithLifecycle()
    val aiInsightError by vm.aiInsightError.collectAsStateWithLifecycle()
    val reviewAiState by vm.reviewAiState.collectAsStateWithLifecycle()
    val timerState by vm.timerState.collectAsStateWithLifecycle()
    val selectedActivityId by vm.selectedActivityId.collectAsStateWithLifecycle()
    val showOnboardingOverride by vm.showOnboardingOverride.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val allActivities = (activitiesState as? UiState.Success)?.data.orEmpty()
    val allProposals = (proposalsState as? UiState.Success)?.data.orEmpty()
    val allDistractions = (distractionsState as? UiState.Success)?.data.orEmpty()
    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allStudyRecords = (studyRecordsState as? UiState.Success)?.data.orEmpty()
    val allDailyReviews = (dailyReviewsState as? UiState.Success)?.data.orEmpty()

    val dayActivities = remember(allActivities, selectedDateKey) {
        allActivities.filter { it.dateKey == selectedDateKey }.sortedBy { it.startMinute }
    }
    val dayDistractions = remember(allDistractions, selectedDateKey) {
        allDistractions.filter { it.dateKey == selectedDateKey }
    }
    val pendingProposals = remember(allProposals) {
        allProposals.filter { it.status == "PENDING" }
    }
    val displayName = profile?.fullName?.ifBlank { vm.defaultUserName } ?: vm.defaultUserName
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    FocusMitraTheme(themeMode = themeMode) {
        val needsOnboarding = showOnboardingOverride || (profileState is UiState.Success && profile?.onboardingDone != true)

        if (needsOnboarding) {
            val starterProfile = profile ?: UserProfile(
                userId = userId,
                fullName = displayName,
                email = vm.defaultEmail,
            )
            OnboardingScreen(
                initialProfile = starterProfile,
                onComplete = { updated -> vm.saveProfile(updated, completeOnboarding = true) },
                onSkip = { vm.skipOnboarding() },
            )
            return@FocusMitraTheme
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (overlay) {
                    OverlayScreen.PROPOSAL -> {
                        ScheduleProposalScreen(
                            proposal = activeProposal,
                            items = editableProposalItems,
                            isRegenerating = proposalGenerating,
                            errorMessage = proposalError,
                            onBack = vm::closeOverlay,
                            onRegenerate = { vm.generateScheduleProposal() },
                            onRemoveItem = vm::removeProposalItem,
                            onUpdateItem = vm::updateProposalItem,
                            onApprove = { vm.approveActiveProposal(replaceExisting = true) },
                            onDiscard = vm::discardActiveProposal,
                        )
                    }

                    OverlayScreen.DAILY_REVIEW -> {
                        DailyReviewScreen(
                            selectedDateKey = selectedDateKey,
                            dayActivities = dayActivities,
                            dayDistractions = dayDistractions,
                            reviews = allDailyReviews,
                            aiState = reviewAiState,
                            onSave = vm::generateAndSaveDailyReview,
                            onBack = vm::closeOverlay,
                        )
                    }

                    OverlayScreen.NONE -> {
                        ResponsiveAppShell(
                            activeTab = activeTab,
                            selectedDateKey = selectedDateKey,
                            userName = displayName,
                            themeMode = themeMode,
                            onSelectTab = vm::selectTab,
                            onToggleTheme = vm::toggleThemeQuick,
                            onNotificationClick = {
                                if (pendingProposals.isNotEmpty()) {
                                    vm.openProposalOverlay(pendingProposals.first())
                                } else {
                                    vm.openDailyReviewOverlay()
                                }
                            },
                            onAvatarClick = { vm.selectTab(MainNavTab.PROFILE) },
                        ) {
                            when (activeTab) {
                                MainNavTab.HOME -> HomeScreen(
                                    userName = displayName,
                                    selectedDateKey = selectedDateKey,
                                    activities = allActivities,
                                    distractions = allDistractions,
                                    studyRecords = allStudyRecords,
                                    aiInsightText = aiInsightText,
                                    aiInsightLoading = aiInsightLoading,
                                    aiInsightError = aiInsightError,
                                    onToggleComplete = vm::toggleActivityCompleted,
                                    onOpenMyDay = { vm.selectTab(MainNavTab.MY_DAY) },
                                    onOpenStudyPlanner = { vm.selectTab(MainNavTab.STUDY_PLANNER) },
                                    onRefreshInsight = vm::refreshAiInsight,
                                )

                                MainNavTab.MY_DAY -> MyDayScreen(
                                    userName = displayName,
                                    selectedDateKey = selectedDateKey,
                                    activities = allActivities,
                                    distractions = allDistractions,
                                    pendingProposals = pendingProposals,
                                    plannerMessages = plannerMessages,
                                    selectedModes = selectedLearningModes,
                                    selectedExtraTime = selectedExtraTime,
                                    extraTimeReason = extraTimeReason,
                                    aiChatLoading = aiChatLoading,
                                    aiChatError = aiChatError,
                                    proposalGenerating = proposalGenerating,
                                    proposalError = proposalError,
                                    aiInsightText = aiInsightText,
                                    aiInsightLoading = aiInsightLoading,
                                    aiInsightError = aiInsightError,
                                    timerState = timerState,
                                    selectedActivityId = selectedActivityId,
                                    onSelectDate = vm::selectDate,
                                    onPrevDay = { vm.shiftSelectedDate(-1) },
                                    onNextDay = { vm.shiftSelectedDate(1) },
                                    onToday = { vm.selectDate(todayDateKey()) },
                                    onSendChat = vm::sendPlannerChatMessage,
                                    onToggleMode = vm::toggleLearningModeChip,
                                    onSelectExtraTime = vm::selectExtraTime,
                                    onReasonChange = vm::updateExtraTimeReason,
                                    onGenerateSchedule = { vm.generateScheduleProposal() },
                                    onOpenProposal = { proposal -> vm.openProposalOverlay(proposal) },
                                    onAddActivity = vm::addActivity,
                                    onLoadSampleDay = vm::loadSampleDayTemplate,
                                    onSelectActivity = vm::selectActivity,
                                    onToggleComplete = vm::toggleActivityCompleted,
                                    onStartTimer = vm::startFocusTimer,
                                    onPauseTimer = vm::pauseFocusTimer,
                                    onResumeTimer = vm::resumeFocusTimer,
                                    onFinishTimer = { vm.finishFocusTimer(true) },
                                    onExtendActivity = vm::extendActivity,
                                    onRescheduleActivity = vm::rescheduleActivity,
                                    onToggleChecklist = vm::toggleChecklistItem,
                                    onDeleteActivity = vm::deleteActivity,
                                    onLogDistraction = vm::logDistraction,
                                    onRefreshInsight = vm::refreshAiInsight,
                                    onOpenDailyReview = vm::openDailyReviewOverlay,
                                )

                                MainNavTab.STUDY_PLANNER -> StudyPlannerScreen(
                                    subjects = allSubjects,
                                    records = allStudyRecords,
                                    onInitStarterSubjects = vm::initStarterSubjects,
                                    onAddRecord = vm::addStudyRecord,
                                    onUpdateRecordStatus = vm::updateStudyRecordStatus,
                                    onScheduleRevision = { record -> vm.scheduleRevisionToMyDay(record) },
                                )

                                MainNavTab.ANALYTICS -> AnalyticsScreen(
                                    activities = allActivities,
                                    distractions = allDistractions,
                                    studyRecords = allStudyRecords,
                                    aiInsightText = aiInsightText,
                                )

                                MainNavTab.PROFILE -> ProfileSettingsScreen(
                                    profile = profile,
                                    fallbackName = displayName,
                                    fallbackEmail = vm.defaultEmail,
                                    themeMode = themeMode,
                                    activitiesCount = allActivities.size,
                                    reviewsCount = allDailyReviews.size,
                                    onSaveProfile = { updated -> vm.saveProfile(updated, completeOnboarding = false) },
                                    onSelectTheme = vm::setThemeMode,
                                    onReopenOnboarding = vm::reopenOnboarding,
                                    onExportSummary = vm::showMessage,
                                    onSignOut = onSignOut,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
