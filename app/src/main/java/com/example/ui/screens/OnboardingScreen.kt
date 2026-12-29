package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.LotusLogo
import com.example.ui.theme.FocusMitraTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    onComplete: (UserProfile) -> Unit,
    onSkip: () -> Unit,
) {
    val p = FocusMitraTokens.palette
    var step by remember { mutableIntStateOf(0) }
    var fullName by remember { mutableStateOf(initialProfile.fullName) }
    var email by remember { mutableStateOf(initialProfile.email) }
    var college by remember { mutableStateOf(initialProfile.college) }
    var educationLevel by remember { mutableStateOf(initialProfile.educationLevel.ifBlank { "Undergraduate" }) }
    var wakeTime by remember { mutableStateOf(initialProfile.wakeTime) }
    var sleepTime by remember { mutableStateOf(initialProfile.sleepTime) }
    var collegeStart by remember { mutableStateOf(initialProfile.collegeStart) }
    var collegeEnd by remember { mutableStateOf(initialProfile.collegeEnd) }
    var commuteMinutes by remember { mutableStateOf(initialProfile.commuteMinutes.toString()) }
    var mealTimes by remember { mutableStateOf(initialProfile.mealTimes) }
    var selectedGoals by remember { mutableStateOf(initialProfile.goals.toSet()) }
    var focusMins by remember { mutableIntStateOf(initialProfile.focusDurationMinutes) }
    var breakMins by remember { mutableIntStateOf(initialProfile.breakDurationMinutes) }
    var reviewTime by remember { mutableStateOf(initialProfile.dailyReviewTime) }

    val totalSteps = 5
    val goalOptions = listOf(
        "Academics" to Icons.Rounded.Book,
        "DSA and coding" to Icons.Rounded.Code,
        "Placements" to Icons.Rounded.WorkOutline,
        "Projects" to Icons.Rounded.Laptop,
        "Internships" to Icons.Rounded.RocketLaunch,
        "Personal growth" to Icons.Rounded.Favorite,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        p.lavender.copy(alpha = if (p.isDark) 0.28f else 0.48f),
                        MaterialTheme.colorScheme.background,
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LotusLogo(size = 40.dp)
                Column {
                    Text("FocusMitra", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    Text("Step ${step + 1} of $totalSteps", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                }
            }
            TextButton(onClick = onSkip, modifier = Modifier.testTag("onboarding_skip_button")) {
                Text("Skip for now", color = p.lavenderAccent)
            }
        }

        Spacer(Modifier.height(18.dp))

        FocusMitraCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp),
            cornerRadius = 24.dp,
        ) {
            when (step) {
                0 -> {
                    Text("Let's get to know you! \uD83C\uDF37", style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Personalize your planning assistant and greetings.", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Your name") },
                        leadingIcon = { Icon(Icons.Rounded.AccountCircle, null) },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Rounded.Mail, null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = college,
                        onValueChange = { college = it },
                        label = { Text("College or workplace") },
                        leadingIcon = { Icon(Icons.Rounded.School, null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = educationLevel,
                        onValueChange = { educationLevel = it },
                        label = { Text("Education level") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                    )
                }

                1 -> {
                    Text("When does your day begin?", style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Your AI planner respects sleep, college, commute, and meals.", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RoutineField("Wake-up", wakeTime, Icons.Rounded.WbSunny, Modifier.weight(1f)) { wakeTime = it }
                        RoutineField("Sleep", sleepTime, Icons.Rounded.NightlightRound, Modifier.weight(1f)) { sleepTime = it }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RoutineField("College start", collegeStart, Icons.Rounded.School, Modifier.weight(1f)) { collegeStart = it }
                        RoutineField("College end", collegeEnd, Icons.Rounded.School, Modifier.weight(1f)) { collegeEnd = it }
                    }
                    Spacer(Modifier.height(12.dp))
                    RoutineField("Commute (minutes)", commuteMinutes, Icons.Rounded.DirectionsBus, Modifier.fillMaxWidth()) { commuteMinutes = it }
                    Spacer(Modifier.height(12.dp))
                    RoutineField("Meal timings", mealTimes, Icons.Rounded.Restaurant, Modifier.fillMaxWidth()) { mealTimes = it }
                }

                2 -> {
                    Text("What are you working towards?", style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Choose all goals that matter most to you right now.", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                    Spacer(Modifier.height(16.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        goalOptions.forEach { (label, icon) ->
                            val selected = label in selectedGoals
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) p.pink else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (selected) p.pinkAccent else p.cardBorder),
                                modifier = Modifier.clickable {
                                    selectedGoals = if (selected) selectedGoals - label else selectedGoals + label
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(icon, null, tint = if (selected) p.pinkAccent else p.textSecondary, modifier = Modifier.size(18.dp))
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = p.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }

                3 -> {
                    Text("Focus & break rhythm", style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Set a sustainable study pace you actually enjoy.", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                    Spacer(Modifier.height(18.dp))
                    Text("Preferred focus duration", style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(25, 45, 60, 90).forEach { mins ->
                            FilterChip(
                                selected = focusMins == mins,
                                onClick = { focusMins = mins },
                                label = { Text("${mins} min") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = p.lavender),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Preferred break duration", style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 20).forEach { mins ->
                            FilterChip(
                                selected = breakMins == mins,
                                onClick = { breakMins = mins },
                                label = { Text("${mins} min") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = p.peach),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = reviewTime,
                        onValueChange = { reviewTime = it },
                        label = { Text("Evening daily review time (24h HH:mm)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                    )
                }

                4 -> {
                    Text("Connect your calendar", style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Optional Google Calendar sync keeps existing commitments conflict-free.", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                    Spacer(Modifier.height(18.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = p.blue,
                        border = BorderStroke(1.dp, p.blueAccent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, null, tint = p.blueAccent, modifier = Modifier.size(24.dp))
                                Text("Google Calendar Integration", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                            }
                            Text(
                                "FocusMitra will never write or auto-publish events without your explicit approval. OAuth calendar sync is not yet connected in this build and can be enabled later from Profile & Settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = p.textPrimary,
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = p.green,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Ready to launch, ${fullName.ifBlank { "friend" }}!", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.textPrimary)
                            Text("Routine: $wakeTime – $sleepTime · Goals: ${selectedGoals.size} selected · Focus: ${focusMins}m / ${breakMins}m", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Progress dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(totalSteps) { index ->
                    val active = index == step
                    val done = index < step
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    active -> p.lavenderAccent
                                    done -> p.greenAccent
                                    else -> p.cardBorder
                                }
                            )
                            .size(width = if (active) 24.dp else 8.dp, height = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.ArrowBack, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Back")
                    }
                }
                GradientPrimaryButton(
                    text = if (step == totalSteps - 1) "Start My Day" else "Continue",
                    icon = if (step == totalSteps - 1) null else Icons.Rounded.ArrowForward,
                    onClick = {
                        if (step < totalSteps - 1) {
                            step += 1
                        } else {
                            onComplete(
                                initialProfile.copy(
                                    fullName = fullName.trim().ifBlank { initialProfile.fullName },
                                    email = email.trim(),
                                    college = college.trim(),
                                    educationLevel = educationLevel.trim(),
                                    wakeTime = wakeTime.trim().ifBlank { "06:30" },
                                    sleepTime = sleepTime.trim().ifBlank { "23:00" },
                                    collegeStart = collegeStart.trim(),
                                    collegeEnd = collegeEnd.trim(),
                                    commuteMinutes = commuteMinutes.toIntOrNull()?.coerceIn(0, 360) ?: 30,
                                    mealTimes = mealTimes.trim(),
                                    goals = selectedGoals.toList(),
                                    focusDurationMinutes = focusMins,
                                    breakDurationMinutes = breakMins,
                                    dailyReviewTime = reviewTime.trim().ifBlank { "21:30" },
                                    onboardingDone = true,
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "onboarding_next_button",
                )
            }
        }
    }
}

@Composable
private fun RoutineField(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, modifier = Modifier.size(18.dp)) },
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
    )
}
