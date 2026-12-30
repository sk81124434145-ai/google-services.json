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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.PlatformCategory
import com.example.data.TimerInterval
import com.example.ui.components.BlinkingApiOnlineBadge
import com.example.ui.components.ConnectUidHudCard
import com.example.ui.components.CyberModeSwitchBar
import com.example.ui.components.CyberPeriodNumberBanner
import com.example.ui.components.DemoPeriodClock
import com.example.ui.components.FloatingOverlayControlCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.InstantPredictionResultDialog
import com.example.ui.components.InstantTapPrediction
import com.example.ui.components.LotteryBall3D
import com.example.ui.components.OfficialGameHubHeroCard
import com.example.ui.components.PeriodSystemHudCard
import com.example.ui.components.PredictionDisplayMode
import com.example.ui.components.PredictorShowcaseFooterCard
import com.example.ui.components.SecureConnectionTickerBar
import com.example.ui.components.SelectGameModeDialog
import com.example.ui.components.SelectYourGameBanner
import com.example.ui.components.SkullHologramCore
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.SystemProtocolsCard
import com.example.ui.components.TelegramSupportSectionCard
import com.example.ui.components.UniqueGameEmblem
import com.example.ui.components.VideoDashboardHeaderCard
import com.example.ui.components.VideoGamePlatformCard
import com.example.ui.components.generateInstantPrediction
import com.example.ui.components.rememberDemoPeriodState
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.StatusConnectedBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep

private enum class GalleryFilter(val label: String) {
    ALL("ALL (21)"),
    CLUB_HUB("CLUB & PLAY"),
    WIN_SERIES("WIN SERIES"),
    SPECIAL_MODES("SPECIAL"),
    LOGGED("LOGGED")
}

