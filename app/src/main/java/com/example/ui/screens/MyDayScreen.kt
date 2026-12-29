package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ActivityStatus
import com.example.data.model.DistractionCategory
import com.example.data.model.DistractionLog
import com.example.data.model.PlannerActivity
import com.example.data.model.PlannerChatMessage
import com.example.data.model.PriorityLevel
import com.example.data.model.ScheduleProposal
import com.example.data.model.currentMinuteOfDay
import com.example.data.model.formatDuration
import com.example.data.model.formatMinuteOfDay
import com.example.data.model.greetingForCurrentHour
import com.example.data.model.todayDateKey
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PastelStatCard
import com.example.ui.components.PillTag
import com.example.ui.components.categoryColors
import com.example.ui.components.categoryIcon
import com.example.ui.state.FocusTimerState
import com.example.ui.theme.FocusMitraTokens

@Composable
fun MyDayScreen(
    userName: String,
    selectedDateKey: String,
    activities: List<PlannerActivity>,
    distractions: List<DistractionLog>,
    pendingProposals: List<ScheduleProposal>,
    plannerMessages: List<PlannerChatMessage>,
    selectedModes: Set<String>,
    selectedExtraTime: String,
    extraTimeReason: String,
    aiChatLoading: Boolean,
    aiChatError: String?,
    proposalGenerating: Boolean,
    proposalError: String?,
    aiInsightText: String?,
    aiInsightLoading: Boolean,
    aiInsightError: String?,
    timerState: FocusTimerState,
    selectedActivityId: String?,
    onSelectDate: (String) -> Unit,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    onSendChat: (String) -> Unit,
    onToggleMode: (String) -> Unit,
    onSelectExtraTime: (String) -> Unit,
    onReasonChange: (String) -> Unit,
    onGenerateSchedule: () -> Unit,
    onOpenProposal: (ScheduleProposal) -> Unit,
    onAddActivity: (PlannerActivity) -> Unit,
    onLoadSampleDay: () -> Unit,
    onSelectActivity: (String?) -> Unit,
    onToggleComplete: (PlannerActivity) -> Unit,
    onStartTimer: (PlannerActivity) -> Unit,
    onPauseTimer: () -> Unit,
    onResumeTimer: () -> Unit,
    onFinishTimer: () -> Unit,
    onExtendActivity: (PlannerActivity, Int) -> Unit,
    onRescheduleActivity: (PlannerActivity, Int) -> Unit,
    onToggleChecklist: (PlannerActivity, String) -> Unit,
    onDeleteActivity: (String) -> Unit,
    onLogDistraction: (DistractionCategory, Int, String) -> Unit,
    onRefreshInsight: () -> Unit,
    onOpenDailyReview: () -> Unit,
) {
    val p = FocusMitraTokens.palette
    val firstName = userName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "Bindu" }
    val dayActivities = remember(activities, selectedDateKey) {
        activities.filter { it.dateKey == selectedDateKey }.sortedBy { it.startMinute }
    }
    val dayDistractions = remember(distractions, selectedDateKey) {
        distractions.filter { it.dateKey == selectedDateKey }
    }
    val completedCount = dayActivities.count { it.statusEnum == ActivityStatus.COMPLETED }
    val totalFocusMins = dayActivities.sumOf { it.actualMinutes }
    val totalPlannedMins = dayActivities.sumOf { it.plannedMinutes }
    val totalDistractionMins = dayDistractions.sumOf { it.durationMinutes }
    val selectedActivity = dayActivities.firstOrNull { it.id == selectedActivityId }
    val nowMin = remember { currentMinuteOfDay() }
    val isTodaySelected = selectedDateKey == todayDateKey()

    var showAddDialog by remember { mutableStateOf(false) }
    var addDialogStartMin by remember { mutableIntStateOf(1140) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 900.dp
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("my_day_scroll"),
            contentPadding = PaddingValues(
                start = if (isWide) 24.dp else 16.dp,
                end = if (isWide) 24.dp else 16.dp,
                top = 8.dp,
                bottom = 36.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Greeting + Motivation Banner
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "${greetingForCurrentHour(firstName)} \uD83C\uDF37",
                        style = MaterialTheme.typography.displaySmall,
                        color = p.textPrimary,
                    )
                    Text(
                        text = "Let's make today meaningful, one step at a time.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = p.textSecondary,
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = p.yellow,
                        border = BorderStroke(1.dp, p.yellowAccent.copy(alpha = 0.25f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.WbSunny, null, tint = p.yellowAccent, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Rest, meals, and personal time are part of a healthy, realistic day.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = p.textPrimary,
                            )
                        }
                    }
                }
            }

            // Week Date Strip
            item {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp)) {
                    WeekDateStrip(
                        selectedDateKey = selectedDateKey,
                        onSelectDate = onSelectDate,
                        onPrevDay = onPrevDay,
                        onNextDay = onNextDay,
                        onToday = onToday,
                    )
                }
            }

            // Pending AI Proposal Banner (if any awaits approval)
            pendingProposals.firstOrNull { it.dateKey == selectedDateKey && it.status == "PENDING" }?.let { pending ->
                item {
                    FocusMitraCard(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                        containerColor = p.lavender,
                        borderColor = p.lavenderAccent.copy(alpha = 0.4f),
                        onClick = { onOpenProposal(pending) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = p.lavenderAccent)
                                Column {
                                    Text("Schedule proposal awaiting approval", style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                                    Text(pending.title, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                                }
                            }
                            PillTag("Review", p.lavenderAccent, MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }

            // 4 Daily Statistics Cards (pink, green, lavender, peach)
            item {
                val statsModifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp)
                if (isWide) {
                    Row(modifier = statsModifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PastelStatCard("Planned", "${dayActivities.size}", "Activities today", p.pink, p.pinkAccent, Icons.Rounded.CalendarMonth, Modifier.weight(1f))
                        PastelStatCard("Completed", "$completedCount", "Checked off", p.green, p.greenAccent, Icons.Rounded.CheckCircle, Modifier.weight(1f))
                        PastelStatCard("Focus time", formatDuration(totalFocusMins), "Recorded sessions", p.lavender, p.lavenderAccent, Icons.Rounded.Timer, Modifier.weight(1f))
                        PastelStatCard("Distraction", formatDuration(totalDistractionMins), "Logged manually", p.peach, p.peachAccent, Icons.Rounded.Coffee, Modifier.weight(1f))
                    }
                } else {
                    Column(modifier = statsModifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PastelStatCard("Planned", "${dayActivities.size}", "Activities", p.pink, p.pinkAccent, Icons.Rounded.CalendarMonth, Modifier.weight(1f))
                            PastelStatCard("Completed", "$completedCount", "Checked off", p.green, p.greenAccent, Icons.Rounded.CheckCircle, Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PastelStatCard("Focus time", formatDuration(totalFocusMins), "Recorded", p.lavender, p.lavenderAccent, Icons.Rounded.Timer, Modifier.weight(1f))
                            PastelStatCard("Distraction", formatDuration(totalDistractionMins), "Logged", p.peach, p.peachAccent, Icons.Rounded.Coffee, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Expanded Activity Details & Circular Timer (shown when an activity is selected)
            if (selectedActivity != null) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp)) {
                        ExpandedActivityTimerCard(
                            activity = selectedActivity,
                            timerState = timerState,
                            onStart = { onStartTimer(selectedActivity) },
                            onPause = onPauseTimer,
                            onResume = onResumeTimer,
                            onFinish = onFinishTimer,
                            onExtend = { onExtendActivity(selectedActivity, 15) },
                            onReschedule = { newMin -> onRescheduleActivity(selectedActivity, newMin) },
                            onToggleChecklist = { step -> onToggleChecklist(selectedActivity, step) },
                            onDelete = { onDeleteActivity(selectedActivity.id) },
                            onClose = { onSelectActivity(null) },
                        )
                    }
                }
            }

            // Main Hero Split on Wide screens: AI Planner + Timeline & Insights
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1.05f),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                AiPlannerCard(
                                    messages = plannerMessages,
                                    selectedModes = selectedModes,
                                    selectedExtraTime = selectedExtraTime,
                                    extraTimeReason = extraTimeReason,
                                    isChatLoading = aiChatLoading,
                                    chatError = aiChatError,
                                    isGeneratingProposal = proposalGenerating,
                                    proposalError = proposalError,
                                    onSendMessage = onSendChat,
                                    onToggleMode = onToggleMode,
                                    onSelectExtraTime = onSelectExtraTime,
                                    onReasonChange = onReasonChange,
                                    onGenerateSchedule = onGenerateSchedule,
                                )
                                DailyProgressGreenCard(
                                    plannedCount = dayActivities.size,
                                    completedCount = completedCount,
                                    focusMinutes = totalFocusMins,
                                    plannedMinutes = totalPlannedMins,
                                )
                                DistractionTrackerCard(totalDistractionMins, onLogDistraction)
                                AiInsightBannerCard(aiInsightText, aiInsightLoading, aiInsightError, onRefreshInsight)
                            }
                            Column(modifier = Modifier.weight(1.15f)) {
                                FullDayTimelineSection(
                                    activities = dayActivities,
                                    selectedActivityId = selectedActivityId,
                                    showCurrentTimeMarker = isTodaySelected,
                                    nowMinute = nowMin,
                                    onAddClick = { startMin ->
                                        addDialogStartMin = startMin
                                        showAddDialog = true
                                    },
                                    onLoadSampleDay = onLoadSampleDay,
                                    onSelectActivity = { onSelectActivity(it.id) },
                                    onToggleComplete = onToggleComplete,
                                )
                            }
                        }
                    } else {
                        AiPlannerCard(
                            messages = plannerMessages,
                            selectedModes = selectedModes,
                            selectedExtraTime = selectedExtraTime,
                            extraTimeReason = extraTimeReason,
                            isChatLoading = aiChatLoading,
                            chatError = aiChatError,
                            isGeneratingProposal = proposalGenerating,
                            proposalError = proposalError,
                            onSendMessage = onSendChat,
                            onToggleMode = onToggleMode,
                            onSelectExtraTime = onSelectExtraTime,
                            onReasonChange = onReasonChange,
                            onGenerateSchedule = onGenerateSchedule,
                        )
                        FullDayTimelineSection(
                            activities = dayActivities,
                            selectedActivityId = selectedActivityId,
                            showCurrentTimeMarker = isTodaySelected,
                            nowMinute = nowMin,
                            onAddClick = { startMin ->
                                addDialogStartMin = startMin
                                showAddDialog = true
                            },
                            onLoadSampleDay = onLoadSampleDay,
                            onSelectActivity = { onSelectActivity(it.id) },
                            onToggleComplete = onToggleComplete,
                        )
                        DistractionTrackerCard(totalDistractionMins, onLogDistraction)
                        DailyProgressGreenCard(
                            plannedCount = dayActivities.size,
                            completedCount = completedCount,
                            focusMinutes = totalFocusMins,
                            plannedMinutes = totalPlannedMins,
                        )
                        AiInsightBannerCard(aiInsightText, aiInsightLoading, aiInsightError, onRefreshInsight)
                    }
                }
            }

            // Evening Daily Review Card
            item {
                EveningReviewEntryCard(
                    onStartReview = onOpenDailyReview,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                )
            }
        }
    }

    if (showAddDialog) {
        AddActivityDialog(
            dateKey = selectedDateKey,
            initialStartMinute = addDialogStartMin,
            onDismiss = { showAddDialog = false },
            onSave = onAddActivity,
        )
    }
}

