package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityStatus
import com.example.data.model.DistractionLog
import com.example.data.model.PlannerActivity
import com.example.data.model.StudyRecord
import com.example.data.model.formatDuration
import com.example.data.model.formatShortDay
import com.example.data.model.shiftDateKey
import com.example.data.model.todayDateKey
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.PastelStatCard
import com.example.ui.theme.FocusMitraTokens

@Composable
fun AnalyticsScreen(
    activities: List<PlannerActivity>,
    distractions: List<DistractionLog>,
    studyRecords: List<StudyRecord>,
    aiInsightText: String?,
) {
    val p = FocusMitraTokens.palette
    val periods = listOf("Daily", "Weekly", "Monthly", "Yearly")
    var selectedPeriodIdx by remember { mutableIntStateOf(1) }
    val today = remember { todayDateKey() }

    val filteredRangeKeys = remember(selectedPeriodIdx, today) {
        val count = when (selectedPeriodIdx) {
            0 -> 1
            1 -> 7
            2 -> 30
            else -> 365
        }
        (0 until count).map { shiftDateKey(today, -it) }.toSet()
    }

    val rangeActivities = remember(activities, filteredRangeKeys) {
        activities.filter { it.dateKey in filteredRangeKeys }
    }
    val rangeDistractions = remember(distractions, filteredRangeKeys) {
        distractions.filter { it.dateKey in filteredRangeKeys }
    }

    val focusMinutes = rangeActivities.sumOf { it.actualMinutes }
    val plannedStudyMinutes = rangeActivities.filter {
        it.categoryEnum in listOf(
            ActivityCategory.STUDY, ActivityCategory.DSA, ActivityCategory.CODING,
            ActivityCategory.PROJECT, ActivityCategory.REVISION, ActivityCategory.ASSIGNMENT
        )
    }.sumOf { it.plannedMinutes }
    val breakMinutes = rangeActivities.filter {
        it.categoryEnum in listOf(ActivityCategory.BREAK, ActivityCategory.MEAL)
    }.sumOf { it.plannedMinutes }
    val distractionMinutes = rangeDistractions.sumOf { it.durationMinutes }
    val completedTasks = rangeActivities.count { it.statusEnum == ActivityStatus.COMPLETED }
    val goalPct = if (rangeActivities.isEmpty()) 0 else ((completedTasks * 100f) / rangeActivities.size).toInt().coerceIn(0, 100)

    // 7-day Planned vs Actual bars
    val last7Days = remember(today) { (6 downTo 0).map { shiftDateKey(today, -it) } }
    val dailySeries = remember(activities, last7Days) {
        last7Days.map { key ->
            val dayActs = activities.filter { it.dateKey == key }
            val (dayLabel, _) = formatShortDay(key)
            Triple(
                dayLabel,
                dayActs.sumOf { it.plannedMinutes }.toFloat(),
                dayActs.sumOf { it.actualMinutes }.toFloat(),
            )
        }
    }

    // Subject breakdown from StudyRecords + Activity subjects
    val subjectTotals = remember(studyRecords, rangeActivities) {
        val map = linkedMapOf<String, Int>()
        studyRecords.forEach { rec ->
            map[rec.subjectName] = (map[rec.subjectName] ?: 0) + rec.actualMinutes
        }
        rangeActivities.filter { it.subjectName.isNotBlank() && it.actualMinutes > 0 }.forEach { act ->
            map[act.subjectName] = (map[act.subjectName] ?: 0) + act.actualMinutes
        }
        map.entries.sortedByDescending { it.value }.take(5)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 860.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = if (isWide) 24.dp else 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header + Segmented Period Switch
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column {
                        Text("Your Progress, Your Journey \uD83D\uDCCA", style = MaterialTheme.typography.headlineMedium, color = p.textPrimary)
                        Text("Evidence-based insights into your routine and learning. Untracked time is never counted as distraction.", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)) {
                        periods.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedPeriodIdx == idx,
                                onClick = { selectedPeriodIdx = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = periods.size),
                                colors = SegmentedButtonDefaults.colors(activeContainerColor = p.lavender),
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // 4 Overview Cards
            item {
                val mod = Modifier.fillMaxWidth().widthIn(max = 1120.dp)
                if (isWide) {
                    Row(mod, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PastelStatCard("Focus hours", formatDuration(focusMinutes), "${periods[selectedPeriodIdx]} logged", p.pink, p.pinkAccent, Icons.Rounded.Timer, Modifier.weight(1f))
                        PastelStatCard("Completed tasks", "$completedTasks / ${rangeActivities.size}", "$goalPct% rate", p.green, p.greenAccent, Icons.Rounded.CheckCircle, Modifier.weight(1f))
                        PastelStatCard("Distraction time", formatDuration(distractionMinutes), "Confirmed only", p.peach, p.peachAccent, Icons.Rounded.Coffee, Modifier.weight(1f))
                        PastelStatCard("Goal completion", "$goalPct%", "Based on saved plans", p.lavender, p.lavenderAccent, Icons.Rounded.TrackChanges, Modifier.weight(1f))
                    }
                } else {
                    Column(mod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PastelStatCard("Focus hours", formatDuration(focusMinutes), "Logged", p.pink, p.pinkAccent, Icons.Rounded.Timer, Modifier.weight(1f))
                            PastelStatCard("Completed", "$completedTasks / ${rangeActivities.size}", "$goalPct%", p.green, p.greenAccent, Icons.Rounded.CheckCircle, Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PastelStatCard("Distraction", formatDuration(distractionMinutes), "Confirmed", p.peach, p.peachAccent, Icons.Rounded.Coffee, Modifier.weight(1f))
                            PastelStatCard("Completion", "$goalPct%", "Saved plans", p.lavender, p.lavenderAccent, Icons.Rounded.TrackChanges, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Planned vs Actual Bar Chart + Time Breakdown Donut
            item {
                val mod = Modifier.fillMaxWidth().widthIn(max = 1120.dp)
                if (isWide) {
                    Row(mod, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        PlannedVsActualChartCard(dailySeries, Modifier.weight(1.1f))
                        TimeDistributionDonutCard(focusMinutes, breakMinutes, distractionMinutes, (plannedStudyMinutes - focusMinutes).coerceAtLeast(0), Modifier.weight(0.9f))
                    }
                } else {
                    Column(mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        PlannedVsActualChartCard(dailySeries)
                        TimeDistributionDonutCard(focusMinutes, breakMinutes, distractionMinutes, (plannedStudyMinutes - focusMinutes).coerceAtLeast(0))
                    }
                }
            }

            // Subject-Wise Distribution
            item {
                FocusMitraCard(modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp)) {
                    Text("Focus by Subject & Topic", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                    Spacer(Modifier.height(10.dp))
                    if (subjectTotals.isEmpty()) {
                        Text(
                            "Log study records in Study Planner or run focus sessions in My Day to see your real subject breakdown.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textSecondary,
                        )
                    } else {
                        val maxVal = (subjectTotals.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
                        val barColors = listOf(p.pinkAccent, p.lavenderAccent, p.blueAccent, p.greenAccent, p.yellowAccent)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            subjectTotals.forEachIndexed { idx, (name, mins) ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(name, style = MaterialTheme.typography.labelLarge, color = p.textPrimary)
                                        Text(formatDuration(mins), style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                                    }
                                    LinearProgressIndicator(
                                        progress = { (mins.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(999.dp)),
                                        color = barColors[idx % barColors.size],
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Focus Trend Line + Consistency Heatmap
            item {
                val mod = Modifier.fillMaxWidth().widthIn(max = 1120.dp)
                if (isWide) {
                    Row(mod, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FocusTrendLineCard(dailySeries, Modifier.weight(1f))
                        ConsistencyHeatmapCard(activities, Modifier.weight(1f))
                    }
                } else {
                    Column(mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        FocusTrendLineCard(dailySeries)
                        ConsistencyHeatmapCard(activities)
                    }
                }
            }

            // AI Productivity Insights
            item {
                FocusMitraCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                    containerColor = p.lavender,
                    borderColor = p.lavenderAccent.copy(alpha = 0.25f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = p.lavenderAccent, modifier = Modifier.size(20.dp))
                        Text("Your AI Productivity Insights ✨", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = aiInsightText ?: if (rangeActivities.isEmpty()) {
                            "Record a few activities and focus sessions so FocusMitra can surface honest, evidence-based patterns about your best study windows."
                        } else {
                            "You've completed $completedTasks of ${rangeActivities.size} scheduled activities with ${formatDuration(focusMinutes)} of recorded focus and ${formatDuration(distractionMinutes)} of logged distractions."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textPrimary,
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun PlannedVsActualChartCard(
    dailySeries: List<Triple<String, Float, Float>>,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    val maxVal = (dailySeries.maxOfOrNull { maxOf(it.second, it.third) } ?: 60f).coerceAtLeast(60f)
    val plannedColor = p.pinkAccent.copy(alpha = 0.65f)
    val actualColor = p.greenAccent
    val gridColor = p.cardBorder

    FocusMitraCard(modifier = modifier) {
        Text("Planned vs. Actual Time", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LegendDot(plannedColor, "Planned")
            LegendDot(actualColor, "Recorded Focus")
        }
        Spacer(Modifier.height(14.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
            val h = size.height
            val w = size.width
            repeat(3) { i ->
                val y = h * (i / 3f)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }
            val groupWidth = w / dailySeries.size.coerceAtLeast(1)
            val barWidth = (groupWidth * 0.28f).coerceAtMost(24.dp.toPx())
            dailySeries.forEachIndexed { idx, (_, planned, actual) ->
                val cx = groupWidth * idx + groupWidth / 2f
                val ph = (planned / maxVal) * (h - 12.dp.toPx())
                val ah = (actual / maxVal) * (h - 12.dp.toPx())
                drawRoundRect(
                    color = plannedColor,
                    topLeft = Offset(cx - barWidth - 2.dp.toPx(), h - ph),
                    size = Size(barWidth, ph),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                drawRoundRect(
                    color = actualColor,
                    topLeft = Offset(cx + 2.dp.toPx(), h - ah),
                    size = Size(barWidth, ah),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            dailySeries.forEach { (label, _, _) ->
                Text(label, style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
            }
        }
    }
}

@Composable
private fun TimeDistributionDonutCard(
    focusMins: Int,
    breakMins: Int,
    distractionMins: Int,
    untrackedMins: Int,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    val total = (focusMins + breakMins + distractionMins + untrackedMins).coerceAtLeast(0)
    val slices = listOf(
        Triple("Focus", focusMins, p.greenAccent),
        Triple("Breaks", breakMins, p.peachAccent),
        Triple("Distractions", distractionMins, p.pinkAccent),
        Triple("Untracked", untrackedMins, p.blueAccent),
    )

    FocusMitraCard(modifier = modifier) {
        Text("Where Your Time Went", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(modifier = Modifier.size(130.dp), contentAlignment = Alignment.Center) {
                val emptyTrack = p.cardBorder
                Canvas(modifier = Modifier.size(130.dp)) {
                    if (total == 0) {
                        drawArc(emptyTrack, 0f, 360f, false, style = Stroke(22.dp.toPx()))
                    } else {
                        var startAngle = -90f
                        slices.forEach { (_, value, color) ->
                            if (value > 0) {
                                val sweep = (value.toFloat() / total.toFloat()) * 360f
                                drawArc(color, startAngle, sweep - 2f, false, style = Stroke(22.dp.toPx(), cap = StrokeCap.Butt))
                                startAngle += sweep
                            }
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatDuration(total), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.textPrimary)
                    Text("Total", style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                slices.forEach { (label, mins, color) ->
                    val pct = if (total == 0) 0 else ((mins * 100f) / total).toInt()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                        Text("$label · $pct%", style = MaterialTheme.typography.bodySmall, color = p.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusTrendLineCard(
    dailySeries: List<Triple<String, Float, Float>>,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    val maxVal = (dailySeries.maxOfOrNull { it.third } ?: 60f).coerceAtLeast(60f)
    val lineColor = p.lavenderAccent
    val gridColor = p.cardBorder

    FocusMitraCard(modifier = modifier) {
        Text("Focus Consistency Trend", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
        Spacer(Modifier.height(12.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
            val h = size.height
            val w = size.width
            drawLine(gridColor, Offset(0f, h - 2.dp.toPx()), Offset(w, h - 2.dp.toPx()), strokeWidth = 1.dp.toPx())
            if (dailySeries.size >= 2) {
                val stepX = w / (dailySeries.size - 1)
                val path = Path()
                dailySeries.forEachIndexed { idx, (_, _, actual) ->
                    val x = idx * stepX
                    val y = h - 10.dp.toPx() - (actual / maxVal) * (h - 24.dp.toPx())
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(x, y))
                }
                drawPath(path, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            dailySeries.forEach { (label, _, _) ->
                Text(label, style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
            }
        }
    }
}

@Composable
private fun ConsistencyHeatmapCard(
    activities: List<PlannerActivity>,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    val today = remember { todayDateKey() }
    val cells = remember(activities, today) {
        (27 downTo 0).map { offset ->
            val key = shiftDateKey(today, -offset)
            val mins = activities.filter { it.dateKey == key }.sumOf { it.actualMinutes }
            key to mins
        }
    }

    FocusMitraCard(modifier = modifier) {
        Text("Consistency Heatmap (Last 28 Days)", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    week.forEach { (_, mins) ->
                        val alpha = when {
                            mins == 0 -> 0.14f
                            mins < 45 -> 0.35f
                            mins < 120 -> 0.65f
                            else -> 0.95f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(p.greenAccent.copy(alpha = alpha))
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Darker green = more recorded focus minutes", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = FocusMitraTokens.palette.textSecondary)
    }
}
