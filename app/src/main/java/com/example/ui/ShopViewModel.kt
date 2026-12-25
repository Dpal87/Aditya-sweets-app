package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreRepository
import com.example.data.LocalPreferencesStore
import com.example.data.OrderNotifications
import com.example.domain.AppLanguage
import com.example.domain.CartCalculator
import com.example.domain.CartItem
import com.example.domain.CartTotals
import com.example.domain.DeliveryMode
import com.example.domain.EnquiryRecord
import com.example.domain.OrderFormatter
import com.example.domain.OrderLineItem
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PaymentMethod
import com.example.domain.PriceCalculator
import com.example.domain.PricingUnit
import com.example.domain.Product
import com.example.domain.ProductCatalogue
import com.example.domain.ProductCategory
import com.example.domain.SavedAddress
import com.example.domain.ShopConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class ShopUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val products: List<Product> = ProductCatalogue.defaultProducts,
    val shopConfig: ShopConfig = ShopConfig(),
    val cart: List<CartItem> = emptyList(),
    val favourites: Set<String> = emptySet(),
    val customerOrders: List<OrderRecord> = emptyList(),
    val adminOrders: List<OrderRecord> = emptyList(),
    val adminEnquiries: List<EnquiryRecord> = emptyList(),
    val savedAddresses: List<SavedAddress> = emptyList(),
    val currentUser: FirebaseUser? = null,
    val isAdmin: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val isBusy: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
    val onlyInStock: Boolean = false,
    val onlyFavourites: Boolean = false,
    val deliveryMode: DeliveryMode = DeliveryMode.PICKUP,
    val paymentMethod: PaymentMethod = PaymentMethod.WHATSAPP,
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val specialInstructions: String = "",
    val lastGeneratedOrder: OrderRecord? = null,
    val lastWhatsAppMessage: String? = null
) {
    val cartTotals: CartTotals
        get() = CartCalculator.calculateTotals(cart, shopConfig, deliveryMode)

    val filteredProducts: List<Product>
        get() = products.filter { product ->
            val matchesCategory = selectedCategory == null || product.categoryEnum == selectedCategory
            val matchesStock = !onlyInStock || product.inStock
            val matchesFav = !onlyFavourites || product.id in favourites
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                product.nameEn.lowercase().contains(q) ||
                product.nameHi.lowercase().contains(q) ||
                product.descriptionEn.lowercase().contains(q)
            matchesCategory && matchesStock && matchesFav && matchesQuery
        }
}

sealed interface UiEvent {
    data class Snackbar(val message: String) : UiEvent
    data class LaunchWhatsApp(val number: String, val message: String) : UiEvent
    data class LaunchUpi(val upiId: String, val shopName: String, val amountPaise: Long, val orderNumber: String) : UiEvent
}