@Composable
fun GameDashboardScreen(
    telemetry: DeviceTelemetry,
    activeKeyCode: String?,
    boundPlayerName: String? = null,
    boundGameUid: String? = null,
    isAdmin: Boolean,
    historyEntries: List<GameHistoryEntry>,
    onSelectGame: (GameModule) -> Unit,
    onRecordResult: (
        game: GameModule,
        periodCode: String,
        interval: TimerInterval,
        outcome: String,
        digit: Int,
        sourceType: String,
        note: String
    ) -> Unit,
    onOpenNumbersTab: () -> Unit,
    onOpenBigSmallTab: () -> Unit,
    onOpenHistoryTab: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit = {},
    userEmail: String? = null
) {
    var selectedFilter by rememberSaveable { mutableStateOf(GalleryFilter.ALL) }
    var heroInterval by rememberSaveable { mutableStateOf(TimerInterval.SEC_30) }
    var dashboardMode by rememberSaveable { mutableStateOf(PredictionDisplayMode.NUMBER) }
    val periodState = rememberDemoPeriodState(heroInterval)

    var pendingModeGame by remember { mutableStateOf<GameModule?>(null) }
    var activePopupGame by remember { mutableStateOf<GameModule?>(null) }
    var chosenPopupInterval by remember { mutableStateOf(TimerInterval.SEC_30) }
    var instantResultsByGame by remember { mutableStateOf<Map<String, InstantTapPrediction>>(emptyMap()) }
    var recordedLockKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var rollNonce by remember { mutableIntStateOf(0) }

    val openInstantPopupForGame: (GameModule) -> Unit = { game ->
        pendingModeGame = game
    }

    val recordLockedResultOnce: (GameModule, com.example.ui.components.LockedPeriodPrediction) -> Unit = { game, locked ->
        rollNonce += 1
        val next = InstantTapPrediction(
            game = game,
            digit = locked.digit,
            outcome = locked.outcome,
            colorLabel = locked.colorLabel,
            periodCode = locked.periodId,
            interval = locked.interval,
            rollNonce = rollNonce
        )
        instantResultsByGame = instantResultsByGame + (game.id to next)
        val dedupeKey = "${game.id}::${locked.periodId}"
        if (!recordedLockKeys.contains(dedupeKey)) {
            recordedLockKeys = recordedLockKeys + dedupeKey
            onRecordResult(
                game,
                locked.periodId,
                locked.interval,
                locked.outcome,
                locked.digit,
                "SAMPLE",
                "${game.displayName} • ${locked.colorLabel}"
            )
        }
    }

    val countsByGame = remember(historyEntries) {
        GameModule.entries.associate { game ->
            val count = historyEntries.count { entry ->
                entry.note.startsWith(game.displayName, ignoreCase = true) ||
                    entry.gameId == game.id
            }
            game.id to count
        }
    }
    val latestByGame = remember(historyEntries) {
        GameModule.entries.associate { game ->
            val latest = historyEntries.firstOrNull { entry ->
                entry.note.startsWith(game.displayName, ignoreCase = true) ||
                    entry.gameId == game.id
            }
            game.id to latest
        }
    }

    val orderedGames = remember {
        val featured = listOf(GameModule.MANWIN, GameModule.JAI_CLUB)
        featured + GameModule.entries.filter { it !in featured }
    }

    val displayedGames = remember(selectedFilter, countsByGame, instantResultsByGame, orderedGames) {
        when (selectedFilter) {
            GalleryFilter.ALL -> orderedGames
            GalleryFilter.WIN_SERIES -> orderedGames.filter { it.category == PlatformCategory.WIN_SERIES }
            GalleryFilter.CLUB_HUB -> orderedGames.filter { it.category == PlatformCategory.CLUB_HUB }
            GalleryFilter.SPECIAL_MODES -> orderedGames.filter { it.category == PlatformCategory.SPECIAL_MODES }
            GalleryFilter.LOGGED -> orderedGames.filter {
                (countsByGame[it.id] ?: 0) > 0 || instantResultsByGame.containsKey(it.id)
            }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Post-login header: HEY, <USERNAME> • Gold PLAN • API ONLINE • LOGOUT • Copyable DEVICE ID
        item(span = { GridItemSpan(maxLineSpan) }) {
            val dashboardContext = androidx.compose.ui.platform.LocalContext.current
            val savedOnboardingName = remember(dashboardContext, boundPlayerName) {
                com.example.data.PlayerProfileStore.getSavedName(dashboardContext)
            }
            VideoDashboardHeaderCard(
                telemetry = telemetry,
                boundPlayerName = boundPlayerName?.takeIf { it.isNotBlank() } ?: savedOnboardingName,
                fallbackUsername = userEmail,
                isAdmin = isAdmin,
                onSignOut = onSignOut
            )
        }

        // 2. Slim verified connection ticker bar
        item(span = { GridItemSpan(maxLineSpan) }) {
            SecureConnectionTickerBar()
        }

        // 3. Large glowing skull hero card ("PREDICTOR 5.0 / OFFICIAL GAME HUB")
        item(span = { GridItemSpan(maxLineSpan) }) {
            OfficialGameHubHeroCard()
        }

        // 4. Exact SYSTEM PROTOCOLS card (OFFICIAL 5.0 + rows 01, 02, 03)
        item(span = { GridItemSpan(maxLineSpan) }) {
            SystemProtocolsCard()
        }

        // 3. Chamfered glowing SELECT YOUR GAME banner + compact category filters
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectYourGameBanner(title = "SELECT YOUR GAME")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GalleryFilter.entries.forEach { filter ->
                        val selected = selectedFilter == filter
                        Surface(
                            onClick = { selectedFilter = filter },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) NeonBlue.copy(alpha = 0.24f) else VoidDeep.copy(alpha = 0.85f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) HyperCyan else GlassOutline.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_filter_${filter.name.lowercase()}")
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
        }

        // 4. 2-Column Game Platform Cards (Maan.win & JAI CLUB featured first like video 00:01)
        if (displayedGames.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Glass3DCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonBlue) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "NO LOGGED PLATFORMS YET",
                            style = MaterialTheme.typography.titleSmall,
                            color = HyperCyan
                        )
                        Text(
                            text = "Open any platform card or use Number / Big Small panels to save simulated rounds.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(displayedGames, key = { it.id }) { game ->
                VideoGamePlatformCard(
                    game = game,
                    loggedCount = countsByGame[game.id] ?: 0,
                    latestEntry = latestByGame[game.id],
                    instantTapResult = instantResultsByGame[game.id],
                    onClick = { openInstantPopupForGame(game) }
                )
            }
        }

        // 5. Mode Switcher (BIG / SMALL vs NUMBER) + Period Number Banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CyberModeSwitchBar(
                    selectedMode = dashboardMode,
                    onSelectMode = { dashboardMode = it }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimerInterval.entries.forEach { interval ->
                        val active = interval == heroInterval
                        Surface(
                            onClick = { heroInterval = interval },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) NeonBlue.copy(alpha = 0.24f) else VoidDeep.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (active) HyperCyan else GlassOutline.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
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

        // 6. Dedicated CONNECT UID icon + blinking LED + Avatar card
        item(span = { GridItemSpan(maxLineSpan) }) {
            ConnectUidHudCard(
                playerName = boundPlayerName,
                gameUid = boundGameUid
            )
        }

        // 7. Display Over Other Apps (Floating Overlay HUD) Card
        item(span = { GridItemSpan(maxLineSpan) }) {
            FloatingOverlayControlCard()
        }

        // 8. Quick Action Tiles (Number 0-9, Big/Small, History, plus owner-only Admin)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickCommandTile(
                        title = "NUMBERS 0–9",
                        subtitle = "Color Engine",
                        icon = Icons.Default.Numbers,
                        accent = NeonGreen,
                        onClick = onOpenNumbersTab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_quick_numbers_tile")
                    )
                    QuickCommandTile(
                        title = "BIG / SMALL",
                        subtitle = "5–9 vs 0–4",
                        icon = Icons.Default.CompareArrows,
                        accent = NeonPurple,
                        onClick = onOpenBigSmallTab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_quick_big_small_tile")
                    )
                }

                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickCommandTile(
                            title = "ROUND HISTORY",
                            subtitle = "${historyEntries.size} Records",
                            icon = Icons.Default.History,
                            accent = NeonBlue,
                            onClick = onOpenHistoryTab,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_quick_history_tile")
                        )
                        QuickCommandTile(
                            title = "ADMIN PANEL",
                            subtitle = "Owner Controls",
                            icon = Icons.Default.AdminPanelSettings,
                            accent = StatusVerifiedCyan,
                            onClick = onOpenAdminPanel,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_quick_admin_tile")
                        )
                    }
                }
            }
        }

        // 6. Dedicated Official Telegram Support Section (@lAnimeshTrader)
        item(span = { GridItemSpan(maxLineSpan) }) {
            TelegramSupportSectionCard(
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // 7. Responsible Simulation Footer
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VoidDeep.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, GlassOutline.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.sample_disclaimer),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // 8. PREDICTOR 5.0 Showcase & Features Banner (Bottom of Dashboard)
        item(span = { GridItemSpan(maxLineSpan) }) {
            PredictorShowcaseFooterCard(
                modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
            )
        }
    }

    pendingModeGame?.let { modeGame ->
        SelectGameModeDialog(
            game = modeGame,
            onSelectInterval = { interval ->
                chosenPopupInterval = interval
                heroInterval = interval
                pendingModeGame = null
                activePopupGame = modeGame
            },
            onDismiss = { pendingModeGame = null }
        )
    }

    activePopupGame?.let { popupGame ->
        InstantPredictionResultDialog(
            game = popupGame,
            initialInterval = chosenPopupInterval,
            initialMode = dashboardMode,
            historyEntries = historyEntries,
            onPredictionLocked = { locked ->
                recordLockedResultOnce(popupGame, locked)
            },
            onOpenFullPanel = {
                activePopupGame = null
                onSelectGame(popupGame)
            },
            onDismiss = { activePopupGame = null }
        )
    }
}

