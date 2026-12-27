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
import com.example.data.model.APP_CONFIG_ISSUER_DOC
import com.example.data.model.APP_CONFIG_MESSAGE_TEMPLATES_DOC
import com.example.data.model.APP_CONFIG_PAYMENT_INFO_DOC
import com.example.data.model.APP_CONFIG_PLANS_DOC
import com.example.data.model.AccessSolicitud
import com.example.data.model.AppContactConfig
import com.example.data.model.IssuerConfig
import com.example.data.model.PaymentInfoConfig
import com.example.data.model.buildStorePaymentReceiptNumber
import com.example.data.model.AnnouncementLevel
import com.example.data.model.AnnouncementScope
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AuditLogEntry
import com.example.data.model.BLOCKED_REASON_PAYMENT
import com.example.data.model.BulkStoreActionResultSummary
import com.example.data.model.BulkStoreFailureItem
import com.example.data.model.CartLineItem
import com.example.data.model.CashMovement
import com.example.data.model.CashMovementType
import com.example.data.model.CashSession
import com.example.data.model.CashSessionStatus
import com.example.data.model.CatalogPublishResult
import com.example.data.model.CommissionPayout
import com.example.data.model.DEFAULT_STORE_PLANS
import com.example.data.model.DiscountCode
import com.example.data.model.DiscountCodeType
import com.example.data.model.DiscountScopeType
import com.example.data.model.ExpenseCategory
import com.example.data.model.GENERAL_POOL_SELLER_ID
import com.example.data.model.KazitaExchangeLine
import com.example.data.model.KazitaExpense
import com.example.data.model.KazitaHierarchyRequest
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaPromotion
import com.example.data.model.KazitaReturn
import com.example.data.model.KazitaReturnLine
import com.example.data.model.KazitaReturnStatus
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.KazitaTeamNotification
import com.example.data.model.MAX_BULK_STORE_BATCH_OPS
import com.example.data.model.MAX_DELETE_BATCH_OPS
import com.example.data.model.MAX_PRODUCT_DESCRIPTION_CHARS
import com.example.data.model.MAX_PRODUCT_IMPORT_BATCH_OPS
import com.example.data.model.MAX_PRODUCT_VARIANTS
import com.example.data.model.MAX_VARIANT_ATTRIBUTES
import com.example.data.model.MAX_VARIANT_ATTR_NAME_CHARS
import com.example.data.model.MAX_VARIANT_LABEL_CHARS
import com.example.data.model.MAX_VARIANT_VALUES_PER_ATTR
import com.example.data.model.MAX_VARIANT_VALUE_CHARS
import com.example.data.model.ProductVariant
import com.example.data.model.ProductVariantMath
import com.example.data.model.PublicCatalogVariantItem
import com.example.data.model.VariantAttributeDef
import com.example.data.model.MAX_PREVIOUS_STORE_CODES
import com.example.data.model.MAX_PUBLIC_CATALOG_PROMOTIONS
import com.example.data.model.PLATFORM_STORE_NOTES_COLLECTION
import com.example.data.model.PreOrderDepositDisposition
import com.example.data.model.PreOrderStatus
import com.example.data.model.TRASH_DELETE_BATCH_LIMIT
import com.example.data.model.TrashEffectsReverted
import com.example.data.model.TrashItemType
import com.example.data.model.buildTrashEffectsSummary
import com.example.data.model.ProductImportChunk
import com.example.data.model.ProductOffer
import com.example.data.model.ProductOfferType
import com.example.data.model.ProductPrivateData
import com.example.data.model.PromotionComboItem
import com.example.data.model.PromotionScope
import com.example.data.model.PromotionType
import com.example.data.model.PublicCatalogOrder
import com.example.data.model.PublicCatalogSellerInfo
import com.example.data.model.PublicCatalogSnapshot
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.PublicPhotoRef
import com.example.util.CatalogPhotoPlanner
import com.example.util.CatalogPhotoProcessor
import com.example.util.CatalogPhotoQuotaReport
import com.example.util.EncodedCatalogPhoto
import com.example.util.PublicPhotoPack
import com.example.util.PublicPhotoPackEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.data.model.SALE_PAYMENT_ENTRY_PAYMENT
import com.example.data.model.SALE_PAYMENT_ENTRY_VOID
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentRecord
import com.example.data.model.SalePaymentStatus
import com.example.data.model.SaleReceiptLine
import com.example.data.model.SaleReturnCalculation
import com.example.data.model.SaleReturnOrExchangeCalculation
import com.example.data.model.POSTER_SETTINGS_DOC_ID
import com.example.data.model.SellerCommission
import com.example.data.model.StoreQrPosterSettings
import com.example.data.model.StorePublicProfile
import com.example.data.model.WaitlistEntry
import com.example.data.model.WaitlistStatus
import com.example.data.model.appendPreviousStoreCode
import com.example.data.model.availableComboUnits
import com.example.data.model.comboRegularPrice
import com.example.data.model.SolicitudStatus
import com.example.data.model.SolicitudStepActionResult
import com.example.data.model.StoreClient
import com.example.data.model.StoreCodeLookup
import com.example.data.model.StoreDayStats
import com.example.data.model.StoreDeletionImpact
import com.example.data.model.StoreDeletionRunFailure
import com.example.data.model.StoreDeletionStage
import com.example.data.model.StoreDeletionStageException
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberRole
import com.example.data.model.StoreMemberTelemetry
import com.example.data.model.StorePayment
import com.example.data.model.StorePlanTemplate
import com.example.data.model.StoreStatsSummary
import com.example.data.model.StoreSummary
import com.example.data.model.SuperuserInboxNotice
import com.example.data.model.SuperuserMessageTemplatesConfig
import com.example.data.model.SuperuserStoreNote
import com.example.data.model.calculateRenewalExpiresAtMs
import com.example.data.model.chunkBulkStoreActions
import com.example.data.model.chunkCleanupItemsByOpCost
import com.example.data.model.emailToClaimDocId
import com.example.data.model.executeStagedBatchDeletes
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatDayKey
import com.example.data.model.generateRandomCode
import com.example.data.model.isValidDiscountCodeFormat
import com.example.data.model.isValidGoogleEmail
import com.example.data.model.normalizeDiscountCode
import com.example.data.model.normalizeGoogleEmail
import com.example.data.model.sanitizeMemberDisplayName
import com.example.data.model.sanitizeWhatsappNumber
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
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.WriteBatch
import com.google.firebase.firestore.snapshots
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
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

    fun configuredDatabaseId(): String = appContext.getString(R.string.firestore_database_id)

    private val _pendingSyncSaleIds = MutableStateFlow<Set<String>>(emptySet())
    val pendingSyncSaleIds: StateFlow<Set<String>> = _pendingSyncSaleIds.asStateFlow()

    private val _isFromCacheSnapshot = MutableStateFlow(false)
    val isFromCacheSnapshot: StateFlow<Boolean> = _isFromCacheSnapshot.asStateFlow()

    private val db: FirebaseFirestore by lazy {
        val dbId = configuredDatabaseId()
        val instance = FirebaseFirestore.getInstance(dbId)
        runCatching {
            val cacheSettings = PersistentCacheSettings.newBuilder()
                .setSizeBytes(50L * 1024L * 1024L)
                .build()
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(cacheSettings)
                .build()
            instance.firestoreSettings = settings
        }
        instance
    }

    private val auth: FirebaseAuth by lazy { Firebase.auth }

    fun isFirebaseAvailable(): Boolean {
        return runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
    }

    fun currentFirebaseUser(): FirebaseUser? {
        if (!isFirebaseAvailable()) return null
        return runCatching { auth.currentUser }.getOrNull()
    }

    suspend fun isCurrentUserAuthorizedSuperuser(): Boolean {
        val user = currentFirebaseUser() ?: return false
        val email = normalizeGoogleEmail(user.email.orEmpty())
        val isBootstrap = user.isEmailVerified &&
            email == normalizeGoogleEmail(KazitaSampleData.SUPERUSER_EMAIL)
        return isBootstrap || hasSuperuserDocument(user.uid)
    }

    private fun requireUserId(): String {
        return currentFirebaseUser()?.uid
            ?: throw IllegalStateException("El usuario debe iniciar sesión con Google antes de acceder a Firestore.")
    }

    private fun requireVerifiedEmail(): String {
        return currentFirebaseUser()?.email?.trim()?.lowercase()
            ?: throw IllegalStateException("Correo Google requerido.")
    }

    private fun buildDetailedFirestoreDiagnostic(
        exception: Throwable,
        operationType: OperationType,
        path: String?
    ): String {
        val rootError = generateSequence(exception) { it.cause }
            .firstOrNull { it is FirebaseFirestoreException }
            ?: generateSequence(exception) { it.cause }.firstOrNull { it !is CancellationException }
            ?: exception
        val currentUser = currentFirebaseUser()
        val email = currentUser?.email ?: "<sin correo>"
        val uid = currentUser?.uid ?: "<sin uid>"
        val emailVerified = currentUser?.isEmailVerified ?: false
        val dbId = configuredDatabaseId()
        val codeName = (rootError as? FirebaseFirestoreException)?.code?.name ?: "ERROR"
        val detail = rootError.message ?: exception.message ?: exception.javaClass.simpleName
        return "$codeName en ${operationType.value} (ruta: ${path ?: "<desconocida>"}) | " +
            "correo=$email | uid=$uid | emailVerified=$emailVerified | db=$dbId | detalle=$detail"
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
            put("databaseId", configuredDatabaseId())
            put("tenantId", currentUser?.tenantId)
            put("providerInfo", JSONArray(providerInfoList))
        }

        val errorCodeName = (rootError as? FirebaseFirestoreException)?.code?.name ?: "UNKNOWN"
        val isPermissionDenied =
            (rootError as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED

        val errorInfoJson = JSONObject().apply {
            put("code", errorCodeName)
            put("error", rootError.message ?: rootError.toString())
            put("operationType", operationType.value)
            put("path", path)
            put("collection", path?.substringBefore("/")?.substringBefore(";"))
            put("document", path)
            put("databaseId", configuredDatabaseId())
            put("authInfo", authInfoJson)
        }

        val jsonString = errorInfoJson.toString()
        if (isPermissionDenied) {
            Log.e(
                "KazitaFirestorePermission",
                "PERMISSION_DENIED op=${operationType.value} ruta=${path ?: "<desconocida>"} db=${configuredDatabaseId()} uid=${currentUser?.uid} email=${currentUser?.email} verified=${currentUser?.isEmailVerified}: ${rootError.message}"
            )
        }
        Log.e("FirestoreError", "Firestore Error: $jsonString")
        return jsonString
    }

    private fun wrapFirestoreFailure(
        exception: Throwable,
        operationType: OperationType,
        path: String?
    ): Throwable {
        handleFirestoreError(exception, operationType, path)
        val diag = buildDetailedFirestoreDiagnostic(exception, operationType, path)
        return KazitaFirestoreWriteException(diag, exception)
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
                ),
                SetOptions.merge()
            ).await()
        }.onFailure { err ->
            Log.w("KazitaUserDoc", "No se pudo sincronizar /users/${user.uid}: ${err.message}")
        }
    }

    suspend fun fetchLastReadAnnouncementId(uid: String): String? {
        if (!isFirebaseAvailable() || uid.isBlank() || currentFirebaseUser() == null) return null
        return runCatching {
            db.collection("users").document(uid).get().await()
                .getString("lastReadAnnouncementId")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    suspend fun markAnnouncementReadInUserDoc(dismissKey: String): Result<Unit> {
        if (!isFirebaseAvailable()) return Result.success(Unit)
        val user = currentFirebaseUser() ?: return Result.success(Unit)
        val cleanKey = dismissKey.trim().take(160)
        if (cleanKey.isBlank()) return Result.success(Unit)
        val docRef = db.collection("users").document(user.uid)
        val now = System.currentTimeMillis()
        return try {
            docRef.update(
                mapOf(
                    "lastReadAnnouncementId" to cleanKey,
                    "lastReadAnnouncementAtMs" to now,
                    "updatedAtMs" to now,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("KazitaUserDoc", "No se pudo actualizar campo leído en /users/${user.uid}: ${e.message}")
            Result.failure(e)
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

    suspend fun fetchAuthorizedStoresResult(isSuperuser: Boolean, userEmail: String): Result<List<StoreSummary>> {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null) {
            return Result.success(emptyList())
        }
        val normalizedEmail = normalizeGoogleEmail(userEmail)
        if (!isSuperuser && normalizedEmail.isBlank()) {
            return Result.success(emptyList())
        }
        return try {
            val query = if (isSuperuser) {
                db.collection("stores")
            } else {
                db.collection("stores").whereArrayContains("memberEmails", normalizedEmail)
            }
            val list = query.get().await()
                .toObjects(StoreSummary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { s -> s.copy(ownerName = sanitizeMemberDisplayName(s.ownerName)) }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "stores")
            Result.failure(e)
        }
    }

    suspend fun fetchAuthorizedStoresOnce(isSuperuser: Boolean, userEmail: String): List<StoreSummary> =
        fetchAuthorizedStoresResult(isSuperuser, userEmail).getOrElse { emptyList() }

    fun observeStoresForSession(isSuperuser: Boolean, userEmail: String): Flow<List<StoreSummary>> = flow {
        val uid = requireUserId()
        val normalizedEmail = normalizeGoogleEmail(userEmail)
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
                        .map { s -> s.copy(ownerName = sanitizeMemberDisplayName(s.ownerName)) }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeProducts(storeId: String, isSellerOnly: Boolean = false): Flow<List<KazitaProduct>> = callbackFlow {
        val uid = currentFirebaseUser()?.uid
        if (uid == null) {
            close(IllegalStateException("Debes iniciar sesión con Google para operar en Kazita."))
            return@callbackFlow
        }
        val path = "stores/$storeId/products"
        val col = db.collection("stores").document(storeId).collection("products")
        val query = if (isSellerOnly) col.whereEqualTo("visible", true) else col

        var latestProductDocs: List<DocumentSnapshot> = emptyList()
        val privateDataMap = mutableMapOf<String, ProductPrivateData>()
        val privateFetchedForUpdatedAtMap = mutableMapOf<String, Long>()
        val legacyPrivateStockMap = mutableMapOf<String, Int>()

        fun emitMerged() {
            val merged = latestProductDocs.map { doc ->
                mapProductSnapshot(
                    doc = doc,
                    storeId = storeId,
                    privateData = privateDataMap[doc.id],
                    legacyPrivateStock = legacyPrivateStockMap[doc.id],
                    isSellerOnly = isSellerOnly
                )
            }
            trySend(merged)
        }

        val mainReg = query.addSnapshotListener(MetadataChanges.INCLUDE) { snap, error ->
            if (error != null) {
                logFlowError(error, OperationType.LIST, path, uid)
                close(error)
                return@addSnapshotListener
            }
            if (snap != null) {
                _isFromCacheSnapshot.value = snap.metadata.isFromCache
            }
            latestProductDocs = snap?.documents.orEmpty()
            if (!isSellerOnly) {
                val activeIds = latestProductDocs.map { it.id }.toSet()
                val removedIds = privateFetchedForUpdatedAtMap.keys.filter { it !in activeIds }
                removedIds.forEach { oldId ->
                    privateFetchedForUpdatedAtMap.remove(oldId)
                    privateDataMap.remove(oldId)
                    legacyPrivateStockMap.remove(oldId)
                }
                // Evita N listeners persistentes (Spark): lee private/data bajo demanda solo cuando cambia el producto.
                val docsToFetch = latestProductDocs.filter { doc ->
                    val prodId = doc.id
                    val docUpdatedMs = doc.getLong("updatedAtMs") ?: 0L
                    val lastFetchedMs = privateFetchedForUpdatedAtMap[prodId]
                    lastFetchedMs == null || docUpdatedMs > lastFetchedMs
                }
                if (docsToFetch.isNotEmpty()) {
                    emitMerged()
                    launch {
                        docsToFetch.map { doc ->
                            async {
                                val prodId = doc.id
                                val docUpdatedMs = doc.getLong("updatedAtMs") ?: 0L
                                val privSnap = runCatching {
                                    col.document(prodId).collection("private").document("data").get().await()
                                }.getOrNull()
                                if (privSnap != null) {
                                    privateFetchedForUpdatedAtMap[prodId] = docUpdatedMs
                                    if (privSnap.exists()) {
                                        privateDataMap[prodId] = ProductPrivateData(
                                            id = privSnap.id,
                                            unitCost = privSnap.getDouble("unitCost") ?: 0.0,
                                            updatedAtMs = privSnap.getLong("updatedAtMs") ?: 0L
                                        )
                                        val privStock = privSnap.getLong("stock")?.toInt()
                                        if (privStock != null) {
                                            legacyPrivateStockMap[prodId] = privStock
                                        } else {
                                            legacyPrivateStockMap.remove(prodId)
                                        }
                                    } else {
                                        privateDataMap.remove(prodId)
                                        legacyPrivateStockMap.remove(prodId)
                                    }
                                }
                            }
                        }.awaitAll()
                        emitMerged()
                    }
                    return@addSnapshotListener
                }
            }
            emitMerged()
        }

        awaitClose {
            mainReg.remove()
        }
    }

    private fun mapProductSnapshot(
        doc: DocumentSnapshot,
        storeId: String,
        privateData: ProductPrivateData?,
        legacyPrivateStock: Int? = null,
        isSellerOnly: Boolean = false
    ): KazitaProduct {
        val rawCommission = doc.get("commission") as? Map<*, *>
        val legacyFixedProfit = (doc.getDouble("fixedSellerProfit") ?: 0.0).coerceAtLeast(0.0)
        val commission = if (rawCommission != null) {
            SellerCommission(
                type = rawCommission["type"]?.toString() ?: "FIXED",
                value = (rawCommission["value"] as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0,
                enabled = (rawCommission["enabled"] as? Boolean) ?: false
            )
        } else if (legacyFixedProfit > 0.0) {
            SellerCommission(type = "FIXED", value = legacyFixedProfit, enabled = true)
        } else {
            SellerCommission()
        }

        val resolvedStock = when {
            doc.contains("stock") -> (doc.getLong("stock") ?: 0L).toInt()
            !isSellerOnly && legacyPrivateStock != null -> legacyPrivateStock
            else -> 0
        }.coerceAtLeast(0)
        val resolvedUnitCost = when {
            isSellerOnly -> 0.0
            privateData != null -> privateData.unitCost
            doc.contains("unitCost") -> (doc.getDouble("unitCost") ?: 0.0)
            else -> 0.0
        }.coerceAtLeast(0.0)
        val inStock = if (doc.contains("stock")) resolvedStock > 0 else (doc.getBoolean("inStock") ?: (resolvedStock > 0))
        @Suppress("UNCHECKED_CAST")
        val colors = (doc.get("detectedColors") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty()

        val rawOffer = doc.get("offer") as? Map<*, *>
        val offer = if (rawOffer != null) {
            val offerVal = (rawOffer["value"] as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
            if (offerVal > 0.0) {
                ProductOffer(
                    type = ProductOfferType.fromRaw(rawOffer["type"]?.toString()).name,
                    value = offerVal,
                    endsAtMs = (rawOffer["endsAtMs"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
                    label = rawOffer["label"]?.toString()?.trim()?.take(24).orEmpty()
                )
            } else null
        } else null

        return KazitaProduct(
            id = doc.id,
            storeId = doc.getString("storeId") ?: storeId,
            name = doc.getString("name") ?: "",
            category = doc.getString("category") ?: "General",
            description = doc.getString("description")?.trim()?.take(MAX_PRODUCT_DESCRIPTION_CHARS).orEmpty(),
            photoUrl = doc.getString("photoUrl") ?: "",
            photoVersion = doc.getString("photoVersion")?.trim()?.take(24).orEmpty(),
            galleryPhotos = ((doc.get("galleryPhotos") as? List<*>)
                ?.mapNotNull { it?.toString()?.trim()?.take(600)?.takeIf { s -> s.isNotEmpty() } }
                ?.distinct()
                ?.take(3)
                .orEmpty()),
            detectedColors = colors,
            stock = resolvedStock,
            minStock = (doc.getLong("minStock") ?: 3L).toInt(),
            salePrice = doc.getDouble("salePrice") ?: 0.0,
            unitCost = resolvedUnitCost,
            fixedSellerProfit = legacyFixedProfit,
            visible = doc.getBoolean("visible") ?: true,
            allowPreOrderWithoutStock = doc.getBoolean("allowPreOrderWithoutStock") ?: false,
            preOrderDepositAmount = doc.getDouble("preOrderDepositAmount") ?: 0.0,
            lowStockAlertSent = doc.getBoolean("lowStockAlertSent") ?: false,
            active = doc.getBoolean("active") ?: true,
            updatedAtMs = doc.getLong("updatedAtMs") ?: 0L,
            inStock = inStock,
            commission = commission,
            offer = offer,
            importId = doc.getString("importId") ?: "",
            deleted = doc.getBoolean("deleted") ?: false,
            deletedAtMs = doc.getLong("deletedAtMs") ?: 0L,
            deletedBy = doc.getString("deletedBy").orEmpty(),
            effectsReverted = TrashEffectsReverted.fromFirestoreMap(doc.get("effectsReverted") as? Map<*, *>),
            effectsSummary = doc.getString("effectsSummary").orEmpty(),
            hasVariants = doc.getBoolean("hasVariants") ?: false,
            variantAttributes = ((doc.get("variantAttributes") as? List<*>)?.mapNotNull { entry ->
                val m = entry as? Map<*, *> ?: return@mapNotNull null
                val name = m["name"]?.toString()?.trim()?.take(MAX_VARIANT_ATTR_NAME_CHARS).orEmpty()
                val values = (m["values"] as? List<*>)
                    ?.mapNotNull { it?.toString()?.trim()?.take(MAX_VARIANT_VALUE_CHARS)?.takeIf { s -> s.isNotEmpty() } }
                    ?.take(MAX_VARIANT_VALUES_PER_ATTR)
                    .orEmpty()
                if (name.isNotEmpty() && values.isNotEmpty()) VariantAttributeDef(name, values) else null
            }.orEmpty().take(MAX_VARIANT_ATTRIBUTES)),
            variantCount = (doc.getLong("variantCount") ?: 0L).toInt().coerceAtLeast(0)
        )
    }

    fun observePublicCatalogOrders(storeId: String): Flow<List<PublicCatalogOrder>> = flow {
        val uid = requireUserId()
        val path = "public_catalog/$storeId/orders"
        val col = db.collection("public_catalog").document(storeId).collection("orders")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(PublicCatalogOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMembers(storeId: String, isSellerOnly: Boolean, userEmail: String): Flow<List<StoreMember>> = flow {
        val uid = requireUserId()
        val normalizedEmail = normalizeGoogleEmail(userEmail)
        val col = db.collection("stores").document(storeId).collection("members")
        val query = if (isSellerOnly) col.whereEqualTo("email", normalizedEmail) else col
        val path = "stores/$storeId/members"
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(StoreMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { m ->
                            val clean = sanitizeMemberDisplayName(m.name, fallback = m.email.substringBefore("@"))
                            if (clean == m.name) m else m.copy(name = clean)
                        }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeSales(storeId: String, isSellerOnly: Boolean, userEmail: String): Flow<List<KazitaSale>> = flow {
        val uid = requireUserId()
        val normalizedEmail = normalizeGoogleEmail(userEmail)
        val col = db.collection("stores").document(storeId).collection("sales")
        val query = if (isSellerOnly) col.whereEqualTo("sellerEmail", normalizedEmail) else col
        val path = "stores/$storeId/sales"
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    _isFromCacheSnapshot.value = snap.metadata.isFromCache
                    _pendingSyncSaleIds.value = snap.documents
                        .filter { it.metadata.hasPendingWrites() }
                        .map { it.id }
                        .toSet()
                    snap.toObjects(KazitaSale::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observePreOrders(storeId: String, isSellerOnly: Boolean, userEmail: String): Flow<List<KazitaPreOrder>> = flow {
        val uid = requireUserId()
        val normalizedEmail = normalizeGoogleEmail(userEmail)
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
        val col = db.collection("stores").document(storeId).collection("clients")
        val query = if (isSellerOnly) col.whereEqualTo("createdBy", uid) else col
        val path = "stores/$storeId/clients"
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    _isFromCacheSnapshot.value = snap.metadata.isFromCache
                    snap.toObjects(StoreClient::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.lastOrderAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun fetchSalesInRange(
        storeId: String,
        startMs: Long,
        isSellerOnly: Boolean,
        userEmail: String,
        limitCount: Long = 500L
    ): Result<List<KazitaSale>> {
        val path = "stores/$storeId/sales"
        return try {
            requireUserId()
            val cleanEmail = normalizeGoogleEmail(userEmail)
            val baseCol = db.collection("stores").document(storeId).collection("sales")
            val safeLimit = limitCount.coerceIn(1L, 500L)
            val items = if (isSellerOnly) {
                val snap = baseCol
                    .whereEqualTo("sellerEmail", cleanEmail)
                    .limit(500L)
                    .get()
                    .await()
                snap.toObjects(KazitaSale::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { it.createdAtMs >= startMs }
                    .sortedByDescending { it.createdAtMs }
                    .take(safeLimit.toInt())
            } else {
                val snap = baseCol
                    .whereGreaterThanOrEqualTo("createdAtMs", startMs)
                    .orderBy("createdAtMs", Query.Direction.DESCENDING)
                    .limit(safeLimit)
                    .get()
                    .await()
                snap.toObjects(KazitaSale::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    fun observeSalePayments(
        storeId: String,
        saleId: String,
        isSellerOnly: Boolean,
        userEmail: String
    ): Flow<List<SalePaymentRecord>> = flow {
        val uid = requireUserId()
        val cleanEmail = normalizeGoogleEmail(userEmail)
        val col = db.collection("stores").document(storeId)
            .collection("sales").document(saleId)
            .collection("payments")
        val query = if (isSellerOnly) {
            col.whereEqualTo("saleSellerEmail", cleanEmail).limit(100)
        } else {
            col.orderBy("createdAtMs", Query.Direction.DESCENDING).limit(100)
        }
        val path = "stores/$storeId/sales/$saleId/payments"
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(SalePaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMs }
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
                .orderBy("createdAtMs", Query.Direction.DESCENDING)
                .limit(100)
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
                .orderBy("createdAtMs", Query.Direction.DESCENDING)
                .limit(100)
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
                    ?: AccessSolicitud(id = docId, correo = normalizeGoogleEmail(email), nombre = nombre, uid = uid)
                Result.success(existing)
            } else {
                val now = System.currentTimeMillis()
                val cleanEmail = normalizeGoogleEmail(email)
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
        val normalizedEmail = normalizeGoogleEmail(ownerEmail)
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
        val normalizedEmail = normalizeGoogleEmail(userEmail)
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

    suspend fun fetchMySolicitudOnce(uid: String, email: String): Result<AccessSolicitud?> {
        val cleanUid = uid.trim()
        val normalizedEmail = normalizeGoogleEmail(email)
        val docRef = db.collection("solicitudes").document("sol_$cleanUid")
        return try {
            requireUserId()
            val directSnap = docRef.get().await()
            if (directSnap.exists()) {
                val direct = directSnap.toObject(AccessSolicitud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                return Result.success(direct)
            }
            val listSnap = db.collection("solicitudes")
                .whereEqualTo("correo", normalizedEmail)
                .limit(5)
                .get()
                .await()
            val latest = listSnap
                .toObjects(AccessSolicitud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .maxByOrNull { it.fechaMs }
            Result.success(latest)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Cuando un usuario entra directo a su tienda (por haber sido agregado por correo),
     * resuelve cualquier solicitud previa suya (`pendiente` o `rechazada`) a `aprobada`.
     */
    suspend fun resolveMyPendingSolicitudOnStoreEntry(
        uid: String,
        email: String,
        storeId: String
    ): Result<Int> {
        if (!isFirebaseAvailable() || uid.isBlank() || storeId.isBlank()) return Result.success(0)
        val normalizedEmail = normalizeGoogleEmail(email)
        val cleanStoreId = storeId.trim()
        return try {
            requireUserId()
            var updatedCount = 0
            val candidateIds = mutableSetOf("sol_${uid.trim()}")
            val ownDocs = runCatching {
                db.collection("solicitudes")
                    .whereEqualTo("correo", normalizedEmail)
                    .limit(10)
                    .get()
                    .await()
                    .documents
            }.getOrElse { emptyList() }
            ownDocs.forEach { candidateIds.add(it.id) }

            for (solId in candidateIds) {
                val solRef = db.collection("solicitudes").document(solId)
                val snap = runCatching { solRef.get().await() }.getOrNull() ?: continue
                if (!snap.exists()) continue
                val estado = snap.getString("estado")?.trim()?.lowercase().orEmpty()
                val docCorreo = normalizeGoogleEmail(snap.getString("correo").orEmpty())
                val docUid = snap.getString("uid").orEmpty()
                if (docCorreo == normalizedEmail &&
                    docUid == uid &&
                    (estado == SolicitudStatus.PENDIENTE.raw || estado == SolicitudStatus.RECHAZADA.raw)
                ) {
                    val res = runCatching {
                        solRef.update(
                            mapOf(
                                "estado" to SolicitudStatus.APROBADA.raw,
                                "assignedStoreId" to cleanStoreId,
                                "motivoRechazo" to "",
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    if (res.isSuccess) updatedCount++
                }
            }
            Result.success(updatedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Al agregar un integrante por correo, marca como resueltas las solicitudes pendientes visibles
     * para el llamador (Superusuario o Dueño cuando la solicitud apuntaba a su tienda).
     */
    suspend fun resolvePendingSolicitudesForAddedMember(
        storeId: String,
        memberEmail: String,
        isSuperuser: Boolean,
        callerIsOwner: Boolean,
        callerEmail: String
    ): Result<Int> {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null) return Result.success(0)
        val cleanMemberEmail = normalizeGoogleEmail(memberEmail)
        val cleanCallerEmail = normalizeGoogleEmail(callerEmail)
        val cleanStoreId = storeId.trim()
        if (cleanMemberEmail.isBlank() || cleanStoreId.isBlank()) return Result.success(0)
        return try {
            val matchingDocs = when {
                isSuperuser -> {
                    runCatching {
                        db.collection("solicitudes")
                            .whereEqualTo("correo", cleanMemberEmail)
                            .limit(10)
                            .get()
                            .await()
                            .documents
                    }.getOrElse { emptyList() }
                }
                callerIsOwner && cleanCallerEmail.isNotBlank() -> {
                    runCatching {
                        db.collection("solicitudes")
                            .whereArrayContains("targetOwnerEmails", cleanCallerEmail)
                            .limit(30)
                            .get()
                            .await()
                            .documents
                            .filter { doc ->
                                normalizeGoogleEmail(doc.getString("correo").orEmpty()) == cleanMemberEmail &&
                                    doc.getString("targetStoreId").orEmpty() == cleanStoreId
                            }
                    }.getOrElse { emptyList() }
                }
                else -> emptyList()
            }

            var updated = 0
            for (doc in matchingDocs) {
                val estado = doc.getString("estado")?.trim()?.lowercase().orEmpty()
                if (estado == SolicitudStatus.PENDIENTE.raw) {
                    val r = runCatching {
                        doc.reference.update(
                            mapOf(
                                "estado" to SolicitudStatus.APROBADA.raw,
                                "assignedStoreId" to cleanStoreId,
                                "motivoRechazo" to "",
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    if (r.isSuccess) updated++
                }
            }
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchPendingSolicitudesOnce(limit: Long = 25L): List<AccessSolicitud> {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null) return emptyList()
        return runCatching {
            db.collection("solicitudes")
                .whereEqualTo("estado", SolicitudStatus.PENDIENTE.raw)
                .limit(limit.coerceIn(1L, 50L))
                .get()
                .await()
                .toObjects(AccessSolicitud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.fechaMs }
        }.getOrElse { emptyList() }
    }

    fun observeAllSolicitudes(): Flow<List<AccessSolicitud>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("solicitudes")
                .orderBy("fechaMs", Query.Direction.DESCENDING)
                .limit(150)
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
                .orderBy("createdAtMs", Query.Direction.DESCENDING)
                .limit(100)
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

    suspend fun createStoreForApprovedSolicitudStep1(
        store: StoreSummary,
        initialOwner: StoreMember
    ): SolicitudStepActionResult {
        currentFirebaseUser()
            ?: return SolicitudStepActionResult.StepFailed(
                stepNumber = 1,
                stepName = "crear tienda, códigos y dueño",
                operation = OperationType.WRITE.value,
                path = "stores/${store.id}",
                detail = "Inicia sesión con Google de Superusuario."
            )
        val storeRef = db.collection("stores").document(store.id)
        val storePrivateRef = storeRef.collection("private").document("data")
        val ownerEmail = normalizeGoogleEmail(store.ownerEmail)
        val ownerMemberRef = storeRef.collection("members").document(initialOwner.id)
        val claimRef = db.collection("owner_claims").document(emailToClaimDocId(ownerEmail))
        val storeCode = store.effectiveStoreCode()
        val codeRef = db.collection("store_codes").document(storeCode)
        val sellerCode = initialOwner.effectiveSellerCode().ifBlank { generateRandomCode(7) }.take(16)
        val nowMs = System.currentTimeMillis()
        val batchWritePaths = listOf(storeRef.path, storePrivateRef.path, ownerMemberRef.path, codeRef.path, claimRef.path)

        return try {
            requireUserId()
            val claimSnap = try {
                claimRef.get().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val diag = buildDetailedFirestoreDiagnostic(e, OperationType.GET, claimRef.path)
                handleFirestoreError(e, OperationType.GET, claimRef.path)
                return SolicitudStepActionResult.StepFailed(
                    stepNumber = 1,
                    stepName = "crear tienda, códigos y dueño",
                    operation = OperationType.GET.value,
                    path = claimRef.path,
                    detail = diag
                )
            }
            if (claimSnap.exists()) {
                val claimedStoreId = claimSnap.getString("storeId").orEmpty()
                if (claimedStoreId != store.id) {
                    return SolicitudStepActionResult.StepFailed(
                        stepNumber = 1,
                        stepName = "crear tienda, códigos y dueño",
                        operation = OperationType.GET.value,
                        path = claimRef.path,
                        detail = "El correo $ownerEmail ya pertenece a otra tienda ($claimedStoreId)."
                    )
                }
                val existingStoreSnap = try {
                    storeRef.get().await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
                if (existingStoreSnap?.exists() == true) {
                    // Paso 1 ya fue confirmado en servidor en un intento anterior: idempotente.
                    return SolicitudStepActionResult.Success
                }
            }
            val normalizedStore = store.copy(storeCode = storeCode)
            val batch = db.batch()
            batch.set(storeRef, buildStorePayload(normalizedStore, isNew = true))
            batch.set(storePrivateRef, buildStorePrivatePayload(nowMs = nowMs))
            batch.set(
                ownerMemberRef,
                mapOf(
                    "storeId" to normalizedStore.id,
                    "uid" to initialOwner.uid.take(128),
                    "name" to initialOwner.name.trim().ifBlank { ownerEmail.substringBefore("@") }.take(60),
                    "email" to ownerEmail.take(120),
                    "roleRaw" to StoreMemberRole.OWNER.name,
                    "whatsappPhone" to sanitizeWhatsappNumber(initialOwner.whatsappPhone).take(20),
                    "showContactInCatalog" to initialOwner.showContactInCatalog,
                    "hideProfitInUi" to initialOwner.hideProfitInUi,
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
            batch.commit().await()
            SolicitudStepActionResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val joinedPaths = batchWritePaths.joinToString("; ")
            handleFirestoreError(e, OperationType.WRITE, joinedPaths)
            SolicitudStepActionResult.StepFailed(
                stepNumber = 1,
                stepName = "crear tienda, códigos y dueño",
                operation = OperationType.WRITE.value,
                path = joinedPaths,
                detail = buildDetailedFirestoreDiagnostic(e, OperationType.WRITE, joinedPaths)
            )
        }
    }

    suspend fun markSolicitudApprovedStep2(
        solicitudId: String,
        assignedStoreId: String
    ): SolicitudStepActionResult {
        val solRef = db.collection("solicitudes").document(solicitudId)
        return try {
            requireUserId()
            solRef.update(
                mapOf(
                    "estado" to "aprobada",
                    "assignedStoreId" to assignedStoreId.trim().take(100),
                    "motivoRechazo" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            SolicitudStepActionResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, solRef.path)
            SolicitudStepActionResult.StepFailed(
                stepNumber = 2,
                stepName = "marcar solicitud aprobada",
                operation = OperationType.UPDATE.value,
                path = solRef.path,
                detail = buildDetailedFirestoreDiagnostic(e, OperationType.UPDATE, solRef.path)
            )
        }
    }

    suspend fun notifySolicitudApprovedBestEffortStep3(
        ownerEmailRaw: String,
        storeName: String,
        storeCode: String
    ): SolicitudStepActionResult {
        val ownerEmail = normalizeGoogleEmail(ownerEmailRaw)
        val (notifPath, res) = publishTeamNotificationWithPath(
            type = "ACCESS_APPROVED",
            priority = "IMPORTANT",
            targetMode = "USER",
            targetEmailRaw = ownerEmail,
            title = "Tienda habilitada en Kazita",
            body = "Tu tienda ${storeName.trim()} (${storeCode.trim()}) ya fue aprobada.",
            senderNameOverride = "Kazita"
        )
        return if (res.isSuccess) {
            SolicitudStepActionResult.Success
        } else {
            val err = res.exceptionOrNull() ?: IllegalStateException("Error desconocido al enviar aviso.")
            SolicitudStepActionResult.StepFailed(
                stepNumber = 3,
                stepName = "enviar aviso de aprobación",
                operation = OperationType.CREATE.value,
                path = notifPath,
                detail = buildDetailedFirestoreDiagnostic(err, OperationType.CREATE, notifPath)
            )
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
                    "whatsappPhone" to sanitizeWhatsappNumber(newMember.whatsappPhone).take(20),
                    "showContactInCatalog" to newMember.showContactInCatalog,
                    "hideProfitInUi" to newMember.hideProfitInUi,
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
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(150)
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
                whatsappPhone = sanitizeWhatsappNumber(whatsappPhone).take(20),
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
                    "showContactInCatalog" to false,
                    "hideProfitInUi" to false,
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
    ): Result<Unit> = publishTeamNotificationWithPath(
        type = type,
        priority = priority,
        targetMode = targetMode,
        targetEmailRaw = targetEmailRaw,
        title = title,
        body = body,
        actionUrl = actionUrl,
        requiredVersionCode = requiredVersionCode,
        senderNameOverride = senderNameOverride
    ).second

    suspend fun publishTeamNotificationWithPath(
        type: String,
        priority: String,
        targetMode: String,
        targetEmailRaw: String,
        title: String,
        body: String,
        actionUrl: String = "",
        requiredVersionCode: Int = 0,
        senderNameOverride: String = ""
    ): Pair<String, Result<Unit>> {
        val notifId = "ntf_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docRef = db.collection("team_notifications").document(notifId)
        val currentFbUser = currentFirebaseUser()
            ?: return docRef.path to Result.failure(IllegalStateException("Inicia sesión con Google antes de enviar avisos."))
        val senderEmail = normalizeGoogleEmail(currentFbUser.email.orEmpty())
        val cleanTargetEmail = if (targetMode == "USER") normalizeGoogleEmail(targetEmailRaw) else ""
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
            docRef.path to Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            docRef.path to Result.failure(e)
        }
    }

    fun observeTeamNotificationsForUser(viewerEmailRaw: String, isSuperuser: Boolean): Flow<List<KazitaTeamNotification>> = flow {
        val uid = requireUserId()
        val cleanEmail = viewerEmailRaw.trim().lowercase()
        val query = if (isSuperuser) {
            db.collection("team_notifications")
                .orderBy("createdAtMs", Query.Direction.DESCENDING)
                .limit(100)
        } else {
            db.collection("team_notifications")
                .where(
                    Filter.or(
                        Filter.equalTo("targetMode", "ALL"),
                        Filter.equalTo("targetEmail", cleanEmail),
                        Filter.equalTo("senderUid", uid)
                    )
                )
                .limit(100)
        }
        emitAll(
            query.snapshots().map { snap ->
                snap.toObjects(KazitaTeamNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { it.targetMode == "ALL" || it.targetEmail == cleanEmail || it.senderEmail == cleanEmail || it.senderUid == uid || (isSuperuser && it.senderEmail == KazitaSampleData.SUPERUSER_EMAIL) }
                    .sortedByDescending { it.createdAtMs }
            }.catch { error ->
                logFlowError(error, OperationType.LIST, "team_notifications", uid)
                throw error
            }
        )
    }

    suspend fun markTeamNotificationRead(notifId: String): Result<Unit> {
        val docRef = db.collection("team_notifications").document(notifId)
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

    suspend fun markSolicitudRejectedStep1(
        solicitudId: String,
        reason: String
    ): SolicitudStepActionResult {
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
            SolicitudStepActionResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, solRef.path)
            SolicitudStepActionResult.StepFailed(
                stepNumber = 1,
                stepName = "marcar solicitud rechazada",
                operation = OperationType.UPDATE.value,
                path = solRef.path,
                detail = buildDetailedFirestoreDiagnostic(e, OperationType.UPDATE, solRef.path)
            )
        }
    }

    suspend fun notifySolicitudRejectedBestEffortStep2(
        targetEmailRaw: String,
        reason: String
    ): SolicitudStepActionResult {
        val cleanEmail = normalizeGoogleEmail(targetEmailRaw)
        val cleanReason = reason.trim().ifBlank { "No autorizado por el momento." }.take(200)
        val (notifPath, res) = publishTeamNotificationWithPath(
            type = "ACCESS_REJECTED",
            priority = "IMPORTANT",
            targetMode = "USER",
            targetEmailRaw = cleanEmail,
            title = "Solicitud no aprobada",
            body = "Tu solicitud fue rechazada. Motivo: $cleanReason",
            senderNameOverride = "Kazita"
        )
        return if (res.isSuccess) {
            SolicitudStepActionResult.Success
        } else {
            val err = res.exceptionOrNull() ?: IllegalStateException("Error desconocido al enviar aviso.")
            SolicitudStepActionResult.StepFailed(
                stepNumber = 2,
                stepName = "enviar aviso de rechazo",
                operation = OperationType.CREATE.value,
                path = notifPath,
                detail = buildDetailedFirestoreDiagnostic(err, OperationType.CREATE, notifPath)
            )
        }
    }

    suspend fun rejectSolicitud(solicitudId: String, reason: String): Result<Unit> {
        return when (val step1 = markSolicitudRejectedStep1(solicitudId, reason)) {
            SolicitudStepActionResult.Success -> Result.success(Unit)
            is SolicitudStepActionResult.StepFailed -> Result.failure(KazitaFirestoreWriteException(step1.formattedMessage()))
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
            "publicCatalogEnabled" to true,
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
            "blockedReason" to store.blockedReason.trim().take(40),
            "blockedAtMs" to store.blockedAtMs.coerceAtLeast(0L),
            "blockMessage" to store.blockMessage.trim().take(300),
            "lastPaymentAtMs" to store.lastPaymentAtMs.coerceAtLeast(0L),
            "lastPaymentAmount" to store.lastPaymentAmount.coerceAtLeast(0.0),
            "logoPresetId" to store.logoPresetId,
            "customLogoUri" to store.customLogoUri.take(500),
            "paletteId" to store.paletteId,
            "primaryColorHex" to store.primaryColorHex,
            "accentColorHex" to store.accentColorHex,
            "useLogoColors" to store.useLogoColors,
            "kazitaBrandHidden" to store.kazitaBrandHidden,
            "createdAtMs" to store.createdAtMs.coerceAtLeast(0L),
            "updatedAtMs" to store.updatedAtMs.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isNew) {
            payload["createdAt"] = FieldValue.serverTimestamp()
        }
        return payload
    }

    private fun buildStorePrivatePayload(
        pinCode: String = "1234",
        nowMs: Long = System.currentTimeMillis()
    ): Map<String, Any> {
        val cleanPin = pinCode.filter { it.isDigit() }.take(4).ifBlank { "1234" }.padStart(4, '0')
        return mapOf(
            "pinCode" to cleanPin,
            "updatedAtMs" to nowMs,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    suspend fun createStore(store: StoreSummary): Result<Unit> {
        val storeRef = db.collection("stores").document(store.id)
        val privateRef = storeRef.collection("private").document("data")
        return try {
            requireUserId()
            val batch = db.batch()
            batch.set(storeRef, buildStorePayload(store, isNew = true))
            batch.set(privateRef, buildStorePrivatePayload())
            batch.commit().await()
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
        val storePrivateRef = storeRef.collection("private").document("data")
        val ownerEmail = store.ownerEmail.trim().lowercase()
        val claimRef = db.collection("owner_claims").document(emailToClaimDocId(ownerEmail))
        val storeCode = store.effectiveStoreCode()
        val codeRef = db.collection("store_codes").document(storeCode)
        val batchWritePaths = listOf(storeRef.path, storePrivateRef.path, codeRef.path, claimRef.path)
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
            batch.set(storePrivateRef, buildStorePrivatePayload())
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
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    /**
     * Archiva (`active = false`) o restaura (`active = true`) una tienda con actualización parcial
     * exclusiva de superusuario, conservando intactos todos los documentos y sincronizando
     * el estado `active` en `public_catalog/{storeId}` y `store_codes/{storeCode}` si existen.
     */
    suspend fun updateStoreActiveBySuperuser(
        storeId: String,
        storeCode: String,
        active: Boolean
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            db.document(docPath).update(
                mapOf(
                    "active" to active,
                    "blockedReason" to "",
                    "blockedAtMs" to 0L,
                    "blockMessage" to "",
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncStoreActiveStateToPublicAndCode(
                storeId = storeId,
                storeCode = storeCode,
                active = active,
                blockedReason = "",
                nowMs = nowMs
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    /**
     * Bloquea una tienda por falta de pago (`active = false`, `blockedReason = "PAYMENT"`)
     * mediante actualización parcial exclusiva de superusuario y sincroniza `public_catalog/{storeId}`.
     */
    suspend fun blockStoreForPaymentBySuperuser(
        storeId: String,
        storeCode: String,
        blockMessage: String = ""
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val cleanMsg = blockMessage.trim().take(300)
            db.document(docPath).update(
                mapOf(
                    "active" to false,
                    "blockedReason" to BLOCKED_REASON_PAYMENT,
                    "blockedAtMs" to nowMs,
                    "blockMessage" to cleanMsg,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncStoreActiveStateToPublicAndCode(
                storeId = storeId,
                storeCode = storeCode,
                active = false,
                blockedReason = BLOCKED_REASON_PAYMENT,
                nowMs = nowMs
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    /**
     * Desbloquea una tienda bloqueada por pago (`active = true`, limpia `blockedReason`, `blockedAtMs`, `blockMessage`).
     */
    suspend fun unblockStoreBySuperuser(
        storeId: String,
        storeCode: String
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            db.document(docPath).update(
                mapOf(
                    "active" to true,
                    "blockedReason" to "",
                    "blockedAtMs" to 0L,
                    "blockMessage" to "",
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncStoreActiveStateToPublicAndCode(
                storeId = storeId,
                storeCode = storeCode,
                active = true,
                blockedReason = "",
                nowMs = nowMs
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    /**
     * Registra un pago de renovación en un único batch atómico de Firestore:
     * a) actualiza `stores/{storeId}` (`active = true`, limpia bloqueo, extiende `expiresAtMs`, guarda último pago y resetea avisos)
     * b) crea `stores/{storeId}/payments/{paymentId}`
     * c) registra entrada en `platform_audit_logs/{logId}`
     */
    suspend fun registerStorePaymentAtomic(
        store: StoreSummary,
        amount: Double,
        paidAtMs: Long,
        days: Int,
        note: String,
        newExpiresAtMs: Long,
        receiptNumber: String = "",
        concept: String = "Renovación de plan",
        periodStartMs: Long = 0L,
        periodEndMs: Long = 0L,
        paymentMethod: String = "",
        issuerName: String = "",
        issuerContact: String = ""
    ): Result<StorePayment> {
        val storePath = "stores/${store.id}"
        return try {
            val uid = requireUserId()
            val actorEmail = requireVerifiedEmail()
            val nowMs = System.currentTimeMillis()
            val safeAmount = amount.coerceAtLeast(0.0)
            val safeDays = days.coerceIn(1, 3650)
            val cleanNote = note.trim().take(300)
            val cleanPaidAtMs = paidAtMs.coerceAtLeast(0L)
            val cleanNewExpiresAtMs = newExpiresAtMs.coerceAtLeast(0L)
            val resolvedPeriodEndMs = if (periodEndMs > 0L) periodEndMs else cleanNewExpiresAtMs
            val resolvedPeriodStartMs = if (periodStartMs > 0L) periodStartMs else cleanPaidAtMs
            val resolvedReceiptNumber = receiptNumber.trim().ifBlank { buildStorePaymentReceiptNumber(cleanPaidAtMs) }.take(40)
            val cleanConcept = concept.trim().ifBlank { "Renovación de plan" }.take(120)
            val cleanMethod = paymentMethod.trim().take(60)
            val cleanIssuerName = issuerName.trim().ifBlank { "Kazita" }.take(120)
            val cleanIssuerContact = issuerContact.trim().take(200)
            val cleanStoreName = store.name.trim().take(120)
            val cleanOwnerName = store.ownerName.trim().take(120)
            val paymentId = "pay_${nowMs}_${UUID.randomUUID().toString().take(8)}"
            val logId = "plog_${nowMs}_${UUID.randomUUID().toString().take(8)}"

            val storeRef = db.collection("stores").document(store.id)
            val paymentRef = storeRef.collection("payments").document(paymentId)
            val auditRef = db.collection("platform_audit_logs").document(logId)

            val batch = db.batch()
            batch.update(
                storeRef,
                mapOf(
                    "active" to true,
                    "blockedReason" to "",
                    "blockedAtMs" to 0L,
                    "blockMessage" to "",
                    "expiresAtMs" to cleanNewExpiresAtMs,
                    "lastPaymentAtMs" to cleanPaidAtMs,
                    "lastPaymentAmount" to safeAmount,
                    "expiryNotice5dSentForMs" to 0L,
                    "expiryNotice3dSentForMs" to 0L,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                paymentRef,
                mapOf(
                    "storeId" to store.id,
                    "amount" to safeAmount,
                    "paidAtMs" to cleanPaidAtMs,
                    "days" to safeDays,
                    "newExpiresAtMs" to cleanNewExpiresAtMs,
                    "note" to cleanNote,
                    "recordedByUid" to uid,
                    "recordedByEmail" to actorEmail.take(120),
                    "receiptNumber" to resolvedReceiptNumber,
                    "storeName" to cleanStoreName,
                    "ownerName" to cleanOwnerName,
                    "concept" to cleanConcept,
                    "periodStartMs" to resolvedPeriodStartMs,
                    "periodEndMs" to resolvedPeriodEndMs,
                    "paymentMethod" to cleanMethod,
                    "issuerName" to cleanIssuerName,
                    "issuerContact" to cleanIssuerContact,
                    "kazitaBrandHidden" to store.kazitaBrandHidden,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                auditRef,
                mapOf(
                    "storeId" to "PLATFORM",
                    "actorUid" to uid,
                    "actorEmail" to actorEmail.take(120),
                    "actorRole" to KazitaRole.SUPERUSER.name,
                    "actionType" to "PAYMENT_REGISTERED",
                    "targetId" to store.id.take(120),
                    "summary" to "Pago $resolvedReceiptNumber registrado en ${store.name}: ${safeDays}d ($safeAmount)${if (cleanNote.isNotBlank()) " · $cleanNote" else ""}".take(300),
                    "createdAtMs" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            syncStoreActiveStateToPublicAndCode(
                storeId = store.id,
                storeCode = store.effectiveStoreCode(),
                active = true,
                blockedReason = "",
                expiresAtMs = cleanNewExpiresAtMs,
                nowMs = nowMs
            )

            Result.success(
                StorePayment(
                    id = paymentId,
                    storeId = store.id,
                    amount = safeAmount,
                    paidAtMs = cleanPaidAtMs,
                    days = safeDays,
                    newExpiresAtMs = cleanNewExpiresAtMs,
                    note = cleanNote,
                    recordedByUid = uid,
                    recordedByEmail = actorEmail,
                    receiptNumber = resolvedReceiptNumber,
                    storeName = cleanStoreName,
                    ownerName = cleanOwnerName,
                    concept = cleanConcept,
                    periodStartMs = resolvedPeriodStartMs,
                    periodEndMs = resolvedPeriodEndMs,
                    paymentMethod = cleanMethod,
                    issuerName = cleanIssuerName,
                    issuerContact = cleanIssuerContact,
                    kazitaBrandHidden = store.kazitaBrandHidden
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.WRITE, storePath))
        }
    }

    suspend fun fetchStorePaymentsOnce(storeId: String): Result<List<StorePayment>> {
        val path = "stores/$storeId/payments"
        return try {
            requireUserId()
            val snaps = db.collection("stores").document(storeId)
                .collection("payments")
                .orderBy("paidAtMs", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()
            val list = snaps.toObjects(StorePayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.paidAtMs }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.LIST, path))
        }
    }

    suspend fun fetchStoreOwners(storeId: String): Result<List<StoreMember>> {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null || storeId.isBlank()) {
            return Result.success(emptyList())
        }
        val path = "stores/$storeId/members"
        return try {
            requireUserId()
            val docs = db.collection("stores").document(storeId)
                .collection("members")
                .whereEqualTo("roleRaw", StoreMemberRole.OWNER.name)
                .limit(25)
                .get()
                .await()
            val owners = docs.toObjects(StoreMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { member ->
                    val normalized = member.copy(
                        email = normalizeGoogleEmail(member.email),
                        name = sanitizeMemberDisplayName(member.name, fallback = member.email.substringBefore("@"))
                    )
                    if (normalized.id.isNotBlank()) normalized else member
                }
            Result.success(owners)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.LIST, path))
        }
    }

    suspend fun fetchStoreManagers(storeId: String): Result<List<StoreMember>> {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null || storeId.isBlank()) {
            return Result.success(emptyList())
        }
        val path = "stores/$storeId/members"
        return try {
            requireUserId()
            val docs = db.collection("stores").document(storeId)
                .collection("members")
                .whereIn("roleRaw", listOf(StoreMemberRole.OWNER.name, StoreMemberRole.ADMIN.name))
                .limit(50)
                .get()
                .await()
            val managers = docs.toObjects(StoreMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { member ->
                    member.copy(
                        email = normalizeGoogleEmail(member.email),
                        name = sanitizeMemberDisplayName(member.name, fallback = member.email.substringBefore("@"))
                    )
                }
            Result.success(managers)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.LIST, path))
        }
    }

    suspend fun fetchStoreOwnerWhatsapp(
        storeId: String,
        preferredOwnerEmail: String = ""
    ): String {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null || storeId.isBlank()) return ""
        return runCatching {
            val storeRef = db.collection("stores").document(storeId)
            val primaryEmail = normalizeGoogleEmail(
                preferredOwnerEmail.ifBlank {
                    runCatching { storeRef.get().await().getString("ownerEmail").orEmpty() }.getOrDefault("")
                }
            )
            val docs = storeRef
                .collection("members")
                .whereEqualTo("roleRaw", StoreMemberRole.OWNER.name)
                .limit(20)
                .get()
                .await()
                .documents
            val primaryPhone = if (primaryEmail.isNotBlank()) {
                docs.firstOrNull { doc ->
                    normalizeGoogleEmail(doc.getString("email").orEmpty()) == primaryEmail
                }?.let { doc ->
                    sanitizeWhatsappNumber(doc.getString("whatsappPhone").orEmpty()).takeIf { it.isNotBlank() }
                }
            } else {
                null
            }
            primaryPhone ?: docs.firstNotNullOfOrNull { doc ->
                sanitizeWhatsappNumber(doc.getString("whatsappPhone").orEmpty()).takeIf { it.isNotBlank() }
            }.orEmpty()
        }.getOrDefault("")
    }

    private suspend fun syncStoreActiveStateToPublicAndCode(
        storeId: String,
        storeCode: String,
        active: Boolean,
        blockedReason: String,
        expiresAtMs: Long? = null,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val pubRef = db.collection("public_catalog").document(storeId)
        val pubExists = runCatching { pubRef.get().await().exists() }.getOrDefault(false)
        if (pubExists) {
            val updates = mutableMapOf<String, Any>(
                "active" to active,
                "blockedReason" to blockedReason.trim().take(40),
                "updatedAtMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (expiresAtMs != null) {
                updates["expiresAtMs"] = expiresAtMs.coerceAtLeast(0L)
            }
            runCatching { pubRef.update(updates).await() }
        }

        val cleanCode = storeCode.trim().uppercase()
        if (cleanCode.length >= 4) {
            val codeRef = db.collection("store_codes").document(cleanCode)
            val codeExists = runCatching { codeRef.get().await().exists() }.getOrDefault(false)
            if (codeExists) {
                runCatching {
                    codeRef.update(
                        mapOf(
                            "active" to active,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }
    }

    private suspend fun collectStoreDeletionPlan(store: StoreSummary): List<StoreDeletionStage<DocumentReference>> {
        val storeId = store.id
        val storeRef = db.collection("stores").document(storeId)
        var currentOp = OperationType.GET
        var currentPath = storeRef.path

        try {
            currentOp = OperationType.LIST
            currentPath = "${storeRef.path}/products"
            val productDocs = storeRef.collection("products").get().await().documents
            val productPrivateRefs = mutableListOf<DocumentReference>()
            for (prodDoc in productDocs) {
                currentPath = "${prodDoc.reference.path}/private"
                val privDocs = prodDoc.reference.collection("private").get().await().documents
                privDocs.forEach { productPrivateRefs.add(it.reference) }
            }
            val productRefs = productDocs.map { it.reference }

            currentPath = "${storeRef.path}/members"
            val memberRefs = storeRef.collection("members").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/clients"
            val clientRefs = storeRef.collection("clients").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/sales"
            val saleDocs = storeRef.collection("sales").get().await().documents
            val salePaymentRefs = mutableListOf<DocumentReference>()
            for (saleDoc in saleDocs) {
                currentPath = "${saleDoc.reference.path}/payments"
                val payDocs = saleDoc.reference.collection("payments").get().await().documents
                payDocs.forEach { salePaymentRefs.add(it.reference) }
            }
            val saleRefs = saleDocs.map { it.reference }

            currentPath = "${storeRef.path}/daily"
            val dailyRefs = storeRef.collection("daily").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/pre_orders"
            val preOrderRefs = storeRef.collection("pre_orders").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/audit_logs"
            val auditLogRefs = storeRef.collection("audit_logs").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/payments"
            val paymentRefs = storeRef.collection("payments").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/returns"
            val returnRefs = storeRef.collection("returns").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/commission_payouts"
            val commissionPayoutRefs = storeRef.collection("commission_payouts").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/expenses"
            val expenseRefs = storeRef.collection("expenses").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/cash_movements"
            val cashMovementRefs = storeRef.collection("cash_movements").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/cash_sessions"
            val cashSessionRefs = storeRef.collection("cash_sessions").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/promotions"
            val promotionRefs = storeRef.collection("promotions").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/discount_codes"
            val discountCodeRefs = storeRef.collection("discount_codes").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/private"
            val storePrivateRefs = storeRef.collection("private").get().await().documents.map { it.reference }

            currentPath = "${storeRef.path}/settings/poster"
            val posterSettingsRef = storeRef.collection("settings").document("poster")
            val storeSettingsRefs = if (runCatching { posterSettingsRef.get().await().exists() }.getOrDefault(false)) {
                listOf(posterSettingsRef)
            } else emptyList()

            currentPath = "${storeRef.path}/waitlist"
            val waitlistRefs = storeRef.collection("waitlist").get().await().documents.map { it.reference }

            val publicProfileRef = db.collection("public_profiles").document(storeId)
            val publicProfileRefs = if (runCatching { publicProfileRef.get().await().exists() }.getOrDefault(false)) {
                listOf(publicProfileRef)
            } else emptyList()

            val storeStatsSummaryRef = storeRef.collection("stats").document("summary")
            val storeStatsRefs = if (runCatching { storeStatsSummaryRef.get().await().exists() }.getOrDefault(false)) {
                listOf(storeStatsSummaryRef)
            } else emptyList()

            val platformNoteRef = db.collection(PLATFORM_STORE_NOTES_COLLECTION).document(storeId)
            val platformNoteRefs = if (runCatching { platformNoteRef.get().await().exists() }.getOrDefault(false)) {
                listOf(platformNoteRef)
            } else emptyList()

            val pubRef = db.collection("public_catalog").document(storeId)
            val pubSubRefs = mutableListOf<DocumentReference>()
            currentPath = "${pubRef.path}/items"
            pubRef.collection("items").get().await().documents.forEach { pubSubRefs.add(it.reference) }
            currentPath = "${pubRef.path}/orders"
            pubRef.collection("orders").get().await().documents.forEach { pubSubRefs.add(it.reference) }
            currentPath = "${CatalogPhotoPlanner.PUBLIC_PHOTOS_COLLECTION}/$storeId/${CatalogPhotoPlanner.PUBLIC_PHOTOS_PACKS_SUBCOLLECTION}"
            runCatching {
                db.collection(CatalogPhotoPlanner.PUBLIC_PHOTOS_COLLECTION)
                    .document(storeId)
                    .collection(CatalogPhotoPlanner.PUBLIC_PHOTOS_PACKS_SUBCOLLECTION)
                    .get()
                    .await()
                    .documents
                    .forEach { pubSubRefs.add(it.reference) }
            }
            currentOp = OperationType.GET
            currentPath = pubRef.path
            val pubRootRefs = if (runCatching { pubRef.get().await().exists() }.getOrDefault(false)) listOf(pubRef) else emptyList()

            val codeRefsByPath = linkedMapOf<String, DocumentReference>()
            currentOp = OperationType.LIST
            currentPath = "store_codes(storeId=$storeId)"
            db.collection("store_codes").whereEqualTo("storeId", storeId).get().await().documents
                .forEach { codeRefsByPath[it.reference.path] = it.reference }
            val candidateCode = store.effectiveStoreCode().trim().uppercase()
            if (candidateCode.length >= 4) {
                currentOp = OperationType.GET
                currentPath = "store_codes/$candidateCode"
                val codeSnap = db.collection("store_codes").document(candidateCode).get().await()
                if (codeSnap.exists() && codeSnap.getString("storeId") == storeId) {
                    codeRefsByPath[codeSnap.reference.path] = codeSnap.reference
                }
            }

            val claimRefsByPath = linkedMapOf<String, DocumentReference>()
            currentOp = OperationType.LIST
            currentPath = "owner_claims(storeId=$storeId)"
            db.collection("owner_claims").whereEqualTo("storeId", storeId).get().await().documents
                .forEach { claimRefsByPath[it.reference.path] = it.reference }
            (store.resolvedOwnerEmails() + store.ownerEmail.trim().lowercase())
                .filter { it.isNotBlank() }
                .distinct()
                .forEach { ownerEmail ->
                    val claimId = emailToClaimDocId(ownerEmail)
                    currentOp = OperationType.GET
                    currentPath = "owner_claims/$claimId"
                    val claimSnap = db.collection("owner_claims").document(claimId).get().await()
                    if (claimSnap.exists() && claimSnap.getString("storeId") == storeId) {
                        claimRefsByPath[claimSnap.reference.path] = claimSnap.reference
                    }
                }

            currentOp = OperationType.LIST
            currentPath = "users(storeId=$storeId)"
            val userAccessRefs = db.collection("users").whereEqualTo("storeId", storeId).get().await()
                .documents.map { it.reference }

            // No depender de leer stores/{storeId}: si el doc existe o falta (remanente de alta fallida),
            // intentar borrarlo al final de todas formas (delete sobre doc inexistente es idempotente en Firestore).
            currentOp = OperationType.GET
            currentPath = storeRef.path
            val storeSnapResult = runCatching { storeRef.get().await() }
            storeSnapResult.onFailure { err ->
                handleFirestoreError(err, OperationType.GET, storeRef.path)
            }
            val storeRootExists = storeSnapResult.getOrNull()?.exists()
            val storeRootRefs = if (storeRootExists == false) emptyList() else listOf(storeRef)

            return listOf(
                StoreDeletionStage("Eliminando datos privados de productos", productPrivateRefs),
                StoreDeletionStage("Eliminando productos", productRefs),
                StoreDeletionStage("Eliminando miembros", memberRefs),
                StoreDeletionStage("Eliminando clientes", clientRefs),
                StoreDeletionStage("Eliminando cobros de ventas", salePaymentRefs),
                StoreDeletionStage("Eliminando ventas", saleRefs),
                StoreDeletionStage("Eliminando resúmenes diarios", dailyRefs),
                StoreDeletionStage("Eliminando encargos", preOrderRefs),
                StoreDeletionStage("Eliminando devoluciones y comisiones", returnRefs + commissionPayoutRefs),
                StoreDeletionStage("Eliminando gastos y caja", expenseRefs + cashMovementRefs + cashSessionRefs),
                StoreDeletionStage("Eliminando auditoría de tienda", auditLogRefs),
                StoreDeletionStage("Eliminando historial de pagos", paymentRefs),
                StoreDeletionStage("Eliminando promociones y códigos", promotionRefs + discountCodeRefs),
                StoreDeletionStage("Eliminando configuración privada y cartel QR", storePrivateRefs + storeSettingsRefs),
                StoreDeletionStage("Eliminando lista de espera y tarjeta pública", waitlistRefs + publicProfileRefs),
                StoreDeletionStage("Eliminando resumen de salud y notas", storeStatsRefs + platformNoteRefs),
                StoreDeletionStage("Eliminando subcolecciones de catálogo público", pubSubRefs),
                StoreDeletionStage("Eliminando catálogo público", pubRootRefs),
                StoreDeletionStage("Eliminando códigos y reclamos de dueño", codeRefsByPath.values.toList() + claimRefsByPath.values.toList()),
                StoreDeletionStage("Eliminando accesos de usuarios", userAccessRefs),
                StoreDeletionStage("Eliminando documento de tienda", storeRootRefs)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val diag = buildDetailedFirestoreDiagnostic(e, currentOp, currentPath)
            handleFirestoreError(e, currentOp, currentPath)
            throw StoreDeletionStageException(
                failure = StoreDeletionRunFailure(
                    stageLabel = "Recolección de documentos",
                    failedPath = currentPath,
                    message = diag,
                    deletedCount = 0
                ),
                cause = e
            )
        }
    }

    suspend fun inspectStoreDeletionImpact(store: StoreSummary): Result<StoreDeletionImpact> {
        val storePath = "stores/${store.id}"
        var currentOp = OperationType.GET
        var currentPath = storePath
        return try {
            requireUserId()
            val storeRef = db.collection("stores").document(store.id)

            // Tolerante a fallo/ausencia de stores/{storeId}: nunca bloquea el conteo de subcolecciones.
            val storeSnapResult = runCatching { storeRef.get().await() }
            storeSnapResult.onFailure { err ->
                handleFirestoreError(err, OperationType.GET, storePath)
            }
            val storeDocExists = storeSnapResult.getOrNull()?.exists() == true

            currentOp = OperationType.LIST
            currentPath = "$storePath/members"
            val memberSnaps = storeRef.collection("members").get().await().documents

            currentPath = "$storePath/products"
            val productSnaps = storeRef.collection("products").get().await().documents
            var productPrivateCount = 0
            for (prodDoc in productSnaps) {
                currentPath = "${prodDoc.reference.path}/private"
                productPrivateCount += prodDoc.reference.collection("private").get().await().size()
            }

            currentPath = "$storePath/clients"
            val clientsCount = storeRef.collection("clients").get().await().size()
            currentPath = "$storePath/sales"
            val salesCount = storeRef.collection("sales").get().await().size()
            currentPath = "$storePath/pre_orders"
            val preOrdersCount = storeRef.collection("pre_orders").get().await().size()
            currentPath = "$storePath/audit_logs"
            val auditLogsCount = storeRef.collection("audit_logs").get().await().size()
            currentPath = "$storePath/payments"
            val paymentsCount = storeRef.collection("payments").get().await().size()
            currentPath = "$storePath/private"
            val storePrivateCount = storeRef.collection("private").get().await().size()

            val pubRef = db.collection("public_catalog").document(store.id)
            currentOp = OperationType.GET
            currentPath = pubRef.path
            val pubRootCount = if (runCatching { pubRef.get().await().exists() }.getOrDefault(false)) 1 else 0
            currentOp = OperationType.LIST
            currentPath = "${pubRef.path}/items"
            val pubItemsCount = pubRef.collection("items").get().await().size()
            currentPath = "${pubRef.path}/orders"
            val pubOrdersCount = pubRef.collection("orders").get().await().size()

            val codePaths = linkedSetOf<String>()
            currentPath = "store_codes(storeId=${store.id})"
            db.collection("store_codes").whereEqualTo("storeId", store.id).get().await().documents
                .forEach { codePaths.add(it.reference.path) }
            val candidateCode = store.effectiveStoreCode().trim().uppercase()
            if (candidateCode.length >= 4) {
                currentOp = OperationType.GET
                currentPath = "store_codes/$candidateCode"
                val cSnap = db.collection("store_codes").document(candidateCode).get().await()
                if (cSnap.exists() && cSnap.getString("storeId") == store.id) {
                    codePaths.add(cSnap.reference.path)
                }
            }

            val claimPaths = linkedSetOf<String>()
            currentOp = OperationType.LIST
            currentPath = "owner_claims(storeId=${store.id})"
            db.collection("owner_claims").whereEqualTo("storeId", store.id).get().await().documents
                .forEach { claimPaths.add(it.reference.path) }
            (store.resolvedOwnerEmails() + store.ownerEmail.trim().lowercase())
                .filter { it.isNotBlank() }
                .distinct()
                .forEach { ownerEmail ->
                    val claimId = emailToClaimDocId(ownerEmail)
                    currentOp = OperationType.GET
                    currentPath = "owner_claims/$claimId"
                    val cSnap = db.collection("owner_claims").document(claimId).get().await()
                    if (cSnap.exists() && cSnap.getString("storeId") == store.id) {
                        claimPaths.add(cSnap.reference.path)
                    }
                }

            currentOp = OperationType.LIST
            currentPath = "users(storeId=${store.id})"
            val userDocs = db.collection("users").whereEqualTo("storeId", store.id).get().await().documents

            var activeOwners = 0
            var activeAdmins = 0
            var activeSellers = 0
            val uniqueEmails = linkedSetOf<String>()
            store.resolvedOwnerEmails().forEach { if (it.isNotBlank()) uniqueEmails.add(it) }
            store.adminEmails.forEach { e -> e.trim().lowercase().takeIf { it.isNotBlank() }?.let { uniqueEmails.add(it) } }
            store.sellerEmails.forEach { e -> e.trim().lowercase().takeIf { it.isNotBlank() }?.let { uniqueEmails.add(it) } }
            store.memberEmails.forEach { e -> e.trim().lowercase().takeIf { it.isNotBlank() }?.let { uniqueEmails.add(it) } }

            memberSnaps.forEach { doc ->
                val email = doc.getString("email")?.trim()?.lowercase().orEmpty()
                if (email.isNotBlank()) uniqueEmails.add(email)
                val isActiveMember = (doc.getBoolean("active") ?: true) && (doc.getBoolean("enabled") ?: true)
                val roleRaw = doc.getString("roleRaw")?.uppercase().orEmpty()
                if (isActiveMember) {
                    when (roleRaw) {
                        "OWNER" -> activeOwners++
                        "ADMIN" -> activeAdmins++
                        "SELLER" -> activeSellers++
                    }
                }
            }
            if (store.active && memberSnaps.isEmpty()) {
                activeOwners = store.resolvedOwnerEmails().size.coerceAtLeast(if (store.ownerEmail.isNotBlank()) 1 else 0)
                activeAdmins = store.adminEmails.size
                activeSellers = store.sellerEmails.size
            }

            Result.success(
                StoreDeletionImpact(
                    storeId = store.id,
                    storeName = store.name,
                    isCurrentlyActive = store.active,
                    membersCount = memberSnaps.size,
                    activeOwnersCount = activeOwners,
                    activeAdminsCount = activeAdmins,
                    activeSellersCount = activeSellers,
                    productsCount = productSnaps.size,
                    productPrivateDocsCount = productPrivateCount,
                    clientsCount = clientsCount,
                    salesCount = salesCount,
                    preOrdersCount = preOrdersCount,
                    auditLogsCount = auditLogsCount,
                    paymentsCount = paymentsCount,
                    storePrivateDocsCount = storePrivateCount,
                    storeCodesCount = codePaths.size,
                    publicCatalogDocsCount = pubRootCount + pubItemsCount + pubOrdersCount,
                    ownerClaimsCount = claimPaths.size,
                    userAccessDocsCount = userDocs.size,
                    storeDocCount = if (storeDocExists) 1 else 0,
                    estimatedPeopleAffected = maxOf(uniqueEmails.size, memberSnaps.size, userDocs.size)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val diag = buildDetailedFirestoreDiagnostic(e, currentOp, currentPath)
            handleFirestoreError(e, currentOp, currentPath)
            Result.failure(
                StoreDeletionStageException(
                    failure = StoreDeletionRunFailure(
                        stageLabel = "Inspección previa de documentos",
                        failedPath = currentPath,
                        message = diag,
                        deletedCount = 0
                    ),
                    cause = e
                )
            )
        }
    }

    suspend fun deleteStorePermanentlyInStages(
        store: StoreSummary,
        onProgress: (stageLabel: String, deletedDocs: Int, totalEstimate: Int) -> Unit
    ): Result<Int> {
        val storePath = "stores/${store.id}"
        return try {
            requireUserId()
            val stages = collectStoreDeletionPlan(store)
            val result = executeStagedBatchDeletes(
                stages = stages,
                maxBatchSize = MAX_DELETE_BATCH_OPS,
                pathOf = { ref -> ref.path },
                onProgress = onProgress,
                commitBatch = { chunk ->
                    val batch = db.batch()
                    chunk.forEach { ref -> batch.delete(ref) }
                    batch.commit().await()
                }
            )
            result.mapFailureDiagnostic(OperationType.DELETE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: StoreDeletionStageException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.DELETE, storePath))
        }
    }

    private fun Result<Int>.mapFailureDiagnostic(op: OperationType): Result<Int> {
        val err = exceptionOrNull() ?: return this
        val stageFail = (err as? StoreDeletionStageException)?.failure
        val failedPath = stageFail?.failedPath
        val cause = err.cause ?: err
        val diag = buildDetailedFirestoreDiagnostic(cause, op, failedPath)
        handleFirestoreError(cause, op, failedPath)
        return if (stageFail != null) {
            Result.failure(
                StoreDeletionStageException(
                    failure = stageFail.copy(message = diag),
                    cause = cause
                )
            )
        } else {
            Result.failure(KazitaFirestoreWriteException(diag, cause))
        }
    }

    private companion object {
        const val MAX_PUBLIC_CATALOG_ITEMS = 500
        const val MAX_PUBLIC_CATALOG_SAFE_BYTES = 880_000
    }

    private fun buildPublicSellersMap(members: List<StoreMember>): Map<String, Map<String, Any>> {
        val result = linkedMapOf<String, Map<String, Any>>()
        members.filter { it.active && it.enabled }.forEach { member ->
            val code = member.effectiveSellerCode().trim().uppercase()
            if (code.isNotBlank()) {
                val exposedWa = if (member.showContactInCatalog) {
                    sanitizeWhatsappNumber(member.whatsappPhone)
                } else {
                    ""
                }
                result[code] = mapOf(
                    "sellerId" to member.id,
                    "name" to extractAttendantFirstName(member.name, fallback = "equipo").take(60),
                    "waDigits" to exposedWa
                )
            }
        }
        return result
    }

    private fun resolveOwnerWhatsappDigits(members: List<StoreMember>): String {
        val owners = members.filter { it.role == StoreMemberRole.OWNER }
        val activeOwnerDigits = owners
            .filter { it.active && it.enabled }
            .map { sanitizeWhatsappNumber(it.whatsappPhone) }
            .firstOrNull { it.isNotBlank() }
        if (!activeOwnerDigits.isNullOrBlank()) return activeOwnerDigits.take(20)
        return owners
            .map { sanitizeWhatsappNumber(it.whatsappPhone) }
            .firstOrNull { it.isNotBlank() }
            .orEmpty()
            .take(20)
    }

    private fun estimateFirestorePayloadBytes(value: Any?): Int = when (value) {
        null -> 8
        is String -> value.toByteArray(Charsets.UTF_8).size + 16
        is Number, is Boolean, is FieldValue -> 16
        is Map<*, *> -> value.entries.sumOf { (k, v) ->
            (k?.toString()?.toByteArray(Charsets.UTF_8)?.size ?: 0) + 8 + estimateFirestorePayloadBytes(v)
        } + 32
        is Iterable<*> -> value.sumOf { estimateFirestorePayloadBytes(it) + 8 } + 16
        else -> value.toString().toByteArray(Charsets.UTF_8).size + 16
    }

    private fun buildSingleDocItemMap(item: PublicCatalogSnapshotItem): Map<String, Any> {
        val m = linkedMapOf<String, Any>(
            "id" to item.id,
            "name" to item.name,
            "category" to item.category,
            "photoUrl" to item.photoUrl,
            "salePrice" to item.salePrice,
            "stock" to item.stock,
            "availabilityStatus" to item.availabilityStatus,
            "visible" to item.visible,
            "allowPreOrderWithoutStock" to item.allowPreOrderWithoutStock
        )
        val cleanDesc = item.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS)
        if (cleanDesc.isNotEmpty()) {
            m["description"] = cleanDesc
        }
        val cleanPhotoVer = item.photoVersion.trim().take(24)
        if (cleanPhotoVer.isNotEmpty()) {
            m["photoVersion"] = cleanPhotoVer
        }
        val ref = item.photoRef
        if (ref != null && ref.isValid) {
            m["photoRef"] = mapOf(
                "pack" to ref.pack.trim().take(40),
                "key" to ref.key.trim().take(120),
                "v" to ref.v.trim().take(24)
            )
        }
        if (item.lqip.isNotBlank()) {
            m["lqip"] = item.lqip.trim().take(CatalogPhotoPlanner.MAX_LQIP_CHARS)
        }
        if (item.originalPrice > item.salePrice + 0.005 && item.salePrice > 0.0) {
            m["originalPrice"] = item.originalPrice
            m["offerLabel"] = item.offerLabel.trim().take(24)
            m["offerEndsAtMs"] = item.offerEndsAtMs.coerceAtLeast(0L)
        }
        if (item.isCombo) {
            m["isCombo"] = true
            m["comboPromoId"] = item.comboPromoId.trim().take(120)
            m["comboComponents"] = item.comboComponents.map { ci ->
                mapOf(
                    "productId" to ci.productId.trim().take(120),
                    "quantity" to ci.quantity.coerceAtLeast(1),
                    "productName" to ci.productName.trim().take(80)
                )
            }
        }
        if (item.promoTag.isNotBlank()) {
            m["promoTag"] = item.promoTag.trim().take(32)
        }
        if (item.hasVariants && item.variants.isNotEmpty()) {
            m["hasVariants"] = true
            if (item.variantAttributes.isNotEmpty()) {
                m["variantAttributes"] = item.variantAttributes.take(MAX_VARIANT_ATTRIBUTES).map { attr ->
                    mapOf(
                        "name" to attr.name.trim().take(MAX_VARIANT_ATTR_NAME_CHARS),
                        "values" to attr.values.take(MAX_VARIANT_VALUES_PER_ATTR).map { it.trim().take(MAX_VARIANT_VALUE_CHARS) }
                    )
                }
            }
            m["variants"] = item.variants.take(MAX_PRODUCT_VARIANTS).map(ProductVariantMath::buildPublicVariantMap)
        }
        return m
    }

    private fun buildSingleDocPromotionMap(promo: KazitaPromotion): Map<String, Any> = mapOf(
        "id" to promo.id.trim().take(120),
        "name" to promo.name.trim().take(80),
        "typeRaw" to promo.type.name,
        "scopeRaw" to promo.scope.name,
        "productIds" to promo.productIds.take(100),
        "category" to promo.category.trim().take(40),
        "comboItems" to promo.comboItems.take(20).map { ci ->
            mapOf(
                "productId" to ci.productId.trim().take(120),
                "quantity" to ci.quantity.coerceAtLeast(1),
                "productName" to ci.productName.trim().take(80)
            )
        },
        "buyQuantity" to promo.buyQuantity.coerceIn(1, 100),
        "payQuantity" to promo.payQuantity.coerceIn(0, 100),
        "fixedPrice" to kotlin.math.round(promo.fixedPrice).coerceAtLeast(0.0),
        "secondUnitDiscountPercent" to promo.secondUnitDiscountPercent.coerceIn(0.0, 100.0),
        "startsAtMs" to promo.startsAtMs.coerceAtLeast(0L),
        "endsAtMs" to promo.endsAtMs.coerceAtLeast(0L),
        "maxUses" to promo.maxUses.coerceAtLeast(0),
        "usedCount" to promo.usedCount.coerceAtLeast(0),
        "allowDiscountCode" to promo.allowDiscountCode
    )

    suspend fun fetchPublicPhotoPacks(storeId: String): Result<List<PublicPhotoPack>> {
        val packsCol = db.collection(CatalogPhotoPlanner.PUBLIC_PHOTOS_COLLECTION)
            .document(storeId)
            .collection(CatalogPhotoPlanner.PUBLIC_PHOTOS_PACKS_SUBCOLLECTION)
        return try {
            requireUserId()
            val docs = packsCol.get().await().documents
            val parsed = docs.mapNotNull { doc ->
                val rawPhotos = doc.get("photos") as? Map<*, *> ?: return@mapNotNull null
                val entries = linkedMapOf<String, PublicPhotoPackEntry>()
                rawPhotos.forEach { (k, v) ->
                    val key = k?.toString()?.trim().orEmpty()
                    val m = v as? Map<*, *>
                    val data = m?.get("data")?.toString().orEmpty()
                    val ver = m?.get("v")?.toString().orEmpty()
                    if (key.isNotBlank() && data.isNotBlank() && ver.isNotBlank()) {
                        entries[key] = PublicPhotoPackEntry(
                            data = data,
                            v = ver,
                            w = (m?.get("w") as? Number)?.toInt()?.coerceAtLeast(1) ?: 1,
                            h = (m?.get("h") as? Number)?.toInt()?.coerceAtLeast(1) ?: 1
                        )
                    }
                }
                PublicPhotoPack(
                    storeId = storeId,
                    packId = doc.id,
                    photos = entries,
                    totalBytes = (doc.getLong("totalBytes") ?: 0L).toInt()
                        .takeIf { it > 0 } ?: CatalogPhotoPlanner.estimatePackBytes(entries),
                    updatedAtMs = doc.getLong("updatedAtMs") ?: 0L
                )
            }.sortedBy { it.packId }
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.LIST, packsCol.path))
        }
    }

    private suspend fun savePublicPhotoPack(pack: PublicPhotoPack) {
        val ref = db.collection(CatalogPhotoPlanner.PUBLIC_PHOTOS_COLLECTION)
            .document(pack.storeId)
            .collection(CatalogPhotoPlanner.PUBLIC_PHOTOS_PACKS_SUBCOLLECTION)
            .document(pack.packId)
        val photosPayload = linkedMapOf<String, Any>()
        pack.photos.forEach { (k, entry) ->
            photosPayload[k] = mapOf(
                "data" to entry.data,
                "v" to entry.v,
                "w" to entry.w,
                "h" to entry.h
            )
        }
        val payload = mapOf(
            "storeId" to pack.storeId,
            "packId" to pack.packId,
            "photos" to photosPayload,
            "totalBytes" to pack.totalBytes.coerceAtLeast(0),
            "updatedAtMs" to pack.updatedAtMs.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        ref.set(payload).await()
    }

    private suspend fun deletePublicPhotoPack(storeId: String, packId: String) {
        db.collection(CatalogPhotoPlanner.PUBLIC_PHOTOS_COLLECTION)
            .document(storeId)
            .collection(CatalogPhotoPlanner.PUBLIC_PHOTOS_PACKS_SUBCOLLECTION)
            .document(packId)
            .delete()
            .await()
    }

    private fun buildSingleDocPublicCatalog(
        store: StoreSummary,
        members: List<StoreMember>,
        products: List<KazitaProduct>,
        promotions: List<KazitaPromotion> = emptyList(),
        photoRefsByProductId: Map<String, PublicPhotoRef> = emptyMap(),
        lqipByProductId: Map<String, String> = emptyMap(),
        variantsByProductId: Map<String, List<PublicCatalogVariantItem>> = emptyMap(),
        watermarkEnabled: Boolean = false,
        watermarkMap: Map<String, Any> = emptyMap(),
        publicLogoDataUri: String = "",
        paymentBenefits: List<com.example.data.model.PublicPaymentBenefit> = emptyList(),
        nowMs: Long = System.currentTimeMillis()
    ): Pair<Map<String, Any>, CatalogPublishResult> {
        val cleanName = store.name.trim().ifBlank { "Kazita" }.take(60)
        val cleanCode = store.effectiveStoreCode()
        val ownerWhatsapp = resolveOwnerWhatsappDigits(members)
        val publicSellersMap = buildPublicSellersMap(members)
        val publicSellersModels = publicSellersMap.mapValues { (code, map) ->
            PublicCatalogSellerInfo(
                sellerCode = code,
                sellerId = map["sellerId"]?.toString().orEmpty(),
                name = map["name"]?.toString().orEmpty(),
                waDigits = map["waDigits"]?.toString().orEmpty()
            )
        }

        val activePromos = promotions
            .filter { !it.deleted && it.isCurrentlyValid(nowMs) }
            .sortedBy { it.createdAtMs }
            .take(MAX_PUBLIC_CATALOG_PROMOTIONS)

        val visibleProducts = products.filter { it.active && it.visible && !it.deleted }
        val visibleById = visibleProducts.associateBy { it.id }

        val comboCatalogItems = activePromos
            .filter { it.type == PromotionType.COMBO && it.comboItems.isNotEmpty() }
            .mapNotNull { promo ->
                val matched = promo.comboItems.mapNotNull { ci ->
                    visibleById[ci.productId]?.let { ci to it }
                }
                if (matched.size != promo.comboItems.size) return@mapNotNull null
                val avail = availableComboUnits(promo, matched.map { it.second }).coerceIn(0, 1_000_000)
                val regular = kotlin.math.round(comboRegularPrice(promo, matched.map { it.second }, nowMs))
                val fixedRounded = kotlin.math.round(promo.fixedPrice).coerceAtLeast(0.0)
                val heroProd = matched.firstOrNull {
                    CatalogPhotoPlanner.isPublicHttpsUrl(it.second.photoUrl) || photoRefsByProductId.containsKey(it.second.id)
                }?.second
                val heroHttps = heroProd?.photoUrl?.trim()?.takeIf { CatalogPhotoPlanner.isPublicHttpsUrl(it) }.orEmpty().take(600)
                val heroRef = if (heroHttps.isEmpty()) heroProd?.let { photoRefsByProductId[it.id] } else null
                val heroLqip = if (heroRef != null) heroProd?.let { lqipByProductId[it.id] }.orEmpty() else ""
                PublicCatalogSnapshotItem(
                    id = "combo_${promo.id}",
                    name = promo.name.trim().ifBlank { "Combo" }.take(80),
                    category = "Combos",
                    photoUrl = heroHttps,
                    photoRef = heroRef,
                    lqip = heroLqip,
                    salePrice = fixedRounded,
                    stock = avail,
                    availabilityStatus = if (avail > 0) "DISPONIBLE" else "AGOTADO",
                    visible = true,
                    allowPreOrderWithoutStock = false,
                    originalPrice = if (regular > fixedRounded + 0.005) regular else 0.0,
                    offerLabel = "COMBO",
                    offerEndsAtMs = promo.endsAtMs.coerceAtLeast(0L),
                    isCombo = true,
                    comboPromoId = promo.id,
                    comboComponents = matched.map { (ci, prod) ->
                        PromotionComboItem(
                            productId = prod.id,
                            quantity = ci.quantity.coerceAtLeast(1),
                            productName = ci.productName.ifBlank { prod.name }.take(80)
                        )
                    },
                    promoTag = "COMBO"
                )
            }

        val regularItems = visibleProducts
            .sortedBy { it.name.lowercase() }
            .map { product ->
                val cleanStock = product.stock.coerceIn(0, 1_000_000)
                val normalizedProd = product.copy(stock = cleanStock, inStock = cleanStock > 0)
                val resolvedPrice = normalizedProd.resolveEffectivePrice(nowMs)
                val matchingPromoTag = activePromos
                    .firstOrNull { it.type != PromotionType.COMBO && it.matchesProduct(normalizedProd) }
                    ?.shortBadgeLabel()
                    ?.take(32)
                    .orEmpty()
                val publicHttps = product.photoUrl.trim().takeIf { CatalogPhotoPlanner.isPublicHttpsUrl(it) }.orEmpty().take(600)
                val ref = if (publicHttps.isEmpty()) photoRefsByProductId[product.id] else null
                val lqip = if (ref != null) lqipByProductId[product.id].orEmpty() else ""
                val publicVariants = if (product.hasVariants) {
                    variantsByProductId[product.id].orEmpty().take(MAX_PRODUCT_VARIANTS)
                } else {
                    emptyList()
                }
                PublicCatalogSnapshotItem(
                    id = product.id,
                    name = product.name.trim().ifBlank { "Producto" }.take(80),
                    category = product.category.trim().take(40),
                    description = product.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
                    photoUrl = publicHttps,
                    photoVersion = product.photoVersion.trim().take(24),
                    photoRef = ref,
                    lqip = lqip,
                    salePrice = resolvedPrice.effectivePrice.coerceAtLeast(0.0),
                    stock = cleanStock,
                    availabilityStatus = normalizedProd.publicAvailabilityStatusCode(),
                    visible = true,
                    allowPreOrderWithoutStock = product.allowPreOrderWithoutStock,
                    originalPrice = if (resolvedPrice.hasActiveOffer) resolvedPrice.basePrice else 0.0,
                    offerLabel = if (resolvedPrice.hasActiveOffer) resolvedPrice.activeLabel else "",
                    offerEndsAtMs = if (resolvedPrice.hasActiveOffer) resolvedPrice.endsAtMs else 0L,
                    promoTag = matchingPromoTag,
                    hasVariants = product.hasVariants && publicVariants.isNotEmpty(),
                    variantAttributes = if (product.hasVariants) product.variantAttributes else emptyList(),
                    variants = publicVariants
                )
            }

        val candidateItems = (comboCatalogItems + regularItems).take(MAX_PUBLIC_CATALOG_ITEMS)

        fun buildPayloadWith(itemsList: List<PublicCatalogSnapshotItem>, previousCodes: List<String> = emptyList()): Map<String, Any> = buildMap {
            put("storeId", store.id)
            put("storeCode", cleanCode)
            put("name", cleanName)
            put("active", store.active)
            put("blockedReason", store.blockedReason.trim().take(40))
            put("publicCatalogEnabled", true)
            put("expiresAtMs", store.expiresAtMs.coerceAtLeast(0L))
            put("ownerWhatsapp", ownerWhatsapp)
            put("publicSellers", publicSellersMap)
            put("items", itemsList.map(::buildSingleDocItemMap))
            put("promotions", activePromos.map(::buildSingleDocPromotionMap))
            put("watermarkEnabled", watermarkEnabled)
            if (watermarkMap.isNotEmpty()) {
                put("watermark", watermarkMap)
            }
            if (publicLogoDataUri.isNotBlank()) {
                put("publicLogo", publicLogoDataUri)
            }
            if (paymentBenefits.isNotEmpty()) {
                put(
                    "paymentBenefits",
                    paymentBenefits
                        .take(com.example.data.model.MAX_PAYMENT_BENEFITS_PUBLIC)
                        .map { it.toFirestoreMap() }
                )
            }
            if (previousCodes.isNotEmpty()) {
                put("previousCodes", previousCodes.take(MAX_PREVIOUS_STORE_CODES))
            }
            put("updatedAtMs", nowMs)
            put("updatedAt", FieldValue.serverTimestamp())
        }

        var workingItems = candidateItems
        var payload = buildPayloadWith(workingItems)
        var estimatedBytes = estimateFirestorePayloadBytes(payload)
        var photosStripped = false
        var truncatedItems = false

        if (estimatedBytes > MAX_PUBLIC_CATALOG_SAFE_BYTES) {
            photosStripped = true
            workingItems = workingItems.map { it.copy(photoUrl = "", lqip = "") }
            payload = buildPayloadWith(workingItems)
            estimatedBytes = estimateFirestorePayloadBytes(payload)
        }

        if (estimatedBytes > MAX_PUBLIC_CATALOG_SAFE_BYTES) {
            workingItems = workingItems.map { it.copy(description = "") }
            payload = buildPayloadWith(workingItems)
            estimatedBytes = estimateFirestorePayloadBytes(payload)
        }

        if (estimatedBytes > MAX_PUBLIC_CATALOG_SAFE_BYTES && workingItems.isNotEmpty()) {
            val trimmed = mutableListOf<PublicCatalogSnapshotItem>()
            for (item in workingItems) {
                trimmed.add(item)
                val probeBytes = estimateFirestorePayloadBytes(buildPayloadWith(trimmed))
                if (probeBytes > MAX_PUBLIC_CATALOG_SAFE_BYTES) {
                    trimmed.removeAt(trimmed.lastIndex)
                    truncatedItems = true
                    break
                }
            }
            workingItems = trimmed
            payload = buildPayloadWith(workingItems)
            estimatedBytes = estimateFirestorePayloadBytes(payload)
        }

        val warning = when {
            truncatedItems -> "El catálogo superaba ~900 KB; se publicaron ${workingItems.size} productos sin fotos para respetar el límite."
            photosStripped -> "El catálogo superaba ~900 KB; se omitieron enlaces de fotos para publicarlo en un único documento."
            else -> null
        }

        val snapshot = PublicCatalogSnapshot(
            storeId = store.id,
            storeCode = cleanCode,
            name = cleanName,
            active = store.active,
            publicCatalogEnabled = true,
            expiresAtMs = store.expiresAtMs.coerceAtLeast(0L),
            ownerWhatsapp = ownerWhatsapp,
            publicSellers = publicSellersModels,
            items = workingItems,
            promotions = activePromos,
            watermarkEnabled = watermarkEnabled,
            publicLogo = publicLogoDataUri,
            watermark = watermarkMap,
            paymentBenefits = paymentBenefits.take(com.example.data.model.MAX_PAYMENT_BENEFITS_PUBLIC),
            updatedAtMs = nowMs,
            isFromLegacySubcollection = false
        )

        return payload to CatalogPublishResult(
            snapshot = snapshot,
            estimatedBytes = estimatedBytes,
            photosStripped = photosStripped,
            truncatedItems = truncatedItems,
            warningMessage = warning
        )
    }

    suspend fun publishPublicCatalogSnapshot(
        store: StoreSummary,
        members: List<StoreMember>,
        products: List<KazitaProduct>,
        promotions: List<KazitaPromotion> = emptyList(),
        context: Context? = null,
        existingSnapshot: PublicCatalogSnapshot? = null,
        reducedQuality: Boolean = false,
        watermarkEnabled: Boolean = false,
        brandingConfig: com.example.data.model.StoreBrandingConfig? = null,
        paymentBenefits: List<com.example.data.model.PublicPaymentBenefit> = emptyList(),
        forceReencodeAll: Boolean = false,
        batchLimit: Int? = null,
        resumeStartIndex: Int = 0,
        onPhotoProgress: ((processed: Int, total: Int, failed: Int) -> Unit)? = null
    ): Result<CatalogPublishResult> {
        val storeRef = db.collection("stores").document(store.id)
        val pubRef = db.collection("public_catalog").document(store.id)
        return try {
            requireUserId()
            val resolvedMembers = if (members.isNotEmpty()) {
                members
            } else {
                runCatching {
                    storeRef.collection("members").get().await()
                        .toObjects(StoreMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { m -> m.copy(name = sanitizeMemberDisplayName(m.name, fallback = m.email.substringBefore("@"))) }
                }.getOrDefault(emptyList())
            }
            val nowMs = System.currentTimeMillis()

            // Planificación incremental de fotos locales/no públicas en public_photos/{storeId}/packs
            val existingPacks = runCatching { fetchPublicPhotoPacks(store.id).getOrDefault(emptyList()) }
                .getOrDefault(emptyList())
            val existingPackEntryByProdId = hashMapOf<String, PublicPhotoPackEntry>()
            existingPacks.forEach { pack ->
                pack.photos.forEach { (k, v) -> existingPackEntryByProdId[k] = v }
            }
            val existingLqipByProdId = existingSnapshot?.items
                ?.mapNotNull { item -> item.lqip.takeIf { it.isNotBlank() }?.let { item.id to it } }
                ?.toMap()
                .orEmpty()
                .toMutableMap()

            val localCandidates = products
                .filter { it.active && it.visible && CatalogPhotoPlanner.isLocalOrNonPublicPhoto(it.photoUrl) }
                .sortedBy { it.id }
            val newlyEncoded = linkedMapOf<String, EncodedCatalogPhoto>()
            var failedPhotoCount = 0

            if (context != null && localCandidates.isNotEmpty()) {
                val slice = if (batchLimit != null && batchLimit > 0) {
                    localCandidates.drop(resumeStartIndex.coerceAtLeast(0)).take(batchLimit)
                } else {
                    localCandidates
                }
                var processed = resumeStartIndex.coerceAtLeast(0)
                withContext(Dispatchers.IO) {
                    for (prod in slice) {
                        val srcHash = CatalogPhotoPlanner.computeSourceVersion("${prod.photoUrl}|${prod.photoVersion}")
                        val cachedMeta = CatalogPhotoProcessor.readCachedMeta(context, store.id, prod.id)
                        val existingEntry = existingPackEntryByProdId[prod.id]
                        val alreadyUpToDate = !forceReencodeAll &&
                            cachedMeta != null &&
                            cachedMeta.sourceHash == srcHash &&
                            cachedMeta.reducedQuality == reducedQuality &&
                            existingEntry != null &&
                            existingEntry.v == cachedMeta.v
                        if (alreadyUpToDate && cachedMeta != null) {
                            if (cachedMeta.lqip.isNotBlank()) {
                                existingLqipByProdId[prod.id] = cachedMeta.lqip
                            }
                            processed++
                            onPhotoProgress?.invoke(processed, localCandidates.size, failedPhotoCount)
                            continue
                        }
                        val encoded = CatalogPhotoProcessor.encodeThumbnailAndLqip(
                            context = context,
                            source = prod.photoUrl,
                            reducedQuality = reducedQuality
                        )
                        if (encoded != null && encoded.dataUri.length <= CatalogPhotoPlanner.MAX_PHOTO_DATA_URI_CHARS) {
                            newlyEncoded[prod.id] = encoded
                            CatalogPhotoProcessor.writeCachedMeta(
                                context,
                                store.id,
                                prod.id,
                                CatalogPhotoProcessor.CachedPhotoMeta(
                                    sourceHash = srcHash,
                                    v = encoded.v,
                                    lqip = encoded.lqipDataUri,
                                    reducedQuality = reducedQuality
                                )
                            )
                        } else {
                            failedPhotoCount++
                        }
                        processed++
                        onPhotoProgress?.invoke(processed, localCandidates.size, failedPhotoCount)
                    }
                }
            }

            val packPlan = CatalogPhotoPlanner.planPacks(
                storeId = store.id,
                existingPacks = existingPacks,
                currentProducts = products,
                newlyEncoded = newlyEncoded,
                existingLqipByProductId = existingLqipByProdId,
                nowMs = nowMs
            )

            // Escribe SOLO paquetes modificados y borra los que quedaron vacíos
            for (pack in packPlan.packsToWrite) {
                savePublicPhotoPack(pack)
            }
            for (emptyPackId in packPlan.packIdsToDelete) {
                runCatching { deletePublicPhotoPack(store.id, emptyPackId) }
            }
            // Limpia caché local de productos removidos
            if (context != null) {
                val activeLocalIds = localCandidates.map { it.id }.toSet()
                existingPackEntryByProdId.keys
                    .filter { it !in activeLocalIds }
                    .forEach { CatalogPhotoProcessor.removeCachedMeta(context, store.id, it) }
            }

            val existingSnap = runCatching { pubRef.get().await() }.getOrNull()
            val existingPublicLogo = existingSnap?.getString("publicLogo").orEmpty()
            val effectiveBranding = brandingConfig?.takeIf { it.applyToWebCatalog }
            val resolvedWatermarkMap = effectiveBranding?.toWebWatermarkMap().orEmpty()
            val resolvedWatermarkEnabled = if (effectiveBranding != null) {
                effectiveBranding.applyToWebCatalog && effectiveBranding.mode != com.example.data.model.BrandingMode.NONE
            } else {
                watermarkEnabled
            }
            val computedPublicLogo = if (context != null && effectiveBranding != null &&
                (effectiveBranding.mode == com.example.data.model.BrandingMode.LOGO ||
                    effectiveBranding.mode == com.example.data.model.BrandingMode.LOGO_AND_NAME)
            ) {
                val logoUri = effectiveBranding.resolveWatermarkLogoUri(store.customLogoUri)
                if (logoUri.isNotBlank()) {
                    val raw = com.example.util.LogoBrandingProcessor.loadRawLogoSafely(context, logoUri, 512)
                    if (raw != null) {
                        val processed = com.example.util.LogoBrandingProcessor.processLogoBitmap(raw.first, raw.second, effectiveBranding)
                        val encoded = com.example.util.LogoBrandingProcessor.encodePublicLogoDataUri(processed.bitmap)
                        encoded.ifBlank { existingPublicLogo }
                    } else existingPublicLogo
                } else existingPublicLogo
            } else {
                existingPublicLogo
            }

            // Publicación incremental de variantes: solo lee subcolección de productos modificados desde la última publicación
            val existingItemsById = existingSnapshot?.items?.associateBy { it.id }.orEmpty()
            val lastPublishedMs = existingSnapshot?.updatedAtMs ?: 0L
            val publicVariantsByProductId = linkedMapOf<String, List<PublicCatalogVariantItem>>()
            products.filter { it.active && it.visible && !it.deleted && it.hasVariants }.forEach { prod ->
                val prevItem = existingItemsById[prod.id]
                val unchangedSincePublish = prevItem != null &&
                    prevItem.variants.isNotEmpty() &&
                    lastPublishedMs > 0L &&
                    prod.updatedAtMs <= lastPublishedMs
                if (unchangedSincePublish && prevItem != null) {
                    publicVariantsByProductId[prod.id] = prevItem.variants.take(MAX_PRODUCT_VARIANTS)
                } else {
                    val fetched = fetchProductVariants(
                        storeId = store.id,
                        productId = prod.id,
                        includeDeleted = false,
                        includePrivateCost = false
                    ).getOrDefault(emptyList())
                    val mapped = fetched.filter { !it.deleted && it.visible }
                        .take(MAX_PRODUCT_VARIANTS)
                        .map { v ->
                            PublicCatalogVariantItem(
                                id = v.id,
                                attrs = v.attrs,
                                label = v.resolvedLabel(prod.variantAttributes.map { it.name }),
                                stock = v.stock.coerceAtLeast(0),
                                priceOverride = v.priceOverride?.takeIf { it > 0.0 },
                                photoUrl = v.photoUrl.trim().takeIf { CatalogPhotoPlanner.isPublicHttpsUrl(it) }.orEmpty()
                            )
                        }
                    if (mapped.isNotEmpty()) {
                        publicVariantsByProductId[prod.id] = mapped
                    } else if (prevItem != null && prevItem.variants.isNotEmpty()) {
                        publicVariantsByProductId[prod.id] = prevItem.variants.take(MAX_PRODUCT_VARIANTS)
                    }
                }
            }

            val (basePayload, basePublishResult) = buildSingleDocPublicCatalog(
                store = store,
                members = resolvedMembers,
                products = products,
                promotions = promotions,
                photoRefsByProductId = packPlan.photoRefsByProductId,
                lqipByProductId = packPlan.lqipByProductId,
                variantsByProductId = publicVariantsByProductId,
                watermarkEnabled = resolvedWatermarkEnabled,
                watermarkMap = resolvedWatermarkMap,
                publicLogoDataUri = "",
                paymentBenefits = paymentBenefits,
                nowMs = nowMs
            )
            val safePublicLogo = com.example.data.model.shouldEmbedPublicLogoInCatalog(
                currentCatalogBytesWithoutLogo = estimateFirestorePayloadBytes(basePayload),
                publicLogoDataUri = computedPublicLogo,
                existingPublicLogo = existingPublicLogo
            )
            val (payload, publishResult) = if (safePublicLogo.isNotBlank()) {
                buildSingleDocPublicCatalog(
                    store = store,
                    members = resolvedMembers,
                    products = products,
                    promotions = promotions,
                    photoRefsByProductId = packPlan.photoRefsByProductId,
                    lqipByProductId = packPlan.lqipByProductId,
                    variantsByProductId = publicVariantsByProductId,
                    watermarkEnabled = resolvedWatermarkEnabled,
                    watermarkMap = resolvedWatermarkMap,
                    publicLogoDataUri = safePublicLogo,
                    paymentBenefits = paymentBenefits,
                    nowMs = nowMs
                )
            } else {
                basePayload to basePublishResult
            }
            val existingPrevCodes = runCatching {
                val oldStoredCode = existingSnap?.getString("storeCode").orEmpty()
                val rawPrev = (existingSnap?.get("previousCodes") as? List<*>)
                    ?.mapNotNull { it?.toString()?.trim()?.uppercase()?.takeIf { s -> s.length >= 4 } }
                    .orEmpty()
                appendPreviousStoreCode(rawPrev, oldStoredCode, store.effectiveStoreCode())
            }.getOrDefault(emptyList())
            val finalPayload = if (existingPrevCodes.isNotEmpty()) {
                payload.toMutableMap().apply { put("previousCodes", existingPrevCodes) }
            } else {
                payload
            }
            pubRef.set(finalPayload).await()
            val quotaWarning = if (packPlan.quota.needsWarning) {
                val mb = String.format(java.util.Locale.ROOT, "%.1f", packPlan.quota.totalPackBytes / (1024.0 * 1024.0))
                "Ojo: ${packPlan.quota.totalLocalPhotos} fotos ($mb MB). Podés reducir la calidad desde Ajustes."
            } else null
            val mergedWarning = listOfNotNull(
                publishResult.warningMessage,
                quotaWarning,
                if (failedPhotoCount > 0) "$failedPhotoCount foto(s) no se pudieron leer en este teléfono." else null
            ).joinToString(" ").ifBlank { null }
            Result.success(
                publishResult.copy(
                    snapshot = publishResult.snapshot.copy(previousCodes = existingPrevCodes),
                    warningMessage = mergedWarning,
                    photoPacksWritten = packPlan.packsToWrite.size,
                    photoPacksDeleted = packPlan.packIdsToDelete.size,
                    photosRegenerated = packPlan.regeneratedCount,
                    photosReused = packPlan.reusedCount,
                    totalPhotoBytes = packPlan.quota.totalPackBytes,
                    quotaExceeded = packPlan.quota.needsWarning
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.WRITE, pubRef.path))
        }
    }

    suspend fun fetchPublicCatalogSnapshot(storeId: String): Result<PublicCatalogSnapshot?> {
        val pubRef = db.collection("public_catalog").document(storeId)
        return try {
            requireUserId()
            val snap = pubRef.get().await()
            if (!snap.exists()) {
                return Result.success(null)
            }
            val sellersRaw = snap.get("publicSellers") as? Map<*, *>
            val sellers = linkedMapOf<String, PublicCatalogSellerInfo>()
            sellersRaw?.forEach { (k, v) ->
                val code = k?.toString()?.trim()?.uppercase().orEmpty()
                val m = v as? Map<*, *>
                if (code.isNotBlank() && m != null) {
                    sellers[code] = PublicCatalogSellerInfo(
                        sellerCode = code,
                        sellerId = m["sellerId"]?.toString().orEmpty(),
                        name = m["name"]?.toString().orEmpty(),
                        waDigits = m["waDigits"]?.toString().orEmpty()
                    )
                }
            }

            val parsedPromos = (snap.get("promotions") as? List<*>)?.mapNotNull { entry ->
                val pm = entry as? Map<*, *> ?: return@mapNotNull null
                val pid = pm["id"]?.toString()?.trim().orEmpty()
                val pname = pm["name"]?.toString()?.trim().orEmpty()
                if (pid.isBlank() || pname.isBlank()) return@mapNotNull null
                val comboRaw = (pm["comboItems"] as? List<*>)?.mapNotNull { ce ->
                    val cm = ce as? Map<*, *> ?: return@mapNotNull null
                    val cid = cm["productId"]?.toString()?.trim().orEmpty()
                    if (cid.isBlank()) return@mapNotNull null
                    PromotionComboItem(
                        productId = cid,
                        quantity = (cm["quantity"] as? Number)?.toInt()?.coerceAtLeast(1) ?: 1,
                        productName = cm["productName"]?.toString().orEmpty()
                    )
                }.orEmpty()
                val prodIds = (pm["productIds"] as? List<*>)
                    ?.mapNotNull { it?.toString()?.trim()?.takeIf { s -> s.isNotBlank() } }
                    .orEmpty()
                KazitaPromotion(
                    id = pid,
                    storeId = storeId,
                    name = pname,
                    typeRaw = PromotionType.fromRaw(pm["typeRaw"]?.toString()).name,
                    scopeRaw = PromotionScope.fromRaw(pm["scopeRaw"]?.toString()).name,
                    productIds = prodIds,
                    category = pm["category"]?.toString().orEmpty(),
                    comboItems = comboRaw,
                    buyQuantity = (pm["buyQuantity"] as? Number)?.toInt() ?: 2,
                    payQuantity = (pm["payQuantity"] as? Number)?.toInt() ?: 1,
                    fixedPrice = (pm["fixedPrice"] as? Number)?.toDouble() ?: 0.0,
                    secondUnitDiscountPercent = (pm["secondUnitDiscountPercent"] as? Number)?.toDouble() ?: 50.0,
                    active = true,
                    startsAtMs = (pm["startsAtMs"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
                    endsAtMs = (pm["endsAtMs"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
                    maxUses = (pm["maxUses"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                    usedCount = (pm["usedCount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                    allowDiscountCode = (pm["allowDiscountCode"] as? Boolean) ?: false
                )
            }.orEmpty()

            val hasItemsArray = snap.contains("items")
            val parsedItems: List<PublicCatalogSnapshotItem>
            var isLegacy = false
            if (hasItemsArray) {
                val rawList = snap.get("items") as? List<*> ?: emptyList<Any>()
                parsedItems = rawList.mapNotNull { entry ->
                    val m = entry as? Map<*, *> ?: return@mapNotNull null
                    val id = m["id"]?.toString().orEmpty()
                    val name = m["name"]?.toString().orEmpty()
                    if (id.isBlank() || name.isBlank()) return@mapNotNull null
                    val stockVal = (m["stock"] as? Number)?.toInt() ?: 0
                    val priceVal = (m["salePrice"] as? Number)?.toDouble() ?: 0.0
                    val visibleVal = (m["visible"] as? Boolean) ?: true
                    val allowPreOrderVal = (m["allowPreOrderWithoutStock"] as? Boolean) ?: false
                    val comboComps = (m["comboComponents"] as? List<*>)?.mapNotNull { ce ->
                        val cm = ce as? Map<*, *> ?: return@mapNotNull null
                        val cid = cm["productId"]?.toString()?.trim().orEmpty()
                        if (cid.isBlank()) return@mapNotNull null
                        PromotionComboItem(
                            productId = cid,
                            quantity = (cm["quantity"] as? Number)?.toInt()?.coerceAtLeast(1) ?: 1,
                            productName = cm["productName"]?.toString().orEmpty()
                        )
                    }.orEmpty()
                    val rawPhotoRef = m["photoRef"] as? Map<*, *>
                    val parsedPhotoRef = rawPhotoRef?.let { rm ->
                        val pk = rm["pack"]?.toString()?.trim().orEmpty()
                        val ky = rm["key"]?.toString()?.trim().orEmpty()
                        val vv = rm["v"]?.toString()?.trim().orEmpty()
                        if (pk.isNotBlank() && ky.isNotBlank() && vv.isNotBlank()) PublicPhotoRef(pk, ky, vv) else null
                    }
                    val parsedVariantAttrs = (m["variantAttributes"] as? List<*>)?.mapNotNull { entryAttr ->
                        val am = entryAttr as? Map<*, *> ?: return@mapNotNull null
                        val aname = am["name"]?.toString()?.trim().orEmpty()
                        val avals = (am["values"] as? List<*>)?.mapNotNull { it?.toString()?.trim()?.takeIf { s -> s.isNotEmpty() } }.orEmpty()
                        if (aname.isNotEmpty() && avals.isNotEmpty()) VariantAttributeDef(aname, avals) else null
                    }.orEmpty()
                    val parsedVariants = (m["variants"] as? List<*>)?.mapNotNull { entryVar ->
                        val vm = entryVar as? Map<*, *> ?: return@mapNotNull null
                        ProductVariantMath.parsePublicVariantMap(vm)
                    }.orEmpty()
                    PublicCatalogSnapshotItem(
                        id = id,
                        name = name,
                        category = m["category"]?.toString()?.ifBlank { "General" } ?: "General",
                        description = m["description"]?.toString()?.trim()?.take(MAX_PRODUCT_DESCRIPTION_CHARS).orEmpty(),
                        photoUrl = m["photoUrl"]?.toString().orEmpty(),
                        photoVersion = m["photoVersion"]?.toString()?.trim()?.take(24).orEmpty(),
                        photoRef = parsedPhotoRef,
                        lqip = m["lqip"]?.toString().orEmpty(),
                        salePrice = priceVal.coerceAtLeast(0.0),
                        stock = stockVal.coerceAtLeast(0),
                        availabilityStatus = m["availabilityStatus"]?.toString()
                            ?.ifBlank { if (stockVal > 0) "DISPONIBLE" else "AGOTADO" }
                            ?: if (stockVal > 0) "DISPONIBLE" else "AGOTADO",
                        visible = visibleVal,
                        allowPreOrderWithoutStock = allowPreOrderVal,
                        originalPrice = (m["originalPrice"] as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0,
                        offerLabel = m["offerLabel"]?.toString().orEmpty(),
                        offerEndsAtMs = (m["offerEndsAtMs"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
                        isCombo = (m["isCombo"] as? Boolean) ?: false,
                        comboPromoId = m["comboPromoId"]?.toString().orEmpty(),
                        comboComponents = comboComps,
                        promoTag = m["promoTag"]?.toString().orEmpty(),
                        hasVariants = (m["hasVariants"] as? Boolean) == true && parsedVariants.isNotEmpty(),
                        variantAttributes = parsedVariantAttrs,
                        variants = parsedVariants
                    )
                }
            } else {
                // Compatibilidad de lectura para catálogos publicados con la estructura legada en /items
                isLegacy = true
                val legacyDocs = runCatching { pubRef.collection("items").get().await().documents }
                    .getOrDefault(emptyList())
                parsedItems = legacyDocs.mapNotNull { doc ->
                    if (doc.getBoolean("visible") == false) return@mapNotNull null
                    val name = doc.getString("name").orEmpty()
                    if (name.isBlank()) return@mapNotNull null
                    val stockVal = (doc.getLong("stock") ?: 0L).toInt().coerceAtLeast(0)
                    PublicCatalogSnapshotItem(
                        id = doc.id,
                        name = name,
                        category = doc.getString("category")?.ifBlank { "General" } ?: "General",
                        description = doc.getString("description")?.trim()?.take(MAX_PRODUCT_DESCRIPTION_CHARS).orEmpty(),
                        photoUrl = doc.getString("photoUrl").orEmpty(),
                        photoVersion = doc.getString("photoVersion")?.trim()?.take(24).orEmpty(),
                        salePrice = (doc.getDouble("salePrice") ?: 0.0).coerceAtLeast(0.0),
                        stock = stockVal,
                        availabilityStatus = doc.getString("availabilityStatus")
                            ?.ifBlank { if (stockVal > 0) "DISPONIBLE" else "AGOTADO" }
                            ?: if (stockVal > 0) "DISPONIBLE" else "AGOTADO",
                        visible = true,
                        allowPreOrderWithoutStock = doc.getBoolean("allowPreOrderWithoutStock") ?: false
                    )
                }.sortedBy { it.name.lowercase() }
            }

            Result.success(
                PublicCatalogSnapshot(
                    storeId = snap.getString("storeId").orEmpty().ifBlank { storeId },
                    storeCode = snap.getString("storeCode").orEmpty(),
                    name = snap.getString("name").orEmpty(),
                    active = snap.getBoolean("active") ?: true,
                    publicCatalogEnabled = snap.getBoolean("publicCatalogEnabled") ?: true,
                    expiresAtMs = snap.getLong("expiresAtMs") ?: 0L,
                    ownerWhatsapp = snap.getString("ownerWhatsapp").orEmpty(),
                    publicSellers = sellers,
                    items = parsedItems,
                    promotions = parsedPromos,
                    previousCodes = (snap.get("previousCodes") as? List<*>)
                        ?.mapNotNull { it?.toString()?.trim()?.uppercase()?.takeIf { s -> s.length >= 4 } }
                        ?.take(MAX_PREVIOUS_STORE_CODES)
                        .orEmpty(),
                    watermarkEnabled = snap.getBoolean("watermarkEnabled") ?: false,
                    publicLogo = snap.getString("publicLogo").orEmpty(),
                    watermark = (snap.get("watermark") as? Map<*, *>)?.entries
                        ?.associate { (k, v) -> k.toString() to v }
                        .orEmpty(),
                    paymentBenefits = (snap.get("paymentBenefits") as? List<*>)
                        ?.mapNotNull { com.example.data.model.PublicPaymentBenefit.fromFirestoreMap(it) }
                        ?.take(com.example.data.model.MAX_PAYMENT_BENEFITS_PUBLIC)
                        .orEmpty(),
                    updatedAtMs = snap.getLong("updatedAtMs") ?: 0L,
                    isFromLegacySubcollection = isLegacy
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateStoreName(
        storeId: String,
        name: String
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        val cleanName = name.trim().take(60)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("El nombre debe tener al menos 2 caracteres."))
        }
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "name" to cleanName,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    suspend fun updateStoreLogo(
        storeId: String,
        logoPresetId: String,
        customLogoUri: String
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "logoPresetId" to logoPresetId.take(40),
                    "customLogoUri" to customLogoUri.take(500),
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    suspend fun updateStorePaletteAndColors(
        storeId: String,
        paletteId: String,
        primaryColorHex: Long,
        accentColorHex: Long,
        useLogoColors: Boolean
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "paletteId" to paletteId.take(40),
                    "primaryColorHex" to primaryColorHex,
                    "accentColorHex" to accentColorHex,
                    "useLogoColors" to useLogoColors,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    suspend fun updateStoreKazitaBrandHidden(
        storeId: String,
        hidden: Boolean
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "kazitaBrandHidden" to hidden,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    suspend fun updateStoreReturnSettings(
        storeId: String,
        sellersCanRegisterReturns: Boolean,
        returnWindowDays: Int
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "sellersCanRegisterReturns" to sellersCanRegisterReturns,
                    "returnWindowDays" to returnWindowDays.coerceIn(1, 365),
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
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

            val cleanOwners = updatedStore.ownerEmails.map { normalizeGoogleEmail(it) }.filter { it.isNotBlank() }.distinct()
            val cleanAdmins = updatedStore.adminEmails.map { normalizeGoogleEmail(it) }.filter { it.isNotBlank() }.distinct()
            val cleanSellers = updatedStore.sellerEmails.map { normalizeGoogleEmail(it) }.filter { it.isNotBlank() }.distinct()
            val cleanAllMembers = (cleanOwners + cleanAdmins + cleanSellers + updatedStore.memberEmails.map { normalizeGoogleEmail(it) })
                .filter { it.isNotBlank() }
                .distinct()

            val batch = db.batch()
            val storeUpdatePayload: Map<String, Any> = if (callerIsOwner) {
                val base = mutableMapOf<String, Any>(
                    "adminEmails" to cleanAdmins,
                    "sellerEmails" to cleanSellers,
                    "memberEmails" to cleanAllMembers,
                    "currentAdminsCount" to cleanAdmins.size,
                    "currentSellersCount" to cleanSellers.size,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (ownerClaimOp != OwnerClaimOp.NONE || member.role == StoreMemberRole.OWNER) {
                    base["ownerEmails"] = cleanOwners
                    base["currentOwnersCount"] = cleanOwners.size
                }
                base
            } else {
                mapOf(
                    "sellerEmails" to cleanSellers,
                    "memberEmails" to cleanAllMembers,
                    "currentSellersCount" to cleanSellers.size,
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
                        "name" to sanitizeMemberDisplayName(member.name, fallback = cleanEmail.substringBefore("@")).take(60),
                        "email" to cleanEmail.take(120),
                        "roleRaw" to member.role.name,
                        "whatsappPhone" to sanitizeWhatsappNumber(member.whatsappPhone).take(20),
                        "showContactInCatalog" to member.showContactInCatalog,
                        "hideProfitInUi" to member.hideProfitInUi,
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
                        "name" to sanitizeMemberDisplayName(member.name, fallback = cleanEmail.substringBefore("@")).take(60),
                        "roleRaw" to member.role.name,
                        "whatsappPhone" to sanitizeWhatsappNumber(member.whatsappPhone).take(20),
                        "showContactInCatalog" to member.showContactInCatalog,
                        "hideProfitInUi" to member.hideProfitInUi,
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
            Result.failure(wrapFirestoreFailure(e, OperationType.WRITE, "${memberRef.path};${storeRef.path}"))
        }
    }

    suspend fun addOwnerWithQuota(storeId: String, member: StoreMember): Result<StoreMember> =
        addOwnerWithQuotaTransaction(storeId = storeId, member = member)

    suspend fun addAdminWithQuota(storeId: String, member: StoreMember): Result<StoreMember> =
        addMemberWithQuotaTransaction(storeId = storeId, member = member, expectedRole = StoreMemberRole.ADMIN)

    suspend fun addSellerWithQuota(storeId: String, member: StoreMember): Result<StoreMember> =
        addMemberWithQuotaTransaction(storeId = storeId, member = member, expectedRole = StoreMemberRole.SELLER)

    suspend fun removeOwnerWithQuota(
        storeId: String,
        memberId: String,
        replacementPrimaryEmail: String? = null,
        replacementPrimaryName: String = "",
        replacementPrimaryUid: String = "",
        targetEmailFallback: String = ""
    ): Result<StoreSummary> =
        removeOwnerWithQuotaTransaction(
            storeId = storeId,
            memberId = memberId,
            replacementPrimaryEmail = replacementPrimaryEmail,
            replacementPrimaryName = replacementPrimaryName,
            replacementPrimaryUid = replacementPrimaryUid,
            targetEmailFallback = targetEmailFallback
        )

    suspend fun removeAdminWithQuota(storeId: String, memberId: String): Result<Unit> =
        removeMemberWithQuotaTransaction(storeId = storeId, memberId = memberId, expectedRole = StoreMemberRole.ADMIN)

    suspend fun removeSellerWithQuota(storeId: String, memberId: String): Result<Unit> =
        removeMemberWithQuotaTransaction(storeId = storeId, memberId = memberId, expectedRole = StoreMemberRole.SELLER)

    suspend fun addOwnerWithQuotaTransaction(
        storeId: String,
        member: StoreMember
    ): Result<StoreMember> {
        val storeRef = db.collection("stores").document(storeId)
        val cleanEmail = normalizeGoogleEmail(member.email)
        if (!isValidGoogleEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Escribí un correo Google válido sin espacios (ej: nombre@gmail.com)."))
        }
        val effectiveSellerCode = member.effectiveSellerCode().ifBlank { generateRandomCode(7) }.take(16)
        val memberId = member.id.ifBlank { "mem_${UUID.randomUUID().toString().take(8)}" }
        val memberRef = storeRef.collection("members").document(memberId)
        val claimRef = db.collection("owner_claims").document(emailToClaimDocId(cleanEmail))
        var activeStep = "Leer tienda y bloqueo ($cleanEmail)"
        var activeOp = OperationType.GET
        var activePath = "${storeRef.path};${claimRef.path}"

        return try {
            requireUserId()
            val savedMember = db.runTransaction { tx ->
                activeStep = "Leer tienda"
                activeOp = OperationType.GET
                activePath = storeRef.path
                val storeSnap = tx.get(storeRef)
                if (!storeSnap.exists()) {
                    throw IllegalStateException("La tienda $storeId no existe (ruta: ${storeRef.path}).")
                }

                activeStep = "Verificar bloqueo owner_claims"
                activePath = claimRef.path
                val claimSnap = tx.get(claimRef)

                val rawCode = storeSnap.getString("storeCode").orEmpty()
                val effectiveCode = StoreSummary(id = storeId, storeCode = rawCode).effectiveStoreCode()
                val codeRef = if (effectiveCode.length >= 4) db.collection("store_codes").document(effectiveCode) else null
                val codeSnap = if (codeRef != null) {
                    activeStep = "Leer store_codes"
                    activePath = codeRef.path
                    tx.get(codeRef)
                } else null

                if (storeSnap.getBoolean("active") == false) {
                    throw IllegalStateException("Esta tienda está desactivada. Hablá con el administrador.")
                }
                val expiresAtMs = storeSnap.getLong("expiresAtMs") ?: 0L
                val nowMs = System.currentTimeMillis()
                if (expiresAtMs > 0L && expiresAtMs <= nowMs) {
                    throw IllegalStateException("Esta tienda está vencida. Hablá con el administrador para renovar el plan.")
                }

                val primaryOwnerEmail = storeSnap.getString("ownerEmail")?.let(::normalizeGoogleEmail).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val ownerEmails = ((storeSnap.get("ownerEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                @Suppress("UNCHECKED_CAST")
                val adminEmails = ((storeSnap.get("adminEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                @Suppress("UNCHECKED_CAST")
                val sellerEmails = ((storeSnap.get("sellerEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()

                val baseOwners = (ownerEmails + listOf(primaryOwnerEmail))
                    .filter { it.isNotBlank() }
                    .distinct()
                val maxOwners = (storeSnap.getLong("maxOwners") ?: 2L).toInt().coerceAtLeast(1)
                val currentOwners = baseOwners.size
                if (currentOwners >= maxOwners) {
                    throw IllegalStateException("Cupo lleno: Dueños ($currentOwners de $maxOwners).")
                }

                if (cleanEmail == primaryOwnerEmail || cleanEmail in baseOwners || cleanEmail in adminEmails || cleanEmail in sellerEmails) {
                    throw IllegalStateException("El correo $cleanEmail ya forma parte del equipo de la tienda.")
                }

                if (claimSnap.exists()) {
                    val existingClaimStoreId = claimSnap.getString("storeId").orEmpty()
                    if (existingClaimStoreId.isNotBlank() && existingClaimStoreId != storeId) {
                        throw IllegalStateException("El correo $cleanEmail ya es dueño de otra tienda ($existingClaimStoreId). Un dueño solo pertenece a una tienda.")
                    }
                }

                val nextOwners = (baseOwners + cleanEmail).distinct()
                val nextMembers = (nextOwners + adminEmails + sellerEmails).distinct()
                val normalizedMember = member.copy(
                    id = memberId,
                    storeId = storeId,
                    email = cleanEmail.take(120),
                    name = sanitizeMemberDisplayName(member.name, fallback = cleanEmail.substringBefore("@")).take(60),
                    roleRaw = StoreMemberRole.OWNER.name,
                    whatsappPhone = sanitizeWhatsappNumber(member.whatsappPhone).take(20),
                    sellerCode = effectiveSellerCode,
                    catalogCode = member.catalogCode.ifBlank { effectiveSellerCode }.trim().take(30),
                    active = true,
                    enabled = true
                )

                activeStep = "Crear miembro dueño"
                activeOp = OperationType.CREATE
                activePath = memberRef.path
                tx.set(
                    memberRef,
                    mapOf(
                        "storeId" to storeId,
                        "uid" to normalizedMember.uid.take(128),
                        "name" to normalizedMember.name,
                        "email" to normalizedMember.email,
                        "roleRaw" to StoreMemberRole.OWNER.name,
                        "whatsappPhone" to normalizedMember.whatsappPhone,
                        "showContactInCatalog" to normalizedMember.showContactInCatalog,
                        "hideProfitInUi" to normalizedMember.hideProfitInUi,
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

                activeStep = "Actualizar ownerEmails y cupo en tienda"
                activeOp = OperationType.UPDATE
                activePath = storeRef.path
                tx.update(
                    storeRef,
                    mapOf(
                        "ownerEmails" to nextOwners,
                        "memberEmails" to nextMembers,
                        "currentOwnersCount" to nextOwners.size,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                activeStep = "Registrar owner_claims"
                activePath = claimRef.path
                if (claimSnap.exists()) {
                    activeOp = OperationType.UPDATE
                    tx.update(claimRef, mapOf("updatedAt" to FieldValue.serverTimestamp()))
                } else {
                    activeOp = OperationType.CREATE
                    tx.set(
                        claimRef,
                        mapOf(
                            "email" to cleanEmail,
                            "storeId" to storeId,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (codeRef != null && codeSnap != null && codeSnap.exists()) {
                    activeStep = "Sincronizar store_codes"
                    activeOp = OperationType.UPDATE
                    activePath = codeRef.path
                    tx.update(
                        codeRef,
                        mapOf(
                            "ownerEmails" to nextOwners,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                normalizedMember
            }.await()
            Result.success(savedMember)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val wrapped = wrapFirestoreFailure(e, activeOp, activePath)
            Result.failure(KazitaFirestoreWriteException("Falló '$activeStep': ${wrapped.message}", e))
        }
    }

    suspend fun removeOwnerWithQuotaTransaction(
        storeId: String,
        memberId: String,
        replacementPrimaryEmail: String? = null,
        replacementPrimaryName: String = "",
        replacementPrimaryUid: String = "",
        targetEmailFallback: String = ""
    ): Result<StoreSummary> {
        val storeRef = db.collection("stores").document(storeId)
        val cleanMemberId = memberId.trim()
        val memberRef = cleanMemberId.takeIf { it.isNotBlank() }?.let { storeRef.collection("members").document(it) }
        var activeStep = "Leer tienda y miembro dueño"
        var activeOp = OperationType.GET
        var activePath = memberRef?.path ?: storeRef.path

        return try {
            requireUserId()
            val updatedStore = db.runTransaction { tx ->
                activeStep = "Leer tienda"
                activePath = storeRef.path
                val storeSnap = tx.get(storeRef)
                if (!storeSnap.exists()) {
                    throw IllegalStateException("La tienda $storeId no existe (ruta: ${storeRef.path}).")
                }

                val memberSnap = if (memberRef != null) {
                    activeStep = "Leer miembro dueño"
                    activePath = memberRef.path
                    tx.get(memberRef)
                } else null

                if (memberRef != null && (memberSnap == null || !memberSnap.exists())) {
                    throw IllegalStateException("Dueño no encontrado ($cleanMemberId, ruta: ${memberRef.path}).")
                }

                if (memberSnap != null) {
                    val rawRole = (memberSnap.getString("roleRaw") ?: memberSnap.getString("role"))
                        ?.trim()
                        ?.uppercase()
                        .orEmpty()
                    if (rawRole != StoreMemberRole.OWNER.name) {
                        throw IllegalStateException("El integrante (${memberSnap.id}) tiene rol $rawRole y no OWNER.")
                    }
                }

                val cleanEmail = normalizeGoogleEmail(
                    memberSnap?.getString("email").orEmpty().ifBlank { targetEmailFallback }
                )
                if (cleanEmail.isBlank()) {
                    throw IllegalStateException("No se pudo identificar el correo del dueño a quitar.")
                }

                val claimRef = db.collection("owner_claims").document(emailToClaimDocId(cleanEmail))
                activeStep = "Leer owner_claims"
                activePath = claimRef.path
                val claimSnap = tx.get(claimRef)

                val rawCode = storeSnap.getString("storeCode").orEmpty()
                val effectiveCode = StoreSummary(id = storeId, storeCode = rawCode).effectiveStoreCode()
                val codeRef = if (effectiveCode.length >= 4) db.collection("store_codes").document(effectiveCode) else null
                val codeSnap = if (codeRef != null) {
                    activeStep = "Leer store_codes"
                    activePath = codeRef.path
                    tx.get(codeRef)
                } else null

                val primaryOwnerEmail = storeSnap.getString("ownerEmail")?.let(::normalizeGoogleEmail).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val ownerEmails = ((storeSnap.get("ownerEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                @Suppress("UNCHECKED_CAST")
                val adminEmails = ((storeSnap.get("adminEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                @Suppress("UNCHECKED_CAST")
                val sellerEmails = ((storeSnap.get("sellerEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()

                val baseOwners = (ownerEmails + listOf(primaryOwnerEmail))
                    .filter { it.isNotBlank() }
                    .distinct()
                val nextOwners = baseOwners.filterNot { it == cleanEmail }
                if (nextOwners.isEmpty()) {
                    throw IllegalStateException("La tienda debe conservar al menos 1 dueño (ruta: ${storeRef.path}).")
                }

                val removingPrimary = cleanEmail == primaryOwnerEmail
                val cleanReplacement = normalizeGoogleEmail(replacementPrimaryEmail.orEmpty())
                if (removingPrimary) {
                    if (cleanReplacement.isBlank()) {
                        throw IllegalStateException("No se puede quitar al dueño principal ($primaryOwnerEmail) sin seleccionar otro dueño principal.")
                    }
                    if (cleanReplacement !in nextOwners) {
                        throw IllegalStateException("El nuevo dueño principal ($cleanReplacement) debe seguir dentro de los dueños restantes.")
                    }
                }

                val nextMembers = (nextOwners + adminEmails + sellerEmails).distinct()
                val nowMs = System.currentTimeMillis()
                val storeUpdates = mutableMapOf<String, Any>(
                    "ownerEmails" to nextOwners,
                    "memberEmails" to nextMembers,
                    "currentOwnersCount" to nextOwners.size,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val resolvedNewPrimaryEmail = if (removingPrimary) cleanReplacement else primaryOwnerEmail
                val resolvedNewPrimaryName = if (removingPrimary) {
                    replacementPrimaryName.trim().ifBlank { cleanReplacement.substringBefore("@") }.take(60)
                } else {
                    storeSnap.getString("ownerName").orEmpty()
                }
                val resolvedNewPrimaryUid = if (removingPrimary) {
                    replacementPrimaryUid.take(128)
                } else {
                    storeSnap.getString("ownerUid").orEmpty()
                }
                if (removingPrimary) {
                    storeUpdates["ownerEmail"] = resolvedNewPrimaryEmail
                    storeUpdates["ownerName"] = resolvedNewPrimaryName
                    storeUpdates["ownerUid"] = resolvedNewPrimaryUid
                }

                if (memberRef != null) {
                    activeStep = "Eliminar documento de miembro dueño"
                    activeOp = OperationType.DELETE
                    activePath = memberRef.path
                    tx.delete(memberRef)
                }

                activeStep = "Actualizar ownerEmails y cupo en tienda"
                activeOp = OperationType.UPDATE
                activePath = storeRef.path
                tx.update(storeRef, storeUpdates)

                if (claimSnap.exists() && claimSnap.getString("storeId") == storeId) {
                    activeStep = "Liberar owner_claims"
                    activeOp = OperationType.DELETE
                    activePath = claimRef.path
                    tx.delete(claimRef)
                }

                if (codeRef != null && codeSnap != null && codeSnap.exists()) {
                    activeStep = "Sincronizar store_codes"
                    activeOp = OperationType.UPDATE
                    activePath = codeRef.path
                    tx.update(
                        codeRef,
                        mapOf(
                            "ownerEmails" to nextOwners,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val baseStore = storeSnap.toObject(StoreSummary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: StoreSummary(id = storeId)
                baseStore.copy(
                    ownerEmail = resolvedNewPrimaryEmail,
                    ownerName = resolvedNewPrimaryName,
                    ownerUid = resolvedNewPrimaryUid,
                    ownerEmails = nextOwners,
                    memberEmails = nextMembers,
                    currentOwnersCount = nextOwners.size,
                    updatedAtMs = nowMs
                )
            }.await()
            Result.success(updatedStore)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val wrapped = wrapFirestoreFailure(e, activeOp, activePath)
            Result.failure(KazitaFirestoreWriteException("Falló '$activeStep': ${wrapped.message}", e))
        }
    }

    suspend fun setPrimaryStoreOwner(
        storeId: String,
        newPrimaryEmail: String,
        newPrimaryName: String,
        newPrimaryUid: String
    ): Result<Unit> {
        val cleanEmail = normalizeGoogleEmail(newPrimaryEmail)
        val storeRef = db.collection("stores").document(storeId)
        if (!isValidGoogleEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Correo inválido para dueño principal: $cleanEmail"))
        }
        val cleanName = sanitizeMemberDisplayName(newPrimaryName, fallback = cleanEmail.substringBefore("@")).take(60)
        return try {
            requireUserId()
            storeRef.update(
                mapOf(
                    "ownerEmail" to cleanEmail.take(120),
                    "ownerName" to cleanName,
                    "ownerUid" to newPrimaryUid.take(128),
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val wrapped = wrapFirestoreFailure(e, OperationType.UPDATE, storeRef.path)
            Result.failure(KazitaFirestoreWriteException("Falló 'Elegir dueño principal': ${wrapped.message}", e))
        }
    }

    private suspend fun addMemberWithQuotaTransaction(
        storeId: String,
        member: StoreMember,
        expectedRole: StoreMemberRole
    ): Result<StoreMember> {
        val storeRef = db.collection("stores").document(storeId)
        val cleanEmail = normalizeGoogleEmail(member.email)
        if (!isValidGoogleEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Escribí un correo Google válido sin espacios (ej: nombre@gmail.com)."))
        }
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
                if (storeSnap.getBoolean("active") == false) {
                    throw IllegalStateException("Esta tienda está inactiva. Hablá con el administrador.")
                }
                val expiresAtMs = storeSnap.getLong("expiresAtMs") ?: 0L
                val nowMs = System.currentTimeMillis()
                if (expiresAtMs > 0L && expiresAtMs <= nowMs) {
                    throw IllegalStateException("Esta tienda está vencida. Hablá con el administrador para renovar el plan.")
                }

                val countField = if (expectedRole == StoreMemberRole.ADMIN) "currentAdminsCount" else "currentSellersCount"
                val maxField = if (expectedRole == StoreMemberRole.ADMIN) "maxAdmins" else "maxSellers"
                val listField = if (expectedRole == StoreMemberRole.ADMIN) "adminEmails" else "sellerEmails"

                @Suppress("UNCHECKED_CAST")
                val ownerEmails = ((storeSnap.get("ownerEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                @Suppress("UNCHECKED_CAST")
                val adminEmails = ((storeSnap.get("adminEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                @Suppress("UNCHECKED_CAST")
                val sellerEmails = ((storeSnap.get("sellerEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                val primaryOwnerEmail = storeSnap.getString("ownerEmail")?.let(::normalizeGoogleEmail).orEmpty()

                val currentRoleEmails = if (expectedRole == StoreMemberRole.ADMIN) adminEmails else sellerEmails
                val currentCount = storeSnap.getLong(countField)?.toInt() ?: currentRoleEmails.size
                val maxQuota = (storeSnap.getLong(maxField) ?: 0L).toInt()
                if (currentCount >= maxQuota) {
                    throw IllegalStateException("Cupo lleno: ${expectedRole.label}s ($currentCount de $maxQuota).")
                }

                if (cleanEmail == primaryOwnerEmail || cleanEmail in ownerEmails || cleanEmail in adminEmails || cleanEmail in sellerEmails) {
                    throw IllegalStateException("El correo $cleanEmail ya forma parte del equipo de la tienda.")
                }

                val nextRoleEmails = (currentRoleEmails + cleanEmail).distinct()
                val nextOwners = (ownerEmails + listOf(primaryOwnerEmail)).filter { it.isNotBlank() }.distinct()
                val nextAdmins = if (expectedRole == StoreMemberRole.ADMIN) nextRoleEmails else adminEmails
                val nextSellers = if (expectedRole == StoreMemberRole.SELLER) nextRoleEmails else sellerEmails
                val nextMembers = (nextOwners + nextAdmins + nextSellers).distinct()

                val normalizedMember = member.copy(
                    id = memberId,
                    storeId = storeId,
                    email = cleanEmail.take(120),
                    name = sanitizeMemberDisplayName(member.name, fallback = cleanEmail.substringBefore("@")).take(60),
                    roleRaw = expectedRole.name,
                    whatsappPhone = sanitizeWhatsappNumber(member.whatsappPhone).take(20),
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
                        "showContactInCatalog" to normalizedMember.showContactInCatalog,
                        "hideProfitInUi" to normalizedMember.hideProfitInUi,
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
            Result.failure(wrapFirestoreFailure(e, OperationType.WRITE, "${memberRef.path};${storeRef.path}"))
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
                val rawRole = (memberSnap.getString("roleRaw") ?: memberSnap.getString("role"))
                    ?.trim()
                    ?.uppercase()
                    .orEmpty()
                    .ifBlank { StoreMemberRole.SELLER.name }
                if (rawRole != expectedRole.name) {
                    throw IllegalStateException("El rol del integrante ($rawRole) no coincide con ${expectedRole.name}.")
                }

                val countField = if (expectedRole == StoreMemberRole.ADMIN) "currentAdminsCount" else "currentSellersCount"
                val listField = if (expectedRole == StoreMemberRole.ADMIN) "adminEmails" else "sellerEmails"

                val cleanEmail = memberSnap.getString("email")?.let(::normalizeGoogleEmail).orEmpty()
                val primaryOwnerEmail = storeSnap.getString("ownerEmail")?.let(::normalizeGoogleEmail).orEmpty()

                @Suppress("UNCHECKED_CAST")
                val ownerEmails = ((storeSnap.get("ownerEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                @Suppress("UNCHECKED_CAST")
                val adminEmails = ((storeSnap.get("adminEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()
                @Suppress("UNCHECKED_CAST")
                val sellerEmails = ((storeSnap.get("sellerEmails") as? List<*>) ?: emptyList<Any>())
                    .mapNotNull { it?.toString()?.let(::normalizeGoogleEmail) }
                    .filter { it.isNotBlank() }
                    .distinct()

                val currentRoleEmails = if (expectedRole == StoreMemberRole.ADMIN) adminEmails else sellerEmails
                val nextRoleEmails = currentRoleEmails.filterNot { it == cleanEmail }
                val nextCount = nextRoleEmails.size

                val nextOwners = (ownerEmails + listOf(primaryOwnerEmail)).filter { it.isNotBlank() }.distinct()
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
            Result.failure(wrapFirestoreFailure(e, OperationType.DELETE, "${memberRef.path};${storeRef.path}"))
        }
    }

    suspend fun updateMemberSellerCode(
        storeId: String,
        memberId: String,
        newCode: String
    ): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(memberId)
        val cleanCode = newCode.trim().uppercase().take(16)
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "sellerCode" to cleanCode,
                    "catalogCode" to cleanCode,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docRef.path))
        }
    }

    suspend fun saveMember(storeId: String, member: StoreMember, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(member.id)
        val docPath = docRef.path
        val effectiveSellerCode = member.effectiveSellerCode().ifBlank { generateRandomCode(7) }.take(16)
        return try {
            requireUserId()
            val cleanMemberName = sanitizeMemberDisplayName(member.name, fallback = member.email.substringBefore("@")).take(60)
            if (isNew) {
                docRef.set(
                    mapOf(
                        "storeId" to storeId,
                        "uid" to member.uid.take(128),
                        "name" to cleanMemberName,
                        "email" to normalizeGoogleEmail(member.email).take(120),
                        "roleRaw" to member.role.name,
                        "whatsappPhone" to sanitizeWhatsappNumber(member.whatsappPhone).take(20),
                        "showContactInCatalog" to member.showContactInCatalog,
                        "hideProfitInUi" to member.hideProfitInUi,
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
                        "name" to cleanMemberName,
                        "roleRaw" to member.role.name,
                        "whatsappPhone" to sanitizeWhatsappNumber(member.whatsappPhone).take(20),
                        "showContactInCatalog" to member.showContactInCatalog,
                        "hideProfitInUi" to member.hideProfitInUi,
                        "sellerCode" to effectiveSellerCode,
                        "catalogCode" to member.catalogCode.ifBlank { effectiveSellerCode }.trim().take(30),
                        "active" to member.active,
                        "enabled" to member.enabled,
                        "todaySalesTotal" to member.todaySalesTotal,
                        "todayFixedProfitTotal" to member.todayFixedProfitTotal,
                        "updatedAtMs" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath))
        }
    }

    suspend fun claimOwnMemberUid(storeId: String, memberId: String): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(memberId)
        val docPath = docRef.path
        return try {
            val uid = requireUserId()
            docRef.update(
                mapOf(
                    "uid" to uid.take(128),
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    suspend fun updateOwnMemberProfile(
        storeId: String,
        memberId: String,
        whatsappPhone: String,
        showContactInCatalog: Boolean,
        hideProfitInUi: Boolean
    ): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(memberId)
        val docPath = docRef.path
        val normalizedDigits = sanitizeWhatsappNumber(whatsappPhone).take(20)
        return try {
            val uid = requireUserId()
            docRef.update(
                mapOf(
                    "uid" to uid,
                    "whatsappPhone" to normalizedDigits,
                    "showContactInCatalog" to showContactInCatalog,
                    "hideProfitInUi" to hideProfitInUi,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    suspend fun updateOwnMemberWhatsapp(storeId: String, memberId: String, whatsappPhone: String): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(memberId)
        val docPath = docRef.path
        val normalizedDigits = sanitizeWhatsappNumber(whatsappPhone).take(20)
        return try {
            val uid = requireUserId()
            docRef.update(
                mapOf(
                    "uid" to uid,
                    "whatsappPhone" to normalizedDigits,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    suspend fun updateOwnMemberName(
        storeId: String,
        memberId: String,
        newName: String,
        syncPrimaryOwnerName: Boolean = false
    ): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(memberId)
        val docPath = docRef.path
        val cleanName = sanitizeMemberDisplayName(newName).take(60)
        return try {
            val uid = requireUserId()
            val nowMs = System.currentTimeMillis()
            docRef.update(
                mapOf(
                    "uid" to uid,
                    "name" to cleanName,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (syncPrimaryOwnerName) {
                runCatching {
                    db.collection("stores").document(storeId).update(
                        mapOf(
                            "ownerName" to cleanName,
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.UPDATE, docPath))
        }
    }

    // ==================== PRODUCTS, TRANSACTIONS, SALES, PRE-ORDERS, CLIENTS, AUDIT ====================

    suspend fun saveProduct(
        storeId: String,
        product: KazitaProduct,
        isNew: Boolean
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val docRef = storeRef.collection("products").document(product.id)
        val privateRef = docRef.collection("private").document("data")
        val docPath = docRef.path
        val cleanColors = product.detectedColors.map { it.trim().take(24) }.filter { it.isNotBlank() }.distinct().take(6)
        val cleanStock = product.stock.coerceAtLeast(0)
        val cleanMinStock = product.minStock.coerceAtLeast(0)
        val cleanUnitCost = product.unitCost.coerceAtLeast(0.0)
        val cleanLowStockSent = if (cleanStock > cleanMinStock) false else product.lowStockAlertSent
        val inStock = cleanStock > 0
        val resolvedCommission = SellerCommission(
            type = product.commission.normalizedType(),
            value = product.commission.value.coerceAtLeast(0.0),
            enabled = product.commission.enabled
        )
        val resolvedProfit = product.copy(
            unitCost = cleanUnitCost,
            commission = resolvedCommission
        ).effectiveSellerProfitPerUnit()
        val nowMs = System.currentTimeMillis()

        val cleanOffer = product.offer?.takeIf { it.value > 0.0 }
        val offerMap = cleanOffer?.let {
            mapOf(
                "type" to it.offerType().name,
                "value" to it.value,
                "endsAtMs" to it.endsAtMs.coerceAtLeast(0L),
                "label" to it.label.trim().take(24)
            )
        }

        return try {
            requireUserId()
            val batch = db.batch()
            val commissionMap = mapOf(
                "type" to resolvedCommission.normalizedType(),
                "value" to resolvedCommission.value,
                "enabled" to resolvedCommission.enabled
            )
            val cleanPhotoUrl = product.photoUrl.trim().take(600)
            val cleanPhotoVersion = product.photoVersion.trim().take(24)
            val cleanGallery = product.galleryPhotos
                .map { it.trim().take(600) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(3)
            if (isNew) {
                val payload = linkedMapOf<String, Any>(
                    "storeId" to storeId,
                    "name" to product.name.trim().take(80),
                    "category" to product.category.trim().take(40),
                    "description" to product.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
                    "photoUrl" to cleanPhotoUrl,
                    "detectedColors" to cleanColors,
                    "stock" to cleanStock,
                    "inStock" to inStock,
                    "minStock" to cleanMinStock,
                    "salePrice" to product.salePrice.coerceAtLeast(0.0),
                    "commission" to commissionMap,
                    "fixedSellerProfit" to resolvedProfit,
                    "visible" to product.visible,
                    "allowPreOrderWithoutStock" to product.allowPreOrderWithoutStock,
                    "preOrderDepositAmount" to product.preOrderDepositAmount.coerceAtLeast(0.0),
                    "lowStockAlertSent" to cleanLowStockSent,
                    "active" to product.active,
                    "updatedAtMs" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPhotoVersion.isNotEmpty()) {
                    payload["photoVersion"] = cleanPhotoVersion
                }
                if (cleanGallery.isNotEmpty()) {
                    payload["galleryPhotos"] = cleanGallery
                }
                if (offerMap != null) {
                    payload["offer"] = offerMap
                }
                if (product.importId.isNotBlank()) {
                    payload["importId"] = product.importId.trim().take(80)
                }
                if (product.hasVariants) {
                    payload["hasVariants"] = true
                    payload["variantAttributes"] = ProductVariantMath.sanitizeAttributes(product.variantAttributes).map { attr ->
                        mapOf("name" to attr.name, "values" to attr.values)
                    }
                    payload["variantCount"] = product.variantCount.coerceIn(0, MAX_PRODUCT_VARIANTS)
                }
                batch.set(docRef, payload)
            } else {
                // Elimina unitCost del documento público/vendedor; mantiene stock en products/{id}.
                val updatePayload = mutableMapOf<String, Any>(
                    "name" to product.name.trim().take(80),
                    "category" to product.category.trim().take(40),
                    "description" to product.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
                    "photoUrl" to cleanPhotoUrl,
                    "photoVersion" to cleanPhotoVersion,
                    "galleryPhotos" to cleanGallery,
                    "detectedColors" to cleanColors,
                    "stock" to cleanStock,
                    "inStock" to inStock,
                    "minStock" to cleanMinStock,
                    "salePrice" to product.salePrice.coerceAtLeast(0.0),
                    "commission" to commissionMap,
                    "fixedSellerProfit" to resolvedProfit,
                    "visible" to product.visible,
                    "allowPreOrderWithoutStock" to product.allowPreOrderWithoutStock,
                    "preOrderDepositAmount" to product.preOrderDepositAmount.coerceAtLeast(0.0),
                    "lowStockAlertSent" to cleanLowStockSent,
                    "active" to product.active,
                    "offer" to (offerMap ?: FieldValue.delete()),
                    "unitCost" to FieldValue.delete(),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (product.hasVariants) {
                    updatePayload["hasVariants"] = true
                    updatePayload["variantAttributes"] = ProductVariantMath.sanitizeAttributes(product.variantAttributes).map { attr ->
                        mapOf("name" to attr.name, "values" to attr.values)
                    }
                    updatePayload["variantCount"] = product.variantCount.coerceIn(0, MAX_PRODUCT_VARIANTS)
                }
                batch.update(docRef, updatePayload)
            }
            batch.set(
                privateRef,
                mapOf(
                    "unitCost" to cleanUnitCost,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProductOfferPartial(
        storeId: String,
        productId: String,
        offer: ProductOffer?
    ): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("products").document(productId)
        val nowMs = System.currentTimeMillis()
        val offerValue: Any = offer?.takeIf { it.value > 0.0 }?.let {
            mapOf(
                "type" to it.offerType().name,
                "value" to it.value,
                "endsAtMs" to it.endsAtMs.coerceAtLeast(0L),
                "label" to it.label.trim().take(24)
            )
        } ?: FieldValue.delete()
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "offer" to offerValue,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(
        storeId: String,
        productId: String,
        deletedBy: String = "",
        deletedAtMs: Long = System.currentTimeMillis()
    ): Result<Unit> = softDeleteDocument(
        storeId = storeId,
        type = TrashItemType.PRODUCT,
        docId = productId,
        deletedBy = deletedBy,
        deletedAtMs = deletedAtMs
    )

    suspend fun importProductsChunkBatch(
        storeId: String,
        chunk: ProductImportChunk
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val firstProdPath = chunk.items.firstOrNull()?.let {
            storeRef.collection("products").document(it.product.id).path
        } ?: "${storeRef.path}/products"
        return try {
            requireUserId()
            val batch = db.batch()
            val nowMs = System.currentTimeMillis()
            chunk.items.forEach { item ->
                val product = item.product
                val docRef = storeRef.collection("products").document(product.id)
                val privateRef = docRef.collection("private").document("data")
                val cleanStock = product.stock.coerceAtLeast(0)
                val cleanMinStock = product.minStock.coerceAtLeast(0)
                val cleanUnitCost = product.unitCost.coerceAtLeast(0.0)
                val inStock = cleanStock > 0
                val cleanColors = product.detectedColors
                    .map { it.trim().take(24) }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .take(6)
                val resolvedCommission = SellerCommission(
                    type = product.commission.normalizedType(),
                    value = product.commission.value.coerceAtLeast(0.0),
                    enabled = product.commission.enabled
                )
                val resolvedProfit = product.copy(
                    unitCost = cleanUnitCost,
                    commission = resolvedCommission
                ).effectiveSellerProfitPerUnit()

                val hasImportVariants = product.hasVariants && item.variants.isNotEmpty()
                val cleanAttrDefs = if (hasImportVariants) ProductVariantMath.sanitizeAttributes(item.variantAttributes) else emptyList()
                val attrOrder = cleanAttrDefs.map { it.name }
                val activeImportVariants = if (hasImportVariants) item.variants.filter { !it.deleted }.take(MAX_PRODUCT_VARIANTS) else emptyList()

                if (item.isNew) {
                    val payload = linkedMapOf<String, Any>(
                        "storeId" to storeId,
                        "name" to product.name.trim().take(80),
                        "category" to product.category.trim().take(40).ifBlank { "General" },
                        "description" to product.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
                        "photoUrl" to product.photoUrl.trim().take(600),
                        "detectedColors" to cleanColors,
                        "stock" to cleanStock,
                        "inStock" to inStock,
                        "minStock" to cleanMinStock,
                        "salePrice" to product.salePrice.coerceAtLeast(0.0),
                        "commission" to mapOf(
                            "type" to resolvedCommission.normalizedType(),
                            "value" to resolvedCommission.value,
                            "enabled" to resolvedCommission.enabled
                        ),
                        "fixedSellerProfit" to resolvedProfit,
                        "visible" to product.visible,
                        "allowPreOrderWithoutStock" to product.allowPreOrderWithoutStock,
                        "preOrderDepositAmount" to product.preOrderDepositAmount.coerceAtLeast(0.0),
                        "lowStockAlertSent" to (cleanStock in 1..cleanMinStock && product.lowStockAlertSent),
                        "active" to true,
                        "updatedAtMs" to nowMs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (product.importId.isNotBlank()) {
                        payload["importId"] = product.importId.trim().take(80)
                    }
                    if (hasImportVariants) {
                        payload["hasVariants"] = true
                        payload["variantAttributes"] = cleanAttrDefs.map { mapOf("name" to it.name, "values" to it.values) }
                        payload["variantCount"] = activeImportVariants.size
                    }
                    batch.set(docRef, payload)
                } else if (item.updateStockAndPricesOnly) {
                    val updateMap = linkedMapOf<String, Any>(
                        "stock" to cleanStock,
                        "inStock" to inStock,
                        "salePrice" to product.salePrice.coerceAtLeast(0.0),
                        "fixedSellerProfit" to resolvedProfit,
                        "lowStockAlertSent" to if (cleanStock > cleanMinStock) false else product.lowStockAlertSent,
                        "unitCost" to FieldValue.delete(),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (hasImportVariants) {
                        updateMap["hasVariants"] = true
                        updateMap["variantAttributes"] = cleanAttrDefs.map { mapOf("name" to it.name, "values" to it.values) }
                        updateMap["variantCount"] = activeImportVariants.size
                    }
                    batch.update(docRef, updateMap)
                } else {
                    val updateMap = linkedMapOf<String, Any>(
                        "name" to product.name.trim().take(80),
                        "category" to product.category.trim().take(40).ifBlank { "General" },
                        "description" to product.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
                        "photoUrl" to product.photoUrl.trim().take(600),
                        "stock" to cleanStock,
                        "inStock" to inStock,
                        "minStock" to cleanMinStock,
                        "salePrice" to product.salePrice.coerceAtLeast(0.0),
                        "fixedSellerProfit" to resolvedProfit,
                        "visible" to product.visible,
                        "allowPreOrderWithoutStock" to product.allowPreOrderWithoutStock,
                        "lowStockAlertSent" to if (cleanStock > cleanMinStock) false else product.lowStockAlertSent,
                        "unitCost" to FieldValue.delete(),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (hasImportVariants) {
                        updateMap["hasVariants"] = true
                        updateMap["variantAttributes"] = cleanAttrDefs.map { mapOf("name" to it.name, "values" to it.values) }
                        updateMap["variantCount"] = activeImportVariants.size
                    }
                    batch.update(docRef, updateMap)
                }
                batch.set(
                    privateRef,
                    mapOf(
                        "unitCost" to cleanUnitCost,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (hasImportVariants) {
                    activeImportVariants.forEach { v ->
                        val vid = v.id.trim().take(64).ifBlank { ProductVariantMath.normalizeVariantId(v.attrs, attrOrder) }
                        val varRef = docRef.collection("variants").document(vid)
                        val cleanAttrMap = v.attrs.entries.take(MAX_VARIANT_ATTRIBUTES).associate { (k, vl) ->
                            k.trim().take(MAX_VARIANT_ATTR_NAME_CHARS) to vl.trim().take(MAX_VARIANT_VALUE_CHARS)
                        }
                        val varPayload = linkedMapOf<String, Any>(
                            "storeId" to storeId,
                            "productId" to product.id,
                            "attrs" to cleanAttrMap,
                            "label" to v.resolvedLabel(attrOrder).take(MAX_VARIANT_LABEL_CHARS),
                            "stock" to v.stock.coerceIn(0, 1_000_000),
                            "visible" to v.visible,
                            "photoUrl" to v.photoUrl.trim().take(600),
                            "deleted" to false,
                            "deletedAtMs" to 0L,
                            "deletedBy" to "",
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        v.minStock?.takeIf { it >= 0 }?.let { varPayload["minStock"] = it.coerceAtMost(1_000_000) }
                        v.priceOverride?.takeIf { it > 0.0 }?.let { varPayload["priceOverride"] = it }
                        batch.set(varRef, varPayload)
                        val costVal = v.unitCostOverride
                        if (costVal != null && costVal >= 0.0) {
                            batch.set(
                                varRef.collection("private").document("cost"),
                                mapOf(
                                    "unitCost" to costVal,
                                    "updatedAtMs" to nowMs,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val wrapped = wrapFirestoreFailure(
                e,
                OperationType.WRITE,
                "$firstProdPath (lote ${chunk.chunkIndex + 1}/${chunk.totalChunks})"
            )
            handleFirestoreError(wrapped, OperationType.WRITE, firstProdPath)
            Result.failure(wrapped)
        }
    }

    suspend fun findProductIdsUsedInCloudSalesOrPreOrders(
        storeId: String,
        candidateIds: Set<String>
    ): Result<Set<String>> {
        if (candidateIds.isEmpty()) return Result.success(emptySet())
        val storeRef = db.collection("stores").document(storeId)
        return try {
            requireUserId()
            val used = mutableSetOf<String>()
            val salesSnap = storeRef.collection("sales").get().await()
            salesSnap.documents.forEach { doc ->
                val rawLines = doc.get("lineItems") as? List<*>
                rawLines?.forEach { entry ->
                    val map = entry as? Map<*, *>
                    val pid = map?.get("productId")?.toString()?.trim().orEmpty()
                    if (pid.isNotBlank() && pid in candidateIds) {
                        used += pid
                    }
                }
            }
            val preOrdersSnap = storeRef.collection("pre_orders").get().await()
            preOrdersSnap.documents.forEach { doc ->
                val pid = doc.getString("productId")?.trim().orEmpty()
                if (pid.isNotBlank() && pid in candidateIds) {
                    used += pid
                }
            }
            Result.success(used)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.LIST, "${storeRef.path}/sales"))
        }
    }

    suspend fun deleteProductsBatchInChunks(
        storeId: String,
        productIds: List<String>,
        deletedBy: String = "",
        deletedAtMs: Long = System.currentTimeMillis()
    ): Result<Int> {
        if (productIds.isEmpty()) return Result.success(0)
        val storeRef = db.collection("stores").document(storeId)
        val chunks = productIds.distinct().chunked(TRASH_DELETE_BATCH_LIMIT)
        var deletedCount = 0
        return try {
            requireUserId()
            val actor = deletedBy.trim().lowercase().take(120)
            for ((idx, chunk) in chunks.withIndex()) {
                val batch = db.batch()
                chunk.forEach { pid ->
                    val prodRef = storeRef.collection("products").document(pid)
                    batch.update(
                        prodRef,
                        mapOf(
                            "deleted" to true,
                            "deletedAtMs" to deletedAtMs,
                            "deletedBy" to actor,
                            "updatedAtMs" to deletedAtMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                try {
                    batch.commit().await()
                    deletedCount += chunk.size
                } catch (e: Exception) {
                    throw wrapFirestoreFailure(
                        e,
                        OperationType.UPDATE,
                        "${storeRef.path}/products (papelera lote ${idx + 1}/${chunks.size})"
                    )
                }
            }
            Result.success(deletedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adjustProductStockTransaction(
        storeId: String,
        productId: String,
        deltaUnits: Int
    ): Result<Int> {
        val docRef = db.collection("stores").document(storeId).collection("products").document(productId)
        val privateRef = docRef.collection("private").document("data")
        return try {
            requireUserId()
            val finalStock = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val privSnap = tx.get(privateRef)
                if (!snap.exists()) {
                    throw IllegalStateException("El producto ya no existe en la tienda.")
                }
                val currentStock = when {
                    snap.contains("stock") -> (snap.getLong("stock") ?: 0L).toInt()
                    privSnap.exists() -> (privSnap.getLong("stock") ?: 0L).toInt()
                    else -> 0
                }
                val currentUnitCost = if (privSnap.exists()) {
                    privSnap.getDouble("unitCost") ?: 0.0
                } else {
                    snap.getDouble("unitCost") ?: 0.0
                }
                val minStock = (snap.getLong("minStock") ?: 0L).toInt()
                val nextStock = currentStock + deltaUnits
                if (nextStock < 0) {
                    throw IllegalStateException("Stock insuficiente (disponible: $currentStock).")
                }
                val nextLowSent = nextStock <= minStock
                val nextInStock = nextStock > 0
                val nowMs = System.currentTimeMillis()

                tx.update(
                    docRef,
                    mapOf(
                        "stock" to nextStock,
                        "inStock" to nextInStock,
                        "lowStockAlertSent" to nextLowSent,
                        "unitCost" to FieldValue.delete(),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (!privSnap.exists() || privSnap.contains("stock") || privSnap.contains("minStock")) {
                    tx.set(
                        privateRef,
                        mapOf(
                            "unitCost" to currentUnitCost.coerceAtLeast(0.0),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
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

    // ==================== PRODUCT VARIANTS (TALLE, COLOR Y ATRIBUTOS PROPIOS) ====================

    private fun mapVariantDocument(
        doc: DocumentSnapshot,
        storeId: String,
        productId: String,
        privateCost: Double? = null
    ): ProductVariant {
        val rawAttrs = doc.get("attrs") as? Map<*, *>
        val attrs = rawAttrs?.entries?.mapNotNull { (k, v) ->
            val ks = k?.toString()?.trim()?.take(MAX_VARIANT_ATTR_NAME_CHARS).orEmpty()
            val vs = v?.toString()?.trim()?.take(MAX_VARIANT_VALUE_CHARS).orEmpty()
            if (ks.isNotEmpty() && vs.isNotEmpty()) ks to vs else null
        }?.toMap().orEmpty()
        return ProductVariant(
            id = doc.id,
            storeId = doc.getString("storeId") ?: storeId,
            productId = doc.getString("productId") ?: productId,
            attrs = attrs,
            label = doc.getString("label")?.trim()?.take(MAX_VARIANT_LABEL_CHARS).orEmpty()
                .ifBlank { ProductVariantMath.formatVariantLabel(attrs) },
            stock = (doc.getLong("stock") ?: 0L).toInt().coerceAtLeast(0),
            minStock = doc.getLong("minStock")?.toInt()?.coerceAtLeast(0),
            visible = doc.getBoolean("visible") ?: true,
            priceOverride = doc.getDouble("priceOverride")?.takeIf { it > 0.0 },
            photoUrl = doc.getString("photoUrl")?.trim()?.take(600).orEmpty(),
            unitCostOverride = privateCost?.takeIf { it >= 0.0 },
            hasPrivateCostOverride = privateCost != null && privateCost >= 0.0,
            updatedAtMs = doc.getLong("updatedAtMs") ?: 0L,
            deleted = doc.getBoolean("deleted") ?: false,
            deletedAtMs = doc.getLong("deletedAtMs") ?: 0L,
            deletedBy = doc.getString("deletedBy").orEmpty()
        )
    }

    suspend fun fetchProductVariants(
        storeId: String,
        productId: String,
        includeDeleted: Boolean = false,
        includePrivateCost: Boolean = false
    ): Result<List<ProductVariant>> {
        val col = db.collection("stores").document(storeId)
            .collection("products").document(productId)
            .collection("variants")
        return try {
            requireUserId()
            val snap = col.limit(MAX_PRODUCT_VARIANTS.toLong()).get().await()
            val result = mutableListOf<ProductVariant>()
            for (doc in snap.documents) {
                val isDeleted = doc.getBoolean("deleted") ?: false
                if (!includeDeleted && isDeleted) continue
                var privateCost: Double? = null
                if (includePrivateCost) {
                    val costSnap = runCatching {
                        doc.reference.collection("private").document("cost").get().await()
                    }.getOrNull()
                    if (costSnap != null && costSnap.exists()) {
                        privateCost = costSnap.getDouble("unitCost")?.takeIf { it >= 0.0 }
                    }
                }
                result.add(mapVariantDocument(doc, storeId, productId, privateCost))
            }
            Result.success(result.sortedBy { it.label.lowercase() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, col.path)
            Result.failure(e)
        }
    }

    suspend fun saveProductVariantsBatch(
        storeId: String,
        productId: String,
        attributes: List<VariantAttributeDef>,
        variants: List<ProductVariant>,
        removedVariantIdsToHardDelete: List<String> = emptyList(),
        isManager: Boolean = true
    ): Result<Unit> {
        val prodRef = db.collection("stores").document(storeId).collection("products").document(productId)
        if (!isManager) {
            return Result.failure(SecurityException("Solo dueños o administradores pueden editar variantes."))
        }
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val cleanAttrs = ProductVariantMath.sanitizeAttributes(attributes)
            val attrOrder = cleanAttrs.map { it.name }
            val boundedVariants = variants.take(MAX_PRODUCT_VARIANTS)
            val activeVariants = boundedVariants.filter { !it.deleted }
            val totalStock = ProductVariantMath.computeTotalStock(boundedVariants)
            val batch = db.batch()

            for (v in boundedVariants) {
                val vid = v.id.trim().take(64).ifBlank { ProductVariantMath.normalizeVariantId(v.attrs, attrOrder) }
                val varRef = prodRef.collection("variants").document(vid)
                val cleanAttrMap = v.attrs.entries.take(MAX_VARIANT_ATTRIBUTES).associate { (k, vl) ->
                    k.trim().take(MAX_VARIANT_ATTR_NAME_CHARS) to vl.trim().take(MAX_VARIANT_VALUE_CHARS)
                }
                val varPayload = linkedMapOf<String, Any>(
                    "storeId" to storeId,
                    "productId" to productId,
                    "attrs" to cleanAttrMap,
                    "label" to v.resolvedLabel(attrOrder).take(MAX_VARIANT_LABEL_CHARS),
                    "stock" to v.stock.coerceIn(0, 1_000_000),
                    "visible" to v.visible,
                    "photoUrl" to v.photoUrl.trim().take(600),
                    "deleted" to v.deleted,
                    "deletedAtMs" to if (v.deleted) v.deletedAtMs.coerceAtLeast(0L) else 0L,
                    "deletedBy" to if (v.deleted) v.deletedBy.trim().take(120) else "",
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                v.minStock?.takeIf { it >= 0 }?.let { varPayload["minStock"] = it.coerceAtMost(1_000_000) }
                v.priceOverride?.takeIf { it > 0.0 }?.let { varPayload["priceOverride"] = it }
                batch.set(varRef, varPayload)

                val costRef = varRef.collection("private").document("cost")
                val costVal = v.unitCostOverride
                if (costVal != null && costVal >= 0.0) {
                    batch.set(
                        costRef,
                        mapOf(
                            "unitCost" to costVal,
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else if (v.hasPrivateCostOverride) {
                    batch.delete(costRef)
                }
            }

            removedVariantIdsToHardDelete.distinct().forEach { vid ->
                val cleanVid = vid.trim()
                if (cleanVid.isNotBlank()) {
                    val varRef = prodRef.collection("variants").document(cleanVid)
                    batch.delete(varRef.collection("private").document("cost"))
                    batch.delete(varRef)
                }
            }

            batch.update(
                prodRef,
                mapOf(
                    "hasVariants" to (activeVariants.isNotEmpty() || cleanAttrs.isNotEmpty()),
                    "variantAttributes" to cleanAttrs.map { mapOf("name" to it.name, "values" to it.values) },
                    "variantCount" to activeVariants.size,
                    "stock" to totalStock,
                    "inStock" to (totalStock > 0),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, prodRef.path)
            Result.failure(e)
        }
    }

    suspend fun adjustVariantStockTransaction(
        storeId: String,
        productId: String,
        variantId: String,
        deltaUnits: Int
    ): Result<Int> {
        val prodRef = db.collection("stores").document(storeId).collection("products").document(productId)
        val varRef = prodRef.collection("variants").document(variantId)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val nextVariantStock = db.runTransaction { tx ->
                val varSnap = tx.get(varRef)
                if (!varSnap.exists()) throw IllegalStateException("Variante no encontrada.")
                val currVar = (varSnap.getLong("stock") ?: 0L).toInt().coerceAtLeast(0)
                val nextVar = (currVar + deltaUnits).coerceIn(0, 1_000_000)
                val actualDelta = nextVar - currVar
                if (actualDelta != 0) {
                    tx.update(
                        varRef,
                        mapOf(
                            "stock" to FieldValue.increment(actualDelta.toLong()),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        prodRef,
                        mapOf(
                            "stock" to FieldValue.increment(actualDelta.toLong()),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                nextVar
            }.await()
            Result.success(nextVariantStock)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, varRef.path)
            Result.failure(e)
        }
    }

    suspend fun softDeleteOrRestoreVariantBatch(
        storeId: String,
        productId: String,
        variant: ProductVariant,
        restore: Boolean,
        actorEmail: String
    ): Result<Unit> {
        val prodRef = db.collection("stores").document(storeId).collection("products").document(productId)
        val varRef = prodRef.collection("variants").document(variant.id)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val stockDelta = if (restore) variant.stock.coerceAtLeast(0) else -variant.stock.coerceAtLeast(0)
            val countDelta = if (restore) 1L else -1L
            val batch = db.batch()
            batch.update(
                varRef,
                mapOf(
                    "deleted" to !restore,
                    "deletedAtMs" to if (restore) 0L else nowMs,
                    "deletedBy" to if (restore) "" else actorEmail.trim().lowercase().take(120),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                prodRef,
                buildMap<String, Any> {
                    if (stockDelta != 0) put("stock", FieldValue.increment(stockDelta.toLong()))
                    put("variantCount", FieldValue.increment(countDelta))
                    put("updatedAtMs", nowMs)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, varRef.path)
            Result.failure(e)
        }
    }

    /**
     * Migración idempotente para productos existentes:
     * deja `unitCost` exclusivamente en `stores/{storeId}/products/{id}/private/data`,
     * devuelve `stock` al documento del producto (`products/{id}`) si había quedado en `private/data`
     * y limpia campos sensibles/obsoletos sin generar escrituras por producto en `public_catalog`.
     */
    suspend fun migrateProductsPrivateAndPublicCatalog(
        storeId: String,
        @Suppress("UNUSED_PARAMETER") store: StoreSummary,
        @Suppress("UNUSED_PARAMETER") members: List<StoreMember>
    ): Result<Int> {
        val storeRef = db.collection("stores").document(storeId)
        val writtenPaths = mutableListOf<String>()
        return try {
            requireUserId()
            val prodSnaps = storeRef.collection("products").get().await().documents
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()
            var migratedCount = 0

            for (doc in prodSnaps.take(140)) {
                val privRef = doc.reference.collection("private").document("data")
                val privSnap = privRef.get().await()
                val hasLegacyUnitCost = doc.contains("unitCost")
                val missingStockOnMain = !doc.contains("stock")
                val privateHasLegacyStockFields = privSnap.exists() && (privSnap.contains("stock") || privSnap.contains("minStock"))
                val needsCommission = !doc.contains("commission")
                val needsInStock = !doc.contains("inStock")
                val needsPrivate = !privSnap.exists() || privateHasLegacyStockFields

                val stock = when {
                    doc.contains("stock") -> (doc.getLong("stock") ?: 0L).toInt()
                    privSnap.exists() -> (privSnap.getLong("stock") ?: 0L).toInt()
                    else -> 0
                }.coerceAtLeast(0)
                val unitCost = if (privSnap.exists()) {
                    privSnap.getDouble("unitCost") ?: 0.0
                } else {
                    doc.getDouble("unitCost") ?: 0.0
                }.coerceAtLeast(0.0)
                val minStock = (doc.getLong("minStock") ?: 3L).toInt()
                val mapped = mapProductSnapshot(
                    doc = doc,
                    storeId = storeId,
                    privateData = ProductPrivateData(unitCost = unitCost),
                    legacyPrivateStock = stock,
                    isSellerOnly = false
                ).copy(stock = stock, unitCost = unitCost, inStock = stock > 0)

                val existingCreatedAt = doc.getTimestamp("createdAt")
                if ((hasLegacyUnitCost || missingStockOnMain || needsCommission || needsInStock || needsPrivate) && existingCreatedAt != null) {
                    migratedCount++
                    if (writtenPaths.size < 6) writtenPaths.add(doc.reference.path)
                    val cleanPayload = mapOf(
                        "storeId" to storeId,
                        "name" to mapped.name.trim().ifBlank { "Producto" }.take(80),
                        "category" to mapped.category.trim().take(40),
                        "description" to mapped.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
                        "photoUrl" to mapped.photoUrl.trim().take(600),
                        "detectedColors" to mapped.detectedColors.take(6),
                        "stock" to stock,
                        "inStock" to (stock > 0),
                        "minStock" to minStock,
                        "salePrice" to mapped.salePrice.coerceAtLeast(0.0),
                        "commission" to mapOf(
                            "type" to mapped.commission.normalizedType(),
                            "value" to mapped.commission.value.coerceAtLeast(0.0),
                            "enabled" to mapped.commission.enabled
                        ),
                        "fixedSellerProfit" to mapped.effectiveSellerProfitPerUnit(),
                        "visible" to mapped.visible,
                        "allowPreOrderWithoutStock" to mapped.allowPreOrderWithoutStock,
                        "preOrderDepositAmount" to mapped.preOrderDepositAmount.coerceAtLeast(0.0),
                        "lowStockAlertSent" to mapped.lowStockAlertSent,
                        "active" to mapped.active,
                        "updatedAtMs" to nowMs,
                        "createdAt" to existingCreatedAt,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(doc.reference, cleanPayload)
                    batch.set(
                        privRef,
                        mapOf(
                            "unitCost" to unitCost,
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            if (migratedCount > 0) {
                batch.commit().await()
            }
            Result.success(migratedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, writtenPaths.joinToString(";").ifBlank { storeRef.path })
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    /**
     * Limpieza idempotente por tienda (puede ejecutarla Dueño, Admin o Superusuario):
     * elimina `showStockQuantityInCatalog` y `pinCode` de `stores/{storeId}` en un batch
     * y resguarda `pinCode` en `stores/{storeId}/private/data` si no existe allí aún.
     */
    suspend fun cleanupLegacyStoreFieldsForStore(storeId: String): Result<Boolean> {
        val storeRef = db.collection("stores").document(storeId)
        return try {
            requireUserId()
            val doc = storeRef.get().await()
            if (!doc.exists()) return Result.success(false)
            val hasLegacyStockFlag = doc.contains("showStockQuantityInCatalog")
            val hasLegacyPin = doc.contains("pinCode")
            if (!hasLegacyStockFlag && !hasLegacyPin) {
                return Result.success(false)
            }
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()
            val updates = mutableMapOf<String, Any>(
                "updatedAtMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (hasLegacyStockFlag) {
                updates["showStockQuantityInCatalog"] = FieldValue.delete()
            }
            if (hasLegacyPin) {
                val rawPin = doc.get("pinCode")?.toString().orEmpty()
                val privateRef = storeRef.collection("private").document("data")
                val privSnap = runCatching { privateRef.get().await() }.getOrNull()
                if (privSnap == null || !privSnap.exists()) {
                    batch.set(privateRef, buildStorePrivatePayload(pinCode = rawPin, nowMs = nowMs))
                }
                updates["pinCode"] = FieldValue.delete()
            }
            batch.update(storeRef, updates)
            batch.commit().await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.WRITE, storeRef.path))
        }
    }

    /**
     * Migración global de Superusuario (`isSuper()`):
     * elimina campos legados (`showStockQuantityInCatalog` y `pinCode`) de todos los `stores/{storeId}`
     * existentes en un batch y resguarda `pinCode` en `stores/{storeId}/private/data`.
     */
    suspend fun cleanupLegacyStoreFieldsAsSuperuser(): Result<Int> {
        return try {
            requireUserId()
            val storeDocs = db.collection("stores").get().await().documents
            val dirtyDocs = storeDocs.filter { doc ->
                doc.contains("showStockQuantityInCatalog") || doc.contains("pinCode")
            }
            if (dirtyDocs.isEmpty()) {
                return Result.success(0)
            }

            val nowMs = System.currentTimeMillis()
            var updatedStores = 0

            // Hasta 2 operaciones por tienda -> bloques de 200 (< 500 límite de Firestore por batch)
            for (chunk in dirtyDocs.chunked(200)) {
                val batch = db.batch()
                for (doc in chunk) {
                    val hasLegacyStockFlag = doc.contains("showStockQuantityInCatalog")
                    val hasLegacyPin = doc.contains("pinCode")
                    val updates = mutableMapOf<String, Any>(
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (hasLegacyStockFlag) {
                        updates["showStockQuantityInCatalog"] = FieldValue.delete()
                    }
                    if (hasLegacyPin) {
                        val rawPin = doc.get("pinCode")?.toString().orEmpty()
                        val privateRef = doc.reference.collection("private").document("data")
                        val privSnap = runCatching { privateRef.get().await() }.getOrNull()
                        if (privSnap == null || !privSnap.exists()) {
                            batch.set(privateRef, buildStorePrivatePayload(pinCode = rawPin, nowMs = nowMs))
                        }
                        updates["pinCode"] = FieldValue.delete()
                    }
                    batch.update(doc.reference, updates)
                    updatedStores++
                }
                batch.commit().await()
            }

            Result.success(updatedStores)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(wrapFirestoreFailure(e, OperationType.WRITE, "stores"))
        }
    }

    /**
     * Registra la venta mediante `WriteBatch` (sin `runTransaction`) usando
     * `FieldValue.increment(...)` para que funcione offline en caché persistente y se
     * sincronice automáticamente al volver la señal.
     *
     * Si el commit falla inmediatamente (ej. online con regla rechazada) o más tarde
     * al reconectar, invoca `onDeferredCommitFailure` con el error exacto.
     */
    suspend fun completeSaleTransaction(
        storeId: String,
        cartLines: List<CartLineItem>,
        sellerMember: StoreMember?,
        sale: KazitaSale,
        isManager: Boolean = true,
        appliedPromoUsageCounts: Map<String, Int> = emptyMap(),
        isOfflineHint: Boolean = false,
        onDeferredCommitSuccess: () -> Unit = {},
        onDeferredCommitFailure: (String) -> Unit = {}
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val saleRef = storeRef.collection("sales").document(sale.id)
        return try {
            requireUserId()
            val cleanSellerEmail = sale.sellerEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()

            val qtyByProductId = linkedMapOf<String, Int>()
            val qtyByVariantKey = linkedMapOf<Pair<String, String>, Int>()
            val prodById = linkedMapOf<String, KazitaProduct>()
            val lineByVariantKey = linkedMapOf<Pair<String, String>, CartLineItem>()
            cartLines.forEach { line ->
                if (line.quantity <= 0) {
                    throw IllegalStateException("Cantidad inválida para ${line.displayName}.")
                }
                prodById.putIfAbsent(line.product.id, line.product)
                qtyByProductId[line.product.id] = (qtyByProductId[line.product.id] ?: 0) + line.quantity
                if (line.variantId.isNotBlank()) {
                    val vKey = line.product.id to line.variantId
                    lineByVariantKey.putIfAbsent(vKey, line)
                    qtyByVariantKey[vKey] = (qtyByVariantKey[vKey] ?: 0) + line.quantity
                }
            }
            qtyByVariantKey.forEach { (vKey, vQty) ->
                val (pid, vid) = vKey
                val sampleLine = lineByVariantKey.getValue(vKey)
                val vStock = sampleLine.variantStock
                if (vStock != null && vStock < vQty) {
                    throw IllegalStateException("Stock insuficiente para ${sampleLine.displayName} (disponible: $vStock).")
                }
                val varRef = storeRef.collection("products").document(pid).collection("variants").document(vid)
                batch.update(
                    varRef,
                    mapOf(
                        "stock" to FieldValue.increment(-vQty.toLong()),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            qtyByProductId.forEach { (pid, totalQty) ->
                val prod = prodById.getValue(pid)
                if (prod.stock < totalQty) {
                    throw IllegalStateException("Stock insuficiente para ${prod.name} (disponible: ${prod.stock}).")
                }
                val prodRef = storeRef.collection("products").document(pid)
                batch.update(
                    prodRef,
                    mapOf(
                        "stock" to FieldValue.increment(-totalQty.toLong()),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (sellerMember != null && sellerMember.id != GENERAL_POOL_SELLER_ID) {
                val sellerRef = storeRef.collection("members").document(sellerMember.id)
                batch.update(
                    sellerRef,
                    mapOf(
                        "todaySalesTotal" to FieldValue.increment(sale.totalAmount.coerceAtLeast(0.0)),
                        "todayFixedProfitTotal" to FieldValue.increment(sale.sellerProfitEarned.coerceAtLeast(0.0)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val pendingBalance = sale.resolvedBalancePending()
            if (sale.clientId.isNotBlank()) {
                val clientRef = storeRef.collection("clients").document(sale.clientId)
                val lastProdName = sale.resolvedLineItems().firstOrNull()?.productName?.trim()?.take(100)
                    ?: sale.itemsSummary.trim().take(100)
                val clientUpdates = mutableMapOf<String, Any>(
                    "lastPurchaseAtMs" to sale.createdAtMs,
                    "purchaseCount" to FieldValue.increment(1L),
                    "totalSpent" to FieldValue.increment(sale.totalAmount.coerceAtLeast(0.0)),
                    "lastProductName" to lastProdName,
                    "lastOrderAtMs" to sale.createdAtMs,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (pendingBalance > 0.01) {
                    clientUpdates["creditBalance"] = FieldValue.increment(pendingBalance)
                }
                batch.update(clientRef, clientUpdates)
            }

            val dayKey = formatDayKey(sale.createdAtMs)
            val dailyRef = storeRef.collection("daily").document(dayKey)
            batch.set(
                dailyRef,
                mapOf(
                    "storeId" to storeId,
                    "dayKey" to dayKey,
                    "salesCount" to FieldValue.increment(1L),
                    "totalSold" to FieldValue.increment(sale.totalAmount.coerceAtLeast(0.0)),
                    "totalCollected" to FieldValue.increment(sale.resolvedAmountPaid()),
                    "totalCreditCreated" to FieldValue.increment(pendingBalance),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )

            val statsSummaryRef = storeRef.collection("stats").document("summary")
            batch.set(
                statsSummaryRef,
                mapOf(
                    "lastActivityAtMs" to sale.createdAtMs.coerceAtLeast(0L),
                    "lastSaleAtMs" to sale.createdAtMs.coerceAtLeast(0L),
                    "lastDayKey" to dayKey,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "days" to mapOf(
                        dayKey to mapOf(
                            "count" to FieldValue.increment(1L),
                            "total" to FieldValue.increment(sale.totalAmount.coerceAtLeast(0.0))
                        )
                    )
                ),
                SetOptions.merge()
            )

            // IMPORTANTE: Nunca incluir unitCost ni costos en `sales` ni en `lineItems`.
            val safeLineMaps = sale.resolvedLineItems().map { line ->
                buildMap<String, Any> {
                    put("productId", line.productId.take(120))
                    put("productName", line.productName.trim().take(100))
                    put("quantity", line.quantity.coerceAtLeast(1))
                    put("unitPrice", line.unitPrice.coerceAtLeast(0.0))
                    put("subtotal", line.subtotal.coerceAtLeast(0.0))
                    if (line.promoId.isNotBlank()) {
                        put("promoId", line.promoId.trim().take(120))
                    }
                    if (line.promoDiscount > 0.0) {
                        put("promoDiscount", line.promoDiscount.coerceAtLeast(0.0))
                    }
                    if (line.returnedQuantity > 0) {
                        put("returnedQuantity", line.returnedQuantity)
                    }
                    if (line.commissionAmount > 0.0) {
                        put("commissionAmount", line.commissionAmount.coerceAtLeast(0.0))
                    }
                    if (line.variantId.isNotBlank()) {
                        put("variantId", line.variantId.trim().take(64))
                    }
                    if (line.variantLabel.isNotBlank()) {
                        put("variantLabel", line.variantLabel.trim().take(MAX_VARIANT_LABEL_CHARS))
                    }
                    if (kotlin.math.abs(line.lineAdjustment) >= 0.01) {
                        put("lineAdjustment", line.lineAdjustment)
                    }
                }
            }

            val normalizedCode = normalizeDiscountCode(sale.discountCode)
            val safeDiscountAmt = if (normalizedCode.isNotBlank()) sale.discountAmount.coerceAtLeast(0.0) else 0.0
            if (normalizedCode.isNotBlank() && safeDiscountAmt > 0.0) {
                val codeRef = storeRef.collection("discount_codes").document(normalizedCode)
                batch.update(
                    codeRef,
                    mapOf(
                        "usedCount" to FieldValue.increment(1L),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            appliedPromoUsageCounts.forEach { (promoId, times) ->
                val cleanPromoId = promoId.trim()
                val safeTimes = times.coerceIn(0, 50)
                if (cleanPromoId.isNotBlank() && safeTimes > 0) {
                    val promoRef = storeRef.collection("promotions").document(cleanPromoId)
                    batch.update(
                        promoRef,
                        mapOf(
                            "usedCount" to FieldValue.increment(safeTimes.toLong()),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val salePayload = mutableMapOf<String, Any>(
                "storeId" to storeId,
                "sellerId" to sale.sellerId,
                "sellerEmail" to cleanSellerEmail.take(120),
                "sellerName" to sale.sellerName.trim().take(60),
                "itemsSummary" to sale.itemsSummary.trim().take(240),
                "lineItems" to safeLineMaps,
                "totalAmount" to sale.totalAmount.coerceAtLeast(0.0),
                "paymentMethodRaw" to sale.resolvedPaymentMethod().name,
                "paymentStatusRaw" to sale.resolvedPaymentStatus().name,
                "amountPaid" to sale.resolvedAmountPaid(),
                "balancePending" to pendingBalance,
                "clientId" to sale.clientId.take(120),
                "clientName" to sale.clientName.trim().take(80),
                "clientPhone" to sale.clientPhone.trim().take(40),
                "sellerProfitEarned" to sale.sellerProfitEarned.coerceAtLeast(0.0),
                "discountCode" to normalizedCode,
                "discountAmount" to safeDiscountAmt,
                "createdAtMs" to sale.createdAtMs,
                "updatedAtMs" to nowMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (sale.promoDiscountAmount > 0.0) {
                salePayload["promoDiscountAmount"] = sale.promoDiscountAmount.coerceAtLeast(0.0)
            }
            if (sale.promoSummary.isNotBlank()) {
                salePayload["promoSummary"] = sale.promoSummary.trim().take(160)
            }
            if (sale.source.isNotBlank()) {
                salePayload["source"] = sale.source.trim().take(32)
            }
            if (sale.sourceRef.isNotBlank()) {
                salePayload["sourceRef"] = sale.sourceRef.trim().take(120)
            }
            if (sale.giftCardCode.isNotBlank()) {
                salePayload["giftCardCode"] = sale.giftCardCode.trim().uppercase().take(12)
            }
            if (sale.giftCardAppliedAmount > 0.0) {
                salePayload["giftCardAppliedAmount"] = sale.giftCardAppliedAmount.coerceAtLeast(0.0)
            }
            if (sale.paymentMethodId.isNotBlank()) {
                salePayload["paymentMethodId"] = sale.paymentMethodId.trim().take(24)
            }
            if (sale.paymentMethodLabel.isNotBlank()) {
                salePayload["paymentMethodLabel"] = sale.paymentMethodLabel.trim().take(com.example.data.model.MAX_PAYMENT_METHOD_NAME_CHARS)
            }
            if (kotlin.math.abs(sale.paymentAdjustment) >= 0.01) {
                salePayload["paymentAdjustment"] = sale.paymentAdjustment
            }
            sale.installmentPlan?.let { plan ->
                salePayload["installmentPlan"] = plan.toFirestoreMap()
            }
            if (sale.hasCommissionSnapshot) {
                salePayload["hasCommissionSnapshot"] = true
                salePayload["commissionTotal"] = sale.commissionTotal.coerceAtLeast(0.0)
            }
            salePayload["returnedTotal"] = sale.returnedTotal.coerceAtLeast(0.0)
            salePayload["returnStatusRaw"] = sale.resolvedReturnStatus().name
            batch.set(saleRef, salePayload)

            val handled = AtomicBoolean(false)
            val commitTask = batch.commit()
            commitTask.addOnSuccessListener {
                if (handled.compareAndSet(false, true)) {
                    onDeferredCommitSuccess()
                }
            }
            commitTask.addOnFailureListener { err ->
                if (handled.compareAndSet(false, true)) {
                    val msg = buildDetailedFirestoreDiagnostic(err, OperationType.WRITE, saleRef.path)
                    onDeferredCommitFailure(msg)
                }
            }

            if (!isOfflineHint) {
                // Esperamos brevemente por si el servidor rechaza en el acto (ej. online con regla inválida);
                // si excede la ventana o estamos sin señal, queda en cola offline con hasPendingWrites().
                withTimeoutOrNull(2_000L) {
                    commitTask.await()
                }
                if (commitTask.isComplete && !commitTask.isSuccessful) {
                    val err = commitTask.exception ?: IllegalStateException("Error al guardar venta en Firestore.")
                    handled.set(true)
                    handleFirestoreError(err, OperationType.WRITE, saleRef.path)
                    return Result.failure(err)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, saleRef.path)
            Result.failure(e)
        }
    }

    /**
     * Registra una devolución parcial sobre una venta (solo gerencia) manteniendo prorrateo de
     * promociones (`promoDiscount`), comisiones del vendedor y reposición de stock.
     */
    suspend fun applyPartialSaleReturnBatch(
        storeId: String,
        originalSale: KazitaSale,
        returnCalc: SaleReturnCalculation,
        sellerMember: StoreMember?,
        returnStockToInventory: Boolean
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val saleRef = storeRef.collection("sales").document(originalSale.id)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()

            val nextTotal = returnCalc.remainingTotalAmount.coerceAtLeast(0.0)
            val prevPaid = originalSale.resolvedAmountPaid()
            val nextPaid = minOf(prevPaid, nextTotal).coerceAtLeast(0.0)
            val nextPending = (nextTotal - nextPaid).coerceAtLeast(0.0)
            val nextStatus = when {
                nextPending <= 0.01 -> SalePaymentStatus.PAGADA
                nextPaid > 0.01 -> SalePaymentStatus.PARCIAL
                else -> SalePaymentStatus.PENDIENTE
            }
            val nextLinesSummary = returnCalc.remainingLines.joinToString(", ") { "${it.quantity}x ${it.productName}" }
                .ifBlank { "Devolución" }
                .take(240)
            val safeRemainingLineMaps = returnCalc.remainingLines.map { line ->
                buildMap<String, Any> {
                    put("productId", line.productId.take(120))
                    put("productName", line.productName.trim().take(100))
                    put("quantity", line.quantity.coerceAtLeast(1))
                    put("unitPrice", line.unitPrice.coerceAtLeast(0.0))
                    put("subtotal", line.subtotal.coerceAtLeast(0.0))
                    if (line.promoId.isNotBlank()) put("promoId", line.promoId.trim().take(120))
                    if (line.promoDiscount > 0.0) put("promoDiscount", line.promoDiscount.coerceAtLeast(0.0))
                    if (line.variantId.isNotBlank()) put("variantId", line.variantId.trim().take(64))
                    if (line.variantLabel.isNotBlank()) put("variantLabel", line.variantLabel.trim().take(MAX_VARIANT_LABEL_CHARS))
                    if (kotlin.math.abs(line.lineAdjustment) >= 0.01) put("lineAdjustment", line.lineAdjustment)
                }
            }
            val nextPromoDiscount = returnCalc.remainingLines.sumOf { it.promoDiscount.coerceAtLeast(0.0) }
            val nextCodeDiscount = if (originalSale.totalAmount > 0.01 && originalSale.discountAmount > 0.01) {
                kotlin.math.round((originalSale.discountAmount * (nextTotal / originalSale.totalAmount)) * 100.0) / 100.0
            } else 0.0

            batch.update(
                saleRef,
                mapOf(
                    "lineItems" to safeRemainingLineMaps,
                    "itemsSummary" to nextLinesSummary,
                    "totalAmount" to nextTotal,
                    "amountPaid" to nextPaid,
                    "balancePending" to nextPending,
                    "paymentStatusRaw" to nextStatus.name,
                    "sellerProfitEarned" to returnCalc.remainingSellerProfit.coerceAtLeast(0.0),
                    "promoDiscountAmount" to nextPromoDiscount.coerceAtLeast(0.0),
                    "discountAmount" to nextCodeDiscount.coerceAtLeast(0.0),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (returnStockToInventory) {
                val qtyByProd = linkedMapOf<String, Int>()
                val qtyByVariant = linkedMapOf<Pair<String, String>, Int>()
                returnCalc.lineSummaries.forEach { summary ->
                    val pid = summary.line.productId.trim()
                    val vid = summary.line.variantId.trim()
                    if (pid.isNotBlank() && summary.returnQuantity > 0) {
                        qtyByProd[pid] = (qtyByProd[pid] ?: 0) + summary.returnQuantity
                        if (vid.isNotBlank()) {
                            val key = pid to vid
                            qtyByVariant[key] = (qtyByVariant[key] ?: 0) + summary.returnQuantity
                        }
                    }
                }
                qtyByVariant.forEach { (key, addQty) ->
                    val (pid, vid) = key
                    batch.update(
                        storeRef.collection("products").document(pid).collection("variants").document(vid),
                        mapOf(
                            "stock" to FieldValue.increment(addQty.toLong()),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                qtyByProd.forEach { (pid, addQty) ->
                    batch.update(
                        storeRef.collection("products").document(pid),
                        mapOf(
                            "stock" to FieldValue.increment(addQty.toLong()),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            if (sellerMember != null && sellerMember.id != GENERAL_POOL_SELLER_ID) {
                val sellerSnap = storeRef.collection("members").document(sellerMember.id).get().await()
                if (sellerSnap.exists()) {
                    val curSales = (sellerSnap.getDouble("todaySalesTotal") ?: 0.0).coerceAtLeast(0.0)
                    val curProfit = (sellerSnap.getDouble("todayFixedProfitTotal") ?: 0.0).coerceAtLeast(0.0)
                    batch.update(
                        storeRef.collection("members").document(sellerMember.id),
                        mapOf(
                            "todaySalesTotal" to (curSales - returnCalc.totalRefundAmount).coerceAtLeast(0.0),
                            "todayFixedProfitTotal" to (curProfit - returnCalc.totalSellerProfitDelta).coerceAtLeast(0.0),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            if (originalSale.clientId.isNotBlank()) {
                val clientSnap = storeRef.collection("clients").document(originalSale.clientId).get().await()
                if (clientSnap.exists()) {
                    val prevPending = originalSale.resolvedBalancePending()
                    val creditDelta = (prevPending - nextPending).coerceAtLeast(0.0)
                    val curCredit = (clientSnap.getDouble("creditBalance") ?: 0.0).coerceAtLeast(0.0)
                    val curSpent = (clientSnap.getDouble("totalSpent") ?: 0.0).coerceAtLeast(0.0)
                    batch.update(
                        storeRef.collection("clients").document(originalSale.clientId),
                        mapOf(
                            "creditBalance" to (curCredit - creditDelta).coerceAtLeast(0.0),
                            "totalSpent" to (curSpent - returnCalc.totalRefundAmount).coerceAtLeast(0.0),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val dayKey = formatDayKey(originalSale.createdAtMs.takeIf { it > 0L } ?: nowMs)
            val dailyRef = storeRef.collection("daily").document(dayKey)
            val paidDelta = (prevPaid - nextPaid).coerceAtLeast(0.0)
            val creditDelta = (originalSale.resolvedBalancePending() - nextPending).coerceAtLeast(0.0)
            batch.set(
                dailyRef,
                mapOf(
                    "storeId" to storeId,
                    "dayKey" to dayKey,
                    "totalSold" to FieldValue.increment(-returnCalc.totalRefundAmount.coerceAtLeast(0.0)),
                    "totalCollected" to FieldValue.increment(-paidDelta),
                    "totalCreditCreated" to FieldValue.increment(-creditDelta),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, saleRef.path)
            Result.failure(e)
        }
    }

    /**
     * Registra un cobro parcial o total sobre una venta a cuenta en UN `WriteBatch`:
     * 1) Crea el documento inmutable `stores/{storeId}/sales/{saleId}/payments/{paymentId}`
     * 2) Actualiza parcialmente `sales/{saleId}` (`amountPaid`, `balancePending`, `paymentStatusRaw`)
     * 3) Decrementa `creditBalance` del cliente asociado (si hay `clientId`)
     * 4) Suma el recupero a `stores/{storeId}/daily/{dayKey}`
     */
    suspend fun recordSaleCollectionBatch(
        storeId: String,
        sale: KazitaSale,
        payment: SalePaymentRecord,
        newAmountPaid: Double,
        newBalancePending: Double,
        newStatus: SalePaymentStatus
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val saleRef = storeRef.collection("sales").document(sale.id)
        val paymentRef = saleRef.collection("payments").document(payment.id)
        return try {
            val uid = requireUserId()
            val cleanRecorderEmail = payment.recordedByEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()

            batch.set(
                paymentRef,
                mapOf(
                    "storeId" to storeId,
                    "saleId" to sale.id,
                    "clientId" to sale.clientId.take(120),
                    "saleSellerEmail" to sale.sellerEmail.trim().lowercase().take(120),
                    "entryType" to SALE_PAYMENT_ENTRY_PAYMENT,
                    "amount" to payment.amount.coerceAtLeast(0.01),
                    "paymentMethodRaw" to payment.paymentMethod.name,
                    "note" to payment.note.trim().take(200),
                    "voidedPaymentId" to "",
                    "recordedByUid" to uid,
                    "recordedByEmail" to cleanRecorderEmail.take(120),
                    "recordedByName" to payment.recordedByName.trim().take(60),
                    "createdAtMs" to payment.createdAtMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                saleRef,
                mapOf(
                    "amountPaid" to newAmountPaid.coerceIn(0.0, sale.totalAmount),
                    "balancePending" to newBalancePending.coerceIn(0.0, sale.totalAmount),
                    "paymentStatusRaw" to newStatus.name,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (sale.clientId.isNotBlank()) {
                val clientRef = storeRef.collection("clients").document(sale.clientId)
                batch.update(
                    clientRef,
                    mapOf(
                        "creditBalance" to FieldValue.increment(-payment.amount.coerceAtLeast(0.0)),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val dayKey = formatDayKey(nowMs)
            val dailyRef = storeRef.collection("daily").document(dayKey)
            batch.set(
                dailyRef,
                mapOf(
                    "storeId" to storeId,
                    "dayKey" to dayKey,
                    "collectionsRecovered" to FieldValue.increment(payment.amount.coerceAtLeast(0.0)),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, paymentRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateSalesClientMetadata(
        storeId: String,
        saleIds: List<String>,
        clientId: String,
        clientName: String,
        clientPhone: String,
        addedClientCreditBalance: Double = 0.0
    ): Result<Unit> {
        if (saleIds.isEmpty()) return Result.success(Unit)
        val storeRef = db.collection("stores").document(storeId)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val cleanClientId = clientId.trim().take(120)
            val cleanClientName = clientName.trim().take(80)
            val cleanClientPhone = clientPhone.trim().take(40)
            val batch = db.batch()
            saleIds.distinct().forEach { saleId ->
                val saleRef = storeRef.collection("sales").document(saleId)
                batch.update(
                    saleRef,
                    mapOf(
                        "clientId" to cleanClientId,
                        "clientName" to cleanClientName,
                        "clientPhone" to cleanClientPhone,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (cleanClientId.isNotBlank() && addedClientCreditBalance > 0.001) {
                val clientRef = storeRef.collection("clients").document(cleanClientId)
                batch.update(
                    clientRef,
                    mapOf(
                        "creditBalance" to FieldValue.increment(addedClientCreditBalance),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, storeRef.collection("sales").path)
            Result.failure(e)
        }
    }

    /**
     * Anulación compensatoria (`OWNER` / `ADMIN` / `SUPERUSER`) manteniendo `payments` inmutable:
     * agrega un registro `entryType = "VOID"` con `voidedPaymentId` y revierte saldo de venta y cliente.
     */
    suspend fun voidSaleCollectionBatch(
        storeId: String,
        sale: KazitaSale,
        voidRecord: SalePaymentRecord,
        revertedAmountPaid: Double,
        revertedBalancePending: Double,
        revertedStatus: SalePaymentStatus
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val saleRef = storeRef.collection("sales").document(sale.id)
        val voidRef = saleRef.collection("payments").document(voidRecord.id)
        return try {
            val uid = requireUserId()
            val cleanRecorderEmail = voidRecord.recordedByEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()

            batch.set(
                voidRef,
                mapOf(
                    "storeId" to storeId,
                    "saleId" to sale.id,
                    "clientId" to sale.clientId.take(120),
                    "saleSellerEmail" to sale.sellerEmail.trim().lowercase().take(120),
                    "entryType" to SALE_PAYMENT_ENTRY_VOID,
                    "amount" to voidRecord.amount.coerceAtLeast(0.01),
                    "paymentMethodRaw" to voidRecord.paymentMethod.name,
                    "note" to voidRecord.note.trim().take(200),
                    "voidedPaymentId" to voidRecord.voidedPaymentId.take(120),
                    "recordedByUid" to uid,
                    "recordedByEmail" to cleanRecorderEmail.take(120),
                    "recordedByName" to voidRecord.recordedByName.trim().take(60),
                    "createdAtMs" to voidRecord.createdAtMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                saleRef,
                mapOf(
                    "amountPaid" to revertedAmountPaid.coerceIn(0.0, sale.totalAmount),
                    "balancePending" to revertedBalancePending.coerceIn(0.0, sale.totalAmount),
                    "paymentStatusRaw" to revertedStatus.name,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (sale.clientId.isNotBlank()) {
                val clientRef = storeRef.collection("clients").document(sale.clientId)
                batch.update(
                    clientRef,
                    mapOf(
                        "creditBalance" to FieldValue.increment(voidRecord.amount.coerceAtLeast(0.0)),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val dayKey = formatDayKey(nowMs)
            val dailyRef = storeRef.collection("daily").document(dayKey)
            batch.set(
                dailyRef,
                mapOf(
                    "storeId" to storeId,
                    "dayKey" to dayKey,
                    "collectionsRecovered" to FieldValue.increment(-voidRecord.amount.coerceAtLeast(0.0)),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, voidRef.path)
            Result.failure(e)
        }
    }

    suspend fun completePreOrderDeliveryTransaction(
        storeId: String,
        preOrder: KazitaPreOrder,
        sellerMember: StoreMember?,
        sale: KazitaSale,
        isManager: Boolean = true
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val prodRef = storeRef.collection("products").document(preOrder.productId)
        val privRef = prodRef.collection("private").document("data")
        val poRef = storeRef.collection("pre_orders").document(preOrder.id)
        val saleRef = storeRef.collection("sales").document(sale.id)
        return try {
            requireUserId()
            val cleanSellerEmail = sale.sellerEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            db.runTransaction { tx ->
                val prodSnap = if (preOrder.productId.isNotBlank()) tx.get(prodRef) else null
                val privSnap = if (isManager && prodSnap != null && prodSnap.exists()) tx.get(privRef) else null
                val poSnap = tx.get(poRef)
                val sellerRef = sellerMember?.takeIf { it.id != GENERAL_POOL_SELLER_ID }
                    ?.let { storeRef.collection("members").document(it.id) }
                val sellerSnap = sellerRef?.let { tx.get(it) }

                if (!poSnap.exists()) {
                    throw IllegalStateException("El encargo ya no existe.")
                }
                val nowMs = System.currentTimeMillis()
                if (prodSnap != null && prodSnap.exists()) {
                    if (!isManager) {
                        val hasStockField = prodSnap.contains("stock")
                        val sellerStock = (prodSnap.getLong("stock") ?: 0L).toInt()
                        val prodInStock = prodSnap.getBoolean("inStock") ?: (sellerStock > 0)
                        if (preOrder.quantity <= 0) {
                            throw IllegalStateException("Cantidad inválida en el encargo.")
                        }
                        if (hasStockField) {
                            if (sellerStock < preOrder.quantity) {
                                throw IllegalStateException("Stock insuficiente (${sellerStock} u.) para entregar ${preOrder.quantity} u.")
                            }
                            val nextStock = (sellerStock - preOrder.quantity).coerceAtLeast(0)
                            val nextInStock = nextStock > 0
                            tx.update(
                                prodRef,
                                mapOf(
                                    "stock" to nextStock,
                                    "inStock" to nextInStock,
                                    "updatedAtMs" to nowMs,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        } else if (!prodInStock) {
                            throw IllegalStateException("El producto figura agotado. Pide a un dueño/admin reponer stock antes de entregar.")
                        }
                    } else {
                        val currentStock = when {
                            prodSnap.contains("stock") -> (prodSnap.getLong("stock") ?: 0L).toInt()
                            privSnap != null && privSnap.exists() -> (privSnap.getLong("stock") ?: 0L).toInt()
                            else -> 0
                        }
                        val currentUnitCost = if (privSnap != null && privSnap.exists()) {
                            privSnap.getDouble("unitCost") ?: 0.0
                        } else {
                            prodSnap.getDouble("unitCost") ?: 0.0
                        }
                        if (currentStock < preOrder.quantity) {
                            throw IllegalStateException("Stock insuficiente (${currentStock} u.) para entregar ${preOrder.quantity} u.")
                        }
                        val minStock = (prodSnap.getLong("minStock") ?: 0L).toInt()
                        val nextStock = currentStock - preOrder.quantity
                        val nextLowSent = nextStock <= minStock
                        val nextInStock = nextStock > 0

                        tx.update(
                            prodRef,
                            mapOf(
                                "stock" to nextStock,
                                "inStock" to nextInStock,
                                "lowStockAlertSent" to nextLowSent,
                                "unitCost" to FieldValue.delete(),
                                "updatedAtMs" to nowMs,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        if (privSnap == null || !privSnap.exists() || privSnap.contains("stock") || privSnap.contains("minStock")) {
                            tx.set(
                                privRef,
                                mapOf(
                                    "unitCost" to currentUnitCost.coerceAtLeast(0.0),
                                    "updatedAtMs" to nowMs,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                }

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
                val safePoLines = sale.resolvedLineItems().map { line ->
                    mapOf(
                        "productId" to line.productId.take(120),
                        "productName" to line.productName.trim().take(100),
                        "quantity" to line.quantity.coerceAtLeast(1),
                        "unitPrice" to line.unitPrice.coerceAtLeast(0.0),
                        "subtotal" to line.subtotal.coerceAtLeast(0.0)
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
                        "lineItems" to safePoLines,
                        "totalAmount" to sale.totalAmount.coerceAtLeast(0.0),
                        "paymentMethodRaw" to sale.resolvedPaymentMethod().name,
                        "paymentStatusRaw" to SalePaymentStatus.PAGADA.name,
                        "amountPaid" to sale.totalAmount.coerceAtLeast(0.0),
                        "balancePending" to 0.0,
                        "clientId" to "",
                        "clientName" to preOrder.customerName.trim().take(80),
                        "clientPhone" to preOrder.customerPhone.trim().take(40),
                        "sellerProfitEarned" to sale.sellerProfitEarned.coerceAtLeast(0.0),
                        "createdAtMs" to sale.createdAtMs,
                        "updatedAtMs" to nowMs,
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
                val preOrderPayload = mutableMapOf<String, Any>(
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
                if (preOrder.source.isNotBlank()) {
                    preOrderPayload["source"] = preOrder.source.trim().take(32)
                }
                if (preOrder.sourceRef.isNotBlank()) {
                    preOrderPayload["sourceRef"] = preOrder.sourceRef.trim().take(120)
                }
                docRef.set(preOrderPayload).await()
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
            val uid = requireUserId()
            val cleanSellerEmail = client.sellerEmail.trim().lowercase().ifBlank { requireVerifiedEmail() }
            if (isNew) {
                docRef.set(
                    mapOf(
                        "storeId" to storeId,
                        "createdBy" to client.createdBy.ifBlank { uid }.take(128),
                        "vendedorId" to client.vendedorId.take(128),
                        "sellerId" to client.sellerId.take(80),
                        "sellerEmail" to cleanSellerEmail.take(120),
                        "sellerName" to client.sellerName.trim().take(60),
                        "name" to client.name.trim().take(80),
                        "contact" to client.contact.trim().take(40),
                        "notes" to client.notes.trim().take(300),
                        "preOrderCount" to client.preOrderCount.coerceAtLeast(0),
                        "creditBalance" to client.creditBalance.coerceAtLeast(0.0),
                        "lastOrderAtMs" to client.lastOrderAtMs.coerceAtLeast(0L),
                        "lastPurchaseAtMs" to client.lastPurchaseAtMs.coerceAtLeast(0L),
                        "purchaseCount" to client.purchaseCount.coerceAtLeast(0),
                        "totalSpent" to client.totalSpent.coerceAtLeast(0.0),
                        "lastProductName" to client.lastProductName.trim().take(100),
                        "lastContactedAtMs" to client.lastContactedAtMs.coerceAtLeast(0L),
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

    suspend fun markClientReactivationContacted(
        storeId: String,
        clientId: String,
        contactedAtMs: Long
    ): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("clients").document(clientId)
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "lastContactedAtMs" to contactedAtMs.coerceAtLeast(0L),
                    "updatedAtMs" to contactedAtMs.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun batchUpdateClientPurchaseStats(
        storeId: String,
        clients: List<StoreClient>
    ): Result<Unit> {
        if (clients.isEmpty()) return Result.success(Unit)
        val col = db.collection("stores").document(storeId).collection("clients")
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            clients.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { cli ->
                    val ref = col.document(cli.id)
                    batch.update(
                        ref,
                        mapOf(
                            "lastPurchaseAtMs" to cli.lastPurchaseAtMs.coerceAtLeast(0L),
                            "purchaseCount" to cli.purchaseCount.coerceAtLeast(0),
                            "totalSpent" to cli.totalSpent.coerceAtLeast(0.0),
                            "lastProductName" to cli.lastProductName.trim().take(100),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, col.path)
            Result.failure(e)
        }
    }

    suspend fun deleteClient(
        storeId: String,
        clientId: String,
        deletedBy: String = "",
        deletedAtMs: Long = System.currentTimeMillis()
    ): Result<Unit> = softDeleteDocument(
        storeId = storeId,
        type = TrashItemType.CLIENT,
        docId = clientId,
        deletedBy = deletedBy,
        deletedAtMs = deletedAtMs
    )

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

    suspend fun fetchAppContactConfig(): AppContactConfig {
        if (!isFirebaseAvailable() || currentFirebaseUser() == null) return AppContactConfig()
        return runCatching {
            val snap = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION)
                .document(KazitaSampleData.APP_CONFIG_CONTACT_DOC)
                .get()
                .await()
            AppContactConfig(
                superuserWhatsapp = sanitizeWhatsappNumber(snap.getString(KazitaSampleData.SUPERUSER_WHATSAPP_FIELD).orEmpty()),
                paymentAlias = snap.getString("paymentAlias").orEmpty().trim(),
                paymentLink = snap.getString("paymentLink").orEmpty().trim(),
                updatedAtMs = snap.getLong("updatedAtMs") ?: 0L
            )
        }.getOrDefault(AppContactConfig())
    }

    fun observeAppContactConfig(): Flow<AppContactConfig> = flow {
        requireUserId()
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION)
            .document(KazitaSampleData.APP_CONFIG_CONTACT_DOC)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    AppContactConfig(
                        superuserWhatsapp = sanitizeWhatsappNumber(snap.getString(KazitaSampleData.SUPERUSER_WHATSAPP_FIELD).orEmpty()),
                        paymentAlias = snap.getString("paymentAlias").orEmpty().trim(),
                        paymentLink = snap.getString("paymentLink").orEmpty().trim(),
                        updatedAtMs = snap.getLong("updatedAtMs") ?: 0L
                    )
                }
                .catch { emit(AppContactConfig()) }
        )
    }

    suspend fun fetchSuperuserWhatsapp(): String = fetchAppContactConfig().superuserWhatsapp

    fun observeSuperuserWhatsapp(): Flow<String> = observeAppContactConfig().map { it.superuserWhatsapp }

    suspend fun saveSuperuserWhatsapp(normalizedDigits: String): Result<String> {
        val clean = sanitizeWhatsappNumber(normalizedDigits)
        if (clean.isNotEmpty() && clean.length !in 8..20) {
            return Result.failure(IllegalArgumentException("Número de WhatsApp inválido. Usa código de país (ej: 5491155551234)."))
        }
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION)
            .document(KazitaSampleData.APP_CONFIG_CONTACT_DOC)
        return try {
            requireUserId()
            val existing = runCatching { docRef.get().await() }.getOrNull()
            val alias = existing?.getString("paymentAlias").orEmpty().trim().take(120)
            val link = existing?.getString("paymentLink").orEmpty().trim().take(500)
            docRef.set(
                mapOf(
                    KazitaSampleData.SUPERUSER_WHATSAPP_FIELD to clean,
                    "paymentAlias" to alias,
                    "paymentLink" to link,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    suspend fun saveAppContactPaymentPreview(
        superuserWhatsapp: String,
        paymentAlias: String,
        paymentLink: String
    ): Result<AppContactConfig> {
        val cleanWa = sanitizeWhatsappNumber(superuserWhatsapp)
        val cleanAlias = paymentAlias.trim().take(120)
        val cleanLink = paymentLink.trim().take(500).takeIf { it.startsWith("https://") }.orEmpty()
        val nowMs = System.currentTimeMillis()
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION)
            .document(KazitaSampleData.APP_CONFIG_CONTACT_DOC)
        return try {
            requireUserId()
            docRef.set(
                mapOf(
                    KazitaSampleData.SUPERUSER_WHATSAPP_FIELD to cleanWa,
                    "paymentAlias" to cleanAlias,
                    "paymentLink" to cleanLink,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(
                AppContactConfig(
                    superuserWhatsapp = cleanWa,
                    paymentAlias = cleanAlias,
                    paymentLink = cleanLink,
                    updatedAtMs = nowMs
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    suspend fun fetchIssuerConfig(): Result<IssuerConfig> {
        if (!isFirebaseAvailable()) return Result.success(IssuerConfig())
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION).document(APP_CONFIG_ISSUER_DOC)
        return try {
            requireUserId()
            val snap = docRef.get().await()
            if (!snap.exists()) return Result.success(IssuerConfig())
            Result.success(
                IssuerConfig(
                    name = snap.getString("name")?.takeIf { it.isNotBlank() } ?: "Kazita",
                    contact = snap.getString("contact").orEmpty(),
                    updatedAtMs = snap.getLong("updatedAtMs") ?: 0L
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveIssuerConfig(config: IssuerConfig): Result<IssuerConfig> {
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION).document(APP_CONFIG_ISSUER_DOC)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val clean = IssuerConfig(
                name = config.name.trim().ifBlank { "Kazita" }.take(120),
                contact = config.contact.trim().take(200),
                updatedAtMs = nowMs
            )
            docRef.set(
                mapOf(
                    "name" to clean.name,
                    "contact" to clean.contact,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    suspend fun fetchPaymentInfoConfig(): Result<PaymentInfoConfig> {
        if (!isFirebaseAvailable()) return Result.success(PaymentInfoConfig())
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION).document(APP_CONFIG_PAYMENT_INFO_DOC)
        return try {
            requireUserId()
            val snap = docRef.get().await()
            if (!snap.exists()) return Result.success(PaymentInfoConfig())
            Result.success(
                PaymentInfoConfig(
                    alias = snap.getString("alias").orEmpty().trim(),
                    cbuCvu = snap.getString("cbuCvu").orEmpty().trim(),
                    holderName = snap.getString("holderName").orEmpty().trim(),
                    bankName = snap.getString("bankName").orEmpty().trim(),
                    paymentLink = snap.getString("paymentLink").orEmpty().trim(),
                    showOnBlockedScreen = snap.getBoolean("showOnBlockedScreen") ?: false,
                    updatedAtMs = snap.getLong("updatedAtMs") ?: 0L
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun savePaymentInfoConfig(
        config: PaymentInfoConfig,
        superuserWhatsappForContactSync: String
    ): Result<PaymentInfoConfig> {
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION).document(APP_CONFIG_PAYMENT_INFO_DOC)
        val cleanLink = config.paymentLink.trim().take(500)
        if (cleanLink.isNotBlank() && !cleanLink.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("El enlace de pago debe empezar con https://"))
        }
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val clean = PaymentInfoConfig(
                alias = config.alias.trim().take(120),
                cbuCvu = config.cbuCvu.trim().take(60),
                holderName = config.holderName.trim().take(120),
                bankName = config.bankName.trim().take(120),
                paymentLink = cleanLink,
                showOnBlockedScreen = config.showOnBlockedScreen,
                updatedAtMs = nowMs
            )
            docRef.set(
                mapOf(
                    "alias" to clean.alias,
                    "cbuCvu" to clean.cbuCvu,
                    "holderName" to clean.holderName,
                    "bankName" to clean.bankName,
                    "paymentLink" to clean.paymentLink,
                    "showOnBlockedScreen" to clean.showOnBlockedScreen,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            saveAppContactPaymentPreview(
                superuserWhatsapp = superuserWhatsappForContactSync,
                paymentAlias = if (clean.showOnBlockedScreen) clean.alias else "",
                paymentLink = if (clean.showOnBlockedScreen) clean.paymentLink else ""
            )
            Result.success(clean)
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
                .orderBy("publishedAtMs", Query.Direction.DESCENDING)
                .limit(50)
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
                "publishedAtMs" to (announcement.publishedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()),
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

    suspend fun setAnnouncementActive(id: String, active: Boolean): Result<Unit> {
        val cleanId = id.trim()
        if (cleanId.isBlank()) return Result.failure(IllegalArgumentException("ID de aviso inválido"))
        val docRef = db.collection("app_announcements").document(cleanId)
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "active" to active,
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

    suspend fun deleteAnnouncement(id: String): Result<Unit> {
        val cleanId = id.trim()
        if (cleanId.isBlank()) return Result.failure(IllegalArgumentException("ID de aviso inválido"))
        val docRef = db.collection("app_announcements").document(cleanId)
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // ==================== WORKSTREAM C: DISCOUNT CODES ====================

    fun observeDiscountCodes(storeId: String): Flow<List<DiscountCode>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/discount_codes"
        val col = db.collection("stores").document(storeId).collection("discount_codes")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.documents.map { doc ->
                        @Suppress("UNCHECKED_CAST")
                        val prodIds = (doc.get("productIds") as? List<*>)
                            ?.mapNotNull { it?.toString()?.trim()?.takeIf { id -> id.isNotBlank() } }
                            .orEmpty()
                        DiscountCode(
                            code = normalizeDiscountCode(doc.id),
                            storeId = doc.getString("storeId") ?: storeId,
                            typeRaw = DiscountCodeType.fromRaw(doc.getString("typeRaw")).name,
                            value = (doc.getDouble("value") ?: 0.0).coerceAtLeast(0.0),
                            active = doc.getBoolean("active") ?: true,
                            startsAtMs = (doc.getLong("startsAtMs") ?: 0L).coerceAtLeast(0L),
                            endsAtMs = (doc.getLong("endsAtMs") ?: 0L).coerceAtLeast(0L),
                            maxUses = (doc.getLong("maxUses") ?: 0L).toInt().coerceAtLeast(0),
                            usedCount = (doc.getLong("usedCount") ?: 0L).toInt().coerceAtLeast(0),
                            minPurchase = (doc.getDouble("minPurchase") ?: 0.0).coerceAtLeast(0.0),
                            scopeRaw = DiscountScopeType.fromRaw(doc.getString("scopeRaw")).name,
                            productIds = prodIds,
                            allowStacking = doc.getBoolean("allowStacking") ?: false,
                            createdAtMs = doc.getLong("createdAtMs") ?: 0L,
                            updatedAtMs = doc.getLong("updatedAtMs") ?: 0L,
                            deleted = doc.getBoolean("deleted") ?: false,
                            deletedAtMs = doc.getLong("deletedAtMs") ?: 0L,
                            deletedBy = doc.getString("deletedBy").orEmpty(),
                            effectsReverted = TrashEffectsReverted.fromFirestoreMap(doc.get("effectsReverted") as? Map<*, *>),
                            effectsSummary = doc.getString("effectsSummary").orEmpty()
                        )
                    }.sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun saveDiscountCode(
        storeId: String,
        discountCode: DiscountCode,
        isNew: Boolean
    ): Result<Unit> {
        val cleanCode = normalizeDiscountCode(discountCode.code)
        if (!isValidDiscountCodeFormat(cleanCode)) {
            return Result.failure(IllegalArgumentException("El código debe tener entre 4 y 12 letras/números."))
        }
        val docRef = db.collection("stores").document(storeId).collection("discount_codes").document(cleanCode)
        val nowMs = System.currentTimeMillis()
        val cleanProductIds = if (discountCode.scope == DiscountScopeType.SELECTED_PRODUCTS) {
            discountCode.productIds.map { it.trim().take(120) }.filter { it.isNotBlank() }.distinct().take(100)
        } else emptyList()
        return try {
            requireUserId()
            if (isNew) {
                val payload = mapOf(
                    "storeId" to storeId,
                    "typeRaw" to discountCode.type.name,
                    "value" to discountCode.value.coerceAtLeast(0.0),
                    "active" to discountCode.active,
                    "startsAtMs" to discountCode.startsAtMs.coerceAtLeast(0L),
                    "endsAtMs" to discountCode.endsAtMs.coerceAtLeast(0L),
                    "maxUses" to discountCode.maxUses.coerceAtLeast(0),
                    "usedCount" to discountCode.usedCount.coerceAtLeast(0),
                    "minPurchase" to discountCode.minPurchase.coerceAtLeast(0.0),
                    "scopeRaw" to discountCode.scope.name,
                    "productIds" to cleanProductIds,
                    "allowStacking" to discountCode.allowStacking,
                    "createdAtMs" to (discountCode.createdAtMs.takeIf { it > 0L } ?: nowMs),
                    "updatedAtMs" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "typeRaw" to discountCode.type.name,
                        "value" to discountCode.value.coerceAtLeast(0.0),
                        "active" to discountCode.active,
                        "startsAtMs" to discountCode.startsAtMs.coerceAtLeast(0L),
                        "endsAtMs" to discountCode.endsAtMs.coerceAtLeast(0L),
                        "maxUses" to discountCode.maxUses.coerceAtLeast(0),
                        "minPurchase" to discountCode.minPurchase.coerceAtLeast(0.0),
                        "scopeRaw" to discountCode.scope.name,
                        "productIds" to cleanProductIds,
                        "allowStacking" to discountCode.allowStacking,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleDiscountCodeActive(
        storeId: String,
        code: String,
        active: Boolean
    ): Result<Unit> {
        val cleanCode = normalizeDiscountCode(code)
        val docRef = db.collection("stores").document(storeId).collection("discount_codes").document(cleanCode)
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "active" to active,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDiscountCode(
        storeId: String,
        code: String,
        deletedBy: String = "",
        deletedAtMs: Long = System.currentTimeMillis()
    ): Result<Unit> {
        val cleanCode = normalizeDiscountCode(code)
        return softDeleteDocument(
            storeId = storeId,
            type = TrashItemType.DISCOUNT_CODE,
            docId = cleanCode,
            deletedBy = deletedBy,
            deletedAtMs = deletedAtMs
        )
    }

    // ==================== COMBOS Y PROMOCIONES ====================

    fun observePromotions(storeId: String): Flow<List<KazitaPromotion>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/promotions"
        val col = db.collection("stores").document(storeId).collection("promotions")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.documents.map { doc ->
                        val prodIds = (doc.get("productIds") as? List<*>)
                            ?.mapNotNull { it?.toString()?.trim()?.takeIf { id -> id.isNotBlank() } }
                            .orEmpty()
                        val comboItems = (doc.get("comboItems") as? List<*>)
                            ?.mapNotNull { entry ->
                                val m = entry as? Map<*, *> ?: return@mapNotNull null
                                val pid = m["productId"]?.toString()?.trim().orEmpty()
                                if (pid.isBlank()) return@mapNotNull null
                                PromotionComboItem(
                                    productId = pid,
                                    quantity = (m["quantity"] as? Number)?.toInt()?.coerceAtLeast(1) ?: 1,
                                    productName = m["productName"]?.toString().orEmpty()
                                )
                            }
                            .orEmpty()
                        KazitaPromotion(
                            id = doc.id,
                            storeId = doc.getString("storeId") ?: storeId,
                            name = doc.getString("name").orEmpty(),
                            typeRaw = PromotionType.fromRaw(doc.getString("typeRaw")).name,
                            scopeRaw = PromotionScope.fromRaw(doc.getString("scopeRaw")).name,
                            productIds = prodIds,
                            category = doc.getString("category").orEmpty(),
                            comboItems = comboItems,
                            buyQuantity = (doc.getLong("buyQuantity") ?: 2L).toInt().coerceIn(1, 100),
                            payQuantity = (doc.getLong("payQuantity") ?: 1L).toInt().coerceIn(0, 100),
                            fixedPrice = (doc.getDouble("fixedPrice") ?: 0.0).coerceAtLeast(0.0),
                            secondUnitDiscountPercent = (doc.getDouble("secondUnitDiscountPercent") ?: 50.0).coerceIn(0.0, 100.0),
                            active = doc.getBoolean("active") ?: true,
                            startsAtMs = (doc.getLong("startsAtMs") ?: 0L).coerceAtLeast(0L),
                            endsAtMs = (doc.getLong("endsAtMs") ?: 0L).coerceAtLeast(0L),
                            maxUses = (doc.getLong("maxUses") ?: 0L).toInt().coerceAtLeast(0),
                            usedCount = (doc.getLong("usedCount") ?: 0L).toInt().coerceAtLeast(0),
                            allowDiscountCode = doc.getBoolean("allowDiscountCode") ?: false,
                            createdAtMs = doc.getLong("createdAtMs") ?: 0L,
                            updatedAtMs = doc.getLong("updatedAtMs") ?: 0L,
                            deleted = doc.getBoolean("deleted") ?: false,
                            deletedAtMs = doc.getLong("deletedAtMs") ?: 0L,
                            deletedBy = doc.getString("deletedBy").orEmpty(),
                            effectsReverted = TrashEffectsReverted.fromFirestoreMap(doc.get("effectsReverted") as? Map<*, *>),
                            effectsSummary = doc.getString("effectsSummary").orEmpty()
                        )
                    }.sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun savePromotion(
        storeId: String,
        promotion: KazitaPromotion,
        isNew: Boolean
    ): Result<Unit> {
        val cleanId = promotion.id.trim().ifBlank { "promo_${System.currentTimeMillis()}" }
        val cleanName = promotion.name.trim().take(80)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("El nombre debe tener al menos 2 caracteres."))
        }
        val docRef = db.collection("stores").document(storeId).collection("promotions").document(cleanId)
        val nowMs = System.currentTimeMillis()
        val cleanProductIds = if (promotion.type != PromotionType.COMBO && promotion.scope == PromotionScope.PRODUCTS) {
            promotion.productIds.map { it.trim().take(120) }.filter { it.isNotBlank() }.distinct().take(100)
        } else emptyList()
        val cleanComboItems = if (promotion.type == PromotionType.COMBO) {
            promotion.comboItems.take(20).mapNotNull { ci ->
                val pid = ci.productId.trim().take(120)
                if (pid.isBlank()) null
                else mapOf(
                    "productId" to pid,
                    "quantity" to ci.quantity.coerceIn(1, 100),
                    "productName" to ci.productName.trim().take(80)
                )
            }
        } else emptyList()
        return try {
            requireUserId()
            if (isNew) {
                val payload = mapOf(
                    "storeId" to storeId,
                    "name" to cleanName,
                    "typeRaw" to promotion.type.name,
                    "scopeRaw" to promotion.scope.name,
                    "productIds" to cleanProductIds,
                    "category" to promotion.category.trim().take(40),
                    "comboItems" to cleanComboItems,
                    "buyQuantity" to promotion.buyQuantity.coerceIn(1, 100),
                    "payQuantity" to promotion.payQuantity.coerceIn(0, 100),
                    "fixedPrice" to kotlin.math.round(promotion.fixedPrice).coerceAtLeast(0.0),
                    "secondUnitDiscountPercent" to promotion.secondUnitDiscountPercent.coerceIn(0.0, 100.0),
                    "active" to promotion.active,
                    "startsAtMs" to promotion.startsAtMs.coerceAtLeast(0L),
                    "endsAtMs" to promotion.endsAtMs.coerceAtLeast(0L),
                    "maxUses" to promotion.maxUses.coerceAtLeast(0),
                    "usedCount" to 0,
                    "allowDiscountCode" to promotion.allowDiscountCode,
                    "createdAtMs" to (promotion.createdAtMs.takeIf { it > 0L } ?: nowMs),
                    "updatedAtMs" to nowMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "typeRaw" to promotion.type.name,
                        "scopeRaw" to promotion.scope.name,
                        "productIds" to cleanProductIds,
                        "category" to promotion.category.trim().take(40),
                        "comboItems" to cleanComboItems,
                        "buyQuantity" to promotion.buyQuantity.coerceIn(1, 100),
                        "payQuantity" to promotion.payQuantity.coerceIn(0, 100),
                        "fixedPrice" to kotlin.math.round(promotion.fixedPrice).coerceAtLeast(0.0),
                        "secondUnitDiscountPercent" to promotion.secondUnitDiscountPercent.coerceIn(0.0, 100.0),
                        "active" to promotion.active,
                        "startsAtMs" to promotion.startsAtMs.coerceAtLeast(0L),
                        "endsAtMs" to promotion.endsAtMs.coerceAtLeast(0L),
                        "maxUses" to promotion.maxUses.coerceAtLeast(0),
                        "allowDiscountCode" to promotion.allowDiscountCode,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun togglePromotionActive(
        storeId: String,
        promoId: String,
        active: Boolean
    ): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("promotions").document(promoId)
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "active" to active,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePromotion(
        storeId: String,
        promoId: String,
        deletedBy: String = "",
        deletedAtMs: Long = System.currentTimeMillis()
    ): Result<Unit> = softDeleteDocument(
        storeId = storeId,
        type = TrashItemType.PROMOTION,
        docId = promoId,
        deletedBy = deletedBy,
        deletedAtMs = deletedAtMs
    )

    // ==================== FASE 6.2: GASTOS Y CAJA (SOLO GERENCIA) ====================

    fun observeExpenses(storeId: String): Flow<List<KazitaExpense>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/expenses"
        emitAll(
            db.collection("stores").document(storeId).collection("expenses")
                .orderBy("expenseDateMs", Query.Direction.DESCENDING)
                .limit(250)
                .snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(KazitaExpense::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.expenseDateMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun fetchExpensesInRange(
        storeId: String,
        startMs: Long,
        limitCount: Long = 500L
    ): Result<List<KazitaExpense>> {
        val path = "stores/$storeId/expenses"
        return try {
            requireUserId()
            val snap = db.collection("stores").document(storeId).collection("expenses")
                .whereGreaterThanOrEqualTo("expenseDateMs", startMs)
                .orderBy("expenseDateMs", Query.Direction.DESCENDING)
                .limit(limitCount.coerceIn(1L, 500L))
                .get()
                .await()
            val items = snap.toObjects(KazitaExpense::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun saveExpense(storeId: String, expense: KazitaExpense, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("expenses").document(expense.id)
        return try {
            val uid = requireUserId()
            val email = requireVerifiedEmail()
            val nowMs = System.currentTimeMillis()
            if (isNew) {
                docRef.set(
                    mapOf(
                        "storeId" to storeId,
                        "amount" to expense.amount.coerceAtLeast(0.01),
                        "categoryRaw" to expense.category.name,
                        "paymentMethodRaw" to expense.paymentMethod.name,
                        "expenseDateMs" to expense.expenseDateMs.coerceAtLeast(0L),
                        "note" to expense.note.trim().take(240),
                        "recordedByUid" to uid,
                        "recordedByEmail" to email.take(120),
                        "recordedByName" to expense.recordedByName.trim().take(60),
                        "createdAtMs" to expense.createdAtMs.coerceAtLeast(0L),
                        "updatedAtMs" to nowMs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "amount" to expense.amount.coerceAtLeast(0.01),
                        "categoryRaw" to expense.category.name,
                        "paymentMethodRaw" to expense.paymentMethod.name,
                        "expenseDateMs" to expense.expenseDateMs.coerceAtLeast(0L),
                        "note" to expense.note.trim().take(240),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(
        storeId: String,
        expenseId: String,
        deletedBy: String = "",
        deletedAtMs: Long = System.currentTimeMillis()
    ): Result<Unit> = softDeleteDocument(
        storeId = storeId,
        type = TrashItemType.EXPENSE,
        docId = expenseId,
        deletedBy = deletedBy,
        deletedAtMs = deletedAtMs
    )

    fun observeCashMovements(storeId: String): Flow<List<CashMovement>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/cash_movements"
        emitAll(
            db.collection("stores").document(storeId).collection("cash_movements")
                .orderBy("createdAtMs", Query.Direction.DESCENDING)
                .limit(200)
                .snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(CashMovement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addCashMovement(storeId: String, movement: CashMovement): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("cash_movements").document(movement.id)
        return try {
            val uid = requireUserId()
            val email = requireVerifiedEmail()
            docRef.set(
                mapOf(
                    "storeId" to storeId,
                    "sessionId" to movement.sessionId.take(120),
                    "typeRaw" to movement.type.name,
                    "amount" to movement.amount.coerceAtLeast(0.01),
                    "note" to movement.note.trim().take(240),
                    "recordedByUid" to uid,
                    "recordedByEmail" to email.take(120),
                    "recordedByName" to movement.recordedByName.trim().take(60),
                    "createdAtMs" to movement.createdAtMs.coerceAtLeast(0L),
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

    fun observeCashSessions(storeId: String): Flow<List<CashSession>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/cash_sessions"
        emitAll(
            db.collection("stores").document(storeId).collection("cash_sessions")
                .orderBy("openedAtMs", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(CashSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.openedAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun openCashSession(storeId: String, session: CashSession): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("cash_sessions").document(session.id)
        return try {
            val uid = requireUserId()
            val email = requireVerifiedEmail()
            docRef.set(
                mapOf(
                    "storeId" to storeId,
                    "statusRaw" to CashSessionStatus.OPEN.name,
                    "openingCash" to session.openingCash.coerceAtLeast(0.0),
                    "closingCountedCash" to 0.0,
                    "expectedCashAtClose" to 0.0,
                    "cashDifference" to 0.0,
                    "discrepancyNote" to "",
                    "openedByUid" to uid,
                    "openedByEmail" to email.take(120),
                    "openedByName" to session.openedByName.trim().take(60),
                    "closedByUid" to "",
                    "closedByEmail" to "",
                    "closedByName" to "",
                    "openedAtMs" to session.openedAtMs.coerceAtLeast(0L),
                    "closedAtMs" to 0L,
                    "updatedAtMs" to session.openedAtMs.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun closeCashSession(storeId: String, session: CashSession): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("cash_sessions").document(session.id)
        return try {
            val uid = requireUserId()
            val email = requireVerifiedEmail()
            val nowMs = System.currentTimeMillis()
            docRef.update(
                mapOf(
                    "statusRaw" to CashSessionStatus.CLOSED.name,
                    "closingCountedCash" to session.closingCountedCash.coerceAtLeast(0.0),
                    "expectedCashAtClose" to session.expectedCashAtClose,
                    "cashDifference" to session.cashDifference,
                    "discrepancyNote" to session.discrepancyNote.trim().take(240),
                    "closedByUid" to uid,
                    "closedByEmail" to email.take(120),
                    "closedByName" to session.closedByName.trim().take(60),
                    "closedAtMs" to session.closedAtMs.coerceAtLeast(0L),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    private fun TrashItemType.collectionName(): String = when (this) {
        TrashItemType.PRODUCT -> "products"
        TrashItemType.CLIENT -> "clients"
        TrashItemType.PRE_ORDER -> "pre_orders"
        TrashItemType.SALE -> "sales"
        TrashItemType.PROMOTION -> "promotions"
        TrashItemType.DISCOUNT_CODE -> "discount_codes"
        TrashItemType.EXPENSE -> "expenses"
    }

    suspend fun softDeleteDocument(
        storeId: String,
        type: TrashItemType,
        docId: String,
        deletedBy: String = "",
        deletedAtMs: Long = System.currentTimeMillis(),
        effectsReverted: TrashEffectsReverted? = null,
        effectsSummary: String = ""
    ): Result<Unit> {
        val cleanId = docId.trim()
        if (storeId.isBlank() || cleanId.isBlank()) {
            return Result.failure(IllegalArgumentException("Elemento inválido para mover a la papelera"))
        }
        val docRef = db.collection("stores").document(storeId).collection(type.collectionName()).document(cleanId)
        return try {
            requireUserId()
            val actor = deletedBy.trim().lowercase().take(120)
            val updates = mutableMapOf<String, Any>(
                "deleted" to true,
                "deletedAtMs" to deletedAtMs,
                "deletedBy" to actor,
                "updatedAtMs" to deletedAtMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val resolvedSummary = effectsSummary.ifBlank { buildTrashEffectsSummary(effectsReverted) }.trim().take(240)
            if (effectsReverted != null) {
                updates["effectsReverted"] = effectsReverted.toFirestoreMap()
            }
            if (resolvedSummary.isNotBlank()) {
                updates["effectsSummary"] = resolvedSummary
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun restoreDocument(
        storeId: String,
        type: TrashItemType,
        docId: String
    ): Result<Unit> {
        val cleanId = docId.trim()
        if (storeId.isBlank() || cleanId.isBlank()) {
            return Result.failure(IllegalArgumentException("Elemento inválido para restaurar"))
        }
        val docRef = db.collection("stores").document(storeId).collection(type.collectionName()).document(cleanId)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            docRef.update(
                mapOf(
                    "deleted" to false,
                    "deletedAtMs" to 0L,
                    "deletedBy" to "",
                    "effectsReverted" to FieldValue.delete(),
                    "effectsSummary" to FieldValue.delete(),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun restoreSaleWithEffects(
        storeId: String,
        saleId: String,
        stockToSubtract: Map<String, Int>,
        clientId: String,
        creditToAdd: Double,
        purchaseCountToAdd: Int,
        totalSpentToAdd: Double
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val saleRef = storeRef.collection("sales").document(saleId)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val productSnaps = mutableMapOf<String, DocumentSnapshot>()
            for ((pid, qty) in stockToSubtract) {
                if (pid.isNotBlank() && qty > 0) {
                    productSnaps[pid] = storeRef.collection("products").document(pid).get().await()
                }
            }
            val clientSnap = if (clientId.isNotBlank() && (creditToAdd > 0.01 || purchaseCountToAdd > 0 || totalSpentToAdd > 0.01)) {
                storeRef.collection("clients").document(clientId).get().await()
            } else null

            val batch = db.batch()
            batch.update(
                saleRef,
                mapOf(
                    "deleted" to false,
                    "deletedAtMs" to 0L,
                    "deletedBy" to "",
                    "effectsReverted" to FieldValue.delete(),
                    "effectsSummary" to FieldValue.delete(),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            stockToSubtract.forEach { (pid, subQty) ->
                val snap = productSnaps[pid]
                if (snap != null && snap.exists() && subQty > 0) {
                    val currentStock = (snap.getLong("stock") ?: 0L).toInt().coerceAtLeast(0)
                    val nextStock = (currentStock - subQty).coerceAtLeast(0)
                    batch.update(
                        storeRef.collection("products").document(pid),
                        mapOf(
                            "stock" to nextStock,
                            "inStock" to (nextStock > 0),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            if (clientSnap != null && clientSnap.exists()) {
                val currCredit = (clientSnap.getDouble("creditBalance") ?: 0.0).coerceAtLeast(0.0)
                val currCount = (clientSnap.getLong("purchaseCount") ?: 0L).toInt().coerceAtLeast(0)
                val currSpent = (clientSnap.getDouble("totalSpent") ?: 0.0).coerceAtLeast(0.0)
                batch.update(
                    storeRef.collection("clients").document(clientId),
                    mapOf(
                        "creditBalance" to (currCredit + creditToAdd.coerceAtLeast(0.0)),
                        "purchaseCount" to (currCount + purchaseCountToAdd.coerceAtLeast(0)),
                        "totalSpent" to (currSpent + totalSpentToAdd.coerceAtLeast(0.0)),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, saleRef.path)
            Result.failure(e)
        }
    }

    suspend fun permanentlyDeleteTrashItem(
        storeId: String,
        type: TrashItemType,
        id: String
    ): Result<Unit> = permanentlyDeleteTrashItemsInChunks(storeId, listOf(type to id))
        .map { Unit }

    suspend fun permanentlyDeleteTrashItemsInChunks(
        storeId: String,
        items: List<Pair<TrashItemType, String>>,
        maxOpsPerBatch: Int = TRASH_DELETE_BATCH_LIMIT
    ): Result<Int> {
        if (items.isEmpty()) return Result.success(0)
        val storeRef = db.collection("stores").document(storeId)
        val safeLimit = maxOpsPerBatch.coerceIn(1, TRASH_DELETE_BATCH_LIMIT)
        return try {
            requireUserId()
            val pendingDeletes = mutableListOf<DocumentReference>()
            val uniqueItems = items.distinctBy { "${it.first.name}:${it.second.trim()}" }
            for ((type, rawId) in uniqueItems) {
                val id = rawId.trim()
                if (id.isBlank()) continue
                val docRef = storeRef.collection(type.collectionName()).document(id)
                when (type) {
                    TrashItemType.PRODUCT -> {
                        pendingDeletes += docRef.collection("private").document("data")
                    }
                    TrashItemType.SALE -> {
                        val payDocs = docRef.collection("payments").get().await().documents
                        payDocs.forEach { pendingDeletes += it.reference }
                    }
                    else -> Unit
                }
                pendingDeletes += docRef
            }
            for (chunk in pendingDeletes.chunked(safeLimit)) {
                val batch = db.batch()
                chunk.forEach { ref -> batch.delete(ref) }
                batch.commit().await()
            }
            Result.success(uniqueItems.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, storeRef.path)
            Result.failure(e)
        }
    }

    /**
     * Limpieza automática diaria (Spark-safe): ejecuta una consulta por tipo sobre `deletedAtMs`
     * (índice simple automático, sin índices compuestos) y elimina definitivamente en lotes <= 400
     * los documentos que llevan más de 30 días en la papelera junto a sus subdocumentos.
     */
    suspend fun cleanupExpiredTrash(
        storeId: String,
        cutoffMs: Long
    ): Result<Int> {
        if (storeId.isBlank() || cutoffMs <= 0L) return Result.success(0)
        val storeRef = db.collection("stores").document(storeId)
        return try {
            requireUserId()
            val expiredItems = mutableListOf<Pair<TrashItemType, String>>()
            for (type in TrashItemType.entries) {
                val snap = storeRef.collection(type.collectionName())
                    .whereGreaterThan("deletedAtMs", 0L)
                    .whereLessThanOrEqualTo("deletedAtMs", cutoffMs)
                    .limit(TRASH_DELETE_BATCH_LIMIT.toLong())
                    .get()
                    .await()
                snap.documents.forEach { doc ->
                    if (doc.getBoolean("deleted") == true) {
                        expiredItems += type to doc.id
                    }
                }
            }
            if (expiredItems.isEmpty()) return Result.success(0)
            permanentlyDeleteTrashItemsInChunks(storeId, expiredItems, TRASH_DELETE_BATCH_LIMIT)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, storeRef.path)
            Result.failure(e)
        }
    }

    /**
     * Mueve encargos no vendidos y/o ventas incompletas a la papelera de recuperación (borrado suave)
     * en lotes seguros (`<= MAX_DELETE_BATCH_OPS` = 400 ops), guardando `effectsReverted` y preservando
     * subcolecciones (`payments/{id}`) para permitir restauración exacta.
     */
    suspend fun deletePendingItemsInChunks(
        storeId: String,
        preOrders: List<KazitaPreOrder>,
        sales: List<KazitaSale>,
        returnStockToInventory: Boolean,
        depositDisposition: PreOrderDepositDisposition = PreOrderDepositDisposition.RETURN_TO_CLIENT,
        deletedBy: String = "",
        deletedAtMs: Long = System.currentTimeMillis(),
        onProgress: (processedCount: Int, totalCount: Int, currentBatchIdx: Int, totalBatches: Int) -> Unit = { _, _, _, _ -> },
        onChunkCommitted: suspend (
            committedPreOrderIds: List<String>,
            committedSaleIds: List<String>,
            restoredProductQty: Map<String, Int>,
            revertedClientDeltas: Map<String, Triple<Double, Int, Double>>
        ) -> Unit = { _, _, _, _ -> },
        onChunkEffects: (
            preOrderEffects: Map<String, TrashEffectsReverted>,
            saleEffects: Map<String, TrashEffectsReverted>
        ) -> Unit = { _, _ -> }
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val totalItems = preOrders.size + sales.size
        if (totalItems == 0) return Result.success(Unit)
        return try {
            requireUserId()
            val actor = deletedBy.trim().lowercase().take(120)
            val preOrderChunks = preOrders.chunked(380)
            val saleChunks = chunkCleanupItemsByOpCost(
                items = sales,
                opCostOf = { sale ->
                    val prodCount = if (returnStockToInventory) {
                        sale.resolvedLineItems().count { it.productId.isNotBlank() && it.quantity > 0 }
                    } else 0
                    val clientOps = if (sale.clientId.isNotBlank()) 1 else 0
                    (1 + prodCount + clientOps).coerceAtLeast(1)
                },
                maxOpsPerBatch = 380
            )

            val totalBatches = (preOrderChunks.size + saleChunks.size).coerceAtLeast(1)
            var processedCount = 0
            var currentBatchIdx = 0

            for (poChunk in preOrderChunks) {
                onProgress(processedCount, totalItems, currentBatchIdx, totalBatches)
                val batch = db.batch()
                val poEffectsMap = linkedMapOf<String, TrashEffectsReverted>()
                poChunk.forEach { po ->
                    val depAmt = po.depositAmount.coerceAtLeast(0.0)
                    val effect = if (depAmt > 0.01) {
                        TrashEffectsReverted(
                            depositDisposition = depositDisposition.name,
                            depositAmount = depAmt
                        ).let { it.copy(summary = buildTrashEffectsSummary(it)) }
                    } else {
                        TrashEffectsReverted(summary = "Encargo movido a la papelera")
                    }
                    poEffectsMap[po.id] = effect
                    val updates = mutableMapOf<String, Any>(
                        "deleted" to true,
                        "deletedAtMs" to deletedAtMs,
                        "deletedBy" to actor,
                        "effectsReverted" to effect.toFirestoreMap(),
                        "effectsSummary" to effect.summary,
                        "updatedAtMs" to deletedAtMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.update(storeRef.collection("pre_orders").document(po.id), updates)
                }
                batch.commit().await()
                val committedIds = poChunk.map { it.id }
                processedCount += committedIds.size
                currentBatchIdx++
                onChunkEffects(poEffectsMap, emptyMap())
                onChunkCommitted(committedIds, emptyList(), emptyMap(), emptyMap())
                onProgress(processedCount, totalItems, currentBatchIdx, totalBatches)
            }

            for (saleChunk in saleChunks) {
                onProgress(processedCount, totalItems, currentBatchIdx, totalBatches)
                val chunkSales = saleChunk.items
                val nowMs = deletedAtMs
                val productQtyToReturn = linkedMapOf<String, Int>()
                val clientDeltas = linkedMapOf<String, Triple<Double, Int, Double>>()

                chunkSales.forEach { sale ->
                    if (returnStockToInventory) {
                        sale.resolvedLineItems().forEach { line ->
                            if (line.productId.isNotBlank() && line.quantity > 0) {
                                productQtyToReturn[line.productId] =
                                    (productQtyToReturn[line.productId] ?: 0) + line.quantity
                            }
                        }
                    }
                    if (sale.clientId.isNotBlank()) {
                        val prev = clientDeltas[sale.clientId] ?: Triple(0.0, 0, 0.0)
                        clientDeltas[sale.clientId] = Triple(
                            prev.first + sale.resolvedBalancePending(),
                            prev.second + 1,
                            prev.third + sale.totalAmount.coerceAtLeast(0.0)
                        )
                    }
                }

                val productSnaps = mutableMapOf<String, DocumentSnapshot>()
                for (pid in productQtyToReturn.keys) {
                    productSnaps[pid] = storeRef.collection("products").document(pid).get().await()
                }
                val clientSnaps = mutableMapOf<String, DocumentSnapshot>()
                for (cid in clientDeltas.keys) {
                    clientSnaps[cid] = storeRef.collection("clients").document(cid).get().await()
                }

                val batch = db.batch()
                val appliedProdDeltas = linkedMapOf<String, Int>()
                if (returnStockToInventory) {
                    productQtyToReturn.forEach { (pid, addQty) ->
                        val snap = productSnaps[pid]
                        if (snap != null && snap.exists() && addQty > 0) {
                            val currentStock = (snap.getLong("stock") ?: 0L).toInt().coerceAtLeast(0)
                            val nextStock = (currentStock + addQty).coerceIn(0, 1_000_000)
                            if (nextStock > currentStock) {
                                batch.update(
                                    storeRef.collection("products").document(pid),
                                    mapOf(
                                        "stock" to nextStock,
                                        "inStock" to (nextStock > 0),
                                        "updatedAtMs" to nowMs,
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    )
                                )
                                appliedProdDeltas[pid] = nextStock - currentStock
                            }
                        }
                    }
                }

                val appliedClientDeltas = linkedMapOf<String, Triple<Double, Int, Double>>()
                clientDeltas.forEach { (cid, delta) ->
                    val snap = clientSnaps[cid]
                    if (snap != null && snap.exists()) {
                        val currCredit = (snap.getDouble("creditBalance") ?: 0.0).coerceAtLeast(0.0)
                        val currCount = (snap.getLong("purchaseCount") ?: 0L).toInt().coerceAtLeast(0)
                        val currSpent = (snap.getDouble("totalSpent") ?: 0.0).coerceAtLeast(0.0)
                        val newCredit = (currCredit - delta.first).coerceAtLeast(0.0)
                        val newCount = (currCount - delta.second).coerceAtLeast(0)
                        val newSpent = (currSpent - delta.third).coerceAtLeast(0.0)
                        batch.update(
                            storeRef.collection("clients").document(cid),
                            mapOf(
                                "creditBalance" to newCredit,
                                "purchaseCount" to newCount,
                                "totalSpent" to newSpent,
                                "updatedAtMs" to nowMs,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        appliedClientDeltas[cid] = delta
                    }
                }

                val saleEffectsMap = linkedMapOf<String, TrashEffectsReverted>()
                chunkSales.forEach { sale ->
                    val saleStock = linkedMapOf<String, Int>()
                    if (returnStockToInventory) {
                        sale.resolvedLineItems().forEach { line ->
                            if (line.productId.isNotBlank() && line.quantity > 0 && appliedProdDeltas.containsKey(line.productId)) {
                                saleStock[line.productId] = (saleStock[line.productId] ?: 0) + line.quantity
                            }
                        }
                    }
                    val hasClientApplied = sale.clientId.isNotBlank() && appliedClientDeltas.containsKey(sale.clientId)
                    val effect = TrashEffectsReverted(
                        stockRestored = saleStock,
                        clientId = if (hasClientApplied) sale.clientId else "",
                        clientCreditSubtracted = if (hasClientApplied) sale.resolvedBalancePending().coerceAtLeast(0.0) else 0.0,
                        clientPurchaseCountSubtracted = if (hasClientApplied) 1 else 0,
                        clientTotalSpentSubtracted = if (hasClientApplied) sale.totalAmount.coerceAtLeast(0.0) else 0.0
                    ).let { it.copy(summary = buildTrashEffectsSummary(it)) }
                    saleEffectsMap[sale.id] = effect
                    val updates = mutableMapOf<String, Any>(
                        "deleted" to true,
                        "deletedAtMs" to nowMs,
                        "deletedBy" to actor,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (effect.hasAnyEffect()) {
                        updates["effectsReverted"] = effect.toFirestoreMap()
                    }
                    if (effect.summary.isNotBlank()) {
                        updates["effectsSummary"] = effect.summary
                    }
                    batch.update(storeRef.collection("sales").document(sale.id), updates)
                }

                batch.commit().await()
                val committedSaleIds = chunkSales.map { it.id }
                processedCount += committedSaleIds.size
                currentBatchIdx++
                onChunkEffects(emptyMap(), saleEffectsMap)
                onChunkCommitted(emptyList(), committedSaleIds, appliedProdDeltas, appliedClientDeltas)
                onProgress(processedCount, totalItems, currentBatchIdx, totalBatches)
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, storeRef.path)
            Result.failure(e)
        }
    }

    // ==================== SUPERUSUARIO PRO (PARTES A-E) ====================

    suspend fun recordMemberDailyHeartbeat(
        storeId: String,
        uid: String,
        versionCode: Int,
        versionName: String
    ): Result<Unit> {
        if (!isFirebaseAvailable() || storeId.isBlank() || uid.isBlank()) return Result.success(Unit)
        val statsRef = db.collection("stores").document(storeId).collection("stats").document("summary")
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val safeVersionCode = versionCode.coerceIn(1, 1_000_000)
            val safeVersionName = versionName.trim().ifBlank { "1.0.0" }.take(40)
            statsRef.set(
                mapOf(
                    "lastActivityAtMs" to nowMs,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "members" to mapOf(
                        uid to mapOf(
                            "v" to safeVersionCode,
                            "vn" to safeVersionName,
                            "seen" to nowMs
                        )
                    )
                ),
                SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, statsRef.path)
            Result.failure(e)
        }
    }

    suspend fun pruneStaleStoreStatsDays(
        storeId: String,
        staleDayKeys: List<String>
    ): Result<Unit> {
        if (!isFirebaseAvailable() || storeId.isBlank() || staleDayKeys.isEmpty()) return Result.success(Unit)
        val statsRef = db.collection("stores").document(storeId).collection("stats").document("summary")
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val updates = linkedMapOf<String, Any>(
                "updatedAtMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            staleDayKeys.take(30).forEach { key ->
                if (Regex("^[0-9]{8}$").matches(key)) {
                    updates["days.$key"] = FieldValue.delete()
                }
            }
            if (updates.size <= 2) return Result.success(Unit)
            statsRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, statsRef.path)
            Result.failure(e)
        }
    }

    suspend fun fetchStoreStatsSummary(storeId: String): Result<StoreStatsSummary?> {
        if (!isFirebaseAvailable() || storeId.isBlank()) return Result.success(null)
        val statsRef = db.collection("stores").document(storeId).collection("stats").document("summary")
        return try {
            requireUserId()
            val snap = statsRef.get().await()
            if (!snap.exists()) return Result.success(null)
            val nowMs = System.currentTimeMillis()
            @Suppress("UNCHECKED_CAST")
            val rawDays = snap.get("days") as? Map<String, Any?> ?: emptyMap()
            val days = buildMap {
                rawDays.forEach { (k, v) ->
                    val m = v as? Map<*, *> ?: return@forEach
                    val count = (m["count"] as? Number)?.toInt() ?: 0
                    val total = (m["total"] as? Number)?.toDouble() ?: 0.0
                    put(k, StoreDayStats(count = count, total = total))
                }
            }
            @Suppress("UNCHECKED_CAST")
            val rawMembers = snap.get("members") as? Map<String, Any?> ?: emptyMap()
            val members = buildMap {
                rawMembers.forEach { (uidKey, v) ->
                    val m = v as? Map<*, *> ?: return@forEach
                    put(
                        uidKey,
                        StoreMemberTelemetry(
                            v = (m["v"] as? Number)?.toInt() ?: 0,
                            vn = (m["vn"] as? String).orEmpty(),
                            seen = (m["seen"] as? Number)?.toLong() ?: 0L
                        )
                    )
                }
            }
            Result.success(
                StoreStatsSummary(
                    storeId = storeId,
                    lastActivityAtMs = snap.getLong("lastActivityAtMs") ?: 0L,
                    lastSaleAtMs = snap.getLong("lastSaleAtMs") ?: 0L,
                    lastDayKey = snap.getString("lastDayKey").orEmpty(),
                    days = days,
                    members = members,
                    updatedAtMs = snap.getLong("updatedAtMs") ?: 0L,
                    fetchedAtMs = nowMs
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, statsRef.path)
            Result.failure(e)
        }
    }

    suspend fun fetchAllPlatformStoreNotesOnce(): Result<Map<String, SuperuserStoreNote>> {
        if (!isFirebaseAvailable()) return Result.success(emptyMap())
        val path = PLATFORM_STORE_NOTES_COLLECTION
        return try {
            requireUserId()
            val docs = db.collection(PLATFORM_STORE_NOTES_COLLECTION)
                .limit(150)
                .get()
                .await()
            val map = buildMap {
                docs.documents.forEach { doc ->
                    val storeId = doc.id
                    if (storeId.isNotBlank()) {
                        @Suppress("UNCHECKED_CAST")
                        val tags = (doc.get("tags") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
                        put(
                            storeId,
                            SuperuserStoreNote(
                                storeId = storeId,
                                notes = doc.getString("notes").orEmpty(),
                                contactName = doc.getString("contactName").orEmpty(),
                                contactPhone = doc.getString("contactPhone").orEmpty(),
                                contactEmail = doc.getString("contactEmail").orEmpty(),
                                nextContactAtMs = doc.getLong("nextContactAtMs") ?: 0L,
                                nextContactNote = doc.getString("nextContactNote").orEmpty(),
                                tags = tags,
                                updatedAtMs = doc.getLong("updatedAtMs") ?: 0L
                            )
                        )
                    }
                }
            }
            Result.success(map)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun savePlatformStoreNote(note: SuperuserStoreNote): Result<SuperuserStoreNote> {
        val docRef = db.collection(PLATFORM_STORE_NOTES_COLLECTION).document(note.storeId)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val clean = note.copy(
                notes = note.notes.trim().take(2000),
                contactName = note.contactName.trim().take(80),
                contactPhone = note.contactPhone.trim().take(25),
                contactEmail = note.contactEmail.trim().lowercase().take(120),
                nextContactAtMs = note.nextContactAtMs.coerceAtLeast(0L),
                nextContactNote = note.nextContactNote.trim().take(240),
                tags = note.tags.map { it.trim().take(30) }.filter { it.isNotBlank() }.distinct().take(15),
                updatedAtMs = nowMs
            )
            docRef.set(
                mapOf(
                    "notes" to clean.notes,
                    "contactName" to clean.contactName,
                    "contactPhone" to clean.contactPhone,
                    "contactEmail" to clean.contactEmail,
                    "nextContactAtMs" to clean.nextContactAtMs,
                    "nextContactNote" to clean.nextContactNote,
                    "tags" to clean.tags,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    suspend fun fetchAppPlans(): Result<List<StorePlanTemplate>> {
        if (!isFirebaseAvailable()) return Result.success(DEFAULT_STORE_PLANS)
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION).document(APP_CONFIG_PLANS_DOC)
        return try {
            requireUserId()
            val snap = docRef.get().await()
            if (!snap.exists()) return Result.success(DEFAULT_STORE_PLANS)
            val rawPlans = snap.get("plans") as? List<*> ?: return Result.success(DEFAULT_STORE_PLANS)
            val parsed = rawPlans.mapNotNull { entry ->
                val m = entry as? Map<*, *> ?: return@mapNotNull null
                val id = (m["id"] as? String)?.trim().orEmpty()
                val name = (m["name"] as? String)?.trim().orEmpty()
                if (id.isBlank() || name.isBlank()) return@mapNotNull null
                StorePlanTemplate(
                    id = id,
                    name = name,
                    maxOwners = ((m["maxOwners"] as? Number)?.toInt() ?: 1).coerceIn(1, 20),
                    maxAdmins = ((m["maxAdmins"] as? Number)?.toInt() ?: 1).coerceIn(0, 50),
                    maxSellers = ((m["maxSellers"] as? Number)?.toInt() ?: 3).coerceIn(0, 150),
                    durationDays = ((m["durationDays"] as? Number)?.toInt() ?: 30).coerceIn(1, 3650)
                )
            }
            Result.success(if (parsed.isEmpty()) DEFAULT_STORE_PLANS else parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveAppPlans(plans: List<StorePlanTemplate>): Result<List<StorePlanTemplate>> {
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION).document(APP_CONFIG_PLANS_DOC)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val sanitized = plans.take(10).mapIndexed { idx, p ->
                val cleanName = p.name.trim().ifBlank { "Plan ${idx + 1}" }.take(40)
                val cleanId = p.id.trim().ifBlank { "plan_${idx + 1}" }.take(40)
                p.copy(
                    id = cleanId,
                    name = cleanName,
                    maxOwners = p.maxOwners.coerceIn(1, 20),
                    maxAdmins = p.maxAdmins.coerceIn(0, 50),
                    maxSellers = p.maxSellers.coerceIn(0, 150),
                    durationDays = p.durationDays.coerceIn(1, 3650)
                )
            }.ifEmpty { DEFAULT_STORE_PLANS }
            val payloadList = sanitized.map { p ->
                mapOf(
                    "id" to p.id,
                    "name" to p.name,
                    "maxOwners" to p.maxOwners,
                    "maxAdmins" to p.maxAdmins,
                    "maxSellers" to p.maxSellers,
                    "durationDays" to p.durationDays
                )
            }
            docRef.set(
                mapOf(
                    "plans" to payloadList,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(sanitized)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    suspend fun fetchMessageTemplates(): Result<SuperuserMessageTemplatesConfig> {
        if (!isFirebaseAvailable()) return Result.success(SuperuserMessageTemplatesConfig.defaults())
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION).document(APP_CONFIG_MESSAGE_TEMPLATES_DOC)
        return try {
            requireUserId()
            val snap = docRef.get().await()
            if (!snap.exists()) return Result.success(SuperuserMessageTemplatesConfig.defaults())
            val defaults = SuperuserMessageTemplatesConfig.defaults()
            Result.success(
                SuperuserMessageTemplatesConfig(
                    welcome = snap.getString("welcome")?.takeIf { it.isNotBlank() } ?: defaults.welcome,
                    paymentReminder = snap.getString("paymentReminder")?.takeIf { it.isNotBlank() } ?: defaults.paymentReminder,
                    expiringSoon = snap.getString("expiringSoon")?.takeIf { it.isNotBlank() } ?: defaults.expiringSoon,
                    newVersion = snap.getString("newVersion")?.takeIf { it.isNotBlank() } ?: defaults.newVersion,
                    paymentBlocked = snap.getString("paymentBlocked")?.takeIf { it.isNotBlank() } ?: defaults.paymentBlocked,
                    updatedAtMs = snap.getLong("updatedAtMs") ?: 0L
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveMessageTemplates(config: SuperuserMessageTemplatesConfig): Result<SuperuserMessageTemplatesConfig> {
        val docRef = db.collection(KazitaSampleData.APP_CONFIG_COLLECTION).document(APP_CONFIG_MESSAGE_TEMPLATES_DOC)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val defaults = SuperuserMessageTemplatesConfig.defaults()
            val clean = SuperuserMessageTemplatesConfig(
                welcome = config.welcome.trim().ifBlank { defaults.welcome }.take(1000),
                paymentReminder = config.paymentReminder.trim().ifBlank { defaults.paymentReminder }.take(1000),
                expiringSoon = config.expiringSoon.trim().ifBlank { defaults.expiringSoon }.take(1000),
                newVersion = config.newVersion.trim().ifBlank { defaults.newVersion }.take(1000),
                paymentBlocked = config.paymentBlocked.trim().ifBlank { defaults.paymentBlocked }.take(1000),
                updatedAtMs = nowMs
            )
            docRef.set(
                mapOf(
                    "welcome" to clean.welcome,
                    "paymentReminder" to clean.paymentReminder,
                    "expiringSoon" to clean.expiringSoon,
                    "newVersion" to clean.newVersion,
                    "paymentBlocked" to clean.paymentBlocked,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val json = handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(KazitaFirestoreWriteException(json, e))
        }
    }

    suspend fun checkStoreCodeAvailable(rawCode: String): Result<Boolean> {
        val clean = rawCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
        if (clean.length !in 4..12) return Result.success(false)
        if (!isFirebaseAvailable()) return Result.success(true)
        val docRef = db.collection("store_codes").document(clean)
        return try {
            requireUserId()
            val snap = docRef.get().await()
            Result.success(!snap.exists())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkOwnerEmailAvailable(rawEmail: String): Result<Boolean> {
        val clean = normalizeGoogleEmail(rawEmail)
        if (!isValidGoogleEmail(clean)) return Result.success(false)
        if (!isFirebaseAvailable()) return Result.success(true)
        val claimId = emailToClaimDocId(clean)
        return try {
            requireUserId()
            val snap = db.collection("owner_claims").document(claimId).get().await()
            Result.success(!snap.exists())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun executeBulkRenewStores(
        stores: List<StoreSummary>,
        addDays: Int,
        recordPayment: Boolean,
        paymentAmountPerStore: Double,
        note: String,
        onChunkSucceeded: (List<Pair<StoreSummary, Long>>) -> Unit = {}
    ): BulkStoreActionResultSummary {
        val safeDays = addDays.coerceIn(1, 3650)
        val safeAmount = paymentAmountPerStore.coerceAtLeast(0.0)
        val cleanNote = note.trim().take(300)
        val opsPerStore = if (recordPayment) 2 else 1
        val chunks = chunkBulkStoreActions(stores, opsPerStore = opsPerStore, maxOps = MAX_BULK_STORE_BATCH_OPS - 1)
        val uid = runCatching { requireUserId() }.getOrDefault("")
        val email = runCatching { requireVerifiedEmail() }.getOrDefault("")
        var succeeded = 0
        val failures = mutableListOf<BulkStoreFailureItem>()

        for (chunk in chunks) {
            try {
                val nowMs = System.currentTimeMillis()
                val batch = db.batch()
                val renewedPairs = mutableListOf<Pair<StoreSummary, Long>>()
                chunk.items.forEach { store ->
                    val newExp = calculateRenewalExpiresAtMs(store.expiresAtMs, safeDays, nowMs)
                    val storeRef = db.collection("stores").document(store.id)
                    val storeUpdates = linkedMapOf<String, Any>(
                        "active" to true,
                        "blockedReason" to "",
                        "blockedAtMs" to 0L,
                        "blockMessage" to "",
                        "expiresAtMs" to newExp,
                        "expiryNotice5dSentForMs" to 0L,
                        "expiryNotice3dSentForMs" to 0L,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (recordPayment) {
                        storeUpdates["lastPaymentAtMs"] = nowMs
                        storeUpdates["lastPaymentAmount"] = safeAmount
                        val payId = "pay_${nowMs}_${UUID.randomUUID().toString().take(8)}"
                        batch.set(
                            storeRef.collection("payments").document(payId),
                            mapOf(
                                "storeId" to store.id,
                                "amount" to safeAmount,
                                "paidAtMs" to nowMs,
                                "days" to safeDays,
                                "newExpiresAtMs" to newExp,
                                "note" to cleanNote,
                                "recordedByUid" to uid,
                                "recordedByEmail" to email.take(120),
                                "receiptNumber" to buildStorePaymentReceiptNumber(nowMs),
                                "storeName" to store.name.trim().take(120),
                                "ownerName" to store.ownerName.trim().take(120),
                                "concept" to "Renovación de plan",
                                "periodStartMs" to nowMs,
                                "periodEndMs" to newExp,
                                "paymentMethod" to "Transferencia",
                                "issuerName" to "Kazita",
                                "issuerContact" to "",
                                "kazitaBrandHidden" to store.kazitaBrandHidden,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.update(storeRef, storeUpdates)
                    renewedPairs += store to newExp
                }
                val logId = "plog_${nowMs}_${UUID.randomUUID().toString().take(8)}"
                batch.set(
                    db.collection("platform_audit_logs").document(logId),
                    mapOf(
                        "storeId" to "PLATFORM",
                        "actorUid" to uid,
                        "actorEmail" to email.take(120),
                        "actorRole" to KazitaRole.SUPERUSER.name,
                        "actionType" to "BULK_STORES_RENEWED",
                        "targetId" to "BULK_${chunk.items.size}",
                        "summary" to "Renovación masiva (+${safeDays}d) en ${chunk.items.size} tiendas".take(300),
                        "createdAtMs" to nowMs,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                renewedPairs.forEach { (store, newExp) ->
                    syncStoreActiveStateToPublicAndCode(
                        storeId = store.id,
                        storeCode = store.effectiveStoreCode(),
                        active = true,
                        blockedReason = "",
                        expiresAtMs = newExp,
                        nowMs = nowMs
                    )
                }
                succeeded += chunk.items.size
                onChunkSucceeded(renewedPairs)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = wrapFirestoreFailure(e, OperationType.WRITE, "stores/bulk_renew").message ?: "Error al renovar"
                chunk.items.forEach { s ->
                    failures += BulkStoreFailureItem(s.id, s.name, msg)
                }
            }
        }
        return BulkStoreActionResultSummary("Renovar (+${safeDays} días)", succeeded, failures)
    }

    suspend fun executeBulkStoreStateChange(
        stores: List<StoreSummary>,
        actionLabel: String,
        auditActionType: String,
        blockPayment: Boolean? = null,
        archiveStore: Boolean? = null,
        blockMessage: String = "",
        maxOwners: Int? = null,
        maxAdmins: Int? = null,
        maxSellers: Int? = null,
        onChunkSucceeded: (List<StoreSummary>) -> Unit = {}
    ): BulkStoreActionResultSummary {
        val chunks = chunkBulkStoreActions(stores, opsPerStore = 1, maxOps = MAX_BULK_STORE_BATCH_OPS - 1)
        val uid = runCatching { requireUserId() }.getOrDefault("")
        val email = runCatching { requireVerifiedEmail() }.getOrDefault("")
        var succeeded = 0
        val failures = mutableListOf<BulkStoreFailureItem>()

        for (chunk in chunks) {
            try {
                val nowMs = System.currentTimeMillis()
                val batch = db.batch()
                val updatedList = mutableListOf<StoreSummary>()
                chunk.items.forEach { store ->
                    val updates = linkedMapOf<String, Any>(
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    var nextStore = store.copy(updatedAtMs = nowMs)
                    if (blockPayment != null) {
                        if (blockPayment) {
                            val cleanMsg = blockMessage.trim().take(300)
                            updates["active"] = false
                            updates["blockedReason"] = BLOCKED_REASON_PAYMENT
                            updates["blockedAtMs"] = nowMs
                            updates["blockMessage"] = cleanMsg
                            nextStore = nextStore.copy(
                                active = false,
                                blockedReason = BLOCKED_REASON_PAYMENT,
                                blockedAtMs = nowMs,
                                blockMessage = cleanMsg
                            )
                        } else {
                            updates["active"] = true
                            updates["blockedReason"] = ""
                            updates["blockedAtMs"] = 0L
                            updates["blockMessage"] = ""
                            nextStore = nextStore.copy(
                                active = true,
                                blockedReason = "",
                                blockedAtMs = 0L,
                                blockMessage = ""
                            )
                        }
                    } else if (archiveStore != null) {
                        val nextActive = !archiveStore
                        updates["active"] = nextActive
                        updates["blockedReason"] = ""
                        updates["blockedAtMs"] = 0L
                        updates["blockMessage"] = ""
                        nextStore = nextStore.copy(
                            active = nextActive,
                            blockedReason = "",
                            blockedAtMs = 0L,
                            blockMessage = ""
                        )
                    }
                    if (maxOwners != null && maxAdmins != null && maxSellers != null) {
                        val safeOwners = maxOf(store.currentOwnersCount, maxOwners.coerceIn(1, 20))
                        val safeAdmins = maxOf(store.currentAdminsCount, maxAdmins.coerceIn(0, 50))
                        val safeSellers = maxOf(store.currentSellersCount, maxSellers.coerceIn(0, 150))
                        updates["maxOwners"] = safeOwners
                        updates["maxAdmins"] = safeAdmins
                        updates["maxSellers"] = safeSellers
                        nextStore = nextStore.copy(
                            maxOwners = safeOwners,
                            maxAdmins = safeAdmins,
                            maxSellers = safeSellers
                        )
                    }
                    batch.update(db.collection("stores").document(store.id), updates)
                    updatedList += nextStore
                }
                val logId = "plog_${nowMs}_${UUID.randomUUID().toString().take(8)}"
                batch.set(
                    db.collection("platform_audit_logs").document(logId),
                    mapOf(
                        "storeId" to "PLATFORM",
                        "actorUid" to uid,
                        "actorEmail" to email.take(120),
                        "actorRole" to KazitaRole.SUPERUSER.name,
                        "actionType" to auditActionType,
                        "targetId" to "BULK_${chunk.items.size}",
                        "summary" to "$actionLabel en ${chunk.items.size} tiendas".take(300),
                        "createdAtMs" to nowMs,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                updatedList.forEach { s ->
                    if (blockPayment != null || archiveStore != null) {
                        syncStoreActiveStateToPublicAndCode(
                            storeId = s.id,
                            storeCode = s.effectiveStoreCode(),
                            active = s.active,
                            blockedReason = s.blockedReason,
                            expiresAtMs = null,
                            nowMs = nowMs
                        )
                    }
                }
                succeeded += chunk.items.size
                onChunkSucceeded(updatedList)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = wrapFirestoreFailure(e, OperationType.WRITE, "stores/bulk_update").message ?: "Error al actualizar"
                chunk.items.forEach { s ->
                    failures += BulkStoreFailureItem(s.id, s.name, msg)
                }
            }
        }
        return BulkStoreActionResultSummary(actionLabel, succeeded, failures)
    }

    suspend fun executeBulkSendVersionAnnouncements(
        stores: List<StoreSummary>,
        title: String,
        message: String,
        recommendedVersionName: String,
        recommendedVersionCode: Int,
        downloadUrl: String,
        level: AnnouncementLevel,
        minimumVersionName: String,
        minimumVersionCode: Int,
        onChunkSucceeded: (List<AppAnnouncementConfig>) -> Unit = {}
    ): BulkStoreActionResultSummary {
        val chunks = chunkBulkStoreActions(stores, opsPerStore = 1, maxOps = MAX_BULK_STORE_BATCH_OPS - 1)
        val uid = runCatching { requireUserId() }.getOrDefault("")
        val email = runCatching { requireVerifiedEmail() }.getOrDefault("")
        val cleanTitle = title.trim().ifBlank { "Nueva versión disponible" }.take(120)
        val cleanMessage = message.trim().ifBlank { "Hay una nueva actualización de Kazita." }.take(1000)
        val cleanUrl = downloadUrl.trim().ifBlank { KazitaSampleData.effectiveHostingBaseUrl() }.take(500)
        var succeeded = 0
        val failures = mutableListOf<BulkStoreFailureItem>()

        for (chunk in chunks) {
            try {
                val nowMs = System.currentTimeMillis()
                val batch = db.batch()
                val createdAnns = mutableListOf<AppAnnouncementConfig>()
                chunk.items.forEach { store ->
                    val annId = "ann_${nowMs}_${store.id.take(16)}_${UUID.randomUUID().toString().take(6)}"
                    val ann = AppAnnouncementConfig(
                        id = annId,
                        active = true,
                        levelRaw = level.name,
                        targetScope = AnnouncementScope.STORE.name,
                        targetStoreId = store.id,
                        recommendedVersionName = recommendedVersionName.trim().take(40),
                        recommendedVersionCode = recommendedVersionCode.coerceIn(0, 1_000_000),
                        minimumVersionName = minimumVersionName.trim().take(40),
                        minimumVersionCode = minimumVersionCode.coerceIn(0, 1_000_000),
                        title = cleanTitle,
                        message = cleanMessage,
                        downloadUrl = cleanUrl,
                        publishedAtMs = nowMs
                    )
                    batch.set(
                        db.collection("app_announcements").document(annId),
                        mapOf(
                            "active" to ann.active,
                            "levelRaw" to ann.levelRaw,
                            "targetScope" to ann.targetScope,
                            "targetStoreId" to ann.targetStoreId,
                            "recommendedVersionName" to ann.recommendedVersionName,
                            "recommendedVersionCode" to ann.recommendedVersionCode,
                            "minimumVersionName" to ann.minimumVersionName,
                            "minimumVersionCode" to ann.minimumVersionCode,
                            "title" to ann.title,
                            "message" to ann.message,
                            "downloadUrl" to ann.downloadUrl,
                            "publishedAtMs" to nowMs,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    createdAnns += ann
                }
                val logId = "plog_${nowMs}_${UUID.randomUUID().toString().take(8)}"
                batch.set(
                    db.collection("platform_audit_logs").document(logId),
                    mapOf(
                        "storeId" to "PLATFORM",
                        "actorUid" to uid,
                        "actorEmail" to email.take(120),
                        "actorRole" to KazitaRole.SUPERUSER.name,
                        "actionType" to "BULK_VERSION_NOTICE_SENT",
                        "targetId" to "BULK_${chunk.items.size}",
                        "summary" to "Aviso de versión enviado a ${chunk.items.size} tiendas: $cleanTitle".take(300),
                        "createdAtMs" to nowMs,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                succeeded += chunk.items.size
                onChunkSucceeded(createdAnns)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = wrapFirestoreFailure(e, OperationType.CREATE, "app_announcements").message ?: "Error al enviar aviso"
                chunk.items.forEach { s ->
                    failures += BulkStoreFailureItem(s.id, s.name, msg)
                }
            }
        }
        return BulkStoreActionResultSummary("Enviar aviso de versión", succeeded, failures)
    }

    fun observeReturns(
        storeId: String,
        isSellerOnly: Boolean,
        userEmail: String
    ): Flow<List<KazitaReturn>> = flow {
        val uid = requireUserId()
        val cleanEmail = normalizeGoogleEmail(userEmail)
        val col = db.collection("stores").document(storeId).collection("returns")
        val query = if (isSellerOnly) {
            col.whereEqualTo("sellerEmail", cleanEmail).limit(200)
        } else {
            col.orderBy("createdAtMs", Query.Direction.DESCENDING).limit(250)
        }
        val path = "stores/$storeId/returns"
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(KazitaReturn::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeCommissionPayouts(
        storeId: String,
        isSellerOnly: Boolean,
        userEmail: String
    ): Flow<List<CommissionPayout>> = flow {
        val uid = requireUserId()
        val cleanEmail = normalizeGoogleEmail(userEmail)
        val col = db.collection("stores").document(storeId).collection("commission_payouts")
        val query = if (isSellerOnly) {
            col.whereEqualTo("sellerEmail", cleanEmail).limit(120)
        } else {
            col.orderBy("paidAtMs", Query.Direction.DESCENDING).limit(150)
        }
        val path = "stores/$storeId/commission_payouts"
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE)
                .map { snap ->
                    snap.toObjects(CommissionPayout::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.paidAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    /**
     * Registra una devolución o cambio en un único `WriteBatch` atómico (apto sin conexión con
     * `FieldValue.increment`):
     * 1) crea `stores/{storeId}/returns/{returnId}` (inmutable)
     * 2) actualiza parcialmente la venta (`lineItems`, `returnedTotal`, `returnStatusRaw`, y saldo pendiente si aplica)
     * 3) repone stock con `FieldValue.increment(+qty)` en productos marcados para volver al stock
     * 4) descuenta stock con `FieldValue.increment(-qty)` en productos entregados por cambio
     * 5) ajusta saldo/gasto/saldo a favor del cliente con `FieldValue.increment`
     * 6) si el movimiento es en EFECTIVO y hay caja abierta (y el usuario es gerencia), crea el `CashMovement`
     */
    suspend fun registerReturnOrExchangeBatch(
        storeId: String,
        returnRecord: KazitaReturn,
        originalSale: KazitaSale,
        calc: SaleReturnOrExchangeCalculation,
        clientSnapshot: StoreClient?,
        openCashSessionId: String,
        isManager: Boolean,
        cashMovementId: String? = null
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val returnRef = storeRef.collection("returns").document(returnRecord.id)
        val saleRef = storeRef.collection("sales").document(originalSale.id)
        return try {
            val uid = requireUserId()
            val email = requireVerifiedEmail()
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()

            val returnLinesPayload = returnRecord.lines.map { rl ->
                buildMap<String, Any> {
                    put("lineIndex", rl.lineIndex)
                    put("productId", rl.productId.take(120))
                    put("productName", rl.productName.trim().take(100))
                    put("quantity", rl.quantity.coerceAtLeast(1))
                    put("unitPricePaid", rl.unitPricePaid.coerceAtLeast(0.0))
                    put("paidSubtotal", rl.paidSubtotal.coerceAtLeast(0.0))
                    put("commissionReversed", rl.commissionReversed.coerceAtLeast(0.0))
                    put("returnToStock", rl.returnToStock)
                    if (rl.variantId.isNotBlank()) put("variantId", rl.variantId.trim().take(64))
                    if (rl.variantLabel.isNotBlank()) put("variantLabel", rl.variantLabel.trim().take(MAX_VARIANT_LABEL_CHARS))
                }
            }
            val exchangeLinesPayload = returnRecord.exchangeLines.map { el ->
                buildMap<String, Any> {
                    put("productId", el.productId.take(120))
                    put("productName", el.productName.trim().take(100))
                    put("quantity", el.quantity.coerceAtLeast(1))
                    put("unitPrice", el.unitPrice.coerceAtLeast(0.0))
                    put("subtotal", el.subtotal.coerceAtLeast(0.0))
                    if (el.variantId.isNotBlank()) put("variantId", el.variantId.trim().take(64))
                    if (el.variantLabel.isNotBlank()) put("variantLabel", el.variantLabel.trim().take(MAX_VARIANT_LABEL_CHARS))
                }
            }
            val returnPayload = mapOf(
                "storeId" to storeId,
                "saleId" to originalSale.id,
                "saleReceiptCode" to returnRecord.saleReceiptCode.take(40),
                "sellerId" to returnRecord.sellerId.take(80),
                "sellerEmail" to returnRecord.sellerEmail.trim().lowercase().ifBlank { email }.take(120),
                "sellerName" to returnRecord.sellerName.trim().take(60),
                "clientId" to returnRecord.clientId.take(120),
                "clientName" to returnRecord.clientName.trim().take(80),
                "clientPhone" to returnRecord.clientPhone.trim().take(40),
                "lines" to returnLinesPayload,
                "exchangeLines" to exchangeLinesPayload,
                "totalReturnedAmount" to returnRecord.totalReturnedAmount.coerceAtLeast(0.0),
                "exchangeTotalAmount" to returnRecord.exchangeTotalAmount.coerceAtLeast(0.0),
                "netDifference" to returnRecord.netDifference,
                "receivableReductionAmount" to returnRecord.receivableReductionAmount.coerceAtLeast(0.0),
                "storeCreditGranted" to returnRecord.storeCreditGranted.coerceAtLeast(0.0),
                "cashRefundAmount" to returnRecord.cashRefundAmount.coerceAtLeast(0.0),
                "customerChargeAmount" to returnRecord.customerChargeAmount.coerceAtLeast(0.0),
                "resolutionRaw" to returnRecord.resolution.name,
                "paymentMethodRaw" to returnRecord.paymentMethod.name,
                "reasonRaw" to returnRecord.reason.name,
                "reasonNote" to returnRecord.reasonNote.trim().take(240),
                "returnToStock" to returnRecord.returnToStock,
                "commissionReversed" to returnRecord.commissionReversed.coerceAtLeast(0.0),
                "exceededReturnWindow" to returnRecord.exceededReturnWindow,
                "giftCardRefundCode" to returnRecord.giftCardRefundCode.trim().take(20),
                "recordedByUid" to uid,
                "recordedByEmail" to email.take(120),
                "recordedByName" to returnRecord.recordedByName.trim().take(60),
                "createdAtMs" to returnRecord.createdAtMs.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp()
            )
            batch.set(returnRef, returnPayload)

            val updatedSaleLineMaps = calc.updatedSaleLines.map { line ->
                buildMap<String, Any> {
                    put("productId", line.productId.take(120))
                    put("productName", line.productName.trim().take(100))
                    put("quantity", line.quantity.coerceAtLeast(1))
                    put("unitPrice", line.unitPrice.coerceAtLeast(0.0))
                    put("subtotal", line.subtotal.coerceAtLeast(0.0))
                    if (line.promoId.isNotBlank()) put("promoId", line.promoId.trim().take(120))
                    if (line.promoDiscount > 0.0) put("promoDiscount", line.promoDiscount.coerceAtLeast(0.0))
                    if (line.returnedQuantity > 0) put("returnedQuantity", line.returnedQuantity)
                    if (line.commissionAmount > 0.0) put("commissionAmount", line.commissionAmount.coerceAtLeast(0.0))
                    if (line.variantId.isNotBlank()) put("variantId", line.variantId.trim().take(64))
                    if (line.variantLabel.isNotBlank()) put("variantLabel", line.variantLabel.trim().take(MAX_VARIANT_LABEL_CHARS))
                }
            }
            val saleUpdates = mutableMapOf<String, Any>(
                "lineItems" to updatedSaleLineMaps,
                "returnedTotal" to calc.nextSaleReturnedTotal.coerceIn(0.0, originalSale.totalAmount),
                "returnStatusRaw" to calc.nextSaleReturnStatus.name,
                "updatedAtMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (calc.receivableReductionAmount > 0.005) {
                saleUpdates["balancePending"] = calc.nextSaleBalancePending.coerceAtLeast(0.0)
                saleUpdates["paymentStatusRaw"] = calc.nextSalePaymentStatus.name
            }
            batch.update(saleRef, saleUpdates)

            val netStockDeltaByProduct = linkedMapOf<String, Int>()
            val netStockDeltaByVariant = linkedMapOf<Pair<String, String>, Int>()
            returnRecord.lines.forEach { rl ->
                val pid = rl.productId.trim()
                val vid = rl.variantId.trim()
                if (rl.returnToStock && pid.isNotBlank() && rl.quantity > 0) {
                    netStockDeltaByProduct[pid] = (netStockDeltaByProduct[pid] ?: 0) + rl.quantity
                    if (vid.isNotBlank()) {
                        val key = pid to vid
                        netStockDeltaByVariant[key] = (netStockDeltaByVariant[key] ?: 0) + rl.quantity
                    }
                }
            }
            returnRecord.exchangeLines.forEach { el ->
                val pid = el.productId.trim()
                val vid = el.variantId.trim()
                if (pid.isNotBlank() && el.quantity > 0) {
                    netStockDeltaByProduct[pid] = (netStockDeltaByProduct[pid] ?: 0) - el.quantity
                    if (vid.isNotBlank()) {
                        val key = pid to vid
                        netStockDeltaByVariant[key] = (netStockDeltaByVariant[key] ?: 0) - el.quantity
                    }
                }
            }
            netStockDeltaByVariant.forEach { (key, delta) ->
                if (delta != 0) {
                    val (pid, vid) = key
                    batch.update(
                        storeRef.collection("products").document(pid).collection("variants").document(vid),
                        mapOf(
                            "stock" to FieldValue.increment(delta.toLong()),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            netStockDeltaByProduct.forEach { (pid, delta) ->
                if (delta != 0) {
                    batch.update(
                        storeRef.collection("products").document(pid),
                        mapOf(
                            "stock" to FieldValue.increment(delta.toLong()),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            if (originalSale.clientId.isNotBlank() && clientSnapshot != null) {
                val clientUpdates = mutableMapOf<String, Any>()
                val creditDec = minOf(clientSnapshot.creditBalance.coerceAtLeast(0.0), calc.receivableReductionAmount.coerceAtLeast(0.0))
                if (creditDec > 0.005) {
                    clientUpdates["creditBalance"] = FieldValue.increment(-creditDec)
                }
                val netSpentDelta = (calc.exchangeTotalAmount - calc.totalReturnedAmount)
                val safeSpentIncrement = if (netSpentDelta < 0.0) {
                    -minOf(clientSnapshot.totalSpent.coerceAtLeast(0.0), kotlin.math.abs(netSpentDelta))
                } else {
                    netSpentDelta
                }
                if (kotlin.math.abs(safeSpentIncrement) > 0.005) {
                    clientUpdates["totalSpent"] = FieldValue.increment(safeSpentIncrement)
                }
                if (calc.storeCreditGranted > 0.005) {
                    clientUpdates["storeCreditBalance"] = FieldValue.increment(calc.storeCreditGranted)
                }
                if (clientUpdates.isNotEmpty()) {
                    clientUpdates["updatedAtMs"] = nowMs
                    clientUpdates["updatedAt"] = FieldValue.serverTimestamp()
                    batch.update(storeRef.collection("clients").document(originalSale.clientId), clientUpdates)
                }
            }

            if (isManager && openCashSessionId.isNotBlank() && !cashMovementId.isNullOrBlank() &&
                returnRecord.paymentMethod == SalePaymentMethod.EFECTIVO
            ) {
                val movType: CashMovementType?
                val movAmt: Double
                val movNote: String
                when {
                    calc.cashRefundAmount > 0.01 -> {
                        movType = CashMovementType.RETIRO
                        movAmt = calc.cashRefundAmount
                        movNote = "Reembolso devolución ${returnRecord.shortReturnCode()} (${returnRecord.saleReceiptCode})".take(240)
                    }
                    calc.customerChargeAmount > 0.01 -> {
                        movType = CashMovementType.INGRESO
                        movAmt = calc.customerChargeAmount
                        movNote = "Diferencia cambio ${returnRecord.shortReturnCode()} (${returnRecord.saleReceiptCode})".take(240)
                    }
                    else -> {
                        movType = null
                        movAmt = 0.0
                        movNote = ""
                    }
                }
                if (movType != null && movAmt > 0.01) {
                    batch.set(
                        storeRef.collection("cash_movements").document(cashMovementId),
                        mapOf(
                            "storeId" to storeId,
                            "sessionId" to openCashSessionId.take(120),
                            "typeRaw" to movType.name,
                            "amount" to movAmt,
                            "note" to movNote,
                            "recordedByUid" to uid,
                            "recordedByEmail" to email.take(120),
                            "recordedByName" to returnRecord.recordedByName.trim().take(60),
                            "createdAtMs" to returnRecord.createdAtMs.coerceAtLeast(0L),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, returnRef.path)
            Result.failure(e)
        }
    }

    suspend fun registerCommissionPayoutBatches(
        storeId: String,
        payout: CommissionPayout,
        openCashSessionId: String = "",
        cashMovementId: String? = null
    ): Result<Unit> {
        val storeRef = db.collection("stores").document(storeId)
        val payoutRef = storeRef.collection("commission_payouts").document(payout.id)
        return try {
            val uid = requireUserId()
            val email = requireVerifiedEmail()
            val nowMs = System.currentTimeMillis()
            val saleChunks = payout.saleIds.chunked(380)
            val firstSaleChunk = saleChunks.firstOrNull().orEmpty()

            val firstBatch = db.batch()
            firstBatch.set(
                payoutRef,
                mapOf(
                    "storeId" to storeId,
                    "sellerId" to payout.sellerId.take(80),
                    "sellerEmail" to payout.sellerEmail.trim().lowercase().take(120),
                    "sellerName" to payout.sellerName.trim().ifBlank { "Equipo" }.take(60),
                    "periodStartMs" to payout.periodStartMs.coerceAtLeast(0L),
                    "periodEndMs" to payout.periodEndMs.coerceAtLeast(payout.periodStartMs),
                    "periodLabel" to payout.periodLabel.trim().take(80),
                    "saleIds" to payout.saleIds.take(200),
                    "returnIds" to payout.returnIds.take(200),
                    "grossCommission" to payout.grossCommission.coerceAtLeast(0.0),
                    "returnsDeduction" to payout.returnsDeduction.coerceAtLeast(0.0),
                    "netAmount" to payout.netAmount.coerceAtLeast(0.0),
                    "paymentMethodRaw" to payout.paymentMethod.name,
                    "note" to payout.note.trim().take(240),
                    "paidAtMs" to payout.paidAtMs.coerceAtLeast(0L),
                    "recordedByUid" to uid,
                    "recordedByEmail" to email.take(120),
                    "recordedByName" to payout.recordedByName.trim().take(60),
                    "createdAtMs" to payout.createdAtMs.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            firstSaleChunk.forEach { saleId ->
                firstBatch.update(
                    storeRef.collection("sales").document(saleId),
                    mapOf(
                        "commissionPayoutId" to payout.id.take(80),
                        "commissionPaidAtMs" to payout.paidAtMs.coerceAtLeast(1L),
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (openCashSessionId.isNotBlank() && !cashMovementId.isNullOrBlank() &&
                payout.paymentMethod == SalePaymentMethod.EFECTIVO && payout.netAmount > 0.01
            ) {
                firstBatch.set(
                    storeRef.collection("cash_movements").document(cashMovementId),
                    mapOf(
                        "storeId" to storeId,
                        "sessionId" to openCashSessionId.take(120),
                        "typeRaw" to CashMovementType.RETIRO.name,
                        "amount" to payout.netAmount,
                        "note" to "Liquidación comisiones ${payout.sellerName} (${payout.shortPayoutCode()})".take(240),
                        "recordedByUid" to uid,
                        "recordedByEmail" to email.take(120),
                        "recordedByName" to payout.recordedByName.trim().take(60),
                        "createdAtMs" to payout.paidAtMs.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            firstBatch.commit().await()

            for (extraChunk in saleChunks.drop(1)) {
                val batch = db.batch()
                extraChunk.forEach { saleId ->
                    batch.update(
                        storeRef.collection("sales").document(saleId),
                        mapOf(
                            "commissionPayoutId" to payout.id.take(80),
                            "commissionPaidAtMs" to payout.paidAtMs.coerceAtLeast(1L),
                            "updatedAtMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, payoutRef.path)
            Result.failure(e)
        }
    }

    suspend fun fetchPosterSettings(storeId: String): Result<StoreQrPosterSettings> {
        val docPath = "stores/$storeId/settings/$POSTER_SETTINGS_DOC_ID"
        return try {
            requireUserId()
            val snap = db.document(docPath).get().await()
            if (!snap.exists()) {
                return Result.success(StoreQrPosterSettings(storeId = storeId))
            }
            val parsed = snap.toObject(StoreQrPosterSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.sanitized(storeId)
                ?: StoreQrPosterSettings(storeId = storeId)
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePosterSettings(
        storeId: String,
        settings: StoreQrPosterSettings
    ): Result<StoreQrPosterSettings> {
        val docPath = "stores/$storeId/settings/$POSTER_SETTINGS_DOC_ID"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val clean = settings.sanitized(storeId).copy(updatedAtMs = nowMs)
            val payload = mapOf(
                "storeId" to clean.storeId,
                "headline" to clean.headline,
                "formatRaw" to clean.formatRaw,
                "orientationRaw" to clean.orientationRaw,
                "styleRaw" to clean.styleRaw,
                "targetRaw" to clean.targetRaw,
                "showWhatsapp" to clean.showWhatsapp,
                "whatsappPhone" to clean.whatsappPhone,
                "customNote" to clean.customNote,
                "showWhatsappQr" to clean.showWhatsappQr,
                "updatedAtMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(docPath).set(payload).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observePosterSettings(storeId: String): Flow<StoreQrPosterSettings> = callbackFlow {
        val uid = currentFirebaseUser()?.uid
        if (uid.isNullOrBlank() || storeId.isBlank()) {
            trySend(StoreQrPosterSettings(storeId = storeId))
            close()
            return@callbackFlow
        }
        val docPath = "stores/$storeId/settings/$POSTER_SETTINGS_DOC_ID"
        val reg = db.document(docPath).addSnapshotListener { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, docPath)
                close(error)
                return@addSnapshotListener
            }
            val parsed = if (snap != null && snap.exists()) {
                snap.toObject(StoreQrPosterSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.sanitized(storeId)
                    ?: StoreQrPosterSettings(storeId = storeId)
            } else {
                StoreQrPosterSettings(storeId = storeId)
            }
            trySend(parsed)
        }
        awaitClose { reg.remove() }
    }

    suspend fun saveBrandingSettings(
        storeId: String,
        config: com.example.data.model.StoreBrandingConfig
    ): Result<com.example.data.model.StoreBrandingConfig> {
        val docPath = "stores/$storeId/settings/branding"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val clean = config.normalized().copy(storeId = storeId, updatedAtMs = nowMs)
            val payload = clean.toFirestoreMap(storeId).toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.document(docPath).set(payload).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeBrandingSettings(storeId: String): Flow<com.example.data.model.StoreBrandingConfig?> = callbackFlow {
        val uid = currentFirebaseUser()?.uid
        if (uid.isNullOrBlank() || storeId.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val docPath = "stores/$storeId/settings/branding"
        val reg = db.document(docPath).addSnapshotListener { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, docPath)
                trySend(null)
                return@addSnapshotListener
            }
            val parsed = if (snap != null && snap.exists()) {
                com.example.data.model.StoreBrandingConfig.fromFirestoreMap(storeId, snap.data)
            } else {
                null
            }
            trySend(parsed)
        }
        awaitClose { reg.remove() }
    }

    suspend fun saveSaleInstallmentPlan(
        storeId: String,
        saleId: String,
        plan: com.example.data.model.InstallmentPlan
    ): Result<Unit> {
        val docPath = "stores/$storeId/sales/$saleId"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            db.document(docPath).update(
                mapOf(
                    "installmentPlan" to plan.toFirestoreMap(),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveStorePaymentInfo(
        storeId: String,
        info: com.example.data.model.StorePaymentInfo
    ): Result<com.example.data.model.StorePaymentInfo> {
        val docPath = "stores/$storeId/settings/${com.example.data.model.STORE_PAYMENT_INFO_DOC_ID}"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val clean = info.normalized().copy(storeId = storeId, updatedAtMs = nowMs)
            val payload = clean.toFirestoreMap(storeId).toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.document(docPath).set(payload).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeStorePaymentInfo(storeId: String): Flow<com.example.data.model.StorePaymentInfo?> = callbackFlow {
        val uid = currentFirebaseUser()?.uid
        if (uid.isNullOrBlank() || storeId.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val docPath = "stores/$storeId/settings/${com.example.data.model.STORE_PAYMENT_INFO_DOC_ID}"
        val reg = db.document(docPath).addSnapshotListener { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, docPath)
                trySend(null)
                return@addSnapshotListener
            }
            val parsed = if (snap != null && snap.exists()) {
                com.example.data.model.StorePaymentInfo.fromFirestoreMap(storeId, snap.data)
            } else {
                null
            }
            trySend(parsed)
        }
        awaitClose { reg.remove() }
    }

    suspend fun savePaymentMethodsSettings(
        storeId: String,
        settings: com.example.data.model.PaymentMethodsSettings
    ): Result<com.example.data.model.PaymentMethodsSettings> {
        val docPath = "stores/$storeId/settings/${com.example.data.model.STORE_PAYMENT_METHODS_DOC_ID}"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val clean = settings.copy(
                storeId = storeId,
                methods = settings.methods.take(com.example.data.model.MAX_PAYMENT_METHODS_CONFIG).map { it.normalized() },
                updatedAtMs = nowMs
            )
            val payload = clean.toFirestoreMap(storeId).toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.document(docPath).set(payload).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observePaymentMethodsSettings(storeId: String): Flow<com.example.data.model.PaymentMethodsSettings?> = callbackFlow {
        val uid = currentFirebaseUser()?.uid
        if (uid.isNullOrBlank() || storeId.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val docPath = "stores/$storeId/settings/${com.example.data.model.STORE_PAYMENT_METHODS_DOC_ID}"
        val reg = db.document(docPath).addSnapshotListener { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, docPath)
                trySend(null)
                return@addSnapshotListener
            }
            val parsed = if (snap != null && snap.exists()) {
                com.example.data.model.PaymentMethodsSettings.fromFirestoreMap(storeId, snap.data)
            } else {
                null
            }
            trySend(parsed)
        }
        awaitClose { reg.remove() }
    }

    fun observeGiftCards(storeId: String): Flow<List<com.example.data.model.GiftCardRecord>> = callbackFlow {
        val uid = currentFirebaseUser()?.uid
        if (uid.isNullOrBlank() || storeId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val colPath = "stores/$storeId/gift_cards"
        val reg = db.collection(colPath).addSnapshotListener { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.LIST, colPath)
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { doc ->
                runCatching {
                    doc.toObject(
                        com.example.data.model.GiftCardRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.getOrNull()
            }?.sortedByDescending { it.createdAtMs }.orEmpty()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    suspend fun createGiftCardWithSaleBatch(
        storeId: String,
        card: com.example.data.model.GiftCardRecord,
        originSale: KazitaSale
    ): Result<Unit> {
        val cardRef = db.collection("stores").document(storeId).collection("gift_cards").document(card.code)
        val saleRef = db.collection("stores").document(storeId).collection("sales").document(originSale.id)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val cardPayload = mapOf(
                "storeId" to storeId,
                "amount" to com.example.data.model.roundMoney(card.amount),
                "balance" to com.example.data.model.roundMoney(card.balance),
                "expiresAtMs" to card.expiresAtMs,
                "statusRaw" to com.example.data.model.GiftCardStatus.ACTIVE.name,
                "originSaleId" to originSale.id,
                "buyerName" to card.buyerName.trim().take(80),
                "recipientName" to card.recipientName.trim().take(80),
                "createdByUid" to card.createdByUid,
                "createdByEmail" to card.createdByEmail.trim().lowercase().take(120),
                "createdByName" to card.createdByName.trim().take(60),
                "createdAtMs" to nowMs,
                "updatedAtMs" to nowMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val salePayload = mapOf(
                "storeId" to storeId,
                "sellerId" to originSale.sellerId,
                "sellerEmail" to originSale.sellerEmail.trim().lowercase().take(120),
                "sellerName" to originSale.sellerName.trim().take(60),
                "itemsSummary" to originSale.itemsSummary.trim().take(240),
                "lineItems" to emptyList<Map<String, Any>>(),
                "totalAmount" to com.example.data.model.roundMoney(originSale.totalAmount),
                "paymentMethodRaw" to originSale.resolvedPaymentMethod().name,
                "paymentStatusRaw" to SalePaymentStatus.PAGADA.name,
                "amountPaid" to com.example.data.model.roundMoney(originSale.totalAmount),
                "balancePending" to 0.0,
                "clientId" to originSale.clientId.take(120),
                "clientName" to originSale.clientName.trim().take(80),
                "clientPhone" to originSale.clientPhone.trim().take(40),
                "sellerProfitEarned" to 0.0,
                "source" to com.example.data.model.GIFT_CARD_SALE_SOURCE,
                "sourceRef" to card.code,
                "giftCardCode" to card.code,
                "createdAtMs" to nowMs,
                "updatedAtMs" to nowMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.runBatch { batch ->
                batch.set(saleRef, salePayload)
                batch.set(cardRef, cardPayload)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, cardRef.path)
            Result.failure(e)
        }
    }

    suspend fun createGiftCardForReturn(
        storeId: String,
        card: com.example.data.model.GiftCardRecord
    ): Result<Unit> {
        val cardRef = db.collection("stores").document(storeId).collection("gift_cards").document(card.code)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val payload = mapOf(
                "storeId" to storeId,
                "amount" to com.example.data.model.roundMoney(card.amount),
                "balance" to com.example.data.model.roundMoney(card.balance),
                "expiresAtMs" to card.expiresAtMs,
                "statusRaw" to com.example.data.model.GiftCardStatus.ACTIVE.name,
                "originSaleId" to card.originSaleId,
                "buyerName" to card.buyerName.trim().take(80),
                "recipientName" to card.recipientName.trim().take(80),
                "createdByUid" to card.createdByUid,
                "createdByEmail" to card.createdByEmail.trim().lowercase().take(120),
                "createdByName" to card.createdByName.trim().take(60),
                "createdAtMs" to nowMs,
                "updatedAtMs" to nowMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            cardRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, cardRef.path)
            Result.failure(e)
        }
    }

    suspend fun fetchGiftCardOnline(
        storeId: String,
        rawCode: String
    ): Result<com.example.data.model.GiftCardRecord?> {
        val code = com.example.data.model.normalizeGiftCardCode(rawCode)
        val docPath = "stores/$storeId/gift_cards/$code"
        if (code.length != com.example.data.model.GIFT_CARD_CODE_LENGTH) {
            return Result.success(null)
        }
        return try {
            requireUserId()
            val snap = db.document(docPath).get(com.google.firebase.firestore.Source.SERVER).await()
            val card = if (snap.exists()) {
                snap.toObject(com.example.data.model.GiftCardRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(card)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun redeemGiftCardAtomically(
        storeId: String,
        code: String,
        saleId: String,
        amount: Double,
        redemptionId: String,
        userUid: String,
        userEmail: String,
        userName: String
    ): Result<com.example.data.model.GiftCardRecord> {
        val cleanCode = com.example.data.model.normalizeGiftCardCode(code)
        val cardRef = db.collection("stores").document(storeId).collection("gift_cards").document(cleanCode)
        val redRef = cardRef.collection("redemptions").document(redemptionId)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val updated = db.runTransaction { tx ->
                val snap = tx.get(cardRef)
                if (!snap.exists()) throw IllegalStateException("No encontramos ningún vale con ese código.")
                val current = snap.toObject(
                    com.example.data.model.GiftCardRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: throw IllegalStateException("El vale no tiene un formato válido.")
                val check = com.example.data.model.validateGiftCardRedemption(
                    card = current,
                    saleTotal = amount,
                    nowMs = nowMs,
                    isOnline = true
                )
                if (check is com.example.data.model.GiftCardRedemptionCheck.Invalid) {
                    throw IllegalStateException(check.reason)
                }
                val valid = check as com.example.data.model.GiftCardRedemptionCheck.Valid
                if (valid.appliedAmount < amount - 0.01) {
                    throw IllegalStateException("El saldo actual del vale ya no alcanza para este importe.")
                }
                val nextStatus = valid.nextStatus.name
                val newBalance = valid.remainingBalance
                tx.update(
                    cardRef,
                    mapOf(
                        "balance" to newBalance,
                        "statusRaw" to nextStatus,
                        "lastRedemptionId" to redemptionId,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    redRef,
                    mapOf(
                        "storeId" to storeId,
                        "code" to cleanCode,
                        "saleId" to saleId,
                        "amount" to valid.appliedAmount,
                        "balanceAfter" to newBalance,
                        "redeemedByUid" to userUid,
                        "redeemedByEmail" to userEmail.trim().lowercase().take(120),
                        "redeemedByName" to userName.trim().take(60),
                        "createdAtMs" to nowMs,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                current.copy(
                    balance = newBalance,
                    statusRaw = nextStatus,
                    updatedAtMs = nowMs
                )
            }.await()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, cardRef.path)
            Result.failure(e)
        }
    }

    suspend fun voidGiftCard(
        storeId: String,
        code: String,
        voidedBy: String,
        reason: String = ""
    ): Result<Unit> {
        val cleanCode = com.example.data.model.normalizeGiftCardCode(code)
        val cardRef = db.collection("stores").document(storeId).collection("gift_cards").document(cleanCode)
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            cardRef.update(
                mapOf(
                    "statusRaw" to com.example.data.model.GiftCardStatus.VOIDED.name,
                    "voidedAtMs" to nowMs,
                    "voidedBy" to voidedBy.trim().take(120),
                    "voidReason" to reason.trim().take(160),
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, cardRef.path)
            Result.failure(e)
        }
    }

    /**
     * Cambia el código de una tienda (exclusivo Superusuario) y guarda el código anterior
     * en `previousCodes` (máximo 5) dentro de `public_catalog/{storeId}` para que los carteles
     * impresos con el código viejo sigan funcionando.
     */
    suspend fun changeStoreCodeBySuperuser(
        store: StoreSummary,
        newCodeRaw: String
    ): Result<List<String>> {
        val storeId = store.id
        val oldCode = store.effectiveStoreCode()
        val newCode = newCodeRaw.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
        if (newCode.length !in 4..12) {
            return Result.failure(IllegalArgumentException("El código debe tener entre 4 y 12 caracteres (A-Z, 0-9 o -)."))
        }
        if (newCode == oldCode) {
            return Result.success(emptyList())
        }
        val storePath = "stores/$storeId"
        return try {
            requireUserId()
            val codeRef = db.collection("store_codes").document(newCode)
            val existingCodeSnap = codeRef.get().await()
            if (existingCodeSnap.exists() && existingCodeSnap.getString("storeId") != storeId) {
                return Result.failure(IllegalStateException("Ese código ya pertenece a otra tienda."))
            }
            val pubRef = db.collection("public_catalog").document(storeId)
            val pubSnap = pubRef.get().await()
            val currentPrev = if (pubSnap.exists()) {
                (pubSnap.get("previousCodes") as? List<*>)
                    ?.mapNotNull { it?.toString()?.trim()?.uppercase()?.takeIf { s -> s.length >= 4 } }
                    .orEmpty()
            } else emptyList()
            val nextPrev = appendPreviousStoreCode(currentPrev, oldCode, newCode)
            val nowMs = System.currentTimeMillis()
            val batch = db.batch()
            batch.update(
                db.document(storePath),
                mapOf(
                    "storeCode" to newCode,
                    "updatedAtMs" to nowMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val ownerEmails = store.resolvedOwnerEmails()
            batch.set(
                codeRef,
                mapOf(
                    "storeCode" to newCode,
                    "storeId" to storeId,
                    "storeName" to store.name.trim().take(60),
                    "ownerEmails" to ownerEmails,
                    "active" to store.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (pubSnap.exists()) {
                batch.update(
                    pubRef,
                    mapOf(
                        "storeCode" to newCode,
                        "previousCodes" to nextPrev,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val profRef = db.collection("public_profiles").document(storeId)
            val profSnap = runCatching { profRef.get().await() }.getOrNull()
            if (profSnap != null && profSnap.exists()) {
                val profPrev = (profSnap.get("previousCodes") as? List<*>)
                    ?.mapNotNull { it?.toString()?.trim()?.uppercase() }
                    .orEmpty()
                val nextProfPrev = appendPreviousStoreCode(profPrev, oldCode, newCode)
                batch.update(
                    profRef,
                    mapOf(
                        "storeCode" to newCode,
                        "previousCodes" to nextProfPrev,
                        "updatedAtMs" to nowMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(nextPrev)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, storePath)
            Result.failure(e)
        }
    }

    // ==================== A. LISTA DE ESPERA (stores/{id}/waitlist/{id}) ====================

    fun observeWaitlist(
        storeId: String,
        isSellerOnly: Boolean,
        userEmail: String
    ): Flow<List<WaitlistEntry>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/waitlist"
        val col = db.collection("stores").document(storeId).collection("waitlist")
        val query = if (isSellerOnly) {
            col.whereEqualTo("recordedByEmail", normalizeGoogleEmail(userEmail))
        } else {
            col
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(WaitlistEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun fetchWaitingEntriesForProduct(
        storeId: String,
        productId: String,
        isSellerOnly: Boolean,
        userEmail: String
    ): Result<List<WaitlistEntry>> {
        val path = "stores/$storeId/waitlist"
        return try {
            requireUserId()
            val col = db.collection("stores").document(storeId).collection("waitlist")
            val snap = if (isSellerOnly) {
                col.whereEqualTo("recordedByEmail", normalizeGoogleEmail(userEmail)).get().await()
            } else {
                col.whereEqualTo("productId", productId).get().await()
            }
            val list = snap.toObjects(WaitlistEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .filter { it.productId == productId && it.status == WaitlistStatus.ESPERANDO }
                .sortedBy { it.createdAtMs }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun saveWaitlistEntry(
        storeId: String,
        entry: WaitlistEntry
    ): Result<WaitlistEntry> {
        val docRef = if (entry.id.isNotBlank()) {
            db.collection("stores").document(storeId).collection("waitlist").document(entry.id)
        } else {
            db.collection("stores").document(storeId).collection("waitlist").document()
        }
        return try {
            val uid = requireUserId()
            val nowMs = System.currentTimeMillis()
            val email = normalizeGoogleEmail(entry.recordedByEmail.ifBlank { currentFirebaseUser()?.email.orEmpty() })
            val cleanPhone = entry.customerPhone.trim().filter { it.isDigit() || it in "+-() " }.take(30)
            val safePhone = if (cleanPhone.length >= 6) cleanPhone else ""
            val clean = entry.copy(
                id = docRef.id,
                storeId = storeId,
                productNameSnapshot = entry.productNameSnapshot.trim().ifBlank { "Producto" }.take(120),
                customerName = entry.customerName.trim().ifBlank { "Cliente" }.take(80),
                customerPhone = safePhone,
                quantity = entry.quantity.coerceIn(1, 999),
                statusRaw = WaitlistStatus.ESPERANDO.name,
                note = entry.note.trim().take(240),
                createdAtMs = nowMs,
                notifiedAtMs = 0L,
                updatedAtMs = nowMs,
                recordedByUid = uid,
                recordedByEmail = email,
                recordedByName = entry.recordedByName.trim().take(80)
            )
            val payload = mapOf(
                "id" to clean.id,
                "storeId" to clean.storeId,
                "productId" to clean.productId,
                "productNameSnapshot" to clean.productNameSnapshot,
                "clientId" to clean.clientId.take(120),
                "customerName" to clean.customerName,
                "customerPhone" to clean.customerPhone,
                "quantity" to clean.quantity,
                "statusRaw" to clean.statusRaw,
                "note" to clean.note,
                "createdAtMs" to nowMs,
                "notifiedAtMs" to 0L,
                "updatedAtMs" to nowMs,
                "recordedByUid" to clean.recordedByUid,
                "recordedByEmail" to clean.recordedByEmail,
                "recordedByName" to clean.recordedByName,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateWaitlistStatus(
        storeId: String,
        entryId: String,
        nextStatus: WaitlistStatus,
        notifiedAtMs: Long? = null
    ): Result<Unit> {
        val docPath = "stores/$storeId/waitlist/$entryId"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val updates = mutableMapOf<String, Any>(
                "statusRaw" to nextStatus.name,
                "updatedAtMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (notifiedAtMs != null) {
                updates["notifiedAtMs"] = notifiedAtMs.coerceAtLeast(0L)
            } else if (nextStatus == WaitlistStatus.AVISADO) {
                updates["notifiedAtMs"] = nowMs
            }
            db.document(docPath).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== B. TARJETA DIGITAL PÚBLICA (public_profiles/{storeId}) ====================

    fun observePublicProfile(storeId: String): Flow<StorePublicProfile?> = callbackFlow {
        if (!isFirebaseAvailable() || storeId.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val ref = db.collection("public_profiles").document(storeId)
        val reg = ref.addSnapshotListener { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, ref.path)
                return@addSnapshotListener
            }
            if (snap == null || !snap.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            val parsed = runCatching {
                snap.toObject(StorePublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.sanitized(storeId)
            }.getOrNull()
            trySend(parsed)
        }
        awaitClose { reg.remove() }
    }

    suspend fun savePublicProfile(profile: StorePublicProfile): Result<StorePublicProfile> {
        val docPath = "public_profiles/${profile.storeId}"
        return try {
            requireUserId()
            val nowMs = System.currentTimeMillis()
            val clean = profile.sanitized(profile.storeId).copy(updatedAtMs = nowMs)
            val payload = mapOf(
                "storeId" to clean.storeId,
                "storeCode" to clean.storeCode,
                "previousCodes" to clean.previousCodes,
                "published" to clean.published,
                "storeName" to clean.storeName,
                "tagline" to clean.tagline,
                "logoUrl" to clean.logoUrl,
                "primaryColorHex" to clean.primaryColorHex,
                "accentColorHex" to clean.accentColorHex,
                "whatsappPhone" to clean.whatsappPhone,
                "instagramUrl" to clean.instagramUrl,
                "facebookUrl" to clean.facebookUrl,
                "tiktokUrl" to clean.tiktokUrl,
                "websiteUrl" to clean.websiteUrl,
                "address" to clean.address,
                "timeZoneId" to clean.timeZoneId,
                "hours" to clean.hours.map { day ->
                    mapOf(
                        "dayOfWeek" to day.dayOfWeek,
                        "closed" to day.closed,
                        "slots" to day.slots.map { slot ->
                            mapOf("open" to slot.open, "close" to slot.close)
                        }
                    )
                },
                "paymentMethods" to clean.paymentMethods,
                "reviewsUrl" to clean.reviewsUrl,
                "featuredProducts" to clean.featuredProducts.map { fp ->
                    mapOf(
                        "productId" to fp.productId,
                        "name" to fp.name,
                        "price" to fp.price,
                        "photoUrl" to fp.photoUrl
                    )
                },
                "kazitaBrandHidden" to clean.kazitaBrandHidden,
                "active" to clean.active,
                "expiresAtMs" to clean.expiresAtMs,
                "updatedAtMs" to nowMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(docPath).set(payload).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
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