class ShopViewModel(
    private val appContext: Context,
    private val prefs: LocalPreferencesStore,
    private val repository: FirestoreRepository?,
    private val auth: FirebaseAuth?
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var userOrdersJob: Job? = null
    private var userAddressesJob: Job? = null
    private var adminOrdersJob: Job? = null
    private var adminEnquiriesJob: Job? = null
    private val knownOrderStatuses = mutableMapOf<String, String>()
    @Volatile private var hasUserMutatedCart = false

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        val adminFlag = isUserAdmin(user)
        _uiState.update { state ->
            state.copy(
                currentUser = user,
                isAdmin = adminFlag,
                customerName = state.customerName.ifBlank { user?.displayName.orEmpty() }
            )
        }
        restartUserScopedListeners(user, adminFlag)
    }

    init {
        observeLocalPrefs()
        observePublicStorefront()
        if (auth != null) {
            val initialUser = auth.currentUser
            val adminFlag = isUserAdmin(initialUser)
            _uiState.update { it.copy(currentUser = initialUser, isAdmin = adminFlag) }
            auth.addAuthStateListener(authStateListener)
            restartUserScopedListeners(initialUser, adminFlag)
        }
    }

    private fun isUserAdmin(user: FirebaseUser?): Boolean {
        if (user == null) return false
        return user.isEmailVerified && user.email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)
    }

    private fun observeLocalPrefs() {
        viewModelScope.launch {
            prefs.languageFlow.collect { lang ->
                _uiState.update { it.copy(language = lang) }
            }
        }
        viewModelScope.launch {
            val savedCart = prefs.cartFlow.first()
            if (!hasUserMutatedCart && savedCart.isNotEmpty()) {
                _uiState.update { it.copy(cart = savedCart) }
            }
        }
        viewModelScope.launch {
            prefs.favouritesFlow.collect { favs ->
                _uiState.update { it.copy(favourites = favs) }
            }
        }
        viewModelScope.launch {
            prefs.lastCustomerNameFlow.collect { name ->
                _uiState.update { s -> if (s.customerName.isBlank()) s.copy(customerName = name) else s }
            }
        }
        viewModelScope.launch {
            prefs.lastCustomerPhoneFlow.collect { phone ->
                _uiState.update { s -> if (s.customerPhone.isBlank()) s.copy(customerPhone = phone) else s }
            }
        }
        viewModelScope.launch {
            prefs.localOrdersFlow.collect { localOrders ->
                _uiState.update { s ->
                    if (s.currentUser == null) s.copy(customerOrders = localOrders) else s
                }
            }
        }
        viewModelScope.launch {
            prefs.localAddressesFlow.collect { localAddrs ->
                _uiState.update { s ->
                    if (s.currentUser == null) s.copy(savedAddresses = localAddrs) else s
                }
            }
        }
    }

    private fun observePublicStorefront() {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.observeProducts()
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    _uiState.update { it.copy(isOfflineFallback = true) }
                }
                .collect { remoteProducts ->
                    if (remoteProducts.isNotEmpty()) {
                        _uiState.update { it.copy(products = remoteProducts, isOfflineFallback = false) }
                    }
                }
        }
        viewModelScope.launch {
            repo.observeShopConfig()
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                }
                .collect { cfg ->
                    if (cfg != null) {
                        _uiState.update { it.copy(shopConfig = cfg) }
                    }
                }
        }
    }

    private fun restartUserScopedListeners(user: FirebaseUser?, admin: Boolean) {
        userOrdersJob?.cancel()
        userAddressesJob?.cancel()
        adminOrdersJob?.cancel()
        adminEnquiriesJob?.cancel()

        val repo = repository ?: return
        if (user == null || user.uid.isBlank()) {
            viewModelScope.launch {
                prefs.localOrdersFlow.collect { localOrders ->
                    _uiState.update { it.copy(customerOrders = localOrders, adminOrders = emptyList(), adminEnquiries = emptyList()) }
                }
            }
            return
        }

        val uid = user.uid
        userOrdersJob = viewModelScope.launch {
            repo.observeUserOrders(uid)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emitMessage("Could not refresh cloud orders right now.")
                }
                .collect { orders ->
                    orders.forEach { order ->
                        val prev = knownOrderStatuses[order.orderNumber]
                        if (prev != null && prev != order.status) {
                            val label = if (_uiState.value.language == AppLanguage.HINDI) {
                                order.statusEnum.labelHi
                            } else {
                                order.statusEnum.labelEn
                            }
                            OrderNotifications.showStatusNotification(appContext, order.orderNumber, label)
                        }
                        knownOrderStatuses[order.orderNumber] = order.status
                    }
                    _uiState.update { it.copy(customerOrders = orders) }
                }
        }

        userAddressesJob = viewModelScope.launch {
            repo.observeUserAddresses(uid)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                }
                .collect { addrs ->
                    _uiState.update { it.copy(savedAddresses = addrs) }
                }
        }

        if (admin) {
            adminOrdersJob = viewModelScope.launch {
                repo.observeAllOrdersAdmin()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { allOrders ->
                        _uiState.update { it.copy(adminOrders = allOrders) }
                    }
            }
            adminEnquiriesJob = viewModelScope.launch {
                repo.observeAllEnquiriesAdmin()
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                    }
                    .collect { enquiries ->
                        _uiState.update { it.copy(adminEnquiries = enquiries) }
                    }
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch { prefs.saveLanguage(language) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
        setLanguage(next)
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ProductCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleOnlyInStock() {
        _uiState.update { it.copy(onlyInStock = !it.onlyInStock) }
    }

    fun toggleOnlyFavourites() {
        _uiState.update { it.copy(onlyFavourites = !it.onlyFavourites) }
    }

    fun toggleFavourite(productId: String) {
        val current = _uiState.value.favourites
        val next = if (productId in current) current - productId else current + productId
        _uiState.update { it.copy(favourites = next) }
        viewModelScope.launch { prefs.saveFavourites(next) }
    }

    fun addToCart(product: Product, quantityOrGrams: Int) {
        if (!product.inStock) {
            emitMessage(localized("This item is currently out of stock.", "यह आइटम अभी स्टॉक में नहीं है।"))
            return
        }
        val safeQty = if (product.unitEnum == PricingUnit.PER_KG) {
            quantityOrGrams.coerceIn(PriceCalculator.MIN_WEIGHT_GRAMS, PriceCalculator.MAX_WEIGHT_GRAMS)
        } else {
            quantityOrGrams.coerceIn(PriceCalculator.MIN_PIECE_QTY, PriceCalculator.MAX_PIECE_QTY)
        }
        val key = CartCalculator.buildCartItemKey(product.id, product.unitEnum, safeQty)
        val updated = _uiState.value.cart.toMutableList()
        val existingIdx = updated.indexOfFirst { it.key == key }
        if (existingIdx >= 0 && product.unitEnum == PricingUnit.PER_PIECE) {
            val prev = updated[existingIdx]
            updated[existingIdx] = prev.copy(
                quantityOrGrams = (prev.quantityOrGrams + safeQty).coerceAtMost(PriceCalculator.MAX_PIECE_QTY)
            )
        } else if (existingIdx >= 0) {
            val prev = updated[existingIdx]
            updated[existingIdx] = prev.copy(
                quantityOrGrams = (prev.quantityOrGrams + safeQty).coerceAtMost(PriceCalculator.MAX_WEIGHT_GRAMS)
            )
        } else {
            updated.add(
                CartItem(
                    key = key,
                    productId = product.id,
                    nameEn = product.nameEn,
                    nameHi = product.nameHi,
                    pricingUnit = product.unitEnum,
                    unitPricePaise = product.pricePaise,
                    quantityOrGrams = safeQty,
                    imageKey = product.imageKey
                )
            )
        }
        commitCart(updated)
        val label = PriceCalculator.formatQuantityLabel(product.unitEnum, safeQty, _uiState.value.language)
        emitMessage(
            localized(
                "Added ${product.nameEn} ($label) to cart",
                "${product.nameHi} ($label) कार्ट में जोड़ा गया"
            )
        )
    }

    fun updateCartItemQuantity(itemKey: String, newQuantityOrGrams: Int) {
        val current = _uiState.value.cart
        val target = current.firstOrNull { it.key == itemKey } ?: return
        val updated = if (newQuantityOrGrams <= 0) {
            current.filterNot { it.key == itemKey }
        } else {
            val bounded = if (target.pricingUnit == PricingUnit.PER_KG) {
                newQuantityOrGrams.coerceIn(PriceCalculator.MIN_WEIGHT_GRAMS, PriceCalculator.MAX_WEIGHT_GRAMS)
            } else {
                newQuantityOrGrams.coerceIn(PriceCalculator.MIN_PIECE_QTY, PriceCalculator.MAX_PIECE_QTY)
            }
            current.map { if (it.key == itemKey) it.copy(quantityOrGrams = bounded) else it }
        }
        commitCart(updated)
    }

    fun removeFromCart(itemKey: String) {
        commitCart(_uiState.value.cart.filterNot { it.key == itemKey })
    }

    fun clearCart() {
        commitCart(emptyList())
    }

    private fun commitCart(items: List<CartItem>) {
        hasUserMutatedCart = true
        _uiState.update { it.copy(cart = items) }
        viewModelScope.launch { prefs.saveCart(items) }
    }

    fun setDeliveryMode(mode: DeliveryMode) {
        _uiState.update { state ->
            val adjustedPayment = if (mode == DeliveryMode.PICKUP && state.paymentMethod == PaymentMethod.COD) {
                PaymentMethod.PAY_AT_PICKUP
            } else if (mode == DeliveryMode.DELIVERY && state.paymentMethod == PaymentMethod.PAY_AT_PICKUP) {
                if (state.shopConfig.codEnabled) PaymentMethod.COD else PaymentMethod.WHATSAPP
            } else {
                state.paymentMethod
            }
            state.copy(deliveryMode = mode, paymentMethod = adjustedPayment)
        }
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun updateCustomerName(value: String) {
        _uiState.update { it.copy(customerName = value) }
    }

    fun updateCustomerPhone(value: String) {
        _uiState.update { it.copy(customerPhone = value) }
    }

    fun updateDeliveryAddress(value: String) {
        _uiState.update { it.copy(deliveryAddress = value) }
    }

    fun updateSpecialInstructions(value: String) {
        _uiState.update { it.copy(specialInstructions = value) }
    }

    fun placeOrder(launchWhatsAppAfter: Boolean = false, launchUpiAfter: Boolean = false) {
        val state = _uiState.value
        val validation = CartCalculator.validateCheckout(
            items = state.cart,
            customerName = state.customerName,
            mobileNumber = state.customerPhone,
            deliveryMode = state.deliveryMode,
            deliveryAddress = state.deliveryAddress,
            shopConfig = state.shopConfig
        )
        if (!validation.isValid) {
            emitMessage(
                localized(
                    validation.errorMessageEn ?: "Please check your details.",
                    validation.errorMessageHi ?: "कृपया अपनी जानकारी जाँचें।"
                )
            )
            return
        }

        val totals = state.cartTotals
        val orderNumber = OrderFormatter.generateOrderNumber()
        val summary = CartCalculator.buildItemsSummary(state.cart, AppLanguage.ENGLISH)
        val itemsJson = encodeOrderLineItems(state.cart)
        val order = OrderRecord(
            id = orderNumber,
            userId = state.currentUser?.uid.orEmpty(),
            orderNumber = orderNumber,
            customerName = state.customerName.trim(),
            customerPhone = state.customerPhone.trim(),
            deliveryMode = state.deliveryMode.name,
            deliveryAddress = if (state.deliveryMode == DeliveryMode.DELIVERY) state.deliveryAddress.trim() else "",
            paymentMethod = state.paymentMethod.name,
            paymentVerified = false,
            specialInstructions = state.specialInstructions.trim(),
            status = OrderStatus.PENDING.name,
            subtotalPaise = totals.subtotalPaise,
            packagingChargePaise = totals.packagingChargePaise,
            deliveryChargePaise = totals.deliveryChargePaise,
            grandTotalPaise = totals.grandTotalPaise,
            itemsSummary = summary,
            itemsJson = itemsJson
        )

        val whatsAppMessage = OrderFormatter.buildWhatsAppOrderMessage(
            shopName = state.shopConfig.shopName,
            orderNumber = orderNumber,
            customerName = state.customerName,
            customerPhone = state.customerPhone,
            items = state.cart,
            totals = totals,
            deliveryMode = state.deliveryMode,
            deliveryAddress = state.deliveryAddress,
            paymentMethod = state.paymentMethod,
            specialInstructions = state.specialInstructions,
            language = state.language
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            prefs.saveLastCustomerInfo(state.customerName, state.customerPhone)

            // Save to Firestore if signed in, otherwise store locally for guest history
            val repo = repository
            val signedIn = state.currentUser != null
            if (signedIn && repo != null) {
                val res = repo.createOrder(order)
                if (res.isFailure) {
                    emitMessage(
                        localized(
                            "Could not sync order to cloud. Saved locally — please send on WhatsApp.",
                            "ऑर्डर क्लाउड में सेव नहीं हुआ। लोकल सेव कर दिया गया है — कृपया व्हाट्सऐप पर भेजें।"
                        )
                    )
                    saveGuestOrderLocally(order)
                }
            } else {
                saveGuestOrderLocally(order)
            }

            _uiState.update {
                it.copy(
                    isBusy = false,
                    lastGeneratedOrder = order,
                    lastWhatsAppMessage = whatsAppMessage
                )
            }
            commitCart(emptyList())

            if (launchWhatsAppAfter || state.paymentMethod == PaymentMethod.WHATSAPP) {
                _events.emit(UiEvent.LaunchWhatsApp(state.shopConfig.whatsappNumber, whatsAppMessage))
            } else if (launchUpiAfter || state.paymentMethod == PaymentMethod.UPI) {
                val upiId = state.shopConfig.upiId
                if (upiId.isNotBlank() && upiId.contains("@")) {
                    _events.emit(
                        UiEvent.LaunchUpi(
                            upiId = upiId,
                            shopName = state.shopConfig.shopName,
                            amountPaise = totals.grandTotalPaise,
                            orderNumber = orderNumber
                        )
                    )
                } else {
                    emitMessage(
                        localized(
                            "Order $orderNumber created (Pending). UPI ID not yet configured by shopkeeper.",
                            "ऑर्डर $orderNumber बना (लंबित)। दुकानदार द्वारा यूपीआई आईडी अभी सेट नहीं की गई है।"
                        )
                    )
                }
            } else {
                emitMessage(
                    localized(
                        "Order request $orderNumber created (Pending shopkeeper confirmation).",
                        "ऑर्डर अनुरोध $orderNumber बन गया है (दुकानदार की पुष्टि लंबित)।"
                    )
                )
            }
        }
    }

    private suspend fun saveGuestOrderLocally(order: OrderRecord) {
        val current = _uiState.value.customerOrders
        val updated = listOf(order) + current
        _uiState.update { it.copy(customerOrders = updated) }
        prefs.saveLocalOrders(updated)
    }

    fun repeatOrder(order: OrderRecord) {
        val parsedItems = decodeOrderLineItems(order.itemsJson, _uiState.value.products)
        if (parsedItems.isEmpty()) {
            emitMessage(localized("Unable to repeat this order automatically.", "यह ऑर्डर दोबारा जोड़ा नहीं जा सका।"))
            return
        }
        commitCart(parsedItems)
        emitMessage(
            localized(
                "Added ${parsedItems.size} item(s) from ${order.orderNumber} to cart.",
                "${order.orderNumber} के ${parsedItems.size} आइटम कार्ट में जोड़े गए।"
            )
        )
    }

    fun cancelOrder(order: OrderRecord) {
        if (order.statusEnum != OrderStatus.PENDING) {
            emitMessage(localized("Only pending orders can be cancelled.", "केवल लंबित ऑर्डर ही रद्द किए जा सकते हैं।"))
            return
        }
        val repo = repository
        if (_uiState.value.currentUser != null && repo != null && order.id.isNotBlank() && order.id != order.orderNumber) {
            viewModelScope.launch {
                val res = repo.cancelOrder(order.id)
                if (res.isSuccess) {
                    emitMessage(localized("Order cancelled.", "ऑर्डर रद्द किया गया।"))
                } else {
                    emitMessage(localized("Failed to cancel order.", "ऑर्डर रद्द नहीं हो सका।"))
                }
            }
        } else {
            val updated = _uiState.value.customerOrders.map {
                if (it.orderNumber == order.orderNumber) it.copy(status = OrderStatus.CANCELLED.name) else it
            }
            _uiState.update { it.copy(customerOrders = updated) }
            viewModelScope.launch { prefs.saveLocalOrders(updated) }
            emitMessage(localized("Order marked cancelled locally.", "ऑर्डर रद्द किया गया।"))
        }
    }

    fun submitFeedback(order: OrderRecord, rating: Int, feedback: String) {
        val repo = repository
        if (_uiState.value.currentUser != null && repo != null && order.id.isNotBlank() && order.id != order.orderNumber) {
            viewModelScope.launch {
                val res = repo.submitOrderFeedback(order.id, rating, feedback)
                if (res.isSuccess) {
                    emitMessage(localized("Thank you for your feedback!", "आपकी प्रतिक्रिया के लिए धन्यवाद!"))
                } else {
                    emitMessage(localized("Could not save feedback.", "प्रतिक्रिया सेव नहीं हो सकी।"))
                }
            }
        } else {
            emitMessage(localized("Sign in with Google to submit verified order feedback.", "प्रतिक्रिया देने के लिए Google से साइन-इन करें।"))
        }
    }

    fun saveAddress(label: String, recipient: String, phone: String, addressLine: String, landmark: String) {
        if (recipient.trim().length < 2 || phone.filter { it.isDigit() }.length < 7 || addressLine.trim().length < 5) {
            emitMessage(localized("Please enter valid name, phone, and address.", "कृपया सही नाम, मोबाइल और पता भरें।"))
            return
        }
        val addr = SavedAddress(
            id = "addr_${System.currentTimeMillis()}",
            label = label.trim().ifEmpty { "Home" },
            recipientName = recipient.trim(),
            phone = phone.trim(),
            addressLine = addressLine.trim(),
            landmark = landmark.trim()
        )
        val repo = repository
        if (_uiState.value.currentUser != null && repo != null) {
            viewModelScope.launch {
                val res = repo.saveAddress(addr.copy(id = ""))
                if (res.isSuccess) emitMessage(localized("Address saved.", "पता सेव किया गया।"))
                else emitMessage(localized("Could not save address.", "पता सेव नहीं हुआ।"))
            }
        } else {
            val updated = listOf(addr) + _uiState.value.savedAddresses
            _uiState.update { it.copy(savedAddresses = updated) }
            viewModelScope.launch { prefs.saveLocalAddresses(updated) }
            emitMessage(localized("Address saved on this device.", "पता इस फ़ोन में सेव किया गया।"))
        }
    }

    fun deleteAddress(address: SavedAddress) {
        val repo = repository
        if (_uiState.value.currentUser != null && repo != null && address.id.isNotBlank()) {
            viewModelScope.launch {
                repo.deleteAddress(address.id)
                emitMessage(localized("Address removed.", "पता हटाया गया।"))
            }
        } else {
            val updated = _uiState.value.savedAddresses.filterNot { it.id == address.id }
            _uiState.update { it.copy(savedAddresses = updated) }
            viewModelScope.launch { prefs.saveLocalAddresses(updated) }
        }
    }

    fun submitEnquiry(
        eventType: String,
        name: String,
        phone: String,
        eventDate: String,
        guests: String,
        notes: String
    ) {
        if (name.trim().length < 2 || phone.filter { it.isDigit() }.length < 7) {
            emitMessage(localized("Please enter valid name and mobile number.", "कृपया सही नाम और मोबाइल नंबर भरें।"))
            return
        }
        val repo = repository
        if (_uiState.value.currentUser != null && repo != null) {
            viewModelScope.launch {
                val res = repo.submitEnquiry(
                    EnquiryRecord(
                        eventType = eventType,
                        customerName = name.trim(),
                        phone = phone.trim(),
                        eventDate = eventDate.trim(),
                        estimatedGuests = guests.toLongOrNull() ?: 0L,
                        notes = notes.trim()
                    )
                )
                if (res.isSuccess) {
                    emitMessage(localized("Enquiry submitted! Shopkeeper will contact you.", "पूछताछ भेज दी गई! दुकानदार आपसे संपर्क करेंगे।"))
                } else {
                    emitMessage(localized("Failed to submit enquiry.", "पूछताछ नहीं भेजी जा सकी।"))
                }
            }
        } else {
            // Guest fallback via WhatsApp
            val msg = "Bulk Enquiry - ${_uiState.value.shopConfig.shopName}\n" +
                "Event: $eventType\nName: $name\nPhone: $phone\nDate: $eventDate\nGuests: $guests\nNotes: $notes"
            viewModelScope.launch {
                _events.emit(UiEvent.LaunchWhatsApp(_uiState.value.shopConfig.whatsappNumber, msg))
            }
        }
    }

    // --- ADMIN ACTIONS ---
    fun adminUpsertProduct(product: Product) {
        val repo = repository ?: return
        viewModelScope.launch {
            val res = repo.upsertProductAdmin(product)
            if (res.isSuccess) {
                emitMessage(localized("Product saved.", "प्रोडक्ट सेव किया गया।"))
            } else {
                emitMessage(localized("Admin access required to update products.", "बदलाव के लिए एडमिन अनुमति ज़रूरी है।"))
            }
        }
    }

    fun adminDeleteProduct(productId: String) {
        val repo = repository ?: return
        viewModelScope.launch {
            val res = repo.deleteProductAdmin(productId)
            if (res.isSuccess) emitMessage(localized("Product deleted.", "प्रोडक्ट हटाया गया।"))
            else emitMessage(localized("Failed to delete product.", "प्रोडक्ट नहीं हटाया जा सका।"))
        }
    }

    fun adminUpdateOrderStatus(orderId: String, status: OrderStatus) {
        val repo = repository ?: return
        viewModelScope.launch {
            val res = repo.updateOrderStatusAdmin(orderId, status)
            if (res.isSuccess) emitMessage(localized("Order updated to ${status.labelEn}.", "ऑर्डर स्थिति अपडेट हुई: ${status.labelHi}"))
            else emitMessage(localized("Failed to update order status.", "ऑर्डर स्थिति अपडेट नहीं हुई।"))
        }
    }

    fun adminSaveShopConfig(config: ShopConfig) {
        val repo = repository ?: return
        viewModelScope.launch {
            val res = repo.saveShopConfigAdmin(config)
            if (res.isSuccess) {
                _uiState.update { it.copy(shopConfig = config) }
                emitMessage(localized("Shop settings saved.", "दुकान सेटिंग्स सेव की गईं।"))
            } else {
                emitMessage(localized("Failed to save shop settings.", "सेटिंग्स सेव नहीं हो सकीं।"))
            }
        }
    }

    fun adminSeedDefaultCatalogue() {
        val repo = repository ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = repo.seedCatalogueIfAdmin(ProductCatalogue.defaultProducts)
            _uiState.update { it.copy(isBusy = false) }
            if (res.isSuccess) emitMessage(localized("14 products synced to Firestore!", "सभी 14 प्रोडक्ट्स Firestore में सेव हुए!"))
            else emitMessage(localized("Could not seed catalogue.", "कैटलॉग सिंक नहीं हो सका।"))
        }
    }

    fun clearLastOrderDialog() {
        _uiState.update { it.copy(lastGeneratedOrder = null, lastWhatsAppMessage = null) }
    }

    private fun localized(en: String, hi: String): String =
        if (_uiState.value.language == AppLanguage.HINDI) hi else en

    private fun emitMessage(message: String) {
        _events.tryEmit(UiEvent.Snackbar(message))
    }

    override fun onCleared() {
        super.onCleared()
        auth?.removeAuthStateListener(authStateListener)
        userOrdersJob?.cancel()
        userAddressesJob?.cancel()
        adminOrdersJob?.cancel()
        adminEnquiriesJob?.cancel()
    }

    companion object {
        const val ADMIN_BOOTSTRAP_EMAIL = "mpal99994@gmail.com"

        fun encodeOrderLineItems(items: List<CartItem>): String {
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("productId", item.productId)
                        put("nameEn", item.nameEn)
                        put("nameHi", item.nameHi)
                        put("pricingUnit", item.pricingUnit.name)
                        put("unitPricePaise", item.unitPricePaise)
                        put("quantityOrGrams", item.quantityOrGrams)
                        put("lineTotalPaise", item.lineTotalPaise)
                    }
                )
            }
            return arr.toString()
        }

        fun decodeOrderLineItems(json: String, catalogue: List<Product>): List<CartItem> {
            if (json.isBlank()) return emptyList()
            return try {
                val arr = JSONArray(json)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val pid = obj.optString("productId")
                        val unit = PricingUnit.fromRaw(obj.optString("pricingUnit"))
                        val qty = obj.optInt("quantityOrGrams", 0)
                        if (qty <= 0) continue
                        val liveProduct = catalogue.firstOrNull { it.id == pid }
                        val unitPrice = liveProduct?.pricePaise ?: obj.optLong("unitPricePaise", 0L)
                        add(
                            CartItem(
                                key = CartCalculator.buildCartItemKey(pid, unit, qty),
                                productId = pid,
                                nameEn = liveProduct?.nameEn ?: obj.optString("nameEn"),
                                nameHi = liveProduct?.nameHi ?: obj.optString("nameHi"),
                                pricingUnit = unit,
                                unitPricePaise = unitPrice,
                                quantityOrGrams = qty,
                                imageKey = liveProduct?.imageKey ?: "sweets_kaju"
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
