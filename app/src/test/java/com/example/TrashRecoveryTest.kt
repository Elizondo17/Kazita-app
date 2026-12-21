package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CartLineItem
import com.example.data.model.CashMovementType
import com.example.data.model.ClosingPeriod
import com.example.data.model.DiscountCode
import com.example.data.model.DiscountCodeType
import com.example.data.model.ExpenseCategory
import com.example.data.model.KazitaExpense
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaPromotion
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.PreOrderDepositDisposition
import com.example.data.model.PromotionType
import com.example.data.model.PublicCatalogSnapshot
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentStatus
import com.example.data.model.StoreClient
import com.example.data.model.TRASH_CONFIRM_KEYWORD
import com.example.data.model.TRASH_DAY_MS
import com.example.data.model.TRASH_RETENTION_DAYS
import com.example.data.model.TrashEffectsReverted
import com.example.data.model.TrashItemType
import com.example.data.model.TrashRestoreOutcome
import com.example.data.model.WhatsNewDestination
import com.example.data.model.buildTrashEffectsSummary
import com.example.data.model.buildTrashEntryItems
import com.example.data.model.countUnpublishedCatalogChanges
import com.example.data.model.trashDaysRemaining
import com.example.data.repository.KazitaLocalSandboxStore
import com.example.ui.viewmodel.KazitaViewModel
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
class TrashRecoveryTest {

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
    fun effectsReverted_roundTripAndSummary() {
        val original = TrashEffectsReverted(
            stockRestored = mapOf("p1" to 2, "p2" to 1),
            clientId = "c1",
            clientCreditSubtracted = 15000.0,
            clientPurchaseCountSubtracted = 1,
            clientTotalSpentSubtracted = 25000.0,
            depositDisposition = PreOrderDepositDisposition.RETURN_TO_CLIENT.name,
            depositAmount = 5000.0,
            summary = "Stock devuelto (+3 u.)"
        )
        val map = original.toFirestoreMap()
        val parsed = TrashEffectsReverted.fromFirestoreMap(map)
        assertNotNull(parsed)
        assertEquals(original, parsed)
        assertTrue(parsed!!.hasAnyEffect())
        assertEquals("Stock devuelto (+3 u.)", buildTrashEffectsSummary(parsed))

        val autoSummary = buildTrashEffectsSummary(original.copy(summary = ""))
        assertTrue(autoSummary.contains("Stock devuelto (+3 u.)"))
        assertTrue(autoSummary.contains("Saldo cliente"))
        assertTrue(autoSummary.contains("Seña devuelta"))

        assertNull(TrashEffectsReverted.fromFirestoreMap(emptyMap<String, Any>()))
        assertFalse(TrashEffectsReverted().hasAnyEffect())
    }

