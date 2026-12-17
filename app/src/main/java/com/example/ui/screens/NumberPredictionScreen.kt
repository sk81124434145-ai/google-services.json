package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.TimerInterval
import com.example.ui.components.FeatureMetricsStrip
import com.example.ui.components.Glass3DCard
import com.example.ui.components.MultiFeatureAnalyzerStage
import com.example.ui.components.NeonButton3D
import com.example.ui.components.PeriodLockBanner
import com.example.ui.components.PeriodSystemHudCard
import com.example.ui.components.PredictionLockStore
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
import com.example.ui.theme.numberColorLabel
import com.example.ui.theme.numberSecondaryColor

@Composable
fun NumberPredictionScreen(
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
    var selectedPlatform by rememberSaveable { mutableStateOf(GameModule.TERA_L_GAME) }
    var analyzingPeriodId by rememberSaveable { mutableStateOf<String?>(null) }
    var savedBanner by remember { mutableStateOf<String?>(null) }
    var savedPeriodKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

    val periodState = rememberDemoPeriodState(selectedInterval)
    val scopeKey = "NUMBER:${selectedInterval.name}"
    val lockedPrediction = PredictionLockStore.get(scopeKey, periodState.currentPeriodId)

    LaunchedEffect(periodState.currentPeriodId) {
        if (analyzingPeriodId != null && analyzingPeriodId != periodState.currentPeriodId) {
            analyzingPeriodId = null
        }
        savedBanner = null
    }

    val isAnalyzing = analyzingPeriodId == periodState.currentPeriodId && lockedPrediction == null
    val isLocked = lockedPrediction != null
    val currentDemoDigit = lockedPrediction?.digit
    val recentDemoEntries = remember(historyEntries) { historyEntries.take(10) }

    val primaryColor = if (currentDemoDigit != null) numberAccentColor(currentDemoDigit) else HyperCyan
    val secondaryColor = if (currentDemoDigit != null) numberSecondaryColor(currentDemoDigit) else null
    val outcomeLabel = lockedPrediction?.outcome ?: "READY"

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
                        text = "NUMBER PREDICTION",
                        style = MaterialTheme.typography.headlineMedium,
                        color = HyperCyan
                    )
                    Text(
                        text = "0–9 Color-Coded Random Signal Engine",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                StatusBadgePill(label = "ACTIVE", color = NeonGreen, pulsing = true)
            }
        }

        item {
            PeriodSystemHudCard(
                periodState = periodState,
                selectedInterval = selectedInterval,
                onSelectInterval = { selectedInterval = it }
            )
        }

        // Platform quick selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SELECT PLATFORM",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextMuted
                )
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
        }

        // Analyzer & Period-Locked Output Card
        item {
            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = primaryColor
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusBadgePill(
                        label = when {
                            isAnalyzing -> "MULTI-FEATURE ANALYSIS"
                            isLocked -> "LOCKED SIGNAL OUTPUT"
                            else -> "AWAITING PREDICT TAP"
                        },
                        color = primaryColor,
                        icon = if (isLocked) Icons.Default.Lock else Icons.Default.AutoAwesome
                    )

                    when {
                        isAnalyzing -> {
                            MultiFeatureAnalyzerStage(
                                platformLabel = selectedPlatform.displayName,
                                periodId = periodState.currentPeriodId,
                                accentColor = HyperCyan,
                                onAnalysisFinished = {
                                    PredictionLockStore.getOrCreate(
                                        scopeKey = scopeKey,
                                        periodId = periodState.currentPeriodId,
                                        interval = selectedInterval
                                    )
                                    analyzingPeriodId = null
                                    savedBanner = null
                                }
                            )
                        }

                        lockedPrediction != null && currentDemoDigit != null -> {
                            Box(
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                primaryColor.copy(alpha = 0.35f),
                                                (secondaryColor ?: primaryColor).copy(alpha = 0.12f),
                                                ObsidianBlack
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = ObsidianBlack.copy(alpha = 0.72f),
                                    border = BorderStroke(2.5.dp, primaryColor),
                                    modifier = Modifier.size(86.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = currentDemoDigit.toString(),
                                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                                            color = primaryColor,
                                            modifier = Modifier.testTag("number_demo_result_digit")
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadgePill(
                                    label = numberColorLabel(currentDemoDigit),
                                    color = primaryColor,
                                    pulsing = false
                                )
                                StatusBadgePill(
                                    label = "$outcomeLabel (${if (currentDemoDigit >= 5) "5-9" else "0-4"})",
                                    color = if (currentDemoDigit >= 5) NeonBlue else NeonPurple,
                                    pulsing = false
                                )
                            }

                            FeatureMetricsStrip(prediction = lockedPrediction)

                            PeriodLockBanner(
                                periodId = lockedPrediction.periodId,
                                formattedCountdown = periodState.formattedCountdown
                            )
                        }

                        else -> {
                            StandbyPredictionPlaceholder(
                                periodId = periodState.currentPeriodId,
                                promptText = "Tap PREDICT 0–9 below to run analyzer & lock this round.",
                                accentColor = HyperCyan
                            )
                        }
                    }

                    Text(
                        text = "Period: ${periodState.currentPeriodId} • ${selectedPlatform.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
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
                                else -> "PREDICT 0–9"
                            },
                            icon = if (isLocked) Icons.Default.Lock else Icons.Default.Casino,
                            accentColor = if (isLocked) StatusWarningAmber else NeonGreen,
                            enabled = !isAnalyzing && !isLocked,
                            loading = isAnalyzing,
                            onClick = {
                                analyzingPeriodId = periodState.currentPeriodId
                                savedBanner = null
                            },
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("number_simulate_button")
                        )
                        NeonButton3D(
                            text = if (alreadySaved) "SAVED" else "SAVE RESULT",
                            icon = Icons.Default.Save,
                            filled = false,
                            enabled = isLocked && !alreadySaved,
                            accentColor = NeonBlue,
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
                                    "Number Signal (${numberColorLabel(locked.digit)})"
                                )
                                savedBanner = "Saved #${locked.digit} (${locked.outcome}) to history."
                            },
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("number_save_demo_button")
                        )
                    }

                    if (savedBanner != null) {
                        Text(
                            text = savedBanner.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreen,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Individual 0-9 Color-Coded 3D Number Reference Cards
        item {
            Text(
                text = "INDIVIDUAL NUMBER REFERENCE (0 – 9)",
                style = MaterialTheme.typography.titleSmall,
                color = HyperCyan
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(0..4, 5..9).forEach { range ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        range.forEach { digit ->
                            val selected = digit == currentDemoDigit
                            val accent = numberAccentColor(digit)
                            val secondary = numberSecondaryColor(digit)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) accent.copy(alpha = 0.24f) else VoidDeep.copy(alpha = 0.86f),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.1.dp,
                                    color = if (selected) accent else accent.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 78.dp)
                                    .testTag("number_card_$digit")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(accent)
                                        )
                                        if (secondary != null) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(secondary)
                                            )
                                        }
                                    }
                                    Text(
                                        text = digit.toString(),
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) TextPrimary else accent
                                    )
                                    Text(
                                        text = if (digit >= 5) "BIG" else "SMALL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clear Explanation of Random Outcomes
        item {
            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "HOW RANDOM OUTCOMES WORK",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeonPurple
                        )
                        Text(
                            text = "Every digit from 0 to 9 is generated independently with an equal 10% simulated probability. Past results never influence future rounds, no outcome is guaranteed, and no real-money betting, deposits, or withdrawals exist in PREDICTOR 5.0.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Result History
        item {
            Text(
                text = "RECENT NUMBER HISTORY (${recentDemoEntries.size})",
                style = MaterialTheme.typography.titleSmall,
                color = HyperCyan
            )
        }

        if (recentDemoEntries.isEmpty()) {
            item {
                Glass3DCard(modifier = Modifier.fillMaxWidth(), accentColor = GlassOutline) {
                    Text(
                        text = "No records yet. Tap GENERATE 0–9 and SAVE RESULT to log a round.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(recentDemoEntries, key = { it.id.ifBlank { "${it.periodCode}_${it.resultNumber}" } }) { entry ->
                val digitInt = entry.resultNumber.toInt().coerceIn(0, 9)
                val accent = numberAccentColor(digitInt)
                Glass3DCard(modifier = Modifier.fillMaxWidth(), accentColor = accent) {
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
                                color = if (entry.outcome == "BIG") NeonBlue else NeonPurple,
                                pulsing = false
                            )
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.2f),
                                border = BorderStroke(1.2.dp, accent),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = digitInt.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            TelegramSupportSectionCard()
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