@Composable
private fun FullDayTimelineSection(
    activities: List<PlannerActivity>,
    selectedActivityId: String?,
    showCurrentTimeMarker: Boolean,
    nowMinute: Int,
    onAddClick: (Int) -> Unit,
    onLoadSampleDay: () -> Unit,
    onSelectActivity: (PlannerActivity) -> Unit,
    onToggleComplete: (PlannerActivity) -> Unit,
) {
    val p = FocusMitraTokens.palette
    FocusMitraCard(cornerRadius = 22.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("24-Hour Timeline", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                Text("12:00 AM – 11:59 PM", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
            }
            OutlinedButton(
                onClick = { onAddClick(1140) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(42.dp).testTag("timeline_add_button"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text("Add", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(Modifier.height(14.dp))

        if (activities.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = p.lavender.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = p.lavenderAccent, modifier = Modifier.size(32.dp))
                    Text("No activities scheduled yet", style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                    Text(
                        "Use Your Personal AI Planner above to generate a proposal, add a block, or load a starter template.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onLoadSampleDay, shape = RoundedCornerShape(12.dp)) {
                            Text("Starter 24h Day")
                        }
                        GradientPrimaryButton("Add Activity", onClick = { onAddClick(540) })
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                activities.forEachIndexed { idx, activity ->
                    val prevEnd = if (idx == 0) 0 else activities[idx - 1].endMinute
                    // Show subtle open-slot prompt when a gap >= 45m exists
                    if (activity.startMinute - prevEnd >= 45) {
                        OpenSlotRow(prevEnd, activity.startMinute) { onAddClick(prevEnd) }
                    }
                    if (showCurrentTimeMarker && nowMinute in activity.startMinute..activity.endMinute) {
                        CurrentTimeLine(nowMinute)
                    }
                    TimelineActivityRow(
                        activity = activity,
                        isSelected = activity.id == selectedActivityId,
                        onClick = { onSelectActivity(activity) },
                        onToggleComplete = { onToggleComplete(activity) },
                    )
                }
                val lastEnd = activities.lastOrNull()?.endMinute ?: 0
                if (1440 - lastEnd >= 45) {
                    OpenSlotRow(lastEnd, 1440) { onAddClick(lastEnd) }
                }
            }
        }
    }
}

@Composable
private fun OpenSlotRow(startMin: Int, endMin: Int, onAdd: () -> Unit) {
    val p = FocusMitraTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatMinuteOfDay(startMin).replace(":00 ", " "),
            style = MaterialTheme.typography.bodySmall,
            color = p.textSecondary.copy(alpha = 0.7f),
            modifier = Modifier.width(64.dp),
        )
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(26.dp)
                .background(p.cardBorder),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = "+ Free slot (${formatDuration(endMin - startMin)}) · tap to add",
            style = MaterialTheme.typography.bodySmall,
            color = p.textSecondary,
        )
    }
}

@Composable
private fun CurrentTimeLine(minute: Int) {
    val p = FocusMitraTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatMinuteOfDay(minute),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = p.pinkAccent,
            modifier = Modifier.width(64.dp),
        )
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(p.pinkAccent))
        Box(modifier = Modifier.weight(1f).height(2.dp).background(p.pinkAccent))
    }
}

