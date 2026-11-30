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
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.StoreMember
import com.example.data.model.StoreSummary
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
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

sealed class CloudSignInResult {
    data class Success(val firebaseUser: FirebaseUser) : CloudSignInResult()
    data object Cancelled : CloudSignInResult()
    data class Error(val message: String) : CloudSignInResult()
}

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
            put("authInfo", authInfoJson)
        }

        val jsonString = errorInfoJson.toString()
        Log.e("FirestoreError", "Firestore Error: $jsonString")
        return jsonString
    }

    private fun resolveWebClientId(): String? {
        val resId = appContext.resources.getIdentifier("default_web_client_id", "string", appContext.packageName)
        if (resId == 0) return null
        return runCatching { appContext.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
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

    /**
     * Observes stores:
     * - Superuser (leonelizondo16@gmail.com) queries all stores metadata (never subcollections of third-party stores).
     * - Owners/Sellers query only stores where memberEmails contains their verified Google email.
     */
    fun observeStoresForSession(isSuperuser: Boolean, userEmail: String): Flow<List<StoreSummary>> = flow {
        val uid = requireUserId()
        val normalizedEmail = userEmail.trim().lowercase()
        val path = "stores"
        val query = if (isSuperuser && normalizedEmail == KazitaSampleData.SUPERUSER_EMAIL) {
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
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && currentFirebaseUser()?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProducts(storeId: String): Flow<List<KazitaProduct>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/products"
        emitAll(
            db.collection("stores").document(storeId).collection("products")
                .snapshots()
                .map { it.toObjects(KazitaProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && currentFirebaseUser()?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMembers(storeId: String): Flow<List<StoreMember>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/members"
        emitAll(
            db.collection("stores").document(storeId).collection("members")
                .snapshots()
                .map { it.toObjects(StoreMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && currentFirebaseUser()?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSales(storeId: String): Flow<List<KazitaSale>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/sales"
        emitAll(
            db.collection("stores").document(storeId).collection("sales")
                .snapshots()
                .map { it.toObjects(KazitaSale::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && currentFirebaseUser()?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePreOrders(storeId: String): Flow<List<KazitaPreOrder>> = flow {
        val uid = requireUserId()
        val path = "stores/$storeId/pre_orders"
        emitAll(
            db.collection("stores").document(storeId).collection("pre_orders")
                .snapshots()
                .map { it.toObjects(KazitaPreOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && currentFirebaseUser()?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertStoreMetadata(store: StoreSummary, isNew: Boolean = false): Result<Unit> {
        val docPath = "stores/${store.id}"
        return try {
            val uid = requireUserId()
            val ownerEmail = store.ownerEmail.trim().lowercase()
            val memberEmails = (store.memberEmails + ownerEmail)
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(50)
            val payload = mutableMapOf<String, Any>(
                "name" to store.name.trim().take(60),
                "ownerEmail" to ownerEmail,
                "ownerName" to store.ownerName.trim().take(60),
                "ownerUid" to store.ownerUid.ifBlank { if (ownerEmail == requireVerifiedEmail()) uid else "" },
                "active" to store.active,
                "maxAdmins" to store.maxAdmins.coerceIn(1, 50),
                "maxSellers" to store.maxSellers.coerceIn(1, 100),
                "currentAdminsCount" to store.currentAdminsCount.coerceIn(0, 50),
                "currentSellersCount" to store.currentSellersCount.coerceIn(0, 100),
                "memberEmails" to memberEmails,
                "logoPresetId" to store.logoPresetId,
                "customLogoUri" to store.customLogoUri.take(500),
                "paletteId" to store.paletteId,
                "primaryColorHex" to store.primaryColorHex,
                "accentColorHex" to store.accentColorHex,
                "useLogoColors" to store.useLogoColors,
                "pinCode" to store.pinCode.filter { it.isDigit() }.take(4).padEnd(4, '0'),
                "createdAtMs" to store.createdAtMs,
                "updatedAtMs" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                db.document(docPath).set(payload).await()
            } else {
                db.document(docPath).update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStoreQuotasAndStatus(
        storeId: String,
        active: Boolean,
        maxAdmins: Int,
        maxSellers: Int
    ): Result<Unit> {
        val docPath = "stores/$storeId"
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "active" to active,
                    "maxAdmins" to maxAdmins.coerceIn(1, 50),
                    "maxSellers" to maxSellers.coerceIn(1, 100),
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

    suspend fun saveProduct(storeId: String, product: KazitaProduct, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("products").document(product.id)
        val docPath = docRef.path
        return try {
            requireUserId()
            if (isNew) {
                val payload = mapOf(
                    "storeId" to storeId,
                    "name" to product.name.trim().take(80),
                    "category" to product.category.trim().take(40),
                    "stock" to product.stock.coerceAtLeast(0),
                    "minStock" to product.minStock.coerceAtLeast(0),
                    "salePrice" to product.salePrice.coerceAtLeast(0.0),
                    "unitCost" to product.unitCost.coerceAtLeast(0.0),
                    "fixedSellerProfit" to product.fixedSellerProfit.coerceAtLeast(0.0),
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
                        "stock" to product.stock.coerceAtLeast(0),
                        "minStock" to product.minStock.coerceAtLeast(0),
                        "salePrice" to product.salePrice.coerceAtLeast(0.0),
                        "unitCost" to product.unitCost.coerceAtLeast(0.0),
                        "fixedSellerProfit" to product.fixedSellerProfit.coerceAtLeast(0.0),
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

    suspend fun saveMember(storeId: String, member: StoreMember, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("members").document(member.id)
        val docPath = docRef.path
        return try {
            requireUserId()
            if (isNew) {
                docRef.set(
                    mapOf(
                        "storeId" to storeId,
                        "name" to member.name.trim().take(60),
                        "email" to member.email.trim().lowercase().take(120),
                        "roleRaw" to member.roleRaw,
                        "whatsappPhone" to member.whatsappPhone.trim().take(30),
                        "catalogCode" to member.catalogCode.trim().take(30),
                        "active" to member.active,
                        "todaySalesTotal" to member.todaySalesTotal,
                        "todayFixedProfitTotal" to member.todayFixedProfitTotal,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to member.name.trim().take(60),
                        "email" to member.email.trim().lowercase().take(120),
                        "roleRaw" to member.roleRaw,
                        "whatsappPhone" to member.whatsappPhone.trim().take(30),
                        "catalogCode" to member.catalogCode.trim().take(30),
                        "active" to member.active,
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

    suspend fun recordSale(storeId: String, sale: KazitaSale): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("sales").document(sale.id)
        val docPath = docRef.path
        return try {
            requireUserId()
            docRef.set(
                mapOf(
                    "storeId" to storeId,
                    "sellerId" to sale.sellerId,
                    "sellerName" to sale.sellerName.trim().take(60),
                    "itemsSummary" to sale.itemsSummary.trim().take(240),
                    "totalAmount" to sale.totalAmount.coerceAtLeast(0.0),
                    "sellerProfitEarned" to sale.sellerProfitEarned.coerceAtLeast(0.0),
                    "createdAtMs" to sale.createdAtMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePreOrder(storeId: String, preOrder: KazitaPreOrder, isNew: Boolean): Result<Unit> {
        val docRef = db.collection("stores").document(storeId).collection("pre_orders").document(preOrder.id)
        val docPath = docRef.path
        return try {
            requireUserId()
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
                        "sellerId" to preOrder.sellerId,
                        "sellerName" to preOrder.sellerName.trim().take(60),
                        "sellerWhatsapp" to preOrder.sellerWhatsapp.trim().take(30),
                        "statusRaw" to preOrder.statusRaw,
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
                        "statusRaw" to preOrder.statusRaw,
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
}
