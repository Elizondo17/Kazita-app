package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.repository.KazitaLocalSandboxStore
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.KazitaViewModel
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
            val store = KazitaLocalSandboxStore(ApplicationProvider.getApplicationContext())
            store.saveThemeMode(ThemeMode.LIGHT)
            store.saveSensitiveValuesHidden(false)
            store.resetToSampleData()
        }

        override fun after() {
            val store = KazitaLocalSandboxStore(ApplicationProvider.getApplicationContext())
            store.saveThemeMode(ThemeMode.LIGHT)
            store.saveSensitiveValuesHidden(false)
            store.resetToSampleData()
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

        // Values are visible by default and no eye toggle or dots exist
        assertFalse(vm.isSensitiveValuesHidden.value)
        composeRule.onNodeWithTag("counter_eye_toggle_button").assertDoesNotExist()
        composeRule.onNodeWithTag("dashboard_eye_pin_button").assertDoesNotExist()
        composeRule.onNodeWithTag("seller_profit_metric").assertExists()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())

        // Drawer is closed by default and opens via header_menu_button; Seller sees Mi Perfil y Preferencias, NOT Ajustes de Tienda
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_store_name").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_user_role").assertIsDisplayed()
        composeRule.onNodeWithText("Mi Perfil y Preferencias").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ajustes de Tienda").assertDoesNotExist()
        composeRule.onNodeWithTag("drawer_superuser_button").assertDoesNotExist()

        // Navigate to Seller preferences inside Settings
        composeRule.onNodeWithTag("nav_tab_settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_share_kazita_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_eye_pin_button").assertDoesNotExist()
        composeRule.onNodeWithTag("store_audit_logs_toggle").assertDoesNotExist()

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

        // Open drawer and navigate to Dashboard -> NO dots and NO profit label, stock counts still shown
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_dashboard").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("••••", substring = true).fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("seller_profit_metric").assertDoesNotExist()
        composeRule.onNodeWithText("Mi Ganancia ($)").assertDoesNotExist()

        // Open drawer and navigate to Stock -> NO dots, NO unitCost/profit pills for seller, exact stock quantity ALWAYS shown
        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_stock").performClick()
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

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_catalog").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("publish_catalog_button").assertExists()
        composeRule.onNodeWithTag("share_catalog_native_button").assertExists()
        composeRule.onNodeWithTag("share_catalog_pdf_button").assertExists()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_pre_orders").performClick()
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
        composeRule.onNodeWithText("Tu plan venció, contacta al soporte").assertIsDisplayed()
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

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_catalog").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("publish_catalog_button").assertDoesNotExist()
        composeRule.onNodeWithTag("share_catalog_native_button").assertExists()
        composeRule.onNodeWithTag("share_catalog_pdf_button").assertExists()
        composeRule.onNodeWithTag("share_catalog_whatsapp_button").assertExists()

        composeRule.onNodeWithTag("header_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_pre_orders").performClick()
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
}
