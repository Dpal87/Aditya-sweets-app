package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FirestoreRepository
import com.example.data.LocalPreferencesStore
import com.example.data.OrderNotifications
import com.example.data.PlatformIntents
import com.example.domain.AppLanguage
import com.example.domain.PriceCalculator
import com.example.domain.Product
import com.example.ui.ShopViewModel
import com.example.ui.UiEvent
import com.example.ui.components.WeightAndPriceCalculatorSheet
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.AdityaSweetsTheme
import kotlinx.coroutines.launch
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class MainTab(
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME("Home", "होम", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    MENU("Menu", "मेन्यू", Icons.Filled.RestaurantMenu, Icons.Outlined.RestaurantMenu, "nav_menu"),
    CART("Cart", "कार्ट", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "nav_cart"),
    ORDERS("Orders", "ऑर्डर", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders"),
    PROFILE("Profile", "प्रोफ़ाइल", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        OrderNotifications.ensureChannel(this)
        setContent {
            AdityaSweetsTheme {
                AdityaSweetsApp()
            }
        }
    }
}

@Composable
fun AdityaSweetsApp() {
    val context = LocalContext.current
    val viewModel: ShopViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "Missing APPLICATION_KEY" }
                val prefs = LocalPreferencesStore(app)
                val repo = try {
                    val dbId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(dbId)
                    FirestoreRepository(db, Firebase.auth)
                } catch (_: Exception) {
                    null
                }
                val auth = try {
                    Firebase.auth
                } catch (_: Exception) {
                    null
                }
                ShopViewModel(app, prefs, repo, auth)
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var showAdminScreen by remember { mutableStateOf(false) }
    var selectedProductForSheet by remember { mutableStateOf<Product?>(null) }

    // Graceful runtime POST_NOTIFICATIONS request for order status updates on Android 13+
    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> snackbarHostState.showSnackbar(event.message)
                is UiEvent.LaunchWhatsApp -> PlatformIntents.openWhatsApp(context, event.number, event.message)
                is UiEvent.LaunchUpi -> PlatformIntents.openUpiPayment(
                    context = context,
                    upiId = event.upiId,
                    shopName = event.shopName,
                    amountPaise = event.amountPaise,
                    orderNumber = event.orderNumber
                )
            }
        }
    }

    if (showAdminScreen) {
        Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            AdminScreen(
                state = state,
                onBack = { showAdminScreen = false },
                onUpsertProduct = viewModel::adminUpsertProduct,
                onDeleteProduct = viewModel::adminDeleteProduct,
                onUpdateOrderStatus = viewModel::adminUpdateOrderStatus,
                onSaveShopConfig = viewModel::adminSaveShopConfig,
                onSeedCatalogue = viewModel::adminSeedDefaultCatalogue,
                onExportSalesCsv = { csv -> PlatformIntents.shareText(context, csv, "Export Sales CSV") }
            )
        }
        return
    }

    val isHi = state.language == AppLanguage.HINDI
    val shareProduct: (Product) -> Unit = { product ->
        val text = "${product.nameEn} (${product.nameHi})\n" +
            "${PriceCalculator.formatRupees(product.pricePaise)} ${product.unitEnum.shortEn}\n" +
            "${product.descriptionEn}\n— ${state.shopConfig.shopName}"
        PlatformIntents.shareText(context, text, "Share ${product.nameEn}")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    NavTabIcon(tab, selected, state.cart.size)
                                },
                                label = {
                                    Text(if (isHi) tab.labelHi else tab.labelEn, maxLines = 1)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = { NavTabIcon(tab, selected, state.cart.size) },
                                label = { Text(if (isHi) tab.labelHi else tab.labelEn) },
                                modifier = Modifier.testTag("${tab.tag}_rail")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeTab) {
                        MainTab.HOME -> HomeScreen(
                            state = state,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onSearchChange = viewModel::updateSearch,
                            onOpenMenu = { cat, favOnly ->
                                viewModel.selectCategory(cat)
                                if (favOnly != state.onlyFavourites) viewModel.toggleOnlyFavourites()
                                activeTab = MainTab.MENU
                            },
                            onSelectProduct = { selectedProductForSheet = it },
                            onToggleFavourite = viewModel::toggleFavourite,
                            onShareProduct = shareProduct,
                            onQuickWhatsApp = {
                                val msg = if (state.cart.isNotEmpty()) {
                                    "Namaste ${state.shopConfig.shopName}, I would like to place an order from my cart."
                                } else {
                                    "Namaste ${state.shopConfig.shopName}, I would like to order sweets / namkeen."
                                }
                                PlatformIntents.openWhatsApp(context, state.shopConfig.whatsappNumber, msg)
                            },
                            onCallShop = { PlatformIntents.dialPhone(context, state.shopConfig.phoneNumber) },
                            onOpenMaps = { PlatformIntents.openMaps(context, state.shopConfig.mapsUrl, state.shopConfig.address) },
                            onOpenBulkEnquiry = { activeTab = MainTab.PROFILE }
                        )

                        MainTab.MENU -> MenuScreen(
                            state = state,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onSearchChange = viewModel::updateSearch,
                            onSelectCategory = viewModel::selectCategory,
                            onToggleOnlyInStock = viewModel::toggleOnlyInStock,
                            onToggleOnlyFavourites = viewModel::toggleOnlyFavourites,
                            onToggleFavourite = viewModel::toggleFavourite,
                            onSelectProduct = { selectedProductForSheet = it },
                            onShareProduct = shareProduct
                        )

                        MainTab.CART -> CartScreen(
                            state = state,
                            onUpdateQuantity = viewModel::updateCartItemQuantity,
                            onRemoveItem = viewModel::removeFromCart,
                            onClearCart = viewModel::clearCart,
                            onSelectDeliveryMode = viewModel::setDeliveryMode,
                            onSelectPaymentMethod = viewModel::setPaymentMethod,
                            onCustomerNameChange = viewModel::updateCustomerName,
                            onCustomerPhoneChange = viewModel::updateCustomerPhone,
                            onDeliveryAddressChange = viewModel::updateDeliveryAddress,
                            onInstructionsChange = viewModel::updateSpecialInstructions,
                            onPlaceOrder = { launchWa, launchUpi -> viewModel.placeOrder(launchWa, launchUpi) },
                            onExploreMenu = { activeTab = MainTab.MENU },
                            onShareInvoice = { invoice -> PlatformIntents.shareText(context, invoice, "Share Invoice") },
                            onSendWhatsAppMessage = { msg -> PlatformIntents.openWhatsApp(context, state.shopConfig.whatsappNumber, msg) },
                            onLaunchUpiForLastOrder = {
                                val ord = state.lastGeneratedOrder ?: return@CartScreen
                                PlatformIntents.openUpiPayment(
                                    context,
                                    state.shopConfig.upiId,
                                    state.shopConfig.shopName,
                                    ord.grandTotalPaise,
                                    ord.orderNumber
                                )
                            },
                            onDismissOrderDialog = {
                                viewModel.clearLastOrderDialog()
                                activeTab = MainTab.ORDERS
                            }
                        )

                        MainTab.ORDERS -> OrdersScreen(
                            state = state,
                            onRepeatOrder = {
                                viewModel.repeatOrder(it)
                                activeTab = MainTab.CART
                            },
                            onCancelOrder = viewModel::cancelOrder,
                            onShareInvoice = { invoice -> PlatformIntents.shareText(context, invoice, "Share Receipt") },
                            onSubmitFeedback = viewModel::submitFeedback,
                            onExploreMenu = { activeTab = MainTab.MENU }
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            state = state,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onOpenAdminPanel = { showAdminScreen = true },
                            onSaveAddress = viewModel::saveAddress,
                            onDeleteAddress = viewModel::deleteAddress,
                            onSubmitEnquiry = viewModel::submitEnquiry,
                            onOpenMaps = { PlatformIntents.openMaps(context, state.shopConfig.mapsUrl, state.shopConfig.address) },
                            onCallShop = { PlatformIntents.dialPhone(context, state.shopConfig.phoneNumber) },
                            onShowMessage = { msg ->
                                coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                }
            }
        }
    }

    selectedProductForSheet?.let { product ->
        WeightAndPriceCalculatorSheet(
            product = product,
            language = state.language,
            onDismiss = { selectedProductForSheet = null },
            onAddToCart = { qty ->
                viewModel.addToCart(product, qty)
                selectedProductForSheet = null
            }
        )
    }
}

@Composable
private fun NavTabIcon(tab: MainTab, selected: Boolean, cartCount: Int) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab == MainTab.CART && cartCount > 0) {
        BadgedBox(badge = { Badge { Text("$cartCount") } }) {
            Icon(icon, contentDescription = tab.labelEn)
        }
    } else {
        Icon(icon, contentDescription = tab.labelEn)
    }
}
