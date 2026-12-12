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
    GAMES,
    DEVICE,
    ACCESS_KEY
}

sealed interface AppDestination {
    data object LoadingSession : AppDestination
    data object KeyGate : AppDestination
    data object WelcomeSequence : AppDestination
    data class MainHub(val tab: HubTab = HubTab.GAMES) : AppDestination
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
                                if (!startInAdmin) {
                                    _destination.value = AppDestination.WelcomeSequence
                                }
                                return@collect
                            }
                        }
                        _activeKeyCode.value = null
                        if (!startInAdmin) {
                            _destination.value = AppDestination.KeyGate
                        }
                    }
                }
        }
    }

    fun syncDeviceTelemetry(telemetry: DeviceTelemetry) {
        viewModelScope.launch {
            repository.syncUserSession(
                userId = currentUserId,
                displayName = userDisplayName,
                deviceName = telemetry.deviceName,
                deviceSupported = telemetry.deviceSupported,
                activeKeyCode = _activeKeyCode.value
            )
        }
    }

    fun verifyAccessKey(rawKey: String, telemetry: DeviceTelemetry) {
        viewModelScope.launch {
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
                _activeKeyCode.value = outcome.accessKey.keyCode
                _destination.value = AppDestination.WelcomeSequence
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
        _destination.value = AppDestination.MainHub(HubTab.GAMES)
    }

    fun selectHubTab(tab: HubTab) {
        _destination.value = AppDestination.MainHub(tab)
    }

    fun openGame(game: GameModule) {
        _destination.value = AppDestination.GameInterface(game)
    }

    fun closeGameToDashboard() {
        _destination.value = AppDestination.MainHub(HubTab.GAMES)
    }

    fun openStandaloneAdmin() {
        if (!_isAdmin.value) return
        _destination.value = AppDestination.StandaloneAdmin
    }

    fun navigateBackFromStandaloneAdmin() {
        _destination.value = if (_activeKeyCode.value != null) {
            AppDestination.MainHub(HubTab.GAMES)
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

    fun createAccessKey(customCode: String?, label: String, expiresAtMillis: Long) {
        if (!_isAdmin.value) {
            _adminFeedback.value = AdminFeedback("Administrator clearance required.", isError = true)
            return
        }
        viewModelScope.launch {
            _isAdminMutating.value = true
            val result = repository.createAccessKey(customCode, label, expiresAtMillis)
            _isAdminMutating.value = false
            result.fold(
                onSuccess = { key ->
                    _lastGeneratedKey.value = key.keyCode
                    _adminFeedback.value = AdminFeedback("Generated key: ${key.keyCode}")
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

    fun revokeConnectedDevice(targetUserId: String, boundKeyCode: String, deviceName: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _isAdminMutating.value = true
            val result = repository.revokeDeviceAccess(targetUserId, boundKeyCode)
            _isAdminMutating.value = false
            result.fold(
                onSuccess = {
                    val detail = if (boundKeyCode.isNotBlank()) " & revoked $boundKeyCode" else ""
                    _adminFeedback.value = AdminFeedback("Disconnected $deviceName$detail")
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