@Composable
private fun TimelineActivityRow(
    activity: PlannerActivity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
) {
    val p = FocusMitraTokens.palette
    val (bg, accent) = categoryColors(activity.categoryEnum, activity.statusEnum)
    val isDone = activity.statusEnum == ActivityStatus.COMPLETED

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        // Left Time Column
        Column(
            modifier = Modifier.width(64.dp).padding(top = 12.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = formatMinuteOfDay(activity.startMinute).replace(":00 ", " "),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = p.textPrimary,
            )
            Text(
                text = formatDuration(activity.plannedMinutes),
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
            )
        }

        // 2dp Vertical Timeline Rail + Dot
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(14.dp)
                    .background(accent.copy(alpha = 0.4f))
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(48.dp)
                    .background(accent.copy(alpha = 0.35f))
            )
        }

        Spacer(Modifier.width(12.dp))

        // Activity Card (16dp radius)
        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp)
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp),
            color = bg.copy(alpha = if (p.isDark) 0.72f else 0.92f),
            border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) accent else accent.copy(alpha = 0.25f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = categoryIcon(activity.categoryEnum),
                    contentDescription = activity.categoryEnum.label,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = p.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${formatMinuteOfDay(activity.startMinute)} – ${formatMinuteOfDay(activity.endMinute)}" +
                            if (activity.actualMinutes > 0) " · ${activity.actualMinutes}m logged" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                        maxLines = 1,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        PillTag(activity.commitmentEnum.label, MaterialTheme.colorScheme.surface.copy(alpha = 0.75f), accent)
                        if (activity.priorityEnum == PriorityLevel.HIGH && !isDone) {
                            PillTag("Priority", p.yellow, p.yellowAccent)
                        }
                        if (activity.aiPlanned && !isDone) {
                            PillTag("AI", p.lavender, p.lavenderAccent)
                        }
                    }
                }
                IconButton(onClick = onToggleComplete) {
                    Icon(
                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isDone) "Mark incomplete" else "Mark completed",
                        tint = if (isDone) p.greenAccent else accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun AiInsightBannerCard(
    insightText: String?,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    FocusMitraCard(
        modifier = modifier,
        containerColor = p.lavender,
        borderColor = p.lavenderAccent.copy(alpha = 0.25f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = p.lavenderAccent, modifier = Modifier.size(20.dp))
                Text("AI Insight", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
            }
            IconButton(onClick = onRefresh, enabled = !isLoading) {
                if (isLoading) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = p.lavenderAccent)
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh AI insight", tint = p.lavenderAccent, modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = errorMessage ?: insightText ?: "Tap refresh to generate a personalized observation from your recorded activities and study logs.",
            style = MaterialTheme.typography.bodyMedium,
            color = p.textPrimary,
        )
    }
}

