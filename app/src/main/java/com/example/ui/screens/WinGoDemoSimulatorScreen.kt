package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.GameModule
import com.example.data.TimerInterval
import com.example.ui.components.BlinkingApiOnlineBadge
import com.example.ui.components.Glass3DCard
import com.example.ui.components.JarvisHudBackground
import com.example.ui.components.NeonButton3D
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.rememberDemoPeriodState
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
import java.security.SecureRandom

private sealed interface DemoPick {
    data class ColorPick(val colorName: String) : DemoPick // GREEN, VIOLET, RED
    data class NumberPick(val digit: Int) : DemoPick // 0..9
    data class SizePick(val size: String) : DemoPick // BIG, SMALL

    fun displayLabel(): String = when (this) {
        is ColorPick -> colorName
        is NumberPick -> "NUMBER #$digit"
        is SizePick -> size
    }
}

private data class ActiveDemoWager(
    val periodId: String,
    val pick: DemoPick,
    val coins: Int
)

private data class DemoRoundRecord(
    val periodId: String,
    val digit: Int,
    val size: String,
    val colors: List<String>,
    val wonCoins: Int,
    val playedPickLabel: String? = null
)

private val winGoDemoRng = SecureRandom()

private fun colorsForDigit(digit: Int): List<String> = when (digit) {
    0 -> listOf("RED", "VIOLET")
    5 -> listOf("GREEN", "VIOLET")
    1, 3, 7, 9 -> listOf("GREEN")
    else -> listOf("RED")
}

private fun primaryBallColor(digit: Int): Color = when (digit) {
    0, 2, 4, 6, 8 -> NeonRed
    else -> NeonGreen
}

private fun calculateDemoPayout(pick: DemoPick, stakeCoins: Int, rolledDigit: Int): Int {
    val colors = colorsForDigit(rolledDigit)
    val size = if (rolledDigit >= 5) "BIG" else "SMALL"
    return when (pick) {
        is DemoPick.NumberPick -> if (pick.digit == rolledDigit) stakeCoins * 9 else 0
        is DemoPick.SizePick -> if (pick.size == size) stakeCoins * 2 else 0
        is DemoPick.ColorPick -> when {
            pick.colorName == "VIOLET" && "VIOLET" in colors -> (stakeCoins * 45) / 10
            pick.colorName in colors && "VIOLET" in colors -> (stakeCoins * 15) / 10
            pick.colorName in colors -> stakeCoins * 2
            else -> 0
        }
    }
}

