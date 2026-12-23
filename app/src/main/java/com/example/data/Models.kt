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
    val boundPlayerName: String = "",
    val boundGameUid: String = "",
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
    val boundPlayerName: String = "",
    val boundGameUid: String = "",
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
    val firestoreGameId: String,
    val displayName: String,
    val codeTag: String,
    val subtitle: String,
    val category: PlatformCategory,
    val accentColor: Color,
    @DrawableRes val artworkRes: Int,
    val emblemIndex: Int,
    val hasOfficialLogo: Boolean = true,
    val useFitScale: Boolean = false
) {
    TIRANGA_GAMES(
        id = "tiranga_games",
        firestoreGameId = "dragon_tiger",
        displayName = "Tiranga Games",
        codeTag = "TRG-01",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentNextWin,
        artworkRes = R.drawable.logo_tiranga_games,
        emblemIndex = 0
    ),
    CLUB_91(
        id = "club_91",
        firestoreGameId = "club_91",
        displayName = "91 Club",
        codeTag = "C91-02",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentClub91,
        artworkRes = R.drawable.logo_91club,
        emblemIndex = 1
    ),
    DAMAN(
        id = "daman",
        firestoreGameId = "dm_play",
        displayName = "Daman",
        codeTag = "DMN-03",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBdg,
        artworkRes = R.drawable.logo_daman,
        emblemIndex = 2
    ),
    JALWA_GAME(
        id = "jalwa_game",
        firestoreGameId = "jalwa_game",
        displayName = "Jalwa Game",
        codeTag = "JLW-04",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentJalwa,
        artworkRes = R.drawable.logo_jalwa_game,
        emblemIndex = 3
    ),
    BDG(
        id = "bdg",
        firestoreGameId = "bdg",
        displayName = "BDG Game",
        codeTag = "BDG-05",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.logo_bdg_game,
        emblemIndex = 4
    ),
    BIG_MUMBAI(
        id = "big_mumbai",
        firestoreGameId = "big_mumbai",
        displayName = "Big Mumbai",
        codeTag = "BMB-06",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.logo_big_mumbai,
        emblemIndex = 5,
        useFitScale = true
    ),
    LOTTERY_7(
        id = "lottery_7",
        firestoreGameId = "bingo",
        displayName = "Lottery 7",
        codeTag = "LT7-07",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentRaxiWin,
        artworkRes = R.drawable.logo_lottery7,
        emblemIndex = 6
    ),
    GAME_51(
        id = "game_51",
        firestoreGameId = "next_win",
        displayName = "51 Game",
        codeTag = "G51-08",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.logo_51_game,
        emblemIndex = 7
    ),
    RAJA_GAMES(
        id = "raja_games",
        firestoreGameId = "andar_game",
        displayName = "RAJA Games",
        codeTag = "RJG-09",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentRaxiWin,
        artworkRes = R.drawable.logo_raja_games,
        emblemIndex = 8
    ),
    GOAGAMES(
        id = "goagames",
        firestoreGameId = "aviator_mode",
        displayName = "Goagames",
        codeTag = "GOA-10",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentManwin,
        artworkRes = R.drawable.logo_goagames,
        emblemIndex = 9
    ),
    DIUWIN(
        id = "diuwin",
        firestoreGameId = "dg_win",
        displayName = "DiuWin",
        codeTag = "DUW-11",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentJalwa,
        artworkRes = R.drawable.logo_diuwin,
        emblemIndex = 10
    ),
    SIKKIM(
        id = "yono_game",
        firestoreGameId = "yono_game",
        displayName = "Sikkim",
        codeTag = "SKM-12",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentNextWin,
        artworkRes = R.drawable.logo_sikkim,
        emblemIndex = 11
    ),
    RAXI_WIN(
        id = "raxi_win",
        firestoreGameId = "raxi_win",
        displayName = "RAXI.WIN",
        codeTag = "RXW-13",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentRaxiWin,
        artworkRes = R.drawable.logo_raxi_win,
        emblemIndex = 12
    ),
    MANWIN(
        id = "manwin",
        firestoreGameId = "manwin",
        displayName = "Maan.win",
        codeTag = "MNW-14",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentManwin,
        artworkRes = R.drawable.logo_maan_win,
        emblemIndex = 13
    ),
    YARWIN(
        id = "yarwin",
        firestoreGameId = "yarwin",
        displayName = "YaarWin",
        codeTag = "YRW-15",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentJalwa,
        artworkRes = R.drawable.logo_yaarwin,
        emblemIndex = 14,
        useFitScale = true
    ),
    DM_FIRST(
        id = "dm_first",
        firestoreGameId = "other_games",
        displayName = "DmFirst",
        codeTag = "DMF-16",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.logo_dm_first,
        emblemIndex = 15
    ),
    DM_PLAY(
        id = "dm_play",
        firestoreGameId = "dm_play",
        displayName = "DmPlay",
        codeTag = "DMP-17",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentBdg,
        artworkRes = R.drawable.logo_dm_play,
        emblemIndex = 16
    ),
    TERA_L_GAME(
        id = "tera_l_game",
        firestoreGameId = "tera_l_game",
        displayName = "13L Game",
        codeTag = "13L-18",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.SPECIAL_MODES,
        accentColor = AccentTeraL,
        artworkRes = R.drawable.logo_13l_game,
        emblemIndex = 17,
        useFitScale = true
    ),
    DM_WIN(
        id = "dm_win",
        firestoreGameId = "other_games",
        displayName = "DmWin",
        codeTag = "DMW-19",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.WIN_SERIES,
        accentColor = AccentDgWin,
        artworkRes = R.drawable.logo_dm_win,
        emblemIndex = 18
    ),
    CLUB_6(
        id = "club_6",
        firestoreGameId = "other_games",
        displayName = "6CLUB.COM",
        codeTag = "6CL-20",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.logo_6club,
        emblemIndex = 19
    ),
    JAI_CLUB(
        id = "jai_club",
        firestoreGameId = "other_games",
        displayName = "JAI CLUB",
        codeTag = "JAI-21",
        subtitle = "Tap Icon for Result",
        category = PlatformCategory.CLUB_HUB,
        accentColor = AccentYarWin,
        artworkRes = R.drawable.logo_jai_club,
        emblemIndex = 20,
        useFitScale = true
    );

    companion object {
        fun fromId(id: String): GameModule =
            entries.firstOrNull { it.id == id }
                ?: entries.firstOrNull { it.firestoreGameId == id }
                ?: TIRANGA_GAMES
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
