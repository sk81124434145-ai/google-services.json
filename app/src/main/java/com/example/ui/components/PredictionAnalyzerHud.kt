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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TimerInterval
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

data class LockedPeriodPrediction(
    val periodId: String,
    val interval: TimerInterval,
    val digit: Int,
    val outcome: String,
    val colorLabel: String,
    val trendIndex: Int,
    val waveSync: Int,
    val parityStrength: Int
)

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

        return LockedPeriodPrediction(
            periodId = periodId,
            interval = interval,
            digit = digit,
            outcome = outcome,
            colorLabel = colorLabel,
            trendIndex = trendIndex,
            waveSync = waveSync,
            parityStrength = parityStrength
        )
    }
}

private val AnalyzerStepTitles = listOf(
    "Period Matrix & Clock Sync",
    "Color Spectrum Wave Scan",
    "Big / Small Parity Calibration",
    "Signal Confidence Lock"
)

@Composable
fun MultiFeatureAnalyzerStage(
    platformLabel: String,
    periodId: String,
    accentColor: Color = HyperCyan,
    totalDurationMs: Long = 1550L,
    onAnalysisFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStep by remember(periodId, platformLabel) { mutableIntStateOf(0) }
    var targetProgress by remember(periodId, platformLabel) { mutableFloatStateOf(0.08f) }

    val smoothProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "analyzer_progress"
    )

    LaunchedEffect(periodId, platformLabel) {
        val stepDelay = (totalDurationMs / 4L).coerceAtLeast(240L)
        activeStep = 0
        targetProgress = 0.24f
        delay(stepDelay)
        activeStep = 1
        targetProgress = 0.52f
        delay(stepDelay)
        activeStep = 2
        targetProgress = 0.78f
        delay(stepDelay)
        activeStep = 3
        targetProgress = 1.0f
        delay(stepDelay)
        onAnalysisFinished()
    }

    val infinite = rememberInfiniteTransition(label = "analyzer_hud_spin")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep"
    )
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 8.dp)
            .testTag("multi_feature_analyzer_stage"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Radar,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "ANALYZING ${platformLabel.uppercase()}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accentColor
            )
        }

        // Radar Scanner + 10-Bar Digit Frequency Spectrum
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier.size(84.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(84.dp)) {
                    val r = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        color = GlassOutline.copy(alpha = 0.55f),
                        radius = r - 4.dp.toPx(),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.35f),
                        radius = r * 0.62f,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    rotate(sweepAngle, pivot = center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, accentColor.copy(alpha = 0.85f), NeonGreen)
                            ),
                            startAngle = 0f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                            size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    text = "${(smoothProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
            }

            // Live 0-9 Spectrum Bars
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(136.dp)
                        .height(54.dp)
                ) {
                    val barCount = 10
                    val spacing = 4.dp.toPx()
                    val barWidth = (size.width - spacing * (barCount - 1)) / barCount
                    for (i in 0 until barCount) {
                        val wave = 0.32f + 0.65f * ((sin(wavePhase + i * 0.72f) + 1f) / 2f)
                        val barH = size.height * wave
                        val barColor = when (i) {
                            0, 5 -> NeonPurple
                            1, 3, 7, 9 -> NeonGreen
                            else -> NeonBlue
                        }
                        drawRoundRect(
                            color = barColor.copy(alpha = 0.88f),
                            topLeft = Offset(i * (barWidth + spacing), size.height - barH),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                }
                Text(
                    text = "SPECTRUM 0–9 • #$periodId",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        // Neon Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(VoidDeep)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(smoothProgress.coerceIn(0.05f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(listOf(ElectricCobalt, accentColor, NeonGreen))
                    )
            )
        }

        // 4 Multi-Feature Diagnostic Steps
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnalyzerStepTitles.forEachIndexed { index, title ->
                val done = index < activeStep || (index == 3 && smoothProgress >= 0.99f)
                val current = index == activeStep && !done
                val rowColor = when {
                    done -> NeonGreen
                    current -> accentColor
                    else -> TextMuted
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.Analytics,
                            contentDescription = null,
                            tint = rowColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (current || done) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (done || current) TextPrimary else TextMuted
                        )
                    }
                    Text(
                        text = when {
                            done -> "OK"
                            current -> "SCANNING"
                            else -> "QUEUED"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = rowColor
                    )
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
                color = StatusWarningAmber
            )
        }
    }
}

@Composable
fun FeatureMetricsStrip(
    prediction: LockedPeriodPrediction,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MetricPillCell(
            label = "TREND",
            value = "${prediction.trendIndex}%",
            color = HyperCyan,
            modifier = Modifier.weight(1f)
        )
        MetricPillCell(
            label = "WAVE SYNC",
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
        border = BorderStroke(1.dp, color.copy(alpha = 0.38f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = color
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
