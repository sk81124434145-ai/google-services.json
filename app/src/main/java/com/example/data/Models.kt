package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AccentAndar
import com.example.ui.theme.AccentAviator
import com.example.ui.theme.AccentBdg
import com.example.ui.theme.AccentBigMumbai
import com.example.ui.theme.AccentClub91
import com.example.ui.theme.AccentDgWin
import com.example.ui.theme.AccentDmPlay
import com.example.ui.theme.AccentJalwa
import com.example.ui.theme.AccentManwin
import com.example.ui.theme.AccentNextWin
import com.example.ui.theme.AccentOtherGames
import com.example.ui.theme.AccentRaxiWin
import com.example.ui.theme.AccentTeraL
import com.example.ui.theme.AccentYarWin
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AccessKey(
    @DocumentId val id: String = "",
    val keyCode: String = "",
    val label: String = "",
    val status: String = "ACTIVE",
    val expiresAt: Timestamp? = null,
    val createdBy: String = "",
    val claimedByUid: String = "",
    val claimedDeviceName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveStatus(nowMillis: Long = System.currentTimeMillis()): KeyLifecycleStatus {
        val parsed = KeyLifecycleStatus.fromRaw(status)
        if (parsed == KeyLifecycleStatus.REVOKED) return KeyLifecycleStatus.REVOKED
        val expiryMillis = expiresAt?.toDate()?.time ?: 0L
        if (parsed == KeyLifecycleStatus.EXPIRED || expiryMillis <= nowMillis) {
            return KeyLifecycleStatus.EXPIRED
        }
        return KeyLifecycleStatus.ACTIVE
    }
}

enum class KeyLifecycleStatus {
    ACTIVE,
    EXPIRED,
    REVOKED;

    companion object {
        fun fromRaw(raw: String?): KeyLifecycleStatus =
            entries.firstOrNull { it.name == raw } ?: EXPIRED
    }
}

