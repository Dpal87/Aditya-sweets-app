package com.example.domain

data class CartTotals(
    val itemCount: Int,
    val subtotalPaise: Long,
    val packagingChargePaise: Long,
    val deliveryChargePaise: Long,
    val grandTotalPaise: Long,
    val qualifiesForFreeDelivery: Boolean,
    val estimatedLoyaltyPoints: Long
)

data class CheckoutValidationResult(
    val isValid: Boolean,
    val errorMessageEn: String? = null,
    val errorMessageHi: String? = null
)

object CartCalculator {

    fun calculateTotals(
        items: List<CartItem>,
        shopConfig: ShopConfig,
        deliveryMode: DeliveryMode
    ): CartTotals {
        if (items.isEmpty()) {
            return CartTotals(
                itemCount = 0,
                subtotalPaise = 0L,
                packagingChargePaise = 0L,
                deliveryChargePaise = 0L,
                grandTotalPaise = 0L,
                qualifiesForFreeDelivery = false,
                estimatedLoyaltyPoints = 0L
            )
        }

        val subtotal = items.fold(0L) { acc, item -> Math.addExact(acc, item.lineTotalPaise) }

        val packagingCharge = if (shopConfig.packagingEnabled && shopConfig.packagingChargePaise > 0L) {
            shopConfig.packagingChargePaise
        } else {
            0L
        }

        val freeThreshold = shopConfig.freeDeliveryAbovePaise
        val qualifiesFreeDelivery = deliveryMode == DeliveryMode.DELIVERY &&
            freeThreshold > 0L &&
            subtotal >= freeThreshold

        val deliveryCharge = if (
            deliveryMode == DeliveryMode.DELIVERY &&
            shopConfig.deliveryEnabled &&
            shopConfig.deliveryChargePaise > 0L &&
            !qualifiesFreeDelivery
        ) {
            shopConfig.deliveryChargePaise
        } else {
            0L
        }

        val grandTotal = Math.addExact(Math.addExact(subtotal, packagingCharge), deliveryCharge)

        val loyaltyPoints = if (shopConfig.loyaltyEnabled && shopConfig.loyaltyPointsPer100 > 0L) {
            (subtotal / 10_000L) * shopConfig.loyaltyPointsPer100
        } else {
            0L
        }

        return CartTotals(
            itemCount = items.size,
            subtotalPaise = subtotal,
            packagingChargePaise = packagingCharge,
            deliveryChargePaise = deliveryCharge,
            grandTotalPaise = grandTotal,
            qualifiesForFreeDelivery = qualifiesFreeDelivery,
            estimatedLoyaltyPoints = loyaltyPoints
        )
    }

    fun validateCheckout(
        items: List<CartItem>,
        customerName: String,
        mobileNumber: String,
        deliveryMode: DeliveryMode,
        deliveryAddress: String,
        shopConfig: ShopConfig
    ): CheckoutValidationResult {
        if (items.isEmpty()) {
            return CheckoutValidationResult(
                isValid = false,
                errorMessageEn = "Your cart is empty. Please add sweets or snacks first.",
                errorMessageHi = "आपका कार्ट खाली है। कृपया पहले मिठाई या नमकीन जोड़ें।"
            )
        }
        if (deliveryMode == DeliveryMode.DELIVERY && !shopConfig.deliveryEnabled) {
            return CheckoutValidationResult(
                isValid = false,
                errorMessageEn = "Home delivery is currently paused by the shopkeeper. Please select Self Pickup.",
                errorMessageHi = "अभी होम डिलीवरी बंद है। कृपया स्वयं पिकअप चुनें।"
            )
        }
        if (customerName.trim().length < 2) {
            return CheckoutValidationResult(
                isValid = false,
                errorMessageEn = "Please enter your full name.",
                errorMessageHi = "कृपया अपना पूरा नाम लिखें।"
            )
        }
        val digitsOnly = mobileNumber.filter { it.isDigit() }
        val normalized = when {
            digitsOnly.length == 12 && digitsOnly.startsWith("91") -> digitsOnly.drop(2)
            digitsOnly.length == 11 && digitsOnly.startsWith("0") -> digitsOnly.drop(1)
            else -> digitsOnly
        }
        if (normalized.length != 10) {
            return CheckoutValidationResult(
                isValid = false,
                errorMessageEn = "Please enter a valid 10-digit mobile number.",
                errorMessageHi = "कृपया सही 10 अंकों का मोबाइल नंबर लिखें।"
            )
        }
        if (deliveryMode == DeliveryMode.DELIVERY && deliveryAddress.trim().length < 8) {
            return CheckoutValidationResult(
                isValid = false,
                errorMessageEn = "Please enter your complete delivery address.",
                errorMessageHi = "कृपया अपना पूरा डिलीवरी पता लिखें।"
            )
        }
        return CheckoutValidationResult(isValid = true)
    }

    /**
     * Produces a deterministic key so identical product + same weight/quantity merge cleanly in cart.
     */
    fun buildCartItemKey(productId: String, pricingUnit: PricingUnit, quantityOrGrams: Int): String =
        when (pricingUnit) {
            PricingUnit.PER_KG -> "${productId}_g_${quantityOrGrams}"
            PricingUnit.PER_PIECE -> "${productId}_pc"
        }

    fun buildItemsSummary(items: List<CartItem>, language: AppLanguage = AppLanguage.ENGLISH): String {
        return items.joinToString(separator = "\n") { item ->
            val qty = PriceCalculator.formatQuantityLabel(item.pricingUnit, item.quantityOrGrams, language)
            val price = PriceCalculator.formatRupees(item.lineTotalPaise)
            "${item.localizedName(language)} ($qty) - $price"
        }
    }
}
