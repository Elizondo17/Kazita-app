package com.example.data.repository

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.model.AccessSolicitud
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AuditLogEntry
import com.example.data.model.CartLineItem
import com.example.data.model.GENERAL_POOL_SELLER_ID
import com.example.data.model.KazitaHierarchyRequest
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.KazitaTeamNotification
import com.example.data.model.PreOrderStatus
import com.example.data.model.StoreClient
import com.example.data.model.StoreCodeLookup
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberRole
import com.example.data.model.StoreSummary
import com.example.data.model.SuperuserInboxNotice
import com.example.data.model.emailToClaimDocId
import com.example.data.model.generateRandomCode
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

enum class OwnerClaimOp {
    NONE,
    CLAIM,
    RELEASE
}

sealed class CloudSignInResult {
    data class Success(val firebaseUser: FirebaseUser) : CloudSignInResult()
    data object Cancelled : CloudSignInResult()
    data class Error(val message: String) : CloudSignInResult()
}

class KazitaFirestoreWriteException(message: String, cause: Throwable? = null) : Exception(message, cause)

class KazitaFirestoreRepository(context: Context) {

    private val appContext = context.applicationContext
    private val credentialManager: CredentialManager by lazy { CredentialManager.create(appContext) }

    private val db: FirebaseFirestore by lazy {
        val dbId = appContext.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(dbId)
    }

    private val auth: FirebaseAuth by lazy { Firebase.auth }

    fun isFirebaseAvailable(): Boolean {
        return runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
    }

    fun currentFirebaseUser(): FirebaseUser? {
        if (!isFirebaseAvailable()) return null
        return runCatching { auth.currentUser }.getOrNull()
    }

    private fun requireUserId(): String {
        return currentFirebaseUser()?.uid
            ?: throw IllegalStateException("El usuario debe iniciar sesión con Google antes de acceder a Firestore.")
    }

    private fun requireVerifiedEmail(): String {
        return currentFirebaseUser()?.email?.trim()?.lowercase()
            ?: throw IllegalStateException("Correo Google requerido.")
    }

    fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
        val causes = generateSequence(exception) { it.cause }
        val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
            ?: causes.firstOrNull { it !is CancellationException }
            ?: exception

        val currentUser = currentFirebaseUser()
        val providerInfoList = currentUser?.providerData?.map { provider ->
            JSONObject().apply {
                put("providerId", provider.providerId)
                put("email", provider.email)
            }
        } ?: emptyList()

        val authInfoJson = JSONObject().apply {
            put("userId", currentUser?.uid)
            put("email", currentUser?.email)
            put("emailVerified", currentUser?.isEmailVerified)
            put("tenantId", currentUser?.tenantId)
            put("providerInfo", JSONArray(providerInfoList))
        }

        val errorInfoJson = JSONObject().apply {
            put("error", rootError.message ?: rootError.toString())
            put("operationType", operationType.value)
            put("path", path)
            put("collection", path?.substringBefore("/")?.substringBefore(";"))
            put("document", path)
            put("authInfo", authInfoJson)
        }