@Composable
private fun CommandCenterHeroCard(
    telemetry: DeviceTelemetry,
    activeKeyCode: String?,
    boundPlayerName: String?,
    totalLogs: Int
) {
    val deviceColor = if (telemetry.isHealthyAndConnected) StatusConnectedBlue else StatusDisconnectedRed

    Glass3DCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = NeonBlue,
        cornerRadius = 22.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val stroke = 2.dp.toPx()
                val len = 18.dp.toPx()
                val pad = 10.dp.toPx()
                val bracketColor = NeonGreen.copy(alpha = 0.55f)

                drawLine(bracketColor, Offset(pad, pad), Offset(pad + len, pad), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + len), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), stroke, StrokeCap.Round)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkullHologramCore(size = 86.dp)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BlinkingApiOnlineBadge(online = telemetry.networkConnected)
                        Text(
                            text = if (!boundPlayerName.isNullOrBlank()) {
                                "WELCOME TO ${boundPlayerName.uppercase()}"
                            } else {
                                "PREDICTOR 5.0"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = HyperCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Key: ${activeKeyCode ?: "ACTIVE"} • 14 Platforms",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(VoidDeep.copy(alpha = 0.72f))
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroMetric(label = "PLATFORMS", value = "14", accent = NeonGreen)
                    HeroMetric(label = "LOGS", value = totalLogs.toString(), accent = NeonBlue)
                    HeroMetric(label = "API", value = if (telemetry.networkConnected) "LIVE" else "OFF", accent = NeonGreen)
                    HeroMetric(
                        label = "NETWORK",
                        value = telemetry.networkTypeLabel.uppercase().take(6),
                        accent = deviceColor
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@Composable
private fun QuickCommandTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Glass3DCard(
        modifier = modifier,
        accentColor = accent,
        cornerRadius = 16.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GameModuleCard3D(
    game: GameModule,
    loggedCount: Int,
    latestEntry: GameHistoryEntry?,
    instantTapResult: InstantTapPrediction?,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                UniqueGameEmblem(
                    game = game,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = VoidDeep.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, game.accentColor.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = game.codeTag,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = game.accentColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = game.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(game.accentColor.copy(alpha = 0.7f), Color.Transparent)
                        )
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeOutcome = instantTapResult?.outcome ?: latestEntry?.outcome
                val activeDigit = instantTapResult?.digit ?: latestEntry?.resultNumber?.toInt()
                val badgeText = when {
                    activeOutcome != null && activeDigit != null -> "$activeOutcome • #$activeDigit"
                    loggedCount > 0 -> "$loggedCount LOGS"
                    else -> "TAP RESULT"
                }
                val badgeColor = when (activeOutcome) {
                    "BIG" -> NeonGreen
                    "SMALL" -> NeonPurple
                    else -> HyperCyan
                }
                StatusBadgePill(
                    label = badgeText,
                    color = badgeColor,
                    pulsing = activeOutcome == null
                )
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Get Result for ${game.displayName}",
                    tint = badgeColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
