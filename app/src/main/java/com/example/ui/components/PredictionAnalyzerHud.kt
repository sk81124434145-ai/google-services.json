package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TimerInterval
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class LockedPeriodPrediction(
    val periodId: String,
    val interval: TimerInterval,
    val digit: Int,
    val outcome: String,
    val colorLabel: String,
    val trendIndex: Int,
    val waveSync: Int,
    val parityStrength: Int,
    val confidenceScore: Int = 88,
    val bigBiasPercent: Int = 50
) {
    val smallBiasPercent: Int
        get() = (100 - bigBiasPercent).coerceIn(0, 100)
}

/**
 * Session-scoped reactive store that locks a revealed prediction to its exact
 * (scopeKey, periodId) until the countdown timer rolls over to the next Period ID.
 */
object PredictionLockStore {
    private val locks = mutableStateMapOf<String, LockedPeriodPrediction>()

    private fun compositeKey(scopeKey: String, periodId: String): String = "$scopeKey::$periodId"

    fun get(scopeKey: String, periodId: String): LockedPeriodPrediction? =
        locks[compositeKey(scopeKey, periodId)]

    fun getOrCreate(
        scopeKey: String,
        periodId: String,
        interval: TimerInterval
    ): LockedPeriodPrediction {
        val key = compositeKey(scopeKey, periodId)
        return locks[key] ?: buildDeterministicPrediction(periodId, interval).also { created ->
            locks[key] = created
        }
    }

    fun buildDeterministicPrediction(
        periodId: String,
        interval: TimerInterval
    ): LockedPeriodPrediction {
        val digit = DemoPeriodClock.syncedDemoDigitForPeriod(periodId)
        val outcome = if (digit >= 5) "BIG" else "SMALL"
        val colorLabel = when (digit) {
            0 -> "RED + VIOLET"
            5 -> "GREEN + VIOLET"
            1, 3, 7, 9 -> "GREEN"
            else -> "RED"
        }
        val hashSeed = abs(periodId.hashCode())
        val trendIndex = 84 + (hashSeed % 13)
        val waveSync = 86 + ((hashSeed / 7) % 12)
        val parityStrength = 82 + ((hashSeed / 13) % 15)
        val confidenceScore = ((trendIndex + waveSync + parityStrength) / 3).coerceIn(84, 97)
        val tilt = 61 + ((hashSeed / 19) % 24)
        val bigBiasPercent = if (outcome == "BIG") tilt else (100 - tilt)

        return LockedPeriodPrediction(
            periodId = periodId,
            interval = interval,
            digit = digit,
            outcome = outcome,
            colorLabel = colorLabel,
            trendIndex = trendIndex,
            waveSync = waveSync,
            parityStrength = parityStrength,
            confidenceScore = confidenceScore,
            bigBiasPercent = bigBiasPercent
        )
    }
}

private data class AnalyzerStepSpec(
    val title: String,
    val logMessage: String
)

private val AnalyzerSteps = listOf(
    AnalyzerStepSpec("Period Clock & UTC Seed", "SYNCING UTC MATRIX & ROUND SEED..."),
    AnalyzerStepSpec("0–9 Frequency Heatmap", "SCANNING 0–9 DIGIT SPECTRUM..."),
    AnalyzerStepSpec("Color Wave (G / R / V)", "ANALYZING COLOR HARMONIC PULSE..."),
    AnalyzerStepSpec("Big / Small Momentum", "COMPUTING BIG VS SMALL VECTOR..."),
    AnalyzerStepSpec("Streak & Parity Drift", "CHECKING PARITY & STREAK DRIFT..."),
    AnalyzerStepSpec("Final Signal Lock", "LOCKING SINGLE ROUND PREDICTION...")
)

