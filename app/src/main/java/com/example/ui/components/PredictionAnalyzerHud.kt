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
        initialValue = 0.22f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_pulse_1"
    )
    val pulseRadius2 by infinite.animateFloat(
        initialValue = 0.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_pulse_2"
    )
    val hexAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hex_reticle_angle"
    )
    val laserScan by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 980, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_scanline"
    )
    val shimmerX by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress_laser_shimmer"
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
    val scanDigitColor = when {
        scanDigit == 0 || scanDigit == 5 -> NeonPurple
        scanDigit % 2 == 1 -> NeonGreen
        else -> NeonRed
    }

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
            // Dual-Ring Rotating Hex Radar Core + Sweeping Laser + Center Lock-on Digit
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(108.dp)) {
                        val r = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Dual staggered expanding sonar ping rings
                        drawCircle(
                            color = accentColor.copy(alpha = (1f - pulseRadius) * 0.48f),
                            radius = (r - 5.dp.toPx()) * pulseRadius,
                            style = Stroke(width = 1.8.dp.toPx())
                        )
                        drawCircle(
                            color = NeonGreen.copy(alpha = (1f - pulseRadius2) * 0.42f),
                            radius = (r - 5.dp.toPx()) * pulseRadius2,
                            style = Stroke(width = 1.4.dp.toPx())
                        )

                        // Concentric grid rings
                        drawCircle(
                            color = GlassOutline.copy(alpha = 0.65f),
                            radius = r - 4.dp.toPx(),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.30f),
                            radius = r * 0.72f,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = scanDigitColor.copy(alpha = 0.36f),
                            radius = r * 0.44f,
                            style = Stroke(width = 1.3.dp.toPx())
                        )

                        // Perimeter compass tick marks (12 ticks)
                        for (t in 0 until 12) {
                            val angle = t * (PI / 6.0)
                            val innerTick = r - (if (t % 3 == 0) 10.dp.toPx() else 7.dp.toPx())
                            val outerTick = r - 3.dp.toPx()
                            drawLine(
                                color = if (t % 3 == 0) HyperCyan.copy(alpha = 0.75f) else GlassOutline.copy(alpha = 0.6f),
                                start = Offset(
                                    center.x + innerTick * cos(angle).toFloat(),
                                    center.y + innerTick * sin(angle).toFloat()
                                ),
                                end = Offset(
                                    center.x + outerTick * cos(angle).toFloat(),
                                    center.y + outerTick * sin(angle).toFloat()
                                ),
                                strokeWidth = if (t % 3 == 0) 1.6.dp.toPx() else 1.dp.toPx()
                            )
                        }

                        // Rotating hexagonal targeting reticle
                        rotate(hexAngle, pivot = center) {
                            val hexR = r * 0.62f
                            val hexPath = Path()
                            for (i in 0 until 6) {
                                val a = (PI / 3.0) * i
                                val px = center.x + hexR * cos(a).toFloat()
                                val py = center.y + hexR * sin(a).toFloat()
                                if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
                            }
                            hexPath.close()
                            drawPath(
                                path = hexPath,
                                color = NeonGold.copy(alpha = 0.42f),
                                style = Stroke(width = 1.3.dp.toPx())
                            )
                        }

                        // Crosshairs
                        drawLine(
                            color = accentColor.copy(alpha = 0.24f),
                            start = Offset(center.x, 6.dp.toPx()),
                            end = Offset(center.x, size.height - 6.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = accentColor.copy(alpha = 0.24f),
                            start = Offset(6.dp.toPx(), center.y),
                            end = Offset(size.width - 6.dp.toPx(), center.y),
                            strokeWidth = 1.dp.toPx()
                        )

                        // Outer sweeping arc + blip dot
                        rotate(sweepAngle, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Color.Transparent, accentColor.copy(alpha = 0.92f), NeonGreen)
                                ),
                                startAngle = 0f,
                                sweepAngle = 135f,
                                useCenter = false,
                                topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                                size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                                style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round)
                            )
                            val blipX = center.x + (r - 12.dp.toPx())
                            drawCircle(color = NeonGreen, radius = 3.4.dp.toPx(), center = Offset(blipX, center.y))
                        }

                        // Counter-rotating inner ring + secondary blip
                        rotate(counterSweep, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Color.Transparent, NeonPurple.copy(alpha = 0.88f), HyperCyan)
                                ),
                                startAngle = 30f,
                                sweepAngle = 105f,
                                useCenter = false,
                                topLeft = Offset(15.dp.toPx(), 15.dp.toPx()),
                                size = Size(size.width - 30.dp.toPx(), size.height - 30.dp.toPx()),
                                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // Sweeping horizontal laser scanline with glowing gradient tail
                        val laserY = 8.dp.toPx() + (size.height - 16.dp.toPx()) * laserScan
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, NeonGreen.copy(alpha = 0.24f), Color.Transparent),
                                startY = laserY - 12.dp.toPx(),
                                endY = laserY + 12.dp.toPx()
                            ),
                            topLeft = Offset(0f, laserY - 12.dp.toPx()),
                            size = Size(size.width, 24.dp.toPx())
                        )
                        drawLine(
                            color = NeonGreen.copy(alpha = 0.9f),
                            start = Offset(6.dp.toPx(), laserY),
                            end = Offset(size.width - 6.dp.toPx(), laserY),
                            strokeWidth = 1.6.dp.toPx()
                        )
                    }

                    // Center lock-on digit wheel + % + Azimuth
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = scanDigit.toString(),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = scanDigitColor
                        )
                        Text(
                            text = "${(smoothProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "AZ ${sweepAngle.toInt()}°",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 7.5.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = accentColor
                        )
                    }
                }
            }

            // Dual-Channel Oscilloscope Wave + Peak-Hold 10-Bar Spectrum
            Column(
                modifier = Modifier.weight(1f).padding(start = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VoidDeep.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Dual-channel sine oscilloscope with vertical laser cursor
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val midY = h / 2f

                            val path1 = Path()
                            val path2 = Path()
                            val samples = 40
                            for (i in 0..samples) {
                                val t = i.toFloat() / samples.toFloat()
                                val x = t * w
                                val y1 = midY + sin(wavePhase * 1.4f + t * 10.5f) * (h * 0.37f)
                                val y2 = midY + cos(wavePhase + t * 7.8f) * (h * 0.25f)
                                if (i == 0) {
                                    path1.moveTo(x, y1)
                                    path2.moveTo(x, y2)
                                } else {
                                    path1.lineTo(x, y1)
                                    path2.lineTo(x, y2)
                                }
                            }
                            // Faint center reference line
                            drawLine(
                                color = GlassOutline.copy(alpha = 0.35f),
                                start = Offset(0f, midY),
                                end = Offset(w, midY),
                                strokeWidth = 0.8.dp.toPx()
                            )
                            drawPath(
                                path = path2,
                                color = NeonPurple.copy(alpha = 0.62f),
                                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = path1,
                                color = accentColor,
                                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Vertical laser cursor sweeping across waveform
                            val cursorX = w * shimmerX
                            drawLine(
                                color = NeonGreen.copy(alpha = 0.72f),
                                start = Offset(cursorX, 0f),
                                end = Offset(cursorX, h),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }

                        // 10-Bar Digit Frequency Equalizer with Peak-Hold Dots
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            val barCount = 10
                            val spacing = 3.5.dp.toPx()
                            val barWidth = ((size.width - spacing * (barCount - 1)) / barCount).coerceAtLeast(3f)
                            for (i in 0 until barCount) {
                                val isCurrentDigit = i == scanDigit
                                val wave = 0.26f + 0.64f * ((sin(wavePhase + i * 0.78f) + 1f) / 2f)
                                val boost = if (isCurrentDigit) 0.88f else wave
                                val barH = size.height * boost
                                val barLeft = i * (barWidth + spacing)
                                val barTop = size.height - barH
                                val barColor = when {
                                    isCurrentDigit -> NeonGold
                                    i == 0 || i == 5 -> NeonPurple
                                    i % 2 == 1 -> NeonGreen
                                    else -> NeonRed
                                }
                                drawRoundRect(
                                    color = barColor.copy(alpha = if (isCurrentDigit) 1f else 0.78f),
                                    topLeft = Offset(barLeft, barTop),
                                    size = Size(barWidth, barH),
                                    cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                                )
                                // Glowing peak-hold indicator dot floating above each bar
                                val peakTop = (barTop - 4.5.dp.toPx()).coerceAtLeast(1.5.dp.toPx())
                                drawCircle(
                                    color = if (isCurrentDigit) Color.White else barColor,
                                    radius = 1.8.dp.toPx(),
                                    center = Offset(barLeft + barWidth / 2f, peakTop)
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

        // Master Neon Progress Bar with Moving Laser Shimmer
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(999.dp))
        ) {
            val corner = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = VoidDeep,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = corner
            )
            val fillW = (size.width * smoothProgress.coerceIn(0.06f, 1f))
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(ElectricCobalt, accentColor, NeonGreen)),
                topLeft = Offset.Zero,
                size = Size(fillW, size.height),
                cornerRadius = corner
            )
            // Sweeping laser shimmer beam across active progress bar
            val beamW = (fillW * 0.28f).coerceAtLeast(18.dp.toPx())
            val beamLeft = (fillW + beamW) * shimmerX - beamW
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.78f), Color.Transparent),
                    startX = beamLeft,
                    endX = beamLeft + beamW
                ),
                topLeft = Offset(beamLeft.coerceAtLeast(0f), 0f),
                size = Size(
                    width = ((beamLeft + beamW).coerceAtMost(fillW) - beamLeft.coerceAtLeast(0f)).coerceAtLeast(0f),
                    height = size.height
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
