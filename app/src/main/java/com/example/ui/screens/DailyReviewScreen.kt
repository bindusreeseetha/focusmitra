package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.GeneratedReviewSummary
import com.example.data.model.ActivityStatus
import com.example.data.model.DailyReviewRecord
import com.example.data.model.DistractionLog
import com.example.data.model.DsaTimeRating
import com.example.data.model.FocusRating
import com.example.data.model.PlannerActivity
import com.example.data.model.UiState
import com.example.data.model.formatDuration
import com.example.data.model.formatReadableDate
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.LotusLogo
import com.example.ui.components.PastelStatCard
import com.example.ui.components.PillTag
import com.example.ui.theme.FocusMitraTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyReviewScreen(
    selectedDateKey: String,
    dayActivities: List<PlannerActivity>,
    dayDistractions: List<DistractionLog>,
    reviews: List<DailyReviewRecord>,
    aiState: UiState<GeneratedReviewSummary>?,
    onSave: (DailyReviewRecord, Boolean) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val p = FocusMitraTokens.palette

    val existingForDay = remember(reviews, selectedDateKey) {
        reviews.firstOrNull { it.dateKey == selectedDateKey }
    }

    var completedText by remember(selectedDateKey, existingForDay?.id) {
        mutableStateOf(existingForDay?.completedReflection.orEmpty())
    }
    var difficultText by remember(selectedDateKey, existingForDay?.id) {
        mutableStateOf(existingForDay?.difficultReflection.orEmpty())
    }
    var postponedText by remember(selectedDateKey, existingForDay?.id) {
        mutableStateOf(existingForDay?.postponedReason.orEmpty())
    }
    var improveText by remember(selectedDateKey, existingForDay?.id) {
        mutableStateOf(existingForDay?.improveTomorrow.orEmpty())
    }
    var focusRating by remember(selectedDateKey, existingForDay?.id) {
        mutableStateOf(
            FocusRating.entries.firstOrNull { it.name == existingForDay?.focusRating } ?: FocusRating.GOOD
        )
    }
    var dsaTimeRating by remember(selectedDateKey, existingForDay?.id) {
        mutableStateOf(
            DsaTimeRating.entries.firstOrNull { it.name == existingForDay?.dsaTimeEnough } ?: DsaTimeRating.YES
        )
    }

    val plannedCount = dayActivities.size
    val completedCount = dayActivities.count { it.statusEnum == ActivityStatus.COMPLETED }
    val focusMinutes = dayActivities.sumOf { it.actualMinutes }
    val distractionMinutes = dayDistractions.sumOf { it.durationMinutes }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = p.lavenderAccent,
        unfocusedBorderColor = p.cardBorder,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    )

    val previewMoonPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_evening_moon)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Calm Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("daily_review_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = p.textPrimary,
                        )
                    }
                    LotusLogo(size = 36.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Let's reflect on today 🌙",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = p.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = formatReadableDate(selectedDateKey),
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary,
                        )
                    }
                }
            }

            // Evening Moon Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = p.lavender,
                    border = BorderStroke(1.dp, p.lavenderAccent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.height(148.dp)) {
                        AsyncImage(
                            model = R.drawable.img_evening_moon,
                            contentDescription = "Calm pastel evening moon illustration",
                            placeholder = previewMoonPainter,
                            error = previewMoonPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xCC211B2E),
                                            Color(0x66211B2E),
                                            Color(0x1A211B2E),
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PillTag(
                                text = "Evening Reflection",
                                backgroundColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White,
                            )
                            Text(
                                text = "Pause, appreciate your effort,\nand plan gently for tomorrow.",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            // 4 Compact Summary Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PastelStatCard(
                            title = "Planned",
                            value = plannedCount.toString(),
                            subtitle = "Scheduled items",
                            backgroundColor = p.pink,
                            accentColor = p.pinkAccent,
                            icon = Icons.Rounded.CalendarMonth,
                            modifier = Modifier.weight(1f),
                        )
                        PastelStatCard(
                            title = "Completed",
                            value = completedCount.toString(),
                            subtitle = if (plannedCount > 0) "${(completedCount * 100) / plannedCount}% done" else "No items yet",
                            backgroundColor = p.green,
                            accentColor = p.greenAccent,
                            icon = Icons.Rounded.CheckCircle,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PastelStatCard(
                            title = "Focus time",
                            value = formatDuration(focusMinutes),
                            subtitle = "Recorded today",
                            backgroundColor = p.lavender,
                            accentColor = p.lavenderAccent,
                            icon = Icons.Rounded.Timer,
                            modifier = Modifier.weight(1f),
                        )
                        PastelStatCard(
                            title = "Distractions",
                            value = formatDuration(distractionMinutes),
                            subtitle = "${dayDistractions.size} logged",
                            backgroundColor = p.peach,
                            accentColor = p.peachAccent,
                            icon = Icons.Rounded.Coffee,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Reflection Questions
            item {
                FocusMitraCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "How did today feel?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = p.textPrimary,
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Focus rating",
                                style = MaterialTheme.typography.labelLarge,
                                color = p.textSecondary,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FocusRating.entries.forEach { rating ->
                                    val selected = rating == focusRating
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) p.lavender else MaterialTheme.colorScheme.surfaceVariant)
                                            .border(
                                                width = 1.dp,
                                                color = if (selected) p.lavenderAccent else p.cardBorder,
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                            .clickable { focusRating = rating }
                                            .testTag("focus_rating_${rating.name.lowercase()}")
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = rating.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            color = if (selected) p.lavenderAccent else p.textPrimary,
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Did you get enough time for DSA / core study?",
                                style = MaterialTheme.typography.labelLarge,
                                color = p.textSecondary,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DsaTimeRating.entries.forEach { option ->
                                    val selected = option == dsaTimeRating
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) p.pink else MaterialTheme.colorScheme.surfaceVariant)
                                            .border(
                                                width = 1.dp,
                                                color = if (selected) p.pinkAccent else p.cardBorder,
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                            .clickable { dsaTimeRating = option }
                                            .testTag("dsa_rating_${option.name.lowercase()}")
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            color = if (selected) p.pinkAccent else p.textPrimary,
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = completedText,
                            onValueChange = { completedText = it },
                            label = { Text("What went well or got completed?") },
                            placeholder = { Text("e.g., Finished Hashing lecture and solved 2 problems") },
                            minLines = 2,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("review_completed_input"),
                        )

                        OutlinedTextField(
                            value = difficultText,
                            onValueChange = { difficultText = it },
                            label = { Text("What felt difficult today?") },
                            placeholder = { Text("e.g., Collision resolution examples took extra effort") },
                            minLines = 2,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("review_difficult_input"),
                        )

                        OutlinedTextField(
                            value = postponedText,
                            onValueChange = { postponedText = it },
                            label = { Text("If anything was postponed, why? (optional)") },
                            placeholder = { Text("e.g., Long college commute and low energy") },
                            minLines = 2,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("review_postponed_input"),
                        )

                        OutlinedTextField(
                            value = improveText,
                            onValueChange = { improveText = it },
                            label = { Text("One small thing to improve tomorrow") },
                            placeholder = { Text("e.g., Start coding practice 20 minutes earlier") },
                            minLines = 2,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("review_improve_input"),
                        )

                        val buildReview: () -> DailyReviewRecord = {
                            DailyReviewRecord(
                                id = existingForDay?.id.orEmpty(),
                                dateKey = selectedDateKey,
                                completedReflection = completedText.trim(),
                                difficultReflection = difficultText.trim(),
                                postponedReason = postponedText.trim(),
                                focusRating = focusRating.name,
                                dsaTimeEnough = dsaTimeRating.name,
                                improveTomorrow = improveText.trim(),
                                aiSummary = existingForDay?.aiSummary.orEmpty(),
                                aiTomorrowSuggestions = existingForDay?.aiTomorrowSuggestions.orEmpty(),
                                aiGenerated = existingForDay?.aiGenerated ?: false,
                            )
                        }

                        GradientPrimaryButton(
                            text = if (aiState is UiState.Loading) "Reflecting..." else "Generate AI Conclusion ✨",
                            onClick = { onSave(buildReview(), true) },
                            enabled = aiState !is UiState.Loading,
                            icon = Icons.Rounded.AutoAwesome,
                            testTag = "generate_ai_review_button",
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedButton(
                            onClick = { onSave(buildReview(), false) },
                            enabled = aiState !is UiState.Loading,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, p.cardBorder),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_review_without_ai_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                tint = p.textPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Save Without AI",
                                color = p.textPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // AI Conclusion Output
            if (aiState != null) {
                item {
                    when (aiState) {
                        UiState.Loading -> {
                            FocusMitraCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = p.lavender,
                                borderColor = p.lavenderAccent.copy(alpha = 0.28f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.5.dp,
                                        color = p.lavenderAccent,
                                    )
                                    Text(
                                        text = "Crafting your warm evening summary...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = p.textPrimary,
                                    )
                                }
                            }
                        }

                        is UiState.Error -> {
                            FocusMitraCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = p.peach,
                                borderColor = p.peachAccent.copy(alpha = 0.35f),
                            ) {
                                Text(
                                    text = "Couldn't generate AI summary",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = p.peachAccent,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = aiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textPrimary,
                                )
                            }
                        }

                        is UiState.Success -> {
                            AiConclusionCard(
                                summary = aiState.data.summary,
                                suggestions = aiState.data.tomorrowSuggestions,
                            )
                        }
                    }
                }
            } else if (existingForDay != null && existingForDay.aiSummary.isNotBlank()) {
                item {
                    AiConclusionCard(
                        summary = existingForDay.aiSummary,
                        suggestions = existingForDay.aiTomorrowSuggestions,
                    )
                }
            }

            // Warm Motivation Card
            item {
                FocusMitraCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = p.yellow,
                    borderColor = p.yellowAccent.copy(alpha = 0.3f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "Motivation",
                                tint = p.yellowAccent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = "Progress isn't about perfect days. It's about showing up again.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = p.textPrimary,
                        )
                    }
                }
            }

            // Previous Review History
            if (reviews.isNotEmpty()) {
                item {
                    Text(
                        text = "Previous Reflections",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = p.textPrimary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(reviews.take(10), key = { it.id.ifBlank { it.dateKey } }) { item ->
                    FocusMitraCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NightlightRound,
                                        contentDescription = null,
                                        tint = p.lavenderAccent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = formatReadableDate(item.dateKey),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = p.textPrimary,
                                    )
                                }
                                PillTag(
                                    text = FocusRating.entries.firstOrNull { it.name == item.focusRating }?.label ?: item.focusRating,
                                    backgroundColor = p.lavender,
                                    contentColor = p.lavenderAccent,
                                )
                            }
                            if (item.aiSummary.isNotBlank()) {
                                Text(
                                    text = item.aiSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textSecondary,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else if (item.completedReflection.isNotBlank()) {
                                Text(
                                    text = item.completedReflection,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textSecondary,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun AiConclusionCard(
    summary: String,
    suggestions: List<String>,
) {
    val p = FocusMitraTokens.palette
    FocusMitraCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = p.lavender,
        borderColor = p.lavenderAccent.copy(alpha = 0.3f),
        cornerRadius = 22.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "AI summary",
                    tint = p.lavenderAccent,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "AI Evening Conclusion",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.textPrimary,
                )
            }
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = p.textPrimary,
            )
            if (suggestions.isNotEmpty()) {
                Text(
                    text = "Gentle ideas for tomorrow",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = p.lavenderAccent,
                )
                suggestions.forEach { tip ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = p.greenAccent,
                            modifier = Modifier.padding(top = 2.dp).size(16.dp),
                        )
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textPrimary,
                        )
                    }
                }
            }
        }
    }
}