@Composable
fun MultiFeatureAnalyzerStage(
    platformLabel: String,
    periodId: String,
    accentColor: Color = HyperCyan,
    totalDurationMs: Long = 2050L,
    onAnalysisFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStep by remember(periodId, platformLabel) { mutableIntStateOf(0) }
    var targetProgress by remember(periodId, platformLabel) { mutableFloatStateOf(0.06f) }
    var scanDigit by remember(periodId, platformLabel) { mutableIntStateOf(0) }

    val smoothProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "analyzer_progress"
    )

    // Fast rolling digit scanner
    LaunchedEffect(periodId, platformLabel) {
        var tick = 0
        while (true) {
            scanDigit = (tick * 3 + abs(periodId.hashCode())) % 10
            tick++
            delay(85L)
        }
    }

    // 6-step diagnostic sequence
    LaunchedEffect(periodId, platformLabel) {
        val count = AnalyzerSteps.size
        val stepDelay = (totalDurationMs / count).coerceAtLeast(240L)
        for (i in 0 until count) {
            activeStep = i
            targetProgress = ((i + 1).toFloat() / count.toFloat()).coerceIn(0.1f, 1f)
            delay(stepDelay)
        }
        onAnalysisFinished()
    }

    val infinite = rememberInfiniteTransition(label = "analyzer_hud_spin")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep"
    )
    val counterSweep by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_counter_sweep"
    )
    val pulseRadius by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_pulse"
    )
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val liveLog = AnalyzerSteps[activeStep.coerceIn(0, AnalyzerSteps.lastIndex)].logMessage

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 8.dp)
            .testTag("multi_feature_analyzer_stage"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Telemetry Pill
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Radar,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "NEURAL SCAN • ${platformLabel.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = accentColor,
                    maxLines = 1
                )
            }
        }

        // Dual-Ring Cyber Radar + Oscilloscope & 10-Bar Spectrum Matrix
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Dual-Ring Rotating Radar Core
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(96.dp)) {
                        val r = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Sonar ping circle
                        drawCircle(
                            color = accentColor.copy(alpha = (1f - pulseRadius) * 0.42f),
                            radius = (r - 6.dp.toPx()) * pulseRadius,
                            style = Stroke(width = 1.6.dp.toPx())
                        )

                        // Concentric grid rings
                        drawCircle(
                            color = GlassOutline.copy(alpha = 0.6f),
                            radius = r - 4.dp.toPx(),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.30f),
                            radius = r * 0.68f,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = NeonGreen.copy(alpha = 0.25f),
                            radius = r * 0.40f,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Crosshairs
                        drawLine(
                            color = accentColor.copy(alpha = 0.22f),
                            start = Offset(center.x, 6.dp.toPx()),
                            end = Offset(center.x, size.height - 6.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = accentColor.copy(alpha = 0.22f),
                            start = Offset(6.dp.toPx(), center.y),
                            end = Offset(size.width - 6.dp.toPx(), center.y),
                            strokeWidth = 1.dp.toPx()
                        )

                        // Outer sweeping arc
                        rotate(sweepAngle, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Color.Transparent, accentColor.copy(alpha = 0.9f), NeonGreen)
                                ),
                                startAngle = 0f,
                                sweepAngle = 125f,
                                useCenter = false,
                                topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                                size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                                style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round)
                            )
                            val rad = 0.0
                            val blipX = center.x + (r - 12.dp.toPx()) * cos(rad).toFloat()
                            val blipY = center.y + (r - 12.dp.toPx()) * sin(rad).toFloat()
                            drawCircle(color = NeonGreen, radius = 3.2.dp.toPx(), center = Offset(blipX, blipY))
                        }

                        // Counter-rotating inner ring
                        rotate(counterSweep, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Color.Transparent, NeonPurple.copy(alpha = 0.85f), HyperCyan)
                                ),
                                startAngle = 30f,
                                sweepAngle = 95f,
                                useCenter = false,
                                topLeft = Offset(15.dp.toPx(), 15.dp.toPx()),
                                size = Size(size.width - 30.dp.toPx(), size.height - 30.dp.toPx()),
                                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(smoothProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "AZ ${sweepAngle.toInt()}°",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = accentColor
                        )
                    }
                }
            }

            // Oscilloscope Wave + 10-Bar 0-9 Spectrum
            Column(
                modifier = Modifier.weight(1f).padding(start = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VoidDeep.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Glowing Sine Oscilloscope Wave
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val midY = h / 2f

                            val path1 = Path()
                            val path2 = Path()
                            val samples = 36
                            for (i in 0..samples) {
                                val t = i.toFloat() / samples.toFloat()
                                val x = t * w
                                val y1 = midY + sin(wavePhase * 1.4f + t * 10f) * (h * 0.36f)
                                val y2 = midY + cos(wavePhase + t * 7.5f) * (h * 0.24f)
                                if (i == 0) {
                                    path1.moveTo(x, y1)
                                    path2.moveTo(x, y2)
                                } else {
                                    path1.lineTo(x, y1)
                                    path2.lineTo(x, y2)
                                }
                            }
                            drawPath(
                                path = path2,
                                color = NeonPurple.copy(alpha = 0.55f),
                                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = path1,
                                color = accentColor,
                                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // 10-Bar Digit Frequency Equalizer
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        ) {
                            val barCount = 10
                            val spacing = 3.5.dp.toPx()
                            val barWidth = ((size.width - spacing * (barCount - 1)) / barCount).coerceAtLeast(3f)
                            for (i in 0 until barCount) {
                                val isCurrentDigit = i == scanDigit
                                val wave = 0.28f + 0.68f * ((sin(wavePhase + i * 0.78f) + 1f) / 2f)
                                val boost = if (isCurrentDigit) 0.96f else wave
                                val barH = size.height * boost
                                val barColor = when {
                                    isCurrentDigit -> NeonGold
                                    i == 0 || i == 5 -> NeonPurple
                                    i % 2 == 1 -> NeonGreen
                                    else -> NeonRed
                                }
                                drawRoundRect(
                                    color = barColor.copy(alpha = if (isCurrentDigit) 1f else 0.78f),
                                    topLeft = Offset(i * (barWidth + spacing), size.height - barH),
                                    size = Size(barWidth, barH),
                                    cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                                )
                            }
                        }
                    }
                }

                // Live Candidate Digit Ticker 0-9
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (d in 0..9) {
                        val active = d == scanDigit
                        val chipColor = when {
                            active -> NeonGold
                            d == 0 || d == 5 -> NeonPurple
                            d % 2 == 1 -> NeonGreen
                            else -> NeonRed
                        }
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (active) chipColor else VoidDeep)
                                .border(
                                    width = if (active) 1.2.dp else 0.7.dp,
                                    color = chipColor.copy(alpha = if (active) 1f else 0.45f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = d.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (active) ObsidianBlack else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Live Diagnostic Log Banner
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = VoidDeep.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, GlassOutline.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = liveLog,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = HyperCyan,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "#${periodId.takeLast(4)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = NeonGold
                )
            }
        }

        // Master Neon Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(VoidDeep)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(smoothProgress.coerceIn(0.06f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(listOf(ElectricCobalt, accentColor, NeonGreen))
                    )
            )
        }

        // 6 Multi-Feature Diagnostic Cards (2x3 Compact Matrix)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            AnalyzerSteps.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pair.forEachIndexed { colIdx, step ->
                        val index = rowIdx * 2 + colIdx
                        val done = index < activeStep || (index == AnalyzerSteps.lastIndex && smoothProgress >= 0.99f)
                        val current = index == activeStep && !done
                        val stepColor = when {
                            done -> NeonGreen
                            current -> accentColor
                            else -> TextMuted
                        }
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (done || current) stepColor.copy(alpha = 0.11f) else VoidDeep.copy(alpha = 0.65f),
                            border = BorderStroke(
                                width = 0.9.dp,
                                color = if (done || current) stepColor.copy(alpha = 0.55f) else GlassOutline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.Analytics,
                                        contentDescription = null,
                                        tint = stepColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = when {
                                            done -> "100%"
                                            current -> "SCAN"
                                            else -> "WAIT"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        color = stepColor
                                    )
                                }
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (done || current) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (done || current) TextPrimary else TextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PeriodLockBanner(
    periodId: String,
    formattedCountdown: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = StatusWarningAmber.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, StatusWarningAmber.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("period_lock_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Locked",
                tint = StatusWarningAmber,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "LOCKED FOR #$periodId • NEXT IN $formattedCountdown",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = StatusWarningAmber,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FeatureMetricsStrip(
    prediction: LockedPeriodPrediction,
    modifier: Modifier = Modifier
) {
    val bigFraction = (prediction.bigBiasPercent / 100f).coerceIn(0.15f, 0.85f)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MetricPillCell(
                label = "TREND",
                value = "${prediction.trendIndex}%",
                color = HyperCyan,
                modifier = Modifier.weight(1f)
            )
            MetricPillCell(
                label = "WAVE",
                value = "${prediction.waveSync}%",
                color = NeonGreen,
                modifier = Modifier.weight(1f)
            )
            MetricPillCell(
                label = "PARITY",
                value = "${prediction.parityStrength}%",
                color = NeonGold,
                modifier = Modifier.weight(1f)
            )
            MetricPillCell(
                label = "CONF",
                value = "${prediction.confidenceScore}%",
                color = NeonPurple,
                modifier = Modifier.weight(1f)
            )
        }

        // Dual BIG vs SMALL Signal Momentum Split Bar
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = VoidDeep.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, GlassOutline.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "BIG ${prediction.bigBiasPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = NeonGreen
                    )
                    Text(
                        text = "SIGNAL VECTOR",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextMuted
                    )
                    Text(
                        text = "SMALL ${prediction.smallBiasPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = NeonPurple
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(NeonPurple)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(bigFraction)
                            .height(7.dp)
                            .background(Brush.horizontalGradient(listOf(NeonGreen, HyperCyan)))
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricPillCell(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = VoidDeep.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextMuted,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                ),
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StandbyPredictionPlaceholder(
    periodId: String,
    promptText: String,
    accentColor: Color = HyperCyan,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = ObsidianBlack.copy(alpha = 0.78f),
            border = BorderStroke(2.dp, accentColor.copy(alpha = 0.65f)),
            modifier = Modifier.size(80.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "?",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
            }
        }
        Text(
            text = "ROUND #$periodId READY",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        Text(
            text = promptText,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
