package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AccentBigMumbai
import com.example.ui.theme.AccentBingo
import com.example.ui.theme.AccentDmPlay
import com.example.ui.theme.AccentDragonTiger
import com.example.ui.theme.AccentJalwa
import com.example.ui.theme.AccentRaxiWin
import com.example.ui.theme.AccentTeraL
import com.example.ui.theme.AccentYono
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

enum class GameModule(
    val id: String,
    val displayName: String,
    val codeTag: String,
    val subtitle: String,
    val accentColor: Color,
    @DrawableRes val artworkRes: Int,
    val emblemIndex: Int
) {
    JALWA_GAME(
        id = "jalwa_game",
        displayName = "Jalwa Game",
        codeTag = "JLW-01",
        subtitle = "Pulse Matrix Core",
        accentColor = AccentJalwa,
        artworkRes = R.drawable.img_game_neon_skyline_1797042910003,
        emblemIndex = 0
    ),
    BIG_MUMBAI(
        id = "big_mumbai",
        displayName = "Big Mumbai",
        codeTag = "BMB-02",
        subtitle = "Metro Skyline Grid",
        accentColor = AccentBigMumbai,
        artworkRes = R.drawable.img_game_neon_skyline_1797042910003,
        emblemIndex = 1
    ),
    RAXI_WIN(
        id = "raxi_win",
        displayName = "RAXI WIN",
        codeTag = "RXW-03",
        subtitle = "Quantum Vector Engine",
        accentColor = AccentRaxiWin,
        artworkRes = R.drawable.img_game_cyber_vault_1797042887572,
        emblemIndex = 2
    ),
    TERA_L_GAME(
        id = "tera_l_game",
        displayName = "Tera L Game",
        codeTag = "TRL-04",
        subtitle = "Tera Flux Telemetry",
        accentColor = AccentTeraL,
        artworkRes = R.drawable.img_game_cyber_vault_1797042887572,
        emblemIndex = 3
    ),
    DM_PLAY(
        id = "dm_play",
        displayName = "DM Play",
        codeTag = "DMP-05",
        subtitle = "Dual Module Arena",
        accentColor = AccentDmPlay,
        artworkRes = R.drawable.img_hud_backdrop_1797042885318,
        emblemIndex = 4
    ),
    YONO_GAME(
        id = "yono_game",
        displayName = "Yono Game",
        codeTag = "YNO-06",
        subtitle = "Orbital Sync Chamber",
        accentColor = AccentYono,
        artworkRes = R.drawable.img_game_cyber_vault_1797042887572,
        emblemIndex = 5
    ),
    DRAGON_TIGER(
        id = "dragon_tiger",
        displayName = "Dragon Tiger",
        codeTag = "DRT-07",
        subtitle = "Apex Clash Telemetry",
        accentColor = AccentDragonTiger,
        artworkRes = R.drawable.img_game_dragon_tiger_1797042885649,
        emblemIndex = 6
    ),
    BINGO(
        id = "bingo",
        displayName = "Bingo",
        codeTag = "BNG-08",
        subtitle = "Holo-Grid Sequence",
        accentColor = AccentBingo,
        artworkRes = R.drawable.img_hud_backdrop_1797042885318,
        emblemIndex = 7
    );

    companion object {
        fun fromId(id: String): GameModule =
            entries.firstOrNull { it.id == id } ?: JALWA_GAME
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

