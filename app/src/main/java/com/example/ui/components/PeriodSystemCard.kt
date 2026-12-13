package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TimerInterval
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PeriodClockState(
    val currentPeriodId: String,
    val previousPeriodIds: List<String>,
    val remainingSeconds: Int,
    val totalSeconds: Int,
    val interval: TimerInterval
) {
    val progress: Float
        get() = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)

    val formattedCountdown: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return String.format(Locale.US, "%02d:%02d", mins, secs)
        }
}

object DemoPeriodClock {
    fun compute(interval: TimerInterval, nowMillis: Long = System.currentTimeMillis()): PeriodClockState {
        val totalSec = interval.seconds
        val epochSec = nowMillis / 1000L
        val secondsInDay = epochSec % 86_400L
        val roundIndex = (secondsInDay / totalSec) + 1L
        val elapsedInRound = (secondsInDay % totalSec).toInt()
        val remaining = (totalSec - elapsedInRound).coerceIn(1, totalSec)

        val dateFmt = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val datePrefix = dateFmt.format(Date(nowMillis))
        val intervalCode = when (interval) {
            TimerInterval.SEC_30 -> "30"
            TimerInterval.MIN_1 -> "60"
            TimerInterval.MIN_2 -> "12"
        }

        fun formatPeriod(index: Long): String {
            val safeIdx = index.coerceAtLeast(1L)
            return "$datePrefix$intervalCode${String.format(Locale.US, "%04d", safeIdx)}"
        }

        val currentId = formatPeriod(roundIndex)
        val prevIds = (1..3).map { offset ->
            formatPeriod((roundIndex - offset).coerceAtLeast(1L))
        }

        return PeriodClockState(
            currentPeriodId = currentId,
            previousPeriodIds = prevIds,
            remainingSeconds = remaining,
            totalSeconds = totalSec,
            interval = interval
        )
    }

    /**
     * Deterministic 32-bit hash shared identically with web/index.html so the
     * Android app and standalone WinGo Demo Website produce the exact same
     * simulated digit (0-9), BIG/SMALL, and Color for every Period ID.
     */
    fun syncedDemoDigitForPeriod(periodId: String): Int {
        val input = "PRED5_DEMO_SYNC:$periodId"
        var h = 0x811c9dc5.toInt()
        for (ch in input) {
            h = h xor (ch.code and 0xFF)
            h *= 0x01000193
        }
        h = h xor (h ushr 16)
        h *= 0x7feb352d
        h = h xor (h ushr 15)
        h *= 0x846ca68b.toInt()
        h = h xor (h ushr 16)
        val unsigned = h.toLong() and 0xFFFFFFFFL
        return (unsigned % 10L).toInt()
    }
}

@Composable
fun rememberDemoPeriodState(interval: TimerInterval): PeriodClockState {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(interval) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val waitMs = 1000L - (nowMillis % 1000L)
            delay(waitMs.coerceIn(100L, 1000L))
        }
    }
    return remember(interval, nowMillis / 1000L) {
        DemoPeriodClock.compute(interval, nowMillis)
    }
}

@Composable
fun PeriodSystemHudCard(
    periodState: PeriodClockState,
    selectedInterval: TimerInterval,
    onSelectInterval: (TimerInterval) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val isUrgent = periodState.remainingSeconds <= 5
    val timerColor = if (isUrgent) NeonRed else NeonGreen

    Glass3DCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = if (isUrgent) NeonRed else NeonBlue
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tag,
                        contentDescription = null,
                        tint = HyperCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "PERIOD NUMBER",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = HyperCyan
                    )
                }
                StatusBadgePill(
                    label = "LIVE ROUND",
                    color = NeonGreen,
                    pulsing = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CURRENT PERIOD ID",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = periodState.currentPeriodId,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.testTag("current_period_id_text")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = timerColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, timerColor.copy(alpha = 0.78f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Round countdown",
                            tint = timerColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = periodState.formattedCountdown,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = timerColor,
                            modifier = Modifier.testTag("period_countdown_text")
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { periodState.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = timerColor,
                trackColor = VoidDeep.copy(alpha = 0.9f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimerInterval.entries.forEach { interval ->
                    val selected = interval == selectedInterval
                    Surface(
                        onClick = { onSelectInterval(interval) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) NeonBlue.copy(alpha = 0.24f) else VoidDeep.copy(alpha = 0.78f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) HyperCyan else GlassOutline.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("period_interval_${interval.seconds}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = interval.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) HyperCyan else TextSecondary
                            )
                        }
                    }
                }
            }

            if (!compact) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PREVIOUS PERIODS (AUTO-GENERATED)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        periodState.previousPeriodIds.forEach { prevId ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ObsidianBlack.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, GlassOutline.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = prevId.takeLast(8),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
