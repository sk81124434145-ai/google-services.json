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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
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

@Composable
fun InstantPredictionResultDialog(
    game: GameModule,
    initialInterval: TimerInterval,
    initialMode: PredictionDisplayMode = PredictionDisplayMode.NUMBER,
    onPredictionLocked: (LockedPeriodPrediction) -> Unit,
    onOpenFullPanel: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedInterval by remember(game.id) { mutableStateOf(initialInterval) }
    var selectedMode by remember(game.id) { mutableStateOf(initialMode) }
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

    LaunchedEffect(periodState.currentPeriodId) {
        if (analyzingPeriodId != null && analyzingPeriodId != periodState.currentPeriodId) {
            analyzingPeriodId = null
        }
    }

    val isAnalyzing = analyzingPeriodId == periodState.currentPeriodId && lockedPrediction == null
    val isLocked = lockedPrediction != null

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
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF060A18), Color(0xFF03050C), Color(0xFF050814))
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        color = Color(0xFF28437A).copy(alpha = 0.72f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("instant_prediction_result_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Top Game Brand Title (slanted bold electric blue like "Sikkim") + Close button
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UniqueGameEmblem(
                            game = game,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = game.displayName,
                            style = TextStyle(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 1.2.sp,
                                brush = Brush.horizontalGradient(
                                    listOf(Color(0xFF4277FF), Color(0xFF5DA4FF), Color(0xFF3E6EFF))
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("instant_result_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Result",
                            tint = TextSecondary
                        )
                    }
                }

                // 2. Dual Mode Switcher Bar: BIG / SMALL vs NUMBER (separate icons, exclusive output!)
                CyberModeSwitchBar(
                    selectedMode = selectedMode,
                    onSelectMode = { selectedMode = it }
                )

                // 3. Compact Timer Selector Row (30S / 1 MIN / 2 MIN)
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
                            color = if (active) Color(0xFF1A2D5C) else VoidDeep.copy(alpha = 0.85f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (active) HyperCyan else GlassOutline.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = interval.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) HyperCyan else TextSecondary
                                )
                            }
                        }
                    }
                }

                // 4. Hooded Skull + PERIOD NUMBER + Countdown Pill + Chamfered Period ID Plaque right underneath!
                CyberPeriodNumberBanner(
                    periodId = periodState.currentPeriodId,
                    formattedCountdown = periodState.formattedCountdown
                )

                // 5. Chamfered "5.0 API" / "LIVE SERVER" Result Card with EXCLUSIVE output per selected tab
                CyberApiLiveServerCard(
                    apiLabel = "5.0 API",
                    serverStatusLabel = "LIVE SERVER",
                    isLive = true
                ) {
                    val stageKey = when {
                        isAnalyzing -> "ANALYZING_${periodState.currentPeriodId}"
                        lockedPrediction != null -> "LOCKED_${selectedMode.name}_${lockedPrediction.periodId}_${lockedPrediction.digit}"
                        else -> "STANDBY_${selectedMode.name}_${periodState.currentPeriodId}"
                    }

                    AnimatedContent(
                        targetState = stageKey,
                        transitionSpec = {
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(150)))
                        },
                        label = "instant_cyber_result_stage"
                    ) { _ ->
                        when {
                            isAnalyzing -> {
                                MultiFeatureAnalyzerStage(
                                    platformLabel = game.displayName,
                                    periodId = periodState.currentPeriodId,
                                    accentColor = if (selectedMode == PredictionDisplayMode.NUMBER) HyperCyan else Color(0xFF7B61FF),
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
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }

                            lockedPrediction != null -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    if (selectedMode == PredictionDisplayMode.NUMBER) {
                                        // NUMBER mode: show ONLY the glossy 3D Lottery Ball (0-9)
                                        LotteryBall3D(
                                            digit = lockedPrediction.digit,
                                            size = 152.dp,
                                            modifier = Modifier.testTag("instant_result_digit")
                                        )
                                    } else {
                                        // BIG / SMALL mode: show ONLY BIG or SMALL 3D Orb
                                        BigSmallOrb3D(
                                            outcome = lockedPrediction.outcome,
                                            size = 152.dp,
                                            modifier = Modifier.testTag("instant_result_big_small")
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    PeriodLockBanner(
                                        periodId = lockedPrediction.periodId,
                                        formattedCountdown = periodState.formattedCountdown
                                    )
                                }
                            }

                            else -> {
                                StandbyCyberOrb(
                                    label = if (selectedMode == PredictionDisplayMode.NUMBER) {
                                        "TAP PREDICT FOR NUMBER ONLY"
                                    } else {
                                        "TAP PREDICT FOR BIG / SMALL ONLY"
                                    },
                                    accentColor = if (selectedMode == PredictionDisplayMode.NUMBER) HyperCyan else Color(0xFF8C52FF)
                                )
                            }
                        }
                    }
                }

                // 6. Period-Locked Action Buttons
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
                    text = if (selectedMode == PredictionDisplayMode.NUMBER) {
                        "NUMBER ONLY MODE • Tap BIG / SMALL above to switch"
                    } else {
                        "BIG / SMALL ONLY MODE • Tap NUMBER above to switch"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
