package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.ui.components.FocusMitraCard
import com.example.ui.components.LotusLogo
import com.example.ui.theme.FocusMitraTokens

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Defer silent auto sign-in until after the first frame completes window sync
    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(250L)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { /* Stay on sign-in screen for interactive flow */ },
            scope = scope,
        )
    }

    val p = FocusMitraTokens.palette
    val backdropBrush = Brush.verticalGradient(
        colors = listOf(
            p.lavender.copy(alpha = if (p.isDark) 0.45f else 0.72f),
            p.pink.copy(alpha = if (p.isDark) 0.35f else 0.55f),
            MaterialTheme.colorScheme.background,
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        val isWide = maxWidth >= 860.dp
        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                AuthHeroPane(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                )
                Box(
                    modifier = Modifier.weight(0.9f),
                    contentAlignment = Alignment.Center,
                ) {
                    AuthSignInCard(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onSignInClick = {
                            isLoading = true
                            errorMessage = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        modifier = Modifier.widthIn(max = 440.dp),
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                LotusLogo(size = 76.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "FocusMitra",
                        style = MaterialTheme.typography.displaySmall,
                        color = p.textPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Your day. Your goals. Your progress.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = p.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }

                val bannerPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_signin_banner) else null
                AsyncImage(
                    model = R.drawable.img_signin_banner,
                    contentDescription = "Pastel organised planner illustration",
                    placeholder = bannerPreview,
                    error = bannerPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(22.dp))
                )

                AuthSignInCard(
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onSignInClick = {
                        isLoading = true
                        errorMessage = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Make every day count, one little step at a time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun AuthHeroPane(modifier: Modifier = Modifier) {
    val p = FocusMitraTokens.palette
    val bannerPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_signin_banner) else null
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(p.lavender, p.pink)
                )
            )
            .padding(36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LotusLogo(size = 72.dp)
            Column {
                Text(
                    text = "FocusMitra",
                    style = MaterialTheme.typography.displaySmall,
                    color = p.textPrimary,
                )
                Text(
                    text = "Your day. Your goals. Your progress.",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textSecondary,
                )
            }
        }
        Spacer(Modifier.height(28.dp))
        AsyncImage(
            model = R.drawable.img_signin_banner,
            contentDescription = "Organised daily planner and pastel clouds",
            placeholder = bannerPreview,
            error = bannerPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(24.dp))
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Make every day count, one little step at a time.",
            style = MaterialTheme.typography.titleLarge,
            color = p.textPrimary,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            HighlightFeatureChip(Icons.Rounded.AutoAwesome, "AI Daily Planner")
            HighlightFeatureChip(Icons.Rounded.Schedule, "24-Hour Timeline")
            HighlightFeatureChip(Icons.Rounded.CalendarMonth, "Study Journal")
        }
    }
}

@Composable
private fun HighlightFeatureChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
) {
    val p = FocusMitraTokens.palette
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, tint = p.lavenderAccent, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = p.textPrimary)
        }
    }
}

@Composable
private fun AuthSignInCard(
    isLoading: Boolean,
    errorMessage: String?,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = FocusMitraTokens.palette
    FocusMitraCard(
        modifier = modifier,
        cornerRadius = 24.dp,
    ) {
        Text(
            text = "Welcome back! \uD83C\uDF37",
            style = MaterialTheme.typography.headlineMedium,
            color = p.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Your little space for big dreams.",
            style = MaterialTheme.typography.bodyLarge,
            color = p.textSecondary,
        )
        Spacer(Modifier.height(18.dp))

        // Concise bullet value list
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AuthFeatureRow(Icons.Rounded.AutoAwesome, "Plan realistically with your Personal AI Planner", p.lavenderAccent)
            AuthFeatureRow(Icons.Rounded.CheckCircle, "Sync your 24-hour day, focus timer & study notes", p.greenAccent)
            AuthFeatureRow(Icons.Rounded.Lock, "Private cloud sync secured with Google Sign-In", p.pinkAccent)
        }

        Spacer(Modifier.height(22.dp))

        if (!errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                shape = RoundedCornerShape(14.dp),
                color = p.peach,
                border = BorderStroke(1.dp, p.peachAccent.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textPrimary,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // Primary Google Sign-In Button with FocusMitra gradient styling
        val gradient = Brush.horizontalGradient(
            colors = if (p.isDark) {
                listOf(Color(0xFF7D5EB5), Color(0xFFA95B87))
            } else {
                listOf(Color(0xFF9E7CE6), Color(0xFFE88FB8))
            }
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("google_sign_in_button")
                .clip(RoundedCornerShape(16.dp))
                .background(gradient)
                .clickable(enabled = !isLoading, onClick = onSignInClick),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        modifier = Modifier.size(26.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "G",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF4285F4),
                                )
                            )
                        }
                    }
                    Text(
                        text = "Continue with Google",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Only you can access your routines, schedules, and evening reflections. No schedules are ever approved automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = p.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AuthFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = FocusMitraTokens.palette.textPrimary)
    }
}
