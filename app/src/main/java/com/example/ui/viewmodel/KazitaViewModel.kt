package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CartLineItem
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.KazitaSessionUser
import com.example.data.model.PreOrderStatus
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberRole
import com.example.data.model.StoreSummary
import com.example.data.model.formatCurrency
import com.example.data.repository.CloudSignInResult
import com.example.data.repository.KazitaFirestoreRepository
import com.example.data.repository.KazitaLocalSandboxStore
import com.example.data.repository.SandboxSnapshot
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class KazitaViewModel(application: Application) : AndroidViewModel(application) {

    private val localStore = KazitaLocalSandboxStore(application)
    private val cloudRepo = KazitaFirestoreRepository(application)

    private val initialSnapshot = localStore.loadSnapshot()

    private val _stores = MutableStateFlow(initialSnapshot.stores)
    val stores: StateFlow<List<StoreSummary>> = _stores.asStateFlow()

    private val _members = MutableStateFlow(initialSnapshot.members)
    private val _products = MutableStateFlow(initialSnapshot.products)
    private val _sales = MutableStateFlow(initialSnapshot.sales)
    private val _preOrders = MutableStateFlow(initialSnapshot.preOrders)

    private val _sessionUser = MutableStateFlow<KazitaSessionUser?>(null)
    val sessionUser: StateFlow<KazitaSessionUser?> = _sessionUser.asStateFlow()

    private val _showSuperuserMasterPanel = MutableStateFlow(false)
    val showSuperuserMasterPanel: StateFlow<Boolean> = _showSuperuserMasterPanel.asStateFlow()

    private val _isProfitUnlocked = MutableStateFlow(false)
    val isProfitUnlocked: StateFlow<Boolean> = _isProfitUnlocked.asStateFlow()

    private val _fontScaleLevel = MutableStateFlow(localStore.loadFontScale())
    val fontScaleLevel: StateFlow<FontScaleLevel> = _fontScaleLevel.asStateFlow()

    private val _themeMode = MutableStateFlow(localStore.loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _cloudAuthLoading = MutableStateFlow(false)
    val cloudAuthLoading: StateFlow<Boolean> = _cloudAuthLoading.asStateFlow()

    private val _cloudAuthMessage = MutableStateFlow<String?>(null)
    val cloudAuthMessage: StateFlow<String?> = _cloudAuthMessage.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    private val _restockAlertBanner = MutableStateFlow<String?>(null)
    val restockAlertBanner: StateFlow<String?> = _restockAlertBanner.asStateFlow()

    private var cloudListenersJob: Job? = null
    private var storeSubcollectionsJob: Job? = null
    private var observedSubcollectionStoreId: String? = null
    private var hasSeededOwnStoreInCloud: Boolean = false

    /**
     * Active store ONLY resolves to the user's authorized/own store (never third-party stores in Superuser mode).
     */
    val activeStore: StateFlow<StoreSummary?> = combine(_stores, _sessionUser) { list, user ->
        if (user == null) null
        else list.firstOrNull { it.id == user.activeStoreId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /**
     * Privacy-First: operational store data is strictly scoped to the user's own/assigned activeStoreId
     * and hidden when the Superuser is viewing the Master Platform Panel.
     */
    val activeStoreMembers: StateFlow<List<StoreMember>> =
        combine(_members, _sessionUser, _showSuperuserMasterPanel) { list, user, inMasterPanel ->
            if (user == null || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) emptyList()
            else list.filter { it.storeId == user.activeStoreId }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreProducts: StateFlow<List<KazitaProduct>> =
        combine(_products, _sessionUser, _showSuperuserMasterPanel) { list, user, inMasterPanel ->
            if (user == null || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) emptyList()
            else list.filter { it.storeId == user.activeStoreId && it.active }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreSales: StateFlow<List<KazitaSale>> =
        combine(_sales, _sessionUser, _showSuperuserMasterPanel) { list, user, inMasterPanel ->
            if (user == null || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) emptyList()
            else list.filter { it.storeId == user.activeStoreId }.sortedByDescending { it.createdAtMs }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStorePreOrders: StateFlow<List<KazitaPreOrder>> =
        combine(_preOrders, _sessionUser, _showSuperuserMasterPanel) { list, user, inMasterPanel ->
            if (user == null || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) emptyList()
            else list.filter { it.storeId == user.activeStoreId }.sortedByDescending { it.updatedAtMs }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeSellerMember: StateFlow<StoreMember?> =
        combine(activeStoreMembers, _sessionUser) { members, user ->
            if (user == null) null
            else members.firstOrNull { it.id == user.activeMemberId }
                ?: members.firstOrNull { it.email.equals(user.email, ignoreCase = true) }
                ?: members.firstOrNull { it.role == StoreMemberRole.SELLER }
                ?: members.firstOrNull()
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val sandboxMembersPreview: StateFlow<List<StoreMember>> = _members.asStateFlow()

    private fun resolveActiveStore(): StoreSummary? {
        val user = _sessionUser.value ?: return null
        return _stores.value.firstOrNull { it.id == user.activeStoreId }
    }

    private fun resolveActiveSellerMember(storeId: String): StoreMember? {
        val user = _sessionUser.value ?: return null
        val storeMembers = _members.value.filter { it.storeId == storeId }
        return storeMembers.firstOrNull { it.id == user.activeMemberId }
            ?: storeMembers.firstOrNull { it.email.equals(user.email, ignoreCase = true) }
            ?: storeMembers.firstOrNull { it.role == StoreMemberRole.SELLER }
            ?: storeMembers.firstOrNull()
    }

    private fun persistLocal() {
        localStore.saveSnapshot(
            SandboxSnapshot(
                stores = _stores.value,
                members = _members.value,
                products = _products.value,
                sales = _sales.value,
                preOrders = _preOrders.value
            )
        )
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    fun dismissRestockAlert() {
        _restockAlertBanner.value = null
    }

    fun setFontScaleLevel(level: FontScaleLevel) {
        _fontScaleLevel.value = level
        localStore.saveFontScale(level)
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        localStore.saveThemeMode(mode)
    }

    // --- Authentication & Role Selector ---

    fun enterPrototypeRole(role: KazitaRole, storeId: String = KazitaSampleData.SUPERUSER_STORE_ID, memberId: String = "") {
        cloudListenersJob?.cancel()
        _isProfitUnlocked.value = false
        _cloudAuthMessage.value = null

        val targetStore = _stores.value.firstOrNull { it.id == storeId }
            ?: _stores.value.first()

        val resolvedMember = when (role) {
            KazitaRole.SUPERUSER -> _members.value.firstOrNull {
                it.storeId == KazitaSampleData.SUPERUSER_STORE_ID && it.role == StoreMemberRole.ADMIN
            }
            KazitaRole.OWNER_ADMIN -> _members.value.firstOrNull {
                it.storeId == targetStore.id && it.role == StoreMemberRole.ADMIN
            } ?: _members.value.firstOrNull { it.storeId == targetStore.id }
            KazitaRole.SELLER -> _members.value.firstOrNull { it.id == memberId }
                ?: _members.value.firstOrNull { it.storeId == targetStore.id && it.role == StoreMemberRole.SELLER }
                ?: _members.value.firstOrNull { it.storeId == targetStore.id }
        }

        val email = when (role) {
            KazitaRole.SUPERUSER -> KazitaSampleData.SUPERUSER_EMAIL
            KazitaRole.OWNER_ADMIN -> resolvedMember?.email?.ifBlank { targetStore.ownerEmail } ?: targetStore.ownerEmail
            KazitaRole.SELLER -> resolvedMember?.email?.ifBlank { "vendedor@kazita.app" } ?: "vendedor@kazita.app"
        }

        val displayName = when (role) {
            KazitaRole.SUPERUSER -> "Leo Elizondo (Super Usuario)"
            KazitaRole.OWNER_ADMIN -> resolvedMember?.name ?: targetStore.ownerName
            KazitaRole.SELLER -> resolvedMember?.name ?: "Vendedor"
        }

        _showSuperuserMasterPanel.value = (role == KazitaRole.SUPERUSER)
        _sessionUser.value = KazitaSessionUser(
            email = email,
            displayName = displayName,
            role = role,
            activeStoreId = if (role == KazitaRole.SUPERUSER) KazitaSampleData.SUPERUSER_STORE_ID else targetStore.id,
            activeMemberId = resolvedMember?.id ?: "",
            isCloudAuthenticated = false
        )
    }

    fun trySilentCloudSignIn() {
        viewModelScope.launch {
            val firebaseUser = cloudRepo.attemptSilentGoogleSignIn() ?: return@launch
            attachCloudSession(firebaseUser.email ?: "", firebaseUser.displayName ?: "Usuario Kazita")
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            _cloudAuthLoading.value = true
            _cloudAuthMessage.value = null
            when (val res = cloudRepo.signInWithGoogleInteractive(activityContext)) {
                is CloudSignInResult.Success -> {
                    val email = res.firebaseUser.email?.trim()?.lowercase().orEmpty()
                    val name = res.firebaseUser.displayName?.ifBlank { email.substringBefore("@") } ?: "Usuario"
                    attachCloudSession(email, name)
                    _cloudAuthLoading.value = false
                }
                CloudSignInResult.Cancelled -> {
                    _cloudAuthLoading.value = false
                    _cloudAuthMessage.value = "Inicio de sesión cancelado. Toca Continuar con Google para reintentar."
                }
                is CloudSignInResult.Error -> {
                    _cloudAuthLoading.value = false
                    _cloudAuthMessage.value = res.message
                }
            }
        }
    }

    private fun deriveRoleAndStore(email: String): Triple<KazitaRole, String, String> {
        val cleanEmail = email.trim().lowercase()
        val isSuperuser = cleanEmail == KazitaSampleData.SUPERUSER_EMAIL
        val matchingMember = _members.value.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
        val matchingStore = _stores.value.firstOrNull {
            it.ownerEmail.equals(cleanEmail, ignoreCase = true) ||
                it.memberEmails.any { m -> m.equals(cleanEmail, ignoreCase = true) }
        } ?: if (matchingMember != null) {
            _stores.value.firstOrNull { it.id == matchingMember.storeId }
        } else null

        val role = when {
            isSuperuser -> KazitaRole.SUPERUSER
            matchingStore != null && matchingStore.ownerEmail.equals(cleanEmail, ignoreCase = true) -> KazitaRole.OWNER_ADMIN
            matchingMember?.role == StoreMemberRole.ADMIN -> KazitaRole.OWNER_ADMIN
            else -> KazitaRole.SELLER
        }

        val storeId = when {
            isSuperuser -> KazitaSampleData.SUPERUSER_STORE_ID
            matchingStore != null -> matchingStore.id
            else -> _stores.value.firstOrNull()?.id ?: KazitaSampleData.SUPERUSER_STORE_ID
        }

        return Triple(role, storeId, matchingMember?.id ?: "")
    }

    private fun attachCloudSession(emailRaw: String, displayName: String) {
        val email = emailRaw.trim().lowercase()
        val isSuperuser = email == KazitaSampleData.SUPERUSER_EMAIL
        val (role, storeId, memberId) = deriveRoleAndStore(email)

        _isProfitUnlocked.value = false
        _showSuperuserMasterPanel.value = isSuperuser
        _sessionUser.value = KazitaSessionUser(
            email = email,
            displayName = displayName,
            role = role,
            activeStoreId = storeId,
            activeMemberId = memberId,
            isCloudAuthenticated = true
        )

        startCloudListeners(isSuperuser, email, storeId)
    }

    private fun startCloudListeners(isSuperuser: Boolean, email: String, initialStoreId: String) {
        cloudListenersJob?.cancel()
        storeSubcollectionsJob?.cancel()
        observedSubcollectionStoreId = null
        if (!cloudRepo.isFirebaseAvailable() || cloudRepo.currentFirebaseUser() == null) return

        cloudListenersJob = viewModelScope.launch {
            launch {
                cloudRepo.observeStoresForSession(isSuperuser, email)
                    .catch { /* Keep local cache resilient if offline or rules deny */ }
                    .collect { cloudStores ->
                        if (isSuperuser && !hasSeededOwnStoreInCloud &&
                            cloudStores.none { it.id == KazitaSampleData.SUPERUSER_STORE_ID }
                        ) {
                            hasSeededOwnStoreInCloud = true
                            seedSuperuserOwnStoreToCloud()
                        }
                        if (cloudStores.isNotEmpty()) {
                            _stores.value = cloudStores
                            persistLocal()
                            val currentUser = _sessionUser.value
                            if (currentUser != null && currentUser.isCloudAuthenticated) {
                                val (derivedRole, derivedStoreId, derivedMemberId) = deriveRoleAndStore(email)
                                if (derivedRole != currentUser.role ||
                                    derivedStoreId != currentUser.activeStoreId ||
                                    derivedMemberId != currentUser.activeMemberId
                                ) {
                                    _sessionUser.value = currentUser.copy(
                                        role = derivedRole,
                                        activeStoreId = derivedStoreId,
                                        activeMemberId = derivedMemberId
                                    )
                                }
                                if (!isSuperuser || !_showSuperuserMasterPanel.value) {
                                    ensureStoreSubcollectionListeners(derivedStoreId, email)
                                }
                            }
                        }
                    }
            }
            if (!isSuperuser || !_showSuperuserMasterPanel.value) {
                ensureStoreSubcollectionListeners(initialStoreId, email)
            }
        }
    }

    private suspend fun seedSuperuserOwnStoreToCloud() {
        val ownStore = _stores.value.firstOrNull { it.id == KazitaSampleData.SUPERUSER_STORE_ID }
            ?: KazitaSampleData.initialStores().firstOrNull { it.id == KazitaSampleData.SUPERUSER_STORE_ID }
            ?: return
        val res = cloudRepo.upsertStoreMetadata(ownStore, isNew = true)
        if (res.isSuccess) {
            _members.value.filter { it.storeId == ownStore.id }.forEach { member ->
                cloudRepo.saveMember(ownStore.id, member, isNew = true)
            }
            _products.value.filter { it.storeId == ownStore.id }.forEach { product ->
                cloudRepo.saveProduct(ownStore.id, product, isNew = true)
            }
            _preOrders.value.filter { it.storeId == ownStore.id }.forEach { preOrder ->
                cloudRepo.savePreOrder(ownStore.id, preOrder, isNew = true)
            }
        }
    }

    private fun ensureStoreSubcollectionListeners(storeId: String, email: String) {
        if (observedSubcollectionStoreId == storeId && storeSubcollectionsJob?.isActive == true) return
        observedSubcollectionStoreId = storeId
        storeSubcollectionsJob?.cancel()
        storeSubcollectionsJob = viewModelScope.launch {
            launch {
                cloudRepo.observeProducts(storeId)
                    .catch { }
                    .collect { items ->
                        if (items.isNotEmpty()) {
                            _products.value = _products.value.filterNot { it.storeId == storeId } + items
                            persistLocal()
                        }
                    }
            }
            launch {
                cloudRepo.observeMembers(storeId)
                    .catch { }
                    .collect { items ->
                        if (items.isNotEmpty()) {
                            _members.value = _members.value.filterNot { it.storeId == storeId } + items
                            persistLocal()
                            val currentUser = _sessionUser.value
                            if (currentUser != null && currentUser.isCloudAuthenticated && currentUser.role != KazitaRole.SUPERUSER) {
                                val (derivedRole, derivedStoreId, derivedMemberId) = deriveRoleAndStore(email)
                                if (derivedRole != currentUser.role ||
                                    derivedStoreId != currentUser.activeStoreId ||
                                    derivedMemberId != currentUser.activeMemberId
                                ) {
                                    _sessionUser.value = currentUser.copy(
                                        role = derivedRole,
                                        activeStoreId = derivedStoreId,
                                        activeMemberId = derivedMemberId
                                    )
                                }
                            }
                        }
                    }
            }
            launch {
                cloudRepo.observeSales(storeId)
                    .catch { }
                    .collect { items ->
                        if (items.isNotEmpty()) {
                            _sales.value = _sales.value.filterNot { it.storeId == storeId } + items
                            persistLocal()
                        }
                    }
            }
            launch {
                cloudRepo.observePreOrders(storeId)
                    .catch { }
                    .collect { items ->
                        if (items.isNotEmpty()) {
                            _preOrders.value = _preOrders.value.filterNot { it.storeId == storeId } + items
                            persistLocal()
                        }
                    }
            }
        }
    }

    fun logout() {
        cloudListenersJob?.cancel()
        storeSubcollectionsJob?.cancel()
        observedSubcollectionStoreId = null
        val wasCloud = _sessionUser.value?.isCloudAuthenticated == true
        _sessionUser.value = null
        _isProfitUnlocked.value = false
        _showSuperuserMasterPanel.value = false
        if (wasCloud) {
            viewModelScope.launch {
                cloudRepo.signOutCloud()
            }
        }
    }

    // --- Superuser Master Panel Actions ---

    fun openSuperuserOwnStore() {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER) return
        _showSuperuserMasterPanel.value = false
        _sessionUser.value = user.copy(activeStoreId = KazitaSampleData.SUPERUSER_STORE_ID)
    }

    fun backToSuperuserMasterPanel() {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER) return
        _showSuperuserMasterPanel.value = true
    }

    fun createStoreBySuperuser(
        storeName: String,
        ownerName: String,
        ownerEmail: String,
        maxAdmins: Int,
        maxSellers: Int
    ) {
        val cleanName = storeName.trim()
        val cleanOwnerName = ownerName.trim()
        val cleanEmail = ownerEmail.trim().lowercase()
        if (cleanName.length < 2 || !cleanEmail.contains("@")) {
            _actionFeedback.value = "Ingresa un nombre de tienda y correo Gmail válido."
            return
        }
        val id = "store_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val newStore = StoreSummary(
            id = id,
            name = cleanName,
            ownerEmail = cleanEmail,
            ownerName = cleanOwnerName.ifBlank { cleanEmail.substringBefore("@") },
            active = true,
            maxAdmins = maxAdmins.coerceIn(1, 50),
            maxSellers = maxSellers.coerceIn(1, 100),
            currentAdminsCount = 1,
            currentSellersCount = 0,
            memberEmails = listOf(cleanEmail),
            createdAtMs = now,
            updatedAtMs = now
        )
        val initialAdmin = StoreMember(
            id = "mem_${UUID.randomUUID().toString().take(8)}",
            storeId = id,
            name = newStore.ownerName,
            email = cleanEmail,
            roleRaw = StoreMemberRole.ADMIN.name,
            whatsappPhone = "+5491100000000",
            catalogCode = "KZ-${id.takeLast(4).uppercase()}"
        )
        _stores.value = listOf(newStore) + _stores.value
        _members.value = _members.value + initialAdmin
        persistLocal()
        _actionFeedback.value = "Tienda '$cleanName' habilitada para $cleanEmail."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch { cloudRepo.upsertStoreMetadata(newStore, isNew = true) }
        }
    }

    fun toggleStoreActiveBySuperuser(storeId: String) {
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return
        val updated = current.copy(active = !current.active, updatedAtMs = System.currentTimeMillis())
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        persistLocal()
        _actionFeedback.value = if (updated.active) "Tienda '${updated.name}' activada." else "Tienda '${updated.name}' pausada."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                cloudRepo.updateStoreQuotasAndStatus(storeId, updated.active, updated.maxAdmins, updated.maxSellers)
            }
        }
    }

    fun adjustStoreQuotas(storeId: String, deltaAdmins: Int, deltaSellers: Int) {
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return
        val nextAdmins = (current.maxAdmins + deltaAdmins).coerceAtLeast(current.currentAdminsCount.coerceAtLeast(1)).coerceAtMost(50)
        val nextSellers = (current.maxSellers + deltaSellers).coerceAtLeast(current.currentSellersCount.coerceAtLeast(1)).coerceAtMost(100)
        if (nextAdmins == current.maxAdmins && nextSellers == current.maxSellers) {
            _actionFeedback.value = "No puedes reducir el cupo por debajo de los miembros ya activos."
            return
        }
        val updated = current.copy(
            maxAdmins = nextAdmins,
            maxSellers = nextSellers,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        persistLocal()

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                cloudRepo.updateStoreQuotasAndStatus(storeId, updated.active, updated.maxAdmins, updated.maxSellers)
            }
        }
    }

    // --- Store Brand Customization ---

    fun updateStoreBrandSettings(
        name: String,
        logoPresetId: String,
        customLogoUri: String,
        paletteId: String,
        primaryColorHex: Long,
        accentColorHex: Long,
        useLogoColors: Boolean,
        pinCode: String
    ) {
        val store = resolveActiveStore() ?: return
        val cleanName = name.trim().ifBlank { store.name }
        val cleanPin = pinCode.filter { it.isDigit() }.take(4).ifBlank { store.pinCode }.padStart(4, '0')
        val updated = store.copy(
            name = cleanName,
            logoPresetId = logoPresetId,
            customLogoUri = customLogoUri,
            paletteId = paletteId,
            primaryColorHex = primaryColorHex,
            accentColorHex = accentColorHex,
            useLogoColors = useLogoColors,
            pinCode = cleanPin,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == store.id) updated else it }
        persistLocal()
        _actionFeedback.value = "Marca y colores de '$cleanName' guardados."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                cloudRepo.updateStoreBrandSettings(
                    store.id, cleanName, logoPresetId, customLogoUri,
                    paletteId, primaryColorHex, accentColorHex, useLogoColors, cleanPin
                )
            }
        }
    }

    // --- Team Management with Quota Enforcement ---

    fun addOrUpdateStoreMember(
        existingId: String?,
        name: String,
        email: String,
        role: StoreMemberRole,
        whatsappPhone: String,
        catalogCode: String
    ): Boolean {
        val store = resolveActiveStore() ?: return false
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = whatsappPhone.trim()
        if (cleanName.length < 2 || cleanPhone.length < 6) {
            _actionFeedback.value = "Completa nombre y número de WhatsApp válido."
            return false
        }

        val currentStoreMembers = _members.value.filter { it.storeId == store.id }
        val adminsCount = currentStoreMembers.count { it.role == StoreMemberRole.ADMIN }
        val sellersCount = currentStoreMembers.count { it.role == StoreMemberRole.SELLER }

        if (existingId == null) {
            if (role == StoreMemberRole.ADMIN && adminsCount >= store.maxAdmins) {
                _actionFeedback.value = "Cupo de Administradores lleno ($adminsCount/${store.maxAdmins}). Solicita ampliación al Super Usuario."
                return false
            }
            if (role == StoreMemberRole.SELLER && sellersCount >= store.maxSellers) {
                _actionFeedback.value = "Cupo de Vendedores lleno ($sellersCount/${store.maxSellers}). Solicita ampliación al Super Usuario."
                return false
            }
        }

        val memberId = existingId ?: "mem_${UUID.randomUUID().toString().take(8)}"
        val existingMember = currentStoreMembers.firstOrNull { it.id == memberId }
        val updatedMember = (existingMember ?: StoreMember(id = memberId, storeId = store.id)).copy(
            name = cleanName,
            email = cleanEmail,
            roleRaw = role.name,
            whatsappPhone = cleanPhone,
            catalogCode = catalogCode.trim().ifBlank { "KZ-${cleanName.take(4).uppercase()}" }
        )

        val nextMembers = if (existingMember == null) {
            _members.value + updatedMember
        } else {
            _members.value.map { if (it.id == memberId) updatedMember else it }
        }
        _members.value = nextMembers

        val storeMembersNow = nextMembers.filter { it.storeId == store.id }
        val newAdminsCount = storeMembersNow.count { it.role == StoreMemberRole.ADMIN }
        val newSellersCount = storeMembersNow.count { it.role == StoreMemberRole.SELLER }
        val updatedEmails = (store.memberEmails + cleanEmail).filter { it.isNotBlank() }.distinct()
        val updatedStore = store.copy(
            currentAdminsCount = newAdminsCount,
            currentSellersCount = newSellersCount,
            memberEmails = updatedEmails,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == store.id) updatedStore else it }
        persistLocal()
        _actionFeedback.value = if (existingMember == null) "${role.label} '$cleanName' agregado." else "Datos de '$cleanName' actualizados."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                cloudRepo.saveMember(store.id, updatedMember, isNew = existingMember == null)
                cloudRepo.upsertStoreMetadata(updatedStore)
            }
        }
        return true
    }

    // --- Stock & Product Management + Restock Pre-order Trigger ---

    fun saveProduct(
        existingId: String?,
        name: String,
        category: String,
        stock: Int,
        minStock: Int,
        salePrice: Double,
        unitCost: Double,
        fixedSellerProfit: Double
    ): Boolean {
        val store = resolveActiveStore() ?: return false
        val cleanName = name.trim()
        if (cleanName.length < 2 || salePrice <= 0.0) {
            _actionFeedback.value = "Ingresa un nombre válido y precio de venta mayor a $0."
            return false
        }
        val safeStock = stock.coerceAtLeast(0)
        val prodId = existingId ?: "prod_${UUID.randomUUID().toString().take(8)}"
        val existingProd = _products.value.firstOrNull { it.id == prodId }
        val updatedProd = KazitaProduct(
            id = prodId,
            storeId = store.id,
            name = cleanName,
            category = category.trim().ifBlank { "General" },
            stock = safeStock,
            minStock = minStock.coerceAtLeast(0),
            salePrice = salePrice,
            unitCost = unitCost.coerceAtLeast(0.0),
            fixedSellerProfit = fixedSellerProfit.coerceAtLeast(0.0),
            active = true,
            updatedAtMs = System.currentTimeMillis()
        )

        _products.value = if (existingProd == null) {
            listOf(updatedProd) + _products.value
        } else {
            _products.value.map { if (it.id == prodId) updatedProd else it }
        }

        val triggeredCount = checkAndTriggerRestockPreOrders(store.id, updatedProd)
        persistLocal()

        _actionFeedback.value = if (triggeredCount > 0) {
            "Producto guardado. ¡$triggeredCount encargo(s) listos para avisar por WhatsApp!"
        } else {
            "Producto '$cleanName' guardado."
        }

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                cloudRepo.saveProduct(store.id, updatedProd, isNew = existingProd == null)
            }
        }
        return true
    }

    fun quickRestockProduct(productId: String, addUnits: Int) {
        val prod = _products.value.firstOrNull { it.id == productId } ?: return
        val nextStock = (prod.stock + addUnits).coerceAtLeast(0)
        val updated = prod.copy(stock = nextStock, updatedAtMs = System.currentTimeMillis())
        _products.value = _products.value.map { if (it.id == productId) updated else it }
        val triggeredCount = checkAndTriggerRestockPreOrders(prod.storeId, updated)
        persistLocal()
        if (triggeredCount == 0) {
            _actionFeedback.value = "Stock de '${prod.name}' actualizado a $nextStock u."
        }
        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch { cloudRepo.saveProduct(prod.storeId, updated, isNew = false) }
        }
    }

    private fun checkAndTriggerRestockPreOrders(storeId: String, product: KazitaProduct): Int {
        if (product.stock <= 0) return 0
        var count = 0
        val notifiedSellers = mutableSetOf<String>()
        val now = System.currentTimeMillis()
        _preOrders.value = _preOrders.value.map { po ->
            if (po.storeId == storeId &&
                po.productId == product.id &&
                (po.status == PreOrderStatus.PENDIENTE_SENA || po.status == PreOrderStatus.SENADO_EN_CONSULTA)
            ) {
                count++
                notifiedSellers.add(po.sellerName)
                val updatedPo = po.copy(
                    statusRaw = PreOrderStatus.STOCK_DISPONIBLE_AVISAR.name,
                    updatedAtMs = now
                )
                if (_sessionUser.value?.isCloudAuthenticated == true) {
                    viewModelScope.launch { cloudRepo.savePreOrder(storeId, updatedPo, isNew = false) }
                }
                updatedPo
            } else po
        }
        if (count > 0) {
            _restockAlertBanner.value =
                "¡Reposición de ${product.name}! Hay $count encargo(s) listos para avisar por WhatsApp (${notifiedSellers.joinToString(", ")})."
        }
        return count
    }

    // --- Sales & Live Catalog WhatsApp Checkout ---

    fun completeSale(cartLines: List<CartLineItem>, sellerId: String): Boolean {
        val store = resolveActiveStore() ?: return false
        if (cartLines.isEmpty()) {
            _actionFeedback.value = "Agrega al menos un producto para confirmar la venta."
            return false
        }
        // Validate live stock
        for (line in cartLines) {
            val latest = _products.value.firstOrNull { it.id == line.product.id }
            if (latest == null || latest.stock < line.quantity) {
                _actionFeedback.value = "Stock insuficiente para '${line.product.name}'."
                return false
            }
        }

        val seller = _members.value.firstOrNull { it.id == sellerId && it.storeId == store.id }
            ?: resolveActiveSellerMember(store.id)
            ?: return false

        val total = cartLines.sumOf { it.subtotal }
        val sellerProfit = cartLines.sumOf { it.sellerProfitSubtotal }
        val summary = cartLines.joinToString(" • ") { "${it.quantity}x ${it.product.name}" }

        // Deduct stock
        val qtyMap = cartLines.associate { it.product.id to it.quantity }
        val now = System.currentTimeMillis()
        _products.value = _products.value.map { prod ->
            val dec = qtyMap[prod.id] ?: 0
            if (dec > 0) {
                val updated = prod.copy(stock = (prod.stock - dec).coerceAtLeast(0), updatedAtMs = now)
                if (_sessionUser.value?.isCloudAuthenticated == true) {
                    viewModelScope.launch { cloudRepo.saveProduct(store.id, updated, isNew = false) }
                }
                updated
            } else prod
        }

        // Credit seller totals
        val updatedSeller = seller.copy(
            todaySalesTotal = seller.todaySalesTotal + total,
            todayFixedProfitTotal = seller.todayFixedProfitTotal + sellerProfit
        )
        _members.value = _members.value.map { if (it.id == seller.id) updatedSeller else it }

        val sale = KazitaSale(
            id = "sale_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            sellerId = seller.id,
            sellerName = seller.name,
            itemsSummary = summary,
            totalAmount = total,
            sellerProfitEarned = sellerProfit,
            createdAtMs = now
        )
        _sales.value = listOf(sale) + _sales.value
        persistLocal()
        _actionFeedback.value = "Venta registrada por ${formatCurrency(total)} (${seller.name})."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                cloudRepo.recordSale(store.id, sale)
                cloudRepo.saveMember(store.id, updatedSeller, isNew = false)
            }
        }
        return true
    }

    fun buildCatalogWhatsappOrderMessage(
        cartLines: List<CartLineItem>,
        seller: StoreMember,
        customerName: String
    ): String {
        val storeName = resolveActiveStore()?.name ?: "Kazita"
        val total = cartLines.sumOf { it.subtotal }
        val linesText = cartLines.joinToString("\n") {
            "• ${it.quantity}x ${it.product.name} — ${formatCurrency(it.subtotal)}"
        }
        val buyerLine = if (customerName.isNotBlank()) "Cliente: $customerName\n" else ""
        return "Hola ${seller.name}! Pedido desde catálogo en vivo de *$storeName* (Kazita):\n\n" +
            buyerLine +
            "$linesText\n\n" +
            "*Total:* ${formatCurrency(total)}\n" +
            "Vendedor asignado: ${seller.name} (${seller.catalogCode})"
    }

    // --- Pre-orders & Deposits (Encargos y Señas) ---

    fun createPreOrderFromOutOfStock(
        product: KazitaProduct,
        quantity: Int,
        customerName: String,
        customerPhone: String,
        depositAmount: Double,
        seller: StoreMember,
        notes: String = ""
    ): KazitaPreOrder? {
        val store = resolveActiveStore() ?: return null
        val cleanCustomer = customerName.trim()
        val cleanPhone = customerPhone.trim()
        if (cleanCustomer.length < 2 || cleanPhone.length < 6) {
            _actionFeedback.value = "Ingresa nombre y WhatsApp del cliente para registrar el encargo."
            return null
        }
        val qty = quantity.coerceAtLeast(1)
        val totalOrder = product.salePrice * qty
        val safeDeposit = depositAmount.coerceIn(0.0, totalOrder)
        val initialStatus = if (safeDeposit > 0.0) PreOrderStatus.SENADO_EN_CONSULTA else PreOrderStatus.PENDIENTE_SENA
        val now = System.currentTimeMillis()
        val po = KazitaPreOrder(
            id = "po_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            productId = product.id,
            productName = product.name,
            quantity = qty,
            unitPrice = product.salePrice,
            fixedSellerProfitPerUnit = product.fixedSellerProfit,
            customerName = cleanCustomer,
            customerPhone = cleanPhone,
            depositAmount = safeDeposit,
            totalOrderAmount = totalOrder,
            sellerId = seller.id,
            sellerName = seller.name,
            sellerWhatsapp = seller.whatsappPhone,
            statusRaw = initialStatus.name,
            notes = notes.trim(),
            createdAtMs = now,
            updatedAtMs = now
        )
        _preOrders.value = listOf(po) + _preOrders.value
        persistLocal()
        _actionFeedback.value = "Encargo registrado para $cleanCustomer (${initialStatus.label})."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch { cloudRepo.savePreOrder(store.id, po, isNew = true) }
        }
        return po
    }

    fun updatePreOrderDepositAndStatus(preOrderId: String, depositAmount: Double, status: PreOrderStatus) {
        val existing = _preOrders.value.firstOrNull { it.id == preOrderId } ?: return
        val updated = existing.copy(
            depositAmount = depositAmount.coerceIn(0.0, existing.totalOrderAmount),
            statusRaw = status.name,
            updatedAtMs = System.currentTimeMillis()
        )
        _preOrders.value = _preOrders.value.map { if (it.id == preOrderId) updated else it }
        persistLocal()
        _actionFeedback.value = "Encargo actualizado a '${status.label}'."
        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch { cloudRepo.savePreOrder(existing.storeId, updated, isNew = false) }
        }
    }

    fun completePreOrderDelivery(preOrderId: String) {
        val existing = _preOrders.value.firstOrNull { it.id == preOrderId } ?: return
        if (existing.status == PreOrderStatus.ENTREGADO) return

        val now = System.currentTimeMillis()
        val updatedPo = existing.copy(
            statusRaw = PreOrderStatus.ENTREGADO.name,
            updatedAtMs = now
        )
        _preOrders.value = _preOrders.value.map { if (it.id == preOrderId) updatedPo else it }

        // Deduct stock if available
        _products.value = _products.value.map { prod ->
            if (prod.id == existing.productId && prod.stock > 0) {
                val updatedProd = prod.copy(stock = (prod.stock - existing.quantity).coerceAtLeast(0), updatedAtMs = now)
                if (_sessionUser.value?.isCloudAuthenticated == true) {
                    viewModelScope.launch { cloudRepo.saveProduct(existing.storeId, updatedProd, isNew = false) }
                }
                updatedProd
            } else prod
        }

        // Credit seller fixed profit & delivered sale
        val profitEarned = existing.fixedSellerProfitPerUnit * existing.quantity
        val seller = _members.value.firstOrNull { it.id == existing.sellerId }
        if (seller != null) {
            val updatedSeller = seller.copy(
                todaySalesTotal = seller.todaySalesTotal + existing.totalOrderAmount,
                todayFixedProfitTotal = seller.todayFixedProfitTotal + profitEarned
            )
            _members.value = _members.value.map { if (it.id == seller.id) updatedSeller else it }
            if (_sessionUser.value?.isCloudAuthenticated == true) {
                viewModelScope.launch { cloudRepo.saveMember(existing.storeId, updatedSeller, isNew = false) }
            }
        }

        val sale = KazitaSale(
            id = "sale_${UUID.randomUUID().toString().take(8)}",
            storeId = existing.storeId,
            sellerId = existing.sellerId,
            sellerName = existing.sellerName,
            itemsSummary = "${existing.quantity}x ${existing.productName} (Encargo ${existing.customerName})",
            totalAmount = existing.totalOrderAmount,
            sellerProfitEarned = profitEarned,
            createdAtMs = now
        )
        _sales.value = listOf(sale) + _sales.value
        persistLocal()
        _actionFeedback.value = "Encargo entregado. Ganancia acreditada a ${existing.sellerName}."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                cloudRepo.savePreOrder(existing.storeId, updatedPo, isNew = false)
                cloudRepo.recordSale(existing.storeId, sale)
            }
        }
    }

    // --- Counter Privacy Mode (Modo Mostrador + 4-digit PIN) ---

    fun unlockProfitsWithPin(enteredPin: String): Boolean {
        val expectedPin = resolveActiveStore()?.pinCode?.ifBlank { "1234" } ?: "1234"
        return if (enteredPin == expectedPin) {
            _isProfitUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun lockProfits() {
        _isProfitUnlocked.value = false
    }

    fun resetPrototypeSampleData() {
        val fresh = localStore.resetToSampleData()
        _stores.value = fresh.stores
        _members.value = fresh.members
        _products.value = fresh.products
        _sales.value = fresh.sales
        _preOrders.value = fresh.preOrders
        _actionFeedback.value = "Datos de ejemplo restaurados."
    }
}
