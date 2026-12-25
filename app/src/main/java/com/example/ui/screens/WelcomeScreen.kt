package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ConnectUidLedBadge
import com.example.ui.components.ConnectedUserAvatarImage
import com.example.ui.components.Glass3DCard
import com.example.ui.components.JarvisHudBackground
import com.example.ui.components.SkullHologramCore
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    activeKeyCode: String?,
    boundPlayerName: String? = null,
    boundGameUid: String? = null,
    onFinished: () -> Unit
) {
    var showHeadline by remember { mutableStateOf(false) }
    var showKeyVerified by remember { mutableStateOf(false) }
    var showAccessGranted by remember { mutableStateOf(false) }

    val progress = remember { Animatable(0f) }
    val coreScale = remember { Animatable(0.72f) }
    val coreTiltX = remember { Animatable(24f) }

    LaunchedEffect(Unit) {
        coreScale.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        coreTiltX.animateTo(0f, animationSpec = tween(900, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        delay(350)
        showHeadline = true
        delay(550)
        showKeyVerified = true
        delay(500)
        showAccessGranted = true
        progress.animateTo(1f, animationSpec = tween(1600, easing = FastOutSlowInEasing))
        delay(350)
        onFinished()
    }

    JarvisHudBackground(
        modifier = Modifier
            .testTag("welcome_screen")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SkullHologramCore(
                size = 256.dp,
                modifier = Modifier.graphicsLayer {
                    scaleX = coreScale.value
                    scaleY = coreScale.value
                    rotationX = coreTiltX.value
                    cameraDistance = 14f * density
                }
            )

            Spacer(modifier = Modifier.height(28.dp))

            AnimatedVisibility(
                visible = showHeadline,
                enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 2 }
            ) {
                val welcomeHeading = if (!boundPlayerName.isNullOrBlank()) {
                    "WELCOME TO ${boundPlayerName.uppercase()}"
                } else {
                    stringResource(R.string.welcome_title)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ConnectedUserAvatarImage(
                        size = 76.dp,
                        connected = !boundGameUid.isNullOrBlank() || !boundPlayerName.isNullOrBlank(),
                        contentDescription = "Connected User Avatar",
                        modifier = Modifier.testTag("welcome_user_avatar")
                    )
                    Text(
                        text = welcomeHeading,
                        style = MaterialTheme.typography.displayMedium,
                        color = HyperCyan,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("welcome_title_text")
                    )
                    if (!boundGameUid.isNullOrBlank()) {
                        ConnectUidLedBadge(gameUid = boundGameUid, compact = true)
                    }
                    if (!activeKeyCode.isNullOrBlank()) {
                        Text(
                            text = "ACTIVE KEY: $activeKeyCode",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = StatusVerifiedCyan
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedVisibility(
                            visible = showKeyVerified,
                            enter = fadeIn(tween(400)) + scaleIn(tween(400))
                        ) {
                            StatusBadgePill(
                                label = stringResource(R.string.status_key_verified),
                                color = NeonBlue,
                                icon = Icons.Default.CheckCircle,
                                modifier = Modifier.testTag("badge_key_verified")
                            )
                        }

                        AnimatedVisibility(
                            visible = showAccessGranted,
                            enter = fadeIn(tween(400)) + scaleIn(tween(400))
                        ) {
                            StatusBadgePill(
                                label = stringResource(R.string.status_access_granted),
                                color = StatusVerifiedCyan,
                                icon = Icons.Default.VerifiedUser,
                                modifier = Modifier.testTag("badge_access_granted")
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress.value },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = HyperCyan,
                        trackColor = GlassOutline.copy(alpha = 0.5f),
                        strokeCap = StrokeCap.Round
                    )

                    Text(
                        text = "INITIALIZING 3D GAME DASHBOARD...",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}
