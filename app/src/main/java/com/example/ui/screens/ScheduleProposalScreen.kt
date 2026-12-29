package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityCategory
import com.example.data.model.CommitmentType
import com.example.data.model.ProposedActivityItem
import com.example.data.model.ScheduleProposal
import com.example.data.model.detectConflicts
import com.example.data.model.formatDuration
import com.example.data.model.formatMinuteOfDay
import com.example.data.model.formatReadableDate
import com.example.data.model.safeEnum
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.LotusLogo
import com.example.ui.components.PastelStatCard
import com.example.ui.components.PillTag
import com.example.ui.components.categoryColors
import com.example.ui.components.categoryIcon
import com.example.ui.theme.FocusMitraTokens

@Composable
fun ScheduleProposalScreen(
    proposal: ScheduleProposal?,
    items: List<ProposedActivityItem>,
    isRegenerating: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRegenerate: () -> Unit,
    onRemoveItem: (Int) -> Unit,
    onUpdateItem: (Int, ProposedActivityItem) -> Unit,
    onApprove: () -> Unit,
    onDiscard: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val p = FocusMitraTokens.palette
    val conflicts = remember(items) { detectConflicts(items) }

    var editingPair by remember { mutableStateOf<Pair<Int, ProposedActivityItem>?>(null) }

    val studyMins = items.filter {
        safeEnum(it.category, ActivityCategory.OTHER) in listOf(
            ActivityCategory.STUDY, ActivityCategory.DSA, ActivityCategory.CODING,
            ActivityCategory.PROJECT, ActivityCategory.REVISION, ActivityCategory.ASSIGNMENT
        )
    }.sumOf { (it.endMinute - it.startMinute).coerceAtLeast(0) }
    val collegeMins = items.filter {
        safeEnum(it.category, ActivityCategory.OTHER) in listOf(ActivityCategory.COLLEGE, ActivityCategory.COMMUTE)
    }.sumOf { (it.endMinute - it.startMinute).coerceAtLeast(0) }
    val personalMins = items.filter {
        safeEnum(it.category, ActivityCategory.OTHER) in listOf(ActivityCategory.PERSONAL, ActivityCategory.FREE_TIME, ActivityCategory.EXERCISE)
    }.sumOf { (it.endMinute - it.startMinute).coerceAtLeast(0) }
    val restMins = items.filter {
        safeEnum(it.category, ActivityCategory.OTHER) in listOf(ActivityCategory.BREAK, ActivityCategory.MEAL, ActivityCategory.SLEEP)
    }.sumOf { (it.endMinute - it.startMinute).coerceAtLeast(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back to My Day", tint = p.textPrimary)
                }
                LotusLogo(size = 34.dp)
                Spacer(Modifier.size(10.dp))
                Column {
                    Text("FocusMitra", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    Text(
                        text = proposal?.dateKey?.let { formatReadableDate(it) } ?: "Draft Proposal",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                }
            }
            TextButton(onClick = onDiscard) {
                Text("Discard", color = p.textSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp)) {
                    Text(
                        text = "Your day, thoughtfully planned! ✨",
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Here's a proposed schedule based on your goals, routine and existing commitments.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = p.peach,
                    ) {
                        Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = p.textPrimary, modifier = Modifier.padding(14.dp))
                    }
                }
            }

            // AI Explanation Card
            item {
                FocusMitraCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                    containerColor = p.lavender,
                    borderColor = p.lavenderAccent.copy(alpha = 0.25f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = p.lavenderAccent, modifier = Modifier.size(20.dp))
                        Text("Why I planned it this way", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = proposal?.explanation.orEmpty().ifBlank {
                            "Balanced around your sleep window, college hours, preferred learning blocks, and intentional breaks."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textPrimary,
                    )
                }
            }

            // 4 Summary Cards
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PastelStatCard("Study", formatDuration(studyMins), "Deep focus", p.pink, p.pinkAccent, Icons.Rounded.Timer, Modifier.weight(1f))
                        PastelStatCard("College", formatDuration(collegeMins), "Fixed blocks", p.blue, p.blueAccent, Icons.Rounded.School, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PastelStatCard("Personal", formatDuration(personalMins), "Flexible time", p.yellow, p.yellowAccent, Icons.Rounded.Favorite, Modifier.weight(1f))
                        PastelStatCard("Rest & Sleep", formatDuration(restMins), "Recovery", p.peach, p.peachAccent, Icons.Rounded.Coffee, Modifier.weight(1f))
                    }
                }
            }

            // Conflict warning (soft yellow)
            val warningText = proposal?.conflictWarning.orEmpty().ifBlank {
                conflicts.firstOrNull()?.let {
                    "\"${it.firstTitle}\" overlaps with \"${it.secondTitle}\" during ${it.overlapRange}. Adjust one block before approving."
                }.orEmpty()
            }
            if (warningText.isNotBlank()) {
                item {
                    FocusMitraCard(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                        containerColor = p.yellow,
                        borderColor = p.yellowAccent.copy(alpha = 0.35f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Warning, null, tint = p.yellowAccent, modifier = Modifier.size(20.dp))
                            Text("Schedule note", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.textPrimary)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(warningText, style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
                    }
                }
            }

            // Proposed Timeline Items
            itemsIndexed(items) { index, item ->
                val cat = safeEnum(item.category, ActivityCategory.OTHER)
                val (bg, accent) = categoryColors(cat)
                Surface(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(categoryIcon(cat), null, tint = accent, modifier = Modifier.size(21.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                            Text(
                                "${formatMinuteOfDay(item.startMinute)} – ${formatMinuteOfDay(item.endMinute)} · ${formatDuration(item.endMinute - item.startMinute)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = p.textSecondary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PillTag(
                                    text = safeEnum(item.commitmentType, CommitmentType.FLEXIBLE).label,
                                    backgroundColor = bg,
                                    contentColor = accent,
                                )
                                PillTag(
                                    text = item.priority.lowercase().replaceFirstChar { it.uppercase() },
                                    backgroundColor = p.yellow,
                                    contentColor = p.yellowAccent,
                                )
                            }
                        }
                        IconButton(onClick = { editingPair = index to item }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit proposed activity", tint = p.textSecondary, modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = { onRemoveItem(index) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove proposed activity", tint = p.peachAccent, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }

        // Bottom Approval Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, p.cardBorder),
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Your schedule will be confirmed only after your approval.",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onRegenerate,
                        enabled = !isRegenerating,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(50.dp),
                    ) {
                        if (isRegenerating) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Regenerate")
                        }
                    }
                    GradientPrimaryButton(
                        text = "Approve My Day",
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onApprove,
                        modifier = Modifier.weight(1f),
                        testTag = "approve_schedule_button",
                    )
                }
            }
        }
    }

    editingPair?.let { (idx, currentItem) ->
        var title by remember { mutableStateOf(currentItem.title) }
        var reason by remember { mutableStateOf(currentItem.reason) }
        AlertDialog(
            onDismissRequest = { editingPair = null },
            title = { Text("Edit Proposed Block") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Activity title") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("AI note / reason") },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateItem(idx, currentItem.copy(title = title.ifBlank { currentItem.title }, reason = reason))
                    editingPair = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingPair = null }) { Text("Cancel") }
            },
        )
    }
}