    @Test
    fun trashDaysRemaining_andBuildTrashEntryItems_includesAll7TypesAndSortsDesc() {
        val nowMs = 1_750_000_000_000L
        assertEquals(TRASH_RETENTION_DAYS, trashDaysRemaining(0L, nowMs))
        assertEquals(30, trashDaysRemaining(nowMs, nowMs))
        assertEquals(15, trashDaysRemaining(nowMs - 15L * TRASH_DAY_MS, nowMs))
        assertEquals(1, trashDaysRemaining(nowMs - 29L * TRASH_DAY_MS - 1000L, nowMs))
        assertEquals(0, trashDaysRemaining(nowMs - 30L * TRASH_DAY_MS, nowMs))
        assertEquals(0, trashDaysRemaining(nowMs - 45L * TRASH_DAY_MS, nowMs))

        val storeId = "store_1"
        val items = buildTrashEntryItems(
            storeId = storeId,
            products = listOf(
                KazitaProduct(id = "p1", storeId = storeId, name = "Prod Tras", deleted = true, deletedAtMs = nowMs - 1000, deletedBy = "a@b.com"),
                KazitaProduct(id = "p2", storeId = storeId, name = "Prod Activo", deleted = false)
            ),
            clients = listOf(
                StoreClient(id = "c1", storeId = storeId, name = "Cli Tras", deleted = true, deletedAtMs = nowMs - 2000, deletedBy = "a@b.com")
            ),
            preOrders = listOf(
                KazitaPreOrder(id = "po1", storeId = storeId, productName = "Mate", deleted = true, deletedAtMs = nowMs - 3000, deletedBy = "a@b.com")
            ),
            sales = listOf(
                KazitaSale(id = "s1", storeId = storeId, itemsSummary = "1x Mate", deleted = true, deletedAtMs = nowMs - 4000, deletedBy = "a@b.com")
            ),
            promotions = listOf(
                KazitaPromotion(id = "pr1", storeId = storeId, name = "Promo 2x1", typeRaw = PromotionType.BUY_X_PAY_Y.name, deleted = true, deletedAtMs = nowMs - 5000, deletedBy = "a@b.com")
            ),
            discountCodes = listOf(
                DiscountCode(code = "DESC10", storeId = storeId, typeRaw = DiscountCodeType.PERCENT.name, value = 10.0, deleted = true, deletedAtMs = nowMs - 6000, deletedBy = "a@b.com")
            ),
            expenses = listOf(
                KazitaExpense(id = "e1", storeId = storeId, amount = 4500.0, categoryRaw = ExpenseCategory.ALQUILER.name, deleted = true, deletedAtMs = nowMs - 7000, deletedBy = "a@b.com")
            ),
            nowMs = nowMs
        )
        assertEquals(7, items.size)
        assertEquals(
            listOf(
                TrashItemType.PRODUCT,
                TrashItemType.CLIENT,
                TrashItemType.PRE_ORDER,
                TrashItemType.SALE,
                TrashItemType.PROMOTION,
                TrashItemType.DISCOUNT_CODE,
                TrashItemType.EXPENSE
            ),
            items.map { it.type }
        )
    }

    @Test
    fun softDeletedProduct_countsAsUnpublishedCatalogChange() {
        val nowMs = 1_750_000_000_000L
        val prodDeleted = KazitaProduct(
            id = "p_del",
            storeId = "s1",
            name = "Buzo",
            salePrice = 30000.0,
            stock = 5,
            active = true,
            visible = true,
            deleted = true,
            deletedAtMs = nowMs
        )
        val snap = PublicCatalogSnapshot(
            storeId = "s1",
            storeCode = "S1",
            name = "Tienda",
            updatedAtMs = nowMs - 10_000L,
            items = listOf(
                PublicCatalogSnapshotItem(id = "p_del", name = "Buzo", salePrice = 30000.0, stock = 5)
            )
        )
        assertEquals(1, countUnpublishedCatalogChanges(listOf(prodDeleted), snap, nowMs))
    }

    @Test
    fun deleteAndRestore_all7Types_withStockClientBalanceAndDepositEffects() {
        val storeId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, storeId)
        ShadowLooper.idleMainLooper()

        // Open cash session so pre-order deposit compensating movements are recorded
        assertTrue(viewModel.openCashRegister(openingCash = 20_000.0))
        ShadowLooper.idleMainLooper()