@Composable
private fun EveningReviewEntryCard(
    onStartReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    val moonPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_evening_moon) else null

    FocusMitraCard(
        modifier = modifier,
        containerColor = p.lavender.copy(alpha = if (p.isDark) 0.45f else 0.7f),
        borderColor = p.lavenderAccent.copy(alpha = 0.28f),
        cornerRadius = 24.dp,
    ) {
        AsyncImage(
            model = R.drawable.img_evening_moon,
            contentDescription = "Calm evening crescent moon and pastel clouds",
            placeholder = moonPreview,
            error = moonPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(21f / 7f)
                .clip(RoundedCornerShape(18.dp)),
        )
        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.NightlightRound, null, tint = p.lavenderAccent, modifier = Modifier.size(22.dp))
            Text(
                text = "Let's reflect on today \uD83C\uDF19",
                style = MaterialTheme.typography.headlineSmall,
                color = p.textPrimary,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Take a gentle minute to review what went well, log unfinished tasks without judgment, and get tomorrow's suggestions.",
            style = MaterialTheme.typography.bodyMedium,
            color = p.textSecondary,
        )
        Spacer(Modifier.height(14.dp))
        GradientPrimaryButton(
            text = "Start My Daily Review",
            icon = Icons.Rounded.AutoAwesome,
            onClick = onStartReview,
            modifier = Modifier.fillMaxWidth(),
            testTag = "start_daily_review_button",
        )
    }
}
