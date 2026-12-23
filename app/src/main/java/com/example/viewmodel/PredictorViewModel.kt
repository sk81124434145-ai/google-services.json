package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccessKey
import com.example.data.BackendHealthReport
import com.example.data.DeviceTelemetry
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.KeyLifecycleStatus
import com.example.data.KeyVerificationOutcome
import com.example.data.PredictorRepository
import com.example.data.TimerInterval
import com.example.data.UiState
import com.example.data.UserSession
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HubTab {
    HOME,
    NUMBERS,
    BIG_SMALL,
    HISTORY,
    SETTINGS
}

sealed interface AppDestination {
    data object LoadingSession : AppDestination
    data object DeviceNotSupported : AppDestination
    data object KeyGate : AppDestination
    data object WelcomeSequence : AppDestination
    data class MainHub(val tab: HubTab = HubTab.HOME) : AppDestination
    data class GameInterface(val game: GameModule) : AppDestination
    data object StandaloneAdmin : AppDestination
}

data class AdminFeedback(
    val message: String,
    val isError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class PredictorViewModel(
    private val repository: PredictorRepository,
    val databaseId: String,
    val currentUserId: String,
    val userEmail: String?,
    val emailVerified: Boolean,
    val userDisplayName: String,
    private val startInAdmin: Boolean = false,
    private val hasPendingKeyToVerify: Boolean = false
) : ViewModel() {

    private val _destination = MutableStateFlow<AppDestination>(
        if (startInAdmin) AppDestination.StandaloneAdmin else AppDestination.LoadingSession
    )
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminCheckDone = MutableStateFlow(false)
    val adminCheckDone: StateFlow<Boolean> = _adminCheckDone.asStateFlow()

    private val _activeKeyCode = MutableStateFlow<String?>(null)
    val activeKeyCode: StateFlow<String?> = _activeKeyCode.asStateFlow()

    private val _activeBoundPlayerName = MutableStateFlow<String?>(null)
    val activeBoundPlayerName: StateFlow<String?> = _activeBoundPlayerName.asStateFlow()

    private val _activeBoundGameUid = MutableStateFlow<String?>(null)
    val activeBoundGameUid: StateFlow<String?> = _activeBoundGameUid.asStateFlow()

    private val _keyVerification = MutableStateFlow<KeyVerificationOutcome>(KeyVerificationOutcome.Idle)
    val keyVerification: StateFlow<KeyVerificationOutcome> = _keyVerification.asStateFlow()

    private val _adminFeedback = MutableStateFlow<AdminFeedback?>(null)
    val adminFeedback: StateFlow<AdminFeedback?> = _adminFeedback.asStateFlow()

    private val _isAdminMutating = MutableStateFlow(false)
    val isAdminMutating: StateFlow<Boolean> = _isAdminMutating.asStateFlow()

    private val _lastGeneratedKey = MutableStateFlow<String?>(null)
    val lastGeneratedKey: StateFlow<String?> = _lastGeneratedKey.asStateFlow()

    private val _backendHealth = MutableStateFlow<BackendHealthReport?>(null)
    val backendHealth: StateFlow<BackendHealthReport?> = _backendHealth.asStateFlow()

    private val _isCheckingBackend = MutableStateFlow(false)
    val isCheckingBackend: StateFlow<Boolean> = _isCheckingBackend.asStateFlow()

    private val _isDeviceBlocked = MutableStateFlow(false)
    val isDeviceBlocked: StateFlow<Boolean> = _isDeviceBlocked.asStateFlow()

    private val _isRecheckingPermission = MutableStateFlow(false)
    val isRecheckingPermission: StateFlow<Boolean> = _isRecheckingPermission.asStateFlow()

    private val isOwnerAdminAccount: Boolean =
        emailVerified && userEmail.equals(PredictorRepository.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)

    private var initialRouteResolved = false

    val gameHistoryState: StateFlow<UiState<List<GameHistoryEntry>>> =
        repository.observeGameHistory(currentUserId)
            .map<List<GameHistoryEntry>, UiState<List<GameHistoryEntry>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing game history", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load game history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val adminKeysState: StateFlow<UiState<List<AccessKey>>> =
        _isAdmin.flatMapLatest { authorized ->
            if (!authorized) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeAllAccessKeys()
                    .map<List<AccessKey>, UiState<List<AccessKey>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing admin keys", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load access keys"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val connectedDevicesState: StateFlow<UiState<List<UserSession>>> =
        _isAdmin.flatMapLatest { authorized ->
            if (!authorized) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeConnectedDevices()
                    .map<List<UserSession>, UiState<List<UserSession>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing connected devices", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load connected devices"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        initializeSession()
    }

    private fun initializeSession() {
        viewModelScope.launch {
            val admin = repository.checkAdminAuthorization(currentUserId, userEmail, emailVerified)
            _isAdmin.value = admin
            _adminCheckDone.value = true
            runBackendVerification()
        }

        viewModelScope.launch {
            repository.observeUserSession(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing user session", firestoreError ?: error)
                    if (!initialRouteResolved) {
                        initialRouteResolved = true
                        _destination.value = AppDestination.KeyGate
                    }
                }
                .collect { session ->
                    val blockedByAdmin = session?.deviceBlocked == true && !_isAdmin.value && !isOwnerAdminAccount
                    _isDeviceBlocked.value = blockedByAdmin

                    if (blockedByAdmin) {
                        initialRouteResolved = true
                        _destination.value = AppDestination.DeviceNotSupported
                        return@collect
                    }

                    // If device was previously blocked and Admin just granted permission, auto-unlock in real time!
                    if (_destination.value == AppDestination.DeviceNotSupported) {
                        initialRouteResolved = true
                        val savedKey = session?.activeKeyCode.orEmpty()
                        if (savedKey.isNotBlank()) {
                            val status = repository.revalidateActiveKey(savedKey)
                            if (status == KeyLifecycleStatus.ACTIVE) {
                                _activeKeyCode.value = savedKey
                                _activeBoundPlayerName.value = session?.boundPlayerName?.takeIf { it.isNotBlank() }
                                _activeBoundGameUid.value = session?.boundGameUid?.takeIf { it.isNotBlank() }
                                _destination.value = AppDestination.WelcomeSequence
                                return@collect
                            }
                        }
                        _activeKeyCode.value = null
                        _activeBoundPlayerName.value = null
                        _activeBoundGameUid.value = null
                        _destination.value = AppDestination.KeyGate
                        return@collect
                    }

                    if (!initialRouteResolved) {
                        if (hasPendingKeyToVerify) {
                            return@collect
                        }
                        initialRouteResolved = true
                        val savedKey = session?.activeKeyCode.orEmpty()
                        if (savedKey.isNotBlank()) {
                            val status = repository.revalidateActiveKey(savedKey)
                            if (status == KeyLifecycleStatus.ACTIVE) {
                                _activeKeyCode.value = savedKey
                                _activeBoundPlayerName.value = session?.boundPlayerName?.takeIf { it.isNotBlank() }
                                _activeBoundGameUid.value = session?.boundGameUid?.takeIf { it.isNotBlank() }
                                if (!startInAdmin) {
                                    _destination.value = AppDestination.WelcomeSequence
                                }
                                return@collect
                            } else if (status == KeyLifecycleStatus.EXPIRED || status == KeyLifecycleStatus.REVOKED) {
                                repository.clearActiveKeyInSession(currentUserId)
                                _keyVerification.value = KeyVerificationOutcome.Denied(
                                    if (status == KeyLifecycleStatus.EXPIRED) {
                                        "KEY EXPIRED — Your previous access key has expired. Tap GET KEY ACCESS below for a new key."
                                    } else {
                                        "KEY REVOKED — Your access key was revoked by the administrator. Tap GET KEY ACCESS below."
                                    }
                                )
                            }
                        }
                        _activeKeyCode.value = null
                        _activeBoundPlayerName.value = null
                        _activeBoundGameUid.value = null
                        if (!startInAdmin) {
                            _destination.value = AppDestination.KeyGate
                        }
                    }
                }
        }

        // Real-time Access Key Lifecycle Guard:
        // The instant Admin expires, revokes, or deletes the user's active key,
        // automatically log them out back to KeyGate with an EXPIRED / REVOKED error.
        viewModelScope.launch {
            _activeKeyCode.flatMapLatest { keyCode ->
                if (keyCode.isNullOrBlank()) {
                    flowOf(null to null)
                } else {
                    repository.observeAccessKey(keyCode)
                        .map { key -> keyCode to key }
                        .catch { error ->
                            if (error is CancellationException) throw error
                            Log.w(TAG, "Error observing active key $keyCode", error)
                        }
                }
            }.collect { (watchedCode, liveKey) ->
                if (watchedCode.isNullOrBlank()) return@collect
                val status = liveKey?.effectiveStatus() ?: KeyLifecycleStatus.REVOKED
                if (status != KeyLifecycleStatus.ACTIVE) {
                    forceExpireLogout(status)
                } else if (liveKey != null) {
                    val liveName = liveKey.boundPlayerName.trim().ifBlank { liveKey.label.trim() }
                    val liveUid = liveKey.boundGameUid.trim()
                    if (liveName.isNotBlank()) _activeBoundPlayerName.value = liveName
                    if (liveUid.isNotBlank()) _activeBoundGameUid.value = liveUid
                }
            }
        }

        // Periodic natural expiry clock check (catches time-based expiry even without a doc edit)
        viewModelScope.launch {
            while (true) {
                delay(15_000L)
                val code = _activeKeyCode.value
                if (!code.isNullOrBlank()) {
                    val status = repository.revalidateActiveKey(code)
                    if (status == KeyLifecycleStatus.EXPIRED || status == KeyLifecycleStatus.REVOKED) {
                        forceExpireLogout(status)
                    }
                }
            }
        }
    }

    private suspend fun forceExpireLogout(status: KeyLifecycleStatus) {
        _activeKeyCode.value = null
        _activeBoundPlayerName.value = null
        _activeBoundGameUid.value = null
        repository.clearActiveKeyInSession(currentUserId)
        val reason = if (status == KeyLifecycleStatus.EXPIRED) {
            "KEY EXPIRED — Your access key has expired and your session was logged out. Tap GET KEY ACCESS below for a new key."
        } else {
            "KEY REVOKED — Your access key was revoked by the administrator. Tap GET KEY ACCESS below."
        }
        _keyVerification.value = KeyVerificationOutcome.Denied(reason)
        if (_destination.value != AppDestination.StandaloneAdmin &&
            _destination.value != AppDestination.DeviceNotSupported
        ) {
            _destination.value = AppDestination.KeyGate
        }
    }

    fun recheckDevicePermission() {
        viewModelScope.launch {
            _isRecheckingPermission.value = true
            val session = repository.fetchUserSessionFromServer(currentUserId)
            val blocked = session?.deviceBlocked == true && !_isAdmin.value && !isOwnerAdminAccount
            _isDeviceBlocked.value = blocked
            if (!blocked && _destination.value == AppDestination.DeviceNotSupported) {
                val savedKey = session?.activeKeyCode.orEmpty()
                if (savedKey.isNotBlank()) {
                    val status = repository.revalidateActiveKey(savedKey)
                    if (status == KeyLifecycleStatus.ACTIVE) {
                        _activeKeyCode.value = savedKey
                        _destination.value = AppDestination.WelcomeSequence
                        _isRecheckingPermission.value = false
                        return@launch
                    }
                }
                _activeKeyCode.value = null
                _destination.value = AppDestination.KeyGate
            }
            _isRecheckingPermission.value = false
        }
    }

    fun syncDeviceTelemetry(telemetry: DeviceTelemetry) {
        viewModelScope.launch {
            repository.syncUserSession(
                userId = currentUserId,
                displayName = userDisplayName,
                deviceName = telemetry.deviceName,
                deviceSupported = telemetry.deviceSupported,
                activeKeyCode = _activeKeyCode.value,
                boundPlayerName = _activeBoundPlayerName.value,
                boundGameUid = _activeBoundGameUid.value
            )
        }
    }

    fun verifyAccessKey(rawKey: String, telemetry: DeviceTelemetry) {
        viewModelScope.launch {
            if (_isDeviceBlocked.value && !_isAdmin.value && !isOwnerAdminAccount) {
                _destination.value = AppDestination.DeviceNotSupported
                return@launch
            }
            _keyVerification.value = KeyVerificationOutcome.Verifying
            val outcome = repository.verifyAccessKey(
                rawKeyCode = rawKey,
                deviceName = telemetry.deviceName,
                displayName = userDisplayName,
                deviceSupported = telemetry.deviceSupported
            )
            _keyVerification.value = outcome
            initialRouteResolved = true
            if (outcome is KeyVerificationOutcome.Verified) {
                val resolvedName = outcome.accessKey.boundPlayerName.trim()
                    .ifBlank { outcome.accessKey.label.trim() }
                    .ifBlank { userDisplayName }
                _activeKeyCode.value = outcome.accessKey.keyCode
                _activeBoundPlayerName.value = resolvedName.takeIf { it.isNotBlank() }
                _activeBoundGameUid.value = outcome.accessKey.boundGameUid.trim().takeIf { it.isNotBlank() }
                _destination.value = AppDestination.WelcomeSequence
            } else if (outcome is KeyVerificationOutcome.Denied &&
                outcome.reason.contains("DEVICE NOT SUPPORTED", ignoreCase = true)
            ) {
                _isDeviceBlocked.value = true
                _destination.value = AppDestination.DeviceNotSupported
            } else if (_destination.value == AppDestination.LoadingSession) {
                _destination.value = AppDestination.KeyGate
            }
        }
    }

    fun clearKeyVerificationError() {
        if (_keyVerification.value is KeyVerificationOutcome.Denied) {
            _keyVerification.value = KeyVerificationOutcome.Idle
        }
    }

    fun onWelcomeAnimationFinished() {
        _destination.value = AppDestination.MainHub(HubTab.HOME)
    }

    fun selectHubTab(tab: HubTab) {
        _destination.value = AppDestination.MainHub(tab)
    }

    fun openGame(game: GameModule) {
        _destination.value = AppDestination.GameInterface(game)
    }

    fun closeGameToDashboard() {
        _destination.value = AppDestination.MainHub(HubTab.HOME)
    }

    fun openStandaloneAdmin() {
        if (!_isAdmin.value) return
        _destination.value = AppDestination.StandaloneAdmin
    }

    fun navigateBackFromStandaloneAdmin() {
        _destination.value = if (_activeKeyCode.value != null) {
            AppDestination.MainHub(HubTab.HOME)
        } else {
            AppDestination.KeyGate
        }
    }

    // --- Game History Actions (Sample / Manual Only) ---

    fun recordGameResult(
        game: GameModule,
        periodCode: String,
        timerInterval: TimerInterval,
        outcome: String,
        resultNumber: Int,
        sourceType: String,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.addGameHistoryEntry(
                userId = currentUserId,
                gameModule = game,
                periodCode = periodCode,
                timerInterval = timerInterval,
                outcome = outcome,
                resultNumber = resultNumber,
                sourceType = sourceType,
                note = note
            )
        }
    }

    fun deleteGameResult(entryId: String) {
        viewModelScope.launch {
            repository.deleteGameHistoryEntry(currentUserId, entryId)
        }
    }

    // --- Admin Panel Key Management ---

    fun createAccessKey(
        customCode: String?,
        label: String,
        boundPlayerName: String,
        boundGameUid: String,
        expiresAtMillis: Long
    ) {
        if (!_isAdmin.value) {
            _adminFeedback.value = AdminFeedback("Administrator clearance required.", isError = true)
            return
        }
        viewModelScope.launch {
            _isAdminMutating.value = true
            val result = repository.createAccessKey(
                customCode = customCode,
                label = label,
                boundPlayerName = boundPlayerName,
                boundGameUid = boundGameUid,
                expiresAtMillis = expiresAtMillis
            )
            _isAdminMutating.value = false
            result.fold(
                onSuccess = { key ->
                    _lastGeneratedKey.value = key.keyCode
                    val meta = buildString {
                        if (key.boundPlayerName.isNotBlank()) append(" • ${key.boundPlayerName}")
                        if (key.boundGameUid.isNotBlank()) append(" • UID: ${key.boundGameUid}")
                    }
                    _adminFeedback.value = AdminFeedback("Generated key: ${key.keyCode}$meta")
                },
                onFailure = { error ->
                    _adminFeedback.value = AdminFeedback(
                        error.localizedMessage ?: "Failed to create access key",
                        isError = true
                    )
                }
            )
        }
    }

    fun expireAccessKey(keyCode: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _isAdminMutating.value = true
            val result = repository.expireAccessKey(keyCode)
            _isAdminMutating.value = false
            result.fold(
                onSuccess = { _adminFeedback.value = AdminFeedback("Marked $keyCode as EXPIRED") },
                onFailure = { e ->
                    _adminFeedback.value = AdminFeedback(e.localizedMessage ?: "Failed to expire key", isError = true)
                }
            )
        }
    }

    fun revokeAccessKey(keyCode: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _isAdminMutating.value = true
            val result = repository.revokeAccessKey(keyCode)
            _isAdminMutating.value = false
            result.fold(
                onSuccess = { _adminFeedback.value = AdminFeedback("Revoked key $keyCode") },
                onFailure = { e ->
                    _adminFeedback.value = AdminFeedback(e.localizedMessage ?: "Failed to revoke key", isError = true)
                }
            )
        }
    }

    fun reactivateAccessKey(keyCode: String, durationDays: Int = 7) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _isAdminMutating.value = true
            val newExpiry = System.currentTimeMillis() + durationDays * 86_400_000L
            val result = repository.reactivateAccessKey(keyCode, newExpiry)
            _isAdminMutating.value = false
            result.fold(
                onSuccess = { _adminFeedback.value = AdminFeedback("Reactivated $keyCode (+${durationDays}d)") },
                onFailure = { e ->
                    _adminFeedback.value = AdminFeedback(e.localizedMessage ?: "Failed to reactivate key", isError = true)
                }
            )
        }
    }

    fun deleteAccessKey(keyCode: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _isAdminMutating.value = true
            val result = repository.deleteAccessKey(keyCode)
            _isAdminMutating.value = false
            result.fold(
                onSuccess = { _adminFeedback.value = AdminFeedback("Deleted key $keyCode") },
                onFailure = { e ->
                    _adminFeedback.value = AdminFeedback(e.localizedMessage ?: "Failed to delete key", isError = true)
                }
            )
        }
    }

    fun setDevicePermission(targetUserId: String, deviceName: String, allow: Boolean) {
        if (!_isAdmin.value) return
        if (!allow && targetUserId == currentUserId) {
            _adminFeedback.value = AdminFeedback(
                "You cannot remove your own Administrator device.",
                isError = true
            )
            return
        }
        viewModelScope.launch {
            _isAdminMutating.value = true
            val result = repository.setDeviceBlocked(targetUserId, blocked = !allow)
            _isAdminMutating.value = false
            result.fold(
                onSuccess = {
                    val label = deviceName.ifBlank { "Device" }
                    _adminFeedback.value = if (allow) {
                        AdminFeedback("Permission granted for $label — Device can now open PREDICTOR 5.0.")
                    } else {
                        AdminFeedback("Removed $label — Device now shows 'Device Not Supported'.")
                    }
                },
                onFailure = { e ->
                    _adminFeedback.value = AdminFeedback(
                        e.localizedMessage ?: "Failed to update device permission",
                        isError = true
                    )
                }
            )
        }
    }

    fun revokeConnectedDevice(targetUserId: String, boundKeyCode: String, deviceName: String) {
        if (!_isAdmin.value) return
        if (targetUserId == currentUserId) {
            _adminFeedback.value = AdminFeedback(
                "You cannot revoke your own Administrator device.",
                isError = true
            )
            return
        }
        viewModelScope.launch {
            _isAdminMutating.value = true
            val result = repository.revokeDeviceAccess(targetUserId, boundKeyCode)
            _isAdminMutating.value = false
            result.fold(
                onSuccess = {
                    val detail = if (boundKeyCode.isNotBlank()) " & revoked $boundKeyCode" else ""
                    _adminFeedback.value = AdminFeedback("Removed $deviceName$detail — Device Not Supported active.")
                },
                onFailure = { e ->
                    _adminFeedback.value = AdminFeedback(
                        e.localizedMessage ?: "Failed to revoke device access",
                        isError = true
                    )
                }
            )
        }
    }

    fun runBackendVerification() {
        viewModelScope.launch {
            _isCheckingBackend.value = true
            _backendHealth.value = repository.verifyBackendConnection(
                databaseId = databaseId,
                isAdmin = _isAdmin.value
            )
            _isCheckingBackend.value = false
        }
    }

    fun dismissAdminFeedback() {
        _adminFeedback.value = null
    }

    private companion object {
        const val TAG = "PredictorVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
