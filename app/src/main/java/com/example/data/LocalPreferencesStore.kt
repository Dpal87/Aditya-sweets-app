package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import com.example.domain.CartItem
import com.example.domain.DeliveryMode
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PaymentMethod
import com.example.domain.PricingUnit
import com.example.domain.SavedAddress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.adityaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aditya_sweets_prefs"
)

class LocalPreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val CART_JSON = stringPreferencesKey("cart_items_json")
        val FAVOURITES = stringSetPreferencesKey("favourite_product_ids")
        val LOCAL_ORDERS_JSON = stringPreferencesKey("local_guest_orders_json")
        val LOCAL_ADDRESSES_JSON = stringPreferencesKey("local_addresses_json")
        val LAST_CUSTOMER_NAME = stringPreferencesKey("last_customer_name")
        val LAST_CUSTOMER_PHONE = stringPreferencesKey("last_customer_phone")
    }

    val languageFlow: Flow<AppLanguage> = context.adityaDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE])
    }

    val cartFlow: Flow<List<CartItem>> = context.adityaDataStore.data.map { prefs ->
        decodeCart(prefs[Keys.CART_JSON].orEmpty())
    }

    val favouritesFlow: Flow<Set<String>> = context.adityaDataStore.data.map { prefs ->
        prefs[Keys.FAVOURITES] ?: emptySet()
    }

    val localOrdersFlow: Flow<List<OrderRecord>> = context.adityaDataStore.data.map { prefs ->
        decodeLocalOrders(prefs[Keys.LOCAL_ORDERS_JSON].orEmpty())
    }

    val localAddressesFlow: Flow<List<SavedAddress>> = context.adityaDataStore.data.map { prefs ->
        decodeAddresses(prefs[Keys.LOCAL_ADDRESSES_JSON].orEmpty())
    }

    val lastCustomerNameFlow: Flow<String> = context.adityaDataStore.data.map { prefs ->
        prefs[Keys.LAST_CUSTOMER_NAME].orEmpty()
    }

    val lastCustomerPhoneFlow: Flow<String> = context.adityaDataStore.data.map { prefs ->
        prefs[Keys.LAST_CUSTOMER_PHONE].orEmpty()
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.adityaDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun saveCart(items: List<CartItem>) {
        context.adityaDataStore.edit { it[Keys.CART_JSON] = encodeCart(items) }
    }

    suspend fun saveFavourites(ids: Set<String>) {
        context.adityaDataStore.edit { it[Keys.FAVOURITES] = ids }
    }

    suspend fun saveLocalOrders(orders: List<OrderRecord>) {
        context.adityaDataStore.edit { it[Keys.LOCAL_ORDERS_JSON] = encodeLocalOrders(orders.take(50)) }
    }

    suspend fun saveLocalAddresses(addresses: List<SavedAddress>) {
        context.adityaDataStore.edit { it[Keys.LOCAL_ADDRESSES_JSON] = encodeAddresses(addresses.take(20)) }
    }

    suspend fun saveLastCustomerInfo(name: String, phone: String) {
        context.adityaDataStore.edit {
            it[Keys.LAST_CUSTOMER_NAME] = name.trim()
            it[Keys.LAST_CUSTOMER_PHONE] = phone.trim()
        }
    }

    companion object {
        fun encodeCart(items: List<CartItem>): String {
            val array = JSONArray()
            items.forEach { item ->
                array.put(
                    JSONObject().apply {
                        put("key", item.key)
                        put("productId", item.productId)
                        put("nameEn", item.nameEn)
                        put("nameHi", item.nameHi)
                        put("pricingUnit", item.pricingUnit.name)
                        put("unitPricePaise", item.unitPricePaise)
                        put("quantityOrGrams", item.quantityOrGrams)
                        put("imageKey", item.imageKey)
                    }
                )
            }
            return array.toString()
        }

        fun decodeCart(json: String): List<CartItem> {
            if (json.isBlank()) return emptyList()
            return try {
                val array = JSONArray(json)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val qty = obj.optInt("quantityOrGrams", 0)
                        if (qty <= 0) continue
                        add(
                            CartItem(
                                key = obj.optString("key"),
                                productId = obj.optString("productId"),
                                nameEn = obj.optString("nameEn"),
                                nameHi = obj.optString("nameHi"),
                                pricingUnit = PricingUnit.fromRaw(obj.optString("pricingUnit")),
                                unitPricePaise = obj.optLong("unitPricePaise", 0L),
                                quantityOrGrams = qty,
                                imageKey = obj.optString("imageKey", "sweets_kaju")
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        private fun encodeLocalOrders(orders: List<OrderRecord>): String {
            val array = JSONArray()
            orders.forEach { o ->
                array.put(
                    JSONObject().apply {
                        put("id", o.id)
                        put("orderNumber", o.orderNumber)
                        put("customerName", o.customerName)
                        put("customerPhone", o.customerPhone)
                        put("deliveryMode", o.deliveryMode)
                        put("deliveryAddress", o.deliveryAddress)
                        put("paymentMethod", o.paymentMethod)
                        put("paymentVerified", o.paymentVerified)
                        put("specialInstructions", o.specialInstructions)
                        put("status", o.status)
                        put("subtotalPaise", o.subtotalPaise)
                        put("packagingChargePaise", o.packagingChargePaise)
                        put("deliveryChargePaise", o.deliveryChargePaise)
                        put("grandTotalPaise", o.grandTotalPaise)
                        put("itemsSummary", o.itemsSummary)
                        put("itemsJson", o.itemsJson)
                    }
                )
            }
            return array.toString()
        }

        private fun decodeLocalOrders(json: String): List<OrderRecord> {
            if (json.isBlank()) return emptyList()
            return try {
                val array = JSONArray(json)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        add(
                            OrderRecord(
                                id = obj.optString("id"),
                                orderNumber = obj.optString("orderNumber"),
                                customerName = obj.optString("customerName"),
                                customerPhone = obj.optString("customerPhone"),
                                deliveryMode = DeliveryMode.fromRaw(obj.optString("deliveryMode")).name,
                                deliveryAddress = obj.optString("deliveryAddress"),
                                paymentMethod = PaymentMethod.fromRaw(obj.optString("paymentMethod")).name,
                                paymentVerified = obj.optBoolean("paymentVerified", false),
                                specialInstructions = obj.optString("specialInstructions"),
                                status = OrderStatus.fromRaw(obj.optString("status")).name,
                                subtotalPaise = obj.optLong("subtotalPaise", 0L),
                                packagingChargePaise = obj.optLong("packagingChargePaise", 0L),
                                deliveryChargePaise = obj.optLong("deliveryChargePaise", 0L),
                                grandTotalPaise = obj.optLong("grandTotalPaise", 0L),
                                itemsSummary = obj.optString("itemsSummary"),
                                itemsJson = obj.optString("itemsJson", "[]")
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        private fun encodeAddresses(addresses: List<SavedAddress>): String {
            val array = JSONArray()
            addresses.forEach { a ->
                array.put(
                    JSONObject().apply {
                        put("id", a.id)
                        put("label", a.label)
                        put("recipientName", a.recipientName)
                        put("phone", a.phone)
                        put("addressLine", a.addressLine)
                        put("landmark", a.landmark)
                    }
                )
            }
            return array.toString()
        }

        private fun decodeAddresses(json: String): List<SavedAddress> {
            if (json.isBlank()) return emptyList()
            return try {
                val array = JSONArray(json)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        add(
                            SavedAddress(
                                id = obj.optString("id"),
                                label = obj.optString("label"),
                                recipientName = obj.optString("recipientName"),
                                phone = obj.optString("phone"),
                                addressLine = obj.optString("addressLine"),
                                landmark = obj.optString("landmark")
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
