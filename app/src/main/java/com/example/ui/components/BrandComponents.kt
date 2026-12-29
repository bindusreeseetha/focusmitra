package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityStatus
import com.example.data.model.MainNavTab
import com.example.data.model.formatReadableDate
import com.example.ui.theme.FocusMitraTokens
import com.example.ui.theme.ThemeMode

@Composable
fun LotusLogo(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_lotus_logo) else null
    AsyncImage(
        model = R.drawable.img_lotus_logo,
        contentDescription = "FocusMitra lotus logo",
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, FocusMitraTokens.palette.lavender, CircleShape)
    )
}

@Composable
fun FocusMitraCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = FocusMitraTokens.palette.cardBorder,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(elevation = if (FocusMitraTokens.palette.isDark) 0.dp else 2.dp, shape = shape, clip = false)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "gradient_primary_button",
) {
    val palette = FocusMitraTokens.palette
    val gradient = Brush.horizontalGradient(
        colors = if (palette.isDark) {
            listOf(Color(0xFF7D5EB5), Color(0xFFA95B87))
        } else {
            listOf(Color(0xFF9E7CE6), Color(0xFFE88FB8))
        }
    )
    Box(
        modifier = modifier
            .testTag(testTag)
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) gradient else Brush.horizontalGradient(listOf(palette.cardBorder, palette.cardBorder)))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (enabled) Color.White else palette.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun PastelStatCard(
    title: String,
    value: String,
    subtitle: String,
    backgroundColor: Color,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusMitraTokens.palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = FocusMitraTokens.palette.textPrimary,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = FocusMitraTokens.palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun PillTag(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun categoryColors(category: ActivityCategory, status: ActivityStatus? = null): Pair<Color, Color> {
    val p = FocusMitraTokens.palette
    if (status == ActivityStatus.COMPLETED) return p.green to p.greenAccent
    return when (category) {
        ActivityCategory.STUDY, ActivityCategory.DSA, ActivityCategory.ASSIGNMENT -> p.pink to p.pinkAccent
        ActivityCategory.CODING, ActivityCategory.PROJECT, ActivityCategory.REVISION, ActivityCategory.PLANNING -> p.lavender to p.lavenderAccent
        ActivityCategory.COLLEGE, ActivityCategory.COMMUTE -> p.blue to p.blueAccent
        ActivityCategory.BREAK, ActivityCategory.MEAL -> p.peach to p.peachAccent
        ActivityCategory.SLEEP -> p.lavender.copy(alpha = 0.72f) to p.lavenderAccent
        ActivityCategory.EXERCISE -> p.green to p.greenAccent
        ActivityCategory.PERSONAL, ActivityCategory.FREE_TIME -> p.yellow to p.yellowAccent
        ActivityCategory.OTHER -> p.lavender to p.lavenderAccent
    }
}

fun categoryIcon(category: ActivityCategory): ImageVector = when (category) {
    ActivityCategory.STUDY -> Icons.Rounded.Book
    ActivityCategory.DSA -> Icons.Rounded.Code
    ActivityCategory.CODING -> Icons.Rounded.Terminal
    ActivityCategory.PROJECT -> Icons.Rounded.Laptop
    ActivityCategory.REVISION -> Icons.Rounded.Repeat
    ActivityCategory.COLLEGE -> Icons.Rounded.School
    ActivityCategory.COMMUTE -> Icons.Rounded.DirectionsBus
    ActivityCategory.MEAL -> Icons.Rounded.Restaurant
    ActivityCategory.BREAK -> Icons.Rounded.Coffee
    ActivityCategory.SLEEP -> Icons.Rounded.NightlightRound
    ActivityCategory.PERSONAL -> Icons.Rounded.Favorite
    ActivityCategory.EXERCISE -> Icons.Rounded.FitnessCenter
    ActivityCategory.ASSIGNMENT -> Icons.Rounded.EditNote
    ActivityCategory.FREE_TIME -> Icons.Rounded.WbSunny
    ActivityCategory.PLANNING -> Icons.Rounded.AutoAwesome
    ActivityCategory.OTHER -> Icons.Rounded.Schedule
}

fun navIcon(tab: MainNavTab, active: Boolean): ImageVector = when (tab) {
    MainNavTab.HOME -> if (active) Icons.Rounded.Home else Icons.Outlined.Home
    MainNavTab.MY_DAY -> if (active) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarToday
    MainNavTab.STUDY_PLANNER -> if (active) Icons.Rounded.Book else Icons.Outlined.Book
    MainNavTab.ANALYTICS -> if (active) Icons.Rounded.ShowChart else Icons.Outlined.Analytics
    MainNavTab.PROFILE -> if (active) Icons.Rounded.Person else Icons.Outlined.PersonOutline
}

@Composable
fun ResponsiveAppShell(
    activeTab: MainNavTab,
    selectedDateKey: String,
    userName: String,
    themeMode: ThemeMode,
    onSelectTab: (MainNavTab) -> Unit,
    onToggleTheme: () -> Unit,
    onNotificationClick: () -> Unit,
    onAvatarClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val p = FocusMitraTokens.palette
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 840.dp
        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Desktop / Tablet 250dp Sidebar
                Surface(
                    modifier = Modifier
                        .width(250.dp)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, p.cardBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            LotusLogo(size = 42.dp)
                            Column {
                                Text(
                                    text = "FocusMitra",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = p.textPrimary,
                                )
                                Text(
                                    text = "Your day. Your goals.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textSecondary,
                                )
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        MainNavTab.entries.forEach { tab ->
                            val active = tab == activeTab
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("nav_${tab.name.lowercase()}")
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) p.lavender else Color.Transparent)
                                    .clickable { onSelectTab(tab) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = navIcon(tab, active),
                                    contentDescription = tab.label,
                                    tint = if (active) p.lavenderAccent else p.textSecondary,
                                    modifier = Modifier.size(21.dp),
                                )
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (active) p.textPrimary else p.textSecondary,
                                    modifier = Modifier.weight(1f),
                                )
                                if (active) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(p.pinkAccent)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        HorizontalDivider(color = p.cardBorder)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onToggleTheme)
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = if (p.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = "Switch theme",
                                    tint = p.lavenderAccent,
                                    modifier = Modifier.size(19.dp),
                                )
                                Text(
                                    text = if (p.isDark) "Dark mode" else "Light mode",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = p.textPrimary,
                                )
                            }
                            PillTag(
                                text = "Switch",
                                backgroundColor = p.lavender,
                                contentColor = p.lavenderAccent,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onAvatarClick)
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            UserInitialAvatar(name = userName, size = 34.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = userName.ifBlank { "Student" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = p.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Personal Space",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textSecondary,
                                )
                            }
                        }
                    }
                }

                // Main Content Area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    ShellTopHeader(
                        selectedDateKey = selectedDateKey,
                        userName = userName,
                        isWide = true,
                        onToggleTheme = onToggleTheme,
                        onNotificationClick = onNotificationClick,
                        onAvatarClick = onAvatarClick,
                    )
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        content()
                    }
                }
            }
        } else {
            // Mobile Compact Shell with sticky 72dp bottom navigation
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    ShellTopHeader(
                        selectedDateKey = selectedDateKey,
                        userName = userName,
                        isWide = false,
                        onToggleTheme = onToggleTheme,
                        onNotificationClick = onNotificationClick,
                        onAvatarClick = onAvatarClick,
                    )
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        content()
                    }
                }
                // Sticky Bottom Navigation (exact 5 labels)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, p.cardBorder),
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .height(72.dp)
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MainNavTab.entries.forEach { tab ->
                            val active = tab == activeTab
                            val shortLabel = when (tab) {
                                MainNavTab.HOME -> "Home"
                                MainNavTab.MY_DAY -> "My Day"
                                MainNavTab.STUDY_PLANNER -> "Study"
                                MainNavTab.ANALYTICS -> "Analytics"
                                MainNavTab.PROFILE -> "Profile"
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("nav_${tab.name.lowercase()}")
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) p.lavender else Color.Transparent)
                                    .clickable { onSelectTab(tab) }
                                    .padding(vertical = 8.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = navIcon(tab, active),
                                    contentDescription = tab.label,
                                    tint = if (active) p.lavenderAccent else p.textSecondary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    color = if (active) p.textPrimary else p.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShellTopHeader(
    selectedDateKey: String,
    userName: String,
    isWide: Boolean,
    onToggleTheme: () -> Unit,
    onNotificationClick: () -> Unit,
    onAvatarClick: () -> Unit,
) {
    val p = FocusMitraTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = if (isWide) 24.dp else 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (!isWide) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LotusLogo(size = 36.dp)
                Column {
                    Text(
                        text = "FocusMitra",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = p.textPrimary,
                    )
                    Text(
                        text = formatReadableDate(selectedDateKey),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = p.lavenderAccent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = formatReadableDate(selectedDateKey),
                    style = MaterialTheme.typography.labelLarge,
                    color = p.textPrimary,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier.testTag("header_notifications_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Notifications",
                    tint = p.textSecondary,
                    modifier = Modifier.size(21.dp),
                )
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("header_theme_button"),
            ) {
                Icon(
                    imageVector = if (p.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = p.lavenderAccent,
                    modifier = Modifier.size(21.dp),
                )
            }
            Box(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onAvatarClick)
                    .testTag("header_avatar_button"),
                contentAlignment = Alignment.Center,
            ) {
                UserInitialAvatar(name = userName, size = 34.dp)
            }
        }
    }
}

@Composable
fun UserInitialAvatar(
    name: String,
    size: Dp = 36.dp,
) {
    val p = FocusMitraTokens.palette
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F"
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(p.lavender, p.pink)
                )
            )
            .border(1.5.dp, p.lavenderAccent.copy(alpha = 0.45f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = p.textPrimary,
        )
    }
}
