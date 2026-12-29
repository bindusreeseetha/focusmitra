package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityStatus
import com.example.data.model.DistractionLog
import com.example.data.model.PlannerActivity
import com.example.data.model.PriorityLevel
import com.example.data.model.StudyRecord
import com.example.data.model.currentMinuteOfDay
import com.example.data.model.formatDuration
import com.example.data.model.formatMinuteOfDay
import com.example.data.model.greetingForCurrentHour
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.PastelStatCard
import com.example.ui.components.PillTag
import com.example.ui.components.categoryColors
import com.example.ui.components.categoryIcon
import com.example.ui.theme.FocusMitraTokens

@Composable
fun HomeScreen(
    userName: String,
    selectedDateKey: String,
    activities: List<PlannerActivity>,
    distractions: List<DistractionLog>,
    studyRecords: List<StudyRecord>,
    aiInsightText: String?,
    aiInsightLoading: Boolean,
    aiInsightError: String?,
    onToggleComplete: (PlannerActivity) -> Unit,
    onOpenMyDay: () -> Unit,
    onOpenStudyPlanner: () -> Unit,
    onRefreshInsight: () -> Unit,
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
    val focusMins = dayActivities.sumOf { it.actualMinutes }
    val distractionMins = dayDistractions.sumOf { it.durationMinutes }

    val priorities = remember(dayActivities) {
        dayActivities
            .filter { it.priorityEnum == PriorityLevel.HIGH || it.statusEnum != ActivityStatus.COMPLETED }
            .take(3)
    }
    val nowMin = remember { currentMinuteOfDay() }
    val upcoming = remember(dayActivities, nowMin) {
        dayActivities.filter { it.endMinute >= nowMin && it.statusEnum != ActivityStatus.COMPLETED }.take(3)
            .ifEmpty { dayActivities.take(3) }
    }
    val latestRecord = studyRecords.firstOrNull()
    val understoodCount = studyRecords.count { it.status == "UNDERSTOOD" }
    val studyProgress = if (studyRecords.isEmpty()) 0f else (understoodCount.toFloat() / studyRecords.size.toFloat()).coerceIn(0f, 1f)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 860.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = if (isWide) 24.dp else 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp)) {
                    Text(
                        text = "${greetingForCurrentHour(firstName)} \uD83C\uDF37",
                        style = MaterialTheme.typography.displaySmall,
                        color = p.textPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "A fresh day, a fresh opportunity.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = p.textSecondary,
                    )
                }
            }

            // First row: 4 Statistics Cards (lavender, green, pink, peach)
            item {
                val statsMod = Modifier.fillMaxWidth().widthIn(max = 1120.dp)
                if (isWide) {
                    Row(statsMod, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PastelStatCard("Planned activities", "${dayActivities.size}", "Scheduled for today", p.lavender, p.lavenderAccent, Icons.Rounded.CalendarMonth, Modifier.weight(1f), onOpenMyDay)
                        PastelStatCard("Completed activities", "$completedCount", "Completed so far", p.green, p.greenAccent, Icons.Rounded.CheckCircle, Modifier.weight(1f), onOpenMyDay)
                        PastelStatCard("Focus time", formatDuration(focusMins), "Recorded focus time", p.pink, p.pinkAccent, Icons.Rounded.Timer, Modifier.weight(1f), onOpenMyDay)
                        PastelStatCard("Distraction time", formatDuration(distractionMins), "Logged distractions", p.peach, p.peachAccent, Icons.Rounded.Coffee, Modifier.weight(1f), onOpenMyDay)
                    }
                } else {
                    Column(statsMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PastelStatCard("Planned", "${dayActivities.size}", "Today", p.lavender, p.lavenderAccent, Icons.Rounded.CalendarMonth, Modifier.weight(1f), onOpenMyDay)
                            PastelStatCard("Completed", "$completedCount", "So far", p.green, p.greenAccent, Icons.Rounded.CheckCircle, Modifier.weight(1f), onOpenMyDay)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PastelStatCard("Focus time", formatDuration(focusMins), "Recorded", p.pink, p.pinkAccent, Icons.Rounded.Timer, Modifier.weight(1f), onOpenMyDay)
                            PastelStatCard("Distraction", formatDuration(distractionMins), "Logged", p.peach, p.peachAccent, Icons.Rounded.Coffee, Modifier.weight(1f), onOpenMyDay)
                        }
                    }
                }
            }

            // Second row: Today's Priorities & Upcoming Activities
            item {
                val mod = Modifier.fillMaxWidth().widthIn(max = 1120.dp)
                if (isWide) {
                    Row(mod, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                        HomePrioritiesCard(priorities, onToggleComplete, onOpenMyDay, Modifier.weight(1.1f))
                        HomeUpcomingCard(upcoming, onOpenMyDay, Modifier.weight(0.9f))
                    }
                } else {
                    Column(mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HomePrioritiesCard(priorities, onToggleComplete, onOpenMyDay)
                        HomeUpcomingCard(upcoming, onOpenMyDay)
                    }
                }
            }

            // Third row: Learning Journey & AI Daily Insight
            item {
                val mod = Modifier.fillMaxWidth().widthIn(max = 1120.dp)
                if (isWide) {
                    Row(mod, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LearningJourneyHomeCard(latestRecord, studyRecords.size, understoodCount, studyProgress, onOpenStudyPlanner, Modifier.weight(1f))
                        AiInsightBannerCard(aiInsightText, aiInsightLoading, aiInsightError, onRefreshInsight, Modifier.weight(1f))
                    }
                } else {
                    Column(mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        LearningJourneyHomeCard(latestRecord, studyRecords.size, understoodCount, studyProgress, onOpenStudyPlanner)
                        AiInsightBannerCard(aiInsightText, aiInsightLoading, aiInsightError, onRefreshInsight)
                    }
                }
            }

            // Bottom Motivation Card (Soft Yellow Gradient + Sun Icon)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, p.yellowAccent.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(p.yellow, p.yellow.copy(alpha = 0.65f))))
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(Icons.Rounded.WbSunny, null, tint = p.yellowAccent, modifier = Modifier.size(30.dp))
                        Column {
                            Text(
                                text = "Small progress every day creates extraordinary results.",
                                style = MaterialTheme.typography.titleMedium,
                                color = p.textPrimary,
                            )
                            Text(
                                text = "Keep showing up for your goals.",
                                style = MaterialTheme.typography.bodySmall,
                                color = p.textSecondary,
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun HomePrioritiesCard(
    priorities: List<PlannerActivity>,
    onToggleComplete: (PlannerActivity) -> Unit,
    onOpenMyDay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    FocusMitraCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Today's Priorities", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
            Text("${priorities.size} items", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
        }
        Spacer(Modifier.height(10.dp))
        if (priorities.isEmpty()) {
            Text(
                "No priorities scheduled for today yet. Open My Day to plan your focus blocks.",
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onOpenMyDay) {
                Text("Open My Day", color = p.lavenderAccent)
                Icon(Icons.Rounded.ArrowForward, null, modifier = Modifier.size(16.dp), tint = p.lavenderAccent)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                priorities.forEach { task ->
                    val done = task.statusEnum == ActivityStatus.COMPLETED
                    val (bg, accent) = categoryColors(task.categoryEnum, task.statusEnum)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .clickable(onClick = onOpenMyDay)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onToggleComplete(task) }) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle complete",
                                tint = if (done) p.greenAccent else p.textSecondary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = p.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(formatMinuteOfDay(task.startMinute), style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                        }
                        PillTag(task.priorityEnum.label, bg, accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeUpcomingCard(
    upcoming: List<PlannerActivity>,
    onOpenMyDay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    FocusMitraCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Upcoming Activities", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
            TextButton(onClick = onOpenMyDay) {
                Text("View all", color = p.lavenderAccent)
            }
        }
        Spacer(Modifier.height(6.dp))
        if (upcoming.isEmpty()) {
            Text(
                "Once your schedule is set, the next three activities will appear right here.",
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                upcoming.forEach { act ->
                    val (bg, accent) = categoryColors(act.categoryEnum, act.statusEnum)
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenMyDay),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = formatMinuteOfDay(act.startMinute).replace(":00 ", " "),
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textSecondary,
                        )
                        Box(
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(bg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(categoryIcon(act.categoryEnum), null, tint = accent, modifier = Modifier.size(19.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(act.title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${formatDuration(act.plannedMinutes)} · ${act.categoryEnum.label}", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningJourneyHomeCard(
    latestRecord: StudyRecord?,
    totalRecords: Int,
    understoodCount: Int,
    progress: Float,
    onOpenStudyPlanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    FocusMitraCard(
        modifier = modifier,
        containerColor = p.pink.copy(alpha = if (p.isDark) 0.45f else 0.72f),
        borderColor = p.pinkAccent.copy(alpha = 0.25f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Book, null, tint = p.pinkAccent, modifier = Modifier.size(20.dp))
            Text("Your Learning Journey", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (latestRecord != null) {
                "Recent: ${latestRecord.subjectName} · ${latestRecord.topicName}"
            } else {
                "Start logging topics in Study Planner to track mastery & revisions."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = p.textPrimary,
        )
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
            color = p.pinkAccent,
            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (totalRecords == 0) "No records yet" else "$understoodCount of $totalRecords mastered",
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
            )
            TextButton(onClick = onOpenStudyPlanner) {
                Text("Open Study Planner", color = p.pinkAccent, style = MaterialTheme.typography.labelLarge)
                Icon(Icons.Rounded.ArrowForward, null, tint = p.pinkAccent, modifier = Modifier.size(16.dp))
            }
        }
    }
}