@Keep
@IgnoreExtraProperties
data class UserSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val activeKeyCode: String = "",
    val deviceName: String = "",
    val deviceSupported: Boolean = true,
    val deviceBlocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameHistoryEntry(
    @DocumentId val id: String = "",
    val gameId: String = "",
    val periodCode: String = "",
    val timerSeconds: Long = 30L,
    val outcome: String = "BIG",
    val resultNumber: Long = 5L,
    val sourceType: String = "SAMPLE",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class TimerInterval(val seconds: Int, val label: String) {
    SEC_30(30, "30S"),
    MIN_1(60, "1 MIN"),
    MIN_2(120, "2 MIN")
}

enum class PlatformCategory(val label: String) {
    WIN_SERIES("WIN SERIES"),
    CLUB_HUB("CLUB & PLAY"),
    SPECIAL_MODES("SPECIAL MODES")
}

enum class GameModule(
    val id: String,
    val displayName: String,
    val codeTag: String,
    val subtitle: String,
    val category: PlatformCategory,
    val accentColor: Color,
    @DrawableRes val artworkRes: Int,
    val emblemIndex: Int
) {
    TERA_L_GAME(
        id = "tera_l_game",
        displayName = "Tera L Game",
        codeTag = "TRL-01",
        subtitle = "Tera Flux Core",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentTeraL,
        artworkRes = R.drawable.img_game_cyber_vault_1797042887572,
        emblemIndex = 0
    ),
    MANWIN(
        id = "manwin",
        displayName = "Manwin",
        codeTag = "MNW-02",
        subtitle = "Neon Pulse Grid",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentManwin,
        artworkRes = R.drawable.img_game_neon_skyline_1797042910003,
        emblemIndex = 1
    ),
    YARWIN(
        id = "yarwin",
        displayName = "YarWin",
        codeTag = "YRW-03",
        subtitle = "Violet Orbit Engine",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentYarWin,
        artworkRes = R.drawable.img_game_cyber_vault_1797042887572,
        emblemIndex = 2
    ),
    JALWA_GAME(
        id = "jalwa_game",
        displayName = "Jalwa Game",
        codeTag = "JLW-04",
        subtitle = "Pulse Matrix Core",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentJalwa,
        artworkRes = R.drawable.img_game_neon_skyline_1797042910003,
        emblemIndex = 3
    ),
    BDG(
        id = "bdg",
        displayName = "BDG",
        codeTag = "BDG-05",
        subtitle = "Crimson Vector Arena",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBdg,
        artworkRes = R.drawable.img_game_dragon_tiger_1797042885649,
        emblemIndex = 4
    ),
    BIG_MUMBAI(
        id = "big_mumbai",
        displayName = "Big Mumbai",
        codeTag = "BMB-06",
        subtitle = "Metro Skyline Grid",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.img_game_neon_skyline_1797042910003,
        emblemIndex = 5
    ),
    NEXT_WIN(
        id = "next_win",
        displayName = "Next Win",
        codeTag = "NXW-07",
        subtitle = "Hyper Sync Terminal",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentNextWin,
        artworkRes = R.drawable.img_hud_backdrop_1797042885318,
        emblemIndex = 6
    ),
    DG_WIN(
        id = "dg_win",
        displayName = "DG Win",
        codeTag = "DGW-08",
        subtitle = "Quantum Prism Hub",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentDgWin,
        artworkRes = R.drawable.img_game_cyber_vault_1797042887572,
        emblemIndex = 7
    ),
    DM_PLAY(
        id = "dm_play",
        displayName = "DM Play",
        codeTag = "DMP-09",
        subtitle = "Dual Module Arena",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentDmPlay,
        artworkRes = R.drawable.img_hud_backdrop_1797042885318,
        emblemIndex = 8
    ),
    RAXI_WIN(
        id = "raxi_win",
        displayName = "Rakhi Win (RAX.I-VAN)",
        codeTag = "RXV-10",
        subtitle = "RAX.I-VAN Reactor",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentRaxiWin,
        artworkRes = R.drawable.img_game_dragon_tiger_1797042885649,
        emblemIndex = 9
    ),
    CLUB_91(
        id = "club_91",
        displayName = "91 Club",
        codeTag = "C91-11",
        subtitle = "Apex 91 Chamber",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentClub91,
        artworkRes = R.drawable.img_game_neon_skyline_1797042910003,
        emblemIndex = 10
    ),
    ANDAR_GAME(
        id = "andar_game",
        displayName = "Andar Game",
        codeTag = "AND-12",
        subtitle = "Dual Deck Telemetry",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentAndar,
        artworkRes = R.drawable.img_game_dragon_tiger_1797042885649,
        emblemIndex = 11
    ),
    AVIATOR_MODE(
        id = "aviator_mode",
        displayName = "Aviator Mode",
        codeTag = "AVT-13",
        subtitle = "Flight Vector Engine",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentAviator,
        artworkRes = R.drawable.img_game_dragon_tiger_1797042885649,
        emblemIndex = 12
    ),
    OTHER_GAMES(
        id = "other_games",
        displayName = "Other Games",
        codeTag = "OTH-14",
        subtitle = "Multi-Mode Sandbox",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentOtherGames,
        artworkRes = R.drawable.img_hud_backdrop_1797042885318,
        emblemIndex = 13
    );

    companion object {
        fun fromId(id: String): GameModule =
            entries.firstOrNull { it.id == id } ?: TERA_L_GAME
    }
}

sealed interface KeyVerificationOutcome {
    data object Idle : KeyVerificationOutcome
    data object Verifying : KeyVerificationOutcome
    data class Verified(val accessKey: AccessKey) : KeyVerificationOutcome
    data class Denied(val reason: String) : KeyVerificationOutcome
}

data class DeviceTelemetry(
    val deviceName: String,
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdkInt: Int,
    val networkConnected: Boolean,
    val networkTypeLabel: String,
    val deviceSupported: Boolean,
    val bluetoothPermissionGranted: Boolean,
    val notificationsPermissionGranted: Boolean,
    val bluetoothAdapterReady: Boolean
) {
    val isHealthyAndConnected: Boolean
        get() = deviceSupported && networkConnected
}

data class BackendHealthReport(
    val authSignedIn: Boolean,
    val authProvider: String,
    val email: String,
    val emailVerified: Boolean,
    val databaseId: String,
    val firestoreReachable: Boolean,
    val adminRulesVerified: Boolean,
    val latencyMs: Long,
    val checkedAtMillis: Long,
    val diagnosticMessage: String
)
