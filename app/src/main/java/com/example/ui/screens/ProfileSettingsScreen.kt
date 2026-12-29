package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PillTag
import com.example.ui.components.UserInitialAvatar
import com.example.ui.theme.FocusMitraTokens
import com.example.ui.theme.ThemeMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    profile: UserProfile?,
    fallbackName: String,
    fallbackEmail: String,
    themeMode: ThemeMode,
    activitiesCount: Int,
    reviewsCount: Int,
    onSaveProfile: (UserProfile) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onReopenOnboarding: () -> Unit,
    onExportSummary: (String) -> Unit,
    onSignOut: () -> Unit,
) {
    val p = FocusMitraTokens.palette
    val clipboard = LocalClipboardManager.current

    val base = remember(profile, fallbackName, fallbackEmail) {
        profile ?: UserProfile(fullName = fallbackName, email = fallbackEmail)
    }

    var wakeTime by remember(base.userId, base.wakeTime) { mutableStateOf(base.wakeTime) }
    var sleepTime by remember(base.userId, base.sleepTime) { mutableStateOf(base.sleepTime) }
    var collegeStart by remember(base.userId, base.collegeStart) { mutableStateOf(base.collegeStart) }
    var collegeEnd by remember(base.userId, base.collegeEnd) { mutableStateOf(base.collegeEnd) }
    var commuteText by remember(base.userId, base.commuteMinutes) { mutableStateOf(base.commuteMinutes.toString()) }
    var mealTimes by remember(base.userId, base.mealTimes) { mutableStateOf(base.mealTimes) }
    var personalTime by remember(base.userId, base.personalTime) { mutableStateOf(base.personalTime) }

    var focusMinsText by remember(base.userId, base.focusDurationMinutes) { mutableStateOf(base.focusDurationMinutes.toString()) }
    var breakMinsText by remember(base.userId, base.breakDurationMinutes) { mutableStateOf(base.breakDurationMinutes.toString()) }
    var dailyTargetText by remember(base.userId, base.dailyFocusTargetMinutes) { mutableStateOf(base.dailyFocusTargetMinutes.toString()) }
    var reviewTime by remember(base.userId, base.dailyReviewTime) { mutableStateOf(base.dailyReviewTime) }

    var goals by remember(base.userId, base.goals) { mutableStateOf(base.goals) }
    var newGoalText by remember { mutableStateOf("") }

    var aiApprovalRequired by remember(base.userId, base.aiApprovalRequired) { mutableStateOf(base.aiApprovalRequired) }
    var aiUseHistory by remember(base.userId, base.aiUseHistory) { mutableStateOf(base.aiUseHistory) }
    var remindersEnabled by remember(base.userId, base.remindersEnabled) { mutableStateOf(base.remindersEnabled) }
    var focusCheckInsEnabled by remember(base.userId, base.focusCheckInsEnabled) { mutableStateOf(base.focusCheckInsEnabled) }
    var reviewRemindersEnabled by remember(base.userId, base.reviewRemindersEnabled) { mutableStateOf(base.reviewRemindersEnabled) }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = p.lavenderAccent,
        unfocusedBorderColor = p.cardBorder,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    )

    val buildUpdatedProfile: () -> UserProfile = {
        base.copy(
            wakeTime = wakeTime.trim().ifBlank { "06:30" },
            sleepTime = sleepTime.trim().ifBlank { "23:00" },
            collegeStart = collegeStart.trim().ifBlank { "09:00" },
            collegeEnd = collegeEnd.trim().ifBlank { "16:00" },
            commuteMinutes = commuteText.toIntOrNull()?.coerceIn(0, 240) ?: base.commuteMinutes,
            mealTimes = mealTimes.trim(),
            personalTime = personalTime.trim(),
            goals = goals.ifEmpty { listOf("DSA and coding") },
            focusDurationMinutes = focusMinsText.toIntOrNull()?.coerceIn(10, 180) ?: base.focusDurationMinutes,
            breakDurationMinutes = breakMinsText.toIntOrNull()?.coerceIn(5, 60) ?: base.breakDurationMinutes,
            dailyFocusTargetMinutes = dailyTargetText.toIntOrNull()?.coerceIn(30, 720) ?: base.dailyFocusTargetMinutes,
            dailyReviewTime = reviewTime.trim().ifBlank { "21:30" },
            themeMode = themeMode.name,
            aiApprovalRequired = aiApprovalRequired,
            aiUseHistory = aiUseHistory,
            remindersEnabled = remindersEnabled,
            focusCheckInsEnabled = focusCheckInsEnabled,
            reviewRemindersEnabled = reviewRemindersEnabled,
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "My Space ⚙️",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = p.textPrimary,
                    )
                    Text(
                        text = "Personalize your routine, goals, appearance, and AI preferences.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                    )
                }
            }

            // Profile Gradient Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, p.lavenderAccent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(colors = listOf(p.lavender, p.pink))
                            )
                            .padding(20.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            UserInitialAvatar(name = base.fullName.ifBlank { fallbackName }, size = 60.dp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = base.fullName.ifBlank { fallbackName.ifBlank { "Student" } },
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = p.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = base.email.ifBlank { fallbackEmail },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val academicLine = listOf(base.college, base.branch, base.academicYear)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                if (academicLine.isNotBlank()) {
                                    Text(
                                        text = academicLine,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = p.lavenderAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { showEditProfileDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, p.lavenderAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.height(48.dp).testTag("edit_profile_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit profile",
                                    tint = p.textPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Edit", color = p.textPrimary)
                            }
                        }
                    }
                }
            }

            // Appearance Card (LIGHT / DARK / SYSTEM)
            item {
                FocusMitraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            icon = Icons.Rounded.Palette,
                            title = "Appearance",
                            accent = p.lavenderAccent,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ThemePreviewOption(
                                label = "Light",
                                icon = Icons.Rounded.LightMode,
                                previewBg = Color(0xFFFBF8FC),
                                previewCard = Color(0xFFE8DDF7),
                                selected = themeMode == ThemeMode.LIGHT,
                                onClick = { onSelectTheme(ThemeMode.LIGHT) },
                                testTag = "theme_option_light",
                                modifier = Modifier.weight(1f),
                            )
                            ThemePreviewOption(
                                label = "Dark",
                                icon = Icons.Rounded.DarkMode,
                                previewBg = Color(0xFF191724),
                                previewCard = Color(0xFF39324B),
                                selected = themeMode == ThemeMode.DARK,
                                onClick = { onSelectTheme(ThemeMode.DARK) },
                                testTag = "theme_option_dark",
                                modifier = Modifier.weight(1f),
                            )
                            ThemePreviewOption(
                                label = "System",
                                icon = Icons.Rounded.SettingsBrightness,
                                previewBg = MaterialTheme.colorScheme.surfaceVariant,
                                previewCard = p.pink,
                                selected = themeMode == ThemeMode.SYSTEM,
                                onClick = { onSelectTheme(ThemeMode.SYSTEM) },
                                testTag = "theme_option_system",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Daily Routine & Goals
            item {
                FocusMitraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            icon = Icons.Rounded.Schedule,
                            title = "Daily Routine & Focus Preferences",
                            accent = p.pinkAccent,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = wakeTime,
                                onValueChange = { wakeTime = it },
                                label = { Text("Wake time") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = sleepTime,
                                onValueChange = { sleepTime = it },
                                label = { Text("Sleep time") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = collegeStart,
                                onValueChange = { collegeStart = it },
                                label = { Text("College start") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = collegeEnd,
                                onValueChange = { collegeEnd = it },
                                label = { Text("College end") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        OutlinedTextField(
                            value = commuteText,
                            onValueChange = { commuteText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Commute (minutes each way)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = mealTimes,
                            onValueChange = { mealTimes = it },
                            label = { Text("Meal times") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = personalTime,
                            onValueChange = { personalTime = it },
                            label = { Text("Personal / rest time") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        HorizontalDivider(color = p.cardBorder)

                        Text(
                            text = "Goals",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = p.textPrimary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            goals.forEach { goal ->
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(p.lavender)
                                        .clickable {
                                            if (goals.size > 1) goals = goals - goal
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = goal,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = p.lavenderAccent,
                                    )
                                    if (goals.size > 1) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove $goal",
                                            tint = p.lavenderAccent,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = newGoalText,
                                onValueChange = { newGoalText = it },
                                placeholder = { Text("Add a goal...") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(
                                onClick = {
                                    val trimmed = newGoalText.trim()
                                    if (trimmed.isNotBlank() && trimmed !in goals) {
                                        goals = goals + trimmed
                                        newGoalText = ""
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(52.dp).testTag("add_goal_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add goal", modifier = Modifier.size(18.dp))
                            }
                        }

                        HorizontalDivider(color = p.cardBorder)

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = focusMinsText,
                                onValueChange = { focusMinsText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Focus (m)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = breakMinsText,
                                onValueChange = { breakMinsText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Break (m)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = dailyTargetText,
                                onValueChange = { dailyTargetText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Daily target (m)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = reviewTime,
                                onValueChange = { reviewTime = it },
                                label = { Text("Review time") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        GradientPrimaryButton(
                            text = "Save Changes",
                            onClick = { onSaveProfile(buildUpdatedProfile()) },
                            icon = Icons.Rounded.Save,
                            testTag = "save_settings_button",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // AI Preferences
            item {
                FocusMitraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "AI Preferences",
                            accent = p.lavenderAccent,
                        )
                        TogglePreferenceRow(
                            title = "Require schedule approval",
                            subtitle = "AI proposals always wait for your review before updating My Day.",
                            checked = aiApprovalRequired,
                            onCheckedChange = {
                                aiApprovalRequired = it
                                onSaveProfile(buildUpdatedProfile().copy(aiApprovalRequired = it))
                            },
                            testTag = "toggle_ai_approval",
                        )
                        HorizontalDivider(color = p.cardBorder)
                        TogglePreferenceRow(
                            title = "Use study history for context",
                            subtitle = "Share recent study topics and revision status with the planner.",
                            checked = aiUseHistory,
                            onCheckedChange = {
                                aiUseHistory = it
                                onSaveProfile(buildUpdatedProfile().copy(aiUseHistory = it))
                            },
                            testTag = "toggle_ai_history",
                        )
                    }
                }
            }

            // Notifications
            item {
                FocusMitraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            icon = Icons.Rounded.Notifications,
                            title = "Notifications",
                            accent = p.greenAccent,
                        )
                        TogglePreferenceRow(
                            title = "Activity reminders",
                            subtitle = "Gentle nudges before scheduled blocks begin.",
                            checked = remindersEnabled,
                            onCheckedChange = {
                                remindersEnabled = it
                                onSaveProfile(buildUpdatedProfile().copy(remindersEnabled = it))
                            },
                            testTag = "toggle_reminders",
                        )
                        HorizontalDivider(color = p.cardBorder)
                        TogglePreferenceRow(
                            title = "Focus check-ins",
                            subtitle = "Periodic check-ins while your focus timer is active.",
                            checked = focusCheckInsEnabled,
                            onCheckedChange = {
                                focusCheckInsEnabled = it
                                onSaveProfile(buildUpdatedProfile().copy(focusCheckInsEnabled = it))
                            },
                            testTag = "toggle_focus_checkins",
                        )
                        HorizontalDivider(color = p.cardBorder)
                        TogglePreferenceRow(
                            title = "Evening review reminder",
                            subtitle = "Remind me at $reviewTime to reflect on the day.",
                            checked = reviewRemindersEnabled,
                            onCheckedChange = {
                                reviewRemindersEnabled = it
                                onSaveProfile(buildUpdatedProfile().copy(reviewRemindersEnabled = it))
                            },
                            testTag = "toggle_review_reminders",
                        )
                    }
                }
            }

            // Google Calendar (honest status)
            item {
                FocusMitraCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = p.blue,
                    borderColor = p.blueAccent.copy(alpha = 0.25f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionHeader(
                                icon = Icons.Rounded.CalendarMonth,
                                title = "Google Calendar",
                                accent = p.blueAccent,
                            )
                            PillTag(
                                text = "Not connected",
                                backgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                contentColor = p.blueAccent,
                            )
                        }
                        Text(
                            text = "Google Calendar OAuth sync is not configured in this build. Your schedules stay safely stored inside your FocusMitra account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textPrimary,
                        )
                    }
                }
            }

            // Account Actions
            item {
                FocusMitraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Account",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = p.textPrimary,
                        )
                        OutlinedButton(
                            onClick = onReopenOnboarding,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, p.cardBorder),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reopen_onboarding_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp), tint = p.textPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Re-run Setup Wizard", color = p.textPrimary)
                        }
                        OutlinedButton(
                            onClick = {
                                val summary = buildString {
                                    appendLine("FocusMitra Account Summary")
                                    appendLine("Name: ${base.fullName.ifBlank { fallbackName }}")
                                    appendLine("Email: ${base.email.ifBlank { fallbackEmail }}")
                                    appendLine("Goals: ${goals.joinToString(", ")}")
                                    appendLine("Activities stored: $activitiesCount")
                                    appendLine("Daily reviews stored: $reviewsCount")
                                }
                                clipboard.setText(AnnotatedString(summary))
                                onExportSummary("Copied account summary to clipboard.")
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, p.cardBorder),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_summary_button"),
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp), tint = p.textPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Copy Account Summary", color = p.textPrimary)
                        }
                        OutlinedButton(
                            onClick = { showSignOutDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, p.peachAccent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = p.peachAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Sign Out", color = p.peachAccent)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            initial = base,
            onDismiss = { showEditProfileDialog = false },
            onConfirm = { updated ->
                showEditProfileDialog = false
                onSaveProfile(updated)
            },
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign out of FocusMitra?") },
            text = { Text("Your schedule, study records, and reflections remain safely backed up in your Google account.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button"),
                ) {
                    Text("Sign Out", color = p.peachAccent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    accent: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = FocusMitraTokens.palette.textPrimary,
        )
    }
}

@Composable
private fun ThemePreviewOption(
    label: String,
    icon: ImageVector,
    previewBg: Color,
    previewCard: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    Column(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) p.lavender else MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) p.lavenderAccent else p.cardBorder,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(previewBg)
                .border(1.dp, p.cardBorder, RoundedCornerShape(10.dp))
                .padding(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(previewCard))
                Box(modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(previewCard))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = label, tint = if (selected) p.lavenderAccent else p.textSecondary, modifier = Modifier.size(15.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                color = if (selected) p.lavenderAccent else p.textPrimary,
            )
        }
    }
}

@Composable
private fun TogglePreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val p = FocusMitraTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = p.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = p.lavenderAccent,
            ),
        )
    }
}

@Composable
private fun EditProfileDialog(
    initial: UserProfile,
    onDismiss: () -> Unit,
    onConfirm: (UserProfile) -> Unit,
) {
    var fullName by remember { mutableStateOf(initial.fullName) }
    var college by remember { mutableStateOf(initial.college) }
    var course by remember { mutableStateOf(initial.course) }
    var branch by remember { mutableStateOf(initial.branch) }
    var academicYear by remember { mutableStateOf(initial.academicYear) }
    var semester by remember { mutableStateOf(initial.semester) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(value = college, onValueChange = { college = it }, label = { Text("College / University") }, singleLine = true)
                OutlinedTextField(value = course, onValueChange = { course = it }, label = { Text("Course") }, singleLine = true)
                OutlinedTextField(value = branch, onValueChange = { branch = it }, label = { Text("Branch / Major") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = academicYear, onValueChange = { academicYear = it }, label = { Text("Year") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = semester, onValueChange = { semester = it }, label = { Text("Semester") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        initial.copy(
                            fullName = fullName.trim().ifBlank { initial.fullName },
                            college = college.trim(),
                            course = course.trim(),
                            branch = branch.trim(),
                            academicYear = academicYear.trim(),
                            semester = semester.trim(),
                        )
                    )
                }
            ) {
                Text("Save", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
