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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep

data class InstantTapPrediction(
    val game: GameModule,
    val digit: Int,
    val outcome: String,
    val colorLabel: String,
    val periodCode: String,
    val interval: TimerInterval,
    val rollNonce: Int
)

fun generateInstantPrediction(
    game: GameModule,
    periodCode: String,
    interval: TimerInterval,
    nonce: Int
): InstantTapPrediction {
    val locked = PredictionLockStore.buildDeterministicPrediction(periodCode, interval)
    return InstantTapPrediction(
        game = game,
        digit = locked.digit,
        outcome = locked.outcome,
        colorLabel = locked.colorLabel,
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
    game: GameModule,
    initialInterval: TimerInterval,
    onPredictionLocked: (LockedPeriodPrediction) -> Unit,
    onOpenFullPanel: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedInterval by remember(game.id) { mutableStateOf(initialInterval) }
    val periodState = rememberDemoPeriodState(selectedInterval)
    val scopeKey = "INSTANT:${game.id}:${selectedInterval.name}"
    val lockedPrediction = PredictionLockStore.get(scopeKey, periodState.currentPeriodId)

    var analyzingPeriodId by remember(game.id, selectedInterval) {
        mutableStateOf(
            if (PredictionLockStore.get(scopeKey, DemoPeriodClock.compute(selectedInterval).currentPeriodId) == null) {
                DemoPeriodClock.compute(selectedInterval).currentPeriodId
            } else {
                null
            }
        )
    }

    // Cancel stale analysis if countdown rolled over mid-scan
    LaunchedEffect(periodState.currentPeriodId) {
        if (analyzingPeriodId != null && analyzingPeriodId != periodState.currentPeriodId) {
            analyzingPeriodId = null
        }
    }

    val isAnalyzing = analyzingPeriodId == periodState.currentPeriodId && lockedPrediction == null
    val isLocked = lockedPrediction != null

    val stageAccent = when {
        lockedPrediction != null -> if (lockedPrediction.outcome == "BIG") NeonGreen else NeonPurple
        else -> game.accentColor
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            securePolicy = SecureFlagPolicy.SecureOff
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
                accentColor = game.accentColor,
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                game = game,
                                modifier = Modifier.size(52.dp)
                            )
                            Column {
                                Text(
                                    text = game.displayName.uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = HyperCyan
                                )
                                BlinkingApiOnlineBadge(online = true, compact = true)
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
                                    if (selectedInterval != interval) {
                                        selectedInterval = interval
                                        val nextPeriod = DemoPeriodClock.compute(interval).currentPeriodId
                                        val nextScope = "INSTANT:${game.id}:${interval.name}"
                                        analyzingPeriodId = if (PredictionLockStore.get(nextScope, nextPeriod) == null) {
                                            nextPeriod
                                        } else {
                                            null
                                        }
                                    }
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
                                    text = "LIVE PERIOD",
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

                    // Main Analyzer / Result / Standby Stage
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianBlack.copy(alpha = 0.92f),
                        border = BorderStroke(1.4.dp, stageAccent.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val stageKey = when {
                            isAnalyzing -> "ANALYZING_${periodState.currentPeriodId}"
                            lockedPrediction != null -> "LOCKED_${lockedPrediction.periodId}_${lockedPrediction.digit}"
                            else -> "STANDBY_${periodState.currentPeriodId}"
                        }

                        AnimatedContent(
                            targetState = stageKey,
                            transitionSpec = {
                                (fadeIn(tween(220)) + scaleIn(initialScale = 0.93f, animationSpec = tween(220)))
                                    .togetherWith(fadeOut(tween(150)))
                            },
                            label = "instant_result_stage"
                        ) { _ ->
                            when {
                                isAnalyzing -> {
                                    MultiFeatureAnalyzerStage(
                                        platformLabel = game.displayName,
                                        periodId = periodState.currentPeriodId,
                                        accentColor = game.accentColor,
                                        onAnalysisFinished = {
                                            val targetPeriod = periodState.currentPeriodId
                                            val created = PredictionLockStore.getOrCreate(
                                                scopeKey = scopeKey,
                                                periodId = targetPeriod,
                                                interval = selectedInterval
                                            )
                                            analyzingPeriodId = null
                                            onPredictionLocked(created)
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }

                                lockedPrediction != null -> {
                                    val orbColor = orbAccentColor(lockedPrediction.digit)
                                    val bigSmallAccent = if (lockedPrediction.outcome == "BIG") NeonGreen else NeonPurple
                                    val isViolet = lockedPrediction.digit == 0 || lockedPrediction.digit == 5

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp, horizontal = 14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "LOCKED PREDICTION RESULT",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = HyperCyan
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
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
                                                    text = lockedPrediction.digit.toString(),
                                                    style = MaterialTheme.typography.displayLarge.copy(
                                                        fontSize = 44.sp,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    color = Color.White,
                                                    modifier = Modifier.testTag("instant_result_digit")
                                                )
                                            }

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
                                                        text = lockedPrediction.outcome,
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
                                                    label = lockedPrediction.colorLabel,
                                                    color = if (isViolet) NeonPurple else orbColor,
                                                    pulsing = false
                                                )
                                            }
                                        }

                                        FeatureMetricsStrip(prediction = lockedPrediction)

                                        PeriodLockBanner(
                                            periodId = lockedPrediction.periodId,
                                            formattedCountdown = periodState.formattedCountdown
                                        )
                                    }
                                }

                                else -> {
                                    StandbyPredictionPlaceholder(
                                        periodId = periodState.currentPeriodId,
                                        promptText = "Timer finished! Tap PREDICT SIGNAL to analyze next round.",
                                        accentColor = game.accentColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Period-Locked Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonButton3D(
                            text = when {
                                isAnalyzing -> "ANALYZING..."
                                isLocked -> "LOCKED (${periodState.formattedCountdown})"
                                else -> "PREDICT SIGNAL"
                            },
                            icon = if (isLocked) Icons.Default.Lock else Icons.Default.Bolt,
                            accentColor = if (isLocked) StatusWarningAmber else NeonGreen,
                            enabled = !isAnalyzing && !isLocked,
                            loading = isAnalyzing,
                            onClick = {
                                analyzingPeriodId = periodState.currentPeriodId
                            },
                            modifier = Modifier
                                .weight(1.25f)
                                .testTag("instant_result_next_button")
                        )
                        NeonButton3D(
                            text = "FULL PANEL",
                            icon = Icons.Default.OpenInNew,
                            filled = false,
                            accentColor = HyperCyan,
                            onClick = onOpenFullPanel,
                            modifier = Modifier
                                .weight(0.75f)
                                .testTag("instant_result_full_panel_button")
                        )
                    }

                    Text(
                        text = if (isLocked) {
                            "One locked signal per round • Next prediction unlocks when timer reaches 00:00"
                        } else {
                            "Simulated multi-feature scan • Auto-saved once per Period ID"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
