package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityStatus
import com.example.data.model.CommitmentType
import com.example.data.model.DistractionCategory
import com.example.data.model.PlannerActivity
import com.example.data.model.PlannerChatMessage
import com.example.data.model.PriorityLevel
import com.example.data.model.formatDuration
import com.example.data.model.formatMinuteOfDay
import com.example.data.model.formatShortDay
import com.example.data.model.todayDateKey
import com.example.data.model.weekDateKeys
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PillTag
import com.example.ui.components.categoryColors
import com.example.ui.components.categoryIcon
import com.example.ui.state.FocusTimerState
import com.example.ui.state.TimerPhase
import com.example.ui.theme.FocusMitraTokens
import java.util.Locale

@Composable
fun WeekDateStrip(
    selectedDateKey: String,
    onSelectDate: (String) -> Unit,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
) {
    val p = FocusMitraTokens.palette
    val weekDays = remember(selectedDateKey) { weekDateKeys(selectedDateKey) }
    val today = remember { todayDateKey() }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrevDay, modifier = Modifier.testTag("date_prev_button")) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day", tint = p.textPrimary)
                }
                TextButton(onClick = onToday, modifier = Modifier.testTag("date_today_button")) {
                    Text(
                        text = if (selectedDateKey == today) "Today" else "Jump to Today",
                        color = p.lavenderAccent,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                IconButton(onClick = onNextDay, modifier = Modifier.testTag("date_next_button")) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day", tint = p.textPrimary)
                }
            }
            Text(
                text = selectedDateKey,
                style = MaterialTheme.typography.labelMedium,
                color = p.textSecondary,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            weekDays.forEach { key ->
                val (dayLabel, dayNum) = formatShortDay(key)
                val selected = key == selectedDateKey
                val isToday = key == today
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) p.lavender else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isToday && !selected) 1.5.dp else 1.dp,
                        color = if (selected) p.lavenderAccent else if (isToday) p.pinkAccent else p.cardBorder,
                    ),
                    modifier = Modifier
                        .width(50.dp)
                        .clickable { onSelectDate(key) },
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(dayLabel, style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
                        Text(
                            dayNum,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) p.lavenderAccent else p.textPrimary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiPlannerCard(
    messages: List<PlannerChatMessage>,
    selectedModes: Set<String>,
    selectedExtraTime: String,
    extraTimeReason: String,
    isChatLoading: Boolean,
    chatError: String?,
    isGeneratingProposal: Boolean,
    proposalError: String?,
    onSendMessage: (String) -> Unit,
    onToggleMode: (String) -> Unit,
    onSelectExtraTime: (String) -> Unit,
    onReasonChange: (String) -> Unit,
    onGenerateSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    var draft by remember { mutableStateOf("") }
    val modeChips = listOf(
        "Watch YouTube lessons",
        "Write notes",
        "Revise concepts",
        "Solve LeetCode problems",
        "Practice coding",
    )
    val extraOptions = listOf("15 min", "30 min", "45 min", "1 hour", "Custom")

    val gradient = Brush.linearGradient(
        colors = if (p.isDark) {
            listOf(Color(0xFF392E55), Color(0xFF4C2B42))
        } else {
            listOf(Color(0xFFECE2FA), Color(0xFFF9E0EE))
        }
    )

    Surface(
        modifier = modifier
            .shadow(elevation = if (p.isDark) 0.dp else 4.dp, shape = RoundedCornerShape(24.dp), clip = false),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, p.lavenderAccent.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Planner",
                        tint = p.lavenderAccent,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column {
                    Text(
                        text = "Your Personal AI Planner",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = p.textPrimary,
                    )
                    Text(
                        text = "Tell me what you want to accomplish today.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                }
            }

            // Conversation bubbles
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                messages.takeLast(5).forEach { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (msg.isUser) 16.dp else 4.dp,
                                bottomEnd = if (msg.isUser) 4.dp else 16.dp,
                            ),
                            color = if (msg.isUser) {
                                p.lavenderAccent.copy(alpha = if (p.isDark) 0.55f else 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                            },
                            border = BorderStroke(1.dp, p.cardBorder.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(0.92f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (msg.isStreaming && msg.text.isEmpty()) {
                                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = p.lavenderAccent)
                                    Text("Thinking...", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                                } else {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = p.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!chatError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = p.peach.copy(alpha = 0.9f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(chatError, style = MaterialTheme.typography.bodySmall, color = p.textPrimary, modifier = Modifier.padding(10.dp))
                }
            }

            // Message input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("e.g., I want to learn Java DSA Hashing today") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        focusedBorderColor = p.lavenderAccent,
                        unfocusedBorderColor = p.cardBorder,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_planner_input"),
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = p.lavenderAccent,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isChatLoading && draft.isNotBlank()) {
                            val toSend = draft
                            draft = ""
                            onSendMessage(toSend)
                        }
                        .testTag("ai_planner_send_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isChatLoading) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Send, contentDescription = "Send message", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Selectable session division chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "How would you like to divide your learning session?",
                    style = MaterialTheme.typography.labelLarge,
                    color = p.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    modeChips.forEach { label ->
                        val selected = label in selectedModes
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleMode(label) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                selectedContainerColor = p.pink,
                                selectedLabelColor = p.textPrimary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = p.cardBorder,
                                selectedBorderColor = p.pinkAccent,
                            ),
                        )
                    }
                }
            }

            // Extra time request
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Would you like extra time for any activity?",
                    style = MaterialTheme.typography.labelLarge,
                    color = p.textPrimary,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    extraOptions.forEach { option ->
                        val selected = option == selectedExtraTime
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectExtraTime(option) },
                            label = { Text(option, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                selectedContainerColor = p.yellow,
                                selectedLabelColor = p.textPrimary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = p.cardBorder,
                                selectedBorderColor = p.yellowAccent,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = extraTimeReason,
                    onValueChange = onReasonChange,
                    placeholder = { Text("Why do you need extra time? (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        focusedBorderColor = p.lavenderAccent,
                        unfocusedBorderColor = p.cardBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (!proposalError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = p.peach.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(proposalError, style = MaterialTheme.typography.bodySmall, color = p.textPrimary, modifier = Modifier.padding(10.dp))
                }
            }

            GradientPrimaryButton(
                text = if (isGeneratingProposal) "Designing your schedule..." else "Generate My Schedule ✨",
                icon = Icons.Rounded.AutoAwesome,
                enabled = !isGeneratingProposal,
                onClick = onGenerateSchedule,
                modifier = Modifier.fillMaxWidth(),
                testTag = "generate_schedule_button",
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpandedActivityTimerCard(
    activity: PlannerActivity,
    timerState: FocusTimerState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onFinish: () -> Unit,
    onExtend: () -> Unit,
    onReschedule: (Int) -> Unit,
    onToggleChecklist: (String) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
) {
    val p = FocusMitraTokens.palette
    val (bg, accent) = categoryColors(activity.categoryEnum, activity.statusEnum)
    val isThisTimer = timerState.activityId == activity.id && timerState.phase != TimerPhase.IDLE
    val elapsedSecs = if (isThisTimer) timerState.elapsedSeconds else activity.actualMinutes * 60
    val targetSecs = (if (isThisTimer) timerState.targetSeconds else activity.plannedMinutes * 60).coerceAtLeast(60)
    val progress = (elapsedSecs.toFloat() / targetSecs.toFloat()).coerceIn(0f, 1f)
    val mm = elapsedSecs / 60
    val ss = elapsedSecs % 60
    var showReschedule by remember { mutableStateOf(false) }

    FocusMitraCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = accent.copy(alpha = 0.38f),
        cornerRadius = 22.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(bg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(categoryIcon(activity.categoryEnum), null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Column {
                    Text(activity.title, style = MaterialTheme.typography.titleMedium, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${formatMinuteOfDay(activity.startMinute)} – ${formatMinuteOfDay(activity.endMinute)} · ${activity.plannedMinutes}m planned",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                }
            }
            TextButton(onClick = onClose) { Text("Close") }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PillTag("${activity.priorityEnum.label} priority", p.yellow, p.yellowAccent)
            PillTag(activity.commitmentEnum.label, bg, accent)
            if (activity.aiPlanned) PillTag("AI planned", p.lavender, p.lavenderAccent)
        }

        if (activity.aiExplanation.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = p.lavender.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = p.lavenderAccent, modifier = Modifier.size(16.dp))
                    Text(activity.aiExplanation, style = MaterialTheme.typography.bodySmall, color = p.textPrimary)
                }
            }
        }

        // Large circular focus timer visualization
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
                val trackColor = p.cardBorder
                Canvas(modifier = Modifier.size(168.dp)) {
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(accent, p.pinkAccent, p.lavenderAccent, accent)),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(Locale.US, "%02d:%02d", mm, ss),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = p.textPrimary,
                    )
                    Text(
                        text = when {
                            isThisTimer && timerState.phase == TimerPhase.RUNNING -> "Focusing"
                            isThisTimer && timerState.phase == TimerPhase.PAUSED -> "Paused"
                            else -> "of ${activity.plannedMinutes}m"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        // Timer Controls: Start, Pause, Finish, Extend, Reschedule
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!isThisTimer) {
                GradientPrimaryButton("Start", onClick = onStart, icon = Icons.Rounded.PlayArrow, testTag = "timer_start_button")
            } else if (timerState.phase == TimerPhase.RUNNING) {
                GradientPrimaryButton("Pause", onClick = onPause, icon = Icons.Rounded.Pause, testTag = "timer_pause_button")
            } else {
                GradientPrimaryButton("Resume", onClick = onResume, icon = Icons.Rounded.PlayArrow, testTag = "timer_resume_button")
            }
            OutlinedButton(onClick = onFinish, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(48.dp)) {
                Icon(Icons.Rounded.Stop, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text("Finish")
            }
            OutlinedButton(onClick = onExtend, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(48.dp)) {
                Icon(Icons.Rounded.MoreTime, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text("+15m")
            }
            OutlinedButton(onClick = { showReschedule = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(48.dp)) {
                Icon(Icons.Rounded.Schedule, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text("Reschedule")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete activity", tint = p.peachAccent)
            }
        }

        // Learning checklist
        if (activity.checklist.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text("Learning checklist", style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                activity.checklist.forEach { step ->
                    val done = step in activity.completedChecklist
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (done) p.green.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onToggleChecklist(step) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (done) p.greenAccent else p.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(step, style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
                    }
                }
            }
        }
    }

    if (showReschedule) {
        var newHour by remember { mutableIntStateOf(activity.startMinute / 60) }
        AlertDialog(
            onDismissRequest = { showReschedule = false },
            title = { Text("Reschedule Activity") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Move \"${activity.title}\" to:", style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(6, 8, 10, 14, 17, 18, 19, 20, 21).forEach { hr ->
                            FilterChip(
                                selected = newHour == hr,
                                onClick = { newHour = hr },
                                label = { Text(formatMinuteOfDay(hr * 60)) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onReschedule(newHour * 60)
                    showReschedule = false
                }) { Text("Move") }
            },
            dismissButton = {
                TextButton(onClick = { showReschedule = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DistractionTrackerCard(
    totalDistractionMinutes: Int,
    onLog: (DistractionCategory, Int, String) -> Unit,
) {
    val p = FocusMitraTokens.palette
    var chosenCategory by remember { mutableStateOf<DistractionCategory?>(null) }
    var durationStr by remember { mutableStateOf("15") }
    var reason by remember { mutableStateOf("") }

    FocusMitraCard(
        containerColor = p.peach.copy(alpha = if (p.isDark) 0.52f else 0.72f),
        borderColor = p.peachAccent.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Something distracted you?", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
            PillTag("${totalDistractionMinutes}m today", MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), p.peachAccent)
        }
        Spacer(Modifier.height(4.dp))
        Text("Log interruptions manually to keep your analytics honest.", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            DistractionCategory.entries.forEach { cat ->
                val selected = chosenCategory == cat
                FilterChip(
                    selected = selected,
                    onClick = { chosenCategory = if (selected) null else cat },
                    label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                        selectedContainerColor = p.peachAccent,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }
        if (chosenCategory != null) {
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = durationStr,
                    onValueChange = { durationStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Min") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(84.dp),
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Optional reason") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            GradientPrimaryButton(
                text = "Log ${chosenCategory!!.label}",
                onClick = {
                    val mins = durationStr.toIntOrNull()?.coerceIn(1, 600) ?: 10
                    onLog(chosenCategory!!, mins, reason)
                    chosenCategory = null
                    reason = ""
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "log_distraction_button",
            )
        }
    }
}

@Composable
fun DailyProgressGreenCard(
    plannedCount: Int,
    completedCount: Int,
    focusMinutes: Int,
    plannedMinutes: Int,
) {
    val p = FocusMitraTokens.palette
    val remaining = (plannedCount - completedCount).coerceAtLeast(0)
    val pct = if (plannedCount == 0) 0 else ((completedCount * 100f) / plannedCount).toInt().coerceIn(0, 100)

    FocusMitraCard(
        containerColor = p.green.copy(alpha = if (p.isDark) 0.55f else 0.76f),
        borderColor = p.greenAccent.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Daily Progress", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
            PillTag("$pct%", MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), p.greenAccent)
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { pct / 100f },
            modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(999.dp)),
            color = p.greenAccent,
            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ProgressMetric("Completed", "$completedCount")
            ProgressMetric("Remaining", "$remaining")
            ProgressMetric("Focus", formatDuration(focusMinutes))
            ProgressMetric("Planned", formatDuration(plannedMinutes))
        }
    }
}

@Composable
private fun ProgressMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FocusMitraTokens.palette.textPrimary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = FocusMitraTokens.palette.textSecondary)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddActivityDialog(
    dateKey: String,
    initialStartMinute: Int = 1140,
    onDismiss: () -> Unit,
    onSave: (PlannerActivity) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ActivityCategory.DSA) }
    var priority by remember { mutableStateOf(PriorityLevel.HIGH) }
    var commitment by remember { mutableStateOf(CommitmentType.FLEXIBLE) }
    var startHour by remember { mutableIntStateOf((initialStartMinute / 60).coerceIn(0, 22)) }
    var durationMinutes by remember { mutableIntStateOf(60) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to My Day") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Activity title") },
                    placeholder = { Text("e.g., Java DSA — Hashing") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Category", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        ActivityCategory.DSA, ActivityCategory.STUDY, ActivityCategory.CODING,
                        ActivityCategory.COLLEGE, ActivityCategory.BREAK, ActivityCategory.REVISION,
                        ActivityCategory.MEAL, ActivityCategory.PERSONAL, ActivityCategory.SLEEP,
                    ).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                Text("Start hour (${formatMinuteOfDay(startHour * 60)})", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    (0..23).forEach { h ->
                        FilterChip(
                            selected = startHour == h,
                            onClick = { startHour = h },
                            label = { Text(if (h == 0) "12a" else if (h < 12) "${h}a" else if (h == 12) "12p" else "${h - 12}p") },
                        )
                    }
                }
                Text("Duration", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(30, 45, 60, 90, 120).forEach { m ->
                        FilterChip(
                            selected = durationMinutes == m,
                            onClick = { durationMinutes = m },
                            label = { Text("${m}m") },
                        )
                    }
                }
                Text("Commitment", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CommitmentType.entries.forEach { c ->
                        FilterChip(
                            selected = commitment == c,
                            onClick = { commitment = c },
                            label = { Text(c.label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val start = startHour * 60
                    val end = (start + durationMinutes).coerceAtMost(1440)
                    onSave(
                        PlannerActivity(
                            dateKey = dateKey,
                            title = title.trim().ifBlank { "${category.label} session" },
                            category = category.name,
                            startMinute = start,
                            endMinute = end,
                            plannedMinutes = (end - start).coerceAtLeast(15),
                            priority = priority.name,
                            commitmentType = commitment.name,
                            status = ActivityStatus.PLANNED.name,
                            notes = notes.trim(),
                            checklist = if (category == ActivityCategory.DSA || category == ActivityCategory.STUDY) {
                                listOf("Watch lesson", "Write notes", "Revise", "Practice problems")
                            } else emptyList(),
                        )
                    )
                    onDismiss()
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
