package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LearningStatus
import com.example.data.model.StudyRecord
import com.example.data.model.StudySubject
import com.example.data.model.formatDuration
import com.example.data.model.todayDateKey
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PastelStatCard
import com.example.ui.components.PillTag
import com.example.ui.theme.FocusMitraTokens

@Composable
fun StudyPlannerScreen(
    subjects: List<StudySubject>,
    records: List<StudyRecord>,
    onInitStarterSubjects: () -> Unit,
    onAddRecord: (StudyRecord) -> Unit,
    onUpdateRecordStatus: (String, String, Boolean) -> Unit,
    onScheduleRevision: (StudyRecord) -> Unit,
) {
    val p = FocusMitraTokens.palette
    var showAddRecord by remember { mutableStateOf(false) }

    val learningCount = records.count { it.status == LearningStatus.LEARNING.name }
    val completedCount = records.count { it.status == LearningStatus.UNDERSTOOD.name }
    val revisionDue = remember(records) { records.filter { it.revisionRequired } }
    val totalMinutes = records.sumOf { it.actualMinutes }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 860.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = if (isWide) 24.dp else 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("My Learning Journey \uD83C\uDF31", style = MaterialTheme.typography.headlineMedium, color = p.textPrimary)
                        Text("Every concept you learn brings you one step forward.", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                    }
                    GradientPrimaryButton(
                        text = "Add Record",
                        icon = Icons.Rounded.Add,
                        onClick = { showAddRecord = true },
                        testTag = "add_learning_record_button",
                    )
                }
            }

            // 4 Overview Stats
            item {
                val mod = Modifier.fillMaxWidth().widthIn(max = 1120.dp)
                if (isWide) {
                    Row(mod, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PastelStatCard("Topics learning", "$learningCount", "Active topics", p.pink, p.pinkAccent, Icons.Rounded.Book, Modifier.weight(1f))
                        PastelStatCard("Topics completed", "$completedCount", "Understood", p.green, p.greenAccent, Icons.Rounded.School, Modifier.weight(1f))
                        PastelStatCard("Revision pending", "${revisionDue.size}", "To revisit", p.yellow, p.yellowAccent, Icons.Rounded.Refresh, Modifier.weight(1f))
                        PastelStatCard("Total study time", formatDuration(totalMinutes), "Logged focus", p.lavender, p.lavenderAccent, Icons.Rounded.Timer, Modifier.weight(1f))
                    }
                } else {
                    Column(mod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PastelStatCard("Learning", "$learningCount", "Active", p.pink, p.pinkAccent, Icons.Rounded.Book, Modifier.weight(1f))
                            PastelStatCard("Completed", "$completedCount", "Understood", p.green, p.greenAccent, Icons.Rounded.School, Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PastelStatCard("Revision", "${revisionDue.size}", "Due", p.yellow, p.yellowAccent, Icons.Rounded.Refresh, Modifier.weight(1f))
                            PastelStatCard("Study time", formatDuration(totalMinutes), "Logged", p.lavender, p.lavenderAccent, Icons.Rounded.Timer, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Subject Cards
            item {
                Column(modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Subjects & Active Focus", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                        if (subjects.isEmpty()) {
                            OutlinedButton(onClick = onInitStarterSubjects, shape = RoundedCornerShape(12.dp)) {
                                Text("Load 6 Subjects")
                            }
                        } else {
                            Text("${subjects.size} subjects", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                        }
                    }
                    if (subjects.isEmpty()) {
                        FocusMitraCard(containerColor = p.pink.copy(alpha = 0.45f)) {
                            Text("Create your personal study journal", style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Load the starter subjects (Java & DSA, Aptitude, Core CS, Web Dev, Projects, Other Skills) to organize topics and revisions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = p.textSecondary,
                            )
                        }
                    } else {
                        subjects.chunked(if (isWide) 3 else 2).forEach { rowItems ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowItems.forEach { subject ->
                                    SubjectCard(subject = subject, modifier = Modifier.weight(1f))
                                }
                                repeat((if (isWide) 3 else 2) - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Revision Centre (Yellow & Lavender)
            item {
                FocusMitraCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                    containerColor = p.yellow.copy(alpha = if (p.isDark) 0.48f else 0.78f),
                    borderColor = p.yellowAccent.copy(alpha = 0.3f),
                ) {
                    Text("Topics to revisit \uD83D\uDCDA", style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
                    Text("Revision Centre · schedule straight into My Day", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                    Spacer(Modifier.height(10.dp))
                    if (revisionDue.isEmpty()) {
                        Text("No topics flagged for revision yet. Toggle \"Revision required\" when logging a learning record.", style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            revisionDue.forEach { rec ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${rec.topicName} (${rec.subjectName})", style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                                            Text("Rating ${rec.understandingRating}/5 · Last: ${rec.dateKey}", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                                        }
                                        OutlinedButton(onClick = { onScheduleRevision(rec) }, shape = RoundedCornerShape(12.dp)) {
                                            Text("Schedule", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Learning History
            item {
                Text(
                    "Recent Learning History",
                    style = MaterialTheme.typography.titleLarge,
                    color = p.textPrimary,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                )
            }
            if (records.isEmpty()) {
                item {
                    FocusMitraCard(modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp)) {
                        Text(
                            "No learning records logged yet. Tap \"Add Record\" above after watching a lesson, solving LeetCode problems, or revising concepts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textSecondary,
                        )
                    }
                }
            } else {
                items(records, key = { it.id }) { rec ->
                    val (statusBg, statusColor) = when (rec.statusEnum) {
                        LearningStatus.UNDERSTOOD -> p.green to p.greenAccent
                        LearningStatus.PRACTICED -> p.lavender to p.lavenderAccent
                        LearningStatus.LEARNING -> p.pink to p.pinkAccent
                        LearningStatus.NOT_STARTED -> p.blue to p.blueAccent
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, p.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(statusBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Code, null, tint = statusColor, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${rec.subjectName} · ${rec.topicName}", style = MaterialTheme.typography.titleSmall, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${rec.dateKey} · ${rec.resourceName.ifBlank { "Self study" }} · ${formatDuration(rec.actualMinutes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textSecondary,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.Star, null, tint = p.yellowAccent, modifier = Modifier.size(14.dp))
                                    Text("${rec.understandingRating}/5 · ${rec.problemsSolved} solved", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                PillTag(rec.statusEnum.label, statusBg, statusColor)
                                if (rec.statusEnum != LearningStatus.UNDERSTOOD) {
                                    TextButton(
                                        onClick = { onUpdateRecordStatus(rec.id, LearningStatus.UNDERSTOOD.name, false) },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(14.dp), tint = p.greenAccent)
                                        Spacer(Modifier.size(3.dp))
                                        Text("Mark done", style = MaterialTheme.typography.labelSmall, color = p.greenAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // AI Study Tip
            item {
                FocusMitraCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 1120.dp),
                    containerColor = p.lavender,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = p.lavenderAccent, modifier = Modifier.size(20.dp))
                        Text("AI Study Insight", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (revisionDue.isNotEmpty()) {
                            "You have ${revisionDue.size} topic(s) marked for revision. Try scheduling a 30–45 minute practice block in My Day before starting a new topic."
                        } else {
                            "Watching a lesson starts the journey — solving 1–2 problems independently turns it into mastery."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textPrimary,
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showAddRecord) {
        AddLearningRecordDialog(
            subjects = subjects,
            onDismiss = { showAddRecord = false },
            onSave = { rec ->
                onAddRecord(rec)
                showAddRecord = false
            },
        )
    }
}

@Composable
private fun SubjectCard(subject: StudySubject, modifier: Modifier = Modifier) {
    val p = FocusMitraTokens.palette
    val (bg, accent) = when (subject.categoryKey) {
        "DSA" -> p.pink to p.pinkAccent
        "COLLEGE" -> p.blue to p.blueAccent
        "CODING" -> p.lavender to p.lavenderAccent
        "PROJECT" -> p.green to p.greenAccent
        "OTHER" -> p.yellow to p.yellowAccent
        else -> p.peach to p.peachAccent
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = bg.copy(alpha = if (p.isDark) 0.55f else 0.72f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                imageVector = if (subject.categoryKey == "DSA") Icons.Rounded.Code else if (subject.categoryKey == "PROJECT") Icons.Rounded.Laptop else Icons.Rounded.Book,
                contentDescription = subject.name,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
            Text(subject.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${subject.topicCount} topics · ${(subject.progressFraction * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
            LinearProgressIndicator(
                progress = { subject.progressFraction },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
            )
            Text(
                subject.latestActivity.ifBlank { "No activity yet" },
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddLearningRecordDialog(
    subjects: List<StudySubject>,
    onDismiss: () -> Unit,
    onSave: (StudyRecord) -> Unit,
) {
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()) }
    var customSubjectName by remember { mutableStateOf(subjects.firstOrNull()?.name ?: "Java & DSA") }
    var topicName by remember { mutableStateOf("") }
    var resourceName by remember { mutableStateOf("") }
    var resourceUrl by remember { mutableStateOf("") }
    var plannedMins by remember { mutableStateOf("90") }
    var actualMins by remember { mutableStateOf("75") }
    var problemsSolved by remember { mutableStateOf("2") }
    var leetcodeUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(4) }
    var revisionRequired by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf(LearningStatus.LEARNING) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Learning Record") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (subjects.isNotEmpty()) {
                    Text("Subject", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        subjects.forEach { s ->
                            FilterChip(
                                selected = selectedSubject?.id == s.id,
                                onClick = {
                                    selectedSubject = s
                                    customSubjectName = s.name
                                },
                                label = { Text(s.name, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                } else {
                    OutlinedTextField(customSubjectName, { customSubjectName = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(topicName, { topicName = it }, label = { Text("Topic name") }, placeholder = { Text("e.g., Hashing & Collision Resolution") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(resourceName, { resourceName = it }, label = { Text("Resource (e.g., Kunal Kushwaha)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(resourceUrl, { resourceUrl = it }, label = { Text("YouTube / website URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(plannedMins, { plannedMins = it.filter(Char::isDigit) }, label = { Text("Plan (m)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(actualMins, { actualMins = it.filter(Char::isDigit) }, label = { Text("Actual (m)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(problemsSolved, { problemsSolved = it.filter(Char::isDigit) }, label = { Text("Solved") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(leetcodeUrl, { leetcodeUrl = it }, label = { Text("LeetCode link (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                Text("Status", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LearningStatus.entries.forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Text("Understanding rating: $rating / 5", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { n ->
                        FilterChip(selected = rating == n, onClick = { rating = n }, label = { Text("$n") })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = revisionRequired, onCheckedChange = { revisionRequired = it })
                    Text("Revision required", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    StudyRecord(
                        dateKey = todayDateKey(),
                        subjectId = selectedSubject?.id.orEmpty(),
                        subjectName = customSubjectName.ifBlank { "General Study" },
                        topicName = topicName.ifBlank { "Study Topic" },
                        resourceName = resourceName,
                        resourceUrl = resourceUrl,
                        plannedMinutes = plannedMins.toIntOrNull()?.coerceIn(0, 1440) ?: 60,
                        actualMinutes = actualMins.toIntOrNull()?.coerceIn(0, 1440) ?: 0,
                        problemsSolved = problemsSolved.toIntOrNull()?.coerceIn(0, 500) ?: 0,
                        leetcodeUrl = leetcodeUrl,
                        notes = notes,
                        understandingRating = rating,
                        revisionRequired = revisionRequired,
                        status = status.name,
                    )
                )
            }) { Text("Save Learning Record") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
