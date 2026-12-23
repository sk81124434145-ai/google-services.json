package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.Date

class PredictorRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun checkAdminAuthorization(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (uid.isBlank() || !emailVerified) return false
        val currentUser = auth.currentUser ?: return false
        if (currentUser.uid != uid) return false
        val isGoogleProvider = currentUser.providerData.any { it.providerId == "google.com" }
        if (!isGoogleProvider) return false
        if (!email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) return false

        // Confirm authorization directly against server-enforced Firestore rules
        return try {
            db.collection("access_keys").limit(1).get().await()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "access_keys")
            false
        }
    }

    fun observeUserSession(userId: String): Flow<UserSession?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserSession::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncUserSession(
        userId: String,
        displayName: String,
        deviceName: String,
        deviceSupported: Boolean,
        activeKeyCode: String? = null,
        boundPlayerName: String? = null,
        boundGameUid: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeDisplay = displayName.trim().ifBlank { "Operator" }.take(80)
            val safeDevice = deviceName.trim().ifBlank { "Android Device" }.take(100)
            val safeKey = activeKeyCode?.trim()?.uppercase()?.take(40)
            val safePlayerName = boundPlayerName?.trim()?.take(80)
            val safeGameUid = boundGameUid?.trim()?.take(40)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val currentlyBlocked = existing.getBoolean("deviceBlocked") == true
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to safeDisplay,
                    "deviceName" to safeDevice,
                    "deviceSupported" to if (currentlyBlocked) false else deviceSupported,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!safeKey.isNullOrBlank() && !currentlyBlocked) {
                    updateMap["activeKeyCode"] = safeKey
                }
                if (safePlayerName != null && !currentlyBlocked) {
                    updateMap["boundPlayerName"] = safePlayerName
                }
                if (safeGameUid != null && !currentlyBlocked) {
                    updateMap["boundGameUid"] = safeGameUid
                }
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeDisplay,
                    "deviceName" to safeDevice,
                    "deviceSupported" to deviceSupported,
                    "deviceBlocked" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!safeKey.isNullOrBlank()) {
                    createMap["activeKeyCode"] = safeKey
                }
                if (!safePlayerName.isNullOrBlank()) {
                    createMap["boundPlayerName"] = safePlayerName
                }
                if (!safeGameUid.isNullOrBlank()) {
                    createMap["boundGameUid"] = safeGameUid
                }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun verifyAccessKey(
        rawKeyCode: String,
        deviceName: String,
        displayName: String,
        deviceSupported: Boolean
    ): KeyVerificationOutcome {
        val normalized = normalizeKeyCode(rawKeyCode)
        if (normalized.length !in 6..40 || !KEY_REGEX.matches(normalized)) {
            return KeyVerificationOutcome.Denied("Invalid key format. Use letters, numbers, and hyphens (6–40 chars).")
        }
        val path = "access_keys/$normalized"
        return try {
            val uid = requireUserId()
            // Enforce admin device block before allowing key verification
            val sessionSnap = db.collection("users").document(uid).get().await()
            if (sessionSnap.exists() && sessionSnap.getBoolean("deviceBlocked") == true) {
                return KeyVerificationOutcome.Denied(
                    "DEVICE NOT SUPPORTED — This device has been removed by the administrator. Wait for admin permission."
                )
            }

            val docRef = db.collection("access_keys").document(normalized)
            val snapshot = try {
                docRef.get(com.google.firebase.firestore.Source.SERVER).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return KeyVerificationOutcome.Denied(
                    "Unable to verify key with server. Check your internet connection and try again."
                )
            }
            if (!snapshot.exists()) {
                return KeyVerificationOutcome.Denied("Access key not found in backend registry.")
            }
            val key = snapshot.toObject(
                AccessKey::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return KeyVerificationOutcome.Denied("Unable to decode access key record.")

            val now = System.currentTimeMillis()
            val lifecycle = key.effectiveStatus(now)
            when (lifecycle) {
                KeyLifecycleStatus.REVOKED ->
                    return KeyVerificationOutcome.Denied("KEY REVOKED — This access key has been revoked by the administrator.")
                KeyLifecycleStatus.EXPIRED ->
                    return KeyVerificationOutcome.Denied("KEY EXPIRED — This access key has expired. Tap GET KEY ACCESS below for a new key.")
                KeyLifecycleStatus.ACTIVE -> Unit
            }

            if (key.claimedByUid.isNotBlank() && key.claimedByUid != uid) {
                return KeyVerificationOutcome.Denied("This access key is already bound to another account.")
            }

            // Claim/verify key atomically on backend
            val safeDevice = deviceName.trim().ifBlank { "Android Device" }.take(100)
            docRef.update(
                mapOf(
                    "claimedByUid" to uid,
                    "claimedDeviceName" to safeDevice,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val resolvedPlayerName = key.boundPlayerName.trim().ifBlank { key.label.trim() }.take(80)
            val resolvedGameUid = key.boundGameUid.trim().take(40)

            syncUserSession(
                userId = uid,
                displayName = displayName,
                deviceName = safeDevice,
                deviceSupported = deviceSupported,
                activeKeyCode = normalized,
                boundPlayerName = resolvedPlayerName,
                boundGameUid = resolvedGameUid
            )

            KeyVerificationOutcome.Verified(
                key.copy(
                    keyCode = normalized,
                    claimedByUid = uid,
                    claimedDeviceName = safeDevice
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            KeyVerificationOutcome.Denied(e.localizedMessage ?: "Backend verification failed.")
        }
    }

    suspend fun revalidateActiveKey(keyCode: String): KeyLifecycleStatus? {
        val normalized = normalizeKeyCode(keyCode)
        if (normalized.isBlank() || !KEY_REGEX.matches(normalized)) return null
        val path = "access_keys/$normalized"
        return try {
            requireUserId()
            val docRef = db.collection("access_keys").document(normalized)
            val snap = try {
                docRef.get(com.google.firebase.firestore.Source.SERVER).await()
            } catch (_: Exception) {
                docRef.get().await()
            }
            if (!snap.exists()) return KeyLifecycleStatus.REVOKED
            val key = snap.toObject(
                AccessKey::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return KeyLifecycleStatus.EXPIRED
            key.effectiveStatus()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    fun observeAccessKey(keyCode: String): Flow<AccessKey?> = flow {
        val normalized = normalizeKeyCode(keyCode)
        if (normalized.isBlank() || !KEY_REGEX.matches(normalized)) {
            emit(null)
            return@flow
        }
        val uid = requireUserId()
        val path = "access_keys/$normalized"
        emitAll(
            db.collection("access_keys").document(normalized)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            AccessKey::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun clearActiveKeyInSession(userId: String) {
        try {
            val uid = requireUserId()
            if (uid != userId) return
            db.collection("users").document(uid).update(
                mapOf(
                    "activeKeyCode" to "",
                    "boundPlayerName" to "",
                    "boundGameUid" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
        }
    }

    // --- Admin Panel Operations (Protected by Firestore isAdmin() rules) ---

    fun observeAllAccessKeys(): Flow<List<AccessKey>> = flow {
        val uid = requireUserId()
        val path = "access_keys"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AccessKey::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createAccessKey(
        customCode: String?,
        label: String,
        boundPlayerName: String,
        boundGameUid: String,
        expiresAtMillis: Long
    ): Result<AccessKey> {
        val normalized = if (customCode.isNullOrBlank()) {
            generateSecureKeyCode()
        } else {
            normalizeKeyCode(customCode)
        }
        val path = "access_keys/$normalized"
        return try {
            val uid = requireUserId()
            require(normalized.length in 6..40 && KEY_REGEX.matches(normalized)) {
                "Key code must be 6–40 characters (A–Z, 0–9, hyphen)."
            }
            require(expiresAtMillis > System.currentTimeMillis()) {
                "Expiry date must be in the future."
            }
            val safePlayerName = boundPlayerName.trim().take(80)
            val safeGameUid = boundGameUid.trim().take(40)
            val safeLabel = label.trim().ifBlank { safePlayerName }.take(80)
            val expiresTimestamp = Timestamp(Date(expiresAtMillis))
            val docRef = db.collection("access_keys").document(normalized)
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.failure(IllegalStateException("Access key $normalized already exists."))
            }
            val payload = mutableMapOf<String, Any>(
                "keyCode" to normalized,
                "status" to KeyLifecycleStatus.ACTIVE.name,
                "expiresAt" to expiresTimestamp,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeLabel.isNotBlank()) {
                payload["label"] = safeLabel
            }
            if (safePlayerName.isNotBlank()) {
                payload["boundPlayerName"] = safePlayerName
            }
            if (safeGameUid.isNotBlank()) {
                payload["boundGameUid"] = safeGameUid
            }
            docRef.set(payload).await()
            Result.success(
                AccessKey(
                    id = normalized,
                    keyCode = normalized,
                    label = safeLabel,
                    boundPlayerName = safePlayerName,
                    boundGameUid = safeGameUid,
                    status = KeyLifecycleStatus.ACTIVE.name,
                    expiresAt = expiresTimestamp,
                    createdBy = uid
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun expireAccessKey(keyCode: String): Result<Unit> {
        val normalized = normalizeKeyCode(keyCode)
        val path = "access_keys/$normalized"
        return try {
            requireUserId()
            require(normalized.isNotBlank()) { "Key code required" }
            val docRef = db.collection("access_keys").document(normalized)
            val claimedUid = runCatching { docRef.get().await().getString("claimedByUid") }.getOrNull()
            docRef.update(
                mapOf(
                    "status" to KeyLifecycleStatus.EXPIRED.name,
                    "expiresAt" to Timestamp(Date(System.currentTimeMillis() - 60_000L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!claimedUid.isNullOrBlank()) {
                runCatching {
                    db.collection("users").document(claimedUid).update(
                        mapOf(
                            "activeKeyCode" to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun revokeAccessKey(keyCode: String): Result<Unit> {
        val normalized = normalizeKeyCode(keyCode)
        val path = "access_keys/$normalized"
        return try {
            requireUserId()
            require(normalized.isNotBlank()) { "Key code required" }
            val docRef = db.collection("access_keys").document(normalized)
            val claimedUid = runCatching { docRef.get().await().getString("claimedByUid") }.getOrNull()
            docRef.update(
                mapOf(
                    "status" to KeyLifecycleStatus.REVOKED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!claimedUid.isNullOrBlank()) {
                runCatching {
                    db.collection("users").document(claimedUid).update(
                        mapOf(
                            "activeKeyCode" to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun reactivateAccessKey(keyCode: String, newExpiresAtMillis: Long): Result<Unit> {
        val normalized = normalizeKeyCode(keyCode)
        val path = "access_keys/$normalized"
        return try {
            requireUserId()
            require(normalized.isNotBlank()) { "Key code required" }
            require(newExpiresAtMillis > System.currentTimeMillis()) { "Expiry must be in the future" }
            db.collection("access_keys").document(normalized).update(
                mapOf(
                    "status" to KeyLifecycleStatus.ACTIVE.name,
                    "expiresAt" to Timestamp(Date(newExpiresAtMillis)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAccessKey(keyCode: String): Result<Unit> {
        val normalized = normalizeKeyCode(keyCode)
        val path = "access_keys/$normalized"
        return try {
            requireUserId()
            require(normalized.isNotBlank()) { "Key code required" }
            val docRef = db.collection("access_keys").document(normalized)
            val claimedUid = runCatching { docRef.get().await().getString("claimedByUid") }.getOrNull()
            docRef.delete().await()
            if (!claimedUid.isNullOrBlank()) {
                runCatching {
                    db.collection("users").document(claimedUid).update(
                        mapOf(
                            "activeKeyCode" to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeConnectedDevices(): Flow<List<UserSession>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection(path)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setDeviceBlocked(targetUserId: String, blocked: Boolean): Result<Unit> {
        val userPath = "users/$targetUserId"
        return try {
            requireUserId()
            require(targetUserId.isNotBlank()) { "Target user ID required" }
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "deviceBlocked" to blocked,
                    "deviceSupported" to !blocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun fetchUserSessionFromServer(userId: String): UserSession? {
        return try {
            val uid = requireUserId()
            if (uid != userId) return null
            val snap = db.collection("users").document(uid)
                .get(com.google.firebase.firestore.Source.SERVER)
                .await()
            if (snap.exists()) {
                snap.toObject(
                    UserSession::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$userId")
            null
        }
    }

    suspend fun revokeDeviceAccess(targetUserId: String, boundKeyCode: String): Result<Unit> {
        val userPath = "users/$targetUserId"
        return try {
            requireUserId()
            require(targetUserId.isNotBlank()) { "Target user ID required" }
            val normalizedKey = normalizeKeyCode(boundKeyCode)
            if (normalizedKey.isNotBlank()) {
                val keyRef = db.collection("access_keys").document(normalizedKey)
                val keySnap = keyRef.get().await()
                if (keySnap.exists()) {
                    keyRef.update(
                        mapOf(
                            "status" to KeyLifecycleStatus.REVOKED.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "activeKeyCode" to "",
                    "deviceBlocked" to true,
                    "deviceSupported" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun verifyBackendConnection(
        databaseId: String,
        isAdmin: Boolean
    ): BackendHealthReport {
        val start = System.currentTimeMillis()
        val user = auth.currentUser
        val uid = user?.uid.orEmpty()
        val email = user?.email.orEmpty()
        val verified = user?.isEmailVerified == true
        val provider = user?.providerData
            ?.map { it.providerId }
            ?.firstOrNull { it != "firebase" }
            ?: "google.com"

        if (uid.isBlank()) {
            return BackendHealthReport(
                authSignedIn = false,
                authProvider = "NONE",
                email = "",
                emailVerified = false,
                databaseId = databaseId,
                firestoreReachable = false,
                adminRulesVerified = false,
                latencyMs = 0L,
                checkedAtMillis = System.currentTimeMillis(),
                diagnosticMessage = "Not signed in to Firebase Authentication."
            )
        }

        var firestoreOk = false
        var adminRuleOk = false
        var message = "Connection verified."

        try {
            // Live server check on owner document
            db.collection("users").document(uid)
                .get(com.google.firebase.firestore.Source.SERVER)
                .await()
            firestoreOk = true

            if (isAdmin) {
                db.collection("access_keys").limit(1)
                    .get(com.google.firebase.firestore.Source.SERVER)
                    .await()
                adminRuleOk = true
                message = "Firebase Auth, Enterprise Firestore DB, and Admin security rules verified."
            } else {
                message = "Firebase Auth & Firestore connected. Standard user scope enforced (Admin rules locked)."
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid")
            message = e.localizedMessage ?: "Unable to reach Firestore server."
        }

        val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
        return BackendHealthReport(
            authSignedIn = true,
            authProvider = provider,
            email = email,
            emailVerified = verified,
            databaseId = databaseId,
            firestoreReachable = firestoreOk,
            adminRulesVerified = adminRuleOk,
            latencyMs = elapsed,
            checkedAtMillis = System.currentTimeMillis(),
            diagnosticMessage = message
        )
    }

    // --- Per-User Game History (Sample / Manually Supplied Results) ---

    fun observeGameHistory(userId: String): Flow<List<GameHistoryEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session user mismatch" }
        val path = "users/$uid/game_history"
        emitAll(
            db.collection("users").document(uid).collection("game_history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GameHistoryEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addGameHistoryEntry(
        userId: String,
        gameModule: GameModule,
        periodCode: String,
        timerInterval: TimerInterval,
        outcome: String,
        resultNumber: Int,
        sourceType: String,
        note: String = ""
    ): Result<Unit> {
        val path = "users/$userId/game_history"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safePeriod = periodCode.trim().ifBlank { "PERIOD-001" }.take(40)
            val safeOutcome = if (outcome.uppercase() == "SMALL") "SMALL" else "BIG"
            val safeDigit = resultNumber.coerceIn(0, 9).toLong()
            val safeSource = if (sourceType.uppercase() == "MANUAL") "MANUAL" else "SAMPLE"
            val safeNote = note.trim().let { raw ->
                when {
                    raw.isBlank() -> "${gameModule.displayName} • Instant Result"
                    raw.startsWith(gameModule.displayName, ignoreCase = true) -> raw
                    else -> "${gameModule.displayName} • $raw"
                }
            }.take(120)

            val docRef = db.collection("users").document(uid).collection("game_history").document()
            val payload = mutableMapOf<String, Any>(
                "gameId" to gameModule.firestoreGameId,
                "periodCode" to safePeriod,
                "timerSeconds" to timerInterval.seconds.toLong(),
                "outcome" to safeOutcome,
                "resultNumber" to safeDigit,
                "sourceType" to safeSource,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (safeNote.isNotBlank()) {
                payload["note"] = safeNote
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGameHistoryEntry(userId: String, entryId: String): Result<Unit> {
        val path = "users/$userId/game_history/$entryId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(entryId.isNotBlank()) { "Entry ID must not be blank" }
            db.collection("users").document(uid)
                .collection("game_history").document(entryId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "sk81124434145@gmail.com"
        private val KEY_REGEX = Regex("^[A-Z0-9\\-]+$")
        private const val KEY_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        private val secureRandom = SecureRandom()

        fun normalizeKeyCode(raw: String): String =
            raw.trim().uppercase().replace(" ", "-")

        fun generateSecureKeyCode(): String {
            fun block(len: Int): String = buildString(len) {
                repeat(len) { append(KEY_CHARS[secureRandom.nextInt(KEY_CHARS.length)]) }
            }
            return "PRED-${block(4)}-${block(4)}-${block(4)}"
        }
    }
}