        val jsonString = errorInfoJson.toString()
        Log.e("FirestoreError", "Firestore Error: $jsonString")
        return jsonString
    }

    private fun resolveWebClientId(): String? {
        return runCatching { appContext.getString(R.string.default_web_client_id) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
    }

    suspend fun attemptSilentGoogleSignIn(): FirebaseUser? {
        if (!isFirebaseAvailable()) return null
        currentFirebaseUser()?.let { return it }
        val clientId = resolveWebClientId() ?: return null

        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val cred = credentialManager.getCredential(appContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await().user
            } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun signInWithGoogleInteractive(activityContext: Context): CloudSignInResult {
        if (!isFirebaseAvailable()) {
            return CloudSignInResult.Error("Firebase no está inicializado en esta compilación.")
        }
        val clientId = resolveWebClientId()
            ?: return CloudSignInResult.Error("Falta configuración de Google Sign-In (google-services.json).")

        val activity = activityContext as? Activity
            ?: return CloudSignInResult.Error("Se requiere una actividad activa para abrir el selector de Google.")

        return try {
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val user = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await().user
                if (user != null) CloudSignInResult.Success(user)
                else CloudSignInResult.Error("No se pudo obtener la sesión de Firebase.")
            } else {
                CloudSignInResult.Error("Credencial de Google no reconocida.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
            CloudSignInResult.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            CloudSignInResult.Error(e.localizedMessage ?: "Error al iniciar sesión con Google.")
        }
    }

    suspend fun signOutCloud() {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                if (isFirebaseAvailable()) {
                    runCatching { auth.signOut() }
                }
            }
        }
    }

    suspend fun registerFcmTokenAndTopics(isSuperuser: Boolean, activeStoreId: String?) {
        if (!isFirebaseAvailable()) return
        val user = currentFirebaseUser() ?: return
        val email = user.email?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return
        runCatching {
            val messaging = FirebaseMessaging.getInstance()
            val token = messaging.token.await()
            if (token.isNotBlank()) {
                db.collection("user_fcm_tokens").document(user.uid).set(
                    mapOf(
                        "uid" to user.uid,
                        "email" to email,
                        "token" to token,
                        "updatedAtMs" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            messaging.subscribeToTopic("kazita_all_stores")
            if (isSuperuser) {
                messaging.subscribeToTopic("kazita_superuser")
            }
            if (!activeStoreId.isNullOrBlank()) {
                messaging.subscribeToTopic("kazita_store_$activeStoreId")
            }
        }.onFailure { err ->
            Log.w("KazitaFCM", "No se pudo registrar FCM token/tópicos: ${err.message}")
        }
    }

    suspend fun syncUserAccessDoc(
        storeId: String,
        role: KazitaRole,
        memberId: String,
        active: Boolean
    ) {
        if (!isFirebaseAvailable()) return
        val user = currentFirebaseUser() ?: return
        val email = user.email?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return
        val now = System.currentTimeMillis()
        runCatching {
            db.collection("users").document(user.uid).set(
                mapOf(
                    "uid" to user.uid,
                    "email" to email.take(120),
                    "storeId" to storeId.take(100),
                    "roleRaw" to role.name,
                    "memberId" to memberId.take(100),
                    "active" to active,
                    "updatedAtMs" to now,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }.onFailure { err ->
            Log.w("KazitaUserDoc", "No se pudo sincronizar /users/${user.uid}: ${err.message}")
        }
    }

    suspend fun resolveStoreCodeLookup(rawCode: String): StoreCodeLookup? {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null) return null
        val clean = rawCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
        if (clean.length < 4) return null
        return runCatching {
            val snap = db.collection("store_codes").document(clean).get().await()
            if (snap.exists()) {
                snap.toObject(StoreCodeLookup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
        }.getOrNull()
    }

    suspend fun upsertStoreCodeLookup(store: StoreSummary): Result<Unit> {
        val code = store.effectiveStoreCode()
        val docRef = db.collection("store_codes").document(code)
        return try {
            requireUserId()
            docRef.set(
                mapOf(
                    "storeCode" to code,
                    "storeId" to store.id,
                    "storeName" to store.name.trim().take(60),
                    "ownerEmails" to store.resolvedOwnerEmails(),
                    "active" to store.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun hasSuperuserDocument(uid: String): Boolean {
        if (!isFirebaseAvailable() || uid.isBlank() || currentFirebaseUser() == null) return false
        return runCatching {
            db.collection("superusers").document(uid).get().await().exists()
        }.getOrDefault(false)
    }

    suspend fun fetchAuthorizedStoresOnce(isSuperuser: Boolean, userEmail: String): List<StoreSummary> {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null) return emptyList()
        val normalizedEmail = userEmail.trim().lowercase()
        return runCatching {
            val query = if (isSuperuser) {
                db.collection("stores")
            } else {
                db.collection("stores").whereArrayContains("memberEmails", normalizedEmail)
            }
            query.get().await().toObjects(StoreSummary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrElse { emptyList() }
    }

    fun observeStoresForSession(isSuperuser: Boolean, userEmail: String): Flow<List<StoreSummary>> = flow {
        val uid = requireUserId()
        val normalizedEmail = userEmail.trim().lowercase()
        val path = "stores"
        val query = if (isSuperuser) {
            db.collection("stores")
        } else {
            db.collection("stores").whereArrayContains("memberEmails", normalizedEmail)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StoreSummary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeProducts(storeId: String, isSellerOnly: Boolean = false): Flow<List<KazitaProduct>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/products"
        val col = db.collection("stores").document(storeId).collection("products")
        val query = if (isSellerOnly) col.whereEqualTo("visible", true) else col
        emitAll(
            query.snapshots()
                .map { it.toObjects(KazitaProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMembers(storeId: String, isSellerOnly: Boolean, userEmail: String): Flow<List<StoreMember>> = flow {
        val uid = requireUserId()
        val normalizedEmail = userEmail.trim().lowercase()
        val col = db.collection("stores").document(storeId).collection("members")
        val query = if (isSellerOnly) col.whereEqualTo("email", normalizedEmail) else col
        val path = "stores/$storeId/members"
        emitAll(
            query.snapshots()
                .map { it.toObjects(StoreMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeSales(storeId: String, isSellerOnly: Boolean, userEmail: String): Flow<List<KazitaSale>> = flow {
        val uid = requireUserId()
        val normalizedEmail = userEmail.trim().lowercase()
        val col = db.collection("stores").document(storeId).collection("sales")
        val query = if (isSellerOnly) col.whereEqualTo("sellerEmail", normalizedEmail) else col
        val path = "stores/$storeId/sales"
        emitAll(
            query.snapshots()
                .map { it.toObjects(KazitaSale::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observePreOrders(storeId: String, isSellerOnly: Boolean, userEmail: String): Flow<List<KazitaPreOrder>> = flow {
        val uid = requireUserId()
        val normalizedEmail = userEmail.trim().lowercase()
        val col = db.collection("stores").document(storeId).collection("pre_orders")
        val query = if (isSellerOnly) col.whereEqualTo("sellerEmail", normalizedEmail) else col
        val path = "stores/$storeId/pre_orders"
        emitAll(
            query.snapshots()
                .map { it.toObjects(KazitaPreOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeClients(storeId: String, isSellerOnly: Boolean, userEmail: String): Flow<List<StoreClient>> = flow {
        val uid = requireUserId()
        val normalizedEmail = userEmail.trim().lowercase()
        val col = db.collection("stores").document(storeId).collection("clients")
        val query = if (isSellerOnly) col.whereEqualTo("sellerEmail", normalizedEmail) else col
        val path = "stores/$storeId/clients"
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(StoreClient::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.lastOrderAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeStoreAuditLogs(storeId: String): Flow<List<AuditLogEntry>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/audit_logs"
        emitAll(
            db.collection("stores").document(storeId).collection("audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observePlatformAuditLogs(): Flow<List<AuditLogEntry>> = flow {
        val uid = requireUserId()
        val path = "platform_audit_logs"
        emitAll(
            db.collection("platform_audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    // ==================== FASE 1 & 5: SOLICITUDES & INBOX ====================

    suspend fun ensureOrGetMySolicitud(
        email: String,
        nombre: String,
        uid: String,
        codigoTienda: String = ""
    ): Result<AccessSolicitud> {
        val docId = "sol_$uid"
        val docRef = db.collection("solicitudes").document(docId)
        return try {
            requireUserId()
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(AccessSolicitud::class.java)
                    ?: AccessSolicitud(id = docId, correo = email.lowercase(), nombre = nombre, uid = uid)
                Result.success(existing)
            } else {
                val now = System.currentTimeMillis()
                val cleanEmail = email.trim().lowercase()
                val cleanName = nombre.trim().ifBlank { cleanEmail.substringBefore("@") }.take(80)
                val cleanCode = codigoTienda.trim().uppercase().take(40)
                val lookup = if (cleanCode.isNotBlank()) resolveStoreCodeLookup(cleanCode) else null
                val targetStoreId = lookup?.takeIf { it.active }?.storeId ?: ""
                val targetOwnerEmails = lookup?.takeIf { it.active }?.ownerEmails ?: emptyList()
                docRef.set(
                    mapOf(
                        "correo" to cleanEmail,
                        "nombre" to cleanName,
                        "uid" to uid,
                        "codigoTienda" to cleanCode,
                        "targetStoreId" to targetStoreId,
                        "targetOwnerEmails" to targetOwnerEmails,
                        "estado" to "pendiente",
                        "assignedStoreId" to "",
                        "motivoRechazo" to "",
                        "fechaMs" to now,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(
                    AccessSolicitud(
                        id = docId,
                        correo = cleanEmail,
                        nombre = cleanName,
                        uid = uid,
                        codigoTienda = cleanCode,
                        targetStoreId = targetStoreId,
                        targetOwnerEmails = targetOwnerEmails,
                        estado = "pendiente",
                        fechaMs = now
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateMySolicitudCode(
        solicitudId: String,
        codigoTienda: String,
        nombre: String
    ): Result<AccessSolicitud?> {
        val docRef = db.collection("solicitudes").document(solicitudId)
        return try {
            requireUserId()
            val cleanCode = codigoTienda.trim().uppercase().take(40)
            val lookup = if (cleanCode.isNotBlank()) resolveStoreCodeLookup(cleanCode) else null
            if (cleanCode.isNotBlank() && (lookup == null || !lookup.active)) {
                return Result.failure(IllegalArgumentException("Código de tienda \"$cleanCode\" no encontrado o inactivo."))
            }
            val targetStoreId = lookup?.storeId ?: ""
            val targetOwnerEmails = lookup?.ownerEmails ?: emptyList()
            docRef.update(
                mapOf(
                    "codigoTienda" to cleanCode,
                    "targetStoreId" to targetStoreId,
                    "targetOwnerEmails" to targetOwnerEmails,
                    "nombre" to nombre.trim().take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val updated = docRef.get().await().toObject(AccessSolicitud::class.java)
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeStoreTargetedSolicitudes(ownerEmail: String): Flow<List<AccessSolicitud>> = flow {
        val uid = requireUserId()
        val normalizedEmail = ownerEmail.trim().lowercase()
        emitAll(
            db.collection("solicitudes")
                .whereArrayContains("targetOwnerEmails", normalizedEmail)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AccessSolicitud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.fechaMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, "solicitudes", uid)
                    throw error
                }
        )
    }

    fun observeMySolicitud(userEmail: String): Flow<AccessSolicitud?> = flow {
        val uid = requireUserId()
        val normalizedEmail = userEmail.trim().lowercase()
        emitAll(
            db.collection("solicitudes")
                .whereEqualTo("correo", normalizedEmail)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AccessSolicitud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .maxByOrNull { it.fechaMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, "solicitudes", uid)
                    throw error
                }
        )
    }

    fun observeAllSolicitudes(): Flow<List<AccessSolicitud>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("solicitudes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AccessSolicitud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.fechaMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, "solicitudes", uid)
                    throw error
                }
        )
    }

    fun observeSuperuserInbox(): Flow<List<SuperuserInboxNotice>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("superuser_inbox")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SuperuserInboxNotice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, "superuser_inbox", uid)
                    throw error
                }
        )
    }

    suspend fun markInboxNoticeRead(noticeId: String): Result<Unit> {
        val docRef = db.collection("superuser_inbox").document(noticeId)
        return try {
            requireUserId()
            docRef.update("read", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun checkOwnerAlreadyHasStore(email: String): Boolean {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null) return false
        val claimId = emailToClaimDocId(email)
        return runCatching {
            db.collection("owner_claims").document(claimId).get().await().exists()
        }.getOrDefault(false)
    }

    suspend fun createStoreForApprovedSolicitud(
        solicitud: AccessSolicitud,
        store: StoreSummary,
        initialOwner: StoreMember
    ): Result<Unit> {
        val currentFbUser = currentFirebaseUser()
            ?: return Result.failure(IllegalStateException("Inicia sesión con Google de Superusuario."))
        val actorEmail = currentFbUser.email?.trim()?.lowercase().orEmpty()
        val storeRef = db.collection("stores").document(store.id)
        val ownerEmail = store.ownerEmail.trim().lowercase()
        val ownerMemberRef = storeRef.collection("members").document(initialOwner.id)
        val claimRef = db.collection("owner_claims").document(emailToClaimDocId(ownerEmail))
        val storeCode = store.effectiveStoreCode()
        val codeRef = db.collection("store_codes").document(storeCode)
        val solRef = db.collection("solicitudes").document(solicitud.id)
        val notifId = "ntf_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val notifRef = db.collection("team_notifications").document(notifId)
        val sellerCode = initialOwner.effectiveSellerCode().ifBlank { generateRandomCode(7) }.take(16)
        val nowMs = System.currentTimeMillis()
        val batchWritePaths = listOf(storeRef.path, ownerMemberRef.path, codeRef.path, claimRef.path, solRef.path, notifRef.path)

        return try {
            requireUserId()
            val claimSnap = claimRef.get().await()
            if (claimSnap.exists() && claimSnap.getString("storeId") != store.id) {
                return Result.failure(
                    IllegalStateException("El correo $ownerEmail ya pertenece a otra tienda. Colección=owner_claims documento=${claimRef.path}.")
                )
            }
            val normalizedStore = store.copy(storeCode = storeCode)
            val batch = db.batch()
            batch.set(storeRef, buildStorePayload(normalizedStore, isNew = true))
            batch.set(
                ownerMemberRef,
                mapOf(
                    "storeId" to normalizedStore.id,
                    "uid" to initialOwner.uid.take(128),
                    "name" to initialOwner.name.trim().ifBlank { ownerEmail.substringBefore("@") }.take(60),
                    "email" to ownerEmail.take(120),
                    "roleRaw" to StoreMemberRole.OWNER.name,
                    "whatsappPhone" to initialOwner.whatsappPhone.trim().take(30),
                    "sellerCode" to sellerCode,
                    "catalogCode" to initialOwner.catalogCode.ifBlank { sellerCode }.trim().take(30),
                    "active" to true,
                    "enabled" to true,
                    "todaySalesTotal" to 0.0,
                    "todayFixedProfitTotal" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                codeRef,
                mapOf(
                    "storeCode" to storeCode,
                    "storeId" to normalizedStore.id,
                    "storeName" to normalizedStore.name.trim().take(60),
                    "ownerEmails" to normalizedStore.resolvedOwnerEmails(),
                    "active" to normalizedStore.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                claimRef,
                mapOf(
                    "email" to ownerEmail,
                    "storeId" to normalizedStore.id,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                solRef,
                mapOf(
                    "estado" to "aprobada",
                    "assignedStoreId" to normalizedStore.id,
                    "motivoRechazo" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notifRef,
                mapOf(
                    "id" to notifId,
                    "type" to "SUPERUSER_DIRECT",
                    "priority" to "IMPORTANT",
                    "targetMode" to "USER",
                    "targetEmail" to ownerEmail,
                    "senderEmail" to actorEmail,
                    "senderName" to "Kazita",
                    "senderUid" to currentFbUser.uid.take(128),
                    "title" to "Tienda habilitada en Kazita",
                    "body" to "Tu tienda ${normalizedStore.name} (${storeCode}) ya fue aprobada.",
                    "actionUrl" to "",
                    "requiredVersionCode" to 0,
                    "read" to false,
                    "createdAtMs" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, batchWritePaths.joinToString(";"))
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    suspend fun rejectHierarchyRequest(requestId: String): Result<Unit> {
        val reqRef = db.collection("hierarchy_requests").document(requestId)
        return try {
            val adminUser = currentFirebaseUser() ?: throw IllegalStateException("Inicia sesión con Google.")
            reqRef.update(
                mapOf(
                    "status" to "REJECTED",
                    "resolvedByEmail" to adminUser.email?.trim()?.lowercase().orEmpty(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, reqRef.path)
            Result.failure(e)
        }
    }

    suspend fun approveStoreTargetedSolicitudAtomic(
        solicitud: AccessSolicitud,
        updatedStore: StoreSummary,
        newMember: StoreMember,
        ownerClaimOp: OwnerClaimOp
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(updatedStore.id)
        val memberRef = storeRef.collection("members").document(newMember.id)
        val solRef = db.collection("solicitudes").document(solicitud.id)
        val cleanEmail = newMember.email.trim().lowercase()
        val claimRef = db.collection("owner_claims").document(emailToClaimDocId(cleanEmail))
        val sellerCode = newMember.effectiveSellerCode().ifBlank { generateRandomCode(7) }

        return try {
            requireUserId()
            if (ownerClaimOp == OwnerClaimOp.CLAIM) {
                val claimSnap = claimRef.get().await()
                if (claimSnap.exists() && claimSnap.getString("storeId") != updatedStore.id) {
                    return Result.failure(
                        IllegalStateException("El correo $cleanEmail ya es dueño de otra tienda.")
                    )
                }
            }
            val batch = db.batch()
            val storeUpdateMap = mutableMapOf<String, Any>(
                "adminEmails" to updatedStore.adminEmails,
                "sellerEmails" to updatedStore.sellerEmails,
                "memberEmails" to updatedStore.memberEmails,
                "currentAdminsCount" to updatedStore.currentAdminsCount,
                "currentSellersCount" to updatedStore.currentSellersCount,
                "updatedAtMs" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (ownerClaimOp != OwnerClaimOp.NONE || newMember.role == StoreMemberRole.OWNER) {
                storeUpdateMap["ownerEmails"] = updatedStore.ownerEmails
                storeUpdateMap["currentOwnersCount"] = updatedStore.currentOwnersCount
            }
            batch.update(storeRef, storeUpdateMap)
            batch.set(
                memberRef,
                mapOf(
                    "storeId" to updatedStore.id,
                    "uid" to newMember.uid.take(128),
                    "name" to newMember.name.trim().take(60),
                    "email" to cleanEmail.take(120),
                    "roleRaw" to newMember.role.name,
                    "whatsappPhone" to newMember.whatsappPhone.trim().take(30),
                    "sellerCode" to sellerCode.take(16),
                    "catalogCode" to newMember.catalogCode.ifBlank { sellerCode }.trim().take(30),
                    "active" to newMember.active,
                    "enabled" to newMember.enabled,
                    "todaySalesTotal" to 0.0,
                    "todayFixedProfitTotal" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (ownerClaimOp == OwnerClaimOp.CLAIM) {
                batch.set(
                    claimRef,
                    mapOf(
                        "email" to cleanEmail,
                        "storeId" to updatedStore.id,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                solRef,
                mapOf(
                    "estado" to "aprobada",
                    "assignedStoreId" to updatedStore.id,
                    "motivoRechazo" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, solRef.path)
            Result.failure(e)
        }
    }

    // ==================== COMO-ON MODE IN KAZITA: hierarchy_requests + team_notifications ====================

    fun observeAllHierarchyRequests(): Flow<List<KazitaHierarchyRequest>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("hierarchy_requests")
                .snapshots()
                .map { snap -> snap.toObjects(KazitaHierarchyRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).sortedByDescending { it.createdAtMs } }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, "hierarchy_requests", uid)
                    throw error
                }
        )
    }

    fun observeMyHierarchyRequests(managerEmailRaw: String): Flow<List<KazitaHierarchyRequest>> = flow {
        val uid = requireUserId()
        val managerEmail = managerEmailRaw.trim().lowercase()
        emitAll(
            db.collection("hierarchy_requests")
                .whereEqualTo("requestedByEmail", managerEmail)
                .snapshots()
                .map { snap -> snap.toObjects(KazitaHierarchyRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).sortedByDescending { it.createdAtMs } }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, "hierarchy_requests", uid)
                    throw error
                }
        )
    }

    suspend fun submitHierarchyRequest(
        requestType: String,
        parentEmailRaw: String,
        parentName: String,
        targetEmailRaw: String,
        targetUsername: String,
        suggestedDays: Int,
        maxDevices: Int,
        notes: String,
        targetStoreId: String = ""
    ): Result<KazitaHierarchyRequest> {
        val currentUser = currentFirebaseUser() ?: return Result.failure(IllegalStateException("Inicia sesión con Google primero."))
        val requesterEmail = currentUser.email?.trim()?.lowercase().orEmpty()
        val requestedParentEmail = parentEmailRaw.trim().lowercase().ifBlank { requesterEmail }
        val cleanTargetEmail = targetEmailRaw.trim().lowercase()
        if (requesterEmail.isBlank()) return Result.failure(IllegalStateException("Tu cuenta Google no devolvió correo."))
        if (!cleanTargetEmail.contains("@") || cleanTargetEmail.length < 5) return Result.failure(IllegalArgumentException("Ingresa un correo de Google válido."))
        if (cleanTargetEmail == requestedParentEmail) return Result.failure(IllegalArgumentException("Un usuario no puede asignarse debajo de sí mismo."))
        val safeType = if (requestType == "LINK_EXISTING_USER") "LINK_EXISTING_USER" else "NEW_SUB_USER"
        val reqId = "req_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val nowMs = System.currentTimeMillis()
        val docRef = db.collection("hierarchy_requests").document(reqId)
        val payload = mapOf(
            "id" to reqId,
            "requestType" to safeType,
            "requestedParentEmail" to requestedParentEmail.take(120),
            "requestedParentName" to parentName.trim().take(80),
            "targetEmail" to cleanTargetEmail.take(120),
            "targetUsername" to targetUsername.trim().ifBlank { cleanTargetEmail.substringBefore("@") }.take(80),
            "suggestedDays" to suggestedDays.coerceIn(1, 3650),
            "maxDevices" to maxDevices.coerceIn(1, 5),
            "notes" to notes.trim().take(300),
            "requestedByUid" to currentUser.uid.take(128),
            "requestedByEmail" to requesterEmail.take(120),
            "targetStoreId" to targetStoreId.trim().take(100),
            "status" to "PENDING",
            "resolvedByEmail" to "",
            "approvedBy" to "",
            "approvedAtMs" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            requireUserId()
            docRef.set(payload).await()
            Result.success(
                KazitaHierarchyRequest(
                    id = reqId,
                    requestType = safeType,
                    requestedParentEmail = requestedParentEmail.take(120),
                    requestedParentName = parentName.trim().take(80),
                    targetEmail = cleanTargetEmail.take(120),
                    targetUsername = targetUsername.trim().ifBlank { cleanTargetEmail.substringBefore("@") }.take(80),
                    suggestedDays = suggestedDays.coerceIn(1, 3650),
                    maxDevices = maxDevices.coerceIn(1, 5),
                    notes = notes.trim().take(300),
                    requestedByUid = currentUser.uid.take(128),
                    requestedByEmail = requesterEmail.take(120),
                    targetStoreId = targetStoreId.trim().take(100),
                    status = "PENDING",
                    resolvedByEmail = "",
                    createdAtMs = nowMs,
                    updatedAtMs = nowMs
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun approveHierarchyRequestAndEnable(
        requestId: String,
        storeId: String = "",
        roleRaw: String = StoreMemberRole.SELLER.name,
        memberName: String = "",
        whatsappPhone: String = ""
    ): Result<StoreMember> {
        val reqRef = db.collection("hierarchy_requests").document(requestId)
        return try {
            val actorUser = currentFirebaseUser() ?: throw IllegalStateException("Inicia sesión con Google primero.")
            val actorEmail = actorUser.email?.trim()?.lowercase().orEmpty()
            val reqSnap = reqRef.get().await()
            if (!reqSnap.exists()) {
                return Result.failure(IllegalStateException("Solicitud no encontrada ($requestId)."))
            }
            val currentStatus = reqSnap.getString("status").orEmpty()
            if (currentStatus != "PENDING") {
                return Result.failure(IllegalStateException("La solicitud no está en estado PENDING (estado actual: $currentStatus)."))
            }

            val resolvedRole = StoreMemberRole.fromRaw(roleRaw)
            val resolvedStoreId = storeId.trim().ifBlank { reqSnap.getString("targetStoreId").orEmpty().trim() }
            if (resolvedStoreId.isBlank()) {
                return Result.failure(IllegalStateException("La solicitud no tiene tienda destino asignada."))
            }
            val targetEmail = reqSnap.getString("targetEmail").orEmpty().trim().lowercase()
            val resolvedName = memberName.trim()
                .ifBlank { reqSnap.getString("targetUsername").orEmpty().trim() }
                .ifBlank { targetEmail.substringBefore("@") }
                .take(60)
            val storeRef = db.collection("stores").document(resolvedStoreId)
            val storeSnap = storeRef.get().await()
            if (!storeSnap.exists()) {
                return Result.failure(IllegalStateException("La tienda destino $resolvedStoreId no existe."))
            }

            @Suppress("UNCHECKED_CAST")
            val ownerEmails = ((storeSnap.get("ownerEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }.toMutableList()
            @Suppress("UNCHECKED_CAST")
            val adminEmails = ((storeSnap.get("adminEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }.toMutableList()
            @Suppress("UNCHECKED_CAST")
            val sellerEmails = ((storeSnap.get("sellerEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }.toMutableList()
            @Suppress("UNCHECKED_CAST")
            val memberEmails = ((storeSnap.get("memberEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }.toMutableList()

            val currentOwners = (storeSnap.getLong("currentOwnersCount") ?: ownerEmails.size.toLong()).toInt()
            val currentAdmins = (storeSnap.getLong("currentAdminsCount") ?: adminEmails.size.toLong()).toInt()
            val currentSellers = (storeSnap.getLong("currentSellersCount") ?: sellerEmails.size.toLong()).toInt()
            val maxOwners = (storeSnap.getLong("maxOwners") ?: 2L).toInt()
            val maxAdmins = (storeSnap.getLong("maxAdmins") ?: 2L).toInt()
            val maxSellers = (storeSnap.getLong("maxSellers") ?: 5L).toInt()

            var nextOwners = currentOwners
            var nextAdmins = currentAdmins
            var nextSellers = currentSellers
            when (resolvedRole) {
                StoreMemberRole.OWNER -> {
                    if (targetEmail !in ownerEmails) {
                        if (currentOwners >= maxOwners) {
                            return Result.failure(IllegalStateException("Cupo de Dueños lleno ($currentOwners de $maxOwners)."))
                        }
                        ownerEmails.add(targetEmail)
                        nextOwners = currentOwners + 1
                    }
                }
                StoreMemberRole.ADMIN -> {
                    if (targetEmail !in adminEmails) {
                        if (currentAdmins >= maxAdmins) {
                            return Result.failure(IllegalStateException("Cupo de Administradores lleno ($currentAdmins de $maxAdmins)."))
                        }
                        adminEmails.add(targetEmail)
                        nextAdmins = currentAdmins + 1
                    }
                }
                StoreMemberRole.SELLER -> {
                    if (targetEmail !in sellerEmails) {
                        if (currentSellers >= maxSellers) {
                            return Result.failure(IllegalStateException("Cupo de Vendedores lleno ($currentSellers de $maxSellers)."))
                        }
                        sellerEmails.add(targetEmail)
                        nextSellers = currentSellers + 1
                    }
                }
            }
            if (targetEmail.isNotBlank() && targetEmail !in memberEmails) {
                memberEmails.add(targetEmail)
            }

            val cleanReqSuffix = requestId.replace(Regex("[^a-zA-Z0-9_-]"), "").takeLast(24).ifBlank { UUID.randomUUID().toString().take(8) }
            val memberId = "mem_hr_$cleanReqSuffix"
            val memberRef = storeRef.collection("members").document(memberId)
            val sellerCode = generateRandomCode(7)
            val notifId = "ntf_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val notifRef = db.collection("team_notifications").document(notifId)
            val nowMs = System.currentTimeMillis()

            val createdMember = StoreMember(
                id = memberId,
                storeId = resolvedStoreId,
                uid = "",
                name = resolvedName,
                email = targetEmail,
                roleRaw = resolvedRole.name,
                whatsappPhone = whatsappPhone.trim().take(30),
                sellerCode = sellerCode,
                catalogCode = sellerCode,
                active = true,
                enabled = true
            )

            val batch = db.batch()
            // (a) Marcar solicitud como APPROVED
            batch.update(
                reqRef,
                mapOf(
                    "status" to "APPROVED",
                    "resolvedByEmail" to actorEmail,
                    "approvedBy" to actorUser.uid.take(128),
                    "approvedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            // (b) Crear member con su rol en MAYÚSCULAS y enabled=true (+ actualizar contadores de tienda)
            val storeUpdates = mutableMapOf<String, Any>(
                "memberEmails" to memberEmails,
                "updatedAtMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            when (resolvedRole) {
                StoreMemberRole.OWNER -> {
                    storeUpdates["ownerEmails"] = ownerEmails
                    storeUpdates["currentOwnersCount"] = nextOwners
                }
                StoreMemberRole.ADMIN -> {
                    storeUpdates["adminEmails"] = adminEmails
                    storeUpdates["currentAdminsCount"] = nextAdmins
                }
                StoreMemberRole.SELLER -> {
                    storeUpdates["sellerEmails"] = sellerEmails
                    storeUpdates["currentSellersCount"] = nextSellers
                }
            }
            batch.update(storeRef, storeUpdates)
            batch.set(
                memberRef,
                mapOf(
                    "storeId" to resolvedStoreId,
                    "uid" to "",
                    "name" to createdMember.name,
                    "email" to createdMember.email,
                    "roleRaw" to resolvedRole.name,
                    "whatsappPhone" to createdMember.whatsappPhone,
                    "sellerCode" to sellerCode,
                    "catalogCode" to sellerCode,
                    "active" to true,
                    "enabled" to true,
                    "todaySalesTotal" to 0.0,
                    "todayFixedProfitTotal" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            // (c) Crear documento en team_notifications
            batch.set(
                notifRef,
                mapOf(
                    "id" to notifId,
                    "type" to "SUPERUSER_DIRECT",
                    "priority" to "IMPORTANT",
                    "targetMode" to "USER",
                    "targetEmail" to targetEmail,
                    "senderEmail" to actorEmail,
                    "senderName" to "Kazita",
                    "senderUid" to actorUser.uid.take(128),
                    "title" to "Solicitud aprobada",
                    "body" to "Tu acceso como ${resolvedRole.label} fue habilitado en Kazita.",
                    "actionUrl" to "",
                    "requiredVersionCode" to 0,
                    "read" to false,
                    "createdAtMs" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(createdMember)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, reqRef.path)
            Result.failure(e)
        }
    }

    suspend fun publishTeamNotification(
        type: String,
        priority: String,
        targetMode: String,
        targetEmailRaw: String,
        title: String,
        body: String,
        actionUrl: String = "",
        requiredVersionCode: Int = 0,
        senderNameOverride: String = ""
    ): Result<Unit> {
        val currentFbUser = currentFirebaseUser() ?: return Result.failure(IllegalStateException("Inicia sesión con Google antes de enviar avisos."))
        val senderEmail = currentFbUser.email?.trim()?.lowercase().orEmpty()
        val cleanTargetEmail = if (targetMode == "USER") targetEmailRaw.trim().lowercase() else ""
        val notifId = "ntf_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docRef = db.collection("team_notifications").document(notifId)
        val payload = mapOf(
            "id" to notifId,
            "type" to type,
            "priority" to priority,
            "targetMode" to targetMode,
            "targetEmail" to cleanTargetEmail,
            "senderEmail" to senderEmail,
            "senderName" to senderNameOverride.trim().ifBlank { currentFbUser.displayName?.trim().orEmpty() }.ifBlank { senderEmail.substringBefore("@") }.take(80),
            "senderUid" to currentFbUser.uid.take(128),
            "title" to title.trim().take(120),
            "body" to body.trim().take(1000),
            "actionUrl" to actionUrl.trim().take(500),
            "requiredVersionCode" to requiredVersionCode.coerceIn(0, 100000),
            "read" to false,
            "createdAtMs" to System.currentTimeMillis(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        return try {
            requireUserId()
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeTeamNotificationsForUser(viewerEmailRaw: String, isSuperuser: Boolean): Flow<List<KazitaTeamNotification>> = flow {
        val uid = requireUserId()
        val cleanEmail = viewerEmailRaw.trim().lowercase()
        emitAll(
            db.collection("team_notifications").snapshots().map { snap ->
                snap.toObjects(KazitaTeamNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { it.targetMode == "ALL" || it.targetEmail == cleanEmail || it.senderEmail == cleanEmail || (isSuperuser && it.senderEmail == KazitaSampleData.SUPERUSER_EMAIL) }
                    .sortedByDescending { it.createdAtMs }
            }.catch { error ->
                logFlowError(error, OperationType.LIST, "team_notifications", uid)
                throw error
            }
        )
    }

    suspend fun rejectSolicitud(solicitudId: String, reason: String): Result<Unit> {
        val solRef = db.collection("solicitudes").document(solicitudId)
        return try {
            requireUserId()
            solRef.update(
                mapOf(
                    "estado" to "rechazada",
                    "motivoRechazo" to reason.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, solRef.path)
            Result.failure(e)
        }
    }

    // ==================== STORE LIFECYCLE, QUOTAS & EXPIRY ====================

    private fun buildStorePayload(store: StoreSummary, isNew: Boolean): MutableMap<String, Any> {
        val ownerEmail = store.ownerEmail.trim().lowercase()
        val ownerEmails = (store.ownerEmails + ownerEmail).map { it.trim().lowercase() }.filter { it.isNotBlank() }.distinct()
        val adminEmails = store.adminEmails.map { it.trim().lowercase() }.filter { it.isNotBlank() && it !in ownerEmails }.distinct()
        val sellerEmails = store.sellerEmails.map { it.trim().lowercase() }.filter { it.isNotBlank() && it !in ownerEmails && it !in adminEmails }.distinct()
        val memberEmails = (ownerEmails + adminEmails + sellerEmails).distinct()
        val cleanStoreCode = store.effectiveStoreCode().take(12)

        val payload = mutableMapOf<String, Any>(
            "name" to store.name.trim().take(60),
            "storeCode" to cleanStoreCode,
            "ownerEmail" to ownerEmail,
            "ownerName" to store.ownerName.trim().take(60),
            "ownerUid" to store.ownerUid.ifBlank { if (ownerEmail == requireVerifiedEmail()) requireUserId() else "" },
            "active" to store.active,
            "publicCatalogEnabled" to store.publicCatalogEnabled,
            "maxOwners" to store.maxOwners.coerceIn(1, 20),
            "maxAdmins" to store.maxAdmins.coerceIn(0, 50),
            "maxSellers" to store.maxSellers.coerceIn(0, 150),
            "currentOwnersCount" to ownerEmails.size.coerceIn(1, 20),
            "currentAdminsCount" to adminEmails.size.coerceIn(0, 50),
            "currentSellersCount" to sellerEmails.size.coerceIn(0, 150),
            "ownerEmails" to ownerEmails,
            "adminEmails" to adminEmails,
            "sellerEmails" to sellerEmails,
            "memberEmails" to memberEmails,
            "expiresAtMs" to store.expiresAtMs.coerceAtLeast(0L),
            "expiryNotice5dSentForMs" to store.expiryNotice5dSentForMs.coerceAtLeast(0L),
            "expiryNotice3dSentForMs" to store.expiryNotice3dSentForMs.coerceAtLeast(0L),
            "logoPresetId" to store.logoPresetId,
            "customLogoUri" to store.customLogoUri.take(500),
            "paletteId" to store.paletteId,
            "primaryColorHex" to store.primaryColorHex,
            "accentColorHex" to store.accentColorHex,
            "useLogoColors" to store.useLogoColors,
            "pinCode" to store.pinCode.filter { it.isDigit() }.take(4).padEnd(4, '0'),
            "createdAtMs" to store.createdAtMs.coerceAtLeast(0L),
            "updatedAtMs" to store.updatedAtMs.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isNew) {
            payload["createdAt"] = FieldValue.serverTimestamp()
        }
        return payload
    }

    suspend fun createStore(store: StoreSummary): Result<Unit> {
        val storeRef = db.collection("stores").document(store.id)
        return try {
            requireUserId()
            storeRef.set(buildStorePayload(store, isNew = true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, storeRef.path)
            Result.failure(e)
        }
    }

    suspend fun createStoreWithClaim(store: StoreSummary): Result<Unit> {
        val storeRef = db.collection("stores").document(store.id)
        val ownerEmail = store.ownerEmail.trim().lowercase()
        val claimRef = db.collection("owner_claims").document(emailToClaimDocId(ownerEmail))
        val storeCode = store.effectiveStoreCode()
        val codeRef = db.collection("store_codes").document(storeCode)
        val batchWritePaths = listOf(storeRef.path, codeRef.path, claimRef.path)
        return try {
            requireUserId()
            if (claimRef.get().await().exists()) {
                return Result.failure(IllegalStateException("El correo $ownerEmail ya pertenece a otra tienda como dueño. Colección=owner_claims documento=${claimRef.path}."))
            }
            val normalizedStore = store.copy(storeCode = storeCode)
            val batch = db.batch()
            // En un batch, las reglas Firestore NO ven escrituras del mismo batch con get(); usar getAfter donde haga falta.
            // Aquí las reglas de stores/store_codes/owner_claims no dependen de leer documentos creados en este batch.
            // No se escribe stores/{id}/members, stores/{id}/audit_logs ni users/{uid} del dueño desde sesión de superusuario.
            batch.set(storeRef, buildStorePayload(normalizedStore, isNew = true))
            batch.set(
                codeRef,
                mapOf(
                    "storeCode" to storeCode,
                    "storeId" to normalizedStore.id,
                    "storeName" to normalizedStore.name.trim().take(60),
                    "ownerEmails" to normalizedStore.resolvedOwnerEmails(),
                    "active" to normalizedStore.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                claimRef,
                mapOf(
                    "email" to ownerEmail,
                    "storeId" to normalizedStore.id,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.CREATE, batchWritePaths.joinToString(";"))
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    suspend fun updateStorePlanAndQuotas(
        storeId: String,
        active: Boolean,
        maxOwners: Int,
        maxAdmins: Int,
        maxSellers: Int,
        expiresAtMs: Long,
        resetExpiryNotices: Boolean = false
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "active" to active,
                "maxOwners" to maxOwners.coerceIn(1, 20),
                "maxAdmins" to maxAdmins.coerceIn(0, 50),
                "maxSellers" to maxSellers.coerceIn(0, 150),
                "expiresAtMs" to expiresAtMs.coerceAtLeast(0L),
                "updatedAtMs" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (resetExpiryNotices) {
                payload["expiryNotice5dSentForMs"] = 0L
                payload["expiryNotice3dSentForMs"] = 0L
            }
            db.document(docPath).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStorePublicCatalogEnabled(storeId: String, enabled: Boolean): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "publicCatalogEnabled" to enabled,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStoreBrandSettings(
        storeId: String,
        name: String,
        logoPresetId: String,
        customLogoUri: String,
        paletteId: String,
        primaryColorHex: Long,
        accentColorHex: Long,
        useLogoColors: Boolean,
        pinCode: String
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "name" to name.trim().take(60),
                    "logoPresetId" to logoPresetId,
                    "customLogoUri" to customLogoUri.take(500),
                    "paletteId" to paletteId,
                    "primaryColorHex" to primaryColorHex,
                    "accentColorHex" to accentColorHex,
                    "useLogoColors" to useLogoColors,
                    "pinCode" to pinCode.filter { it.isDigit() }.take(4).padEnd(4, '0'),
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== ATOMIC TEAM MEMBER + QUOTA + CLAIM LOCK ====================

    suspend fun commitTeamMemberAtomic(
        updatedStore: StoreSummary,
        member: StoreMember,
        isNewMember: Boolean,
        deleteMember: Boolean,
        callerIsOwner: Boolean,
        ownerClaimOp: OwnerClaimOp
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(updatedStore.id)
        val memberRef = storeRef.collection("members").document(member.id)
        val cleanEmail = member.email.trim().lowercase()
        val claimRef = db.collection("owner_claims").document(emailToClaimDocId(cleanEmail))
        val effectiveSellerCode = member.effectiveSellerCode().ifBlank { generateRandomCode(7) }.take(16)

        return try {
            requireUserId()
            if (ownerClaimOp == OwnerClaimOp.CLAIM) {
                val claimSnap = claimRef.get().await()
                if (claimSnap.exists()) {
                    val existingStoreId = claimSnap.getString("storeId").orEmpty()
                    if (existingStoreId != updatedStore.id) {
                        return Result.failure(
                            IllegalStateException("El correo $cleanEmail ya es dueño de otra tienda. Un dueño solo pertenece a una tienda.")
                        )
                    }
                }
            }

            val batch = db.batch()
            val storeUpdatePayload: Map<String, Any> = if (callerIsOwner) {
                val base = mutableMapOf<String, Any>(
                    "adminEmails" to updatedStore.adminEmails,
                    "sellerEmails" to updatedStore.sellerEmails,
                    "memberEmails" to updatedStore.memberEmails,
                    "currentAdminsCount" to updatedStore.currentAdminsCount,
                    "currentSellersCount" to updatedStore.currentSellersCount,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (ownerClaimOp != OwnerClaimOp.NONE || member.role == StoreMemberRole.OWNER) {
                    base["ownerEmails"] = updatedStore.ownerEmails
                    base["currentOwnersCount"] = updatedStore.currentOwnersCount
                }
                base
            } else {
                mapOf(
                    "sellerEmails" to updatedStore.sellerEmails,
                    "memberEmails" to updatedStore.memberEmails,
                    "currentSellersCount" to updatedStore.currentSellersCount,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            batch.update(storeRef, storeUpdatePayload)

            when {
                deleteMember -> batch.delete(memberRef)
                isNewMember -> batch.set(
                    memberRef,
                    mapOf(
                        "storeId" to updatedStore.id,
                        "uid" to member.uid.take(128),
                        "name" to member.name.trim().take(60),
                        "email" to cleanEmail.take(120),
                        "roleRaw" to member.role.name,
                        "whatsappPhone" to member.whatsappPhone.trim().take(30),
                        "sellerCode" to effectiveSellerCode,
                        "catalogCode" to member.catalogCode.ifBlank { effectiveSellerCode }.trim().take(30),
                        "active" to member.active,
                        "enabled" to member.enabled,
                        "todaySalesTotal" to member.todaySalesTotal,
                        "todayFixedProfitTotal" to member.todayFixedProfitTotal,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                else -> batch.update(
                    memberRef,
                    mapOf(
                        "uid" to member.uid.take(128),
                        "name" to member.name.trim().take(60),
                        "roleRaw" to member.role.name,
                        "whatsappPhone" to member.whatsappPhone.trim().take(30),
                        "sellerCode" to effectiveSellerCode,
                        "catalogCode" to member.catalogCode.ifBlank { effectiveSellerCode }.trim().take(30),
                        "active" to member.active,
                        "enabled" to member.enabled,
                        "todaySalesTotal" to member.todaySalesTotal,
                        "todayFixedProfitTotal" to member.todayFixedProfitTotal,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (ownerClaimOp == OwnerClaimOp.CLAIM) {
                batch.set(
                    claimRef,
                    mapOf(
                        "email" to cleanEmail,
                        "storeId" to updatedStore.id,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else if (ownerClaimOp == OwnerClaimOp.RELEASE) {
                val claimSnap = claimRef.get().await()
                if (claimSnap.exists() && claimSnap.getString("storeId") == updatedStore.id) {
                    batch.delete(claimRef)
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, memberRef.path)
            Result.failure(e)
        }
    }

    suspend fun addAdminWithQuota(storeId: String, member: StoreMember): Result<StoreMember> =
        addMemberWithQuotaTransaction(storeId = storeId, member = member, expectedRole = StoreMemberRole.ADMIN)

    suspend fun addSellerWithQuota(storeId: String, member: StoreMember): Result<StoreMember> =
        addMemberWithQuotaTransaction(storeId = storeId, member = member, expectedRole = StoreMemberRole.SELLER)

    suspend fun removeAdminWithQuota(storeId: String, memberId: String): Result<Unit> =
        removeMemberWithQuotaTransaction(storeId = storeId, memberId = memberId, expectedRole = StoreMemberRole.ADMIN)

    suspend fun removeSellerWithQuota(storeId: String, memberId: String): Result<Unit> =
        removeMemberWithQuotaTransaction(storeId = storeId, memberId = memberId, expectedRole = StoreMemberRole.SELLER)

    private suspend fun addMemberWithQuotaTransaction(
        storeId: String,
        member: StoreMember,
        expectedRole: StoreMemberRole
    ): Result<StoreMember> {
        val storeRef = db.collection("stores").document(storeId)
        val cleanEmail = member.email.trim().lowercase()
        val effectiveSellerCode = member.effectiveSellerCode().ifBlank { generateRandomCode(7) }.take(16)
        val memberId = member.id.ifBlank { "mem_${UUID.randomUUID().toString().take(8)}" }
        val memberRef = storeRef.collection("members").document(memberId)

        return try {
            requireUserId()
            val savedMember = db.runTransaction { tx ->
                val storeSnap = tx.get(storeRef)
                if (!storeSnap.exists()) {
                    throw IllegalStateException("La tienda $storeId no existe.")
                }

                val countField = if (expectedRole == StoreMemberRole.ADMIN) "currentAdminsCount" else "currentSellersCount"
                val maxField = if (expectedRole == StoreMemberRole.ADMIN) "maxAdmins" else "maxSellers"
                val listField = if (expectedRole == StoreMemberRole.ADMIN) "adminEmails" else "sellerEmails"

                val currentCount = (storeSnap.getLong(countField) ?: 0L).toInt()
                val maxQuota = (storeSnap.getLong(maxField) ?: 0L).toInt()
                if (currentCount >= maxQuota) {
                    throw IllegalStateException("Cupo de ${expectedRole.label} lleno ($currentCount de $maxQuota).")
                }

                @Suppress("UNCHECKED_CAST")
                val ownerEmails = ((storeSnap.get("ownerEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }
                @Suppress("UNCHECKED_CAST")
                val adminEmails = ((storeSnap.get("adminEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }
                @Suppress("UNCHECKED_CAST")
                val sellerEmails = ((storeSnap.get("sellerEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }

                val currentRoleEmails = if (expectedRole == StoreMemberRole.ADMIN) adminEmails else sellerEmails
                if (cleanEmail in ownerEmails || cleanEmail in adminEmails || cleanEmail in sellerEmails) {
                    throw IllegalStateException("El correo $cleanEmail ya forma parte del equipo de la tienda.")
                }

                val nextRoleEmails = currentRoleEmails + cleanEmail
                val nextOwners = ownerEmails
                val nextAdmins = if (expectedRole == StoreMemberRole.ADMIN) nextRoleEmails else adminEmails
                val nextSellers = if (expectedRole == StoreMemberRole.SELLER) nextRoleEmails else sellerEmails
                val nextMembers = (nextOwners + nextAdmins + nextSellers).distinct()
                val nowMs = System.currentTimeMillis()

                val normalizedMember = member.copy(
                    id = memberId,
                    storeId = storeId,
                    email = cleanEmail.take(120),
                    name = member.name.trim().take(60),
                    roleRaw = expectedRole.name,
                    whatsappPhone = member.whatsappPhone.trim().take(30),
                    sellerCode = effectiveSellerCode,
                    catalogCode = member.catalogCode.ifBlank { effectiveSellerCode }.trim().take(30),
                    active = true,
                    enabled = true
                )

                tx.set(
                    memberRef,
                    mapOf(
                        "storeId" to storeId,
                        "uid" to normalizedMember.uid.take(128),
                        "name" to normalizedMember.name,
                        "email" to normalizedMember.email,
                        "roleRaw" to expectedRole.name,
                        "whatsappPhone" to normalizedMember.whatsappPhone,
                        "sellerCode" to effectiveSellerCode,
                        "catalogCode" to normalizedMember.catalogCode,
                        "active" to true,
                        "enabled" to true,
                        "todaySalesTotal" to normalizedMember.todaySalesTotal,
                        "todayFixedProfitTotal" to normalizedMember.todayFixedProfitTotal,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    storeRef,
                    mapOf(
                        countField to (currentCount + 1),
                        listField to nextRoleEmails,
                        "memberEmails" to nextMembers,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                normalizedMember
            }.await()
            Result.success(savedMember)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, memberRef.path)
            Result.failure(e)
        }
    }

    private suspend fun removeMemberWithQuotaTransaction(
        storeId: String,
        memberId: String,
        expectedRole: StoreMemberRole
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val memberRef = storeRef.collection("members").document(memberId)

        return try {
            requireUserId()
            db.runTransaction { tx ->
                val storeSnap = tx.get(storeRef)
                val memberSnap = tx.get(memberRef)
                if (!storeSnap.exists()) {
                    throw IllegalStateException("La tienda $storeId no existe.")
                }
                if (!memberSnap.exists()) {
                    throw IllegalStateException("Integrante no encontrado ($memberId).")
                }
                val actualRoleRaw = memberSnap.getString("roleRaw").orEmpty()
                if (actualRoleRaw != expectedRole.name) {
                    throw IllegalStateException("El rol del integrante ($actualRoleRaw) no coincide con ${expectedRole.name}.")
                }

                val countField = if (expectedRole == StoreMemberRole.ADMIN) "currentAdminsCount" else "currentSellersCount"
                val listField = if (expectedRole == StoreMemberRole.ADMIN) "adminEmails" else "sellerEmails"

                val currentCount = (storeSnap.getLong(countField) ?: 0L).toInt()
                val isActive = memberSnap.getBoolean("active") ?: true
                val cleanEmail = memberSnap.getString("email")?.trim()?.lowercase().orEmpty()

                @Suppress("UNCHECKED_CAST")
                val ownerEmails = ((storeSnap.get("ownerEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }
                @Suppress("UNCHECKED_CAST")
                val adminEmails = ((storeSnap.get("adminEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }
                @Suppress("UNCHECKED_CAST")
                val sellerEmails = ((storeSnap.get("sellerEmails") as? List<*>) ?: emptyList<Any>()).mapNotNull { it?.toString()?.trim()?.lowercase() }

                val currentRoleEmails = if (expectedRole == StoreMemberRole.ADMIN) adminEmails else sellerEmails
                val wasInList = cleanEmail in currentRoleEmails
                val nextRoleEmails = currentRoleEmails.filterNot { it == cleanEmail }
                val nextCount = if (isActive || wasInList) (currentCount - 1).coerceAtLeast(0) else currentCount

                val nextOwners = ownerEmails
                val nextAdmins = if (expectedRole == StoreMemberRole.ADMIN) nextRoleEmails else adminEmails
                val nextSellers = if (expectedRole == StoreMemberRole.SELLER) nextRoleEmails else sellerEmails
                val nextMembers = (nextOwners + nextAdmins + nextSellers).distinct()
                val nowMs = System.currentTimeMillis()

                tx.delete(memberRef)
                tx.update(
                    storeRef,
                    mapOf(
                        countField to nextCount,
                        listField to nextRoleEmails,
                        "memberEmails" to nextMembers,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, memberRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveMember(storeId: String, member: StoreMember, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(member.id)
        val docPath = docRef.path
        val effectiveSellerCode = member.effectiveSellerCode().ifBlank { generateRandomCode(7) }.take(16)
        return try {
            requireUserId()
            if (isNew) {
                docRef.set(
                    mapOf(
                        "storeId" to storeId,
                        "uid" to member.uid.take(128),
                        "name" to member.name.trim().take(60),
                        "email" to member.email.trim().lowercase().take(120),
                        "roleRaw" to member.role.name,
                        "whatsappPhone" to member.whatsappPhone.trim().take(30),
                        "sellerCode" to effectiveSellerCode,
                        "catalogCode" to member.catalogCode.ifBlank { effectiveSellerCode }.trim().take(30),
                        "active" to member.active,
                        "enabled" to member.enabled,
                        "todaySalesTotal" to member.todaySalesTotal,
                        "todayFixedProfitTotal" to member.todayFixedProfitTotal,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "uid" to member.uid.take(128),
                        "name" to member.name.trim().take(60),
                        "roleRaw" to member.role.name,
                        "whatsappPhone" to member.whatsappPhone.trim().take(30),
                        "sellerCode" to effectiveSellerCode,
                        "catalogCode" to member.catalogCode.ifBlank { effectiveSellerCode }.trim().take(30),
                        "active" to member.active,
                        "enabled" to member.enabled,
                        "todaySalesTotal" to member.todaySalesTotal,
                        "todayFixedProfitTotal" to member.todayFixedProfitTotal,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOwnMemberWhatsapp(storeId: String, memberId: String, whatsappPhone: String): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(memberId)
        val docPath = docRef.path
        return try {
            val uid = requireUserId()
            docRef.update(
                mapOf(
                    "uid" to uid,
                    "whatsappPhone" to whatsappPhone.trim().take(30),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== PRODUCTS, TRANSACTIONS, SALES, PRE-ORDERS, CLIENTS, AUDIT ====================

    suspend fun saveProduct(storeId: String, product: KazitaProduct, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("products").document(product.id)
        val docPath = docRef.path
        val cleanColors = product.detectedColors.map { it.trim().take(24) }.filter { it.isNotBlank() }.distinct().take(6)
        val cleanLowStockSent = if (product.stock > product.minStock) false else product.lowStockAlertSent
        return try {
            requireUserId()
            if (isNew) {
                val payload = mapOf(
                    "storeId" to storeId,
                    "name" to product.name.trim().take(80),
                    "category" to product.category.trim().take(40),
                    "photoUrl" to product.photoUrl.trim().take(600),
                    "detectedColors" to cleanColors,
                    "stock" to product.stock.coerceAtLeast(0),
                    "minStock" to product.minStock.coerceAtLeast(0),
                    "salePrice" to product.salePrice.coerceAtLeast(0.0),
                    "unitCost" to product.unitCost.coerceAtLeast(0.0),
                    "fixedSellerProfit" to product.fixedSellerProfit.coerceAtLeast(0.0),
                    "visible" to product.visible,
                    "allowPreOrderWithoutStock" to product.allowPreOrderWithoutStock,
                    "preOrderDepositAmount" to product.preOrderDepositAmount.coerceAtLeast(0.0),
                    "lowStockAlertSent" to cleanLowStockSent,
                    "active" to product.active,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to product.name.trim().take(80),
                        "category" to product.category.trim().take(40),
                        "photoUrl" to product.photoUrl.trim().take(600),
                        "detectedColors" to cleanColors,
                        "stock" to product.stock.coerceAtLeast(0),
                        "minStock" to product.minStock.coerceAtLeast(0),
                        "salePrice" to product.salePrice.coerceAtLeast(0.0),
                        "unitCost" to product.unitCost.coerceAtLeast(0.0),
                        "fixedSellerProfit" to product.fixedSellerProfit.coerceAtLeast(0.0),
                        "visible" to product.visible,
                        "allowPreOrderWithoutStock" to product.allowPreOrderWithoutStock,
                        "preOrderDepositAmount" to product.preOrderDepositAmount.coerceAtLeast(0.0),
                        "lowStockAlertSent" to cleanLowStockSent,
                        "active" to product.active,
                        "updatedAtMs" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adjustProductStockTransaction(storeId: String, productId: String, deltaUnits: Int): Result<Int> {
        val docRef = db.collection("stores").document(storeId).collection("products").document(productId)
        return try {
            requireUserId()
            val finalStock = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) {
                    throw IllegalStateException("El producto ya no existe en la tienda.")
                }
                val currentStock = (snap.getLong("stock") ?: 0L).toInt()
                val minStock = (snap.getLong("minStock") ?: 0L).toInt()
                val currentLowSent = snap.getBoolean("lowStockAlertSent") ?: false
                val nextStock = currentStock + deltaUnits
                if (nextStock < 0) {
                    throw IllegalStateException("Stock insuficiente (disponible: $currentStock).")
                }
                val nextLowSent = if (nextStock > minStock) false else currentLowSent
                tx.update(
                    docRef,
                    mapOf(
                        "stock" to nextStock,
                        "lowStockAlertSent" to nextLowSent,
                        "updatedAtMs" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                nextStock
            }.await()
            Result.success(finalStock)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun completeSaleTransaction(
        storeId: String,
        cartLines: List<CartLineItem>,
        sellerMember: StoreMember?,
        sale: KazitaSale
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val saleRef = storeRef.collection("sales").document(sale.id)
        return try {
            requireUserId()
            val cleanSellerEmail = sale.sellerEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            db.runTransaction { tx ->
                val productSnaps = cartLines.map { line ->
                    val ref = storeRef.collection("products").document(line.product.id)
                    line to Pair(ref, tx.get(ref))
                }
                val sellerRef = sellerMember?.let { storeRef.collection("members").document(it.id) }
                val sellerSnap = sellerRef?.let { tx.get(it) }

                val nowMs = System.currentTimeMillis()
                productSnaps.forEach { (line, pair) ->
                    val (ref, snap) = pair
                    if (!snap.exists()) {
                        throw IllegalStateException("Producto no encontrado: ${line.product.name}")
                    }
                    val currentStock = (snap.getLong("stock") ?: 0L).toInt()
                    if (currentStock < line.quantity) {
                        throw IllegalStateException("Stock insuficiente para ${line.product.name} (disponible: $currentStock).")
                    }
                    val minStock = (snap.getLong("minStock") ?: 0L).toInt()
                    val currentLowSent = snap.getBoolean("lowStockAlertSent") ?: false
                    val nextStock = currentStock - line.quantity
                    val nextLowSent = if (nextStock > minStock) false else currentLowSent
                    tx.update(
                        ref,
                        mapOf(
                            "stock" to nextStock,
                            "lowStockAlertSent" to nextLowSent,
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (sellerRef != null && sellerSnap != null && sellerSnap.exists()) {
                    val prevSales = sellerSnap.getDouble("todaySalesTotal") ?: 0.0
                    val prevProfit = sellerSnap.getDouble("todayFixedProfitTotal") ?: 0.0
                    tx.update(
                        sellerRef,
                        mapOf(
                            "todaySalesTotal" to (prevSales + sale.totalAmount),
                            "todayFixedProfitTotal" to (prevProfit + sale.sellerProfitEarned),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                tx.set(
                    saleRef,
                    mapOf(
                        "storeId" to storeId,
                        "sellerId" to sale.sellerId,
                        "sellerEmail" to cleanSellerEmail.take(120),
                        "sellerName" to sale.sellerName.trim().take(60),
                        "itemsSummary" to sale.itemsSummary.trim().take(240),
                        "totalAmount" to sale.totalAmount.coerceAtLeast(0.0),
                        "sellerProfitEarned" to sale.sellerProfitEarned.coerceAtLeast(0.0),
                        "createdAtMs" to sale.createdAtMs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, saleRef.path)
            Result.failure(e)
        }
    }

    suspend fun completePreOrderDeliveryTransaction(
        storeId: String,
        preOrder: KazitaPreOrder,
        sellerMember: StoreMember?,
        sale: KazitaSale
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val prodRef = storeRef.collection("products").document(preOrder.productId)
        val poRef = storeRef.collection("pre_orders").document(preOrder.id)
        val saleRef = storeRef.collection("sales").document(sale.id)
        return try {
            requireUserId()
            val cleanSellerEmail = sale.sellerEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            db.runTransaction { tx ->
                val prodSnap = tx.get(prodRef)
                val poSnap = tx.get(poRef)
                val sellerRef = sellerMember?.takeIf { it.id != GENERAL_POOL_SELLER_ID }
                    ?.let { storeRef.collection("members").document(it.id) }
                val sellerSnap = sellerRef?.let { tx.get(it) }

                if (!prodSnap.exists()) {
                    throw IllegalStateException("Producto no encontrado para entregar encargo.")
                }
                if (!poSnap.exists()) {
                    throw IllegalStateException("El encargo ya no existe.")
                }
                val currentStock = (prodSnap.getLong("stock") ?: 0L).toInt()
                if (currentStock < preOrder.quantity) {
                    throw IllegalStateException("Stock insuficiente (${currentStock} u.) para entregar ${preOrder.quantity} u.")
                }
                val minStock = (prodSnap.getLong("minStock") ?: 0L).toInt()
                val currentLowSent = prodSnap.getBoolean("lowStockAlertSent") ?: false
                val nextStock = currentStock - preOrder.quantity
                val nextLowSent = if (nextStock > minStock) false else currentLowSent
                val nowMs = System.currentTimeMillis()

                tx.update(
                    prodRef,
                    mapOf(
                        "stock" to nextStock,
                        "lowStockAlertSent" to nextLowSent,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    poRef,
                    mapOf(
                        "statusRaw" to PreOrderStatus.ENTREGADO.name,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (sellerRef != null && sellerSnap != null && sellerSnap.exists()) {
                    val prevSales = sellerSnap.getDouble("todaySalesTotal") ?: 0.0
                    val prevProfit = sellerSnap.getDouble("todayFixedProfitTotal") ?: 0.0
                    tx.update(
                        sellerRef,
                        mapOf(
                            "todaySalesTotal" to (prevSales + sale.totalAmount),
                            "todayFixedProfitTotal" to (prevProfit + sale.sellerProfitEarned),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    saleRef,
                    mapOf(
                        "storeId" to storeId,
                        "sellerId" to sale.sellerId,
                        "sellerEmail" to cleanSellerEmail.take(120),
                        "sellerName" to sale.sellerName.trim().take(60),
                        "itemsSummary" to sale.itemsSummary.trim().take(240),
                        "totalAmount" to sale.totalAmount.coerceAtLeast(0.0),
                        "sellerProfitEarned" to sale.sellerProfitEarned.coerceAtLeast(0.0),
                        "createdAtMs" to sale.createdAtMs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, poRef.path)
            Result.failure(e)
        }
    }

    suspend fun savePreOrder(storeId: String, preOrder: KazitaPreOrder, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("pre_orders").document(preOrder.id)
        val docPath = docRef.path
        return try {
            requireUserId()
            val cleanSellerEmail = preOrder.sellerEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            if (isNew) {
                docRef.set(
                    mapOf(
                        "storeId" to storeId,
                        "productId" to preOrder.productId,
                        "productName" to preOrder.productName.trim().take(80),
                        "quantity" to preOrder.quantity.coerceAtLeast(1),
                        "unitPrice" to preOrder.unitPrice.coerceAtLeast(0.0),
                        "fixedSellerProfitPerUnit" to preOrder.fixedSellerProfitPerUnit.coerceAtLeast(0.0),
                        "customerName" to preOrder.customerName.trim().take(80),
                        "customerPhone" to preOrder.customerPhone.trim().take(30),
                        "depositAmount" to preOrder.depositAmount.coerceAtLeast(0.0),
                        "totalOrderAmount" to preOrder.totalOrderAmount.coerceAtLeast(0.0),
                        "vendedorId" to preOrder.vendedorId.take(128),
                        "sellerId" to preOrder.sellerId,
                        "sellerCode" to preOrder.sellerCode.take(16),
                        "sellerEmail" to cleanSellerEmail.take(120),
                        "sellerName" to preOrder.sellerName.trim().take(60),
                        "sellerWhatsapp" to preOrder.sellerWhatsapp.trim().take(30),
                        "statusRaw" to preOrder.statusRaw,
                        "sourceRaw" to preOrder.sourceRaw.ifBlank { "APP" },
                        "reassignedBy" to preOrder.reassignedBy.take(120),
                        "reassignedAtMs" to preOrder.reassignedAtMs.coerceAtLeast(0L),
                        "notes" to preOrder.notes.trim().take(300),
                        "createdAtMs" to preOrder.createdAtMs,
                        "updatedAtMs" to preOrder.updatedAtMs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "depositAmount" to preOrder.depositAmount.coerceAtLeast(0.0),
                        "vendedorId" to preOrder.vendedorId.take(128),
                        "sellerId" to preOrder.sellerId,
                        "sellerCode" to preOrder.sellerCode.take(16),
                        "sellerEmail" to cleanSellerEmail.take(120),
                        "sellerName" to preOrder.sellerName.trim().take(60),
                        "sellerWhatsapp" to preOrder.sellerWhatsapp.trim().take(30),
                        "statusRaw" to preOrder.statusRaw,
                        "reassignedBy" to preOrder.reassignedBy.take(120),
                        "reassignedAtMs" to preOrder.reassignedAtMs.coerceAtLeast(0L),
                        "notes" to preOrder.notes.trim().take(300),
                        "updatedAtMs" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveClient(storeId: String, client: StoreClient, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("clients").document(client.id)
        val docPath = docRef.path
        return try {
            requireUserId()
            val cleanSellerEmail = client.sellerEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            if (isNew) {
                docRef.set(
                    mapOf(
                        "storeId" to storeId,
                        "vendedorId" to client.vendedorId.take(128),
                        "sellerId" to client.sellerId.take(80),
                        "sellerEmail" to cleanSellerEmail.take(120),
                        "sellerName" to client.sellerName.trim().take(60),
                        "name" to client.name.trim().take(80),
                        "contact" to client.contact.trim().take(40),
                        "notes" to client.notes.trim().take(300),
                        "preOrderCount" to client.preOrderCount.coerceAtLeast(0),
                        "lastOrderAtMs" to client.lastOrderAtMs.coerceAtLeast(0L),
                        "reassignedBy" to client.reassignedBy.take(120),
                        "reassignedAtMs" to client.reassignedAtMs.coerceAtLeast(0L),
                        "createdAtMs" to client.createdAtMs.coerceAtLeast(0L),
                        "updatedAtMs" to System.currentTimeMillis(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "vendedorId" to client.vendedorId.take(128),
                        "sellerId" to client.sellerId.take(80),
                        "sellerEmail" to cleanSellerEmail.take(120),
                        "sellerName" to client.sellerName.trim().take(60),
                        "name" to client.name.trim().take(80),
                        "contact" to client.contact.trim().take(40),
                        "notes" to client.notes.trim().take(300),
                        "preOrderCount" to client.preOrderCount.coerceAtLeast(0),
                        "lastOrderAtMs" to client.lastOrderAtMs.coerceAtLeast(0L),
                        "reassignedBy" to client.reassignedBy.take(120),
                        "reassignedAtMs" to client.reassignedAtMs.coerceAtLeast(0L),
                        "updatedAtMs" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordStoreAuditLog(storeId: String, entry: AuditLogEntry): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("audit_logs").document(entry.id)
        return try {
            val uid = requireUserId()
            val email = requireVerifiedEmail()
            docRef.set(
                mapOf(
                    "storeId" to storeId,
                    "actorUid" to uid,
                    "actorEmail" to email.take(120),
                    "actorRole" to entry.actorRole.take(30),
                    "actionType" to entry.actionType.take(60),
                    "targetId" to entry.targetId.take(120),
                    "summary" to entry.summary.trim().take(300),
                    "createdAtMs" to entry.createdAtMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordPlatformAuditLog(entry: AuditLogEntry): Result<Unit> {
        val docRef = db.collection("platform_audit_logs").document(entry.id)
        return try {
            val uid = requireUserId()
            val email = requireVerifiedEmail()
            docRef.set(
                mapOf(
                    "storeId" to "PLATFORM",
                    "actorUid" to uid,
                    "actorEmail" to email.take(120),
                    "actorRole" to entry.actorRole.take(30),
                    "actionType" to entry.actionType.take(60),
                    "targetId" to entry.targetId.take(120),
                    "summary" to entry.summary.trim().take(300),
                    "createdAtMs" to entry.createdAtMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    // ==================== FASE 4: AVISOS Y VERSIONES ====================

    /**
     * Enlace público de Kazita desde configuración remota Firestore
     * (`app_config/kazita.publicBaseUrl`). `null` si no existe o falla; el
     * llamante debe usar `KazitaSampleData.HOSTING_BASE_URL` como fallback.
     */
    suspend fun fetchPublicBaseUrl(): String? {
        if (!isFirebaseAvailable()) return null
        return try {
            val snap = db
                .collection(KazitaSampleData.APP_CONFIG_COLLECTION)
                .document(KazitaSampleData.APP_CONFIG_DOC)
                .get()
                .await()
            snap.getString(KazitaSampleData.PUBLIC_BASE_URL_FIELD)
                ?.trim()
                ?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }

    fun observePublicBaseUrl(): Flow<String?> = flow {
        requireUserId()
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION)
            .document(KazitaSampleData.APP_CONFIG_DOC)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    snap.getString(KazitaSampleData.PUBLIC_BASE_URL_FIELD)
                        ?.trim()
                        ?.takeIf { it.isNotBlank() }
                }
                .catch { emit(null) }
        )
    }

    suspend fun savePublicBaseUrl(rawUrl: String): Result<String> {
        val normalized = rawUrl.trim().let {
            if (it.startsWith("https://", ignoreCase = true)) it else "https://${it.removePrefix("http://")}"
        }.let { if (it.endsWith("/")) it else "$it/" }
        if (normalized.length !in 10..500) {
            return Result.failure(IllegalArgumentException("URL pública inválida."))
        }
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION)
            .document(KazitaSampleData.APP_CONFIG_DOC)
        return try {
            requireUserId()
            docRef.set(
                mapOf(
                    KazitaSampleData.PUBLIC_BASE_URL_FIELD to normalized,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(normalized)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    fun observeAnnouncements(): Flow<List<AppAnnouncementConfig>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("app_announcements")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppAnnouncementConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.publishedAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, "app_announcements", uid)
                    throw error
                }
        )
    }

    suspend fun publishAnnouncement(announcement: AppAnnouncementConfig): Result<Unit> {
        val docRef = db.collection("app_announcements").document(announcement.id)
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "active" to announcement.active,
                "levelRaw" to announcement.levelRaw,
                "targetScope" to announcement.targetScope,
                "targetStoreId" to announcement.targetStoreId.trim().take(100),
                "recommendedVersionName" to announcement.recommendedVersionName.trim().take(30),
                "recommendedVersionCode" to announcement.recommendedVersionCode.coerceAtLeast(0),
                "minimumVersionName" to announcement.minimumVersionName.trim().take(30),
                "minimumVersionCode" to announcement.minimumVersionCode.coerceAtLeast(0),
                "title" to announcement.title.trim().take(120),
                "message" to announcement.message.trim().take(600),
                "downloadUrl" to announcement.downloadUrl.trim().take(500),
                "publishedAtMs" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val snap = docRef.get().await()
            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                payload["createdAt"] = snap.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && currentFirebaseUser()?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
