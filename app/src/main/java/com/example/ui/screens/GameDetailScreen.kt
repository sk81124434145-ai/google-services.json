package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.TimerInterval
import com.example.ui.components.FeatureMetricsStrip
import com.example.ui.components.Glass3DCard
import com.example.ui.components.JarvisHudBackground
import com.example.ui.components.MultiFeatureAnalyzerStage
import com.example.ui.components.NeonButton3D
import com.example.ui.components.PeriodLockBanner
import com.example.ui.components.PredictionLockStore
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.UniqueGameEmblem
import com.example.ui.components.rememberDemoPeriodState
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GameDetailScreen(
    game: GameModule,
    history: List<GameHistoryEntry>,
    onBack: () -> Unit,
    onRecordResult: (
        periodCode: String,
        timerInterval: TimerInterval,
        outcome: String,
        resultNumber: Int,
        sourceType: String,
        note: String
    ) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedInterval by rememberSaveable(game.id) { mutableStateOf(TimerInterval.SEC_30) }
    var analyzingPeriodId by rememberSaveable(game.id) { mutableStateOf<String?>(null) }
    var showManualDialog by remember { mutableStateOf(false) }

    val periodState = rememberDemoPeriodState(selectedInterval)
    val scopeKey = "DETAIL:${game.id}:${selectedInterval.name}"
    val lockedPrediction = PredictionLockStore.get(scopeKey, periodState.currentPeriodId)

    LaunchedEffect(periodState.currentPeriodId) {
        if (analyzingPeriodId != null && analyzingPeriodId != periodState.currentPeriodId) {
            analyzingPeriodId = null
        }
    }

    val isAnalyzing = analyzingPeriodId == periodState.currentPeriodId && lockedPrediction == null
    val isLocked = lockedPrediction != null
    val nextPeriodCode = periodState.currentPeriodId

    val gameHistory = remember(history, game.id) {
        history.filter { entry ->
            entry.note.startsWith(game.displayName, ignoreCase = true) ||
                entry.gameId == game.id ||
                (entry.gameId == game.firestoreGameId && entry.note.isBlank())
        }
    }
    val latestEntry = gameHistory.firstOrNull()

    JarvisHudBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("game_detail_screen_${game.id}"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Back Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("game_detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Dashboard",
                                    tint = HyperCyan
                                )
                            }
                            Column {
                                Text(
                                    text = game.displayName.uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = HyperCyan
                                )
                                Text(
                                    text = "${game.codeTag} · ${game.subtitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        StatusBadgePill(
                            label = "SAMPLE / MANUAL",
                            color = StatusWarningAmber,
                            pulsing = false
                        )
                    }
                }

                // Unique Game Hero Visual + Disclaimer
                item {
                    Glass3DCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = game.accentColor
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UniqueGameEmblem(
                                game = game,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(118.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = StatusWarningAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.sample_disclaimer),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // 30s / 1m / 2m Timer Selector + 3D Circular Countdown
                item {
                    Glass3DCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = NeonBlue
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TimerInterval.entries.forEach { interval ->
                                    val selected = interval == selectedInterval
                                    Surface(
                                        onClick = {
                                            selectedInterval = interval
                                            analyzingPeriodId = null
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) game.accentColor.copy(alpha = 0.22f) else GlassSurface.copy(alpha = 0.6f),
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) game.accentColor else GlassOutline
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("timer_option_${interval.seconds}s")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = interval.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) HyperCyan else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            // 3D Glowing Live Countdown Ring
                            val progress = periodState.progress
                            val formattedTime = periodState.formattedCountdown

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Box(
                                    modifier = Modifier.size(126.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokePx = 7.dp.toPx()
                                        val arcSize = Size(size.width - strokePx * 2, size.height - strokePx * 2)
                                        val topLeft = Offset(strokePx, strokePx)
                                        drawArc(
                                            color = GlassOutline.copy(alpha = 0.45f),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokePx)
                                        )
                                        drawArc(
                                            brush = Brush.sweepGradient(
                                                listOf(ElectricCobalt, game.accentColor, HyperCyan)
                                            ),
                                            startAngle = -90f,
                                            sweepAngle = 360f * progress,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = formattedTime,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = HyperCyan,
                                            modifier = Modifier.testTag("game_timer_countdown")
                                        )
                                        Text(
                                            text = selectedInterval.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "LIVE PERIOD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = nextPeriodCode,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    StatusBadgePill(
                                        label = if (isLocked) "LOCKED ROUND" else "READY TO SCAN",
                                        color = if (isLocked) StatusWarningAmber else StatusVerifiedCyan,
                                        pulsing = !isLocked
                                    )
                                }
                            }
                        }
                    }
                }

                // BIG / SMALL Holographic Result Display Podium + Multi-Feature Period-Locked Analyzer
                item {
                    val displayedOutcome = lockedPrediction?.outcome ?: latestEntry?.outcome
                    Glass3DCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = if (displayedOutcome == "BIG") NeonBlue else StatusVerifiedCyan
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "BIG / SMALL RESULT DISPLAY",
                                style = MaterialTheme.typography.titleSmall,
                                color = HyperCyan
                            )

                            if (isAnalyzing) {
                                MultiFeatureAnalyzerStage(
                                    platformLabel = game.displayName,
                                    periodId = periodState.currentPeriodId,
                                    accentColor = game.accentColor,
                                    onAnalysisFinished = {
                                        val locked = PredictionLockStore.getOrCreate(
                                            scopeKey = scopeKey,
                                            periodId = periodState.currentPeriodId,
                                            interval = selectedInterval
                                        )
                                        analyzingPeriodId = null
                                        onRecordResult(
                                            locked.periodId,
                                            selectedInterval,
                                            locked.outcome,
                                            locked.digit,
                                            "SAMPLE",
                                            "${game.displayName} • ${locked.colorLabel}"
                                        )
                                    }
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val isBig = displayedOutcome == "BIG"
                                    val isSmall = displayedOutcome == "SMALL"

                                    OutcomePodiumTile(
                                        label = "BIG",
                                        rangeHint = "5 – 9",
                                        highlighted = isBig,
                                        accent = NeonBlue,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("result_tile_big")
                                    )
                                    OutcomePodiumTile(
                                        label = "SMALL",
                                        rangeHint = "0 – 4",
                                        highlighted = isSmall,
                                        accent = StatusVerifiedCyan,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("result_tile_small")
                                    )
                                }

                                if (lockedPrediction != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StatusBadgePill(
                                            label = lockedPrediction.colorLabel,
                                            color = StatusVerifiedCyan,
                                            pulsing = false
                                        )
                                        Text(
                                            text = "DIGIT: ${lockedPrediction.digit} · ${lockedPrediction.periodId}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                    }
                                    FeatureMetricsStrip(prediction = lockedPrediction)
                                    PeriodLockBanner(
                                        periodId = lockedPrediction.periodId,
                                        formattedCountdown = periodState.formattedCountdown
                                    )
                                } else if (latestEntry != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StatusBadgePill(
                                            label = "${latestEntry.sourceType} RESULT",
                                            color = if (latestEntry.sourceType == "MANUAL") StatusVerifiedCyan else StatusWarningAmber,
                                            pulsing = false
                                        )
                                        Text(
                                            text = "DIGIT: ${latestEntry.resultNumber} · ${latestEntry.periodCode}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Tap PREDICT RESULT to analyze & lock round #$nextPeriodCode for ${game.displayName}.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NeonButton3D(
                                    text = when {
                                        isAnalyzing -> "ANALYZING..."
                                        isLocked -> "LOCKED (${periodState.formattedCountdown})"
                                        else -> "PREDICT RESULT"
                                    },
                                    icon = if (isLocked) Icons.Default.Lock else Icons.Default.Science,
                                    accentColor = if (isLocked) StatusWarningAmber else game.accentColor,
                                    enabled = !isAnalyzing && !isLocked,
                                    loading = isAnalyzing,
                                    onClick = { analyzingPeriodId = periodState.currentPeriodId },
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .testTag("generate_sample_result_button")
                                )

                                NeonButton3D(
                                    text = "MANUAL INPUT",
                                    icon = Icons.Default.AddCircle,
                                    filled = false,
                                    accentColor = HyperCyan,
                                    onClick = { showManualDialog = true },
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .testTag("add_manual_result_button")
                                )
                            }
                        }
                    }
                }

                // Result History Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = HyperCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "RESULT HISTORY (${gameHistory.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = HyperCyan
                            )
                        }
                    }
                }

                if (gameHistory.isEmpty()) {
                    item {
                        Glass3DCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = GlassOutline
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "HISTORY LOG EMPTY",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "Tap SAMPLE RESULT or MANUAL INPUT above to log entries to your persistent cloud history.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(gameHistory, key = { it.id }) { entry ->
                        HistoryEntryRow(
                            entry = entry,
                            onDelete = { onDeleteEntry(entry.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }

    if (showManualDialog) {
        ManualResultDialog(
            defaultPeriod = nextPeriodCode,
            selectedInterval = selectedInterval,
            onDismiss = { showManualDialog = false },
            onSubmit = { period, digit, outcome, note ->
                onRecordResult(period, selectedInterval, outcome, digit, "MANUAL", note)
                showManualDialog = false
            }
        )
    }
}

@Composable
private fun OutcomePodiumTile(
    label: String,
    rangeHint: String,
    highlighted: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(92.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (highlighted) accent.copy(alpha = 0.22f) else VoidDeep.copy(alpha = 0.85f),
        border = BorderStroke(
            width = if (highlighted) 2.dp else 1.dp,
            color = if (highlighted) accent else GlassOutline.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.displayMedium,
                color = if (highlighted) HyperCyan else TextMuted
            )
            Text(
                text = "DIGITS $rangeHint",
                style = MaterialTheme.typography.labelSmall,
                color = if (highlighted) accent else TextMuted
            )
        }
    }
}

@Composable
private fun HistoryEntryRow(
    entry: GameHistoryEntry,
    onDelete: () -> Unit
) {
    val isBig = entry.outcome == "BIG"
    val accent = if (isBig) NeonBlue else StatusVerifiedCyan
    val timeText = remember(entry.createdAt) {
        val date = entry.createdAt?.toDate() ?: Date()
        SimpleDateFormat("HH:mm:ss", Locale.US).format(date)
    }

    Glass3DCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = accent.copy(alpha = 0.7f),
        cornerRadius = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.5.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = entry.resultNumber.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = HyperCyan
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = entry.outcome,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                        Text(
                            text = "${entry.timerSeconds}S",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (entry.sourceType == "MANUAL") {
                                StatusVerifiedCyan.copy(alpha = 0.16f)
                            } else {
                                StatusWarningAmber.copy(alpha = 0.16f)
                            }
                        ) {
                            Text(
                                text = entry.sourceType,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (entry.sourceType == "MANUAL") StatusVerifiedCyan else StatusWarningAmber,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "${entry.periodCode} · $timeText",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    if (entry.note.isNotBlank()) {
                        Text(
                            text = entry.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete history entry",
                    tint = TextMuted
                )
            }
        }
    }
}

@Composable
private fun ManualResultDialog(
    defaultPeriod: String,
    selectedInterval: TimerInterval,
    onDismiss: () -> Unit,
    onSubmit: (period: String, digit: Int, outcome: String, note: String) -> Unit
) {
    var period by remember { mutableStateOf(defaultPeriod) }
    var selectedDigit by remember { mutableIntStateOf(7) }
    var note by remember { mutableStateOf("") }
    val derivedOutcome = if (selectedDigit >= 5) "BIG" else "SMALL"

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOff),
        containerColor = VoidDeep,
        title = {
            Text(
                text = "LOG MANUAL RESULT (${selectedInterval.label})",
                style = MaterialTheme.typography.titleLarge,
                color = HyperCyan
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = period,
                    onValueChange = { period = it.take(40) },
                    label = { Text("Period Code") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HyperCyan,
                        unfocusedBorderColor = GlassOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "SELECT DIGIT (0–4 SMALL · 5–9 BIG) → $derivedOutcome",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonBlue
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (0..4).forEach { digit ->
                        DigitChip(
                            digit = digit,
                            selected = selectedDigit == digit,
                            onClick = { selectedDigit = digit }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (5..9).forEach { digit ->
                        DigitChip(
                            digit = digit,
                            selected = selectedDigit == digit,
                            onClick = { selectedDigit = digit }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text("Optional Note") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HyperCyan,
                        unfocusedBorderColor = GlassOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSubmit(period, selectedDigit, derivedOutcome, note) },
                modifier = Modifier.testTag("confirm_manual_result_button")
            ) {
                Text("SAVE MANUAL", color = HyperCyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = StatusDisconnectedRed)
            }
        }
    )
}

@Composable
private fun DigitChip(
    digit: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (selected) NeonBlue else GlassSurface)
            .border(1.dp, if (selected) HyperCyan else GlassOutline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) ObsidianBlack else TextPrimary
        )
    }
}
