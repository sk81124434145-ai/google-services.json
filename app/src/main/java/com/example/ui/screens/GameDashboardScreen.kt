package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonButton3D
import com.example.ui.components.SkullHologramCore
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.UniqueGameEmblem
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.StatusConnectedBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep

private enum class DashboardFilter(val label: String) {
    ALL("ALL MODULES"),
    CORE_GRID("BIG / SMALL"),
    ARENA("CARDS & BINGO"),
    LOGGED("LOGGED")
}

@Composable
fun GameDashboardScreen(
    telemetry: DeviceTelemetry,
    activeKeyCode: String?,
    isAdmin: Boolean,
    historyEntries: List<GameHistoryEntry>,
    onSelectGame: (GameModule) -> Unit,
    onOpenDeviceTab: () -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    val latestByGame = remember(historyEntries) {
        historyEntries.groupBy { it.gameId }.mapValues { it.value.firstOrNull() }
    }
    var selectedFilter by rememberSaveable { mutableStateOf(DashboardFilter.ALL) }

    val visibleGames = remember(selectedFilter, latestByGame) {
        when (selectedFilter) {
            DashboardFilter.ALL -> GameModule.entries
            DashboardFilter.CORE_GRID -> GameModule.entries.filter {
                it != GameModule.DRAGON_TIGER && it != GameModule.BINGO
            }
            DashboardFilter.ARENA -> listOf(GameModule.DRAGON_TIGER, GameModule.BINGO)
            DashboardFilter.LOGGED -> GameModule.entries.filter { latestByGame.containsKey(it.id) }
        }
    }

    val deviceColor = if (telemetry.isHealthyAndConnected) StatusConnectedBlue else StatusDisconnectedRed

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 164.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("game_dashboard_grid"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. JARVIS Holographic Command Center Hero Banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            CommandCenterHeroCard(
                activeKeyCode = activeKeyCode,
                isAdmin = isAdmin,
                telemetry = telemetry,
                totalLoggedCount = historyEntries.size,
                deviceColor = deviceColor
            )
        }

        // 2. Quick-Command Tiles (Device Connect + Admin Dashboard for verified owner only)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickCommandTile(
                    title = "DEVICE LINK",
                    subtitle = telemetry.deviceName,
                    badge = if (telemetry.isHealthyAndConnected) "CONNECTED" else "OFFLINE",
                    accentColor = deviceColor,
                    icon = Icons.Default.Devices,
                    onClick = onOpenDeviceTab,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_device_banner")
                )

                if (isAdmin) {
                    QuickCommandTile(
                        title = stringResource(R.string.admin_panel_title),
                        subtitle = "Keys & Devices",
                        badge = "ADMIN ACTIVE",
                        accentColor = StatusVerifiedCyan,
                        icon = Icons.Default.AdminPanelSettings,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_admin_panel_button")
                    )
                }
            }
        }

        // 3. Section Header + Interactive Filter Chips
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "3D GAME MODULES",
                            style = MaterialTheme.typography.headlineMedium,
                            color = HyperCyan
                        )
                        Text(
                            text = "Dedicated 30S · 1M · 2M timers & result history per module",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NeonBlue.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${visibleGames.size} / ${GameModule.entries.size}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = HyperCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardFilter.entries.forEach { filter ->
                        val selected = selectedFilter == filter
                        val label = when (filter) {
                            DashboardFilter.ALL -> "${filter.label} (${GameModule.entries.size})"
                            DashboardFilter.LOGGED -> "${filter.label} (${latestByGame.size})"
                            else -> filter.label
                        }
                        Surface(
                            onClick = { selectedFilter = filter },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) NeonBlue.copy(alpha = 0.22f) else VoidDeep.copy(alpha = 0.85f),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) HyperCyan else GlassOutline
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_filter_${filter.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) HyperCyan else TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Filtered 3D Game Module Cards (or friendly empty state for LOGGED filter)
        if (visibleGames.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Glass3DCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = NeonBlue
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = NeonBlue,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "No results logged yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Open any game module to record sample or manual results into your history.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        NeonButton3D(
                            text = "SHOW ALL 8 MODULES",
                            filled = false,
                            onClick = { selectedFilter = DashboardFilter.ALL },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            items(visibleGames, key = { it.id }) { game ->
                val lastEntry = latestByGame[game.id]
                GameModuleCard(
                    game = game,
                    lastEntry = lastEntry,
                    onClick = { onSelectGame(game) }
                )
            }
        }

        // 5. Transparent Sample/Manual Disclaimer Footer
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(R.string.sample_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.padding(top = 6.dp, bottom = 14.dp)
            )
        }
    }
}

