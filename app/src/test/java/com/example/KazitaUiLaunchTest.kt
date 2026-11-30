package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.KazitaViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KazitaUiLaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_authScreenShowsOnlyGoogleSignInAndThemeToggleWithoutSuperuser() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_signin_button").assertExists()
        composeRule.onNodeWithTag("auth_theme_toggle_button").assertExists()

        // Ensure Superuser / prototype role controls are completely absent from AuthScreen
        composeRule.onNodeWithTag("role_superuser_button").assertDoesNotExist()
        composeRule.onNodeWithTag("role_owner_button").assertDoesNotExist()
        composeRule.onNodeWithText("Entrar como Super Usuario").assertDoesNotExist()
        composeRule.onNodeWithText("Selector de Rol (Prototipo)").assertDoesNotExist()

        // Toggle Dark/Light mode on AuthScreen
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
    fun loggedInScreens_eyeToggleLivesInsideSettingsAndThemeSwitchesCleanly() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[KazitaViewModel::class.java]

        // Enter Seller role cleanly after sign-in derivation
        composeRule.runOnUiThread {
            vm.enterPrototypeRole(
                role = KazitaRole.SELLER,
                storeId = KazitaSampleData.SUPERUSER_STORE_ID,
                memberId = "mem_sofia"
            )
        }
        composeRule.waitForIdle()

        // Eye toggle must NOT appear in header or dashboard
        composeRule.onNodeWithTag("counter_eye_toggle_button").assertDoesNotExist()
        composeRule.onNodeWithTag("dashboard_eye_pin_button").assertDoesNotExist()
        composeRule.onNodeWithTag("seller_profit_metric").assertExists()

        // Navigate tabs cleanly
        composeRule.onNodeWithTag("nav_tab_stock").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_new_sale").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_catalog").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_pre_orders").performClick()
        composeRule.waitForIdle()

        // Open Settings -> verify Eye + PIN and Light/Dark chips are present
        composeRule.onNodeWithTag("header_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_eye_pin_button").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_dark_chip").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(ThemeMode.DARK, vm.themeMode.value)
        composeRule.onNodeWithTag("theme_light_chip").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(ThemeMode.LIGHT, vm.themeMode.value)

        // Tap eye in Settings -> enter PIN 1234 -> profits unlocked
        assertFalse(vm.isProfitUnlocked.value)
        composeRule.onNodeWithTag("settings_eye_pin_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pin_key_1").performClick()
        composeRule.onNodeWithTag("pin_key_2").performClick()
        composeRule.onNodeWithTag("pin_key_3").performClick()
        composeRule.onNodeWithTag("pin_key_4").performClick()
        composeRule.waitForIdle()
        assertTrue(vm.isProfitUnlocked.value)
    }
}
