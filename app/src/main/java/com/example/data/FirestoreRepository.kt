package com.example.data

import android.content.Context
import com.example.R
import com.example.domain.EnquiryRecord
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.Product
import com.example.domain.SavedAddress
import com.example.domain.ShopConfig
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud data.")

    fun observeProducts(): Flow<List<Product>> =
        db.collection("products")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    Product::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.sortOrder }
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "products")
                throw (firestoreError ?: error)
            }

    fun observeShopConfig(): Flow<ShopConfig?> =
        db.collection("shopConfig").document("main")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        ShopConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.GET, "shopConfig/main")
                throw (firestoreError ?: error)
            }

    fun observeUserOrders(userId: String): Flow<List<OrderRecord>> =
        db.collection("orders")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    OrderRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "orders")
                }
                throw (firestoreError ?: error)
            }

    fun observeAllOrdersAdmin(): Flow<List<OrderRecord>> =
        db.collection("orders")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    OrderRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "orders")
                throw (firestoreError ?: error)
            }

    fun observeUserAddresses(userId: String): Flow<List<SavedAddress>> =
        db.collection("users").document(userId).collection("addresses")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SavedAddress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "users/$userId/addresses")
                }
                throw (firestoreError ?: error)
            }

    fun observeAllEnquiriesAdmin(): Flow<List<EnquiryRecord>> =
        db.collection("enquiries")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    EnquiryRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "enquiries")
                throw (firestoreError ?: error)
            }

    fun observeUserEnquiries(userId: String): Flow<List<EnquiryRecord>> =
        db.collection("enquiries")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    EnquiryRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "enquiries")
                }
                throw (firestoreError ?: error)
            }

    suspend fun createOrder(order: OrderRecord): Result<String> {
        val docRef = db.collection("orders").document()
        return try {
            val uid = requireUserId()
            require(order.subtotalPaise > 0L) { "Order subtotal must be positive" }
            require(order.grandTotalPaise == order.subtotalPaise + order.packagingChargePaise + order.deliveryChargePaise) {
                "Order grand total mismatch"
            }
            val payload = mapOf(
                "userId" to uid,
                "orderNumber" to order.orderNumber.take(40),
                "customerName" to order.customerName.trim().take(100),
                "customerPhone" to order.customerPhone.trim().take(20),
                "deliveryMode" to order.deliveryMode,
                "deliveryAddress" to order.deliveryAddress.trim().take(400),
                "paymentMethod" to order.paymentMethod,
                "paymentVerified" to false,
                "specialInstructions" to order.specialInstructions.trim().take(400),
                "status" to OrderStatus.PENDING.name,
                "subtotalPaise" to order.subtotalPaise,
                "packagingChargePaise" to order.packagingChargePaise,
                "deliveryChargePaise" to order.deliveryChargePaise,
                "grandTotalPaise" to order.grandTotalPaise,
                "itemsSummary" to order.itemsSummary.take(2000),
                "itemsJson" to order.itemsJson.take(10000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Order ID is required" }
            db.collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to OrderStatus.CANCELLED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitOrderFeedback(orderId: String, rating: Int, feedback: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            require(rating in 1..5) { "Rating must be between 1 and 5" }
            db.collection("orders").document(orderId)
                .update(
                    mapOf(
                        "rating" to rating.toLong(),
                        "feedback" to feedback.trim().take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatusAdmin(orderId: String, status: OrderStatus): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProductAdmin(product: Product): Result<String> {
        val docId = product.id.takeIf { it.isNotBlank() && it.matches(Regex("^[a-zA-Z0-9_\\-]+$")) }
        val docRef = if (docId != null) {
            db.collection("products").document(docId)
        } else {
            db.collection("products").document()
        }
        return try {
            requireUserId()
            require(product.nameEn.isNotBlank()) { "Product English name is required" }
            require(product.nameHi.isNotBlank()) { "Product Hindi name is required" }
            require(product.pricePaise > 0L) { "Price must be greater than zero" }
            val payload = mapOf(
                "nameEn" to product.nameEn.trim().take(100),
                "nameHi" to product.nameHi.trim().take(120),
                "category" to product.category,
                "pricingUnit" to product.pricingUnit,
                "pricePaise" to product.pricePaise,
                "descriptionEn" to product.descriptionEn.trim().take(600),
                "descriptionHi" to product.descriptionHi.trim().take(600),
                "imageKey" to product.imageKey.trim().take(500),
                "inStock" to product.inStock,
                "featured" to product.featured,
                "bestSeller" to product.bestSeller,
                "sampleImage" to product.sampleImage,
                "sortOrder" to product.sortOrder,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProductAdmin(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveShopConfigAdmin(config: ShopConfig): Result<Unit> {
        val path = "shopConfig/main"
        return try {
            requireUserId()
            val payload = mapOf(
                "shopName" to config.shopName.trim().ifEmpty { "Aditya Sweets & Namkeen" }.take(100),
                "address" to config.address.trim().take(400),
                "phoneNumber" to config.phoneNumber.trim().take(25),
                "whatsappNumber" to config.whatsappNumber.trim().take(25),
                "openingHours" to config.openingHours.trim().take(120),
                "upiId" to config.upiId.trim().take(120),
                "mapsUrl" to config.mapsUrl.trim().take(400),
                "packagingChargePaise" to config.packagingChargePaise.coerceAtLeast(0L),
                "deliveryChargePaise" to config.deliveryChargePaise.coerceAtLeast(0L),
                "freeDeliveryAbovePaise" to config.freeDeliveryAbovePaise.coerceAtLeast(0L),
                "deliveryEnabled" to config.deliveryEnabled,
                "codEnabled" to config.codEnabled,
                "upiEnabled" to config.upiEnabled,
                "packagingEnabled" to config.packagingEnabled,
                "festivalBannerEn" to config.festivalBannerEn.trim().take(300),
                "festivalBannerHi" to config.festivalBannerHi.trim().take(300),
                "loyaltyEnabled" to config.loyaltyEnabled,
                "loyaltyPointsPer100" to config.loyaltyPointsPer100.coerceIn(0L, 100L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("shopConfig").document("main").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAddress(address: SavedAddress): Result<String> {
        return try {
            val uid = requireUserId()
            val docRef = if (address.id.isNotBlank() && address.id.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                db.collection("users").document(uid).collection("addresses").document(address.id)
            } else {
                db.collection("users").document(uid).collection("addresses").document()
            }
            val payload = mapOf(
                "label" to address.label.trim().take(40),
                "recipientName" to address.recipientName.trim().take(100),
                "phone" to address.phone.trim().take(20),
                "addressLine" to address.addressLine.trim().take(400),
                "landmark" to address.landmark.trim().take(150),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/addresses")
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("addresses").document(addressId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/addresses/$addressId")
            Result.failure(e)
        }
    }

    suspend fun submitEnquiry(enquiry: EnquiryRecord): Result<String> {
        val docRef = db.collection("enquiries").document()
        return try {
            val uid = requireUserId()
            require(enquiry.customerName.isNotBlank()) { "Name is required" }
            require(enquiry.phone.filter { it.isDigit() }.length >= 7) { "Valid phone number required" }
            val payload = mapOf(
                "userId" to uid,
                "eventType" to enquiry.eventType.trim().take(60),
                "customerName" to enquiry.customerName.trim().take(100),
                "phone" to enquiry.phone.trim().take(20),
                "eventDate" to enquiry.eventDate.trim().take(40),
                "estimatedGuests" to enquiry.estimatedGuests.coerceIn(0L, 50000L),
                "notes" to enquiry.notes.trim().take(1000),
                "status" to "NEW",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedCatalogueIfAdmin(products: List<Product>): Result<Unit> {
        return try {
            requireUserId()
            products.forEach { product ->
                upsertProductAdmin(product).getOrThrow()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products")
            Result.failure(e)
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
