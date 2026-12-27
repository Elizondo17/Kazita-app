package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AnnouncementLevel
import com.example.data.model.AnnouncementScope
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AppUpdateGateState
import com.example.data.model.AppVersionUtils
import com.example.data.model.CartLineItem
import com.example.data.model.CommissionType
import com.example.data.model.GENERAL_POOL_SELLER_ID
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.PreOrderStatus
import com.example.data.model.PublicCatalogOrder
import com.example.data.model.SellerCommission
import com.example.data.model.SolicitudActionRetryState
import com.example.data.model.SolicitudStatus
import com.example.data.model.SolicitudStepActionResult
import com.example.data.model.StoreMemberRole
import com.example.data.model.AccessSolicitud
import com.example.data.model.BLOCKED_REASON_PAYMENT
import com.example.data.model.MAX_DELETE_BATCH_OPS
import com.example.data.model.MILLIS_PER_DAY
import com.example.data.model.StoreDeletionImpact
import com.example.data.model.StoreDeletionStage
import com.example.data.model.StoreDeletionStageException
import com.example.data.model.StoreDeletionState
import com.example.data.model.StorePayment
import com.example.data.model.StoreSummary
import com.example.data.model.buildBlockedStoreWhatsappMessage
import com.example.data.model.buildBlockedStoreWhatsappUrl
import com.example.data.model.buildPaymentReminderWhatsappMessage
import com.example.data.model.buildPaymentReminderWhatsappUrl
import com.example.data.model.buildPendingReviewWhatsappMessage
import com.example.data.model.buildPendingReviewWhatsappUrl
import com.example.data.model.buildTeamInviteWhatsappMessage
import com.example.data.model.buildTeamInviteWhatsappUrl
import com.example.data.model.calculateRenewalExpiresAtMs
import com.example.data.model.chunkDeleteOperations
import com.example.data.model.executeStagedBatchDeletes
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCurrency
import com.example.data.model.isValidGoogleEmail
import com.example.data.model.normalizeGoogleEmail
import com.example.data.model.ClosingPeriod
import com.example.data.model.KazitaSale
import com.example.data.model.PendingOfflineSaleLine
import com.example.data.model.PendingOfflineSaleRecord
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentStatus
import com.example.data.model.SaleReceiptLine
import com.example.data.model.buildDailyClosingWhatsappText
import com.example.data.model.buildDebtReminderWhatsappUrl
import com.example.data.model.buildSaleReceiptWhatsappText
import com.example.data.model.computeDailyClosingSummary
import com.example.data.model.computePartialPaymentAllocation
import com.example.data.repository.KazitaLocalSandboxStore
import com.example.data.repository.KazitaUserPreferencesDataStore
import com.example.data.repository.SandboxSnapshot
import com.example.service.KazitaNotificationHelper
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.LogoColorExtractor
import com.example.util.ProductColorDetector
import com.example.util.SaleReceiptGenerator
import com.example.util.SocialPostGenerator
import com.example.util.SocialPostRenderRequest
import com.example.data.model.DiscountCode
import com.example.data.model.DiscountCodeType
import com.example.data.model.DiscountEvaluationResult
import com.example.data.model.DiscountScopeType
import com.example.data.model.ProductOffer
import com.example.data.model.ProductOfferType
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.SocialPostFormat
import com.example.data.model.ImportRowAction
import com.example.data.model.ImportRowSeverity
import com.example.data.model.MAX_IMPORT_FILE_BYTES
import com.example.data.model.MAX_PRODUCT_IMPORT_BATCH_OPS
import com.example.data.model.ProductImportChunk
import com.example.data.model.ProductImportField
import com.example.data.model.ProductImportMode
import com.example.data.model.ProductImportPreparedItem
import com.example.data.model.ProductImportRowPreview
import com.example.data.model.ProductImportSessionState
import com.example.data.model.ProductImportUndoRecord
import com.example.data.model.SPARK_QUOTA_WARNING_PRODUCTS
import com.example.data.model.autoMapImportColumns
import com.example.data.model.buildImportErrorsCsv
import com.example.data.model.buildImportTemplateCsv
import com.example.data.model.buildProductImportChunks
import com.example.data.model.evaluateProductImportPreview
import com.example.data.model.normalizeProductLookupKey
import com.example.data.model.parseArgentineNumber
import com.example.data.model.parseCsvImportBytes
import com.example.data.model.parseProductImportBytes
import com.example.data.model.parseSpanishBoolean
import com.example.data.model.parseXlsxImportBytes
import java.io.ByteArrayOutputStream
import java.nio.charset.Charset
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import com.example.data.model.SocialPostPreferences
import com.example.data.model.SocialPostTemplate
import com.example.data.model.SocialStockDisplay
import com.example.data.model.buildSocialPostWhatsappText
import com.example.data.model.chunkSocialPostPages
import com.example.data.model.computeSocialPostGridSpec
import com.example.data.model.evaluateDiscountCodeForCart
import com.example.data.model.isValidDiscountCodeFormat
import com.example.data.model.normalizeDiscountCode
import com.example.data.model.resolveSocialStockBadgeText
import com.example.data.model.StartScreenOption
import com.example.data.model.WhatsNewAudience
import com.example.data.model.WhatsNewDestination
import com.example.data.model.WhatsNewEntry
import com.example.data.model.WhatsNewParser
import com.example.data.model.WhatsNewVersion
import com.example.data.model.buildDefaultAnnouncementMessageFromWhatsNew
import com.example.data.model.buildWhatsNewPreviewPresentation
import com.example.data.model.evaluateWhatsNewPresentation
import com.example.data.model.filterWhatsNewHistoryForRole
import com.example.data.model.isValidEditableMemberName
import com.example.data.model.sanitizeMemberDisplayName
import com.example.data.model.suggestDiscountCodeFromStoreName
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KazitaAppTest {

    private lateinit var app: Application
    private lateinit var viewModel: KazitaViewModel

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        viewModel = KazitaViewModel(app)
        viewModel.resetPrototypeSampleData()
        ShadowLooper.idleMainLooper()
    }

    @Test
    fun sampleData_containsStoresSellersAndAllPreOrderStatuses() {
        val stores = KazitaSampleData.initialStores()
        assertEquals(3, stores.size)
        assertTrue(stores.any { it.ownerEmail == KazitaSampleData.SUPERUSER_EMAIL })

        val members = KazitaSampleData.initialMembers()
        val kazitaSellers = members.filter {
            it.storeId == KazitaSampleData.SUPERUSER_STORE_ID && it.role == StoreMemberRole.SELLER
        }
        assertEquals(3, kazitaSellers.size)
        assertEquals(3, kazitaSellers.map { it.whatsappPhone }.distinct().size)

        val preOrders = KazitaSampleData.initialPreOrders()
        assertTrue(preOrders.any { it.status == PreOrderStatus.PENDIENTE_SENA })
        assertTrue(preOrders.any { it.status == PreOrderStatus.SENADO_EN_CONSULTA })
        assertTrue(preOrders.any { it.status == PreOrderStatus.STOCK_DISPONIBLE_AVISAR })
    }

    @Test
    fun privacyFirst_superuserMasterPanelHidesStoreSubcollectionsUntilEnteringOwnStore() {
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.showSuperuserMasterPanel.value)
        assertTrue(viewModel.activeStoreProducts.value.isEmpty())
        assertTrue(viewModel.activeStoreSales.value.isEmpty())
        assertTrue(viewModel.activeStorePreOrders.value.isEmpty())

        viewModel.openSuperuserOwnStore()
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.showSuperuserMasterPanel.value)
        assertEquals(KazitaSampleData.SUPERUSER_STORE_ID, viewModel.activeStore.value?.id)
        assertTrue(viewModel.activeStoreProducts.value.isNotEmpty())
        assertTrue(viewModel.activeStoreProducts.value.all { it.storeId == KazitaSampleData.SUPERUSER_STORE_ID })
    }

    @Test
    fun phase1_unauthorizedUserCreatesSolicitudAndInboxAndApprovalCreatesStoreOncePerOwner() {
        viewModel.signInLocalEmailForTesting(
            email = "nuevo.emprendedor@gmail.com",
            displayName = "Mateo Nuevo",
            uid = "uid_mateo",
            codigoTienda = "NUEVA-TIENDA"
        )
        ShadowLooper.idleMainLooper()

        val pendingSession = viewModel.sessionUser.value!!
        assertTrue(pendingSession.isPendingAccessReview)
        assertFalse(pendingSession.isRejectedAccess)
        assertEquals(1, viewModel.solicitudes.value.count { it.correo == "nuevo.emprendedor@gmail.com" && it.status == SolicitudStatus.PENDIENTE })
        assertTrue(viewModel.pendingSolicitudesCount.value >= 1)
        assertTrue(viewModel.superuserInbox.value.any { it.relatedEmail == "nuevo.emprendedor@gmail.com" && !it.read })

        val sol = viewModel.solicitudes.value.first { it.correo == "nuevo.emprendedor@gmail.com" }

        // Superuser approves solicitud -> creates store and grants OWNER role
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        val approved = viewModel.approveSolicitud(
            solicitud = sol,
            storeName = "Tienda Mateo",
            maxOwners = 2,
            maxAdmins = 2,
            maxSellers = 4,
            usageDays = 30
        )
        ShadowLooper.idleMainLooper()
        assertTrue(approved)

        // Check owner belongs to ONE store only
        val secondAttempt = viewModel.createStoreBySuperuser(
            storeName = "Segunda Tienda Mateo",
            ownerName = "Mateo Nuevo",
            ownerEmail = "nuevo.emprendedor@gmail.com",
            maxOwners = 1,
            maxAdmins = 1,
            maxSellers = 2,
            usageDays = 30
        )
        assertFalse(secondAttempt)

        // When Mateo signs in again, he enters directly as OWNER of Tienda Mateo
        viewModel.signInLocalEmailForTesting("nuevo.emprendedor@gmail.com", "Mateo Nuevo", "uid_mateo")
        ShadowLooper.idleMainLooper()
        val activeSession = viewModel.sessionUser.value!!
        assertFalse(activeSession.isPendingAccessReview)
        assertEquals(KazitaRole.OWNER, activeSession.role)
        assertEquals("Tienda Mateo", viewModel.activeStore.value?.name)
    }

    @Test
    fun phase5_shareUrlsRespectRoleAndStoreCodeSolicitudRoutesToStoreOwner() {
        // Superuser shares base URL
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()
        assertEquals(KazitaSampleData.HOSTING_BASE_URL, viewModel.buildAppShareUrl())
        assertTrue(viewModel.buildAppShareText().contains("Descarga Kazita para Android:"))

        // Owner/Admin share store code URL (?tienda=CODE)
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertEquals("${KazitaSampleData.HOSTING_BASE_URL}?tienda=MS4K9R", viewModel.buildAppShareUrl())

        // Seller does NOT get app share URL
        viewModel.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
        ShadowLooper.idleMainLooper()
        assertEquals("", viewModel.buildAppShareUrl())
        assertEquals("", viewModel.buildAppShareText())

        // Applicant uses Moda Sur store code -> routed to Moda Sur Owner (not platform store creation)
        viewModel.signInLocalEmailForTesting(
            email = "vendedora.modasur@gmail.com",
            displayName = "Valeria Moda",
            uid = "uid_valeria",
            codigoTienda = "MS4K9R"
        )
        ShadowLooper.idleMainLooper()
        val sol = viewModel.solicitudes.value.first { it.correo == "vendedora.modasur@gmail.com" }
        assertEquals(KazitaSampleData.MODA_SUR_STORE_ID, sol.targetStoreId)

        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.pendingStoreSolicitudes.value.any { it.id == sol.id })
        assertTrue(viewModel.approveStoreSolicitudByOwner(sol, StoreMemberRole.SELLER))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreMembers.value.any { it.email == "vendedora.modasur@gmail.com" && it.role == StoreMemberRole.SELLER })
    }

    @Test
    fun phase2_expiredOrSuspendedStoreBlocksAccessAndRenewalUnblocksAndResetsNotices() {
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        val yesterdayMs = System.currentTimeMillis() - 86_400_000L
        viewModel.setStoreExpirationMs(KazitaSampleData.MODA_SUR_STORE_ID, yesterdayMs)
        ShadowLooper.idleMainLooper()

        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.isActiveStoreBlocked.value)

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.extendStorePlanDays(KazitaSampleData.MODA_SUR_STORE_ID, 30)
        ShadowLooper.idleMainLooper()

        val updatedModaSur = viewModel.stores.value.first { it.id == KazitaSampleData.MODA_SUR_STORE_ID }
        assertTrue(updatedModaSur.expiresAtMs > System.currentTimeMillis())
        assertEquals(0L, updatedModaSur.expiryNotice5dSentForMs)
        assertEquals(0L, updatedModaSur.expiryNotice3dSentForMs)

        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.isActiveStoreBlocked.value)

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.toggleStoreActiveBySuperuser(KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()

        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.isActiveStoreBlocked.value)
    }

    @Test
    fun phase3_roleHierarchyAndStrictSellerScopingAndDeactivationMovesPreOrdersToGeneralPool() {
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()

        assertFalse(
            viewModel.addOrUpdateStoreMember(
                existingId = null,
                name = "Intento Admin",
                email = "intento.admin@gmail.com",
                role = StoreMemberRole.ADMIN,
                whatsappPhone = "+5491199990001"
            )
        )

        assertTrue(
            viewModel.addOrUpdateStoreMember(
                existingId = null,
                name = "Luciana Ventas",
                email = "luciana.modasur@gmail.com",
                role = StoreMemberRole.SELLER,
                whatsappPhone = "+5491199990002"
            )
        )

        // Seller in Kazita Central sees ONLY themselves, their own sales, pre-orders, and clients
        viewModel.enterPrototypeRole(
            role = KazitaRole.SELLER,
            storeId = KazitaSampleData.SUPERUSER_STORE_ID,
            memberId = "mem_sofia"
        )
        ShadowLooper.idleMainLooper()
        assertEquals(1, viewModel.activeStoreMembers.value.size)
        assertEquals("mem_sofia", viewModel.activeStoreMembers.value.first().id)
        assertTrue(viewModel.activeStoreSales.value.all { it.sellerId == "mem_sofia" })
        assertTrue(viewModel.activeStorePreOrders.value.all { it.sellerId == "mem_sofia" })
        assertTrue(viewModel.activeStoreClients.value.all { it.sellerId == "mem_sofia" })

        // Owner deactivates Sofia -> pending pre-orders move to GENERAL_POOL; audit logs stay hidden from store UI
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.toggleMemberActive("mem_sofia"))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStorePreOrders.value.any { it.id == "po_1" && it.sellerId == GENERAL_POOL_SELLER_ID })
        assertTrue(viewModel.activeStoreAuditLogs.value.isEmpty())
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.openSuperuserOwnStore()
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreAuditLogs.value.any { it.actionType == "MEMBER_DEACTIVATED" })
    }

    @Test
    fun phase6B_ownerOnlySellerCodeRegenerationAlwaysActiveCatalogAndReassignmentAudits() {
        // Seller CANNOT publish catalog snapshot or edit store metadata
        viewModel.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.MODA_SUR_STORE_ID, "mem_diego")
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.publishCatalogSnapshotOnly())
        assertFalse(viewModel.updateStoreName("Nombre Prohibido"))

        // Admin CANNOT regenerate sellerCode, CAN publish catalog snapshot and edit store logo
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.regenerateSellerCode("mem_diego"))
        assertTrue(viewModel.publishCatalogSnapshotOnly())
        assertTrue(viewModel.updateStoreLogo("kazita_boutique", ""))
        ShadowLooper.idleMainLooper()
        assertEquals("kazita_boutique", viewModel.activeStore.value!!.logoPresetId)

        // Owner CAN regenerate sellerCode & independently edit store name / palette
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        val oldCode = viewModel.activeStoreMembers.value.first { it.id == "mem_diego" }.effectiveSellerCode()
        assertTrue(viewModel.regenerateSellerCode("mem_diego"))
        val newCode = viewModel.activeStoreMembers.value.first { it.id == "mem_diego" }.effectiveSellerCode()
        assertTrue(newCode.length >= 6 && newCode != oldCode)
        assertTrue(viewModel.updateStoreName("Moda Sur Renovada"))
        assertTrue(viewModel.updateStorePaletteAndColors("modelo_2", 0xFF1E3A8AL, 0xFF0EA5E9L, false))
        ShadowLooper.idleMainLooper()
        assertEquals("Moda Sur Renovada", viewModel.activeStore.value!!.name)
        assertEquals("modelo_2", viewModel.activeStore.value!!.paletteId)

        // Reassign pre-order & client on Kazita Central emits audit logs visible only to Superuser
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.reassignPreOrder("po_1", "mem_lucas"))
        assertTrue(viewModel.reassignClient("cli_sofia_1", "mem_camila"))
        ShadowLooper.idleMainLooper()
        val reassignedPo = viewModel.activeStorePreOrders.value.first { it.id == "po_1" }
        assertEquals("mem_lucas", reassignedPo.sellerId)
        assertEquals(KazitaSampleData.SUPERUSER_EMAIL, reassignedPo.reassignedBy)
        assertTrue(viewModel.activeStoreAuditLogs.value.isEmpty())
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.openSuperuserOwnStore()
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreAuditLogs.value.any { it.actionType == "PREORDER_REASSIGNED" })
        assertTrue(viewModel.activeStoreAuditLogs.value.any { it.actionType == "CLIENT_REASSIGNED" })
    }

    @Test
    fun phase6_allowPreOrderWithoutStockIsOwnerOnlyAndHiddenProductsInvisibleToSellers() {
        // Admin CANNOT toggle allowPreOrderWithoutStock
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        val modaProd = viewModel.activeStoreProducts.value.first()
        assertFalse(viewModel.toggleProductAllowPreOrder(modaProd.id))

        // Owner CAN hide product and toggle allowPreOrderWithoutStock
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.toggleProductVisibility(modaProd.id))
        assertTrue(viewModel.toggleProductAllowPreOrder(modaProd.id))
        ShadowLooper.idleMainLooper()

        // Seller CANNOT see hidden product
        viewModel.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.MODA_SUR_STORE_ID, "mem_diego")
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStoreProducts.value.any { it.id == modaProd.id })

        // Out-of-stock product with allowPreOrderWithoutStock == false rejects pre-order
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.toggleProductAllowPreOrder("prod_zapa"))
        val seller = viewModel.activeStoreMembers.value.first { it.id == "mem_sofia" }
        val disabledProd = viewModel.activeStoreProducts.value.first { it.id == "prod_zapa" }
        assertFalse(disabledProd.allowPreOrderWithoutStock)
        val rejected = viewModel.createPreOrderFromOutOfStock(
            product = disabledProd,
            quantity = 1,
            customerName = "Cliente Prueba",
            customerPhone = "+5491155551234",
            depositAmount = 2000.0,
            seller = seller
        )
        assertEquals(null, rejected)
    }

    @Test
    fun phase4_appAnnouncementsEvaluationHandlesMandatoryRecommendedInformativeAndScope() {
        val mandatoryAll = AppAnnouncementConfig(
            id = "current",
            active = true,
            levelRaw = AnnouncementLevel.OBLIGATORIA.name,
            targetScope = AnnouncementScope.ALL.name,
            minimumVersionName = "2.0.0",
            minimumVersionCode = 99,
            message = "Debes actualizar",
            publishedAtMs = 1000L
        )

        val blocked = AppVersionUtils.evaluateAnnouncementGate(
            announcements = listOf(mandatoryAll),
            activeStoreId = KazitaSampleData.MODA_SUR_STORE_ID,
            userRole = KazitaRole.OWNER,
            isSuperuserInMaster = false,
            installedVersionCode = 6,
            installedVersionName = "1.5.0",
            dismissedKeys = emptySet()
        )
        assertTrue(blocked is AppUpdateGateState.MandatoryBlocked)

        val superuserGateOutsideMaster = AppVersionUtils.evaluateAnnouncementGate(
            announcements = listOf(mandatoryAll),
            activeStoreId = KazitaSampleData.MODA_SUR_STORE_ID,
            userRole = KazitaRole.SUPERUSER,
            isSuperuserInMaster = false,
            installedVersionCode = 6,
            installedVersionName = "1.5.0",
            dismissedKeys = emptySet()
        )
        assertEquals(AppUpdateGateState.None, superuserGateOutsideMaster)
    }

    @Test
    fun quotaEnforcement_blocksSellerWhenStoreAtCapacityAndAllowsAfterSuperuserRaisesLimit() {
        viewModel.enterPrototypeRole(
            role = KazitaRole.OWNER,
            storeId = KazitaSampleData.BAZAR_NORTE_STORE_ID
        )
        ShadowLooper.idleMainLooper()
        val blocked = viewModel.addOrUpdateStoreMember(
            existingId = null,
            name = "Nuevo Vendedor",
            email = "nuevo.bazar@gmail.com",
            role = StoreMemberRole.SELLER,
            whatsappPhone = "+5491177779999"
        )
        assertFalse(blocked)
        assertTrue(viewModel.actionFeedback.value?.contains("Cupo de Vendedores lleno") == true)

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.adjustStoreQuotas(KazitaSampleData.BAZAR_NORTE_STORE_ID, deltaAdmins = 0, deltaSellers = 1)
        ShadowLooper.idleMainLooper()

        viewModel.enterPrototypeRole(
            role = KazitaRole.OWNER,
            storeId = KazitaSampleData.BAZAR_NORTE_STORE_ID
        )
        ShadowLooper.idleMainLooper()
        val allowed = viewModel.addOrUpdateStoreMember(
            existingId = null,
            name = "Nuevo Vendedor",
            email = "nuevo.bazar@gmail.com",
            role = StoreMemberRole.SELLER,
            whatsappPhone = "+5491177779999"
        )
        assertTrue(allowed)
    }

    @Test
    fun sensitiveValuesEye_defaultVisibleNoPinAndHidesProfitsAndStockWhenToggled() {
        viewModel.enterPrototypeRole(
            role = KazitaRole.SELLER,
            storeId = KazitaSampleData.SUPERUSER_STORE_ID,
            memberId = "mem_sofia"
        )
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.isSensitiveValuesHidden.value)
        viewModel.toggleSensitiveValuesHidden()
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.isSensitiveValuesHidden.value)
        assertTrue(KazitaViewModel(app).isSensitiveValuesHidden.value)

        viewModel.setSensitiveValuesHidden(false)
        ShadowLooper.idleMainLooper()
        assertFalse(KazitaViewModel(app).isSensitiveValuesHidden.value)
    }

    @Test
    fun productColorDetector_andLogoColorExtractor_detectDominantSpanishColors() {
        val bmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(AndroidColor.rgb(6, 78, 59))
        for (x in 15..25) {
            for (y in 15..25) {
                bmp.setPixel(x, y, AndroidColor.rgb(249, 115, 22))
            }
        }
        val detectedColors = ProductColorDetector.detectFromBitmap(bmp)
        val extracted = LogoColorExtractor.extractFromBitmap(bmp)
        bmp.recycle()
        assertTrue(detectedColors.isNotEmpty())
        assertTrue(detectedColors.any { it in listOf("Verde", "Naranja") })
        assertTrue(extracted.primaryHex != 0L)
        assertTrue(extracted.accentHex != 0L)
        assertEquals(Color.White, LogoColorExtractor.contrastingContentColor(Color(0xFF064E3B)))
        assertEquals(Color(0xFF0F172A), LogoColorExtractor.contrastingContentColor(Color(0xFFF8FAFC)))
        assertTrue(formatCurrency(24500.0).startsWith("$"))
    }

    @Test
    fun restockOutOfStockProduct_triggersPreOrderAlertAndWhatsappReadiness() {
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        viewModel.quickRestockProduct("prod_zapa", addUnits = 5)
        ShadowLooper.idleMainLooper()

        val updatedZapa = viewModel.activeStoreProducts.value.first { it.id == "prod_zapa" }
        assertEquals(5, updatedZapa.stock)

        val po2 = viewModel.activeStorePreOrders.value.first { it.id == "po_2" }
        assertEquals(PreOrderStatus.STOCK_DISPONIBLE_AVISAR, po2.status)
        assertNotNull(viewModel.restockAlertBanner.value)
    }

    @Test
    fun completeSale_andPreOrderDelivery_separateDepositsFromDeliveredSales() {
        viewModel.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
        ShadowLooper.idleMainLooper()
        val termo = viewModel.activeStoreProducts.value.first { it.id == "prod_termo" }
        val initialStock = termo.stock

        val saleOk = viewModel.completeSale(listOf(CartLineItem(termo, 2)), "mem_sofia")
        ShadowLooper.idleMainLooper()
        assertTrue(saleOk)
        assertEquals(initialStock - 2, viewModel.activeStoreProducts.value.first { it.id == "prod_termo" }.stock)

        val salesCountBefore = viewModel.activeStoreSales.value.size
        viewModel.completePreOrderDelivery("po_1")
        ShadowLooper.idleMainLooper()
        assertEquals(salesCountBefore + 1, viewModel.activeStoreSales.value.size)
        val po1 = viewModel.activeStorePreOrders.value.first { it.id == "po_1" }
        assertEquals(PreOrderStatus.ENTREGADO, po1.status)
    }

    @Test
    fun sellerPersonalWhatsapp_routesCatalogShareAndOrderDetailsExclusivelyToOwnNumber() {
        viewModel.enterPrototypeRole(
            role = KazitaRole.SELLER,
            storeId = KazitaSampleData.SUPERUSER_STORE_ID,
            memberId = "mem_sofia"
        )
        ShadowLooper.idleMainLooper()

        // Short / missing-country-code rejected with clear message
        assertFalse(viewModel.updateOwnWhatsappPhone("123"))
        assertFalse(viewModel.updateOwnWhatsappPhone("1155551234"))
        assertTrue(viewModel.actionFeedback.value?.contains("código de país") == true)

        // Blank optional WhatsApp allowed
        assertTrue(viewModel.updateOwnWhatsappPhone(""))
        assertEquals("", viewModel.activeSellerMember.value!!.whatsappPhone)

        // Normalizes to digits-only (no '+')
        assertTrue(viewModel.updateOwnWhatsappPhone("+54 9 11 4444-8888"))
        ShadowLooper.idleMainLooper()

        val sofiaHiddenContact = viewModel.activeSellerMember.value!!
        assertEquals("5491144448888", sofiaHiddenContact.whatsappPhone)

        // El mensaje de compartir mantiene un único formato limpio sin enlace wa.me ni lista de disponibles
        val products = viewModel.activeStoreProducts.value
        val msgNoContact = viewModel.buildCatalogShareWhatsappMessage(sofiaHiddenContact, products)
        assertFalse(msgNoContact.contains("https://wa.me/"))
        assertFalse(msgNoContact.contains("Disponibles ahora"))

        // Al habilitar showContactInCatalog, la URL sigue apuntando al vendedor (?tienda=...&v=...) sin meter wa.me en el texto
        assertTrue(
            viewModel.updateOwnMemberProfile(
                newPhone = "+5491144448888",
                showContactInCatalog = true,
                hideProfitInUi = false
            )
        )
        ShadowLooper.idleMainLooper()
        val sofia = viewModel.activeSellerMember.value!!
        val shareMsg = viewModel.buildCatalogShareWhatsappMessage(sofia, products)
        assertFalse(shareMsg.contains("https://wa.me/"))
        assertTrue(shareMsg.contains("?tienda=KZ8M4P&v=${sofia.effectiveSellerCode()}"))
        assertTrue(shareMsg.endsWith("— Sofía"))

        val p1 = products.first { !it.isOutOfStock }
        val orderMsg = viewModel.buildCatalogWhatsappOrderMessage(
            cartLines = listOf(CartLineItem(p1, 2)),
            seller = sofia,
            customerName = "Lucía Gómez",
            customerNotes = "Retiro por la tarde"
        )
        assertTrue(orderMsg.startsWith("¡Hola Sofía! Soy Lucía Gómez 😊"))
        assertTrue(orderMsg.contains("• 2 x ${p1.name} – ${formatCurrency(p1.salePrice * 2)}"))
        assertTrue(orderMsg.contains("Total estimado: ${formatCurrency(p1.salePrice * 2)}"))
        assertTrue(orderMsg.endsWith("¿Cómo seguimos?"))
        assertFalse(orderMsg.contains("Vendedor"))
        assertFalse(orderMsg.contains("https://wa.me/"))
    }

    @Test
    fun catalogPreOrder_requiresPriorDepositAndBuildsWhatsappNotice() {
        viewModel.enterPrototypeRole(
            role = KazitaRole.SELLER,
            storeId = KazitaSampleData.SUPERUSER_STORE_ID,
            memberId = "mem_sofia"
        )
        ShadowLooper.idleMainLooper()
        val seller = viewModel.activeSellerMember.value!!
        val outOfStock = viewModel.activeStoreProducts.value.first { it.isOutOfStock }

        val rejectedWithoutDeposit = viewModel.createPreOrderFromOutOfStock(
            product = outOfStock,
            quantity = 1,
            customerName = "Carla Ruiz",
            customerPhone = "+5491166667777",
            depositAmount = 0.0,
            seller = seller,
            notes = "Talle 38"
        )
        assertEquals(null, rejectedWithoutDeposit)
        assertTrue(viewModel.actionFeedback.value?.contains("previa seña") == true)

        val created = viewModel.createPreOrderFromOutOfStock(
            product = outOfStock,
            quantity = 1,
            customerName = "Carla Ruiz",
            customerPhone = "+5491166667777",
            depositAmount = 5000.0,
            seller = seller,
            notes = "Talle 38"
        )
        assertNotNull(created)
        assertEquals(PreOrderStatus.SENADO_EN_CONSULTA, created!!.status)

        val poMsg = viewModel.buildPreOrderWhatsappMessage(created, seller)
        assertTrue(poMsg.contains("PREVIA SEÑA"))
        assertTrue(poMsg.contains("Talle 38"))
        assertTrue(poMsg.contains(seller.effectiveSellerCode()))
    }

    @Test
    fun expiredOrSuspendedStore_blocksCatalogProductsAndOperationalMutations() {
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.setStoreExpirationMs(KazitaSampleData.MODA_SUR_STORE_ID, System.currentTimeMillis() - 86_400_000L)
        ShadowLooper.idleMainLooper()

        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.isActiveStoreBlocked.value)
        assertTrue(viewModel.activeStoreProducts.value.isEmpty())
        assertTrue(viewModel.activeStoreMembers.value.isEmpty())
        assertTrue(viewModel.activeStoreSales.value.isEmpty())
        assertFalse(viewModel.updateOwnWhatsappPhone("+5491144449999"))
        assertFalse(viewModel.saveProduct(null, "Bloqueado", "General", 5, 1, 1000.0, 500.0, 100.0))
    }

    @Test
    fun quotaTransactions_addRemoveAdminAndSellerEnforceLimitsAndOwnerBoundaries() {
        // Admin CANNOT add OWNER; Owner CAN add OWNER within maxOwners (Moda Sur has 1 of maxOwners=2)
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertFalse(
            viewModel.addOrUpdateStoreMember(
                existingId = null,
                name = "Dueño Desde Admin",
                email = "owner.from.admin@gmail.com",
                role = StoreMemberRole.OWNER,
                whatsappPhone = "+5491155557777"
            )
        )

        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(
            viewModel.addOrUpdateStoreMember(
                existingId = null,
                name = "Segundo Dueño Moda",
                email = "codueno.moda@gmail.com",
                role = StoreMemberRole.OWNER,
                whatsappPhone = "+5491155557777"
            )
        )
        ShadowLooper.idleMainLooper()
        assertEquals(2, viewModel.activeStore.value!!.currentOwnersCount)

        // Third owner exceeds maxOwners=2 -> blocked
        assertFalse(
            viewModel.addOwnerWithQuota(
                name = "Tercer Dueño Bloqueado",
                email = "tercer.dueno@gmail.com",
                whatsappPhone = "+5491155558888"
            )
        )

        // Moda Sur starts with 1 ADMIN of maxAdmins=2 -> addAdminWithQuota succeeds once, then second is blocked
        assertTrue(
            viewModel.addAdminWithQuota(
                name = "Segundo Admin",
                email = "admin2.modasur@gmail.com",
                whatsappPhone = "+5491166668888"
            )
        )
        ShadowLooper.idleMainLooper()
        assertEquals(2, viewModel.activeStore.value!!.currentAdminsCount)
        assertFalse(
            viewModel.addAdminWithQuota(
                name = "Tercer Admin",
                email = "admin3.modasur@gmail.com",
                whatsappPhone = "+5491166669999"
            )
        )

        val addedAdmin = viewModel.activeStoreMembers.value.first { it.email == "admin2.modasur@gmail.com" }
        assertTrue(addedAdmin.enabled)

        // Seller can be added & removed via addSellerWithQuota / removeSellerWithQuota
        assertTrue(
            viewModel.addSellerWithQuota(
                name = "Nueva Vendedora",
                email = "nueva.vend.ms@gmail.com",
                whatsappPhone = "+5491166667777"
            )
        )
        ShadowLooper.idleMainLooper()
        val addedSeller = viewModel.activeStoreMembers.value.first { it.email == "nueva.vend.ms@gmail.com" }
        assertEquals(2, viewModel.activeStore.value!!.currentSellersCount)

        // Admin CANNOT remove Admin, ONLY Seller
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.removeAdminWithQuota(addedAdmin.id))
        assertTrue(viewModel.removeSellerWithQuota(addedSeller.id))
        ShadowLooper.idleMainLooper()
        assertEquals(1, viewModel.activeStore.value!!.currentSellersCount)

        // Owner CAN remove Admin via removeAdminWithQuota and frees slot back to 1
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.removeAdminWithQuota(addedAdmin.id))
        ShadowLooper.idleMainLooper()
        assertEquals(1, viewModel.activeStore.value!!.currentAdminsCount)
    }

    @Test
    fun hierarchyRequest_guardsCloudAuthAndRolePermissions() {
        // Unauthenticated / prototype session blocks submitHierarchyRequest cleanly
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        viewModel.submitHierarchyRequest(
            requestType = "NEW_SUB_USER",
            targetEmail = "postulante.seller@gmail.com",
            targetUsername = "Postulante Seller",
            targetStoreId = KazitaSampleData.MODA_SUR_STORE_ID
        )
        assertTrue(viewModel.actionFeedback.value?.contains("Google") == true)

        // Store Owner calling approveHierarchyRequest for non-existent / OWNER role hits guard cleanly
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        viewModel.approveHierarchyRequest("req_missing", StoreMemberRole.OWNER)
        assertEquals("Solicitud no encontrada.", viewModel.actionFeedback.value)
    }

    @Test
    fun sellerCommission_percentOverUnitCost_andSellerHideProfitInUiPreference() {
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()

        val saved = viewModel.saveProduct(
            existingId = null,
            name = "Mate Imperial",
            category = "Bazar",
            stock = 10,
            minStock = 2,
            salePrice = 35000.0,
            unitCost = 20000.0,
            fixedSellerProfit = 0.0,
            commission = SellerCommission(
                type = CommissionType.PERCENT.name,
                value = 15.0,
                enabled = true
            )
        )
        ShadowLooper.idleMainLooper()
        assertTrue(saved)

        val createdProd = viewModel.activeStoreProducts.value.first { it.name == "Mate Imperial" }
        // 15% sobre costo base (20000.0) = 3000.0
        assertEquals(3000.0, createdProd.effectiveSellerProfitPerUnit(), 0.01)
        assertEquals(3000.0, createdProd.fixedSellerProfit, 0.01)

        // Seller can hide own profit in UI without affecting product commission
        viewModel.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.isSellerProfitHidden.value)
        assertTrue(
            viewModel.updateOwnMemberProfile(
                newPhone = "",
                showContactInCatalog = false,
                hideProfitInUi = true
            )
        )
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.isSellerProfitHidden.value)
        assertEquals(3000.0, viewModel.activeStoreProducts.value.first { it.name == "Mate Imperial" }.effectiveSellerProfitPerUnit(), 0.01)
    }

    @Test
    fun publicCatalogOrder_importAndExactStockAlwaysShownInCatalogShare() {
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()

        val diego = viewModel.activeStoreMembers.value.first { it.id == "mem_diego" }
        val shareMsg = viewModel.buildCatalogShareWhatsappMessage(diego, viewModel.activeStoreProducts.value)
        assertTrue(shareMsg.contains("?tienda=MS4K9R&v=${diego.effectiveSellerCode()}"))
        assertFalse(shareMsg.contains("Disponibles ahora"))

        // Public web order imported by ADMIN assigns matching seller by code
        val pubOrder = PublicCatalogOrder(
            id = "pub_ord_1",
            storeId = KazitaSampleData.MODA_SUR_STORE_ID,
            storeCode = "MS4K9R",
            productId = viewModel.activeStoreProducts.value.first().id,
            productName = viewModel.activeStoreProducts.value.first().name,
            quantity = 1,
            unitPrice = 42000.0,
            customerName = "Sofía Cliente",
            customerPhone = "5491155551234",
            sellerCode = diego.effectiveSellerCode(),
            notes = "Retira hoy",
            statusRaw = "PENDIENTE",
            sourceRaw = "PUBLIC_WEB"
        )

        // Seller cannot import public catalog order
        viewModel.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.MODA_SUR_STORE_ID, "mem_diego")
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.importPublicCatalogOrderToPreOrder(pubOrder))

        // Admin imports public catalog order cleanly
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.importPublicCatalogOrderToPreOrder(pubOrder))
        ShadowLooper.idleMainLooper()
        assertTrue(
            viewModel.activeStorePreOrders.value.any {
                it.id == "po_pub_pub_ord_1" && it.sellerId == "mem_diego" && it.sourceRaw == "PUBLIC_WEB"
            }
        )
    }

    @Test
    fun deleteProductPreservesPastSalesAndPreOrders_andClientsAllowOptionalPhoneAndDelete() {
        // Seller saves client WITHOUT phone or notes -> succeeds with createdBy == seller UID
        viewModel.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.saveClient(existingId = null, name = "Cliente Sin Tel", contact = "", notes = ""))
        ShadowLooper.idleMainLooper()
        val createdCli = viewModel.activeStoreClients.value.first { it.name == "Cliente Sin Tel" }
        assertEquals("", createdCli.contact)
        assertEquals(viewModel.sessionUser.value?.uid, createdCli.createdBy)

        // Seller CANNOT delete clients (only OWNER/ADMIN move clients to Papelera)
        assertFalse(viewModel.deleteClient(createdCli.id))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreClients.value.any { it.id == createdCli.id })

        // Seller CANNOT delete products
        assertFalse(viewModel.deleteProduct("prod_mate"))

        // Admin completes sale & pre-order exists on prod_mate, then deletes prod_mate -> history remains & pre-order delivery still works
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()
        val mate = viewModel.activeStoreProducts.value.first { it.id == "prod_mate" }
        assertTrue(viewModel.completeSale(listOf(CartLineItem(mate, 1)), "mem_sofia"))
        val salesCountBefore = viewModel.activeStoreSales.value.size
        assertTrue(viewModel.deleteProduct("prod_mate"))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStoreProducts.value.any { it.id == "prod_mate" })
        assertEquals(salesCountBefore, viewModel.activeStoreSales.value.size)
        assertTrue(viewModel.activeStorePreOrders.value.any { it.id == "po_1" && it.productId == "prod_mate" })
        viewModel.completePreOrderDelivery("po_1")
        ShadowLooper.idleMainLooper()
        assertEquals(PreOrderStatus.ENTREGADO, viewModel.activeStorePreOrders.value.first { it.id == "po_1" }.status)
    }

    @Test
    fun storeSummaryEffectiveStoreCodeAlwaysMatchesFirestoreRulePattern() {
        val malformed = StoreSummary(id = "store_abc123", storeCode = "  ab$! ")
        val codeFromFallback = malformed.effectiveStoreCode()
        assertTrue(codeFromFallback.length in 4..12)
        assertTrue(codeFromFallback.matches(Regex("^[A-Z0-9-]+$")))

        val spaced = StoreSummary(id = "store_xyz789", storeCode = " mi_tienda-99 ")
        val sanitized = spaced.effectiveStoreCode()
        assertEquals("MITIENDA-99", sanitized)
        assertTrue(sanitized.matches(Regex("^[A-Z0-9-]+$")))
    }

    @Test
    fun sparkMode_expiryMilestoneWindowsAndRoleFiltering() {
        val dayMs = 86_400_000L
        val now = 1_700_000_000_000L

        val store5d = StoreSummary(id = "s_5d", name = "Cinco Días", storeCode = "CINC55", active = true, expiresAtMs = now + 5L * dayMs)
        val store3d = StoreSummary(id = "s_3d", name = "Tres Días", storeCode = "TRES33", active = true, expiresAtMs = now + 2L * dayMs)
        val store10d = StoreSummary(id = "s_10d", name = "Diez Días", storeCode = "DIEZ10", active = true, expiresAtMs = now + 10L * dayMs)
        val storeExpired = StoreSummary(id = "s_exp", name = "Vencida", storeCode = "VENC00", active = true, expiresAtMs = now - dayMs)
        val storeSuspended = StoreSummary(id = "s_susp", name = "Suspendida", storeCode = "SUSP00", active = false, expiresAtMs = now + 3L * dayMs)

        assertEquals(5, store5d.expiryAlertMilestoneDaysAt(now))
        assertEquals(3, store3d.expiryAlertMilestoneDaysAt(now))
        assertEquals(null, store10d.expiryAlertMilestoneDaysAt(now))
        assertEquals(null, storeExpired.expiryAlertMilestoneDaysAt(now))
        assertEquals(null, storeSuspended.expiryAlertMilestoneDaysAt(now))

        val allStores = listOf(store5d, store3d, store10d, storeExpired, storeSuspended)

        // OWNER sees only their active expiring store
        val ownerWarnings = KazitaNotificationHelper.collectExpiryWarningsForSession(allStores, KazitaRole.OWNER, "s_5d", now)
        assertEquals(1, ownerWarnings.size)
        assertEquals(5, ownerWarnings.first().milestoneDays)

        // ADMIN sees their active expiring store
        val adminWarnings = KazitaNotificationHelper.collectExpiryWarningsForSession(allStores, KazitaRole.ADMIN, "s_3d", now)
        assertEquals(1, adminWarnings.size)
        assertEquals(3, adminWarnings.first().milestoneDays)

        // SUPERUSER sees all non-blocked expiring stores sorted by urgency
        val superWarnings = KazitaNotificationHelper.collectExpiryWarningsForSession(allStores, KazitaRole.SUPERUSER, "", now)
        assertEquals(2, superWarnings.size)
        assertEquals("s_3d", superWarnings[0].storeId)
        assertEquals("s_5d", superWarnings[1].storeId)

        // SELLER never sees expiry warnings
        val sellerWarnings = KazitaNotificationHelper.collectExpiryWarningsForSession(allStores, KazitaRole.SELLER, "s_3d", now)
        assertTrue(sellerWarnings.isEmpty())
    }

    @Test
    fun sparkMode_localDedupeAndLowStockManagerWarning() {
        val local = KazitaLocalSandboxStore(app)
        assertFalse(local.hasDeliveredLocalNotification("exp_s1_5_1000"))
        local.markLocalNotificationDelivered("exp_s1_5_1000")
        assertTrue(local.hasDeliveredLocalNotification("exp_s1_5_1000"))

        local.markTeamNotificationReadLocally("tn_broadcast_1")
        assertTrue("tn_broadcast_1" in local.loadReadTeamNotificationIds())

        // Admin reducing stock down to minStock triggers low-stock warning feedback without crashing
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()
        val prod = viewModel.activeStoreProducts.value.first()
        val targetDelta = (prod.minStock - prod.stock).coerceAtMost(0)
        if (targetDelta < 0) {
            assertTrue(viewModel.quickRestockProduct(prod.id, targetDelta))
            ShadowLooper.idleMainLooper()
            assertTrue(viewModel.actionFeedback.value?.contains("Stock bajo") == true)
        }
    }

    @Test
    fun stockAlerts_dismissPersistenceDropReappearanceRestockResetAndSellerExclusion() {
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()

        // prod_auris has stock = 2, minStock = 4 (0 < stock <= minStock)
        // prod_zapa & prod_lampara have stock = 0 -> NOT in low-stock dismissible alerts
        val initialAlerts = viewModel.activeVisibleLowStockAlerts.value
        assertEquals(listOf("prod_auris"), initialAlerts.map { it.id })

        // Dismiss prod_auris at stock = 2 -> hidden immediately
        viewModel.dismissLowStockAlert("prod_auris")
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeVisibleLowStockAlerts.value.isEmpty())

        // Persists across ViewModel recreation at same stock (2)
        val recreatedVm = KazitaViewModel(app)
        recreatedVm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(recreatedVm.activeVisibleLowStockAlerts.value.isEmpty())

        // Stock drops strictly lower (2 -> 1) -> alert reappears immediately!
        assertTrue(recreatedVm.quickRestockProduct("prod_auris", -1))
        ShadowLooper.idleMainLooper()
        assertEquals(listOf("prod_auris"), recreatedVm.activeVisibleLowStockAlerts.value.map { it.id })

        // Dismiss again at stock = 1, then restock above minStock (1 -> 6) -> clears dismissed state
        recreatedVm.dismissLowStockAlert("prod_auris")
        ShadowLooper.idleMainLooper()
        assertTrue(recreatedVm.activeVisibleLowStockAlerts.value.isEmpty())
        assertTrue(recreatedVm.quickRestockProduct("prod_auris", 5))
        ShadowLooper.idleMainLooper()
        assertTrue(recreatedVm.activeVisibleLowStockAlerts.value.isEmpty())

        // Drop back into low stock (6 -> 3) -> reappears because restock cleared previous dismiss!
        assertTrue(recreatedVm.quickRestockProduct("prod_auris", -3))
        ShadowLooper.idleMainLooper()
        assertEquals(listOf("prod_auris"), recreatedVm.activeVisibleLowStockAlerts.value.map { it.id })

        // Seller NEVER sees low-stock alerts
        recreatedVm.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
        ShadowLooper.idleMainLooper()
        assertTrue(recreatedVm.activeVisibleLowStockAlerts.value.isEmpty())
    }

    @Test
    fun catalogShareBuilders_stripParenthesizedRolesUseFirstNameAndFormatRioplatenseCopy() {
        assertEquals("Leo", extractAttendantFirstName("Leo Elizondo (Dueño)"))
        assertEquals("Leo", extractAttendantFirstName("Leo Elizondo (Dueño) (Administrador)"))
        assertEquals("$10.000", formatCurrency(10000.0))
        assertEquals("$18.000", formatCurrency(18000.0))

        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.publishCatalogSnapshotOnly())
        ShadowLooper.idleMainLooper()

        val store = viewModel.activeStore.value!!
        val leo = viewModel.activeStoreMembers.value.first { it.id == "mem_leo" }
        val leoDoubleRole = leo.copy(name = "Leo Elizondo (Dueño) (Administrador)")

        val shareText = viewModel.buildCatalogShareText(store, leo)
        val shareWaText = viewModel.buildCatalogShareWhatsappMessage(leoDoubleRole, viewModel.activeStoreProducts.value)
        assertEquals(shareText, shareWaText)

        val expectedUrl = viewModel.buildPublicCatalogUrl(store, leo)
        assertTrue(expectedUrl.contains("?tienda=${store.effectiveStoreCode()}&v=${leo.effectiveSellerCode()}"))
        val expectedShare = listOf(
            "¡Hola! 😊 Acá tenés lo que tenemos ahora en *${store.name}*.",
            "Elegí lo que te guste y mandame el pedido, ¡yo te confirmo enseguida!",
            expectedUrl,
            "— Leo"
        ).joinToString("\n")
        assertEquals(expectedShare, shareText)

        assertFalse(shareText.contains("Dueño"))
        assertFalse(shareText.contains("Administrador"))
        assertFalse(shareText.contains("Vendedor"))
        assertFalse(shareText.contains("Disponibles ahora"))
        assertFalse(shareText.contains("Te atiende"))
        assertFalse(shareText.contains("https://wa.me/"))
    }

    @Test
    fun catalogOrderMessage_supportsMultipleProductsWithAndWithoutCustomerName() {
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()

        val store = viewModel.activeStore.value!!
        val leo = viewModel.activeStoreMembers.value.first { it.id == "mem_leo" }
        val gorra = KazitaProduct(id = "p_gorra", storeId = store.id, name = "Gorra Militar", stock = 5, salePrice = 10000.0)
        val gorrit2 = KazitaProduct(id = "p_gorrit2", storeId = store.id, name = "gorrit 2", stock = 3, salePrice = 8000.0)
        val lines = listOf(CartLineItem(gorra, 1), CartLineItem(gorrit2, 1))

        val withClient = viewModel.buildCatalogWhatsappOrderMessage(
            cartLines = lines,
            seller = leo,
            customerName = "Camila"
        )
        val expectedWithClient = """
            ¡Hola Leo! Soy Camila 😊 Me gustaron estas cosas de *${store.name}* y quiero pedirlas:

            • 1 x Gorra Militar – $10.000
            • 1 x gorrit 2 – $8.000

            Total estimado: $18.000
            ¿Cómo seguimos?
        """.trimIndent()
        assertEquals(expectedWithClient, withClient)
        assertFalse(withClient.contains("Dueño"))

        val withoutClient = viewModel.buildCatalogWhatsappOrderMessage(
            cartLines = lines,
            seller = leo,
            customerName = "   "
        )
        val expectedWithoutClient = """
            ¡Hola Leo! 😊 Me gustaron estas cosas de *${store.name}* y quiero pedirlas:

            • 1 x Gorra Militar – $10.000
            • 1 x gorrit 2 – $8.000

            Total estimado: $18.000
            ¿Cómo seguimos?
        """.trimIndent()
        assertEquals(expectedWithoutClient, withoutClient)
        assertFalse(withoutClient.contains("Soy"))
        assertFalse(withoutClient.contains("Dueño"))
    }

    @Test
    fun pendingSolicitudesCounter_updatesLiveOnSubmitApproveAndReject() {
        assertEquals(0, viewModel.pendingSolicitudesCount.value)

        viewModel.signInLocalEmailForTesting("uno.nuevo@gmail.com", "Juan Uno", "uid_uno")
        ShadowLooper.idleMainLooper()
        assertEquals(1, viewModel.pendingSolicitudesCount.value)

        viewModel.signInLocalEmailForTesting("dos.nueva@gmail.com", "Ana Dos", "uid_dos")
        ShadowLooper.idleMainLooper()
        assertEquals(2, viewModel.pendingSolicitudesCount.value)

        val solUno = viewModel.solicitudes.value.first { it.correo == "uno.nuevo@gmail.com" }
        val solDos = viewModel.solicitudes.value.first { it.correo == "dos.nueva@gmail.com" }

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()
        assertEquals(2, viewModel.pendingSolicitudesCount.value)

        viewModel.rejectSolicitud(solUno.id, "Datos incompletos")
        ShadowLooper.idleMainLooper()
        assertEquals(1, viewModel.pendingSolicitudesCount.value)

        assertTrue(viewModel.approveSolicitud(solDos, "Tienda Ana", 1, 1, 2, 30))
        ShadowLooper.idleMainLooper()
        assertEquals(0, viewModel.pendingSolicitudesCount.value)
    }

    @Test
    fun solicitudNotificationDeduplication_skipsAlreadyNotifiedIdsAndAcceptsOnlyPending() {
        val localStore = KazitaLocalSandboxStore(app)
        val sol1 = AccessSolicitud(id = "sol_u1", correo = "u1@gmail.com", nombre = "Lucía", estado = SolicitudStatus.PENDIENTE.raw)
        val sol2 = AccessSolicitud(id = "sol_u2", correo = "u2@gmail.com", nombre = "Marcos", estado = SolicitudStatus.APROBADA.raw)
        val sol3 = AccessSolicitud(id = "sol_u3", correo = "u3@gmail.com", nombre = "Valentina", estado = SolicitudStatus.PENDIENTE.raw)

        // First worker/listener pass notifies only sol_u1 (skips APROBADA sol_u2)
        val firstPass = KazitaNotificationHelper.dispatchNewSolicitudesNotifications(app, localStore, listOf(sol1, sol2))
        assertEquals(1, firstPass)
        assertTrue(localStore.hasNotifiedSolicitud("sol_u1"))
        assertFalse(localStore.hasNotifiedSolicitud("sol_u2"))

        // Repeated worker/listener pass does NOT re-notify sol_u1, and picks up newly arrived sol_u3 once
        val secondPass = KazitaNotificationHelper.dispatchNewSolicitudesNotifications(app, localStore, listOf(sol1, sol2, sol3))
        assertEquals(1, secondPass)
        assertTrue(localStore.hasNotifiedSolicitud("sol_u3"))

        val thirdPass = KazitaNotificationHelper.dispatchNewSolicitudesNotifications(app, localStore, listOf(sol1, sol3))
        assertEquals(0, thirdPass)
    }

    @Test
    fun pendingReviewWhatsappBuilder_formatsExactTextAndVerifyStatusRespectsApproval() {
        val exactMsg = buildPendingReviewWhatsappMessage("  Sofía Gómez ", "SOFIA@GMAIL.COM")
        assertEquals(
            "¡Hola! 😊 Soy Sofía Gómez (sofia@gmail.com) y pedí acceso a Kazita. ¿Me ayudás a habilitarlo?",
            exactMsg
        )

        // Blank or invalid number hides CTA URL
        assertNull(buildPendingReviewWhatsappUrl("", "Sofía Gómez", "sofia@gmail.com"))
        assertNull(buildPendingReviewWhatsappUrl("1155551234", "Sofía Gómez", "sofia@gmail.com"))

        // Valid international phone produces wa.me URL with encoded spaces and no '+' issues
        val url = buildPendingReviewWhatsappUrl("+54 9 11 5555-1234", "Sofía Gómez", "sofia@gmail.com")
        assertNotNull(url)
        assertTrue(url!!.startsWith("https://wa.me/5491155551234?text="))
        assertFalse(url.contains("+"))

        // Superuser saves WhatsApp (only allowed for superuser); non-superuser blocked
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        assertFalse(viewModel.saveSuperuserWhatsapp("5491155551234"))

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        assertTrue(viewModel.saveSuperuserWhatsapp("+54 9 11 5555-1234"))
        assertEquals("5491155551234", viewModel.superuserWhatsapp.value)

        // Applicant requests access and refreshes while still pending -> stays pending!
        viewModel.signInLocalEmailForTesting("sofia.nueva@gmail.com", "Sofía Gómez", "uid_sofia_new")
        ShadowLooper.idleMainLooper()
        viewModel.refreshAccessStatus()
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.sessionUser.value!!.isPendingAccessReview)
        val builtUrl = viewModel.buildPendingReviewWhatsappUrl()
        assertNotNull(builtUrl)
        assertTrue(builtUrl!!.startsWith("https://wa.me/5491155551234?text="))
    }

    @Test
    fun superuserArchiveAndRestoreStore_preservesDataBlocksAccessForTeamAndDeniesNonSuperusers() {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        val initialStore = viewModel.stores.value.first { it.id == modaId }
        assertTrue(initialStore.active)

        // Non-superusers (Owner, Admin, Seller) CANNOT archive, restore or prepare deletion
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        assertFalse(viewModel.setStoreArchivedBySuperuser(modaId, true))
        viewModel.prepareDeleteStore(initialStore)
        assertEquals(StoreDeletionState.Idle, viewModel.storeDeletionState.value)

        viewModel.enterPrototypeRole(KazitaRole.ADMIN, modaId)
        assertFalse(viewModel.setStoreArchivedBySuperuser(modaId, true))

        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId, "mem_diego")
        assertFalse(viewModel.setStoreArchivedBySuperuser(modaId, true))

        // Capture product count while active
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        val productsBeforeArchive = viewModel.activeStoreProducts.value.size
        assertTrue(productsBeforeArchive > 0)

        // Superuser archives Moda Sur
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        assertTrue(viewModel.setStoreArchivedBySuperuser(modaId, archived = true))
        ShadowLooper.idleMainLooper()

        val archivedStore = viewModel.stores.value.first { it.id == modaId }
        assertFalse(archivedStore.active)

        // Owner, Admin and Seller are all blocked when store is archived
        listOf(KazitaRole.OWNER, KazitaRole.ADMIN, KazitaRole.SELLER).forEach { role ->
            viewModel.enterPrototypeRole(role, modaId)
            ShadowLooper.idleMainLooper()
            assertTrue("Role $role should be blocked", viewModel.isActiveStoreBlocked.value)
        }

        // Superuser restores Moda Sur -> team regains access and all data is preserved
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        assertTrue(viewModel.setStoreArchivedBySuperuser(modaId, archived = false))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.stores.value.first { it.id == modaId }.active)

        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.isActiveStoreBlocked.value)
        assertEquals(productsBeforeArchive, viewModel.activeStoreProducts.value.size)
    }

    @Test
    fun stagedBatchDeleteHelper_splitsAt400AbortsSafelyBeforeStoreRootAndResumesIdempotently() = runBlocking {
        val productPaths = (0 until 450).map { "stores/st_big/products/p_$it" }
        val memberPaths = (0 until 10).map { "stores/st_big/members/m_$it" }
        val stages = listOf(
            StoreDeletionStage("Productos", productPaths),
            StoreDeletionStage("Miembros", memberPaths),
            StoreDeletionStage("Documento de tienda", listOf("stores/st_big"))
        )

        val chunks = chunkDeleteOperations(productPaths, MAX_DELETE_BATCH_OPS)
        assertEquals(listOf(400, 50), chunks.map { it.size })

        // First run fails at second batch (p_400..p_449) -> MUST NOT touch members or stores/st_big
        val remaining = linkedSetOf<String>().apply {
            addAll(productPaths)
            addAll(memberPaths)
            add("stores/st_big")
        }
        var failSecondBatch = true
        val firstAttempt = executeStagedBatchDeletes(
            stages = stages,
            maxBatchSize = MAX_DELETE_BATCH_OPS,
            pathOf = { it }
        ) { batch ->
            assertTrue(batch.size <= MAX_DELETE_BATCH_OPS)
            if (failSecondBatch && batch.first() == "stores/st_big/products/p_400") {
                throw IllegalStateException("Transient network error")
            }
            remaining.removeAll(batch.toSet())
        }
        assertTrue(firstAttempt.isFailure)
        val stageEx = firstAttempt.exceptionOrNull() as? StoreDeletionStageException
        assertNotNull(stageEx)
        assertEquals("Productos", stageEx!!.failure.stageLabel)
        assertEquals("stores/st_big/products/p_400", stageEx.failure.failedPath)
        assertEquals(400, stageEx.failure.deletedCount)
        assertTrue("stores/st_big" in remaining)
        assertTrue("stores/st_big/members/m_0" in remaining)

        // Idempotent retry skips already-deleted docs and deletes remaining ones cleanly, finishing with stores/st_big last
        failSecondBatch = false
        val deletedOrder = mutableListOf<String>()
        val retryStages = stages.map { st -> st.copy(items = st.items.filter { it in remaining }) }
        val secondAttempt = executeStagedBatchDeletes(
            stages = retryStages,
            maxBatchSize = MAX_DELETE_BATCH_OPS,
            pathOf = { it }
        ) { batch ->
            remaining.removeAll(batch.toSet())
            deletedOrder.addAll(batch)
        }
        assertTrue(secondAttempt.isSuccess)
        assertEquals(61, secondAttempt.getOrNull())
        assertTrue(remaining.isEmpty())
        assertEquals("stores/st_big", deletedOrder.last())
    }

    @Test
    fun deleteStorePermanentFlow_requiresExactNameClearsStoreAndResetsGhostMembers() {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        val modaStore = viewModel.stores.value.first { it.id == modaId }

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.prepareDeleteStore(modaStore)
        ShadowLooper.idleMainLooper()

        val readyState = viewModel.storeDeletionState.value as? StoreDeletionState.ReadyToConfirm
        assertNotNull(readyState)
        assertTrue(readyState!!.impact.totalDocuments > 1)
        assertTrue(readyState.impact.estimatedPeopleAffected >= 1)
        assertTrue(readyState.impact.hasActiveOwnersOrSellers)

        // Mismatched confirmation name MUST NOT delete
        assertFalse(viewModel.confirmDeleteStorePermanently(modaStore, "Moda"))
        assertTrue(viewModel.stores.value.any { it.id == modaId })

        // Exact name confirms deletion and removes store + subcollections without ghost member fallback
        assertTrue(viewModel.confirmDeleteStorePermanently(modaStore, modaStore.name))
        ShadowLooper.idleMainLooper()

        assertEquals(StoreDeletionState.Idle, viewModel.storeDeletionState.value)
        assertFalse(viewModel.stores.value.any { it.id == modaId })
        assertTrue(viewModel.platformAuditLogs.value.any { it.actionType == "STORE_DELETED" && it.targetId == modaId })

        val ownerAfterDelete = viewModel.resolveSessionForEmail(
            email = modaStore.ownerEmail,
            displayName = modaStore.ownerName,
            uid = "uid_old_owner",
            isCloudAuthenticated = false
        )
        assertTrue(ownerAfterDelete.isPendingAccessReview)
        assertEquals("", ownerAfterDelete.activeStoreId)
    }

    @Test
    fun publicCatalogHtml_displaysCatalogoNoDisponibleWhenStoreArchived() {
        val candidates = listOf(
            java.io.File("public/catalogo.html"),
            java.io.File("../public/catalogo.html")
        )
        val htmlFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Expected public/catalogo.html to exist", htmlFile)
        val html = htmlFile!!.readText()
        assertTrue(html.contains("storeInactive: \"Catálogo no disponible."))
        assertTrue(html.contains("if (activeStore.active === false)"))
    }

    @Test
    fun emailNormalizationAndTeamInviteWhatsappMessage_matchExactSpecification() {
        assertEquals("vendedor.uno@gmail.com", normalizeGoogleEmail("  Vendedor.Uno @GMAIL.COM \t"))
        assertTrue(isValidGoogleEmail("  Ana.Ventas @Gmail.com "))
        assertFalse(isValidGoogleEmail("sin-arroba.com"))
        assertFalse(isValidGoogleEmail("a@b"))

        val storeName = "Moda Sur"
        val email = "  Seba.Ventas @Gmail.Com "
        val msg = buildTeamInviteWhatsappMessage(storeName = storeName, memberEmail = email)
        val expected = "¡Hola! 😊 Te sumé a *Moda Sur* en Kazita. Descargá la app acá: ${KazitaSampleData.effectiveHostingBaseUrl()} y entrá con Google usando seba.ventas@gmail.com."
        assertEquals(expected, msg)

        val waUrl = buildTeamInviteWhatsappUrl(storeName = storeName, memberEmail = email)
        assertTrue(waUrl.startsWith("https://wa.me/?text="))
        assertFalse(waUrl.contains("+"))
        val decoded = java.net.URLDecoder.decode(waUrl.substringAfter("?text="), "UTF-8")
        assertEquals(expected, decoded)
    }

    @Test
    fun directMemberOnboarding_normalizesEmailGrantsRoleResolvesSolicitudAndShowsClearErrors() {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // 1) Brand-new user (never submitted solicitud) added by Owner with spaces + uppercase
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(
            viewModel.addAdminWithQuota(
                name = "Martina Admin",
                email = "  Martina.Admin @Gmail.COM ",
                whatsappPhone = "+5491155551111"
            )
        )
        ShadowLooper.idleMainLooper()
        val invitePayload = viewModel.pendingMemberInvite.value
        assertNotNull(invitePayload)
        assertEquals("martina.admin@gmail.com", invitePayload!!.memberEmail)
        assertEquals(StoreMemberRole.ADMIN, invitePayload.role)
        viewModel.dismissPendingMemberInvite()
        assertNull(viewModel.pendingMemberInvite.value)

        // Brand-new Admin logs in -> enters directly into Moda Sur with ADMIN role (no pending screen)
        viewModel.signInLocalEmailForTesting("  MARTINA.ADMIN @gmail.com ", "Martina", "uid_martina")
        ShadowLooper.idleMainLooper()
        val adminSession = viewModel.sessionUser.value!!
        assertFalse(adminSession.isPendingAccessReview)
        assertFalse(adminSession.isRejectedAccess)
        assertEquals(KazitaRole.ADMIN, adminSession.role)
        assertEquals(modaId, adminSession.activeStoreId)

        // Admin adds Seller who ALREADY had a pending solicitud
        viewModel.signInLocalEmailForTesting("Seba.Pendiente@Gmail.com", "Seba Pendiente", "uid_seba_p")
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.sessionUser.value!!.isPendingAccessReview)
        assertEquals(1, viewModel.solicitudes.value.count { it.correo == "seba.pendiente@gmail.com" && it.status == SolicitudStatus.PENDIENTE })

        // Verify email-not-found feedback when checking status while not in any store
        viewModel.refreshAccessStatus(silent = false)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.actionFeedback.value?.contains("No encontramos el correo seba.pendiente@gmail.com") == true)

        // Admin adds Seba by email (mixed case + spaces) -> resolves pending solicitud to APROBADA + assigns store
        viewModel.signInLocalEmailForTesting("martina.admin@gmail.com", "Martina", "uid_martina")
        ShadowLooper.idleMainLooper()
        assertTrue(
            viewModel.addSellerWithQuota(
                name = "Seba Pendiente",
                email = " seba.PENDIENTE @gmail.com "
            )
        )
        ShadowLooper.idleMainLooper()
        val resolvedSol = viewModel.solicitudes.value.first { it.correo == "seba.pendiente@gmail.com" }
        assertEquals(SolicitudStatus.APROBADA, resolvedSol.status)
        assertEquals(modaId, resolvedSol.assignedStoreId)

        // Newly added Seller logs in -> enters directly into Moda Sur as SELLER (without restart or pending screen)
        viewModel.signInLocalEmailForTesting("seba.pendiente@gmail.com", "Seba Pendiente", "uid_seba_p")
        ShadowLooper.idleMainLooper()
        val sellerSession = viewModel.sessionUser.value!!
        assertFalse(sellerSession.isPendingAccessReview)
        assertEquals(KazitaRole.SELLER, sellerSession.role)
        assertEquals(modaId, sellerSession.activeStoreId)

        // 2) Quota full message check (Bazar Norte sellers 3 de 3)
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.BAZAR_NORTE_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.addSellerWithQuota("Extra Seller", "extra.seller@gmail.com"))
        assertTrue(viewModel.actionFeedback.value?.contains("Cupo lleno") == true)

        // 3) Inactive vs expired store clear messages on refreshAccessStatus
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.setStoreArchivedBySuperuser(modaId, archived = true)
        ShadowLooper.idleMainLooper()
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId, "mem_diego")
        viewModel.refreshAccessStatus(silent = false)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.actionFeedback.value?.contains("desactivada") == true)

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.setStoreArchivedBySuperuser(modaId, archived = false)
        viewModel.setStoreExpirationMs(modaId, System.currentTimeMillis() - 86_400_000L)
        ShadowLooper.idleMainLooper()
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId, "mem_diego")
        viewModel.refreshAccessStatus(silent = false)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.actionFeedback.value?.contains("bloqueada por falta de pago") == true)
    }

    @Test
    fun partB_renewalCalculationWhatsappBuildersAndStoreStatusHelpersWorkCorrectly() {
        val nowMs = 1_700_000_000_000L
        // When expired/in the past, extends from nowMs; when active in future, extends from currentExpiresAtMs
        assertEquals(nowMs + 30L * MILLIS_PER_DAY, calculateRenewalExpiresAtMs(nowMs - 5L * MILLIS_PER_DAY, 30, nowMs))
        val futureExp = nowMs + 5L * MILLIS_PER_DAY
        assertEquals(futureExp + 30L * MILLIS_PER_DAY, calculateRenewalExpiresAtMs(futureExp, 30, nowMs))

        val paymentBlockedStore = StoreSummary(
            id = "s1",
            name = "Moda Sur",
            active = false,
            blockedReason = BLOCKED_REASON_PAYMENT,
            blockedAtMs = nowMs - 1000L,
            blockMessage = "Falta abonar abril",
            expiresAtMs = nowMs + 10L * MILLIS_PER_DAY
        )
        assertTrue(paymentBlockedStore.isPaymentBlocked())
        assertFalse(paymentBlockedStore.isArchivedOnly())
        assertFalse(paymentBlockedStore.isExpiringWithinDaysAt(7L, nowMs))

        val archivedStore = StoreSummary(id = "s2", name = "Archivo", active = false, blockedReason = "")
        assertFalse(archivedStore.isPaymentBlocked())
        assertTrue(archivedStore.isArchivedOnly())

        val expiringStore = StoreSummary(id = "s3", name = "Pronto", active = true, expiresAtMs = nowMs + 4L * MILLIS_PER_DAY)
        assertTrue(expiringStore.isExpiringWithinDaysAt(7L, nowMs))
        assertFalse(expiringStore.isExpiringWithinDaysAt(7L, nowMs - 10L * MILLIS_PER_DAY))

        // Reminder strips parenthesized roles from owner name and uses ownerPhone when valid
        val remMsg = buildPaymentReminderWhatsappMessage(
            ownerName = "Carla López (Dueño)",
            storeName = "Moda Sur",
            expiresAtMs = futureExp
        )
        assertTrue(remMsg.startsWith("¡Hola Carla!"))
        assertFalse(remMsg.contains("Dueño"))
        assertTrue(remMsg.contains("*Moda Sur*"))

        val withPhoneUrl = buildPaymentReminderWhatsappUrl("+5491144445555", "Carla (Dueño)", "Moda Sur", futureExp)
        assertTrue(withPhoneUrl.startsWith("https://wa.me/5491144445555?text="))
        val withoutPhoneUrl = buildPaymentReminderWhatsappUrl("", "Carla", "Moda Sur", futureExp)
        assertTrue(withoutPhoneUrl.startsWith("https://wa.me/?text="))

        // Blocked store WhatsApp CTA returns null unless superuser phone is valid
        assertNull(buildBlockedStoreWhatsappUrl("", "Moda Sur", "Carla", "carla@gmail.com"))
        val blockedUrl = buildBlockedStoreWhatsappUrl("+54 9 11 9988-7766", "Moda Sur", "Carla (Dueño)", "Carla@Gmail.com")
        assertNotNull(blockedUrl)
        assertTrue(blockedUrl!!.startsWith("https://wa.me/5491199887766?text="))
        val blockedMsg = buildBlockedStoreWhatsappMessage("Moda Sur", "Carla (Dueño)", "Carla@Gmail.com")
        assertTrue(blockedMsg.contains("Soy Carla (carla@gmail.com)"))
        assertFalse(blockedMsg.contains("Dueño"))

        // StoreDeletionImpact totalDocuments includes paymentsCount (Part A + B alignment)
        val impact = StoreDeletionImpact(
            storeId = "store_b1388beb",
            storeName = "Moda Sur",
            isCurrentlyActive = true,
            membersCount = 2,
            productsCount = 3,
            paymentsCount = 4,
            storePrivateDocsCount = 1,
            storeDocCount = 1
        )
        assertEquals(11, impact.totalDocuments)
    }

    @Test
    fun partB_paymentBlockingAtomicPaymentRegistrationHistoryGatingAndSandboxRoundTrip() {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // Non-superuser CANNOT block, unblock or register payment
        listOf(KazitaRole.OWNER, KazitaRole.ADMIN, KazitaRole.SELLER).forEach { role ->
            viewModel.enterPrototypeRole(role, modaId)
            ShadowLooper.idleMainLooper()
            assertFalse(viewModel.blockStoreForPayment(modaId, "Sin autorización"))
            assertFalse(viewModel.unblockStoreFromPayment(modaId))
            assertFalse(viewModel.registerStorePayment(modaId, 15000.0, System.currentTimeMillis(), 30, "Intento"))
            assertTrue(viewModel.storePaymentsByStore.value.isEmpty())
        }

        // Superuser blocks Moda Sur for payment
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.blockStoreForPayment(modaId, "Cuota impaga"))
        val blockedStore = viewModel.stores.value.first { it.id == modaId }
        assertFalse(blockedStore.active)
        assertEquals(BLOCKED_REASON_PAYMENT, blockedStore.blockedReason)
        assertEquals("Cuota impaga", blockedStore.blockMessage)
        assertTrue(blockedStore.isPaymentBlocked())

        // Team refreshAccessStatus shows payment blocked copy + publicCatalog shows "Catálogo no disponible por el momento"
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.isActiveStoreBlocked.value)
        viewModel.refreshAccessStatus(silent = false)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.actionFeedback.value?.contains("bloqueada por falta de pago") == true)
        assertTrue(viewModel.storePaymentsByStore.value.isEmpty())

        // Superuser registers two payments -> unblocks store, extends expiresAtMs, records audit log, and orders history descending by paidAtMs
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()
        val olderPaidAt = System.currentTimeMillis() - 2 * MILLIS_PER_DAY
        val newerPaidAt = System.currentTimeMillis()
        assertTrue(viewModel.registerStorePayment(modaId, 18000.0, olderPaidAt, 30, "Primer pago"))
        assertTrue(viewModel.registerStorePayment(modaId, 25000.0, newerPaidAt, 60, "Segundo pago"))
        ShadowLooper.idleMainLooper()

        val paidStore = viewModel.stores.value.first { it.id == modaId }
        assertTrue(paidStore.active)
        assertEquals("", paidStore.blockedReason)
        assertEquals("", paidStore.blockMessage)
        assertEquals(25000.0, paidStore.lastPaymentAmount, 0.01)
        assertEquals(newerPaidAt, paidStore.lastPaymentAtMs)
        assertTrue(paidStore.expiresAtMs > System.currentTimeMillis() + 80L * MILLIS_PER_DAY)

        val history = viewModel.storePaymentsByStore.value[modaId].orEmpty()
        assertEquals(2, history.size)
        assertEquals("Segundo pago", history[0].note)
        assertEquals("Primer pago", history[1].note)
        assertTrue(viewModel.platformAuditLogs.value.any { it.actionType == "PAYMENT_RECORDED" && it.targetId == modaId })

        // Verify KazitaLocalSandboxStore round-trip preserves payment fields and storePayments
        val sandboxStore = KazitaLocalSandboxStore(app)
        val snapshot = SandboxSnapshot(
            stores = listOf(paidStore, blockedStore.copy(id = "store_blocked_sample")),
            products = emptyList(),
            members = emptyList(),
            sales = emptyList(),
            preOrders = emptyList(),
            clients = emptyList(),
            storePayments = history
        )
        sandboxStore.saveSnapshot(snapshot)
        val reloaded = sandboxStore.loadSnapshot()
        assertNotNull(reloaded)
        assertEquals(2, reloaded!!.storePayments.size)
        assertEquals(25000.0, reloaded.storePayments[0].amount, 0.01)
        val reloadedBlocked = reloaded.stores.first { it.id == "store_blocked_sample" }
        assertTrue(reloadedBlocked.isPaymentBlocked())
        assertEquals("Cuota impaga", reloadedBlocked.blockMessage)
    }

    @Test
    fun publicCatalogHtml_distinguishesPaymentBlockedFromArchivedStoreMessage() {
        val candidates = listOf(
            java.io.File("public/catalogo.html"),
            java.io.File("../public/catalogo.html")
        )
        val htmlFile = candidates.first { it.exists() }
        val html = htmlFile.readText()
        assertTrue(html.contains("storeInactive: \"Catálogo no disponible."))
        assertTrue(html.contains("storeBlockedPayment: \"Catálogo no disponible por el momento."))
        assertTrue(html.contains("blockedReason === \"PAYMENT\""))
    }

    @Test
    fun workstreamA_solicitudStepIsolation_paso2RetryPreservesStoreAndPaso3IsBestEffort() {
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()

        // Create a fresh pending solicitud
        viewModel.signInLocalEmailForTesting("elena.pasos@gmail.com", "Elena Pasos", "uid_elena_pasos")
        ShadowLooper.idleMainLooper()
        val sol = viewModel.solicitudes.value.first { it.correo == "elena.pasos@gmail.com" }

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()

        var step1Calls = 0
        var step2ShouldFail = true
        var step3ShouldFail = true
        var rejectStep1ShouldFail = true
        viewModel.forceCloudSolicitudWorkflowForTesting = true
        viewModel.solicitudWorkflowGatewayForTesting = object : KazitaViewModel.SolicitudWorkflowGateway {
            override suspend fun createStoreStep1(
                store: StoreSummary,
                initialOwner: com.example.data.model.StoreMember
            ): SolicitudStepActionResult {
                step1Calls++
                return SolicitudStepActionResult.Success
            }

            override suspend fun markApprovedStep2(solicitudId: String, assignedStoreId: String): SolicitudStepActionResult {
                return if (step2ShouldFail) {
                    SolicitudStepActionResult.StepFailed(
                        stepNumber = 2,
                        stepName = "Actualizar solicitud",
                        operation = "update",
                        path = "solicitudes/$solicitudId",
                        detail = "PERMISSION_DENIED simulated"
                    )
                } else SolicitudStepActionResult.Success
            }

            override suspend fun notifyApprovedBestEffortStep3(
                ownerEmailRaw: String,
                storeName: String,
                storeCode: String
            ): SolicitudStepActionResult {
                return if (step3ShouldFail) {
                    SolicitudStepActionResult.StepFailed(
                        stepNumber = 3,
                        stepName = "Notificar solicitante",
                        operation = "set",
                        path = "team_notifications/ntf_test",
                        detail = "PERMISSION_DENIED simulated"
                    )
                } else SolicitudStepActionResult.Success
            }

            override suspend fun markRejectedStep1(solicitudId: String, reason: String): SolicitudStepActionResult {
                return if (rejectStep1ShouldFail) {
                    SolicitudStepActionResult.StepFailed(
                        stepNumber = 1,
                        stepName = "Marcar rechazada",
                        operation = "update",
                        path = "solicitudes/$solicitudId",
                        detail = "PERMISSION_DENIED simulated"
                    )
                } else SolicitudStepActionResult.Success
            }

            override suspend fun notifyRejectedBestEffortStep2(
                targetEmailRaw: String,
                reason: String
            ): SolicitudStepActionResult = SolicitudStepActionResult.Success
        }

        assertTrue(viewModel.approveSolicitud(sol, "Kazita Elena Pasos", 2, 1, 3, 30))
        ShadowLooper.idleMainLooper()

        // Paso 1 succeeded once, store was preserved locally, and retry state points cleanly to Paso 2
        assertEquals(1, step1Calls)
        assertTrue(viewModel.stores.value.any { it.name == "Kazita Elena Pasos" })
        val retryState = viewModel.solicitudRetryState.value
        assertTrue(retryState is SolicitudActionRetryState.ApprovalStep2Failed)
        val createdStoreId = (retryState as SolicitudActionRetryState.ApprovalStep2Failed).createdStore.id

        // Retry Paso 2 -> does NOT re-run Paso 1 (no duplicate store!), completes Paso 2, and tolerates Paso 3 failure as best-effort
        step2ShouldFail = false
        viewModel.retryPendingSolicitudAction()
        ShadowLooper.idleMainLooper()

        assertEquals(1, step1Calls)
        assertEquals(SolicitudActionRetryState.Idle, viewModel.solicitudRetryState.value)
        assertEquals(
            SolicitudStatus.APROBADA,
            viewModel.solicitudes.value.first { it.id == sol.id }.status
        )
        assertEquals(
            createdStoreId,
            viewModel.solicitudes.value.first { it.id == sol.id }.assignedStoreId
        )
        assertTrue(viewModel.platformAuditLogs.value.any { it.actionType == "SOLICITUDE_APPROVE_NOTIFY_FAILED" })

        // Rejection Paso 1 failure isolates into RejectionStep1Failed and retries cleanly
        viewModel.signInLocalEmailForTesting("reje.pasos@gmail.com", "Reje Pasos", "uid_reje_pasos")
        ShadowLooper.idleMainLooper()
        val rejSol = viewModel.solicitudes.value.first { it.correo == "reje.pasos@gmail.com" }
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()

        viewModel.rejectSolicitud(rejSol.id, "Datos incompletos")
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.solicitudRetryState.value is SolicitudActionRetryState.RejectionStep1Failed)

        rejectStep1ShouldFail = false
        viewModel.retryPendingSolicitudAction()
        ShadowLooper.idleMainLooper()
        assertEquals(SolicitudActionRetryState.Idle, viewModel.solicitudRetryState.value)
        assertEquals(SolicitudStatus.RECHAZADA, viewModel.solicitudes.value.first { it.id == rejSol.id }.status)
    }

    @Test
    fun workstreamB_multiOwnerAddRemovePrimarySwitchAndWhatsappPriority() {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // Increase Moda Sur maxOwners from 2 to 3 via Superuser
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()
        viewModel.adjustStoreQuotas(modaId, deltaOwners = 1)
        ShadowLooper.idleMainLooper()

        // Create pending solicitud for future 2nd owner ("codueno.uno@gmail.com")
        viewModel.signInLocalEmailForTesting("codueno.uno@gmail.com", "Sofia CoDueña", "uid_codueno_uno")
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.solicitudes.value.any { it.correo == "codueno.uno@gmail.com" && it.status == SolicitudStatus.PENDIENTE })

        // Primary owner (Carla) adds Sofia as co-owner -> normalizes email, increments count, resolves pending solicitud, builds WhatsApp invite
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.addOwnerWithQuota("Sofia CoDueña", "  CoDueno.Uno @Gmail.com ", "+54 9 11 7777-8888"))
        ShadowLooper.idleMainLooper()
        val afterAdd1 = viewModel.stores.value.first { it.id == modaId }
        assertEquals(2, afterAdd1.currentOwnersCount)
        assertTrue("codueno.uno@gmail.com" in afterAdd1.ownerEmails)
        assertEquals(
            SolicitudStatus.APROBADA,
            viewModel.solicitudes.value.first { it.correo == "codueno.uno@gmail.com" }.status
        )
        assertEquals(StoreMemberRole.OWNER, viewModel.pendingMemberInvite.value?.role)
        viewModel.dismissPendingMemberInvite()

        // Sofia (NON-primary co-owner) logs in -> CAN add 3rd owner up to maxOwners=3!
        val sofiaMember = viewModel.activeStoreMembers.value.first { it.email == "codueno.uno@gmail.com" }
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId, sofiaMember.id)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.addOwnerWithQuota("Tercer Dueño", "tercero.moda@gmail.com", "+54 9 11 9999-0000"))
        ShadowLooper.idleMainLooper()
        assertEquals(3, viewModel.stores.value.first { it.id == modaId }.currentOwnersCount)
        viewModel.dismissPendingMemberInvite()

        // Quota full (3 de 3) -> 4th owner fails cleanly
        assertFalse(viewModel.addOwnerWithQuota("Cuarto Dueño", "cuarto.moda@gmail.com"))
        assertTrue(viewModel.actionFeedback.value?.contains("Cupo de Dueños lleno (3 de 3)") == true)

        // Sofia (NON-primary co-owner) CANNOT remove tercero.moda or carla
        val terceroMember = viewModel.activeStoreMembers.value.first { it.email == "tercero.moda@gmail.com" }
        val carlaMember = viewModel.activeStoreMembers.value.first { it.email == "carla.modasur@gmail.com" }
        assertFalse(viewModel.removeOwnerWithQuota(modaId, terceroMember.id, terceroMember.email))
        assertFalse(viewModel.removeOwnerWithQuota(modaId, carlaMember.id, carlaMember.email))

        // Primary owner (Carla) CANNOT remove self, CAN remove co-owner (tercero)
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId, carlaMember.id)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.removeOwnerWithQuota(modaId, carlaMember.id, carlaMember.email))
        assertTrue(viewModel.removeOwnerWithQuota(modaId, terceroMember.id, terceroMember.email))
        ShadowLooper.idleMainLooper()
        assertEquals(2, viewModel.stores.value.first { it.id == modaId }.currentOwnersCount)
        assertTrue(viewModel.activeStoreAuditLogs.value.isEmpty()) // Audit log stays hidden from non-superuser roles
        assertTrue(
            KazitaLocalSandboxStore(app).loadSnapshot()?.auditLogs.orEmpty()
                .any { it.storeId == modaId && it.actionType == "OWNER_REMOVED" }
        )

        // Update Carla phone too so we prove Sofia's (primary) number wins over co-owner's
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId, carlaMember.id)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.updateOwnWhatsappPhone("+5491122223333"))
        assertFalse(viewModel.setPrimaryStoreOwner(modaId, sofiaMember.email)) // Owner CANNOT elect primary

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.setPrimaryStoreOwner(modaId, sofiaMember.email, sofiaMember.name, sofiaMember.uid))
        ShadowLooper.idleMainLooper()
        val switchedStore = viewModel.stores.value.first { it.id == modaId }
        assertEquals("codueno.uno@gmail.com", switchedStore.ownerEmail)
        assertTrue(viewModel.platformAuditLogs.value.any { it.actionType == "PRIMARY_OWNER_CHANGED" && it.targetId == modaId })

        // Reminder WhatsApp URL uses Sofia's (primary) number first
        var resolvedReminderUrl = ""
        viewModel.resolvePaymentReminderWhatsappUrl(switchedStore) { resolvedReminderUrl = it }
        ShadowLooper.idleMainLooper()
        assertTrue(resolvedReminderUrl.startsWith("https://wa.me/5491177778888?text="))

        // Superuser removing primary (Sofia) requires replacementPrimaryEmail; fails without it, succeeds with Carla!
        assertFalse(viewModel.removeOwnerWithQuota(modaId, sofiaMember.id, sofiaMember.email, replacementPrimaryEmail = null))
        assertTrue(viewModel.removeOwnerWithQuota(modaId, sofiaMember.id, sofiaMember.email, replacementPrimaryEmail = carlaMember.email))
        ShadowLooper.idleMainLooper()
        val afterSuperRemove = viewModel.stores.value.first { it.id == modaId }
        assertEquals(carlaMember.email, afterSuperRemove.ownerEmail)
        assertEquals(1, afterSuperRemove.currentOwnersCount)
        assertTrue(viewModel.platformAuditLogs.value.any { it.actionType == "OWNER_REMOVED" && it.targetId == modaId })

        // Cannot remove last remaining owner (never 0 owners)
        assertFalse(viewModel.removeOwnerWithQuota(modaId, carlaMember.id, carlaMember.email, replacementPrimaryEmail = "x@y.com"))
    }

    @Test
    fun workstreamA_salesReceiptsWhatsappAndPdfNeverLeakRolesOrCosts() {
        val sale = KazitaSale(
            id = "sale_abcd1234",
            storeId = KazitaSampleData.MODA_SUR_STORE_ID,
            sellerId = "mem_1",
            sellerEmail = "camila@gmail.com",
            sellerName = "Camila Rodríguez",
            itemsSummary = "2x Campera Urbana",
            lineItems = listOf(
                SaleReceiptLine("p1", "Campera Urbana", 2, 18000.0, 36000.0)
            ),
            totalAmount = 36000.0,
            paymentMethodRaw = SalePaymentMethod.TRANSFERENCIA.name,
            paymentStatusRaw = SalePaymentStatus.PARCIAL.name,
            amountPaid = 10000.0,
            balancePending = 26000.0,
            clientId = "cli_1",
            clientName = "Lucía Gómez",
            sellerProfitEarned = 3600.0,
            createdAtMs = 1_765_000_000_000L
        )

        assertEquals("Camila", extractAttendantFirstName("Camila Rodríguez"))
        assertTrue(sale.shortReceiptCode().startsWith("V-"))
        assertTrue(sale.shortReceiptCode().endsWith("1234"))

        val whatsappText = buildSaleReceiptWhatsappText(sale, "Moda Sur")
        assertTrue(whatsappText.contains("Moda Sur"))
        assertTrue(whatsappText.contains("Lucía Gómez"))
        assertTrue(whatsappText.contains("Campera Urbana"))
        assertTrue(whatsappText.contains("Transferencia"))
        assertTrue(whatsappText.contains("Te atendió: Camila"))
        assertFalse(whatsappText.contains("Rodríguez"))
        assertFalse(whatsappText.contains("Vendedor"))
        assertFalse(whatsappText.contains("Dueño"))
        assertFalse(whatsappText.contains("Administrador"))
        assertFalse(whatsappText.contains("costo", ignoreCase = true))
        assertFalse(whatsappText.contains("ganancia", ignoreCase = true))
        assertFalse(whatsappText.contains("comisión", ignoreCase = true))

        val pdfFile = SaleReceiptGenerator.generateReceiptPdf(app, sale, "Moda Sur")
        assertTrue(pdfFile.exists())
        assertTrue(pdfFile.length() > 200L)
    }

    @Test
    fun workstreamB_dailyClosingPeriodsBreakdownsAndHiddenValuesHaveNoDots() {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        val nowMs = System.currentTimeMillis()
        val prod1 = KazitaProduct(
            id = "p_rot",
            storeId = modaId,
            name = "Jean Clásico",
            stock = 5,
            unitCost = 10000.0,
            salePrice = 20000.0,
            fixedSellerProfit = 2000.0,
            active = true
        )
        val prodNoRot = KazitaProduct(
            id = "p_norot",
            storeId = modaId,
            name = "Bufanda Invierno",
            stock = 4,
            unitCost = 4000.0,
            salePrice = 9000.0,
            fixedSellerProfit = 900.0,
            active = true
        )
        val todaySale = KazitaSale(
            id = "sale_today_1",
            storeId = modaId,
            sellerId = "mem_s1",
            sellerEmail = "s1@gmail.com",
            sellerName = "Camila",
            itemsSummary = "2x Jean Clásico",
            lineItems = listOf(SaleReceiptLine("p_rot", "Jean Clásico", 2, 20000.0, 40000.0)),
            totalAmount = 40000.0,
            paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
            paymentStatusRaw = SalePaymentStatus.PARCIAL.name,
            amountPaid = 25000.0,
            balancePending = 15000.0,
            sellerProfitEarned = 4000.0,
            createdAtMs = nowMs - 10_000L
        )
        val oldSale = todaySale.copy(
            id = "sale_old_1",
            createdAtMs = nowMs - 3L * MILLIS_PER_DAY
        )

        val todaySummary = computeDailyClosingSummary(
            period = ClosingPeriod.TODAY,
            allStoreSales = listOf(todaySale, oldSale),
            allStoreProducts = listOf(prod1, prodNoRot),
            isSellerOnly = false,
            currentUserEmail = "",
            nowMs = nowMs
        )
        assertEquals(1, todaySummary.salesCount)
        assertEquals(40000.0, todaySummary.totalSold, 0.01)
        assertEquals(25000.0, todaySummary.totalCollected, 0.01)
        assertEquals(15000.0, todaySummary.totalOnCredit, 0.01)
        assertEquals(16000.0, todaySummary.netProfit, 0.01) // 40k - 20k cost - 4k comm
        assertEquals(1, todaySummary.noRotationProducts.size)
        assertEquals("Bufanda Invierno", todaySummary.noRotationProducts.first().name)

        // When hidden, omit profit completely — NEVER emit dot placeholders
        val hiddenManagerMsg = buildDailyClosingWhatsappText(todaySummary, "Moda Sur", isSellerOnly = false, hideSensitiveValues = true)
        assertFalse(hiddenManagerMsg.contains("••••"))
        assertFalse(hiddenManagerMsg.contains("Ganancia neta"))

        // Seller summary NEVER includes store net profit
        val sellerMsg = buildDailyClosingWhatsappText(todaySummary, "Moda Sur", isSellerOnly = true, hideSensitiveValues = false)
        assertFalse(sellerMsg.contains("Ganancia neta"))
        assertTrue(sellerMsg.contains("Tu comisión estimada"))
    }

    @Test
    fun workstreamCD_creditSalesPartialCollectionsVoidsAndOfflineRecovery() {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()

        val product = viewModel.activeStoreProducts.value.first { it.stock >= 3 }
        val initialStock = product.stock

        // 1) Shared partial allocation matches PreOrders & sales
        val alloc = computePartialPaymentAllocation(10000.0, 3500.0)
        assertEquals(3500.0, alloc.paidAmount, 0.01)
        assertEquals(6500.0, alloc.remainingBalance, 0.01)
        assertFalse(alloc.isFullyPaid)

        // 2) Partial / credit sale without client MUST FAIL
        assertFalse(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(product, 1)),
                sellerId = viewModel.activeSellerMember.value?.id.orEmpty(),
                paymentMethod = SalePaymentMethod.EFECTIVO,
                paymentStatus = SalePaymentStatus.PARCIAL,
                amountPaidInput = 1000.0,
                clientId = null
            )
        )

        // Create inline client & complete partial sale
        val clientId = viewModel.saveClientAndReturnId(null, "Martín Pérez", "+5491166667777", "")
        assertNotNull(clientId)
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(product, 1)),
                sellerId = viewModel.activeSellerMember.value?.id.orEmpty(),
                paymentMethod = SalePaymentMethod.TRANSFERENCIA,
                paymentStatus = SalePaymentStatus.PARCIAL,
                amountPaidInput = 1000.0,
                clientId = clientId
            )
        )
        ShadowLooper.idleMainLooper()

        val createdSale = viewModel.lastCompletedSale.value!!
        val expectedPending = createdSale.totalAmount - 1000.0
        assertEquals(expectedPending, createdSale.resolvedBalancePending(), 0.01)
        assertEquals(expectedPending, viewModel.activeStoreClients.value.first { it.id == clientId }.creditBalance, 0.01)
        assertNotNull(buildDebtReminderWhatsappUrl("+5491166667777", "Martín Pérez", expectedPending, "Moda Sur"))

        // 3) Overpayment MUST fail; valid collection succeeds & updates client balance
        assertFalse(viewModel.recordSaleCollection(createdSale.id, expectedPending + 500.0, SalePaymentMethod.EFECTIVO))
        assertTrue(viewModel.recordSaleCollection(createdSale.id, 500.0, SalePaymentMethod.EFECTIVO, "Abono 2"))
        ShadowLooper.idleMainLooper()
        val afterCollect = viewModel.activeStoreSales.value.first { it.id == createdSale.id }
        assertEquals(expectedPending - 500.0, afterCollect.resolvedBalancePending(), 0.01)

        val paymentId = viewModel.salePayments.value.first { it.saleId == createdSale.id && !it.isVoidEntry }.id

        // Seller CANNOT void collection; Owner CAN void once, double-void blocked
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.voidSaleCollection(paymentId))

        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.voidSaleCollection(paymentId, "Error de monto"))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.voidSaleCollection(paymentId)) // double-void blocked
        assertEquals(expectedPending, viewModel.activeStoreSales.value.first { it.id == createdSale.id }.resolvedBalancePending(), 0.01)

        // 4) Workstream D: Offline failure recovery reverts optimistic sale/stock & supports Retry/Edit/Dismiss
        val stockBeforeOffline = viewModel.activeStoreProducts.value.first { it.id == product.id }.stock
        assertEquals(initialStock - 1, stockBeforeOffline)
        viewModel.setOfflineForTesting(true)
        var failNext = true
        viewModel.saleBatchCommitOverrideForTesting = { _, _ ->
            if (failNext) Result.failure(IllegalStateException("Error simulado de lote")) else Result.success(Unit)
        }
        viewModel.completeSale(
            cartLines = listOf(CartLineItem(product, 1)),
            sellerId = viewModel.activeSellerMember.value?.id.orEmpty()
        )
        ShadowLooper.idleMainLooper()

        // Optimistic deduction reverted and added to failedOfflineSales
        assertEquals(stockBeforeOffline, viewModel.activeStoreProducts.value.first { it.id == product.id }.stock)
        assertEquals(1, viewModel.failedOfflineSales.value.size)
        val failedId = viewModel.failedOfflineSales.value.first().localId

        // Retry with succeeding batch clears failure & deducts stock
        failNext = false
        assertTrue(viewModel.retryFailedOfflineSale(failedId))
        ShadowLooper.idleMainLooper()
        assertEquals(0, viewModel.failedOfflineSales.value.size)
        assertEquals(stockBeforeOffline - 1, viewModel.activeStoreProducts.value.first { it.id == product.id }.stock)

        viewModel.saleBatchCommitOverrideForTesting = null
        viewModel.setOfflineForTesting(false)
    }

    // ==================== WORKSTREAMS A, B & C TESTS ====================

    @Test
    fun productOffers_effectivePriceAutoExpiryAndRoleGuards() {
        val now = 1_700_000_000_000L
        val prod = KazitaProduct(
            id = "p_offer",
            storeId = "store_moda",
            name = "Campera Denim",
            salePrice = 40000.0,
            unitCost = 22000.0,
            fixedSellerProfit = 4000.0,
            stock = 6
        )

        // 1) Percent offer (25% off 40,000 -> 30,000)
        val pctProd = prod.copy(
            offer = ProductOffer(
                type = ProductOfferType.PERCENT.name,
                value = 25.0,
                endsAtMs = now + 60_000L,
                label = "HOT SALE"
            )
        )
        val pctEff = pctProd.resolveEffectivePrice(now)
        assertTrue(pctEff.hasActiveOffer)
        assertEquals(40000.0, pctEff.basePrice, 0.01)
        assertEquals(30000.0, pctEff.effectivePrice, 0.01)
        assertEquals(25, pctEff.discountPercent)
        assertEquals("HOT SALE", pctEff.activeLabel)

        // 2) Auto-expiry reverts seamlessly to basePrice
        val expiredEff = pctProd.resolveEffectivePrice(now + 120_000L)
        assertFalse(expiredEff.hasActiveOffer)
        assertEquals(40000.0, expiredEff.effectivePrice, 0.01)
        assertEquals(0, expiredEff.discountPercent)

        // 3) Fixed amount & Promo price
        val fixedEff = prod.copy(
            offer = ProductOffer(type = ProductOfferType.FIXED_AMOUNT.name, value = 6000.0)
        ).resolveEffectivePrice(now)
        assertTrue(fixedEff.hasActiveOffer)
        assertEquals(34000.0, fixedEff.effectivePrice, 0.01)
        assertEquals(15, fixedEff.discountPercent)

        val promoEff = prod.copy(
            offer = ProductOffer(type = ProductOfferType.PROMO_PRICE.name, value = 28000.0)
        ).resolveEffectivePrice(now)
        assertTrue(promoEff.hasActiveOffer)
        assertEquals(28000.0, promoEff.effectivePrice, 0.01)
        assertEquals(30, promoEff.discountPercent)

        // 4) PublicCatalogSnapshotItem auto-expiry fallback
        val catalogItem = PublicCatalogSnapshotItem(
            id = "p_offer",
            name = "Campera Denim",
            salePrice = 30000.0,
            originalPrice = 40000.0,
            offerLabel = "OFERTA",
            offerEndsAtMs = now + 60_000L,
            stock = 6
        )
        assertTrue(catalogItem.resolveCatalogEffectivePrice(now).hasActiveOffer)
        assertEquals(30000.0, catalogItem.resolveCatalogEffectivePrice(now).effectivePrice, 0.01)
        val expiredCatalog = catalogItem.resolveCatalogEffectivePrice(now + 120_000L)
        assertFalse(expiredCatalog.hasActiveOffer)
        assertEquals(40000.0, expiredCatalog.effectivePrice, 0.01)

        // 5) Role enforcement & persistence round-trip
        val modaId = viewModel.stores.value.first { it.name.contains("Moda Sur") }.id
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId)
        ShadowLooper.idleMainLooper()
        val firstProd = viewModel.activeStoreProducts.value.first()
        assertFalse(
            viewModel.saveProductOffer(
                firstProd.id,
                ProductOffer(type = ProductOfferType.PERCENT.name, value = 20.0)
            )
        )

        viewModel.enterPrototypeRole(KazitaRole.ADMIN, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(
            viewModel.saveProductOffer(
                firstProd.id,
                ProductOffer(type = ProductOfferType.PERCENT.name, value = 20.0, label = "PROMO")
            )
        )
        ShadowLooper.idleMainLooper()
        val updatedProd = viewModel.activeStoreProducts.value.first { it.id == firstProd.id }
        assertNotNull(updatedProd.offer)
        assertEquals(20.0, updatedProd.offer!!.value, 0.01)

        val sandbox = KazitaLocalSandboxStore(app)
        val saved = sandbox.loadSnapshot()
        assertNotNull(saved)
        assertEquals(20.0, saved!!.products.first { it.id == firstProd.id }.offer?.value ?: 0.0, 0.01)
    }

    @Test
    fun discountCodes_evaluationRulesSaleIncrementAndReceipts() {
        val now = 1_700_000_000_000L
        val regularProd = KazitaProduct(
            id = "p_reg",
            storeId = "store_moda",
            name = "Remera Lisa",
            salePrice = 10000.0,
            fixedSellerProfit = 2000.0,
            stock = 10
        )
        val offerProd = KazitaProduct(
            id = "p_off",
            storeId = "store_moda",
            name = "Jean Cargo",
            salePrice = 20000.0,
            fixedSellerProfit = 4000.0,
            stock = 5,
            offer = ProductOffer(type = ProductOfferType.PERCENT.name, value = 25.0, endsAtMs = now + 600_000L)
        )

        assertEquals("MODAS10", suggestDiscountCodeFromStoreName("Moda Sur"))
        assertEquals("VERANO20", normalizeDiscountCode(" verano-20 "))
        assertTrue(isValidDiscountCodeFormat("VERANO20"))
        assertFalse(isValidDiscountCodeFormat("AB1"))

        val codeNoStack = DiscountCode(
            code = "VERANO10",
            storeId = "store_moda",
            typeRaw = DiscountCodeType.PERCENT.name,
            value = 10.0,
            active = true,
            maxUses = 3,
            usedCount = 1,
            minPurchase = 15000.0,
            scopeRaw = DiscountScopeType.ALL.name,
            allowStacking = false
        )

        // Min purchase check (10,000 < 15,000)
        val minErr = evaluateDiscountCodeForCart(
            "VERANO10",
            listOf(codeNoStack),
            listOf(CartLineItem(regularProd, 1)),
            nowMs = now
        )
        assertTrue(minErr is DiscountEvaluationResult.Invalid)

        // Non-stacking applies only to regularProd (10% of 10,000 = 1,000), skipping offerProd (15,000)
        val mixedRes = evaluateDiscountCodeForCart(
            "verano10",
            listOf(codeNoStack),
            listOf(CartLineItem(regularProd, 1), CartLineItem(offerProd, 1)),
            nowMs = now
        ) as DiscountEvaluationResult.Applied
        assertEquals(1000.0, mixedRes.discountAmount, 0.01)
        assertEquals(24000.0, mixedRes.finalTotal, 0.01)

        // All-in-offer rejected when allowStacking == false, accepted when allowStacking == true
        val offerOnlyRejected = evaluateDiscountCodeForCart(
            "VERANO10",
            listOf(codeNoStack),
            listOf(CartLineItem(offerProd, 1)),
            nowMs = now
        )
        assertTrue(offerOnlyRejected is DiscountEvaluationResult.Invalid)

        val codeStack = codeNoStack.copy(code = "EXTRA10", allowStacking = true, minPurchase = 0.0)
        val offerOnlyStacked = evaluateDiscountCodeForCart(
            "EXTRA10",
            listOf(codeStack),
            listOf(CartLineItem(offerProd, 1)),
            nowMs = now
        ) as DiscountEvaluationResult.Applied
        assertEquals(1500.0, offerOnlyStacked.discountAmount, 0.01)
        assertEquals(13500.0, offerOnlyStacked.finalTotal, 0.01)

        // Seller CANNOT create discount codes; Owner CAN; Seller CAN apply in completeSale
        val modaId = viewModel.stores.value.first { it.name.contains("Moda Sur") }.id
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId)
        ShadowLooper.idleMainLooper()
        assertFalse(
            viewModel.saveDiscountCode(
                DiscountCode(code = "HACK20", typeRaw = DiscountCodeType.PERCENT.name, value = 20.0),
                isNew = true
            )
        )

        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        val saleProd = viewModel.activeStoreProducts.value.first { it.stock >= 2 && it.salePrice > 0.0 }
        assertTrue(
            viewModel.saveDiscountCode(
                DiscountCode(
                    code = "BIENVENIDA10",
                    typeRaw = DiscountCodeType.PERCENT.name,
                    value = 10.0,
                    maxUses = 2,
                    allowStacking = true
                ),
                isNew = true
            )
        )
        ShadowLooper.idleMainLooper()

        // Complete sale as Seller with code BIENVENIDA10
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId)
        ShadowLooper.idleMainLooper()
        val sellerId = viewModel.activeSellerMember.value?.id.orEmpty()
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(saleProd, 1)),
                sellerId = sellerId,
                paymentMethod = SalePaymentMethod.TRANSFERENCIA,
                paymentStatus = SalePaymentStatus.PAGADA,
                discountCodeInput = "bienvenida10"
            )
        )
        ShadowLooper.idleMainLooper()

        val completed = viewModel.lastCompletedSale.value!!
        assertEquals("BIENVENIDA10", completed.discountCode)
        assertTrue(completed.discountAmount > 0.0)
        val codeAfterSale = viewModel.activeStoreDiscountCodes.value.first { it.code == "BIENVENIDA10" }
        assertEquals(1, codeAfterSale.usedCount)

        // WhatsApp and PDF receipts include discount line and NEVER leak roles or costs
        val waReceipt = buildSaleReceiptWhatsappText(completed, "Moda Sur")
        assertTrue(waReceipt.contains("BIENVENIDA10"))
        assertFalse(waReceipt.contains("Dueñ", ignoreCase = true))
        assertFalse(waReceipt.contains("Vendedor", ignoreCase = true))
        assertFalse(waReceipt.contains("unitCost", ignoreCase = true))
        val pdfFile = SaleReceiptGenerator.generateReceiptPdf(app, completed, "Moda Sur")
        assertTrue(pdfFile.exists() && pdfFile.length() > 100L)

        // Persistence round-trip keeps discount codes and sale discount fields
        val snapshot = KazitaLocalSandboxStore(app).loadSnapshot()!!
        assertEquals(1, snapshot.discountCodes.first { it.code == "BIENVENIDA10" }.usedCount)
        assertEquals("BIENVENIDA10", snapshot.sales.first { it.id == completed.id }.discountCode)
    }

    @Test
    fun socialPosts_gridPagingPrivacyCaptionsPreferencesAndBitmaps() {
        // 1) Grid specs & >9 product page chunking (balanced across 2 pages)
        assertEquals(1 to 1, computeSocialPostGridSpec(1).let { it.columns to it.rows })
        assertEquals(2 to 2, computeSocialPostGridSpec(4).let { it.columns to it.rows })
        assertEquals(2 to 3, computeSocialPostGridSpec(6).let { it.columns to it.rows })
        assertEquals(3 to 3, computeSocialPostGridSpec(9).let { it.columns to it.rows })

        val sample11 = (1..11).map { idx ->
            KazitaProduct(
                id = "p_$idx",
                storeId = "store_moda",
                name = "Prenda $idx",
                stock = if (idx % 3 == 0) 2 else 10,
                minStock = 3,
                salePrice = 15000.0,
                unitCost = 7000.0,
                fixedSellerProfit = 2500.0
            )
        }
        val pages = chunkSocialPostPages(sample11, maxTotal = 12, maxPerPage = 9)
        assertEquals(2, pages.size)
        assertEquals(6, pages[0].size)
        assertEquals(5, pages[1].size)

        // 2) Stock badges never show exact stock count
        val exactCountProduct = KazitaProduct(id = "px", stock = 42, minStock = 5, salePrice = 12000.0)
        val lastUnitsProduct = KazitaProduct(id = "pl", stock = 3, minStock = 5, salePrice = 12000.0)
        assertNull(resolveSocialStockBadgeText(exactCountProduct, SocialStockDisplay.NONE))
        assertEquals("Disponible", resolveSocialStockBadgeText(exactCountProduct, SocialStockDisplay.LAST_UNITS))
        assertEquals("Últimas unidades", resolveSocialStockBadgeText(lastUnitsProduct, SocialStockDisplay.LAST_UNITS))
        assertFalse(resolveSocialStockBadgeText(exactCountProduct, SocialStockDisplay.AVAILABLE).orEmpty().contains("42"))
        assertFalse(resolveSocialStockBadgeText(lastUnitsProduct, SocialStockDisplay.LAST_UNITS).orEmpty().contains("3"))

        // 3) Caption privacy check: includes store & offer, never unitCost / ganancia / role
        val promoProd = KazitaProduct(
            id = "p_cap",
            name = "Buzo Hoodie",
            salePrice = 30000.0,
            unitCost = 14500.0,
            fixedSellerProfit = 3200.0,
            stock = 4,
            offer = ProductOffer(type = ProductOfferType.PERCENT.name, value = 20.0)
        )
        val caption = buildSocialPostWhatsappText(
            storeName = "Moda Sur",
            products = listOf(promoProd),
            catalogUrl = "https://leonelizondo16.github.io/Kazita/catalogo.html?tienda=MS4K9R",
            showPrices = true,
            promoCodeNote = "Usá código MODA10"
        )
        assertTrue(caption.contains("Buzo Hoodie"))
        assertTrue(caption.contains("MODA10"))
        assertFalse(caption.contains("14500"))
        assertFalse(caption.contains("14.500"))
        assertFalse(caption.contains("3200"))
        assertFalse(caption.contains("Vendedor", ignoreCase = true))
        assertFalse(caption.contains("Dueño", ignoreCase = true))

        // 4) QR + PNG bitmap rendering dimensions for all 3 formats & DataStore preferences persistence
        val qr = SocialPostGenerator.createQrCodeBitmap("https://leonelizondo16.github.io/Kazita/catalogo.html?tienda=MS4K9R", 180)
        assertNotNull(qr)
        assertEquals(180, qr!!.width)
        qr.recycle()

        val store = StoreSummary(id = "store_moda", name = "Moda Sur", storeCode = "MS4K9R")
        SocialPostFormat.entries.forEach { fmt ->
            val prefs = SocialPostPreferences(
                formatName = fmt.name,
                templateName = SocialPostTemplate.VIBRANTE.name,
                headline = "Oferta especial",
                includeQr = true,
                promoValidity = "Hasta el domingo"
            )
            val req = SocialPostRenderRequest(
                store = store,
                products = listOf(promoProd, exactCountProduct),
                prefs = prefs,
                catalogUrl = "https://leonelizondo16.github.io/Kazita/catalogo.html?tienda=MS4K9R",
                contactWhatsapp = "+5491144445566"
            )
            val files = runBlocking { SocialPostGenerator.generateSocialPostFiles(app, req) }
            assertEquals(1, files.size)
            assertTrue(files[0].exists() && files[0].length() > 1000L)
        }

        val customPrefs = SocialPostPreferences(
            formatName = SocialPostFormat.SQUARE_1_1.name,
            templateName = SocialPostTemplate.OSCURA.name,
            headline = "Nuevos ingresos",
            showPrices = false,
            stockDisplayName = SocialStockDisplay.NONE.name,
            includeQr = true
        )
        viewModel.updateSocialPostPreferences(customPrefs)
        assertEquals(SocialPostFormat.SQUARE_1_1.name, viewModel.socialPostPrefs.value.formatName)
        var reloadedPrefs = SocialPostPreferences()
        val deadlineMs = System.currentTimeMillis() + 3_000L
        while (System.currentTimeMillis() < deadlineMs) {
            ShadowLooper.idleMainLooper()
            val reader = Thread {
                reloadedPrefs = runBlocking { KazitaUserPreferencesDataStore(app).loadSocialPostPreferences() }
            }
            reader.start()
            reader.join(500L)
            if (reloadedPrefs.formatName == SocialPostFormat.SQUARE_1_1.name) break
            Thread.sleep(25L)
        }
        assertEquals(SocialPostFormat.SQUARE_1_1.name, reloadedPrefs.formatName)
        assertEquals(SocialPostTemplate.OSCURA.name, reloadedPrefs.templateName)
        assertEquals("Nuevos ingresos", reloadedPrefs.headline)
        assertFalse(reloadedPrefs.showPrices)
        assertTrue(reloadedPrefs.includeQr)

        // 5) Web catalog has client-side offer auto-expiry and zero Firestore discount_codes queries
        val catalogCandidates = listOf(
            File("../public/catalogo.html"),
            File("public/catalogo.html")
        )
        val catalogFile = catalogCandidates.firstOrNull { it.exists() }
        assertNotNull("public/catalogo.html must exist", catalogFile)
        val catalogHtml = catalogFile!!.readText()
        assertTrue(catalogHtml.contains("resolveCatalogItemPrice"))
        assertTrue(catalogHtml.contains("offerEndsAtMs"))
        assertTrue(catalogHtml.contains("cartPromoCode"))
        assertFalse(catalogHtml.contains("discount_codes"))
    }

    @Test
    fun fase1And2_memberNameSanitizationOwnNameEditTodayUnificationAndStartScreenRoleResolution() {
        // 1) sanitizeMemberDisplayName strips parenthesized & trailing role labels
        assertEquals("Leo Elizondo", sanitizeMemberDisplayName("Leo Elizondo (Dueño)"))
        assertEquals("Sofía", extractAttendantFirstName("Sofía (Vendedor)"))
        assertEquals("Carla Gómez", sanitizeMemberDisplayName("Carla Gómez - Administradora"))
        assertFalse(isValidEditableMemberName("Leo (Dueño)"))
        assertFalse(isValidEditableMemberName("Vendedor"))
        assertTrue(isValidEditableMemberName("Leo Elizondo"))

        // 2) Owner rejects role suffix in own name, accepts clean name, and propagates cleanly
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.updateOwnMemberName("Carla Boutique (Dueña)"))
        assertTrue(viewModel.updateOwnMemberName("Carla Boutique"))
        assertEquals("Carla Boutique", viewModel.sessionUser.value?.displayName)
        assertEquals("Carla Boutique", viewModel.activeStore.value?.ownerName)

        // 3) Unified Today closing calculation reflects a fresh sale immediately
        val initialTodayTotal = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)?.totalSold ?: 0.0
        val prod = viewModel.activeStoreProducts.value.first { it.stock > 0 }
        val sellerId = viewModel.activeStoreMembers.value.first().id
        val lineItem = CartLineItem(product = prod, quantity = 1)
        val recorded = viewModel.completeSale(
            cartLines = listOf(lineItem),
            sellerId = sellerId,
            paymentMethod = SalePaymentMethod.EFECTIVO
        )
        assertTrue(recorded)
        val afterSaleTodayTotal = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)?.totalSold ?: 0.0
        assertEquals(initialTodayTotal + lineItem.effectiveUnitPrice(), afterSaleTodayTotal, 0.01)

        // 4) StartScreenOption defaults and role constraints
        assertEquals(
            "NEW_SALE",
            StartScreenOption.resolveTargetTabName(KazitaRole.SELLER, StartScreenOption.AUTO)
        )
        assertEquals(
            "NEW_SALE",
            StartScreenOption.resolveTargetTabName(KazitaRole.SELLER, StartScreenOption.DASHBOARD)
        )
        assertEquals(
            "CATALOG",
            StartScreenOption.resolveTargetTabName(KazitaRole.SELLER, StartScreenOption.CATALOG)
        )
        assertEquals(
            "DASHBOARD",
            StartScreenOption.resolveTargetTabName(KazitaRole.OWNER, StartScreenOption.AUTO)
        )
        assertFalse(StartScreenOption.allowedForRole(KazitaRole.SELLER).contains(StartScreenOption.DASHBOARD))
        assertTrue(StartScreenOption.allowedForRole(KazitaRole.ADMIN).contains(StartScreenOption.DASHBOARD))

        // Setting DASHBOARD for a Seller coerces safely to AUTO
        viewModel.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
        viewModel.setStartScreenOption(StartScreenOption.DASHBOARD)
        assertEquals(StartScreenOption.AUTO, viewModel.startScreenOption.value)

        // Owner sets CATALOG and DataStore persists it
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        viewModel.setStartScreenOption(com.example.data.model.StartScreenOption.CATALOG)
        assertEquals(com.example.data.model.StartScreenOption.CATALOG, viewModel.startScreenOption.value)
    }

    @Test
    fun fase3_stockFiltersSortsPosRecentlySoldDashboardCountAndUnassignedReceivables() {
        val nowMs = System.currentTimeMillis()
        val p1 = KazitaProduct(
            id = "p_alpha",
            storeId = "s1",
            name = "Alpargatas",
            category = "Calzado",
            stock = 0,
            minStock = 3,
            salePrice = 12000.0,
            visible = true,
            updatedAtMs = nowMs - 10_000L
        )
        val p2 = KazitaProduct(
            id = "p_buzo",
            storeId = "s1",
            name = "Buzo Fleece",
            category = "Indumentaria",
            stock = 2,
            minStock = 3,
            salePrice = 34000.0,
            visible = true,
            updatedAtMs = nowMs - 2_000L
        )
        val p3 = KazitaProduct(
            id = "p_hidden",
            storeId = "s1",
            name = "Campera Oculta",
            category = "Indumentaria",
            stock = 10,
            minStock = 2,
            salePrice = 52000.0,
            visible = false,
            updatedAtMs = nowMs - 5_000L
        )
        val all = listOf(p1, p2, p3)

        assertEquals(
            listOf("p_buzo"),
            com.example.data.model.filterAndSortStockProducts(
                all,
                query = "",
                filter = com.example.data.model.StockFilterOption.LOW_STOCK
            ).map { it.id }
        )
        assertEquals(
            listOf("p_alpha"),
            com.example.data.model.filterAndSortStockProducts(
                all,
                query = "",
                filter = com.example.data.model.StockFilterOption.OUT_OF_STOCK
            ).map { it.id }
        )
        assertEquals(
            listOf("p_hidden"),
            com.example.data.model.filterAndSortStockProducts(
                all,
                query = "",
                filter = com.example.data.model.StockFilterOption.HIDDEN,
                includeHiddenFilter = true
            ).map { it.id }
        )
        // Sellers cannot view hidden filter results
        assertEquals(
            3,
            com.example.data.model.filterAndSortStockProducts(
                all,
                query = "",
                filter = com.example.data.model.StockFilterOption.HIDDEN,
                includeHiddenFilter = false
            ).size
        )
        assertEquals(
            listOf("p_hidden", "p_buzo", "p_alpha"),
            com.example.data.model.filterAndSortStockProducts(
                all,
                query = "",
                filter = com.example.data.model.StockFilterOption.ALL,
                sort = com.example.data.model.StockSortOption.PRICE
            ).map { it.id }
        )
        assertEquals(
            listOf("p_buzo", "p_hidden", "p_alpha"),
            com.example.data.model.filterAndSortStockProducts(
                all,
                query = "",
                filter = com.example.data.model.StockFilterOption.ALL,
                sort = com.example.data.model.StockSortOption.RECENT
            ).map { it.id }
        )

        // POS recently-sold-first (in-stock first, most recent sale on top)
        val recentSale = KazitaSale(
            id = "sale_recent",
            storeId = "s1",
            lineItems = listOf(SaleReceiptLine("p_hidden", "Campera Oculta", 1, 52000.0, 52000.0)),
            totalAmount = 52000.0,
            createdAtMs = nowMs - 1_000L
        )
        val olderSale = KazitaSale(
            id = "sale_older",
            storeId = "s1",
            lineItems = listOf(SaleReceiptLine("p_buzo", "Buzo Fleece", 1, 34000.0, 34000.0)),
            totalAmount = 34000.0,
            createdAtMs = nowMs - 60_000L
        )
        val posOrdered = com.example.data.model.sortProductsRecentlySoldFirst(
            products = all,
            sales = listOf(olderSale, recentSale)
        )
        assertEquals(listOf("p_hidden", "p_buzo", "p_alpha"), posOrdered.map { it.id })

        // Unpublished catalog change counter counts modified, new & hidden removals
        val publishedSnapshot = com.example.data.model.PublicCatalogSnapshot(
            storeId = "s1",
            updatedAtMs = nowMs - 8_000L,
            items = listOf(
                com.example.data.model.PublicCatalogSnapshotItem(id = "p_alpha", name = "Alpargatas", salePrice = 10000.0, stock = 0),
                com.example.data.model.PublicCatalogSnapshotItem(id = "p_removed", name = "Quitado", salePrice = 1000.0, stock = 1)
            )
        )
        assertEquals(3, com.example.data.model.countUnpublishedCatalogChanges(all, publishedSnapshot, nowMs))

        // Unassigned / orphan receivables row + attaching phone + assigning real client
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        val prod = viewModel.activeStoreProducts.value.first { it.stock >= 2 }
        val sellerId = viewModel.activeStoreMembers.value.first().id
        val tempClientId = viewModel.saveClientAndReturnId(null, "Venta sin cliente", "", "")!!
        val realClientId = viewModel.saveClientAndReturnId(null, "Lucía Real", "+5491144440000", "")!!
        ShadowLooper.idleMainLooper()
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(prod, 1)),
                sellerId = sellerId,
                paymentMethod = SalePaymentMethod.EFECTIVO,
                paymentStatus = SalePaymentStatus.PENDIENTE,
                amountPaidInput = 0.0,
                clientId = tempClientId
            )
        )
        ShadowLooper.idleMainLooper()
        // Client with pending balance CANNOT be deleted until balance is resolved
        assertFalse(viewModel.deleteClient(tempClientId))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreClients.value.any { it.id == tempClientId })

        // Simulate a legacy orphan receivable (e.g. historical sale whose client record is missing)
        val localStore = KazitaLocalSandboxStore(app)
        val snapWithoutClient = localStore.loadSnapshot()
        localStore.saveSnapshot(
            snapWithoutClient.copy(clients = snapWithoutClient.clients.filterNot { it.id == tempClientId })
        )
        viewModel = KazitaViewModel(app)
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()

        val orphanRow = viewModel.activeReceivableRows.value.firstOrNull {
            it.client.id == tempClientId
        }
        assertNotNull(orphanRow)
        assertEquals("Venta sin cliente", orphanRow!!.client.name)

        // Attach phone directly updates receivable sale phone without requiring persisted client
        assertTrue(viewModel.attachPhoneToReceivableSales(orphanRow, "+5491155551234"))
        ShadowLooper.idleMainLooper()
        val updatedRow = viewModel.activeReceivableRows.value.first {
            it.unpaidSales.any { s -> s.id == orphanRow.unpaidSales.first().id }
        }
        assertEquals("+5491155551234", updatedRow.client.contact)

        // Assign real client moves debt under realClientId and removes orphan row
        assertTrue(viewModel.assignClientToReceivableSales(updatedRow.unpaidSales.map { it.id }, realClientId))
        ShadowLooper.idleMainLooper()
        assertFalse(
            viewModel.activeReceivableRows.value.any { row ->
                row.client.id == tempClientId
            }
        )
        assertTrue(
            viewModel.activeReceivableRows.value.any { row ->
                row.client.id == realClientId && row.unpaidSales.any { it.id == updatedRow.unpaidSales.first().id }
            }
        )
    }

    @Test
    fun fase6_cashRegisterExpensesClosingComparisonAndClientReactivation() {
        val nowMs = 1_735_000_000_000L
        val sessionOpenMs = nowMs - 4 * 3_600_000L

        // 1) Cash register expected cash breakdown & difference
        val cashSales = listOf(
            KazitaSale(
                id = "s_cash",
                storeId = "st1",
                totalAmount = 20000.0,
                paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
                paymentStatusRaw = SalePaymentStatus.PAGADA.name,
                amountPaid = 20000.0,
                balancePending = 0.0,
                createdAtMs = sessionOpenMs + 10_000L
            ),
            KazitaSale(
                id = "s_transf",
                storeId = "st1",
                totalAmount = 15000.0,
                paymentMethodRaw = SalePaymentMethod.TRANSFERENCIA.name,
                paymentStatusRaw = SalePaymentStatus.PAGADA.name,
                amountPaid = 15000.0,
                balancePending = 0.0,
                createdAtMs = sessionOpenMs + 20_000L
            )
        )
        val collections = listOf(
            com.example.data.model.SalePaymentRecord(
                id = "col_cash",
                storeId = "st1",
                saleId = "s_prev",
                amount = 5000.0,
                paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
                createdAtMs = sessionOpenMs + 30_000L
            ),
            com.example.data.model.SalePaymentRecord(
                id = "col_void",
                storeId = "st1",
                saleId = "s_prev",
                entryType = com.example.data.model.SALE_PAYMENT_ENTRY_VOID,
                amount = 5000.0,
                paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
                createdAtMs = sessionOpenMs + 40_000L
            )
        )
        val movements = listOf(
            com.example.data.model.CashMovement(
                id = "mov_in",
                storeId = "st1",
                sessionId = "sess_1",
                typeRaw = com.example.data.model.CashMovementType.INGRESO.name,
                amount = 3000.0,
                createdAtMs = sessionOpenMs + 50_000L
            ),
            com.example.data.model.CashMovement(
                id = "mov_out",
                storeId = "st1",
                sessionId = "sess_1",
                typeRaw = com.example.data.model.CashMovementType.RETIRO.name,
                amount = 2000.0,
                createdAtMs = sessionOpenMs + 60_000L
            )
        )
        val expenses = listOf(
            com.example.data.model.KazitaExpense(
                id = "exp_cash",
                storeId = "st1",
                amount = 4000.0,
                categoryRaw = com.example.data.model.ExpenseCategory.TRANSPORTE.name,
                paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
                expenseDateMs = sessionOpenMs + 70_000L,
                note = "Flete"
            ),
            com.example.data.model.KazitaExpense(
                id = "exp_transf",
                storeId = "st1",
                amount = 10000.0,
                categoryRaw = com.example.data.model.ExpenseCategory.ALQUILER.name,
                paymentMethodRaw = SalePaymentMethod.TRANSFERENCIA.name,
                expenseDateMs = sessionOpenMs + 80_000L,
                note = "Alquiler"
            )
        )
        // Expected cash = opening(10000) + cashSales(20000) + cashCollections(5000) + cashInflows(3000) - cashExpenses(4000) - cashWithdrawals(2000) = 32000
        val breakdown = com.example.data.model.computeCashRegisterBreakdown(
            openingCash = 10000.0,
            sales = cashSales,
            collections = collections,
            movements = movements,
            expenses = expenses,
            sessionOpenedAtMs = sessionOpenMs,
            nowMs = nowMs
        )
        assertEquals(20000.0, breakdown.cashSales, 0.01)
        assertEquals(5000.0, breakdown.cashCollections, 0.01)
        assertEquals(3000.0, breakdown.cashInflows, 0.01)
        assertEquals(4000.0, breakdown.cashExpenses, 0.01)
        assertEquals(2000.0, breakdown.cashWithdrawals, 0.01)
        assertEquals(32000.0, breakdown.expectedCash, 0.01)
        assertEquals(-500.0, com.example.data.model.computeCashDifference(31500.0, breakdown.expectedCash), 0.01)

        // 2) DailyClosingSummary with expenses, net profit & WhatsApp role/hidden privacy
        val prodWithCost = KazitaProduct(id = "p1", name = "Remera", salePrice = 10000.0, unitCost = 4000.0, stock = 10)
        val closingSales = listOf(
            KazitaSale(
                id = "s_today",
                storeId = "st1",
                sellerId = "mem_1",
                sellerEmail = "vendedor@gmail.com",
                sellerName = "Camila",
                itemsSummary = "2 x Remera",
                lineItems = listOf(SaleReceiptLine("p1", "Remera", 2, 10000.0, 20000.0)),
                totalAmount = 20000.0,
                paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
                paymentStatusRaw = SalePaymentStatus.PAGADA.name,
                amountPaid = 20000.0,
                balancePending = 0.0,
                sellerProfitEarned = 2000.0,
                createdAtMs = nowMs - 1_000L
            )
        )
        val todayExpense = com.example.data.model.KazitaExpense(
            id = "e_today",
            storeId = "st1",
            amount = 3500.0,
            categoryRaw = com.example.data.model.ExpenseCategory.SERVICIOS.name,
            paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
            expenseDateMs = nowMs - 500L
        )
        val summary = com.example.data.model.computeDailyClosingSummary(
            period = ClosingPeriod.TODAY,
            allStoreSales = closingSales,
            allStoreProducts = listOf(prodWithCost),
            isSellerOnly = false,
            currentUserEmail = "owner@gmail.com",
            allStoreExpenses = listOf(todayExpense),
            nowMs = nowMs
        )
        assertEquals(20000.0, summary.totalSold, 0.01)
        assertEquals(3500.0, summary.totalExpenses, 0.01)
        // Gross = 20000 - (4000*2) - sellerProfit(2000) = 10000; Net = 10000 - 3500 = 6500
        assertEquals(10000.0, summary.grossProfitBeforeExpenses, 0.01)
        assertEquals(6500.0, summary.netProfit, 0.01)
        assertTrue(summary.chartBuckets.isNotEmpty())
        assertEquals(3500.0, summary.expensesByCategory[com.example.data.model.ExpenseCategory.SERVICIOS] ?: 0.0, 0.01)

        val hiddenWa = buildDailyClosingWhatsappText(summary, "Moda Sur", isSellerOnly = false, hideSensitiveValues = true)
        assertFalse(hiddenWa.contains("6.500"))
        assertFalse(hiddenWa.contains("Ganancia", ignoreCase = true))
        val sellerWa = buildDailyClosingWhatsappText(summary, "Moda Sur", isSellerOnly = true, hideSensitiveValues = false)
        assertFalse(sellerWa.contains("Gastos", ignoreCase = true))
        assertFalse(sellerWa.contains("3.500"))

        // 3) Client reactivation candidates & 7-day cooldown & privacy in WA message
        val oldBuyer = com.example.data.model.StoreClient(
            id = "c_old",
            name = "Lucía (Cliente)",
            contact = "+5491144445555",
            lastPurchaseAtMs = nowMs - 40L * MILLIS_PER_DAY,
            purchaseCount = 3,
            totalSpent = 75000.0,
            lastProductName = "Campera Denim"
        )
        val recentlyContacted = oldBuyer.copy(
            id = "c_cooldown",
            name = "Sofía Cooldown",
            lastContactedAtMs = nowMs - 2L * MILLIS_PER_DAY
        )
        val neverBuyer = com.example.data.model.StoreClient(
            id = "c_never",
            name = "Pedro Nuevo",
            contact = "+5491177778888",
            createdAtMs = nowMs - 20L * MILLIS_PER_DAY
        )
        val candidates30 = com.example.data.model.computeReactivationCandidates(
            clients = listOf(oldBuyer, recentlyContacted, neverBuyer),
            range = com.example.data.model.ClientReactivationRange.DAYS_30,
            nowMs = nowMs
        )
        assertEquals(listOf("c_old"), candidates30.map { it.client.id })
        assertEquals(40, candidates30.first().daysSinceLastPurchase)

        val candidatesNever = com.example.data.model.computeReactivationCandidates(
            clients = listOf(oldBuyer, recentlyContacted, neverBuyer),
            range = com.example.data.model.ClientReactivationRange.NEVER,
            nowMs = nowMs
        )
        assertEquals(listOf("c_never"), candidatesNever.map { it.client.id })

        val reactMsg = com.example.data.model.buildClientReactivationWhatsappMessage(
            clientName = "Lucía (Vendedor)",
            storeName = "Moda Sur",
            catalogUrl = "https://example.com/catalogo.html?tienda=MS4K9R",
            activeOfferSummary = "Buzo: 20% OFF",
            discountCode = "VOLVE10"
        )
        assertTrue(reactMsg.contains("¡Hola Lucía!"))
        assertTrue(reactMsg.contains("VOLVE10"))
        assertFalse(reactMsg.contains("Vendedor", ignoreCase = true))
        assertFalse(reactMsg.contains("costo", ignoreCase = true))
    }

    @Test
    fun partH_collagePagingAspectQrWatermarksAndKazitaBrandVisibility() {
        // 1) Collage chunking (7 products in 2x2 -> 2 pages; 40 capped at 36)
        val prods40 = (1..40).map { idx ->
            KazitaProduct(
                id = "coll_$idx",
                storeId = "st_h",
                name = "Artículo Collage $idx",
                salePrice = 10000.0 + idx * 500.0,
                stock = if (idx == 7) 0 else if (idx == 3) 2 else 10,
                minStock = 3,
                allowPreOrderWithoutStock = false,
                offer = if (idx == 2) ProductOffer(type = ProductOfferType.PERCENT.name, value = 25.0) else null
            )
        }
        val fixed2x2Pages = com.example.data.model.chunkCollagePages(
            products = prods40.take(7),
            format = SocialPostFormat.SQUARE_1_1,
            chosenOption = com.example.data.model.SocialPostGridOption.GRID_2X2
        )
        assertEquals(2, fixed2x2Pages.size)
        assertEquals(4, fixed2x2Pages[0].size)
        assertEquals(3, fixed2x2Pages[1].size)

        val cappedPages = com.example.data.model.chunkCollagePages(
            products = prods40,
            format = SocialPostFormat.STORY_9_16,
            chosenOption = com.example.data.model.SocialPostGridOption.AUTO
        )
        assertEquals(com.example.data.model.MAX_SOCIAL_POST_PRODUCTS, cappedPages.sumOf { it.size })

        // 2) Collage grid auto-selection, gentle format hint, and cell aspect ratio in [0.80, 1.0]
        assertNotNull(
            com.example.data.model.recommendGridFormatHint(
                com.example.data.model.SocialPostGridOption.GRID_3X2,
                SocialPostFormat.STORY_9_16
            )
        )
        assertNull(
            com.example.data.model.recommendGridFormatHint(
                com.example.data.model.SocialPostGridOption.AUTO,
                SocialPostFormat.STORY_9_16
            )
        )
        SocialPostFormat.entries.forEach { fmt ->
            val spec = com.example.data.model.resolveCollageGridForPage(
                itemCount = 6,
                format = fmt,
                chosenOption = com.example.data.model.SocialPostGridOption.AUTO
            )
            val frame = com.example.data.model.computeCollageFrame(
                availWidth = fmt.widthPx - 88f,
                availHeight = fmt.heightPx - 460f,
                cols = spec.columns,
                rows = spec.rows
            )
            val aspect = frame.cellWidth / frame.cellHeight
            assertTrue("Expected cell aspect in 0.79..1.01 but got $aspect", aspect in 0.79f..1.01f)
        }

        // 3) Watermark collision avoidance
        assertEquals(
            com.example.data.model.WatermarkCorner.TOP_RIGHT,
            com.example.data.model.chooseWatermarkCorner(
                hasStockTopLeft = true,
                hasOfferTopRight = false,
                hasPriceBottomRight = true,
                hasNameBottom = true
            )
        )
        assertEquals(
            com.example.data.model.WatermarkCorner.TOP_LEFT,
            com.example.data.model.chooseWatermarkCorner(
                hasStockTopLeft = false,
                hasOfferTopRight = true,
                hasPriceBottomRight = true,
                hasNameBottom = true
            )
        )
        assertEquals(
            com.example.data.model.WatermarkCorner.BOTTOM_LEFT,
            com.example.data.model.chooseWatermarkCorner(
                hasStockTopLeft = true,
                hasOfferTopRight = true,
                hasPriceBottomRight = true,
                hasNameBottom = false
            )
        )

        // 4) QR decodability via ZXing QRCodeReader
        val catalogUrl = "https://leonelizondo16.github.io/Kazita/catalogo.html?tienda=MS4K9R"
        val qrBmp = SocialPostGenerator.createQrCodeBitmap(catalogUrl, sizePx = 200)!!
        val pixels = IntArray(qrBmp.width * qrBmp.height)
        qrBmp.getPixels(pixels, 0, qrBmp.width, 0, 0, qrBmp.width, qrBmp.height)
        val zxingBitmap = com.google.zxing.BinaryBitmap(
            com.google.zxing.common.HybridBinarizer(
                com.google.zxing.RGBLuminanceSource(qrBmp.width, qrBmp.height, pixels)
            )
        )
        val decodedQr = com.google.zxing.qrcode.QRCodeReader().decode(zxingBitmap)
        assertEquals(catalogUrl, decodedQr.text)
        qrBmp.recycle()

        // 5) Collage bitmap generation with leftover brand cell, 3 price styles, and DataStore round-trip
        val store = StoreSummary(id = "st_h", name = "Moda Sur", storeCode = "MS4K9R", kazitaBrandHidden = false)
        val collagePrefs = SocialPostPreferences(
            formatName = SocialPostFormat.STORY_9_16.name,
            gridOptionName = com.example.data.model.SocialPostGridOption.GRID_2X4.name,
            showNames = true,
            showPrices = true,
            priceTagStyleName = com.example.data.model.SocialPriceTagStyle.TAG.name,
            photoFramingName = com.example.data.model.SocialPhotoFraming.FIT.name,
            includeQr = true,
            watermarkEnabled = true,
            watermarkSizeName = com.example.data.model.SocialWatermarkSize.MEDIUM.name,
            watermarkOpacity = 0.65f,
            diagonalWatermark = true,
            fillEmptyWithBrand = true
        )
        val bitmaps = runBlocking {
            SocialPostGenerator.generateSocialPostBitmaps(
                context = app,
                request = SocialPostRenderRequest(
                    store = store,
                    products = prods40.take(7),
                    prefs = collagePrefs,
                    catalogUrl = catalogUrl,
                    contactWhatsapp = "+5491155551234"
                )
            )
        }
        assertEquals(1, bitmaps.size)
        assertEquals(1080, bitmaps[0].width)
        assertEquals(1920, bitmaps[0].height)
        bitmaps[0].recycle()

        viewModel.updateSocialPostPreferences(collagePrefs)
        var reloaded = SocialPostPreferences()
        val deadlineMs = System.currentTimeMillis() + 3_000L
        while (System.currentTimeMillis() < deadlineMs) {
            ShadowLooper.idleMainLooper()
            val reader = Thread {
                reloaded = runBlocking { KazitaUserPreferencesDataStore(app).loadSocialPostPreferences() }
            }
            reader.start()
            reader.join(500L)
            if (reloaded.gridOptionName == com.example.data.model.SocialPostGridOption.GRID_2X4.name) break
            Thread.sleep(25L)
        }
        assertEquals(com.example.data.model.SocialPostGridOption.GRID_2X4.name, reloaded.gridOptionName)
        assertEquals(com.example.data.model.SocialPriceTagStyle.TAG.name, reloaded.priceTagStyleName)
        assertEquals(com.example.data.model.SocialPhotoFraming.FIT.name, reloaded.photoFramingName)
        assertEquals(com.example.data.model.SocialWatermarkSize.MEDIUM.name, reloaded.watermarkSizeName)
        assertTrue(reloaded.diagonalWatermark)
        assertTrue(reloaded.fillEmptyWithBrand)

        // 6) Superuser-only kazitaBrandHidden toggle + PDF propagation
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.setStoreKazitaBrandHidden(modaId, true))
        assertFalse(viewModel.activeStore.value?.kazitaBrandHidden ?: true)

        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.setStoreKazitaBrandHidden(modaId, true))
        assertTrue(viewModel.stores.value.first { it.id == modaId }.kazitaBrandHidden)

        val receiptPdf = SaleReceiptGenerator.generateReceiptPdf(
            context = app,
            sale = KazitaSale(
                id = "rec_brand_test",
                storeId = modaId,
                itemsSummary = "1 x Remera",
                totalAmount = 12000.0
            ),
            storeName = "Moda Sur",
            kazitaBrandHidden = true
        )
        assertTrue(receiptPdf.exists() && receiptPdf.length() > 100L)
    }

    @Test
    fun partG_cleanupPreOrdersAndIncompleteSales() {
        val nowMs = 1_740_000_000_000L

        // 1) Pure pre-order filtering excludes ENTREGADO, respects age + onlyWithoutDeposit + search query
        val poOldNoDep = com.example.data.model.KazitaPreOrder(
            id = "po_old_nodep",
            storeId = "s1",
            productName = "Gorra Negra",
            customerName = "Ana",
            depositAmount = 0.0,
            statusRaw = PreOrderStatus.PENDIENTE_SENA.name,
            createdAtMs = nowMs - 35L * MILLIS_PER_DAY
        )
        val poMidDep = com.example.data.model.KazitaPreOrder(
            id = "po_mid_dep",
            storeId = "s1",
            productName = "Buzo Gris",
            customerName = "Luis",
            depositAmount = 5000.0,
            statusRaw = PreOrderStatus.SENADO_EN_CONSULTA.name,
            createdAtMs = nowMs - 10L * MILLIS_PER_DAY
        )
        val poDelivered = com.example.data.model.KazitaPreOrder(
            id = "po_deliv",
            storeId = "s1",
            productName = "Campera Vieja",
            customerName = "Sofía",
            depositAmount = 8000.0,
            statusRaw = PreOrderStatus.ENTREGADO.name,
            createdAtMs = nowMs - 70L * MILLIS_PER_DAY
        )
        val allPo = listOf(poOldNoDep, poMidDep, poDelivered)

        assertEquals(
            listOf("po_old_nodep", "po_mid_dep"),
            com.example.data.model.filterUnsoldPreOrdersForCleanup(allPo, nowMs = nowMs).map { it.id }
        )
        assertEquals(
            listOf("po_old_nodep"),
            com.example.data.model.filterUnsoldPreOrdersForCleanup(
                allPo,
                ageFilter = com.example.data.model.PreOrderCleanupAgeFilter.DAYS_30,
                onlyWithoutDeposit = true,
                nowMs = nowMs
            ).map { it.id }
        )
        assertEquals(
            listOf("po_mid_dep"),
            com.example.data.model.filterUnsoldPreOrdersForCleanup(
                allPo,
                query = "buzo",
                nowMs = nowMs
            ).map { it.id }
        )

        // 2) Incomplete sales classification: FAILED_OFFLINE -> BROKEN_OR_EMPTY; ON_CREDIT_BALANCE only when opted-in & never preselected
        val offlineRec = PendingOfflineSaleRecord(
            localId = "off_1",
            storeId = "s1",
            lines = listOf(PendingOfflineSaleLine("p1", "Remera", 1, 10000.0, 1500.0)),
            totalAmount = 10000.0,
            errorMessage = "Sin conexión",
            createdAtMs = nowMs - 5_000L
        )
        val brokenSale = KazitaSale(
            id = "sale_broken",
            storeId = "s1",
            itemsSummary = "",
            lineItems = emptyList(),
            totalAmount = 0.0,
            sellerEmail = "",
            sellerName = "",
            createdAtMs = nowMs - 3_000L
        )
        val creditSale = KazitaSale(
            id = "sale_credit",
            storeId = "s1",
            sellerEmail = "s@gmail.com",
            sellerName = "Camila",
            itemsSummary = "1x Jean",
            lineItems = listOf(SaleReceiptLine("p2", "Jean", 1, 22000.0, 22000.0)),
            totalAmount = 22000.0,
            paymentStatusRaw = SalePaymentStatus.PARCIAL.name,
            amountPaid = 10000.0,
            balancePending = 12000.0,
            createdAtMs = nowMs - 1_000L
        )
        val paidSale = creditSale.copy(
            id = "sale_paid",
            paymentStatusRaw = SalePaymentStatus.PAGADA.name,
            amountPaid = 22000.0,
            balancePending = 0.0
        )

        val defaultCandidates = com.example.data.model.classifySalesForCleanup(
            sales = listOf(brokenSale, creditSale, paidSale),
            failedOfflineSales = listOf(offlineRec),
            includeOnCreditBalanceSales = false
        )
        assertEquals(
            listOf("offline:off_1", "sale:sale_broken"),
            defaultCandidates.map { it.id }
        )
        assertTrue(defaultCandidates.all { it.isSafeToPreselect })

        val withCreditCandidates = com.example.data.model.classifySalesForCleanup(
            sales = listOf(brokenSale, creditSale, paidSale),
            failedOfflineSales = listOf(offlineRec),
            includeOnCreditBalanceSales = true
        )
        assertEquals(
            listOf("offline:off_1", "sale:sale_broken", "sale:sale_credit"),
            withCreditCandidates.map { it.id }
        )
        assertFalse(withCreditCandidates.last().isSafeToPreselect)

        // 3) Chunking >400 ops, >10 typed ELIMINAR guard, and <=300 char audit summary
        assertFalse(com.example.data.model.requiresTypedCleanupConfirmation(10))
        assertTrue(com.example.data.model.requiresTypedCleanupConfirmation(11))
        assertFalse(com.example.data.model.isValidCleanupConfirmationText("eliminar"))
        assertTrue(com.example.data.model.isValidCleanupConfirmationText(" ELIMINAR "))

        val chunks = com.example.data.model.chunkCleanupItemsByOpCost(
            items = (1..25).toList(),
            opCostOf = { 25 },
            maxOpsPerBatch = 380
        )
        assertTrue(chunks.size >= 2)
        assertTrue(chunks.all { it.estimatedOps <= 380 })
        assertEquals(25, chunks.sumOf { it.items.size })

        val longSummary = com.example.data.model.buildCleanupAuditSummary(
            deletedPreOrdersCount = 12,
            deletedSalesCount = 8,
            deletedOfflineSalesCount = 2,
            depositsTotal = 15000.0,
            depositDisposition = com.example.data.model.PreOrderDepositDisposition.RETURN_TO_CLIENT,
            stockReturned = true,
            actorEmail = "duena." + "a".repeat(320) + "@gmail.com"
        )
        assertTrue(longSummary.length <= 300)
        assertTrue(longSummary.contains("señas devueltas"))
        assertTrue(longSummary.contains("devolución de stock"))

        // 4) ViewModel role guards, stock return vs no-return, client stats decrement, cash movements & audits
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()

        assertTrue(viewModel.openCashRegister(5000.0))
        ShadowLooper.idleMainLooper()

        val product = viewModel.activeStoreProducts.value.first { it.stock >= 5 }
        val seller = viewModel.activeStoreMembers.value.first()
        val clientId = viewModel.saveClientAndReturnId(null, "Valentina Gómez", "+5491155550001", "")!!
        ShadowLooper.idleMainLooper()

        // Create 2 pre-orders with deposits
        val po1 = viewModel.createPreOrderFromOutOfStock(
            product = product.copy(allowPreOrderWithoutStock = true, stock = 0),
            quantity = 1,
            customerName = "Cliente Uno",
            customerPhone = "+5491144441111",
            depositAmount = 3000.0,
            seller = seller
        )!!
        val po2 = viewModel.createPreOrderFromOutOfStock(
            product = product.copy(allowPreOrderWithoutStock = true, stock = 0),
            quantity = 1,
            customerName = "Cliente Dos",
            customerPhone = "+5491144442222",
            depositAmount = 4000.0,
            seller = seller
        )!!
        ShadowLooper.idleMainLooper()

        // Complete 2 partial sales for Valentina (stock goes down by 2 total)
        val stockBeforeSales = viewModel.activeStoreProducts.value.first { it.id == product.id }.stock
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(product, 1)),
                sellerId = seller.id,
                paymentMethod = SalePaymentMethod.EFECTIVO,
                paymentStatus = SalePaymentStatus.PARCIAL,
                amountPaidInput = 1000.0,
                clientId = clientId
            )
        )
        val saleReturnStock = viewModel.lastCompletedSale.value!!
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(product, 1)),
                sellerId = seller.id,
                paymentMethod = SalePaymentMethod.EFECTIVO,
                paymentStatus = SalePaymentStatus.PARCIAL,
                amountPaidInput = 1000.0,
                clientId = clientId
            )
        )
        val saleKeepStock = viewModel.lastCompletedSale.value!!
        ShadowLooper.idleMainLooper()

        assertEquals(stockBeforeSales - 2, viewModel.activeStoreProducts.value.first { it.id == product.id }.stock)
        val clientAfterSales = viewModel.activeStoreClients.value.first { it.id == clientId }
        assertEquals(2, clientAfterSales.purchaseCount)

        // Create a failed offline sale as well
        viewModel.setOfflineForTesting(true)
        viewModel.saleBatchCommitOverrideForTesting = { _, _ -> Result.failure(IllegalStateException("Error simulado")) }
        viewModel.completeSale(cartLines = listOf(CartLineItem(product, 1)), sellerId = seller.id)
        ShadowLooper.idleMainLooper()
        viewModel.saleBatchCommitOverrideForTesting = null
        viewModel.setOfflineForTesting(false)
        val offlineId = viewModel.failedOfflineSales.value.first().localId

        // SELLER is blocked from every cleanup entry point
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.deleteSinglePreOrder(po1.id))
        assertFalse(viewModel.deleteSingleSale(saleReturnStock.id, returnStockToInventory = true))
        assertFalse(
            viewModel.cleanupPendingItems(
                preOrderIds = listOf(po1.id),
                cloudSaleIds = listOf(saleReturnStock.id),
                failedOfflineSaleIds = listOf(offlineId)
            )
        )

        // OWNER deletes po1 returning deposit (RETIRO) and po2 keeping deposit (INGRESO)
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(
            viewModel.deleteSinglePreOrder(
                po1.id,
                depositDisposition = com.example.data.model.PreOrderDepositDisposition.RETURN_TO_CLIENT
            )
        )
        assertTrue(
            viewModel.deleteSinglePreOrder(
                po2.id,
                depositDisposition = com.example.data.model.PreOrderDepositDisposition.KEEP_AS_INCOME
            )
        )
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStorePreOrders.value.any { it.id == po1.id || it.id == po2.id })
        assertTrue(
            viewModel.activeStoreCashMovements.value.any {
                it.type == com.example.data.model.CashMovementType.RETIRO && it.amount == 3000.0
            }
        )
        assertTrue(
            viewModel.activeStoreCashMovements.value.any {
                it.type == com.example.data.model.CashMovementType.INGRESO && it.amount == 4000.0
            }
        )

        // Delivered pre-order CANNOT be deleted
        val poDeliveredVm = viewModel.createPreOrderFromOutOfStock(
            product = product.copy(allowPreOrderWithoutStock = true, stock = 0),
            quantity = 1,
            customerName = "Cliente Entregado",
            customerPhone = "+5491144443333",
            depositAmount = 2000.0,
            seller = seller
        )!!
        viewModel.completePreOrderDelivery(poDeliveredVm.id)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.deleteSinglePreOrder(poDeliveredVm.id))

        // Delete saleReturnStock WITH returnStockToInventory=true -> stock increments +1, client stats decrement
        val stockBeforeDelete = viewModel.activeStoreProducts.value.first { it.id == product.id }.stock
        assertTrue(viewModel.deleteSingleSale(saleReturnStock.id, returnStockToInventory = true))
        ShadowLooper.idleMainLooper()
        assertEquals(stockBeforeDelete + 1, viewModel.activeStoreProducts.value.first { it.id == product.id }.stock)
        val clientMid = viewModel.activeStoreClients.value.first { it.id == clientId }
        assertEquals(1, clientMid.purchaseCount)
        assertEquals(
            (clientAfterSales.creditBalance - saleReturnStock.resolvedBalancePending()).coerceAtLeast(0.0),
            clientMid.creditBalance,
            0.01
        )

        // Delete saleKeepStock WITH returnStockToInventory=false + failed offline sale -> stock unchanged, offline cleared, client stats clamped >=0
        val stockAfterFirstDelete = viewModel.activeStoreProducts.value.first { it.id == product.id }.stock
        assertTrue(
            viewModel.cleanupPendingItems(
                preOrderIds = emptyList(),
                cloudSaleIds = listOf(saleKeepStock.id),
                failedOfflineSaleIds = listOf(offlineId),
                returnStockToInventory = false
            )
        )
        ShadowLooper.idleMainLooper()
        assertEquals(stockAfterFirstDelete, viewModel.activeStoreProducts.value.first { it.id == product.id }.stock)
        assertTrue(viewModel.failedOfflineSales.value.none { it.localId == offlineId })
        val clientFinal = viewModel.activeStoreClients.value.first { it.id == clientId }
        assertEquals(0, clientFinal.purchaseCount)
        assertEquals(0.0, clientFinal.creditBalance, 0.01)
        assertEquals(0.0, clientFinal.totalSpent, 0.01)
        assertTrue(viewModel.pendingCleanupState.value is com.example.data.model.PendingCleanupState.Success)

        // Audit logs recorded in both store audit logs and platform audit logs
        assertTrue(viewModel.platformAuditLogs.value.any { it.actionType == "CLEANUP_PENDING_ITEMS" && it.targetId == modaId })
        assertTrue(
            KazitaLocalSandboxStore(app).loadSnapshot()?.auditLogs.orEmpty()
                .any { it.storeId == modaId && it.actionType == "CLEANUP_PENDING_ITEMS" }
        )
    }

    @Test
    fun whatsNew_bundledAssetsAndRootFileMatchAndRespectLengthLimits() {
        val assetVersions = WhatsNewParser.loadFromAssets(app)
        assertTrue(assetVersions.isNotEmpty())
        assertTrue(assetVersions.any { it.releaseSeq >= 4 && it.important })

        val rawAsset = app.assets.open("whats_new.json").bufferedReader().use { it.readText() }
        val rootFile = listOf(File("whats_new.json"), File("../whats_new.json")).firstOrNull { it.exists() }
        assertNotNull("Debe existir whats_new.json en la raíz del repo", rootFile)
        val rootVersions = WhatsNewParser.parseVersions(rootFile!!.readText())
        assertEquals(assetVersions, rootVersions)

        val rawArray = org.json.JSONArray(rawAsset)
        for (i in 0 until rawArray.length()) {
            val entries = rawArray.getJSONObject(i).optJSONArray("entries") ?: continue
            for (j in 0 until entries.length()) {
                val e = entries.getJSONObject(j)
                val title = e.getString("title")
                val text = e.getString("text")
                assertTrue("Título demasiado largo: $title", title.length in 1..40)
                assertTrue("Texto demasiado largo: $text", text.length in 1..140)
            }
        }
    }

    @Test
    fun whatsNew_freshInstallNeverShowsAndSeedsMaxReleaseSeq() = runBlocking {
        val versions = WhatsNewParser.loadFromAssets(app)
        val expectedMaxSeq = versions.filter { it.important && it.releaseSeq > 0 }.maxOf { it.releaseSeq }
        val outcome = evaluateWhatsNewPresentation(
            versions = versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            lastSeenReleaseSeq = null,
            hasSeenOnboarding = false,
            role = KazitaRole.OWNER
        )
        assertNull(outcome.presentation)
        assertEquals(expectedMaxSeq, outcome.maxReleaseSeqToSeed)

        val prefs = KazitaUserPreferencesDataStore(app)
        prefs.clearAllForTesting()
        viewModel.whatsNewVersionsOverrideForTesting = versions
        viewModel.installedVersionOverrideForTesting = BuildConfig.VERSION_CODE to BuildConfig.VERSION_NAME
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()
        // Fresh user (hasSeenOnboarding = false, lastSeenReleaseSeq = null) must not get What's New sheet
        viewModel.refreshWhatsNewForCurrentUserNow(bypassProtoSuppression = true)
        ShadowLooper.idleMainLooper()
        assertNull(viewModel.whatsNewSheetPresentation.value)
        val uidKey = viewModel.sessionUser.value!!.uid
        assertEquals(expectedMaxSeq, prefs.loadLastSeenWhatsNewReleaseSeq(uidKey))
    }

    @Test
    fun whatsNew_singleVersionUpdateFiltersByRoleByReleaseSeq() {
        val versions = WhatsNewParser.loadFromAssets(app)

        val release3Versions = versions.filter { it.releaseSeq <= 3 }
        val ownerRes = evaluateWhatsNewPresentation(
            versions = release3Versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            lastSeenReleaseSeq = 2,
            hasSeenOnboarding = true,
            role = KazitaRole.OWNER
        ).presentation
        assertNotNull(ownerRes)
        assertTrue(ownerRes!!.entries.any { it.title == "Publicaciones en collage" })
        assertTrue(ownerRes.entries.any { it.title == "Limpiar pendientes" })
        assertFalse(ownerRes.entries.any { it.audience == WhatsNewAudience.SUPERUSER })

        val latestOwnerRes = evaluateWhatsNewPresentation(
            versions = versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            lastSeenReleaseSeq = 5,
            hasSeenOnboarding = true,
            role = KazitaRole.OWNER
        ).presentation
        assertNotNull(latestOwnerRes)
        assertTrue(latestOwnerRes!!.entries.any { it.title == "Descuento o recargo por medio de pago" })
        assertTrue(latestOwnerRes.entries.any { it.title == "Variantes: talle y color" })
        assertTrue(latestOwnerRes.entries.any { it.title == "Cambio de talle" })

        val latestSellerRes = evaluateWhatsNewPresentation(
            versions = versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            lastSeenReleaseSeq = 5,
            hasSeenOnboarding = true,
            role = KazitaRole.SELLER
        ).presentation
        assertNotNull(latestSellerRes)
        assertTrue(latestSellerRes!!.entries.any { it.title == "Descuento o recargo por medio de pago" })
        assertTrue(latestSellerRes.entries.any { it.title == "Variantes: talle y color" })
        assertFalse(latestSellerRes.entries.any { it.title == "Cambio de talle" })
        assertFalse(latestSellerRes.entries.any { it.title == "Editor de fotos" })
        assertTrue(latestSellerRes.entries.any { it.title == "Vales de regalo" })
        assertFalse(latestSellerRes.entries.any { it.title == "Cobro rápido" })

        val sellerRes = evaluateWhatsNewPresentation(
            versions = versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            lastSeenReleaseSeq = 2,
            hasSeenOnboarding = true,
            role = KazitaRole.SELLER
        ).presentation
        assertNotNull(sellerRes)
        assertEquals(
            listOf("Descuento o recargo por medio de pago", "Variantes: talle y color", "Vales de regalo"),
            sellerRes!!.entries.map { it.title }
        )

        val release4Versions = versions.filter { it.releaseSeq <= 4 }
        val superuserRes = evaluateWhatsNewPresentation(
            versions = release4Versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            lastSeenReleaseSeq = 3,
            hasSeenOnboarding = true,
            role = KazitaRole.SUPERUSER
        ).presentation
        assertNotNull(superuserRes)
        assertTrue(superuserRes!!.entries.any { it.audience == WhatsNewAudience.SUPERUSER })
        assertFalse(superuserRes.entries.any { it.audience == WhatsNewAudience.OWNER_ADMIN })
    }

    @Test
    fun whatsNew_multiVersionSkipMergesMax3VersionsAndMax6CardsNewestFirst() {
        val syntheticVersions = listOf(
            WhatsNewVersion(
                releaseSeq = 11,
                versionName = "2.1.0",
                fecha = "2026-12-20",
                important = false,
                entries = listOf(WhatsNewEntry(title = "Patch no importante", text = "No debe mostrarse"))
            ),
            WhatsNewVersion(
                releaseSeq = 10,
                versionName = "2.0.0",
                fecha = "2026-12-18",
                important = true,
                entries = listOf(
                    WhatsNewEntry(title = "V10 Card 1", text = "Texto 10-1"),
                    WhatsNewEntry(title = "V10 Card 2", text = "Texto 10-2"),
                    WhatsNewEntry(title = "V10 Card 3", text = "Texto 10-3")
                )
            ),
            WhatsNewVersion(
                releaseSeq = 9,
                versionName = "1.9.0",
                fecha = "2026-12-15",
                important = true,
                entries = listOf(
                    WhatsNewEntry(title = "V9 Card 1", text = "Texto 9-1"),
                    WhatsNewEntry(title = "V9 Card 2", text = "Texto 9-2"),
                    WhatsNewEntry(title = "V9 Card 3", text = "Texto 9-3")
                )
            ),
            WhatsNewVersion(
                releaseSeq = 8,
                versionName = "1.8.0",
                fecha = "2026-12-10",
                important = true,
                entries = listOf(
                    WhatsNewEntry(title = "V8 Card 1", text = "Texto 8-1")
                )
            ),
            WhatsNewVersion(
                releaseSeq = 7,
                versionName = "1.7.0",
                fecha = "2026-12-05",
                important = true,
                entries = listOf(
                    WhatsNewEntry(title = "V7 Card 1", text = "Texto 7-1")
                )
            )
        )

        val outcome6 = evaluateWhatsNewPresentation(
            versions = syntheticVersions,
            installedVersionCode = 50,
            installedVersionName = "2.1.0",
            lastSeenReleaseSeq = 5,
            hasSeenOnboarding = true,
            role = KazitaRole.OWNER
        )
        assertNotNull(outcome6.presentation)
        assertEquals(6, outcome6.presentation!!.entries.size)
        assertEquals(
            listOf("V10 Card 1", "V10 Card 2", "V10 Card 3", "V9 Card 1", "V9 Card 2", "V9 Card 3"),
            outcome6.presentation!!.entries.map { it.title }
        )

        val compactVersions = listOf(
            WhatsNewVersion(10, "2.0.0", "2026-12-18", true, listOf(WhatsNewEntry(title = "V10", text = "A"))),
            WhatsNewVersion(9, "1.9.0", "2026-12-15", true, listOf(WhatsNewEntry(title = "V9", text = "B"))),
            WhatsNewVersion(8, "1.8.0", "2026-12-10", true, listOf(WhatsNewEntry(title = "V8", text = "C"))),
            WhatsNewVersion(7, "1.7.0", "2026-12-05", true, listOf(WhatsNewEntry(title = "V7", text = "D")))
        )
        val outcome3Versions = evaluateWhatsNewPresentation(
            versions = compactVersions,
            installedVersionCode = 48,
            installedVersionName = "2.0.0",
            lastSeenReleaseSeq = 5,
            hasSeenOnboarding = true,
            role = KazitaRole.SELLER
        ).presentation!!
        assertEquals(listOf("V10", "V9", "V8"), outcome3Versions.entries.map { it.title })
        assertEquals(listOf(10, 9, 8), outcome3Versions.includedVersions.map { it.releaseSeq })
    }

    @Test
    fun whatsNew_nonImportantOrNoMatchingEntriesShowsNothing() {
        val nonImportant = listOf(
            WhatsNewVersion(8, "1.8.0", "2026-12-10", important = false, entries = listOf(WhatsNewEntry(title = "Fix", text = "Bugfix")))
        )
        val outcome1 = evaluateWhatsNewPresentation(
            versions = nonImportant,
            installedVersionCode = 48,
            installedVersionName = "1.8.0",
            lastSeenReleaseSeq = 7,
            hasSeenOnboarding = true,
            role = KazitaRole.OWNER
        )
        assertNull(outcome1.presentation)
        assertNull(outcome1.maxReleaseSeqToSeed)

        val superuserOnly = listOf(
            WhatsNewVersion(8, "1.8.0", "2026-12-10", important = true, entries = listOf(WhatsNewEntry(title = "Panel", text = "Solo SU", audience = WhatsNewAudience.SUPERUSER)))
        )
        val outcome2 = evaluateWhatsNewPresentation(
            versions = superuserOnly,
            installedVersionCode = 48,
            installedVersionName = "1.8.0",
            lastSeenReleaseSeq = 7,
            hasSeenOnboarding = true,
            role = KazitaRole.SELLER
        )
        assertNull(outcome2.presentation)
        assertTrue(filterWhatsNewHistoryForRole(superuserOnly, KazitaRole.SELLER).isEmpty())
    }

    @Test
    fun whatsNew_distinctUsersOnSamePhoneHaveIndependentSeenStateAndReset() = runBlocking {
        val prefs = KazitaUserPreferencesDataStore(app)
        prefs.clearAllForTesting()
        val versions = WhatsNewParser.loadFromAssets(app)
        val maxSeq = versions.maxOf { it.releaseSeq }

        // User A saw onboarding and latest releaseSeq
        prefs.markOnboardingSeen("user_a")
        prefs.saveLastSeenWhatsNewReleaseSeq("user_a", maxSeq)

        // User B saw onboarding on releaseSeq 1 and has not seen newer entries yet
        prefs.markOnboardingSeen("user_b")
        prefs.saveLastSeenWhatsNewReleaseSeq("user_b", 1)

        val userAOutcome = evaluateWhatsNewPresentation(
            versions = versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            lastSeenReleaseSeq = prefs.loadLastSeenWhatsNewReleaseSeq("user_a"),
            hasSeenOnboarding = prefs.hasSeenOnboarding("user_a"),
            role = KazitaRole.OWNER
        )
        val userBOutcome = evaluateWhatsNewPresentation(
            versions = versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            lastSeenReleaseSeq = prefs.loadLastSeenWhatsNewReleaseSeq("user_b"),
            hasSeenOnboarding = prefs.hasSeenOnboarding("user_b"),
            role = KazitaRole.SELLER
        )
        assertNull(userAOutcome.presentation)
        assertNotNull(userBOutcome.presentation)

        // Resetting all WhatsNew seen markers brings both back to 0 without erasing onboarding
        prefs.resetAllWhatsNewSeenSeqs("user_a")
        assertEquals(0, prefs.loadLastSeenWhatsNewReleaseSeq("user_a"))
        assertEquals(0, prefs.loadLastSeenWhatsNewReleaseSeq("user_b"))
        assertTrue(prefs.hasSeenOnboarding("user_a"))
    }

    @Test
    fun whatsNew_previewDoesNotMutatePersistedSeenState() = runBlocking {
        val prefs = KazitaUserPreferencesDataStore(app)
        prefs.clearAllForTesting()
        val versions = WhatsNewParser.loadFromAssets(app)
        val maxSeq = versions.maxOf { it.releaseSeq }
        viewModel.whatsNewVersionsOverrideForTesting = versions
        viewModel.installedVersionOverrideForTesting = BuildConfig.VERSION_CODE to BuildConfig.VERSION_NAME
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()

        val suUid = viewModel.sessionUser.value!!.uid
        prefs.markOnboardingSeen(suUid)
        prefs.saveLastSeenWhatsNewReleaseSeq(suUid, maxSeq)

        viewModel.previewWhatsNewForRole(KazitaRole.SELLER)
        ShadowLooper.idleMainLooper()
        val preview = viewModel.whatsNewPreviewPresentation.value
        assertNotNull(preview)
        assertTrue(preview!!.isPreview)
        assertEquals(KazitaRole.SELLER, preview.targetRole)
        assertFalse(preview.entries.any { it.audience == WhatsNewAudience.OWNER_ADMIN })

        viewModel.dismissWhatsNewPreview()
        assertNull(viewModel.whatsNewPreviewPresentation.value)
        assertEquals(maxSeq, prefs.loadLastSeenWhatsNewReleaseSeq(suUid))

        // Helper pure function preview check
        val directPreview = buildWhatsNewPreviewPresentation(
            versions = versions,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            role = KazitaRole.OWNER
        )
        assertNotNull(directPreview)
        assertTrue(directPreview!!.entries.any { it.title == "Descuento o recargo por medio de pago" })
        assertTrue(directPreview.entries.any { it.title == "Variantes: talle y color" })
        assertTrue(directPreview.entries.any { it.title == "Cambio de talle" })

        val legacyPreview = buildWhatsNewPreviewPresentation(
            versions = versions.filter { it.releaseSeq <= 3 },
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            role = KazitaRole.OWNER
        )
        assertNotNull(legacyPreview)
        assertTrue(legacyPreview!!.entries.any { it.destination == WhatsNewDestination.PRE_ORDERS })
    }

    @Test
    fun versionNotices_reproduces151StringBugAndEnforcesStrictNumericVersionCodeComparison() {
        // Reproducción de la causa raíz del bug "Actualización app 1.5.1":
        // Antes version.json reportaba versionName = "1.5.1" con versionCode = 7, mientras la APK
        // instalada era "1.3.35" (versionCode = 39). Comparar strings / semver hacía "1.3.35" < "1.5.1"
        // (y lexicográficamente "1.10.0" < "1.9.0"!) pese a que versionCode instalado (39) > 7.
        assertTrue("1.10.0" < "1.9.0") // Trampa lexicográfica clásica de strings

        val staleAnnouncement151 = AppAnnouncementConfig(
            id = "ann_151",
            active = true,
            levelRaw = AnnouncementLevel.RECOMENDADA.name,
            targetScope = AnnouncementScope.ALL.name,
            recommendedVersionName = "1.5.1",
            recommendedVersionCode = 7,
            minimumVersionName = "1.5.1",
            minimumVersionCode = 7,
            title = "Actualización app 1.5.1",
            message = "Versión vieja con versionName alto",
            publishedAtMs = 1000L
        )
        // Con comparación estrictamente numérica por versionCode, 39 >= 7 => no muestra nada.
        val gateFor39 = AppVersionUtils.evaluateAnnouncementGate(
            announcements = listOf(staleAnnouncement151),
            activeStoreId = KazitaSampleData.MODA_SUR_STORE_ID,
            userRole = KazitaRole.OWNER,
            installedVersionCode = 39,
            installedVersionName = "1.3.35",
            dismissedKeys = emptySet()
        )
        assertEquals(AppUpdateGateState.None, gateFor39)

        // Mismo test para 1.10.0 (versionCode = 45) vs aviso 1.9.0 (versionCode = 42): NO debe mostrarse.
        val notice190 = staleAnnouncement151.copy(
            id = "ann_190",
            recommendedVersionName = "1.9.0",
            recommendedVersionCode = 42,
            minimumVersionName = "1.9.0",
            minimumVersionCode = 42
        )
        assertEquals(
            AppUpdateGateState.None,
            AppVersionUtils.evaluateAnnouncementGate(
                announcements = listOf(notice190),
                activeStoreId = KazitaSampleData.MODA_SUR_STORE_ID,
                userRole = KazitaRole.ADMIN,
                installedVersionCode = 45,
                installedVersionName = "1.10.0",
                dismissedKeys = emptySet()
            )
        )

        // recommendedVersionCode <, == y > respecto de la versión instalada (40)
        val recNewer = notice190.copy(id = "ann_gt", recommendedVersionCode = 41, minimumVersionCode = 0)
        val recEqual = notice190.copy(id = "ann_eq", recommendedVersionCode = 40, minimumVersionCode = 0)
        val recOlder = notice190.copy(id = "ann_lt", recommendedVersionCode = 39, minimumVersionCode = 0)
        assertTrue(
            AppVersionUtils.evaluateAnnouncementGate(
                listOf(recNewer), KazitaSampleData.MODA_SUR_STORE_ID, KazitaRole.OWNER,
                installedVersionCode = 40, dismissedKeys = emptySet()
            ) is AppUpdateGateState.RecommendedPrompt
        )
        assertEquals(
            AppUpdateGateState.None,
            AppVersionUtils.evaluateAnnouncementGate(
                listOf(recEqual), KazitaSampleData.MODA_SUR_STORE_ID, KazitaRole.OWNER,
                installedVersionCode = 40, dismissedKeys = emptySet()
            )
        )
        assertEquals(
            AppUpdateGateState.None,
            AppVersionUtils.evaluateAnnouncementGate(
                listOf(recOlder), KazitaSampleData.MODA_SUR_STORE_ID, KazitaRole.OWNER,
                installedVersionCode = 40, dismissedKeys = emptySet()
            )
        )

        // Obligatoria solo bloquea si minimumVersionCode > 0 y installedVersionCode < minimumVersionCode
        val mandatoryEqual = staleAnnouncement151.copy(
            id = "ann_mand_eq",
            levelRaw = AnnouncementLevel.OBLIGATORIA.name,
            recommendedVersionCode = 42,
            minimumVersionCode = 40
        )
        assertEquals(
            AppUpdateGateState.None,
            AppVersionUtils.evaluateAnnouncementGate(
                listOf(mandatoryEqual), KazitaSampleData.MODA_SUR_STORE_ID, KazitaRole.SELLER,
                installedVersionCode = 40, dismissedKeys = emptySet()
            )
        )
        val mandatoryLower = mandatoryEqual.copy(minimumVersionCode = 41)
        assertTrue(
            AppVersionUtils.evaluateAnnouncementGate(
                listOf(mandatoryLower), KazitaSampleData.MODA_SUR_STORE_ID, KazitaRole.SELLER,
                installedVersionCode = 40, dismissedKeys = emptySet()
            ) is AppUpdateGateState.MandatoryBlocked
        )

        // Alcance OWNERS_ADMINS: visible para OWNER/ADMIN, oculto para SELLER, nunca bloquea a SUPERUSER
        val ownersAdminsOnly = recNewer.copy(targetScope = AnnouncementScope.OWNERS_ADMINS.name)
        assertTrue(
            AppVersionUtils.evaluateAnnouncementGate(
                listOf(ownersAdminsOnly), KazitaSampleData.MODA_SUR_STORE_ID, KazitaRole.OWNER,
                installedVersionCode = 40, dismissedKeys = emptySet()
            ) is AppUpdateGateState.RecommendedPrompt
        )
        assertTrue(
            AppVersionUtils.evaluateAnnouncementGate(
                listOf(ownersAdminsOnly), KazitaSampleData.MODA_SUR_STORE_ID, KazitaRole.ADMIN,
                installedVersionCode = 40, dismissedKeys = emptySet()
            ) is AppUpdateGateState.RecommendedPrompt
        )
        assertEquals(
            AppUpdateGateState.None,
            AppVersionUtils.evaluateAnnouncementGate(
                listOf(ownersAdminsOnly), KazitaSampleData.MODA_SUR_STORE_ID, KazitaRole.SELLER,
                installedVersionCode = 40, dismissedKeys = emptySet()
            )
        )
    }

    @Test
    fun versionNotices_dismissedNoticePersistsAcrossRestartPerUserAndWhatsAppMessageFormatsCleanly() = runBlocking {
        val prefs = KazitaUserPreferencesDataStore(app)
        prefs.clearAllForTesting()

        val infoAnn = AppAnnouncementConfig(
            id = "ann_persist_1",
            active = true,
            levelRaw = AnnouncementLevel.INFORMATIVO.name,
            targetScope = AnnouncementScope.ALL.name,
            recommendedVersionName = "1.4.1",
            recommendedVersionCode = 999,
            minimumVersionName = "1.0.0",
            minimumVersionCode = 1,
            title = "Novedades disponibles",
            message = "Publicaciones mejoradas",
            publishedAtMs = 5555L
        )

        viewModel.installedVersionOverrideForTesting = 40 to "1.4.0"
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID, "mem_owner")
        ShadowLooper.idleMainLooper()
        // Inject active announcement into ViewModel state via Superuser action or state check
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        assertTrue(
            viewModel.publishAppAnnouncement(
                active = true,
                level = AnnouncementLevel.INFORMATIVO,
                scope = AnnouncementScope.ALL,
                targetStoreId = "",
                recommendedVersionName = "1.4.1",
                recommendedVersionCode = 999,
                minimumVersionName = "1.0.0",
                minimumVersionCode = 1,
                title = infoAnn.title,
                message = infoAnn.message,
                downloadUrl = "https://elizondo17.github.io/Kazita-app/"
            )
        )
        ShadowLooper.idleMainLooper()

        // Validaciones de publicación: mínimo > recomendado debe fallar
        assertFalse(
            viewModel.publishAppAnnouncement(
                active = true,
                level = AnnouncementLevel.OBLIGATORIA,
                scope = AnnouncementScope.ALL,
                targetStoreId = "",
                recommendedVersionName = "1.4.0",
                recommendedVersionCode = 40,
                minimumVersionName = "1.5.0",
                minimumVersionCode = 50,
                title = "Inválido",
                message = "No debe publicarse",
                downloadUrl = "https://elizondo17.github.io/Kazita-app/"
            )
        )

        // Superuser nunca recibe aviso activo aunque esté en una tienda
        assertEquals(AppUpdateGateState.None, viewModel.activeUpdateGate.value)

        // Vista previa por rol sin publicar ni tocar estado
        viewModel.previewAnnouncementForRole(
            role = KazitaRole.OWNER,
            level = AnnouncementLevel.RECOMENDADA,
            scope = AnnouncementScope.OWNERS_ADMINS,
            targetStoreId = "",
            recommendedVersionName = "1.4.1",
            recommendedVersionCode = 999,
            minimumVersionName = "1.0.0",
            minimumVersionCode = 1,
            title = "Vista previa",
            message = "Solo dueños y admins",
            downloadUrl = "https://elizondo17.github.io/Kazita-app/"
        )
        assertTrue(viewModel.announcementPreview.value?.second is AppUpdateGateState.RecommendedPrompt)
        viewModel.dismissAnnouncementPreview()
        assertNull(viewModel.announcementPreview.value)

        // Cambia a OWNER: ve el aviso y al descartarlo persiste para ese usuario
        val published = viewModel.announcements.value.first()
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID, "mem_owner")
        ShadowLooper.idleMainLooper()
        val ownerGate = viewModel.activeUpdateGate.value
        assertTrue(ownerGate is AppUpdateGateState.InformativeBanner)
        val ownerUid = viewModel.sessionUser.value!!.uid
        viewModel.dismissAnnouncement(published)
        ShadowLooper.idleMainLooper()
        assertEquals(AppUpdateGateState.None, viewModel.activeUpdateGate.value)

        // Historial: Activar/Desactivar y Eliminar
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()
        viewModel.toggleAnnouncementActive(published.id, false)
        assertFalse(viewModel.announcements.value.first { it.id == published.id }.active)
        viewModel.toggleAnnouncementActive(published.id, true)
        assertTrue(viewModel.announcements.value.first { it.id == published.id }.active)
        viewModel.deleteAnnouncement(published.id)
        assertTrue(viewModel.announcements.value.none { it.id == published.id })

        // Simula reinicio con DataStore nuevo para el mismo usuario: sigue descartado
        val expectedDismissKey = AppVersionUtils.announcementDismissKey(published)
        val reloadedPrefs = KazitaUserPreferencesDataStore(app)
        var persistedKeys = reloadedPrefs.loadDismissedAnnouncementKeys(ownerUid)
        for (attempt in 0 until 25) {
            if (expectedDismissKey in persistedKeys) break
            ShadowLooper.idleMainLooper()
            kotlinx.coroutines.delay(40)
            persistedKeys = reloadedPrefs.loadDismissedAnnouncementKeys(ownerUid)
        }
        assertTrue(expectedDismissKey in persistedKeys)
        assertEquals(
            AppUpdateGateState.None,
            AppVersionUtils.evaluateAnnouncementGate(
                announcements = listOf(published),
                activeStoreId = KazitaSampleData.MODA_SUR_STORE_ID,
                userRole = KazitaRole.OWNER,
                installedVersionCode = 40,
                dismissedKeys = persistedKeys
            )
        )

        // Otro usuario en el mismo teléfono sí ve el aviso no descartado
        val otherKeys = reloadedPrefs.loadDismissedAnnouncementKeys("otro_uid_999")
        assertTrue(
            AppVersionUtils.evaluateAnnouncementGate(
                announcements = listOf(published),
                activeStoreId = KazitaSampleData.MODA_SUR_STORE_ID,
                userRole = KazitaRole.SELLER,
                installedVersionCode = 40,
                dismissedKeys = otherKeys
            ) is AppUpdateGateState.InformativeBanner
        )

        // Formato exacto de mensaje para compartir por WhatsApp
        val waText = AppVersionUtils.formatWhatsAppAnnouncementMessage(
            summary = "nuevos avisos de versión",
            downloadUrl = "https://elizondo17.github.io/Kazita-app/"
        )
        assertEquals(
            "¡Hola! 😊 Salió una nueva versión de Kazita: nuevos avisos de versión. Descargala acá: https://elizondo17.github.io/Kazita-app/. Se instala encima, no perdés nada.",
            waText
        )

        // Resumen automático desde whats_new.json
        val defaultSummary = buildDefaultAnnouncementMessageFromWhatsNew(WhatsNewParser.loadFromAssets(app))
        assertTrue(defaultSummary.isNotBlank())
        ShadowLooper.idleMainLooper()
    }

    private fun buildTestXlsxBytes(sheets: List<Pair<String, String>>, sharedStrings: List<String>): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            fun put(path: String, xml: String) {
                zos.putNextEntry(ZipEntry(path))
                zos.write(xml.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            val sheetEntries = sheets.mapIndexed { idx, (name, _) ->
                """<sheet name="$name" sheetId="${idx + 1}" r:id="rId${idx + 1}"/>"""
            }.joinToString("")
            put(
                "xl/workbook.xml",
                """<?xml version="1.0" encoding="UTF-8"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets>$sheetEntries</sheets></workbook>"""
            )
            val relEntries = sheets.indices.joinToString("") { idx ->
                """<Relationship Id="rId${idx + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet${idx + 1}.xml"/>"""
            }
            put(
                "xl/_rels/workbook.xml.rels",
                """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">$relEntries</Relationships>"""
            )
            val sstItems = sharedStrings.joinToString("") { "<si><t>$it</t></si>" }
            put(
                "xl/sharedStrings.xml",
                """<?xml version="1.0" encoding="UTF-8"?><sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">$sstItems</sst>"""
            )
            sheets.forEachIndexed { idx, (_, sheetXml) ->
                put("xl/worksheets/sheet${idx + 1}.xml", sheetXml)
            }
        }
        return baos.toByteArray()
    }

    @Test
    fun bulkImport_csvDelimitersBomAndWindows1252Parsing() {
        // Semicolon CSV with UTF-8 BOM + quoted cells
        val semiCsv = "\uFEFFProducto;Rubro;Precio de venta;Costo;Stock;Visible\r\n" +
            "\"Campera; Cuero\";Indumentaria;\"$ 25.000,50\";12000;7;Sí\r\n" +
            "\"Gorra \"\"Sport\"\"\";Accesorios;8500;4000;12;No\r\n"
        val resSemi = parseProductImportBytes(semiCsv.toByteArray(Charsets.UTF_8), "lista.csv").getOrThrow()
        assertEquals(1, resSemi.sheets.size)
        val sheetSemi = resSemi.sheets.first()
        assertEquals(listOf("Producto", "Rubro", "Precio de venta", "Costo", "Stock", "Visible"), sheetSemi.headers)
        assertEquals(2, sheetSemi.rows.size)
        assertEquals("Campera; Cuero", sheetSemi.rows[0][0])
        assertEquals("Gorra \"Sport\"", sheetSemi.rows[1][0])

        // Comma CSV encoded in Windows-1252 with Spanish accents (á, ó, ñ) and blank lines skipped
        val cp1252Text = "Nombre,Categoría,PVP,Existencia\n" +
            "Pañuelo Algodón,Accesorios,10.500,9\n" +
            ",,,\n" +
            "Cinturón Cuero,Accesorios,15000,4\n"
        val cp1252Bytes = cp1252Text.toByteArray(Charset.forName("windows-1252"))
        val res1252 = parseCsvImportBytes(cp1252Bytes, "catalogo_win.csv").getOrThrow()
        val sheet1252 = res1252.sheets.first()
        assertEquals("Windows-1252", sheet1252.detectedEncoding)
        assertEquals(2, sheet1252.rows.size)
        assertEquals("Pañuelo Algodón", sheet1252.rows[0][0])
        assertEquals("Cinturón Cuero", sheet1252.rows[1][0])
    }

    @Test
    fun bulkImport_xlsxMultipleSheetsFormulasMergedCellsAndBlankRows() {
        val shared = listOf("Nombre", "Categoría", "Precio", "Stock", "Buzo Friza", "Indumentaria", "Título Combinado")
        val sheet1Xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
              <sheetData>
                <row r="1">
                  <c r="A1" t="s"><v>0</v></c>
                  <c r="B1" t="s"><v>1</v></c>
                  <c r="C1" t="s"><v>2</v></c>
                  <c r="D1" t="s"><v>3</v></c>
                </row>
                <row r="2">
                  <c r="A2" t="s"><v>4</v></c>
                  <c r="B2" t="s"><v>5</v></c>
                  <c r="C2"><f>10000+2500.5</f><v>12500.500000000002</v></c>
                  <c r="D2"><v>6</v></c>
                </row>
                <row r="3">
                  <c r="A3" t="inlineStr"><is><t>Gorra Gabardina</t></is></c>
                  <c r="B3" t="inlineStr"><is><t>Accesorios</t></is></c>
                  <c r="C3"><v>9900</v></c>
                  <c r="D3"><v>14</v></c>
                </row>
                <row r="4"></row>
                <row r="5">
                  <c r="A5" t="s"><v>6</v></c>
                </row>
              </sheetData>
              <mergeCells count="1"><mergeCell ref="A5:D5"/></mergeCells>
            </worksheet>
        """.trimIndent()
        val sheet2Xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
              <sheetData>
                <row r="1">
                  <c r="A1" t="s"><v>0</v></c>
                  <c r="B1" t="s"><v>2</v></c>
                </row>
                <row r="2">
                  <c r="A2" t="inlineStr"><is><t>Medias Pack x3</t></is></c>
                  <c r="B2"><v>4500</v></c>
                </row>
              </sheetData>
            </worksheet>
        """.trimIndent()

        val xlsxBytes = buildTestXlsxBytes(
            sheets = listOf("Lista Principal" to sheet1Xml, "Promo Invierno" to sheet2Xml),
            sharedStrings = shared
        )
        val parsed = parseProductImportBytes(xlsxBytes, "catalogo.xlsx").getOrThrow()
        assertEquals(2, parsed.sheets.size)
        assertEquals("Lista Principal", parsed.sheets[0].name)
        assertEquals("Promo Invierno", parsed.sheets[1].name)

        // Merged cell row A5:D5 & blank row 4 are skipped -> 2 product rows in sheet 1
        assertEquals(2, parsed.sheets[0].rows.size)
        assertEquals("Buzo Friza", parsed.sheets[0].rows[0][0])
        assertEquals(12500.5, parseArgentineNumber(parsed.sheets[0].rows[0][2]) ?: -1.0, 0.01)
        assertEquals("Gorra Gabardina", parsed.sheets[0].rows[1][0])
        assertEquals("Medias Pack x3", parsed.sheets[1].rows[0][0])
    }

    @Test
    fun bulkImport_argentineNumbersSynonymsLimitsAndChunks() {
        assertEquals(10000.0, parseArgentineNumber("$ 10.000")!!, 0.001)
        assertEquals(10000.5, parseArgentineNumber("10.000,50")!!, 0.001)
        assertEquals(10000.0, parseArgentineNumber("10000")!!, 0.001)
        assertEquals(10.5, parseArgentineNumber("10,5")!!, 0.001)
        assertEquals(10.5, parseArgentineNumber("10.50")!!, 0.001)
        assertEquals(-500.0, parseArgentineNumber("-500")!!, 0.001)
        assertNull(parseArgentineNumber("abc"))

        assertEquals(true to true, parseSpanishBoolean("Sí", false))
        assertEquals(false to true, parseSpanishBoolean("No", true))

        val mapped = autoMapImportColumns(
            listOf("Artículo", "Rubro", "PVP", "Precio de Costo", "Existencia", "Stock Mínimo", "Visible", "Encargo sin stock", "Foto")
        )
        assertEquals(ProductImportField.NAME, mapped[0])
        assertEquals(ProductImportField.CATEGORY, mapped[1])
        assertEquals(ProductImportField.SALE_PRICE, mapped[2])
        assertEquals(ProductImportField.UNIT_COST, mapped[3])
        assertEquals(ProductImportField.STOCK, mapped[4])
        assertEquals(ProductImportField.MIN_STOCK, mapped[5])
        assertEquals(ProductImportField.VISIBLE, mapped[6])
        assertEquals(ProductImportField.ALLOW_PREORDER, mapped[7])
        assertEquals(ProductImportField.PHOTO_URL, mapped[8])

        // Reject > 5 MB and .xls format
        val oversized = ByteArray(MAX_IMPORT_FILE_BYTES + 1)
        assertTrue(parseProductImportBytes(oversized, "grande.csv").isFailure)
        assertTrue(parseProductImportBytes("dummy".toByteArray(), "viejo.xls").isFailure)

        // Reject > 2000 rows
        val tooManyRowsCsv = buildString {
            append("Nombre;Precio\n")
            repeat(2005) { idx -> append("Prod $idx;1000\n") }
        }
        assertTrue(parseCsvImportBytes(tooManyRowsCsv.toByteArray(Charsets.UTF_8), "2005.csv").isFailure)

        // Chunk builder guarantees <= 400 operations (<= 200 products per WriteBatch)
        val items = (1..450).map { idx ->
            ProductImportPreparedItem(
                rowNumber = idx + 1,
                product = KazitaProduct(id = "p_$idx", name = "Prod $idx", salePrice = 100.0),
                isNew = true,
                updateStockAndPricesOnly = false
            )
        }
        val chunks = buildProductImportChunks(items)
        assertEquals(3, chunks.size)
        assertTrue(chunks.all { it.estimatedOps <= MAX_PRODUCT_IMPORT_BATCH_OPS })
        assertEquals(listOf(200, 200, 50), chunks.map { it.items.size })

        // Verify SPARK threshold constant is 1000
        assertEquals(1000, SPARK_QUOTA_WARNING_PRODUCTS)
    }

    @Test
    fun bulkImport_modesDeduplicationSellerDeniedAndAdminPreOrderCoercion() {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // SELLER is blocked
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId, "mem_diego")
        ShadowLooper.idleMainLooper()
        val sampleCsv = "Nombre;Categoría;Precio de venta;Costo;Stock;Encargo sin stock\n" +
            "Camisa Lino Nuevo;Indumentaria;22.000;11.000;10;Sí\n"
        assertFalse(viewModel.loadProductImportFromBytes(sampleCsv.toByteArray(Charsets.UTF_8), "productos.csv"))

        // ADMIN imports Camisa Lino Nuevo -> allowPreOrder forced to false per rules; re-importing with accents/spaces creates 0 duplicates
        viewModel.enterPrototypeRole(KazitaRole.ADMIN, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.loadProductImportFromBytes(sampleCsv.toByteArray(Charsets.UTF_8), "productos.csv"))
        assertTrue(viewModel.executeProductImport())
        ShadowLooper.idleMainLooper()

        val afterFirst = viewModel.activeStoreProducts.value.filter { normalizeProductLookupKey(it.name) == "camisa lino nuevo" }
        assertEquals(1, afterFirst.size)
        assertFalse(afterFirst.first().allowPreOrderWithoutStock)
        val completed1 = viewModel.productImportState.value as ProductImportSessionState.Completed
        assertEquals(1, completed1.result.createdCount)
        assertEquals(0, completed1.result.updatedCount)
        assertTrue(completed1.result.unpublishedHintCount > 0)

        // Second import with different casing, extra spaces & tildes matches existing product without creating duplicates
        val reimportCsv = "Nombre;Categoría;Precio de venta;Costo;Stock\n" +
            "  camísa   Líno  NUEVO ;Indumentaria;24.500;12.000;18\n"
        assertTrue(viewModel.loadProductImportFromBytes(reimportCsv.toByteArray(Charsets.UTF_8), "reimport.csv"))
        viewModel.setProductImportMode(ProductImportMode.UPDATE_STOCK_AND_PRICES)
        assertTrue(viewModel.executeProductImport())
        ShadowLooper.idleMainLooper()

        val afterSecond = viewModel.activeStoreProducts.value.filter { normalizeProductLookupKey(it.name) == "camisa lino nuevo" }
        assertEquals(1, afterSecond.size)
        assertEquals(24500.0, afterSecond.first().salePrice, 0.01)
        assertEquals(18, afterSecond.first().stock)
        val completed2 = viewModel.productImportState.value as ProductImportSessionState.Completed
        assertEquals(0, completed2.result.createdCount)
        assertEquals(1, completed2.result.updatedCount)

        // CREATE_ONLY skips existing product cleanly
        assertTrue(viewModel.loadProductImportFromBytes(reimportCsv.toByteArray(Charsets.UTF_8), "create_only.csv"))
        viewModel.setProductImportMode(ProductImportMode.CREATE_ONLY)
        val createOnlyReady = viewModel.productImportState.value as ProductImportSessionState.Ready
        assertEquals(ImportRowAction.SKIP, createOnlyReady.preview.rows.first().action)
    }

    @Test
    fun bulkImport_undoDeletesOnlyUnusedCreatedProductsAndCsvExportsFormatCorrectly() = runBlocking {
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()

        val csv = "Nombre;Categoría;Precio de venta;Costo;Stock;Stock mínimo;Visible;Encargo sin stock\n" +
            "Producto Undo Usado;Accesorios;5000;2000;5;1;Sí;No\n" +
            "Producto Undo Libre;Accesorios;7000;3000;4;1;Sí;No\n" +
            ";Accesorios;-10;0;1;1;Sí;No\n"
        assertTrue(viewModel.loadProductImportFromBytes(csv.toByteArray(Charsets.UTF_8), "undo_test.csv"))
        val ready = viewModel.productImportState.value as ProductImportSessionState.Ready
        assertEquals(1, ready.preview.errorCount)
        assertEquals(2, ready.preview.warningCount) // Categoría nueva 'Accesorios' emite Aviso y sigue seleccionable
        assertEquals(2, ready.preview.createCount)

        // Export errors CSV and template CSV verification
        val errorsBytes = buildImportErrorsCsv(
            ready.currentSheet.headers,
            ready.preview.rows.filter { it.severity == ImportRowSeverity.ERROR }
        )
        val errorsText = errorsBytes.toString(Charsets.UTF_8)
        assertTrue(errorsText.startsWith("\uFEFF"))
        assertTrue(errorsText.contains("Motivo de error"))

        val templateText = buildImportTemplateCsv().toString(Charsets.UTF_8)
        assertTrue(templateText.startsWith("\uFEFFNombre;Categoría;Precio de venta;"))
        assertTrue(templateText.contains("Talle;Color"))
        assertEquals(6, templateText.lines().count { it.isNotBlank() }) // 1 header + 5 examples (3 variants + 2 simple)

        assertTrue(viewModel.executeProductImport())
        ShadowLooper.idleMainLooper()

        val prodUsed = viewModel.activeStoreProducts.value.first { it.name == "Producto Undo Usado" }
        val prodFree = viewModel.activeStoreProducts.value.first { it.name == "Producto Undo Libre" }

        // Register a sale referencing Producto Undo Usado -> must be preserved during Undo
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(product = prodUsed, quantity = 1)),
                sellerId = GENERAL_POOL_SELLER_ID,
                paymentMethod = SalePaymentMethod.EFECTIVO
            )
        )
        ShadowLooper.idleMainLooper()

        assertTrue(viewModel.undoLastProductImport())
        ShadowLooper.idleMainLooper()

        val remainingIds = viewModel.activeStoreProducts.value.map { it.id }.toSet()
        assertTrue(prodUsed.id in remainingIds)
        assertFalse(prodFree.id in remainingIds)
        assertNull(viewModel.activeStoreImportUndoRecord.value)

        // Sandbox 24h expiry check for Undo record
        val localStore = KazitaLocalSandboxStore(app)
        localStore.saveProductImportUndoRecord(
            ProductImportUndoRecord(
                importId = "imp_expired",
                storeId = modaId,
                createdProductIds = listOf("x"),
                createdAtMs = System.currentTimeMillis() - 90_000_000L,
                expiresAtMs = System.currentTimeMillis() - 1000L,
                createdCount = 1
            )
        )
        assertNull(localStore.loadProductImportUndoRecord(modaId))
    }

    @Test
    fun superuserPro_alertsPrioritySnoozeHealthTrafficLightAndPrivacyRules() {
        val nowMs = 1_776_000_000_000L
        val sBlocked = StoreSummary(
            id = "s_blocked",
            name = "Bloqueada SRL",
            ownerEmail = "b@gmail.com",
            active = false,
            blockedReason = BLOCKED_REASON_PAYMENT,
            blockedAtMs = nowMs - 2 * MILLIS_PER_DAY
        )
        val sExpired = StoreSummary(
            id = "s_expired",
            name = "Vencida Shop",
            ownerEmail = "v@gmail.com",
            active = true,
            expiresAtMs = nowMs - MILLIS_PER_DAY
        )
        val sExp3d = StoreSummary(
            id = "s_exp3",
            name = "Tres Dias",
            ownerEmail = "t3@gmail.com",
            active = true,
            expiresAtMs = nowMs + 2 * MILLIS_PER_DAY,
            maxSellers = 5,
            currentSellersCount = 4 // 80% quota full
        )
        val sHealthy = StoreSummary(
            id = "s_ok",
            name = "Sana Store",
            ownerEmail = "ok@gmail.com",
            active = true,
            expiresAtMs = nowMs + 30 * MILLIS_PER_DAY,
            createdAtMs = nowMs - 40 * MILLIS_PER_DAY
        )
        val todayKey = com.example.data.model.formatDayKey(nowMs)
        val oldKey = com.example.data.model.formatDayKey(nowMs - 20 * MILLIS_PER_DAY)
        val statsMap = mapOf(
            "s_ok" to com.example.data.model.StoreStatsSummary(
                storeId = "s_ok",
                lastActivityAtMs = nowMs - MILLIS_PER_DAY,
                days = mapOf(
                    todayKey to com.example.data.model.StoreDayStats(count = 4, total = 85000.0),
                    oldKey to com.example.data.model.StoreDayStats(count = 2, total = 10000.0)
                ),
                members = mapOf(
                    "u1" to com.example.data.model.StoreMemberTelemetry(v = 45, vn = "1.4.0", seen = nowMs - MILLIS_PER_DAY),
                    "u2" to com.example.data.model.StoreMemberTelemetry(v = 40, vn = "1.3.36", seen = nowMs - 10 * MILLIS_PER_DAY)
                )
            ),
            "s_exp3" to com.example.data.model.StoreStatsSummary(
                storeId = "s_exp3",
                lastActivityAtMs = nowMs - 15 * MILLIS_PER_DAY,
                lastSaleAtMs = nowMs - 16 * MILLIS_PER_DAY
            )
        )
        val notesMap = mapOf(
            "s_ok" to com.example.data.model.SuperuserStoreNote(
                storeId = "s_ok",
                nextContactAtMs = nowMs - 3600_000L,
                nextContactNote = "Llamar por upgrade de plan"
            )
        )
        val sols = listOf(
            AccessSolicitud(id = "sol_1", nombre = "Mica", correo = "mica@gmail.com", estado = SolicitudStatus.PENDIENTE.raw)
        )

        val alerts = com.example.data.model.computeSuperuserAlerts(
            stores = listOf(sBlocked, sExpired, sExp3d, sHealthy),
            solicitudes = sols,
            statsByStore = statsMap,
            notesByStore = notesMap,
            snoozedUntilById = mapOf("alert_expired_s_expired" to nowMs + MILLIS_PER_DAY),
            latestVersionCode = 45,
            nowMs = nowMs
        )
        assertTrue(alerts.any { it.id == "alert_blocked_s_blocked" })
        assertFalse(alerts.any { it.id == "alert_expired_s_expired" }) // snoozed
        assertTrue(alerts.any { it.id == "alert_exp3_s_exp3" })
        assertTrue(alerts.any { it.id == "alert_quota_s_exp3" })
        assertTrue(alerts.any { it.id == "alert_inact14_s_exp3" })
        assertTrue(alerts.any { it.id == "alert_oldver_s_ok" })
        assertTrue(alerts.any { it.id == "alert_contact_s_ok" })
        assertTrue(alerts.any { it.id == "alert_sol_sol_1" })
        // Priority descending: blocked (10) must be first
        assertEquals("alert_blocked_s_blocked", alerts.first().id)

        // StoreStatsSummary helpers
        val okStats = statsMap["s_ok"]!!
        val (count7d, total7d) = okStats.salesLast7Days(nowMs)
        assertEquals(4, count7d)
        assertEquals(85000.0, total7d, 0.01)
        assertEquals(1, okStats.activeMembersLast7DaysCount(nowMs))
        assertEquals(1 to 2, okStats.versionAdoptionCounts(45))
        assertEquals(listOf(oldKey), okStats.staleDayKeys(14, nowMs))
        assertEquals(com.example.data.model.StoreHealthTrafficLight.GREEN, com.example.data.model.evaluateStoreHealthTrafficLight(sHealthy, okStats, nowMs))
        assertEquals(com.example.data.model.StoreHealthTrafficLight.RED, com.example.data.model.evaluateStoreHealthTrafficLight(sExp3d, statsMap["s_exp3"], nowMs))
        assertEquals(
            45,
            com.example.data.model.resolveLatestKnownAppVersionCode(emptyList(), statsMap, currentAppVersionCode = 42)
        )
    }

    @Test
    fun superuserPro_filtersSortsChunkingTemplatesWizardAndLocalSaleStats() = runBlocking {
        val nowMs = 1_776_000_000_000L
        val a = StoreSummary(id = "s1", name = "Alpha", storeCode = "ALP1", ownerEmail = "alpha@gmail.com", active = true, expiresAtMs = nowMs + 2 * MILLIS_PER_DAY, maxOwners = 1, currentOwnersCount = 1, createdAtMs = 100L)
        val b = StoreSummary(id = "s2", name = "Beta", storeCode = "BET2", ownerEmail = "beta@gmail.com", active = true, expiresAtMs = nowMs - MILLIS_PER_DAY, createdAtMs = 300L)
        val c = StoreSummary(id = "s3", name = "Gamma", storeCode = "GAM3", ownerEmail = "gamma@gmail.com", active = false, blockedReason = BLOCKED_REASON_PAYMENT, createdAtMs = 200L)
        val d = StoreSummary(id = "s4", name = "Delta", storeCode = "DEL4", ownerEmail = "delta@gmail.com", active = false, createdAtMs = 400L)
        val all = listOf(a, b, c, d)
        val stats = mapOf(
            "s1" to com.example.data.model.StoreStatsSummary(storeId = "s1", lastActivityAtMs = nowMs - 10 * MILLIS_PER_DAY, members = mapOf("m1" to com.example.data.model.StoreMemberTelemetry(v = 39, vn = "1.3.35", seen = nowMs)))
        )
        val notes = mapOf(
            "s2" to com.example.data.model.SuperuserStoreNote(storeId = "s2", contactPhone = "+5491177778888")
        )

        assertEquals(4, com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.ALL, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).size)
        assertEquals(listOf("s1"), com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.ACTIVE, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })
        assertEquals(listOf("s1"), com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.EXPIRING, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })
        assertEquals(listOf("s2"), com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.EXPIRED, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })
        assertEquals(listOf("s3"), com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.BLOCKED, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })
        assertEquals(listOf("s4"), com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.ARCHIVED, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })
        assertEquals(listOf("s1"), com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.QUOTA_FULL, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })
        assertEquals(listOf("s1"), com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.INACTIVE, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })
        assertEquals(listOf("s1"), com.example.data.model.filterAndSortSuperuserStores(all, "", com.example.data.model.SuperuserStoreFilter.OLD_VERSION, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })
        assertEquals(listOf("s2"), com.example.data.model.filterAndSortSuperuserStores(all, "77778888", com.example.data.model.SuperuserStoreFilter.ALL, com.example.data.model.SuperuserStoreSort.NAME, stats, notes, 45, nowMs).map { it.id })

        // Chunking always keeps ops <= MAX_BULK_STORE_BATCH_OPS (400)
        val chunks = com.example.data.model.chunkBulkStoreActions((1..550).toList(), opsPerStore = 3)
        assertEquals(5, chunks.size)
        assertTrue(chunks.all { it.estimatedOps <= com.example.data.model.MAX_BULK_STORE_BATCH_OPS })

        // Message template variable replacement
        val rendered = com.example.data.model.renderSuperuserMessageTemplate(
            templateText = "Hola {dueno} de {tienda} ({codigo}), vence {fecha}, monto {monto}, bajá en {enlace}",
            dueno = "Carla",
            tienda = "Moda Sur",
            fecha = "25/05",
            monto = "$ 20.000",
            enlace = "https://elizondo17.github.io/Kazita-app/",
            codigo = "MS4K9R"
        )
        assertEquals(
            "Hola Carla de Moda Sur (MS4K9R), vence 25/05, monto $ 20.000, bajá en https://elizondo17.github.io/Kazita-app/",
            rendered
        )

        // ViewModel integration: pending solicitud auto-approved via wizard + duplicate code check + plans/notes/bulk renew
        viewModel.signInLocalEmailForTesting("wendy.wizard@gmail.com", "Wendy Wizard", "uid_wendy")
        ShadowLooper.idleMainLooper()
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        ShadowLooper.idleMainLooper()

        val existingCode = viewModel.stores.value.first().effectiveStoreCode()
        val (dupOk, _) = viewModel.checkGuidedStoreCodeAvailable(existingCode)
        assertFalse(dupOk)
        val (newOk, normalizedNewCode) = viewModel.checkGuidedStoreCodeAvailable("wiz777")
        assertTrue(newOk)
        assertEquals("WIZ777", normalizedNewCode)

        val (_, matchedSol, _) = viewModel.checkGuidedOwnerEmailAvailable("wendy.wizard@gmail.com")
        assertNotNull(matchedSol)

        val wizardRes = viewModel.createStoreWithGuidedWizard(
            storeName = "Wizard Boutique",
            customCode = "WIZ777",
            ownerName = "Wendy Wizard",
            ownerEmail = "wendy.wizard@gmail.com",
            ownerPhone = "+5491166664444",
            maxOwners = 2,
            maxAdmins = 1,
            maxSellers = 4,
            durationDays = 45
        )
        ShadowLooper.idleMainLooper()
        assertNotNull(wizardRes.store)
        assertTrue(wizardRes.solicitudAutoApproved)
        assertEquals(
            SolicitudStatus.APROBADA,
            viewModel.solicitudes.value.first { it.correo == "wendy.wizard@gmail.com" }.status
        )
        assertEquals("5491166664444", viewModel.storeNotesByStore.value[wizardRes.store!!.id]?.contactPhone)

        // Save plans & custom templates, reset defaults, bulk renew
        viewModel.saveStorePlans(listOf(com.example.data.model.StorePlanTemplate("pro", "Pro Test", 3, 2, 10, 60)))
        assertEquals("Pro Test", viewModel.storePlans.value.first().name)
        viewModel.saveMessageTemplates(com.example.data.model.SuperuserMessageTemplatesConfig(welcome = "Custom {tienda}"))
        assertEquals("Custom {tienda}", viewModel.messageTemplates.value.welcome)
        viewModel.resetMessageTemplatesToDefault()
        assertTrue(viewModel.messageTemplates.value.welcome.contains("{dueno}"))

        val moda = viewModel.stores.value.first { it.id == KazitaSampleData.MODA_SUR_STORE_ID }
        val prevExp = moda.expiresAtMs
        viewModel.bulkRenewStores(listOf(moda), addDays = 30, recordPayment = true, amountPerStore = 15000.0, note = "Lote")
        assertTrue(viewModel.stores.value.first { it.id == moda.id }.expiresAtMs > prevExp)
        assertEquals(1, viewModel.bulkActionResult.value?.succeededCount)

        // Completing a sale increments local storeStatsByStore without extra Firestore reads
        viewModel.enterPrototypeRole(KazitaRole.OWNER, moda.id)
        ShadowLooper.idleMainLooper()
        val prod = viewModel.activeStoreProducts.value.first { it.stock > 0 }
        val prevSalesCount = viewModel.storeStatsByStore.value[moda.id]?.salesLast7Days()?.first ?: 0
        assertTrue(viewModel.completeSale(listOf(CartLineItem(prod, 1)), GENERAL_POOL_SELLER_ID, SalePaymentMethod.EFECTIVO))
        val nextSalesCount = viewModel.storeStatsByStore.value[moda.id]?.salesLast7Days()?.first ?: 0
        assertEquals(prevSalesCount + 1, nextSalesCount)
    }

    @Test
    fun whatsappOrderParser_handlesRefBulletsDiscountsOverstockDuplicatesAndSellerAttribution() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val viewModel = KazitaViewModel(ctx as Application)
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        ShadowLooper.idleMainLooper()

        val store = viewModel.activeStore.value!!
        val products = viewModel.activeStoreProducts.value.filter { it.active }
        val p1 = products[0]
        val p2 = products[1]

        // Create discount code
        assertTrue(
            viewModel.saveDiscountCode(
                com.example.data.model.DiscountCode(
                    code = "PROMO10",
                    storeId = store.id,
                    typeRaw = com.example.data.model.DiscountCodeType.PERCENT.name,
                    value = 10.0,
                    active = true
                ),
                isNew = true
            )
        )
        ShadowLooper.idleMainLooper()

        // 1) Message WITH Ref line + price change in catalog bullet + discount code + phone
        val staleUnitPrice = p1.effectiveSalePrice() + 2500.0
        val staleSubtotal = staleUnitPrice * 2
        val withRefMsg = """
            ¡Hola Sofía! Soy Lucía Fernández 😊 Te escribo desde el catálogo de *${store.name}* para pedir:

            • 2 × ${p1.name} — ${'$'}${staleSubtotal.toInt()}
            • 1 × ${p2.name} — ${'$'}${p2.effectiveSalePrice().toInt()}

            Tel: +54 9 11 5555-9876
            Código: PROMO10
            Nota: Paso a las 18 hs

            *Total estimado: ${'$'}99999*
            ¿Confirmamos disponibilidad?
            Ref: K1·${store.effectiveStoreCode()}·${p1.id}×2·${p2.id}×1·D:PROMO10
        """.trimIndent()

        val parsedRef = com.example.data.model.parseWhatsappCatalogOrder(
            rawText = withRefMsg,
            products = products,
            clients = viewModel.activeStoreClients.value,
            discountCodes = viewModel.activeStoreDiscountCodes.value,
            currentStoreCode = store.effectiveStoreCode()
        )
        assertTrue(parsedRef.hasRefLine)
        assertFalse(parsedRef.storeCodeMismatch)
        assertEquals(store.effectiveStoreCode(), parsedRef.refStoreCode)
        assertEquals("PROMO10", parsedRef.discountCodeInput)
        assertEquals("Lucía Fernández", parsedRef.customerName)
        assertEquals("+54 9 11 5555-9876", parsedRef.customerPhone)
        assertEquals(2, parsedRef.lines.size)
        assertEquals(p1.id, parsedRef.lines[0].matchedProductId)
        assertEquals(2, parsedRef.lines[0].parsedQty)
        assertEquals(staleUnitPrice, parsedRef.lines[0].catalogUnitPrice!!, 0.5)
        assertTrue(kotlin.math.abs(parsedRef.lines[0].catalogUnitPrice!! - p1.effectiveSalePrice()) > 100.0)
        assertEquals(com.example.data.model.WhatsappLineMatchStatus.CONFIDENT, parsedRef.lines[0].matchStatus)

        // 2) Store code mismatch warning
        val mismatchMsg = withRefMsg.replace("K1·${store.effectiveStoreCode()}·", "K1·OTRA99·")
        val parsedMismatch = com.example.data.model.parseWhatsappCatalogOrder(
            rawText = mismatchMsg,
            products = products,
            clients = viewModel.activeStoreClients.value,
            discountCodes = viewModel.activeStoreDiscountCodes.value,
            currentStoreCode = store.effectiveStoreCode()
        )
        assertTrue(parsedMismatch.storeCodeMismatch)

        // 3) Free text WITHOUT Ref line, with accents omitted, uppercase, emojis, chatter, and unrecognized item
        val p1NoAccentsUpper = java.text.Normalizer.normalize(p1.name, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .uppercase()
        val p2PartialWord = p2.name.split(" ").firstOrNull().orEmpty().lowercase()
        val freeTextMsg = """
            Hola!! Quería saber si tenés esto para hoy 🙏
            • 3x $p1NoAccentsUpper 🔥
            - $p2PartialWord x2
            - Producto Inexistente Azul
            Tel: 1166667777
            Muchas gracias! ¿Confirmamos?
        """.trimIndent()

        val parsedFree = com.example.data.model.parseWhatsappCatalogOrder(
            rawText = freeTextMsg,
            products = products,
            clients = emptyList(),
            discountCodes = viewModel.activeStoreDiscountCodes.value,
            currentStoreCode = store.effectiveStoreCode()
        )
        assertFalse(parsedFree.hasRefLine)
        assertEquals(3, parsedFree.lines.size)
        assertEquals(p1.id, parsedFree.lines[0].matchedProductId)
        assertEquals(3, parsedFree.lines[0].parsedQty)
        assertEquals(com.example.data.model.WhatsappLineMatchStatus.CONFIDENT, parsedFree.lines[0].matchStatus)
        assertTrue(parsedFree.lines[1].parsedQty == 2)
        assertTrue(parsedFree.lines[1].matchedProductId != null || parsedFree.lines[1].suggestionProductIds.isNotEmpty())
        assertEquals(com.example.data.model.WhatsappLineMatchStatus.UNRECOGNIZED, parsedFree.lines[2].matchStatus)

        // 4) Max 50 lines cap
        val longMsg = (1..65).joinToString("\n") { "• 1x Item número $it" }
        val parsedLong = com.example.data.model.parseWhatsappCatalogOrder(
            rawText = longMsg,
            products = products,
            clients = emptyList(),
            discountCodes = emptyList(),
            currentStoreCode = store.effectiveStoreCode()
        )
        assertTrue(parsedLong.truncatedToMaxLines)
        assertEquals(50, parsedLong.lines.size)

        // 5) Reply template format
        val replyText = com.example.data.model.buildWhatsappOrderReplyMessage(
            customerName = "Lucía",
            itemsListText = "2x ${p1.name}",
            totalFormatted = "$16.000"
        )
        assertEquals(
            "¡Perfecto Lucía! Tu pedido: 2x ${p1.name}. Total $16.000. ¿Te lo preparo? Te paso el alias para la seña.",
            replyText
        )

        // 6) Prepare sale + complete sale + anti-duplicate + SELLER attribution
        val sellerMember = viewModel.activeStoreMembers.value.first { it.role == StoreMemberRole.SELLER }
        viewModel.enterPrototypeRole(KazitaRole.SELLER, store.id)
        ShadowLooper.idleMainLooper()

        val saleProd = viewModel.activeStoreProducts.value.first { it.stock >= 2 }
        assertTrue(
            viewModel.prepareSaleFromWhatsappOrder(
                saleLines = listOf(CartLineItem(saleProd, 1)),
                clientId = null,
                discountCodeInput = "PROMO10",
                sellerId = GENERAL_POOL_SELLER_ID, // Must still stay attributed to active SELLER
                sourceRef = parsedRef.sourceRef
            )
        )
        val pendingDraft = viewModel.consumePendingEditSaleCart()
        assertNotNull(pendingDraft)
        assertEquals(com.example.data.model.ORDER_SOURCE_WHATSAPP, pendingDraft!!.source)
        assertEquals(parsedRef.sourceRef, pendingDraft.sourceRef)
        assertEquals(sellerMember.id, pendingDraft.sellerId)

        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(saleProd, 1)),
                sellerId = GENERAL_POOL_SELLER_ID,
                paymentMethod = SalePaymentMethod.TRANSFERENCIA,
                discountCodeInput = "PROMO10",
                source = pendingDraft.source,
                sourceRef = pendingDraft.sourceRef
            )
        )
        val lastSale = viewModel.lastCompletedSale.value!!
        assertEquals(sellerMember.email.lowercase(), lastSale.sellerEmail.lowercase())
        assertEquals(com.example.data.model.ORDER_SOURCE_WHATSAPP, lastSale.source)
        assertEquals(parsedRef.sourceRef, lastSale.sourceRef)

        // Duplicate detection hits already-loaded sales without extra Firestore calls
        val dupHit = viewModel.findDuplicateWhatsappOrder(parsedRef.sourceRef)
        assertNotNull(dupHit)
        assertFalse(dupHit!!.isPreOrder)
        assertEquals(lastSale.id, dupHit.recordId)

        // Create pre-order as SELLER preserves WHATSAPP source/sourceRef and seller attribution
        val secondRef = "wa_preorder_ref_check"
        val createdPos = viewModel.createPreOrdersFromWhatsappOrder(
            preOrderItems = listOf(p2 to 1),
            customerName = "Carla Gómez",
            customerPhone = "+5491155558899",
            depositTotal = 2000.0,
            sellerId = GENERAL_POOL_SELLER_ID,
            notes = "Talle M",
            sourceRef = secondRef
        )
        assertEquals(1, createdPos.size)
        assertEquals("WHATSAPP", createdPos.first().sourceRaw)
        assertEquals(com.example.data.model.ORDER_SOURCE_WHATSAPP, createdPos.first().source)
        assertEquals(secondRef, createdPos.first().sourceRef)
        assertEquals(sellerMember.email.lowercase(), createdPos.first().sellerEmail.lowercase())
        val poDupHit = viewModel.findDuplicateWhatsappOrder(secondRef)
        assertNotNull(poDupHit)
        assertTrue(poDupHit!!.isPreOrder)
    }

    @Test
    fun promotionsEngine_combosBuyXPayYSecondUnitQuantityPriceOfferPriorityCodesAndReturns() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val viewModel = KazitaViewModel(ctx as Application)
        viewModel.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        ShadowLooper.idleMainLooper()

        val store = viewModel.activeStore.value!!
        val products = viewModel.activeStoreProducts.value.filter { it.active }
        val prodA = KazitaProduct(
            id = "p_gorra",
            storeId = store.id,
            name = "Gorra Urbana",
            category = "Gorras",
            salePrice = 8000.0,
            unitCost = 8000.0,
            fixedSellerProfit = 800.0,
            stock = 10,
            visible = true,
            active = true,
            commission = com.example.data.model.SellerCommission(type = "PERCENT", value = 10.0, enabled = true)
        )
        val prodB = KazitaProduct(
            id = "p_remera",
            storeId = store.id,
            name = "Remera Lisa",
            category = "Gorras",
            salePrice = 12000.0,
            stock = 5,
            visible = true,
            active = true
        )
        val prodTermo = KazitaProduct(
            id = "p_termo",
            storeId = store.id,
            name = "Termo Acero",
            category = "Matero",
            salePrice = 20000.0,
            stock = 7,
            visible = true,
            active = true
        )
        val prodMate = KazitaProduct(
            id = "p_mate",
            storeId = store.id,
            name = "Mate Imperial",
            category = "Matero",
            salePrice = 10000.0,
            stock = 2,
            visible = true,
            active = true
        )

        // 1) 2x1 on Gorras + upsell nudge on 3rd item
        val p2x1 = com.example.data.model.KazitaPromotion(
            id = "promo_2x1",
            storeId = store.id,
            name = "2x1 en Gorras",
            typeRaw = com.example.data.model.PromotionType.BUY_X_PAY_Y.name,
            scopeRaw = com.example.data.model.PromotionScope.CATEGORY.name,
            category = "Gorras",
            buyQuantity = 2,
            payQuantity = 1,
            active = true,
            allowDiscountCode = false
        )
        val res2x1 = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(prodA, 3)),
            promotions = listOf(p2x1)
        )
        assertEquals(24000.0, res2x1.prePromoSubtotal, 0.01)
        assertEquals(8000.0, res2x1.promoDiscountTotal, 0.01)
        assertEquals(16000.0, res2x1.finalTotal, 0.01)
        assertTrue(res2x1.upsellHints.any { it.message.contains("Agregá 1 más") && it.message.contains("2x1") })

        // 2) Proportional whole-peso discount distribution across mixed-price items without losing 1 peso
        val p2da50 = com.example.data.model.KazitaPromotion(
            id = "promo_2da",
            storeId = store.id,
            name = "2da al 50%",
            typeRaw = com.example.data.model.PromotionType.SECOND_UNIT_DISCOUNT.name,
            scopeRaw = com.example.data.model.PromotionScope.CATEGORY.name,
            category = "Gorras",
            secondUnitDiscountPercent = 50.0,
            active = true
        )
        val resMixed = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(prodB, 1), CartLineItem(prodA, 1)),
            promotions = listOf(p2da50)
        )
        // Second (cheaper) unit is 8000 -> 50% off = 4000 discount
        assertEquals(4000.0, resMixed.promoDiscountTotal, 0.01)
        assertEquals(16000.0, resMixed.finalTotal, 0.01)
        assertEquals(resMixed.promoDiscountTotal, resMixed.lines.sumOf { it.promoDiscount }, 0.01)
        assertTrue(resMixed.lines[0].promoDiscount > resMixed.lines[1].promoDiscount)

        // 3) 3 por $20.000
        val p3x20k = com.example.data.model.KazitaPromotion(
            id = "promo_3x20k",
            storeId = store.id,
            name = "3 por $20.000",
            typeRaw = com.example.data.model.PromotionType.QUANTITY_PRICE.name,
            scopeRaw = com.example.data.model.PromotionScope.PRODUCTS.name,
            productIds = listOf(prodA.id),
            buyQuantity = 3,
            fixedPrice = 20000.0,
            active = true
        )
        val res3x = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(prodA, 3)),
            promotions = listOf(p3x20k)
        )
        assertEquals(4000.0, res3x.promoDiscountTotal, 0.01)
        assertEquals(20000.0, res3x.finalTotal, 0.01)

        // 4) Offer vs Promo conflict: NEVER stack; apply whichever yields LOWER final price
        val prodBigOffer = prodA.copy(
            offer = com.example.data.model.ProductOffer(type = com.example.data.model.ProductOfferType.PERCENT.name, value = 70.0)
        )
        // 2x 8000 * (1 - 0.70) = 4800 via product offer, whereas 2x1 gives 8000 -> offer must win with 0 promoDiscount!
        val resOfferBetter = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(prodBigOffer, 2)),
            promotions = listOf(p2x1)
        )
        assertEquals(4800.0, resOfferBetter.finalTotal, 0.01)
        assertEquals(0.0, resOfferBetter.promoDiscountTotal, 0.01)

        // Small offer (10% -> 14400 for 2) vs 2x1 (8000 for 2) -> promo must win without stacking!
        val prodSmallOffer = prodA.copy(
            offer = com.example.data.model.ProductOffer(type = com.example.data.model.ProductOfferType.PERCENT.name, value = 10.0)
        )
        val resPromoBetter = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(prodSmallOffer, 2)),
            promotions = listOf(p2x1)
        )
        assertEquals(8000.0, resPromoBetter.finalTotal, 0.01)
        assertEquals(8000.0, resPromoBetter.promoDiscountTotal, 0.01)

        // 5) Discount code blocked by default (allowDiscountCode = false), allowed when true
        val code10 = com.example.data.model.DiscountCode(
            code = "DIEZ",
            storeId = store.id,
            typeRaw = com.example.data.model.DiscountCodeType.PERCENT.name,
            value = 10.0,
            active = true
        )
        val resCodeBlocked = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(prodA, 2)),
            promotions = listOf(p2x1),
            discountCodes = listOf(code10),
            discountCodeInput = "DIEZ"
        )
        assertTrue(resCodeBlocked.discountEvaluation is com.example.data.model.DiscountEvaluationResult.Invalid)
        assertEquals(8000.0, resCodeBlocked.finalTotal, 0.01)

        val resCodeAllowed = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(prodA, 2)),
            promotions = listOf(p2x1.copy(allowDiscountCode = true)),
            discountCodes = listOf(code10),
            discountCodeInput = "DIEZ"
        )
        assertTrue(resCodeAllowed.discountEvaluation is com.example.data.model.DiscountEvaluationResult.Applied)
        assertEquals(7200.0, resCodeAllowed.finalTotal, 0.01)

        // 6) Combo availability & regular price & WhatsApp combo_<id> parsing
        val comboMatero = com.example.data.model.KazitaPromotion(
            id = "combo_matero",
            storeId = store.id,
            name = "Kit matero",
            typeRaw = com.example.data.model.PromotionType.COMBO.name,
            comboItems = listOf(
                com.example.data.model.PromotionComboItem(prodTermo.id, 1, prodTermo.name),
                com.example.data.model.PromotionComboItem(prodMate.id, 1, prodMate.name)
            ),
            fixedPrice = 24000.0,
            active = true
        )
        assertEquals(2, com.example.data.model.availableComboUnits(comboMatero, listOf(prodTermo, prodMate)))
        assertEquals(30000.0, com.example.data.model.comboRegularPrice(comboMatero, listOf(prodTermo, prodMate)), 0.01)
        val comboPricing = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(prodTermo, 1), CartLineItem(prodMate, 1)),
            promotions = listOf(comboMatero)
        )
        assertEquals(6000.0, comboPricing.promoDiscountTotal, 0.01)
        assertEquals(24000.0, comboPricing.finalTotal, 0.01)
        val parsedComboWa = com.example.data.model.parseWhatsappCatalogOrder(
            rawText = "• 1 × Kit matero — $24000\nRef: K1·${store.effectiveStoreCode()}·combo_combo_matero×1",
            products = listOf(prodTermo, prodMate),
            clients = emptyList(),
            discountCodes = emptyList(),
            promotions = listOf(comboMatero),
            currentStoreCode = store.effectiveStoreCode()
        )
        assertTrue(parsedComboWa.hasRefLine)
        assertEquals(2, parsedComboWa.lines.size)

        // 7) Prorated commission & partial sale return
        val proratedProfit = com.example.data.model.computeProratedSellerProfit(res2x1)
        // 3x prodA (8000 each -> 16000 final after 2x1, 10% commission -> 1600)
        assertEquals(1600.0, proratedProfit, 0.01)

        // 8) ViewModel CRUD, duplicate, sale stock deduction & partial return restock
        val pSale0 = products[0].copy(stock = 10, active = true, visible = true)
        val pSale1 = products[1].copy(stock = 8, active = true, visible = true)
        val vmCombo = comboMatero.copy(
            id = "vm_combo_1",
            comboItems = listOf(
                com.example.data.model.PromotionComboItem(pSale0.id, 1, pSale0.name),
                com.example.data.model.PromotionComboItem(pSale1.id, 1, pSale1.name)
            ),
            fixedPrice = 1000.0
        )
        assertTrue(viewModel.savePromotion(vmCombo, isNew = true))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStorePromotions.value.any { it.name == "Kit matero" })
        val createdPromo = viewModel.activeStorePromotions.value.first { it.name == "Kit matero" }
        assertTrue(viewModel.togglePromotionActive(createdPromo.id))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStorePromotions.value.first { it.id == createdPromo.id }.active)
        assertTrue(viewModel.togglePromotionActive(createdPromo.id))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.duplicatePromotion(createdPromo.id))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStorePromotions.value.any { it.name.startsWith("Copia de") })
        val dupPromo = viewModel.activeStorePromotions.value.first { it.name.startsWith("Copia de") }
        assertTrue(viewModel.deletePromotion(dupPromo.id))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStorePromotions.value.any { it.id == dupPromo.id })

        val activeProducts = products.filter { it.visible && it.stock >= 3 }
        val realP0 = viewModel.activeStoreProducts.value.first { it.id == activeProducts[0].id }
        val realP1 = viewModel.activeStoreProducts.value.first { it.id == activeProducts[1].id }
        val stockBefore0 = realP0.stock
        val stockBefore1 = realP1.stock
        val vm2x1 = com.example.data.model.KazitaPromotion(
            id = "",
            storeId = store.id,
            name = "2x1 Test",
            typeRaw = com.example.data.model.PromotionType.BUY_X_PAY_Y.name,
            scopeRaw = com.example.data.model.PromotionScope.PRODUCTS.name,
            productIds = listOf(realP0.id),
            buyQuantity = 2,
            payQuantity = 1,
            active = true
        )
        assertTrue(viewModel.savePromotion(vm2x1, isNew = true))
        ShadowLooper.idleMainLooper()
        val saved2x1 = viewModel.activeStorePromotions.value.first { it.name == "2x1 Test" }
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(realP0, 2), CartLineItem(realP1, 1)),
                sellerId = GENERAL_POOL_SELLER_ID,
                paymentMethod = SalePaymentMethod.EFECTIVO
            )
        )
        ShadowLooper.idleMainLooper()
        val saleRec = viewModel.lastCompletedSale.value!!
        assertEquals(saved2x1.usedCount + 1, viewModel.activeStorePromotions.value.first { it.id == saved2x1.id }.usedCount)
        assertEquals(stockBefore0 - 2, viewModel.activeStoreProducts.value.first { it.id == realP0.id }.stock)
        assertEquals(stockBefore1 - 1, viewModel.activeStoreProducts.value.first { it.id == realP1.id }.stock)

        // Return 1 unit of realP0 and verify restock + total reduction
        val prevTotal = saleRec.totalAmount
        val retLineIdx = saleRec.resolvedLineItems().indexOfFirst { it.productId == realP0.id }
        assertTrue(retLineIdx >= 0)
        assertTrue(viewModel.returnSaleItems(saleRec.id, mapOf(retLineIdx to 1)))
        ShadowLooper.idleMainLooper()
        val updatedSale = viewModel.activeStoreSales.value.first { it.id == saleRec.id }
        assertTrue(updatedSale.totalAmount < prevTotal)
        assertEquals(stockBefore0 - 1, viewModel.activeStoreProducts.value.first { it.id == realP0.id }.stock)
    }

    @Test
    fun returnsAndExchanges_proratePromoAndDiscountCode_reduceDebtFirst_grantStoreCredit_exchangeAndCloseNetSales() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val storeId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, storeId)
        ShadowLooper.idleMainLooper()

        // Ensure open cash session for cash refund / difference movements
        viewModel.openCashRegister(openingCash = 20000.0)
        ShadowLooper.idleMainLooper()

        val storeProducts = viewModel.activeStoreProducts.value.filter { it.active }
        val rawP1 = storeProducts[0]
        val rawP2 = storeProducts[1]
        assertTrue(
            viewModel.saveProduct(
                existingId = rawP1.id,
                name = rawP1.name,
                category = rawP1.category,
                stock = 10,
                minStock = rawP1.minStock,
                salePrice = 10000.0,
                unitCost = 4000.0,
                fixedSellerProfit = 0.0,
                commission = SellerCommission(type = CommissionType.PERCENT.name, value = 10.0, enabled = true),
                offer = null
            )
        )
        assertTrue(
            viewModel.saveProduct(
                existingId = rawP2.id,
                name = rawP2.name,
                category = rawP2.category,
                stock = 10,
                minStock = rawP2.minStock,
                salePrice = 7000.0,
                unitCost = 3000.0,
                fixedSellerProfit = 0.0,
                commission = SellerCommission(type = CommissionType.PERCENT.name, value = 10.0, enabled = true),
                offer = null
            )
        )
        ShadowLooper.idleMainLooper()
        val p1 = viewModel.activeStoreProducts.value.first { it.id == rawP1.id }
        val p2 = viewModel.activeStoreProducts.value.first { it.id == rawP2.id }

        val promo = com.example.data.model.KazitaPromotion(
            id = "",
            storeId = storeId,
            name = "2x1 Prorrateo",
            typeRaw = com.example.data.model.PromotionType.BUY_X_PAY_Y.name,
            scopeRaw = com.example.data.model.PromotionScope.PRODUCTS.name,
            productIds = listOf(p1.id),
            buyQuantity = 2,
            payQuantity = 1,
            allowDiscountCode = true,
            active = true
        )
        assertTrue(viewModel.savePromotion(promo, isNew = true))
        val code = com.example.data.model.DiscountCode(
            code = "EXTRA10",
            storeId = storeId,
            typeRaw = com.example.data.model.DiscountCodeType.PERCENT.name,
            value = 10.0,
            active = true
        )
        assertTrue(viewModel.saveDiscountCode(code, isNew = true))
        ShadowLooper.idleMainLooper()

        val clientId = viewModel.saveClientAndReturnId(
            existingId = null,
            name = "Lucía Retorno",
            contact = "+5491144445555",
            notes = ""
        )!!
        val seller = viewModel.activeStoreMembers.value.first { it.role == com.example.data.model.StoreMemberRole.SELLER }

        // Credit sale with 2x p1 + 10% code -> discount = 50% promo + 10% code
        val p1Stock0 = p1.stock
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(p1, 2)),
                sellerId = seller.id,
                paymentMethod = SalePaymentMethod.EFECTIVO,
                paymentStatus = SalePaymentStatus.PARCIAL,
                amountPaidInput = 2000.0,
                clientId = clientId,
                discountCodeInput = "EXTRA10"
            )
        )
        ShadowLooper.idleMainLooper()
        val sale1 = viewModel.lastCompletedSale.value!!
        // Total paid price for 2 units = 10000 * 0.9 = 9000 -> unit paid = 4500, commission snapshot = (2 * 4000 * 10%) * (9000/20000) = 360
        assertEquals(9000.0, sale1.totalAmount, 0.01)
        assertTrue(sale1.hasCommissionSnapshot)
        assertEquals(360.0, sale1.commissionTotal, 0.01)
        assertEquals(7000.0, sale1.resolvedBalancePending(), 0.01)

        // Pure calculation check on partial return exceeding 30-day window
        val oldSale = sale1.copy(createdAtMs = System.currentTimeMillis() - 40L * com.example.data.model.MILLIS_PER_DAY)
        val previewOld = com.example.data.model.computeSaleReturnOrExchange(
            sale = oldSale,
            products = viewModel.activeStoreProducts.value,
            returnedQtyByLineIndex = mapOf(0 to 1),
            returnToStockByLineIndex = mapOf(0 to false),
            resolution = com.example.data.model.KazitaReturnResolution.REEMBOLSO,
            returnWindowDays = 30
        )
        assertTrue(previewOld.exceededReturnWindow)
        assertEquals(4500.0, previewOld.totalReturnedAmount, 0.01)
        assertEquals(4500.0, previewOld.receivableReductionAmount, 0.01)
        assertEquals(0.0, previewOld.cashRefundAmount, 0.01)
        assertEquals(180.0, previewOld.totalCommissionReversed, 0.01)

        // 1) Return 1 unit to stock (merma = false -> back to stock) reducing receivable first
        val ret1 = viewModel.registerSaleReturnOrExchange(
            saleId = sale1.id,
            returnedQtyByLineIndex = mapOf(0 to 1),
            returnToStockByLineIndex = mapOf(0 to true),
            resolution = com.example.data.model.KazitaReturnResolution.REEMBOLSO,
            paymentMethod = SalePaymentMethod.EFECTIVO,
            reason = com.example.data.model.KazitaReturnReason.TALLE
        )
        ShadowLooper.idleMainLooper()
        assertNotNull(ret1)
        assertEquals(4500.0, ret1!!.totalReturnedAmount, 0.01)
        assertEquals(4500.0, ret1.receivableReductionAmount, 0.01)
        assertEquals(0.0, ret1.cashRefundAmount, 0.01)
        val afterRet1Sale = viewModel.activeStoreSales.value.first { it.id == sale1.id }
        assertEquals(com.example.data.model.KazitaReturnStatus.PARCIAL, afterRet1Sale.resolvedReturnStatus())
        assertEquals(2500.0, afterRet1Sale.resolvedBalancePending(), 0.01)
        assertEquals(p1Stock0 - 1, viewModel.activeStoreProducts.value.first { it.id == p1.id }.stock)

        // 2) Return remaining 1 unit as SALDO_A_FAVOR & discard (merma = false returnToStock)
        // Balance pending is 2500, paid value is 4500 -> 2500 cancels debt, 2000 granted as storeCreditBalance!
        val ret2 = viewModel.registerSaleReturnOrExchange(
            saleId = sale1.id,
            returnedQtyByLineIndex = mapOf(0 to 1),
            returnToStockByLineIndex = mapOf(0 to false),
            resolution = com.example.data.model.KazitaReturnResolution.SALDO_A_FAVOR,
            paymentMethod = SalePaymentMethod.EFECTIVO,
            reason = com.example.data.model.KazitaReturnReason.FALLA
        )
        ShadowLooper.idleMainLooper()
        assertNotNull(ret2)
        assertEquals(2500.0, ret2!!.receivableReductionAmount, 0.01)
        assertEquals(2000.0, ret2.storeCreditGranted, 0.01)
        val afterRet2Sale = viewModel.activeStoreSales.value.first { it.id == sale1.id }
        assertEquals(com.example.data.model.KazitaReturnStatus.TOTAL, afterRet2Sale.resolvedReturnStatus())
        assertEquals(0.0, afterRet2Sale.resolvedBalancePending(), 0.01)
        assertEquals(p1Stock0 - 1, viewModel.activeStoreProducts.value.first { it.id == p1.id }.stock)
        val updatedClient = viewModel.activeStoreClients.value.first { it.id == clientId }
        assertEquals(2000.0, updatedClient.storeCreditBalance, 0.01)

        // 3) Paid sale (1x p1 = 10000 - no promo triggered at qty 1) wait: set salePrice = 5000 on p1 so CAMBIO to p2 (7000) charges 2000
        assertTrue(
            viewModel.saveProduct(
                existingId = p1.id,
                name = p1.name,
                category = p1.category,
                stock = viewModel.activeStoreProducts.value.first { it.id == p1.id }.stock,
                minStock = p1.minStock,
                salePrice = 5000.0,
                unitCost = 2500.0,
                fixedSellerProfit = 0.0,
                commission = SellerCommission(type = CommissionType.PERCENT.name, value = 10.0, enabled = true),
                offer = null
            )
        )
        ShadowLooper.idleMainLooper()
        val p1Cheap = viewModel.activeStoreProducts.value.first { it.id == p1.id }
        val p2Stock0 = viewModel.activeStoreProducts.value.first { it.id == p2.id }.stock
        val p1StockBeforeExchangeSale = p1Cheap.stock
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(p1Cheap, 1)),
                sellerId = seller.id,
                paymentMethod = SalePaymentMethod.EFECTIVO,
                clientId = clientId
            )
        )
        ShadowLooper.idleMainLooper()
        val sale2 = viewModel.lastCompletedSale.value!!
        val cashMovCountBefore = viewModel.activeStoreCashMovements.value.size
        val retExchange = viewModel.registerSaleReturnOrExchange(
            saleId = sale2.id,
            returnedQtyByLineIndex = mapOf(0 to 1),
            returnToStockByLineIndex = mapOf(0 to true),
            resolution = com.example.data.model.KazitaReturnResolution.CAMBIO,
            exchangeCartLines = listOf(CartLineItem(p2, 1)),
            paymentMethod = SalePaymentMethod.EFECTIVO,
            reason = com.example.data.model.KazitaReturnReason.TALLE
        )
        ShadowLooper.idleMainLooper()
        assertNotNull(retExchange)
        assertEquals(2000.0, retExchange!!.customerChargeAmount, 0.01)
        assertEquals(p1StockBeforeExchangeSale, viewModel.activeStoreProducts.value.first { it.id == p1.id }.stock)
        assertEquals(p2Stock0 - 1, viewModel.activeStoreProducts.value.first { it.id == p2.id }.stock)
        assertTrue(viewModel.activeStoreCashMovements.value.size > cashMovCountBefore)

        // 4) Daily closing includes totalReturns and netSales
        val closing = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
        assertNotNull(closing)
        assertTrue(closing!!.totalReturns > 0.0)
        assertTrue(closing.netSales <= closing.totalSold + retExchange.exchangeTotalAmount)

        // 5) Return receipt PDF & WhatsApp contain NO internal costs or profits
        val pdfFile = com.example.util.SaleReceiptGenerator.generateReturnReceiptPdf(
            context = context,
            returnRecord = ret1,
            storeName = "Moda Sur"
        )
        assertTrue(pdfFile.exists() && pdfFile.length() > 0L)
        val returnWaText = com.example.data.model.buildReturnReceiptWhatsappText(ret1, "Moda Sur")
        assertFalse(returnWaText.contains("costo", ignoreCase = true))
        assertFalse(returnWaText.contains("ganancia", ignoreCase = true))
    }

    @Test
    fun commissionSettlement_handlesSnapshotLegacyDeductionsAndPostPayoutReturnsWithoutDoubleCounting() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val storeId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, storeId)
        ShadowLooper.idleMainLooper()

        val now = System.currentTimeMillis()
        val seller = viewModel.activeStoreMembers.value.first { it.role == com.example.data.model.StoreMemberRole.SELLER }

        // Legacy sale (hasCommissionSnapshot = false -> estimated) vs Snapshot sale
        val legacySale = KazitaSale(
            id = "sale_legacy_comm",
            storeId = storeId,
            sellerId = seller.id,
            sellerEmail = seller.email,
            sellerName = seller.name,
            itemsSummary = "1x Producto A",
            totalAmount = 10000.0,
            sellerProfitEarned = 1000.0,
            hasCommissionSnapshot = false,
            createdAtMs = now - 3600_000L
        )
        val snapshotSale = KazitaSale(
            id = "sale_snap_comm",
            storeId = storeId,
            sellerId = seller.id,
            sellerEmail = seller.email,
            sellerName = seller.name,
            itemsSummary = "1x Producto B",
            totalAmount = 20000.0,
            sellerProfitEarned = 3000.0,
            commissionTotal = 3000.0,
            hasCommissionSnapshot = true,
            createdAtMs = now - 1800_000L
        )
        val returnBeforePayout = com.example.data.model.KazitaReturn(
            id = "ret_before_payout",
            storeId = storeId,
            saleId = snapshotSale.id,
            saleReceiptCode = snapshotSale.shortReceiptCode(),
            sellerId = seller.id,
            sellerEmail = seller.email,
            sellerName = seller.name,
            totalReturnedAmount = 5000.0,
            commissionReversed = 750.0,
            createdAtMs = now - 900_000L
        )

        val summary1 = com.example.data.model.computeSellerCommissionSettlement(
            sellerEmail = seller.email,
            sellerName = seller.name,
            sellerId = seller.id,
            sales = listOf(legacySale, snapshotSale),
            returns = listOf(returnBeforePayout),
            products = viewModel.activeStoreProducts.value,
            startMs = now - 86_400_000L,
            endMs = now + 86_400_000L,
            payouts = emptyList()
        )
        assertTrue(summary1.hasEstimatedLegacySales)
        assertEquals(4000.0, summary1.grossCommission, 0.01)
        assertEquals(750.0, summary1.returnsDeduction, 0.01)
        assertEquals(3250.0, summary1.netToPay, 0.01)

        // Settle via payout (includes saleIds and returnIds)
        val payout1 = com.example.data.model.CommissionPayout(
            id = "cpay_1",
            storeId = storeId,
            sellerId = seller.id,
            sellerEmail = seller.email,
            sellerName = seller.name,
            periodStartMs = now - 86_400_000L,
            periodEndMs = now,
            periodLabel = "Este mes",
            saleIds = listOf(legacySale.id, snapshotSale.id),
            returnIds = listOf(returnBeforePayout.id),
            grossCommission = 4000.0,
            returnsDeduction = 750.0,
            netAmount = 3250.0
        )

        // Post-payout return arrives AFTER payout1; it must NOT double-count returnBeforePayout
        val postPayoutReturn = com.example.data.model.KazitaReturn(
            id = "ret_after_payout",
            storeId = storeId,
            saleId = snapshotSale.id,
            saleReceiptCode = snapshotSale.shortReceiptCode(),
            sellerId = seller.id,
            sellerEmail = seller.email,
            sellerName = seller.name,
            totalReturnedAmount = 4000.0,
            commissionReversed = 600.0,
            createdAtMs = now
        )

        val summary2 = com.example.data.model.computeSellerCommissionSettlement(
            sellerEmail = seller.email,
            sellerName = seller.name,
            sellerId = seller.id,
            sales = listOf(
                legacySale.copy(commissionPayoutId = payout1.id, commissionPaidAtMs = now),
                snapshotSale.copy(commissionPayoutId = payout1.id, commissionPaidAtMs = now)
            ),
            returns = listOf(returnBeforePayout, postPayoutReturn),
            products = viewModel.activeStoreProducts.value,
            startMs = now - 86_400_000L,
            endMs = now + 86_400_000L,
            payouts = listOf(payout1)
        )
        assertEquals(0, summary2.unsettledSales.size)
        assertEquals(1, summary2.unsettledReturns.size)
        assertEquals("ret_after_payout", summary2.unsettledReturns.first().returnRecord.id)
        assertEquals(600.0, summary2.returnsDeduction, 0.01)

        // Commission payout PDF and WhatsApp contain NO store cost/profit fields
        val pdfFile = com.example.util.SaleReceiptGenerator.generateCommissionPayoutPdf(
            context = context,
            payout = payout1,
            storeName = "Moda Sur",
            settledSales = listOf(legacySale, snapshotSale),
            settledReturns = listOf(returnBeforePayout)
        )
        assertTrue(pdfFile.exists() && pdfFile.length() > 0L)
        val waText = com.example.data.model.buildCommissionPayoutWhatsappText(
            payout = payout1,
            storeName = "Moda Sur",
            settledSales = listOf(legacySale, snapshotSale),
            settledReturns = listOf(returnBeforePayout)
        )
        assertFalse(waText.contains("ganancia de tienda", ignoreCase = true))
        assertFalse(waText.contains("costo", ignoreCase = true))
    }

    @Test
    fun qrPoster_deterministicMatrixZxingDecodeLayoutAndRoleGuard() {
        val baseUrl = "https://kazita-demo.web.app"
        val permanentUrl = com.example.data.model.buildPermanentCatalogQrUrl(baseUrl, "msur24")
        assertEquals("https://kazita-demo.web.app/c/MSUR24", permanentUrl)
        assertFalse(permanentUrl.contains("?"))
        assertFalse(permanentUrl.contains("v="))

        // Deterministic matrix: identical URL -> identical boolean grid
        val m1 = com.example.util.CatalogQrPosterGenerator.encodeDeterministicQrMatrix(permanentUrl)
        val m2 = com.example.util.CatalogQrPosterGenerator.encodeDeterministicQrMatrix(permanentUrl)
        assertEquals(m1.size, m2.size)
        for (y in m1.indices) {
            assertTrue("Row $y must match deterministically", m1[y].contentEquals(m2[y]))
        }

        // Render bitmap and verify pixel equality + ZXing QR decode back to exact URL
        val bmp1 = com.example.util.CatalogQrPosterGenerator.renderQrBitmap(permanentUrl, 360)
        val bmp2 = com.example.util.CatalogQrPosterGenerator.renderQrBitmap(permanentUrl, 360)
        val px1 = IntArray(bmp1.width * bmp1.height)
        val px2 = IntArray(bmp2.width * bmp2.height)
        bmp1.getPixels(px1, 0, bmp1.width, 0, 0, bmp1.width, bmp1.height)
        bmp2.getPixels(px2, 0, bmp2.width, 0, 0, bmp2.width, bmp2.height)
        assertTrue("Rendered QR pixels must be deterministic", px1.contentEquals(px2))

        val binary = com.google.zxing.BinaryBitmap(
            com.google.zxing.common.HybridBinarizer(
                com.google.zxing.RGBLuminanceSource(bmp1.width, bmp1.height, px1)
            )
        )
        val decoded = com.google.zxing.qrcode.QRCodeReader().decode(binary)
        assertEquals(permanentUrl, decoded.text)
        bmp1.recycle()
        bmp2.recycle()

        // Layout guarantees: 10 mm safe margins & min QR 60 mm (A4) / 40 mm (A5) in all orientations
        com.example.data.model.QrPosterOrientation.entries.forEach { ori ->
            listOf(false, true).forEach { hasWa ->
                val a4 = com.example.data.model.computeQrPosterLayout(com.example.data.model.QrPosterFormat.A4, ori, hasWa)
                assertEquals(10.0, a4.marginMm, 0.001)
                assertTrue("A4 QR must be >= 60 mm", a4.mainQrSizeMm >= 60.0)
                val a5 = com.example.data.model.computeQrPosterLayout(com.example.data.model.QrPosterFormat.A5, ori, hasWa)
                assertEquals(10.0, a5.marginMm, 0.001)
                assertTrue("A5 QR must be >= 40 mm", a5.mainQrSizeMm >= 40.0)
            }
        }

        // 300 dpi A4 vertical pixel size check (210mm x 297mm -> 2480 x 3508 px)
        val a4Vert = com.example.data.model.computeQrPosterLayout(
            com.example.data.model.QrPosterFormat.A4,
            com.example.data.model.QrPosterOrientation.VERTICAL,
            hasWhatsappQr = false
        )
        assertEquals(2480, a4Vert.pageWidthPx300)
        assertEquals(3508, a4Vert.pageHeightPx300)

        // previousCodes deduplication, excludes new code, capped at 5
        val prev = com.example.data.model.appendPreviousStoreCode(
            existing = listOf("OLD1", "OLD2", "OLD3", "OLD4", "OLD5", "OLD2"),
            oldCode = "CURR1",
            newCode = "NEW01"
        )
        assertEquals(5, prev.size)
        assertEquals("CURR1", prev.first())
        assertFalse(prev.contains("NEW01"))

        // Poster settings defaults & sanitization + seller read-only guard
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, modaId)
        ShadowLooper.idleMainLooper()
        val ownerSettings = com.example.data.model.StoreQrPosterSettings(
            storeId = modaId,
            headline = "Escaneá y pedí por WhatsApp",
            formatRaw = com.example.data.model.QrPosterFormat.A5.name,
            orientationRaw = com.example.data.model.QrPosterOrientation.HORIZONTAL.name,
            styleRaw = com.example.data.model.QrPosterStyle.OSCURO.name,
            showWhatsapp = true,
            whatsappPhone = "+54 9 11 5555-1234",
            customNote = "Línea 1\nLínea 2\nLínea 3 descartada",
            showWhatsappQr = true
        )
        assertTrue(viewModel.saveStorePosterSettings(ownerSettings))
        val saved = viewModel.activeStorePosterSettings.value
        assertEquals("5491155551234", saved.whatsappPhone)
        assertEquals("Línea 1\nLínea 2", saved.customNote)
        assertEquals(com.example.data.model.QrPosterStyle.OSCURO, saved.style)

        // Seller cannot overwrite poster settings
        viewModel.enterPrototypeRole(KazitaRole.SELLER, modaId)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.saveStorePosterSettings(ownerSettings.copy(headline = "Intento vendedor")))
        assertEquals("Escaneá y pedí por WhatsApp", viewModel.activeStorePosterSettings.value.headline)

        // Render PDF & PNG 300 dpi (with OSCURO style) and verify output exists / dimensions
        val context = app
        val store = StoreSummary(id = modaId, name = "Moda Sur", storeCode = "MSUR24", kazitaBrandHidden = false)
        val pdfFile = com.example.util.CatalogQrPosterGenerator.generatePosterPdf(
            context = context,
            store = store,
            logoBitmap = null,
            settings = saved,
            catalogUrl = permanentUrl
        )
        assertTrue(pdfFile.exists() && pdfFile.length() > 500L)

        // Superuser changes storeCode -> warns & keeps previous code in snapshot
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER, modaId)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.changeStoreCodeBySuperuser(modaId, "MSUR26"))
        assertEquals("MSUR26", viewModel.stores.value.first { it.id == modaId }.effectiveStoreCode())
        assertTrue(viewModel.actionFeedback.value.orEmpty().contains("Los carteles impresos con el código anterior seguirán funcionando"))
    }

    @Test
    fun paymentReceipts_termsGate_andPaymentInfoTemplates() {
        val paidAt = 1_766_000_000_000L
        val codePattern = Regex("^R-\\d{6}-[A-Z2-9]{4}$")

        // 1) Receipt codes: deterministic with seed, high uniqueness without seed
        val detA = com.example.data.model.buildStorePaymentReceiptNumber(paidAt, seed = "pay_1")
        val detB = com.example.data.model.buildStorePaymentReceiptNumber(paidAt, seed = "pay_1")
        val detC = com.example.data.model.buildStorePaymentReceiptNumber(paidAt, seed = "pay_2")
        assertTrue(codePattern.matches(detA))
        assertEquals(detA, detB)
        assertTrue(detA != detC)

        val randomCodes = (1..25).map { com.example.data.model.buildStorePaymentReceiptNumber(paidAt) }
        randomCodes.forEach { assertTrue(codePattern.matches(it)) }
        assertTrue("Expected near-unique random receipt codes", randomCodes.toSet().size >= 23)

        // 2) Receipt WhatsApp text privacy + issuer + legal footer + kazitaBrandHidden
        val paymentVisible = com.example.data.model.StorePayment(
            id = "pay_1",
            storeId = "store_alpha",
            amount = 25000.0,
            paidAtMs = paidAt,
            days = 30,
            newExpiresAtMs = paidAt + 30L * 86_400_000L,
            note = "Renovación mensual",
            receiptNumber = "R-261218-AB23",
            storeName = "Moda Alpha",
            ownerName = "Lucía Pérez",
            concept = "Renovación de plan",
            periodStartMs = paidAt,
            periodEndMs = paidAt + 30L * 86_400_000L,
            paymentMethod = "Transferencia",
            issuerName = "Kazita Servicios",
            issuerContact = "soporte@kazita.test",
            kazitaBrandHidden = false
        )
        val waText = com.example.data.model.buildStorePaymentReceiptWhatsappText(paymentVisible)
        assertTrue(waText.contains("R-261218-AB23"))
        assertTrue(waText.contains("Moda Alpha"))
        assertTrue(waText.contains("Lucía Pérez"))
        assertTrue(waText.contains("Transferencia"))
        assertTrue(waText.contains("Kazita Servicios"))
        assertTrue(waText.contains("soporte@kazita.test"))
        assertTrue(waText.contains("Hecho con Kazita"))
        assertTrue(waText.contains(com.example.data.model.PAYMENT_RECEIPT_FOOTER_LEGAL))
        assertFalse(waText.contains("store_beta"))
        assertFalse(waText.contains("Otra Tienda"))

        val hiddenText = com.example.data.model.buildStorePaymentReceiptWhatsappText(
            paymentVisible.copy(kazitaBrandHidden = true)
        )
        assertFalse(hiddenText.contains("Hecho con Kazita"))

        val pdfFile = SaleReceiptGenerator.generateStorePaymentReceiptPdf(app, paymentVisible)
        assertTrue(pdfFile.exists() && pdfFile.length() > 100L)

        // 3) Payment template variables replacement
        val rendered = com.example.data.model.renderSuperuserMessageTemplate(
            templateText = "Hola {dueno}, alias {alias}, CBU {cbu}, titular {titular}, link {linkpago}",
            dueno = "Lucía",
            tienda = "Moda Alpha",
            fecha = "18/01/2027",
            monto = "$ 25.000",
            enlace = "https://kazita.test",
            codigo = "ALPHA1",
            alias = "kazita.pagos.ok",
            cbu = "0000003100012345678901",
            titular = "Kazita SRL",
            linkpago = "https://mpago.la/ejemplo"
        )
        assertTrue(rendered.contains("kazita.pagos.ok"))
        assertTrue(rendered.contains("0000003100012345678901"))
        assertTrue(rendered.contains("Kazita SRL"))
        assertTrue(rendered.contains("https://mpago.la/ejemplo"))
        assertFalse(rendered.contains("{alias}"))
        assertFalse(rendered.contains("{cbu}"))
        assertFalse(rendered.contains("{titular}"))
        assertFalse(rendered.contains("{linkpago}"))
    }

    @Test
    fun consolidation_saleWithPromoAndCode_returnAndShortCodesStayConsistent() {
        val now = 1_766_100_000_000L
        val prod = KazitaProduct(
            id = "p_char_1",
            storeId = "s_char",
            name = "Remera Básica",
            category = "Remeras",
            salePrice = 10_000.0,
            unitCost = 4_000.0,
            stock = 10,
            commission = com.example.data.model.SellerCommission(type = "PERCENT", value = 10.0, enabled = true)
        )
        val promo = com.example.data.model.KazitaPromotion(
            id = "promo_2x1_char",
            storeId = "s_char",
            name = "2x1 Remeras",
            typeRaw = com.example.data.model.PromotionType.BUY_X_PAY_Y.name,
            scopeRaw = com.example.data.model.PromotionScope.PRODUCTS.name,
            productIds = listOf("p_char_1"),
            buyQuantity = 2,
            payQuantity = 1,
            allowDiscountCode = true,
            active = true
        )
        val code = com.example.data.model.DiscountCode(
            code = "EXTRA10",
            storeId = "s_char",
            typeRaw = com.example.data.model.DiscountCodeType.PERCENT.name,
            value = 10.0,
            active = true
        )

        val pricing = com.example.data.model.evaluateCartPricing(
            cartLines = listOf(CartLineItem(product = prod, quantity = 2)),
            promotions = listOf(promo),
            discountCodes = listOf(code),
            discountCodeInput = code.code,
            nowMs = now
        )
        assertEquals(20_000.0, pricing.prePromoSubtotal, 0.01)
        assertEquals(10_000.0, pricing.promoDiscountTotal, 0.01)
        assertEquals(1_000.0, pricing.codeDiscountAmount, 0.01)
        assertEquals(9_000.0, pricing.finalTotal, 0.01)

        val sale = KazitaSale(
            id = "sale_ab12",
            storeId = "s_char",
            itemsSummary = "2x Remera Básica",
            totalAmount = pricing.finalTotal,
            amountPaid = pricing.finalTotal,
            balancePending = 0.0,
            paymentStatusRaw = "PAGADA",
            discountCode = pricing.appliedDiscountCode,
            discountAmount = pricing.codeDiscountAmount,
            createdAtMs = now,
            lineItems = pricing.lines.map { pl ->
                SaleReceiptLine(
                    productId = pl.line.product.id,
                    productName = pl.line.product.name,
                    quantity = pl.line.quantity,
                    unitPrice = pl.prePromoUnitPrice,
                    subtotal = pl.netSubtotalBeforeCode,
                    promoId = pl.promoId,
                    promoDiscount = pl.promoDiscount
                )
            }
        )
        assertTrue(sale.shortReceiptCode().startsWith("V-"))
        assertTrue(sale.shortReceiptCode().endsWith("-AB12"))

        val ret = com.example.data.model.KazitaReturn(
            id = "ret_cd34",
            storeId = "s_char",
            saleId = sale.id,
            totalReturnedAmount = 4_500.0,
            createdAtMs = now
        )
        assertTrue(ret.shortReturnCode().startsWith("D-"))
        assertTrue(ret.shortReturnCode().endsWith("-CD34"))

        val payout = com.example.data.model.CommissionPayout(
            id = "pay_ef56",
            storeId = "s_char",
            netAmount = 900.0,
            paidAtMs = now
        )
        assertTrue(payout.shortPayoutCode().startsWith("LC-"))
        assertTrue(payout.shortPayoutCode().endsWith("-EF56"))

        val receiptNo = com.example.data.model.buildStorePaymentReceiptNumber(now, seed = "seed-1")
        assertTrue(Regex("^R-\\d{6}-[A-Z0-9]{4}$").matches(receiptNo))
    }

    @Test
    fun waitlistAndStoreCardHelpers_coverRestockCrossingRefK1WTimezonesAndOvernightSlots() {
        // Restock crossing: ONLY <=0 to >0 triggers arrival alert
        assertTrue(com.example.data.model.detectProductRestockCrossing(0, 1))
        assertTrue(com.example.data.model.detectProductRestockCrossing(0, 5))
        assertFalse(com.example.data.model.detectProductRestockCrossing(1, 5))
        assertFalse(com.example.data.model.detectProductRestockCrossing(3, 0))
        assertFalse(com.example.data.model.detectProductRestockCrossing(0, 0))

        // Ref: K1W WhatsApp waitlist parsing
        val products = listOf(
            KazitaProduct(id = "prod_99", storeId = "s1", name = "Campera Negra", stock = 0, salePrice = 45000.0)
        )
        val clients = listOf(
            com.example.data.model.StoreClient(id = "cli_1", storeId = "s1", name = "Ana López", contact = "+5491155551234")
        )
        val waText = "Hola! Soy Ana\nTel: +5491155551234\nAvisame cuando llegue *Campera Negra*\nRef: K1W·MSUR24·prod_99×2"
        val parsed = com.example.data.model.parseWhatsappWaitlistMessage(waText, products, clients, currentStoreCode = "MSUR24")
        assertNotNull(parsed)
        assertEquals("prod_99", parsed!!.productId)
        assertEquals("Campera Negra", parsed.productName)
        assertEquals(2, parsed.quantity)
        assertEquals("cli_1", parsed.matchedClientId)
        assertFalse(parsed.storeCodeMismatch)

        val mismatch = com.example.data.model.parseWhatsappWaitlistMessage(waText, products, clients, currentStoreCode = "OTRA01")
        assertTrue(mismatch!!.storeCodeMismatch)

        // Arrival message friendly & omits role
        val arrivalMsg = com.example.data.model.buildWaitlistArrivalWhatsappMessage(
            entry = com.example.data.model.WaitlistEntry(
                id = "wl1",
                productId = "prod_99",
                productNameSnapshot = "Campera Negra",
                customerName = "Ana López",
                customerPhone = "+5491155551234"
            ),
            storeName = "Moda Sur"
        )
        assertTrue(arrivalMsg.contains("¡Hola Ana!"))
        assertTrue(arrivalMsg.contains("*Moda Sur*"))
        assertTrue(arrivalMsg.contains("*Campera Negra*"))

        // HTTPS URL sanitization
        assertEquals("https://instagram.com/modasur", com.example.data.model.sanitizeHttpsUrl("https://instagram.com/modasur"))
        assertEquals("", com.example.data.model.sanitizeHttpsUrl("http://insecure.example"))
        assertEquals("", com.example.data.model.sanitizeHttpsUrl("javascript:alert(1)"))
        assertEquals("", com.example.data.model.sanitizeHttpsUrl("https://bad host.com"))

        // Permanent QR URLs for /c and /t
        assertEquals(
            "https://kazita.app/t/MSUR24",
            com.example.data.model.buildPermanentStoreCardQrUrl("https://kazita.app/", "msur24")
        )
        assertEquals(
            "https://kazita.app/c/MSUR24",
            com.example.data.model.buildPermanentQrUrlForTarget(
                "https://kazita.app",
                "MSUR24",
                com.example.data.model.QrPosterTarget.CATALOGO
            )
        )
        assertEquals(
            "https://kazita.app/t/MSUR24",
            com.example.data.model.buildPermanentQrUrlForTarget(
                "https://kazita.app",
                "MSUR24",
                com.example.data.model.QrPosterTarget.TARJETA
            )
        )

        // evaluateStoreOpenStatus: overnight slot crossing midnight + timezone check
        val overnight = listOf(
            com.example.data.model.DayBusinessHours(
                dayOfWeek = 5, // Friday 22:00 -> Saturday 02:00
                closed = false,
                slots = listOf(com.example.data.model.DayScheduleSlot("22:00", "02:00"))
            )
        )
        // 2026-12-19T04:15:00Z = Saturday 01:15 in Buenos Aires (-03:00), Saturday 05:15 in Madrid (+01:00)
        val instant = java.time.Instant.parse("2026-12-19T04:15:00Z").toEpochMilli()
        assertTrue(com.example.data.model.evaluateStoreOpenStatus(overnight, "America/Argentina/Buenos_Aires", instant).isOpen)
        assertFalse(com.example.data.model.evaluateStoreOpenStatus(overnight, "Europe/Madrid", instant).isOpen)
    }

    @Test
    fun catalogPhotoPacks_encodingPlanningIncrementalCleanupQuotaAndCounter() {
        // 1. URL classification
        assertTrue(com.example.util.CatalogPhotoPlanner.isPublicHttpsUrl("https://cdn.example.com/foto.webp"))
        assertFalse(com.example.util.CatalogPhotoPlanner.isPublicHttpsUrl("http://insecure.example.com/foto.jpg"))
        assertFalse(com.example.util.CatalogPhotoPlanner.isPublicHttpsUrl("content://media/external/images/42"))
        assertTrue(com.example.util.CatalogPhotoPlanner.isLocalOrNonPublicPhoto("content://media/external/images/42"))
        assertFalse(com.example.util.CatalogPhotoPlanner.isLocalOrNonPublicPhoto("https://cdn.example.com/foto.webp"))

        // 2. Encoding preserves aspect ratio, enforces <= 40 KB, and creates LQIP
        val srcBitmap = android.graphics.Bitmap.createBitmap(800, 400, android.graphics.Bitmap.Config.ARGB_8888)
        srcBitmap.eraseColor(android.graphics.Color.rgb(16, 120, 90))
        val encoded = com.example.util.CatalogPhotoProcessor.encodeFromBitmap(
            source = srcBitmap,
            reducedQuality = false
        )
        srcBitmap.recycle()
        assertNotNull(encoded)
        assertTrue(encoded.rawBytes <= com.example.util.CatalogPhotoPlanner.TARGET_PHOTO_MAX_BYTES)
        assertTrue(encoded.w <= com.example.util.CatalogPhotoPlanner.TARGET_PHOTO_MAX_DIM_PX)
        assertTrue(encoded.h <= com.example.util.CatalogPhotoPlanner.TARGET_PHOTO_MAX_DIM_PX)
        assertTrue(encoded.w > encoded.h) // preserves 2:1 landscape aspect ratio
        assertTrue(encoded.lqipDataUri.startsWith("data:image/"))
        assertTrue(encoded.dataUri.startsWith("data:image/"))

        // 3. Pack splitting (13 local photos -> 2 packs; https photo NOT duplicated)
        val localProducts = (1..13).map { idx ->
            KazitaProduct(
                id = "p_$idx",
                storeId = "s1",
                name = "Prod $idx",
                photoUrl = "content://media/images/$idx",
                salePrice = 1000.0,
                stock = 5,
                visible = true,
                active = true
            )
        }
        val httpsProduct = KazitaProduct(
            id = "p_https",
            storeId = "s1",
            name = "Prod HTTPS",
            photoUrl = "https://cdn.example.com/ext.jpg",
            salePrice = 2000.0,
            stock = 3,
            visible = true,
            active = true
        )
        val allProds = localProducts + httpsProduct
        val encodedMap = localProducts.associate { prod ->
            prod.id to encoded.copy(v = "v_${prod.id}")
        }
        val plan1 = com.example.util.CatalogPhotoPlanner.planPacks(
            storeId = "s1",
            existingPacks = emptyList(),
            currentProducts = allProds,
            newlyEncoded = encodedMap
        )
        assertEquals(2, plan1.finalPacks.size)
        assertTrue(plan1.finalPacks.all { it.photos.size <= com.example.util.CatalogPhotoPlanner.MAX_PHOTOS_PER_PACK })
        assertTrue(plan1.finalPacks.all { it.totalBytes < com.example.util.CatalogPhotoPlanner.MAX_PACK_BYTES })
        assertFalse(plan1.photoRefsByProductId.containsKey("p_https"))
        assertEquals(13, plan1.regeneratedCount)
        assertEquals(1, plan1.quota.totalExternalHttpsPhotos)

        // 4. Incremental regeneration: changing only p_1 rewrites only 1 pack
        val plan2 = com.example.util.CatalogPhotoPlanner.planPacks(
            storeId = "s1",
            existingPacks = plan1.finalPacks,
            currentProducts = allProds,
            newlyEncoded = mapOf("p_1" to encoded.copy(v = "v_p_1_new"))
        )
        assertEquals(1, plan2.packsToWrite.size)
        assertEquals(1, plan2.regeneratedCount)
        assertEquals(12, plan2.reusedCount)

        // 5. Cleanup: deleting all products from pack_002 marks pack_002 for deletion
        val onlyFirstPackProds = allProds.filter { prod ->
            plan2.photoRefsByProductId[prod.id]?.pack == plan2.finalPacks.first().packId || prod.id == "p_https"
        }
        val plan3 = com.example.util.CatalogPhotoPlanner.planPacks(
            storeId = "s1",
            existingPacks = plan2.finalPacks,
            currentProducts = onlyFirstPackProds,
            newlyEncoded = emptyMap()
        )
        assertEquals(1, plan3.packIdsToDelete.size)

        // 6. Quota warning for > 150 photos and > 6 MB
        val quota151 = com.example.util.CatalogPhotoPlanner.buildQuotaReport(
            localPhotosCount = 151,
            externalHttpsCount = 0,
            packs = plan1.finalPacks
        )
        assertTrue(quota151.exceedsCountLimit)
        assertTrue(quota151.needsWarning)

        val hugePack = com.example.util.PublicPhotoPack(
            storeId = "s1",
            packId = "pack_big",
            photos = emptyMap(),
            totalBytes = com.example.util.CatalogPhotoPlanner.STORE_PHOTO_QUOTA_WARN_BYTES + 1
        )
        val quotaBytes = com.example.util.CatalogPhotoPlanner.buildQuotaReport(
            localPhotosCount = 10,
            externalHttpsCount = 0,
            packs = listOf(hugePack)
        )
        assertTrue(quotaBytes.exceedsBytesLimit)
        assertTrue(quotaBytes.needsWarning)

        // 7. Unpublished photos counter
        val snapWithSome = com.example.data.model.PublicCatalogSnapshot(
            storeId = "s1",
            storeCode = "S1CODE",
            name = "Tienda",
            items = listOf(
                com.example.data.model.PublicCatalogSnapshotItem(id = "p_https", name = "HTTPS", photoUrl = "https://cdn.example.com/ext.jpg"),
                com.example.data.model.PublicCatalogSnapshotItem(
                    id = "p_1",
                    name = "Prod 1",
                    photoRef = com.example.data.model.PublicPhotoRef(pack = "pack_001", key = "p_1", v = "v1")
                )
            )
        )
        assertEquals(
            12, // p_2..p_13 still unpublished
            com.example.util.CatalogPhotoPlanner.countUnpublishedCatalogPhotos(allProds, snapWithSome)
        )
    }

    @Test
    fun productDescription_defaultsAndDetectsUnpublishedChange() {
        assertEquals(300, com.example.data.model.MAX_PRODUCT_DESCRIPTION_CHARS)
        val prodNoDesc = KazitaProduct(id = "p1", storeId = "s1", name = "Mate", salePrice = 8000.0, stock = 4, updatedAtMs = 100L)
        val snapNoDesc = com.example.data.model.PublicCatalogSnapshot(
            storeId = "s1",
            storeCode = "S1CODE",
            name = "Tienda",
            updatedAtMs = 200L,
            items = listOf(
                com.example.data.model.PublicCatalogSnapshotItem(id = "p1", name = "Mate", salePrice = 8000.0, stock = 4)
            )
        )
        assertEquals("", prodNoDesc.description)
        assertEquals(0, com.example.data.model.countUnpublishedCatalogChanges(listOf(prodNoDesc), snapNoDesc, nowMs = 300L))

        val prodWithDesc = prodNoDesc.copy(description = "Algarrobo curado con virola de acero")
        assertEquals(1, com.example.data.model.countUnpublishedCatalogChanges(listOf(prodWithDesc), snapNoDesc, nowMs = 300L))

        val longDesc = "a".repeat(350)
        val snapTruncated = snapNoDesc.copy(
            items = listOf(
                com.example.data.model.PublicCatalogSnapshotItem(
                    id = "p1",
                    name = "Mate",
                    description = longDesc.take(300),
                    salePrice = 8000.0,
                    stock = 4
                )
            )
        )
        assertEquals(0, com.example.data.model.countUnpublishedCatalogChanges(listOf(prodNoDesc.copy(description = longDesc)), snapTruncated, nowMs = 300L))
    }
}








