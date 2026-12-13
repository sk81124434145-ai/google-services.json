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
    val emblemIndex: Int,
    val hasOfficialLogo: Boolean = false
) {
    CLUB_91(
        id = "club_91",
        displayName = "91 Club",
        codeTag = "C91-01",
        subtitle = "Official 91 Club Hub",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentClub91,
        artworkRes = R.drawable.logo_91club,
        emblemIndex = 0,
        hasOfficialLogo = true
    ),
    DM_PLAY(
        id = "dm_play",
        displayName = "Daman",
        codeTag = "DMN-02",
        subtitle = "Daman Official Arena",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBdg,
        artworkRes = R.drawable.logo_daman,
        emblemIndex = 1,
        hasOfficialLogo = true
    ),
    RAXI_WIN(
        id = "raxi_win",
        displayName = "RAXI.WIN",
        codeTag = "RXW-03",
        subtitle = "RAXI.WIN Crown Engine",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentRaxiWin,
        artworkRes = R.drawable.logo_raxi_win,
        emblemIndex = 2,
        hasOfficialLogo = true
    ),
    BDG(
        id = "bdg",
        displayName = "BDG Game",
        codeTag = "BDG-04",
        subtitle = "BDG Gold Arena",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.logo_bdg_game,
        emblemIndex = 3,
        hasOfficialLogo = true
    ),
    SIKKIM(
        id = "yono_game",
        displayName = "Sikkim",
        codeTag = "SKM-05",
        subtitle = "Sikkim Speed Hub",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentNextWin,
        artworkRes = R.drawable.logo_sikkim,
        emblemIndex = 4,
        hasOfficialLogo = true
    ),
    MANWIN(
        id = "manwin",
        displayName = "Maan.win",
        codeTag = "MNW-06",
        subtitle = "Maan.win Pulse Grid",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentManwin,
        artworkRes = R.drawable.logo_maan_win,
        emblemIndex = 5,
        hasOfficialLogo = true
    ),
    YARWIN(
        id = "yarwin",
        displayName = "YaarWin",
        codeTag = "YRW-07",
        subtitle = "YaarWin Emerald Engine",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentJalwa,
        artworkRes = R.drawable.logo_yaarwin,
        emblemIndex = 6,
        hasOfficialLogo = true
    ),
    TERA_L_GAME(
        id = "tera_l_game",
        displayName = "Tera L Game",
        codeTag = "TRL-08",
        subtitle = "Tera Flux Core",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentTeraL,
        artworkRes = R.drawable.img_game_cyber_vault_1797042887572,
        emblemIndex = 7
    ),
    JALWA_GAME(
        id = "jalwa_game",
        displayName = "Jalwa Game",
        codeTag = "JLW-09",
        subtitle = "Pulse Matrix Core",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentJalwa,
        artworkRes = R.drawable.img_game_neon_skyline_1797042910003,
        emblemIndex = 8
    ),
    BIG_MUMBAI(
        id = "big_mumbai",
        displayName = "Big Mumbai",
        codeTag = "BMB-10",
        subtitle = "Metro Skyline Grid",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.img_game_neon_skyline_1797042910003,
        emblemIndex = 9
    ),
    NEXT_WIN(
        id = "next_win",
        displayName = "Next Win",
        codeTag = "NXW-11",
        subtitle = "Hyper Sync Terminal",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentNextWin,
        artworkRes = R.drawable.img_hud_backdrop_1797042885318,
        emblemIndex = 10
    ),
    DG_WIN(
        id = "dg_win",
        displayName = "DG Win",
        codeTag = "DGW-12",
        subtitle = "Quantum Prism Hub",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentDgWin,
        artworkRes = R.drawable.img_game_cyber_vault_1797042887572,
        emblemIndex = 11
    ),
    ANDAR_GAME(
        id = "andar_game",
        displayName = "Andar Game",
        codeTag = "AND-13",
        subtitle = "Dual Deck Telemetry",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentAndar,
        artworkRes = R.drawable.img_game_dragon_tiger_1797042885649,
        emblemIndex = 12
    ),
    AVIATOR_MODE(
        id = "aviator_mode",
        displayName = "Aviator Mode",
        codeTag = "AVT-14",
        subtitle = "Flight Vector Engine",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentAviator,
        artworkRes = R.drawable.img_game_dragon_tiger_1797042885649,
        emblemIndex = 13
    ),
    OTHER_GAMES(
        id = "other_games",
        displayName = "Other Games",
        codeTag = "OTH-15",
        subtitle = "Multi-Mode Sandbox",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentOtherGames,
        artworkRes = R.drawable.img_hud_backdrop_1797042885318,
        emblemIndex = 14
    );

    companion object {
        fun fromId(id: String): GameModule =
            entries.firstOrNull { it.id == id } ?: CLUB_91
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
