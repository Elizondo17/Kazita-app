package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CartLineItem
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.PreOrderStatus
import com.example.data.model.StoreMemberRole
import com.example.data.model.formatCurrency
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.LogoColorExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
    fun quotaEnforcement_blocksSellerWhenStoreAtCapacityAndAllowsAfterSuperuserRaisesLimit() {
        viewModel.enterPrototypeRole(
            role = KazitaRole.OWNER_ADMIN,
            storeId = KazitaSampleData.BAZAR_NORTE_STORE_ID
        )
        ShadowLooper.idleMainLooper()
        val blocked = viewModel.addOrUpdateStoreMember(
            existingId = null,
            name = "Nuevo Vendedor",
            email = "nuevo.bazar@gmail.com",
            role = StoreMemberRole.SELLER,
            whatsappPhone = "+5491177779999",
            catalogCode = "BN-NEW"
        )
        assertFalse(blocked)
        assertTrue(viewModel.actionFeedback.value?.contains("Cupo de Vendedores lleno") == true)

        // Superuser raises seller quota for Bazar Norte
        viewModel.enterPrototypeRole(KazitaRole.SUPERUSER)
        viewModel.adjustStoreQuotas(KazitaSampleData.BAZAR_NORTE_STORE_ID, deltaAdmins = 0, deltaSellers = 1)
        ShadowLooper.idleMainLooper()

        viewModel.enterPrototypeRole(
            role = KazitaRole.OWNER_ADMIN,
            storeId = KazitaSampleData.BAZAR_NORTE_STORE_ID
        )
        ShadowLooper.idleMainLooper()
        val allowed = viewModel.addOrUpdateStoreMember(
            existingId = null,
            name = "Nuevo Vendedor",
            email = "nuevo.bazar@gmail.com",
            role = StoreMemberRole.SELLER,
            whatsappPhone = "+5491177779999",
            catalogCode = "BN-NEW"
        )
        assertTrue(allowed)
    }

    @Test
    fun modoMostradorPin_unlocksAndLocksSellerProfits() {
        viewModel.enterPrototypeRole(
            role = KazitaRole.SELLER,
            storeId = KazitaSampleData.SUPERUSER_STORE_ID,
            memberId = "mem_sofia"
        )
        ShadowLooper.idleMainLooper()
        assertFalse(viewModel.isProfitUnlocked.value)
        assertFalse(viewModel.unlockProfitsWithPin("9999"))
        assertFalse(viewModel.isProfitUnlocked.value)
        assertTrue(viewModel.unlockProfitsWithPin("1234"))
        assertTrue(viewModel.isProfitUnlocked.value)
        viewModel.lockProfits()
        assertFalse(viewModel.isProfitUnlocked.value)
    }

    @Test
    fun restockOutOfStockProduct_triggersPreOrderAlertAndWhatsappReadiness() {
        viewModel.enterPrototypeRole(KazitaRole.OWNER_ADMIN, KazitaSampleData.SUPERUSER_STORE_ID)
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

        // Deliver po_1 (was 10,000 deposit on 24,500 order)
        val salesCountBefore = viewModel.activeStoreSales.value.size
        viewModel.completePreOrderDelivery("po_1")
        ShadowLooper.idleMainLooper()
        assertEquals(salesCountBefore + 1, viewModel.activeStoreSales.value.size)
        val po1 = viewModel.activeStorePreOrders.value.first { it.id == "po_1" }
        assertEquals(PreOrderStatus.ENTREGADO, po1.status)
    }

    @Test
    fun logoColorExtractor_extractsColorsAndPreservesContrast() {
        val bmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(AndroidColor.rgb(6, 78, 59))
        for (x in 15..25) {
            for (y in 15..25) {
                bmp.setPixel(x, y, AndroidColor.rgb(249, 115, 22))
            }
        }
        val extracted = LogoColorExtractor.extractFromBitmap(bmp)
        bmp.recycle()
        assertTrue(extracted.primaryHex != 0L)
        assertTrue(extracted.accentHex != 0L)
        assertEquals(Color.White, LogoColorExtractor.contrastingContentColor(Color(0xFF064E3B)))
        assertEquals(Color(0xFF0F172A), LogoColorExtractor.contrastingContentColor(Color(0xFFF8FAFC)))
        assertTrue(formatCurrency(24500.0).startsWith("$"))
    }

    @Test
    fun themeMode_persistsAcrossViewModelInstances() {
        assertEquals(com.example.ui.theme.ThemeMode.LIGHT, viewModel.themeMode.value)
        viewModel.setThemeMode(com.example.ui.theme.ThemeMode.DARK)
        ShadowLooper.idleMainLooper()
        assertEquals(com.example.ui.theme.ThemeMode.DARK, viewModel.themeMode.value)

        val secondVm = KazitaViewModel(app)
        assertEquals(com.example.ui.theme.ThemeMode.DARK, secondVm.themeMode.value)
        secondVm.setThemeMode(com.example.ui.theme.ThemeMode.LIGHT)
        ShadowLooper.idleMainLooper()
        assertEquals(com.example.ui.theme.ThemeMode.LIGHT, KazitaViewModel(app).themeMode.value)
    }
}
