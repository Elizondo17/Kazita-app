package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AccessSolicitud
import com.example.data.model.AnnouncementLevel
import com.example.data.model.AnnouncementScope
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AppUpdateGateState
import com.example.data.model.AppVersionUtils
import com.example.data.model.AuditLogEntry
import com.example.data.model.BLOCKED_REASON_PAYMENT
import com.example.data.model.CartLineItem
import com.example.data.model.CartPricingSummary
import com.example.data.model.CashMovement
import com.example.data.model.CashMovementType
import com.example.data.model.CashRegisterBreakdown
import com.example.data.model.CashSession
import com.example.data.model.CashSessionStatus
import com.example.data.model.CatalogPublishResult
import com.example.data.model.ClosingPeriod
import com.example.data.model.CommissionPeriodOption
import com.example.data.model.CommissionPayout
import com.example.data.model.DailyClosingSummary
import com.example.data.model.DiscountCode
import com.example.data.model.DiscountCodeType
import com.example.data.model.DiscountEvaluationResult
import com.example.data.model.DiscountScopeType
import com.example.data.model.ExpenseCategory
import com.example.data.model.GENERAL_POOL_SELLER_ID
import com.example.data.model.GettingStartedChecklistState
import com.example.data.model.KazitaExpense
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaPromotion
import com.example.data.model.KazitaHierarchyRequest
import com.example.data.model.KazitaExchangeLine
import com.example.data.model.KazitaReturn
import com.example.data.model.KazitaReturnLine
import com.example.data.model.KazitaReturnReason
import com.example.data.model.KazitaReturnResolution
import com.example.data.model.KazitaReturnStatus
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaTeamNotification
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.KazitaSessionUser
import com.example.data.model.MAX_PRODUCT_DESCRIPTION_CHARS
import com.example.data.model.MAX_PRODUCT_VARIANTS
import com.example.data.model.MAX_PUBLIC_CATALOG_PROMOTIONS
import com.example.data.model.MAX_VARIANT_VALUE_CHARS
import com.example.data.model.ProductVariant
import com.example.data.model.ProductVariantMath
import com.example.data.model.VariantAttributeDef
import com.example.data.model.VariantOutOfStockAlert
import com.example.data.model.MemberInviteWhatsappPayload
import com.example.data.model.PendingCleanupState
import com.example.data.model.PendingOfflineSaleLine
import com.example.data.model.PendingOfflineSaleRecord
import com.example.data.model.IMPORT_UNDO_WINDOW_MS
import com.example.data.model.ImportRowAction
import com.example.data.model.ImportRowSeverity
import com.example.data.model.MAX_IMPORT_FILE_BYTES
import com.example.data.model.PreOrderDepositDisposition
import com.example.data.model.PreOrderStatus
import com.example.data.model.ProductImportChunk
import com.example.data.model.ProductImportExecutionResult
import com.example.data.model.ProductImportField
import com.example.data.model.ProductImportMode
import com.example.data.model.ProductImportPreparedItem
import com.example.data.model.ProductImportRowPreview
import com.example.data.model.ProductImportSessionState
import com.example.data.model.ProductImportUndoRecord
import com.example.data.model.ProductOffer
import com.example.data.model.PromotionComboItem
import com.example.data.model.PromotionScope
import com.example.data.model.PromotionType
import com.example.data.model.PublicCatalogOrder
import com.example.data.model.PublicCatalogSnapshot
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.ReceivableClientRow
import com.example.data.model.SALE_PAYMENT_ENTRY_PAYMENT
import com.example.data.model.SALE_PAYMENT_ENTRY_VOID
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentRecord
import com.example.data.model.SalePaymentStatus
import com.example.data.model.SaleReceiptLine
import com.example.data.model.SaleReturnOrExchangeCalculation
import com.example.data.model.SellerCommission
import com.example.data.model.SellerCommissionSettlementSummary
import com.example.data.model.QrPosterTarget
import com.example.data.model.RestockWaitlistAlert
import com.example.data.model.StorePublicProfile
import com.example.data.model.BrandingMode
import com.example.data.model.StoreBrandingConfig
import com.example.data.model.StoreQrPosterSettings
import com.example.data.model.TRASH_AUTO_CLEANUP_INTERVAL_MS
import com.example.data.model.TRASH_CONFIRM_KEYWORD
import com.example.data.model.TRASH_RETENTION_MS
import com.example.data.model.TrashEffectsReverted
import com.example.data.model.TrashEntryItem
import com.example.data.model.TrashItemType
import com.example.data.model.TrashRestoreOutcome
import com.example.data.model.WaitlistEntry
import com.example.data.model.buildTrashEffectsSummary
import com.example.data.model.buildTrashEntryItems
import com.example.data.model.WaitlistStatus
import com.example.data.model.appendPreviousStoreCode
import com.example.data.model.availableComboUnits
import com.example.data.model.comboRegularPrice
import com.example.data.model.computeProratedSaleReturn
import com.example.data.model.detectProductRestockCrossing
import com.example.data.model.computeProratedSellerProfit
import com.example.data.model.computeSaleReturnOrExchange
import com.example.data.model.computeSellerCommissionSettlement
import com.example.data.model.evaluateCartPricing
import com.example.data.model.SocialPostPreferences
import com.example.data.model.BulkStoreActionResultSummary
import com.example.data.model.BulkStoreFailureItem
import com.example.data.model.MILLIS_PER_DAY
import com.example.data.model.STORE_STATS_RETENTION_DAYS
import com.example.data.model.SolicitudActionRetryState
import com.example.data.model.SolicitudStatus
import com.example.data.model.SolicitudStepActionResult
import com.example.data.model.StartScreenOption
import com.example.data.model.StoreClient
import com.example.data.model.StoreDayStats
import com.example.data.model.StoreDeletionImpact
import com.example.data.model.StoreDeletionStageException
import com.example.data.model.StoreDeletionState
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberRole
import com.example.data.model.StoreMemberTelemetry
import com.example.data.model.StoreExpiryWarning
import com.example.data.model.StorePayment
import com.example.data.model.StorePlanTemplate
import com.example.data.model.StoreStatsSummary
import com.example.data.model.StoreSummary
import com.example.data.model.SuperuserAlertItem
import com.example.data.model.SuperuserInboxNotice
import com.example.data.model.SuperuserMessageTemplateKey
import com.example.data.model.SuperuserMessageTemplatesConfig
import com.example.data.model.IssuerConfig
import com.example.data.model.PaymentInfoConfig
import com.example.data.model.SuperuserStoreNote
import com.example.data.model.buildStorePaymentReceiptNumber
import com.example.data.model.ORDER_SOURCE_WHATSAPP
import com.example.data.model.UNASSIGNED_RECEIVABLE_PREFIX
import com.example.data.model.WhatsappDuplicateMatch
import com.example.data.model.WhatsappNormalizationResult
import com.example.data.model.WhatsNewParser
import com.example.data.model.WhatsNewPresentation
import com.example.data.model.WhatsNewVersion
import com.example.data.model.autoMapImportColumns
import com.example.data.model.buildBlockedStoreWhatsappUrl
import com.example.data.model.buildCleanupAuditSummary
import com.example.data.model.buildDailyClosingWhatsappText
import com.example.data.model.buildPaymentReminderWhatsappUrl
import com.example.data.model.buildPendingReviewWhatsappMessage
import com.example.data.model.buildPendingReviewWhatsappUrl
import com.example.data.model.buildProductImportChunks
import com.example.data.model.buildWhatsNewPreviewPresentation
import com.example.data.model.buildWhatsappUrlForMessage
import com.example.data.model.calculateRenewalExpiresAtMs
import com.example.data.model.closingPeriodRangeMs
import com.example.data.model.closingPreviousPeriodRangeMs
import com.example.data.model.commissionPeriodRangeMs
import com.example.data.model.computeCashDifference
import com.example.data.model.computeCashRegisterBreakdown
import com.example.data.model.computeDailyClosingSummary
import com.example.data.model.computeGettingStartedChecklist
import com.example.data.model.computePartialPaymentAllocation
import com.example.data.model.computeSuperuserAlerts
import com.example.data.model.countUnpublishedCatalogChanges
import com.example.data.model.evaluateDiscountCodeForCart
import com.example.data.model.evaluateProductImportPreview
import com.example.data.model.evaluateWhatsNewPresentation
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.filterWhatsNewHistoryForRole
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.formatDayKey
import com.example.data.model.formatShortDate
import com.example.data.model.generateRandomCode
import com.example.data.model.hasValidWhatsappNumber
import com.example.data.model.isValidDiscountCodeFormat
import com.example.data.model.isValidEditableMemberName
import com.example.data.model.isValidGoogleEmail
import com.example.data.model.normalizeAndValidateWhatsappPhone
import com.example.data.model.normalizeDiscountCode
import com.example.data.model.normalizeGoogleEmail
import com.example.data.model.normalizeProductLookupKey
import com.example.data.model.parseProductImportBytes
import com.example.data.model.renderSuperuserMessageTemplate
import com.example.data.model.resolveLatestKnownAppVersionCode
import com.example.data.model.sanitizeMemberDisplayName
import com.example.data.model.sanitizeWhatsappNumber
import com.example.data.repository.CloudSignInResult
import com.example.data.repository.KazitaFirestoreRepository
import com.example.data.repository.KazitaLocalSandboxStore
import com.example.data.repository.KazitaUserPreferencesDataStore
import com.example.data.repository.OwnerClaimOp
import com.example.data.repository.SandboxSnapshot
import com.example.service.KazitaExpiryCheckWorker
import com.example.service.KazitaNotificationHelper
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.ThemeMode
import com.example.util.CatalogPdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

class KazitaViewModel(application: Application) : AndroidViewModel(application) {

    private val localStore = KazitaLocalSandboxStore(application)
    private val userPrefsStore = KazitaUserPreferencesDataStore(application)
    private val cloudRepo = KazitaFirestoreRepository(application)

    private val initialSnapshot = localStore.loadSnapshot()

    private val _stores = MutableStateFlow(initialSnapshot.stores)
    val stores: StateFlow<List<StoreSummary>> = _stores.asStateFlow()

    private val _members = MutableStateFlow(initialSnapshot.members)
    private val _products = MutableStateFlow(initialSnapshot.products)
    private val _discountCodes = MutableStateFlow(initialSnapshot.discountCodes)
    private val _promotions = MutableStateFlow(initialSnapshot.promotions)
    private val _sales = MutableStateFlow(initialSnapshot.sales)
    private val _preOrders = MutableStateFlow(initialSnapshot.preOrders)
    private val _clients = MutableStateFlow(initialSnapshot.clients)
    private val _expenses = MutableStateFlow(initialSnapshot.expenses)
    private val _cashMovements = MutableStateFlow(initialSnapshot.cashMovements)
    private val _cashSessions = MutableStateFlow(initialSnapshot.cashSessions)
    private val _returns = MutableStateFlow(initialSnapshot.returns)
    private val _commissionPayouts = MutableStateFlow(initialSnapshot.commissionPayouts)
    private val _lastCompletedReturn = MutableStateFlow<KazitaReturn?>(null)
    val lastCompletedReturn: StateFlow<KazitaReturn?> = _lastCompletedReturn.asStateFlow()
    private val _auditLogs = MutableStateFlow(initialSnapshot.auditLogs)
    private val _socialPostPrefs = MutableStateFlow(SocialPostPreferences())
    val socialPostPrefs: StateFlow<SocialPostPreferences> = _socialPostPrefs.asStateFlow()
    private val _platformAuditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())
    val platformAuditLogs: StateFlow<List<AuditLogEntry>> = _platformAuditLogs.asStateFlow()

    private val _solicitudes = MutableStateFlow(initialSnapshot.solicitudes)
    val solicitudes: StateFlow<List<AccessSolicitud>> = _solicitudes.asStateFlow()

    private val _hierarchyRequests = MutableStateFlow<List<KazitaHierarchyRequest>>(emptyList())
    val hierarchyRequests: StateFlow<List<KazitaHierarchyRequest>> = _hierarchyRequests.asStateFlow()

    private val _teamNotifications = MutableStateFlow<List<KazitaTeamNotification>>(emptyList())
    private val _localReadTeamNotifIds = MutableStateFlow(localStore.loadReadTeamNotificationIds())
    val teamNotifications: StateFlow<List<KazitaTeamNotification>> =
        combine(_teamNotifications, _localReadTeamNotifIds) { items, localRead ->
            items.map { notif ->
                if (!notif.read && notif.id in localRead) notif.copy(read = true) else notif
            }.sortedByDescending { it.createdAtMs }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _publicCatalogOrders = MutableStateFlow<List<PublicCatalogOrder>>(emptyList())
    private val _storeTargetedSolicitudes = MutableStateFlow<List<AccessSolicitud>>(emptyList())

    private val _mySolicitud = MutableStateFlow<AccessSolicitud?>(null)
    val mySolicitud: StateFlow<AccessSolicitud?> = _mySolicitud.asStateFlow()

    private val _superuserInbox = MutableStateFlow(initialSnapshot.inboxNotices)
    private val _syntheticInboxReadIds = MutableStateFlow<Set<String>>(emptySet())

    // Sin Cloud Functions/Blaze: `solicitudes` ya es suficiente para mostrar aviso interno.
    // Si `notifySolicitudCreated` está desplegado, se usa `superuser_inbox` real y se deduplica por relatedId.
    val superuserInbox: StateFlow<List<SuperuserInboxNotice>> =
        combine(_superuserInbox, _solicitudes, _syntheticInboxReadIds) { persisted, solicitudes, syntheticRead ->
            val synthetic = solicitudes
                .filter { it.status == SolicitudStatus.PENDIENTE }
                .map { sol ->
                    val noticeId = syntheticNoticeId(sol.id)
                    SuperuserInboxNotice(
                        id = noticeId,
                        type = "NEW_REQUEST",
                        title = "Nueva solicitud de acceso en Kazita",
                        body = buildSolicitudNoticeBody(sol.nombre, sol.correo, sol.codigoTienda, sol.targetStoreId),
                        relatedId = sol.id,
                        relatedEmail = sol.correo.trim().lowercase(),
                        read = noticeId in syntheticRead,
                        createdAtMs = sol.fechaMs
                    )
                }
            (persisted + synthetic)
                .distinctBy { listOf(it.type, it.relatedId).joinToString("|") }
                .sortedByDescending { it.createdAtMs }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _announcements = MutableStateFlow(initialSnapshot.announcements)
    val announcements: StateFlow<List<AppAnnouncementConfig>> = _announcements.asStateFlow()

    private val _dismissedAnnouncementKeys = MutableStateFlow<Set<String>>(emptySet())
    private val _announcementPreview = MutableStateFlow<Pair<KazitaRole, AppUpdateGateState>?>(null)
    val announcementPreview: StateFlow<Pair<KazitaRole, AppUpdateGateState>?> = _announcementPreview.asStateFlow()

    private val _sessionUser = MutableStateFlow<KazitaSessionUser?>(null)
    val sessionUser: StateFlow<KazitaSessionUser?> = _sessionUser.asStateFlow()

    private val _showSuperuserMasterPanel = MutableStateFlow(false)
    val showSuperuserMasterPanel: StateFlow<Boolean> = _showSuperuserMasterPanel.asStateFlow()

    private val _isSensitiveValuesHidden = MutableStateFlow(localStore.loadSensitiveValuesHidden())
    val isSensitiveValuesHidden: StateFlow<Boolean> = _isSensitiveValuesHidden.asStateFlow()

    private val _fontScaleLevel = MutableStateFlow(localStore.loadFontScale())
    val fontScaleLevel: StateFlow<FontScaleLevel> = _fontScaleLevel.asStateFlow()

    private val _themeMode = MutableStateFlow(localStore.loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _startScreenOption = MutableStateFlow(StartScreenOption.AUTO)
    val startScreenOption: StateFlow<StartScreenOption> = _startScreenOption.asStateFlow()

    private val _keepDrawerVisible = MutableStateFlow(false)
    val keepDrawerVisible: StateFlow<Boolean> = _keepDrawerVisible.asStateFlow()

    private val _publicBaseUrl = MutableStateFlow(KazitaSampleData.effectiveHostingBaseUrl())
    val publicBaseUrl: StateFlow<String> = _publicBaseUrl.asStateFlow()

    private val _superuserWhatsapp = MutableStateFlow("")
    val superuserWhatsapp: StateFlow<String> = _superuserWhatsapp.asStateFlow()

    private val _isCheckingAccessStatus = MutableStateFlow(false)
    val isCheckingAccessStatus: StateFlow<Boolean> = _isCheckingAccessStatus.asStateFlow()

    private val _requestedSuperuserTabIndex = MutableStateFlow<Int?>(null)
    val requestedSuperuserTabIndex: StateFlow<Int?> = _requestedSuperuserTabIndex.asStateFlow()

    private val _cloudAuthLoading = MutableStateFlow(false)
    val cloudAuthLoading: StateFlow<Boolean> = _cloudAuthLoading.asStateFlow()

    private val _cloudAuthMessage = MutableStateFlow<String?>(null)
    val cloudAuthMessage: StateFlow<String?> = _cloudAuthMessage.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    private val _publishedCatalogSnapshot = MutableStateFlow<PublicCatalogSnapshot?>(null)
    val publishedCatalogSnapshot: StateFlow<PublicCatalogSnapshot?> = _publishedCatalogSnapshot.asStateFlow()

    private val _activeStorePosterSettings = MutableStateFlow(StoreQrPosterSettings())
    val activeStorePosterSettings: StateFlow<StoreQrPosterSettings> = _activeStorePosterSettings.asStateFlow()

    private val _activeStoreBranding = MutableStateFlow(StoreBrandingConfig())
    val activeStoreBranding: StateFlow<StoreBrandingConfig> = _activeStoreBranding.asStateFlow()
    private val _hasSavedBrandingForActiveStore = MutableStateFlow(false)

    private val _activeStorePaymentInfo = MutableStateFlow(com.example.data.model.StorePaymentInfo())
    val activeStorePaymentInfo: StateFlow<com.example.data.model.StorePaymentInfo> = _activeStorePaymentInfo.asStateFlow()

    private val _activeStorePaymentMethodsSettings = MutableStateFlow(com.example.data.model.PaymentMethodsSettings())
    val activeStorePaymentMethodsSettings: StateFlow<com.example.data.model.PaymentMethodsSettings> = _activeStorePaymentMethodsSettings.asStateFlow()

    private val _giftCards = MutableStateFlow<List<com.example.data.model.GiftCardRecord>>(emptyList())
    val activeStoreGiftCards: StateFlow<List<com.example.data.model.GiftCardRecord>> = _giftCards.asStateFlow()

    private val _validatedGiftCardCheck = MutableStateFlow<com.example.data.model.GiftCardRedemptionCheck?>(null)
    val validatedGiftCardCheck: StateFlow<com.example.data.model.GiftCardRedemptionCheck?> = _validatedGiftCardCheck.asStateFlow()

    private val _isValidatingGiftCard = MutableStateFlow(false)
    val isValidatingGiftCard: StateFlow<Boolean> = _isValidatingGiftCard.asStateFlow()

    private val _waitlistEntries = MutableStateFlow<List<WaitlistEntry>>(emptyList())
    private val _restockWaitlistAlert = MutableStateFlow<RestockWaitlistAlert?>(null)
    val restockWaitlistAlert: StateFlow<RestockWaitlistAlert?> = _restockWaitlistAlert.asStateFlow()

    private val _publicProfile = MutableStateFlow<StorePublicProfile?>(null)
    val activeStorePublicProfile: StateFlow<StorePublicProfile?> = _publicProfile.asStateFlow()

    private val _isPublishingCatalog = MutableStateFlow(false)
    val isPublishingCatalog: StateFlow<Boolean> = _isPublishingCatalog.asStateFlow()

    private val _catalogPhotoMigrationState = MutableStateFlow(com.example.util.CatalogPhotoMigrationState())
    val catalogPhotoMigrationState: StateFlow<com.example.util.CatalogPhotoMigrationState> = _catalogPhotoMigrationState.asStateFlow()

    private val _catalogPhotoQuotaReport = MutableStateFlow<com.example.util.CatalogPhotoQuotaReport?>(null)
    val catalogPhotoQuotaReport: StateFlow<com.example.util.CatalogPhotoQuotaReport?> = _catalogPhotoQuotaReport.asStateFlow()

    private val _isGeneratingCatalogPdf = MutableStateFlow(false)
    val isGeneratingCatalogPdf: StateFlow<Boolean> = _isGeneratingCatalogPdf.asStateFlow()

    private val _restockAlertBanner = MutableStateFlow<String?>(null)
    val restockAlertBanner: StateFlow<String?> = _restockAlertBanner.asStateFlow()

    private val _dismissedLowStockVersion = MutableStateFlow(0)

    private val _storeDeletionState = MutableStateFlow<StoreDeletionState>(StoreDeletionState.Idle)
    val storeDeletionState: StateFlow<StoreDeletionState> = _storeDeletionState.asStateFlow()

    private val _pendingCleanupState = MutableStateFlow<PendingCleanupState>(PendingCleanupState.Idle)
    val pendingCleanupState: StateFlow<PendingCleanupState> = _pendingCleanupState.asStateFlow()

    private val _clockTickMs = MutableStateFlow(System.currentTimeMillis())

    private val _productImportState = MutableStateFlow<ProductImportSessionState>(ProductImportSessionState.Idle)
    val productImportState: StateFlow<ProductImportSessionState> = _productImportState.asStateFlow()

    private val _importUndoRefreshTick = MutableStateFlow(0)
    val activeStoreImportUndoRecord: StateFlow<ProductImportUndoRecord?> =
        combine(_sessionUser, _clockTickMs, _importUndoRefreshTick) { user, _, _ ->
            val storeId = user?.activeStoreId.orEmpty()
            if (user == null || !user.role.isStoreManager || storeId.isBlank()) {
                null
            } else {
                localStore.loadProductImportUndoRecord(storeId)
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _isUndoingProductImport = MutableStateFlow(false)
    val isUndoingProductImport: StateFlow<Boolean> = _isUndoingProductImport.asStateFlow()

    private val _solicitudRetryState = MutableStateFlow<SolicitudActionRetryState>(SolicitudActionRetryState.Idle)
    val solicitudRetryState: StateFlow<SolicitudActionRetryState> = _solicitudRetryState.asStateFlow()

    private val _solicitudStepInFlight = MutableStateFlow(false)
    val solicitudStepInFlight: StateFlow<Boolean> = _solicitudStepInFlight.asStateFlow()

    // ---- Superusuario Pro (Partes A-E) ----
    private val _snoozedAlertsUntilMs = MutableStateFlow(localStore.loadSuperuserAlertSnoozes())

    private val _storeStatsByStore = MutableStateFlow(localStore.loadSuperuserStoreStatsMap())
    val storeStatsByStore: StateFlow<Map<String, StoreStatsSummary>> = _storeStatsByStore.asStateFlow()

    private val _storeNotesByStore = MutableStateFlow(localStore.loadSuperuserStoreNotesMap())
    val storeNotesByStore: StateFlow<Map<String, SuperuserStoreNote>> = _storeNotesByStore.asStateFlow()

    private val _storePlans = MutableStateFlow(localStore.loadSuperuserPlans())
    val storePlans: StateFlow<List<StorePlanTemplate>> = _storePlans.asStateFlow()

    private val _messageTemplates = MutableStateFlow(localStore.loadSuperuserMessageTemplates())
    val messageTemplates: StateFlow<SuperuserMessageTemplatesConfig> = _messageTemplates.asStateFlow()

    private val _issuerConfig = MutableStateFlow(localStore.loadIssuerConfig())
    val issuerConfig: StateFlow<IssuerConfig> = _issuerConfig.asStateFlow()

    private val _paymentInfoConfig = MutableStateFlow(localStore.loadPaymentInfoConfig())
    val paymentInfoConfig: StateFlow<PaymentInfoConfig> = _paymentInfoConfig.asStateFlow()

    private val _publicContactPaymentAlias = MutableStateFlow("")
    val publicContactPaymentAlias: StateFlow<String> = _publicContactPaymentAlias.asStateFlow()

    private val _publicContactPaymentLink = MutableStateFlow("")
    val publicContactPaymentLink: StateFlow<String> = _publicContactPaymentLink.asStateFlow()

    private val _isRefreshingStoreStats = MutableStateFlow(false)
    val isRefreshingStoreStats: StateFlow<Boolean> = _isRefreshingStoreStats.asStateFlow()

    private val _showHealthMonetaryAmounts = MutableStateFlow(false)
    val showHealthMonetaryAmounts: StateFlow<Boolean> = _showHealthMonetaryAmounts.asStateFlow()

    private val _bulkActionInFlight = MutableStateFlow(false)
    val bulkActionInFlight: StateFlow<Boolean> = _bulkActionInFlight.asStateFlow()

    private val _bulkActionResult = MutableStateFlow<BulkStoreActionResultSummary?>(null)
    val bulkActionResult: StateFlow<BulkStoreActionResultSummary?> = _bulkActionResult.asStateFlow()

    val latestKnownAppVersionCode: StateFlow<Int> =
        combine(_announcements, _storeStatsByStore) { anns, statsMap ->
            val currentVCode = installedVersionOverrideForTesting?.first ?: BuildConfig.VERSION_CODE
            resolveLatestKnownAppVersionCode(anns, statsMap, currentVCode)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, BuildConfig.VERSION_CODE)

    private data class SuperuserAlertSourceQuad(
        val stores: List<StoreSummary>,
        val solicitudes: List<AccessSolicitud>,
        val stats: Map<String, StoreStatsSummary>,
        val notes: Map<String, SuperuserStoreNote>
    )

    val superuserAlerts: StateFlow<List<SuperuserAlertItem>> =
        combine(
            combine(_stores, _solicitudes, _storeStatsByStore, _storeNotesByStore) { s, sol, st, n ->
                SuperuserAlertSourceQuad(s, sol, st, n)
            },
            _snoozedAlertsUntilMs,
            latestKnownAppVersionCode,
            _clockTickMs
        ) { quad, snoozed, latestV, nowMs ->
            computeSuperuserAlerts(
                stores = quad.stores,
                solicitudes = quad.solicitudes,
                statsByStore = quad.stats,
                notesByStore = quad.notes,
                snoozedUntilById = snoozed,
                latestVersionCode = latestV,
                nowMs = nowMs
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    internal interface SolicitudWorkflowGateway {
        suspend fun createStoreStep1(store: StoreSummary, initialOwner: StoreMember): SolicitudStepActionResult
        suspend fun markApprovedStep2(solicitudId: String, assignedStoreId: String): SolicitudStepActionResult
        suspend fun notifyApprovedBestEffortStep3(ownerEmailRaw: String, storeName: String, storeCode: String): SolicitudStepActionResult
        suspend fun markRejectedStep1(solicitudId: String, reason: String): SolicitudStepActionResult
        suspend fun notifyRejectedBestEffortStep2(targetEmailRaw: String, reason: String): SolicitudStepActionResult
    }

    private val defaultSolicitudGateway = object : SolicitudWorkflowGateway {
        override suspend fun createStoreStep1(store: StoreSummary, initialOwner: StoreMember): SolicitudStepActionResult =
            cloudRepo.createStoreForApprovedSolicitudStep1(store, initialOwner)

        override suspend fun markApprovedStep2(solicitudId: String, assignedStoreId: String): SolicitudStepActionResult =
            cloudRepo.markSolicitudApprovedStep2(solicitudId, assignedStoreId)

        override suspend fun notifyApprovedBestEffortStep3(
            ownerEmailRaw: String,
            storeName: String,
            storeCode: String
        ): SolicitudStepActionResult = cloudRepo.notifySolicitudApprovedBestEffortStep3(ownerEmailRaw, storeName, storeCode)

        override suspend fun markRejectedStep1(solicitudId: String, reason: String): SolicitudStepActionResult =
            cloudRepo.markSolicitudRejectedStep1(solicitudId, reason)

        override suspend fun notifyRejectedBestEffortStep2(targetEmailRaw: String, reason: String): SolicitudStepActionResult =
            cloudRepo.notifySolicitudRejectedBestEffortStep2(targetEmailRaw, reason)
    }

    internal var solicitudWorkflowGatewayForTesting: SolicitudWorkflowGateway? = null
    internal var forceCloudSolicitudWorkflowForTesting: Boolean = false

    private fun activeSolicitudGateway(): SolicitudWorkflowGateway =
        solicitudWorkflowGatewayForTesting ?: defaultSolicitudGateway

    private val _storePayments = MutableStateFlow(initialSnapshot.storePayments)

    // Workstreams A, B, C, D state
    private val _salePayments = MutableStateFlow(initialSnapshot.salePayments)
    val salePayments: StateFlow<List<SalePaymentRecord>> = _salePayments.asStateFlow()

    private val _lastCompletedSale = MutableStateFlow<KazitaSale?>(null)
    val lastCompletedSale: StateFlow<KazitaSale?> = _lastCompletedSale.asStateFlow()

    private val _closingRangeSales = MutableStateFlow<List<KazitaSale>>(emptyList())
    val closingRangeSales: StateFlow<List<KazitaSale>> = _closingRangeSales.asStateFlow()

    private val _closingRangeExpenses = MutableStateFlow<List<KazitaExpense>>(emptyList())
    val closingRangeExpenses: StateFlow<List<KazitaExpense>> = _closingRangeExpenses.asStateFlow()

    private val _isLoadingClosingRange = MutableStateFlow(false)
    val isLoadingClosingRange: StateFlow<Boolean> = _isLoadingClosingRange.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    val pendingSyncSaleIds: StateFlow<Set<String>> = cloudRepo.pendingSyncSaleIds

    private val _failedOfflineSales = MutableStateFlow(
        (localStore.loadPendingOfflineSales() + initialSnapshot.pendingOfflineSales)
            .distinctBy { it.localId }
            .filter { it.errorMessage.isNotBlank() }
    )
    val failedOfflineSales: StateFlow<List<PendingOfflineSaleRecord>> = _failedOfflineSales.asStateFlow()

    private val _pendingEditSaleCart = MutableStateFlow<PendingOfflineSaleRecord?>(null)
    val pendingEditSaleCart: StateFlow<PendingOfflineSaleRecord?> = _pendingEditSaleCart.asStateFlow()

    private val _pendingWhatsappOrderText = MutableStateFlow<String?>(null)
    val pendingWhatsappOrderText: StateFlow<String?> = _pendingWhatsappOrderText.asStateFlow()

    internal var saleBatchCommitOverrideForTesting: (suspend (KazitaSale, List<CartLineItem>) -> Result<Unit>)? = null
    private var salePaymentsJob: Job? = null
    private var networkCallbackRegistered: Boolean = false
    private var connectivityCallback: ConnectivityManager.NetworkCallback? = null

    private val _pendingMemberInvite = MutableStateFlow<MemberInviteWhatsappPayload?>(null)
    val pendingMemberInvite: StateFlow<MemberInviteWhatsappPayload?> = _pendingMemberInvite.asStateFlow()

    private val _accessCheckNotice = MutableStateFlow<String?>(null)
    val accessCheckNotice: StateFlow<String?> = _accessCheckNotice.asStateFlow()

    private val _showOnboardingTour = MutableStateFlow(false)
    val showOnboardingTour: StateFlow<Boolean> = _showOnboardingTour.asStateFlow()

    private val _checklistDismissed = MutableStateFlow(false)
    private val _catalogPublishedLocally = MutableStateFlow(false)
    private val _catalogSharedLocally = MutableStateFlow(false)

    private var onboardingSuppressedForProtoSession: Boolean = false

    private val _whatsNewVersions = MutableStateFlow<List<WhatsNewVersion>>(emptyList())
    val whatsNewVersions: StateFlow<List<WhatsNewVersion>> = _whatsNewVersions.asStateFlow()
    private val _whatsNewSheetPresentation = MutableStateFlow<WhatsNewPresentation?>(null)
    val whatsNewSheetPresentation: StateFlow<WhatsNewPresentation?> = _whatsNewSheetPresentation.asStateFlow()
    private val _whatsNewPreviewPresentation = MutableStateFlow<WhatsNewPresentation?>(null)
    val whatsNewPreviewPresentation: StateFlow<WhatsNewPresentation?> = _whatsNewPreviewPresentation.asStateFlow()

    internal var installedVersionOverrideForTesting: Pair<Int, String>? = null
    internal var whatsNewVersionsOverrideForTesting: List<WhatsNewVersion>? = null

    private var cloudListenersJob: Job? = null
    private var storeSubcollectionsJob: Job? = null
    private var observedSubcollectionKey: String? = null
    private var hasSeededOwnStoreInCloud: Boolean = false
    private val autoSeededMemberKeys = mutableSetOf<String>()
    private val migratedStoreIds = mutableSetOf<String>()
    private var sessionConnectedAtMs: Long = System.currentTimeMillis()
    private var solicitudesBaselineLoaded: Boolean = false
    private var storeSolicitudesBaselineStoreId: String? = null
    private var publicOrdersBaselineStoreId: String? = null
    private val lastKnownProductStocks = mutableMapOf<String, Int>()

    init {
        startNetworkConnectivityMonitoring()
        viewModelScope.launch {
            _socialPostPrefs.value = runCatching { userPrefsStore.loadSocialPostPreferences() }
                .getOrDefault(SocialPostPreferences())
            withContext(Dispatchers.IO) {
                loadBundledWhatsNewVersionsIfNeeded()
            }
        }
    }

    private fun startNetworkConnectivityMonitoring() {
        runCatching {
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return
            val updateCurrent = {
                val activeNet = cm.activeNetwork
                val caps = activeNet?.let { cm.getNetworkCapabilities(it) }
                val hasNet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
                _isOffline.value = !hasNet
            }
            updateCurrent()
            val cb = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _isOffline.value = false
                }
                override fun onLost(network: Network) {
                    updateCurrent()
                }
                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    val hasNet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    _isOffline.value = !hasNet
                }
            }
            connectivityCallback = cb
            cm.registerNetworkCallback(NetworkRequest.Builder().build(), cb)
            networkCallbackRegistered = true
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (networkCallbackRegistered) {
            runCatching {
                val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                connectivityCallback?.let { cm?.unregisterNetworkCallback(it) }
            }
        }
    }

    fun setOfflineForTesting(offline: Boolean) {
        _isOffline.value = offline
    }

    val isShowingCachedData: StateFlow<Boolean> =
        combine(cloudRepo.isFromCacheSnapshot, _isOffline, _sessionUser) { fromCache, offline, user ->
            user?.isCloudAuthenticated == true && offline && fromCache
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val isSellerProfitHidden: StateFlow<Boolean> =
        combine(_isSensitiveValuesHidden, _members, _sessionUser) { hidden, members, user ->
            if (hidden) {
                true
            } else if (user != null && user.role == KazitaRole.SELLER) {
                val own = members.firstOrNull {
                    it.storeId == user.activeStoreId &&
                        (it.id == user.activeMemberId || it.email.equals(user.email, ignoreCase = true))
                }
                own?.hideProfitInUi == true
            } else {
                false
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val activeStore: StateFlow<StoreSummary?> = combine(_stores, _sessionUser) { list, user ->
        if (user == null || user.isPendingAccessReview || user.isRejectedAccess || user.activeStoreId.isBlank()) null
        else list.firstOrNull { it.id == user.activeStoreId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val isActiveStoreBlocked: StateFlow<Boolean> =
        combine(activeStore, _sessionUser, _clockTickMs) { store, user, now ->
            if (user == null || user.role == KazitaRole.SUPERUSER || user.isPendingAccessReview || user.isRejectedAccess) {
                false
            } else {
                store?.isPlanBlockedAt(now) ?: false
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val storePaymentsByStore: StateFlow<Map<String, List<StorePayment>>> =
        combine(_storePayments, _sessionUser) { payments, user ->
            when {
                user == null -> emptyMap()
                user.role == KazitaRole.SUPERUSER -> {
                    payments.groupBy { it.storeId }.mapValues { (_, list) ->
                        list.sortedByDescending { it.paidAtMs }
                    }
                }
                user.role.isStoreManager && user.activeStoreId.isNotBlank() -> {
                    val ownPayments = payments
                        .filter { it.storeId == user.activeStoreId }
                        .sortedByDescending { it.paidAtMs }
                    if (ownPayments.isEmpty()) emptyMap() else mapOf(user.activeStoreId to ownPayments)
                }
                else -> emptyMap()
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val superuserOwnersByStore: StateFlow<Map<String, List<StoreMember>>> =
        combine(_members, _sessionUser) { members, user ->
            if (user?.role == KazitaRole.SUPERUSER) {
                members.filter { it.role == StoreMemberRole.OWNER }
                    .groupBy { it.storeId }
            } else {
                emptyMap()
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val superuserManagersByStore: StateFlow<Map<String, List<StoreMember>>> =
        combine(_members, _sessionUser) { members, user ->
            if (user?.role == KazitaRole.SUPERUSER) {
                members.filter { it.role == StoreMemberRole.OWNER || it.role == StoreMemberRole.ADMIN }
                    .groupBy { it.storeId }
            } else {
                emptyMap()
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val storeExpiryWarnings: StateFlow<List<StoreExpiryWarning>> =
        combine(_stores, _sessionUser, _clockTickMs) { stores, user, now ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess) {
                emptyList()
            } else {
                KazitaNotificationHelper.collectExpiryWarningsForSession(
                    stores = stores,
                    role = user.role,
                    activeStoreId = user.activeStoreId,
                    nowMs = now
                )
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val pendingSolicitudesCount: StateFlow<Int> =
        _solicitudes
            .map { sols -> sols.count { it.status == SolicitudStatus.PENDIENTE } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val pendingStoreSolicitudes: StateFlow<List<AccessSolicitud>> =
        combine(_solicitudes, _storeTargetedSolicitudes, activeStore, _sessionUser, _showSuperuserMasterPanel) { localSols, cloudSols, store, user, inMaster ->
            val canReview = user != null && store != null &&
                (user.role == KazitaRole.OWNER || (user.role == KazitaRole.SUPERUSER && !inMaster))
            if (!canReview) {
                emptyList()
            } else {
                val merged = (cloudSols + localSols).distinctBy { it.id }
                merged.filter {
                    it.status == SolicitudStatus.PENDIENTE &&
                        it.targetStoreId == store!!.id
                }.sortedByDescending { it.fechaMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeUpdateGate: StateFlow<AppUpdateGateState> =
        combine(
            _announcements,
            _sessionUser,
            _showSuperuserMasterPanel,
            _dismissedAnnouncementKeys
        ) { anns, user, inMaster, dismissed ->
            val superuserInMaster = user?.role == KazitaRole.SUPERUSER && inMaster
            val storeId = user?.activeStoreId?.takeIf { !user.isPendingAccessReview && !user.isRejectedAccess }
            val (installedCode, installedName) = effectiveInstalledVersion()
            AppVersionUtils.evaluateAnnouncementGate(
                announcements = anns,
                activeStoreId = storeId,
                userRole = user?.role,
                isSuperuserInMaster = superuserInMaster,
                installedVersionCode = installedCode,
                installedVersionName = installedName,
                dismissedKeys = dismissed
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, AppUpdateGateState.None)

    val whatsNewHistoryVersions: StateFlow<List<WhatsNewVersion>> =
        combine(_whatsNewVersions, _sessionUser) { versions, user ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess) {
                emptyList()
            } else {
                filterWhatsNewHistoryForRole(
                    versions = versions,
                    role = user.role
                )
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /**
     * Visibility Rules (Phase 3):
     * - OWNER & ADMIN see all members of their own store.
     * - SELLER sees ONLY themselves.
     * - SUPERUSER in Master Panel sees zero operational store subcollections.
     */
    val activeStoreMembers: StateFlow<List<StoreMember>> =
        combine(_members, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                val storeMembers = list.filter { it.storeId == user.activeStoreId }
                if (user.role == KazitaRole.SELLER) {
                    storeMembers.filter {
                        it.id == user.activeMemberId || it.email.equals(user.email, ignoreCase = true)
                    }
                } else {
                    storeMembers
                }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreProducts: StateFlow<List<KazitaProduct>> =
        combine(_products, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                list.filter {
                    it.storeId == user.activeStoreId &&
                        it.active &&
                        !it.deleted &&
                        (user.role != KazitaRole.SELLER || it.visible)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreDiscountCodes: StateFlow<List<DiscountCode>> =
        combine(_discountCodes, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                list.filter { it.storeId == user.activeStoreId && !it.deleted }
                    .sortedByDescending { it.createdAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStorePromotions: StateFlow<List<KazitaPromotion>> =
        combine(_promotions, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                list.filter { it.storeId == user.activeStoreId && !it.deleted }
                    .sortedByDescending { it.createdAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val dismissedLowStockMap: StateFlow<Map<String, Int>> =
        combine(_sessionUser, _dismissedLowStockVersion) { user, _ ->
            if (user == null || user.activeStoreId.isBlank() || !user.role.isStoreManager) {
                emptyMap()
            } else {
                localStore.loadDismissedLowStockMap(user.email, user.activeStoreId)
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val activeVisibleLowStockAlerts: StateFlow<List<KazitaProduct>> =
        combine(activeStoreProducts, _sessionUser, _showSuperuserMasterPanel, dismissedLowStockMap) { products, user, inMasterPanel, dismissed ->
            if (user == null || !user.role.isStoreManager || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                products.filter { prod ->
                    prod.isLowStock && run {
                        val dismissedAtStock = dismissed[prod.id]
                        dismissedAtStock == null || prod.stock < dismissedAtStock
                    }
                }.sortedBy { it.stock }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Caché bajo demanda de variantes (optimiza lecturas de Spark: solo se cargan al abrir producto o Vender).
    private val _variantsByProductId = MutableStateFlow<Map<String, List<ProductVariant>>>(emptyMap())
    val variantsByProductId: StateFlow<Map<String, List<ProductVariant>>> = _variantsByProductId.asStateFlow()

    private val _variantsLoadingIds = MutableStateFlow<Set<String>>(emptySet())
    val variantsLoadingIds: StateFlow<Set<String>> = _variantsLoadingIds.asStateFlow()

    val activeOutOfStockVariantAlerts: StateFlow<List<VariantOutOfStockAlert>> =
        combine(activeStoreProducts, _variantsByProductId, _sessionUser, _showSuperuserMasterPanel) { products, varMap, user, inMasterPanel ->
            if (user == null || !user.role.isStoreManager || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                ProductVariantMath.findOutOfStockVariantAlerts(products, varMap)
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /**
     * Visibility Rules (Phase 3):
     * - OWNER & ADMIN see all sales of their own store.
     * - SELLER sees ONLY their own sales.
     */
    val activeStoreSales: StateFlow<List<KazitaSale>> =
        combine(_sales, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                val storeSales = list.filter { it.storeId == user.activeStoreId && !it.deleted }
                val scoped = if (user.role == KazitaRole.SELLER) {
                    storeSales.filter {
                        it.sellerEmail.equals(user.email, ignoreCase = true) ||
                            (user.activeMemberId.isNotBlank() && it.sellerId == user.activeMemberId)
                    }
                } else storeSales
                scoped.sortedByDescending { it.createdAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /**
     * Visibility Rules (Phase 3):
     * - OWNER & ADMIN see all pre-orders of their own store.
     * - SELLER sees ONLY their own pre-orders.
     */
    val activeStorePreOrders: StateFlow<List<KazitaPreOrder>> =
        combine(_preOrders, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                val storePos = list.filter { it.storeId == user.activeStoreId && !it.deleted }
                val scoped = if (user.role == KazitaRole.SELLER) {
                    storePos.filter {
                        (user.uid.isNotBlank() && it.vendedorId == user.uid) ||
                            it.sellerEmail.equals(user.email, ignoreCase = true) ||
                            (user.activeMemberId.isNotBlank() && it.sellerId == user.activeMemberId)
                    }
                } else storePos
                scoped.sortedByDescending { it.updatedAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreClients: StateFlow<List<StoreClient>> =
        combine(_clients, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked || (user.role == KazitaRole.SUPERUSER && inMasterPanel)) {
                emptyList()
            } else {
                val storeClients = list.filter { it.storeId == user.activeStoreId && !it.deleted }
                val scoped = if (user.role == KazitaRole.SELLER) {
                    storeClients.filter {
                        if (it.createdBy.isNotBlank()) {
                            user.uid.isNotBlank() && it.createdBy == user.uid
                        } else {
                            (user.uid.isNotBlank() && it.vendedorId == user.uid) ||
                                it.sellerEmail.equals(user.email, ignoreCase = true) ||
                                (user.activeMemberId.isNotBlank() && it.sellerId == user.activeMemberId)
                        }
                    }
                } else storeClients
                scoped.sortedByDescending { it.lastOrderAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeReceivableRows: StateFlow<List<ReceivableClientRow>> =
        combine(activeStoreClients, activeStoreSales) { clients, sales ->
            val unpaidSales = sales.filter { it.resolvedBalancePending() > 0.01 }
            val byClientId = unpaidSales.filter { it.clientId.isNotBlank() }.groupBy { it.clientId }
            val rowsFromClients = clients.mapNotNull { cli ->
                val matchedSales = byClientId[cli.id].orEmpty().sortedBy { it.createdAtMs }
                val salesPending = matchedSales.sumOf { it.resolvedBalancePending() }
                val effectiveBalance = maxOf(salesPending, cli.creditBalance.coerceAtLeast(0.0))
                if (effectiveBalance > 0.01 || matchedSales.isNotEmpty()) {
                    ReceivableClientRow(
                        client = cli,
                        totalPendingBalance = effectiveBalance,
                        unpaidSales = matchedSales,
                        oldestUnpaidAtMs = matchedSales.minOfOrNull { it.createdAtMs } ?: cli.lastOrderAtMs
                    )
                } else null
            }
            val knownClientIds = clients.map { it.id }.toSet()
            val orphanUnpaidGroups = unpaidSales
                .filter { it.clientId.isBlank() || it.clientId !in knownClientIds }
                .groupBy { s ->
                    s.clientId.ifBlank {
                        if (s.clientName.isBlank()) "${UNASSIGNED_RECEIVABLE_PREFIX}${s.id}"
                        else "${UNASSIGNED_RECEIVABLE_PREFIX}name_${s.clientName.trim().lowercase()}"
                    }
                }
            val orphanRows = orphanUnpaidGroups.map { (key, groupSales) ->
                val first = groupSales.first()
                val pseudoClient = StoreClient(
                    id = first.clientId.ifBlank { key },
                    storeId = first.storeId,
                    sellerId = first.sellerId,
                    sellerEmail = first.sellerEmail,
                    sellerName = first.sellerName,
                    name = first.clientName.ifBlank { getApplication<Application>().getString(R.string.receivables_unassigned_sale_name) },
                    contact = first.clientPhone,
                    creditBalance = groupSales.sumOf { it.resolvedBalancePending() },
                    lastOrderAtMs = first.createdAtMs
                )
                ReceivableClientRow(
                    client = pseudoClient,
                    totalPendingBalance = pseudoClient.creditBalance,
                    unpaidSales = groupSales.sortedBy { it.createdAtMs },
                    oldestUnpaidAtMs = groupSales.minOf { it.createdAtMs }
                )
            }
            (rowsFromClients + orphanRows)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreAuditLogs: StateFlow<List<AuditLogEntry>> =
        combine(_auditLogs, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.role != KazitaRole.SUPERUSER || inMasterPanel || blocked) {
                emptyList()
            } else {
                list.filter { it.storeId == user.activeStoreId }.sortedByDescending { it.createdAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /**
     * Visibility Rules (Fase 6.2):
     * - STRICTLY OWNER / ADMIN / active SUPERUSER only. SELLER gets emptyList().
     */
    val activeStoreExpenses: StateFlow<List<KazitaExpense>> =
        combine(_expenses, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                !user.role.isStoreManager || (user.role == KazitaRole.SUPERUSER && inMasterPanel)
            ) {
                emptyList()
            } else {
                list.filter { it.storeId == user.activeStoreId && !it.deleted }
                    .sortedByDescending { it.expenseDateMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _trashCoreBundle = combine(_products, _clients, _preOrders, _sales) { p, c, po, s ->
        Triple(p to c, po, s)
    }

    private val _trashPromoBundle = combine(_promotions, _discountCodes, _expenses) { pr, dc, ex ->
        Triple(pr, dc, ex)
    }

    val activeStoreTrashItems: StateFlow<List<TrashEntryItem>> =
        combine(_trashCoreBundle, _trashPromoBundle, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { core, promos, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                !user.role.isStoreManager || (user.role == KazitaRole.SUPERUSER && inMasterPanel)
            ) {
                emptyList()
            } else {
                buildTrashEntryItems(
                    storeId = user.activeStoreId,
                    products = core.first.first,
                    clients = core.first.second,
                    preOrders = core.second,
                    sales = core.third,
                    promotions = promos.first,
                    discountCodes = promos.second,
                    expenses = promos.third
                )
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreCashMovements: StateFlow<List<CashMovement>> =
        combine(_cashMovements, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                !user.role.isStoreManager || (user.role == KazitaRole.SUPERUSER && inMasterPanel)
            ) {
                emptyList()
            } else {
                list.filter { it.storeId == user.activeStoreId }
                    .sortedByDescending { it.createdAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreCashSessions: StateFlow<List<CashSession>> =
        combine(_cashSessions, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                !user.role.isStoreManager || (user.role == KazitaRole.SUPERUSER && inMasterPanel)
            ) {
                emptyList()
            } else {
                list.filter { it.storeId == user.activeStoreId }
                    .sortedByDescending { it.openedAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeOpenCashSession: StateFlow<CashSession?> =
        activeStoreCashSessions
            .map { sessions -> sessions.firstOrNull { it.isOpen } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val activeStoreReturns: StateFlow<List<KazitaReturn>> =
        combine(_returns, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                (user.role == KazitaRole.SUPERUSER && inMasterPanel)
            ) {
                emptyList()
            } else {
                val storeReturns = list.filter { it.storeId == user.activeStoreId }
                val scoped = if (user.role == KazitaRole.SELLER) {
                    storeReturns.filter {
                        it.sellerEmail.equals(user.email, ignoreCase = true) ||
                            (user.activeMemberId.isNotBlank() && it.sellerId == user.activeMemberId)
                    }
                } else {
                    storeReturns
                }
                scoped.sortedByDescending { it.createdAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeStoreCommissionPayouts: StateFlow<List<CommissionPayout>> =
        combine(_commissionPayouts, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                (user.role == KazitaRole.SUPERUSER && inMasterPanel)
            ) {
                emptyList()
            } else {
                val storePayouts = list.filter { it.storeId == user.activeStoreId }
                val scoped = if (user.role == KazitaRole.SELLER) {
                    storePayouts.filter {
                        it.sellerEmail.equals(user.email, ignoreCase = true) ||
                            (user.activeMemberId.isNotBlank() && it.sellerId == user.activeMemberId)
                    }
                } else {
                    storePayouts
                }
                scoped.sortedByDescending { it.paidAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeWaitlistEntries: StateFlow<List<WaitlistEntry>> =
        combine(_waitlistEntries, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { list, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                (user.role == KazitaRole.SUPERUSER && inMasterPanel)
            ) {
                emptyList()
            } else {
                val storeEntries = list.filter { it.storeId == user.activeStoreId }
                val scoped = if (user.role == KazitaRole.SELLER) {
                    storeEntries.filter { it.recordedByEmail.equals(user.email, ignoreCase = true) }
                } else {
                    storeEntries
                }
                scoped.sortedByDescending { it.createdAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeWaitlistCountByProduct: StateFlow<Map<String, Int>> =
        activeWaitlistEntries
            .map { entries ->
                entries.filter { it.status == WaitlistStatus.ESPERANDO }
                    .groupingBy { it.productId }
                    .eachCount()
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val activeWaitlistTotalWaiting: StateFlow<Int> =
        activeWaitlistEntries
            .map { entries -> entries.count { it.status == WaitlistStatus.ESPERANDO } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val activePublicCatalogOrders: StateFlow<List<PublicCatalogOrder>> =
        combine(_publicCatalogOrders, _preOrders, _sessionUser, _showSuperuserMasterPanel, isActiveStoreBlocked) { orders, preOrders, user, inMasterPanel, blocked ->
            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                user.role == KazitaRole.SELLER || (user.role == KazitaRole.SUPERUSER && inMasterPanel)
            ) {
                emptyList()
            } else {
                val importedIds = preOrders.filter { it.storeId == user.activeStoreId }.map { it.id }.toSet()
                orders.filter { it.storeId == user.activeStoreId && "po_pub_${it.id}" !in importedIds }
                    .sortedByDescending { it.createdAtMs }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeSellerMember: StateFlow<StoreMember?> =
        combine(activeStoreMembers, _sessionUser, isActiveStoreBlocked) { members, user, blocked ->
            if (user == null || blocked) null
            else if (user.role == KazitaRole.SELLER) {
                members.firstOrNull { it.id == user.activeMemberId }
                    ?: members.firstOrNull { it.email.equals(user.email, ignoreCase = true) }
            } else {
                members.firstOrNull { it.id == user.activeMemberId }
                    ?: members.firstOrNull { it.email.equals(user.email, ignoreCase = true) }
                    ?: members.firstOrNull { it.role == StoreMemberRole.SELLER && it.active }
                    ?: members.firstOrNull()
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val gettingStartedChecklist: StateFlow<GettingStartedChecklistState?> =
        combine(
            listOf(
                _sessionUser,
                _showSuperuserMasterPanel,
                isActiveStoreBlocked,
                activeStoreMembers,
                activeStoreProducts,
                _publishedCatalogSnapshot,
                _catalogPublishedLocally,
                _catalogSharedLocally,
                _checklistDismissed
            )
        ) { values ->
            val user = values[0] as KazitaSessionUser?
            val inMaster = values[1] as Boolean
            val blocked = values[2] as Boolean
            @Suppress("UNCHECKED_CAST")
            val members = values[3] as List<StoreMember>
            @Suppress("UNCHECKED_CAST")
            val products = values[4] as List<KazitaProduct>
            val snapshot = values[5] as PublicCatalogSnapshot?
            val publishedLocally = values[6] as Boolean
            val sharedLocally = values[7] as Boolean
            val dismissed = values[8] as Boolean

            if (user == null || user.isPendingAccessReview || user.isRejectedAccess || blocked ||
                user.activeStoreId.isBlank() || (user.role == KazitaRole.SUPERUSER && inMaster) ||
                user.role == KazitaRole.SUPERUSER
            ) {
                null
            } else {
                val ownMember = members.firstOrNull {
                    it.id == user.activeMemberId || normalizeGoogleEmail(it.email) == normalizeGoogleEmail(user.email)
                }
                val hasPublished = publishedLocally || (snapshot != null && snapshot.storeId == user.activeStoreId && snapshot.updatedAtMs > 0L)
                computeGettingStartedChecklist(
                    role = user.role,
                    member = ownMember,
                    products = products,
                    members = members,
                    hasPublishedCatalog = hasPublished,
                    hasSharedCatalog = sharedLocally,
                    isDismissed = dismissed
                )
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private fun resolveActiveStore(): StoreSummary? {
        val user = _sessionUser.value ?: return null
        return _stores.value.firstOrNull { it.id == user.activeStoreId }
    }

    private fun isStoreBlockedForUser(store: StoreSummary, user: KazitaSessionUser?): Boolean {
        if (user == null) return true
        if (user.role == KazitaRole.SUPERUSER) return false
        return store.isPlanBlockedAt(_clockTickMs.value)
    }

    private fun resolveActiveUnblockedStore(): StoreSummary? {
        val user = _sessionUser.value ?: return null
        val store = resolveActiveStore() ?: return null
        if (isStoreBlockedForUser(store, user)) {
            _actionFeedback.value = "La tienda está vencida o suspendida. Catálogo y funciones bloqueadas."
            return null
        }
        return store
    }

    private fun resolveActiveSellerMember(storeId: String): StoreMember? {
        val user = _sessionUser.value ?: return null
        val storeMembers = _members.value.filter { it.storeId == storeId && it.active }
        val own = storeMembers.firstOrNull { it.id == user.activeMemberId }
            ?: storeMembers.firstOrNull { it.email.equals(user.email, ignoreCase = true) }
        if (user.role == KazitaRole.SELLER) return own
        return own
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
                preOrders = _preOrders.value,
                clients = _clients.value,
                auditLogs = _auditLogs.value,
                solicitudes = _solicitudes.value,
                inboxNotices = _superuserInbox.value,
                announcements = _announcements.value,
                storePayments = _storePayments.value,
                salePayments = _salePayments.value,
                pendingOfflineSales = _failedOfflineSales.value,
                discountCodes = _discountCodes.value,
                promotions = _promotions.value,
                expenses = _expenses.value,
                cashMovements = _cashMovements.value,
                cashSessions = _cashSessions.value,
                returns = _returns.value,
                commissionPayouts = _commissionPayouts.value
            )
        )
        localStore.savePendingOfflineSales(_failedOfflineSales.value)
    }

    private fun emitStoreAudit(storeId: String, actionType: String, targetId: String, summary: String) {
        val user = _sessionUser.value ?: return
        val entry = AuditLogEntry(
            id = "aud_${UUID.randomUUID().toString().take(8)}",
            storeId = storeId,
            actorUid = user.uid,
            actorEmail = user.email,
            actorRole = user.role.name,
            actionType = actionType,
            targetId = targetId,
            summary = summary.trim().take(300),
            createdAtMs = System.currentTimeMillis()
        )
        _auditLogs.value = (listOf(entry) + _auditLogs.value).take(200)
        persistLocal()
        if (user.isCloudAuthenticated && user.role.isStoreManager) {
            viewModelScope.launch {
                cloudRepo.recordStoreAuditLog(storeId, entry)
            }
        }
    }

    private fun emitPlatformAudit(actionType: String, targetId: String, summary: String) {
        val user = _sessionUser.value ?: return
        val entry = AuditLogEntry(
            id = "paud_${UUID.randomUUID().toString().take(8)}",
            storeId = "PLATFORM",
            actorUid = user.uid,
            actorEmail = user.email,
            actorRole = user.role.name,
            actionType = actionType,
            targetId = targetId,
            summary = summary.trim().take(300),
            createdAtMs = System.currentTimeMillis()
        )
        _platformAuditLogs.value = (listOf(entry) + _platformAuditLogs.value).take(200)
        if (user.isCloudAuthenticated && user.role == KazitaRole.SUPERUSER) {
            viewModelScope.launch {
                cloudRepo.recordPlatformAuditLog(entry).onFailure { err ->
                    _actionFeedback.value = err.message ?: "Error escribiendo platform_audit_logs/${entry.id}."
                }
            }
        }
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    fun notifyFeedbackMessage(message: String) {
        if (message.isNotBlank()) {
            _actionFeedback.value = message
        }
    }

    fun updateSocialPostPreferences(prefs: SocialPostPreferences) {
        _socialPostPrefs.value = prefs
        viewModelScope.launch {
            runCatching { userPrefsStore.saveSocialPostPreferences(prefs) }
        }
    }

    fun dismissRestockAlert() {
        _restockAlertBanner.value = null
    }

    fun dismissLowStockAlert(productId: String) {
        val user = _sessionUser.value ?: return
        if (!user.role.isStoreManager || user.activeStoreId.isBlank()) return
        val prod = _products.value.firstOrNull { it.id == productId && it.storeId == user.activeStoreId } ?: return
        if (!prod.isLowStock) return
        localStore.dismissLowStockProduct(user.email, user.activeStoreId, productId, prod.stock)
        KazitaNotificationHelper.cancelLowStockNotification(getApplication(), user.activeStoreId, productId)
        _dismissedLowStockVersion.value += 1
    }

    fun dismissAllLowStockAlerts() {
        val user = _sessionUser.value ?: return
        if (!user.role.isStoreManager || user.activeStoreId.isBlank()) return
        val currentAlerts = activeVisibleLowStockAlerts.value
        if (currentAlerts.isEmpty()) return
        val items = currentAlerts.associate { it.id to it.stock }
        localStore.dismissAllLowStockProducts(user.email, user.activeStoreId, items)
        currentAlerts.forEach { prod ->
            KazitaNotificationHelper.cancelLowStockNotification(getApplication(), user.activeStoreId, prod.id)
        }
        _dismissedLowStockVersion.value += 1
    }

    fun setFontScaleLevel(level: FontScaleLevel) {
        _fontScaleLevel.value = level
        localStore.saveFontScale(level)
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        localStore.saveThemeMode(mode)
    }

    fun setStartScreenOption(option: StartScreenOption) {
        val user = _sessionUser.value
        val sanitizedOption = if (user != null && !user.role.isStoreManager && option == StartScreenOption.DASHBOARD) {
            StartScreenOption.AUTO
        } else {
            option
        }
        _startScreenOption.value = sanitizedOption
        if (user != null) {
            val uidKey = onboardingUserKey(user)
            viewModelScope.launch {
                userPrefsStore.saveStartScreenOption(uidKey, sanitizedOption)
            }
        }
    }

    fun setKeepDrawerVisible(visible: Boolean) {
        _keepDrawerVisible.value = visible
        val user = _sessionUser.value ?: return
        val uidKey = onboardingUserKey(user)
        viewModelScope.launch {
            userPrefsStore.saveKeepDrawerVisible(uidKey, visible)
        }
    }

    fun dismissAnnouncement(announcement: AppAnnouncementConfig) {
        val key = AppVersionUtils.announcementDismissKey(announcement)
        _dismissedAnnouncementKeys.value = _dismissedAnnouncementKeys.value + key
        val user = _sessionUser.value ?: return
        val uidKey = onboardingUserKey(user)
        viewModelScope.launch {
            userPrefsStore.addDismissedAnnouncementKey(uidKey, key)
            if (user.isCloudAuthenticated) {
                cloudRepo.markAnnouncementReadInUserDoc(key)
            }
        }
    }

    fun previewAnnouncementForRole(
        role: KazitaRole,
        level: AnnouncementLevel,
        scope: AnnouncementScope,
        targetStoreId: String,
        recommendedVersionName: String,
        recommendedVersionCode: Int,
        minimumVersionName: String,
        minimumVersionCode: Int,
        title: String,
        message: String,
        downloadUrl: String
    ) {
        if (scope == AnnouncementScope.OWNERS_ADMINS && role == KazitaRole.SELLER) {
            _actionFeedback.value = "Con este alcance los vendedores no verán el aviso (solo dueños y admins)."
            return
        }
        val cleanTitle = title.trim().ifBlank {
            when (level) {
                AnnouncementLevel.OBLIGATORIA -> "Debes actualizar Kazita"
                AnnouncementLevel.RECOMENDADA -> "Nueva versión disponible"
                AnnouncementLevel.INFORMATIVO -> "Aviso de Kazita"
            }
        }
        val previewAnn = AppAnnouncementConfig(
            id = "preview_${System.currentTimeMillis()}",
            active = true,
            levelRaw = level.name,
            targetScope = scope.name,
            targetStoreId = if (scope == AnnouncementScope.STORE) targetStoreId.trim() else "",
            recommendedVersionName = recommendedVersionName.trim(),
            recommendedVersionCode = recommendedVersionCode.coerceAtLeast(0),
            minimumVersionName = minimumVersionName.trim(),
            minimumVersionCode = minimumVersionCode.coerceAtLeast(0),
            title = cleanTitle,
            message = message.trim().ifBlank { "Nueva actualización disponible en Kazita." },
            downloadUrl = downloadUrl.trim().ifBlank { KazitaSampleData.effectiveHostingBaseUrl() },
            publishedAtMs = System.currentTimeMillis()
        )
        val state = when (level) {
            AnnouncementLevel.OBLIGATORIA -> AppUpdateGateState.MandatoryBlocked(previewAnn)
            AnnouncementLevel.RECOMENDADA -> AppUpdateGateState.RecommendedPrompt(previewAnn)
            AnnouncementLevel.INFORMATIVO -> AppUpdateGateState.InformativeBanner(previewAnn)
        }
        _announcementPreview.value = role to state
    }

    fun dismissAnnouncementPreview() {
        _announcementPreview.value = null
    }

    private fun onboardingUserKey(user: KazitaSessionUser): String =
        user.uid.trim().ifBlank { normalizeGoogleEmail(user.email) }.ifBlank { "anon" }

    private fun effectiveInstalledVersion(): Pair<Int, String> =
        installedVersionOverrideForTesting ?: (BuildConfig.VERSION_CODE to BuildConfig.VERSION_NAME)

    private fun loadBundledWhatsNewVersionsIfNeeded(): List<WhatsNewVersion> {
        whatsNewVersionsOverrideForTesting?.let { overrideList ->
            _whatsNewVersions.value = overrideList
            return overrideList
        }
        val current = _whatsNewVersions.value
        if (current.isNotEmpty()) return current
        val loaded = WhatsNewParser.loadFromAssets(getApplication())
        _whatsNewVersions.value = loaded
        return loaded
    }

    private suspend fun evaluateAndEmitWhatsNewForUser(
        user: KazitaSessionUser,
        seenOnboarding: Boolean,
        shouldShowOnboardingNow: Boolean,
        suppressAutoPopup: Boolean
    ) {
        val versions = whatsNewVersionsOverrideForTesting ?: withContext(Dispatchers.IO) {
            loadBundledWhatsNewVersionsIfNeeded()
        }
        val uidKey = onboardingUserKey(user)
        val (installedCode, installedName) = effectiveInstalledVersion()
        val lastSeenSeq = userPrefsStore.loadLastSeenWhatsNewReleaseSeq(uidKey)
        val outcome = evaluateWhatsNewPresentation(
            versions = versions,
            installedVersionCode = installedCode,
            installedVersionName = installedName,
            lastSeenReleaseSeq = lastSeenSeq,
            hasSeenOnboarding = seenOnboarding,
            role = user.role
        )
        outcome.maxReleaseSeqToSeed?.let { seedSeq ->
            userPrefsStore.saveLastSeenWhatsNewReleaseSeq(uidKey, seedSeq)
        }
        _whatsNewSheetPresentation.value = if (!suppressAutoPopup && !shouldShowOnboardingNow) {
            outcome.presentation
        } else {
            null
        }
    }

    internal suspend fun refreshWhatsNewForCurrentUserNow(bypassProtoSuppression: Boolean = true) {
        val user = _sessionUser.value ?: return
        if (user.isPendingAccessReview || user.isRejectedAccess) {
            _whatsNewSheetPresentation.value = null
            return
        }
        val uidKey = onboardingUserKey(user)
        val seen = userPrefsStore.hasSeenOnboarding(uidKey)
        val shouldShowOnboarding = !onboardingSuppressedForProtoSession &&
            user.role != KazitaRole.SUPERUSER &&
            !seen
        evaluateAndEmitWhatsNewForUser(
            user = user,
            seenOnboarding = seen,
            shouldShowOnboardingNow = shouldShowOnboarding,
            suppressAutoPopup = if (bypassProtoSuppression) false else onboardingSuppressedForProtoSession
        )
    }

    private fun loadUserOnboardingAndChecklistPrefs(user: KazitaSessionUser) {
        val uidKey = onboardingUserKey(user)
        val storeId = user.activeStoreId
        viewModelScope.launch {
            val localDismissed = userPrefsStore.loadDismissedAnnouncementKeys(uidKey)
            val cloudRead = if (user.isCloudAuthenticated && user.uid.isNotBlank()) {
                cloudRepo.fetchLastReadAnnouncementId(user.uid)
            } else null
            val mergedDismissed = if (!cloudRead.isNullOrBlank() && cloudRead !in localDismissed) {
                userPrefsStore.addDismissedAnnouncementKey(uidKey, cloudRead)
                localDismissed + cloudRead
            } else {
                localDismissed
            }
            _dismissedAnnouncementKeys.value = mergedDismissed

            if (user.isPendingAccessReview || user.isRejectedAccess) {
                _showOnboardingTour.value = false
                _whatsNewSheetPresentation.value = null
                return@launch
            }

            val seen = userPrefsStore.hasSeenOnboarding(uidKey)
            val dismissed = if (storeId.isNotBlank()) userPrefsStore.isChecklistDismissed(uidKey, storeId) else false
            val published = if (storeId.isNotBlank()) userPrefsStore.hasPublishedCatalog(storeId) else false
            val shared = if (storeId.isNotBlank()) userPrefsStore.hasSharedCatalog(uidKey, storeId) else false
            val loadedStart = userPrefsStore.loadStartScreenOption(uidKey)
            val loadedKeepDrawer = userPrefsStore.loadKeepDrawerVisible(uidKey)
            val safeStart = if (!user.role.isStoreManager && loadedStart == StartScreenOption.DASHBOARD) {
                StartScreenOption.AUTO
            } else {
                loadedStart
            }

            _startScreenOption.value = safeStart
            _keepDrawerVisible.value = loadedKeepDrawer
            _checklistDismissed.value = dismissed
            _catalogPublishedLocally.value = published
            _catalogSharedLocally.value = shared
            val shouldShowOnboarding = !onboardingSuppressedForProtoSession &&
                user.role != KazitaRole.SUPERUSER &&
                !seen
            _showOnboardingTour.value = shouldShowOnboarding
            evaluateAndEmitWhatsNewForUser(
                user = user,
                seenOnboarding = seen,
                shouldShowOnboardingNow = shouldShowOnboarding,
                suppressAutoPopup = onboardingSuppressedForProtoSession
            )
        }
    }

    fun completeOrSkipOnboardingTour() {
        _showOnboardingTour.value = false
        val user = _sessionUser.value ?: return
        val uidKey = onboardingUserKey(user)
        viewModelScope.launch {
            userPrefsStore.markOnboardingSeen(uidKey)
            if (userPrefsStore.loadLastSeenWhatsNewReleaseSeq(uidKey) == null) {
                val versions = whatsNewVersionsOverrideForTesting ?: withContext(Dispatchers.IO) {
                    loadBundledWhatsNewVersionsIfNeeded()
                }
                val maxSeq = versions.filter { it.important && it.releaseSeq > 0 }.maxOfOrNull { it.releaseSeq }
                    ?: versions.maxOfOrNull { it.releaseSeq }
                    ?: 0
                userPrefsStore.saveLastSeenWhatsNewReleaseSeq(uidKey, maxSeq)
            }
        }
    }

    fun dismissWhatsNewSheet() {
        val shownMaxSeq = _whatsNewSheetPresentation.value?.includedVersions?.maxOfOrNull { it.releaseSeq }
        _whatsNewSheetPresentation.value = null
        val user = _sessionUser.value ?: return
        val uidKey = onboardingUserKey(user)
        viewModelScope.launch {
            val versions = whatsNewVersionsOverrideForTesting ?: withContext(Dispatchers.IO) {
                loadBundledWhatsNewVersionsIfNeeded()
            }
            val maxSeq = versions.filter { it.important && it.releaseSeq > 0 }.maxOfOrNull { it.releaseSeq }
                ?: shownMaxSeq
                ?: 0
            userPrefsStore.saveLastSeenWhatsNewReleaseSeq(uidKey, maxSeq)
        }
    }

    fun previewWhatsNewForRole(role: KazitaRole) {
        viewModelScope.launch {
            val versions = whatsNewVersionsOverrideForTesting ?: withContext(Dispatchers.IO) {
                loadBundledWhatsNewVersionsIfNeeded()
            }
            val (installedCode, installedName) = effectiveInstalledVersion()
            val preview = buildWhatsNewPreviewPresentation(
                versions = versions,
                installedVersionCode = installedCode,
                installedVersionName = installedName,
                role = role
            )
            if (preview == null) {
                _actionFeedback.value = "No hay novedades cargadas para ${role.label}."
            } else {
                _whatsNewPreviewPresentation.value = preview
            }
        }
    }

    fun dismissWhatsNewPreview() {
        _whatsNewPreviewPresentation.value = null
    }

    fun resetWhatsNewSeenForTesting() {
        val uidKey = _sessionUser.value?.let { onboardingUserKey(it) }.orEmpty()
        viewModelScope.launch {
            userPrefsStore.resetAllWhatsNewSeenSeqs(uidKey)
            _actionFeedback.value = getApplication<Application>().getString(R.string.whats_new_reset_done)
        }
    }

    fun dismissGettingStartedChecklist() {
        _checklistDismissed.value = true
        val user = _sessionUser.value ?: return
        if (user.activeStoreId.isBlank()) return
        val uidKey = onboardingUserKey(user)
        val storeId = user.activeStoreId
        viewModelScope.launch {
            userPrefsStore.dismissChecklist(uidKey, storeId)
        }
    }

    fun markCatalogSharedAction() {
        _catalogSharedLocally.value = true
        val user = _sessionUser.value ?: return
        if (user.activeStoreId.isBlank()) return
        val uidKey = onboardingUserKey(user)
        val storeId = user.activeStoreId
        viewModelScope.launch {
            userPrefsStore.markCatalogShared(uidKey, storeId)
        }
    }

    private fun markCatalogPublishedLocalAction(storeId: String) {
        if (storeId.isBlank()) return
        _catalogPublishedLocally.value = true
        viewModelScope.launch {
            userPrefsStore.markCatalogPublished(storeId)
        }
    }

    fun refreshClock() {
        _clockTickMs.value = System.currentTimeMillis()
    }

    // ==================== AUTH & ROLE DERIVATION ====================

    fun enterPrototypeRole(role: KazitaRole, storeId: String = KazitaSampleData.SUPERUSER_STORE_ID, memberId: String = "") {
        onboardingSuppressedForProtoSession = true
        _showOnboardingTour.value = false
        cloudListenersJob?.cancel()
        storeSubcollectionsJob?.cancel()
        observedSubcollectionKey = null
        _cloudAuthMessage.value = null
        _clockTickMs.value = System.currentTimeMillis()

        val targetStore = _stores.value.firstOrNull { it.id == storeId }
            ?: _stores.value.first()

        val resolvedMember = when (role) {
            KazitaRole.SUPERUSER -> _members.value.firstOrNull {
                it.storeId == KazitaSampleData.SUPERUSER_STORE_ID && it.role == StoreMemberRole.OWNER
            }
            KazitaRole.OWNER -> _members.value.firstOrNull {
                it.storeId == targetStore.id && memberId.isNotBlank() && it.id == memberId
            } ?: _members.value.firstOrNull {
                it.storeId == targetStore.id && it.role == StoreMemberRole.OWNER
            } ?: _members.value.firstOrNull { it.storeId == targetStore.id }
            KazitaRole.ADMIN -> _members.value.firstOrNull {
                it.storeId == targetStore.id && memberId.isNotBlank() && it.id == memberId
            } ?: _members.value.firstOrNull {
                it.storeId == targetStore.id && it.role == StoreMemberRole.ADMIN
            } ?: _members.value.firstOrNull { it.storeId == targetStore.id && it.role == StoreMemberRole.OWNER }
            KazitaRole.SELLER -> _members.value.firstOrNull { it.id == memberId }
                ?: _members.value.firstOrNull { it.storeId == targetStore.id && it.role == StoreMemberRole.SELLER }
                ?: _members.value.firstOrNull { it.storeId == targetStore.id }
        }

        val email = when (role) {
            KazitaRole.SUPERUSER -> KazitaSampleData.SUPERUSER_EMAIL
            KazitaRole.OWNER -> resolvedMember?.email?.ifBlank { targetStore.ownerEmail } ?: targetStore.ownerEmail
            KazitaRole.ADMIN -> resolvedMember?.email?.ifBlank { targetStore.adminEmails.firstOrNull() ?: targetStore.ownerEmail }
                ?: targetStore.ownerEmail
            KazitaRole.SELLER -> resolvedMember?.email?.ifBlank { "vendedor@kazita.app" } ?: "vendedor@kazita.app"
        }

        val displayName = when (role) {
            KazitaRole.SUPERUSER -> sanitizeMemberDisplayName(resolvedMember?.name.orEmpty(), fallback = "Leo Elizondo").ifBlank { "Leo Elizondo" }
            KazitaRole.OWNER -> sanitizeMemberDisplayName(resolvedMember?.name ?: targetStore.ownerName, fallback = "Leo Elizondo")
            KazitaRole.ADMIN -> sanitizeMemberDisplayName(resolvedMember?.name.orEmpty(), fallback = email.substringBefore("@").ifBlank { "Usuario" })
            KazitaRole.SELLER -> sanitizeMemberDisplayName(resolvedMember?.name.orEmpty(), fallback = email.substringBefore("@").ifBlank { "Usuario" })
        }

        val resolvedSession = KazitaSessionUser(
            email = email,
            displayName = displayName,
            uid = "proto_${email.hashCode()}",
            role = role,
            activeStoreId = if (role == KazitaRole.SUPERUSER) KazitaSampleData.SUPERUSER_STORE_ID else targetStore.id,
            activeMemberId = resolvedMember?.id ?: "",
            isCloudAuthenticated = false
        )
        sessionConnectedAtMs = System.currentTimeMillis()
        solicitudesBaselineLoaded = false
        storeSolicitudesBaselineStoreId = null
        publicOrdersBaselineStoreId = null
        lastKnownProductStocks.clear()
        _showSuperuserMasterPanel.value = (role == KazitaRole.SUPERUSER)
        _sessionUser.value = resolvedSession
        loadUserOnboardingAndChecklistPrefs(resolvedSession)
        syncNotificationSessionAndDispatchExpiry(resolvedSession, _stores.value)
    }

    /**
     * Evaluates email authorization purely against stores + members list.
     * Used both in real cloud sessions and unit tests.
     */
    fun resolveSessionForEmail(
        email: String,
        displayName: String,
        uid: String,
        isCloudAuthenticated: Boolean,
        forceSuperuser: Boolean = false
    ): KazitaSessionUser {
        val cleanEmail = normalizeGoogleEmail(email)
        val cleanInputDisplayName = sanitizeMemberDisplayName(displayName, fallback = cleanEmail.substringBefore("@"))
        if (forceSuperuser || cleanEmail == normalizeGoogleEmail(KazitaSampleData.SUPERUSER_EMAIL)) {
            val ownMember = _members.value.firstOrNull {
                it.storeId == KazitaSampleData.SUPERUSER_STORE_ID && normalizeGoogleEmail(it.email) == cleanEmail
            }
            val resolvedName = sanitizeMemberDisplayName(
                ownMember?.name.orEmpty(),
                fallback = cleanInputDisplayName.ifBlank { "Leo Elizondo" }
            ).ifBlank { "Leo Elizondo" }
            return KazitaSessionUser(
                email = cleanEmail,
                displayName = resolvedName,
                uid = uid,
                role = KazitaRole.SUPERUSER,
                activeStoreId = KazitaSampleData.SUPERUSER_STORE_ID,
                activeMemberId = ownMember?.id ?: "",
                isCloudAuthenticated = isCloudAuthenticated
            )
        }

        // Check Owner first (one store per owner rule)
        val ownerStore = _stores.value.firstOrNull {
            normalizeGoogleEmail(it.ownerEmail) == cleanEmail ||
                it.ownerEmails.any { e -> normalizeGoogleEmail(e) == cleanEmail }
        }
        if (ownerStore != null) {
            val member = _members.value.firstOrNull {
                it.storeId == ownerStore.id && normalizeGoogleEmail(it.email) == cleanEmail
            }
            val resolvedName = sanitizeMemberDisplayName(
                member?.name.orEmpty(),
                fallback = cleanInputDisplayName.ifBlank { sanitizeMemberDisplayName(ownerStore.ownerName, fallback = cleanEmail.substringBefore("@")) }
            )
            return KazitaSessionUser(
                email = cleanEmail,
                displayName = resolvedName,
                uid = uid,
                role = KazitaRole.OWNER,
                activeStoreId = ownerStore.id,
                activeMemberId = member?.id ?: "",
                isCloudAuthenticated = isCloudAuthenticated
            )
        }

        // Check Admin
        val adminStore = _stores.value.firstOrNull {
            it.adminEmails.any { e -> normalizeGoogleEmail(e) == cleanEmail }
        }
        if (adminStore != null) {
            val member = _members.value.firstOrNull {
                it.storeId == adminStore.id && normalizeGoogleEmail(it.email) == cleanEmail
            }
            val resolvedName = sanitizeMemberDisplayName(
                member?.name.orEmpty(),
                fallback = cleanInputDisplayName.ifBlank { cleanEmail.substringBefore("@") }
            )
            return KazitaSessionUser(
                email = cleanEmail,
                displayName = resolvedName,
                uid = uid,
                role = KazitaRole.ADMIN,
                activeStoreId = adminStore.id,
                activeMemberId = member?.id ?: "",
                isCloudAuthenticated = isCloudAuthenticated
            )
        }

        // Check Seller
        val sellerStore = _stores.value.firstOrNull {
            it.sellerEmails.any { e -> normalizeGoogleEmail(e) == cleanEmail } ||
                it.memberEmails.any { e -> normalizeGoogleEmail(e) == cleanEmail }
        }
        if (sellerStore != null) {
            val member = _members.value.firstOrNull {
                it.storeId == sellerStore.id && normalizeGoogleEmail(it.email) == cleanEmail
            }
            val resolvedName = sanitizeMemberDisplayName(
                member?.name.orEmpty(),
                fallback = cleanInputDisplayName.ifBlank { cleanEmail.substringBefore("@") }
            )
            return KazitaSessionUser(
                email = cleanEmail,
                displayName = resolvedName,
                uid = uid,
                role = KazitaRole.SELLER,
                activeStoreId = sellerStore.id,
                activeMemberId = member?.id ?: "",
                isCloudAuthenticated = isCloudAuthenticated
            )
        }

        // Check active member match fallback (when local-only) ensuring the store still exists
        val matchingMember = _members.value.firstOrNull { member ->
            member.active &&
                normalizeGoogleEmail(member.email) == cleanEmail &&
                _stores.value.any { s -> s.id == member.storeId }
        }
        if (matchingMember != null) {
            val role = when (matchingMember.role) {
                StoreMemberRole.OWNER -> KazitaRole.OWNER
                StoreMemberRole.ADMIN -> KazitaRole.ADMIN
                StoreMemberRole.SELLER -> KazitaRole.SELLER
            }
            val resolvedName = sanitizeMemberDisplayName(
                matchingMember.name,
                fallback = cleanInputDisplayName.ifBlank { cleanEmail.substringBefore("@") }
            )
            return KazitaSessionUser(
                email = cleanEmail,
                displayName = resolvedName,
                uid = uid,
                role = role,
                activeStoreId = matchingMember.storeId,
                activeMemberId = matchingMember.id,
                isCloudAuthenticated = isCloudAuthenticated
            )
        }

        // Unauthorized -> Phase 1 Pending Review
        val existingSol = _solicitudes.value.firstOrNull { normalizeGoogleEmail(it.correo) == cleanEmail }
        return KazitaSessionUser(
            email = cleanEmail,
            displayName = cleanInputDisplayName,
            uid = uid,
            role = KazitaRole.SELLER,
            activeStoreId = "",
            activeMemberId = "",
            isCloudAuthenticated = isCloudAuthenticated,
            isPendingAccessReview = existingSol?.status != SolicitudStatus.RECHAZADA,
            isRejectedAccess = existingSol?.status == SolicitudStatus.RECHAZADA
        )
    }

    fun signInLocalEmailForTesting(email: String, displayName: String = "", uid: String = "uid_local", codigoTienda: String = "") {
        val cleanEmail = normalizeGoogleEmail(email)
        val resolvedName = displayName.ifBlank { cleanEmail.substringBefore("@") }
        val resolved = resolveSessionForEmail(cleanEmail, resolvedName, uid, isCloudAuthenticated = false)
        if (!resolved.isPendingAccessReview && !resolved.isRejectedAccess && resolved.activeStoreId.isNotBlank()) {
            markMemberSolicitudesResolvedLocally(cleanEmail, resolved.activeStoreId)
            _mySolicitud.value = null
            _accessCheckNotice.value = null
        } else if (resolved.isPendingAccessReview && _solicitudes.value.none { normalizeGoogleEmail(it.correo) == cleanEmail }) {
            val now = System.currentTimeMillis()
            val cleanCode = codigoTienda.trim().uppercase()
            val matchedStore = if (cleanCode.isNotBlank()) {
                _stores.value.firstOrNull { it.active && it.effectiveStoreCode().equals(cleanCode, ignoreCase = true) }
            } else null
            val newSol = AccessSolicitud(
                id = "sol_$uid",
                correo = cleanEmail,
                nombre = resolvedName,
                uid = uid,
                codigoTienda = cleanCode,
                targetStoreId = matchedStore?.id ?: "",
                targetOwnerEmails = matchedStore?.resolvedOwnerEmails() ?: emptyList(),
                estado = SolicitudStatus.PENDIENTE.raw,
                fechaMs = now
            )
            _solicitudes.value = listOf(newSol) + _solicitudes.value
            _mySolicitud.value = newSol
            if (matchedStore == null) {
                val notice = SuperuserInboxNotice(
                    id = "req_${newSol.id}",
                    type = "NEW_REQUEST",
                    title = "Nueva solicitud de acceso en Kazita",
                    body = "${newSol.nombre} (${newSol.correo}) pidió acceso.",
                    relatedId = newSol.id,
                    relatedEmail = newSol.correo,
                    read = false,
                    createdAtMs = now
                )
                _superuserInbox.value = listOf(notice) + _superuserInbox.value
            }
            persistLocal()
        } else {
            _mySolicitud.value = _solicitudes.value.firstOrNull { it.correo.equals(cleanEmail, ignoreCase = true) }
        }
        sessionConnectedAtMs = System.currentTimeMillis()
        solicitudesBaselineLoaded = false
        storeSolicitudesBaselineStoreId = null
        publicOrdersBaselineStoreId = null
        lastKnownProductStocks.clear()
        _showSuperuserMasterPanel.value = (resolved.role == KazitaRole.SUPERUSER)
        _sessionUser.value = resolved
        onboardingSuppressedForProtoSession = false
        loadUserOnboardingAndChecklistPrefs(resolved)
        syncNotificationSessionAndDispatchExpiry(resolved, _stores.value)
    }

    fun trySilentCloudSignIn() {
        viewModelScope.launch {
            val firebaseUser = cloudRepo.attemptSilentGoogleSignIn() ?: return@launch
            attachCloudSession(
                uid = firebaseUser.uid,
                emailRaw = firebaseUser.email ?: "",
                displayName = firebaseUser.displayName ?: "Usuario Kazita"
            )
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            _cloudAuthLoading.value = true
            _cloudAuthMessage.value = null
            when (val res = cloudRepo.signInWithGoogleInteractive(activityContext)) {
                is CloudSignInResult.Success -> {
                    val email = normalizeGoogleEmail(res.firebaseUser.email.orEmpty())
                    val name = res.firebaseUser.displayName?.ifBlank { email.substringBefore("@") } ?: "Usuario"
                    attachCloudSession(res.firebaseUser.uid, email, name)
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

    private suspend fun attachCloudSession(uid: String, emailRaw: String, displayName: String) {
        val email = normalizeGoogleEmail(emailRaw)
        val isSuperuser = cloudRepo.isCurrentUserAuthorizedSuperuser()
        _clockTickMs.value = System.currentTimeMillis()

        // Fetch authoritative stores from Firestore first so an invited/approved user lands directly in their store
        val cloudStoresRes = cloudRepo.fetchAuthorizedStoresResult(isSuperuser, email)
        val cloudStores = cloudStoresRes.getOrElse { emptyList() }
        if (cloudStoresRes.isSuccess) {
            if (cloudStores.isNotEmpty() || !isSuperuser) {
                _stores.value = cloudStores
                persistLocal()
            }
        } else if (!isSuperuser) {
            _actionFeedback.value = "No se pudo consultar tus tiendas en Firestore. Revisá tu conexión e intentá de nuevo."
            _stores.value = _stores.value.filter {
                normalizeGoogleEmail(it.ownerEmail) == email ||
                    it.memberEmails.any { m -> normalizeGoogleEmail(m) == email }
            }
        }

        val resolved = resolveSessionForEmail(email, displayName, uid, isCloudAuthenticated = true, forceSuperuser = isSuperuser)
        if (!isSuperuser && (resolved.isPendingAccessReview || resolved.isRejectedAccess)) {
            _accessCheckNotice.value = getApplication<Application>().getString(
                R.string.access_email_not_found_message,
                email
            )
            val solRes = cloudRepo.ensureOrGetMySolicitud(email, displayName, uid)
            if (solRes.isSuccess) {
                val sol = solRes.getOrNull()
                _mySolicitud.value = sol
                _sessionUser.value = if (sol != null) {
                    resolved.copy(
                        isPendingAccessReview = sol.status != SolicitudStatus.RECHAZADA,
                        isRejectedAccess = sol.status == SolicitudStatus.RECHAZADA
                    )
                } else {
                    resolved
                }
            } else {
                _mySolicitud.value = null
                _sessionUser.value = resolved
                _actionFeedback.value = solRes.exceptionOrNull()?.message
                    ?: "No se pudo registrar tu solicitud en Firestore. Toca 'Verificar estado' para reintentar."
            }
        } else {
            _mySolicitud.value = null
            _accessCheckNotice.value = null
            _sessionUser.value = resolved
            if (!isSuperuser && resolved.activeStoreId.isNotBlank()) {
                markMemberSolicitudesResolvedLocally(email, resolved.activeStoreId)
            }
        }

        _superuserWhatsapp.value = cloudRepo.fetchSuperuserWhatsapp()

        val activeSession = _sessionUser.value
        _showSuperuserMasterPanel.value = isSuperuser
        sessionConnectedAtMs = System.currentTimeMillis()
        solicitudesBaselineLoaded = false
        storeSolicitudesBaselineStoreId = null
        publicOrdersBaselineStoreId = null
        lastKnownProductStocks.clear()
        onboardingSuppressedForProtoSession = false
        activeSession?.let { loadUserOnboardingAndChecklistPrefs(it) }
        syncNotificationSessionAndDispatchExpiry(activeSession, _stores.value)

        viewModelScope.launch {
            val matchedStore = _stores.value.firstOrNull { it.id == resolved.activeStoreId }
            val canSyncStoreAccess = resolved.activeStoreId.isNotBlank() &&
                !resolved.isPendingAccessReview &&
                !resolved.isRejectedAccess &&
                (isSuperuser || (matchedStore != null && !matchedStore.isPlanBlockedAt()))
            if (!isSuperuser && canSyncStoreAccess) {
                cloudRepo.resolveMyPendingSolicitudOnStoreEntry(
                    uid = uid,
                    email = email,
                    storeId = resolved.activeStoreId
                )
            }
            cloudRepo.syncUserAccessDoc(
                storeId = if (canSyncStoreAccess) resolved.activeStoreId else "",
                role = resolved.role,
                memberId = resolved.activeMemberId,
                active = canSyncStoreAccess
            )
            cloudRepo.registerFcmTokenAndTopics(
                isSuperuser = isSuperuser,
                activeStoreId = resolved.activeStoreId.takeIf { it.isNotBlank() }
            )
        }

        startCloudListeners(isSuperuser, email, uid, resolved.activeStoreId)
    }

    fun refreshAccessStatus(silent: Boolean = false) {
        val user = _sessionUser.value ?: return
        _clockTickMs.value = System.currentTimeMillis()
        if (!user.isCloudAuthenticated) {
            val refreshed = resolveSessionForEmail(user.email, user.displayName, user.uid, isCloudAuthenticated = false)
            _sessionUser.value = refreshed
            if (!refreshed.isPendingAccessReview && !refreshed.isRejectedAccess && refreshed.activeStoreId.isNotBlank()) {
                markMemberSolicitudesResolvedLocally(normalizeGoogleEmail(user.email), refreshed.activeStoreId)
                _mySolicitud.value = null
                _accessCheckNotice.value = null
                val storeObj = _stores.value.firstOrNull { it.id == refreshed.activeStoreId }
                _actionFeedback.value = when {
                    storeObj != null && (storeObj.isPaymentBlocked() || storeObj.isExpiredAt(_clockTickMs.value)) ->
                        getApplication<Application>().getString(R.string.store_payment_blocked_message)
                    storeObj != null && !storeObj.active ->
                        getApplication<Application>().getString(R.string.store_deactivated_message)
                    user.isPendingAccessReview || user.isRejectedAccess ->
                        "¡Acceso habilitado! Entraste a ${storeObj?.name ?: "tu tienda"} (${refreshed.role.label})."
                    else -> _actionFeedback.value
                }
            } else {
                _accessCheckNotice.value = getApplication<Application>().getString(
                    R.string.access_email_not_found_message,
                    normalizeGoogleEmail(user.email)
                )
                if (!silent) {
                    if (refreshed.isRejectedAccess) {
                        _actionFeedback.value = "Tu solicitud fue rechazada."
                    } else if (refreshed.isPendingAccessReview) {
                        _actionFeedback.value = getApplication<Application>().getString(
                            R.string.access_email_not_found_message,
                            normalizeGoogleEmail(user.email)
                        )
                    }
                }
            }
            return
        }
        if (_isCheckingAccessStatus.value) return
        viewModelScope.launch {
            _isCheckingAccessStatus.value = true
            try {
                val email = normalizeGoogleEmail(user.email)
                val isSuperuser = cloudRepo.isCurrentUserAuthorizedSuperuser()
                val cloudStoresRes = cloudRepo.fetchAuthorizedStoresResult(isSuperuser, email)
                if (cloudStoresRes.isFailure) {
                    if (!silent) {
                        _actionFeedback.value = "No se pudo consultar tus tiendas en Firestore. Revisá tu conexión."
                    }
                    return@launch
                }
                val cloudStores = cloudStoresRes.getOrElse { emptyList() }
                if (cloudStores.isNotEmpty() || !isSuperuser) {
                    _stores.value = cloudStores
                    persistLocal()
                }
                if (!silent) {
                    _superuserWhatsapp.value = cloudRepo.fetchSuperuserWhatsapp()
                }

                val nextResolved = resolveSessionForEmail(
                    email = email,
                    displayName = user.displayName,
                    uid = user.uid,
                    isCloudAuthenticated = true,
                    forceSuperuser = isSuperuser
                )
                if (!nextResolved.isPendingAccessReview && !nextResolved.isRejectedAccess) {
                    val matchedStore = cloudStores.firstOrNull { it.id == nextResolved.activeStoreId }
                    if (matchedStore != null && matchedStore.isPlanBlockedAt(_clockTickMs.value) && !isSuperuser) {
                        _sessionUser.value = nextResolved
                        _accessCheckNotice.value = null
                        if (!silent) {
                            _actionFeedback.value = if (matchedStore.isPaymentBlocked() || matchedStore.isExpiredAt(_clockTickMs.value)) {
                                getApplication<Application>().getString(R.string.store_payment_blocked_message)
                            } else {
                                getApplication<Application>().getString(R.string.store_deactivated_message)
                            }
                        }
                        return@launch
                    }
                    val cameFromWaitScreen = user.isPendingAccessReview || user.isRejectedAccess
                    attachCloudSession(user.uid, email, user.displayName)
                    if (cameFromWaitScreen) {
                        _actionFeedback.value = "¡Acceso habilitado! Entraste a ${matchedStore?.name ?: "tu tienda"} (${nextResolved.role.label})."
                    }
                    return@launch
                }

                _accessCheckNotice.value = getApplication<Application>().getString(
                    R.string.access_email_not_found_message,
                    email
                )

                val shouldCheckSolicitud = !silent || _mySolicitud.value == null
                if (!shouldCheckSolicitud) return@launch

                val mySolRes = cloudRepo.fetchMySolicitudOnce(user.uid, email)
                val remoteSol = mySolRes.getOrNull() ?: if (!silent && mySolRes.isSuccess) {
                    cloudRepo.ensureOrGetMySolicitud(email, user.displayName, user.uid).getOrNull()
                } else null
                if (remoteSol != null) {
                    _mySolicitud.value = remoteSol
                }
                val isRejected = remoteSol?.status == SolicitudStatus.RECHAZADA
                _sessionUser.value = nextResolved.copy(
                    isPendingAccessReview = !isRejected,
                    isRejectedAccess = isRejected
                )
                if (!silent) {
                    _actionFeedback.value = when {
                        mySolRes.isFailure && remoteSol == null ->
                            mySolRes.exceptionOrNull()?.message ?: "No se pudo consultar Firestore. Revisá tu conexión."
                        remoteSol == null ->
                            "No se encontró tu solicitud en Firestore. Toca nuevamente para reintentar."
                        remoteSol.status == SolicitudStatus.RECHAZADA ->
                            "Tu solicitud fue rechazada."
                        remoteSol.status == SolicitudStatus.APROBADA ->
                            "Tu solicitud figura aprobada, pero tu tienda aún no está disponible. Reintentá en unos segundos."
                        else ->
                            getApplication<Application>().getString(R.string.access_email_not_found_message, email)
                    }
                }
            } finally {
                _isCheckingAccessStatus.value = false
            }
        }
    }

    fun submitSolicitudStoreCode(codigoTienda: String) {
        val sol = _mySolicitud.value ?: return
        val user = _sessionUser.value ?: return
        val cleanCode = codigoTienda.trim().uppercase().take(40)
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateMySolicitudCode(sol.id, cleanCode, sol.nombre)
                if (res.isSuccess) {
                    val updated = res.getOrNull() ?: sol.copy(codigoTienda = cleanCode)
                    _mySolicitud.value = updated
                    _solicitudes.value = _solicitudes.value.map { if (it.id == sol.id) updated else it }
                    persistLocal()
                    _actionFeedback.value = if (updated.targetStoreId.isNotBlank()) {
                        "Código verificado. Tu solicitud fue enviada al dueño de la tienda."
                    } else {
                        "Solicitud actualizada para revisión general."
                    }
                } else {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Código de tienda no encontrado."
                }
            }
        } else {
            val matchedStore = if (cleanCode.isNotBlank()) {
                _stores.value.firstOrNull { it.active && it.effectiveStoreCode().equals(cleanCode, ignoreCase = true) }
            } else null
            if (cleanCode.isNotBlank() && matchedStore == null) {
                _actionFeedback.value = "Código de tienda \"$cleanCode\" no encontrado."
                return
            }
            val updated = sol.copy(
                codigoTienda = cleanCode,
                targetStoreId = matchedStore?.id ?: "",
                targetOwnerEmails = matchedStore?.resolvedOwnerEmails() ?: emptyList()
            )
            _mySolicitud.value = updated
            _solicitudes.value = _solicitudes.value.map { if (it.id == sol.id) updated else it }
            persistLocal()
            _actionFeedback.value = if (matchedStore != null) {
                "Solicitud dirigida al dueño de ${matchedStore.name}."
            } else {
                "Código de tienda actualizado en tu solicitud."
            }
        }
    }

    private fun startCloudListeners(isSuperuser: Boolean, email: String, uid: String, initialStoreId: String) {
        cloudListenersJob?.cancel()
        storeSubcollectionsJob?.cancel()
        observedSubcollectionKey = null
        if (!cloudRepo.isFirebaseAvailable() || cloudRepo.currentFirebaseUser() == null) return

        cloudListenersJob = viewModelScope.launch {
            // 0. Enlace público remoto (app_config) sin recompilar la app (snapshot inicial evita fetch duplicado)
            launch {
                cloudRepo.observePublicBaseUrl()
                    .catch { }
                    .collect { remote ->
                        KazitaSampleData.updateRemoteHostingBaseUrl(remote)
                        _publicBaseUrl.value = KazitaSampleData.effectiveHostingBaseUrl()
                    }
            }

            // 0b. Contacto global de soporte + vista previa pública de cobro (app_config/contact)
            launch {
                cloudRepo.observeAppContactConfig()
                    .catch { }
                    .collect { cfg ->
                        _superuserWhatsapp.value = cfg.superuserWhatsapp
                        _publicContactPaymentAlias.value = cfg.paymentAlias
                        _publicContactPaymentLink.value = cfg.paymentLink
                    }
            }

            // 0c. Datos del emisor (app_config/issuer)
            launch {
                cloudRepo.fetchIssuerConfig().onSuccess { issuer ->
                    _issuerConfig.value = issuer
                    localStore.saveIssuerConfig(issuer)
                }
            }

            // 1. App announcements (Phase 4) + team notifications for everyone (plan Spark: en vivo sin Cloud Functions)
            launch {
                cloudRepo.observeTeamNotificationsForUser(email, isSuperuser)
                    .catch { }
                    .collect { list ->
                        _teamNotifications.value = list
                        val localRead = _localReadTeamNotifIds.value
                        list.filter { !it.read && it.id !in localRead }.forEach { notif ->
                            KazitaNotificationHelper.showTeamNotification(
                                context = getApplication(),
                                localStore = localStore,
                                notifId = notif.id,
                                title = notif.title,
                                body = notif.body
                            )
                        }
                    }
            }
            launch {
                cloudRepo.observeAnnouncements()
                    .catch { }
                    .collect { list ->
                        _announcements.value = list
                        persistLocal()
                    }
            }

            // 2. Superuser-only inbox, solicitudes, and platform audit logs
            if (isSuperuser) {
                launch {
                    cloudRepo.observeAllHierarchyRequests()
                        .catch { }
                        .collect { list -> _hierarchyRequests.value = list }
                }
                launch {
                    cloudRepo.observeAllSolicitudes()
                        .catch { }
                        .collect { list ->
                            solicitudesBaselineLoaded = true
                            _solicitudes.value = list
                            persistLocal()
                            KazitaNotificationHelper.dispatchNewSolicitudesNotifications(
                                context = getApplication(),
                                localStore = localStore,
                                solicitudes = list
                            )
                        }
                }
                launch {
                    cloudRepo.observeSuperuserInbox()
                        .catch { }
                        .collect { list ->
                            _superuserInbox.value = list
                            persistLocal()
                        }
                }
                launch {
                    cloudRepo.observePlatformAuditLogs()
                        .catch { }
                        .collect { list ->
                            _platformAuditLogs.value = list
                        }
                }
                launch {
                    cloudRepo.cleanupLegacyStoreFieldsAsSuperuser()
                }
                // Cargas puntuales (1 lectura c/u, sin listeners) para Superusuario Pro: notas, planes y plantillas
                launch {
                    cloudRepo.fetchAllPlatformStoreNotesOnce().onSuccess { notesMap ->
                        _storeNotesByStore.value = notesMap
                        localStore.saveSuperuserStoreNotesMap(notesMap)
                    }
                }
                launch {
                    cloudRepo.fetchAppPlans().onSuccess { loadedPlans ->
                        _storePlans.value = loadedPlans
                        localStore.saveSuperuserPlans(loadedPlans)
                    }
                }
                launch {
                    cloudRepo.fetchMessageTemplates().onSuccess { loadedTemplates ->
                        _messageTemplates.value = loadedTemplates
                        localStore.saveSuperuserMessageTemplates(loadedTemplates)
                    }
                }
                launch {
                    cloudRepo.fetchPaymentInfoConfig().onSuccess { loadedPaymentInfo ->
                        _paymentInfoConfig.value = loadedPaymentInfo
                        localStore.savePaymentInfoConfig(loadedPaymentInfo)
                    }
                }
            } else {
                // Non-superuser observes their own solicitud so approval unlocks immediately
                launch {
                    cloudRepo.observeMySolicitud(email)
                        .catch { }
                        .collect { sol ->
                            _mySolicitud.value = sol
                            val cur = _sessionUser.value
                            if (cur != null && (cur.isPendingAccessReview || cur.isRejectedAccess) && sol != null) {
                                if (sol.status == SolicitudStatus.RECHAZADA) {
                                    _sessionUser.value = cur.copy(isPendingAccessReview = false, isRejectedAccess = true)
                                } else if (sol.status == SolicitudStatus.PENDIENTE) {
                                    _sessionUser.value = cur.copy(isPendingAccessReview = true, isRejectedAccess = false)
                                } else if (sol.status == SolicitudStatus.APROBADA && !_isCheckingAccessStatus.value) {
                                    refreshAccessStatus()
                                }
                            }
                        }
                }
                // Store owners observe solicitudes directed to their store code
                launch {
                    cloudRepo.observeStoreTargetedSolicitudes(email)
                        .catch { }
                        .collect { list ->
                            val curStoreId = _sessionUser.value?.activeStoreId
                            val hadBaseline = curStoreId != null && storeSolicitudesBaselineStoreId == curStoreId
                            if (!curStoreId.isNullOrBlank()) {
                                storeSolicitudesBaselineStoreId = curStoreId
                            }
                            _storeTargetedSolicitudes.value = list
                            list.filter {
                                it.status == SolicitudStatus.PENDIENTE &&
                                    (hadBaseline || it.fechaMs >= sessionConnectedAtMs - 120_000L)
                            }.forEach { sol ->
                                KazitaNotificationHelper.showNewSolicitudNotification(
                                    context = getApplication(),
                                    localStore = localStore,
                                    solicitudId = sol.id,
                                    applicantName = sol.nombre,
                                    applicantEmail = sol.correo
                                )
                            }
                        }
                }
            }

            // 3. Authorized stores listener
            launch {
                cloudRepo.observeStoresForSession(isSuperuser, email)
                    .catch { }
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
                                val nextUser = resolveSessionForEmail(
                                    email = email,
                                    displayName = currentUser.displayName,
                                    uid = uid,
                                    isCloudAuthenticated = true
                                )
                                val promotedFromWait = (currentUser.isPendingAccessReview || currentUser.isRejectedAccess) &&
                                    !nextUser.isPendingAccessReview &&
                                    !nextUser.isRejectedAccess &&
                                    nextUser.activeStoreId.isNotBlank()
                                if (nextUser != currentUser) {
                                    _sessionUser.value = nextUser
                                }
                                if (promotedFromWait && !isSuperuser) {
                                    _mySolicitud.value = null
                                    _accessCheckNotice.value = null
                                    markMemberSolicitudesResolvedLocally(email, nextUser.activeStoreId)
                                    val storeObj = cloudStores.firstOrNull { it.id == nextUser.activeStoreId }
                                    _actionFeedback.value = "¡Acceso habilitado! Entraste a ${storeObj?.name ?: "tu tienda"} (${nextUser.role.label})."
                                    launch {
                                        cloudRepo.resolveMyPendingSolicitudOnStoreEntry(
                                            uid = uid,
                                            email = email,
                                            storeId = nextUser.activeStoreId
                                        )
                                        val canSync = storeObj != null && !storeObj.isPlanBlockedAt()
                                        cloudRepo.syncUserAccessDoc(
                                            storeId = if (canSync) nextUser.activeStoreId else "",
                                            role = nextUser.role,
                                            memberId = nextUser.activeMemberId,
                                            active = canSync
                                        )
                                    }
                                }
                                syncNotificationSessionAndDispatchExpiry(nextUser, cloudStores)
                                if (nextUser.activeStoreId.isNotBlank() &&
                                    !nextUser.isPendingAccessReview &&
                                    !nextUser.isRejectedAccess &&
                                    (!isSuperuser || !_showSuperuserMasterPanel.value)
                                ) {
                                    val storeObj = cloudStores.firstOrNull { it.id == nextUser.activeStoreId }
                                    if (storeObj != null && !storeObj.isPlanBlockedAt()) {
                                        ensureStoreSubcollectionListeners(
                                            storeId = nextUser.activeStoreId,
                                            isSellerOnly = nextUser.role == KazitaRole.SELLER,
                                            email = email
                                        )
                                    }
                                }
                            }
                        }
                    }
            }

            if (initialStoreId.isNotBlank() && (!isSuperuser || !_showSuperuserMasterPanel.value)) {
                val cur = _sessionUser.value
                val storeObj = _stores.value.firstOrNull { it.id == initialStoreId }
                if (cur != null && storeObj != null && !storeObj.isPlanBlockedAt()) {
                    ensureStoreSubcollectionListeners(
                        storeId = initialStoreId,
                        isSellerOnly = cur.role == KazitaRole.SELLER,
                        email = email
                    )
                }
            }
        }
    }

    private suspend fun seedSuperuserOwnStoreToCloud() {
        val ownStore = KazitaSampleData.initialStores().firstOrNull { it.id == KazitaSampleData.SUPERUSER_STORE_ID }
            ?: return
        val res = cloudRepo.createStoreWithClaim(ownStore)
        if (res.isSuccess) {
            val ownMembers = KazitaSampleData.initialMembers().filter { it.storeId == ownStore.id }
            val ownProducts = KazitaSampleData.initialProducts().filter { it.storeId == ownStore.id }
            ownMembers.forEach { member ->
                cloudRepo.saveMember(ownStore.id, member, isNew = true)
            }
            ownProducts.forEach { product ->
                cloudRepo.saveProduct(ownStore.id, product, isNew = true)
            }
            KazitaSampleData.initialPreOrders().filter { it.storeId == ownStore.id }.forEach { preOrder ->
                cloudRepo.savePreOrder(ownStore.id, preOrder, isNew = true)
            }
            KazitaSampleData.initialClients().filter { it.storeId == ownStore.id }.forEach { client ->
                cloudRepo.saveClient(ownStore.id, client, isNew = true)
            }
            cloudRepo.publishPublicCatalogSnapshot(ownStore, ownMembers, ownProducts)
        }
    }

    private fun ensureStoreSubcollectionListeners(storeId: String, isSellerOnly: Boolean, email: String) {
        val key = "$storeId|$isSellerOnly|$email"
        if (observedSubcollectionKey == key && storeSubcollectionsJob?.isActive == true) return
        observedSubcollectionKey = key
        storeSubcollectionsJob?.cancel()
        storeSubcollectionsJob = viewModelScope.launch {
            launch {
                val res = cloudRepo.fetchPublicCatalogSnapshot(storeId)
                if (res.isSuccess) {
                    _publishedCatalogSnapshot.value = res.getOrNull()
                }
            }
            launch {
                val currentUser = _sessionUser.value ?: return@launch
                if (currentUser.isCloudAuthenticated && currentUser.uid.isNotBlank()) {
                    val todayKey = formatDayKey()
                    if (userPrefsStore.shouldRecordDailyTelemetry(currentUser.uid, storeId, todayKey)) {
                        val (vCode, vName) = installedVersionOverrideForTesting
                            ?: (BuildConfig.VERSION_CODE to BuildConfig.VERSION_NAME)
                        val hbRes = cloudRepo.recordMemberDailyHeartbeat(storeId, currentUser.uid, vCode, vName)
                        if (hbRes.isSuccess) {
                            userPrefsStore.markDailyTelemetryRecorded(currentUser.uid, storeId, todayKey)
                        }
                    }
                    if (!isSellerOnly && (currentUser.role == KazitaRole.OWNER || currentUser.role == KazitaRole.ADMIN || currentUser.role == KazitaRole.SUPERUSER)) {
                        val cachedStats = _storeStatsByStore.value[storeId]
                        val stats = cachedStats ?: cloudRepo.fetchStoreStatsSummary(storeId).getOrNull()?.also { fetched ->
                            val nextMap = _storeStatsByStore.value + (storeId to fetched)
                            _storeStatsByStore.value = nextMap
                            localStore.saveSuperuserStoreStatsMap(nextMap)
                        }
                        val staleKeys = stats?.staleDayKeys(STORE_STATS_RETENTION_DAYS).orEmpty()
                        if (staleKeys.isNotEmpty()) {
                            val pruneRes = cloudRepo.pruneStaleStoreStatsDays(storeId, staleKeys)
                            if (pruneRes.isSuccess && stats != null) {
                                val pruned = stats.copy(days = stats.days - staleKeys.toSet())
                                val nextMap = _storeStatsByStore.value + (storeId to pruned)
                                _storeStatsByStore.value = nextMap
                                localStore.saveSuperuserStoreStatsMap(nextMap)
                            }
                        }
                        maybeRunDailyTrashCleanup(storeId)
                    }
                }
            }
            launch {
                cloudRepo.observeProducts(storeId, isSellerOnly)
                    .catch { }
                    .collect { items ->
                        val currentUser = _sessionUser.value
                        if (!isSellerOnly && currentUser != null && currentUser.role.isStoreManager) {
                            items.filter { !it.deleted }.forEach { prod ->
                                val prevStock = lastKnownProductStocks[prod.id]
                                handleStockAlertTransition(currentUser, prod, prevStock)
                                lastKnownProductStocks[prod.id] = prod.stock
                            }
                        }
                        _products.value = _products.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                    }
            }
            launch {
                cloudRepo.observeMembers(storeId, isSellerOnly, email)
                    .catch { }
                    .collect { items ->
                        val cleanEmail = normalizeGoogleEmail(email)
                        val currentUser = _sessionUser.value
                        val activeStoreObj = _stores.value.firstOrNull { it.id == storeId }
                        val seedKey = "$storeId|$cleanEmail"
                        if (currentUser != null &&
                            currentUser.isCloudAuthenticated &&
                            activeStoreObj != null &&
                            !activeStoreObj.isPlanBlockedAt() &&
                            items.none { normalizeGoogleEmail(it.email) == cleanEmail } &&
                            seedKey !in autoSeededMemberKeys
                        ) {
                            autoSeededMemberKeys.add(seedKey)
                            val memberRole = when {
                                normalizeGoogleEmail(activeStoreObj.ownerEmail) == cleanEmail ||
                                    activeStoreObj.ownerEmails.any { normalizeGoogleEmail(it) == cleanEmail } -> StoreMemberRole.OWNER
                                activeStoreObj.adminEmails.any { normalizeGoogleEmail(it) == cleanEmail } -> StoreMemberRole.ADMIN
                                activeStoreObj.sellerEmails.any { normalizeGoogleEmail(it) == cleanEmail } -> StoreMemberRole.SELLER
                                else -> null
                            }
                            if (memberRole != null) {
                                val rawName = sanitizeMemberDisplayName(currentUser.displayName, fallback = cleanEmail.substringBefore("@"))
                                val safeName = (if (rawName.length >= 2) rawName else "$rawName Kz").take(60)
                                val sellerCode = generateRandomCode(7)
                                val safeUidSuffix = currentUser.uid.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(24)
                                val ownMember = StoreMember(
                                    id = "mem_${safeUidSuffix.ifBlank { UUID.randomUUID().toString().take(8) }}",
                                    storeId = storeId,
                                    uid = currentUser.uid,
                                    name = safeName,
                                    email = cleanEmail,
                                    roleRaw = memberRole.name,
                                    whatsappPhone = "",
                                    sellerCode = sellerCode,
                                    catalogCode = sellerCode,
                                    active = true
                                )
                                launch {
                                    cloudRepo.saveMember(storeId, ownMember, isNew = true)
                                }
                            }
                        }
                        if (currentUser != null &&
                            currentUser.isCloudAuthenticated &&
                            currentUser.uid.isNotBlank() &&
                            activeStoreObj != null &&
                            !activeStoreObj.isPlanBlockedAt()
                        ) {
                            val ownUnlinked = items.firstOrNull {
                                normalizeGoogleEmail(it.email) == cleanEmail && it.uid.isBlank()
                            }
                            if (ownUnlinked != null) {
                                val linkKey = "claim|$storeId|${ownUnlinked.id}|${currentUser.uid}"
                                if (linkKey !in autoSeededMemberKeys) {
                                    autoSeededMemberKeys.add(linkKey)
                                    launch {
                                        cloudRepo.claimOwnMemberUid(storeId, ownUnlinked.id)
                                    }
                                }
                            }
                        }
                        _members.value = _members.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                        if (currentUser != null && currentUser.isCloudAuthenticated && currentUser.role != KazitaRole.SUPERUSER) {
                            val nextUser = resolveSessionForEmail(email, currentUser.displayName, currentUser.uid, true)
                            if (nextUser != currentUser) {
                                _sessionUser.value = nextUser
                            }
                        }
                    }
            }
            launch {
                cloudRepo.observeSales(storeId, isSellerOnly, email)
                    .catch { }
                    .collect { items ->
                        _sales.value = _sales.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                    }
            }
            launch {
                cloudRepo.observePreOrders(storeId, isSellerOnly, email)
                    .catch { }
                    .collect { items ->
                        _preOrders.value = _preOrders.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                    }
            }
            launch {
                cloudRepo.observeClients(storeId, isSellerOnly, email)
                    .catch { }
                    .collect { items ->
                        _clients.value = _clients.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                    }
            }
            launch {
                cloudRepo.observeDiscountCodes(storeId)
                    .catch { }
                    .collect { items ->
                        _discountCodes.value = _discountCodes.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                    }
            }
            launch {
                cloudRepo.observePromotions(storeId)
                    .catch { }
                    .collect { items ->
                        _promotions.value = _promotions.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                    }
            }
            launch {
                cloudRepo.observeReturns(storeId, isSellerOnly, email)
                    .catch { }
                    .collect { items ->
                        _returns.value = _returns.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                    }
            }
            launch {
                cloudRepo.observeCommissionPayouts(storeId, isSellerOnly, email)
                    .catch { }
                    .collect { items ->
                        _commissionPayouts.value = _commissionPayouts.value.filterNot { it.storeId == storeId } + items
                        persistLocal()
                    }
            }
            launch {
                cloudRepo.observePosterSettings(storeId)
                    .catch { }
                    .collect { settings ->
                        _activeStorePosterSettings.value = settings.sanitized(storeId)
                        runCatching { userPrefsStore.savePosterSettings(storeId, settings) }
                    }
            }
            launch {
                cloudRepo.observeBrandingSettings(storeId)
                    .catch { }
                    .collect { branding ->
                        if (branding != null) {
                            val clean = branding.copy(storeId = storeId).normalized()
                            _activeStoreBranding.value = clean
                            _hasSavedBrandingForActiveStore.value = true
                            runCatching { userPrefsStore.saveBrandingSettings(storeId, clean) }
                        } else {
                            val local = runCatching { userPrefsStore.loadBrandingSettings(storeId) }.getOrNull()
                            if (local != null) {
                                _activeStoreBranding.value = local.copy(storeId = storeId).normalized()
                                _hasSavedBrandingForActiveStore.value = true
                            } else {
                                val storeObj = _stores.value.firstOrNull { it.id == storeId }
                                val migrated = StoreBrandingConfig.migrateFromLegacySocialPrefs(
                                    storeId = storeId,
                                    legacy = _socialPostPrefs.value,
                                    hasCustomStoreLogo = !storeObj?.customLogoUri.isNullOrBlank()
                                )
                                _activeStoreBranding.value = migrated
                                _hasSavedBrandingForActiveStore.value = false
                            }
                        }
                    }
            }
            launch {
                val localPay = runCatching { userPrefsStore.loadStorePaymentInfo(storeId) }.getOrNull()
                if (localPay != null) _activeStorePaymentInfo.value = localPay
                cloudRepo.observeStorePaymentInfo(storeId)
                    .catch { }
                    .collect { info ->
                        if (info != null) {
                            val clean = info.copy(storeId = storeId).normalized()
                            _activeStorePaymentInfo.value = clean
                            runCatching { userPrefsStore.saveStorePaymentInfo(storeId, clean) }
                        }
                    }
            }
            launch {
                val localPm = runCatching { userPrefsStore.loadPaymentMethodsSettings(storeId) }.getOrNull()
                _activeStorePaymentMethodsSettings.value = localPm?.copy(storeId = storeId)
                    ?: com.example.data.model.PaymentMethodsSettings(storeId = storeId)
                cloudRepo.observePaymentMethodsSettings(storeId)
                    .catch { }
                    .collect { settings ->
                        if (settings != null) {
                            val clean = settings.copy(storeId = storeId)
                            _activeStorePaymentMethodsSettings.value = clean
                            runCatching { userPrefsStore.savePaymentMethodsSettings(storeId, clean) }
                        }
                    }
            }
            launch {
                val localCards = runCatching { userPrefsStore.loadGiftCards(storeId) }.getOrDefault(emptyList())
                if (localCards.isNotEmpty()) {
                    _giftCards.value = _giftCards.value.filterNot { it.storeId == storeId } + localCards
                }
                cloudRepo.observeGiftCards(storeId)
                    .catch { }
                    .collect { list ->
                        _giftCards.value = _giftCards.value.filterNot { it.storeId == storeId } + list
                        runCatching { userPrefsStore.saveGiftCards(storeId, list) }
                    }
            }
            launch {
                cloudRepo.observeWaitlist(storeId, isSellerOnly, email)
                    .catch { }
                    .collect { items ->
                        _waitlistEntries.value = _waitlistEntries.value.filterNot { it.storeId == storeId } + items
                    }
            }
            launch {
                cloudRepo.observePublicProfile(storeId)
                    .catch { }
                    .collect { profile ->
                        _publicProfile.value = profile?.sanitized(storeId)
                    }
            }
            if (_sessionUser.value?.role == KazitaRole.SUPERUSER) {
                launch {
                    cloudRepo.observeStoreAuditLogs(storeId)
                        .catch { }
                        .collect { items ->
                            _auditLogs.value = _auditLogs.value.filterNot { it.storeId == storeId } + items
                            persistLocal()
                        }
                }
            }
            if (!isSellerOnly) {
                launch {
                    cloudRepo.observePublicCatalogOrders(storeId)
                        .catch { }
                        .collect { items ->
                            val hadBaseline = publicOrdersBaselineStoreId == storeId
                            publicOrdersBaselineStoreId = storeId
                            _publicCatalogOrders.value = _publicCatalogOrders.value.filterNot { it.storeId == storeId } + items
                            val importedIds = _preOrders.value.filter { it.storeId == storeId }.map { it.id }.toSet()
                            items.filter {
                                "po_pub_${it.id}" !in importedIds &&
                                    (hadBaseline || it.createdAtMs >= sessionConnectedAtMs - 120_000L)
                            }.forEach { order ->
                                KazitaNotificationHelper.showNewPreOrderNotification(
                                    context = getApplication(),
                                    localStore = localStore,
                                    orderId = order.id,
                                    customerName = order.customerName,
                                    productName = order.productName,
                                    quantity = order.quantity
                                )
                            }
                        }
                }
                launch {
                    cloudRepo.observeExpenses(storeId)
                        .catch { }
                        .collect { items ->
                            _expenses.value = _expenses.value.filterNot { it.storeId == storeId } + items
                            persistLocal()
                        }
                }
                launch {
                    cloudRepo.observeCashMovements(storeId)
                        .catch { }
                        .collect { items ->
                            _cashMovements.value = _cashMovements.value.filterNot { it.storeId == storeId } + items
                            persistLocal()
                        }
                }
                launch {
                    cloudRepo.observeCashSessions(storeId)
                        .catch { }
                        .collect { items ->
                            _cashSessions.value = _cashSessions.value.filterNot { it.storeId == storeId } + items
                            persistLocal()
                        }
                }
                if (storeId !in migratedStoreIds) {
                    migratedStoreIds.add(storeId)
                    launch {
                        cloudRepo.cleanupLegacyStoreFieldsForStore(storeId)
                        val storeObj = _stores.value.firstOrNull { it.id == storeId }
                        val storeMembers = _members.value.filter { it.storeId == storeId }
                        if (storeObj != null) {
                            cloudRepo.migrateProductsPrivateAndPublicCatalog(storeId, storeObj, storeMembers)
                        }
                    }
                }
            }
        }
    }

    fun markTeamNotificationRead(notifId: String) {
        val notif = _teamNotifications.value.firstOrNull { it.id == notifId }
        localStore.markTeamNotificationReadLocally(notifId)
        _localReadTeamNotifIds.value = _localReadTeamNotifIds.value + notifId
        _teamNotifications.value = _teamNotifications.value.map {
            if (it.id == notifId) it.copy(read = true) else it
        }
        val user = _sessionUser.value ?: return
        if (!user.isCloudAuthenticated || notif == null) return
        val canUpdateRemote = user.role == KazitaRole.SUPERUSER ||
            notif.targetEmail.equals(user.email, ignoreCase = true) ||
            notif.senderUid == user.uid
        if (canUpdateRemote) {
            viewModelScope.launch {
                cloudRepo.markTeamNotificationRead(notifId)
            }
        }
    }

    private fun syncNotificationSessionAndDispatchExpiry(
        user: KazitaSessionUser?,
        stores: List<StoreSummary> = _stores.value
    ) {
        if (user == null || user.isPendingAccessReview || user.isRejectedAccess) return
        localStore.saveLastNotificationSession(
            email = user.email,
            roleName = user.role.name,
            activeStoreId = user.activeStoreId,
            isCloud = user.isCloudAuthenticated
        )
        if (user.role == KazitaRole.SELLER) return
        val warnings = KazitaNotificationHelper.collectExpiryWarningsForSession(
            stores = stores,
            role = user.role,
            activeStoreId = user.activeStoreId,
            nowMs = _clockTickMs.value
        )
        if (warnings.isNotEmpty()) {
            KazitaNotificationHelper.dispatchExpiryWarnings(
                context = getApplication(),
                localStore = localStore,
                warnings = warnings,
                isSuperuser = user.role == KazitaRole.SUPERUSER
            )
        }
    }

    private fun handleStockAlertTransition(
        user: KazitaSessionUser?,
        updatedProd: KazitaProduct,
        previousStock: Int?
    ) {
        if (user == null || !user.role.isStoreManager) return
        val storeId = updatedProd.storeId
        if (updatedProd.stock > updatedProd.minStock) {
            localStore.clearDismissedLowStockForProduct(user.email, storeId, updatedProd.id)
            localStore.clearLowStockNotificationHistory(storeId, updatedProd.id)
            KazitaNotificationHelper.cancelLowStockNotification(getApplication(), storeId, updatedProd.id)
            _dismissedLowStockVersion.value += 1
            return
        }
        if (previousStock == null) return

        if (updatedProd.isOutOfStock && previousStock > 0) {
            KazitaNotificationHelper.showLowStockNotification(
                context = getApplication(),
                localStore = localStore,
                storeId = storeId,
                productId = updatedProd.id,
                productName = updatedProd.name,
                stock = updatedProd.stock,
                minStock = updatedProd.minStock
            )
            return
        }

        if (updatedProd.isLowStock) {
            val dismissedAt = localStore.loadDismissedLowStockMap(user.email, storeId)[updatedProd.id]
            val crossedIntoLow = previousStock > updatedProd.minStock
            val droppedWhileDismissed = dismissedAt != null && updatedProd.stock < dismissedAt
            val canNotifyGivenDismiss = dismissedAt == null || updatedProd.stock < dismissedAt
            if (canNotifyGivenDismiss && (crossedIntoLow || droppedWhileDismissed)) {
                KazitaNotificationHelper.showLowStockNotification(
                    context = getApplication(),
                    localStore = localStore,
                    storeId = storeId,
                    productId = updatedProd.id,
                    productName = updatedProd.name,
                    stock = updatedProd.stock,
                    minStock = updatedProd.minStock
                )
            }
        }
    }

    fun logout() {
        cloudListenersJob?.cancel()
        storeSubcollectionsJob?.cancel()
        observedSubcollectionKey = null
        autoSeededMemberKeys.clear()
        migratedStoreIds.clear()
        solicitudesBaselineLoaded = false
        storeSolicitudesBaselineStoreId = null
        publicOrdersBaselineStoreId = null
        lastKnownProductStocks.clear()
        localStore.saveLastNotificationSession("", "", "", false)
        KazitaExpiryCheckWorker.cancel(getApplication())
        val wasCloud = _sessionUser.value?.isCloudAuthenticated == true
        _sessionUser.value = null
        _mySolicitud.value = null
        _storeTargetedSolicitudes.value = emptyList()
        _publicCatalogOrders.value = emptyList()
        _superuserWhatsapp.value = ""
        _requestedSuperuserTabIndex.value = null
        _isCheckingAccessStatus.value = false
        _showSuperuserMasterPanel.value = false
        _showOnboardingTour.value = false
        _whatsNewSheetPresentation.value = null
        _whatsNewPreviewPresentation.value = null
        _announcementPreview.value = null
        _dismissedAnnouncementKeys.value = emptySet()
        _startScreenOption.value = StartScreenOption.AUTO
        _keepDrawerVisible.value = false
        _checklistDismissed.value = false
        _catalogPublishedLocally.value = false
        _catalogSharedLocally.value = false
        _closingRangeSales.value = emptyList()
        _closingRangeExpenses.value = emptyList()
        _pendingEditSaleCart.value = null
        _pendingWhatsappOrderText.value = null
        _waitlistEntries.value = emptyList()
        _restockWaitlistAlert.value = null
        _publicProfile.value = null
        onboardingSuppressedForProtoSession = false
        _storeDeletionState.value = StoreDeletionState.Idle
        if (wasCloud) {
            viewModelScope.launch {
                cloudRepo.signOutCloud()
            }
        }
    }

    // ==================== SUPERUSER MASTER PANEL (PHASES 1, 2, 4) ====================

    fun openSuperuserOwnStore() {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER) return
        _showSuperuserMasterPanel.value = false
        val nextUser = user.copy(activeStoreId = KazitaSampleData.SUPERUSER_STORE_ID)
        _sessionUser.value = nextUser
        if (user.isCloudAuthenticated) {
            ensureStoreSubcollectionListeners(KazitaSampleData.SUPERUSER_STORE_ID, isSellerOnly = false, email = user.email)
        }
    }

    fun backToSuperuserMasterPanel() {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER) return
        _showSuperuserMasterPanel.value = true
    }

    fun openSuperuserSolicitudesInbox() {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER) return
        _showSuperuserMasterPanel.value = true
        _requestedSuperuserTabIndex.value = 2
    }

    fun requestSuperuserTab(tabIndex: Int) {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER) return
        _showSuperuserMasterPanel.value = true
        _requestedSuperuserTabIndex.value = tabIndex
    }

    fun consumeRequestedSuperuserTab() {
        _requestedSuperuserTabIndex.value = null
    }

    fun markInboxNoticeRead(noticeId: String) {
        if (noticeId.startsWith(SYNTHETIC_INBOX_PREFIX)) {
            // Aviso sintético sin `superuser_inbox`: no hay doc Firestore que actualizar.
            _syntheticInboxReadIds.value = _syntheticInboxReadIds.value + noticeId
            return
        }
        _superuserInbox.value = _superuserInbox.value.map {
            if (it.id == noticeId) it.copy(read = true) else it
        }
        persistLocal()
        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch { cloudRepo.markInboxNoticeRead(noticeId) }
        }
    }

    private fun syntheticNoticeId(solicitudId: String): String = SYNTHETIC_INBOX_PREFIX + solicitudId

    private fun buildSolicitudNoticeBody(nombre: String, correo: String, codigoTienda: String, targetStoreId: String): String {
        val cleanEmail = correo.trim().lowercase()
        val cleanName = nombre.trim().ifBlank { cleanEmail.substringBefore("@") }
        val code = codigoTienda.trim()
        return when {
            targetStoreId.isNotBlank() -> "$cleanName ($cleanEmail) pidió acceso para la tienda $targetStoreId${if (code.isNotBlank()) " con código \"$code\"" else ""}."
            code.isNotBlank() -> "$cleanName ($cleanEmail) pidió acceso con código \"$code\"."
            else -> "$cleanName ($cleanEmail) pidió acceso para abrir tienda."
        }
    }

    private companion object {
        const val SYNTHETIC_INBOX_PREFIX = "no_pay_request_"
    }

    private fun emailOwnsAnotherStoreLocally(email: String, excludeStoreId: String = ""): Boolean {
        val clean = normalizeGoogleEmail(email)
        return _stores.value.any {
            it.id != excludeStoreId &&
                (normalizeGoogleEmail(it.ownerEmail) == clean ||
                    it.ownerEmails.any { o -> normalizeGoogleEmail(o) == clean })
        }
    }

    fun dismissSolicitudRetryState() {
        _solicitudRetryState.value = SolicitudActionRetryState.Idle
    }

    fun approveSolicitud(
        solicitud: AccessSolicitud,
        storeName: String,
        maxOwners: Int,
        maxAdmins: Int,
        maxSellers: Int,
        usageDays: Int
    ): Boolean {
        val cleanName = storeName.trim()
        val cleanEmail = normalizeGoogleEmail(solicitud.correo)
        if (cleanName.length < 2 || !cleanEmail.contains("@")) {
            _actionFeedback.value = "Nombre de tienda inválido."
            return false
        }
        val currentRetry = _solicitudRetryState.value
        if (currentRetry is SolicitudActionRetryState.ApprovalStep2Failed &&
            currentRetry.solicitud.id == solicitud.id
        ) {
            retryPendingSolicitudAction()
            return true
        }
        if (emailOwnsAnotherStoreLocally(cleanEmail)) {
            _actionFeedback.value = "$cleanEmail ya es dueño de otra tienda. Un dueño solo pertenece a una tienda."
            return false
        }

        val now = System.currentTimeMillis()
        val storeId = "store_${UUID.randomUUID().toString().take(8)}"
        val expiresAt = if (usageDays > 0) now + usageDays.toLong() * 86_400_000L else 0L
        val ownerName = sanitizeMemberDisplayName(solicitud.nombre, fallback = cleanEmail.substringBefore("@"))

        val newStore = StoreSummary(
            id = storeId,
            name = cleanName,
            storeCode = generateRandomCode(6),
            ownerEmail = cleanEmail,
            ownerName = ownerName,
            ownerUid = solicitud.uid,
            active = true,
            publicCatalogEnabled = true,
            maxOwners = maxOwners.coerceIn(1, 20),
            maxAdmins = maxAdmins.coerceIn(0, 50),
            maxSellers = maxSellers.coerceIn(0, 150),
            currentOwnersCount = 1,
            currentAdminsCount = 0,
            currentSellersCount = 0,
            ownerEmails = listOf(cleanEmail),
            adminEmails = emptyList(),
            sellerEmails = emptyList(),
            memberEmails = listOf(cleanEmail),
            expiresAtMs = expiresAt,
            createdAtMs = now,
            updatedAtMs = now
        )
        val sellerCode = generateRandomCode(7)
        val initialOwner = StoreMember(
            id = "mem_${UUID.randomUUID().toString().take(8)}",
            storeId = storeId,
            uid = solicitud.uid,
            name = ownerName,
            email = cleanEmail,
            roleRaw = StoreMemberRole.OWNER.name,
            whatsappPhone = "",
            sellerCode = sellerCode,
            catalogCode = sellerCode,
            active = true
        )

        val useCloudWorkflow = _sessionUser.value?.isCloudAuthenticated == true || forceCloudSolicitudWorkflowForTesting
        if (useCloudWorkflow) {
            viewModelScope.launch {
                runCloudApprovalFromStep1(
                    solicitud = solicitud,
                    newStore = newStore,
                    initialOwner = initialOwner
                )
            }
        } else {
            applyApprovedStoreLocally(newStore, initialOwner)
            applyApprovedSolicitudLocally(solicitud.id, newStore.id, newStore.name, newStore.storeCode, cleanEmail)
            _actionFeedback.value = "Solicitud aprobada: '$cleanName' (${newStore.storeCode}) creada para $cleanEmail."
        }
        return true
    }

    private fun applyApprovedStoreLocally(newStore: StoreSummary, initialOwner: StoreMember) {
        if (_stores.value.none { it.id == newStore.id }) {
            _stores.value = listOf(newStore) + _stores.value
        }
        if (_members.value.none { it.id == initialOwner.id }) {
            _members.value = _members.value + initialOwner
        }
        persistLocal()
    }

    private fun applyApprovedSolicitudLocally(
        solicitudId: String,
        storeId: String,
        storeName: String,
        storeCode: String,
        ownerEmail: String
    ) {
        _solicitudes.value = _solicitudes.value.map {
            if (it.id == solicitudId) {
                it.copy(estado = SolicitudStatus.APROBADA.raw, assignedStoreId = storeId, motivoRechazo = "")
            } else {
                it
            }
        }
        _superuserInbox.value = _superuserInbox.value.map {
            if (it.relatedId == solicitudId) it.copy(read = true) else it
        }
        emitPlatformAudit("SOLICITUDE_APPROVED", storeId, "Tienda '$storeName' ($storeCode) aprobada para $ownerEmail.")
        persistLocal()
    }

    private suspend fun runCloudApprovalFromStep1(
        solicitud: AccessSolicitud,
        newStore: StoreSummary,
        initialOwner: StoreMember
    ) {
        val gateway = activeSolicitudGateway()
        _solicitudStepInFlight.value = true
        try {
            when (val step1 = gateway.createStoreStep1(newStore.copy(createdAtMs = 0L, updatedAtMs = 0L), initialOwner)) {
                is SolicitudStepActionResult.StepFailed -> {
                    val err = step1.formattedMessage()
                    _solicitudRetryState.value = SolicitudActionRetryState.ApprovalStep1Failed(
                        solicitud = solicitud,
                        candidateStore = newStore,
                        initialOwner = initialOwner,
                        stepLabel = "Paso ${step1.stepNumber}: ${step1.stepName}",
                        exactError = err
                    )
                    _actionFeedback.value = err
                    return
                }
                SolicitudStepActionResult.Success -> {
                    applyApprovedStoreLocally(newStore, initialOwner)
                }
            }
            runCloudApprovalFromStep2(solicitud, newStore, initialOwner)
        } finally {
            _solicitudStepInFlight.value = false
        }
    }

    private suspend fun runCloudApprovalFromStep2(
        solicitud: AccessSolicitud,
        createdStore: StoreSummary,
        initialOwner: StoreMember
    ) {
        val gateway = activeSolicitudGateway()
        val ownerEmail = normalizeGoogleEmail(createdStore.ownerEmail)
        when (val step2 = gateway.markApprovedStep2(solicitud.id, createdStore.id)) {
            is SolicitudStepActionResult.StepFailed -> {
                val err = step2.formattedMessage()
                _solicitudRetryState.value = SolicitudActionRetryState.ApprovalStep2Failed(
                    solicitud = solicitud,
                    createdStore = createdStore,
                    initialOwner = initialOwner,
                    stepLabel = "Paso ${step2.stepNumber}: ${step2.stepName}",
                    exactError = err
                )
                _actionFeedback.value = err
                return
            }
            SolicitudStepActionResult.Success -> {
                _solicitudRetryState.value = SolicitudActionRetryState.Idle
                applyApprovedSolicitudLocally(solicitud.id, createdStore.id, createdStore.name, createdStore.effectiveStoreCode(), ownerEmail)
            }
        }

        when (val step3 = gateway.notifyApprovedBestEffortStep3(ownerEmail, createdStore.name, createdStore.effectiveStoreCode())) {
            SolicitudStepActionResult.Success -> {
                _actionFeedback.value = "Solicitud aprobada: '${createdStore.name}' (${createdStore.effectiveStoreCode()}) creada para $ownerEmail."
            }
            is SolicitudStepActionResult.StepFailed -> {
                val err = step3.formattedMessage()
                emitPlatformAudit("SOLICITUDE_APPROVE_NOTIFY_FAILED", solicitud.id, err)
                _actionFeedback.value = "Aprobada, pero no se pudo enviar el aviso. $err"
            }
        }
    }

    fun approveHierarchyRequest(
        requestId: String,
        assignedRole: StoreMemberRole = StoreMemberRole.SELLER
    ) {
        val user = _sessionUser.value ?: run {
            _actionFeedback.value = "Inicia sesión con Google primero."
            return
        }
        val req = _hierarchyRequests.value.firstOrNull { it.id == requestId } ?: run {
            _actionFeedback.value = "Solicitud no encontrada."
            return
        }
        val isSuperuser = user.role == KazitaRole.SUPERUSER
        val isStoreOwner = user.role == KazitaRole.OWNER && user.activeStoreId == req.targetStoreId
        val isStoreAdmin = user.role == KazitaRole.ADMIN && user.activeStoreId == req.targetStoreId
        val allowed = when {
            isSuperuser -> true
            isStoreOwner -> assignedRole != StoreMemberRole.OWNER
            isStoreAdmin -> assignedRole == StoreMemberRole.SELLER
            else -> false
        }
        if (!allowed) {
            _actionFeedback.value = "No tienes permiso para aprobar este rol en la solicitud."
            return
        }
        viewModelScope.launch {
            val res = cloudRepo.approveHierarchyRequestAndEnable(
                requestId = requestId,
                storeId = req.targetStoreId,
                roleRaw = assignedRole.name,
                memberName = req.targetUsername
            )
            if (res.isSuccess) {
                val createdMember = res.getOrNull()
                _hierarchyRequests.value = _hierarchyRequests.value.map {
                    if (it.id == requestId) it.copy(status = "APPROVED", approvedBy = user.uid, approvedAtMs = System.currentTimeMillis()) else it
                }
                if (createdMember != null) {
                    val nextMembers = _members.value.filterNot { it.id == createdMember.id } + createdMember
                    _members.value = nextMembers
                    _stores.value = _stores.value.map { st ->
                        if (st.id == createdMember.storeId) rebuildStoreMemberLists(st, nextMembers.filter { it.storeId == st.id }) else st
                    }
                }
                persistLocal()
                _actionFeedback.value = "Solicitud aprobada y miembro habilitado (${assignedRole.label})."
            } else {
                _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al aprobar solicitud."
            }
        }
    }

    // Modo Como-On dentro de Kazita, sin CF pagas: hierarchy_requests + team_notifications.
    fun submitHierarchyRequest(
        requestType: String,
        targetEmail: String,
        targetUsername: String,
        suggestedDays: Int = 30,
        maxDevices: Int = 1,
        notes: String = "",
        targetStoreId: String = ""
    ) {
        val user = _sessionUser.value
        if (user == null || !user.isCloudAuthenticated) {
            _actionFeedback.value = "Inicia sesión con Google primero."
            return
        }
        viewModelScope.launch {
            val res = cloudRepo.submitHierarchyRequest(
                requestType = requestType,
                parentEmailRaw = KazitaSampleData.SUPERUSER_EMAIL,
                parentName = KazitaSampleData.SUPERUSER_EMAIL,
                targetEmailRaw = targetEmail,
                targetUsername = targetUsername,
                suggestedDays = suggestedDays,
                maxDevices = maxDevices,
                notes = notes,
                targetStoreId = targetStoreId
            )
            _actionFeedback.value = res.exceptionOrNull()?.message ?: "Solicitud enviada. El Superusuario la revisará."
        }
    }

    fun rejectHierarchyRequest(requestId: String) {
        if (_sessionUser.value?.role != KazitaRole.SUPERUSER) { _actionFeedback.value = "Solo el Superusuario puede rechazar."; return }
        viewModelScope.launch {
            val res = cloudRepo.rejectHierarchyRequest(requestId)
            _actionFeedback.value = res.exceptionOrNull()?.message ?: "Solicitud marcada como rechazada."
        }
    }

    fun publishSuperuserTeamNotification(targetEmail: String, title: String, body: String) {
        if (_sessionUser.value?.role != KazitaRole.SUPERUSER) { _actionFeedback.value = "Solo el Superusuario."; return }
        viewModelScope.launch {
            val res = cloudRepo.publishTeamNotification(
                type = "SUPERUSER_DIRECT",
                priority = "IMPORTANT",
                targetMode = if (targetEmail.isBlank()) "ALL" else "USER",
                targetEmailRaw = targetEmail,
                title = title,
                body = body,
                senderNameOverride = "Kazita"
            )
            _actionFeedback.value = res.exceptionOrNull()?.message ?: "Aviso enviado dentro de la app."
        }
    }

    fun rejectSolicitud(solicitudId: String, reason: String = "Solicitud rechazada por administración.") {
        val targetSol = _solicitudes.value.firstOrNull { it.id == solicitudId }
        val targetEmail = normalizeGoogleEmail(targetSol?.correo.orEmpty())
        val applicantName = targetSol?.nombre.orEmpty()
        val cleanReason = reason.trim().ifBlank { "No autorizado por el momento." }.take(200)
        val useCloudWorkflow = _sessionUser.value?.isCloudAuthenticated == true || forceCloudSolicitudWorkflowForTesting
        if (useCloudWorkflow) {
            viewModelScope.launch {
                runCloudRejectWorkflow(
                    solicitudId = solicitudId,
                    targetEmail = targetEmail,
                    applicantName = applicantName,
                    cleanReason = cleanReason,
                    storeIdForOwnerScope = null
                )
            }
        } else {
            applyRejectedSolicitudLocally(solicitudId, cleanReason, storeIdForOwnerScope = null)
            _actionFeedback.value = "Solicitud rechazada."
        }
    }

    private fun applyRejectedSolicitudLocally(
        solicitudId: String,
        cleanReason: String,
        storeIdForOwnerScope: String?
    ) {
        _solicitudes.value = _solicitudes.value.map {
            if (it.id == solicitudId) it.copy(estado = SolicitudStatus.RECHAZADA.raw, motivoRechazo = cleanReason) else it
        }
        _storeTargetedSolicitudes.value = _storeTargetedSolicitudes.value.map {
            if (it.id == solicitudId) it.copy(estado = SolicitudStatus.RECHAZADA.raw, motivoRechazo = cleanReason) else it
        }
        _superuserInbox.value = _superuserInbox.value.map {
            if (it.relatedId == solicitudId) it.copy(read = true) else it
        }
        if (storeIdForOwnerScope != null) {
            emitStoreAudit(storeIdForOwnerScope, "STORE_SOLICITUDE_REJECTED", solicitudId, "Solicitud rechazada en tienda: $cleanReason")
        } else {
            emitPlatformAudit("SOLICITUDE_REJECTED", solicitudId, "Solicitud rechazada: $cleanReason")
        }
        persistLocal()
    }

    private suspend fun runCloudRejectWorkflow(
        solicitudId: String,
        targetEmail: String,
        applicantName: String,
        cleanReason: String,
        storeIdForOwnerScope: String?
    ) {
        val gateway = activeSolicitudGateway()
        _solicitudStepInFlight.value = true
        try {
            when (val step1 = gateway.markRejectedStep1(solicitudId, cleanReason)) {
                is SolicitudStepActionResult.StepFailed -> {
                    val err = step1.formattedMessage()
                    _solicitudRetryState.value = SolicitudActionRetryState.RejectionStep1Failed(
                        solicitudId = solicitudId,
                        targetEmail = targetEmail,
                        applicantName = applicantName,
                        reason = cleanReason,
                        storeIdForOwnerScope = storeIdForOwnerScope,
                        stepLabel = "Paso ${step1.stepNumber}: ${step1.stepName}",
                        exactError = err
                    )
                    _actionFeedback.value = err
                    return
                }
                SolicitudStepActionResult.Success -> {
                    _solicitudRetryState.value = SolicitudActionRetryState.Idle
                    applyRejectedSolicitudLocally(solicitudId, cleanReason, storeIdForOwnerScope)
                }
            }

            if (storeIdForOwnerScope == null && targetEmail.contains("@")) {
                when (val step2 = gateway.notifyRejectedBestEffortStep2(targetEmail, cleanReason)) {
                    SolicitudStepActionResult.Success -> {
                        _actionFeedback.value = "Solicitud rechazada y aviso enviado."
                    }
                    is SolicitudStepActionResult.StepFailed -> {
                        val err = step2.formattedMessage()
                        emitPlatformAudit("SOLICITUDE_REJECT_NOTIFY_FAILED", solicitudId, err)
                        _actionFeedback.value = "Rechazada, pero no se pudo enviar el aviso. $err"
                    }
                }
            } else {
                _actionFeedback.value = "Solicitud rechazada."
            }
        } finally {
            _solicitudStepInFlight.value = false
        }
    }

    fun retryPendingSolicitudAction() {
        if (_solicitudStepInFlight.value) return
        val current = _solicitudRetryState.value
        when (current) {
            SolicitudActionRetryState.Idle -> return
            is SolicitudActionRetryState.ApprovalStep1Failed -> {
                viewModelScope.launch {
                    runCloudApprovalFromStep1(
                        solicitud = current.solicitud,
                        newStore = current.candidateStore,
                        initialOwner = current.initialOwner
                    )
                }
            }
            is SolicitudActionRetryState.ApprovalStep2Failed -> {
                viewModelScope.launch {
                    _solicitudStepInFlight.value = true
                    try {
                        runCloudApprovalFromStep2(
                            solicitud = current.solicitud,
                            createdStore = current.createdStore,
                            initialOwner = current.initialOwner
                        )
                    } finally {
                        _solicitudStepInFlight.value = false
                    }
                }
            }
            is SolicitudActionRetryState.RejectionStep1Failed -> {
                viewModelScope.launch {
                    runCloudRejectWorkflow(
                        solicitudId = current.solicitudId,
                        targetEmail = current.targetEmail,
                        applicantName = current.applicantName,
                        cleanReason = current.reason,
                        storeIdForOwnerScope = current.storeIdForOwnerScope
                    )
                }
            }
        }
    }

    fun createStoreBySuperuser(
        storeName: String,
        ownerName: String,
        ownerEmail: String,
        maxOwners: Int,
        maxAdmins: Int,
        maxSellers: Int,
        usageDays: Int = 30
    ): Boolean {
        val cleanName = storeName.trim()
        val cleanOwnerName = sanitizeMemberDisplayName(ownerName)
        val cleanEmail = ownerEmail.trim().lowercase()
        if (cleanName.length < 2 || cleanEmail.length !in 5..120 || !cleanEmail.contains("@")) {
            _actionFeedback.value = "Ingresa un nombre de tienda y correo Google válido."
            return false
        }
        if (emailOwnsAnotherStoreLocally(cleanEmail)) {
            _actionFeedback.value = "$cleanEmail ya es dueño de otra tienda. Un dueño solo pertenece a una tienda."
            return false
        }
        val id = "store_${UUID.randomUUID().toString().take(8)}"
        // createdAt/updatedAt se escriben con serverTimestamp en repositorio; no usar hora del celular para esos campos.
        // createdAtMs/updatedAtMs son enteros auxiliares; se inician en 0. expiresAtMs no es createdAt.
        val nowForExpiry = System.currentTimeMillis()
        val expiresAt = if (usageDays > 0) nowForExpiry + usageDays.toLong() * 86_400_000L else 0L
        val newStore = StoreSummary(
            id = id,
            name = cleanName.take(60),
            storeCode = generateRandomCode(6),
            ownerEmail = cleanEmail,
            ownerName = cleanOwnerName.ifBlank { cleanEmail.substringBefore("@") }.take(60),
            ownerUid = "", // nuevo dueño; él crea/actualiza users/{uid} al iniciar sesión. No se escribe users/{uid} del dueño como superusuario.
            active = true,
            publicCatalogEnabled = true,
            maxOwners = maxOwners.coerceIn(1, 20),
            maxAdmins = maxAdmins.coerceIn(0, 50),
            maxSellers = maxSellers.coerceIn(0, 150),
            currentOwnersCount = 1,
            currentAdminsCount = 0,
            currentSellersCount = 0,
            ownerEmails = listOf(cleanEmail),
            adminEmails = emptyList(),
            sellerEmails = emptyList(),
            memberEmails = listOf(cleanEmail),
            expiresAtMs = expiresAt,
            createdAtMs = 0L,
            updatedAtMs = 0L
        )

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                val res = cloudRepo.createStoreWithClaim(newStore)
                if (res.isSuccess) {
                    // No escribir stores/{id}/members desde sesión superusuario.
                    // El dueño crea su propio users/{uid} al iniciar sesión; member será creado por dueño si hace falta.
                    _stores.value = listOf(newStore) + _stores.value
                    emitPlatformAudit("STORE_CREATED", id, "Tienda '$cleanName' (${newStore.storeCode}) creada para $cleanEmail.")
                    persistLocal()
                    _actionFeedback.value = "Tienda '$cleanName' (${newStore.storeCode}) habilitada para $cleanEmail."
                } else {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al crear tienda. Colección/documento no informado."
                }
            }
        } else {
            _stores.value = listOf(newStore) + _stores.value
            emitPlatformAudit("STORE_CREATED", id, "Tienda '$cleanName' (${newStore.storeCode}) creada para $cleanEmail.")
            persistLocal()
            _actionFeedback.value = "Tienda '$cleanName' (${newStore.storeCode}) habilitada para $cleanEmail."
        }
        return true
    }

    fun toggleStoreActiveBySuperuser(storeId: String) {
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return
        setStoreArchivedBySuperuser(storeId, archived = current.active)
    }

    fun setStoreArchivedBySuperuser(storeId: String, archived: Boolean): Boolean {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el superusuario puede archivar o restaurar tiendas."
            return false
        }
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return false
        val nextActive = !archived
        if (current.active == nextActive) return true

        val updated = current.copy(
            active = nextActive,
            blockedReason = "",
            blockedAtMs = 0L,
            blockMessage = "",
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        emitPlatformAudit(
            if (archived) "STORE_ARCHIVED" else "STORE_RESTORED",
            storeId,
            "${updated.name} ${if (archived) "archivada" else "restaurada"}."
        )
        persistLocal()
        _actionFeedback.value = if (archived) {
            "Tienda '${updated.name}' archivada."
        } else {
            "Tienda '${updated.name}' restaurada."
        }

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateStoreActiveBySuperuser(
                    storeId = storeId,
                    storeCode = updated.effectiveStoreCode(),
                    active = updated.active
                )
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == storeId) current else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "Error al actualizar estado de la tienda en Firestore."
                }
            }
        }
        return true
    }

    fun setStoreKazitaBrandHidden(storeId: String, hidden: Boolean): Boolean {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el superusuario puede ocultar o mostrar el sello Kazita."
            return false
        }
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return false
        if (current.kazitaBrandHidden == hidden) return true

        val updated = current.copy(
            kazitaBrandHidden = hidden,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        emitPlatformAudit(
            "KAZITA_BRAND_VISIBILITY_UPDATED",
            storeId,
            "${updated.name}: sello Hecho con Kazita ${if (hidden) "oculto" else "visible"}."
        )
        persistLocal()
        _actionFeedback.value = if (hidden) {
            "Sello \"Hecho con Kazita\" oculto para '${updated.name}'."
        } else {
            "Sello \"Hecho con Kazita\" visible para '${updated.name}'."
        }

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateStoreKazitaBrandHidden(storeId = storeId, hidden = hidden)
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == storeId) current else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo guardar el ajuste del sello Kazita en la nube."
                }
            }
        }
        return true
    }

    fun updateStoreReturnSettings(
        sellersCanRegisterReturns: Boolean,
        returnWindowDays: Int
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador pueden cambiar los ajustes de devoluciones."
            return false
        }
        val current = resolveActiveUnblockedStore() ?: return false
        val safeDays = returnWindowDays.coerceIn(1, 365)
        if (current.sellersCanRegisterReturns == sellersCanRegisterReturns && current.returnWindowDays == safeDays) {
            return true
        }
        val updated = current.copy(
            sellersCanRegisterReturns = sellersCanRegisterReturns,
            returnWindowDays = safeDays,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == current.id) updated else it }
        persistLocal()
        _actionFeedback.value = "Ajustes de devoluciones guardados."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateStoreReturnSettings(
                    storeId = current.id,
                    sellersCanRegisterReturns = sellersCanRegisterReturns,
                    returnWindowDays = safeDays
                )
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == current.id) current else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudieron guardar los ajustes de devoluciones."
                }
            }
        }
        return true
    }

    fun blockStoreForPayment(storeId: String, blockMessage: String = ""): Boolean {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el superusuario puede bloquear tiendas por falta de pago."
            return false
        }
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return false
        val nowMs = System.currentTimeMillis()
        val cleanMessage = blockMessage.trim().take(300)
        val updated = current.copy(
            active = false,
            blockedReason = BLOCKED_REASON_PAYMENT,
            blockedAtMs = nowMs,
            blockMessage = cleanMessage,
            updatedAtMs = nowMs
        )
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        emitPlatformAudit(
            "STORE_BLOCKED_PAYMENT",
            storeId,
            "${updated.name} bloqueada por falta de pago."
        )
        persistLocal()
        _actionFeedback.value = "Tienda '${updated.name}' bloqueada por falta de pago."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.blockStoreForPaymentBySuperuser(
                    storeId = storeId,
                    storeCode = updated.effectiveStoreCode(),
                    blockMessage = cleanMessage
                )
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == storeId) current else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "Error al bloquear tienda por pago en Firestore."
                }
            }
        }
        return true
    }

    fun unblockStoreFromPayment(storeId: String): Boolean {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el superusuario puede desbloquear tiendas."
            return false
        }
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return false
        val nowMs = System.currentTimeMillis()
        val updated = current.copy(
            active = true,
            blockedReason = "",
            blockedAtMs = 0L,
            blockMessage = "",
            updatedAtMs = nowMs
        )
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        emitPlatformAudit(
            "STORE_UNBLOCKED_PAYMENT",
            storeId,
            "${updated.name} desbloqueada."
        )
        persistLocal()
        _actionFeedback.value = "Tienda '${updated.name}' desbloqueada."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.unblockStoreBySuperuser(
                    storeId = storeId,
                    storeCode = updated.effectiveStoreCode()
                )
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == storeId) current else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "Error al desbloquear tienda en Firestore."
                }
            }
        }
        return true
    }

    fun registerStorePayment(
        storeId: String,
        amount: Double,
        paidAtMs: Long,
        days: Int,
        note: String = "",
        paymentMethod: String = "Transferencia",
        concept: String = "Renovación de plan",
        onReceiptCreated: ((StorePayment) -> Unit)? = null
    ): Boolean {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el superusuario puede registrar pagos."
            return false
        }
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return false
        if (amount < 0.0 || days <= 0) {
            _actionFeedback.value = "Ingresá un monto válido y al menos 1 día de renovación."
            return false
        }

        val nowMs = System.currentTimeMillis()
        val safeDays = days.coerceIn(1, 3650)
        val cleanPaidAtMs = paidAtMs.coerceAtLeast(0L)
        val newExpiresAtMs = calculateRenewalExpiresAtMs(current.expiresAtMs, safeDays, nowMs)
        val periodStartMs = if (current.expiresAtMs > nowMs) current.expiresAtMs else cleanPaidAtMs
        val cleanNote = note.trim().take(300)
        val cleanMethod = paymentMethod.trim().ifBlank { "Transferencia" }.take(60)
        val cleanConcept = concept.trim().ifBlank { "Renovación de plan" }.take(120)
        val receiptNum = buildStorePaymentReceiptNumber(cleanPaidAtMs)
        val issuer = _issuerConfig.value
        val cleanIssuerName = issuer.name.trim().ifBlank { "Kazita" }.take(120)
        val cleanIssuerContact = issuer.contact.trim().take(200)
        val localPayment = StorePayment(
            id = "pay_${nowMs}_${UUID.randomUUID().toString().take(8)}",
            storeId = storeId,
            amount = amount.coerceAtLeast(0.0),
            paidAtMs = cleanPaidAtMs,
            days = safeDays,
            newExpiresAtMs = newExpiresAtMs,
            note = cleanNote,
            recordedByUid = user.uid,
            recordedByEmail = user.email,
            receiptNumber = receiptNum,
            storeName = current.name.trim().take(120),
            ownerName = current.ownerName.trim().take(120),
            concept = cleanConcept,
            periodStartMs = periodStartMs,
            periodEndMs = newExpiresAtMs,
            paymentMethod = cleanMethod,
            issuerName = cleanIssuerName,
            issuerContact = cleanIssuerContact,
            kazitaBrandHidden = current.kazitaBrandHidden
        )
        val updated = current.copy(
            active = true,
            blockedReason = "",
            blockedAtMs = 0L,
            blockMessage = "",
            expiresAtMs = newExpiresAtMs,
            lastPaymentAtMs = cleanPaidAtMs,
            lastPaymentAmount = amount.coerceAtLeast(0.0),
            expiryNotice5dSentForMs = 0L,
            expiryNotice3dSentForMs = 0L,
            updatedAtMs = nowMs
        )
        val previousPayments = _storePayments.value
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        _storePayments.value = listOf(localPayment) + previousPayments
        persistLocal()
        _actionFeedback.value = "Pago registrado en '${updated.name}' (+${safeDays}d) · Recibo $receiptNum."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.registerStorePaymentAtomic(
                    store = current,
                    amount = amount.coerceAtLeast(0.0),
                    paidAtMs = cleanPaidAtMs,
                    days = safeDays,
                    note = cleanNote,
                    newExpiresAtMs = newExpiresAtMs,
                    receiptNumber = receiptNum,
                    concept = cleanConcept,
                    periodStartMs = periodStartMs,
                    periodEndMs = newExpiresAtMs,
                    paymentMethod = cleanMethod,
                    issuerName = cleanIssuerName,
                    issuerContact = cleanIssuerContact
                )
                res.onSuccess { remotePayment ->
                    _storePayments.value = (listOf(remotePayment) + _storePayments.value.filterNot {
                        it.id == localPayment.id || it.id == remotePayment.id
                    }).sortedByDescending { it.paidAtMs }
                    persistLocal()
                    onReceiptCreated?.invoke(remotePayment)
                }.onFailure { err ->
                    _stores.value = _stores.value.map { if (it.id == storeId) current else it }
                    _storePayments.value = previousPayments
                    persistLocal()
                    _actionFeedback.value = err.message ?: "Error al registrar pago en Firestore."
                }
            }
        } else {
            emitPlatformAudit(
                "PAYMENT_RECORDED",
                storeId,
                "Pago $receiptNum registrado en ${updated.name}: ${safeDays}d (${formatCurrency(amount)})."
            )
            onReceiptCreated?.invoke(localPayment)
        }
        return true
    }

    fun loadPaymentsForStore(storeId: String) {
        val user = _sessionUser.value ?: return
        val allowed = user.role == KazitaRole.SUPERUSER ||
            (user.role.isStoreManager && user.activeStoreId == storeId)
        if (!allowed || !user.isCloudAuthenticated || storeId.isBlank()) return
        viewModelScope.launch {
            cloudRepo.fetchStorePaymentsOnce(storeId).onSuccess { remoteList ->
                val otherStores = _storePayments.value.filterNot { it.storeId == storeId }
                _storePayments.value = otherStores + remoteList.sortedByDescending { it.paidAtMs }
                persistLocal()
            }.onFailure { err ->
                _actionFeedback.value = err.message ?: "No se pudo cargar el historial de pagos."
            }
        }
    }

    fun resolvePaymentReminderWhatsappUrl(store: StoreSummary, onReady: (String) -> Unit) {
        val cleanPrimaryEmail = normalizeGoogleEmail(store.ownerEmail)
        val primaryLocalPhone = if (cleanPrimaryEmail.isNotBlank()) {
            _members.value
                .firstOrNull {
                    it.storeId == store.id &&
                        it.role == StoreMemberRole.OWNER &&
                        normalizeGoogleEmail(it.email) == cleanPrimaryEmail &&
                        hasValidWhatsappNumber(it.whatsappPhone)
                }
                ?.whatsappPhone
                .orEmpty()
        } else {
            ""
        }
        val fallbackLocalPhone = _members.value
            .firstOrNull {
                it.storeId == store.id &&
                    it.role == StoreMemberRole.OWNER &&
                    hasValidWhatsappNumber(it.whatsappPhone)
            }
            ?.whatsappPhone
            .orEmpty()
        val session = _sessionUser.value
        val canUseLocalDirectly = hasValidWhatsappNumber(primaryLocalPhone) ||
            session?.isCloudAuthenticated != true ||
            (cleanPrimaryEmail.isBlank() && hasValidWhatsappNumber(fallbackLocalPhone))
        val message = buildRenderedWhatsappMessageForStore(
            store = store,
            templateKey = SuperuserMessageTemplateKey.PAYMENT_REMINDER
        )
        if (canUseLocalDirectly) {
            val resolvedLocal = primaryLocalPhone.ifBlank { fallbackLocalPhone }
            onReady(buildWhatsappUrlForMessage(resolvedLocal, message))
            return
        }
        viewModelScope.launch {
            val remotePhone = cloudRepo.fetchStoreOwnerWhatsapp(
                storeId = store.id,
                preferredOwnerEmail = store.ownerEmail
            ).ifBlank { fallbackLocalPhone }
            onReady(buildWhatsappUrlForMessage(remotePhone, message))
        }
    }

    fun buildBlockedStoreWhatsappUrl(): String? {
        val phone = _superuserWhatsapp.value
        val store = activeStore.value ?: return null
        val user = _sessionUser.value ?: return null
        return buildBlockedStoreWhatsappUrl(
            rawPhone = phone,
            storeName = store.name,
            ownerName = user.displayName,
            email = user.email
        )
    }

    fun prepareDeleteStore(store: StoreSummary) {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el superusuario puede eliminar tiendas."
            return
        }
        if (_storeDeletionState.value is StoreDeletionState.Deleting) return

        if (user.isCloudAuthenticated) {
            _storeDeletionState.value = StoreDeletionState.PreparingImpact(store.id, store.name)
            viewModelScope.launch {
                val res = cloudRepo.inspectStoreDeletionImpact(store)
                res.onSuccess { impact ->
                    _storeDeletionState.value = StoreDeletionState.ReadyToConfirm(impact)
                }.onFailure { err ->
                    val stageFail = (err as? StoreDeletionStageException)?.failure
                    _storeDeletionState.value = StoreDeletionState.Failed(
                        storeId = store.id,
                        storeName = store.name,
                        stageLabel = stageFail?.stageLabel ?: "Inspección previa de documentos",
                        failedPath = stageFail?.failedPath ?: "stores/${store.id}",
                        errorMessage = stageFail?.message ?: err.message ?: "No se pudieron contar los documentos de la tienda.",
                        deletedDocs = 0,
                        totalDocsEstimate = 1
                    )
                }
            }
        } else {
            _storeDeletionState.value = StoreDeletionState.ReadyToConfirm(buildLocalDeletionImpact(store))
        }
    }

    fun dismissDeleteStoreDialog() {
        if (_storeDeletionState.value is StoreDeletionState.Deleting) return
        _storeDeletionState.value = StoreDeletionState.Idle
    }

    fun confirmDeleteStorePermanently(store: StoreSummary, typedConfirmationName: String): Boolean {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el superusuario puede eliminar tiendas definitivamente."
            return false
        }
        if (_storeDeletionState.value is StoreDeletionState.Deleting) return false

        val cleanTyped = typedConfirmationName.trim()
        val expectedName = store.name.trim()
        if (cleanTyped != expectedName) {
            _actionFeedback.value = "Escribí exactamente '$expectedName' para confirmar la eliminación."
            return false
        }

        val currentState = _storeDeletionState.value
        val totalEstimate = when (currentState) {
            is StoreDeletionState.ReadyToConfirm -> maxOf(currentState.impact.totalDocuments, 1)
            is StoreDeletionState.Failed -> maxOf(currentState.totalDocsEstimate, 1)
            else -> maxOf(buildLocalDeletionImpact(store).totalDocuments, 1)
        }

        if (user.isCloudAuthenticated) {
            _storeDeletionState.value = StoreDeletionState.Deleting(
                storeId = store.id,
                storeName = store.name,
                stageLabel = "Preparando lotes de eliminación...",
                deletedDocs = 0,
                totalDocsEstimate = totalEstimate
            )
            viewModelScope.launch {
                val res = cloudRepo.deleteStorePermanentlyInStages(store) { stageLabel, deletedDocs, total ->
                    _storeDeletionState.value = StoreDeletionState.Deleting(
                        storeId = store.id,
                        storeName = store.name,
                        stageLabel = stageLabel,
                        deletedDocs = deletedDocs,
                        totalDocsEstimate = maxOf(total, totalEstimate)
                    )
                }
                res.onSuccess { deletedTotal ->
                    finalizeLocalStoreDeletion(store)
                    emitPlatformAudit(
                        "STORE_DELETED",
                        store.id,
                        "Tienda '${store.name}' (${store.effectiveStoreCode()}) eliminada definitivamente ($deletedTotal docs)."
                    )
                    _storeDeletionState.value = StoreDeletionState.Idle
                    _actionFeedback.value = "Tienda '${store.name}' eliminada definitivamente ($deletedTotal documentos)."
                }.onFailure { err ->
                    val stageFailure = (err as? StoreDeletionStageException)?.failure
                    _storeDeletionState.value = StoreDeletionState.Failed(
                        storeId = store.id,
                        storeName = store.name,
                        stageLabel = stageFailure?.stageLabel ?: "Eliminación de tienda",
                        failedPath = stageFailure?.failedPath ?: "stores/${store.id}",
                        errorMessage = err.message ?: "Falló la eliminación por lotes en Firestore.",
                        deletedDocs = stageFailure?.deletedCount ?: 0,
                        totalDocsEstimate = totalEstimate
                    )
                    _actionFeedback.value = stageFailure?.message ?: err.message ?: "Error al eliminar tienda."
                }
            }
        } else {
            finalizeLocalStoreDeletion(store)
            emitPlatformAudit(
                "STORE_DELETED",
                store.id,
                "Tienda '${store.name}' (${store.effectiveStoreCode()}) eliminada definitivamente."
            )
            _storeDeletionState.value = StoreDeletionState.Idle
            _actionFeedback.value = "Tienda '${store.name}' eliminada definitivamente."
        }
        return true
    }

    private fun buildLocalDeletionImpact(store: StoreSummary): StoreDeletionImpact {
        val storeMembers = _members.value.filter { it.storeId == store.id }
        val storeProducts = _products.value.filter { it.storeId == store.id }
        val activeMembers = storeMembers.filter { it.active && it.enabled }
        val activeOwners = activeMembers.count { it.role == StoreMemberRole.OWNER }
            .let { if (it == 0 && store.active) store.resolvedOwnerEmails().size.coerceAtLeast(if (store.ownerEmail.isNotBlank()) 1 else 0) else it }
        val activeAdmins = activeMembers.count { it.role == StoreMemberRole.ADMIN }
            .let { if (it == 0 && store.active) store.adminEmails.size else it }
        val activeSellers = activeMembers.count { it.role == StoreMemberRole.SELLER }
            .let { if (it == 0 && store.active) store.sellerEmails.size else it }

        val people = linkedSetOf<String>()
        store.resolvedOwnerEmails().forEach { if (it.isNotBlank()) people.add(it) }
        store.adminEmails.forEach { e -> e.trim().lowercase().takeIf { it.isNotBlank() }?.let { people.add(it) } }
        store.sellerEmails.forEach { e -> e.trim().lowercase().takeIf { it.isNotBlank() }?.let { people.add(it) } }
        storeMembers.forEach { m -> m.email.trim().lowercase().takeIf { it.isNotBlank() }?.let { people.add(it) } }

        val hasCatalog = _publishedCatalogSnapshot.value?.storeId == store.id
        return StoreDeletionImpact(
            storeId = store.id,
            storeName = store.name,
            isCurrentlyActive = store.active,
            membersCount = storeMembers.size,
            activeOwnersCount = activeOwners,
            activeAdminsCount = activeAdmins,
            activeSellersCount = activeSellers,
            productsCount = storeProducts.size,
            productPrivateDocsCount = storeProducts.size,
            clientsCount = _clients.value.count { it.storeId == store.id },
            salesCount = _sales.value.count { it.storeId == store.id },
            preOrdersCount = _preOrders.value.count { it.storeId == store.id },
            auditLogsCount = _auditLogs.value.count { it.storeId == store.id },
            paymentsCount = _storePayments.value.count { it.storeId == store.id },
            storePrivateDocsCount = 1,
            storeCodesCount = if (store.effectiveStoreCode().isNotBlank()) 1 else 0,
            publicCatalogDocsCount = if (hasCatalog) 1 else 0,
            ownerClaimsCount = store.resolvedOwnerEmails().size,
            userAccessDocsCount = people.size,
            storeDocCount = 1,
            estimatedPeopleAffected = maxOf(people.size, storeMembers.size)
        )
    }

    private fun finalizeLocalStoreDeletion(store: StoreSummary) {
        val storeId = store.id
        _stores.value = _stores.value.filterNot { it.id == storeId }
        _members.value = _members.value.filterNot { it.storeId == storeId }
        _products.value = _products.value.filterNot { it.storeId == storeId }
        _clients.value = _clients.value.filterNot { it.storeId == storeId }
        _sales.value = _sales.value.filterNot { it.storeId == storeId }
        _preOrders.value = _preOrders.value.filterNot { it.storeId == storeId }
        _auditLogs.value = _auditLogs.value.filterNot { it.storeId == storeId }
        _storePayments.value = _storePayments.value.filterNot { it.storeId == storeId }
        _publicCatalogOrders.value = _publicCatalogOrders.value.filterNot { it.storeId == storeId }
        _storeTargetedSolicitudes.value = _storeTargetedSolicitudes.value.filterNot { it.targetStoreId == storeId }
        if (_publishedCatalogSnapshot.value?.storeId == storeId) {
            _publishedCatalogSnapshot.value = null
        }
        persistLocal()
    }

    fun adjustStoreQuotas(storeId: String, deltaOwners: Int = 0, deltaAdmins: Int = 0, deltaSellers: Int = 0) {
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return
        val nextOwners = (current.maxOwners + deltaOwners).coerceAtLeast(current.currentOwnersCount.coerceAtLeast(1)).coerceAtMost(20)
        val nextAdmins = (current.maxAdmins + deltaAdmins).coerceAtLeast(current.currentAdminsCount.coerceAtLeast(0)).coerceAtMost(50)
        val nextSellers = (current.maxSellers + deltaSellers).coerceAtLeast(current.currentSellersCount.coerceAtLeast(0)).coerceAtMost(150)
        if (nextOwners == current.maxOwners && nextAdmins == current.maxAdmins && nextSellers == current.maxSellers) {
            _actionFeedback.value = "No puedes reducir el cupo por debajo de los miembros ya activos."
            return
        }
        val updated = current.copy(
            maxOwners = nextOwners,
            maxAdmins = nextAdmins,
            maxSellers = nextSellers,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        emitPlatformAudit("QUOTAS_UPDATED", storeId, "${updated.name}: cupos D:$nextOwners A:$nextAdmins V:$nextSellers.")
        persistLocal()

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                val res = cloudRepo.updateStorePlanAndQuotas(
                    storeId = storeId,
                    active = updated.active,
                    maxOwners = updated.maxOwners,
                    maxAdmins = updated.maxAdmins,
                    maxSellers = updated.maxSellers,
                    expiresAtMs = updated.expiresAtMs
                )
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == storeId) current else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al actualizar cupos."
                }
            }
        }
    }

    fun extendStorePlanDays(storeId: String, addDays: Int) {
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return
        val now = System.currentTimeMillis()
        val baseMs = maxOf(now, current.expiresAtMs)
        val nextExpiresAtMs = baseMs + addDays.toLong() * 86_400_000L
        setStoreExpirationMs(storeId, nextExpiresAtMs)
    }

    fun setStoreExpirationMs(storeId: String, nextExpiresAtMs: Long) {
        val current = _stores.value.firstOrNull { it.id == storeId } ?: return
        val updated = current.copy(
            active = true,
            expiresAtMs = nextExpiresAtMs.coerceAtLeast(0L),
            expiryNotice5dSentForMs = 0L,
            expiryNotice3dSentForMs = 0L,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == storeId) updated else it }
        emitPlatformAudit("PLAN_UPDATED", storeId, "Vigencia actualizada para '${current.name}'.")
        persistLocal()
        _actionFeedback.value = if (nextExpiresAtMs == 0L) {
            "Plan de '${current.name}' configurado sin vencimiento."
        } else {
            "Vencimiento de '${current.name}' actualizado y avisos reiniciados."
        }
        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                val res = cloudRepo.updateStorePlanAndQuotas(
                    storeId = storeId,
                    active = updated.active,
                    maxOwners = updated.maxOwners,
                    maxAdmins = updated.maxAdmins,
                    maxSellers = updated.maxSellers,
                    expiresAtMs = updated.expiresAtMs,
                    resetExpiryNotices = true
                )
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == storeId) current else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al actualizar vigencia."
                }
            }
        }
    }

    fun publishAppAnnouncement(
        active: Boolean,
        level: AnnouncementLevel,
        scope: AnnouncementScope,
        targetStoreId: String,
        recommendedVersionName: String,
        recommendedVersionCode: Int,
        minimumVersionName: String,
        minimumVersionCode: Int,
        title: String,
        message: String,
        downloadUrl: String,
        existingId: String? = null
    ): Boolean {
        val cleanTitle = title.trim().ifBlank {
            when (level) {
                AnnouncementLevel.OBLIGATORIA -> "Debes actualizar Kazita"
                AnnouncementLevel.RECOMENDADA -> "Nueva versión disponible"
                AnnouncementLevel.INFORMATIVO -> "Aviso de Kazita"
            }
        }
        val cleanMsg = message.trim()
        if (cleanMsg.length < 2) {
            _actionFeedback.value = "Escribí un mensaje para el aviso."
            return false
        }
        if (recommendedVersionCode < 0 || minimumVersionCode < 0) {
            _actionFeedback.value = "Los códigos de versión deben ser numéricos positivos."
            return false
        }
        if (level == AnnouncementLevel.OBLIGATORIA && minimumVersionCode <= 0) {
            _actionFeedback.value = "Para un aviso obligatorio, indicá un código de versión mínimo mayor a 0."
            return false
        }
        if (recommendedVersionCode > 0 && minimumVersionCode > 0 && minimumVersionCode > recommendedVersionCode) {
            _actionFeedback.value = "El código mínimo no puede ser mayor al recomendado."
            return false
        }
        if (scope == AnnouncementScope.STORE && targetStoreId.isBlank()) {
            _actionFeedback.value = "Seleccioná una tienda para este alcance."
            return false
        }
        val nowMs = System.currentTimeMillis()
        val announcementId = existingId?.trim()?.takeIf { it.isNotBlank() } ?: "ann_$nowMs"
        val announcement = AppAnnouncementConfig(
            id = announcementId,
            active = active,
            levelRaw = level.name,
            targetScope = scope.name,
            targetStoreId = if (scope == AnnouncementScope.STORE) targetStoreId.trim() else "",
            recommendedVersionName = recommendedVersionName.trim(),
            recommendedVersionCode = recommendedVersionCode.coerceAtLeast(0),
            minimumVersionName = minimumVersionName.trim(),
            minimumVersionCode = minimumVersionCode.coerceAtLeast(0),
            title = cleanTitle,
            message = cleanMsg.ifBlank { "Nueva actualización disponible en Kazita." },
            downloadUrl = downloadUrl.trim().ifBlank { KazitaSampleData.effectiveHostingBaseUrl() },
            publishedAtMs = nowMs
        )
        _announcements.value = (listOf(announcement) + _announcements.value.filterNot { it.id == announcement.id })
            .sortedByDescending { it.publishedAtMs }
        emitPlatformAudit("ANNOUNCEMENT_PUBLISHED", announcement.id, "Aviso ${level.label} (${if (active) "activo" else "inactivo"}): $cleanTitle")
        persistLocal()
        _actionFeedback.value = if (active) "Aviso '${level.label}' publicado." else "Aviso guardado como desactivado."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                val res = cloudRepo.publishAnnouncement(announcement)
                if (res.isFailure) {
                    _actionFeedback.value = "Error publicando aviso: ${res.exceptionOrNull()?.message}"
                }
            }
        }
        return true
    }

    fun toggleAnnouncementActive(announcementId: String, active: Boolean) {
        val target = _announcements.value.firstOrNull { it.id == announcementId } ?: return
        val updated = target.copy(active = active)
        _announcements.value = _announcements.value.map { if (it.id == announcementId) updated else it }
        emitPlatformAudit(
            "ANNOUNCEMENT_TOGGLED",
            announcementId,
            "Aviso '${target.title}' ${if (active) "activado" else "desactivado"}"
        )
        persistLocal()
        _actionFeedback.value = if (active) "Aviso activado." else "Aviso desactivado."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                val res = cloudRepo.setAnnouncementActive(announcementId, active)
                if (res.isFailure) {
                    _announcements.value = _announcements.value.map { if (it.id == announcementId) target else it }
                    persistLocal()
                    _actionFeedback.value = "No se pudo actualizar el aviso: ${res.exceptionOrNull()?.message}"
                }
            }
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        val target = _announcements.value.firstOrNull { it.id == announcementId } ?: return
        val previous = _announcements.value
        _announcements.value = previous.filterNot { it.id == announcementId }
        emitPlatformAudit("ANNOUNCEMENT_DELETED", announcementId, "Aviso '${target.title}' eliminado")
        persistLocal()
        _actionFeedback.value = "Aviso eliminado."

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                val res = cloudRepo.deleteAnnouncement(announcementId)
                if (res.isFailure) {
                    _announcements.value = previous
                    persistLocal()
                    _actionFeedback.value = "No se pudo eliminar el aviso: ${res.exceptionOrNull()?.message}"
                }
            }
        }
    }

    fun savePublicBaseUrl(rawUrl: String) {
        if (_sessionUser.value?.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el Superusuario puede cambiar el enlace público de Kazita."
            return
        }
        val trimmed = rawUrl.trim()
        if (trimmed.length < 8 || !trimmed.contains(".")) {
            _actionFeedback.value = "Ingresa una URL válida (ej: https://elizondo17.github.io/Kazita-app/)."
            return
        }
        val normalized = trimmed
            .let { if (it.startsWith("https://", ignoreCase = true)) it else "https://${it.removePrefix("http://")}" }
            .let { if (it.endsWith("/")) it else "$it/" }

        KazitaSampleData.updateRemoteHostingBaseUrl(normalized)
        _publicBaseUrl.value = KazitaSampleData.effectiveHostingBaseUrl()
        emitPlatformAudit("PUBLIC_URL_UPDATED", KazitaSampleData.APP_CONFIG_DOC, "Enlace público actualizado a $normalized")
        persistLocal()
        _actionFeedback.value = "Enlace público actualizado: $normalized"

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                val res = cloudRepo.savePublicBaseUrl(normalized)
                if (res.isFailure) {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error guardando app_config/kazita."
                }
            }
        }
    }

    fun saveSuperuserWhatsapp(rawPhone: String): Boolean {
        val user = _sessionUser.value ?: return false
        if (user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el Superusuario puede configurar el WhatsApp de soporte."
            return false
        }
        val normResult = normalizeAndValidateWhatsappPhone(rawPhone)
        val normalizedDigits = when (normResult) {
            is WhatsappNormalizationResult.Valid -> normResult.digits
            is WhatsappNormalizationResult.MissingCountryCode -> {
                _actionFeedback.value = normResult.message
                return false
            }
            is WhatsappNormalizationResult.Invalid -> {
                _actionFeedback.value = normResult.message
                return false
            }
        }
        val previous = _superuserWhatsapp.value
        _superuserWhatsapp.value = normalizedDigits
        emitPlatformAudit(
            "SUPERUSER_WHATSAPP_UPDATED",
            KazitaSampleData.APP_CONFIG_CONTACT_DOC,
            if (normalizedDigits.isBlank()) "WhatsApp de soporte eliminado." else "WhatsApp de soporte actualizado."
        )
        _actionFeedback.value = if (normalizedDigits.isBlank()) {
            "WhatsApp del superusuario eliminado."
        } else {
            "WhatsApp del superusuario guardado (+$normalizedDigits)."
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveSuperuserWhatsapp(normalizedDigits)
                if (res.isFailure) {
                    _superuserWhatsapp.value = previous
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error guardando app_config/contact."
                }
            }
        }
        return true
    }

    fun buildPendingReviewWhatsappMessage(): String {
        val sol = _mySolicitud.value
        val user = _sessionUser.value
        val email = sol?.correo?.takeIf { it.isNotBlank() } ?: user?.email.orEmpty()
        val name = sol?.nombre?.takeIf { it.isNotBlank() } ?: user?.displayName.orEmpty()
        return buildPendingReviewWhatsappMessage(name = name, email = email)
    }

    fun buildPendingReviewWhatsappUrl(): String? {
        val sol = _mySolicitud.value
        val user = _sessionUser.value
        val email = sol?.correo?.takeIf { it.isNotBlank() } ?: user?.email.orEmpty()
        val name = sol?.nombre?.takeIf { it.isNotBlank() } ?: user?.displayName.orEmpty()
        return buildPendingReviewWhatsappUrl(
            rawPhone = _superuserWhatsapp.value,
            name = name,
            email = email
        )
    }

    // ==================== FASE 5: COMPARTIR APP & SOLICITUDES DE TIENDA ====================

    fun buildAppShareUrl(): String {
        val base = KazitaSampleData.effectiveHostingBaseUrl()
        val user = _sessionUser.value ?: return base
        if (user.role == KazitaRole.SUPERUSER && _showSuperuserMasterPanel.value) {
            return base
        }
        if (user.role == KazitaRole.SELLER) {
            return ""
        }
        val store = resolveActiveStore() ?: return base
        return "${base}?tienda=${store.effectiveStoreCode()}"
    }

    fun buildAppShareText(): String {
        val url = buildAppShareUrl()
        if (url.isBlank()) return ""
        return "Descarga Kazita para Android:\n$url"
    }

    fun buildPublicCatalogUrl(store: StoreSummary, seller: StoreMember?): String {
        val base = "${KazitaSampleData.effectivePublicCatalogBaseUrl()}?tienda=${store.effectiveStoreCode()}"
        val sellerCode = seller?.effectiveSellerCode()?.trim().orEmpty()
        return if (sellerCode.isNotBlank()) "$base&v=$sellerCode" else base
    }

    fun buildPermanentCatalogQrUrl(store: StoreSummary): String =
        com.example.data.model.buildPermanentCatalogQrUrl(
            baseUrl = _publicBaseUrl.value,
            storeCode = store.effectiveStoreCode()
        )

    fun buildPermanentStoreCardQrUrl(store: StoreSummary): String =
        com.example.data.model.buildPermanentStoreCardQrUrl(
            baseUrl = _publicBaseUrl.value,
            storeCode = store.effectiveStoreCode()
        )

    fun buildPermanentQrUrlForTarget(store: StoreSummary, target: QrPosterTarget): String =
        com.example.data.model.buildPermanentQrUrlForTarget(
            baseUrl = _publicBaseUrl.value,
            storeCode = store.effectiveStoreCode(),
            target = target
        )

    fun saveStorePublicProfile(
        profile: StorePublicProfile,
        onResult: ((Result<StorePublicProfile>) -> Unit)? = null
    ): Boolean {
        val user = _sessionUser.value ?: run {
            _actionFeedback.value = "Iniciá sesión para guardar la tarjeta de la tienda."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden editar la tarjeta."
            return false
        }
        val nowMs = System.currentTimeMillis()
        val prevCodes = _publishedCatalogSnapshot.value
            ?.takeIf { it.storeId == store.id }
            ?.previousCodes
            .orEmpty()
        val clean = profile.copy(
            storeId = store.id,
            storeCode = store.effectiveStoreCode(),
            previousCodes = (profile.previousCodes + prevCodes).distinct().take(5),
            storeName = store.name,
            logoUrl = com.example.data.model.sanitizeHttpsUrl(store.customLogoUri),
            primaryColorHex = String.format(java.util.Locale.ROOT, "#%06X", 0xFFFFFF and store.primaryColorHex.toInt()),
            accentColorHex = String.format(java.util.Locale.ROOT, "#%06X", 0xFFFFFF and store.accentColorHex.toInt()),
            kazitaBrandHidden = store.kazitaBrandHidden,
            active = true,
            expiresAtMs = store.expiresAtMs,
            updatedAtMs = nowMs
        ).sanitized(store.id)
        val previous = _publicProfile.value
        _publicProfile.value = clean
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.savePublicProfile(clean)
                if (res.isFailure) {
                    _publicProfile.value = previous
                    val msg = res.exceptionOrNull()?.message ?: "No se pudo guardar la tarjeta."
                    _actionFeedback.value = msg
                    onResult?.invoke(Result.failure(res.exceptionOrNull() ?: IllegalStateException(msg)))
                } else {
                    val saved = res.getOrDefault(clean)
                    _publicProfile.value = saved
                    _actionFeedback.value = getApplication<Application>().getString(R.string.store_card_saved_ok)
                    onResult?.invoke(Result.success(saved))
                }
            }
        } else {
            _actionFeedback.value = getApplication<Application>().getString(R.string.store_card_saved_ok)
            onResult?.invoke(Result.success(clean))
        }
        return true
    }

    fun addWaitlistEntry(
        productId: String,
        productNameSnapshot: String,
        customerName: String,
        customerPhone: String,
        quantity: Int = 1,
        clientId: String = "",
        note: String = ""
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val cleanName = customerName.trim().take(80)
        val cleanPhone = customerPhone.trim().take(30)
        val cleanPid = productId.trim().take(100)
        if (cleanPid.isBlank()) {
            _actionFeedback.value = "Elegí un producto para la lista de espera."
            return false
        }
        if (cleanName.isBlank() && cleanPhone.isBlank()) {
            _actionFeedback.value = "Ingresá el nombre o teléfono del cliente."
            return false
        }
        val phoneDigits = cleanPhone.filter { it.isDigit() }
        if (cleanPhone.isNotBlank() && phoneDigits.length < 6) {
            _actionFeedback.value = "Revisá el teléfono (mínimo 6 dígitos)."
            return false
        }
        val nowMs = System.currentTimeMillis()
        val entry = WaitlistEntry(
            id = "wl_${nowMs}_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            productId = cleanPid,
            productNameSnapshot = productNameSnapshot.trim().take(120),
            clientId = clientId.trim().take(100),
            customerName = cleanName,
            customerPhone = cleanPhone,
            quantity = quantity.coerceIn(1, 999),
            statusRaw = WaitlistStatus.ESPERANDO.name,
            note = note.trim().take(240),
            createdAtMs = nowMs,
            updatedAtMs = nowMs,
            recordedByUid = user.uid,
            recordedByEmail = user.email.trim().lowercase(),
            recordedByName = user.displayName.trim().take(80)
        )
        _waitlistEntries.value = listOf(entry) + _waitlistEntries.value
        _actionFeedback.value = getApplication<Application>().getString(R.string.waitlist_saved_toast)
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveWaitlistEntry(store.id, entry)
                if (res.isFailure) {
                    _waitlistEntries.value = _waitlistEntries.value.filterNot { it.id == entry.id }
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar en lista de espera."
                }
            }
        }
        return true
    }

    fun updateWaitlistStatus(entryId: String, nextStatus: WaitlistStatus): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val current = _waitlistEntries.value.firstOrNull { it.id == entryId && it.storeId == store.id } ?: return false
        if (user.role == KazitaRole.SELLER && !current.recordedByEmail.equals(user.email, ignoreCase = true)) {
            _actionFeedback.value = "Solo podés actualizar los avisos que anotaste vos."
            return false
        }
        val nowMs = System.currentTimeMillis()
        val notifiedAt = if (nextStatus == WaitlistStatus.AVISADO) nowMs else current.notifiedAtMs
        val updated = current.copy(
            statusRaw = nextStatus.name,
            notifiedAtMs = notifiedAt,
            updatedAtMs = nowMs
        )
        _waitlistEntries.value = _waitlistEntries.value.map { if (it.id == entryId) updated else it }
        _restockWaitlistAlert.value?.let { alert ->
            if (nextStatus != WaitlistStatus.ESPERANDO) {
                val remaining = alert.entries.filterNot { it.id == entryId }
                _restockWaitlistAlert.value = if (remaining.isEmpty()) null else alert.copy(entries = remaining)
            }
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateWaitlistStatus(
                    storeId = store.id,
                    entryId = entryId,
                    nextStatus = nextStatus,
                    notifiedAtMs = if (nextStatus == WaitlistStatus.AVISADO) nowMs else null
                )
                if (res.isFailure) {
                    _waitlistEntries.value = _waitlistEntries.value.map { if (it.id == entryId) current else it }
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo actualizar el estado."
                }
            }
        }
        return true
    }

    fun dismissRestockWaitlistAlert() {
        _restockWaitlistAlert.value = null
    }

    private fun checkAndTriggerRestockWaitlistAlert(
        storeId: String,
        productId: String,
        productName: String,
        previousStock: Int,
        newStock: Int
    ) {
        if (!detectProductRestockCrossing(previousStock, newStock)) return
        val user = _sessionUser.value ?: return
        val localWaiting = _waitlistEntries.value.filter {
            it.storeId == storeId &&
                it.productId == productId &&
                it.status == WaitlistStatus.ESPERANDO &&
                (user.role != KazitaRole.SELLER || it.recordedByEmail.equals(user.email, ignoreCase = true))
        }
        if (localWaiting.isNotEmpty()) {
            _restockWaitlistAlert.value = RestockWaitlistAlert(
                productId = productId,
                productName = productName,
                entries = localWaiting
            )
            return
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.fetchWaitingEntriesForProduct(
                    storeId = storeId,
                    productId = productId,
                    isSellerOnly = user.role == KazitaRole.SELLER,
                    userEmail = user.email
                )
                val fetched = res.getOrDefault(emptyList())
                if (fetched.isNotEmpty()) {
                    _restockWaitlistAlert.value = RestockWaitlistAlert(
                        productId = productId,
                        productName = productName,
                        entries = fetched
                    )
                }
            }
        }
    }

    fun refreshLocalPosterSettingsForActiveStore() {
        val store = resolveActiveStore() ?: return
        viewModelScope.launch {
            val loaded = runCatching { userPrefsStore.loadPosterSettings(store.id) }
                .getOrDefault(StoreQrPosterSettings(storeId = store.id))
            _activeStorePosterSettings.value = loaded.sanitized(store.id)
        }
    }

    fun saveStorePosterSettings(settings: StoreQrPosterSettings): Boolean {
        val user = _sessionUser.value ?: run {
            _actionFeedback.value = "Iniciá sesión para guardar la configuración del cartel."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o admin pueden modificar el cartel."
            return false
        }
        val nowMs = System.currentTimeMillis()
        val clean = settings.sanitized(store.id).copy(updatedAtMs = nowMs)
        val previous = _activeStorePosterSettings.value
        _activeStorePosterSettings.value = clean
        viewModelScope.launch {
            runCatching { userPrefsStore.savePosterSettings(store.id, clean) }
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.savePosterSettings(store.id, clean)
                if (res.isFailure) {
                    _activeStorePosterSettings.value = previous
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo guardar la configuración del cartel."
                } else {
                    _actionFeedback.value = "Cartel guardado para todo el equipo."
                }
            }
        } else {
            _actionFeedback.value = "Cartel guardado en este dispositivo."
        }
        return true
    }

    fun refreshLocalBrandingForActiveStore() {
        val store = resolveActiveStore() ?: return
        viewModelScope.launch {
            val loaded = runCatching { userPrefsStore.loadBrandingSettings(store.id) }.getOrNull()
            if (loaded != null) {
                _activeStoreBranding.value = loaded.copy(storeId = store.id).normalized()
                _hasSavedBrandingForActiveStore.value = true
            } else {
                _activeStoreBranding.value = StoreBrandingConfig.migrateFromLegacySocialPrefs(
                    storeId = store.id,
                    legacy = _socialPostPrefs.value,
                    hasCustomStoreLogo = store.customLogoUri.isNotBlank()
                )
                _hasSavedBrandingForActiveStore.value = false
            }
        }
    }

    fun effectiveBrandingForStore(store: StoreSummary): StoreBrandingConfig {
        val cur = _activeStoreBranding.value
        return if (cur.storeId == store.id) {
            cur.normalized()
        } else {
            StoreBrandingConfig.migrateFromLegacySocialPrefs(
                storeId = store.id,
                legacy = _socialPostPrefs.value,
                hasCustomStoreLogo = store.customLogoUri.isNotBlank()
            )
        }
    }

    fun saveStoreBranding(config: StoreBrandingConfig): Boolean {
        val user = _sessionUser.value ?: run {
            _actionFeedback.value = "Iniciá sesión para guardar el logo y marca de agua."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o admin pueden modificar el logo y marca de agua."
            return false
        }
        val nowMs = System.currentTimeMillis()
        val clean = config.copy(storeId = store.id, updatedAtMs = nowMs).normalized()
        val previous = _activeStoreBranding.value
        val hadPrev = _hasSavedBrandingForActiveStore.value
        _activeStoreBranding.value = clean
        _hasSavedBrandingForActiveStore.value = true
        viewModelScope.launch {
            runCatching { userPrefsStore.saveBrandingSettings(store.id, clean) }
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveBrandingSettings(store.id, clean)
                if (res.isFailure) {
                    _activeStoreBranding.value = previous
                    _hasSavedBrandingForActiveStore.value = hadPrev
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo guardar la marca de agua."
                } else {
                    _actionFeedback.value = "Logo y marca de agua guardados para todo el equipo."
                }
            }
        } else {
            _actionFeedback.value = "Logo y marca de agua guardados en este dispositivo."
        }
        return true
    }

    // ==================== A. PLAN DE CUOTAS ====================

    fun saveSaleInstallmentPlan(
        saleId: String,
        count: Int,
        firstDueAtMs: Long,
        frequency: com.example.data.model.InstallmentFrequency,
        downPayment: Double = 0.0,
        surchargeAmount: Double = 0.0
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val sale = _sales.value.firstOrNull { it.id == saleId && it.storeId == store.id } ?: run {
            _actionFeedback.value = "No encontramos esa venta."
            return false
        }
        val isOwnSale = sale.sellerEmail.equals(user.email, ignoreCase = true)
        if (!user.role.isStoreManager && !isOwnSale) {
            _actionFeedback.value = "Solo podés armar cuotas en tus propias ventas."
            return false
        }
        if (!user.role.isStoreManager) {
            val hasPriorPayments = _salePayments.value.any { it.saleId == sale.id && !it.isVoidEntry }
            if (sale.installmentPlan != null || hasPriorPayments) {
                _actionFeedback.value = "Solo dueño o admin pueden modificar un plan ya creado o con cobros."
                return false
            }
        }
        val balance = sale.resolvedBalancePending()
        if (balance <= 0.01) {
            _actionFeedback.value = "Esta venta no tiene saldo pendiente para pasar a cuotas."
            return false
        }
        val nowMs = System.currentTimeMillis()
        val plan = com.example.data.model.buildInstallmentPlan(
            saleBalance = balance,
            count = count,
            firstDueAtMs = firstDueAtMs,
            frequency = frequency,
            downPayment = downPayment.coerceIn(0.0, balance),
            surchargeAmount = surchargeAmount.coerceAtLeast(0.0),
            createdBy = user.email.trim().lowercase(),
            createdAtMs = nowMs
        )
        val expectedBalance = (balance - plan.downPayment).coerceAtLeast(0.0)
        val validationError = com.example.data.model.validateInstallmentPlan(plan, expectedBalance)
        if (validationError != null) {
            _actionFeedback.value = validationError
            return false
        }

        val prevSales = _sales.value
        _sales.value = prevSales.map { s ->
            if (s.id == sale.id) s.copy(installmentPlan = plan, updatedAtMs = nowMs) else s
        }
        persistLocal()
        _actionFeedback.value = "Plan de ${plan.count} cuotas guardado (${plan.frequency.label})."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveSaleInstallmentPlan(store.id, sale.id, plan)
                if (res.isFailure) {
                    _sales.value = prevSales
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo guardar el plan de cuotas."
                }
            }
        }
        return true
    }

    // ==================== B. COBRO RÁPIDO ====================

    fun saveStorePaymentInfo(info: com.example.data.model.StorePaymentInfo): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden editar los datos de cobro."
            return false
        }
        val validationError = com.example.data.model.validateStorePaymentInfo(info)
        if (validationError != null) {
            _actionFeedback.value = validationError
            return false
        }
        val nowMs = System.currentTimeMillis()
        val clean = info.normalized().copy(storeId = store.id, updatedAtMs = nowMs)
        val prev = _activeStorePaymentInfo.value
        _activeStorePaymentInfo.value = clean
        viewModelScope.launch {
            runCatching { userPrefsStore.saveStorePaymentInfo(store.id, clean) }
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveStorePaymentInfo(store.id, clean)
                if (res.isFailure) {
                    _activeStorePaymentInfo.value = prev
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudieron guardar los datos de cobro."
                } else {
                    _actionFeedback.value = "Datos de cobro guardados para todo el equipo."
                }
            }
        } else {
            _actionFeedback.value = "Datos de cobro guardados en este dispositivo."
        }
        return true
    }

    fun savePaymentMethodsSettings(settings: com.example.data.model.PaymentMethodsSettings): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = getApplication<Application>().getString(R.string.payment_methods_readonly_notice)
            return false
        }
        val validationError = com.example.data.model.validatePaymentMethodsSettings(settings)
        if (validationError != null) {
            _actionFeedback.value = validationError
            return false
        }
        val nowMs = System.currentTimeMillis()
        val clean = settings.copy(
            storeId = store.id,
            methods = settings.methods.take(com.example.data.model.MAX_PAYMENT_METHODS_CONFIG).map { it.normalized() },
            updatedAtMs = nowMs
        )
        val prev = _activeStorePaymentMethodsSettings.value
        _activeStorePaymentMethodsSettings.value = clean
        viewModelScope.launch {
            runCatching { userPrefsStore.savePaymentMethodsSettings(store.id, clean) }
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.savePaymentMethodsSettings(store.id, clean)
                if (res.isFailure) {
                    _activeStorePaymentMethodsSettings.value = prev
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudieron guardar los medios de pago."
                } else {
                    _actionFeedback.value = getApplication<Application>().getString(R.string.payment_methods_saved_feedback)
                }
            }
        } else {
            _actionFeedback.value = getApplication<Application>().getString(R.string.payment_methods_saved_feedback)
        }
        return true
    }

    // ==================== C. VALES DE REGALO ====================

    fun clearValidatedGiftCard() {
        _validatedGiftCardCheck.value = null
    }

    fun validateGiftCardForSale(rawCode: String, saleTotal: Double) {
        val user = _sessionUser.value ?: return
        val store = resolveActiveUnblockedStore() ?: return
        val code = com.example.data.model.normalizeGiftCardCode(rawCode)
        if (code.length != com.example.data.model.GIFT_CARD_CODE_LENGTH) {
            _validatedGiftCardCheck.value = com.example.data.model.GiftCardRedemptionCheck.Invalid(
                "El código del vale tiene que tener 10 caracteres."
            )
            return
        }
        if (_isOffline.value && user.isCloudAuthenticated) {
            _validatedGiftCardCheck.value = com.example.data.model.validateGiftCardRedemption(
                card = null,
                saleTotal = saleTotal,
                isOnline = false
            )
            return
        }
        if (!user.isCloudAuthenticated) {
            val localCard = _giftCards.value.firstOrNull {
                it.storeId == store.id && it.code.equals(code, ignoreCase = true)
            }
            _validatedGiftCardCheck.value = com.example.data.model.validateGiftCardRedemption(
                card = localCard,
                saleTotal = saleTotal,
                isOnline = !_isOffline.value
            )
            return
        }
        _isValidatingGiftCard.value = true
        viewModelScope.launch {
            val res = cloudRepo.fetchGiftCardOnline(store.id, code)
            _isValidatingGiftCard.value = false
            if (res.isFailure) {
                _validatedGiftCardCheck.value = com.example.data.model.GiftCardRedemptionCheck.Invalid(
                    res.exceptionOrNull()?.message ?: "Necesitás conexión para verificar el vale."
                )
            } else {
                _validatedGiftCardCheck.value = com.example.data.model.validateGiftCardRedemption(
                    card = res.getOrNull(),
                    saleTotal = saleTotal,
                    isOnline = true
                )
            }
        }
    }

    fun sellGiftCard(
        amount: Double,
        expiresAtMs: Long,
        buyerName: String,
        recipientName: String,
        paymentMethod: SalePaymentMethod
    ): com.example.data.model.GiftCardRecord? {
        val user = _sessionUser.value ?: return null
        val store = resolveActiveUnblockedStore() ?: return null
        val cleanAmount = com.example.data.model.roundMoney(amount)
        if (cleanAmount <= 0.01) {
            _actionFeedback.value = "El monto del vale tiene que ser mayor a $0."
            return null
        }
        val seller = resolveActiveSellerMember(store.id) ?: return null
        val nowMs = System.currentTimeMillis()
        val existingCodes = _giftCards.value.map { it.code }.toSet()
        var code = com.example.data.model.generateGiftCardCode()
        var guard = 0
        while (code in existingCodes && guard < 10) {
            code = com.example.data.model.generateGiftCardCode()
            guard++
        }
        val originSaleId = "sale_gc_${UUID.randomUUID().toString().take(8)}"
        val safeExpiry = if (expiresAtMs > nowMs) expiresAtMs else com.example.data.model.defaultGiftCardExpiryMs(nowMs)
        val card = com.example.data.model.GiftCardRecord(
            code = code,
            storeId = store.id,
            amount = cleanAmount,
            balance = cleanAmount,
            expiresAtMs = safeExpiry,
            statusRaw = com.example.data.model.GiftCardStatus.ACTIVE.name,
            originSaleId = originSaleId,
            buyerName = buyerName.trim().take(80),
            recipientName = recipientName.trim().take(80),
            createdByUid = user.uid,
            createdByEmail = user.email.trim().lowercase(),
            createdByName = user.displayName.trim().take(60),
            createdAtMs = nowMs,
            updatedAtMs = nowMs
        )
        val originSale = KazitaSale(
            id = originSaleId,
            storeId = store.id,
            sellerId = seller.id,
            sellerEmail = seller.email.ifBlank { user.email }.trim().lowercase(),
            sellerName = sanitizeMemberDisplayName(seller.name, fallback = "Equipo"),
            itemsSummary = "Vale de regalo $code",
            lineItems = emptyList(),
            totalAmount = cleanAmount,
            paymentMethodRaw = if (paymentMethod == SalePaymentMethod.VALE) SalePaymentMethod.EFECTIVO.name else paymentMethod.name,
            paymentStatusRaw = SalePaymentStatus.PAGADA.name,
            amountPaid = cleanAmount,
            balancePending = 0.0,
            clientName = buyerName.trim().take(80),
            sellerProfitEarned = 0.0,
            source = com.example.data.model.GIFT_CARD_SALE_SOURCE,
            sourceRef = code,
            giftCardCode = code,
            createdAtMs = nowMs,
            updatedAtMs = nowMs
        )

        val prevCards = _giftCards.value
        val prevSales = _sales.value
        _giftCards.value = listOf(card) + prevCards
        _sales.value = listOf(originSale) + prevSales
        persistLocal()
        viewModelScope.launch {
            runCatching { userPrefsStore.saveGiftCards(store.id, _giftCards.value.filter { it.storeId == store.id }) }
        }
        _actionFeedback.value = "Vale $code creado por ${formatCurrency(cleanAmount)}."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.createGiftCardWithSaleBatch(store.id, card, originSale)
                if (res.isFailure) {
                    _giftCards.value = prevCards
                    _sales.value = prevSales
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo guardar el vale de regalo."
                }
            }
        }
        return card
    }

    fun voidGiftCard(code: String, reason: String = ""): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden anular un vale."
            return false
        }
        val cleanCode = com.example.data.model.normalizeGiftCardCode(code)
        val prev = _giftCards.value
        val target = prev.firstOrNull { it.storeId == store.id && it.code == cleanCode } ?: return false
        if (target.rawStatus == com.example.data.model.GiftCardStatus.VOIDED) return false
        val nowMs = System.currentTimeMillis()
        val updatedList = prev.map { c ->
            if (c.storeId == store.id && c.code == cleanCode) {
                c.copy(
                    statusRaw = com.example.data.model.GiftCardStatus.VOIDED.name,
                    voidedAtMs = nowMs,
                    voidedBy = user.email.trim().lowercase(),
                    voidReason = reason.trim().take(160),
                    updatedAtMs = nowMs
                )
            } else c
        }
        _giftCards.value = updatedList
        viewModelScope.launch {
            runCatching { userPrefsStore.saveGiftCards(store.id, updatedList.filter { it.storeId == store.id }) }
        }
        _actionFeedback.value = "Vale $cleanCode anulado."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.voidGiftCard(store.id, cleanCode, user.email, reason)
                if (res.isFailure) {
                    _giftCards.value = prev
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo anular el vale."
                }
            }
        }
        return true
    }

    fun changeStoreCodeBySuperuser(storeId: String, newCodeRaw: String): Boolean {
        val user = _sessionUser.value ?: return false
        if (user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el Superusuario puede cambiar el código de una tienda."
            return false
        }
        val store = _stores.value.firstOrNull { it.id == storeId } ?: return false
        val oldCode = store.effectiveStoreCode()
        val newCode = newCodeRaw.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
        if (newCode.length !in 4..12) {
            _actionFeedback.value = "El código debe tener entre 4 y 12 caracteres (A-Z, 0-9 o -)."
            return false
        }
        if (newCode == oldCode) {
            _actionFeedback.value = "El código es igual al actual."
            return false
        }
        if (_stores.value.any { it.id != storeId && it.effectiveStoreCode().equals(newCode, ignoreCase = true) }) {
            _actionFeedback.value = "Ese código ya pertenece a otra tienda."
            return false
        }
        val previousStores = _stores.value
        val previousSnap = _publishedCatalogSnapshot.value
        val nextPrevCodes = appendPreviousStoreCode(
            existing = previousSnap?.takeIf { it.storeId == storeId }?.previousCodes.orEmpty(),
            oldCode = oldCode,
            newCode = newCode
        )
        _stores.value = _stores.value.map {
            if (it.id == storeId) it.copy(storeCode = newCode) else it
        }
        if (previousSnap?.storeId == storeId) {
            _publishedCatalogSnapshot.value = previousSnap.copy(
                storeCode = newCode,
                previousCodes = nextPrevCodes
            )
        }
        _publicProfile.value?.takeIf { it.storeId == storeId }?.let { prof ->
            _publicProfile.value = prof.copy(
                storeCode = newCode,
                previousCodes = appendPreviousStoreCode(prof.previousCodes, oldCode, newCode)
            )
        }
        persistLocal()
        emitPlatformAudit(
            "STORE_CODE_CHANGED",
            storeId,
            "Código cambiado de $oldCode a $newCode (alias conservados: ${nextPrevCodes.joinToString(",")})"
        )
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.changeStoreCodeBySuperuser(store, newCode)
                if (res.isFailure) {
                    _stores.value = previousStores
                    _publishedCatalogSnapshot.value = previousSnap
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo cambiar el código de la tienda."
                } else {
                    val savedPrev = res.getOrNull().orEmpty()
                    val currentSnap = _publishedCatalogSnapshot.value
                    if (currentSnap?.storeId == storeId) {
                        _publishedCatalogSnapshot.value = currentSnap.copy(
                            storeCode = newCode,
                            previousCodes = savedPrev
                        )
                    }
                    _actionFeedback.value = "Código actualizado a $newCode. Los carteles impresos con el código anterior seguirán funcionando."
                }
            }
        } else {
            _actionFeedback.value = "Código actualizado a $newCode. Los carteles impresos con el código anterior seguirán funcionando."
        }
        return true
    }

    fun approveStoreSolicitudByOwner(
        solicitud: AccessSolicitud,
        assignedRole: StoreMemberRole = StoreMemberRole.SELLER
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val callerIsSuper = user.role == KazitaRole.SUPERUSER
        val callerIsOwnerOrSuper = user.role == KazitaRole.OWNER || callerIsSuper
        if (!callerIsOwnerOrSuper) {
            _actionFeedback.value = "Solo el dueño de la tienda puede aprobar solicitudes de ingreso."
            return false
        }
        if (assignedRole == StoreMemberRole.OWNER && !callerIsSuper) {
            _actionFeedback.value = "Solo el Superusuario puede habilitar otro Dueño."
            return false
        }
        val cleanEmail = solicitud.correo.trim().lowercase()
        val cleanName = sanitizeMemberDisplayName(solicitud.nombre, fallback = cleanEmail.substringBefore("@"))
        if (!cleanEmail.contains("@")) {
            _actionFeedback.value = "Correo de solicitud inválido."
            return false
        }
        if (assignedRole == StoreMemberRole.OWNER && emailOwnsAnotherStoreLocally(cleanEmail, excludeStoreId = store.id)) {
            _actionFeedback.value = "$cleanEmail ya es dueño de otra tienda."
            return false
        }

        val currentStoreMembers = _members.value.filter { it.storeId == store.id }
        val existingMember = currentStoreMembers.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
        val sellerCode = existingMember?.effectiveSellerCode()?.takeIf { it.isNotBlank() } ?: generateRandomCode(7)
        val member = (existingMember ?: StoreMember(
            id = "mem_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id
        )).copy(
            uid = solicitud.uid.ifBlank { existingMember?.uid.orEmpty() },
            name = cleanName,
            email = cleanEmail,
            roleRaw = assignedRole.name,
            sellerCode = sellerCode,
            catalogCode = sellerCode,
            active = true,
            enabled = true
        )

        val candidateMembers = if (existingMember == null) {
            currentStoreMembers + member
        } else {
            currentStoreMembers.map { if (it.id == member.id) member else it }
        }
        val rebuiltStore = rebuildStoreMemberLists(store, candidateMembers)
        if (rebuiltStore.currentOwnersCount > store.maxOwners) {
            _actionFeedback.value = "Cupo de Dueños lleno (${store.maxOwners})."
            return false
        }
        if (rebuiltStore.currentAdminsCount > store.maxAdmins) {
            _actionFeedback.value = "Cupo de Administradores lleno (${store.maxAdmins})."
            return false
        }
        if (rebuiltStore.currentSellersCount > store.maxSellers) {
            _actionFeedback.value = "Cupo de Vendedores lleno (${store.maxSellers})."
            return false
        }

        val claimOp = if (assignedRole == StoreMemberRole.OWNER && existingMember?.role != StoreMemberRole.OWNER) {
            OwnerClaimOp.CLAIM
        } else {
            OwnerClaimOp.NONE
        }

        val nextAllMembers = if (existingMember == null) {
            _members.value + member
        } else {
            _members.value.map { if (it.id == member.id) member else it }
        }

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.approveStoreTargetedSolicitudAtomic(
                    solicitud = solicitud,
                    updatedStore = rebuiltStore,
                    newMember = member,
                    ownerClaimOp = claimOp
                )
                if (res.isSuccess) {
                    _members.value = nextAllMembers
                    _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
                    _solicitudes.value = _solicitudes.value.map {
                        if (it.id == solicitud.id) it.copy(estado = SolicitudStatus.APROBADA.raw, assignedStoreId = store.id) else it
                    }
                    _storeTargetedSolicitudes.value = _storeTargetedSolicitudes.value.map {
                        if (it.id == solicitud.id) it.copy(estado = SolicitudStatus.APROBADA.raw, assignedStoreId = store.id) else it
                    }
                    emitStoreAudit(store.id, "STORE_SOLICITUDE_APPROVED", member.id, "Ingreso aprobado para $cleanEmail como ${assignedRole.label}.")
                    persistLocal()
                    _actionFeedback.value = "$cleanName ingresado como ${assignedRole.label} en ${store.name}."
                } else {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al aprobar solicitud de tienda."
                }
            }
        } else {
            _members.value = nextAllMembers
            _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
            _solicitudes.value = _solicitudes.value.map {
                if (it.id == solicitud.id) it.copy(estado = SolicitudStatus.APROBADA.raw, assignedStoreId = store.id) else it
            }
            emitStoreAudit(store.id, "STORE_SOLICITUDE_APPROVED", member.id, "Ingreso aprobado para $cleanEmail como ${assignedRole.label}.")
            persistLocal()
            _actionFeedback.value = "$cleanName ingresado como ${assignedRole.label} en ${store.name}."
        }
        return true
    }

    fun rejectStoreSolicitudByOwner(solicitudId: String, reason: String = "Solicitud rechazada por el dueño de la tienda.") {
        val user = _sessionUser.value ?: return
        val store = resolveActiveUnblockedStore() ?: return
        if (user.role != KazitaRole.OWNER && user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el dueño puede rechazar solicitudes de su tienda."
            return
        }
        val targetSol = _storeTargetedSolicitudes.value.firstOrNull { it.id == solicitudId }
            ?: _solicitudes.value.firstOrNull { it.id == solicitudId }
        val cleanReason = reason.trim().ifBlank { "Solicitud rechazada por el dueño de la tienda." }.take(200)
        val useCloudWorkflow = user.isCloudAuthenticated || forceCloudSolicitudWorkflowForTesting
        if (useCloudWorkflow) {
            viewModelScope.launch {
                runCloudRejectWorkflow(
                    solicitudId = solicitudId,
                    targetEmail = normalizeGoogleEmail(targetSol?.correo.orEmpty()),
                    applicantName = targetSol?.nombre.orEmpty(),
                    cleanReason = cleanReason,
                    storeIdForOwnerScope = store.id
                )
            }
        } else {
            applyRejectedSolicitudLocally(solicitudId, cleanReason, storeIdForOwnerScope = store.id)
            _actionFeedback.value = "Solicitud rechazada."
        }
    }

    // ==================== STORE BRAND CUSTOMIZATION & PUBLIC CATALOG ====================

    fun updateOwnMemberProfile(
        newPhone: String,
        showContactInCatalog: Boolean,
        hideProfitInUi: Boolean
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val normResult = normalizeAndValidateWhatsappPhone(newPhone)
        val normalizedDigits = when (normResult) {
            is WhatsappNormalizationResult.Valid -> normResult.digits
            is WhatsappNormalizationResult.MissingCountryCode -> {
                _actionFeedback.value = normResult.message
                return false
            }
            is WhatsappNormalizationResult.Invalid -> {
                _actionFeedback.value = normResult.message
                return false
            }
        }
        val ownMember = _members.value.firstOrNull {
            it.storeId == store.id && (it.id == user.activeMemberId || it.email.equals(user.email, ignoreCase = true))
        }
        if (ownMember == null) {
            _actionFeedback.value = "No se encontró tu perfil de integrante en esta tienda."
            return false
        }
        val effectiveHideProfit = if (ownMember.role == StoreMemberRole.SELLER) hideProfitInUi else ownMember.hideProfitInUi
        val updated = ownMember.copy(
            whatsappPhone = normalizedDigits,
            showContactInCatalog = showContactInCatalog,
            hideProfitInUi = effectiveHideProfit
        )
        val previousMembers = _members.value
        val nextMembers = previousMembers.map { if (it.id == ownMember.id) updated else it }
        _members.value = nextMembers
        persistLocal()
        _actionFeedback.value = if (normalizedDigits.isBlank()) {
            "Preferencias de perfil guardadas (sin número de WhatsApp)."
        } else {
            "Perfil y WhatsApp guardados (+${normalizedDigits})."
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateOwnMemberProfile(
                    storeId = store.id,
                    memberId = ownMember.id,
                    whatsappPhone = normalizedDigits,
                    showContactInCatalog = showContactInCatalog,
                    hideProfitInUi = effectiveHideProfit
                )
                if (res.isFailure) {
                    _members.value = previousMembers
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar tu perfil en la nube."
                }
            }
        }
        return true
    }

    fun updateOwnWhatsappPhone(newPhone: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val normResult = normalizeAndValidateWhatsappPhone(newPhone)
        val normalizedDigits = when (normResult) {
            is WhatsappNormalizationResult.Valid -> normResult.digits
            is WhatsappNormalizationResult.MissingCountryCode -> {
                _actionFeedback.value = normResult.message
                return false
            }
            is WhatsappNormalizationResult.Invalid -> {
                _actionFeedback.value = normResult.message
                return false
            }
        }
        val ownMember = _members.value.firstOrNull {
            it.storeId == store.id && (it.id == user.activeMemberId || it.email.equals(user.email, ignoreCase = true))
        } ?: run {
            _actionFeedback.value = "No se encontró tu perfil de integrante en esta tienda."
            return false
        }
        val previousMembers = _members.value
        val updated = ownMember.copy(whatsappPhone = normalizedDigits)
        _members.value = previousMembers.map { if (it.id == ownMember.id) updated else it }
        persistLocal()
        _actionFeedback.value = if (normalizedDigits.isBlank()) {
            "WhatsApp personal eliminado."
        } else {
            "WhatsApp guardado (+${normalizedDigits})."
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateOwnMemberWhatsapp(
                    storeId = store.id,
                    memberId = ownMember.id,
                    whatsappPhone = normalizedDigits
                )
                if (res.isFailure) {
                    _members.value = previousMembers
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar tu WhatsApp en la nube."
                }
            }
        }
        return true
    }

    fun updateOwnMemberName(newName: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val collapsed = newName.trim().replace(Regex("\\s+"), " ")
        if (!isValidEditableMemberName(collapsed)) {
            _actionFeedback.value = getApplication<Application>().getString(R.string.my_name_invalid_error)
            return false
        }
        val ownMember = _members.value.firstOrNull {
            it.storeId == store.id && (it.id == user.activeMemberId || it.email.equals(user.email, ignoreCase = true))
        }
        if (ownMember == null) {
            _actionFeedback.value = "No se encontró tu perfil de integrante en esta tienda."
            return false
        }
        val previousMembers = _members.value
        val previousStores = _stores.value
        val previousSession = _sessionUser.value
        val updatedMember = ownMember.copy(name = collapsed)
        _members.value = previousMembers.map { if (it.id == ownMember.id) updatedMember else it }
        _sessionUser.value = user.copy(displayName = collapsed)
        val isPrimaryOwner = normalizeGoogleEmail(store.ownerEmail) == normalizeGoogleEmail(user.email)
        if (isPrimaryOwner) {
            _stores.value = previousStores.map {
                if (it.id == store.id) it.copy(ownerName = collapsed, updatedAtMs = System.currentTimeMillis()) else it
            }
        }
        persistLocal()
        _actionFeedback.value = getApplication<Application>().getString(R.string.my_name_saved_feedback)
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateOwnMemberName(
                    storeId = store.id,
                    memberId = ownMember.id,
                    newName = collapsed,
                    syncPrimaryOwnerName = isPrimaryOwner
                )
                if (res.isFailure) {
                    _members.value = previousMembers
                    _stores.value = previousStores
                    _sessionUser.value = previousSession
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar tu nombre en la nube."
                }
            }
        }
        return true
    }

    fun updateStoreName(name: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden editar el nombre de la tienda."
            return false
        }
        val cleanName = name.trim().take(60)
        if (cleanName.length < 2) {
            _actionFeedback.value = "El nombre de la tienda debe tener al menos 2 caracteres."
            return false
        }
        val updated = store.copy(name = cleanName, updatedAtMs = System.currentTimeMillis())
        _stores.value = _stores.value.map { if (it.id == store.id) updated else it }
        emitStoreAudit(store.id, "STORE_NAME_UPDATED", store.id, "Nombre cambiado a '$cleanName'.")
        persistLocal()
        _actionFeedback.value = "Nombre de tienda guardado: '$cleanName'."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateStoreName(store.id, cleanName)
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == store.id) store else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar el nombre de la tienda."
                }
            }
        }
        return true
    }

    fun updateStoreLogo(logoPresetId: String, customLogoUri: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden cambiar el logo."
            return false
        }
        val safePreset = logoPresetId.take(40)
        val safeUri = customLogoUri.take(500)
        val updated = store.copy(
            logoPresetId = safePreset,
            customLogoUri = safeUri,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == store.id) updated else it }
        emitStoreAudit(store.id, "STORE_LOGO_UPDATED", store.id, "Logo actualizado.")
        persistLocal()
        _actionFeedback.value = "Logo de '${store.name}' guardado."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateStoreLogo(store.id, safePreset, safeUri)
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == store.id) store else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar el logo de la tienda."
                }
            }
        }
        return true
    }

    fun updateStorePaletteAndColors(
        paletteId: String,
        primaryColorHex: Long,
        accentColorHex: Long,
        useLogoColors: Boolean
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden cambiar la paleta y colores."
            return false
        }
        val safePalette = paletteId.take(40)
        val updated = store.copy(
            paletteId = safePalette,
            primaryColorHex = primaryColorHex,
            accentColorHex = accentColorHex,
            useLogoColors = useLogoColors,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == store.id) updated else it }
        emitStoreAudit(store.id, "STORE_PALETTE_UPDATED", store.id, "Paleta y colores actualizados.")
        persistLocal()
        _actionFeedback.value = "Paleta y colores de '${store.name}' guardados."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateStorePaletteAndColors(
                    storeId = store.id,
                    paletteId = safePalette,
                    primaryColorHex = primaryColorHex,
                    accentColorHex = accentColorHex,
                    useLogoColors = useLogoColors
                )
                if (res.isFailure) {
                    _stores.value = _stores.value.map { if (it.id == store.id) store else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar la paleta y colores."
                }
            }
        }
        return true
    }

    // ==================== TEAM MANAGEMENT (PHASE 3 & 6B) ====================

    fun addOwnerWithQuota(
        name: String,
        email: String,
        whatsappPhone: String = "",
        catalogCode: String = ""
    ): Boolean = addRoleMemberWithQuota(
        name = name,
        email = email,
        role = StoreMemberRole.OWNER,
        whatsappPhone = whatsappPhone,
        catalogCode = catalogCode
    )

    fun addAdminWithQuota(
        name: String,
        email: String,
        whatsappPhone: String = "",
        catalogCode: String = ""
    ): Boolean = addRoleMemberWithQuota(
        name = name,
        email = email,
        role = StoreMemberRole.ADMIN,
        whatsappPhone = whatsappPhone,
        catalogCode = catalogCode
    )

    fun addSellerWithQuota(
        name: String,
        email: String,
        whatsappPhone: String = "",
        catalogCode: String = ""
    ): Boolean = addRoleMemberWithQuota(
        name = name,
        email = email,
        role = StoreMemberRole.SELLER,
        whatsappPhone = whatsappPhone,
        catalogCode = catalogCode
    )

    fun dismissPendingMemberInvite() {
        _pendingMemberInvite.value = null
    }

    private fun markMemberSolicitudesResolvedLocally(cleanEmail: String, storeId: String) {
        if (cleanEmail.isBlank() || storeId.isBlank()) return
        val resolvedSolIds = mutableSetOf<String>()
        _solicitudes.value = _solicitudes.value.map { sol ->
            if (normalizeGoogleEmail(sol.correo) == cleanEmail &&
                (sol.status == SolicitudStatus.PENDIENTE || sol.status == SolicitudStatus.RECHAZADA)
            ) {
                resolvedSolIds.add(sol.id)
                sol.copy(
                    estado = SolicitudStatus.APROBADA.raw,
                    assignedStoreId = storeId,
                    motivoRechazo = ""
                )
            } else sol
        }
        _storeTargetedSolicitudes.value = _storeTargetedSolicitudes.value.map { sol ->
            if (normalizeGoogleEmail(sol.correo) == cleanEmail &&
                (sol.status == SolicitudStatus.PENDIENTE || sol.status == SolicitudStatus.RECHAZADA)
            ) {
                resolvedSolIds.add(sol.id)
                sol.copy(
                    estado = SolicitudStatus.APROBADA.raw,
                    assignedStoreId = storeId,
                    motivoRechazo = ""
                )
            } else sol
        }
        if (resolvedSolIds.isNotEmpty()) {
            _superuserInbox.value = _superuserInbox.value.map { notice ->
                if (notice.relatedId in resolvedSolIds) notice.copy(read = true) else notice
            }
        }
    }

    private fun resolveSolicitudesForAddedMember(
        storeId: String,
        cleanEmail: String,
        callerIsSuper: Boolean,
        callerIsOwner: Boolean,
        callerEmail: String,
        isCloud: Boolean
    ) {
        markMemberSolicitudesResolvedLocally(cleanEmail, storeId)
        if (isCloud) {
            viewModelScope.launch {
                cloudRepo.resolvePendingSolicitudesForAddedMember(
                    storeId = storeId,
                    memberEmail = cleanEmail,
                    isSuperuser = callerIsSuper,
                    callerIsOwner = callerIsOwner,
                    callerEmail = callerEmail
                )
            }
        }
    }

    private fun addRoleMemberWithQuota(
        name: String,
        email: String,
        role: StoreMemberRole,
        whatsappPhone: String,
        catalogCode: String
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val callerIsSuper = user.role == KazitaRole.SUPERUSER
        val callerIsOwner = user.role == KazitaRole.OWNER || callerIsSuper

        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden gestionar integrantes."
            return false
        }
        if ((role == StoreMemberRole.OWNER || role == StoreMemberRole.ADMIN) && !callerIsOwner) {
            _actionFeedback.value = "Un administrador solo puede agregar o eliminar vendedores."
            return false
        }

        val cleanName = sanitizeMemberDisplayName(name)
        val cleanEmail = normalizeGoogleEmail(email)
        val phoneResult = normalizeAndValidateWhatsappPhone(whatsappPhone)
        val cleanPhone = when (phoneResult) {
            is WhatsappNormalizationResult.Valid -> phoneResult.digits
            is WhatsappNormalizationResult.MissingCountryCode -> {
                _actionFeedback.value = phoneResult.message
                return false
            }
            is WhatsappNormalizationResult.Invalid -> {
                _actionFeedback.value = phoneResult.message
                return false
            }
        }
        if (cleanName.length < 2 || !isValidGoogleEmail(cleanEmail)) {
            _actionFeedback.value = "Completa nombre (mín. 2 letras) y un correo Google válido sin espacios."
            return false
        }

        if (role == StoreMemberRole.OWNER && emailOwnsAnotherStoreLocally(cleanEmail, excludeStoreId = store.id)) {
            _actionFeedback.value = "$cleanEmail ya es dueño de otra tienda. Un dueño solo pertenece a una tienda."
            return false
        }

        val currentStoreMembers = _members.value.filter { it.storeId == store.id }
        val existingTeamEmails = (
            currentStoreMembers.map { normalizeGoogleEmail(it.email) } +
                store.resolvedOwnerEmails() +
                store.adminEmails.map(::normalizeGoogleEmail) +
                store.sellerEmails.map(::normalizeGoogleEmail)
            ).filter { it.isNotBlank() }.toSet()
        if (cleanEmail in existingTeamEmails) {
            _actionFeedback.value = "El correo $cleanEmail ya forma parte del equipo de la tienda."
            return false
        }

        val activeOwners = (
            store.resolvedOwnerEmails() +
                currentStoreMembers.filter { it.active && it.role == StoreMemberRole.OWNER }.map { normalizeGoogleEmail(it.email) }
            ).filter { it.isNotBlank() }.distinct().size
        val activeAdmins = currentStoreMembers.count { it.active && it.role == StoreMemberRole.ADMIN }
        val activeSellers = currentStoreMembers.count { it.active && it.role == StoreMemberRole.SELLER }

        if (role == StoreMemberRole.OWNER && activeOwners >= store.maxOwners) {
            _actionFeedback.value = "Cupo lleno: Cupo de Dueños lleno ($activeOwners de ${store.maxOwners}). Contactá al Superusuario para ampliar el cupo."
            return false
        }
        if (role == StoreMemberRole.ADMIN && activeAdmins >= store.maxAdmins) {
            _actionFeedback.value = "Cupo lleno: Cupo de Administradores lleno ($activeAdmins de ${store.maxAdmins}). Contactá al Superusuario para ampliar el cupo."
            return false
        }
        if (role == StoreMemberRole.SELLER && activeSellers >= store.maxSellers) {
            _actionFeedback.value = "Cupo lleno: Cupo de Vendedores lleno ($activeSellers de ${store.maxSellers}). Contactá al Superusuario para ampliar el cupo."
            return false
        }

        val resolvedSellerCode = if (catalogCode.trim().length in 6..12) catalogCode.trim().uppercase() else generateRandomCode(7)
        val newMember = StoreMember(
            id = "mem_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            name = cleanName,
            email = cleanEmail,
            roleRaw = role.name,
            whatsappPhone = cleanPhone,
            sellerCode = resolvedSellerCode,
            catalogCode = resolvedSellerCode,
            active = true,
            enabled = true
        )
        val rebuiltStore = rebuildStoreMemberLists(store, currentStoreMembers + newMember)

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = when (role) {
                    StoreMemberRole.OWNER -> cloudRepo.addOwnerWithQuota(store.id, newMember)
                    StoreMemberRole.ADMIN -> cloudRepo.addAdminWithQuota(store.id, newMember)
                    StoreMemberRole.SELLER -> cloudRepo.addSellerWithQuota(store.id, newMember)
                }
                if (res.isSuccess) {
                    val savedMember = res.getOrNull() ?: newMember
                    val nextMembers = _members.value.filterNot {
                        it.storeId == store.id && (it.id == savedMember.id || normalizeGoogleEmail(it.email) == cleanEmail)
                    } + savedMember
                    _members.value = nextMembers
                    val syncedStore = rebuildStoreMemberLists(store, nextMembers.filter { m -> m.storeId == store.id })
                    _stores.value = _stores.value.map {
                        if (it.id == store.id) syncedStore else it
                    }
                    resolveSolicitudesForAddedMember(
                        storeId = store.id,
                        cleanEmail = cleanEmail,
                        callerIsSuper = callerIsSuper,
                        callerIsOwner = callerIsOwner,
                        callerEmail = user.email,
                        isCloud = true
                    )
                    emitStoreAudit(store.id, "MEMBER_ADDED", savedMember.id, "${role.label} '$cleanName' (${savedMember.sellerCode}).")
                    persistLocal()
                    _pendingMemberInvite.value = MemberInviteWhatsappPayload(
                        memberName = cleanName,
                        memberEmail = cleanEmail,
                        storeName = store.name,
                        role = role
                    )
                    _actionFeedback.value = "${role.label} '$cleanName' agregado (código ${savedMember.sellerCode})."
                } else {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al guardar integrante en la nube."
                }
            }
        } else {
            _members.value = _members.value + newMember
            _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
            resolveSolicitudesForAddedMember(
                storeId = store.id,
                cleanEmail = cleanEmail,
                callerIsSuper = callerIsSuper,
                callerIsOwner = callerIsOwner,
                callerEmail = user.email,
                isCloud = false
            )
            emitStoreAudit(store.id, "MEMBER_ADDED", newMember.id, "${role.label} '$cleanName' (${newMember.sellerCode}).")
            persistLocal()
            _pendingMemberInvite.value = MemberInviteWhatsappPayload(
                memberName = cleanName,
                memberEmail = cleanEmail,
                storeName = store.name,
                role = role
            )
            _actionFeedback.value = "${role.label} '$cleanName' agregado (código ${newMember.sellerCode})."
        }
        return true
    }

    fun removeAdminWithQuota(memberId: String): Boolean =
        removeRoleMemberWithQuota(memberId = memberId, expectedRole = StoreMemberRole.ADMIN)

    fun removeSellerWithQuota(memberId: String): Boolean =
        removeRoleMemberWithQuota(memberId = memberId, expectedRole = StoreMemberRole.SELLER)

    private fun removeRoleMemberWithQuota(
        memberId: String,
        expectedRole: StoreMemberRole
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val callerIsSuper = user.role == KazitaRole.SUPERUSER
        val callerIsOwner = user.role == KazitaRole.OWNER || callerIsSuper
        val target = _members.value.firstOrNull { it.id == memberId && it.storeId == store.id } ?: return false

        if (target.role != expectedRole) {
            _actionFeedback.value = "${target.name} no tiene rol ${expectedRole.label}."
            return false
        }
        if (target.email.equals(store.ownerEmail, ignoreCase = true)) {
            _actionFeedback.value = "No puedes quitar al dueño principal de la tienda."
            return false
        }
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden quitar integrantes."
            return false
        }
        if (expectedRole == StoreMemberRole.ADMIN && !callerIsOwner) {
            _actionFeedback.value = "Un administrador solo puede quitar vendedores."
            return false
        }

        val storeMembersAfter = _members.value.filter { it.storeId == store.id && it.id != memberId }
        val rebuiltStore = rebuildStoreMemberLists(store, storeMembersAfter)

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = when (expectedRole) {
                    StoreMemberRole.ADMIN -> cloudRepo.removeAdminWithQuota(store.id, memberId)
                    StoreMemberRole.SELLER -> cloudRepo.removeSellerWithQuota(store.id, memberId)
                    StoreMemberRole.OWNER -> Result.failure(IllegalStateException("No permitido."))
                }
                if (res.isSuccess) {
                    _members.value = _members.value.filterNot { it.id == memberId }
                    _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
                    val movedCount = movePendingPreOrdersToGeneralPool(store.id, target, user.email)
                    emitStoreAudit(
                        store.id,
                        "MEMBER_REMOVED",
                        memberId,
                        "${target.name} quitado de la tienda ($movedCount encargos al grupo general)."
                    )
                    persistLocal()
                    _actionFeedback.value = "${target.name} quitado de la tienda.${if (movedCount > 0) " $movedCount encargo(s) pasaron al grupo general." else ""}"
                } else {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al quitar integrante."
                }
            }
        } else {
            _members.value = _members.value.filterNot { it.id == memberId }
            _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
            val movedCount = movePendingPreOrdersToGeneralPool(store.id, target, user.email)
            emitStoreAudit(
                store.id,
                "MEMBER_REMOVED",
                memberId,
                "${target.name} quitado de la tienda ($movedCount encargos al grupo general)."
            )
            persistLocal()
            _actionFeedback.value = "${target.name} quitado de la tienda.${if (movedCount > 0) " $movedCount encargo(s) pasaron al grupo general." else ""}"
        }
        return true
    }

    fun addOrUpdateStoreMember(
        existingId: String?,
        name: String,
        email: String,
        role: StoreMemberRole,
        whatsappPhone: String,
        catalogCode: String = ""
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val callerIsSuper = user.role == KazitaRole.SUPERUSER
        val callerIsOwner = user.role == KazitaRole.OWNER || callerIsSuper

        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden gestionar integrantes."
            return false
        }
        if (!callerIsOwner && role != StoreMemberRole.SELLER) {
            _actionFeedback.value = "Un administrador solo puede agregar o editar vendedores."
            return false
        }

        if (existingId == null) {
            return when (role) {
                StoreMemberRole.ADMIN -> addAdminWithQuota(name, email, whatsappPhone, catalogCode)
                StoreMemberRole.SELLER -> addSellerWithQuota(name, email, whatsappPhone, catalogCode)
                StoreMemberRole.OWNER -> addOwnerWithQuota(name, email, whatsappPhone, catalogCode)
            }
        }

        val cleanName = sanitizeMemberDisplayName(name)
        val cleanEmail = normalizeGoogleEmail(email)
        val editPhoneRes = normalizeAndValidateWhatsappPhone(whatsappPhone)
        val cleanPhone = when (editPhoneRes) {
            is WhatsappNormalizationResult.Valid -> editPhoneRes.digits
            is WhatsappNormalizationResult.MissingCountryCode -> {
                _actionFeedback.value = editPhoneRes.message
                return false
            }
            is WhatsappNormalizationResult.Invalid -> {
                _actionFeedback.value = editPhoneRes.message
                return false
            }
        }
        if (cleanName.length < 2 || !isValidGoogleEmail(cleanEmail)) {
            _actionFeedback.value = "Completa nombre (mín. 2 letras) y un correo Google válido sin espacios."
            return false
        }

        val currentStoreMembers = _members.value.filter { it.storeId == store.id }
        val existingMember = currentStoreMembers.firstOrNull { it.id == existingId }
        if (existingMember != null && !callerIsOwner && existingMember.role != StoreMemberRole.SELLER) {
            _actionFeedback.value = "Un administrador no puede modificar dueños u otros administradores."
            return false
        }
        if (existingMember?.role == StoreMemberRole.OWNER && !callerIsSuper) {
            _actionFeedback.value = "Solo el Superusuario puede modificar a un Dueño."
            return false
        }

        val resolvedSellerCode = existingMember?.effectiveSellerCode()?.takeIf { it.isNotBlank() } ?: generateRandomCode(7)
        val updatedMember = (existingMember ?: StoreMember(id = existingId, storeId = store.id)).copy(
            name = cleanName,
            email = cleanEmail,
            roleRaw = role.name,
            whatsappPhone = cleanPhone,
            sellerCode = resolvedSellerCode,
            catalogCode = resolvedSellerCode,
            active = existingMember?.active ?: true,
            enabled = existingMember?.enabled ?: true
        )

        val candidateMembers = currentStoreMembers.map { if (it.id == existingId) updatedMember else it }
        val rebuiltStore = rebuildStoreMemberLists(store, candidateMembers)
        if (rebuiltStore.currentOwnersCount > store.maxOwners) {
            _actionFeedback.value = "Cupo de Dueños lleno (${store.maxOwners})."
            return false
        }
        if (rebuiltStore.currentAdminsCount > store.maxAdmins) {
            _actionFeedback.value = "Cupo de Administradores lleno (${store.maxAdmins})."
            return false
        }
        if (rebuiltStore.currentSellersCount > store.maxSellers) {
            _actionFeedback.value = "Cupo de Vendedores lleno (${store.maxSellers})."
            return false
        }

        val needsClaim = updatedMember.active && updatedMember.role == StoreMemberRole.OWNER && existingMember?.role != StoreMemberRole.OWNER
        val releasesClaim = existingMember?.role == StoreMemberRole.OWNER &&
            updatedMember.role != StoreMemberRole.OWNER &&
            !cleanEmail.equals(store.ownerEmail, ignoreCase = true)
        val claimOp = when {
            needsClaim -> OwnerClaimOp.CLAIM
            releasesClaim -> OwnerClaimOp.RELEASE
            else -> OwnerClaimOp.NONE
        }

        val allNextMembers = _members.value.map { if (it.id == existingId) updatedMember else it }

        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch {
                val res = cloudRepo.commitTeamMemberAtomic(
                    updatedStore = rebuiltStore,
                    member = updatedMember,
                    isNewMember = false,
                    deleteMember = false,
                    callerIsOwner = callerIsOwner,
                    ownerClaimOp = claimOp
                )
                if (res.isSuccess) {
                    _members.value = allNextMembers
                    _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
                    emitStoreAudit(
                        store.id,
                        "MEMBER_UPDATED",
                        updatedMember.id,
                        "${role.label} '$cleanName' (${updatedMember.sellerCode})."
                    )
                    persistLocal()
                    _actionFeedback.value = "Datos de '$cleanName' actualizados."
                } else {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al guardar integrante en la nube."
                }
            }
        } else {
            _members.value = allNextMembers
            _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
            emitStoreAudit(
                store.id,
                "MEMBER_UPDATED",
                updatedMember.id,
                "${role.label} '$cleanName' (${updatedMember.sellerCode})."
            )
            persistLocal()
            _actionFeedback.value = "Datos de '$cleanName' actualizados."
        }
        return true
    }

    fun regenerateSellerCode(memberId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (user.role != KazitaRole.OWNER && user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el dueño de la tienda puede regenerar códigos personales."
            return false
        }
        val target = _members.value.firstOrNull { it.id == memberId && it.storeId == store.id } ?: return false
        val newCode = generateRandomCode(7)
        val previousMembers = _members.value
        val updated = target.copy(sellerCode = newCode, catalogCode = newCode)
        val nextMembers = previousMembers.map { if (it.id == memberId) updated else it }
        _members.value = nextMembers
        emitStoreAudit(store.id, "SELLER_CODE_REGENERATED", memberId, "Nuevo código $newCode asignado a ${target.name}.")
        persistLocal()
        _actionFeedback.value = "Nuevo código personal de ${target.name}: $newCode"
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateMemberSellerCode(store.id, memberId, newCode)
                if (res.isFailure) {
                    _members.value = previousMembers
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al actualizar código en la nube."
                }
            }
        }
        return true
    }

    fun toggleMemberActive(memberId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val callerIsSuper = user.role == KazitaRole.SUPERUSER
        val callerIsOwner = user.role == KazitaRole.OWNER || callerIsSuper
        val target = _members.value.firstOrNull { it.id == memberId && it.storeId == store.id } ?: return false

        if (target.email.equals(store.ownerEmail, ignoreCase = true)) {
            _actionFeedback.value = "No puedes desactivar al dueño principal de la tienda."
            return false
        }
        if (target.role == StoreMemberRole.OWNER && !callerIsSuper) {
            _actionFeedback.value = "Solo el Superusuario puede activar o desactivar a un Dueño."
            return false
        }
        if (!callerIsOwner && target.role != StoreMemberRole.SELLER) {
            _actionFeedback.value = "Un administrador solo puede desactivar vendedores."
            return false
        }

        val nextActive = !target.active
        val updatedMember = target.copy(active = nextActive, enabled = nextActive)
        if (updatedMember.active && updatedMember.role == StoreMemberRole.OWNER && emailOwnsAnotherStoreLocally(updatedMember.email, store.id)) {
            _actionFeedback.value = "${updatedMember.email} ya es dueño de otra tienda."
            return false
        }

        val storeMembersNow = _members.value.filter { it.storeId == store.id }.map { if (it.id == memberId) updatedMember else it }
        val rebuiltStore = rebuildStoreMemberLists(store, storeMembersNow)

        if (updatedMember.active) {
            if (rebuiltStore.currentOwnersCount > store.maxOwners) {
                _actionFeedback.value = "Cupo de Dueños lleno (${store.maxOwners})."
                return false
            }
            if (rebuiltStore.currentAdminsCount > store.maxAdmins) {
                _actionFeedback.value = "Cupo de Administradores lleno (${store.maxAdmins})."
                return false
            }
            if (rebuiltStore.currentSellersCount > store.maxSellers) {
                _actionFeedback.value = "Cupo de Vendedores lleno (${store.maxSellers})."
                return false
            }
        }

        val claimOp = when {
            updatedMember.role == StoreMemberRole.OWNER && updatedMember.active -> OwnerClaimOp.CLAIM
            updatedMember.role == StoreMemberRole.OWNER && !updatedMember.active -> OwnerClaimOp.RELEASE
            else -> OwnerClaimOp.NONE
        }

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.commitTeamMemberAtomic(
                    updatedStore = rebuiltStore,
                    member = updatedMember,
                    isNewMember = false,
                    deleteMember = false,
                    callerIsOwner = callerIsOwner,
                    ownerClaimOp = claimOp
                )
                if (res.isSuccess) {
                    _members.value = _members.value.map { if (it.id == memberId) updatedMember else it }
                    _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
                    val movedCount = if (!updatedMember.active) movePendingPreOrdersToGeneralPool(store.id, target, user.email) else 0
                    emitStoreAudit(
                        store.id,
                        if (updatedMember.active) "MEMBER_REACTIVATED" else "MEMBER_DEACTIVATED",
                        memberId,
                        "${target.name} ${if (updatedMember.active) "reactivado" else "desactivado"}${if (movedCount > 0) " ($movedCount encargos al grupo general)" else ""}."
                    )
                    persistLocal()
                    _actionFeedback.value = if (updatedMember.active) {
                        "${updatedMember.name} reactivado."
                    } else {
                        "${updatedMember.name} desactivado.${if (movedCount > 0) " $movedCount encargo(s) pasaron al grupo general." else ""}"
                    }
                } else {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al actualizar estado."
                }
            }
        } else {
            _members.value = _members.value.map { if (it.id == memberId) updatedMember else it }
            _stores.value = _stores.value.map { if (it.id == store.id) rebuiltStore else it }
            val movedCount = if (!updatedMember.active) movePendingPreOrdersToGeneralPool(store.id, target, user.email) else 0
            emitStoreAudit(
                store.id,
                if (updatedMember.active) "MEMBER_REACTIVATED" else "MEMBER_DEACTIVATED",
                memberId,
                "${target.name} ${if (updatedMember.active) "reactivado" else "desactivado"}${if (movedCount > 0) " ($movedCount encargos al grupo general)" else ""}."
            )
            persistLocal()
            _actionFeedback.value = if (updatedMember.active) {
                "${updatedMember.name} reactivado."
            } else {
                "${updatedMember.name} desactivado.${if (movedCount > 0) " $movedCount encargo(s) pasaron al grupo general." else ""}"
            }
        }
        return true
    }

    fun loadStoreOwnersForSuperuser(storeId: String) {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER || !user.isCloudAuthenticated || storeId.isBlank()) return
        viewModelScope.launch {
            cloudRepo.fetchStoreManagers(storeId).onSuccess { remoteManagers ->
                if (remoteManagers.isNotEmpty()) {
                    val others = _members.value.filterNot {
                        it.storeId == storeId && (it.role == StoreMemberRole.OWNER || it.role == StoreMemberRole.ADMIN)
                    }
                    _members.value = others + remoteManagers
                    persistLocal()
                }
            }
        }
    }

    fun loadAllStoresManagersForSuperuser() {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER || !user.isCloudAuthenticated) return
        val ids = _stores.value.map { it.id }.filter { it.isNotBlank() }
        if (ids.isEmpty()) return
        viewModelScope.launch {
            val merged = _members.value.toMutableList()
            ids.forEach { storeId ->
                cloudRepo.fetchStoreManagers(storeId).onSuccess { remoteManagers ->
                    if (remoteManagers.isNotEmpty()) {
                        merged.removeAll {
                            it.storeId == storeId && (it.role == StoreMemberRole.OWNER || it.role == StoreMemberRole.ADMIN)
                        }
                        merged.addAll(remoteManagers)
                    }
                }
            }
            _members.value = merged
            persistLocal()
        }
    }

    fun setPrimaryStoreOwner(
        storeId: String,
        newPrimaryEmail: String,
        newPrimaryName: String = "",
        newPrimaryUid: String = ""
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el Superusuario puede elegir al dueño principal."
            return false
        }
        val store = _stores.value.firstOrNull { it.id == storeId } ?: return false
        val cleanNewEmail = normalizeGoogleEmail(newPrimaryEmail)
        if (!isValidGoogleEmail(cleanNewEmail)) {
            _actionFeedback.value = "Correo inválido para dueño principal."
            return false
        }
        val owners = store.resolvedOwnerEmails()
        if (cleanNewEmail !in owners) {
            _actionFeedback.value = "$cleanNewEmail no figura entre los dueños actuales de ${store.name}."
            return false
        }
        if (cleanNewEmail == normalizeGoogleEmail(store.ownerEmail)) {
            _actionFeedback.value = "$cleanNewEmail ya es el dueño principal."
            return true
        }
        val matchedMember = _members.value.firstOrNull {
            it.storeId == storeId && normalizeGoogleEmail(it.email) == cleanNewEmail
        }
        val resolvedName = newPrimaryName.trim()
            .ifBlank { matchedMember?.name.orEmpty() }
            .ifBlank { cleanNewEmail.substringBefore("@") }
            .take(60)
        val resolvedUid = newPrimaryUid.ifBlank { matchedMember?.uid.orEmpty() }
        val previousPrimary = normalizeGoogleEmail(store.ownerEmail)
        val updatedStore = store.copy(
            ownerEmail = cleanNewEmail,
            ownerName = resolvedName,
            ownerUid = resolvedUid,
            updatedAtMs = System.currentTimeMillis()
        )
        _stores.value = _stores.value.map { if (it.id == storeId) updatedStore else it }
        persistLocal()
        val auditSummary = "Dueño principal de '${store.name}' cambiado de $previousPrimary a $cleanNewEmail por ${user.email}."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.setPrimaryStoreOwner(
                    storeId = storeId,
                    newPrimaryEmail = cleanNewEmail,
                    newPrimaryName = resolvedName,
                    newPrimaryUid = resolvedUid
                )
                if (res.isSuccess) {
                    emitPlatformAudit("PRIMARY_OWNER_CHANGED", storeId, auditSummary)
                    persistLocal()
                    _actionFeedback.value = "Dueño principal actualizado a $cleanNewEmail."
                } else {
                    _stores.value = _stores.value.map { if (it.id == storeId) store else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al cambiar dueño principal."
                }
            }
        } else {
            emitPlatformAudit("PRIMARY_OWNER_CHANGED", storeId, auditSummary)
            persistLocal()
            _actionFeedback.value = "Dueño principal actualizado a $cleanNewEmail."
        }
        return true
    }

    fun removeOwnerWithQuota(
        storeId: String,
        memberId: String = "",
        targetEmail: String = "",
        replacementPrimaryEmail: String? = null
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val callerIsSuper = user.role == KazitaRole.SUPERUSER
        val store = if (callerIsSuper) {
            _stores.value.firstOrNull { it.id == storeId }
        } else {
            resolveActiveUnblockedStore()?.takeIf { it.id == storeId }
        } ?: return false

        val callerEmail = normalizeGoogleEmail(user.email)
        val primaryEmail = normalizeGoogleEmail(store.ownerEmail)
        val isCallerPrimaryOwner = user.role == KazitaRole.OWNER && callerEmail == primaryEmail
        if (!callerIsSuper && !isCallerPrimaryOwner) {
            _actionFeedback.value = "Solo el dueño principal o el Superusuario pueden quitar a otro dueño."
            return false
        }

        val targetMember = _members.value.firstOrNull {
            it.storeId == store.id && (
                (memberId.isNotBlank() && it.id == memberId) ||
                    (targetEmail.isNotBlank() && normalizeGoogleEmail(it.email) == normalizeGoogleEmail(targetEmail))
                )
        }
        val cleanTargetEmail = normalizeGoogleEmail(targetMember?.email.orEmpty().ifBlank { targetEmail })
        if (cleanTargetEmail.isBlank()) {
            _actionFeedback.value = "No se encontró el dueño seleccionado para quitar."
            return false
        }

        val isTargetPrimary = cleanTargetEmail == primaryEmail
        if (!callerIsSuper && isTargetPrimary) {
            _actionFeedback.value = "No podés quitar al dueño principal de la tienda. Pedile al Superusuario que elija otro dueño principal primero."
            return false
        }

        val currentOwners = (
            store.resolvedOwnerEmails() +
                _members.value.filter { it.storeId == store.id && it.active && it.role == StoreMemberRole.OWNER }
                    .map { normalizeGoogleEmail(it.email) }
            ).filter { it.isNotBlank() }.distinct()
        val remainingOwners = currentOwners.filterNot { it == cleanTargetEmail }
        if (remainingOwners.isEmpty()) {
            _actionFeedback.value = "La tienda debe conservar al menos 1 dueño."
            return false
        }

        val cleanReplacement = normalizeGoogleEmail(replacementPrimaryEmail.orEmpty())
        if (isTargetPrimary) {
            if (cleanReplacement.isBlank() || cleanReplacement !in remainingOwners) {
                _actionFeedback.value = "Elegí cuál de los dueños restantes será el nuevo dueño principal antes de quitar a $cleanTargetEmail."
                return false
            }
        }
        val replacementMember = if (isTargetPrimary) {
            _members.value.firstOrNull { it.storeId == store.id && normalizeGoogleEmail(it.email) == cleanReplacement }
        } else null
        val replacementName = replacementMember?.name?.ifBlank { cleanReplacement.substringBefore("@") }
            ?: cleanReplacement.substringBefore("@")
        val replacementUid = replacementMember?.uid.orEmpty()

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val resolvedMemberId = targetMember?.id?.takeIf { it.isNotBlank() } ?: run {
                    cloudRepo.fetchStoreOwners(store.id).getOrNull()
                        ?.firstOrNull { normalizeGoogleEmail(it.email) == cleanTargetEmail }
                        ?.id.orEmpty()
                }
                val res = cloudRepo.removeOwnerWithQuota(
                    storeId = store.id,
                    memberId = resolvedMemberId,
                    replacementPrimaryEmail = cleanReplacement.takeIf { isTargetPrimary },
                    replacementPrimaryName = replacementName,
                    replacementPrimaryUid = replacementUid,
                    targetEmailFallback = cleanTargetEmail
                )
                res.onSuccess { updatedRemoteStore ->
                    _members.value = _members.value.filterNot { m ->
                        m.storeId == store.id && (
                            (resolvedMemberId.isNotBlank() && m.id == resolvedMemberId) ||
                                normalizeGoogleEmail(m.email) == cleanTargetEmail
                            )
                    }
                    _stores.value = _stores.value.map { if (it.id == store.id) updatedRemoteStore else it }
                    val movedCount = if (targetMember != null) {
                        movePendingPreOrdersToGeneralPool(store.id, targetMember, user.email)
                    } else 0
                    val summary = "Dueño $cleanTargetEmail quitado de '${store.name}' por ${user.email}" +
                        if (isTargetPrimary) " (nuevo principal: $cleanReplacement)." else "."
                    if (callerIsSuper) {
                        emitPlatformAudit("OWNER_REMOVED", store.id, summary)
                    }
                    if (!callerIsSuper || callerEmail in store.resolvedOwnerEmails()) {
                        emitStoreAudit(
                            store.id,
                            "OWNER_REMOVED",
                            resolvedMemberId.ifBlank { cleanTargetEmail },
                            "Dueño $cleanTargetEmail quitado de la tienda ($movedCount encargos al grupo general)."
                        )
                    }
                    persistLocal()
                    _actionFeedback.value = "Dueño $cleanTargetEmail quitado de '${store.name}'."
                }.onFailure { err ->
                    _actionFeedback.value = err.message ?: "Error al quitar dueño en Firestore."
                }
            }
        } else {
            val nextMembersList = (remainingOwners + store.adminEmails + store.sellerEmails)
                .map(::normalizeGoogleEmail)
                .filter { it.isNotBlank() }
                .distinct()
            val updatedLocalStore = store.copy(
                ownerEmail = if (isTargetPrimary) cleanReplacement else store.ownerEmail,
                ownerName = if (isTargetPrimary) replacementName else store.ownerName,
                ownerUid = if (isTargetPrimary) replacementUid else store.ownerUid,
                ownerEmails = remainingOwners,
                memberEmails = nextMembersList,
                currentOwnersCount = remainingOwners.size,
                updatedAtMs = System.currentTimeMillis()
            )
            _members.value = _members.value.filterNot { m ->
                m.storeId == store.id && (
                    (targetMember != null && m.id == targetMember.id) ||
                        normalizeGoogleEmail(m.email) == cleanTargetEmail
                    )
            }
            _stores.value = _stores.value.map { if (it.id == store.id) updatedLocalStore else it }
            val movedCount = if (targetMember != null) {
                movePendingPreOrdersToGeneralPool(store.id, targetMember, user.email)
            } else 0
            val summary = "Dueño $cleanTargetEmail quitado de '${store.name}' por ${user.email}" +
                if (isTargetPrimary) " (nuevo principal: $cleanReplacement)." else "."
            if (callerIsSuper) {
                emitPlatformAudit("OWNER_REMOVED", store.id, summary)
            }
            if (!callerIsSuper || callerEmail in store.resolvedOwnerEmails()) {
                emitStoreAudit(
                    store.id,
                    "OWNER_REMOVED",
                    targetMember?.id ?: cleanTargetEmail,
                    "Dueño $cleanTargetEmail quitado de la tienda ($movedCount encargos al grupo general)."
                )
            }
            persistLocal()
            _actionFeedback.value = "Dueño $cleanTargetEmail quitado de '${store.name}'."
        }
        return true
    }

    fun removeStoreMember(memberId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val target = _members.value.firstOrNull { it.id == memberId && it.storeId == store.id } ?: return false

        return when (target.role) {
            StoreMemberRole.ADMIN -> removeAdminWithQuota(memberId)
            StoreMemberRole.SELLER -> removeSellerWithQuota(memberId)
            StoreMemberRole.OWNER -> removeOwnerWithQuota(
                storeId = store.id,
                memberId = memberId,
                targetEmail = target.email
            )
        }
    }

    private fun movePendingPreOrdersToGeneralPool(storeId: String, removedMember: StoreMember, actorEmail: String): Int {
        var movedCount = 0
        val now = System.currentTimeMillis()
        val targetEmail = removedMember.email.trim().lowercase()
        _preOrders.value = _preOrders.value.map { po ->
            val belongsToTarget = po.storeId == storeId &&
                po.status != PreOrderStatus.ENTREGADO &&
                (po.sellerId == removedMember.id ||
                    (targetEmail.isNotBlank() && po.sellerEmail.equals(targetEmail, ignoreCase = true)) ||
                    (removedMember.uid.isNotBlank() && po.vendedorId == removedMember.uid))
            if (belongsToTarget) {
                movedCount++
                val pooled = po.copy(
                    vendedorId = "",
                    sellerId = GENERAL_POOL_SELLER_ID,
                    sellerCode = "",
                    sellerEmail = "general@kazita.local",
                    sellerName = "Grupo General",
                    sellerWhatsapp = "",
                    reassignedBy = actorEmail.trim().lowercase(),
                    reassignedAtMs = now,
                    updatedAtMs = now
                )
                if (_sessionUser.value?.isCloudAuthenticated == true) {
                    viewModelScope.launch { cloudRepo.savePreOrder(storeId, pooled, isNew = false) }
                }
                pooled
            } else po
        }
        return movedCount
    }

    private fun rebuildStoreMemberLists(store: StoreSummary, storeMembers: List<StoreMember>): StoreSummary {
        val activeMembers = storeMembers.filter { it.active }
        val existingOwnerEmails = store.resolvedOwnerEmails()
        val owners = (
            existingOwnerEmails +
                activeMembers.filter { it.role == StoreMemberRole.OWNER }.map { normalizeGoogleEmail(it.email) }
            )
            .filter { it.isNotBlank() }
            .distinct()
        val admins = activeMembers
            .filter { it.role == StoreMemberRole.ADMIN }
            .map { normalizeGoogleEmail(it.email) }
            .filter { it.isNotBlank() && it !in owners }
            .distinct()
        val sellers = activeMembers
            .filter { it.role == StoreMemberRole.SELLER }
            .map { normalizeGoogleEmail(it.email) }
            .filter { it.isNotBlank() && it !in owners && it !in admins }
            .distinct()
        val all = (owners + admins + sellers).distinct()

        return store.copy(
            ownerEmails = owners,
            adminEmails = admins,
            sellerEmails = sellers,
            memberEmails = all,
            currentOwnersCount = owners.size,
            currentAdminsCount = admins.size,
            currentSellersCount = sellers.size,
            updatedAtMs = System.currentTimeMillis()
        )
    }

    // ==================== STOCK & PRODUCT MANAGEMENT (FASE 6) ====================

    fun saveProduct(
        existingId: String?,
        name: String,
        category: String,
        stock: Int,
        minStock: Int,
        salePrice: Double,
        unitCost: Double,
        fixedSellerProfit: Double,
        photoUrl: String = "",
        detectedColors: List<String> = emptyList(),
        visible: Boolean = true,
        allowPreOrderWithoutStock: Boolean = false,
        preOrderDepositAmount: Double = 0.0,
        commission: SellerCommission? = null,
        offer: ProductOffer? = null,
        description: String = "",
        photoVersion: String = "",
        galleryPhotos: List<String> = emptyList()
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden crear o editar productos."
            return false
        }
        val cleanName = name.trim()
        if (cleanName.length < 2 || salePrice <= 0.0) {
            _actionFeedback.value = "Ingresa un nombre válido y precio de venta mayor a $0."
            return false
        }
        val callerIsOwner = user.role == KazitaRole.OWNER || user.role == KazitaRole.SUPERUSER
        val safeStock = stock.coerceAtLeast(0)
        val safeMinStock = minStock.coerceAtLeast(0)
        val safeUnitCost = unitCost.coerceAtLeast(0.0)
        val prodId = existingId ?: "prod_${UUID.randomUUID().toString().take(8)}"
        val existingProd = _products.value.firstOrNull { it.id == prodId }
        val resolvedAllowPreOrder = if (callerIsOwner) {
            allowPreOrderWithoutStock
        } else {
            existingProd?.allowPreOrderWithoutStock ?: false
        }
        val resolvedCommission = commission ?: SellerCommission(
            type = "FIXED",
            value = fixedSellerProfit.coerceAtLeast(0.0),
            enabled = fixedSellerProfit > 0.0
        )
        val resolvedFixedProfit = KazitaProduct(
            unitCost = safeUnitCost,
            commission = resolvedCommission,
            fixedSellerProfit = fixedSellerProfit.coerceAtLeast(0.0)
        ).effectiveSellerProfitPerUnit()
        val cleanColors = detectedColors.map { it.trim().take(24) }.filter { it.isNotBlank() }.distinct().take(6)
        val cleanOffer = offer?.takeIf { it.value > 0.0 }?.let { cand ->
            val check = KazitaProduct(salePrice = salePrice, offer = cand).resolveEffectivePrice()
            if (check.hasActiveOffer) cand else null
        }
        val cleanGallery = galleryPhotos
            .map { it.trim().take(600) }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(3)
        val cleanPhotoUrl = cleanGallery.firstOrNull() ?: photoUrl.trim().take(600)
        val resolvedGallery = if (cleanGallery.isNotEmpty()) {
            cleanGallery
        } else if (cleanPhotoUrl.isNotEmpty()) {
            listOf(cleanPhotoUrl)
        } else {
            emptyList()
        }
        val cleanPhotoVersion = when {
            photoVersion.isNotBlank() -> photoVersion.trim().take(24)
            existingProd != null && existingProd.photoUrl == cleanPhotoUrl -> existingProd.photoVersion.trim().take(24)
            cleanPhotoUrl.isNotBlank() -> com.example.data.model.PhotoEditorMath.computePhotoVersion("$cleanPhotoUrl|${System.currentTimeMillis()}".toByteArray(Charsets.UTF_8))
            else -> ""
        }
        val updatedProd = KazitaProduct(
            id = prodId,
            storeId = store.id,
            name = cleanName,
            category = category.trim().ifBlank { "General" },
            description = description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
            photoUrl = cleanPhotoUrl,
            photoVersion = cleanPhotoVersion,
            galleryPhotos = resolvedGallery,
            detectedColors = cleanColors,
            stock = safeStock,
            minStock = safeMinStock,
            inStock = safeStock > 0,
            salePrice = salePrice,
            unitCost = safeUnitCost,
            commission = resolvedCommission,
            fixedSellerProfit = resolvedFixedProfit,
            visible = visible,
            allowPreOrderWithoutStock = resolvedAllowPreOrder,
            preOrderDepositAmount = preOrderDepositAmount.coerceAtLeast(0.0),
            lowStockAlertSent = if (safeStock > safeMinStock) false else (existingProd?.lowStockAlertSent ?: false),
            active = true,
            updatedAtMs = System.currentTimeMillis(),
            offer = cleanOffer,
            hasVariants = existingProd?.hasVariants ?: false,
            variantAttributes = existingProd?.variantAttributes.orEmpty(),
            variantCount = existingProd?.variantCount ?: 0
        )

        _products.value = if (existingProd == null) {
            listOf(updatedProd) + _products.value
        } else {
            _products.value.map { if (it.id == prodId) updatedProd else it }
        }
        handleStockAlertTransition(user, updatedProd, existingProd?.stock)

        val triggeredCount = checkAndTriggerRestockPreOrders(store.id, updatedProd)
        if (existingProd != null) {
            checkAndTriggerRestockWaitlistAlert(store.id, updatedProd.id, updatedProd.name, existingProd.stock, updatedProd.stock)
        }
        emitStoreAudit(
            store.id,
            if (existingProd == null) "PRODUCT_CREATED" else "PRODUCT_UPDATED",
            prodId,
            "'$cleanName' • Stock: $safeStock u. • Visible: ${if (visible) "Sí" else "Oculto"}"
        )
        persistLocal()

        _actionFeedback.value = if (triggeredCount > 0) {
            "Producto guardado. ¡$triggeredCount encargo(s) listos para avisar por WhatsApp!"
        } else {
            "Producto '$cleanName' guardado."
        }

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveProduct(
                    storeId = store.id,
                    product = updatedProd,
                    isNew = existingProd == null
                )
                if (res.isFailure) {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al guardar producto en la nube."
                }
            }
        }
        return true
    }

    fun saveProductOffer(productId: String, offer: ProductOffer?): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = getApplication<Application>().getString(R.string.offer_only_manager_error)
            return false
        }
        val prod = _products.value.firstOrNull { it.id == productId && it.storeId == store.id } ?: return false
        val cleanOffer = offer?.takeIf { it.value > 0.0 }?.let { cand ->
            val check = prod.copy(offer = cand).resolveEffectivePrice()
            if (!check.hasActiveOffer) {
                _actionFeedback.value = "El descuento debe dejar un precio final válido menor a ${formatCurrency(prod.salePrice)}."
                return false
            }
            cand
        }
        val prevProducts = _products.value
        val updated = prod.copy(offer = cleanOffer, updatedAtMs = System.currentTimeMillis())
        _products.value = prevProducts.map { if (it.id == productId) updated else it }
        emitStoreAudit(
            store.id,
            if (cleanOffer != null) "PRODUCT_OFFER_SET" else "PRODUCT_OFFER_CLEARED",
            productId,
            if (cleanOffer != null) "'${prod.name}' en oferta (${cleanOffer.value})" else "'${prod.name}' sin oferta."
        )
        persistLocal()
        _actionFeedback.value = if (cleanOffer != null) {
            "Oferta guardada en '${prod.name}'."
        } else {
            "Oferta quitada de '${prod.name}'."
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateProductOfferPartial(store.id, productId, cleanOffer)
                if (res.isFailure) {
                    _products.value = prevProducts
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar la oferta en Firestore."
                }
            }
        }
        return true
    }

    fun deleteProduct(productId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden eliminar productos."
            return false
        }
        val prod = _products.value.firstOrNull { it.id == productId && it.storeId == store.id && !it.deleted } ?: return false
        val previousProducts = _products.value
        val nowMs = System.currentTimeMillis()
        val actor = user.email.trim().lowercase()
        val updated = prod.copy(
            deleted = true,
            deletedAtMs = nowMs,
            deletedBy = actor,
            effectsReverted = null,
            effectsSummary = "",
            updatedAtMs = nowMs
        )
        _products.value = previousProducts.map { if (it.id == productId && it.storeId == store.id) updated else it }
        emitStoreAudit(
            store.id,
            "PRODUCT_MOVED_TO_TRASH",
            productId,
            "'${prod.name}' movido a la papelera por $actor."
        )
        persistLocal()
        _actionFeedback.value = "Producto '${prod.name}' movido a la papelera (30 días)."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.deleteProduct(store.id, productId, deletedBy = actor, deletedAtMs = nowMs)
                if (res.isFailure) {
                    _products.value = previousProducts
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al mover producto a la papelera."
                }
            }
        }
        return true
    }

    fun toggleProductVisibility(productId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden ocultar o mostrar productos."
            return false
        }
        val prod = _products.value.firstOrNull { it.id == productId && it.storeId == store.id } ?: return false
        val previousProducts = _products.value
        val updated = prod.copy(visible = !prod.visible, updatedAtMs = System.currentTimeMillis())
        _products.value = previousProducts.map { if (it.id == productId) updated else it }
        emitStoreAudit(
            store.id,
            "PRODUCT_VISIBILITY_CHANGED",
            productId,
            "'${prod.name}' marcado como ${if (updated.visible) "visible" else "oculto"}."
        )
        persistLocal()
        _actionFeedback.value = if (updated.visible) "'${prod.name}' visible en catálogo." else "'${prod.name}' oculto en catálogo."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveProduct(store.id, updated, isNew = false)
                if (res.isFailure) {
                    _products.value = previousProducts
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al cambiar visibilidad del producto."
                }
            }
        }
        return true
    }

    fun toggleProductAllowPreOrder(productId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (user.role != KazitaRole.OWNER && user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el dueño de la tienda puede activar o desactivar encargos sin stock."
            return false
        }
        val prod = _products.value.firstOrNull { it.id == productId && it.storeId == store.id } ?: return false
        val previousProducts = _products.value
        val updated = prod.copy(allowPreOrderWithoutStock = !prod.allowPreOrderWithoutStock, updatedAtMs = System.currentTimeMillis())
        _products.value = previousProducts.map { if (it.id == productId) updated else it }
        emitStoreAudit(
            store.id,
            "PRODUCT_PREORDER_POLICY_CHANGED",
            productId,
            "'${prod.name}' encargo sin stock: ${if (updated.allowPreOrderWithoutStock) "permitido" else "desactivado"}."
        )
        persistLocal()
        _actionFeedback.value = if (updated.allowPreOrderWithoutStock) {
            "'${prod.name}' ahora permite encargos sin stock."
        } else {
            "'${prod.name}' ya no permite encargos sin stock."
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveProduct(store.id, updated, isNew = false)
                if (res.isFailure) {
                    _products.value = previousProducts
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al actualizar encargos sin stock."
                }
            }
        }
        return true
    }

    fun quickRestockProduct(productId: String, addUnits: Int): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden ajustar stock manualmente."
            return false
        }
        val prod = _products.value.firstOrNull { it.id == productId && it.storeId == store.id } ?: return false
        if (prod.stock + addUnits < 0) {
            _actionFeedback.value = "El stock de '${prod.name}' no puede quedar negativo."
            return false
        }
        val nextStock = prod.stock + addUnits
        val updated = prod.copy(
            stock = nextStock,
            inStock = nextStock > 0,
            lowStockAlertSent = if (nextStock > prod.minStock) false else prod.lowStockAlertSent,
            updatedAtMs = System.currentTimeMillis()
        )
        _products.value = _products.value.map { if (it.id == productId) updated else it }
        handleStockAlertTransition(user, updated, prod.stock)
        val triggeredCount = checkAndTriggerRestockPreOrders(prod.storeId, updated)
        checkAndTriggerRestockWaitlistAlert(prod.storeId, updated.id, updated.name, prod.stock, updated.stock)
        emitStoreAudit(
            store.id,
            "STOCK_ADJUSTED",
            productId,
            "'${prod.name}' ${if (addUnits >= 0) "+$addUnits" else "$addUnits"} u. (nuevo stock: $nextStock u.)."
        )
        persistLocal()
        if (triggeredCount == 0) {
            _actionFeedback.value = if (updated.isOutOfStock || updated.isLowStock) {
                "⚠️ Stock bajo de '${prod.name}': quedan $nextStock u."
            } else {
                "Stock de '${prod.name}' actualizado a $nextStock u."
            }
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.adjustProductStockTransaction(
                    storeId = prod.storeId,
                    productId = productId,
                    deltaUnits = addUnits
                )
                if (res.isFailure) {
                    _products.value = _products.value.map { if (it.id == productId) prod else it }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Conflicto de stock concurrente; intenta de nuevo."
                }
            }
        }
        return true
    }

    fun setExactProductStock(productId: String, exactStock: Int): Boolean {
        val prod = _products.value.firstOrNull { it.id == productId } ?: return false
        val target = exactStock.coerceAtLeast(0)
        val delta = target - prod.stock
        if (delta == 0) return true
        return quickRestockProduct(productId, delta)
    }

    fun updateProductQuickFields(
        productId: String,
        salePrice: Double,
        stock: Int,
        minStock: Int,
        visible: Boolean,
        allowPreOrderWithoutStock: Boolean,
        offer: ProductOffer?
    ): Boolean {
        val existing = _products.value.firstOrNull { it.id == productId } ?: return false
        return saveProduct(
            existingId = existing.id,
            name = existing.name,
            category = existing.category,
            stock = stock,
            minStock = minStock,
            salePrice = salePrice,
            unitCost = existing.unitCost,
            fixedSellerProfit = existing.fixedSellerProfit,
            photoUrl = existing.photoUrl,
            detectedColors = existing.detectedColors,
            visible = visible,
            allowPreOrderWithoutStock = allowPreOrderWithoutStock,
            preOrderDepositAmount = existing.preOrderDepositAmount,
            commission = existing.commission,
            offer = offer,
            description = existing.description
        )
    }

    fun bulkSetProductsVisibility(productIds: List<String>, visible: Boolean): Int {
        val user = _sessionUser.value ?: return 0
        val store = resolveActiveUnblockedStore() ?: return 0
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden ocultar o mostrar productos."
            return 0
        }
        val targets = _products.value.filter { it.id in productIds && it.storeId == store.id && it.visible != visible }
        if (targets.isEmpty()) return 0
        val now = System.currentTimeMillis()
        val prev = _products.value
        val targetIds = targets.map { it.id }.toSet()
        val updatedList = prev.map { p ->
            if (p.id in targetIds) p.copy(visible = visible, updatedAtMs = now) else p
        }
        _products.value = updatedList
        targets.forEach { prod ->
            emitStoreAudit(
                store.id,
                "PRODUCT_VISIBILITY_CHANGED",
                prod.id,
                "'${prod.name}' marcado como ${if (visible) "visible" else "oculto"}."
            )
        }
        persistLocal()
        _actionFeedback.value = if (visible) {
            "${targets.size} producto(s) ahora visibles en catálogo."
        } else {
            "${targets.size} producto(s) ocultados del catálogo."
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val updatedMap = updatedList.filter { it.id in targetIds }
                updatedMap.forEach { upd ->
                    cloudRepo.saveProduct(store.id, upd, isNew = false)
                }
            }
        }
        return targets.size
    }

    fun bulkApplyProductOffer(productIds: List<String>, offer: ProductOffer?): Int {
        val user = _sessionUser.value ?: return 0
        val store = resolveActiveUnblockedStore() ?: return 0
        if (!user.role.isStoreManager) {
            _actionFeedback.value = getApplication<Application>().getString(R.string.offer_only_manager_error)
            return 0
        }
        val targets = _products.value.filter { it.id in productIds && it.storeId == store.id }
        if (targets.isEmpty()) return 0
        var updatedCount = 0
        targets.forEach { prod ->
            val cleanOffer = offer?.takeIf { it.value > 0.0 }?.takeIf { cand ->
                prod.copy(offer = cand).resolveEffectivePrice().hasActiveOffer
            }
            if (offer == null || cleanOffer != null) {
                if (saveProductOffer(prod.id, cleanOffer)) {
                    updatedCount++
                }
            }
        }
        if (updatedCount > 0) {
            _actionFeedback.value = if (offer != null) {
                "Oferta aplicada a $updatedCount producto(s)."
            } else {
                "Oferta quitada de $updatedCount producto(s)."
            }
        } else if (offer != null) {
            _actionFeedback.value = "La oferta no pudo aplicarse porque superaría el precio normal de los productos elegidos."
        }
        return updatedCount
    }

    fun applyProductPhotoBatchUpdate(updates: Map<String, Pair<String, String>>): Int {
        val user = _sessionUser.value ?: return 0
        val store = resolveActiveUnblockedStore() ?: return 0
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden editar fotos de productos."
            return 0
        }
        if (updates.isEmpty()) return 0
        val nowMs = System.currentTimeMillis()
        val updatedProducts = mutableListOf<KazitaProduct>()
        _products.value = _products.value.map { prod ->
            val edit = updates[prod.id]
            if (edit != null && prod.storeId == store.id && !prod.deleted) {
                val newCover = edit.first.trim().take(600)
                val newVersion = edit.second.trim().take(24)
                val prevGallery = com.example.data.model.PhotoEditorMath.resolveGalleryList(prod.photoUrl, prod.galleryPhotos)
                val nextGallery = if (prevGallery.isEmpty()) {
                    listOf(newCover)
                } else {
                    (listOf(newCover) + prevGallery.drop(1)).distinct().take(3)
                }
                val updated = prod.copy(
                    photoUrl = newCover,
                    photoVersion = newVersion,
                    galleryPhotos = nextGallery,
                    updatedAtMs = nowMs
                )
                updatedProducts.add(updated)
                updated
            } else {
                prod
            }
        }
        if (updatedProducts.isEmpty()) return 0
        persistLocal()
        _actionFeedback.value = getApplication<Application>().getString(R.string.batch_photo_done_count, updatedProducts.size)
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                updatedProducts.forEach { upd ->
                    cloudRepo.saveProduct(store.id, upd, isNew = false)
                }
            }
        }
        return updatedProducts.size
    }

    fun applySingleProductPhotoRevert(
        productId: String,
        restoredUrl: String,
        restoredVersion: String
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) return false
        val cleanUrl = restoredUrl.trim().take(600)
        val cleanVersion = restoredVersion.trim().take(24)
        val nowMs = System.currentTimeMillis()
        var targetUpdated: KazitaProduct? = null
        _products.value = _products.value.map { prod ->
            if (prod.id == productId && prod.storeId == store.id && !prod.deleted) {
                val prevGallery = com.example.data.model.PhotoEditorMath.resolveGalleryList(prod.photoUrl, prod.galleryPhotos)
                val nextGallery = if (prevGallery.isEmpty()) {
                    listOf(cleanUrl)
                } else {
                    (listOf(cleanUrl) + prevGallery.drop(1)).distinct().take(3)
                }
                val updated = prod.copy(
                    photoUrl = cleanUrl,
                    photoVersion = cleanVersion,
                    galleryPhotos = nextGallery,
                    updatedAtMs = nowMs
                )
                targetUpdated = updated
                updated
            } else {
                prod
            }
        }
        val upd = targetUpdated ?: return false
        persistLocal()
        _actionFeedback.value = getApplication<Application>().getString(R.string.photo_editor_restored_original)
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                cloudRepo.saveProduct(store.id, upd, isNew = false)
            }
        }
        return true
    }

    // ==================== PRODUCT VARIANTS (TALLE, COLOR Y ATRIBUTOS PROPIOS) ====================

    fun loadProductVariantsIfNeeded(
        productId: String,
        forceRefresh: Boolean = false,
        includeDeleted: Boolean = false,
        includePrivateCost: Boolean = false
    ) {
        val user = _sessionUser.value ?: return
        val store = resolveActiveUnblockedStore() ?: return
        if (productId.isBlank()) return
        if (!forceRefresh && _variantsByProductId.value.containsKey(productId)) return
        if (!user.isCloudAuthenticated) return
        if (productId in _variantsLoadingIds.value) return
        _variantsLoadingIds.value = _variantsLoadingIds.value + productId
        viewModelScope.launch {
            val res = cloudRepo.fetchProductVariants(
                storeId = store.id,
                productId = productId,
                includeDeleted = includeDeleted,
                includePrivateCost = includePrivateCost && user.role.isStoreManager
            )
            res.onSuccess { list ->
                _variantsByProductId.value = _variantsByProductId.value + (productId to list)
            }
            _variantsLoadingIds.value = _variantsLoadingIds.value - productId
        }
    }

    fun getCachedVariants(productId: String, includeDeleted: Boolean = false): List<ProductVariant> =
        _variantsByProductId.value[productId].orEmpty().let { list ->
            if (includeDeleted) list else list.filter { !it.deleted }
        }

    fun saveProductVariants(
        productId: String,
        attributes: List<VariantAttributeDef>,
        variants: List<ProductVariant>,
        removedVariantIdsToHardDelete: List<String> = emptyList()
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden editar variantes."
            return false
        }
        val cleanAttrs = ProductVariantMath.sanitizeAttributes(attributes)
        val bounded = variants.take(MAX_PRODUCT_VARIANTS)
        val activeCount = ProductVariantMath.activeVariantCount(bounded)
        val totalStock = ProductVariantMath.computeTotalStock(bounded)
        val nowMs = System.currentTimeMillis()
        val existingVariantsMap = _variantsByProductId.value
        val existingProducts = _products.value

        _variantsByProductId.value = existingVariantsMap + (productId to bounded)
        _products.value = existingProducts.map { prod ->
            if (prod.id == productId && prod.storeId == store.id) {
                prod.copy(
                    hasVariants = activeCount > 0 || cleanAttrs.isNotEmpty(),
                    variantAttributes = cleanAttrs,
                    variantCount = activeCount,
                    stock = totalStock,
                    inStock = totalStock > 0,
                    updatedAtMs = nowMs
                )
            } else prod
        }
        persistLocal()
        _actionFeedback.value = "Variantes guardadas ($activeCount activas • Stock total: $totalStock u.)."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveProductVariantsBatch(
                    storeId = store.id,
                    productId = productId,
                    attributes = cleanAttrs,
                    variants = bounded,
                    removedVariantIdsToHardDelete = removedVariantIdsToHardDelete,
                    isManager = true
                )
                if (res.isFailure) {
                    _variantsByProductId.value = existingVariantsMap
                    _products.value = existingProducts
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al guardar variantes en la nube."
                }
            }
        }
        return true
    }

    fun adjustVariantStock(productId: String, variantId: String, deltaUnits: Int): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden ajustar stock."
            return false
        }
        val currentList = _variantsByProductId.value[productId].orEmpty()
        val target = currentList.firstOrNull { it.id == variantId } ?: return false
        val nextVarStock = (target.stock + deltaUnits).coerceIn(0, 1_000_000)
        val actualDelta = nextVarStock - target.stock
        if (actualDelta == 0) return true
        val nowMs = System.currentTimeMillis()
        val prevVarMap = _variantsByProductId.value
        val prevProds = _products.value
        val nextList = currentList.map { if (it.id == variantId) it.copy(stock = nextVarStock, updatedAtMs = nowMs) else it }
        val nextTotal = ProductVariantMath.computeTotalStock(nextList)
        _variantsByProductId.value = prevVarMap + (productId to nextList)
        _products.value = prevProds.map { prod ->
            if (prod.id == productId) {
                prod.copy(stock = nextTotal, inStock = nextTotal > 0, updatedAtMs = nowMs)
            } else prod
        }
        persistLocal()
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.adjustVariantStockTransaction(store.id, productId, variantId, actualDelta)
                if (res.isFailure) {
                    _variantsByProductId.value = prevVarMap
                    _products.value = prevProds
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al ajustar stock de la variante."
                }
            }
        }
        return true
    }

    fun setExactVariantStock(productId: String, variantId: String, exactStock: Int): Boolean {
        val target = _variantsByProductId.value[productId]?.firstOrNull { it.id == variantId } ?: return false
        val delta = exactStock.coerceAtLeast(0) - target.stock
        if (delta == 0) return true
        return adjustVariantStock(productId, variantId, delta)
    }

    fun softDeleteOrRestoreVariant(productId: String, variantId: String, restore: Boolean): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) return false
        val currentList = _variantsByProductId.value[productId].orEmpty()
        val target = currentList.firstOrNull { it.id == variantId } ?: return false
        val nowMs = System.currentTimeMillis()
        val prevVarMap = _variantsByProductId.value
        val prevProds = _products.value
        val nextList = currentList.map { v ->
            if (v.id == variantId) {
                v.copy(
                    deleted = !restore,
                    deletedAtMs = if (restore) 0L else nowMs,
                    deletedBy = if (restore) "" else user.email.trim().lowercase(),
                    updatedAtMs = nowMs
                )
            } else v
        }
        val nextTotal = ProductVariantMath.computeTotalStock(nextList)
        val nextCount = ProductVariantMath.activeVariantCount(nextList)
        _variantsByProductId.value = prevVarMap + (productId to nextList)
        _products.value = prevProds.map { prod ->
            if (prod.id == productId) {
                prod.copy(stock = nextTotal, inStock = nextTotal > 0, variantCount = nextCount, updatedAtMs = nowMs)
            } else prod
        }
        persistLocal()
        _actionFeedback.value = if (restore) "Variante restaurada." else "Variante movida a papelera."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.softDeleteOrRestoreVariantBatch(store.id, productId, target, restore, user.email)
                if (res.isFailure) {
                    _variantsByProductId.value = prevVarMap
                    _products.value = prevProds
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al actualizar variante."
                }
            }
        }
        return true
    }

    fun bulkDeleteProducts(productIds: List<String>): Int {
        val user = _sessionUser.value ?: return 0
        val store = resolveActiveUnblockedStore() ?: return 0
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden eliminar productos."
            return 0
        }
        val targets = _products.value.filter { it.id in productIds && it.storeId == store.id && !it.deleted }
        if (targets.isEmpty()) return 0
        val targetIds = targets.map { it.id }.toSet()
        val prev = _products.value
        val nowMs = System.currentTimeMillis()
        val actor = user.email.trim().lowercase()
        _products.value = prev.map { prod ->
            if (prod.storeId == store.id && prod.id in targetIds) {
                prod.copy(
                    deleted = true,
                    deletedAtMs = nowMs,
                    deletedBy = actor,
                    effectsReverted = null,
                    effectsSummary = "",
                    updatedAtMs = nowMs
                )
            } else prod
        }
        targets.forEach { prod ->
            emitStoreAudit(
                store.id,
                "PRODUCT_MOVED_TO_TRASH",
                prod.id,
                "'${prod.name}' movido a la papelera en lote por $actor."
            )
        }
        persistLocal()
        _actionFeedback.value = "${targets.size} producto(s) movido(s) a la papelera (30 días)."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.deleteProductsBatchInChunks(
                    storeId = store.id,
                    productIds = targetIds.toList(),
                    deletedBy = actor,
                    deletedAtMs = nowMs
                )
                if (res.isFailure) {
                    _products.value = prev
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al mover productos a la papelera."
                }
            }
        }
        return targets.size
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

    // ==================== SALES & CATALOG CHECKOUT ====================

    fun clearLastCompletedSale() {
        _lastCompletedSale.value = null
    }

    fun consumePendingEditSaleCart(): PendingOfflineSaleRecord? {
        val current = _pendingEditSaleCart.value ?: return null
        _pendingEditSaleCart.value = null
        return current
    }

    fun openWhatsappOrderReview(rawText: String): Boolean {
        val clean = rawText.trim()
        if (clean.isBlank()) return false
        _pendingWhatsappOrderText.value = clean
        return true
    }

    fun dismissWhatsappOrderReview() {
        _pendingWhatsappOrderText.value = null
    }

    fun findDuplicateWhatsappOrder(sourceRef: String): WhatsappDuplicateMatch? {
        val cleanRef = sourceRef.trim()
        val storeId = resolveActiveStore()?.id.orEmpty()
        if (cleanRef.isBlank() || storeId.isBlank()) return null
        val dupSale = _sales.value.firstOrNull { it.storeId == storeId && it.sourceRef == cleanRef }
        if (dupSale != null) {
            return WhatsappDuplicateMatch(
                isPreOrder = false,
                recordId = dupSale.id,
                summaryLabel = "Venta ${dupSale.shortReceiptCode()} (${formatShortDate(dupSale.createdAtMs)})",
                createdAtMs = dupSale.createdAtMs
            )
        }
        val dupPreOrder = _preOrders.value.firstOrNull { it.storeId == storeId && it.sourceRef == cleanRef }
        if (dupPreOrder != null) {
            return WhatsappDuplicateMatch(
                isPreOrder = true,
                recordId = dupPreOrder.id,
                summaryLabel = "Encargo de ${dupPreOrder.customerName} (${formatShortDate(dupPreOrder.createdAtMs)})",
                createdAtMs = dupPreOrder.createdAtMs
            )
        }
        return null
    }

    fun prepareSaleFromWhatsappOrder(
        saleLines: List<CartLineItem>,
        clientId: String?,
        discountCodeInput: String = "",
        sellerId: String? = null,
        sourceRef: String = ""
    ): Boolean {
        val store = resolveActiveUnblockedStore() ?: return false
        val user = _sessionUser.value ?: return false
        if (saleLines.isEmpty()) {
            _actionFeedback.value = "Agregá al menos un producto para crear la venta."
            return false
        }
        val seller = if (user.role == KazitaRole.SELLER) {
            resolveActiveSellerMember(store.id)
        } else {
            sellerId?.takeIf { it.isNotBlank() }?.let { sid ->
                _members.value.firstOrNull { it.id == sid && it.storeId == store.id && it.active }
            } ?: resolveActiveSellerMember(store.id)
        } ?: return false
        val validCode = if (discountCodeInput.isNotBlank()) {
            val eval = evaluateDiscountCode(discountCodeInput, saleLines)
            if (eval is DiscountEvaluationResult.Applied) normalizeDiscountCode(eval.discountCode.code) else ""
        } else ""
        val selectedClient = clientId?.takeIf { it.isNotBlank() }?.let { cid ->
            _clients.value.firstOrNull { it.id == cid && it.storeId == store.id }
        }
        val now = System.currentTimeMillis()
        _pendingEditSaleCart.value = PendingOfflineSaleRecord(
            localId = "wa_draft_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            clientId = selectedClient?.id.orEmpty(),
            clientName = selectedClient?.name.orEmpty(),
            clientPhone = selectedClient?.contact.orEmpty(),
            paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
            paymentStatusRaw = SalePaymentStatus.PAGADA.name,
            lines = saleLines.map { line ->
                PendingOfflineSaleLine(
                    productId = line.product.id,
                    productName = line.product.name,
                    quantity = line.quantity,
                    unitPrice = line.effectiveUnitPrice(now),
                    sellerProfitPerUnit = line.product.effectiveSellerProfitPerUnit(),
                    variantId = line.variantId,
                    variantLabel = line.variantLabel
                )
            },
            sellerId = seller.id,
            sellerEmail = seller.email.ifBlank { user.email }.trim().lowercase(),
            sellerName = seller.name,
            discountCode = validCode,
            source = ORDER_SOURCE_WHATSAPP,
            sourceRef = sourceRef.trim().take(120),
            createdAtMs = now
        )
        _pendingWhatsappOrderText.value = null
        return true
    }

    fun createPreOrdersFromWhatsappOrder(
        preOrderItems: List<Pair<KazitaProduct, Int>>,
        customerName: String,
        customerPhone: String,
        depositTotal: Double,
        sellerId: String? = null,
        notes: String = "",
        sourceRef: String = ""
    ): List<KazitaPreOrder> {
        val store = resolveActiveUnblockedStore() ?: return emptyList()
        val user = _sessionUser.value ?: return emptyList()
        if (preOrderItems.isEmpty()) {
            _actionFeedback.value = "Elegí al menos un producto para crear el encargo."
            return emptyList()
        }
        val cleanCustomer = customerName.trim()
        val cleanPhone = when (val phoneRes = normalizeAndValidateWhatsappPhone(customerPhone)) {
            is WhatsappNormalizationResult.Valid -> phoneRes.digits
            else -> ""
        }
        if (cleanCustomer.length < 2 || cleanPhone.isBlank()) {
            _actionFeedback.value = "Ingresá nombre y WhatsApp válido del cliente (con código de país)."
            return emptyList()
        }
        val seller = if (user.role == KazitaRole.SELLER) {
            resolveActiveSellerMember(store.id)
        } else {
            sellerId?.takeIf { it.isNotBlank() }?.let { sid ->
                _members.value.firstOrNull { it.id == sid && it.storeId == store.id && it.active }
            } ?: resolveActiveSellerMember(store.id)
        } ?: return emptyList()

        val now = System.currentTimeMillis()
        val lineTotals = preOrderItems.map { (prod, qty) ->
            val safeQty = qty.coerceAtLeast(1)
            val unitPrice = prod.effectiveSalePrice(now).coerceAtLeast(0.0)
            Triple(prod, safeQty, unitPrice * safeQty)
        }
        val grandTotal = lineTotals.sumOf { it.third }.coerceAtLeast(0.0)
        val safeDepositTotal = depositTotal.coerceIn(0.0, grandTotal)
        if (safeDepositTotal <= 0.0) {
            _actionFeedback.value = "Ingresá un monto de seña mayor a cero para registrar el encargo."
            return emptyList()
        }

        val resolvedVendedorUid = seller.uid.ifBlank {
            if (seller.email.equals(user.email, ignoreCase = true)) user.uid else ""
        }
        val sellerCode = seller.effectiveSellerCode()
        val cleanSellerEmail = seller.email.ifBlank { user.email }.trim().lowercase()
        val cleanSourceRef = sourceRef.trim().take(120)
        var remainingDeposit = safeDepositTotal

        val created = lineTotals.mapIndexed { idx, (prod, safeQty, lineTotal) ->
            val lineDeposit = if (idx == lineTotals.lastIndex) {
                remainingDeposit.coerceIn(0.0, lineTotal)
            } else {
                val share = if (grandTotal > 0.0) (safeDepositTotal * (lineTotal / grandTotal)) else 0.0
                val rounded = (kotlin.math.round(share * 100.0) / 100.0).coerceIn(0.0, minOf(lineTotal, remainingDeposit))
                remainingDeposit = (remainingDeposit - rounded).coerceAtLeast(0.0)
                rounded
            }
            val unitPrice = prod.effectiveSalePrice(now).coerceAtLeast(0.0)
            KazitaPreOrder(
                id = "po_${UUID.randomUUID().toString().take(8)}",
                storeId = store.id,
                productId = prod.id,
                productName = prod.name,
                quantity = safeQty,
                unitPrice = unitPrice,
                fixedSellerProfitPerUnit = prod.effectiveSellerProfitPerUnit(),
                customerName = cleanCustomer,
                customerPhone = cleanPhone,
                depositAmount = lineDeposit,
                totalOrderAmount = lineTotal,
                vendedorId = resolvedVendedorUid,
                sellerId = seller.id,
                sellerCode = sellerCode,
                sellerEmail = cleanSellerEmail,
                sellerName = sanitizeMemberDisplayName(seller.name, fallback = cleanSellerEmail.substringBefore("@").ifBlank { "Equipo" }),
                sellerWhatsapp = seller.whatsappPhone,
                statusRaw = PreOrderStatus.SENADO_EN_CONSULTA.name,
                sourceRaw = ORDER_SOURCE_WHATSAPP,
                source = ORDER_SOURCE_WHATSAPP,
                sourceRef = cleanSourceRef,
                notes = notes.trim().take(300),
                createdAtMs = now,
                updatedAtMs = now
            )
        }

        _preOrders.value = created + _preOrders.value
        created.firstOrNull()?.let { upsertClientFromPreOrder(store.id, it) }
        persistLocal()
        _pendingWhatsappOrderText.value = null
        _actionFeedback.value = if (created.size == 1) {
            "Encargo con seña registrado para $cleanCustomer."
        } else {
            "${created.size} encargos con seña registrados para $cleanCustomer."
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                created.forEach { po ->
                    cloudRepo.savePreOrder(store.id, po, isNew = true)
                }
            }
        }
        return created
    }

    fun evaluatePricingForCart(
        cartLines: List<CartLineItem>,
        discountCodeInput: String = "",
        nowMs: Long = System.currentTimeMillis()
    ): CartPricingSummary {
        val storeId = resolveActiveStore()?.id.orEmpty()
        val storePromos = _promotions.value.filter { it.storeId == storeId }
        val storeCodes = _discountCodes.value.filter { it.storeId == storeId }
        return evaluateCartPricing(
            cartLines = cartLines,
            promotions = storePromos,
            discountCodes = storeCodes,
            discountCodeInput = discountCodeInput,
            nowMs = nowMs
        )
    }

    fun evaluateDiscountCode(
        rawInput: String,
        cartLines: List<CartLineItem>,
        nowMs: Long = System.currentTimeMillis()
    ): DiscountEvaluationResult {
        val storeId = resolveActiveStore()?.id.orEmpty()
        val storeCodes = _discountCodes.value.filter { it.storeId == storeId }
        if (cartLines.isEmpty()) {
            return evaluateDiscountCodeForCart(
                rawInput = rawInput,
                codes = storeCodes,
                cartLines = cartLines,
                nowMs = nowMs
            )
        }
        return evaluatePricingForCart(cartLines, rawInput, nowMs).discountEvaluation
            ?: DiscountEvaluationResult.Invalid("Ingresá un código de descuento.")
    }

    fun savePromotion(promotion: KazitaPromotion, isNew: Boolean): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador puede administrar promociones."
            return false
        }
        val cleanName = promotion.name.trim().take(80)
        if (cleanName.length < 2) {
            _actionFeedback.value = "Escribí un nombre de al menos 2 caracteres."
            return false
        }
        val promoType = promotion.type
        val promoScope = promotion.scope
        when (promoType) {
            PromotionType.COMBO -> {
                if (promotion.comboItems.isEmpty()) {
                    _actionFeedback.value = "Elegí al menos un producto para armar el combo."
                    return false
                }
                if (promotion.fixedPrice <= 0.0) {
                    _actionFeedback.value = "Ingresá un precio válido para el combo."
                    return false
                }
            }
            PromotionType.BUY_X_PAY_Y -> {
                if (promotion.payQuantity < 1 || promotion.buyQuantity <= promotion.payQuantity) {
                    _actionFeedback.value = "En Llevá más, pagá menos la cantidad llevada debe ser mayor a la pagada (ej. 2x1 o 3x2)."
                    return false
                }
            }
            PromotionType.SECOND_UNIT_DISCOUNT -> {
                if (promotion.secondUnitDiscountPercent !in 1.0..99.0) {
                    _actionFeedback.value = "Ingresá un porcentaje entre 1% y 99% para la 2da unidad."
                    return false
                }
            }
            PromotionType.QUANTITY_PRICE -> {
                if (promotion.buyQuantity < 2 || promotion.fixedPrice <= 0.0) {
                    _actionFeedback.value = "Indicá cantidad (mínimo 2) y precio total por cantidad."
                    return false
                }
            }
        }
        if (promoType != PromotionType.COMBO) {
            if (promoScope == PromotionScope.PRODUCTS && promotion.productIds.isEmpty()) {
                _actionFeedback.value = "Elegí al menos un producto para esta promoción."
                return false
            }
            if (promoScope == PromotionScope.CATEGORY && promotion.category.trim().isBlank()) {
                _actionFeedback.value = "Elegí una categoría para esta promoción."
                return false
            }
        }

        val nowMs = System.currentTimeMillis()
        val cleanId = promotion.id.trim().ifBlank { "promo_${UUID.randomUUID().toString().take(8)}" }
        val existing = _promotions.value.firstOrNull { it.storeId == store.id && it.id == cleanId }
        val prodById = _products.value.filter { it.storeId == store.id }.associateBy { it.id }
        val cleanComboItems = if (promoType == PromotionType.COMBO) {
            promotion.comboItems
                .filter { it.productId.isNotBlank() && it.quantity > 0 }
                .groupBy { it.productId }
                .map { (pid, list) ->
                    PromotionComboItem(
                        productId = pid,
                        quantity = list.sumOf { it.quantity.coerceAtLeast(1) }.coerceIn(1, 100),
                        productName = list.first().productName.ifBlank { prodById[pid]?.name.orEmpty() }.take(80)
                    )
                }
        } else emptyList()
        val cleanProductIds = if (promoType != PromotionType.COMBO && promoScope == PromotionScope.PRODUCTS) {
            promotion.productIds.map { it.trim().take(120) }.filter { it.isNotBlank() }.distinct().take(100)
        } else emptyList()

        val cleanModel = promotion.copy(
            id = cleanId,
            storeId = store.id,
            name = cleanName,
            typeRaw = promoType.name,
            scopeRaw = promoScope.name,
            productIds = cleanProductIds,
            category = if (promoType != PromotionType.COMBO && promoScope == PromotionScope.CATEGORY) {
                promotion.category.trim().take(40)
            } else "",
            comboItems = cleanComboItems,
            buyQuantity = promotion.buyQuantity.coerceIn(1, 100),
            payQuantity = promotion.payQuantity.coerceIn(0, 100),
            fixedPrice = kotlin.math.round(promotion.fixedPrice).coerceAtLeast(0.0),
            secondUnitDiscountPercent = promotion.secondUnitDiscountPercent.coerceIn(0.0, 100.0),
            startsAtMs = promotion.startsAtMs.coerceAtLeast(0L),
            endsAtMs = promotion.endsAtMs.coerceAtLeast(0L),
            maxUses = promotion.maxUses.coerceAtLeast(0),
            usedCount = if (isNew) 0 else (existing?.usedCount ?: promotion.usedCount).coerceAtLeast(0),
            createdAtMs = if (isNew) nowMs else (existing?.createdAtMs ?: nowMs),
            updatedAtMs = nowMs
        )

        val prevList = _promotions.value
        _promotions.value = if (existing == null) {
            listOf(cleanModel) + prevList
        } else {
            prevList.map { if (it.storeId == store.id && it.id == cleanId) cleanModel else it }
        }
        val storeProds = _products.value.filter { it.storeId == store.id }
        emitStoreAudit(
            store.id,
            if (isNew) "PROMOTION_CREATED" else "PROMOTION_UPDATED",
            cleanId,
            "${cleanModel.name} (${cleanModel.ruleSummary(storeProds)})"
        )
        persistLocal()
        _actionFeedback.value = if (isNew) "Promoción '${cleanModel.name}' creada." else "Promoción '${cleanModel.name}' actualizada."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.savePromotion(store.id, cleanModel, isNew = isNew)
                if (res.isFailure) {
                    _promotions.value = prevList
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al guardar la promoción."
                }
            }
        }
        return true
    }

    fun togglePromotionActive(promoId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador puede pausar o activar promociones."
            return false
        }
        val target = _promotions.value.firstOrNull { it.storeId == store.id && it.id == promoId } ?: return false
        val nextActive = !target.active
        val prevList = _promotions.value
        _promotions.value = prevList.map {
            if (it.storeId == store.id && it.id == promoId) {
                it.copy(active = nextActive, updatedAtMs = System.currentTimeMillis())
            } else it
        }
        persistLocal()
        _actionFeedback.value = if (nextActive) "Promoción '${target.name}' activada." else "Promoción '${target.name}' pausada."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.togglePromotionActive(store.id, promoId, nextActive)
                if (res.isFailure) {
                    _promotions.value = prevList
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo actualizar la promoción."
                }
            }
        }
        return true
    }

    fun duplicatePromotion(promoId: String): Boolean {
        val store = resolveActiveUnblockedStore() ?: return false
        val target = _promotions.value.firstOrNull { it.storeId == store.id && it.id == promoId } ?: return false
        val now = System.currentTimeMillis()
        val copyPromo = target.copy(
            id = "promo_${UUID.randomUUID().toString().take(8)}",
            name = "Copia de ${target.name}".take(80),
            usedCount = 0,
            createdAtMs = now,
            updatedAtMs = now
        )
        return savePromotion(copyPromo, isNew = true)
    }

    fun deletePromotion(promoId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador puede eliminar promociones."
            return false
        }
        val target = _promotions.value.firstOrNull { it.storeId == store.id && it.id == promoId && !it.deleted } ?: return false
        val prevList = _promotions.value
        val nowMs = System.currentTimeMillis()
        val actor = user.email.trim().lowercase()
        _promotions.value = prevList.map { pr ->
            if (pr.storeId == store.id && pr.id == promoId) {
                pr.copy(deleted = true, deletedAtMs = nowMs, deletedBy = actor, updatedAtMs = nowMs)
            } else pr
        }
        emitStoreAudit(store.id, "PROMOTION_MOVED_TO_TRASH", promoId, "Promoción '${target.name}' movida a la papelera.")
        persistLocal()
        _actionFeedback.value = "Promoción '${target.name}' movida a la papelera (30 días)."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.deletePromotion(store.id, promoId, deletedBy = actor, deletedAtMs = nowMs)
                if (res.isFailure) {
                    _promotions.value = prevList
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo mover la promoción a la papelera."
                }
            }
        }
        return true
    }

    fun saveDiscountCode(discountCode: DiscountCode, isNew: Boolean): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador puede administrar códigos de descuento."
            return false
        }
        val cleanCode = normalizeDiscountCode(discountCode.code)
        if (!isValidDiscountCodeFormat(cleanCode)) {
            _actionFeedback.value = "El código debe tener entre 4 y 12 letras o números sin espacios."
            return false
        }
        if (discountCode.value <= 0.0 || (discountCode.type == DiscountCodeType.PERCENT && discountCode.value > 100.0)) {
            _actionFeedback.value = "Ingresá un valor de descuento válido."
            return false
        }
        if (discountCode.scope == DiscountScopeType.SELECTED_PRODUCTS && discountCode.productIds.isEmpty()) {
            _actionFeedback.value = "Elegí al menos un producto para este código."
            return false
        }
        val storeCodes = _discountCodes.value.filter { it.storeId == store.id }
        val existing = storeCodes.firstOrNull { normalizeDiscountCode(it.code) == cleanCode }
        if (isNew && existing != null) {
            _actionFeedback.value = "Ya existe el código $cleanCode en tu tienda."
            return false
        }
        val nowMs = System.currentTimeMillis()
        val cleanProductIds = if (discountCode.scope == DiscountScopeType.SELECTED_PRODUCTS) {
            discountCode.productIds.map { it.trim().take(120) }.filter { it.isNotBlank() }.distinct().take(100)
        } else emptyList()
        val cleanModel = discountCode.copy(
            code = cleanCode,
            storeId = store.id,
            typeRaw = discountCode.type.name,
            value = discountCode.value.coerceAtLeast(0.0),
            startsAtMs = discountCode.startsAtMs.coerceAtLeast(0L),
            endsAtMs = discountCode.endsAtMs.coerceAtLeast(0L),
            maxUses = discountCode.maxUses.coerceAtLeast(0),
            usedCount = (existing?.usedCount ?: discountCode.usedCount).coerceAtLeast(0),
            minPurchase = discountCode.minPurchase.coerceAtLeast(0.0),
            scopeRaw = discountCode.scope.name,
            productIds = cleanProductIds,
            createdAtMs = existing?.createdAtMs ?: nowMs,
            updatedAtMs = nowMs
        )
        val prevCodes = _discountCodes.value
        _discountCodes.value = if (existing == null) {
            listOf(cleanModel) + prevCodes
        } else {
            prevCodes.map { if (it.storeId == store.id && normalizeDiscountCode(it.code) == cleanCode) cleanModel else it }
        }
        emitStoreAudit(
            store.id,
            if (isNew) "DISCOUNT_CODE_CREATED" else "DISCOUNT_CODE_UPDATED",
            cleanCode,
            "$cleanCode (${cleanModel.valueSummary()})"
        )
        persistLocal()
        _actionFeedback.value = if (isNew) "Código $cleanCode creado." else "Código $cleanCode actualizado."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveDiscountCode(store.id, cleanModel, isNew = isNew)
                if (res.isFailure) {
                    _discountCodes.value = prevCodes
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al guardar el código en Firestore."
                }
            }
        }
        return true
    }

    fun toggleDiscountCodeActive(code: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador puede cambiar el estado de códigos."
            return false
        }
        val cleanCode = normalizeDiscountCode(code)
        val target = _discountCodes.value.firstOrNull {
            it.storeId == store.id && normalizeDiscountCode(it.code) == cleanCode
        } ?: return false
        val nextActive = !target.active
        val prevCodes = _discountCodes.value
        _discountCodes.value = prevCodes.map {
            if (it.storeId == store.id && normalizeDiscountCode(it.code) == cleanCode) {
                it.copy(active = nextActive, updatedAtMs = System.currentTimeMillis())
            } else it
        }
        persistLocal()
        _actionFeedback.value = if (nextActive) "Código $cleanCode activado." else "Código $cleanCode desactivado."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.toggleDiscountCodeActive(store.id, cleanCode, nextActive)
                if (res.isFailure) {
                    _discountCodes.value = prevCodes
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo actualizar el código."
                }
            }
        }
        return true
    }

    fun deleteDiscountCode(code: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador puede eliminar códigos."
            return false
        }
        val cleanCode = normalizeDiscountCode(code)
        val prevCodes = _discountCodes.value
        if (prevCodes.none { it.storeId == store.id && normalizeDiscountCode(it.code) == cleanCode && !it.deleted }) {
            return false
        }
        val nowMs = System.currentTimeMillis()
        val actor = user.email.trim().lowercase()
        _discountCodes.value = prevCodes.map { dc ->
            if (dc.storeId == store.id && normalizeDiscountCode(dc.code) == cleanCode) {
                dc.copy(deleted = true, deletedAtMs = nowMs, deletedBy = actor, updatedAtMs = nowMs)
            } else dc
        }
        emitStoreAudit(store.id, "DISCOUNT_CODE_MOVED_TO_TRASH", cleanCode, "Código $cleanCode movido a la papelera.")
        persistLocal()
        _actionFeedback.value = "Código $cleanCode movido a la papelera (30 días)."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.deleteDiscountCode(store.id, cleanCode, deletedBy = actor, deletedAtMs = nowMs)
                if (res.isFailure) {
                    _discountCodes.value = prevCodes
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo mover el código a la papelera."
                }
            }
        }
        return true
    }

    fun completeSale(
        cartLines: List<CartLineItem>,
        sellerId: String,
        paymentMethod: SalePaymentMethod = SalePaymentMethod.EFECTIVO,
        paymentStatus: SalePaymentStatus = SalePaymentStatus.PAGADA,
        amountPaidInput: Double? = null,
        clientId: String? = null,
        discountCodeInput: String = "",
        source: String = "",
        sourceRef: String = "",
        giftCardCode: String = "",
        giftCardAppliedAmount: Double = 0.0,
        paymentMethodId: String = "",
        paymentMethodLabel: String = "",
        paymentAdjustment: Double = 0.0,
        lineAdjustments: List<Double> = emptyList()
    ): Boolean {
        val store = resolveActiveUnblockedStore() ?: return false
        val user = _sessionUser.value ?: return false
        val cleanGiftCode = com.example.data.model.normalizeGiftCardCode(giftCardCode)
        val cleanGiftAmt = if (cleanGiftCode.isNotBlank()) com.example.data.model.roundMoney(giftCardAppliedAmount.coerceAtLeast(0.0)) else 0.0
        if (cleanGiftCode.isNotBlank() && cleanGiftAmt > 0.01 && _isOffline.value && user.isCloudAuthenticated) {
            _actionFeedback.value = "Necesitás conexión a internet para canjear un vale de regalo."
            return false
        }
        if (cartLines.isEmpty()) {
            _actionFeedback.value = "Agrega al menos un producto para confirmar la venta."
            return false
        }
        for (line in cartLines) {
            val latest = _products.value.firstOrNull { it.id == line.product.id }
            if (latest == null || latest.stock < line.quantity) {
                _actionFeedback.value = "Stock insuficiente para '${line.displayName}'."
                return false
            }
            if (line.variantId.isNotBlank()) {
                val cachedVar = _variantsByProductId.value[line.product.id]?.firstOrNull { it.id == line.variantId }
                val knownVarStock = cachedVar?.stock ?: line.variantStock
                if (knownVarStock != null && knownVarStock < line.quantity) {
                    _actionFeedback.value = "Stock insuficiente para '${line.displayName}' (quedan $knownVarStock u.)."
                    return false
                }
            }
        }

        val seller = if (user.role == KazitaRole.SELLER) {
            resolveActiveSellerMember(store.id)
        } else {
            _members.value.firstOrNull { it.id == sellerId && it.storeId == store.id }
                ?: resolveActiveSellerMember(store.id)
        } ?: return false

        val now = System.currentTimeMillis()
        val pricing = evaluatePricingForCart(cartLines, discountCodeInput, now)
        if (discountCodeInput.isNotBlank() && pricing.discountEvaluation is DiscountEvaluationResult.Invalid) {
            _actionFeedback.value = pricing.discountEvaluation.reason
            return false
        }
        val cartSubtotal = pricing.prePromoSubtotal.coerceAtLeast(0.0)
        val appliedDiscountCode = pricing.appliedDiscountCode
        val appliedDiscountAmount = pricing.codeDiscountAmount
        val appliedPromoDiscountAmount = pricing.promoDiscountTotal
        val promoSummaryText = pricing.appliedPromotions
            .joinToString(" · ") { "${it.promo.name} (−${formatCurrency(it.discountAmount)})" }
            .take(160)
        val baseTotalBeforeMethod = pricing.finalTotal.coerceAtLeast(0.0)
        val pmSettings = _activeStorePaymentMethodsSettings.value
        val resolvedRule = if (paymentMethodId.isNotBlank()) pmSettings.findRule(paymentMethodId) else null
        val maxAllowedAdjustment = baseTotalBeforeMethod * (com.example.data.model.MAX_PAYMENT_METHOD_PERCENT / 100.0) + 1.0
        val cleanPaymentAdjustment = if (kotlin.math.abs(paymentAdjustment) >= 0.5) {
            val roundedAdj = kotlin.math.round(paymentAdjustment)
            roundedAdj.coerceIn(-minOf(maxAllowedAdjustment, kotlin.math.round(baseTotalBeforeMethod)), maxAllowedAdjustment)
        } else 0.0
        val total = (baseTotalBeforeMethod + cleanPaymentAdjustment).coerceAtLeast(0.0)

        val selectedClient = clientId?.takeIf { it.isNotBlank() }?.let { cid ->
            _clients.value.firstOrNull { it.id == cid && it.storeId == store.id }
        }
        val requestedCredit = paymentStatus != SalePaymentStatus.PAGADA
        if (requestedCredit && selectedClient == null) {
            _actionFeedback.value = getApplication<Application>().getString(R.string.sale_client_required_error)
            return false
        }

        val rawPaid = when (paymentStatus) {
            SalePaymentStatus.PAGADA -> total
            SalePaymentStatus.PENDIENTE -> 0.0
            SalePaymentStatus.PARCIAL -> (amountPaidInput ?: 0.0).coerceIn(0.0, total)
        }
        val allocation = computePartialPaymentAllocation(total, rawPaid)
        val resolvedStatus = when {
            allocation.isFullyPaid -> SalePaymentStatus.PAGADA
            allocation.paidAmount <= 0.01 -> SalePaymentStatus.PENDIENTE
            else -> SalePaymentStatus.PARCIAL
        }

        val baseSellerProfit = computeProratedSellerProfit(pricing)
        val sellerProfit = if (
            pmSettings.includeAdjustmentInCommission &&
            baseTotalBeforeMethod > 0.01 &&
            kotlin.math.abs(cleanPaymentAdjustment) >= 0.5
        ) {
            val ratio = (total / baseTotalBeforeMethod).coerceAtLeast(0.0)
            (kotlin.math.round(baseSellerProfit * ratio * 100.0) / 100.0).coerceAtLeast(0.0)
        } else {
            baseSellerProfit
        }
        val summary = cartLines.joinToString(" • ") { "${it.quantity}x ${it.displayName}" }
        val baseReceiptLines = pricing.toReceiptLines()
        val effectiveLineAdjustments = if (
            lineAdjustments.size == baseReceiptLines.size &&
            kotlin.math.abs(cleanPaymentAdjustment) >= 0.5
        ) {
            lineAdjustments
        } else if (kotlin.math.abs(cleanPaymentAdjustment) >= 0.5) {
            com.example.data.model.prorateLineAdjustments(
                baseReceiptLines.map { it.subtotal },
                cleanPaymentAdjustment
            )
        } else {
            List(baseReceiptLines.size) { 0.0 }
        }
        val receiptLines = baseReceiptLines.mapIndexed { idx, line ->
            val adj = effectiveLineAdjustments.getOrElse(idx) { 0.0 }
            val adjComm = if (
                pmSettings.includeAdjustmentInCommission &&
                baseTotalBeforeMethod > 0.01 &&
                kotlin.math.abs(cleanPaymentAdjustment) >= 0.5
            ) {
                (kotlin.math.round(line.commissionAmount * (total / baseTotalBeforeMethod) * 100.0) / 100.0)
                    .coerceAtLeast(0.0)
            } else line.commissionAmount
            line.copy(lineAdjustment = adj, commissionAmount = adjComm)
        }
        val resolvedMethodLabel = paymentMethodLabel.trim()
            .ifBlank { resolvedRule?.name.orEmpty() }
            .ifBlank { paymentMethod.label }
            .take(com.example.data.model.MAX_PAYMENT_METHOD_NAME_CHARS)
        val resolvedMethodId = paymentMethodId.trim()
            .ifBlank { resolvedRule?.id.orEmpty() }
            .take(24)
        val qtyMap = cartLines.groupBy { it.product.id }.mapValues { (_, list) -> list.sumOf { it.quantity } }
        val variantQtyMap = cartLines.filter { it.variantId.isNotBlank() }
            .groupBy { it.product.id to it.variantId }
            .mapValues { (_, list) -> list.sumOf { it.quantity } }

        val previousProducts = _products.value
        val previousVariantsMap = _variantsByProductId.value
        if (variantQtyMap.isNotEmpty()) {
            val nextVarMap = previousVariantsMap.toMutableMap()
            variantQtyMap.forEach { (key, dec) ->
                val (pid, vid) = key
                val curList = nextVarMap[pid] ?: return@forEach
                nextVarMap[pid] = curList.map { v ->
                    if (v.id == vid) v.copy(stock = (v.stock - dec).coerceAtLeast(0), updatedAtMs = now) else v
                }
            }
            _variantsByProductId.value = nextVarMap
        }
        val previousMembers = _members.value
        val previousClients = _clients.value
        val previousDiscountCodes = _discountCodes.value
        val previousPromotions = _promotions.value
        val updatedProducts = previousProducts.map { prod ->
            val dec = qtyMap[prod.id] ?: 0
            if (dec > 0) {
                val nextStock = (prod.stock - dec).coerceAtLeast(0)
                prod.copy(
                    stock = nextStock,
                    inStock = nextStock > 0,
                    lowStockAlertSent = if (nextStock > prod.minStock) false else prod.lowStockAlertSent,
                    updatedAtMs = now
                )
            } else prod
        }
        val updatedSeller = seller.copy(
            todaySalesTotal = seller.todaySalesTotal + total,
            todayFixedProfitTotal = seller.todayFixedProfitTotal + sellerProfit
        )
        val sale = KazitaSale(
            id = "sale_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            sellerId = seller.id,
            sellerEmail = seller.email.ifBlank { user.email }.trim().lowercase(),
            sellerName = sanitizeMemberDisplayName(seller.name, fallback = seller.email.substringBefore("@").ifBlank { "Equipo" }),
            itemsSummary = summary,
            lineItems = receiptLines,
            totalAmount = total,
            paymentMethodRaw = paymentMethod.name,
            paymentStatusRaw = resolvedStatus.name,
            amountPaid = allocation.paidAmount,
            balancePending = allocation.remainingBalance,
            clientId = selectedClient?.id.orEmpty(),
            clientName = selectedClient?.name.orEmpty(),
            clientPhone = selectedClient?.contact.orEmpty(),
            sellerProfitEarned = sellerProfit,
            discountCode = appliedDiscountCode,
            discountAmount = appliedDiscountAmount,
            promoDiscountAmount = appliedPromoDiscountAmount,
            promoSummary = promoSummaryText,
            source = source.trim().take(32),
            sourceRef = sourceRef.trim().take(120),
            commissionTotal = sellerProfit,
            hasCommissionSnapshot = true,
            createdAtMs = now,
            updatedAtMs = now,
            giftCardCode = cleanGiftCode,
            giftCardAppliedAmount = cleanGiftAmt,
            paymentMethodId = resolvedMethodId,
            paymentMethodLabel = resolvedMethodLabel,
            paymentAdjustment = cleanPaymentAdjustment
        )
        if (cleanGiftCode.isNotBlank() && cleanGiftAmt > 0.01) {
            val redemptionId = "red_${UUID.randomUUID().toString().take(8)}"
            _giftCards.value = _giftCards.value.map { c ->
                if (c.storeId == store.id && c.code == cleanGiftCode) {
                    val rem = com.example.data.model.roundMoney((c.balance - cleanGiftAmt).coerceAtLeast(0.0))
                    c.copy(
                        balance = rem,
                        statusRaw = if (rem <= 0.01) com.example.data.model.GiftCardStatus.USED.name else com.example.data.model.GiftCardStatus.ACTIVE.name,
                        updatedAtMs = now
                    )
                } else c
            }
            if (user.isCloudAuthenticated) {
                viewModelScope.launch {
                    cloudRepo.redeemGiftCardAtomically(
                        storeId = store.id,
                        code = cleanGiftCode,
                        saleId = sale.id,
                        amount = cleanGiftAmt,
                        redemptionId = redemptionId,
                        userUid = user.uid,
                        userEmail = user.email,
                        userName = user.displayName
                    ).onFailure { err ->
                        _actionFeedback.value = err.message ?: "No se pudo descontar el saldo del vale."
                    }
                }
            }
            _validatedGiftCardCheck.value = null
        }

        _products.value = updatedProducts
        updatedProducts.forEach { upd ->
            val oldStock = previousProducts.firstOrNull { it.id == upd.id }?.stock ?: upd.stock
            handleStockAlertTransition(user, upd, oldStock)
        }
        _members.value = previousMembers.map { if (it.id == seller.id) updatedSeller else it }
        if (appliedDiscountCode.isNotBlank() && appliedDiscountAmount > 0.0) {
            _discountCodes.value = previousDiscountCodes.map { dc ->
                if (dc.storeId == store.id && normalizeDiscountCode(dc.code) == appliedDiscountCode) {
                    dc.copy(usedCount = dc.usedCount + 1, updatedAtMs = now)
                } else dc
            }
        }
        if (pricing.appliedPromoUsageCounts.isNotEmpty()) {
            _promotions.value = previousPromotions.map { pr ->
                val usedDelta = pricing.appliedPromoUsageCounts[pr.id] ?: 0
                if (pr.storeId == store.id && usedDelta > 0) {
                    pr.copy(usedCount = pr.usedCount + usedDelta, updatedAtMs = now)
                } else pr
            }
        }
        if (selectedClient != null) {
            val firstBoughtName = cartLines.firstOrNull()?.product?.name.orEmpty().trim().take(100)
            _clients.value = previousClients.map { cli ->
                if (cli.id == selectedClient.id) {
                    cli.copy(
                        creditBalance = if (allocation.remainingBalance > 0.01) {
                            (cli.creditBalance + allocation.remainingBalance).coerceAtLeast(0.0)
                        } else {
                            cli.creditBalance
                        },
                        lastOrderAtMs = now,
                        lastPurchaseAtMs = now,
                        purchaseCount = cli.purchaseCount + 1,
                        totalSpent = cli.totalSpent + total,
                        lastProductName = firstBoughtName.ifBlank { cli.lastProductName },
                        updatedAtMs = now
                    )
                } else cli
            }
        }
        _sales.value = listOf(sale) + _sales.value
        _lastCompletedSale.value = sale
        val dayKey = formatDayKey(now)
        val curStats = _storeStatsByStore.value[store.id] ?: StoreStatsSummary(storeId = store.id)
        val curDay = curStats.days[dayKey] ?: StoreDayStats()
        val nextDays = curStats.days.toMutableMap().apply {
            put(dayKey, StoreDayStats(count = curDay.count + 1, total = curDay.total + total))
        }
        val nextStats = curStats.copy(
            storeId = store.id,
            lastActivityAtMs = maxOf(curStats.lastActivityAtMs, now),
            lastSaleAtMs = maxOf(curStats.lastSaleAtMs, now),
            lastDayKey = dayKey,
            days = nextDays,
            updatedAtMs = now
        )
        val nextStatsMap = _storeStatsByStore.value + (store.id to nextStats)
        _storeStatsByStore.value = nextStatsMap
        localStore.saveSuperuserStoreStatsMap(nextStatsMap)
        persistLocal()

        val lowAlertNames = if (user.role.isStoreManager) {
            updatedProducts.filter { qtyMap.containsKey(it.id) && (it.isOutOfStock || it.isLowStock) }.map { "${it.name} (${it.stock} u.)" }
        } else emptyList()
        _actionFeedback.value = when {
            lowAlertNames.isNotEmpty() ->
                "Venta registrada (${formatCurrency(total)}). ⚠️ Stock bajo: ${lowAlertNames.joinToString(", ")}"
            _isOffline.value ->
                "Venta guardada sin conexión (${formatCurrency(total)}). Se sincronizará al reconectar."
            else ->
                "Venta registrada por ${formatCurrency(total)} (${seller.name})."
        }

        val testCommitOverride = saleBatchCommitOverrideForTesting
        if (user.isCloudAuthenticated || testCommitOverride != null) {
            val offlineSnapshotRecord = PendingOfflineSaleRecord(
                localId = sale.id,
                storeId = store.id,
                clientId = sale.clientId,
                clientName = sale.clientName,
                clientPhone = sale.clientPhone,
                paymentMethodRaw = sale.paymentMethodRaw,
                paymentStatusRaw = sale.paymentStatusRaw,
                amountPaid = sale.amountPaid,
                lines = cartLines.map { line ->
                    PendingOfflineSaleLine(
                        productId = line.product.id,
                        productName = line.product.name,
                        quantity = line.quantity,
                        unitPrice = line.effectiveUnitPrice(now),
                        sellerProfitPerUnit = line.product.effectiveSellerProfitPerUnit(),
                        variantId = line.variantId,
                        variantLabel = line.variantLabel
                    )
                },
                sellerId = seller.id,
                sellerEmail = sale.sellerEmail,
                sellerName = sale.sellerName,
                totalAmount = total,
                sellerProfitEarned = sellerProfit,
                discountCode = appliedDiscountCode,
                discountAmount = appliedDiscountAmount,
                promoDiscountAmount = appliedPromoDiscountAmount,
                promoSummary = promoSummaryText,
                source = sale.source,
                sourceRef = sale.sourceRef,
                createdAtMs = now
            )

            viewModelScope.launch {
                val res = if (testCommitOverride != null) {
                    testCommitOverride(sale, cartLines)
                } else {
                    cloudRepo.completeSaleTransaction(
                        storeId = store.id,
                        cartLines = cartLines,
                        sellerMember = seller,
                        sale = sale,
                        isManager = user.role.isStoreManager,
                        appliedPromoUsageCounts = pricing.appliedPromoUsageCounts,
                        isOfflineHint = _isOffline.value,
                        onDeferredCommitSuccess = {
                            _failedOfflineSales.value = _failedOfflineSales.value.filterNot { it.localId == sale.id }
                            persistLocal()
                        },
                        onDeferredCommitFailure = { detail ->
                            recordFailedOfflineSale(
                                offlineSnapshotRecord,
                                detail,
                                previousProducts,
                                previousMembers,
                                previousClients,
                                previousDiscountCodes,
                                previousPromotions,
                                previousVariantsMap
                            )
                        }
                    )
                }
                if (res.isFailure) {
                    val detail = res.exceptionOrNull()?.message
                        ?: "No se pudo sincronizar la venta con la nube."
                    recordFailedOfflineSale(
                        offlineSnapshotRecord,
                        detail,
                        previousProducts,
                        previousMembers,
                        previousClients,
                        previousDiscountCodes,
                        previousPromotions,
                        previousVariantsMap
                    )
                }
            }
        }
        return true
    }

    private fun recordFailedOfflineSale(
        record: PendingOfflineSaleRecord,
        detail: String,
        previousProducts: List<KazitaProduct>,
        previousMembers: List<StoreMember>,
        previousClients: List<StoreClient>,
        previousDiscountCodes: List<DiscountCode> = _discountCodes.value,
        previousPromotions: List<KazitaPromotion> = _promotions.value,
        previousVariantsMap: Map<String, List<ProductVariant>> = _variantsByProductId.value
    ) {
        _products.value = previousProducts
        _variantsByProductId.value = previousVariantsMap
        _members.value = previousMembers
        _clients.value = previousClients
        _discountCodes.value = previousDiscountCodes
        _promotions.value = previousPromotions
        _sales.value = _sales.value.filterNot { it.id == record.localId }
        val failedEntry = record.copy(
            errorMessage = detail.ifBlank { "Error de sincronización en lote." },
            retryCount = record.retryCount + 1
        )
        _failedOfflineSales.value = (_failedOfflineSales.value.filterNot { it.localId == record.localId } + failedEntry)
            .sortedByDescending { it.createdAtMs }
        persistLocal()
        _actionFeedback.value = "Esta venta no se pudo sincronizar: ${failedEntry.errorMessage}"
    }

    fun retryFailedOfflineSale(localId: String): Boolean {
        val pending = _failedOfflineSales.value.firstOrNull { it.localId == localId } ?: return false
        val cartLines = pending.lines.mapNotNull { line ->
            val prod = _products.value.firstOrNull { it.id == line.productId && it.storeId == pending.storeId }
                ?: return@mapNotNull null
            CartLineItem(product = prod, quantity = line.quantity)
        }
        if (cartLines.size != pending.lines.size) {
            _actionFeedback.value = "Algún producto de la venta pendiente ya no existe en el inventario."
            return false
        }
        _failedOfflineSales.value = _failedOfflineSales.value.filterNot { it.localId == localId }
        persistLocal()
        return completeSale(
            cartLines = cartLines,
            sellerId = pending.sellerId,
            paymentMethod = SalePaymentMethod.fromRaw(pending.paymentMethodRaw),
            paymentStatus = SalePaymentStatus.fromRaw(pending.paymentStatusRaw),
            amountPaidInput = pending.amountPaid,
            clientId = pending.clientId.takeIf { it.isNotBlank() },
            discountCodeInput = pending.discountCode,
            source = pending.source,
            sourceRef = pending.sourceRef
        )
    }

    fun prepareEditFailedOfflineSale(localId: String): PendingOfflineSaleRecord? {
        val pending = _failedOfflineSales.value.firstOrNull { it.localId == localId } ?: return null
        _failedOfflineSales.value = _failedOfflineSales.value.filterNot { it.localId == localId }
        _pendingEditSaleCart.value = pending
        persistLocal()
        return pending
    }

    fun dismissFailedOfflineSale(localId: String) {
        _failedOfflineSales.value = _failedOfflineSales.value.filterNot { it.localId == localId }
        persistLocal()
    }

    // ==================== B. CIERRE DEL DÍA ====================

    fun loadClosingPeriodData(period: ClosingPeriod) {
        val user = _sessionUser.value ?: return
        val store = resolveActiveStore() ?: return
        if (!user.isCloudAuthenticated || _isOffline.value) return
        val (prevStartMs, _) = closingPreviousPeriodRangeMs(period)
        _isLoadingClosingRange.value = true
        viewModelScope.launch {
            try {
                val res = cloudRepo.fetchSalesInRange(
                    storeId = store.id,
                    startMs = prevStartMs,
                    isSellerOnly = user.role == KazitaRole.SELLER,
                    userEmail = user.email,
                    limitCount = 500L
                )
                if (res.isSuccess) {
                    _closingRangeSales.value = res.getOrNull().orEmpty().filter { !it.deleted }
                }
                if (user.role.isStoreManager) {
                    val expRes = cloudRepo.fetchExpensesInRange(
                        storeId = store.id,
                        startMs = prevStartMs,
                        limitCount = 500L
                    )
                    if (expRes.isSuccess) {
                        _closingRangeExpenses.value = expRes.getOrNull().orEmpty().filter { !it.deleted }
                    }
                } else {
                    _closingRangeExpenses.value = emptyList()
                }
            } finally {
                _isLoadingClosingRange.value = false
            }
        }
    }

    fun computeClosingForPeriod(
        period: ClosingPeriod,
        nowMs: Long = System.currentTimeMillis()
    ): DailyClosingSummary? {
        val user = _sessionUser.value ?: return null
        val store = resolveActiveStore() ?: return null
        val mergedSales = (_closingRangeSales.value + activeStoreSales.value)
            .filter { it.storeId == store.id && !it.deleted }
            .distinctBy { it.id }
        val mergedExpenses = if (user.role.isStoreManager) {
            (_closingRangeExpenses.value + activeStoreExpenses.value)
                .filter { it.storeId == store.id && !it.deleted }
                .distinctBy { it.id }
        } else {
            emptyList()
        }
        val storeProducts = _products.value.filter { it.storeId == store.id && !it.deleted }
        val storeReturns = _returns.value.filter { it.storeId == store.id }
        return computeDailyClosingSummary(
            period = period,
            allStoreSales = mergedSales,
            allStoreProducts = storeProducts,
            isSellerOnly = user.role == KazitaRole.SELLER,
            currentUserEmail = user.email,
            allStoreExpenses = mergedExpenses,
            allStoreReturns = storeReturns,
            nowMs = nowMs
        )
    }

    fun buildClosingWhatsappTextForPeriod(period: ClosingPeriod): String {
        val user = _sessionUser.value ?: return ""
        val store = resolveActiveStore() ?: return ""
        val summary = computeClosingForPeriod(period) ?: return ""
        val isSeller = user.role == KazitaRole.SELLER
        val hideValues = if (isSeller) isSellerProfitHidden.value else _isSensitiveValuesHidden.value
        return buildDailyClosingWhatsappText(
            summary = summary,
            storeName = store.name,
            isSellerOnly = isSeller,
            hideSensitiveValues = hideValues
        )
    }

    // ==================== FASE 6.1: REACTIVAR CLIENTES ====================

    fun markClientReactivationContacted(clientId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val target = _clients.value.firstOrNull { it.id == clientId && it.storeId == store.id } ?: return false
        val now = System.currentTimeMillis()
        _clients.value = _clients.value.map { cli ->
            if (cli.id == clientId && cli.storeId == store.id) {
                cli.copy(lastContactedAtMs = now, updatedAtMs = now)
            } else cli
        }
        persistLocal()
        _actionFeedback.value = "${target.name} marcado como contactado."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.markClientReactivationContacted(store.id, clientId, now)
                if (res.isFailure) {
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo actualizar el contacto en Firestore."
                }
            }
        }
        return true
    }

    fun recalculateClientsPurchaseStats(): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden recalcular el historial de compras."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false

        fun applyRecalculation(salesSource: List<KazitaSale>) {
            val now = System.currentTimeMillis()
            val salesByClientId = salesSource
                .filter { it.storeId == store.id && it.clientId.isNotBlank() }
                .groupBy { it.clientId }
            val updatedClients = _clients.value.map { cli ->
                if (cli.storeId != store.id) {
                    cli
                } else {
                    val clientSales = salesByClientId[cli.id].orEmpty().sortedByDescending { it.createdAtMs }
                    if (clientSales.isEmpty()) {
                        cli
                    } else {
                        val latest = clientSales.first()
                        val lastProd = latest.resolvedLineItems().firstOrNull()?.productName?.trim()
                            ?.takeIf { it.isNotBlank() }
                            ?: latest.itemsSummary.substringAfter("x ").substringBefore(" •").trim()
                        cli.copy(
                            lastPurchaseAtMs = maxOf(cli.lastPurchaseAtMs, latest.createdAtMs),
                            purchaseCount = maxOf(cli.purchaseCount, clientSales.size),
                            totalSpent = maxOf(cli.totalSpent, clientSales.sumOf { it.totalAmount.coerceAtLeast(0.0) }),
                            lastProductName = lastProd.ifBlank { cli.lastProductName }.take(100),
                            updatedAtMs = now
                        )
                    }
                }
            }
            _clients.value = updatedClients
            persistLocal()
            val storeClientsToSync = updatedClients.filter { it.storeId == store.id && it.purchaseCount > 0 }
            if (user.isCloudAuthenticated && storeClientsToSync.isNotEmpty()) {
                viewModelScope.launch {
                    cloudRepo.batchUpdateClientPurchaseStats(store.id, storeClientsToSync)
                }
            }
            _actionFeedback.value = "Historial de compras de clientes actualizado."
        }

        if (user.isCloudAuthenticated && !_isOffline.value) {
            viewModelScope.launch {
                val res = cloudRepo.fetchSalesInRange(
                    storeId = store.id,
                    startMs = 0L,
                    isSellerOnly = false,
                    userEmail = user.email,
                    limitCount = 500L
                )
                val merged = (res.getOrNull().orEmpty() + _sales.value.filter { it.storeId == store.id })
                    .distinctBy { it.id }
                applyRecalculation(merged)
            }
        } else {
            applyRecalculation(_sales.value)
        }
        return true
    }

    // ==================== FASE 6.2: GASTOS Y CAJA (SOLO DUEÑO / ADMIN) ====================

    fun saveExpense(
        existingId: String?,
        amount: Double,
        category: ExpenseCategory,
        paymentMethod: SalePaymentMethod,
        expenseDateMs: Long = System.currentTimeMillis(),
        note: String = ""
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden registrar gastos."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        if (amount <= 0.0 || amount.isNaN() || amount.isInfinite()) {
            _actionFeedback.value = "Ingresá un monto de gasto mayor a $0."
            return false
        }
        val now = System.currentTimeMillis()
        val existing = existingId?.let { id -> _expenses.value.firstOrNull { it.id == id && it.storeId == store.id } }
        val cleanName = sanitizeMemberDisplayName(user.displayName, fallback = user.email.substringBefore("@"))
        val expense = if (existing == null) {
            KazitaExpense(
                id = "exp_${UUID.randomUUID().toString().take(8)}",
                storeId = store.id,
                amount = amount,
                categoryRaw = category.name,
                paymentMethodRaw = paymentMethod.name,
                expenseDateMs = expenseDateMs.coerceAtLeast(1L),
                note = note.trim().take(240),
                recordedByUid = user.uid,
                recordedByEmail = user.email.trim().lowercase(),
                recordedByName = cleanName,
                createdAtMs = now,
                updatedAtMs = now
            )
        } else {
            existing.copy(
                amount = amount,
                categoryRaw = category.name,
                paymentMethodRaw = paymentMethod.name,
                expenseDateMs = expenseDateMs.coerceAtLeast(1L),
                note = note.trim().take(240),
                updatedAtMs = now
            )
        }
        val prevExpenses = _expenses.value
        _expenses.value = if (existing == null) {
            listOf(expense) + prevExpenses
        } else {
            prevExpenses.map { if (it.id == existing.id) expense else it }
        }
        persistLocal()
        _actionFeedback.value = if (existing == null) {
            "Gasto registrado (${formatCurrency(amount)})."
        } else {
            "Gasto actualizado (${formatCurrency(amount)})."
        }
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveExpense(store.id, expense, isNew = existing == null)
                if (res.isFailure) {
                    _expenses.value = prevExpenses
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar el gasto en Firestore."
                }
            }
        }
        return true
    }

    fun deleteExpense(expenseId: String): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden eliminar gastos."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        val target = _expenses.value.firstOrNull { it.id == expenseId && it.storeId == store.id && !it.deleted } ?: return false
        val prevExpenses = _expenses.value
        val nowMs = System.currentTimeMillis()
        val actor = user.email.trim().lowercase()
        _expenses.value = prevExpenses.map { ex ->
            if (ex.id == expenseId && ex.storeId == store.id) {
                ex.copy(deleted = true, deletedAtMs = nowMs, deletedBy = actor, updatedAtMs = nowMs)
            } else ex
        }
        _closingRangeExpenses.value = _closingRangeExpenses.value.filterNot { it.id == expenseId }
        emitStoreAudit(store.id, "EXPENSE_MOVED_TO_TRASH", expenseId, "Gasto (${target.category.label}) movido a la papelera.")
        persistLocal()
        _actionFeedback.value = "Gasto movido a la papelera (${target.category.label})."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.deleteExpense(store.id, expenseId, deletedBy = actor, deletedAtMs = nowMs)
                if (res.isFailure) {
                    _expenses.value = prevExpenses
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo mover el gasto a la papelera."
                }
            }
        }
        return true
    }

    fun openCashRegister(openingCash: Double): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden abrir la caja."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        if (_cashSessions.value.any { it.storeId == store.id && it.isOpen }) {
            _actionFeedback.value = "Ya hay una caja abierta en esta tienda."
            return false
        }
        if (openingCash < 0.0 || openingCash.isNaN() || openingCash.isInfinite()) {
            _actionFeedback.value = "El efectivo inicial debe ser $0 o mayor."
            return false
        }
        val now = System.currentTimeMillis()
        val cleanName = sanitizeMemberDisplayName(user.displayName, fallback = user.email.substringBefore("@"))
        val session = CashSession(
            id = "cash_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            statusRaw = CashSessionStatus.OPEN.name,
            openingCash = openingCash,
            openedByUid = user.uid,
            openedByEmail = user.email.trim().lowercase(),
            openedByName = cleanName,
            openedAtMs = now,
            updatedAtMs = now
        )
        val prevSessions = _cashSessions.value
        _cashSessions.value = listOf(session) + prevSessions
        persistLocal()
        _actionFeedback.value = "Caja abierta con ${formatCurrency(openingCash)}."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.openCashSession(store.id, session)
                if (res.isFailure) {
                    _cashSessions.value = prevSessions
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo abrir la caja en Firestore."
                }
            }
        }
        return true
    }

    fun addCashMovement(
        type: CashMovementType,
        amount: Double,
        note: String = ""
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden registrar movimientos de caja."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        val openSession = _cashSessions.value.firstOrNull { it.storeId == store.id && it.isOpen }
        if (openSession == null) {
            _actionFeedback.value = "Abrí la caja antes de registrar un movimiento."
            return false
        }
        if (amount <= 0.0 || amount.isNaN() || amount.isInfinite()) {
            _actionFeedback.value = "El monto debe ser mayor a $0."
            return false
        }
        val now = System.currentTimeMillis()
        val cleanName = sanitizeMemberDisplayName(user.displayName, fallback = user.email.substringBefore("@"))
        val movement = CashMovement(
            id = "cmov_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            sessionId = openSession.id,
            typeRaw = type.name,
            amount = amount,
            note = note.trim().take(240),
            recordedByUid = user.uid,
            recordedByEmail = user.email.trim().lowercase(),
            recordedByName = cleanName,
            createdAtMs = now
        )
        val prevMovements = _cashMovements.value
        _cashMovements.value = listOf(movement) + prevMovements
        persistLocal()
        _actionFeedback.value = "${type.label} registrado: ${formatCurrency(amount)}."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.addCashMovement(store.id, movement)
                if (res.isFailure) {
                    _cashMovements.value = prevMovements
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo registrar el movimiento en Firestore."
                }
            }
        }
        return true
    }

    fun computeActiveCashBreakdown(nowMs: Long = System.currentTimeMillis()): CashRegisterBreakdown? {
        val user = _sessionUser.value ?: return null
        if (!user.role.isStoreManager) return null
        val store = resolveActiveStore() ?: return null
        val openSession = _cashSessions.value.firstOrNull { it.storeId == store.id && it.isOpen } ?: return null
        val storeSales = _sales.value.filter { it.storeId == store.id && !it.deleted }
        val deletedSaleIds = _sales.value.filter { it.storeId == store.id && it.deleted }.map { it.id }.toSet()
        val storeCollections = _salePayments.value.filter { it.storeId == store.id && it.saleId !in deletedSaleIds }
        val storeMovements = _cashMovements.value.filter { it.storeId == store.id && it.sessionId == openSession.id }
        val storeExpenses = _expenses.value.filter { it.storeId == store.id && !it.deleted }
        return computeCashRegisterBreakdown(
            openingCash = openSession.openingCash,
            sales = storeSales,
            collections = storeCollections,
            movements = storeMovements,
            expenses = storeExpenses,
            sessionOpenedAtMs = openSession.openedAtMs,
            sessionClosedAtMs = 0L,
            nowMs = nowMs
        )
    }

    fun closeCashRegister(
        countedCash: Double,
        discrepancyNote: String = ""
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden cerrar la caja."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        val openSession = _cashSessions.value.firstOrNull { it.storeId == store.id && it.isOpen }
        if (openSession == null) {
            _actionFeedback.value = "No hay ninguna caja abierta para cerrar."
            return false
        }
        if (countedCash < 0.0 || countedCash.isNaN() || countedCash.isInfinite()) {
            _actionFeedback.value = "El efectivo contado debe ser $0 o mayor."
            return false
        }
        val now = System.currentTimeMillis()
        val breakdown = computeActiveCashBreakdown(now) ?: return false
        val diff = computeCashDifference(countedCash, breakdown.expectedCash)
        val cleanName = sanitizeMemberDisplayName(user.displayName, fallback = user.email.substringBefore("@"))
        val closedSession = openSession.copy(
            statusRaw = CashSessionStatus.CLOSED.name,
            closingCountedCash = countedCash,
            expectedCashAtClose = breakdown.expectedCash,
            cashDifference = diff,
            discrepancyNote = discrepancyNote.trim().take(240),
            closedByUid = user.uid,
            closedByEmail = user.email.trim().lowercase(),
            closedByName = cleanName,
            closedAtMs = now,
            updatedAtMs = now
        )
        val prevSessions = _cashSessions.value
        _cashSessions.value = prevSessions.map { if (it.id == openSession.id) closedSession else it }
        persistLocal()
        _actionFeedback.value = "Caja cerrada. Contado: ${formatCurrency(countedCash)}."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.closeCashSession(store.id, closedSession)
                if (res.isFailure) {
                    _cashSessions.value = prevSessions
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo cerrar la caja en Firestore."
                }
            }
        }
        return true
    }

    // ==================== C. COBROS PARCIALES Y ANULACIONES ====================

    fun loadPaymentsForSale(saleId: String) {
        val user = _sessionUser.value ?: return
        val store = resolveActiveStore() ?: return
        if (!user.isCloudAuthenticated) return
        salePaymentsJob?.cancel()
        salePaymentsJob = viewModelScope.launch {
            cloudRepo.observeSalePayments(
                storeId = store.id,
                saleId = saleId,
                isSellerOnly = user.role == KazitaRole.SELLER,
                userEmail = user.email
            )
                .catch { }
                .collect { items ->
                    _salePayments.value = (_salePayments.value.filterNot { it.saleId == saleId } + items)
                        .sortedByDescending { it.createdAtMs }
                    persistLocal()
                }
        }
    }

    fun recordSaleCollection(
        saleId: String,
        amount: Double,
        method: SalePaymentMethod,
        note: String = ""
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val sale = _sales.value.firstOrNull { it.id == saleId && it.storeId == store.id } ?: return false
        if (user.role == KazitaRole.SELLER && !sale.sellerEmail.equals(user.email, ignoreCase = true)) {
            _actionFeedback.value = "Solo podés cobrar tus propias ventas."
            return false
        }
        val pending = sale.resolvedBalancePending()
        if (pending <= 0.01) {
            _actionFeedback.value = "Esta venta ya está pagada por completo."
            return false
        }
        if (amount <= 0.01 || amount > pending + 0.01) {
            _actionFeedback.value = "El monto debe ser mayor a $0 y no superar el saldo (${formatCurrency(pending)})."
            return false
        }

        val actualAmount = amount.coerceAtMost(pending)
        val allocation = computePartialPaymentAllocation(pending, actualAmount)
        val newAmountPaid = (sale.resolvedAmountPaid() + actualAmount).coerceAtMost(sale.totalAmount)
        val newBalancePending = allocation.remainingBalance
        val newStatus = if (newBalancePending <= 0.01) SalePaymentStatus.PAGADA else SalePaymentStatus.PARCIAL
        val now = System.currentTimeMillis()

        val paymentRecord = SalePaymentRecord(
            id = "pay_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            saleId = sale.id,
            clientId = sale.clientId,
            saleSellerEmail = sale.sellerEmail.trim().lowercase(),
            entryType = SALE_PAYMENT_ENTRY_PAYMENT,
            amount = actualAmount,
            paymentMethodRaw = method.name,
            note = note.trim().take(200),
            recordedByUid = user.uid,
            recordedByEmail = user.email.trim().lowercase(),
            recordedByName = user.displayName,
            createdAtMs = now
        )

        val prevSales = _sales.value
        val prevClients = _clients.value
        val prevPayments = _salePayments.value

        _sales.value = prevSales.map { s ->
            if (s.id == sale.id) {
                s.copy(
                    amountPaid = newAmountPaid,
                    balancePending = newBalancePending,
                    paymentStatusRaw = newStatus.name,
                    updatedAtMs = now
                )
            } else s
        }
        if (sale.clientId.isNotBlank()) {
            _clients.value = prevClients.map { cli ->
                if (cli.id == sale.clientId) {
                    cli.copy(
                        creditBalance = (cli.creditBalance - actualAmount).coerceAtLeast(0.0),
                        updatedAtMs = now
                    )
                } else cli
            }
        }
        _salePayments.value = listOf(paymentRecord) + prevPayments
        persistLocal()
        _actionFeedback.value = if (newStatus == SalePaymentStatus.PAGADA) {
            "Cobro registrado por ${formatCurrency(actualAmount)}. ¡Venta saldada!"
        } else {
            "Cobro parcial registrado (${formatCurrency(actualAmount)}). Saldo: ${formatCurrency(newBalancePending)}."
        }

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.recordSaleCollectionBatch(
                    storeId = store.id,
                    sale = sale,
                    payment = paymentRecord,
                    newAmountPaid = newAmountPaid,
                    newBalancePending = newBalancePending,
                    newStatus = newStatus
                )
                if (res.isFailure) {
                    _sales.value = prevSales
                    _clients.value = prevClients
                    _salePayments.value = prevPayments
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo registrar el cobro en Firestore."
                }
            }
        }
        return true
    }

    fun voidSaleCollection(paymentId: String, reason: String = "Anulación de cobro"): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden anular cobros."
            return false
        }
        val target = _salePayments.value.firstOrNull { it.id == paymentId && it.storeId == store.id } ?: return false
        if (target.isVoidEntry) {
            _actionFeedback.value = "Este registro ya es una anulación."
            return false
        }
        if (_salePayments.value.any { it.isVoidEntry && it.voidedPaymentId == paymentId }) {
            _actionFeedback.value = "Este cobro ya fue anulado anteriormente."
            return false
        }
        val sale = _sales.value.firstOrNull { it.id == target.saleId && it.storeId == store.id } ?: return false

        val revertedPaid = (sale.resolvedAmountPaid() - target.amount).coerceAtLeast(0.0)
        val revertedPending = (sale.totalAmount - revertedPaid).coerceIn(0.0, sale.totalAmount)
        val revertedStatus = when {
            revertedPending <= 0.01 -> SalePaymentStatus.PAGADA
            revertedPaid > 0.01 -> SalePaymentStatus.PARCIAL
            else -> SalePaymentStatus.PENDIENTE
        }
        val now = System.currentTimeMillis()
        val voidRecord = SalePaymentRecord(
            id = "void_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            saleId = sale.id,
            clientId = sale.clientId,
            saleSellerEmail = sale.sellerEmail.trim().lowercase(),
            entryType = SALE_PAYMENT_ENTRY_VOID,
            amount = target.amount,
            paymentMethodRaw = target.paymentMethodRaw,
            note = reason.trim().take(200),
            voidedPaymentId = target.id,
            recordedByUid = user.uid,
            recordedByEmail = user.email.trim().lowercase(),
            recordedByName = user.displayName,
            createdAtMs = now
        )

        val prevSales = _sales.value
        val prevClients = _clients.value
        val prevPayments = _salePayments.value

        _sales.value = prevSales.map { s ->
            if (s.id == sale.id) {
                s.copy(
                    amountPaid = revertedPaid,
                    balancePending = revertedPending,
                    paymentStatusRaw = revertedStatus.name,
                    updatedAtMs = now
                )
            } else s
        }
        if (sale.clientId.isNotBlank()) {
            _clients.value = prevClients.map { cli ->
                if (cli.id == sale.clientId) {
                    cli.copy(
                        creditBalance = (cli.creditBalance + target.amount).coerceAtLeast(0.0),
                        updatedAtMs = now
                    )
                } else cli
            }
        }
        _salePayments.value = listOf(voidRecord) + prevPayments
        persistLocal()
        _actionFeedback.value = "Cobro anulado (-${formatCurrency(target.amount)}). Saldo restaurado: ${formatCurrency(revertedPending)}."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.voidSaleCollectionBatch(
                    storeId = store.id,
                    sale = sale,
                    voidRecord = voidRecord,
                    revertedAmountPaid = revertedPaid,
                    revertedBalancePending = revertedPending,
                    revertedStatus = revertedStatus
                )
                if (res.isFailure) {
                    _sales.value = prevSales
                    _clients.value = prevClients
                    _salePayments.value = prevPayments
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo anular el cobro en Firestore."
                }
            }
        }
        return true
    }

    private fun resolveAttendantFirstName(seller: StoreMember?): String {
        val app = getApplication<Application>()
        val fallback = app.getString(R.string.catalog_attendant_fallback_name)
        return extractAttendantFirstName(seller?.name.orEmpty(), fallback)
    }

    fun buildCatalogShareText(
        store: StoreSummary,
        seller: StoreMember?
    ): String {
        val app = getApplication<Application>()
        val publicCatalogUrl = buildPublicCatalogUrl(store, seller)
        val cleanStoreName = store.name.trim().ifBlank { "Kazita" }
        return if (seller != null) {
            app.getString(
                R.string.catalog_share_message_with_attendant,
                cleanStoreName,
                publicCatalogUrl,
                resolveAttendantFirstName(seller)
            )
        } else {
            app.getString(
                R.string.catalog_share_message_without_attendant,
                cleanStoreName,
                publicCatalogUrl
            )
        }
    }

    /**
     * Publica el documento único `public_catalog/{storeId}` (solo Dueño/Admin/Superusuario)
     * con una única escritura en Firestore (sin tocar la tienda ni abrir el menú compartir).
     */
    fun publishCatalogSnapshotOnly(reducedQuality: Boolean = false): Boolean {
        val user = _sessionUser.value ?: run {
            _actionFeedback.value = "Inicia sesión para actualizar el catálogo público."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: run {
            if (_actionFeedback.value.isNullOrBlank()) {
                _actionFeedback.value = "No hay una tienda activa habilitada para publicar el catálogo."
            }
            return false
        }
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden actualizar el catálogo público."
            return false
        }

        val storeMembers = _members.value.filter { it.storeId == store.id }
        val storeProducts = _products.value.filter { it.storeId == store.id && !it.deleted }
        val storePromotions = _promotions.value.filter { it.storeId == store.id && !it.deleted }
        val activeBranding = effectiveBrandingForStore(store)
        val watermarkEnabled = activeBranding.applyToWebCatalog && activeBranding.mode != BrandingMode.NONE

        if (!user.isCloudAuthenticated) {
            val nowMs = System.currentTimeMillis()
            val activePromos = storePromotions
                .filter { !it.deleted && it.isCurrentlyValid(nowMs) }
                .sortedBy { it.createdAtMs }
                .take(MAX_PUBLIC_CATALOG_PROMOTIONS)
            val visibleProducts = storeProducts.filter { it.active && it.visible && !it.deleted }
            val visibleById = visibleProducts.associateBy { it.id }
            val comboItems = activePromos
                .filter { it.type == PromotionType.COMBO && it.comboItems.isNotEmpty() }
                .mapNotNull { promo ->
                    val matched = promo.comboItems.mapNotNull { ci -> visibleById[ci.productId]?.let { ci to it } }
                    if (matched.size != promo.comboItems.size) return@mapNotNull null
                    val avail = availableComboUnits(promo, matched.map { it.second }).coerceIn(0, 1_000_000)
                    val regular = kotlin.math.round(comboRegularPrice(promo, matched.map { it.second }, nowMs))
                    val fixedRounded = kotlin.math.round(promo.fixedPrice).coerceAtLeast(0.0)
                    val heroPhoto = matched.firstOrNull {
                        com.example.util.CatalogPhotoPlanner.isPublicHttpsUrl(it.second.photoUrl)
                    }?.second?.photoUrl.orEmpty().take(600)
                    PublicCatalogSnapshotItem(
                        id = "combo_${promo.id}",
                        name = promo.name.trim().ifBlank { "Combo" }.take(80),
                        category = "Combos",
                        photoUrl = heroPhoto,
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
                        comboComponents = matched.map { (ci, p) ->
                            PromotionComboItem(p.id, ci.quantity.coerceAtLeast(1), ci.productName.ifBlank { p.name }.take(80))
                        },
                        promoTag = "COMBO"
                    )
                }
            val regularItems = visibleProducts
                .sortedBy { it.name.lowercase() }
                .map { prod ->
                    val resolvedPrice = prod.resolveEffectivePrice(nowMs)
                    val matchingPromoTag = activePromos
                        .firstOrNull { it.type != PromotionType.COMBO && it.matchesProduct(prod) }
                        ?.shortBadgeLabel()
                        ?.take(32)
                        .orEmpty()
                    val publicHttps = prod.photoUrl.trim()
                        .takeIf { com.example.util.CatalogPhotoPlanner.isPublicHttpsUrl(it) }
                        .orEmpty()
                        .take(600)
                    PublicCatalogSnapshotItem(
                        id = prod.id,
                        name = prod.name.trim().ifBlank { "Producto" }.take(80),
                        category = prod.category.trim().ifBlank { "General" }.take(40),
                        description = prod.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
                        photoUrl = publicHttps,
                        salePrice = resolvedPrice.effectivePrice.coerceAtLeast(0.0),
                        stock = prod.stock.coerceAtLeast(0),
                        availabilityStatus = prod.publicAvailabilityStatusCode(),
                        visible = true,
                        allowPreOrderWithoutStock = prod.allowPreOrderWithoutStock,
                        originalPrice = if (resolvedPrice.hasActiveOffer) resolvedPrice.basePrice else 0.0,
                        offerLabel = if (resolvedPrice.hasActiveOffer) resolvedPrice.activeLabel else "",
                        offerEndsAtMs = if (resolvedPrice.hasActiveOffer) resolvedPrice.endsAtMs else 0L,
                        promoTag = matchingPromoTag
                    )
                }
            val localItems = (comboItems + regularItems).take(500)
            _publishedCatalogSnapshot.value = PublicCatalogSnapshot(
                storeId = store.id,
                storeCode = store.effectiveStoreCode(),
                name = store.name,
                active = store.active,
                publicCatalogEnabled = true,
                expiresAtMs = store.expiresAtMs,
                items = localItems,
                promotions = activePromos,
                watermarkEnabled = watermarkEnabled,
                watermark = activeBranding.toWebWatermarkMap(),
                updatedAtMs = nowMs
            )
            markCatalogPublishedLocalAction(store.id)
            _actionFeedback.value = if (localItems.isEmpty()) {
                "Catálogo actualizado: 0 productos visibles."
            } else {
                "Catálogo actualizado: ${localItems.size} producto(s) publicado(s)."
            }
            return true
        }

        if (_isPublishingCatalog.value) return false
        _isPublishingCatalog.value = true
        viewModelScope.launch {
            try {
                val res = cloudRepo.publishPublicCatalogSnapshot(
                    store = store,
                    members = storeMembers,
                    products = storeProducts,
                    promotions = storePromotions,
                    context = getApplication<Application>(),
                    existingSnapshot = _publishedCatalogSnapshot.value?.takeIf { it.storeId == store.id },
                    reducedQuality = reducedQuality,
                    watermarkEnabled = watermarkEnabled,
                    brandingConfig = activeBranding,
                    paymentBenefits = com.example.data.model.buildPublicPaymentBenefits(_activeStorePaymentMethodsSettings.value)
                )
                if (res.isSuccess) {
                    val publishResult = res.getOrNull()
                    if (publishResult != null) {
                        _publishedCatalogSnapshot.value = publishResult.snapshot
                        _catalogPhotoQuotaReport.value = com.example.util.CatalogPhotoQuotaReport(
                            totalLocalPhotos = storeProducts.count {
                                it.active && it.visible && com.example.util.CatalogPhotoPlanner.isLocalOrNonPublicPhoto(it.photoUrl)
                            },
                            totalExternalHttpsPhotos = storeProducts.count {
                                it.active && it.visible && com.example.util.CatalogPhotoPlanner.isPublicHttpsUrl(it.photoUrl)
                            },
                            totalPackBytes = publishResult.totalPhotoBytes,
                            packCount = publishResult.photoPacksWritten,
                            exceedsBytesLimit = publishResult.totalPhotoBytes > com.example.util.CatalogPhotoPlanner.STORE_PHOTO_QUOTA_WARN_BYTES,
                            exceedsCountLimit = publishResult.quotaExceeded
                        )
                        markCatalogPublishedLocalAction(store.id)
                        val count = publishResult.snapshot.items.size
                        val baseMsg = if (count == 0) {
                            "Catálogo actualizado: 0 productos visibles."
                        } else {
                            "Catálogo actualizado: $count producto(s) publicado(s)."
                        }
                        val photoInfo = if (publishResult.photosRegenerated > 0 || publishResult.photoPacksWritten > 0) {
                            " Fotos procesadas: ${publishResult.photosRegenerated} nueva(s), ${publishResult.photosReused} sin cambios."
                        } else ""
                        _actionFeedback.value = publishResult.warningMessage?.let { "$baseMsg$photoInfo $it" } ?: "$baseMsg$photoInfo"
                    } else {
                        _actionFeedback.value = "Error inesperado al publicar el catálogo público."
                    }
                } else {
                    val err = res.exceptionOrNull()
                    _actionFeedback.value = "No se pudo actualizar el catálogo: ${err?.message ?: "error desconocido"}"
                }
            } finally {
                _isPublishingCatalog.value = false
            }
        }
        return true
    }

    /**
     * Acción única y reanudable en Ajustes ("Preparar fotos del catálogo") que procesa
     * fotos locales en lotes de 12 para migrar tiendas existentes sin saturar memoria ni cuota.
     */
    fun prepareAllCatalogPhotos(
        resume: Boolean = false,
        reducedQuality: Boolean = false
    ): Boolean {
        val user = _sessionUser.value ?: run {
            _actionFeedback.value = "Iniciá sesión para preparar las fotos del catálogo."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o admin pueden preparar las fotos del catálogo."
            return false
        }
        if (!user.isCloudAuthenticated) {
            _actionFeedback.value = "Necesitás conexión a la nube para preparar y publicar fotos."
            return false
        }
        val currentState = _catalogPhotoMigrationState.value
        if (currentState.isRunning || _isPublishingCatalog.value) return false

        val storeProducts = _products.value.filter { it.storeId == store.id }
        val localCount = storeProducts.count {
            it.active && it.visible && com.example.util.CatalogPhotoPlanner.isLocalOrNonPublicPhoto(it.photoUrl)
        }
        val startIndex = if (resume) currentState.resumeCursor.coerceIn(0, localCount) else 0
        val batchSize = com.example.util.CatalogPhotoPlanner.MIGRATION_BATCH_SIZE

        _catalogPhotoMigrationState.value = com.example.util.CatalogPhotoMigrationState(
            isRunning = true,
            processedCount = startIndex,
            totalCount = localCount,
            resumeCursor = startIndex,
            failedCount = if (resume) currentState.failedCount else 0,
            message = if (localCount == 0) "No hay fotos locales para preparar." else "Preparando fotos..."
        )
        _isPublishingCatalog.value = true

        viewModelScope.launch {
            var latestFailed = if (resume) currentState.failedCount else 0
            try {
                val res = cloudRepo.publishPublicCatalogSnapshot(
                    store = store,
                    members = _members.value.filter { it.storeId == store.id },
                    products = storeProducts,
                    promotions = _promotions.value.filter { it.storeId == store.id },
                    context = getApplication<Application>(),
                    existingSnapshot = _publishedCatalogSnapshot.value?.takeIf { it.storeId == store.id },
                    reducedQuality = reducedQuality,
                    watermarkEnabled = effectiveBrandingForStore(store).let { it.applyToWebCatalog && it.mode != BrandingMode.NONE },
                    brandingConfig = effectiveBrandingForStore(store),
                    paymentBenefits = com.example.data.model.buildPublicPaymentBenefits(_activeStorePaymentMethodsSettings.value),
                    forceReencodeAll = reducedQuality && !resume,
                    batchLimit = if (localCount > 0) batchSize else null,
                    resumeStartIndex = startIndex,
                    onPhotoProgress = { processed, total, failed ->
                        latestFailed = failed
                        _catalogPhotoMigrationState.value = _catalogPhotoMigrationState.value.copy(
                            processedCount = processed,
                            totalCount = total,
                            resumeCursor = processed,
                            failedCount = failed,
                            message = "Preparando $processed de $total foto(s)..."
                        )
                    }
                )
                if (res.isSuccess) {
                    val result = res.getOrNull()
                    if (result != null) {
                        _publishedCatalogSnapshot.value = result.snapshot
                        val nextCursor = (startIndex + batchSize).coerceAtMost(localCount)
                        val quota = com.example.util.CatalogPhotoQuotaReport(
                            totalLocalPhotos = localCount,
                            totalExternalHttpsPhotos = storeProducts.count {
                                it.active && it.visible && com.example.util.CatalogPhotoPlanner.isPublicHttpsUrl(it.photoUrl)
                            },
                            totalPackBytes = result.totalPhotoBytes,
                            packCount = result.photoPacksWritten,
                            exceedsBytesLimit = result.totalPhotoBytes > com.example.util.CatalogPhotoPlanner.STORE_PHOTO_QUOTA_WARN_BYTES,
                            exceedsCountLimit = localCount > com.example.util.CatalogPhotoPlanner.STORE_PHOTO_QUOTA_WARN_COUNT
                        )
                        _catalogPhotoQuotaReport.value = quota
                        val finished = nextCursor >= localCount
                        val msg = when {
                            localCount == 0 -> "Listo: no había fotos locales pendientes."
                            finished -> "Listo: $localCount foto(s) preparadas y publicadas."
                            else -> "Lote listo ($nextCursor de $localCount). Tocá Continuar para seguir."
                        }
                        _catalogPhotoMigrationState.value = com.example.util.CatalogPhotoMigrationState(
                            isRunning = false,
                            processedCount = nextCursor,
                            totalCount = localCount,
                            resumeCursor = if (finished) 0 else nextCursor,
                            failedCount = latestFailed,
                            quotaReport = quota,
                            message = result.warningMessage?.let { "$msg $it" } ?: msg
                        )
                        _actionFeedback.value = msg
                    }
                } else {
                    val err = res.exceptionOrNull()?.message ?: "Error al preparar fotos"
                    _catalogPhotoMigrationState.value = _catalogPhotoMigrationState.value.copy(
                        isRunning = false,
                        message = err
                    )
                    _actionFeedback.value = err
                }
            } finally {
                _isPublishingCatalog.value = false
            }
        }
        return true
    }

    fun refreshPublishedCatalogSnapshot() {
        val user = _sessionUser.value ?: return
        val store = resolveActiveUnblockedStore() ?: return
        if (!user.isCloudAuthenticated) return
        viewModelScope.launch {
            val res = cloudRepo.fetchPublicCatalogSnapshot(store.id)
            if (res.isSuccess) {
                _publishedCatalogSnapshot.value = res.getOrNull()
            }
        }
    }

    fun shareCatalogAsPdf(
        context: Context,
        seller: StoreMember?
    ) {
        val store = resolveActiveUnblockedStore() ?: return
        if (_isGeneratingCatalogPdf.value) return
        val existingSnapshot = _publishedCatalogSnapshot.value?.takeIf { it.storeId == store.id }
        val snapshotToExport = existingSnapshot ?: PublicCatalogSnapshot(
            storeId = store.id,
            storeCode = store.effectiveStoreCode(),
            name = store.name,
            active = store.active,
            publicCatalogEnabled = true,
            expiresAtMs = store.expiresAtMs,
            items = _products.value
                .filter { it.storeId == store.id && it.active && it.visible }
                .sortedBy { it.name.lowercase() }
                .map { prod ->
                    PublicCatalogSnapshotItem(
                        id = prod.id,
                        name = prod.name,
                        category = prod.category.ifBlank { "General" },
                        photoUrl = prod.photoUrl,
                        salePrice = prod.salePrice,
                        stock = prod.stock.coerceAtLeast(0),
                        availabilityStatus = prod.publicAvailabilityStatusCode(),
                        visible = true,
                        allowPreOrderWithoutStock = prod.allowPreOrderWithoutStock
                    )
                },
            updatedAtMs = System.currentTimeMillis()
        )
        _isGeneratingCatalogPdf.value = true
        viewModelScope.launch {
            try {
                val pdfFile = withContext(Dispatchers.IO) {
                    CatalogPdfGenerator.generateCatalogPdf(
                        context = context,
                        snapshot = snapshotToExport,
                        seller = seller,
                        kazitaBrandHidden = store.kazitaBrandHidden,
                        brandingConfig = effectiveBrandingForStore(store),
                        storeLogoUri = store.customLogoUri,
                        storePrimaryColor = store.primaryColorHex.toInt(),
                        storeAccentColor = store.accentColorHex.toInt()
                    )
                }
                val shareMsg = buildCatalogShareText(store, seller)
                CatalogPdfGenerator.shareCatalogPdf(context, pdfFile, store.name, shareMsg)
                markCatalogSharedAction()
            } catch (e: Exception) {
                _actionFeedback.value = "No se pudo generar el PDF del catálogo: ${e.message ?: "error inesperado"}"
            } finally {
                _isGeneratingCatalogPdf.value = false
            }
        }
    }

    fun buildCatalogShareWhatsappMessage(
        seller: StoreMember,
        products: List<KazitaProduct>
    ): String {
        val store = resolveActiveUnblockedStore() ?: return ""
        return buildCatalogShareText(store, seller)
    }

    fun buildCatalogWhatsappOrderMessage(
        cartLines: List<CartLineItem>,
        seller: StoreMember,
        customerName: String,
        customerNotes: String = ""
    ): String {
        val store = resolveActiveUnblockedStore() ?: return ""
        val app = getApplication<Application>()
        val attendantName = resolveAttendantFirstName(seller)
        val cleanCustomer = customerName.trim()
        val cleanStoreName = store.name.trim().ifBlank { "Kazita" }
        val total = cartLines.sumOf { it.subtotal }
        val intro = if (cleanCustomer.isNotBlank()) {
            app.getString(
                R.string.catalog_order_intro_with_client,
                attendantName,
                cleanCustomer,
                cleanStoreName
            )
        } else {
            app.getString(
                R.string.catalog_order_intro_without_client,
                attendantName,
                cleanStoreName
            )
        }
        val linesText = cartLines.joinToString("\n") { line ->
            app.getString(
                R.string.catalog_order_item_line,
                line.quantity,
                line.product.name.trim(),
                formatCurrency(line.subtotal)
            )
        }
        val footer = app.getString(R.string.catalog_order_footer, formatCurrency(total))
        return buildString {
            append(intro)
            append("\n\n")
            append(linesText)
            append("\n\n")
            append(footer)
        }
    }

    // ==================== PRE-ORDERS, CLIENTS & REASSIGNMENT (FASE 6B & 6) ====================

    fun createPreOrderFromOutOfStock(
        product: KazitaProduct,
        quantity: Int,
        customerName: String,
        customerPhone: String,
        depositAmount: Double,
        seller: StoreMember,
        notes: String = ""
    ): KazitaPreOrder? {
        val store = resolveActiveUnblockedStore() ?: return null
        val user = _sessionUser.value ?: return null
        if (product.isOutOfStock && !product.allowPreOrderWithoutStock) {
            _actionFeedback.value = "Este producto está agotado y no permite encargos sin stock."
            return null
        }
        val cleanCustomer = customerName.trim()
        val phoneRes = normalizeAndValidateWhatsappPhone(customerPhone)
        val cleanPhone = when (phoneRes) {
            is WhatsappNormalizationResult.Valid -> phoneRes.digits
            else -> ""
        }
        if (cleanCustomer.length < 2 || cleanPhone.isBlank()) {
            _actionFeedback.value = "Ingresa nombre y WhatsApp válido del cliente con código de país."
            return null
        }
        val effectiveDeposit = if (depositAmount <= 0.0) product.preOrderDepositAmount else depositAmount
        if (effectiveDeposit <= 0.0) {
            _actionFeedback.value = "Este producto permite encargos sin previa seña configurada. El dueño debe definir un monto de seña en Ajustes de Producto."
            return null
        }
        val qty = quantity.coerceAtLeast(1)
        val totalOrder = product.salePrice * qty
        val safeDeposit = effectiveDeposit.coerceIn(0.01, totalOrder)
        val initialStatus = PreOrderStatus.SENADO_EN_CONSULTA
        val now = System.currentTimeMillis()
        val resolvedVendedorUid = seller.uid.ifBlank {
            if (seller.email.equals(user.email, ignoreCase = true)) user.uid else ""
        }
        val sellerCode = seller.effectiveSellerCode()
        val po = KazitaPreOrder(
            id = "po_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            productId = product.id,
            productName = product.name,
            quantity = qty,
            unitPrice = product.salePrice,
            fixedSellerProfitPerUnit = product.effectiveSellerProfitPerUnit(),
            customerName = cleanCustomer,
            customerPhone = cleanPhone,
            depositAmount = safeDeposit,
            totalOrderAmount = totalOrder,
            vendedorId = resolvedVendedorUid,
            sellerId = seller.id,
            sellerCode = sellerCode,
            sellerEmail = seller.email.ifBlank { user.email }.trim().lowercase(),
            sellerName = seller.name,
            sellerWhatsapp = seller.whatsappPhone,
            statusRaw = initialStatus.name,
            sourceRaw = "APP",
            notes = notes.trim(),
            createdAtMs = now,
            updatedAtMs = now
        )
        _preOrders.value = listOf(po) + _preOrders.value

        upsertClientFromPreOrder(store.id, po)
        persistLocal()
        _actionFeedback.value = "Encargo con previa seña registrado para $cleanCustomer."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch { cloudRepo.savePreOrder(store.id, po, isNew = true) }
        }
        return po
    }

    fun importPublicCatalogOrderToPreOrder(
        order: PublicCatalogOrder,
        targetMemberId: String? = null
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden importar encargos web."
            return false
        }
        val poId = "po_pub_${order.id}"
        if (_preOrders.value.any { it.id == poId && it.storeId == store.id }) {
            _actionFeedback.value = "Este encargo web ya fue importado."
            return false
        }
        val matchedSeller = when {
            !targetMemberId.isNullOrBlank() -> _members.value.firstOrNull { it.id == targetMemberId && it.storeId == store.id && it.active }
            order.sellerCode.isNotBlank() -> _members.value.firstOrNull {
                it.storeId == store.id && it.active && it.effectiveSellerCode().equals(order.sellerCode, ignoreCase = true)
            }
            else -> null
        }
        val matchedProd = _products.value.firstOrNull { it.id == order.productId && it.storeId == store.id }
        val qty = order.quantity.coerceAtLeast(1)
        val unitPrice = matchedProd?.salePrice ?: order.unitPrice.coerceAtLeast(0.0)
        val total = unitPrice * qty
        val now = System.currentTimeMillis()
        val po = KazitaPreOrder(
            id = poId,
            storeId = store.id,
            productId = order.productId,
            productName = order.productName,
            quantity = qty,
            unitPrice = unitPrice,
            fixedSellerProfitPerUnit = matchedProd?.effectiveSellerProfitPerUnit() ?: 0.0,
            customerName = order.customerName.trim().ifBlank { "Cliente Web" },
            customerPhone = sanitizeWhatsappNumber(order.customerPhone),
            depositAmount = (matchedProd?.preOrderDepositAmount ?: 0.0).coerceIn(0.0, total),
            totalOrderAmount = total,
            vendedorId = matchedSeller?.uid.orEmpty(),
            sellerId = matchedSeller?.id ?: GENERAL_POOL_SELLER_ID,
            sellerCode = matchedSeller?.effectiveSellerCode().orEmpty(),
            sellerEmail = matchedSeller?.email?.trim()?.lowercase() ?: "general@kazita.local",
            sellerName = matchedSeller?.name ?: "Grupo General",
            sellerWhatsapp = matchedSeller?.whatsappPhone.orEmpty(),
            statusRaw = PreOrderStatus.PENDIENTE_SENA.name,
            sourceRaw = "PUBLIC_WEB",
            notes = order.notes.trim(),
            createdAtMs = order.createdAtMs.takeIf { it > 0L } ?: now,
            updatedAtMs = now
        )
        _preOrders.value = listOf(po) + _preOrders.value
        upsertClientFromPreOrder(store.id, po)
        emitStoreAudit(store.id, "PUBLIC_ORDER_IMPORTED", po.id, "Encargo web de ${po.customerName} importado.")
        persistLocal()
        _actionFeedback.value = "Encargo web de ${po.customerName} incorporado."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch { cloudRepo.savePreOrder(store.id, po, isNew = true) }
        }
        return true
    }

    private fun upsertClientFromPreOrder(storeId: String, po: KazitaPreOrder) {
        val cleanPhone = sanitizeWhatsappNumber(po.customerPhone)
        val existing = _clients.value.firstOrNull { c ->
            c.storeId == storeId &&
                (c.sellerId == po.sellerId || c.sellerEmail.equals(po.sellerEmail, ignoreCase = true)) &&
                (c.name.equals(po.customerName, ignoreCase = true) ||
                    (cleanPhone.isNotBlank() && sanitizeWhatsappNumber(c.contact) == cleanPhone))
        }
        val now = System.currentTimeMillis()
        val nextClient = if (existing != null) {
            existing.copy(
                name = po.customerName,
                contact = po.customerPhone,
                preOrderCount = existing.preOrderCount + 1,
                lastOrderAtMs = now,
                updatedAtMs = now
            )
        } else {
            StoreClient(
                id = "cli_${UUID.randomUUID().toString().take(8)}",
                storeId = storeId,
                createdBy = po.vendedorId,
                vendedorId = po.vendedorId,
                sellerId = po.sellerId,
                sellerEmail = po.sellerEmail,
                sellerName = po.sellerName,
                name = po.customerName,
                contact = po.customerPhone,
                notes = "Registrado desde encargo de ${po.productName}",
                preOrderCount = 1,
                lastOrderAtMs = now,
                createdAtMs = now,
                updatedAtMs = now
            )
        }
        _clients.value = if (existing == null) {
            listOf(nextClient) + _clients.value
        } else {
            _clients.value.map { if (it.id == existing.id) nextClient else it }
        }
        if (_sessionUser.value?.isCloudAuthenticated == true) {
            viewModelScope.launch { cloudRepo.saveClient(storeId, nextClient, isNew = existing == null) }
        }
    }

    fun saveClient(
        existingId: String?,
        name: String,
        contact: String,
        notes: String
    ): Boolean = saveClientAndReturnId(existingId, name, contact, notes) != null

    fun saveClientAndReturnId(
        existingId: String?,
        name: String,
        contact: String,
        notes: String
    ): String? {
        val user = _sessionUser.value ?: return null
        val store = resolveActiveUnblockedStore() ?: return null
        val cleanName = name.trim()
        val cleanContact = contact.trim().take(40)
        if (cleanName.length < 2) {
            _actionFeedback.value = "Ingresa el nombre del cliente (mínimo 2 letras)."
            return null
        }
        if (cleanContact.isNotEmpty() && cleanContact.filter { it.isDigit() }.length < 6) {
            _actionFeedback.value = "Si ingresas teléfono, debe tener al menos 6 dígitos (o déjalo vacío)."
            return null
        }
        val existing = existingId?.let { id -> _clients.value.firstOrNull { it.id == id && it.storeId == store.id } }
        val seller = resolveActiveSellerMember(store.id)
        val now = System.currentTimeMillis()
        val resolvedVendedorId = existing?.vendedorId?.ifBlank { user.uid }
            ?: seller?.uid?.ifBlank { user.uid }
            ?: user.uid
        val resolvedCreatedBy = existing?.createdBy?.ifBlank { user.uid } ?: user.uid
        val client = (existing ?: StoreClient(
            id = "cli_${UUID.randomUUID().toString().take(8)}",
            storeId = store.id,
            createdBy = resolvedCreatedBy,
            vendedorId = resolvedVendedorId,
            sellerId = seller?.id ?: user.activeMemberId,
            sellerEmail = (seller?.email?.ifBlank { user.email } ?: user.email).trim().lowercase(),
            sellerName = seller?.name ?: user.displayName,
            lastOrderAtMs = now,
            createdAtMs = now
        )).copy(
            createdBy = resolvedCreatedBy,
            name = cleanName,
            contact = cleanContact,
            notes = notes.trim().take(300),
            updatedAtMs = now
        )

        _clients.value = if (existing == null) {
            listOf(client) + _clients.value
        } else {
            _clients.value.map { if (it.id == existing.id) client else it }
        }
        persistLocal()
        _actionFeedback.value = "Cliente '$cleanName' guardado."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch { cloudRepo.saveClient(store.id, client, isNew = existing == null) }
        }
        return client.id
    }

    fun deleteClient(clientId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o administrador pueden eliminar clientes."
            return false
        }
        val existing = _clients.value.firstOrNull { it.id == clientId && it.storeId == store.id && !it.deleted } ?: return false
        val activeSalesPending = _sales.value
            .filter { it.storeId == store.id && !it.deleted && it.clientId == clientId && it.resolvedBalancePending() > 0.01 }
            .sumOf { it.resolvedBalancePending() }
        val effectivePending = maxOf(existing.creditBalance.coerceAtLeast(0.0), activeSalesPending)
        if (effectivePending > 0.01) {
            _actionFeedback.value = "No podés eliminar a '${existing.name}' porque tiene un saldo pendiente de ${formatCurrency(effectivePending)}. Resolvé el cobro primero."
            return false
        }
        val previousClients = _clients.value
        val nowMs = System.currentTimeMillis()
        val actor = user.email.trim().lowercase()
        _clients.value = previousClients.map { cli ->
            if (cli.id == clientId && cli.storeId == store.id) {
                cli.copy(deleted = true, deletedAtMs = nowMs, deletedBy = actor, updatedAtMs = nowMs)
            } else cli
        }
        emitStoreAudit(
            store.id,
            "CLIENT_MOVED_TO_TRASH",
            clientId,
            "Cliente '${existing.name}' movido a la papelera por $actor."
        )
        persistLocal()
        _actionFeedback.value = "Cliente '${existing.name}' movido a la papelera (30 días)."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.deleteClient(store.id, clientId, deletedBy = actor, deletedAtMs = nowMs)
                if (res.isFailure) {
                    _clients.value = previousClients
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al mover cliente a la papelera."
                }
            }
        }
        return true
    }

    fun reassignPreOrder(preOrderId: String, targetMemberId: String?): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden reasignar encargos."
            return false
        }
        val po = _preOrders.value.firstOrNull { it.id == preOrderId && it.storeId == store.id } ?: return false
        val now = System.currentTimeMillis()
        val updated = if (targetMemberId.isNullOrBlank() || targetMemberId == GENERAL_POOL_SELLER_ID) {
            po.copy(
                vendedorId = "",
                sellerId = GENERAL_POOL_SELLER_ID,
                sellerCode = "",
                sellerEmail = "general@kazita.local",
                sellerName = "Grupo General",
                sellerWhatsapp = "",
                reassignedBy = user.email.trim().lowercase(),
                reassignedAtMs = now,
                updatedAtMs = now
            )
        } else {
            val targetSeller = _members.value.firstOrNull { it.id == targetMemberId && it.storeId == store.id && it.active }
            if (targetSeller == null) {
                _actionFeedback.value = "Vendedor destino no encontrado o inactivo."
                return false
            }
            po.copy(
                vendedorId = targetSeller.uid,
                sellerId = targetSeller.id,
                sellerCode = targetSeller.effectiveSellerCode(),
                sellerEmail = targetSeller.email.trim().lowercase(),
                sellerName = targetSeller.name,
                sellerWhatsapp = targetSeller.whatsappPhone,
                reassignedBy = user.email.trim().lowercase(),
                reassignedAtMs = now,
                updatedAtMs = now
            )
        }

        _preOrders.value = _preOrders.value.map { if (it.id == preOrderId) updated else it }
        emitStoreAudit(
            store.id,
            "PREORDER_REASSIGNED",
            preOrderId,
            "Encargo de ${po.customerName} (${po.productName}) asignado a ${updated.sellerName} por ${user.email}."
        )
        persistLocal()
        _actionFeedback.value = "Encargo asignado a ${updated.sellerName}."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch { cloudRepo.savePreOrder(store.id, updated, isNew = false) }
        }
        return true
    }

    fun reassignClient(clientId: String, targetMemberId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden reasignar clientes."
            return false
        }
        val client = _clients.value.firstOrNull { it.id == clientId && it.storeId == store.id } ?: return false
        val targetSeller = _members.value.firstOrNull { it.id == targetMemberId && it.storeId == store.id && it.active }
        if (targetSeller == null) {
            _actionFeedback.value = "Elige un vendedor activo para reasignar el cliente."
            return false
        }
        val now = System.currentTimeMillis()
        val updated = client.copy(
            vendedorId = targetSeller.uid,
            sellerId = targetSeller.id,
            sellerEmail = targetSeller.email.trim().lowercase(),
            sellerName = targetSeller.name,
            reassignedBy = user.email.trim().lowercase(),
            reassignedAtMs = now,
            updatedAtMs = now
        )
        _clients.value = _clients.value.map { if (it.id == clientId) updated else it }
        emitStoreAudit(
            store.id,
            "CLIENT_REASSIGNED",
            clientId,
            "Cliente '${client.name}' reasignado a ${targetSeller.name} por ${user.email}."
        )
        persistLocal()
        _actionFeedback.value = "Cliente '${client.name}' reasignado a ${targetSeller.name}."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch { cloudRepo.saveClient(store.id, updated, isNew = false) }
        }
        return true
    }

    fun assignClientToReceivableSales(saleIds: List<String>, clientId: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val client = _clients.value.firstOrNull { it.id == clientId && it.storeId == store.id } ?: return false
        val targetIdSet = saleIds.toSet()
        val matchingSales = _sales.value.filter { it.id in targetIdSet && it.storeId == store.id }
        if (matchingSales.isEmpty()) return false
        val now = System.currentTimeMillis()
        val addedCredit = matchingSales
            .filter { it.clientId.isBlank() }
            .sumOf { it.resolvedBalancePending() }
        val updatedSales = _sales.value.map { sale ->
            if (sale.id in targetIdSet && sale.storeId == store.id) {
                sale.copy(
                    clientId = client.id,
                    clientName = client.name,
                    clientPhone = client.contact,
                    updatedAtMs = now
                )
            } else sale
        }
        _sales.value = updatedSales
        if (addedCredit > 0.001) {
            _clients.value = _clients.value.map { existing ->
                if (existing.id == client.id && existing.storeId == store.id) {
                    existing.copy(
                        creditBalance = (existing.creditBalance + addedCredit).coerceAtLeast(0.0),
                        updatedAtMs = now
                    )
                } else existing
            }
        }
        persistLocal()
        _actionFeedback.value = "Venta asignada a '${client.name}'."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.updateSalesClientMetadata(
                    storeId = store.id,
                    saleIds = matchingSales.map { it.id },
                    clientId = client.id,
                    clientName = client.name,
                    clientPhone = client.contact,
                    addedClientCreditBalance = addedCredit
                )
                if (res.isFailure) {
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo sincronizar la asignación en la nube."
                }
            }
        }
        return true
    }

    fun attachPhoneToReceivableSales(row: ReceivableClientRow, rawPhone: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        val cleanPhone = rawPhone.trim().take(40)
        if (cleanPhone.filter { it.isDigit() }.length < 6) {
            _actionFeedback.value = "Ingresá un teléfono válido (al menos 6 dígitos)."
            return false
        }
        val now = System.currentTimeMillis()
        val saleIds = row.unpaidSales.map { it.id }.toSet()
        val persistedClient = if (!row.client.id.startsWith(UNASSIGNED_RECEIVABLE_PREFIX)) {
            _clients.value.firstOrNull { it.id == row.client.id && it.storeId == store.id }
        } else null

        if (saleIds.isNotEmpty()) {
            _sales.value = _sales.value.map { sale ->
                if (sale.id in saleIds && sale.storeId == store.id) {
                    sale.copy(clientPhone = cleanPhone, updatedAtMs = now)
                } else sale
            }
        }
        val updatedClient = persistedClient?.copy(contact = cleanPhone, updatedAtMs = now)
        if (updatedClient != null) {
            _clients.value = _clients.value.map { existing ->
                if (existing.id == updatedClient.id && existing.storeId == store.id) updatedClient else existing
            }
        }
        persistLocal()
        _actionFeedback.value = "Teléfono guardado."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                if (updatedClient != null) {
                    cloudRepo.saveClient(store.id, updatedClient, isNew = false)
                }
                if (saleIds.isNotEmpty()) {
                    val sampleSale = row.unpaidSales.first()
                    cloudRepo.updateSalesClientMetadata(
                        storeId = store.id,
                        saleIds = saleIds.toList(),
                        clientId = sampleSale.clientId,
                        clientName = sampleSale.clientName.ifBlank { row.client.name },
                        clientPhone = cleanPhone,
                        addedClientCreditBalance = 0.0
                    )
                }
            }
        }
        return true
    }

    fun buildPreOrderWhatsappMessage(
        preOrder: KazitaPreOrder,
        seller: StoreMember
    ): String {
        val store = resolveActiveUnblockedStore() ?: return ""
        val hasWa = hasValidWhatsappNumber(seller.whatsappPhone)
        val waDirectLink = if (hasWa) "\nResponder al vendedor por WhatsApp:\nhttps://wa.me/${sanitizeWhatsappNumber(seller.whatsappPhone)}" else ""
        return buildString {
            append("Hola ${seller.name}! Solicito *ENCARGO* en *${store.name}* (Kazita):\n\n")
            append("⚠️ *ENCARGO SUJETO A PREVIA SEÑA:* Requiere abonar la seña para confirmar la reserva.\n\n")
            append("• Producto: ${preOrder.quantity}x ${preOrder.productName} (${formatCurrency(preOrder.unitPrice)} c/u)\n")
            append("• Total del encargo: ${formatCurrency(preOrder.totalOrderAmount)}\n")
            append("• Seña a abonar: *${formatCurrency(preOrder.depositAmount)}*\n")
            val payInfo = _activeStorePaymentInfo.value
            if (payInfo.alias.isNotBlank()) {
                append("• Alias para transferir: *${payInfo.alias}*")
                if (payInfo.holderName.isNotBlank()) append(" (${payInfo.holderName})")
                append("\n")
            }
            append("• Saldo restante al retirar: ${formatCurrency(preOrder.remainingBalance)}\n")
            append("• Cliente: ${preOrder.customerName} (${preOrder.customerPhone})\n")
            if (preOrder.notes.isNotBlank()) {
                append("• Notas: ${preOrder.notes}\n")
            }
            append("• Estado: ${preOrder.status.label}\n")
            append("• Vendedor asignado: ${seller.name} (${seller.effectiveSellerCode()})")
            append(waDirectLink)
        }
    }

    fun updatePreOrderDepositAndStatus(preOrderId: String, depositAmount: Double, status: PreOrderStatus) {
        val store = resolveActiveUnblockedStore() ?: return
        val existing = _preOrders.value.firstOrNull { it.id == preOrderId && it.storeId == store.id } ?: return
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
        val store = resolveActiveUnblockedStore() ?: return
        val existing = _preOrders.value.firstOrNull { it.id == preOrderId && it.storeId == store.id } ?: return
        val user = _sessionUser.value ?: return
        if (existing.status == PreOrderStatus.ENTREGADO) return

        val prod = _products.value.firstOrNull { it.id == existing.productId && it.storeId == store.id }
        if (prod != null && prod.stock < existing.quantity) {
            _actionFeedback.value = "Stock insuficiente para entregar '${existing.productName}'."
            return
        }

        val now = System.currentTimeMillis()
        val previousPreOrders = _preOrders.value
        val previousProducts = _products.value
        val previousMembers = _members.value

        val updatedPo = existing.copy(
            statusRaw = PreOrderStatus.ENTREGADO.name,
            updatedAtMs = now
        )
        val updatedProd = prod?.let { nonNullProd ->
            val nextStock = (nonNullProd.stock - existing.quantity).coerceAtLeast(0)
            nonNullProd.copy(
                stock = nextStock,
                inStock = nextStock > 0,
                lowStockAlertSent = if (nextStock > nonNullProd.minStock) false else nonNullProd.lowStockAlertSent,
                updatedAtMs = now
            )
        }
        val profitEarned = existing.fixedSellerProfitPerUnit * existing.quantity
        val seller = _members.value.firstOrNull { it.id == existing.sellerId && it.storeId == store.id }

        val sale = KazitaSale(
            id = "sale_${UUID.randomUUID().toString().take(8)}",
            storeId = existing.storeId,
            sellerId = existing.sellerId,
            sellerEmail = existing.sellerEmail.ifBlank { seller?.email ?: user.email }.trim().lowercase(),
            sellerName = existing.sellerName,
            itemsSummary = "${existing.quantity}x ${existing.productName} (Encargo ${existing.customerName})",
            totalAmount = existing.totalOrderAmount,
            sellerProfitEarned = profitEarned,
            createdAtMs = now
        )

        _preOrders.value = previousPreOrders.map { if (it.id == preOrderId) updatedPo else it }
        if (updatedProd != null) {
            _products.value = previousProducts.map { if (it.id == updatedProd.id) updatedProd else it }
            if (prod != null) {
                handleStockAlertTransition(user, updatedProd, prod.stock)
            }
        }
        if (seller != null) {
            val updatedSeller = seller.copy(
                todaySalesTotal = seller.todaySalesTotal + existing.totalOrderAmount,
                todayFixedProfitTotal = seller.todayFixedProfitTotal + profitEarned
            )
            _members.value = previousMembers.map { if (it.id == seller.id) updatedSeller else it }
        }
        _sales.value = listOf(sale) + _sales.value
        persistLocal()
        _actionFeedback.value = if (user.role.isStoreManager && updatedProd != null && (updatedProd.isOutOfStock || updatedProd.isLowStock)) {
            "Encargo entregado. ⚠️ Stock bajo de ${updatedProd.name}: ${updatedProd.stock} u."
        } else {
            "Encargo entregado. Ganancia acreditada a ${existing.sellerName}."
        }

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.completePreOrderDeliveryTransaction(
                    storeId = existing.storeId,
                    preOrder = existing,
                    sellerMember = seller,
                    sale = sale,
                    isManager = user.role.isStoreManager
                )
                if (res.isFailure) {
                    _preOrders.value = previousPreOrders
                    _products.value = previousProducts
                    _members.value = previousMembers
                    _sales.value = _sales.value.filterNot { it.id == sale.id }
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error al entregar encargo en transacción."
                }
            }
        }
    }

    // ==================== FASE 5: DISCREET COUNTER EYE (NO PIN, VISIBLE BY DEFAULT) ====================

    fun setSensitiveValuesHidden(hidden: Boolean) {
        _isSensitiveValuesHidden.value = hidden
        localStore.saveSensitiveValuesHidden(hidden)
    }

    fun toggleSensitiveValuesHidden() {
        setSensitiveValuesHidden(!_isSensitiveValuesHidden.value)
    }

    fun resetPrototypeSampleData() {
        val fresh = localStore.resetToSampleData()
        _stores.value = fresh.stores
        _members.value = fresh.members
        _products.value = fresh.products
        _discountCodes.value = fresh.discountCodes
        _promotions.value = fresh.promotions
        _sales.value = fresh.sales
        _preOrders.value = fresh.preOrders
        _clients.value = fresh.clients
        _expenses.value = fresh.expenses
        _cashMovements.value = fresh.cashMovements
        _cashSessions.value = fresh.cashSessions
        _returns.value = fresh.returns
        _commissionPayouts.value = fresh.commissionPayouts
        _lastCompletedReturn.value = null
        _auditLogs.value = fresh.auditLogs
        _platformAuditLogs.value = emptyList()
        _solicitudes.value = fresh.solicitudes
        _storeTargetedSolicitudes.value = emptyList()
        _superuserInbox.value = fresh.inboxNotices
        _announcements.value = fresh.announcements
        _dismissedAnnouncementKeys.value = emptySet()
        _isSensitiveValuesHidden.value = false
        localStore.saveSensitiveValuesHidden(false)
        _salePayments.value = fresh.salePayments
        _failedOfflineSales.value = emptyList()
        _pendingEditSaleCart.value = null
        _lastCompletedSale.value = null
        _closingRangeSales.value = emptyList()
        _closingRangeExpenses.value = emptyList()
        localStore.savePendingOfflineSales(emptyList())
        _mySolicitud.value = null
        _storeDeletionState.value = StoreDeletionState.Idle
        _pendingCleanupState.value = PendingCleanupState.Idle
        _actionFeedback.value = "Datos de ejemplo restaurados."
    }

    // ==================== G. LIMPIEZA DE ENCARGOS NO VENDIDOS Y VENTAS INCOMPLETAS ====================

    fun resetPendingCleanupState() {
        _pendingCleanupState.value = PendingCleanupState.Idle
    }

    fun deleteSinglePreOrder(
        preOrderId: String,
        depositDisposition: PreOrderDepositDisposition = PreOrderDepositDisposition.RETURN_TO_CLIENT
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o administrador pueden eliminar encargos."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        val po = _preOrders.value.firstOrNull { it.id == preOrderId && it.storeId == store.id }
        if (po == null) {
            _actionFeedback.value = "No encontramos ese encargo."
            return false
        }
        if (po.status == PreOrderStatus.ENTREGADO) {
            _actionFeedback.value = "Los encargos ya entregados no se eliminan desde acá."
            return false
        }
        return cleanupPendingItems(
            preOrderIds = listOf(preOrderId),
            cloudSaleIds = emptyList(),
            failedOfflineSaleIds = emptyList(),
            depositDisposition = depositDisposition,
            returnStockToInventory = true
        )
    }

    fun deleteSingleSale(
        saleId: String,
        returnStockToInventory: Boolean = true
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o administrador pueden eliminar ventas."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        val saleExists = _sales.value.any { it.id == saleId && it.storeId == store.id }
        if (!saleExists) {
            _actionFeedback.value = "No encontramos esa venta."
            return false
        }
        val ok = cleanupPendingItems(
            preOrderIds = emptyList(),
            cloudSaleIds = listOf(saleId),
            failedOfflineSaleIds = emptyList(),
            depositDisposition = PreOrderDepositDisposition.RETURN_TO_CLIENT,
            returnStockToInventory = returnStockToInventory
        )
        val issuedCode = _giftCards.value.firstOrNull { it.storeId == store.id && it.originSaleId == saleId }?.code
        if (ok && issuedCode != null) {
            _actionFeedback.value = getApplication<Application>().getString(R.string.gift_card_trash_origin_warning, issuedCode)
        }
        return ok
    }

    fun returnSaleItems(
        saleId: String,
        returnedQtyByLineIndex: Map<Int, Int>,
        returnStockToInventory: Boolean = true
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador pueden registrar devoluciones."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        val sale = _sales.value.firstOrNull { it.id == saleId && it.storeId == store.id } ?: return false
        val calc = computeProratedSaleReturn(sale, returnedQtyByLineIndex)
        if (calc.lineSummaries.isEmpty()) {
            _actionFeedback.value = "Elegí al menos una unidad para devolver."
            return false
        }
        if (calc.isFullReturn) {
            return deleteSingleSale(saleId, returnStockToInventory = returnStockToInventory)
        }

        val now = System.currentTimeMillis()
        val sellerMember = _members.value.firstOrNull { it.storeId == store.id && it.id == sale.sellerId }
        val nextTotal = calc.remainingTotalAmount.coerceAtLeast(0.0)
        val prevPaid = sale.resolvedAmountPaid()
        val nextPaid = minOf(prevPaid, nextTotal).coerceAtLeast(0.0)
        val nextPending = (nextTotal - nextPaid).coerceAtLeast(0.0)
        val nextStatus = when {
            nextPending <= 0.01 -> SalePaymentStatus.PAGADA
            nextPaid > 0.01 -> SalePaymentStatus.PARCIAL
            else -> SalePaymentStatus.PENDIENTE
        }
        val nextPromoDiscount = calc.remainingLines.sumOf { it.promoDiscount.coerceAtLeast(0.0) }
        val nextCodeDiscount = if (sale.totalAmount > 0.01 && sale.discountAmount > 0.01) {
            kotlin.math.round((sale.discountAmount * (nextTotal / sale.totalAmount)) * 100.0) / 100.0
        } else 0.0
        val nextSummary = calc.remainingLines.joinToString(", ") { "${it.quantity}x ${it.productName}" }.take(240)
        val updatedSale = sale.copy(
            lineItems = calc.remainingLines,
            itemsSummary = nextSummary.ifBlank { sale.itemsSummary },
            totalAmount = nextTotal,
            amountPaid = nextPaid,
            balancePending = nextPending,
            paymentStatusRaw = nextStatus.name,
            sellerProfitEarned = calc.remainingSellerProfit.coerceAtLeast(0.0),
            promoDiscountAmount = nextPromoDiscount,
            discountAmount = nextCodeDiscount,
            updatedAtMs = now
        )

        val prevSales = _sales.value
        val prevClosingSales = _closingRangeSales.value
        val prevProducts = _products.value
        val prevMembers = _members.value
        val prevClients = _clients.value

        _sales.value = prevSales.map { if (it.id == saleId && it.storeId == store.id) updatedSale else it }
        _closingRangeSales.value = prevClosingSales.map { if (it.id == saleId && it.storeId == store.id) updatedSale else it }
        if (returnStockToInventory) {
            val addByProd = linkedMapOf<String, Int>()
            calc.lineSummaries.forEach { sum ->
                val pid = sum.line.productId.trim()
                if (pid.isNotBlank() && sum.returnQuantity > 0) {
                    addByProd[pid] = (addByProd[pid] ?: 0) + sum.returnQuantity
                }
            }
            _products.value = prevProducts.map { prod ->
                val addQty = addByProd[prod.id] ?: 0
                if (prod.storeId == store.id && addQty > 0) {
                    val nextStock = (prod.stock + addQty).coerceIn(0, 1_000_000)
                    prod.copy(stock = nextStock, inStock = nextStock > 0, updatedAtMs = now)
                } else prod
            }
        }
        if (sellerMember != null) {
            _members.value = prevMembers.map { m ->
                if (m.id == sellerMember.id) {
                    m.copy(
                        todaySalesTotal = (m.todaySalesTotal - calc.totalRefundAmount).coerceAtLeast(0.0),
                        todayFixedProfitTotal = (m.todayFixedProfitTotal - calc.totalSellerProfitDelta).coerceAtLeast(0.0)
                    )
                } else m
            }
        }
        if (sale.clientId.isNotBlank()) {
            val creditDelta = (sale.resolvedBalancePending() - nextPending).coerceAtLeast(0.0)
            _clients.value = prevClients.map { cli ->
                if (cli.id == sale.clientId && cli.storeId == store.id) {
                    cli.copy(
                        creditBalance = (cli.creditBalance - creditDelta).coerceAtLeast(0.0),
                        totalSpent = (cli.totalSpent - calc.totalRefundAmount).coerceAtLeast(0.0),
                        updatedAtMs = now
                    )
                } else cli
            }
        }

        emitStoreAudit(
            store.id,
            "SALE_PARTIAL_RETURN",
            saleId,
            "Devolución parcial en venta ${sale.shortReceiptCode()} por ${formatCurrency(calc.totalRefundAmount)}"
        )
        persistLocal()
        _actionFeedback.value = "Devolución registrada por ${formatCurrency(calc.totalRefundAmount)}."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.applyPartialSaleReturnBatch(
                    storeId = store.id,
                    originalSale = sale,
                    returnCalc = calc,
                    sellerMember = sellerMember,
                    returnStockToInventory = returnStockToInventory
                )
                if (res.isFailure) {
                    _sales.value = prevSales
                    _closingRangeSales.value = prevClosingSales
                    _products.value = prevProducts
                    _members.value = prevMembers
                    _clients.value = prevClients
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar la devolución."
                }
            }
        }
        return true
    }

    fun clearLastCompletedReturn() {
        _lastCompletedReturn.value = null
    }

    fun registerSaleReturnOrExchange(
        saleId: String,
        returnedQtyByLineIndex: Map<Int, Int>,
        returnToStockByLineIndex: Map<Int, Boolean>,
        reason: KazitaReturnReason,
        reasonNote: String = "",
        resolution: KazitaReturnResolution,
        paymentMethod: SalePaymentMethod = SalePaymentMethod.EFECTIVO,
        exchangeCartLines: List<CartLineItem> = emptyList(),
        nowMs: Long = System.currentTimeMillis()
    ): KazitaReturn? {
        val user = _sessionUser.value ?: return null
        val store = resolveActiveUnblockedStore() ?: return null
        val canRegister = user.role.isStoreManager ||
            (user.role == KazitaRole.SELLER && store.sellersCanRegisterReturns)
        if (!canRegister) {
            _actionFeedback.value = "Solo dueño o administrador pueden registrar devoluciones."
            return null
        }
        val sale = _sales.value.firstOrNull { it.id == saleId && it.storeId == store.id }
        if (sale == null) {
            _actionFeedback.value = "No encontramos esa venta."
            return null
        }
        if (user.role == KazitaRole.SELLER && !sale.sellerEmail.equals(user.email, ignoreCase = true)) {
            _actionFeedback.value = "Solo podés registrar devoluciones sobre tus propias ventas."
            return null
        }
        val storeProducts = _products.value.filter { it.storeId == store.id }
        val exchangeItems = if (resolution == KazitaReturnResolution.CAMBIO) {
            exchangeCartLines.filter { it.quantity > 0 }.map { line ->
                val unitP = line.effectiveUnitPrice(nowMs)
                KazitaExchangeLine(
                    productId = line.product.id,
                    productName = line.displayName,
                    quantity = line.quantity,
                    unitPrice = unitP,
                    subtotal = kotlin.math.round((unitP * line.quantity) * 100.0) / 100.0,
                    variantId = line.variantId,
                    variantLabel = line.variantLabel
                )
            }
        } else emptyList()
        if (resolution == KazitaReturnResolution.CAMBIO && exchangeItems.isEmpty()) {
            _actionFeedback.value = "Elegí al menos un producto para el cambio."
            return null
        }

        // Verificar stock disponible de productos de cambio (contando los que vuelven al stock en esta misma operación)
        val returningByProd = linkedMapOf<String, Int>()
        sale.resolvedLineItems().forEachIndexed { idx, line ->
            val rq = (returnedQtyByLineIndex[idx] ?: 0).coerceIn(0, line.remainingReturnableQuantity())
            val backToStock = returnToStockByLineIndex[idx] ?: true
            if (rq > 0 && backToStock && line.productId.isNotBlank()) {
                returningByProd[line.productId] = (returningByProd[line.productId] ?: 0) + rq
            }
        }
        val exchangeQtyByProd = linkedMapOf<String, Int>()
        exchangeItems.forEach { ex ->
            exchangeQtyByProd[ex.productId] = (exchangeQtyByProd[ex.productId] ?: 0) + ex.quantity
        }
        for ((pid, exQty) in exchangeQtyByProd) {
            val prod = storeProducts.firstOrNull { it.id == pid }
            val avail = (prod?.stock ?: 0) + (returningByProd[pid] ?: 0)
            if (prod == null || exQty > avail) {
                _actionFeedback.value = "Stock insuficiente para ${prod?.name ?: "el producto de cambio"} (disponible: $avail)."
                return null
            }
        }

        val calc = computeSaleReturnOrExchange(
            sale = sale,
            products = storeProducts,
            returnedQtyByLineIndex = returnedQtyByLineIndex,
            returnToStockByLineIndex = returnToStockByLineIndex,
            resolution = resolution,
            exchangeLines = exchangeItems,
            returnWindowDays = store.returnWindowDays.coerceIn(1, 365),
            nowMs = nowMs
        )
        if (calc.lineCalcs.isEmpty()) {
            _actionFeedback.value = "Elegí al menos una unidad válida para devolver."
            return null
        }

        val exceededWindow = calc.exceededReturnWindow
        val returnId = "ret_${nowMs}_${UUID.randomUUID().toString().take(8)}"
        val resolvedRecord = KazitaReturn(
            id = returnId,
            storeId = store.id,
            saleId = sale.id,
            saleReceiptCode = sale.shortReceiptCode(),
            sellerId = sale.sellerId,
            sellerEmail = sale.sellerEmail,
            sellerName = sale.sellerName,
            clientId = sale.clientId,
            clientName = sale.clientName,
            clientPhone = sale.clientPhone,
            lines = calc.lineCalcs.map { lineCalc ->
                val safeQty = lineCalc.returnQuantity.coerceAtLeast(1)
                KazitaReturnLine(
                    lineIndex = lineCalc.lineIndex,
                    productId = lineCalc.originalLine.productId,
                    productName = lineCalc.originalLine.productName,
                    quantity = lineCalc.returnQuantity,
                    unitPricePaid = kotlin.math.round((lineCalc.paidAmountForReturnedQty / safeQty) * 100.0) / 100.0,
                    paidSubtotal = lineCalc.paidAmountForReturnedQty,
                    commissionReversed = lineCalc.commissionReversed,
                    returnToStock = lineCalc.returnToStock
                )
            },
            exchangeLines = calc.exchangeLines,
            totalReturnedAmount = calc.totalReturnedAmount,
            exchangeTotalAmount = calc.exchangeTotalAmount,
            netDifference = calc.netDifference,
            receivableReductionAmount = calc.receivableReductionAmount,
            storeCreditGranted = calc.storeCreditGranted,
            cashRefundAmount = calc.cashRefundAmount,
            customerChargeAmount = calc.customerChargeAmount,
            resolutionRaw = resolution.name,
            paymentMethodRaw = paymentMethod.name,
            reasonRaw = reason.name,
            reasonNote = reasonNote.trim().take(240),
            returnToStock = calc.lineCalcs.any { it.returnToStock },
            commissionReversed = calc.totalCommissionReversed,
            exceededReturnWindow = exceededWindow,
            recordedByUid = user.uid,
            recordedByEmail = user.email,
            recordedByName = user.displayName.trim().take(60),
            giftCardRefundCode = if (calc.giftCardRefundAmount > 0.01) {
                val gcCode = com.example.data.model.generateGiftCardCode()
                val refundCard = com.example.data.model.GiftCardRecord(
                    code = gcCode,
                    storeId = store.id,
                    amount = com.example.data.model.roundMoney(calc.giftCardRefundAmount),
                    balance = com.example.data.model.roundMoney(calc.giftCardRefundAmount),
                    expiresAtMs = com.example.data.model.defaultGiftCardExpiryMs(nowMs),
                    statusRaw = com.example.data.model.GiftCardStatus.ACTIVE.name,
                    originSaleId = sale.id,
                    buyerName = sale.clientName.trim().take(80),
                    recipientName = sale.clientName.trim().take(80),
                    createdByUid = user.uid,
                    createdByEmail = user.email.trim().lowercase(),
                    createdByName = user.displayName.trim().take(60),
                    createdAtMs = nowMs,
                    updatedAtMs = nowMs
                )
                _giftCards.value = listOf(refundCard) + _giftCards.value
                if (user.isCloudAuthenticated) {
                    viewModelScope.launch {
                        cloudRepo.createGiftCardForReturn(store.id, refundCard)
                    }
                }
                gcCode
            } else "",
            createdAtMs = nowMs
        )

        val updatedSale = sale.copy(
            lineItems = calc.updatedSaleLines,
            returnedTotal = calc.nextSaleReturnedTotal,
            returnStatusRaw = calc.nextSaleReturnStatus.name,
            balancePending = calc.nextSaleBalancePending,
            paymentStatusRaw = calc.nextSalePaymentStatus.name,
            updatedAtMs = nowMs
        )

        val prevReturns = _returns.value
        val prevSales = _sales.value
        val prevClosingSales = _closingRangeSales.value
        val prevProducts = _products.value
        val prevClients = _clients.value
        val prevCashMovements = _cashMovements.value

        val clientSnapshot = if (sale.clientId.isNotBlank()) {
            prevClients.firstOrNull { it.id == sale.clientId && it.storeId == store.id }
        } else null

        val netStockDeltaByProd = linkedMapOf<String, Int>()
        resolvedRecord.lines.forEach { rl ->
            if (rl.returnToStock && rl.productId.isNotBlank()) {
                netStockDeltaByProd[rl.productId] = (netStockDeltaByProd[rl.productId] ?: 0) + rl.quantity
            }
        }
        resolvedRecord.exchangeLines.forEach { el ->
            if (el.productId.isNotBlank()) {
                netStockDeltaByProd[el.productId] = (netStockDeltaByProd[el.productId] ?: 0) - el.quantity
            }
        }

        val openSession = if (user.role.isStoreManager) {
            _cashSessions.value.firstOrNull { it.storeId == store.id && it.isOpen }
        } else null
        var createdCashMovement: CashMovement? = null
        if (openSession != null && paymentMethod == SalePaymentMethod.EFECTIVO) {
            when {
                calc.cashRefundAmount > 0.01 -> {
                    createdCashMovement = CashMovement(
                        id = "cm_${nowMs}_${UUID.randomUUID().toString().take(8)}",
                        storeId = store.id,
                        sessionId = openSession.id,
                        typeRaw = CashMovementType.RETIRO.name,
                        amount = calc.cashRefundAmount,
                        note = "Reembolso devolución ${resolvedRecord.shortReturnCode()} (${resolvedRecord.saleReceiptCode})".take(240),
                        recordedByUid = user.uid,
                        recordedByEmail = user.email,
                        recordedByName = user.displayName,
                        createdAtMs = nowMs
                    )
                }
                calc.customerChargeAmount > 0.01 -> {
                    createdCashMovement = CashMovement(
                        id = "cm_${nowMs}_${UUID.randomUUID().toString().take(8)}",
                        storeId = store.id,
                        sessionId = openSession.id,
                        typeRaw = CashMovementType.INGRESO.name,
                        amount = calc.customerChargeAmount,
                        note = "Diferencia cambio ${resolvedRecord.shortReturnCode()} (${resolvedRecord.saleReceiptCode})".take(240),
                        recordedByUid = user.uid,
                        recordedByEmail = user.email,
                        recordedByName = user.displayName,
                        createdAtMs = nowMs
                    )
                }
            }
        }

        _returns.value = listOf(resolvedRecord) + prevReturns
        _lastCompletedReturn.value = resolvedRecord
        _sales.value = prevSales.map { if (it.id == sale.id && it.storeId == store.id) updatedSale else it }
        _closingRangeSales.value = prevClosingSales.map { if (it.id == sale.id && it.storeId == store.id) updatedSale else it }
        val restockedFromZero = mutableListOf<Triple<String, String, Pair<Int, Int>>>()
        _products.value = prevProducts.map { prod ->
            val delta = netStockDeltaByProd[prod.id] ?: 0
            if (prod.storeId == store.id && delta != 0) {
                val nextStock = (prod.stock + delta).coerceIn(0, 1_000_000)
                if (detectProductRestockCrossing(prod.stock, nextStock)) {
                    restockedFromZero.add(Triple(prod.id, prod.name, prod.stock to nextStock))
                }
                prod.copy(stock = nextStock, inStock = nextStock > 0, updatedAtMs = nowMs)
            } else prod
        }
        restockedFromZero.forEach { (pid, pname, stocks) ->
            checkAndTriggerRestockWaitlistAlert(store.id, pid, pname, stocks.first, stocks.second)
        }
        if (clientSnapshot != null) {
            val creditDec = minOf(clientSnapshot.creditBalance.coerceAtLeast(0.0), calc.receivableReductionAmount)
            val netSpentDelta = (calc.exchangeTotalAmount - calc.totalReturnedAmount)
            val nextTotalSpent = (clientSnapshot.totalSpent + netSpentDelta).coerceAtLeast(0.0)
            _clients.value = prevClients.map { cli ->
                if (cli.id == clientSnapshot.id) {
                    cli.copy(
                        creditBalance = (cli.creditBalance - creditDec).coerceAtLeast(0.0),
                        totalSpent = nextTotalSpent,
                        storeCreditBalance = (cli.storeCreditBalance + calc.storeCreditGranted).coerceAtLeast(0.0),
                        updatedAtMs = nowMs
                    )
                } else cli
            }
        }
        if (createdCashMovement != null) {
            _cashMovements.value = listOf(createdCashMovement) + prevCashMovements
        }
        emitStoreAudit(
            store.id,
            "SALE_RETURN_OR_EXCHANGE",
            resolvedRecord.id,
            "${resolution.label} en ${sale.shortReceiptCode()} por ${formatCurrency(calc.totalReturnedAmount)}"
        )
        persistLocal()
        _actionFeedback.value = if (resolution == KazitaReturnResolution.CAMBIO) {
            "Cambio registrado (${resolvedRecord.shortReturnCode()})."
        } else {
            "Devolución registrada (${formatCurrency(calc.totalReturnedAmount)})."
        }

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.registerReturnOrExchangeBatch(
                    storeId = store.id,
                    returnRecord = resolvedRecord,
                    originalSale = sale,
                    calc = calc,
                    clientSnapshot = clientSnapshot,
                    openCashSessionId = openSession?.id.orEmpty(),
                    isManager = user.role.isStoreManager,
                    cashMovementId = createdCashMovement?.id
                )
                if (res.isFailure) {
                    _returns.value = prevReturns
                    _sales.value = prevSales
                    _closingRangeSales.value = prevClosingSales
                    _products.value = prevProducts
                    _clients.value = prevClients
                    _cashMovements.value = prevCashMovements
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo guardar la devolución."
                }
            }
        }
        return resolvedRecord
    }

    fun computeCommissionSettlementForSeller(
        sellerEmail: String,
        sellerName: String,
        sellerId: String = "",
        periodOption: CommissionPeriodOption,
        customStartMs: Long = 0L,
        customEndMs: Long = 0L,
        nowMs: Long = System.currentTimeMillis()
    ): SellerCommissionSettlementSummary? {
        val store = resolveActiveStore() ?: return null
        val (startMs, endMs) = commissionPeriodRangeMs(
            option = periodOption,
            customStartMs = customStartMs,
            customEndMs = customEndMs,
            nowMs = nowMs
        )
        return computeSellerCommissionSettlement(
            sellerEmail = sellerEmail,
            sellerName = sellerName,
            sellerId = sellerId,
            sales = _sales.value.filter { it.storeId == store.id },
            returns = _returns.value.filter { it.storeId == store.id },
            products = _products.value.filter { it.storeId == store.id },
            startMs = startMs,
            endMs = endMs,
            payouts = _commissionPayouts.value.filter { it.storeId == store.id }
        )
    }

    fun registerCommissionPayout(
        sellerEmail: String,
        sellerName: String,
        sellerId: String = "",
        periodOption: CommissionPeriodOption,
        customStartMs: Long = 0L,
        customEndMs: Long = 0L,
        paymentMethod: SalePaymentMethod = SalePaymentMethod.EFECTIVO,
        note: String = "",
        nowMs: Long = System.currentTimeMillis()
    ): CommissionPayout? {
        val user = _sessionUser.value ?: return null
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo el dueño o administrador pueden liquidar comisiones."
            return null
        }
        val store = resolveActiveUnblockedStore() ?: return null
        val (startMs, endMs) = commissionPeriodRangeMs(
            option = periodOption,
            customStartMs = customStartMs,
            customEndMs = customEndMs,
            nowMs = nowMs
        )
        val summary = computeSellerCommissionSettlement(
            sellerEmail = sellerEmail,
            sellerName = sellerName,
            sellerId = sellerId,
            sales = _sales.value.filter { it.storeId == store.id },
            returns = _returns.value.filter { it.storeId == store.id },
            products = _products.value.filter { it.storeId == store.id },
            startMs = startMs,
            endMs = endMs,
            payouts = _commissionPayouts.value.filter { it.storeId == store.id }
        )
        if (summary.unsettledSales.isEmpty() && summary.unsettledReturns.isEmpty()) {
            _actionFeedback.value = "No hay ventas ni devoluciones pendientes de liquidar en este período."
            return null
        }
        val saleIds = summary.unsettledSales.map { it.sale.id }.take(200)
        val returnIds = summary.unsettledReturns.map { it.returnRecord.id }.take(200)
        val payoutId = "cpay_${nowMs}_${UUID.randomUUID().toString().take(8)}"
        val safeNet = summary.netToPay.coerceAtLeast(0.0)
        val periodLabel = when (periodOption) {
            CommissionPeriodOption.WEEK -> "Últimos 7 días"
            CommissionPeriodOption.MONTH -> "Este mes"
            CommissionPeriodOption.CUSTOM -> "${formatShortDate(startMs)} - ${formatShortDate(endMs)}"
        }
        val payout = CommissionPayout(
            id = payoutId,
            storeId = store.id,
            sellerId = sellerId,
            sellerEmail = summary.sellerEmail,
            sellerName = summary.sellerName,
            periodStartMs = startMs,
            periodEndMs = endMs,
            periodLabel = periodLabel,
            saleIds = saleIds,
            returnIds = returnIds,
            grossCommission = summary.grossCommission.coerceAtLeast(0.0),
            returnsDeduction = summary.returnsDeduction.coerceAtLeast(0.0),
            netAmount = safeNet,
            paymentMethodRaw = paymentMethod.name,
            note = note.trim().take(240),
            paidAtMs = nowMs,
            recordedByUid = user.uid,
            recordedByEmail = user.email,
            recordedByName = user.displayName.trim().take(60),
            createdAtMs = nowMs
        )

        val saleIdSet = saleIds.toSet()
        val returnIdSet = returnIds.toSet()
        val prevPayouts = _commissionPayouts.value
        val prevSales = _sales.value
        val prevReturns = _returns.value
        val prevCashMovements = _cashMovements.value

        val openSession = _cashSessions.value.firstOrNull { it.storeId == store.id && it.isOpen }
        val createdMovement = if (openSession != null && paymentMethod == SalePaymentMethod.EFECTIVO && safeNet > 0.01) {
            CashMovement(
                id = "cm_${nowMs}_${UUID.randomUUID().toString().take(8)}",
                storeId = store.id,
                sessionId = openSession.id,
                typeRaw = CashMovementType.RETIRO.name,
                amount = safeNet,
                note = "Liquidación comisiones ${summary.sellerName} (${payout.shortPayoutCode()})".take(240),
                recordedByUid = user.uid,
                recordedByEmail = user.email,
                recordedByName = user.displayName,
                createdAtMs = nowMs
            )
        } else null

        _commissionPayouts.value = listOf(payout) + prevPayouts
        _sales.value = prevSales.map { s ->
            if (s.storeId == store.id && s.id in saleIdSet) {
                s.copy(commissionPayoutId = payoutId, commissionPaidAtMs = nowMs, updatedAtMs = nowMs)
            } else s
        }
        _returns.value = prevReturns.map { r ->
            if (r.storeId == store.id && r.id in returnIdSet) {
                r.copy(commissionPayoutId = payoutId, commissionPaidAtMs = nowMs)
            } else r
        }
        if (createdMovement != null) {
            _cashMovements.value = listOf(createdMovement) + prevCashMovements
        }
        emitStoreAudit(
            store.id,
            "COMMISSION_PAYOUT_REGISTERED",
            payout.id,
            "Liquidación ${payout.shortPayoutCode()} a ${payout.sellerName}: ${formatCurrency(safeNet)}"
        )
        persistLocal()
        _actionFeedback.value = "Pago de comisiones registrado (${formatCurrency(safeNet)})."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.registerCommissionPayoutBatches(
                    storeId = store.id,
                    payout = payout,
                    openCashSessionId = openSession?.id.orEmpty(),
                    cashMovementId = createdMovement?.id
                )
                if (res.isFailure) {
                    _commissionPayouts.value = prevPayouts
                    _sales.value = prevSales
                    _returns.value = prevReturns
                    _cashMovements.value = prevCashMovements
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo registrar la liquidación."
                }
            }
        }
        return payout
    }

    fun cleanupPendingItems(
        preOrderIds: List<String>,
        cloudSaleIds: List<String>,
        failedOfflineSaleIds: List<String>,
        depositDisposition: PreOrderDepositDisposition = PreOrderDepositDisposition.RETURN_TO_CLIENT,
        returnStockToInventory: Boolean = true
    ): Boolean {
        val user = _sessionUser.value ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueño o administrador pueden eliminar pendientes."
            return false
        }
        val store = resolveActiveUnblockedStore() ?: return false
        val targetPoSet = preOrderIds.toSet()
        val targetSaleSet = cloudSaleIds.toSet()
        val targetOfflineSet = failedOfflineSaleIds.toSet()

        val targetPreOrders = _preOrders.value.filter {
            it.storeId == store.id && !it.deleted && it.id in targetPoSet && it.status != PreOrderStatus.ENTREGADO
        }
        val targetSales = _sales.value.filter {
            it.storeId == store.id && !it.deleted && it.id in targetSaleSet
        }
        val targetOfflineSales = _failedOfflineSales.value.filter {
            it.storeId == store.id && it.localId in targetOfflineSet
        }

        if (targetPreOrders.isEmpty() && targetSales.isEmpty() && targetOfflineSales.isEmpty()) {
            _actionFeedback.value = "Elegí al menos un elemento válido para eliminar."
            return false
        }

        // Eliminamos inmediatamente ventas fallidas offline locales (no están confirmadas en Firestore)
        if (targetOfflineSales.isNotEmpty()) {
            val offlineRemoveIds = targetOfflineSales.map { it.localId }.toSet()
            _failedOfflineSales.value = _failedOfflineSales.value.filterNot { it.localId in offlineRemoveIds }
            persistLocal()
        }

        val depositsTotal = targetPreOrders.sumOf { it.depositAmount.coerceAtLeast(0.0) }
        val returnedDeposits = if (depositDisposition == PreOrderDepositDisposition.RETURN_TO_CLIENT) depositsTotal else 0.0
        val keptDeposits = if (depositDisposition == PreOrderDepositDisposition.KEEP_AS_INCOME) depositsTotal else 0.0

        val applyLocalChunkMutations: (
            committedPoIds: Set<String>,
            committedSaleIds: Set<String>,
            restoredQty: Map<String, Int>,
            clientDeltas: Map<String, Triple<Double, Int, Double>>
        ) -> Unit = { poIds, saleIds, restoredQty, clientDeltas ->
            val trashNow = System.currentTimeMillis()
            val trashActor = user.email.trim().lowercase()
            if (poIds.isNotEmpty()) {
                _preOrders.value = _preOrders.value.map { po ->
                    if (po.storeId == store.id && po.id in poIds) {
                        val depAmt = po.depositAmount.coerceAtLeast(0.0)
                        val eff = if (depAmt > 0.01) {
                            TrashEffectsReverted(
                                depositDisposition = depositDisposition.name,
                                depositAmount = depAmt
                            ).let { it.copy(summary = buildTrashEffectsSummary(it)) }
                        } else {
                            TrashEffectsReverted(summary = "Encargo movido a la papelera")
                        }
                        po.copy(
                            deleted = true,
                            deletedAtMs = trashNow,
                            deletedBy = trashActor,
                            effectsReverted = eff,
                            effectsSummary = eff.summary,
                            updatedAtMs = trashNow
                        )
                    } else po
                }
            }
            if (saleIds.isNotEmpty()) {
                _sales.value = _sales.value.map { sale ->
                    if (sale.storeId == store.id && sale.id in saleIds) {
                        val saleStock = linkedMapOf<String, Int>()
                        if (returnStockToInventory) {
                            sale.resolvedLineItems().forEach { line ->
                                if (line.productId.isNotBlank() && line.quantity > 0 && restoredQty.containsKey(line.productId)) {
                                    saleStock[line.productId] = (saleStock[line.productId] ?: 0) + line.quantity
                                }
                            }
                        }
                        val hasClientApplied = sale.clientId.isNotBlank() && clientDeltas.containsKey(sale.clientId)
                        val eff = TrashEffectsReverted(
                            stockRestored = saleStock,
                            clientId = if (hasClientApplied) sale.clientId else "",
                            clientCreditSubtracted = if (hasClientApplied) sale.resolvedBalancePending().coerceAtLeast(0.0) else 0.0,
                            clientPurchaseCountSubtracted = if (hasClientApplied) 1 else 0,
                            clientTotalSpentSubtracted = if (hasClientApplied) sale.totalAmount.coerceAtLeast(0.0) else 0.0
                        ).let { it.copy(summary = buildTrashEffectsSummary(it)) }
                        sale.copy(
                            deleted = true,
                            deletedAtMs = trashNow,
                            deletedBy = trashActor,
                            effectsReverted = if (eff.hasAnyEffect()) eff else null,
                            effectsSummary = eff.summary,
                            updatedAtMs = trashNow
                        )
                    } else sale
                }
                _closingRangeSales.value = _closingRangeSales.value.filterNot { it.id in saleIds }
            }
            if (restoredQty.isNotEmpty()) {
                val now = System.currentTimeMillis()
                _products.value = _products.value.map { prod ->
                    val addQty = restoredQty[prod.id] ?: 0
                    if (prod.storeId == store.id && addQty > 0) {
                        val nextStock = (prod.stock + addQty).coerceIn(0, 1_000_000)
                        prod.copy(
                            stock = nextStock,
                            inStock = nextStock > 0,
                            lowStockAlertSent = if (nextStock > prod.minStock) false else prod.lowStockAlertSent,
                            updatedAtMs = now
                        )
                    } else prod
                }
            }
            if (clientDeltas.isNotEmpty()) {
                val now = System.currentTimeMillis()
                _clients.value = _clients.value.map { cli ->
                    val delta = clientDeltas[cli.id]
                    if (cli.storeId == store.id && delta != null) {
                        cli.copy(
                            creditBalance = (cli.creditBalance - delta.first).coerceAtLeast(0.0),
                            purchaseCount = (cli.purchaseCount - delta.second).coerceAtLeast(0),
                            totalSpent = (cli.totalSpent - delta.third).coerceAtLeast(0.0),
                            updatedAtMs = now
                        )
                    } else cli
                }
            }
            persistLocal()
        }

        val recordDepositCashMovementIfOpenSession: (Int, Double) -> Unit = { poCount, depSum ->
            if (poCount > 0 && depSum > 0.01) {
                val openSession = _cashSessions.value.firstOrNull { it.storeId == store.id && it.isOpen }
                if (openSession != null) {
                    val movType = if (depositDisposition == PreOrderDepositDisposition.RETURN_TO_CLIENT) {
                        CashMovementType.RETIRO
                    } else {
                        CashMovementType.INGRESO
                    }
                    val note = if (depositDisposition == PreOrderDepositDisposition.RETURN_TO_CLIENT) {
                        "Devolución de seña ($poCount encargo(s) limpiado(s))"
                    } else {
                        "Seña conservada como ingreso ($poCount encargo(s) limpiado(s))"
                    }
                    addCashMovement(movType, depSum, note)
                }
            }
        }

        val emitCleanupAudits: (Int, Int, Int, Double) -> String = { poCnt, cloudSaleCnt, offlineCnt, depSum ->
            val summary = buildCleanupAuditSummary(
                deletedPreOrdersCount = poCnt,
                deletedSalesCount = cloudSaleCnt,
                deletedOfflineSalesCount = offlineCnt,
                depositsTotal = depSum,
                depositDisposition = depositDisposition,
                stockReturned = returnStockToInventory,
                actorEmail = user.email
            )
            emitStoreAudit(store.id, "CLEANUP_PENDING_ITEMS", store.id, summary)
            val platformEntry = AuditLogEntry(
                id = "paud_${UUID.randomUUID().toString().take(8)}",
                storeId = "PLATFORM",
                actorUid = user.uid,
                actorEmail = user.email.trim().lowercase(),
                actorRole = user.role.name,
                actionType = "CLEANUP_PENDING_ITEMS",
                targetId = store.id,
                summary = summary,
                createdAtMs = System.currentTimeMillis()
            )
            _platformAuditLogs.value = (listOf(platformEntry) + _platformAuditLogs.value).take(200)
            if (user.isCloudAuthenticated) {
                viewModelScope.launch {
                    cloudRepo.recordPlatformAuditLog(platformEntry)
                }
            }
            summary
        }

        if (!user.isCloudAuthenticated) {
            val localProdDeltas = linkedMapOf<String, Int>()
            val localClientDeltas = linkedMapOf<String, Triple<Double, Int, Double>>()
            targetSales.forEach { sale ->
                if (returnStockToInventory) {
                    sale.resolvedLineItems().forEach { line ->
                        if (line.productId.isNotBlank() && line.quantity > 0) {
                            localProdDeltas[line.productId] = (localProdDeltas[line.productId] ?: 0) + line.quantity
                        }
                    }
                }
                if (sale.clientId.isNotBlank()) {
                    val prev = localClientDeltas[sale.clientId] ?: Triple(0.0, 0, 0.0)
                    localClientDeltas[sale.clientId] = Triple(
                        prev.first + sale.resolvedBalancePending(),
                        prev.second + 1,
                        prev.third + sale.totalAmount.coerceAtLeast(0.0)
                    )
                }
            }
            applyLocalChunkMutations(
                targetPreOrders.map { it.id }.toSet(),
                targetSales.map { it.id }.toSet(),
                localProdDeltas,
                localClientDeltas
            )
            recordDepositCashMovementIfOpenSession(targetPreOrders.size, depositsTotal)
            val summary = emitCleanupAudits(targetPreOrders.size, targetSales.size, targetOfflineSales.size, depositsTotal)
            _pendingCleanupState.value = PendingCleanupState.Success(
                deletedPreOrders = targetPreOrders.size,
                deletedCloudSales = targetSales.size,
                deletedOfflineSales = targetOfflineSales.size,
                returnedDepositsTotal = returnedDeposits,
                keptDepositsTotal = keptDeposits
            )
            _actionFeedback.value = summary
            return true
        }

        // Flujo Cloud en lotes <= 400 operaciones con seguimiento y reanudación
        val cloudItemsTotal = targetPreOrders.size + targetSales.size
        if (cloudItemsTotal == 0) {
            val summary = emitCleanupAudits(0, 0, targetOfflineSales.size, 0.0)
            _pendingCleanupState.value = PendingCleanupState.Success(
                deletedPreOrders = 0,
                deletedCloudSales = 0,
                deletedOfflineSales = targetOfflineSales.size,
                returnedDepositsTotal = 0.0,
                keptDepositsTotal = 0.0
            )
            _actionFeedback.value = summary
            return true
        }

        val remainingPoIds = targetPreOrders.map { it.id }.toMutableList()
        val remainingSaleIds = targetSales.map { it.id }.toMutableList()
        var committedPoCount = 0
        var committedPoDeposits = 0.0
        var committedSaleCount = 0
        var lastBatchIndex = 0
        var lastTotalBatches = 1

        _pendingCleanupState.value = PendingCleanupState.Running(
            processedCount = 0,
            totalCount = cloudItemsTotal,
            currentBatchIndex = 0,
            totalBatches = 1
        )

        viewModelScope.launch {
            val res = cloudRepo.deletePendingItemsInChunks(
                storeId = store.id,
                preOrders = targetPreOrders,
                sales = targetSales,
                returnStockToInventory = returnStockToInventory,
                depositDisposition = depositDisposition,
                deletedBy = user.email.trim().lowercase(),
                onProgress = { processed, total, batchIdx, totalBatches ->
                    lastBatchIndex = batchIdx
                    lastTotalBatches = totalBatches
                    _pendingCleanupState.value = PendingCleanupState.Running(
                        processedCount = processed,
                        totalCount = total,
                        currentBatchIndex = batchIdx,
                        totalBatches = totalBatches
                    )
                },
                onChunkCommitted = { poIds, saleIds, restoredQty, clientDeltas ->
                    val poIdSet = poIds.toSet()
                    val saleIdSet = saleIds.toSet()
                    committedPoCount += poIds.size
                    committedPoDeposits += targetPreOrders
                        .filter { it.id in poIdSet }
                        .sumOf { it.depositAmount.coerceAtLeast(0.0) }
                    committedSaleCount += saleIds.size
                    remainingPoIds.removeAll(poIdSet)
                    remainingSaleIds.removeAll(saleIdSet)
                    applyLocalChunkMutations(poIdSet, saleIdSet, restoredQty, clientDeltas)
                }
            )
            if (res.isSuccess) {
                recordDepositCashMovementIfOpenSession(committedPoCount, committedPoDeposits)
                val summary = emitCleanupAudits(
                    committedPoCount,
                    committedSaleCount,
                    targetOfflineSales.size,
                    committedPoDeposits
                )
                _pendingCleanupState.value = PendingCleanupState.Success(
                    deletedPreOrders = committedPoCount,
                    deletedCloudSales = committedSaleCount,
                    deletedOfflineSales = targetOfflineSales.size,
                    returnedDepositsTotal = if (depositDisposition == PreOrderDepositDisposition.RETURN_TO_CLIENT) committedPoDeposits else 0.0,
                    keptDepositsTotal = if (depositDisposition == PreOrderDepositDisposition.KEEP_AS_INCOME) committedPoDeposits else 0.0
                )
                _actionFeedback.value = summary
            } else {
                if (committedPoCount > 0 || committedSaleCount > 0 || targetOfflineSales.isNotEmpty()) {
                    recordDepositCashMovementIfOpenSession(committedPoCount, committedPoDeposits)
                    emitCleanupAudits(committedPoCount, committedSaleCount, targetOfflineSales.size, committedPoDeposits)
                }
                val errMsg = res.exceptionOrNull()?.message ?: "Falló el lote de limpieza."
                _pendingCleanupState.value = PendingCleanupState.Failed(
                    errorMessage = errMsg,
                    failedBatchIndex = lastBatchIndex,
                    totalBatches = lastTotalBatches,
                    remainingPreOrderIds = remainingPoIds.toList(),
                    remainingCloudSaleIds = remainingSaleIds.toList(),
                    remainingFailedOfflineSaleIds = emptyList(),
                    depositDisposition = depositDisposition,
                    returnStockToInventory = returnStockToInventory
                )
                _actionFeedback.value = errMsg
            }
        }
        return true
    }

    fun retryPendingCleanup(): Boolean {
        val failed = _pendingCleanupState.value as? PendingCleanupState.Failed ?: return false
        return cleanupPendingItems(
            preOrderIds = failed.remainingPreOrderIds,
            cloudSaleIds = failed.remainingCloudSaleIds,
            failedOfflineSaleIds = failed.remainingFailedOfflineSaleIds,
            depositDisposition = failed.depositDisposition,
            returnStockToInventory = failed.returnStockToInventory
        )
    }

    // ==================== IMPORTACIÓN MASIVA DESDE EXCEL (.xlsx) O CSV ====================

    fun resetProductImportState() {
        _productImportState.value = ProductImportSessionState.Idle
    }

    fun loadProductImportFromUri(uri: Uri) {
        val user = _sessionUser.value ?: return
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños, administradores o superusuarios pueden importar productos."
            return
        }
        val app = getApplication<Application>()
        val resolver = app.contentResolver
        var fileName = "archivo"
        var declaredSize = -1L
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) fileName = c.getString(nameIdx)?.takeIf { it.isNotBlank() } ?: fileName
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !c.isNull(sizeIdx)) declaredSize = c.getLong(sizeIdx)
                }
            }
        }
        val mimeType = resolver.getType(uri).orEmpty()
        if (declaredSize > MAX_IMPORT_FILE_BYTES) {
            _productImportState.value = ProductImportSessionState.LoadError(
                "El archivo pesa más de 5 MB. Dividilo en archivos más chicos para poder importarlo."
            )
            return
        }
        _productImportState.value = ProductImportSessionState.Parsing(fileName)
        viewModelScope.launch {
            val readResult = withContext(Dispatchers.IO) {
                runCatching {
                    val input = resolver.openInputStream(uri)
                        ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")
                    input.use { stream ->
                        val out = java.io.ByteArrayOutputStream()
                        val buf = ByteArray(16 * 1024)
                        var total = 0
                        while (true) {
                            val n = stream.read(buf)
                            if (n <= 0) break
                            total += n
                            if (total > MAX_IMPORT_FILE_BYTES) {
                                throw IllegalArgumentException("El archivo supera el límite máximo de 5 MB.")
                            }
                            out.write(buf, 0, n)
                        }
                        out.toByteArray()
                    }
                }
            }
            if (readResult.isFailure) {
                _productImportState.value = ProductImportSessionState.LoadError(
                    readResult.exceptionOrNull()?.message ?: "No se pudo leer el archivo."
                )
                return@launch
            }
            loadProductImportFromBytes(
                bytes = readResult.getOrThrow(),
                fileName = fileName,
                mimeType = mimeType
            )
        }
    }

    fun loadProductImportFromBytes(
        bytes: ByteArray,
        fileName: String,
        mimeType: String = ""
    ): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños, administradores o superusuarios pueden importar productos."
            return false
        }
        val parsed = parseProductImportBytes(bytes, fileName, mimeType)
        if (parsed.isFailure) {
            _productImportState.value = ProductImportSessionState.LoadError(
                parsed.exceptionOrNull()?.message ?: "No se pudo procesar el archivo."
            )
            return false
        }
        val workbook = parsed.getOrThrow()
        val firstSheet = workbook.sheets.first()
        val mapping = autoMapImportColumns(firstSheet.headers)
        val mode = ProductImportMode.CREATE_AND_UPDATE
        val callerIsOwner = user.role == KazitaRole.OWNER || user.role == KazitaRole.SUPERUSER
        val storeProducts = _products.value.filter { it.storeId == store.id }
        val preview = evaluateProductImportPreview(
            sheet = firstSheet,
            columnMapping = mapping,
            mode = mode,
            existingProducts = storeProducts,
            callerIsOwner = callerIsOwner
        )
        val defaultSelected = preview.rows
            .filter { it.defaultSelected }
            .map { it.rowNumber }
            .toSet()
        _productImportState.value = ProductImportSessionState.Ready(
            workbook = workbook,
            selectedSheetIndex = 0,
            columnMapping = mapping,
            mode = mode,
            preview = preview,
            selectedRowNumbers = defaultSelected
        )
        return true
    }

    fun selectProductImportSheet(sheetIndex: Int) {
        val ready = _productImportState.value as? ProductImportSessionState.Ready ?: return
        val user = _sessionUser.value ?: return
        val storeId = user.activeStoreId
        val safeIdx = sheetIndex.coerceIn(0, ready.workbook.sheets.lastIndex)
        if (safeIdx == ready.selectedSheetIndex) return
        val sheet = ready.workbook.sheets[safeIdx]
        val mapping = autoMapImportColumns(sheet.headers)
        val callerIsOwner = user.role == KazitaRole.OWNER || user.role == KazitaRole.SUPERUSER
        val preview = evaluateProductImportPreview(
            sheet = sheet,
            columnMapping = mapping,
            mode = ready.mode,
            existingProducts = _products.value.filter { it.storeId == storeId },
            callerIsOwner = callerIsOwner
        )
        _productImportState.value = ready.copy(
            selectedSheetIndex = safeIdx,
            columnMapping = mapping,
            preview = preview,
            selectedRowNumbers = preview.rows.filter { it.defaultSelected }.map { it.rowNumber }.toSet()
        )
    }

    fun remapProductImportColumn(columnIndex: Int, newField: ProductImportField) {
        val ready = _productImportState.value as? ProductImportSessionState.Ready ?: return
        val user = _sessionUser.value ?: return
        val storeId = user.activeStoreId
        val updatedMap = ready.columnMapping.toMutableMap()
        if (newField != ProductImportField.IGNORE) {
            updatedMap.entries.filter { it.key != columnIndex && it.value == newField }.forEach {
                updatedMap[it.key] = ProductImportField.IGNORE
            }
        }
        updatedMap[columnIndex] = newField
        val callerIsOwner = user.role == KazitaRole.OWNER || user.role == KazitaRole.SUPERUSER
        val preview = evaluateProductImportPreview(
            sheet = ready.currentSheet,
            columnMapping = updatedMap,
            mode = ready.mode,
            existingProducts = _products.value.filter { it.storeId == storeId },
            callerIsOwner = callerIsOwner
        )
        _productImportState.value = ready.copy(
            columnMapping = updatedMap,
            preview = preview,
            selectedRowNumbers = preview.rows.filter { it.defaultSelected }.map { it.rowNumber }.toSet()
        )
    }

    fun setProductImportMode(mode: ProductImportMode) {
        val ready = _productImportState.value as? ProductImportSessionState.Ready ?: return
        val user = _sessionUser.value ?: return
        val storeId = user.activeStoreId
        if (ready.mode == mode) return
        val callerIsOwner = user.role == KazitaRole.OWNER || user.role == KazitaRole.SUPERUSER
        val preview = evaluateProductImportPreview(
            sheet = ready.currentSheet,
            columnMapping = ready.columnMapping,
            mode = mode,
            existingProducts = _products.value.filter { it.storeId == storeId },
            callerIsOwner = callerIsOwner
        )
        _productImportState.value = ready.copy(
            mode = mode,
            preview = preview,
            selectedRowNumbers = preview.rows.filter { it.defaultSelected }.map { it.rowNumber }.toSet()
        )
    }

    fun toggleProductImportRowSelection(rowNumber: Int) {
        val ready = _productImportState.value as? ProductImportSessionState.Ready ?: return
        val row = ready.preview.rows.firstOrNull { it.rowNumber == rowNumber } ?: return
        if (row.severity == ImportRowSeverity.ERROR || row.action == ImportRowAction.SKIP) return
        val next = ready.selectedRowNumbers.toMutableSet()
        if (rowNumber in next) next.remove(rowNumber) else next.add(rowNumber)
        _productImportState.value = ready.copy(selectedRowNumbers = next)
    }

    fun setAllActionableImportRowsSelected(selected: Boolean) {
        val ready = _productImportState.value as? ProductImportSessionState.Ready ?: return
        val next = if (selected) {
            ready.preview.rows
                .filter { it.severity != ImportRowSeverity.ERROR && it.action != ImportRowAction.SKIP }
                .map { it.rowNumber }
                .toSet()
        } else {
            emptySet()
        }
        _productImportState.value = ready.copy(selectedRowNumbers = next)
    }

    fun executeProductImport(): Boolean {
        val ready = _productImportState.value as? ProductImportSessionState.Ready ?: return false
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños, administradores o superusuarios pueden importar productos."
            return false
        }
        val callerIsOwner = user.role == KazitaRole.OWNER || user.role == KazitaRole.SUPERUSER
        val storeProductsById = _products.value
            .filter { it.storeId == store.id }
            .associateBy { it.id }

        val importId = "imp_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val selectedActionableRows = ready.preview.rows.filter { row ->
            row.rowNumber in ready.selectedRowNumbers &&
                row.severity != ImportRowSeverity.ERROR &&
                (row.action == ImportRowAction.CREATE || row.action == ImportRowAction.UPDATE)
        }
        if (selectedActionableRows.isEmpty()) {
            _actionFeedback.value = "No hay filas válidas seleccionadas para importar."
            return false
        }

        // Group rows by normalized product name so variant rows collapse into 1 parent product with variants
        val rowsByNormName = linkedMapOf<String, MutableList<ProductImportRowPreview>>()
        selectedActionableRows.forEach { row ->
            val normName = normalizeProductLookupKey(row.parsed.name)
            rowsByNormName.getOrPut(normName) { mutableListOf() }.add(row)
        }

        val coalescedByNormName = linkedMapOf<String, ProductImportPreparedItem>()
        val nowMs = System.currentTimeMillis()
        rowsByNormName.forEach { (normName, groupRows) ->
            val firstRow = groupRows.first()
            val lastRow = groupRows.last()
            val existing = firstRow.matchedProductId?.let { storeProductsById[it] }
            val isTrulyNew = existing == null
            val resolvedId = existing?.id
                ?: "prod_${UUID.randomUUID().toString().replace("-", "").take(12)}"

            val hasVariantRows = groupRows.any {
                it.parsed.size.isNotBlank() || it.parsed.color.isNotBlank() || it.parsed.variantLabel.isNotBlank()
            }

            if (!hasVariantRows) {
                val row = lastRow
                val resolvedCommission = existing?.commission ?: SellerCommission()
                val cleanUnitCost = row.parsed.unitCost.coerceAtLeast(0.0)
                val cleanStock = row.parsed.stock.coerceAtLeast(0)
                val cleanMinStock = row.parsed.minStock.coerceAtLeast(0)
                val resolvedProfit = KazitaProduct(
                    unitCost = cleanUnitCost,
                    commission = resolvedCommission,
                    fixedSellerProfit = existing?.fixedSellerProfit ?: 0.0
                ).effectiveSellerProfitPerUnit()
                val targetAllowPreOrder = if (callerIsOwner) {
                    row.parsed.allowPreOrderWithoutStock
                } else {
                    existing?.allowPreOrderWithoutStock ?: false
                }
                val mergedProduct = if (isTrulyNew) {
                    KazitaProduct(
                        id = resolvedId,
                        storeId = store.id,
                        name = row.parsed.name.trim().take(80),
                        category = row.parsed.category.trim().take(40).ifBlank { "General" },
                        photoUrl = row.parsed.photoUrl.trim().take(600),
                        detectedColors = emptyList(),
                        stock = cleanStock,
                        minStock = cleanMinStock,
                        salePrice = row.parsed.salePrice.coerceAtLeast(0.0),
                        unitCost = cleanUnitCost,
                        fixedSellerProfit = resolvedProfit,
                        visible = row.parsed.visible,
                        allowPreOrderWithoutStock = targetAllowPreOrder,
                        preOrderDepositAmount = 0.0,
                        lowStockAlertSent = false,
                        active = true,
                        updatedAtMs = nowMs,
                        inStock = cleanStock > 0,
                        commission = resolvedCommission,
                        offer = null,
                        importId = importId
                    )
                } else if (ready.mode == ProductImportMode.UPDATE_STOCK_AND_PRICES) {
                    existing.copy(
                        stock = cleanStock,
                        inStock = cleanStock > 0,
                        salePrice = row.parsed.salePrice.coerceAtLeast(0.0),
                        unitCost = cleanUnitCost,
                        fixedSellerProfit = resolvedProfit,
                        lowStockAlertSent = if (cleanStock > existing.minStock) false else existing.lowStockAlertSent,
                        updatedAtMs = nowMs
                    )
                } else {
                    existing.copy(
                        name = row.parsed.name.trim().take(80),
                        category = row.parsed.category.trim().take(40).ifBlank { existing.category.ifBlank { "General" } },
                        photoUrl = row.parsed.photoUrl.trim().take(600).ifBlank { existing.photoUrl },
                        stock = cleanStock,
                        inStock = cleanStock > 0,
                        minStock = cleanMinStock,
                        salePrice = row.parsed.salePrice.coerceAtLeast(0.0),
                        unitCost = cleanUnitCost,
                        fixedSellerProfit = resolvedProfit,
                        visible = row.parsed.visible,
                        allowPreOrderWithoutStock = targetAllowPreOrder,
                        lowStockAlertSent = if (cleanStock > cleanMinStock) false else existing.lowStockAlertSent,
                        updatedAtMs = nowMs
                    )
                }
                coalescedByNormName[normName] = ProductImportPreparedItem(
                    rowNumber = row.rowNumber,
                    product = mergedProduct,
                    isNew = isTrulyNew,
                    updateStockAndPricesOnly = !isTrulyNew && ready.mode == ProductImportMode.UPDATE_STOCK_AND_PRICES
                )
            } else {
                val basePrice = groupRows.firstOrNull { it.parsed.salePrice > 0.0 }?.parsed?.salePrice
                    ?: existing?.salePrice ?: 0.0
                val baseCost = groupRows.firstOrNull { it.parsed.unitCost > 0.0 }?.parsed?.unitCost
                    ?: existing?.unitCost ?: 0.0
                val baseMinStock = firstRow.parsed.minStock.coerceAtLeast(0)
                val basePhotoUrl = groupRows.firstOrNull { it.parsed.photoUrl.isNotBlank() }?.parsed?.photoUrl
                    ?: existing?.photoUrl.orEmpty()
                val baseCategory = firstRow.parsed.category.trim().take(40).ifBlank { existing?.category?.ifBlank { "General" } ?: "General" }
                val targetAllowPreOrder = if (callerIsOwner) {
                    firstRow.parsed.allowPreOrderWithoutStock
                } else {
                    existing?.allowPreOrderWithoutStock ?: false
                }
                val resolvedCommission = existing?.commission ?: SellerCommission()
                val resolvedProfit = KazitaProduct(
                    unitCost = baseCost.coerceAtLeast(0.0),
                    commission = resolvedCommission,
                    fixedSellerProfit = existing?.fixedSellerProfit ?: 0.0
                ).effectiveSellerProfitPerUnit()

                val sizeValues = mutableListOf<String>()
                val colorValues = mutableListOf<String>()
                val variantValues = mutableListOf<String>()
                val existingVariantsByKey = _variantsByProductId.value[resolvedId].orEmpty()
                    .filter { !it.deleted }
                    .associateBy { ProductVariantMath.attrComboKey(it.attrs) }
                    .toMutableMap()

                groupRows.forEach { r ->
                    val sz = r.parsed.size.trim().take(MAX_VARIANT_VALUE_CHARS)
                    val cl = r.parsed.color.trim().take(MAX_VARIANT_VALUE_CHARS)
                    val vr = r.parsed.variantLabel.trim().take(MAX_VARIANT_VALUE_CHARS)
                    if (sz.isNotEmpty() && sizeValues.none { it.equals(sz, ignoreCase = true) }) sizeValues += sz
                    if (cl.isNotEmpty() && colorValues.none { it.equals(cl, ignoreCase = true) }) colorValues += cl
                    if (vr.isNotEmpty() && variantValues.none { it.equals(vr, ignoreCase = true) }) variantValues += vr
                }

                val rawAttrDefs = buildList {
                    if (sizeValues.isNotEmpty()) add(VariantAttributeDef("Talle", sizeValues))
                    if (colorValues.isNotEmpty()) add(VariantAttributeDef("Color", colorValues))
                    if (variantValues.isNotEmpty()) add(VariantAttributeDef("Variante", variantValues))
                }
                val cleanAttrDefs = ProductVariantMath.sanitizeAttributes(rawAttrDefs)
                val attrOrder = cleanAttrDefs.map { it.name }

                val builtVariantsByKey = linkedMapOf<String, ProductVariant>()
                existingVariantsByKey.forEach { (k, v) -> builtVariantsByKey[k] = v }

                groupRows.forEach { r ->
                    val attrs = linkedMapOf<String, String>()
                    r.parsed.size.trim().take(MAX_VARIANT_VALUE_CHARS).takeIf { it.isNotEmpty() }?.let { attrs["Talle"] = it }
                    r.parsed.color.trim().take(MAX_VARIANT_VALUE_CHARS).takeIf { it.isNotEmpty() }?.let { attrs["Color"] = it }
                    r.parsed.variantLabel.trim().take(MAX_VARIANT_VALUE_CHARS).takeIf { it.isNotEmpty() }?.let { attrs["Variante"] = it }
                    if (attrs.isEmpty()) return@forEach

                    val comboKey = ProductVariantMath.attrComboKey(attrs)
                    val prevVar = builtVariantsByKey[comboKey]
                    val vid = prevVar?.id?.takeIf { it.isNotBlank() }
                        ?: ProductVariantMath.normalizeVariantId(attrs, attrOrder)
                    val priceOverride = r.parsed.salePrice.takeIf { it > 0.0 && kotlin.math.abs(it - basePrice) > 0.01 }
                    val costOverride = r.parsed.unitCost.takeIf { it > 0.0 && kotlin.math.abs(it - baseCost) > 0.01 }
                        ?: prevVar?.unitCostOverride
                    val vPhoto = r.parsed.photoUrl.trim().take(600).ifBlank { prevVar?.photoUrl.orEmpty() }
                    builtVariantsByKey[comboKey] = ProductVariant(
                        id = vid,
                        storeId = store.id,
                        productId = resolvedId,
                        attrs = attrs,
                        label = ProductVariantMath.formatVariantLabel(attrs, attrOrder),
                        stock = r.parsed.stock.coerceAtLeast(0),
                        minStock = r.parsed.minStock.takeIf { it != baseMinStock } ?: prevVar?.minStock,
                        visible = r.parsed.visible,
                        priceOverride = priceOverride,
                        photoUrl = vPhoto,
                        unitCostOverride = costOverride,
                        hasPrivateCostOverride = costOverride != null,
                        updatedAtMs = nowMs,
                        deleted = false
                    )
                }

                val mergedVariants = builtVariantsByKey.values.toList().take(MAX_PRODUCT_VARIANTS)
                val totalVariantStock = ProductVariantMath.computeTotalStock(mergedVariants)
                val mergedProduct = if (isTrulyNew) {
                    KazitaProduct(
                        id = resolvedId,
                        storeId = store.id,
                        name = firstRow.parsed.name.trim().take(80),
                        category = baseCategory,
                        photoUrl = basePhotoUrl.trim().take(600),
                        detectedColors = emptyList(),
                        stock = totalVariantStock,
                        minStock = baseMinStock,
                        salePrice = basePrice.coerceAtLeast(0.0),
                        unitCost = baseCost.coerceAtLeast(0.0),
                        fixedSellerProfit = resolvedProfit,
                        visible = groupRows.any { it.parsed.visible },
                        allowPreOrderWithoutStock = targetAllowPreOrder,
                        preOrderDepositAmount = 0.0,
                        lowStockAlertSent = false,
                        active = true,
                        updatedAtMs = nowMs,
                        inStock = totalVariantStock > 0,
                        commission = resolvedCommission,
                        offer = null,
                        importId = importId,
                        hasVariants = mergedVariants.isNotEmpty(),
                        variantAttributes = cleanAttrDefs,
                        variantCount = mergedVariants.size
                    )
                } else if (ready.mode == ProductImportMode.UPDATE_STOCK_AND_PRICES) {
                    existing.copy(
                        stock = totalVariantStock,
                        inStock = totalVariantStock > 0,
                        salePrice = basePrice.coerceAtLeast(0.0),
                        unitCost = baseCost.coerceAtLeast(0.0),
                        fixedSellerProfit = resolvedProfit,
                        lowStockAlertSent = if (totalVariantStock > existing.minStock) false else existing.lowStockAlertSent,
                        updatedAtMs = nowMs,
                        hasVariants = mergedVariants.isNotEmpty(),
                        variantAttributes = cleanAttrDefs,
                        variantCount = mergedVariants.size
                    )
                } else {
                    existing.copy(
                        name = firstRow.parsed.name.trim().take(80),
                        category = baseCategory,
                        photoUrl = basePhotoUrl.trim().take(600).ifBlank { existing.photoUrl },
                        stock = totalVariantStock,
                        inStock = totalVariantStock > 0,
                        minStock = baseMinStock,
                        salePrice = basePrice.coerceAtLeast(0.0),
                        unitCost = baseCost.coerceAtLeast(0.0),
                        fixedSellerProfit = resolvedProfit,
                        visible = groupRows.any { it.parsed.visible },
                        allowPreOrderWithoutStock = targetAllowPreOrder,
                        lowStockAlertSent = if (totalVariantStock > baseMinStock) false else existing.lowStockAlertSent,
                        updatedAtMs = nowMs,
                        hasVariants = mergedVariants.isNotEmpty(),
                        variantAttributes = cleanAttrDefs,
                        variantCount = mergedVariants.size
                    )
                }
                coalescedByNormName[normName] = ProductImportPreparedItem(
                    rowNumber = firstRow.rowNumber,
                    product = mergedProduct,
                    isNew = isTrulyNew,
                    updateStockAndPricesOnly = !isTrulyNew && ready.mode == ProductImportMode.UPDATE_STOCK_AND_PRICES,
                    variantAttributes = cleanAttrDefs,
                    variants = mergedVariants
                )
            }
        }

        val preparedItems = coalescedByNormName.values.toList()
        val chunks = buildProductImportChunks(preparedItems)
        if (chunks.isEmpty()) {
            _actionFeedback.value = "No se generaron elementos para importar."
            return false
        }

        val errorRows = ready.preview.rows.filter { it.severity == ImportRowSeverity.ERROR }
        val skippedCount = ready.preview.rows.count {
            it.severity != ImportRowSeverity.ERROR && it.rowNumber !in ready.selectedRowNumbers
        }

        return runProductImportChunks(
            storeId = store.id,
            isCloudAuthenticated = user.isCloudAuthenticated,
            actorEmail = user.email,
            importId = importId,
            totalPlannedCount = preparedItems.size,
            completedSoFarCount = 0,
            totalBatches = chunks.size,
            pendingChunks = chunks,
            accumulatedCreatedIds = emptyList(),
            accumulatedCreatedCount = 0,
            accumulatedUpdatedCount = 0,
            skippedCount = skippedCount,
            errorRows = errorRows,
            headers = ready.currentSheet.headers
        )
    }

    fun resumeProductImport(): Boolean {
        val paused = _productImportState.value as? ProductImportSessionState.PausedWithError ?: return false
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) return false
        return runProductImportChunks(
            storeId = store.id,
            isCloudAuthenticated = user.isCloudAuthenticated,
            actorEmail = user.email,
            importId = paused.importId,
            totalPlannedCount = paused.totalCount,
            completedSoFarCount = paused.completedCount,
            totalBatches = paused.totalBatches,
            pendingChunks = paused.pendingChunks,
            accumulatedCreatedIds = paused.accumulatedCreatedIds,
            accumulatedCreatedCount = paused.accumulatedCreatedCount,
            accumulatedUpdatedCount = paused.accumulatedUpdatedCount,
            skippedCount = paused.skippedCount,
            errorRows = paused.errorRows,
            headers = paused.headers
        )
    }

    private fun runProductImportChunks(
        storeId: String,
        isCloudAuthenticated: Boolean,
        actorEmail: String,
        importId: String,
        totalPlannedCount: Int,
        completedSoFarCount: Int,
        totalBatches: Int,
        pendingChunks: List<ProductImportChunk>,
        accumulatedCreatedIds: List<String>,
        accumulatedCreatedCount: Int,
        accumulatedUpdatedCount: Int,
        skippedCount: Int,
        errorRows: List<ProductImportRowPreview>,
        headers: List<String>
    ): Boolean {
        _productImportState.value = ProductImportSessionState.Running(
            processedCount = completedSoFarCount,
            totalCount = totalPlannedCount,
            currentBatch = pendingChunks.firstOrNull()?.chunkIndex ?: 0,
            totalBatches = totalBatches
        )

        fun applyCommittedChunkLocally(chunk: ProductImportChunk) {
            val byId = _products.value.associateBy { it.id }.toMutableMap()
            val nextVariantsMap = _variantsByProductId.value.toMutableMap()
            chunk.items.forEach { item ->
                val prev = byId[item.product.id]
                if (!item.isNew && prev != null && detectProductRestockCrossing(prev.stock, item.product.stock)) {
                    checkAndTriggerRestockWaitlistAlert(storeId, item.product.id, item.product.name, prev.stock, item.product.stock)
                }
                byId[item.product.id] = item.product
                if (item.variants.isNotEmpty()) {
                    nextVariantsMap[item.product.id] = item.variants.sortedBy { it.label.lowercase(Locale.ROOT) }
                }
            }
            val orderedNew = chunk.items.filter { it.isNew }.map { it.product }
            val existingIds = _products.value.map { it.id }.toSet()
            val updatedExisting = _products.value.map { byId[it.id] ?: it }
            val brandNewToPrepend = orderedNew.filter { it.id !in existingIds }.reversed()
            _products.value = brandNewToPrepend + updatedExisting
            _variantsByProductId.value = nextVariantsMap
            persistLocal()
        }

        fun finalizeSuccess(
            createdIds: List<String>,
            createdCount: Int,
            updatedCount: Int
        ) {
            val now = System.currentTimeMillis()
            val undoRecord = if (createdIds.isNotEmpty()) {
                ProductImportUndoRecord(
                    importId = importId,
                    storeId = storeId,
                    createdProductIds = createdIds.distinct(),
                    createdAtMs = now,
                    expiresAtMs = now + IMPORT_UNDO_WINDOW_MS,
                    createdCount = createdCount
                ).also {
                    localStore.saveProductImportUndoRecord(it)
                    _importUndoRefreshTick.value += 1
                }
            } else null

            val storeProducts = _products.value.filter { it.storeId == storeId }
            val snapshot = _publishedCatalogSnapshot.value?.takeIf { it.storeId == storeId }
            val unpublishedCount = countUnpublishedCatalogChanges(storeProducts, snapshot, now)

            emitStoreAudit(
                storeId,
                "PRODUCTS_BULK_IMPORTED",
                importId,
                "Importación ($importId): $createdCount creados, $updatedCount actualizados, $skippedCount omitidos por $actorEmail."
            )

            _productImportState.value = ProductImportSessionState.Completed(
                result = ProductImportExecutionResult(
                    importId = importId,
                    createdCount = createdCount,
                    updatedCount = updatedCount,
                    skippedCount = skippedCount,
                    errorRows = errorRows,
                    createdProductIds = createdIds.distinct(),
                    unpublishedHintCount = unpublishedCount,
                    undoRecord = undoRecord
                ),
                headers = headers
            )
            _actionFeedback.value = "Importación lista: $createdCount creados y $updatedCount actualizados."
        }

        viewModelScope.launch {
            var runningCompletedCount = completedSoFarCount
            val createdIdsMutable = accumulatedCreatedIds.toMutableList()
            var createdCount = accumulatedCreatedCount
            var updatedCount = accumulatedUpdatedCount

            for ((offset, chunk) in pendingChunks.withIndex()) {
                _productImportState.value = ProductImportSessionState.Running(
                    processedCount = runningCompletedCount,
                    totalCount = totalPlannedCount,
                    currentBatch = chunk.chunkIndex + 1,
                    totalBatches = totalBatches
                )

                if (isCloudAuthenticated) {
                    val res = cloudRepo.importProductsChunkBatch(storeId, chunk)
                    if (res.isFailure) {
                        val errMsg = res.exceptionOrNull()?.message
                            ?: "Error al guardar el lote ${chunk.chunkIndex + 1}/$totalBatches en Firestore."
                        if (createdIdsMutable.isNotEmpty()) {
                            val now = System.currentTimeMillis()
                            localStore.saveProductImportUndoRecord(
                                ProductImportUndoRecord(
                                    importId = importId,
                                    storeId = storeId,
                                    createdProductIds = createdIdsMutable.distinct(),
                                    createdAtMs = now,
                                    expiresAtMs = now + IMPORT_UNDO_WINDOW_MS,
                                    createdCount = createdCount
                                )
                            )
                            _importUndoRefreshTick.value += 1
                        }
                        _productImportState.value = ProductImportSessionState.PausedWithError(
                            errorMessage = errMsg,
                            failedBatchIndex = chunk.chunkIndex,
                            totalBatches = totalBatches,
                            completedCount = runningCompletedCount,
                            totalCount = totalPlannedCount,
                            pendingChunks = pendingChunks.drop(offset),
                            accumulatedCreatedIds = createdIdsMutable.toList(),
                            accumulatedCreatedCount = createdCount,
                            accumulatedUpdatedCount = updatedCount,
                            skippedCount = skippedCount,
                            errorRows = errorRows,
                            headers = headers,
                            importId = importId
                        )
                        _actionFeedback.value = errMsg
                        return@launch
                    }
                }

                applyCommittedChunkLocally(chunk)
                runningCompletedCount += chunk.items.size
                chunk.items.forEach { item ->
                    if (item.isNew) {
                        createdCount++
                        createdIdsMutable += item.product.id
                    } else {
                        updatedCount++
                    }
                }
            }

            finalizeSuccess(
                createdIds = createdIdsMutable.toList(),
                createdCount = createdCount,
                updatedCount = updatedCount
            )
        }
        return true
    }

    fun undoLastProductImport(): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños, administradores o superusuarios pueden deshacer importaciones."
            return false
        }
        val undoRecord = localStore.loadProductImportUndoRecord(store.id) ?: run {
            _importUndoRefreshTick.value += 1
            _actionFeedback.value = "No hay una importación reciente dentro de las últimas 24 hs para deshacer."
            return false
        }
        if (_isUndoingProductImport.value) return false
        _isUndoingProductImport.value = true

        viewModelScope.launch {
            try {
                val candidateSet = undoRecord.createdProductIds.toSet()
                val localUsedIds = mutableSetOf<String>()
                _sales.value.filter { it.storeId == store.id }.forEach { sale ->
                    sale.resolvedLineItems().forEach { line ->
                        if (line.productId.isNotBlank() && line.productId in candidateSet) {
                            localUsedIds += line.productId
                        }
                    }
                }
                _preOrders.value.filter { it.storeId == store.id }.forEach { po ->
                    if (po.productId.isNotBlank() && po.productId in candidateSet) {
                        localUsedIds += po.productId
                    }
                }
                _failedOfflineSales.value.filter { it.storeId == store.id }.forEach { off ->
                    off.lines.forEach { line ->
                        if (line.productId.isNotBlank() && line.productId in candidateSet) {
                            localUsedIds += line.productId
                        }
                    }
                }

                val cloudUsedIds = if (user.isCloudAuthenticated) {
                    val cloudCheck = cloudRepo.findProductIdsUsedInCloudSalesOrPreOrders(store.id, candidateSet)
                    if (cloudCheck.isFailure) {
                        _actionFeedback.value = cloudCheck.exceptionOrNull()?.message
                            ?: "No se pudo verificar si los productos tienen ventas antes de deshacer."
                        return@launch
                    }
                    cloudCheck.getOrThrow()
                } else emptySet()

                val allUsedIds = localUsedIds + cloudUsedIds
                val deletableIds = undoRecord.createdProductIds.filter { it !in allUsedIds }
                val protectedCount = undoRecord.createdProductIds.size - deletableIds.size

                if (deletableIds.isEmpty()) {
                    localStore.clearProductImportUndoRecord(store.id)
                    _importUndoRefreshTick.value += 1
                    _actionFeedback.value = "No se eliminó ningún producto porque todos ya tienen ventas o encargos registrados."
                    return@launch
                }

                val trashActor = user.email.trim().lowercase()
                val trashNow = System.currentTimeMillis()
                if (user.isCloudAuthenticated) {
                    val delRes = cloudRepo.deleteProductsBatchInChunks(store.id, deletableIds, deletedBy = trashActor, deletedAtMs = trashNow)
                    if (delRes.isFailure) {
                        _actionFeedback.value = delRes.exceptionOrNull()?.message
                            ?: "Falló al mover productos importados a la papelera."
                        return@launch
                    }
                }

                val deletableSet = deletableIds.toSet()
                _products.value = _products.value.map { prod ->
                    if (prod.storeId == store.id && prod.id in deletableSet) {
                        prod.copy(deleted = true, deletedAtMs = trashNow, deletedBy = trashActor, updatedAtMs = trashNow)
                    } else prod
                }
                persistLocal()
                localStore.clearProductImportUndoRecord(store.id)
                _importUndoRefreshTick.value += 1

                if (_productImportState.value is ProductImportSessionState.Completed) {
                    _productImportState.value = ProductImportSessionState.Idle
                }

                emitStoreAudit(
                    store.id,
                    "PRODUCTS_IMPORT_UNDONE",
                    undoRecord.importId,
                    "Importación deshecha (${undoRecord.importId}): ${deletableIds.size} movidos a la papelera, $protectedCount conservados por ventas/encargos."
                )

                _actionFeedback.value = if (protectedCount > 0) {
                    "Se movieron ${deletableIds.size} productos a la papelera. $protectedCount se conservaron porque ya tenían ventas o encargos."
                } else {
                    "Importación deshecha: ${deletableIds.size} productos movidos a la papelera."
                }
            } finally {
                _isUndoingProductImport.value = false
            }
        }
        return true
    }

    // ==================== SUPERUSUARIO PRO (PARTES A-E) ====================

    fun snoozeSuperuserAlert(alertId: String, days: Int) {
        val safeDays = days.coerceIn(1, 30)
        val untilMs = System.currentTimeMillis() + safeDays.toLong() * MILLIS_PER_DAY
        _snoozedAlertsUntilMs.value = localStore.saveSuperuserAlertSnooze(alertId, untilMs)
        _actionFeedback.value = "Alerta pospuesta por $safeDays ${if (safeDays == 1) "día" else "días"}."
    }

    fun toggleShowHealthMonetaryAmounts(show: Boolean) {
        _showHealthMonetaryAmounts.value = show
    }

    fun refreshStoreStatsSummary(storeId: String) {
        if (storeId.isBlank()) return
        val user = _sessionUser.value ?: return
        if (!user.isCloudAuthenticated) {
            _actionFeedback.value = "Salud actualizada (modo local)."
            return
        }
        viewModelScope.launch {
            _isRefreshingStoreStats.value = true
            try {
                val res = cloudRepo.fetchStoreStatsSummary(storeId)
                if (res.isSuccess) {
                    val fetched = res.getOrNull() ?: StoreStatsSummary(
                        storeId = storeId,
                        fetchedAtMs = System.currentTimeMillis()
                    )
                    val nextMap = _storeStatsByStore.value + (storeId to fetched)
                    _storeStatsByStore.value = nextMap
                    localStore.saveSuperuserStoreStatsMap(nextMap)
                    val staleKeys = fetched.staleDayKeys(STORE_STATS_RETENTION_DAYS)
                    if (staleKeys.isNotEmpty() && (user.role == KazitaRole.SUPERUSER || user.role.isStoreManager)) {
                        val pruneRes = cloudRepo.pruneStaleStoreStatsDays(storeId, staleKeys)
                        if (pruneRes.isSuccess) {
                            val pruned = fetched.copy(days = fetched.days - staleKeys.toSet())
                            val cleanedMap = _storeStatsByStore.value + (storeId to pruned)
                            _storeStatsByStore.value = cleanedMap
                            localStore.saveSuperuserStoreStatsMap(cleanedMap)
                        }
                    }
                } else {
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "No se pudo consultar la salud de la tienda."
                }
            } finally {
                _isRefreshingStoreStats.value = false
            }
        }
    }

    fun refreshAllStoreStatsSummaries(targetStoreIds: List<String>? = null) {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER) return
        val ids = (targetStoreIds ?: _stores.value.filter { it.active }.map { it.id })
            .distinct()
            .take(50)
        if (ids.isEmpty()) return
        if (!user.isCloudAuthenticated) {
            _actionFeedback.value = "Métricas actualizadas en modo local."
            return
        }
        viewModelScope.launch {
            _isRefreshingStoreStats.value = true
            try {
                val updatedMap = _storeStatsByStore.value.toMutableMap()
                var loadedCount = 0
                for (id in ids) {
                    val res = cloudRepo.fetchStoreStatsSummary(id)
                    if (res.isSuccess) {
                        val stats = res.getOrNull() ?: StoreStatsSummary(
                            storeId = id,
                            fetchedAtMs = System.currentTimeMillis()
                        )
                        updatedMap[id] = stats
                        loadedCount++
                    }
                }
                _storeStatsByStore.value = updatedMap
                localStore.saveSuperuserStoreStatsMap(updatedMap)
                _actionFeedback.value = "Salud actualizada en $loadedCount de ${ids.size} tiendas."
            } finally {
                _isRefreshingStoreStats.value = false
            }
        }
    }

    fun saveStoreNote(note: SuperuserStoreNote) {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) {
            _actionFeedback.value = "Solo el superusuario puede guardar notas internas."
            return
        }
        if (note.storeId.isBlank()) return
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
        val prevMap = _storeNotesByStore.value
        val nextMap = prevMap + (clean.storeId to clean)
        _storeNotesByStore.value = nextMap
        localStore.saveSuperuserStoreNotesMap(nextMap)
        _actionFeedback.value = "Nota de tienda guardada."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.savePlatformStoreNote(clean)
                if (res.isFailure) {
                    _storeNotesByStore.value = prevMap
                    localStore.saveSuperuserStoreNotesMap(prevMap)
                    _actionFeedback.value = res.exceptionOrNull()?.message
                        ?: "Error al guardar nota en Firestore."
                }
            }
        }
    }

    fun saveStorePlans(plans: List<StorePlanTemplate>) {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) return
        val sanitized = plans.take(10).mapIndexed { idx, p ->
            p.copy(
                id = p.id.trim().ifBlank { "plan_${idx + 1}" }.take(40),
                name = p.name.trim().ifBlank { "Plan ${idx + 1}" }.take(40),
                maxOwners = p.maxOwners.coerceIn(1, 20),
                maxAdmins = p.maxAdmins.coerceIn(0, 50),
                maxSellers = p.maxSellers.coerceIn(0, 150),
                durationDays = p.durationDays.coerceIn(1, 3650)
            )
        }
        val prev = _storePlans.value
        _storePlans.value = sanitized
        localStore.saveSuperuserPlans(sanitized)
        emitPlatformAudit("PLANS_UPDATED", "plans", "Planes actualizados (${sanitized.size}).")
        _actionFeedback.value = "Planes guardados."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveAppPlans(sanitized)
                if (res.isFailure) {
                    _storePlans.value = prev
                    localStore.saveSuperuserPlans(prev)
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error guardando app_config/plans."
                }
            }
        }
    }

    fun saveMessageTemplates(config: SuperuserMessageTemplatesConfig) {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) return
        val prev = _messageTemplates.value
        val clean = config.copy(updatedAtMs = System.currentTimeMillis())
        _messageTemplates.value = clean
        localStore.saveSuperuserMessageTemplates(clean)
        emitPlatformAudit("MESSAGE_TEMPLATES_UPDATED", "message_templates", "Plantillas de WhatsApp actualizadas.")
        _actionFeedback.value = "Plantillas de mensajes guardadas."

        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveMessageTemplates(clean)
                if (res.isFailure) {
                    _messageTemplates.value = prev
                    localStore.saveSuperuserMessageTemplates(prev)
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error guardando app_config/message_templates."
                }
            }
        }
    }

    fun resetMessageTemplatesToDefault() {
        saveMessageTemplates(SuperuserMessageTemplatesConfig.defaults())
    }

    fun saveIssuerConfig(name: String, contact: String) {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) return
        val prev = _issuerConfig.value
        val clean = IssuerConfig(
            name = name.trim().ifBlank { "Kazita" }.take(120),
            contact = contact.trim().take(200),
            updatedAtMs = System.currentTimeMillis()
        )
        _issuerConfig.value = clean
        localStore.saveIssuerConfig(clean)
        _actionFeedback.value = "Datos del emisor guardados."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.saveIssuerConfig(clean)
                if (res.isFailure) {
                    _issuerConfig.value = prev
                    localStore.saveIssuerConfig(prev)
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error guardando datos del emisor."
                }
            }
        }
    }

    fun savePaymentInfoConfig(config: PaymentInfoConfig) {
        val user = _sessionUser.value
        if (user == null || user.role != KazitaRole.SUPERUSER) return
        val cleanLink = config.paymentLink.trim().take(500)
        if (cleanLink.isNotBlank() && !cleanLink.startsWith("https://")) {
            _actionFeedback.value = "El enlace de pago debe empezar con https://"
            return
        }
        val prev = _paymentInfoConfig.value
        val prevAlias = _publicContactPaymentAlias.value
        val prevLink = _publicContactPaymentLink.value
        val clean = PaymentInfoConfig(
            alias = config.alias.trim().take(120),
            cbuCvu = config.cbuCvu.trim().take(60),
            holderName = config.holderName.trim().take(120),
            bankName = config.bankName.trim().take(120),
            paymentLink = cleanLink,
            showOnBlockedScreen = config.showOnBlockedScreen,
            updatedAtMs = System.currentTimeMillis()
        )
        _paymentInfoConfig.value = clean
        _publicContactPaymentAlias.value = if (clean.showOnBlockedScreen) clean.alias else ""
        _publicContactPaymentLink.value = if (clean.showOnBlockedScreen) clean.paymentLink else ""
        localStore.savePaymentInfoConfig(clean)
        emitPlatformAudit("PAYMENT_INFO_UPDATED", "payment_info", "Datos de cobro actualizados.")
        _actionFeedback.value = "Datos de cobro guardados."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.savePaymentInfoConfig(
                    config = clean,
                    superuserWhatsappForContactSync = _superuserWhatsapp.value
                )
                if (res.isFailure) {
                    _paymentInfoConfig.value = prev
                    _publicContactPaymentAlias.value = prevAlias
                    _publicContactPaymentLink.value = prevLink
                    localStore.savePaymentInfoConfig(prev)
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "Error guardando datos de cobro."
                }
            }
        }
    }

    fun buildRenderedWhatsappMessageForStore(
        store: StoreSummary,
        templateKey: SuperuserMessageTemplateKey,
        customTemplateText: String? = null,
        customFecha: String = "",
        customMonto: String = ""
    ): String {
        val note = _storeNotesByStore.value[store.id]
        val payInfo = _paymentInfoConfig.value
        val templateText = customTemplateText ?: _messageTemplates.value.textFor(templateKey)
        val rawOwner = note?.contactName?.takeIf { it.isNotBlank() }
            ?: store.ownerName.takeIf { it.isNotBlank() }
            ?: store.ownerEmail.substringBefore("@")
        val firstName = extractAttendantFirstName(rawOwner, fallback = "equipo")
        val fechaStr = customFecha.trim().ifBlank {
            if (store.expiresAtMs > 0L) formatShortDate(store.expiresAtMs) else "pronto"
        }
        val montoStr = customMonto.trim().ifBlank {
            if (store.lastPaymentAmount > 0.0) formatCurrency(store.lastPaymentAmount) else "a confirmar"
        }
        return renderSuperuserMessageTemplate(
            templateText = templateText,
            dueno = firstName,
            tienda = store.name,
            fecha = fechaStr,
            monto = montoStr,
            enlace = KazitaSampleData.effectiveHostingBaseUrl(),
            codigo = store.effectiveStoreCode(),
            alias = payInfo.alias,
            cbu = payInfo.cbuCvu,
            titular = payInfo.holderName,
            linkpago = payInfo.paymentLink
        )
    }

    suspend fun resolveWhatsappPhoneForStore(store: StoreSummary): String {
        val fromNote = sanitizeWhatsappNumber(_storeNotesByStore.value[store.id]?.contactPhone.orEmpty())
        if (hasValidWhatsappNumber(fromNote)) return fromNote
        val fromLocalMember = _members.value
            .firstOrNull { it.storeId == store.id && it.role == StoreMemberRole.OWNER && hasValidWhatsappNumber(it.whatsappPhone) }
            ?.whatsappPhone.orEmpty()
        if (hasValidWhatsappNumber(fromLocalMember)) return sanitizeWhatsappNumber(fromLocalMember)
        if (_sessionUser.value?.isCloudAuthenticated == true) {
            return cloudRepo.fetchStoreOwnerWhatsapp(store.id, store.ownerEmail)
        }
        return ""
    }

    suspend fun resolveWhatsappUrlForStore(
        store: StoreSummary,
        templateKey: SuperuserMessageTemplateKey,
        customTemplateText: String? = null
    ): String {
        val phone = resolveWhatsappPhoneForStore(store)
        val message = buildRenderedWhatsappMessageForStore(store, templateKey, customTemplateText)
        return buildWhatsappUrlForMessage(phone, message)
    }

    fun clearBulkActionResult() {
        _bulkActionResult.value = null
    }

    fun bulkRenewStores(
        targetStores: List<StoreSummary>,
        addDays: Int,
        recordPayment: Boolean,
        amountPerStore: Double,
        note: String
    ) {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER || targetStores.isEmpty()) return
        val safeDays = addDays.coerceIn(1, 3650)
        if (!user.isCloudAuthenticated) {
            val nowMs = System.currentTimeMillis()
            val updatedById = targetStores.associate { s ->
                val newExp = calculateRenewalExpiresAtMs(s.expiresAtMs, safeDays, nowMs)
                s.id to s.copy(
                    active = true,
                    blockedReason = "",
                    blockedAtMs = 0L,
                    blockMessage = "",
                    expiresAtMs = newExp,
                    lastPaymentAtMs = if (recordPayment) nowMs else s.lastPaymentAtMs,
                    lastPaymentAmount = if (recordPayment) amountPerStore.coerceAtLeast(0.0) else s.lastPaymentAmount,
                    expiryNotice5dSentForMs = 0L,
                    expiryNotice3dSentForMs = 0L,
                    updatedAtMs = nowMs
                )
            }
            _stores.value = _stores.value.map { updatedById[it.id] ?: it }
            emitPlatformAudit("BULK_STORES_RENEWED", "BULK_${targetStores.size}", "Renovación masiva (+${safeDays}d) en ${targetStores.size} tiendas")
            persistLocal()
            _bulkActionResult.value = BulkStoreActionResultSummary("Renovar (+${safeDays} días)", targetStores.size, emptyList())
            return
        }
        viewModelScope.launch {
            _bulkActionInFlight.value = true
            try {
                val res = cloudRepo.executeBulkRenewStores(
                    stores = targetStores,
                    addDays = safeDays,
                    recordPayment = recordPayment,
                    paymentAmountPerStore = amountPerStore,
                    note = note
                ) { renewedPairs ->
                    val map = renewedPairs.associate { (s, exp) ->
                        s.id to s.copy(
                            active = true,
                            blockedReason = "",
                            blockedAtMs = 0L,
                            blockMessage = "",
                            expiresAtMs = exp,
                            lastPaymentAtMs = if (recordPayment) System.currentTimeMillis() else s.lastPaymentAtMs,
                            lastPaymentAmount = if (recordPayment) amountPerStore.coerceAtLeast(0.0) else s.lastPaymentAmount,
                            expiryNotice5dSentForMs = 0L,
                            expiryNotice3dSentForMs = 0L,
                            updatedAtMs = System.currentTimeMillis()
                        )
                    }
                    _stores.value = _stores.value.map { map[it.id] ?: it }
                    persistLocal()
                }
                _bulkActionResult.value = res
            } finally {
                _bulkActionInFlight.value = false
            }
        }
    }

    fun bulkSetStoresBlockedForPayment(
        targetStores: List<StoreSummary>,
        blockPayment: Boolean,
        blockMessage: String = ""
    ) {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER || targetStores.isEmpty()) return
        val label = if (blockPayment) "Bloquear por pago" else "Desbloquear"
        val auditType = if (blockPayment) "BULK_STORES_BLOCKED" else "BULK_STORES_UNBLOCKED"
        if (!user.isCloudAuthenticated) {
            val nowMs = System.currentTimeMillis()
            val ids = targetStores.map { it.id }.toSet()
            _stores.value = _stores.value.map { s ->
                if (s.id !in ids) s
                else if (blockPayment) s.copy(
                    active = false,
                    blockedReason = BLOCKED_REASON_PAYMENT,
                    blockedAtMs = nowMs,
                    blockMessage = blockMessage.trim().take(300),
                    updatedAtMs = nowMs
                ) else s.copy(
                    active = true,
                    blockedReason = "",
                    blockedAtMs = 0L,
                    blockMessage = "",
                    updatedAtMs = nowMs
                )
            }
            emitPlatformAudit(auditType, "BULK_${targetStores.size}", "$label en ${targetStores.size} tiendas")
            persistLocal()
            _bulkActionResult.value = BulkStoreActionResultSummary(label, targetStores.size, emptyList())
            return
        }
        viewModelScope.launch {
            _bulkActionInFlight.value = true
            try {
                val res = cloudRepo.executeBulkStoreStateChange(
                    stores = targetStores,
                    actionLabel = label,
                    auditActionType = auditType,
                    blockPayment = blockPayment,
                    blockMessage = blockMessage
                ) { updatedList ->
                    val map = updatedList.associateBy { it.id }
                    _stores.value = _stores.value.map { map[it.id] ?: it }
                    persistLocal()
                }
                _bulkActionResult.value = res
            } finally {
                _bulkActionInFlight.value = false
            }
        }
    }

    fun bulkArchiveStores(targetStores: List<StoreSummary>, archive: Boolean) {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER || targetStores.isEmpty()) return
        val label = if (archive) "Archivar" else "Restaurar"
        val auditType = if (archive) "BULK_STORES_ARCHIVED" else "BULK_STORES_RESTORED"
        if (!user.isCloudAuthenticated) {
            val nowMs = System.currentTimeMillis()
            val ids = targetStores.map { it.id }.toSet()
            _stores.value = _stores.value.map { s ->
                if (s.id !in ids) s else s.copy(active = !archive, blockedReason = "", blockedAtMs = 0L, blockMessage = "", updatedAtMs = nowMs)
            }
            emitPlatformAudit(auditType, "BULK_${targetStores.size}", "$label en ${targetStores.size} tiendas")
            persistLocal()
            _bulkActionResult.value = BulkStoreActionResultSummary(label, targetStores.size, emptyList())
            return
        }
        viewModelScope.launch {
            _bulkActionInFlight.value = true
            try {
                val res = cloudRepo.executeBulkStoreStateChange(
                    stores = targetStores,
                    actionLabel = label,
                    auditActionType = auditType,
                    archiveStore = archive
                ) { updatedList ->
                    val map = updatedList.associateBy { it.id }
                    _stores.value = _stores.value.map { map[it.id] ?: it }
                    persistLocal()
                }
                _bulkActionResult.value = res
            } finally {
                _bulkActionInFlight.value = false
            }
        }
    }

    fun bulkUpdateStoreQuotas(
        targetStores: List<StoreSummary>,
        maxOwners: Int,
        maxAdmins: Int,
        maxSellers: Int
    ) {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER || targetStores.isEmpty()) return
        val label = "Cambiar plan / cupos"
        if (!user.isCloudAuthenticated) {
            val nowMs = System.currentTimeMillis()
            val ids = targetStores.map { it.id }.toSet()
            _stores.value = _stores.value.map { s ->
                if (s.id !in ids) s
                else s.copy(
                    maxOwners = maxOf(s.currentOwnersCount, maxOwners.coerceIn(1, 20)),
                    maxAdmins = maxOf(s.currentAdminsCount, maxAdmins.coerceIn(0, 50)),
                    maxSellers = maxOf(s.currentSellersCount, maxSellers.coerceIn(0, 150)),
                    updatedAtMs = nowMs
                )
            }
            emitPlatformAudit("BULK_STORES_QUOTA_UPDATED", "BULK_${targetStores.size}", "Cupos actualizados en ${targetStores.size} tiendas")
            persistLocal()
            _bulkActionResult.value = BulkStoreActionResultSummary(label, targetStores.size, emptyList())
            return
        }
        viewModelScope.launch {
            _bulkActionInFlight.value = true
            try {
                val res = cloudRepo.executeBulkStoreStateChange(
                    stores = targetStores,
                    actionLabel = label,
                    auditActionType = "BULK_STORES_QUOTA_UPDATED",
                    maxOwners = maxOwners,
                    maxAdmins = maxAdmins,
                    maxSellers = maxSellers
                ) { updatedList ->
                    val map = updatedList.associateBy { it.id }
                    _stores.value = _stores.value.map { map[it.id] ?: it }
                    persistLocal()
                }
                _bulkActionResult.value = res
            } finally {
                _bulkActionInFlight.value = false
            }
        }
    }

    fun bulkSendVersionAnnouncements(
        targetStores: List<StoreSummary>,
        title: String,
        message: String,
        recommendedVersionName: String,
        recommendedVersionCode: Int,
        downloadUrl: String,
        level: AnnouncementLevel = AnnouncementLevel.RECOMENDADA,
        minimumVersionName: String = "",
        minimumVersionCode: Int = 0
    ) {
        val user = _sessionUser.value ?: return
        if (user.role != KazitaRole.SUPERUSER || targetStores.isEmpty()) return
        if (!user.isCloudAuthenticated) {
            val nowMs = System.currentTimeMillis()
            val created = targetStores.map { store ->
                AppAnnouncementConfig(
                    id = "ann_${nowMs}_${store.id.take(12)}",
                    active = true,
                    levelRaw = level.name,
                    targetScope = AnnouncementScope.STORE.name,
                    targetStoreId = store.id,
                    recommendedVersionName = recommendedVersionName.trim(),
                    recommendedVersionCode = recommendedVersionCode.coerceAtLeast(0),
                    minimumVersionName = minimumVersionName.trim(),
                    minimumVersionCode = minimumVersionCode.coerceAtLeast(0),
                    title = title.trim().ifBlank { "Nueva versión disponible" },
                    message = message.trim().ifBlank { "Hay una nueva actualización de Kazita." },
                    downloadUrl = downloadUrl.trim().ifBlank { KazitaSampleData.effectiveHostingBaseUrl() },
                    publishedAtMs = nowMs
                )
            }
            _announcements.value = (created + _announcements.value).sortedByDescending { it.publishedAtMs }
            emitPlatformAudit("BULK_VERSION_NOTICE_SENT", "BULK_${targetStores.size}", "Aviso enviado a ${targetStores.size} tiendas")
            persistLocal()
            _bulkActionResult.value = BulkStoreActionResultSummary("Enviar aviso de versión", targetStores.size, emptyList())
            return
        }
        viewModelScope.launch {
            _bulkActionInFlight.value = true
            try {
                val res = cloudRepo.executeBulkSendVersionAnnouncements(
                    stores = targetStores,
                    title = title,
                    message = message,
                    recommendedVersionName = recommendedVersionName,
                    recommendedVersionCode = recommendedVersionCode,
                    downloadUrl = downloadUrl,
                    level = level,
                    minimumVersionName = minimumVersionName,
                    minimumVersionCode = minimumVersionCode
                ) { createdAnns ->
                    _announcements.value = (createdAnns + _announcements.value).sortedByDescending { it.publishedAtMs }
                    persistLocal()
                }
                _bulkActionResult.value = res
            } finally {
                _bulkActionInFlight.value = false
            }
        }
    }

    suspend fun checkGuidedStoreCodeAvailable(rawCode: String): Pair<Boolean, String> {
        val clean = rawCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
        if (clean.length !in 4..12) {
            return false to "El código debe tener entre 4 y 12 caracteres (letras o números)."
        }
        val localConflict = _stores.value.any { it.effectiveStoreCode().equals(clean, ignoreCase = true) }
        if (localConflict) {
            return false to "Ese código ya pertenece a otra tienda."
        }
        if (_sessionUser.value?.isCloudAuthenticated == true) {
            val res = cloudRepo.checkStoreCodeAvailable(clean)
            if (res.isFailure) {
                return false to (res.exceptionOrNull()?.message ?: "No se pudo verificar el código.")
            }
            if (res.getOrDefault(false).not()) {
                return false to "Ese código ya está registrado en la plataforma."
            }
        }
        return true to clean
    }

    suspend fun checkGuidedOwnerEmailAvailable(rawEmail: String): Triple<Boolean, AccessSolicitud?, String> {
        val clean = normalizeGoogleEmail(rawEmail)
        if (!isValidGoogleEmail(clean)) {
            return Triple(false, null, "Ingresá un correo Google válido.")
        }
        val localOwned = emailOwnsAnotherStoreLocally(clean)
        if (localOwned) {
            return Triple(false, null, "$clean ya es dueño de otra tienda.")
        }
        if (_sessionUser.value?.isCloudAuthenticated == true) {
            val claimRes = cloudRepo.checkOwnerEmailAvailable(clean)
            if (claimRes.isSuccess && !claimRes.getOrDefault(true)) {
                return Triple(false, null, "$clean ya tiene otra tienda asignada.")
            }
        }
        val matchingSol = _solicitudes.value.firstOrNull {
            it.status == SolicitudStatus.PENDIENTE && normalizeGoogleEmail(it.correo) == clean
        }
        return Triple(true, matchingSol, "")
    }

    data class GuidedStoreWizardResult(
        val store: StoreSummary? = null,
        val whatsappPhone: String = "",
        val solicitudAutoApproved: Boolean = false,
        val errorMessage: String? = null,
        val warningMessage: String? = null
    )

    suspend fun createStoreWithGuidedWizard(
        storeName: String,
        customCode: String,
        ownerName: String,
        ownerEmail: String,
        ownerPhone: String,
        maxOwners: Int,
        maxAdmins: Int,
        maxSellers: Int,
        durationDays: Int
    ): GuidedStoreWizardResult {
        val user = _sessionUser.value
            ?: return GuidedStoreWizardResult(errorMessage = "Iniciá sesión primero.")
        if (user.role != KazitaRole.SUPERUSER) {
            return GuidedStoreWizardResult(errorMessage = "Solo el Superusuario puede crear tiendas.")
        }
        val cleanName = storeName.trim()
        if (cleanName.length !in 2..60) {
            return GuidedStoreWizardResult(errorMessage = "El nombre debe tener entre 2 y 60 caracteres.")
        }
        val cleanCode = customCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
            .ifBlank { generateRandomCode(6) }
        val (codeOk, codeMsg) = checkGuidedStoreCodeAvailable(cleanCode)
        if (!codeOk) {
            return GuidedStoreWizardResult(errorMessage = codeMsg)
        }
        val cleanEmail = normalizeGoogleEmail(ownerEmail)
        val (emailOk, matchingSol, emailErr) = checkGuidedOwnerEmailAvailable(cleanEmail)
        if (!emailOk) {
            return GuidedStoreWizardResult(errorMessage = emailErr)
        }

        val normPhone = normalizeAndValidateWhatsappPhone(ownerPhone)
        val cleanPhone = when (normPhone) {
            is WhatsappNormalizationResult.Valid -> normPhone.digits
            is WhatsappNormalizationResult.MissingCountryCode ->
                return GuidedStoreWizardResult(errorMessage = normPhone.message)
            is WhatsappNormalizationResult.Invalid ->
                return GuidedStoreWizardResult(errorMessage = normPhone.message)
        }

        val cleanOwnerName = sanitizeMemberDisplayName(ownerName, fallback = cleanEmail.substringBefore("@")).take(60)
        val safeDays = durationDays.coerceIn(1, 3650)
        val nowMs = System.currentTimeMillis()
        val storeId = "store_${UUID.randomUUID().toString().take(8)}"
        val expiresAt = nowMs + safeDays.toLong() * MILLIS_PER_DAY
        val newStore = StoreSummary(
            id = storeId,
            name = cleanName,
            storeCode = cleanCode,
            ownerEmail = cleanEmail,
            ownerName = cleanOwnerName.ifBlank { cleanEmail.substringBefore("@") },
            ownerUid = "",
            active = true,
            publicCatalogEnabled = true,
            maxOwners = maxOwners.coerceIn(1, 20),
            maxAdmins = maxAdmins.coerceIn(0, 50),
            maxSellers = maxSellers.coerceIn(0, 150),
            currentOwnersCount = 1,
            currentAdminsCount = 0,
            currentSellersCount = 0,
            ownerEmails = listOf(cleanEmail),
            adminEmails = emptyList(),
            sellerEmails = emptyList(),
            memberEmails = listOf(cleanEmail),
            expiresAtMs = expiresAt,
            createdAtMs = 0L,
            updatedAtMs = 0L
        )

        val warnings = mutableListOf<String>()
        var solicitudApproved = false

        if (user.isCloudAuthenticated) {
            val createRes = cloudRepo.createStoreWithClaim(newStore)
            if (createRes.isFailure) {
                return GuidedStoreWizardResult(
                    errorMessage = createRes.exceptionOrNull()?.message ?: "Error creando tienda en Firestore."
                )
            }
            _stores.value = listOf(newStore.copy(createdAtMs = nowMs, updatedAtMs = nowMs)) + _stores.value
            emitPlatformAudit("STORE_CREATED", storeId, "Alta guiada '$cleanName' ($cleanCode) para $cleanEmail.")
            persistLocal()

            if (matchingSol != null) {
                val step2Res = cloudRepo.markSolicitudApprovedStep2(matchingSol.id, storeId)
                if (step2Res is SolicitudStepActionResult.Success) {
                    solicitudApproved = true
                    applyApprovedSolicitudLocally(matchingSol.id, storeId, cleanName, cleanCode, cleanEmail)
                    cloudRepo.notifySolicitudApprovedBestEffortStep3(cleanEmail, cleanName, cleanCode)
                } else if (step2Res is SolicitudStepActionResult.StepFailed) {
                    warnings += "La tienda se creó, pero falló aprobar la solicitud (${step2Res.detail}). Podés reintentar desde Solicitudes."
                }
            }

            if (cleanPhone.isNotBlank()) {
                val note = SuperuserStoreNote(
                    storeId = storeId,
                    contactName = cleanOwnerName,
                    contactPhone = cleanPhone,
                    contactEmail = cleanEmail,
                    updatedAtMs = nowMs
                )
                val noteRes = cloudRepo.savePlatformStoreNote(note)
                if (noteRes.isSuccess) {
                    val savedNote = noteRes.getOrDefault(note)
                    val nextNotes = _storeNotesByStore.value + (storeId to savedNote)
                    _storeNotesByStore.value = nextNotes
                    localStore.saveSuperuserStoreNotesMap(nextNotes)
                } else {
                    warnings += "La tienda se creó, pero no se pudo guardar el teléfono de contacto."
                }
            }
        } else {
            _stores.value = listOf(newStore.copy(createdAtMs = nowMs, updatedAtMs = nowMs)) + _stores.value
            if (matchingSol != null) {
                solicitudApproved = true
                applyApprovedSolicitudLocally(matchingSol.id, storeId, cleanName, cleanCode, cleanEmail)
            }
            if (cleanPhone.isNotBlank()) {
                val note = SuperuserStoreNote(
                    storeId = storeId,
                    contactName = cleanOwnerName,
                    contactPhone = cleanPhone,
                    contactEmail = cleanEmail,
                    updatedAtMs = nowMs
                )
                val nextNotes = _storeNotesByStore.value + (storeId to note)
                _storeNotesByStore.value = nextNotes
                localStore.saveSuperuserStoreNotesMap(nextNotes)
            }
            emitPlatformAudit("STORE_CREATED", storeId, "Alta guiada '$cleanName' ($cleanCode) para $cleanEmail.")
            persistLocal()
        }

        _actionFeedback.value = "Tienda '$cleanName' ($cleanCode) creada."
        return GuidedStoreWizardResult(
            store = newStore.copy(createdAtMs = nowMs, updatedAtMs = nowMs),
            whatsappPhone = cleanPhone,
            solicitudAutoApproved = solicitudApproved,
            warningMessage = warnings.joinToString("\n").takeIf { it.isNotBlank() }
        )
    }

    // ==================== PAPELERA DE RECUPERACIÓN (30 DÍAS) ====================

    private val _lastAutoCleanupAttemptByStore = mutableSetOf<String>()

    fun maybeRunDailyTrashCleanup(storeId: String, nowMs: Long = System.currentTimeMillis()) {
        val user = _sessionUser.value ?: return
        if (!user.role.isStoreManager || storeId.isBlank()) return
        if (!user.isCloudAuthenticated && !localStore.loadLastTrashCleanupMs(storeId).let { nowMs - it >= TRASH_AUTO_CLEANUP_INTERVAL_MS }) {
            return
        }
        val lastRunMs = localStore.loadLastTrashCleanupMs(storeId)
        if (lastRunMs > 0L && nowMs - lastRunMs < TRASH_AUTO_CLEANUP_INTERVAL_MS) return
        if (!_lastAutoCleanupAttemptByStore.add("$storeId|${nowMs / TRASH_AUTO_CLEANUP_INTERVAL_MS}")) return

        val cutoffMs = nowMs - TRASH_RETENTION_MS
        if (!user.isCloudAuthenticated) {
            purgeExpiredTrashLocally(storeId, cutoffMs)
            localStore.saveLastTrashCleanupMs(storeId, nowMs)
            return
        }
        viewModelScope.launch {
            val res = cloudRepo.cleanupExpiredTrash(storeId, cutoffMs)
            if (res.isSuccess) {
                purgeExpiredTrashLocally(storeId, cutoffMs)
                localStore.saveLastTrashCleanupMs(storeId, nowMs)
                val removed = res.getOrNull() ?: 0
                if (removed > 0) {
                    emitStoreAudit(storeId, "TRASH_AUTO_CLEANUP", storeId, "Limpieza automática de papelera: $removed elemento(s) vencido(s).")
                }
            }
        }
    }

    private fun purgeExpiredTrashLocally(storeId: String, cutoffMs: Long) {
        val expiredSaleIds = _sales.value
            .filter { it.storeId == storeId && it.deleted && it.deletedAtMs in 1..cutoffMs }
            .map { it.id }
            .toSet()
        _products.value = _products.value.filterNot { it.storeId == storeId && it.deleted && it.deletedAtMs in 1..cutoffMs }
        _clients.value = _clients.value.filterNot { it.storeId == storeId && it.deleted && it.deletedAtMs in 1..cutoffMs }
        _preOrders.value = _preOrders.value.filterNot { it.storeId == storeId && it.deleted && it.deletedAtMs in 1..cutoffMs }
        _sales.value = _sales.value.filterNot { it.storeId == storeId && it.deleted && it.deletedAtMs in 1..cutoffMs }
        if (expiredSaleIds.isNotEmpty()) {
            _salePayments.value = _salePayments.value.filterNot { it.storeId == storeId && it.saleId in expiredSaleIds }
        }
        _promotions.value = _promotions.value.filterNot { it.storeId == storeId && it.deleted && it.deletedAtMs in 1..cutoffMs }
        _discountCodes.value = _discountCodes.value.filterNot { it.storeId == storeId && it.deleted && it.deletedAtMs in 1..cutoffMs }
        _expenses.value = _expenses.value.filterNot { it.storeId == storeId && it.deleted && it.deletedAtMs in 1..cutoffMs }
        persistLocal()
    }

    fun restoreTrashItem(
        type: TrashItemType,
        id: String,
        skipStockEffects: Boolean = false,
        skipClientEffects: Boolean = false
    ): TrashRestoreOutcome {
        val user = _sessionUser.value ?: return TrashRestoreOutcome.Blocked(type, id, id, "Iniciá sesión para restaurar.")
        val store = resolveActiveUnblockedStore() ?: return TrashRestoreOutcome.Blocked(type, id, id, "No hay una tienda activa.")
        if (!user.role.isStoreManager) {
            return TrashRestoreOutcome.Blocked(type, id, id, "Solo dueños o administradores pueden restaurar desde la papelera.")
        }
        val nowMs = System.currentTimeMillis()
        return when (type) {
            TrashItemType.PRODUCT -> {
                val prev = _products.value
                val target = prev.firstOrNull { it.storeId == store.id && it.id == id && it.deleted }
                    ?: return TrashRestoreOutcome.Blocked(type, id, "Producto", "El producto ya no está en la papelera.")
                _products.value = prev.map { p ->
                    if (p.storeId == store.id && p.id == id) {
                        p.copy(deleted = false, deletedAtMs = 0L, deletedBy = "", effectsReverted = null, effectsSummary = "", updatedAtMs = nowMs)
                    } else p
                }
                emitStoreAudit(store.id, "TRASH_RESTORED", id, "Producto '${target.name}' restaurado desde la papelera.")
                persistLocal()
                _actionFeedback.value = "Producto '${target.name}' restaurado."
                if (user.isCloudAuthenticated) {
                    viewModelScope.launch {
                        val res = cloudRepo.restoreDocument(store.id, type, id)
                        if (res.isFailure) {
                            _products.value = prev
                            persistLocal()
                            _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo restaurar el producto."
                        }
                    }
                }
                TrashRestoreOutcome.Success("Producto '${target.name}' restaurado.")
            }
            TrashItemType.CLIENT -> {
                val prev = _clients.value
                val target = prev.firstOrNull { it.storeId == store.id && it.id == id && it.deleted }
                    ?: return TrashRestoreOutcome.Blocked(type, id, "Cliente", "El cliente ya no está en la papelera.")
                _clients.value = prev.map { c ->
                    if (c.storeId == store.id && c.id == id) {
                        c.copy(deleted = false, deletedAtMs = 0L, deletedBy = "", effectsReverted = null, effectsSummary = "", updatedAtMs = nowMs)
                    } else c
                }
                emitStoreAudit(store.id, "TRASH_RESTORED", id, "Cliente '${target.name}' restaurado desde la papelera.")
                persistLocal()
                _actionFeedback.value = "Cliente '${target.name}' restaurado."
                if (user.isCloudAuthenticated) {
                    viewModelScope.launch {
                        val res = cloudRepo.restoreDocument(store.id, type, id)
                        if (res.isFailure) {
                            _clients.value = prev
                            persistLocal()
                            _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo restaurar el cliente."
                        }
                    }
                }
                TrashRestoreOutcome.Success("Cliente '${target.name}' restaurado.")
            }
            TrashItemType.PRE_ORDER -> {
                val prev = _preOrders.value
                val target = prev.firstOrNull { it.storeId == store.id && it.id == id && it.deleted }
                    ?: return TrashRestoreOutcome.Blocked(type, id, "Encargo", "El encargo ya no está en la papelera.")
                val eff = target.effectsReverted
                _preOrders.value = prev.map { po ->
                    if (po.storeId == store.id && po.id == id) {
                        po.copy(deleted = false, deletedAtMs = 0L, deletedBy = "", effectsReverted = null, effectsSummary = "", updatedAtMs = nowMs)
                    } else po
                }
                if (eff != null && eff.depositAmount > 0.01) {
                    val openSession = _cashSessions.value.firstOrNull { it.storeId == store.id && it.isOpen }
                    if (openSession != null) {
                        if (eff.depositDisposition == PreOrderDepositDisposition.KEEP_AS_INCOME.name) {
                            addCashMovement(CashMovementType.RETIRO, eff.depositAmount, "Reversión de seña conservada al restaurar encargo")
                        } else {
                            addCashMovement(CashMovementType.INGRESO, eff.depositAmount, "Seña reintegrada al restaurar encargo")
                        }
                    }
                }
                emitStoreAudit(store.id, "TRASH_RESTORED", id, "Encargo '${target.productName}' restaurado desde la papelera.")
                persistLocal()
                _actionFeedback.value = "Encargo '${target.productName}' restaurado."
                if (user.isCloudAuthenticated) {
                    viewModelScope.launch {
                        val res = cloudRepo.restoreDocument(store.id, type, id)
                        if (res.isFailure) {
                            _preOrders.value = prev
                            persistLocal()
                            _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo restaurar el encargo."
                        }
                    }
                }
                TrashRestoreOutcome.Success("Encargo '${target.productName}' restaurado.")
            }
            TrashItemType.SALE -> {
                val prevSales = _sales.value
                val prevProducts = _products.value
                val prevClients = _clients.value
                val target = prevSales.firstOrNull { it.storeId == store.id && it.id == id && it.deleted }
                    ?: return TrashRestoreOutcome.Blocked(type, id, "Venta", "La venta ya no está en la papelera.")
                val saleTitle = target.itemsSummary.ifBlank { target.shortReceiptCode() }
                val eff = target.effectsReverted
                val stockToSubtract = if (!skipStockEffects && eff != null) {
                    eff.stockRestored.filterValues { it > 0 }
                } else emptyMap()
                val hasClientEffect = eff != null && eff.clientId.isNotBlank() &&
                    (eff.clientCreditSubtracted > 0.01 || eff.clientPurchaseCountSubtracted > 0 || eff.clientTotalSpentSubtracted > 0.01)

                var stockProblem: String? = null
                stockToSubtract.forEach { (pid, qtyNeeded) ->
                    if (stockProblem != null) return@forEach
                    val prod = prevProducts.firstOrNull { it.storeId == store.id && it.id == pid }
                    when {
                        prod == null || prod.deleted -> {
                            stockProblem = "Un producto de esta venta ya no existe o está en la papelera."
                        }
                        prod.stock < qtyNeeded -> {
                            stockProblem = "No alcanza el stock de '${prod.name}' (tenés ${prod.stock}, se necesitan $qtyNeeded)."
                        }
                    }
                }
                val clientProblem: String? = if (!skipClientEffects && hasClientEffect && eff != null) {
                    val cli = prevClients.firstOrNull { it.storeId == store.id && it.id == eff.clientId }
                    if (cli == null || cli.deleted) {
                        "El cliente asociado ya no existe o está en la papelera."
                    } else null
                } else null

                if (stockProblem != null || clientProblem != null) {
                    val combinedReason = listOfNotNull(stockProblem, clientProblem).joinToString(" ")
                    return TrashRestoreOutcome.Blocked(
                        type = type,
                        id = id,
                        title = saleTitle,
                        reason = combinedReason,
                        canRestoreWithoutStock = stockProblem != null || stockToSubtract.isNotEmpty(),
                        canRestoreWithoutClient = clientProblem != null || hasClientEffect
                    )
                }

                val applyClientId = if (!skipClientEffects && hasClientEffect && eff != null) eff.clientId else ""
                val creditAdd = if (applyClientId.isNotBlank() && eff != null) eff.clientCreditSubtracted else 0.0
                val countAdd = if (applyClientId.isNotBlank() && eff != null) eff.clientPurchaseCountSubtracted else 0
                val spentAdd = if (applyClientId.isNotBlank() && eff != null) eff.clientTotalSpentSubtracted else 0.0

                _sales.value = prevSales.map { s ->
                    if (s.storeId == store.id && s.id == id) {
                        s.copy(deleted = false, deletedAtMs = 0L, deletedBy = "", effectsReverted = null, effectsSummary = "", updatedAtMs = nowMs)
                    } else s
                }
                if (stockToSubtract.isNotEmpty()) {
                    _products.value = prevProducts.map { p ->
                        val sub = stockToSubtract[p.id] ?: 0
                        if (p.storeId == store.id && sub > 0) {
                            val nextStock = (p.stock - sub).coerceAtLeast(0)
                            p.copy(stock = nextStock, inStock = nextStock > 0, updatedAtMs = nowMs)
                        } else p
                    }
                }
                if (applyClientId.isNotBlank()) {
                    _clients.value = prevClients.map { c ->
                        if (c.storeId == store.id && c.id == applyClientId) {
                            c.copy(
                                creditBalance = (c.creditBalance + creditAdd).coerceAtLeast(0.0),
                                purchaseCount = (c.purchaseCount + countAdd).coerceAtLeast(0),
                                totalSpent = (c.totalSpent + spentAdd).coerceAtLeast(0.0),
                                updatedAtMs = nowMs
                            )
                        } else c
                    }
                }
                emitStoreAudit(store.id, "TRASH_RESTORED", id, "Venta '$saleTitle' restaurada desde la papelera.")
                persistLocal()
                _actionFeedback.value = "Venta '$saleTitle' restaurada."
                if (user.isCloudAuthenticated) {
                    viewModelScope.launch {
                        val res = cloudRepo.restoreSaleWithEffects(
                            storeId = store.id,
                            saleId = id,
                            stockToSubtract = stockToSubtract,
                            clientId = applyClientId,
                            creditToAdd = creditAdd,
                            purchaseCountToAdd = countAdd,
                            totalSpentToAdd = spentAdd
                        )
                        if (res.isFailure) {
                            _sales.value = prevSales
                            _products.value = prevProducts
                            _clients.value = prevClients
                            persistLocal()
                            _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo restaurar la venta."
                        }
                    }
                }
                TrashRestoreOutcome.Success("Venta '$saleTitle' restaurada.")
            }
            TrashItemType.PROMOTION -> {
                val prev = _promotions.value
                val target = prev.firstOrNull { it.storeId == store.id && it.id == id && it.deleted }
                    ?: return TrashRestoreOutcome.Blocked(type, id, "Promoción", "La promoción ya no está en la papelera.")
                _promotions.value = prev.map { pr ->
                    if (pr.storeId == store.id && pr.id == id) {
                        pr.copy(deleted = false, deletedAtMs = 0L, deletedBy = "", effectsReverted = null, effectsSummary = "", updatedAtMs = nowMs)
                    } else pr
                }
                emitStoreAudit(store.id, "TRASH_RESTORED", id, "Promoción '${target.name}' restaurada desde la papelera.")
                persistLocal()
                _actionFeedback.value = "Promoción '${target.name}' restaurada."
                if (user.isCloudAuthenticated) {
                    viewModelScope.launch {
                        val res = cloudRepo.restoreDocument(store.id, type, id)
                        if (res.isFailure) {
                            _promotions.value = prev
                            persistLocal()
                            _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo restaurar la promoción."
                        }
                    }
                }
                TrashRestoreOutcome.Success("Promoción '${target.name}' restaurada.")
            }
            TrashItemType.DISCOUNT_CODE -> {
                val prev = _discountCodes.value
                val cleanCode = normalizeDiscountCode(id)
                val target = prev.firstOrNull { it.storeId == store.id && normalizeDiscountCode(it.code) == cleanCode && it.deleted }
                    ?: return TrashRestoreOutcome.Blocked(type, id, cleanCode, "El código ya no está en la papelera.")
                _discountCodes.value = prev.map { dc ->
                    if (dc.storeId == store.id && normalizeDiscountCode(dc.code) == cleanCode) {
                        dc.copy(deleted = false, deletedAtMs = 0L, deletedBy = "", effectsReverted = null, effectsSummary = "", updatedAtMs = nowMs)
                    } else dc
                }
                emitStoreAudit(store.id, "TRASH_RESTORED", cleanCode, "Código '$cleanCode' restaurado desde la papelera.")
                persistLocal()
                _actionFeedback.value = "Código '${target.code}' restaurado."
                if (user.isCloudAuthenticated) {
                    viewModelScope.launch {
                        val res = cloudRepo.restoreDocument(store.id, type, cleanCode)
                        if (res.isFailure) {
                            _discountCodes.value = prev
                            persistLocal()
                            _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo restaurar el código."
                        }
                    }
                }
                TrashRestoreOutcome.Success("Código '${target.code}' restaurado.")
            }
            TrashItemType.EXPENSE -> {
                val prev = _expenses.value
                val target = prev.firstOrNull { it.storeId == store.id && it.id == id && it.deleted }
                    ?: return TrashRestoreOutcome.Blocked(type, id, "Gasto", "El gasto ya no está en la papelera.")
                _expenses.value = prev.map { ex ->
                    if (ex.storeId == store.id && ex.id == id) {
                        ex.copy(deleted = false, deletedAtMs = 0L, deletedBy = "", effectsReverted = null, effectsSummary = "", updatedAtMs = nowMs)
                    } else ex
                }
                emitStoreAudit(store.id, "TRASH_RESTORED", id, "Gasto (${target.category.label}) restaurado desde la papelera.")
                persistLocal()
                _actionFeedback.value = "Gasto (${target.category.label}) restaurado."
                if (user.isCloudAuthenticated) {
                    viewModelScope.launch {
                        val res = cloudRepo.restoreDocument(store.id, type, id)
                        if (res.isFailure) {
                            _expenses.value = prev
                            persistLocal()
                            _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo restaurar el gasto."
                        }
                    }
                }
                TrashRestoreOutcome.Success("Gasto (${target.category.label}) restaurado.")
            }
        }
    }

    fun permanentlyDeleteTrashItem(type: TrashItemType, id: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden eliminar definitivamente."
            return false
        }
        val cleanId = if (type == TrashItemType.DISCOUNT_CODE) normalizeDiscountCode(id) else id.trim()
        val prevProducts = _products.value
        val prevClients = _clients.value
        val prevPreOrders = _preOrders.value
        val prevSales = _sales.value
        val prevSalePayments = _salePayments.value
        val prevPromotions = _promotions.value
        val prevCodes = _discountCodes.value
        val prevExpenses = _expenses.value

        when (type) {
            TrashItemType.PRODUCT -> {
                if (prevProducts.none { it.storeId == store.id && it.id == cleanId && it.deleted }) return false
                _products.value = prevProducts.filterNot { it.storeId == store.id && it.id == cleanId && it.deleted }
            }
            TrashItemType.CLIENT -> {
                if (prevClients.none { it.storeId == store.id && it.id == cleanId && it.deleted }) return false
                _clients.value = prevClients.filterNot { it.storeId == store.id && it.id == cleanId && it.deleted }
            }
            TrashItemType.PRE_ORDER -> {
                if (prevPreOrders.none { it.storeId == store.id && it.id == cleanId && it.deleted }) return false
                _preOrders.value = prevPreOrders.filterNot { it.storeId == store.id && it.id == cleanId && it.deleted }
            }
            TrashItemType.SALE -> {
                if (prevSales.none { it.storeId == store.id && it.id == cleanId && it.deleted }) return false
                val protectedCard = findProtectedGiftCardForSale(store.id, cleanId)
                if (protectedCard != null) {
                    _actionFeedback.value = getApplication<Application>().getString(R.string.gift_card_trash_origin_guard, protectedCard.code)
                    return false
                }
                _sales.value = prevSales.filterNot { it.storeId == store.id && it.id == cleanId && it.deleted }
                _salePayments.value = prevSalePayments.filterNot { it.storeId == store.id && it.saleId == cleanId }
            }
            TrashItemType.PROMOTION -> {
                if (prevPromotions.none { it.storeId == store.id && it.id == cleanId && it.deleted }) return false
                _promotions.value = prevPromotions.filterNot { it.storeId == store.id && it.id == cleanId && it.deleted }
            }
            TrashItemType.DISCOUNT_CODE -> {
                if (prevCodes.none { it.storeId == store.id && normalizeDiscountCode(it.code) == cleanId && it.deleted }) return false
                _discountCodes.value = prevCodes.filterNot { it.storeId == store.id && normalizeDiscountCode(it.code) == cleanId && it.deleted }
            }
            TrashItemType.EXPENSE -> {
                if (prevExpenses.none { it.storeId == store.id && it.id == cleanId && it.deleted }) return false
                _expenses.value = prevExpenses.filterNot { it.storeId == store.id && it.id == cleanId && it.deleted }
            }
        }
        emitStoreAudit(store.id, "TRASH_HARD_DELETED", cleanId, "Elemento (${type.label}) eliminado definitivamente de la papelera.")
        persistLocal()
        _actionFeedback.value = "${type.label} eliminado definitivamente."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.permanentlyDeleteTrashItem(store.id, type, cleanId)
                if (res.isFailure) {
                    _products.value = prevProducts
                    _clients.value = prevClients
                    _preOrders.value = prevPreOrders
                    _sales.value = prevSales
                    _salePayments.value = prevSalePayments
                    _promotions.value = prevPromotions
                    _discountCodes.value = prevCodes
                    _expenses.value = prevExpenses
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo eliminar definitivamente en la nube."
                }
            }
        }
        return true
    }

    fun emptyTrash(confirmationText: String): Boolean {
        val user = _sessionUser.value ?: return false
        val store = resolveActiveUnblockedStore() ?: return false
        if (!user.role.isStoreManager) {
            _actionFeedback.value = "Solo dueños o administradores pueden vaciar la papelera."
            return false
        }
        if (confirmationText.trim() != TRASH_CONFIRM_KEYWORD) {
            _actionFeedback.value = "Escribí $TRASH_CONFIRM_KEYWORD para confirmar."
            return false
        }
        val rawTargets = activeStoreTrashItems.value.map { it.type to it.id }
        val protectedSaleIds = rawTargets
            .filter { (t, id) -> t == TrashItemType.SALE && hasProtectedGiftCardForSale(store.id, id) }
            .map { it.second }
            .toSet()
        val targets = rawTargets.filterNot { (t, id) -> t == TrashItemType.SALE && id in protectedSaleIds }
        if (targets.isEmpty()) {
            val firstProtected = protectedSaleIds.firstNotNullOfOrNull { findProtectedGiftCardForSale(store.id, it)?.code }
            _actionFeedback.value = if (firstProtected != null) {
                getApplication<Application>().getString(R.string.gift_card_trash_origin_guard, firstProtected)
            } else {
                "La papelera ya está vacía."
            }
            return false
        }
        val prevProducts = _products.value
        val prevClients = _clients.value
        val prevPreOrders = _preOrders.value
        val prevSales = _sales.value
        val prevSalePayments = _salePayments.value
        val prevPromotions = _promotions.value
        val prevCodes = _discountCodes.value
        val prevExpenses = _expenses.value

        val deletedSaleIds = prevSales
            .filter { it.storeId == store.id && it.deleted && it.id !in protectedSaleIds }
            .map { it.id }
            .toSet()
        _products.value = prevProducts.filterNot { it.storeId == store.id && it.deleted }
        _clients.value = prevClients.filterNot { it.storeId == store.id && it.deleted }
        _preOrders.value = prevPreOrders.filterNot { it.storeId == store.id && it.deleted }
        _sales.value = prevSales.filterNot { it.storeId == store.id && it.deleted && it.id !in protectedSaleIds }
        if (deletedSaleIds.isNotEmpty()) {
            _salePayments.value = prevSalePayments.filterNot { it.storeId == store.id && it.saleId in deletedSaleIds }
        }
        _promotions.value = prevPromotions.filterNot { it.storeId == store.id && it.deleted }
        _discountCodes.value = prevCodes.filterNot { it.storeId == store.id && it.deleted }
        _expenses.value = prevExpenses.filterNot { it.storeId == store.id && it.deleted }

        emitStoreAudit(store.id, "TRASH_EMPTIED", store.id, "Papelera vaciada: ${targets.size} elemento(s) eliminados definitivamente.")
        persistLocal()
        _actionFeedback.value = "Papelera vaciada (${targets.size} elementos eliminados definitivamente)."
        if (user.isCloudAuthenticated) {
            viewModelScope.launch {
                val res = cloudRepo.permanentlyDeleteTrashItemsInChunks(store.id, targets)
                if (res.isFailure) {
                    _products.value = prevProducts
                    _clients.value = prevClients
                    _preOrders.value = prevPreOrders
                    _sales.value = prevSales
                    _salePayments.value = prevSalePayments
                    _promotions.value = prevPromotions
                    _discountCodes.value = prevCodes
                    _expenses.value = prevExpenses
                    persistLocal()
                    _actionFeedback.value = res.exceptionOrNull()?.message ?: "No se pudo vaciar la papelera en la nube."
                }
            }
        }
        return true
    }

    fun hasGiftCardIssuedBySale(storeId: String, saleId: String): Boolean {
        if (storeId.isBlank() || saleId.isBlank()) return false
        return _giftCards.value.any { it.storeId == storeId && it.originSaleId == saleId }
    }

    fun findProtectedGiftCardForSale(storeId: String, saleId: String): com.example.data.model.GiftCardRecord? {
        if (storeId.isBlank() || saleId.isBlank()) return null
        return _giftCards.value.firstOrNull { card ->
            card.storeId == storeId &&
                card.originSaleId == saleId &&
                (card.balance > 0.01 || card.balance < card.amount - 0.01 || card.rawStatus == com.example.data.model.GiftCardStatus.USED)
        }
    }

    fun hasProtectedGiftCardForSale(storeId: String, saleId: String): Boolean =
        findProtectedGiftCardForSale(storeId, saleId) != null
}


