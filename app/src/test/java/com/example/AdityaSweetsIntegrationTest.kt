package com.example

import android.content.Context
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.LocalPreferencesStore
import com.example.domain.AppLanguage
import com.example.domain.CartItem
import com.example.domain.DeliveryMode
import com.example.domain.OrderStatus
import com.example.domain.PricingUnit
import com.example.domain.ProductCatalogue
import com.example.ui.ShopViewModel
import com.example.ui.components.WeightAndPriceCalculatorSheet
import com.example.ui.theme.AdityaSweetsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdityaSweetsIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun localCartSerialization_preservesExactPaiseAndWeights() {
        val original = listOf(
            CartItem(
                key = "kaju_katli_g_333",
                productId = "kaju_katli",
                nameEn = "Kaju Katli",
                nameHi = "काजू कतली",
                pricingUnit = PricingUnit.PER_KG,
                unitPricePaise = 98000L,
                quantityOrGrams = 333,
                imageKey = "sweets_kaju"
            ),
            CartItem(
                key = "rasmalai_pc",
                productId = "rasmalai",
                nameEn = "Rasmalai",
                nameHi = "रसमलाई",
                pricingUnit = PricingUnit.PER_PIECE,
                unitPricePaise = 4000L,
                quantityOrGrams = 5,
                imageKey = "sweets_syrup"
            )
        )
        val encoded = LocalPreferencesStore.encodeCart(original)
        val decoded = LocalPreferencesStore.decodeCart(encoded)
        assertEquals(2, decoded.size)
        assertEquals(32634L, decoded[0].lineTotalPaise)
        assertEquals(20000L, decoded[1].lineTotalPaise)
    }

    @Test
    fun viewModel_endToEndCartAndGuestOrderWorkflow() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LocalPreferencesStore(context)
        val vm = ShopViewModel(appContext = context, prefs = prefs, repository = null, auth = null)

        val kajuKatli = ProductCatalogue.defaultProducts.first { it.id == "kaju_katli" }
        val samosa = ProductCatalogue.defaultProducts.first { it.id == "samosa" }

        vm.addToCart(kajuKatli, 250) // ₹245
        vm.addToCart(samosa, 4) // ₹80
        assertEquals(32500L, vm.uiState.value.cartTotals.grandTotalPaise)

        vm.setDeliveryMode(DeliveryMode.DELIVERY)
        vm.updateCustomerName("Rohan Verma")
        vm.updateCustomerPhone("9876543210")
        vm.updateDeliveryAddress("18 Nehru Nagar, Near Park")
        vm.updateSpecialInstructions("Fresh warm samosas please")
        vm.placeOrder(launchWhatsAppAfter = true, launchUpiAfter = false)

        val deadline = System.currentTimeMillis() + 3000L
        while (vm.uiState.value.lastGeneratedOrder == null && System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper()
            Thread.sleep(25)
        }
        ShadowLooper.idleMainLooper()

        val state = vm.uiState.value
        val order = state.lastGeneratedOrder
        assertNotNull("Expected order to be created", order)
        assertEquals(OrderStatus.PENDING, order!!.statusEnum)
        assertFalse(order.paymentVerified)
        assertTrue(order.orderNumber.startsWith("ASN-"))
        assertEquals(32500L, order.grandTotalPaise)
        assertTrue(state.cart.isEmpty())

        val waMsg = state.lastWhatsAppMessage.orEmpty()
        assertTrue(waMsg.contains("Kaju Katli"))
        assertTrue(waMsg.contains("₹245"))
        assertTrue(waMsg.contains("Garma Garam Samosa"))
        assertTrue(waMsg.contains("₹80"))
        assertTrue(waMsg.contains("₹325"))
        assertTrue(waMsg.contains("18 Nehru Nagar, Near Park"))
        assertTrue(waMsg.contains("Pending Verification"))

        vm.repeatOrder(order)
        assertEquals(2, vm.uiState.value.cart.size)
        assertEquals(32500L, vm.uiState.value.cartTotals.grandTotalPaise)
    }

    @Test
    fun weightCalculatorSheet_updatesPriceLiveForPresetsAndCustomWeight() {
        val kalakand = ProductCatalogue.defaultProducts.first { it.id == "kalakand" }
        var addedGrams = -1

        composeTestRule.setContent {
            AdityaSweetsTheme {
                WeightAndPriceCalculatorSheet(
                    product = kalakand,
                    language = AppLanguage.ENGLISH,
                    onDismiss = {},
                    onAddToCart = { addedGrams = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Default is 250g -> ₹130
        composeTestRule.onNodeWithTag("calculated_price_text").performScrollTo().assertTextEquals("₹130")

        // Tap 500g preset chip -> ₹260
        composeTestRule.onNodeWithTag("weight_chip_500").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calculated_price_text").performScrollTo().assertTextEquals("₹260")

        // Switch to Custom Weight and enter 750 -> ₹390
        composeTestRule.onNodeWithTag("weight_chip_custom").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("custom_weight_input").performScrollTo().performTextInput("750")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calculated_price_text").performScrollTo().assertTextEquals("₹390")

        composeTestRule.onNodeWithTag("sheet_add_to_cart_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(750, addedGrams)
    }

    @Test
    fun appName_matchesAdityaSweetsAndNamkeen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Aditya Sweets & Namkeen", context.getString(R.string.app_name))
    }
}
