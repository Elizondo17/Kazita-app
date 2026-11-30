package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
    fun mainActivity_rendersAuthScreenAndEntersAllScreensWithoutCrash() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_signin_button").assertExists()
        composeRule.onNodeWithTag("role_superuser_button").performScrollTo().assertIsDisplayed()

        // Enter Superuser Master Panel
        composeRule.onNodeWithTag("role_superuser_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Gestión de Plataforma").assertExists()

        // Enter Superuser's own store (Kazita Central)
        composeRule.onNodeWithTag("go_to_own_store_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_stock").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_new_sale").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_catalog").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_pre_orders").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_logout_button").performClick()
        composeRule.waitForIdle()

        // Verify Auth screen reappears and Seller mode enters cleanly
        composeRule.onNodeWithTag("role_seller_mem_sofia").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("seller_profit_metric").assertExists()
    }
}