@Composable
private fun CommandCenterHeroCard(
    activeKeyCode: String?,
    isAdmin: Boolean,
    telemetry: DeviceTelemetry,
    totalLoggedCount: Int,
    deviceColor: Color
) {
    Glass3DCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_hero_card"),
        accentColor = HyperCyan,
        cornerRadius = 22.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle JARVIS corner HUD brackets drawn on Canvas
            Canvas(modifier = Modifier.matchParentSize()) {
                val bracket = 18.dp.toPx()
                val inset = 10.dp.toPx()
                val stroke = 1.6.dp.toPx()
                val color = NeonBlue.copy(alpha = 0.45f)

                // Top-left
                drawLine(color, Offset(inset, inset), Offset(inset + bracket, inset), stroke)
                drawLine(color, Offset(inset, inset), Offset(inset, inset + bracket), stroke)
                // Top-right
                drawLine(color, Offset(size.width - inset, inset), Offset(size.width - inset - bracket, inset), stroke)
                drawLine(color, Offset(size.width - inset, inset), Offset(size.width - inset, inset + bracket), stroke)
                // Bottom-left
                drawLine(color, Offset(inset, size.height - inset), Offset(inset + bracket, size.height - inset), stroke)
                drawLine(color, Offset(inset, size.height - inset), Offset(inset, size.height - inset - bracket), stroke)
                // Bottom-right
                drawLine(
                    color,
                    Offset(size.width - inset, size.height - inset),
                    Offset(size.width - inset - bracket, size.height - inset),
                    stroke
                )
                drawLine(
                    color,
                    Offset(size.width - inset, size.height - inset),
                    Offset(size.width - inset, size.height - inset - bracket),
                    stroke
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SkullHologramCore(size = 86.dp)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusBadgePill(
                            label = if (!activeKeyCode.isNullOrBlank()) {
                                stringResource(R.string.status_access_granted)
                            } else if (isAdmin) {
                                "ADMIN CLEARANCE"
                            } else {
                                "HUD STANDBY"
                            },
                            color = StatusVerifiedCyan,
                            icon = Icons.Default.VerifiedUser
                        )
                        Text(
                            text = "COMMAND DASHBOARD",
                            style = MaterialTheme.typography.headlineSmall,
                            color = HyperCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeKeyCode?.let { "ACTIVE KEY: $it" }
                                ?: "JARVIS 3D Tactical Interface Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Live 3-Metric HUD Telemetry Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(VoidDeep.copy(alpha = 0.72f))
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroStatPill(
                        label = "MODULES",
                        value = "${GameModule.entries.size} READY",
                        accent = HyperCyan,
                        modifier = Modifier.weight(1f)
                    )
                    HeroStatPill(
                        label = "HISTORY",
                        value = "$totalLoggedCount LOGS",
                        accent = NeonBlue,
                        modifier = Modifier.weight(1f)
                    )
                    HeroStatPill(
                        label = "UPLINK",
                        value = if (telemetry.isHealthyAndConnected) "ONLINE" else "OFFLINE",
                        accent = deviceColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickCommandTile(
    title: String,
    subtitle: String,
    badge: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Glass3DCard(
        modifier = modifier,
        accentColor = accentColor,
        cornerRadius = 16.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open $title",
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun GameModuleCard(
    game: GameModule,
    lastEntry: GameHistoryEntry?,
    onClick: () -> Unit
) {
    Glass3DCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}"),
        accentColor = game.accentColor,
        cornerRadius = 18.dp,
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Neon accent energy bar across top edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                game.accentColor,
                                HyperCyan,
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UniqueGameEmblem(
                    game = game,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(94.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = game.codeTag,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = game.accentColor
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (lastEntry != null) {
                                game.accentColor.copy(alpha = 0.18f)
                            } else {
                                GlassSurface.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (lastEntry != null) game.accentColor.copy(alpha = 0.6f) else GlassOutline
                            )
                        ) {
                            Text(
                                text = lastEntry?.let { "${it.outcome} · ${it.resultNumber}" } ?: "READY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (lastEntry != null) HyperCyan else TextMuted,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = game.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = game.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = NeonBlue,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "30S · 1M · 2M",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "OPEN",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = game.accentColor
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open ${game.displayName}",
                            tint = game.accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
