package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.TimerInterval
import com.example.ui.components.BigSmallOrb3D
import com.example.ui.components.CyberApiLiveServerCard
import com.example.ui.components.CyberPeriodNumberBanner
import com.example.ui.components.FeatureMetricsStrip
import com.example.ui.components.Glass3DCard
import com.example.ui.components.MultiFeatureAnalyzerStage
import com.example.ui.components.NeonButton3D
import com.example.ui.components.PeriodLockBanner
import com.example.ui.components.PeriodSystemHudCard
import com.example.ui.components.PredictionLockStore
import com.example.ui.components.StandbyCyberOrb
import com.example.ui.components.StandbyPredictionPlaceholder
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.TelegramSupportSectionCard
import com.example.ui.components.rememberDemoPeriodState
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import com.example.ui.theme.numberAccentColor

@Composable
fun BigSmallPredictionScreen(
    historyEntries: List<GameHistoryEntry>,
    onRecordResult: (
        game: GameModule,
        periodCode: String,
        interval: TimerInterval,
        outcome: String,
        digit: Int,
        sourceType: String,
        note: String
    ) -> Unit
) {
    var selectedInterval by rememberSaveable { mutableStateOf(TimerInterval.SEC_30) }
    var selectedPlatform by rememberSaveable { mutableStateOf(GameModule.JALWA_GAME) }
    var analyzingPeriodId by rememberSaveable { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var savedPeriodKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

    val periodState = rememberDemoPeriodState(selectedInterval)
    val scopeKey = "BIG_SMALL:${selectedInterval.name}"
    val lockedPrediction = PredictionLockStore.get(scopeKey, periodState.currentPeriodId)

    LaunchedEffect(periodState.currentPeriodId) {
        if (analyzingPeriodId != null && analyzingPeriodId != periodState.currentPeriodId) {
            analyzingPeriodId = null
        }
        feedback = null
    }

    val isAnalyzing = analyzingPeriodId == periodState.currentPeriodId && lockedPrediction == null
    val isLocked = lockedPrediction != null
    val simulatedDigit = lockedPrediction?.digit
    val isBig = simulatedDigit != null && simulatedDigit >= 5
    val isSmall = simulatedDigit != null && simulatedDigit < 5
    val outcomeText = lockedPrediction?.outcome ?: "READY"
    val recentEntries = remember(historyEntries) { historyEntries.take(12) }

    val bigCount = remember(historyEntries) { historyEntries.count { it.outcome == "BIG" } }
    val smallCount = remember(historyEntries) { historyEntries.count { it.outcome == "SMALL" } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "BIG / SMALL PREDICTION",
                        style = MaterialTheme.typography.headlineMedium,
                        color = HyperCyan
                    )
                    Text(
                        text = "BIG (5–9) vs SMALL (0–4) Signal Panel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                StatusBadgePill(label = "ACTIVE", color = NeonGreen, pulsing = true)
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimerInterval.entries.forEach { interval ->
                        val active = interval == selectedInterval
                        Surface(
                            onClick = { selectedInterval = interval },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) NeonBlue.copy(alpha = 0.24f) else VoidDeep.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (active) HyperCyan else GlassOutline.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f).heightIn(min = 42.dp)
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
                CyberPeriodNumberBanner(
                    periodId = periodState.currentPeriodId,
                    formattedCountdown = periodState.formattedCountdown
                )
            }
        }

        // Platform quick tag strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameModule.entries.forEach { game ->
                    val selected = game == selectedPlatform
                    Surface(
                        onClick = { selectedPlatform = game },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) game.accentColor.copy(alpha = 0.22f) else VoidDeep.copy(alpha = 0.8f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) game.accentColor else GlassOutline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = game.displayName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) game.accentColor else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Separate BIG (5,6,7,8,9) and SMALL (0,1,2,3,4) 3D Reference Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BigSmallZoneCard(
                    title = "BIG",
                    digits = listOf(5, 6, 7, 8, 9),
                    accentColor = NeonGreen,
                    isActive = isBig,
                    loggedCount = bigCount,
                    isUpIcon = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("big_zone_card")
                )
                BigSmallZoneCard(
                    title = "SMALL",
                    digits = listOf(0, 1, 2, 3, 4),
                    accentColor = NeonPurple,
                    isActive = isSmall,
                    loggedCount = smallCount,
                    isUpIcon = false,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("small_zone_card")
                )
            }
        }

        // Analyzer & Period-Locked BIG/SMALL ONLY Result Display
        item {
            val activeAccent = when {
                isBig -> NeonGreen
                isSmall -> NeonPurple
                else -> HyperCyan
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CyberApiLiveServerCard(
                    apiLabel = "5.0 API",
                    serverStatusLabel = "LIVE SERVER",
                    isLive = true
                ) {
                    when {
                        isAnalyzing -> {
                            MultiFeatureAnalyzerStage(
                                platformLabel = selectedPlatform.displayName,
                                periodId = periodState.currentPeriodId,
                                accentColor = NeonPurple,
                                onAnalysisFinished = {
                                    PredictionLockStore.getOrCreate(
                                        scopeKey = scopeKey,
                                        periodId = periodState.currentPeriodId,
                                        interval = selectedInterval
                                    )
                                    analyzingPeriodId = null
                                    feedback = null
                                }
                            )
                        }

                        lockedPrediction != null && simulatedDigit != null -> {
                            Spacer(modifier = Modifier.height(6.dp))
                            BigSmallOrb3D(
                                outcome = outcomeText,
                                size = 152.dp,
                                modifier = Modifier.testTag("big_small_demo_outcome")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            PeriodLockBanner(
                                periodId = lockedPrediction.periodId,
                                formattedCountdown = periodState.formattedCountdown
                            )
                        }

                        else -> {
                            StandbyCyberOrb(
                                label = "BIG / SMALL ONLY • TAP PREDICT",
                                accentColor = NeonPurple
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "BIG / SMALL ONLY MODE • ${selectedPlatform.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    val saveKey = "${selectedPlatform.id}::${periodState.currentPeriodId}"
                    val alreadySaved = savedPeriodKeys.contains(saveKey)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonButton3D(
                            text = when {
                                isAnalyzing -> "ANALYZING..."
                                isLocked -> "LOCKED (${periodState.formattedCountdown})"
                                else -> "PREDICT BIG/SMALL"
                            },
                            icon = if (isLocked) Icons.Default.Lock else Icons.Default.Casino,
                            accentColor = if (isLocked) StatusWarningAmber else NeonBlue,
                            enabled = !isAnalyzing && !isLocked,
                            loading = isAnalyzing,
                            onClick = {
                                analyzingPeriodId = periodState.currentPeriodId
                                feedback = null
                            },
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("big_small_simulate_button")
                        )
                        NeonButton3D(
                            text = if (alreadySaved) "SAVED" else "SAVE RECORD",
                            icon = Icons.Default.Save,
                            filled = false,
                            enabled = isLocked && !alreadySaved,
                            accentColor = activeAccent,
                            onClick = {
                                val locked = lockedPrediction ?: return@NeonButton3D
                                savedPeriodKeys = savedPeriodKeys + saveKey
                                onRecordResult(
                                    selectedPlatform,
                                    locked.periodId,
                                    selectedInterval,
                                    locked.outcome,
                                    locked.digit,
                                    "SAMPLE",
                                    "Big/Small Signal"
                                )
                                feedback = "Saved ${locked.outcome} record."
                            },
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("big_small_save_button")
                        )
                    }

                    if (feedback != null) {
                        Text(
                            text = feedback.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreen
                        )
                    }
                }
            }
        }

        // Historical Records
        item {
            Text(
                text = "HISTORICAL RECORDS (${recentEntries.size})",
                style = MaterialTheme.typography.titleSmall,
                color = HyperCyan
            )
        }

        if (recentEntries.isEmpty()) {
            item {
                Glass3DCard(modifier = Modifier.fillMaxWidth(), accentColor = GlassOutline) {
                    Text(
                        text = "No historical records saved yet. Run a round and tap SAVE RECORD.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(recentEntries, key = { it.id.ifBlank { "${it.periodCode}_${it.outcome}_${it.resultNumber}" } }) { entry ->
                val isRowBig = entry.outcome == "BIG"
                val rowAccent = if (isRowBig) NeonGreen else NeonPurple
                Glass3DCard(modifier = Modifier.fillMaxWidth(), accentColor = rowAccent) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.periodCode,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${GameModule.fromId(entry.gameId).displayName} • ${entry.timerSeconds}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadgePill(
                                label = entry.outcome,
                                color = rowAccent,
                                pulsing = false
                            )
                            Text(
                                text = "#${entry.resultNumber}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = numberAccentColor(entry.resultNumber.toInt().coerceIn(0, 9))
                            )
                        }
                    }
                }
            }
        }

        item {
            TelegramSupportSectionCard()
        }

        item {
            Text(
                text = "Simulated engine only: random outcomes do not guarantee accuracy. No real-money wagering, deposits, or withdrawals.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun BigSmallZoneCard(
    title: String,
    digits: List<Int>,
    accentColor: Color,
    isActive: Boolean,
    loggedCount: Int,
    isUpIcon: Boolean,
    modifier: Modifier = Modifier
) {
    Glass3DCard(
        modifier = modifier,
        accentColor = if (isActive) accentColor else accentColor.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isUpIcon) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                digits.forEach { d ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActive) accentColor.copy(alpha = 0.2f) else ObsidianBlack.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = d.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isActive) TextPrimary else accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = if (isActive) "ACTIVE • $loggedCount LOGGED" else "$loggedCount LOGGED",
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) accentColor else TextMuted
            )
        }
    }
}
