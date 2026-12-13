package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.data.GameModule
import com.example.data.TimerInterval
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import kotlinx.coroutines.delay
import java.security.SecureRandom

data class InstantTapPrediction(
    val game: GameModule,
    val digit: Int,
    val outcome: String,
    val colorLabel: String,
    val periodCode: String,
    val interval: TimerInterval,
    val rollNonce: Int
)

private val instantPredictionRng = SecureRandom()

fun generateInstantPrediction(
    game: GameModule,
    periodCode: String,
    interval: TimerInterval,
    nonce: Int
): InstantTapPrediction {
    val digit = instantPredictionRng.nextInt(10)
    val outcome = if (digit >= 5) "BIG" else "SMALL"
    val colorLabel = when (digit) {
        0 -> "RED + VIOLET"
        5 -> "GREEN + VIOLET"
        1, 3, 7, 9 -> "GREEN"
        else -> "RED"
    }
    return InstantTapPrediction(
        game = game,
        digit = digit,
        outcome = outcome,
        colorLabel = colorLabel,
        periodCode = periodCode,
        interval = interval,
        rollNonce = nonce
    )
}

private fun orbAccentColor(digit: Int): Color = when (digit) {
    0, 2, 4, 6, 8 -> NeonRed
    else -> NeonGreen
}

@Composable
fun InstantPredictionResultDialog(
    prediction: InstantTapPrediction,
    onGenerateNext: (TimerInterval) -> Unit,
    onOpenFullPanel: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedInterval by remember(prediction.game.id) { mutableStateOf(prediction.interval) }
    val periodState = rememberDemoPeriodState(selectedInterval)
    var scanning by remember(prediction.rollNonce, prediction.game.id) { mutableStateOf(true) }

    LaunchedEffect(prediction.rollNonce, prediction.game.id) {
        scanning = true
        delay(260L)
        scanning = false
    }

    val orbColor = orbAccentColor(prediction.digit)
    val bigSmallAccent = if (prediction.outcome == "BIG") NeonGreen else NeonPurple
    val isViolet = prediction.digit == 0 || prediction.digit == 5

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            securePolicy = SecureFlagPolicy.Inherit
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Glass3DCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .testTag("instant_prediction_result_dialog"),
                accentColor = prediction.game.accentColor,
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header with Game Logo, Name & Close button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            UniqueGameEmblem(
                                game = prediction.game,
                                modifier = Modifier.size(52.dp)
                            )
                            Column {
                                Text(
                                    text = prediction.game.displayName.uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = HyperCyan
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BlinkingApiOnlineBadge(online = true, compact = true)
                                }
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("instant_result_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Result",
                                tint = TextSecondary
                            )
                        }
                    }

                    // Timer Selector Row (30S / 1 MIN / 2 MIN)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimerInterval.entries.forEach { interval ->
                            val active = interval == selectedInterval
                            Surface(
                                onClick = {
                                    selectedInterval = interval
                                    onGenerateNext(interval)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) NeonBlue.copy(alpha = 0.24f) else VoidDeep.copy(alpha = 0.85f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (active) HyperCyan else GlassOutline.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = interval.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) HyperCyan else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Live Period & Countdown Bar
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VoidDeep.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, GlassOutline.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "PERIOD NUMBER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Text(
                                    text = periodState.currentPeriodId,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NeonBlue.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = periodState.formattedCountdown,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = HyperCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Instant Result Reveal Stage
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianBlack.copy(alpha = 0.9f),
                        border = BorderStroke(1.4.dp, bigSmallAccent.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AnimatedContent(
                            targetState = scanning to prediction.rollNonce,
                            transitionSpec = {
                                (fadeIn(tween(200)) + scaleIn(initialScale = 0.9f, animationSpec = tween(220)))
                                    .togetherWith(fadeOut(tween(140)))
                            },
                            label = "instant_result_stage"
                        ) { (isScanning, _) ->
                            if (isScanning) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = HyperCyan,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = "ANALYZING ${prediction.game.displayName.uppercase()}...",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = HyperCyan
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp, horizontal = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "PREDICTION RESULT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextMuted
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        // 3D Glowing Number Orb
                                        Box(
                                            modifier = Modifier
                                                .size(92.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.radialGradient(
                                                        colors = listOf(
                                                            orbColor.copy(alpha = 0.35f),
                                                            if (isViolet) NeonPurple.copy(alpha = 0.25f) else VoidDeep
                                                        )
                                                    )
                                                )
                                                .border(
                                                    width = 2.5.dp,
                                                    brush = Brush.linearGradient(
                                                        if (isViolet) listOf(orbColor, NeonPurple) else listOf(orbColor, HyperCyan)
                                                    ),
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = prediction.digit.toString(),
                                                style = MaterialTheme.typography.displayLarge.copy(
                                                    fontSize = 44.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.testTag("instant_result_digit")
                                            )
                                        }

                                        // BIG / SMALL + Color Badges
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = bigSmallAccent.copy(alpha = 0.22f),
                                                border = BorderStroke(1.8.dp, bigSmallAccent)
                                            ) {
                                                Text(
                                                    text = prediction.outcome,
                                                    style = MaterialTheme.typography.headlineMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    color = bigSmallAccent,
                                                    modifier = Modifier
                                                        .padding(horizontal = 22.dp, vertical = 8.dp)
                                                        .testTag("instant_result_big_small")
                                                )
                                            }

                                            StatusBadgePill(
                                                label = prediction.colorLabel,
                                                color = if (isViolet) NeonPurple else orbColor,
                                                pulsing = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Action Buttons: NEXT RESULT + FULL PANEL
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonButton3D(
                            text = "NEXT RESULT",
                            icon = Icons.Default.Bolt,
                            accentColor = NeonGreen,
                            onClick = { onGenerateNext(selectedInterval) },
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("instant_result_next_button")
                        )
                        NeonButton3D(
                            text = "FULL PANEL",
                            icon = Icons.Default.OpenInNew,
                            filled = false,
                            accentColor = HyperCyan,
                            onClick = onOpenFullPanel,
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("instant_result_full_panel_button")
                        )
                    }

                    Text(
                        text = "Simulated random engine • Saved automatically to Round History",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
