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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.TimerInterval
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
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
    initialMode: PredictionDisplayMode = PredictionDisplayMode.BIG_SMALL,
    historyEntries: List<GameHistoryEntry> = emptyList(),
    onPredictionLocked: (LockedPeriodPrediction) -> Unit,
    onOpenFullPanel: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedInterval by remember(game.id, initialInterval) { mutableStateOf(initialInterval) }
    var selectedMode by remember(game.id) { mutableStateOf(initialMode) }
    val periodState = rememberDemoPeriodState(selectedInterval)
    val scopeKey = "INSTANT:${game.id}:${selectedInterval.name}"
    val lockedPrediction = PredictionLockStore.get(scopeKey, periodState.currentPeriodId)

    // Starts in Standby skull prompt matching video (00:01–00:02) until user taps GET PREDICTION
    var analyzingPeriodId by remember(game.id, selectedInterval) { mutableStateOf<String?>(null) }

    LaunchedEffect(periodState.currentPeriodId) {
        if (analyzingPeriodId != null && analyzingPeriodId != periodState.currentPeriodId) {
            analyzingPeriodId = null
        }
    }

    val isAnalyzing = analyzingPeriodId == periodState.currentPeriodId && lockedPrediction == null
    val isLocked = lockedPrediction != null
    val gameHistory = remember(historyEntries, game.id) {
        historyEntries.filter { entry ->
            entry.note.startsWith(game.displayName, ignoreCase = true) ||
                entry.gameId == game.id
        }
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
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF070A1A), Color(0xFF03050D), Color(0xFF060816))
                        )
                    )
                    .border(
                        width = 1.3.dp,
                        color = Color(0xFF394D8A).copy(alpha = 0.8f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("instant_prediction_result_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Top Navigation Row: Back Arrow + Game Logo/Name + Full Panel icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("instant_result_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        UniqueGameEmblem(
                            game = game,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = game.displayName.uppercase(),
                            style = TextStyle(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 1.0.sp,
                                brush = Brush.horizontalGradient(
                                    listOf(Color(0xFF4277FF), Color(0xFF6BB2FF), Color(0xFFB366FF))
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onOpenFullPanel,
                        modifier = Modifier.testTag("instant_result_full_panel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Open Full Panel",
                            tint = HyperCyan
                        )
                    }
                }

                // 2. Dual Mode Switcher Bar: BIG / SMALL vs NUMBER
                CyberModeSwitchBar(
                    selectedMode = selectedMode,
                    onSelectMode = { selectedMode = it }
                )

                // 3. Compact Timer Row (30S / 1 MIN / 2 MIN)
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
                                    analyzingPeriodId = null
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Color(0xFF1F2B5E) else VoidDeep.copy(alpha = 0.85f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (active) HyperCyan else GlassOutline.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 36.dp)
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

                // 4. Hooded Skull PERIOD NUMBER Banner + Countdown + Period ID Plaque
                CyberPeriodNumberBanner(
                    periodId = periodState.currentPeriodId,
                    formattedCountdown = periodState.formattedCountdown
                )

                // 5. Chamfered "5.0 API" Card (LIVE SERVER -> ANALYZING SERVER DATA -> Result)
                CyberApiLiveServerCard(
                    apiLabel = "5.0 API",
                    serverStatusLabel = if (isAnalyzing) "ANALYZING SERVER DATA" else "LIVE SERVER",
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
                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.93f, animationSpec = tween(220)))
                                .togetherWith(fadeOut(tween(150)))
                        },
                        label = "instant_video_stage"
                    ) { _ ->
                        when {
                            isAnalyzing -> {
                                VideoHistoryAnalyzerStage(
                                    periodId = periodState.currentPeriodId,
                                    accentColor = HyperCyan,
                                    onAnalysisFinished = {
                                        val targetPeriod = periodState.currentPeriodId
                                        val created = PredictionLockStore.getOrCreate(
                                            scopeKey = scopeKey,
                                            periodId = targetPeriod,
                                            interval = selectedInterval
                                        )
                                        analyzingPeriodId = null
                                        onPredictionLocked(created)
                                    }
                                )
                            }

                            lockedPrediction != null -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (selectedMode == PredictionDisplayMode.NUMBER) {
                                        LotteryBall3D(
                                            digit = lockedPrediction.digit,
                                            size = 152.dp,
                                            modifier = Modifier.testTag("instant_result_digit")
                                        )
                                    } else {
                                        SkullBigSmallRevealEmblem(
                                            outcome = lockedPrediction.outcome,
                                            modifier = Modifier.testTag("instant_result_big_small")
                                        )
                                    }
                                    PeriodLockBanner(
                                        periodId = lockedPrediction.periodId,
                                        formattedCountdown = periodState.formattedCountdown
                                    )
                                }
                            }

                            else -> {
                                StandbySkullPromptStage(
                                    promptText = if (selectedMode == PredictionDisplayMode.NUMBER) {
                                        "TAP BELOW TO GET NEXT\nNUMBER PREDICTION"
                                    } else {
                                        "TAP BELOW TO GET NEXT\nPREDICTION"
                                    },
                                    accentColor = HyperCyan
                                )
                            }
                        }
                    }
                }

                // 6. Signature Diagonal-Striped Purple Button (GET PREDICTION -> ANALYZING... -> LOCKED)
                DiagonalStripedCyberButton(
                    text = when {
                        isAnalyzing -> "ANALYZING..."
                        isLocked -> "LOCKED (${periodState.formattedCountdown})"
                        else -> "GET PREDICTION"
                    },
                    enabled = !isAnalyzing && !isLocked,
                    loading = isAnalyzing,
                    locked = isLocked,
                    height = 52.dp,
                    onClick = {
                        analyzingPeriodId = periodState.currentPeriodId
                    },
                    modifier = Modifier.testTag("instant_result_next_button")
                )

                // 7. Compact GAME RECORDS Table right below button matching the video!
                CompactGameRecordsTable(
                    periodState = periodState,
                    historyEntries = gameHistory,
                    maxRows = 4
                )

                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}
