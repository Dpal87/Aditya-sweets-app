package com.example

import com.example.domain.AppLanguage
import com.example.domain.CartCalculator
import com.example.domain.CartItem
import com.example.domain.DeliveryMode
import com.example.domain.OrderFormatter
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PaymentMethod
import com.example.domain.PricingUnit
import com.example.domain.ShopConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class CartAndOrderFormatterTest {

    private val sampleCart = listOf(
        CartItem(
            key = "kaju_katli_g_250",
            productId = "kaju_katli",
            nameEn = "Kaju Katli",
            nameHi = "काजू कतली",
            pricingUnit = PricingUnit.PER_KG,
            unitPricePaise = 98000L, // ₹980/kg
            quantityOrGrams = 250, // ₹245
            imageKey = "sweets_kaju"
        ),
        CartItem(
            key = "kalakand_g_500",
            productId = "kalakand",
            nameEn = "Kalakand",
            nameHi = "कलाकंद",
            pricingUnit = PricingUnit.PER_KG,
            unitPricePaise = 52000L, // ₹520/kg
            quantityOrGrams = 500, // ₹260
            imageKey = "hero_mithai"
        ),
        CartItem(
            key = "samosa_pc",
            productId = "samosa",
            nameEn = "Garma Garam Samosa",
            nameHi = "गरमा गरम समोसा",
            pricingUnit = PricingUnit.PER_PIECE,
            unitPricePaise = 2000L, // ₹20/pc
            quantityOrGrams = 4, // ₹80
            imageKey = "snacks_samosa"
        )
    )

    @Test
    fun cartTotals_emptyCartReturnsAllZero() {
        val totals = CartCalculator.calculateTotals(
            items = emptyList(),
            shopConfig = ShopConfig(packagingEnabled = true, packagingChargePaise = 2000L, deliveryChargePaise = 4000L),
            deliveryMode = DeliveryMode.DELIVERY
        )
        assertEquals(0, totals.itemCount)
        assertEquals(0L, totals.subtotalPaise)
        assertEquals(0L, totals.packagingChargePaise)
        assertEquals(0L, totals.deliveryChargePaise)
        assertEquals(0L, totals.grandTotalPaise)
    }

    @Test
    fun cartTotals_defaultShopConfigAddsZeroHiddenCharges() {
        val totals = CartCalculator.calculateTotals(sampleCart, ShopConfig(), DeliveryMode.DELIVERY)
        // 24500 + 26000 + 8000 = 58500 paise = ₹585
        assertEquals(3, totals.itemCount)
        assertEquals(58500L, totals.subtotalPaise)
        assertEquals(0L, totals.packagingChargePaise)
        assertEquals(0L, totals.deliveryChargePaise)
        assertEquals(58500L, totals.grandTotalPaise)
    }

    @Test
    fun cartTotals_appliesConfiguredPackagingAndDeliveryChargesProperly() {
        val config = ShopConfig(
            packagingEnabled = true,
            packagingChargePaise = 2000L, // ₹20
            deliveryEnabled = true,
            deliveryChargePaise = 4000L, // ₹40
            freeDeliveryAbovePaise = 100000L, // ₹1000
            loyaltyEnabled = true,
            loyaltyPointsPer100 = 2L
        )
        // Delivery: ₹585 + ₹20 + ₹40 = ₹645
        val deliveryTotals = CartCalculator.calculateTotals(sampleCart, config, DeliveryMode.DELIVERY)
        assertEquals(58500L, deliveryTotals.subtotalPaise)
        assertEquals(2000L, deliveryTotals.packagingChargePaise)
        assertEquals(4000L, deliveryTotals.deliveryChargePaise)
        assertEquals(64500L, deliveryTotals.grandTotalPaise)
        assertFalse(deliveryTotals.qualifiesForFreeDelivery)
        assertEquals(10L, deliveryTotals.estimatedLoyaltyPoints) // 5 complete ₹100 blocks × 2

        // Self-pickup: ₹585 + ₹20 + ₹0 = ₹605 (never charges delivery!)
        val pickupTotals = CartCalculator.calculateTotals(sampleCart, config, DeliveryMode.PICKUP)
        assertEquals(2000L, pickupTotals.packagingChargePaise)
        assertEquals(0L, pickupTotals.deliveryChargePaise)
        assertEquals(60500L, pickupTotals.grandTotalPaise)
    }

    @Test
    fun cartTotals_waivesDeliveryWhenFreeThresholdMet() {
        val config = ShopConfig(
            deliveryEnabled = true,
            deliveryChargePaise = 5000L,
            freeDeliveryAbovePaise = 50000L // Free above ₹500
        )
        val totals = CartCalculator.calculateTotals(sampleCart, config, DeliveryMode.DELIVERY)
        assertTrue(totals.qualifiesForFreeDelivery)
        assertEquals(0L, totals.deliveryChargePaise)
        assertEquals(58500L, totals.grandTotalPaise)
    }

    @Test
    fun checkoutValidation_enforcesRequiredFieldsByDeliveryMode() {
        val config = ShopConfig(deliveryEnabled = true)

        assertFalse(CartCalculator.validateCheckout(emptyList(), "Amit", "9876543210", DeliveryMode.PICKUP, "", config).isValid)
        assertFalse(CartCalculator.validateCheckout(sampleCart, "A", "9876543210", DeliveryMode.PICKUP, "", config).isValid)
        assertFalse(CartCalculator.validateCheckout(sampleCart, "Amit Verma", "12345", DeliveryMode.PICKUP, "", config).isValid)
        // Pickup works without address
        assertTrue(CartCalculator.validateCheckout(sampleCart, "Amit Verma", "+91 9876543210", DeliveryMode.PICKUP, "", config).isValid)
        // Delivery requires address
        assertFalse(CartCalculator.validateCheckout(sampleCart, "Amit Verma", "9876543210", DeliveryMode.DELIVERY, "", config).isValid)
        assertTrue(CartCalculator.validateCheckout(sampleCart, "Amit Verma", "9876543210", DeliveryMode.DELIVERY, "12 MG Road, Sector 5", config).isValid)
        // Paused delivery blocks delivery mode
        assertFalse(CartCalculator.validateCheckout(sampleCart, "Amit Verma", "9876543210", DeliveryMode.DELIVERY, "12 MG Road, Sector 5", ShopConfig(deliveryEnabled = false)).isValid)
    }

    @Test
    fun orderNumber_usesDeterministicFormat() {
        // 2026-12-25T10:00:00Z -> IST 20261225
        val orderNo = OrderFormatter.generateOrderNumber(timestampMillis = 1798192800000L, randomSuffix = "K7M2")
        assertEquals("ASN-20261225-K7M2", orderNo)
    }

    @Test
    fun whatsAppOrderMessage_englishIncludesAllRequiredDetailsAndPendingDisclaimer() {
        val config = ShopConfig(packagingEnabled = true, packagingChargePaise = 2000L, deliveryChargePaise = 4000L)
        val totals = CartCalculator.calculateTotals(sampleCart, config, DeliveryMode.DELIVERY)
        val message = OrderFormatter.buildWhatsAppOrderMessage(
            shopName = "Aditya Sweets & Namkeen",
            orderNumber = "ASN-20261225-TEST",
            customerName = "Rahul Sharma",
            customerPhone = "9876543210",
            items = sampleCart,
            totals = totals,
            deliveryMode = DeliveryMode.DELIVERY,
            deliveryAddress = "42 Civil Lines, Near Clock Tower",
            paymentMethod = PaymentMethod.UPI,
            specialInstructions = "Pack separately in gift box",
            language = AppLanguage.ENGLISH
        )

        assertTrue(message.contains("Aditya Sweets & Namkeen"))
        assertTrue(message.contains("ASN-20261225-TEST"))
        assertTrue(message.contains("Rahul Sharma"))
        assertTrue(message.contains("9876543210"))
        assertTrue(message.contains("Kaju Katli"))
        assertTrue(message.contains("250 g"))
        assertTrue(message.contains("₹245"))
        assertTrue(message.contains("Kalakand"))
        assertTrue(message.contains("500 g"))
        assertTrue(message.contains("₹260"))
        assertTrue(message.contains("Garma Garam Samosa"))
        assertTrue(message.contains("4 pcs"))
        assertTrue(message.contains("₹80"))
        assertTrue(message.contains("Subtotal: ₹585"))
        assertTrue(message.contains("Packaging Charge: ₹20"))
        assertTrue(message.contains("Delivery Charge: ₹40"))
        assertTrue(message.contains("Total Bill: ₹645"))
        assertTrue(message.contains("Home Delivery"))
        assertTrue(message.contains("42 Civil Lines, Near Clock Tower"))
        assertTrue(message.contains("UPI Payment"))
        assertTrue(message.contains("Pack separately in gift box"))
        // Must explicitly NOT falsely claim confirmation or payment verification
        assertTrue(message.contains("Pending Verification"))
        assertTrue(message.contains("pending shopkeeper review"))
    }

    @Test
    fun whatsAppOrderMessage_hindiFormatsProperlyWithoutPickupAddress() {
        val totals = CartCalculator.calculateTotals(sampleCart, ShopConfig(), DeliveryMode.PICKUP)
        val message = OrderFormatter.buildWhatsAppOrderMessage(
            shopName = "Aditya Sweets & Namkeen",
            orderNumber = "ASN-20261225-HI01",
            customerName = "प्रिया गुप्ता",
            customerPhone = "9988776655",
            items = sampleCart,
            totals = totals,
            deliveryMode = DeliveryMode.PICKUP,
            deliveryAddress = "Should not appear for pickup",
            paymentMethod = PaymentMethod.PAY_AT_PICKUP,
            language = AppLanguage.HINDI
        )

        assertTrue(message.contains("पुष्टि लंबित"))
        assertTrue(message.contains("ASN-20261225-HI01"))
        assertTrue(message.contains("काजू कतली"))
        assertTrue(message.contains("250 ग्राम"))
        assertTrue(message.contains("₹585"))
        assertTrue(message.contains("स्वयं पिकअप"))
        assertFalse(message.contains("Should not appear for pickup"))
    }

    @Test
    fun whatsAppUri_normalizesPhoneAndEncodesMessageSafely() {
        val msg = "Order ASN-1: ₹245 & 250g"
        val uri = OrderFormatter.buildWhatsAppUri("98765-43210", msg)
        assertTrue(uri.startsWith("https://wa.me/919876543210?text="))
        assertFalse(uri.contains(" "))
        val encoded = uri.substringAfter("?text=")
        assertEquals(msg, URLDecoder.decode(encoded, StandardCharsets.UTF_8.name()))
    }

    @Test
    fun upiUri_buildsValidNpciPayload() {
        val uri = OrderFormatter.buildUpiUri(
            upiId = "adityasweets@upi",
            shopName = "Aditya Sweets & Namkeen",
            amountPaise = 64500L,
            orderNumber = "ASN-20261225-01"
        )
        assertTrue(uri.startsWith("upi://pay?pa=adityasweets@upi"))
        assertTrue(uri.contains("am=645.00"))
        assertTrue(uri.contains("cu=INR"))
        assertTrue(uri.contains("tn=Order%20ASN-20261225-01"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun upiUri_rejectsInvalidUpiId() {
        OrderFormatter.buildUpiUri("invalid-upi", "Shop", 10000L, "ASN-1")
    }

    @Test
    fun invoiceAndCsvExport_containAccurateTotals() {
        val order = OrderRecord(
            id = "o1",
            orderNumber = "ASN-20261225-CSV1",
            customerName = "Sunil Kumar",
            customerPhone = "9876500000",
            deliveryMode = DeliveryMode.DELIVERY.name,
            deliveryAddress = "Station Road",
            paymentMethod = PaymentMethod.COD.name,
            paymentVerified = false,
            status = OrderStatus.PENDING.name,
            subtotalPaise = 58500L,
            packagingChargePaise = 2000L,
            deliveryChargePaise = 4000L,
            grandTotalPaise = 64500L,
            itemsSummary = "Kaju Katli (250 g) - ₹245"
        )
        val invoice = OrderFormatter.buildInvoiceText(order, ShopConfig(shopName = "Aditya Sweets & Namkeen"))
        assertTrue(invoice.contains("Pending Verification"))
        assertTrue(invoice.contains("TOTAL: ₹645"))

        val csv = OrderFormatter.buildSalesCsv(listOf(order))
        assertTrue(csv.contains("ASN-20261225-CSV1,PENDING,\"Sunil Kumar\",9876500000,DELIVERY,COD,585.00,20.00,40.00,645.00"))
    }
}
