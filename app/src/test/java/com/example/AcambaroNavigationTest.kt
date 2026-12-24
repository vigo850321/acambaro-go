package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.ui.navigation.AcambaroNavHost
import com.example.ui.theme.AcambaroGoTheme
import com.example.viewmodel.AcambaroViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AcambaroNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun onboardingToLoginToRoleToHome_andOrderFlowShowsDynamicPinAndClearsCart() {
        val pins = listOf("4123", "5123", "6789")
        var idx = 0
        val vm = AcambaroViewModel(pinGenerator = { pins[idx++ % pins.size] })

        composeTestRule.setContent {
            AcambaroGoTheme {
                AcambaroNavHost(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        // Skip onboarding -> Login
        composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeTestRule.waitForIdle()

        // Continue with Google -> Role Selector
        composeTestRule.onNodeWithTag("google_sign_in_button").performClick()
        composeTestRule.waitForIdle()

        // Enter default role (Cliente) -> Home
        composeTestRule.onNodeWithTag("role_card_cliente").performClick()
        composeTestRule.waitForIdle()

        // Open Cart -> Checkout -> Confirm Order
        composeTestRule.onNodeWithTag("home_cart_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cart_checkout_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("checkout_confirm_button").performClick()
        composeTestRule.waitForIdle()

        // Verify cart cleared and dynamic delivery PIN card displayed
        assertEquals(0, vm.uiState.value.cartItemCount)
        assertEquals("6789", vm.uiState.value.activeTracking.deliveryPin)
        composeTestRule.onNodeWithTag("tracking_delivery_pin_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tracking_delivery_pin_value").assertIsDisplayed()
    }
}