        // 1. PRODUCT
        val prod = viewModel.activeStoreProducts.value.first { it.stock >= 5 }
        assertTrue(viewModel.deleteProduct(prod.id))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStoreProducts.value.any { it.id == prod.id })
        assertTrue(viewModel.activeStoreTrashItems.value.any { it.type == TrashItemType.PRODUCT && it.id == prod.id })
        val prodRestored = viewModel.restoreTrashItem(TrashItemType.PRODUCT, prod.id)
        assertTrue(prodRestored is TrashRestoreOutcome.Success)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreProducts.value.any { it.id == prod.id })

        // 2. CLIENT (no pending balance)
        val cleanClientId = viewModel.saveClientAndReturnId(null, "Cliente Limpio", "+5491111112222", "")!!
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.deleteClient(cleanClientId))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStoreClients.value.any { it.id == cleanClientId })
        assertTrue(viewModel.restoreTrashItem(TrashItemType.CLIENT, cleanClientId) is TrashRestoreOutcome.Success)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreClients.value.any { it.id == cleanClientId })

        // 3. PROMOTION
        val promo = KazitaPromotion(
            id = "promo_tr_test",
            storeId = storeId,
            name = "2x1 Test",
            typeRaw = PromotionType.BUY_X_PAY_Y.name,
            productIds = listOf(prod.id),
            buyQuantity = 2,
            payQuantity = 1,
            active = true
        )
        assertTrue(viewModel.savePromotion(promo, isNew = true))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.deletePromotion(promo.id))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStorePromotions.value.any { it.id == promo.id })
        assertTrue(viewModel.restoreTrashItem(TrashItemType.PROMOTION, promo.id) is TrashRestoreOutcome.Success)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStorePromotions.value.any { it.id == promo.id })

        // 4. DISCOUNT CODE
        val code = DiscountCode(
            code = "TRASH15",
            storeId = storeId,
            typeRaw = DiscountCodeType.PERCENT.name,
            value = 15.0,
            active = true
        )
        assertTrue(viewModel.saveDiscountCode(code, isNew = true))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.deleteDiscountCode("TRASH15"))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStoreDiscountCodes.value.any { it.code == "TRASH15" })
        assertTrue(viewModel.restoreTrashItem(TrashItemType.DISCOUNT_CODE, "TRASH15") is TrashRestoreOutcome.Success)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreDiscountCodes.value.any { it.code == "TRASH15" })

        // 5. EXPENSE (excluded from closing when deleted, re-included when restored)
        val closingBeforeExp = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
        assertTrue(viewModel.saveExpense(null, 5000.0, ExpenseCategory.SERVICIOS, SalePaymentMethod.EFECTIVO, note = "Luz"))
        ShadowLooper.idleMainLooper()
        val exp = viewModel.activeStoreExpenses.value.first { it.note == "Luz" }
        val closingWithExp = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
        assertEquals((closingBeforeExp?.totalExpenses ?: 0.0) + 5000.0, closingWithExp?.totalExpenses ?: 0.0, 0.01)
        assertTrue(viewModel.deleteExpense(exp.id))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStoreExpenses.value.any { it.id == exp.id })
        val closingAfterExpDel = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
        assertEquals(closingBeforeExp?.totalExpenses ?: 0.0, closingAfterExpDel?.totalExpenses ?: 0.0, 0.01)
        assertTrue(viewModel.restoreTrashItem(TrashItemType.EXPENSE, exp.id) is TrashRestoreOutcome.Success)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreExpenses.value.any { it.id == exp.id })
        val closingAfterExpRestore = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
        assertEquals((closingBeforeExp?.totalExpenses ?: 0.0) + 5000.0, closingAfterExpRestore?.totalExpenses ?: 0.0, 0.01)

        // 6. PRE-ORDER with deposit (RETURN_TO_CLIENT)
        val seller = viewModel.activeStoreMembers.value.first()
        val po = viewModel.createPreOrderFromOutOfStock(
            product = prod.copy(allowPreOrderWithoutStock = true, stock = 0),
            quantity = 1,
            customerName = "Carla Seña",
            customerPhone = "+5491133339999",
            depositAmount = 4000.0,
            seller = seller
        )!!
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.deleteSinglePreOrder(po.id, PreOrderDepositDisposition.RETURN_TO_CLIENT))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStorePreOrders.value.any { it.id == po.id })
        assertTrue(viewModel.activeStoreCashMovements.value.any { it.type == CashMovementType.RETIRO && it.amount == 4000.0 })
        assertTrue(viewModel.restoreTrashItem(TrashItemType.PRE_ORDER, po.id) is TrashRestoreOutcome.Success)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStorePreOrders.value.any { it.id == po.id })
        assertTrue(viewModel.activeStoreCashMovements.value.any { it.type == CashMovementType.INGRESO && it.amount == 4000.0 })

        // 7. SALE with stock return + client balance adjustment
        val closingBeforeSale = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
        val currentProd = viewModel.activeStoreProducts.value.first { it.id == prod.id }
        val stockBefore = currentProd.stock
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(currentProd, 2)),
                sellerId = seller.id,
                paymentMethod = SalePaymentMethod.EFECTIVO,
                paymentStatus = SalePaymentStatus.PENDIENTE,
                amountPaidInput = 0.0,
                clientId = cleanClientId
            )
        )
        ShadowLooper.idleMainLooper()
        val sale = viewModel.activeStoreSales.value.first { it.clientId == cleanClientId }
        val salePending = sale.resolvedBalancePending()
        assertEquals(stockBefore - 2, viewModel.activeStoreProducts.value.first { it.id == prod.id }.stock)

        // Client with pending balance CANNOT be deleted
        assertFalse(viewModel.deleteClient(cleanClientId))

        // Closing includes sale
        val closingWithSale = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
        assertEquals((closingBeforeSale?.totalSold ?: 0.0) + sale.totalAmount, closingWithSale?.totalSold ?: 0.0, 0.01)

        // Soft-delete sale returning stock and adjusting client balance
        assertTrue(viewModel.deleteSingleSale(sale.id, returnStockToInventory = true))
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStoreSales.value.any { it.id == sale.id })
        assertEquals(stockBefore, viewModel.activeStoreProducts.value.first { it.id == prod.id }.stock)
        assertEquals(0.0, viewModel.activeStoreClients.value.first { it.id == cleanClientId }.creditBalance, 0.01)
        val closingAfterSaleDel = viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
        assertEquals(closingBeforeSale?.totalSold ?: 0.0, closingAfterSaleDel?.totalSold ?: 0.0, 0.01)

        // Restore sale -> reapplies stock deduction and client balance
        assertTrue(viewModel.restoreTrashItem(TrashItemType.SALE, sale.id) is TrashRestoreOutcome.Success)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreSales.value.any { it.id == sale.id })
        assertEquals(stockBefore - 2, viewModel.activeStoreProducts.value.first { it.id == prod.id }.stock)
        assertEquals(salePending, viewModel.activeStoreClients.value.first { it.id == cleanClientId }.creditBalance, 0.01)
    }

    @Test
    fun restoreSale_blockedWhenStockInsufficient_offersSkipStockAlternative() {
        val storeId = KazitaSampleData.MODA_SUR_STORE_ID
        viewModel.enterPrototypeRole(KazitaRole.OWNER, storeId)
        ShadowLooper.idleMainLooper()

        val prod = viewModel.activeStoreProducts.value.first { it.stock >= 3 }
        val seller = viewModel.activeStoreMembers.value.first()
        val stockBefore = prod.stock
        assertTrue(
            viewModel.completeSale(
                cartLines = listOf(CartLineItem(prod, 2)),
                sellerId = seller.id,
                paymentMethod = SalePaymentMethod.EFECTIVO,
                paymentStatus = SalePaymentStatus.PAGADA,
                amountPaidInput = prod.salePrice * 2
            )
        )
        ShadowLooper.idleMainLooper()
        val sale = viewModel.activeStoreSales.value.maxBy { it.createdAtMs }
        assertTrue(viewModel.deleteSingleSale(sale.id, returnStockToInventory = true))
        ShadowLooper.idleMainLooper()
        assertEquals(stockBefore, viewModel.activeStoreProducts.value.first { it.id == prod.id }.stock)

        // Drain stock so restore cannot subtract 2 units
        val restoredProd = viewModel.activeStoreProducts.value.first { it.id == prod.id }
        assertTrue(
            viewModel.saveProduct(
                existingId = restoredProd.id,
                name = restoredProd.name,
                category = restoredProd.category,
                stock = 1,
                minStock = restoredProd.minStock,
                salePrice = restoredProd.salePrice,
                unitCost = restoredProd.unitCost,
                fixedSellerProfit = restoredProd.fixedSellerProfit,
                photoUrl = restoredProd.photoUrl,
                detectedColors = restoredProd.detectedColors,
                visible = restoredProd.visible,
                allowPreOrderWithoutStock = restoredProd.allowPreOrderWithoutStock,
                preOrderDepositAmount = restoredProd.preOrderDepositAmount,
                commission = restoredProd.commission,
                offer = restoredProd.offer,
                description = restoredProd.description
            )
        )
        ShadowLooper.idleMainLooper()

        val blocked = viewModel.restoreTrashItem(TrashItemType.SALE, sale.id)
        assertTrue(blocked is TrashRestoreOutcome.Blocked)
        val blockedOutcome = blocked as TrashRestoreOutcome.Blocked
        assertTrue(blockedOutcome.canRestoreWithoutStock)
        assertTrue(blockedOutcome.reason.isNotBlank())

        // Restore with skipStockEffects = true succeeds without changing stock
        val overrideOk = viewModel.restoreTrashItem(TrashItemType.SALE, sale.id, skipStockEffects = true)
        assertTrue(overrideOk is TrashRestoreOutcome.Success)
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreSales.value.any { it.id == sale.id })
        assertEquals(1, viewModel.activeStoreProducts.value.first { it.id == prod.id }.stock)
    }

    @Test
    fun emptyTrashRequiresKeyword_andAutoCleanupRemovesExpiredOnly() {
        val storeId = KazitaSampleData.MODA_SUR_STORE_ID
        val nowMs = System.currentTimeMillis()
        val localStore = KazitaLocalSandboxStore(app)
        val snap = localStore.loadSnapshot()
        val expiredProd = KazitaProduct(
            id = "p_expired",
            storeId = storeId,
            name = "Vencido 31 días",
            deleted = true,
            deletedAtMs = nowMs - 31L * TRASH_DAY_MS,
            deletedBy = "owner@moda.com"
        )
        val freshProd = KazitaProduct(
            id = "p_fresh",
            storeId = storeId,
            name = "Reciente 2 días",
            deleted = true,
            deletedAtMs = nowMs - 2L * TRASH_DAY_MS,
            deletedBy = "owner@moda.com"
        )
        localStore.saveSnapshot(snap.copy(products = snap.products + expiredProd + freshProd))
        localStore.saveLastTrashCleanupMs(storeId, 0L)

        viewModel = KazitaViewModel(app)
        viewModel.enterPrototypeRole(KazitaRole.OWNER, storeId)
        ShadowLooper.idleMainLooper()

        viewModel.maybeRunDailyTrashCleanup(storeId, nowMs)
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.activeStoreTrashItems.value.any { it.id == "p_expired" })
        assertTrue(viewModel.activeStoreTrashItems.value.any { it.id == "p_fresh" })

        assertFalse(viewModel.emptyTrash("borrar"))
        assertTrue(viewModel.activeStoreTrashItems.value.any { it.id == "p_fresh" })
        assertTrue(viewModel.emptyTrash(TRASH_CONFIRM_KEYWORD))
        ShadowLooper.idleMainLooper()
        assertTrue(viewModel.activeStoreTrashItems.value.isEmpty())

        assertTrue(WhatsNewDestination.TRASH.isAllowedFor(KazitaRole.OWNER))
        assertTrue(WhatsNewDestination.TRASH.isAllowedFor(KazitaRole.ADMIN))
        assertFalse(WhatsNewDestination.TRASH.isAllowedFor(KazitaRole.SELLER))
    }
}
