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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.TimerInterval
import com.example.ui.components.Glass3DCard
import com.example.ui.components.PeriodSystemHudCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.rememberDemoPeriodState
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import com.example.ui.theme.numberAccentColor

private enum class HistoryFilter(val label: String) {
    ALL("ALL"),
    BIG("BIG (5-9)"),
    SMALL("SMALL (0-4)"),
    SAMPLE("DEMO"),
    MANUAL("MANUAL")
}

@Composable
fun HistoryScreen(
    historyEntries: List<GameHistoryEntry>,
    onDeleteEntry: (String) -> Unit
) {
    var selectedInterval by rememberSaveable { mutableStateOf(TimerInterval.SEC_30) }
    var selectedFilter by rememberSaveable { mutableStateOf(HistoryFilter.ALL) }
    val periodState = rememberDemoPeriodState(selectedInterval)

    val filteredEntries = remember(historyEntries, selectedFilter) {
        when (selectedFilter) {
            HistoryFilter.ALL -> historyEntries
            HistoryFilter.BIG -> historyEntries.filter { it.outcome == "BIG" }
            HistoryFilter.SMALL -> historyEntries.filter { it.outcome == "SMALL" }
            HistoryFilter.SAMPLE -> historyEntries.filter { it.sourceType == "SAMPLE" }
            HistoryFilter.MANUAL -> historyEntries.filter { it.sourceType == "MANUAL" }
        }
    }

    val totalCount = historyEntries.size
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
                        text = "DEMO HISTORY TABLE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = HyperCyan
                    )
                    Text(
                        text = "Period Number Archive & Simulated Round Records",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                StatusBadgePill(label = "$totalCount LOGS", color = NeonBlue, pulsing = false)
            }
        }

        item {
            PeriodSystemHudCard(
                periodState = periodState,
                selectedInterval = selectedInterval,
                onSelectInterval = { selectedInterval = it }
            )
        }

        // Summary metrics row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HistoryStatCard("TOTAL DEMO", totalCount.toString(), NeonBlue, Modifier.weight(1f))
                HistoryStatCard("BIG (5–9)", bigCount.toString(), NeonGreen, Modifier.weight(1f))
                HistoryStatCard("SMALL (0–4)", smallCount.toString(), NeonPurple, Modifier.weight(1f))
            }
        }

        // Filter pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryFilter.entries.forEach { filter ->
                    val selected = filter == selectedFilter
                    Surface(
                        onClick = { selectedFilter = filter },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) NeonBlue.copy(alpha = 0.24f) else VoidDeep.copy(alpha = 0.82f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) HyperCyan else GlassOutline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("history_filter_${filter.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) HyperCyan else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Structured Table Header
        item {
            Glass3DCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonBlue) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VoidDeep.copy(alpha = 0.85f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PERIOD / GAME",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = HyperCyan,
                            modifier = Modifier.weight(1.5f)
                        )
                        Text(
                            text = "DIGIT",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = HyperCyan,
                            modifier = Modifier.width(50.dp)
                        )
                        Text(
                            text = "SIZE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = HyperCyan,
                            modifier = Modifier.width(66.dp)
                        )
                        Spacer(modifier = Modifier.width(36.dp))
                    }
                    HorizontalDivider(color = GlassOutline.copy(alpha = 0.55f))

                    if (filteredEntries.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "No matching demo records yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "Generate simulated rounds in Number Prediction, Big Small, or any Game Platform to populate this table.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        if (filteredEntries.isNotEmpty()) {
            items(filteredEntries, key = { it.id.ifBlank { "${it.periodCode}_${it.resultNumber}" } }) { entry ->
                val digit = entry.resultNumber.toInt().coerceIn(0, 9)
                val digitColor = numberAccentColor(digit)
                val sizeColor = if (entry.outcome == "BIG") NeonGreen else NeonPurple
                val gameName = GameModule.fromId(entry.gameId).displayName

                Glass3DCard(modifier = Modifier.fillMaxWidth(), accentColor = digitColor.copy(alpha = 0.7f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(
                                text = entry.periodCode,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$gameName • ${entry.timerSeconds}s • ${entry.sourceType}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier.width(50.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = digitColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.2.dp, digitColor),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = digit.toString(),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = digitColor
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.width(66.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            StatusBadgePill(
                                label = entry.outcome,
                                color = sizeColor,
                                pulsing = false
                            )
                        }

                        IconButton(
                            onClick = { if (entry.id.isNotBlank()) onDeleteEntry(entry.id) },
                            modifier = Modifier.testTag("history_delete_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete demo record",
                                tint = NeonRed.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun HistoryStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Glass3DCard(modifier = modifier, accentColor = accent) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