@Composable
fun WinGoDemoSimulatorScreen(
    onBack: () -> Unit,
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
    BackHandler(onBack = onBack)

    var demoCoins by rememberSaveable { mutableIntStateOf(10_000) }
    var selectedInterval by rememberSaveable { mutableStateOf(TimerInterval.SEC_30) }
    var selectedStake by rememberSaveable { mutableIntStateOf(100) }
    var selectedPick by remember { mutableStateOf<DemoPick>(DemoPick.SizePick("BIG")) }
    var activeWager by remember { mutableStateOf<ActiveDemoWager?>(null) }
    var lastResultBanner by remember { mutableStateOf<DemoRoundRecord?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val roundHistory = remember {
        mutableStateListOf<DemoRoundRecord>().apply {
            val seedDigits = listOf(7, 2, 5, 9, 0, 4)
            seedDigits.forEachIndexed { idx, d ->
                add(
                    DemoRoundRecord(
                        periodId = "DEMO-${(1042 - idx)}",
                        digit = d,
                        size = if (d >= 5) "BIG" else "SMALL",
                        colors = colorsForDigit(d),
                        wonCoins = 0
                    )
                )
            }
        }
    }

    val periodState = rememberDemoPeriodState(selectedInterval)
    var lastObservedPeriod by remember(selectedInterval) { mutableStateOf(periodState.currentPeriodId) }

    val resolveRound: (String) -> Unit = { settledPeriod ->
        val digit = winGoDemoRng.nextInt(10)
        val size = if (digit >= 5) "BIG" else "SMALL"
        val colors = colorsForDigit(digit)
        val wager = activeWager
        val payout = if (wager != null) calculateDemoPayout(wager.pick, wager.coins, digit) else 0
        if (payout > 0) {
            demoCoins += payout
        }
        val record = DemoRoundRecord(
            periodId = settledPeriod,
            digit = digit,
            size = size,
            colors = colors,
            wonCoins = payout,
            playedPickLabel = wager?.pick?.displayLabel()
        )
        roundHistory.add(0, record)
        if (roundHistory.size > 30) {
            roundHistory.removeAt(roundHistory.lastIndex)
        }
        lastResultBanner = record
        activeWager = null
        statusMessage = when {
            wager == null -> "Round $settledPeriod settled: #$digit ($size)"
            payout > 0 -> "DEMO MATCH! +$payout Demo Coins on ${wager.pick.displayLabel()}"
            else -> "Round $settledPeriod: #$digit ($size) — Try next demo round"
        }
        onRecordResult(
            GameModule.TIRANGA_GAMES,
            settledPeriod,
            selectedInterval,
            size,
            digit,
            "SAMPLE",
            "WinGo Demo Simulator • ${colors.joinToString("+")}"
        )
    }

    // Automatically resolve when the live period rolls over
    LaunchedEffect(periodState.currentPeriodId, selectedInterval) {
        if (periodState.currentPeriodId != lastObservedPeriod) {
            val finishedPeriod = lastObservedPeriod
            lastObservedPeriod = periodState.currentPeriodId
            resolveRound(finishedPeriod)
        }
    }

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
                    .testTag("wingo_demo_simulator_screen"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("wingo_demo_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Dashboard",
                                    tint = HyperCyan
                                )
                            }
                            Column {
                                Text(
                                    text = "WINGO DEMO SIMULATOR",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = HyperCyan
                                )
                                Text(
                                    text = "VIRTUAL DEMO COINS ONLY",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = StatusWarningAmber
                                )
                            }
                        }
                        BlinkingApiOnlineBadge(online = true, compact = true)
                    }
                }

                // Virtual Demo Coins Wallet Card (Reset Coins only — zero real money / deposit / withdraw)
                item {
                    Glass3DCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = NeonGreen,
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadgePill(
                                    label = "DEMO MODE • NO REAL MONEY",
                                    color = StatusWarningAmber,
                                    pulsing = false
                                )
                                Surface(
                                    onClick = {
                                        demoCoins = 10_000
                                        activeWager = null
                                        statusMessage = "Virtual balance reset to 10,000 Demo Coins."
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = NeonBlue.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, HyperCyan.copy(alpha = 0.75f)),
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .testTag("wingo_reset_demo_coins_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Reset Demo Coins",
                                            tint = HyperCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "RESET COINS",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = HyperCyan
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = null,
                                    tint = NeonGreen,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column {
                                    Text(
                                        text = "VIRTUAL DEMO BALANCE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = "$demoCoins DEMO COINS",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = NeonGreen,
                                        modifier = Modifier.testTag("wingo_demo_balance_text")
                                    )
                                }
                            }
                        }
                    }
                }

                // Timer Selector + Live Period & Countdown Card
                item {
                    Glass3DCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = NeonBlue,
                        cornerRadius = 18.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TimerInterval.entries.forEach { interval ->
                                    val selected = interval == selectedInterval
                                    Surface(
                                        onClick = { selectedInterval = interval },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) NeonBlue.copy(alpha = 0.25f) else VoidDeep.copy(alpha = 0.85f),
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) HyperCyan else GlassOutline.copy(alpha = 0.65f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "WinGo ${interval.label}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (selected) HyperCyan else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "LIVE PERIOD NUMBER",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = periodState.currentPeriodId,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextPrimary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianBlack.copy(alpha = 0.9f),
                                    border = BorderStroke(
                                        1.4.dp,
                                        if (periodState.remainingSeconds <= 5) NeonRed else HyperCyan
                                    )
                                ) {
                                    Text(
                                        text = periodState.formattedCountdown,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (periodState.remainingSeconds <= 5) NeonRed else HyperCyan,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Result Celebration Banner (appears after every settled round)
                item {
                    AnimatedVisibility(
                        visible = lastResultBanner != null,
                        enter = fadeIn() + scaleIn(initialScale = 0.94f),
                        exit = fadeOut()
                    ) {
                        lastResultBanner?.let { result ->
                            val isWin = result.wonCoins > 0
                            val bannerAccent = if (isWin) NeonGreen else HyperCyan
                            Glass3DCard(
                                modifier = Modifier.fillMaxWidth(),
                                accentColor = bannerAccent,
                                cornerRadius = 18.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        NumberBall3D(
                                            digit = result.digit,
                                            selected = true,
                                            sizeDp = 50,
                                            onClick = {}
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (isWin) {
                                                    Icon(
                                                        imageVector = Icons.Default.EmojiEvents,
                                                        contentDescription = null,
                                                        tint = NeonGreen,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Text(
                                                    text = if (isWin) "DEMO WIN +${result.wonCoins} COINS!" else "RESULT: #${result.digit} (${result.size})",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = bannerAccent
                                                )
                                            }
                                            Text(
                                                text = "${result.periodId} • ${result.colors.joinToString(" + ")} • ${result.size}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // WinGo Selection Board (Color + 0-9 Balls + Big/Small + Demo Coin Chips)
                item {
                    Glass3DCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = HyperCyan,
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // 1. Color Row: Green / Violet / Red
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Triple("GREEN", NeonGreen, "2x"),
                                    Triple("VIOLET", NeonPurple, "4.5x"),
                                    Triple("RED", NeonRed, "2x")
                                ).forEach { (label, accent, mult) ->
                                    val active = selectedPick == DemoPick.ColorPick(label)
                                    Surface(
                                        onClick = { selectedPick = DemoPick.ColorPick(label) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (active) accent.copy(alpha = 0.34f) else accent.copy(alpha = 0.14f),
                                        border = BorderStroke(if (active) 2.dp else 1.dp, accent),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp)
                                            .testTag("wingo_color_${label.lowercase()}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = Color.White
                                            )
                                            Text(
                                                text = "$mult Coins",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. 0–9 Glossy WinGo Balls Grid (2 rows of 5)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(0..4, 5..9).forEach { rowRange ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        rowRange.forEach { digit ->
                                            NumberBall3D(
                                                digit = digit,
                                                selected = selectedPick == DemoPick.NumberPick(digit),
                                                sizeDp = 52,
                                                onClick = { selectedPick = DemoPick.NumberPick(digit) }
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. BIG (5-9) / SMALL (0-4) Bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf(
                                    Triple("BIG", "5 – 9", StatusWarningAmber),
                                    Triple("SMALL", "0 – 4", NeonBlue)
                                ).forEach { (sizeLabel, rangeText, accent) ->
                                    val active = selectedPick == DemoPick.SizePick(sizeLabel)
                                    Surface(
                                        onClick = { selectedPick = DemoPick.SizePick(sizeLabel) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) accent.copy(alpha = 0.30f) else accent.copy(alpha = 0.12f),
                                        border = BorderStroke(if (active) 2.dp else 1.dp, accent),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 52.dp)
                                            .testTag("wingo_size_${sizeLabel.lowercase()}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = sizeLabel,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = Color.White
                                            )
                                            Text(
                                                text = "$rangeText • 2x Coins",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent
                                            )
                                        }
                                    }
                                }
                            }

                            // 4. Demo Coin Stake Chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(10, 50, 100, 500, 1000).forEach { chip ->
                                    val active = selectedStake == chip
                                    Surface(
                                        onClick = { selectedStake = chip },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) NeonGreen.copy(alpha = 0.25f) else VoidDeep.copy(alpha = 0.85f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) NeonGreen else GlassOutline.copy(alpha = 0.6f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$chip",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (active) NeonGreen else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            if (activeWager != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = NeonGreen.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "ACTIVE DEMO PICK: ${activeWager!!.pick.displayLabel()} • ${activeWager!!.coins} Demo Coins (Waiting for result...)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NeonGreen,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            } else if (statusMessage != null) {
                                Text(
                                    text = statusMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // 5. Place Demo Pick & Spin Instant Result Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NeonButton3D(
                                    text = "LOCK PICK (${selectedPick.displayLabel()})",
                                    icon = Icons.Default.CheckCircle,
                                    accentColor = NeonBlue,
                                    onClick = {
                                        if (activeWager != null) {
                                            statusMessage = "Pick already locked! Tap SPIN NOW or wait for timer."
                                        } else if (demoCoins < selectedStake) {
                                            statusMessage = "Not enough Demo Coins — tap RESET COINS above!"
                                        } else {
                                            demoCoins -= selectedStake
                                            activeWager = ActiveDemoWager(
                                                periodId = periodState.currentPeriodId,
                                                pick = selectedPick,
                                                coins = selectedStake
                                            )
                                            statusMessage = null
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .testTag("wingo_lock_demo_pick_button")
                                )

                                NeonButton3D(
                                    text = "SPIN NOW",
                                    icon = Icons.Default.Bolt,
                                    accentColor = NeonGreen,
                                    onClick = { resolveRound(periodState.currentPeriodId) },
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .testTag("wingo_spin_now_button")
                                )
                            }
                        }
                    }
                }

                // History Table Header
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = HyperCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "WINGO DEMO HISTORY",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = HyperCyan
                        )
                    }
                }

                // Table Column Header
                item {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NeonBlue.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("PERIOD", style = MaterialTheme.typography.labelSmall, color = HyperCyan, modifier = Modifier.weight(1.3f))
                            Text("NUM", style = MaterialTheme.typography.labelSmall, color = HyperCyan, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                            Text("BIG/SMALL", style = MaterialTheme.typography.labelSmall, color = HyperCyan, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                            Text("COLOR", style = MaterialTheme.typography.labelSmall, color = HyperCyan, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
                        }
                    }
                }

                items(roundHistory, key = { "${it.periodId}_${it.digit}_${it.wonCoins}_${roundHistory.indexOf(it)}" }) { rec ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VoidDeep.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, GlassOutline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = rec.periodId,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1.3f)
                            )
                            Text(
                                text = rec.digit.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = primaryBallColor(rec.digit),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(0.6f)
                            )
                            Text(
                                text = rec.size,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (rec.size == "BIG") StatusWarningAmber else NeonBlue,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(0.9f)
                            )
                            Row(
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(0.8f)
                            ) {
                                rec.colors.forEach { c ->
                                    val dotColor = when (c) {
                                        "GREEN" -> NeonGreen
                                        "VIOLET" -> NeonPurple
                                        else -> NeonRed
                                    }
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 4.dp)
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "DEMO MODE ONLY — Virtual Demo Coins have zero monetary value. No deposits, withdrawals, or real-money betting.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun NumberBall3D(
    digit: Int,
    selected: Boolean,
    sizeDp: Int,
    onClick: () -> Unit
) {
    val baseColor = primaryBallColor(digit)
    val hasViolet = digit == 0 || digit == 5
    val bgBrush = if (hasViolet) {
        Brush.linearGradient(listOf(baseColor, NeonPurple))
    } else {
        Brush.radialGradient(listOf(baseColor.copy(alpha = 0.92f), baseColor.copy(alpha = 0.45f)))
    }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = if (selected) 2.5.dp else 1.2.dp,
                color = if (selected) Color.White else baseColor.copy(alpha = 0.85f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag("wingo_ball_$digit"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit.toString(),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            ),
            color = Color.White
        )
    }
}
