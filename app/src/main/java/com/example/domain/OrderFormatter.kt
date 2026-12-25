package com.example.domain

import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

object OrderFormatter {

    private const val SHOP_DEFAULT_NAME = "Aditya Sweets & Namkeen"

    fun generateOrderNumber(
        timestampMillis: Long = System.currentTimeMillis(),
        randomSuffix: String? = null
    ): String {
        val formatter = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }
        val datePart = formatter.format(Date(timestampMillis))
        val suffix = randomSuffix ?: buildString {
            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            repeat(4) { append(chars[Random.nextInt(chars.length)]) }
        }
        return "ASN-$datePart-$suffix"
    }

    /**
     * Generates a complete, transparent WhatsApp order message.
     * NEVER falsely claims payment or order confirmation has already been verified.
     */
    fun buildWhatsAppOrderMessage(
        shopName: String = SHOP_DEFAULT_NAME,
        orderNumber: String,
        customerName: String,
        customerPhone: String,
        items: List<CartItem>,
        totals: CartTotals,
        deliveryMode: DeliveryMode,
        deliveryAddress: String,
        paymentMethod: PaymentMethod,
        specialInstructions: String = "",
        language: AppLanguage = AppLanguage.ENGLISH
    ): String {
        val sb = StringBuilder()
        if (language == AppLanguage.HINDI) {
            sb.appendLine("*$shopName*")
            sb.appendLine("नया ऑर्डर अनुरोध (पुष्टि लंबित)")
            sb.appendLine("------------------------")
            sb.appendLine("*ऑर्डर नंबर:* $orderNumber")
            sb.appendLine("*ग्राहक का नाम:* ${customerName.trim()}")
            sb.appendLine("*मोबाइल:* ${customerPhone.trim()}")
            sb.appendLine()
            sb.appendLine("*ऑर्डर विवरण:*")
            items.forEachIndexed { index, item ->
                val qtyLabel = PriceCalculator.formatQuantityLabel(item.pricingUnit, item.quantityOrGrams, AppLanguage.HINDI)
                val linePrice = PriceCalculator.formatRupees(item.lineTotalPaise)
                sb.appendLine("${index + 1}. ${item.nameHi} (${item.nameEn}) — $qtyLabel — $linePrice")
            }
            sb.appendLine("------------------------")
            sb.appendLine("उप-कुल (Subtotal): ${PriceCalculator.formatRupees(totals.subtotalPaise)}")
            if (totals.packagingChargePaise > 0L) {
                sb.appendLine("पैकेजिंग शुल्क: ${PriceCalculator.formatRupees(totals.packagingChargePaise)}")
            }
            if (totals.deliveryChargePaise > 0L) {
                sb.appendLine("डिलीवरी शुल्क: ${PriceCalculator.formatRupees(totals.deliveryChargePaise)}")
            }
            sb.appendLine("*कुल बिल (Grand Total): ${PriceCalculator.formatRupees(totals.grandTotalPaise)}*")
            sb.appendLine()
            sb.appendLine("*डिलीवरी विकल्प:* ${deliveryMode.labelHi}")
            if (deliveryMode == DeliveryMode.DELIVERY && deliveryAddress.isNotBlank()) {
                sb.appendLine("*पता:* ${deliveryAddress.trim()}")
            }
            sb.appendLine("*भुगतान पसंद:* ${paymentMethod.labelHi}")
            if (specialInstructions.isNotBlank()) {
                sb.appendLine("*विशेष निर्देश:* ${specialInstructions.trim()}")
            }
            sb.appendLine()
            sb.append("नोट: यह ऑर्डर अनुरोध है। दुकानदार द्वारा स्वीकार व भुगतान सत्यापन के बाद ही ऑर्डर कन्फर्म माना जाएगा।")
        } else {
            sb.appendLine("*$shopName*")
            sb.appendLine("New Order Request (Pending Verification)")
            sb.appendLine("------------------------")
            sb.appendLine("*Order No:* $orderNumber")
            sb.appendLine("*Customer:* ${customerName.trim()}")
            sb.appendLine("*Mobile:* ${customerPhone.trim()}")
            sb.appendLine()
            sb.appendLine("*Items Ordered:*")
            items.forEachIndexed { index, item ->
                val qtyLabel = PriceCalculator.formatQuantityLabel(item.pricingUnit, item.quantityOrGrams, AppLanguage.ENGLISH)
                val linePrice = PriceCalculator.formatRupees(item.lineTotalPaise)
                sb.appendLine("${index + 1}. ${item.nameEn} (${item.nameHi}) — $qtyLabel — $linePrice")
            }
            sb.appendLine("------------------------")
            sb.appendLine("Subtotal: ${PriceCalculator.formatRupees(totals.subtotalPaise)}")
            if (totals.packagingChargePaise > 0L) {
                sb.appendLine("Packaging Charge: ${PriceCalculator.formatRupees(totals.packagingChargePaise)}")
            }
            if (totals.deliveryChargePaise > 0L) {
                sb.appendLine("Delivery Charge: ${PriceCalculator.formatRupees(totals.deliveryChargePaise)}")
            }
            sb.appendLine("*Total Bill: ${PriceCalculator.formatRupees(totals.grandTotalPaise)}*")
            sb.appendLine()
            sb.appendLine("*Option:* ${deliveryMode.labelEn}")
            if (deliveryMode == DeliveryMode.DELIVERY && deliveryAddress.isNotBlank()) {
                sb.appendLine("*Address:* ${deliveryAddress.trim()}")
            }
            sb.appendLine("*Payment Preference:* ${paymentMethod.labelEn}")
            if (specialInstructions.isNotBlank()) {
                sb.appendLine("*Instructions:* ${specialInstructions.trim()}")
            }
            sb.appendLine()
            sb.append("Note: This is an order request. Order confirmation and payment verification are pending shopkeeper review.")
        }
        return sb.toString()
    }

    /**
     * Normalizes an Indian phone number for WhatsApp wa.me links (returns digits only, prepending 91 for 10-digit numbers).
     */
    fun normalizeWhatsAppNumber(rawNumber: String): String {
        val digits = rawNumber.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
            else -> digits
        }
    }

    fun buildWhatsAppUri(whatsappNumber: String, message: String): String {
        val cleanNumber = normalizeWhatsAppNumber(whatsappNumber)
        val encodedText = URLEncoder.encode(message, StandardCharsets.UTF_8.name())
            .replace("+", "%20")
        return if (cleanNumber.isNotEmpty()) {
            "https://wa.me/$cleanNumber?text=$encodedText"
        } else {
            "https://wa.me/?text=$encodedText"
        }
    }

    fun buildUpiUri(
        upiId: String,
        shopName: String,
        amountPaise: Long,
        orderNumber: String
    ): String {
        require(upiId.isNotBlank() && upiId.contains("@")) { "Valid merchant UPI ID is required" }
        require(amountPaise > 0L) { "Amount must be positive" }
        val encodedName = URLEncoder.encode(shopName, StandardCharsets.UTF_8.name()).replace("+", "%20")
        val encodedNote = URLEncoder.encode("Order $orderNumber", StandardCharsets.UTF_8.name()).replace("+", "%20")
        val amountStr = PriceCalculator.formatAmountPlainDecimal(amountPaise)
        return "upi://pay?pa=${upiId.trim()}&pn=$encodedName&am=$amountStr&cu=INR&tn=$encodedNote"
    }

    fun buildInvoiceText(order: OrderRecord, shopConfig: ShopConfig): String {
        val sb = StringBuilder()
        sb.appendLine("====================================")
        sb.appendLine(shopConfig.shopName)
        if (shopConfig.address.isNotBlank()) sb.appendLine(shopConfig.address)
        if (shopConfig.phoneNumber.isNotBlank()) sb.appendLine("Phone: ${shopConfig.phoneNumber}")
        sb.appendLine("====================================")
        sb.appendLine("Order No: ${order.orderNumber}")
        sb.appendLine("Status: ${order.statusEnum.labelEn}")
        sb.appendLine("Customer: ${order.customerName}")
        sb.appendLine("Mobile: ${order.customerPhone}")
        sb.appendLine("Mode: ${order.deliveryModeEnum.labelEn}")
        if (order.deliveryModeEnum == DeliveryMode.DELIVERY && order.deliveryAddress.isNotBlank()) {
            sb.appendLine("Address: ${order.deliveryAddress}")
        }
        sb.appendLine("Payment: ${order.paymentMethodEnum.labelEn} (${if (order.paymentVerified) "Verified" else "Pending Verification"})")
        sb.appendLine("------------------------------------")
        sb.appendLine(order.itemsSummary)
        sb.appendLine("------------------------------------")
        sb.appendLine("Subtotal: ${PriceCalculator.formatRupees(order.subtotalPaise)}")
        if (order.packagingChargePaise > 0L) {
            sb.appendLine("Packaging: ${PriceCalculator.formatRupees(order.packagingChargePaise)}")
        }
        if (order.deliveryChargePaise > 0L) {
            sb.appendLine("Delivery: ${PriceCalculator.formatRupees(order.deliveryChargePaise)}")
        }
        sb.appendLine("TOTAL: ${PriceCalculator.formatRupees(order.grandTotalPaise)}")
        if (order.specialInstructions.isNotBlank()) {
            sb.appendLine("Notes: ${order.specialInstructions}")
        }
        sb.appendLine("====================================")
        sb.appendLine("स्वाद में परंपरा, मिठास में अपनापन")
        return sb.toString()
    }

    fun buildSalesCsv(orders: List<OrderRecord>): String {
        val sb = StringBuilder()
        sb.appendLine("OrderNumber,Status,Customer,Phone,Mode,Payment,SubtotalINR,PackagingINR,DeliveryINR,GrandTotalINR")
        orders.forEach { order ->
            val customerSafe = order.customerName.replace("\"", "\"\"")
            sb.appendLine(
                "${order.orderNumber},${order.status},\"$customerSafe\",${order.customerPhone}," +
                    "${order.deliveryMode},${order.paymentMethod}," +
                    "${PriceCalculator.formatAmountPlainDecimal(order.subtotalPaise)}," +
                    "${PriceCalculator.formatAmountPlainDecimal(order.packagingChargePaise)}," +
                    "${PriceCalculator.formatAmountPlainDecimal(order.deliveryChargePaise)}," +
                    PriceCalculator.formatAmountPlainDecimal(order.grandTotalPaise)
            )
        }
        return sb.toString()
    }
}
