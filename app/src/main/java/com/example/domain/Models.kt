package com.example.domain

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val labelEn: String, val labelHi: String) {
    ENGLISH("EN", "English", "अंग्रेज़ी"),
    HINDI("HI", "Hindi", "हिन्दी");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: ENGLISH
    }
}

enum class ProductCategory(val titleEn: String, val titleHi: String) {
    SWEETS("Sweets", "मिठाइयाँ"),
    NAMKEEN("Namkeen", "नमकीन"),
    HOT_SNACKS("Hot Snacks", "गरम नाश्ता");

    companion object {
        fun fromRaw(raw: String?): ProductCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SWEETS
    }
}

enum class PricingUnit(val shortEn: String, val shortHi: String) {
    PER_KG("per kg", "प्रति किग्रा"),
    PER_PIECE("per piece", "प्रति पीस");

    companion object {
        fun fromRaw(raw: String?): PricingUnit =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PER_KG
    }
}

enum class DeliveryMode(val labelEn: String, val labelHi: String) {
    DELIVERY("Home Delivery", "होम डिलीवरी"),
    PICKUP("Self Pickup", "स्वयं पिकअप");

    companion object {
        fun fromRaw(raw: String?): DeliveryMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PICKUP
    }
}

enum class PaymentMethod(val labelEn: String, val labelHi: String) {
    WHATSAPP("Order on WhatsApp", "व्हाट्सऐप ऑर्डर"),
    COD("Cash on Delivery", "कैश ऑन डिलीवरी"),
    UPI("UPI Payment", "यूपीआई भुगतान"),
    PAY_AT_PICKUP("Pay at Shop Pickup", "दुकान पर भुगतान");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: WHATSAPP
    }
}

enum class OrderStatus(val labelEn: String, val labelHi: String) {
    PENDING("Pending", "लंबित"),
    ACCEPTED("Accepted", "स्वीकृत"),
    PREPARING("Preparing", "तैयार हो रहा है"),
    READY("Ready", "तैयार"),
    COMPLETED("Completed", "पूर्ण"),
    CANCELLED("Cancelled", "रद्द");

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val category: String = ProductCategory.SWEETS.name,
    val pricingUnit: String = PricingUnit.PER_KG.name,
    val pricePaise: Long = 0L,
    val descriptionEn: String = "",
    val descriptionHi: String = "",
    val imageKey: String = "sweets_kaju",
    val inStock: Boolean = true,
    val featured: Boolean = false,
    val bestSeller: Boolean = false,
    val sampleImage: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: ProductCategory get() = ProductCategory.fromRaw(category)
    val unitEnum: PricingUnit get() = PricingUnit.fromRaw(pricingUnit)
    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && nameHi.isNotBlank()) nameHi else nameEn
    fun localizedDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && descriptionHi.isNotBlank()) descriptionHi else descriptionEn
}

data class CartItem(
    val key: String,
    val productId: String,
    val nameEn: String,
    val nameHi: String,
    val pricingUnit: PricingUnit,
    val unitPricePaise: Long,
    val quantityOrGrams: Int,
    val imageKey: String
) {
    val lineTotalPaise: Long
        get() = PriceCalculator.calculateLineTotalPaise(
            unitPricePaise = unitPricePaise,
            pricingUnit = pricingUnit,
            quantityOrGrams = quantityOrGrams
        )

    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && nameHi.isNotBlank()) nameHi else nameEn
}

@Keep
@IgnoreExtraProperties
data class ShopConfig(
    @DocumentId val id: String = "main",
    val shopName: String = "Aditya Sweets & Namkeen",
    val address: String = "",
    val phoneNumber: String = "",
    val whatsappNumber: String = "",
    val openingHours: String = "",
    val upiId: String = "",
    val mapsUrl: String = "",
    val packagingChargePaise: Long = 0L,
    val deliveryChargePaise: Long = 0L,
    val freeDeliveryAbovePaise: Long = 0L,
    val deliveryEnabled: Boolean = true,
    val codEnabled: Boolean = true,
    val upiEnabled: Boolean = false,
    val packagingEnabled: Boolean = false,
    val festivalBannerEn: String = "",
    val festivalBannerHi: String = "",
    val loyaltyEnabled: Boolean = false,
    val loyaltyPointsPer100: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val language: String = AppLanguage.ENGLISH.code,
    val loyaltyPoints: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedAddress(
    @DocumentId val id: String = "",
    val label: String = "",
    val recipientName: String = "",
    val phone: String = "",
    val addressLine: String = "",
    val landmark: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class OrderLineItem(
    val productId: String,
    val nameEn: String,
    val nameHi: String,
    val pricingUnit: PricingUnit,
    val unitPricePaise: Long,
    val quantityOrGrams: Int,
    val lineTotalPaise: Long
)

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryMode: String = DeliveryMode.PICKUP.name,
    val deliveryAddress: String = "",
    val paymentMethod: String = PaymentMethod.WHATSAPP.name,
    val paymentVerified: Boolean = false,
    val specialInstructions: String = "",
    val status: String = OrderStatus.PENDING.name,
    val subtotalPaise: Long = 0L,
    val packagingChargePaise: Long = 0L,
    val deliveryChargePaise: Long = 0L,
    val grandTotalPaise: Long = 0L,
    val itemsSummary: String = "",
    val itemsJson: String = "[]",
    val rating: Long? = null,
    val feedback: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: OrderStatus get() = OrderStatus.fromRaw(status)
    val deliveryModeEnum: DeliveryMode get() = DeliveryMode.fromRaw(deliveryMode)
    val paymentMethodEnum: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
}

@Keep
@IgnoreExtraProperties
data class EnquiryRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventType: String = "",
    val customerName: String = "",
    val phone: String = "",
    val eventDate: String = "",
    val estimatedGuests: Long = 0L,
    val notes: String = "",
    val status: String = "NEW",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class FaqItem(
    val questionEn: String,
    val questionHi: String,
    val answerEn: String,
    val answerHi: String
)

data class GiftBoxIdea(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val imageKey: String,
    val includedProductIds: List<String>
)
