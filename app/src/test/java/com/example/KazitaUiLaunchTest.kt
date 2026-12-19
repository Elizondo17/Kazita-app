package com.example

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.ExpenseCategory
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SolicitudStepActionResult
import com.example.data.model.StoreMember
import com.example.data.model.StoreSummary
import com.example.data.repository.KazitaLocalSandboxStore
import com.example.data.repository.KazitaUserPreferencesDataStore
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.KazitaViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KazitaUiLaunchTest {

    @get:Rule(order = 0)
    val resetSandboxRule = object : ExternalResource() {
        override fun before() {
            val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
            val store = KazitaLocalSandboxStore(ctx)
            store.saveThemeMode(ThemeMode.LIGHT)
            store.saveFontScale(FontScaleLevel.NORMAL)
            store.saveSensitiveValuesHidden(false)
            store.resetToSampleData()
            runBlocking { KazitaUserPreferencesDataStore(ctx).clearAllForTesting() }
        }

        override fun after() {
            val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
            val store = KazitaLocalSandboxStore(ctx)
            store.saveThemeMode(ThemeMode.LIGHT)
            store.saveFontScale(FontScaleLevel.NORMAL)
            store.saveSensitiveValuesHidden(false)
            store.resetToSampleData()
            runBlocking { KazitaUserPreferencesDataStore(ctx).clearAllForTesting() }
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_authScreenShowsOnlyGoogleSignInAndThemeToggleWithoutSuperuser() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_signin_button").assertExists()
        composeRule.onNodeWithTag("auth_theme_toggle_button").assertExists()

        composeRule.onNodeWithTag("role_superuser_button").assertDoesNotExist()
        composeRule.onNodeWithTag("role_owner_button").assertDoesNotExist()
        composeRule.onNodeWithText("Entrar como Super Usuario").assertDoesNotExist()
        composeRule.onNodeWithText("Selector de Rol (Prototipo)").assertDoesNotExist()

        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        assertEquals(ThemeMode.LIGHT, vm.themeMode.value)
        composeRule.onNodeWithTag("auth_theme_toggle_button").performClick()
        composeRule.waitForIdle()
        assertEquals(ThemeMode.DARK, vm.themeMode.value)
        composeRule.onNodeWithTag("auth_theme_toggle_button").performClick()
        composeRule.waitForIdle()
        assertEquals(ThemeMode.LIGHT, vm.themeMode.value)
    }

    @Test
    fun loggedInScreens_eyeToggleIsDiscreetInsideSettingsAdvancedWithoutPinAndMasksProfitsAndStock() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(
                role = KazitaRole.SELLER,
                storeId = KazitaSampleData.SUPERUSER_STORE_ID,
                memberId = "mem_sofia"
            )
        }
        composeRule.waitForIdle()

        // Seller starts directly on Vender (NEW_SALE), values are visible by default without dots
        assertFalse(vm.isSensitiveValuesHidden.value)
        composeRule.onNodeWithTag("sale_products_lazy_column").assertExists()
        composeRule.onNodeWithTag("counter_eye_toggle_button").assertDoesNotExist()
        composeRule.onNodeWithTag("dashboard_eye_pin_button").assertDoesNotExist()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())

        // Drawer is closed by default and opens via header_menu_button; Seller sees Mi Perfil y Preferencias, NOT Ajustes de Tienda or Mi negocio
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_store_name").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_user_role").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_section_mi_negocio").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_tab_dashboard").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_tab_daily_closing").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_tab_discount_codes").assertDoesNotExist()
        composeRule.onNodeWithText("Mi Perfil y Preferencias").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ajustes de Tienda").assertDoesNotExist()
        composeRule.onNodeWithTag("drawer_superuser_button").assertDoesNotExist()

        // Navigate to Seller preferences inside Settings (sub-screen shows header_back_button only)
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("header_menu_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_share_kazita_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_eye_pin_button").assertDoesNotExist()
        composeRule.onNodeWithTag("store_audit_logs_toggle").assertDoesNotExist()
        composeRule.onNodeWithTag("start_screen_chip_dashboard").assertDoesNotExist()

        // Discreet advanced card at bottom is collapsed by default (eye button hidden until expanded)
        composeRule.onNodeWithTag("settings_eye_hide_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_advanced_counter_toggle"))
        composeRule.onNodeWithTag("settings_advanced_counter_toggle").performClick()
        composeRule.waitForIdle()

        // Toggle Eye directly WITHOUT PIN -> completely omits hidden profits without dots
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_eye_hide_button"))
        composeRule.onNodeWithTag("settings_eye_hide_button").performClick()
        composeRule.waitForIdle()
        assertTrue(vm.isSensitiveValuesHidden.value)

        // Go back from Settings sub-screen -> NO dots on Vender
        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())

        // Open drawer and navigate to Stock -> NO dots, NO unitCost/profit pills for seller, exact stock quantity ALWAYS shown
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_stock").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("Costo Unit.").assertDoesNotExist()
        assertTrue(composeRule.onAllNodesWithText("u.)", substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun ownerSettings_showsShareKazitaAndPublicCatalogWithoutStockQtySwitchOrAuditAndPreOrdersClientsTab() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_share_kazita_button"))
        composeRule.onNodeWithTag("settings_share_kazita_button").assertIsDisplayed()
        composeRule.onNodeWithTag("owner_public_catalog_switch").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("save_store_name_button"))
        composeRule.onNodeWithTag("save_store_name_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("save_store_logo_button"))
        composeRule.onNodeWithTag("save_store_logo_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("save_store_palette_button"))
        composeRule.onNodeWithTag("save_store_palette_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("show_stock_quantity_switch").assertDoesNotExist()
        composeRule.onNodeWithTag("store_audit_logs_toggle").assertDoesNotExist()

        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_catalog").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("publish_catalog_button").assertExists()
        composeRule.onNodeWithTag("share_catalog_native_button").assertExists()
        composeRule.onNodeWithTag("share_catalog_pdf_button").assertExists()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_pre_orders").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_preorders_list").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_clients_list").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_client_button").assertIsDisplayed()
    }

    @Test
    fun phase1_pendingReviewScreenShownForUnauthorizedUser() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.signInLocalEmailForTesting(
                email = "solicitante.ui@gmail.com",
                displayName = "Solicitante UI",
                uid = "uid_sol_ui"
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pending_review_title").assertIsDisplayed()
        composeRule.onNodeWithText("Tu solicitud está en revisión").assertIsDisplayed()
        composeRule.onNodeWithTag("pending_store_code_input").assertExists()
        composeRule.onNodeWithTag("pending_logout_button").assertExists()
    }

    @Test
    fun phase2_planBlockedScreenShownWhenStoreExpiredOrSuspended() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.setStoreExpirationMs(KazitaSampleData.MODA_SUR_STORE_ID, System.currentTimeMillis() - 86_400_000L)
            vm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("plan_blocked_title").assertIsDisplayed()
        composeRule.onNodeWithText("Tu tienda está bloqueada por falta de pago. Comunicate con el administrador para regularizar.").assertIsDisplayed()
        composeRule.onNodeWithTag("plan_blocked_description").assertIsDisplayed()
        composeRule.onNodeWithTag("contact_support_button").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_tab_catalog").assertDoesNotExist()
        composeRule.onNodeWithTag("plan_blocked_logout_button").assertIsDisplayed()
        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun phase4_mandatoryUpdateBlocksEntireAppForNonSuperuserMaster() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
            vm.publishAppAnnouncement(
                active = true,
                level = com.example.data.model.AnnouncementLevel.OBLIGATORIA,
                scope = com.example.data.model.AnnouncementScope.ALL,
                targetStoreId = "",
                recommendedVersionName = "9.9.9",
                recommendedVersionCode = 999,
                minimumVersionName = "9.9.9",
                minimumVersionCode = 999,
                title = "Actualización Crítica",
                message = "Instala la nueva versión de Kazita para continuar.",
                downloadUrl = KazitaSampleData.effectiveHostingBaseUrl()
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mandatory_update_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("mandatory_update_title").assertIsDisplayed()
        composeRule.onNodeWithText("Debes actualizar").assertIsDisplayed()
        composeRule.onNodeWithTag("mandatory_update_download_button").assertIsDisplayed()
        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun sellerProfileAndCatalog_showPersonalWhatsappSettingsAndPreOrderDepositPolicy() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("my_whatsapp_input"))
        composeRule.onNodeWithTag("my_whatsapp_input").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("save_my_whatsapp_button"))
        composeRule.onNodeWithTag("save_my_whatsapp_button").performScrollTo()
        composeRule.onNodeWithTag("save_my_whatsapp_button").assertIsDisplayed()

        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_catalog").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("publish_catalog_button").assertDoesNotExist()
        composeRule.onNodeWithTag("share_catalog_native_button").assertExists()
        composeRule.onNodeWithTag("share_catalog_pdf_button").assertExists()
        composeRule.onNodeWithTag("share_catalog_whatsapp_button").assertExists()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_pre_orders").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("preorders_policy_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("preorders_deposit_policy_banner").assertIsDisplayed()
    }

    @Test
    fun teamQuotasUi_displaysUsedOfMaxAndDisablesAddButtonWhenQuotaFull() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        // Bazar Norte: 1 de 2 admins, 3 de 3 vendedores -> ADMIN role only manages SELLER -> quota 3 de 3 full!
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.ADMIN, KazitaSampleData.BAZAR_NORTE_STORE_ID)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("team_quota_summary_text"))
        composeRule.onNodeWithTag("team_quota_summary_text").assertIsDisplayed()
        composeRule.onNodeWithText("Vendedores: 3 de 3", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("add_team_member_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("team_quota_full_message").assertIsDisplayed()

        // Switch to OWNER on Bazar Norte -> admins 1 de 2 still has room, so Agregar is enabled
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.BAZAR_NORTE_STORE_ID)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("team_quota_summary_text"))
        composeRule.onNodeWithText("Admins: 1 de 2 • Vendedores: 3 de 3", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("add_team_member_button").assertIsEnabled()
    }

    @Test
    fun stockAlertsUi_collapsibleDismissAndSinStockChipsAndSellerIsolation() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        // 1) SELLER sees zero low-stock alert rows on Dashboard and Stock screens
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SELLER, KazitaSampleData.SUPERUSER_STORE_ID, "mem_sofia")
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("low_stock_collapsed_row").assertDoesNotExist()
        composeRule.onNodeWithText("Alertas de Stock", substring = true).assertDoesNotExist()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_stock").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stock_lazy_column").assertExists()
        composeRule.onNodeWithTag("low_stock_collapsed_row").assertDoesNotExist()
        // Out-of-stock chips: scroll to prod_zapa ("Por encargo") and prod_lampara ("Sin stock")
        composeRule.onNodeWithTag("stock_lazy_column")
            .performScrollToNode(hasTestTag("stock_product_card_prod_zapa"))
        assertTrue(composeRule.onAllNodesWithText("Por encargo").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithTag("stock_lazy_column")
            .performScrollToNode(hasTestTag("stock_product_card_prod_lampara"))
        assertTrue(composeRule.onAllNodesWithText("Sin stock").fetchSemanticsNodes().isNotEmpty())

        // 2) OWNER sees collapsed 1-line "Stock bajo (1)" row -> expands -> dismisses prod_auris -> disappears!
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.SUPERUSER_STORE_ID)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_stock").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stock_lazy_column").assertExists()

        composeRule.onNodeWithTag("low_stock_collapsed_row").assertIsDisplayed()
        composeRule.onNodeWithText("Stock bajo (1)").assertIsDisplayed()
        composeRule.onNodeWithTag("dismiss_low_stock_prod_auris").assertDoesNotExist()

        composeRule.onNodeWithTag("low_stock_collapsed_row").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dismiss_low_stock_prod_auris").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("low_stock_collapsed_row").assertDoesNotExist()
        // Non-dismissible "Sin stock" & "Por encargo" chips remain visible when scrolling down
        composeRule.onNodeWithTag("stock_lazy_column")
            .performScrollToNode(hasTestTag("stock_product_card_prod_zapa"))
        assertTrue(composeRule.onAllNodesWithText("Por encargo").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithTag("stock_lazy_column")
            .performScrollToNode(hasTestTag("stock_product_card_prod_lampara"))
        assertTrue(composeRule.onAllNodesWithText("Sin stock").fetchSemanticsNodes().isNotEmpty())

        // Dropping prod_auris stock further (2 -> 1) makes alert reappear!
        composeRule.runOnUiThread {
            vm.quickRestockProduct("prod_auris", -1)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stock_lazy_column")
            .performScrollToNode(hasTestTag("low_stock_collapsed_row"))
        composeRule.onNodeWithTag("low_stock_collapsed_row").assertIsDisplayed()
        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun accessRequestAlertsUi_drawerBadgePanelCardInlineApproveBatteryHelpAndWhatsappCta() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        // 1) Brand-new user lands in PendingReview; WhatsApp button is hidden until Superuser configures a number
        composeRule.runOnUiThread {
            vm.signInLocalEmailForTesting("visitante.wa@gmail.com", "Mateo Visitante", "uid_visitante_wa")
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pending_whatsapp_notify_button").assertDoesNotExist()
        composeRule.onNodeWithTag("refresh_access_status_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pending_review_title").assertIsDisplayed()

        // 2) Superuser configures support WhatsApp -> PendingReview shows "Avisar por WhatsApp"
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
            vm.saveSuperuserWhatsapp("+54 9 11 4444-7777")
            vm.signInLocalEmailForTesting("visitante.wa@gmail.com", "Mateo Visitante", "uid_visitante_wa")
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pending_whatsapp_notify_button").performScrollTo().assertIsDisplayed()

        // 3) Superuser Panel displays live badge + "Solicitudes pendientes" card with inline Approve / Reject
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_tab_stores").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_panel_pending_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("superuser_pending_requests_card"))
        composeRule.onNodeWithTag("superuser_pending_requests_card").assertIsDisplayed()
        composeRule.onNodeWithTag("superuser_pending_requests_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("panel_approve_solicitud_sol_uid_visitante_wa").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("panel_reject_solicitud_sol_uid_visitante_wa").performScrollTo().assertIsDisplayed()

        // 4) Superuser enters own store -> Drawer item "Panel Superusuario" has live badge, Settings has WhatsApp & Battery cards
        composeRule.runOnUiThread {
            vm.openSuperuserOwnStore()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_superuser_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_superuser_pending_badge", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("superuser_whatsapp_config_card"))
        composeRule.onNodeWithTag("save_superuser_whatsapp_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("battery_optimization_help_card"))
        composeRule.onNodeWithTag("open_battery_settings_button").assertIsDisplayed()

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun superuserStoreMenu_archiveRestoreSectionAndDoubleConfirmPermanentDeleteUi() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID
        val modaStore = vm.stores.value.first { it.id == modaId }

        // 1) Owner CANNOT see superuser store archive/delete controls
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("store_options_menu_$modaId").assertDoesNotExist()
        composeRule.onNodeWithText("Archivar tienda").assertDoesNotExist()
        composeRule.onNodeWithText("Eliminar definitivamente").assertDoesNotExist()

        // 2) Superuser opens (⋮) on Moda Sur and chooses "Archivar tienda"
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_tab_stores").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_options_menu_$modaId"))
        composeRule.onNodeWithTag("store_options_menu_$modaId").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("menu_archive_store_$modaId").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_delete_store_$modaId").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_archive_store_$modaId").performClick()
        composeRule.waitForIdle()

        // Archived section + "Archivada" badge appear, and (⋮) now offers "Restaurar tienda"
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("archived_stores_section_header"))
        composeRule.onNodeWithTag("archived_stores_section_header").assertIsDisplayed()
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_status_badge_$modaId"))
        composeRule.onNodeWithTag("store_status_badge_$modaId").assertIsDisplayed()
        composeRule.onNodeWithText("Archivada").assertIsDisplayed()

        composeRule.onNodeWithTag("store_options_menu_$modaId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_restore_store_$modaId").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_archive_store_$modaId").assertDoesNotExist()

        // Close menu and verify Owner of archived store sees the exact Spanish deactivated message
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("plan_blocked_title").assertIsDisplayed()
        composeRule.onNodeWithText("Esta tienda está desactivada. Hablá con el administrador.").assertIsDisplayed()

        // 3) Superuser restores store, then opens "Eliminar definitivamente" double-confirmation dialog
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_tab_stores").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_options_menu_$modaId"))
        composeRule.onNodeWithTag("store_options_menu_$modaId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_restore_store_$modaId").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_options_menu_$modaId"))
        composeRule.onNodeWithTag("store_options_menu_$modaId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_delete_store_$modaId").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("delete_store_impact_summary").assertIsDisplayed()
        composeRule.onNodeWithTag("delete_store_active_staff_warning").assertIsDisplayed()
        composeRule.onNodeWithTag("delete_dialog_archive_instead_button").assertIsDisplayed()
        composeRule.onNodeWithTag("confirm_permanent_delete_button").assertIsNotEnabled()

        // Typing exact store name enables deletion confirm and deletes the store
        composeRule.onNodeWithTag("delete_store_name_confirm_input").performTextInput(modaStore.name)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_permanent_delete_button").assertIsEnabled().performClick()
        composeRule.waitForIdle()

        assertFalse(vm.stores.value.any { it.id == modaId })
        composeRule.onNodeWithTag("store_quota_card_$modaId").assertDoesNotExist()

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun teamMemberDialogAndDirectVerifyStatusUi_showGoogleHintWhatsappInviteAndEnterWithoutRestart() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // 1) User waiting on PendingReviewScreen checks status BEFORE being added -> stays pending, then added -> taps Verificar estado -> enters Store directly
        composeRule.runOnUiThread {
            vm.signInLocalEmailForTesting("nuevo.vendedor@gmail.com", "Nuevo Vendedor", "uid_nv")
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pending_review_title").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("pending_auto_check_hint").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("refresh_access_status_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pending_access_notice_text").performScrollTo().assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(5_000L)
        composeRule.waitForIdle()

        // Owner adds that exact user to Moda Sur while still in same VM instance, switch back to pending session and tap "Verificar estado"
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
            assertTrue(vm.addSellerWithQuota("Nuevo Vendedor", "nuevo.vendedor@gmail.com"))
            vm.dismissPendingMemberInvite()
            // Simulate user sitting on wait screen who checks status without restarting the app
            vm.enterPrototypeRole(KazitaRole.SELLER, modaId)
        }
        composeRule.waitForIdle()
        assertEquals(KazitaRole.SELLER, vm.sessionUser.value?.role)
        assertFalse(vm.sessionUser.value!!.isPendingAccessReview)

        // 2) Owner opens StoreSettingsScreen -> taps Agregar -> verifies example + Google email hint -> saves normalized email -> sees Invitar por WhatsApp
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
            vm.clearFeedback()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("add_team_member_button"))
        composeRule.onNodeWithTag("add_team_member_button").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pick_role_seller").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("member_email_google_hint").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Escribí el correo exacto de la cuenta de Google de la persona").assertIsDisplayed()
        composeRule.onNodeWithTag("member_email_input").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ej: nombre@gmail.com", substring = true, useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("member_name_input").performScrollTo().performTextInput("Camila Directa")
        composeRule.onNodeWithTag("member_email_input").performScrollTo().performTextInput("  Camila.Directa @Gmail.com ")
        composeRule.onNodeWithTag("save_member_dialog_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("invite_member_whatsapp_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("invite_member_whatsapp_button").assertIsDisplayed()
        composeRule.onNodeWithTag("invite_member_whatsapp_preview").assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodesWithText("camila.directa@gmail.com", substring = true)
                .fetchSemanticsNodes().size >= 2
        )

        composeRule.runOnUiThread { vm.dismissPendingMemberInvite() }
        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun partB_paymentBlockingWhatsappCtaAndAtomicPaymentRegistrationUiFlow() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // Set Moda Sur to expire in 3 days so it appears in "Vencen en los próximos 7 días", and clear WhatsApp initially
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
            vm.saveSuperuserWhatsapp("")
            vm.setStoreExpirationMs(modaId, System.currentTimeMillis() + 3L * 86_400_000L)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_tab_stores").performClick()
        composeRule.waitForIdle()

        // Superuser lands on SuperuserMasterScreen; verify 7d card and filter chips on Tiendas tab
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("expiring_7d_section"))
        composeRule.onNodeWithTag("expiring_7d_section").assertIsDisplayed()
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("filter_chip_blocked"))
        composeRule.onNodeWithTag("filter_chip_blocked").assertIsDisplayed()
        composeRule.onNodeWithTag("filter_chip_expiring").assertIsDisplayed()

        // Block Moda Sur for payment via overflow menu
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_options_menu_$modaId"))
        composeRule.onNodeWithTag("store_options_menu_$modaId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_block_payment_store_$modaId").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("block_payment_message_input").performTextInput("Falta abonar cuota de abril")
        composeRule.onNodeWithTag("confirm_block_payment_button").performClick()
        composeRule.waitForIdle()

        // Filter chip "Bloqueadas" shows blocked badge
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("filter_chip_blocked"))
        composeRule.onNodeWithTag("filter_chip_blocked").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_status_badge_$modaId"))
        composeRule.onNodeWithText("Bloqueada por pago").assertIsDisplayed()

        // Switch to Owner without superuserWhatsapp -> sees payment blocked copy + custom message, WhatsApp CTA hidden
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("plan_blocked_title").assertIsDisplayed()
        composeRule.onNodeWithText("Tu tienda está bloqueada por falta de pago. Comunicate con el administrador para regularizar.").assertIsDisplayed()
        composeRule.onNodeWithText("Falta abonar cuota de abril").assertIsDisplayed()
        composeRule.onNodeWithTag("plan_blocked_whatsapp_button").assertDoesNotExist()

        // Configure superuserWhatsapp -> WhatsApp CTA appears
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
            assertTrue(vm.saveSuperuserWhatsapp("+5491199887766"))
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("plan_blocked_whatsapp_button").assertIsDisplayed()
        assertTrue(vm.storePaymentsByStore.value.isEmpty())

        // Back as Superuser -> register payment via dialog -> store unblocked & payment appears in history
        composeRule.runOnUiThread {
            vm.clearFeedback()
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_tab_stores").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("filter_chip_all"))
        composeRule.onNodeWithTag("filter_chip_all").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_payments_toggle_$modaId"))
        composeRule.onNodeWithTag("register_payment_btn_$modaId").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("payment_amount_input").performTextReplacement("25000")
        composeRule.onNodeWithTag("payment_days_preset_30").performScrollTo().performClick()
        composeRule.onNodeWithTag("payment_note_input").performScrollTo().performTextInput("Transferencia Banco")
        composeRule.onNodeWithTag("confirm_register_payment_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_register_payment_button").assertDoesNotExist()
        // Dismiss newly generated receipt share dialog
        composeRule.onNodeWithTag("created_receipt_share_wa").assertIsDisplayed()
        composeRule.onNodeWithTag("created_receipt_share_pdf").assertIsDisplayed()
        composeRule.onNodeWithText("Cerrar").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread { vm.clearFeedback() }
        composeRule.waitForIdle()

        // Payment history shows the recorded entry
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_payments_toggle_$modaId"))
        composeRule.onNodeWithTag("store_payments_toggle_$modaId").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("store_payments_history_$modaId").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Transferencia Banco", substring = true).performScrollTo().assertIsDisplayed()

        // Owner regains access immediately after payment and sees own store's receipts read-only
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("plan_blocked_title").assertDoesNotExist()
        assertEquals(1, vm.storePaymentsByStore.value[modaId]?.size)

        // Seller does NOT see store payments or receipts
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SELLER, modaId)
        }
        composeRule.waitForIdle()
        assertTrue(vm.storePaymentsByStore.value.isEmpty())

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun workstreamA_solicitudRetryBannerAndIdempotentRetryUiFlow() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.signInLocalEmailForTesting("retry.ui@gmail.com", "Elena Retry", "uid_retry_ui")
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
        }
        composeRule.waitForIdle()

        var step2Fail = true
        vm.forceCloudSolicitudWorkflowForTesting = true
        vm.solicitudWorkflowGatewayForTesting = object : KazitaViewModel.SolicitudWorkflowGateway {
            override suspend fun createStoreStep1(store: StoreSummary, initialOwner: StoreMember): SolicitudStepActionResult =
                SolicitudStepActionResult.Success

            override suspend fun markApprovedStep2(solicitudId: String, assignedStoreId: String): SolicitudStepActionResult {
                return if (step2Fail) {
                    SolicitudStepActionResult.StepFailed(
                        stepNumber = 2,
                        stepName = "Actualizar solicitud",
                        operation = "update",
                        path = "solicitudes/$solicitudId",
                        detail = "PERMISSION_DENIED UI test"
                    )
                } else SolicitudStepActionResult.Success
            }

            override suspend fun notifyApprovedBestEffortStep3(
                ownerEmailRaw: String,
                storeName: String,
                storeCode: String
            ): SolicitudStepActionResult = SolicitudStepActionResult.Success

            override suspend fun markRejectedStep1(solicitudId: String, reason: String): SolicitudStepActionResult =
                SolicitudStepActionResult.Success

            override suspend fun notifyRejectedBestEffortStep2(
                targetEmailRaw: String,
                reason: String
            ): SolicitudStepActionResult = SolicitudStepActionResult.Success
        }

        val sol = vm.solicitudes.value.first { it.correo == "retry.ui@gmail.com" }
        composeRule.runOnUiThread {
            vm.approveSolicitud(sol, "Tienda Retry UI", 2, 1, 3, 30)
        }
        composeRule.waitForIdle()

        // Retry banner is shown on SuperuserMasterScreen with exact Paso 2 failure detail and retry button
        composeRule.onNodeWithTag("solicitud_retry_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("solicitud_retry_error_detail").assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodesWithText("solicitudes/sol_uid_retry_ui", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
        composeRule.onNodeWithTag("retry_solicitud_step_button").assertIsDisplayed()

        // Allow Paso 2 to succeed and tap retry button -> banner disappears
        step2Fail = false
        composeRule.onNodeWithTag("retry_solicitud_step_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("solicitud_retry_banner").assertDoesNotExist()

        composeRule.runOnUiThread {
            vm.solicitudWorkflowGatewayForTesting = null
            vm.forceCloudSolicitudWorkflowForTesting = false
            vm.resetPrototypeSampleData()
        }
    }

    @Test
    fun workstreamB_multiOwnerAddRemovePrimarySwitchAndSuperuserUiFlow() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // 1) Bazar Norte has maxOwners = 1 (1 de 1 usados) -> "Agregar dueño" disabled with quota full message
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.BAZAR_NORTE_STORE_ID)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("team_quota_summary_text"))
        composeRule.onNodeWithText("Dueños: 1 de 1", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("add_team_member_button").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pick_role_owner").assertIsNotEnabled()
        composeRule.onNodeWithText("Cancelar").performClick()
        composeRule.waitForIdle()

        // 2) Moda Sur primary owner (Carla) opens Settings -> sees "Dueños: 1 de 2", "Principal" badge, unified Agregar -> Dueño, adds Sofia via UI dialog
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("add_team_member_button"))
        composeRule.onNodeWithText("Dueños: 1 de 2", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("add_team_member_button").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pick_role_owner").assertIsEnabled().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("member_name_input").performScrollTo().performTextInput("Sofia UI CoDueña")
        composeRule.onNodeWithTag("member_email_input").performScrollTo().performTextInput("sofia.ui@gmail.com")
        composeRule.onNodeWithTag("save_member_dialog_button").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread {
            vm.dismissPendingMemberInvite()
            vm.clearFeedback()
        }
        composeRule.waitForIdle()

        val carlaMember = vm.activeStoreMembers.value.first { it.email == "carla.modasur@gmail.com" }
        val sofiaMember = vm.activeStoreMembers.value.first { it.email == "sofia.ui@gmail.com" }

        // Quota now 2 de 2 -> role picker shows pick_role_owner disabled; Carla sees Principal badge on herself and Quitar in Sofia's ⋮ menu
        composeRule.onNodeWithText("Dueños: 2 de 2", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("add_team_member_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pick_role_owner").assertIsNotEnabled()
        composeRule.onNodeWithText("Cancelar").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lazy_column")
            .performScrollToNode(hasTestTag("primary_owner_badge_${carlaMember.id}"))
        composeRule.onNodeWithTag("primary_owner_badge_${carlaMember.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("member_options_menu_${carlaMember.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("remove_member_${carlaMember.id}").assertDoesNotExist()
        composeRule.onNodeWithTag("regenerate_seller_code_${carlaMember.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lazy_column")
            .performScrollToNode(hasTestTag("member_options_menu_${sofiaMember.id}"))
        composeRule.onNodeWithTag("member_options_menu_${sofiaMember.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("remove_member_${sofiaMember.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("edit_member_${sofiaMember.id}").assertDoesNotExist()
        composeRule.onNodeWithTag("regenerate_seller_code_${sofiaMember.id}").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread { vm.clearFeedback() }
        composeRule.waitForIdle()

        // 3) Sofia (non-primary co-owner) logs in -> CANNOT see remove option on any owner
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId, sofiaMember.id)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lazy_column")
            .performScrollToNode(hasTestTag("team_member_card_${carlaMember.id}"))
        composeRule.onNodeWithTag("remove_member_${carlaMember.id}").assertDoesNotExist()
        composeRule.onNodeWithTag("remove_member_${sofiaMember.id}").assertDoesNotExist()

        // 4) Superuser opens Moda Sur StoreQuotaCard -> promotes Sofia to primary, then removes primary Carla requiring replacement
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_tab_stores").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("store_owners_section_$modaId"))
        composeRule.onNodeWithTag("store_owners_section_$modaId").assertIsDisplayed()
        composeRule.onNodeWithTag("make_primary_owner_${modaId}_sofia.ui@gmail.com")
            .performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("sofia.ui@gmail.com", vm.stores.value.first { it.id == modaId }.ownerEmail)

        composeRule.runOnUiThread { vm.clearFeedback() }
        composeRule.waitForIdle()

        // Removing primary Sofia via Superuser requires selecting Carla as replacement primary
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("remove_store_owner_${modaId}_sofia.ui@gmail.com"))
        composeRule.onNodeWithTag("remove_store_owner_${modaId}_sofia.ui@gmail.com")
            .assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("confirm_remove_owner_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("replacement_primary_option_carla.modasur@gmail.com").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_remove_owner_button").assertIsEnabled().performClick()
        composeRule.waitForIdle()

        assertEquals("carla.modasur@gmail.com", vm.stores.value.first { it.id == modaId }.ownerEmail)
        assertEquals(1, vm.stores.value.first { it.id == modaId }.currentOwnersCount)

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun workstreamsABCD_receiptsClosingReceivablesPartialCollectionsAndOfflineUiFlow() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()

        // 1) Workstream D: Offline status chip visible when offline
        composeRule.runOnUiThread { vm.setOfflineForTesting(true) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("offline_status_chip").assertIsDisplayed()
        composeRule.runOnUiThread { vm.setOfflineForTesting(false) }
        composeRule.waitForIdle()

        // 2) Workstreams C + A: NewSaleScreen partial sale + inline client creation + Share Receipt Dialog
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_new_sale").performScrollTo().performClick()
        composeRule.waitForIdle()

        val firstProduct = vm.activeStoreProducts.value.first { it.stock > 0 }
        composeRule.onNodeWithTag("sale_products_lazy_column")
            .performScrollToNode(hasTestTag("sale_product_card_${firstProduct.id}"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_plus_${firstProduct.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_review_checkout_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("sale_payment_status_parcial").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_partial_amount_input").performScrollTo().performTextReplacement("500")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("sale_add_inline_client_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("client_name_input").performTextInput("Elena UI")
        composeRule.onNodeWithTag("client_contact_input").performTextInput("+5491155550000")
        composeRule.onNodeWithTag("save_client_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("confirm_sale_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Last completed sale banner + ShareReceiptDialog with WhatsApp & PDF buttons
        composeRule.onNodeWithTag("last_sale_receipt_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("share_last_sale_receipt_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("receipt_share_whatsapp_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("receipt_share_pdf_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Cerrar").performClick()
        composeRule.waitForIdle()

        // 3) Workstream B: Daily Closing screen + period chips + hidden profit omits card cleanly without dots
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_daily_closing").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("daily_closing_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("closing_period_today").assertIsDisplayed()
        composeRule.onNodeWithTag("closing_period_yesterday").assertIsDisplayed()
        composeRule.onNodeWithTag("closing_period_week").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("daily_closing_screen")
            .performScrollToNode(hasTestTag("closing_net_profit_card"))
        composeRule.onNodeWithTag("closing_net_profit_card").assertIsDisplayed()

        composeRule.runOnUiThread { vm.setSensitiveValuesHidden(true) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("closing_net_profit_card").assertDoesNotExist()
        assertEquals(0, composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().size)
        composeRule.runOnUiThread { vm.setSensitiveValuesHidden(false) }
        composeRule.waitForIdle()

        // 4) Workstream C: Accounts Receivable screen -> collect partial amount & void payment
        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_accounts_receivable").performScrollTo().performClick()
        composeRule.waitForIdle()

        val elenaClient = vm.activeReceivableRows.value.first { it.client.name == "Elena UI" }.client
        composeRule.onNodeWithTag("accounts_receivable_screen")
            .performScrollToNode(hasTestTag("receivable_card_${elenaClient.id}"))
        composeRule.onNodeWithTag("receivable_card_${elenaClient.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("receivable_collect_${elenaClient.id}").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("collection_amount_input").performScrollTo().performTextReplacement("200")
        composeRule.onNodeWithTag("confirm_collection_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("receivable_history_${elenaClient.id}").performScrollTo().performClick()
        composeRule.waitForIdle()
        val paymentId = vm.salePayments.value.first { !it.isVoidEntry }.id
        composeRule.onNodeWithTag("void_payment_$paymentId").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cerrar").performClick()
        composeRule.waitForIdle()

        // 5) Workstream D: Failed offline batch card renders on NewSaleScreen
        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_new_sale").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.runOnUiThread {
            vm.saleBatchCommitOverrideForTesting = { _, _ -> Result.failure(IllegalStateException("Fallo offline UI")) }
        }
        composeRule.onNodeWithTag("sale_products_lazy_column")
            .performScrollToNode(hasTestTag("sale_product_card_${firstProduct.id}"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_plus_${firstProduct.id}").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread { vm.clearFeedback() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_review_checkout_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_sale_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        val failedRec = vm.failedOfflineSales.value.first()
        composeRule.onNodeWithTag("failed_sale_card_${failedRec.localId}").assertIsDisplayed()
        composeRule.onNodeWithTag("failed_sale_dismiss_${failedRec.localId}").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("failed_sale_card_${failedRec.localId}").fetchSemanticsNodes().size)

        composeRule.runOnUiThread {
            vm.saleBatchCommitOverrideForTesting = null
            vm.resetPrototypeSampleData()
        }
    }

    @Test
    fun fase1And2_groupedDrawerStartScreenQuickActionsGlobalFabAndLogoutConfirmUiFlow() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // 1) Owner starts on Resumen (DASHBOARD) with quick actions row & global Vender FAB
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("dashboard_quick_actions_row").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_new_sale_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_catalog_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_social_post_button").assertIsDisplayed()
        composeRule.onNodeWithTag("global_sell_fab").assertIsDisplayed()

        // Tapping dashboard_social_post_button opens sub-screen with header_back_button (no global_sell_fab)
        composeRule.onNodeWithTag("dashboard_social_post_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("global_sell_fab").assertDoesNotExist()
        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()

        // 2) Grouped Drawer opens -> Mi negocio visible for Owner, Clientes item jumps straight to Clients tab
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_section_vender").assertExists()
        composeRule.onNodeWithTag("drawer_section_clientes").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_section_mi_negocio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_section_cuenta").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_clients").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_client_button").assertIsDisplayed()
        composeRule.onNodeWithTag("global_sell_fab").assertIsDisplayed()

        // 3) On StockManagementScreen, both add_product_fab and global_sell_fab coexist; global_sell_fab opens Vender & hides itself
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_stock").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_product_fab").assertIsDisplayed()
        composeRule.onNodeWithTag("global_sell_fab").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_products_lazy_column").assertExists()
        composeRule.onNodeWithTag("global_sell_fab").assertDoesNotExist()

        // 4) Settings: My Name editor + Start screen selector (CATALOG) + Logout confirmation dialog
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("my_name_input"))
        composeRule.onNodeWithTag("my_name_input").performTextReplacement("Carla Actualizada")
        composeRule.onNodeWithTag("save_my_name_button").performClick()
        composeRule.waitForIdle()
        assertEquals("Carla Actualizada", vm.sessionUser.value?.displayName)

        composeRule.runOnUiThread { vm.clearFeedback() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("team_quota_summary_text"))
        composeRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("start_screen_settings_card"))
        composeRule.onNodeWithTag("start_screen_chip_catalog").performClick()
        composeRule.waitForIdle()
        assertEquals(com.example.data.model.StartScreenOption.CATALOG, vm.startScreenOption.value)

        // Go back -> Drawer -> Cerrar sesión triggers confirmation dialog before logging out
        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_logout_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("logout_confirm_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("confirm_logout_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_signin_button").assertExists()

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun fase6_clientReactivationSellerScopeAndExpensesCashUiFlow() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // 1) OWNER adds a store-level client, then SELLER Diego creates his own client -> opens Reactivar clientes, sees ONLY seller client in NEVER, CANNOT see Gastos y caja
        var ownerClientId = ""
        var diegoClientId = ""
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
            ownerClientId = vm.saveClientAndReturnId(null, "Cliente Dueño", "+5491140001111", "")!!
            vm.enterPrototypeRole(KazitaRole.SELLER, modaId, "mem_diego")
            diegoClientId = vm.saveClientAndReturnId(null, "Romina Diego", "+5491166669988", "")!!
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_expenses_cash").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_tab_reactivation").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("client_reactivation_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("reactivation_seller_scope_hint").assertIsDisplayed()
        composeRule.onNodeWithTag("reactivation_range_never").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("client_reactivation_screen")
            .performScrollToNode(hasTestTag("reactivation_card_$diegoClientId"))
        composeRule.onNodeWithTag("reactivation_card_$diegoClientId").assertIsDisplayed()
        composeRule.onNodeWithTag("reactivation_whatsapp_$diegoClientId").assertExists()
        composeRule.onNodeWithTag("reactivation_card_$ownerClientId").assertDoesNotExist()

        // 2) OWNER Carla enters Moda Sur -> sees both, marks diegoClientId contacted & verifies card disappears, then exercises Gastos y caja
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_reactivation").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("client_reactivation_screen")
            .performScrollToNode(hasTestTag("reactivation_recalculate_button"))
        composeRule.onNodeWithTag("reactivation_recalculate_button").assertIsDisplayed()
        composeRule.onNodeWithTag("reactivation_range_never").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("client_reactivation_screen")
            .performScrollToNode(hasTestTag("reactivation_mark_contacted_$diegoClientId"))
        composeRule.onNodeWithTag("reactivation_mark_contacted_$diegoClientId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reactivation_card_$diegoClientId").assertDoesNotExist()
        composeRule.onNodeWithTag("reactivation_card_$ownerClientId").assertExists()

        // 3) Owner opens Gastos y caja -> adds an expense, then switches to Caja -> opens, adds inflow, closes
        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_expenses_cash").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("expenses_cash_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("expenses_add_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expense_amount_input").performTextReplacement("4500")
        composeRule.onNodeWithTag("expense_note_input").performScrollTo().performTextInput("Internet local")
        composeRule.onNodeWithTag("save_expense_confirm_button").performClick()
        composeRule.waitForIdle()

        val savedExp = vm.activeStoreExpenses.value.first { it.note == "Internet local" }
        composeRule.runOnUiThread { vm.clearFeedback() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expense_card_${savedExp.id}").assertIsDisplayed()

        composeRule.onNodeWithTag("expenses_cash_tab_cash").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cashbox_closed_card").assertIsDisplayed()
        composeRule.onNodeWithTag("cashbox_open_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cashbox_opening_input").performTextReplacement("10000")
        composeRule.onNodeWithTag("cashbox_confirm_open_button").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread { vm.clearFeedback() }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("cashbox_open_card").assertIsDisplayed()
        composeRule.onNodeWithTag("cashbox_expected_amount").assertIsDisplayed()
        composeRule.onNodeWithTag("expenses_cash_screen")
            .performScrollToNode(hasTestTag("cashbox_close_button"))
        composeRule.onNodeWithTag("cashbox_add_inflow_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cashbox_movement_amount_input").performTextReplacement("2000")
        composeRule.onNodeWithTag("cashbox_movement_note_input").performScrollTo().performTextInput("Cambio turno")
        composeRule.onNodeWithTag("cashbox_movement_confirm_button").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread { vm.clearFeedback() }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("expenses_cash_screen")
            .performScrollToNode(hasTestTag("cashbox_close_button"))
        composeRule.onNodeWithTag("cashbox_close_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cashbox_close_difference_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("cashbox_confirm_close_button").performClick()
        composeRule.waitForIdle()

        val closedCs = vm.activeStoreCashSessions.value.first { !it.isOpen }
        composeRule.onNodeWithTag("expenses_cash_screen")
            .performScrollToNode(hasTestTag("closed_cash_session_${closedCs.id}"))
        composeRule.onNodeWithTag("closed_cash_session_${closedCs.id}").assertIsDisplayed()

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun entrega_darkThemeMaxFontScaleAndDailyClosingCharts() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
            vm.setThemeMode(ThemeMode.DARK)
            vm.setFontScaleLevel(FontScaleLevel.ULTRA_GRANDE)
            vm.saveExpense(
                existingId = null,
                amount = 3200.0,
                category = ExpenseCategory.SERVICIOS,
                paymentMethod = SalePaymentMethod.EFECTIVO,
                expenseDateMs = System.currentTimeMillis(),
                note = "Luz cierre test"
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_daily_closing").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("closing_period_today").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_closing_screen")
            .performScrollToNode(hasTestTag("closing_kpi_expenses"))
        composeRule.onNodeWithTag("closing_kpi_expenses").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_closing_screen")
            .performScrollToNode(hasTestTag("closing_comparison_card"))
        composeRule.onNodeWithTag("closing_comparison_card").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_closing_screen")
            .performScrollToNode(hasTestTag("closing_chart_card"))
        composeRule.onNodeWithTag("closing_chart_card").assertIsDisplayed()
        composeRule.onNodeWithTag("closing_bar_chart_canvas").assertExists()
        composeRule.onNodeWithTag("daily_closing_screen")
            .performScrollToNode(hasTestTag("closing_expenses_category_card"))
        composeRule.onNodeWithTag("closing_expenses_category_card").assertIsDisplayed()

        // Privacy rule: hidden values omit sensitive cards cleanly and NEVER render "••••" dots
        composeRule.runOnUiThread { vm.setSensitiveValuesHidden(true) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("closing_kpi_expenses").assertDoesNotExist()
        composeRule.onNodeWithTag("closing_net_profit_card").assertDoesNotExist()
        composeRule.onNodeWithTag("closing_expenses_category_card").assertDoesNotExist()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())

        composeRule.runOnUiThread {
            vm.setSensitiveValuesHidden(false)
            vm.setThemeMode(ThemeMode.LIGHT)
            vm.setFontScaleLevel(FontScaleLevel.NORMAL)
            vm.resetPrototypeSampleData()
        }
    }

    @Test
    fun bulkImport_stockMenuRoleGateAndPreviewDialogUiFlow() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // 1) SELLER on Stock cannot see overflow menu (⋮)
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SELLER, modaId, "mem_diego")
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_stock").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stock_overflow_menu_button").assertDoesNotExist()
        composeRule.onNodeWithTag("empty_products_import_button").assertDoesNotExist()

        // 2) OWNER on Stock sees overflow menu -> opens Import dialog -> loads CSV -> sees preview -> imports -> sees summary & catalog update CTA
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_stock").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("stock_overflow_menu_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stock_menu_download_template").assertIsDisplayed()
        composeRule.onNodeWithTag("stock_menu_import_products").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("product_bulk_import_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("import_pick_file_button").assertIsDisplayed()
        composeRule.onNodeWithTag("import_download_template_button").assertIsDisplayed()

        val sampleCsv = "Nombre;Categoría;Precio de venta;Costo;Stock\n" +
            "Buzo UI Importado;Indumentaria;29.000;14.000;5\n"
        composeRule.runOnUiThread {
            assertTrue(vm.loadProductImportFromBytes(sampleCsv.toByteArray(Charsets.UTF_8), "ui_test.csv"))
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("import_preview_row_2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("import_execute_button").assertIsEnabled().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("import_completed_summary").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("import_unpublished_catalog_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("import_update_catalog_button").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("import_done_button").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun superuserPro_alertsSnoozeFiltersHealthPrivacyBulkAndWizardUiFlow() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val modaId = KazitaSampleData.MODA_SUR_STORE_ID

        // 1) Make Moda Sur expire in 2 days so Alertas tab definitely has an actionable alert, then enter Superuser
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
            vm.setStoreExpirationMs(modaId, System.currentTimeMillis() + 2L * 86_400_000L)
        }
        composeRule.waitForIdle()

        // Default landing tab is Alertas with live count badge and actionable card
        composeRule.onNodeWithTag("superuser_alerts_lazy_column").assertIsDisplayed()
        composeRule.onNodeWithTag("superuser_tab_badge_alerts", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("superuser_alert_card_alert_exp3_$modaId").assertIsDisplayed()

        // Snooze alert by 3 days -> disappears immediately from Centro de alertas
        composeRule.onNodeWithTag("superuser_alerts_lazy_column")
            .performScrollToNode(hasTestTag("alert_snooze_alert_exp3_$modaId"))
        composeRule.onNodeWithTag("alert_snooze_alert_exp3_$modaId")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("alert_snooze_3d_alert_exp3_$modaId").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_alert_card_alert_exp3_$modaId").assertDoesNotExist()

        // 2) Switch to Tiendas tab -> verify search, 9 filter chips, 4 sort chips
        composeRule.onNodeWithTag("superuser_tab_stores").performClick()
        composeRule.waitForIdle()
        listOf(
            "filter_chip_all",
            "filter_chip_active",
            "filter_chip_expiring",
            "filter_chip_expired",
            "filter_chip_blocked",
            "filter_chip_archived",
            "filter_chip_quota_full",
            "filter_chip_inactive",
            "filter_chip_old_version",
            "su_sort_name",
            "su_sort_expiration",
            "su_sort_activity",
            "su_sort_created_at"
        ).forEach { tag ->
            composeRule.onNodeWithTag("superuser_stores_lazy_column").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsDisplayed()
        }

        // Search filters down to Moda Sur
        composeRule.onNodeWithTag("superuser_stores_lazy_column").performScrollToNode(hasTestTag("su_stores_search_input"))
        composeRule.onNodeWithTag("su_stores_search_input").performTextInput("Moda Sur")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_stores_lazy_column").performScrollToNode(hasTestTag("store_health_notes_btn_$modaId"))
        composeRule.onNodeWithTag("store_health_notes_btn_$modaId")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        // 3) StoreHealthAndNotesDialog: monetary total is hidden by default with ZERO "••••" placeholder dots
        composeRule.onNodeWithTag("store_health_notes_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("health_traffic_light_badge").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("health_sales_7d_amount").assertDoesNotExist()

        // Turn ON "Mostrar montos" if stats exist (seed sample stats locally first to assert toggle behavior)
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, modaId)
            val p = vm.activeStoreProducts.value.first { it.stock > 0 }
            vm.completeSale(listOf(com.example.data.model.CartLineItem(p, 1)), com.example.data.model.GENERAL_POOL_SELLER_ID, SalePaymentMethod.EFECTIVO)
            vm.enterPrototypeRole(KazitaRole.SUPERUSER)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_tab_stores").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("superuser_stores_lazy_column").performScrollToNode(hasTestTag("store_health_notes_btn_$modaId"))
        composeRule.onNodeWithTag("store_health_notes_btn_$modaId")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("health_sales_7d_count").assertIsDisplayed()
        composeRule.onNodeWithTag("health_sales_7d_amount").assertDoesNotExist()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("health_show_amounts_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("health_sales_7d_amount").assertIsDisplayed()
        composeRule.onNodeWithTag("health_show_amounts_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("health_sales_7d_amount").assertDoesNotExist()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("store_note_contact_phone_input").performScrollTo().performTextInput("+5491155551234")
        composeRule.onNodeWithTag("store_note_save_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cerrar").performClick()
        composeRule.waitForIdle()

        // 4) Long-press store card to enter multi-select -> renew 1 store via bulk confirmation dialog
        composeRule.onNodeWithTag("superuser_stores_lazy_column").performScrollToNode(hasTestTag("store_quota_card_header_$modaId"))
        composeRule.onNodeWithTag("store_quota_card_header_$modaId").performScrollTo().performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("su_bulk_action_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("su_bulk_btn_renew").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("su_bulk_confirm_count_text").assertIsDisplayed()
        composeRule.onNodeWithTag("su_bulk_confirm_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bulk_result_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Entendido").performClick()
        composeRule.waitForIdle()

        // 5) Open editable templates, plans, and guided create wizard
        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("su_open_templates_button"))
        composeRule.onNodeWithTag("su_open_templates_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("editable_templates_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("template_live_preview").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Cancelar").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("su_open_plans_button"))
        composeRule.onNodeWithTag("su_open_plans_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("editable_plans_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Cancelar").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("superuser_stores_lazy_column")
            .performScrollToNode(hasTestTag("open_create_store_button"))
        composeRule.onNodeWithTag("open_create_store_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guided_create_store_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_store_name_input").performScrollTo().performTextInput("Tienda Wizard UI")
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wizard_owner_name_input").performScrollTo().performTextInput("Lucía")
        composeRule.onNodeWithTag("wizard_owner_email_input").performScrollTo().performTextInput("lucia.wizard@gmail.com")
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wizard_confirm_create_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wizard_send_welcome_wa_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Cerrar").performClick()
        composeRule.waitForIdle()

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun gettingStartedChecklist_addSellerStepScrollsToTeamAndOpensSellerDialog_andRespectsQuotaAndOtherSteps() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
            vm.activeStoreMembers.value
                .filter { it.role == com.example.data.model.StoreMemberRole.SELLER }
                .forEach { vm.removeStoreMember(it.id) }
        }
        composeRule.waitForIdle()

        // 1) Tapping ADD_SELLER in Primeros pasos opens Settings scrolled to Equipo y cupos and opens Nuevo Integrante (Vendedor)
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("getting_started_step_add_seller"))
        composeRule.onNodeWithTag("getting_started_step_add_seller")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("team_quota_summary_text").assertIsDisplayed()
        composeRule.onNodeWithTag("save_member_dialog_button").assertIsDisplayed()
        composeRule.onNodeWithTag("member_role_chip_seller").assertIsSelected()

        // Cancel dialog and navigate back to Dashboard
        composeRule.onNodeWithText("Cancelar").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()

        // 2) Tapping SAVE_PHONE still opens Settings at the top without opening the seller dialog
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("getting_started_step_save_phone"))
        composeRule.onNodeWithTag("getting_started_step_save_phone")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("theme_light_chip").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("save_member_dialog_button").fetchSemanticsNodes().size)

        // Return to Dashboard and exhaust seller quota (maxSellers = currentSellers = 0)
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
            vm.adjustStoreQuotas(
                KazitaSampleData.MODA_SUR_STORE_ID,
                deltaOwners = -10,
                deltaAdmins = -10,
                deltaSellers = -10
            )
        }
        composeRule.waitForIdle()

        // 3) When seller quota is full, tapping ADD_SELLER scrolls to Equipo y cupos showing the quota warning without opening the dialog
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("getting_started_step_add_seller"))
        composeRule.onNodeWithTag("getting_started_step_add_seller")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("team_quota_summary_text").assertIsDisplayed()
        composeRule.onNodeWithTag("team_quota_full_message").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("save_member_dialog_button").fetchSemanticsNodes().size)

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1200dp-h900dp-land")
class KazitaResponsiveWideUiTest {

    @get:Rule(order = 0)
    val resetSandboxRule = object : ExternalResource() {
        override fun before() {
            val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
            val store = KazitaLocalSandboxStore(ctx)
            store.saveThemeMode(ThemeMode.LIGHT)
            store.saveFontScale(FontScaleLevel.NORMAL)
            store.saveSensitiveValuesHidden(false)
            store.resetToSampleData()
            runBlocking { KazitaUserPreferencesDataStore(ctx).clearAllForTesting() }
        }

        override fun after() {
            val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
            val store = KazitaLocalSandboxStore(ctx)
            store.saveThemeMode(ThemeMode.LIGHT)
            store.saveFontScale(FontScaleLevel.NORMAL)
            store.saveSensitiveValuesHidden(false)
            store.resetToSampleData()
            runBlocking { KazitaUserPreferencesDataStore(ctx).clearAllForTesting() }
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun expandedWide1200dp_permanentDrawerCounterSaleAndSplitClientsWorkTogether() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
            vm.setKeepDrawerVisible(true)
        }
        composeRule.waitForIdle()

        // Permanent drawer stays visible on 1200dp wide layout when keepDrawerVisible is active
        composeRule.onNodeWithTag("permanent_navigation_drawer").assertIsDisplayed()

        // Vender shows counter split layout (product list + right live cart pane)
        composeRule.onNodeWithTag("nav_tab_new_sale").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_counter_mode_row").assertIsDisplayed()
        composeRule.onNodeWithTag("sale_counter_mode_pane").assertIsDisplayed()

        // Clientes shows list-detail split layout side-by-side
        composeRule.onNodeWithTag("nav_tab_clients").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("clients_split_container").assertIsDisplayed()
        composeRule.onNodeWithTag("clients_split_detail_pane").assertIsDisplayed()

        composeRule.runOnUiThread {
            vm.setKeepDrawerVisible(false)
            vm.resetPrototypeSampleData()
        }
    }

    @Test
    fun whatsappOrder_pasteButtonsAndReviewDialogResolveOverstockAndTransferToSale() {
        composeRule.waitForIdle()
        val ctx = composeRule.activity
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, KazitaSampleData.MODA_SUR_STORE_ID)
        }
        composeRule.waitForIdle()

        val firstStockProd = vm.activeStoreProducts.value.first { it.active && it.stock in 1..20 }
        val overQty = firstStockProd.stock + 2
        val waMessage = """
            ¡Hola Equipo! Soy Mariana López 😊 Te escribo desde el catálogo para pedir:

            • $overQty × ${firstStockProd.name} — $150000
            • 1 × Artículo Desconocido ZZZ

            Tel: +5491155551122
            *Total estimado: $150000*
        """.trimIndent()

        // 1) Verify Encargos has "Pegar pedido"
        composeRule.onNodeWithTag("nav_tab_pre_orders").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("preorders_paste_whatsapp_order_button").assertIsDisplayed()

        // 2) Navigate to Vender, put message on clipboard, and tap "Pegar pedido"
        composeRule.onNodeWithTag("nav_tab_new_sale").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_paste_whatsapp_order_button").assertIsDisplayed()

        composeRule.runOnUiThread {
            val cm = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.setPrimaryClip(android.content.ClipData.newPlainText("pedido", waMessage))
        }
        composeRule.onNodeWithTag("sale_paste_whatsapp_order_button").performClick()
        composeRule.waitForIdle()

        // Overstock conflict blocks "Crear venta" until resolved
        composeRule.onNodeWithTag("whatsapp_overstock_txt_0").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("whatsapp_review_create_sale_button").assertIsNotEnabled()

        // Adjust stock to available & remove unrecognized line
        composeRule.onNodeWithTag("whatsapp_adjust_stock_txt_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("whatsapp_remove_unrecognized_txt_1").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("whatsapp_review_create_sale_button").assertIsEnabled()
        composeRule.onNodeWithTag("whatsapp_review_create_sale_button").performClick()
        composeRule.waitForIdle()

        // Transferred into Vender with active cart in counter mode
        composeRule.onNodeWithTag("sale_counter_mode_pane").assertIsDisplayed()
        composeRule.onNodeWithTag("confirm_sale_button").performScrollTo().assertIsDisplayed().assertIsEnabled()

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun promotionsAndCombos_ownerManagesAndVenderAutoAppliesAndSellerViewOnly() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val storeId = KazitaSampleData.SUPERUSER_STORE_ID

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, storeId)
        }
        composeRule.waitForIdle()

        val prods = vm.activeStoreProducts.value.filter { it.active && it.visible && it.stock >= 2 }
        val p1 = prods[0]
        val p2 = prods[1]
        composeRule.runOnUiThread {
            vm.savePromotion(
                com.example.data.model.KazitaPromotion(
                    id = "",
                    storeId = storeId,
                    name = "Combo Test UI",
                    typeRaw = com.example.data.model.PromotionType.COMBO.name,
                    comboItems = listOf(
                        com.example.data.model.PromotionComboItem(p1.id, 1, p1.name),
                        com.example.data.model.PromotionComboItem(p2.id, 1, p2.name)
                    ),
                    fixedPrice = 1000.0,
                    active = true
                ),
                isNew = true
            )
            vm.savePromotion(
                com.example.data.model.KazitaPromotion(
                    id = "",
                    storeId = storeId,
                    name = "2x1 UI Test",
                    typeRaw = com.example.data.model.PromotionType.BUY_X_PAY_Y.name,
                    scopeRaw = com.example.data.model.PromotionScope.PRODUCTS.name,
                    productIds = listOf(p1.id),
                    buyQuantity = 2,
                    payQuantity = 1,
                    active = true
                ),
                isNew = true
            )
        }
        composeRule.waitForIdle()

        // 1) Owner opens Promociones screen -> sees create button and both promo cards
        composeRule.onNodeWithTag("nav_tab_promotions").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("promotions_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("create_promotion_button").assertIsDisplayed()
        composeRule.onNodeWithText("Combo Test UI").assertIsDisplayed()
        composeRule.onNodeWithText("2x1 UI Test").assertIsDisplayed()

        // 2) Navigate to Vender -> Combos tab shows combo card; adding 1 unit of p1 triggers upsell hint
        composeRule.onNodeWithTag("nav_tab_new_sale").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_products_lazy_column")
            .performScrollToNode(hasTestTag("sale_category_combos"))
        composeRule.onNodeWithTag("sale_category_combos").assertIsDisplayed()

        composeRule.onNodeWithTag("sale_products_lazy_column")
            .performScrollToNode(hasTestTag("sale_product_card_${p1.id}"))
        composeRule.onNodeWithTag("sale_product_card_${p1.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sale_promo_upsell_banner").performScrollTo().assertIsDisplayed()

        // 3) Seller sees Promociones in read-only mode (no create button)
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SELLER, storeId)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_promotions").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("promotions_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("create_promotion_button").assertDoesNotExist()

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }

    @Test
    fun returnsAndCommissions_uiFlowsAndSellerPrivacyWorkEndToEnd() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]
        val storeId = KazitaSampleData.MODA_SUR_STORE_ID

        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.OWNER, storeId)
        }
        composeRule.waitForIdle()

        val prod = vm.activeStoreProducts.value.first { it.active && it.visible && it.stock >= 3 }
        val seller = vm.activeStoreMembers.value.first { it.role == com.example.data.model.StoreMemberRole.SELLER }

        composeRule.runOnUiThread {
            vm.completeSale(
                cartLines = listOf(com.example.data.model.CartLineItem(prod, 2)),
                sellerId = seller.id,
                paymentMethod = com.example.data.model.SalePaymentMethod.EFECTIVO
            )
        }
        composeRule.waitForIdle()
        val createdSale = vm.lastCompletedSale.value!!
        composeRule.runOnUiThread { vm.clearLastCompletedSale() }
        composeRule.waitForIdle()

        // 1) Owner opens Dashboard -> recent sales overflow -> Devolver o cambiar -> confirm return -> receipt share dialog shows
        composeRule.onNodeWithTag("nav_tab_dashboard").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_lazy_column")
            .performScrollToNode(hasTestTag("sale_menu_${createdSale.id}"))
        composeRule.onNodeWithTag("sale_menu_${createdSale.id}")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("return_sale_btn_${createdSale.id}")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("sale_return_plus_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_sale_return_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("return_receipt_share_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("return_receipt_share_wa_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("return_receipt_share_pdf_btn").assertIsDisplayed()
        composeRule.onNodeWithText("Cerrar").performClick()
        composeRule.waitForIdle()

        // 2) Owner opens Comisiones -> settles payout -> payout card appears with share buttons
        composeRule.onNodeWithTag("nav_tab_commissions").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("commissions_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("commissions_seller_chip_${com.example.data.model.normalizeGoogleEmail(seller.email)}")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("commissions_screen")
            .performScrollToNode(hasTestTag("register_commission_payout_btn"))
        composeRule.onNodeWithTag("register_commission_payout_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("commissions_confirm_payout_button").performClick()
        composeRule.waitForIdle()
        val payout = vm.activeStoreCommissionPayouts.value.first()
        composeRule.onNodeWithTag("commissions_screen")
            .performScrollToNode(hasTestTag("commission_payout_card_${payout.id}"))
        composeRule.onNodeWithTag("commission_payout_card_${payout.id}").assertIsDisplayed()

        // 3) Toggle seller hideProfitInUi = true -> Seller opens Mis comisiones -> hidden notice shown and ZERO "••••"
        val sellerMember = vm.activeStoreMembers.value.first { it.role == com.example.data.model.StoreMemberRole.SELLER }
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(KazitaRole.SELLER, storeId)
            vm.updateOwnMemberProfile(
                newPhone = sellerMember.whatsappPhone,
                showContactInCatalog = sellerMember.showContactInCatalog,
                hideProfitInUi = true
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_commissions").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("commissions_seller_hidden_card").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().size)

        composeRule.runOnUiThread { vm.resetPrototypeSampleData() }
    }
}


