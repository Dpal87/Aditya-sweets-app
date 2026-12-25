package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.OrderFormatter
import com.example.domain.OrderStatus
import com.example.domain.PriceCalculator
import com.example.domain.PricingUnit
import com.example.domain.Product
import com.example.domain.ProductCategory
import com.example.domain.ShopConfig
import com.example.ui.ShopUiState
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.ProductPhoto
import com.example.ui.theme.CardamomGreen
import com.example.ui.theme.ErrorCrimson
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    state: ShopUiState,
    onBack: () -> Unit,
    onUpsertProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSaveShopConfig: (ShopConfig) -> Unit,
    onSeedCatalogue: () -> Unit,
    onExportSalesCsv: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val isHi = state.language == AppLanguage.HINDI
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showAddProductDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text(if (isHi) "एडमिन डैशबोर्ड" else "Shopkeeper Admin") },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        if (!state.isAdmin) {
            // Strict Admin Gate (no hardcoded admin passwords or credentials!)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.size(88.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isHi) "केवल अधिकृत दुकानदार के लिए" else "Admin Access Required",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isHi) {
                        "सुरक्षा कारणों से यह पैनल केवल सत्यापित एडमिन Google खाते के लिए खुला है। प्रोफ़ाइल टैब से अपने एडमिन खाते से साइन-इन करें।"
                    } else {
                        "For security, this dashboard is protected by Firebase rules and only accessible to verified shopkeeper admin accounts. No admin credentials are stored in the app."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onBack, modifier = Modifier.height(48.dp)) {
                    Text(if (isHi) "वापस जाएं" else "Return to Profile")
                }
            }
            return@Column
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(if (isHi) "ऑर्डर" else "Orders") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(if (isHi) "प्रोडक्ट्स" else "Products") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(if (isHi) "बिक्री" else "Sales") })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text(if (isHi) "सेटिंग्स" else "Settings") })
        }

        when (selectedTab) {
            0 -> AdminOrdersTab(state, onUpdateOrderStatus, onExportSalesCsv)
            1 -> AdminProductsTab(
                state = state,
                onAddClick = { showAddProductDialog = true },
                onEditClick = { editingProduct = it },
                onToggleStock = { product -> onUpsertProduct(product.copy(inStock = !product.inStock)) },
                onDeleteClick = { onDeleteProduct(it.id) },
                onSeedCatalogue = onSeedCatalogue
            )
            2 -> AdminSalesTab(state, onExportSalesCsv)
            3 -> AdminSettingsTab(state.shopConfig, state.language, onSaveShopConfig)
        }
    }

    if (showAddProductDialog || editingProduct != null) {
        ProductEditorDialog(
            existing = editingProduct,
            language = state.language,
            onDismiss = {
                showAddProductDialog = false
                editingProduct = null
            },
            onSave = { prod ->
                onUpsertProduct(prod)
                showAddProductDialog = false
                editingProduct = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOrdersTab(
    state: ShopUiState,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onExportCsv: (String) -> Unit
) {
    val isHi = state.language == AppLanguage.HINDI
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedButton(
                onClick = { onExportCsv(OrderFormatter.buildSalesCsv(state.adminOrders)) },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isHi) "ऑर्डर रिपोर्ट (CSV) एक्सपोर्ट करें" else "Export Orders Report (CSV)")
            }
        }
        if (state.adminOrders.isEmpty()) {
            item {
                Text(
                    text = if (isHi) "अभी कोई क्लाउड ऑर्डर नहीं मिला।" else "No cloud orders received yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        } else {
            items(state.adminOrders, key = { it.id.ifBlank { it.orderNumber } }) { order ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            OrderStatusBadge(order.statusEnum, state.language)
                        }
                        Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                        Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${PriceCalculator.formatRupees(order.grandTotalPaise)} • ${order.deliveryModeEnum.labelEn} • ${order.paymentMethodEnum.labelEn}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OrderStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = order.statusEnum == status,
                                    onClick = { onUpdateOrderStatus(order.id, status) },
                                    label = { Text(if (isHi) status.labelHi else status.labelEn) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminProductsTab(
    state: ShopUiState,
    onAddClick: () -> Unit,
    onEditClick: (Product) -> Unit,
    onToggleStock: (Product) -> Unit,
    onDeleteClick: (Product) -> Unit,
    onSeedCatalogue: () -> Unit
) {
    val isHi = state.language == AppLanguage.HINDI
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onAddClick, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHi) "नया प्रोडक्ट" else "Add Product")
                }
                OutlinedButton(onClick = onSeedCatalogue, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHi) "14 सिंक करें" else "Sync Default 14")
                }
            }
        }
        items(state.products, key = { it.id }) { product ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductPhoto(
                        imageKey = product.imageKey,
                        contentDescription = product.nameEn,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.nameEn, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${PriceCalculator.formatRupees(product.pricePaise)} ${product.unitEnum.shortEn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Switch(
                        checked = product.inStock,
                        onCheckedChange = { onToggleStock(product) }
                    )
                    IconButton(onClick = { onEditClick(product) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit product")
                    }
                    IconButton(onClick = { onDeleteClick(product) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete product", tint = ErrorCrimson)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSalesTab(state: ShopUiState, onExportCsv: (String) -> Unit) {
    val validOrders = state.adminOrders.filter { it.statusEnum != OrderStatus.CANCELLED }
    val calNow = Calendar.getInstance()
    val todayYear = calNow.get(Calendar.YEAR)
    val todayDay = calNow.get(Calendar.DAY_OF_YEAR)
    val todayMonth = calNow.get(Calendar.MONTH)

    val dailySales = validOrders.filter {
        val ts = it.createdAt?.toDate() ?: return@filter false
        val c = Calendar.getInstance().apply { time = ts }
        c.get(Calendar.YEAR) == todayYear && c.get(Calendar.DAY_OF_YEAR) == todayDay
    }.sumOf { it.grandTotalPaise }

    val monthlySales = validOrders.filter {
        val ts = it.createdAt?.toDate() ?: return@filter false
        val c = Calendar.getInstance().apply { time = ts }
        c.get(Calendar.YEAR) == todayYear && c.get(Calendar.MONTH) == todayMonth
    }.sumOf { it.grandTotalPaise }

    val totalSales = validOrders.sumOf { it.grandTotalPaise }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SalesStatCard("Today's Sales", PriceCalculator.formatRupees(dailySales))
        SalesStatCard("This Month's Sales", PriceCalculator.formatRupees(monthlySales))
        SalesStatCard("All-Time Orders (${validOrders.size})", PriceCalculator.formatRupees(totalSales))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Bulk Enquiries Received: ${state.adminEnquiries.size}",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { onExportCsv(OrderFormatter.buildSalesCsv(state.adminOrders)) },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Export Sales CSV Report")
        }
    }
}

@Composable
private fun SalesStatCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineLarge, color = CardamomGreen, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminSettingsTab(
    config: ShopConfig,
    language: AppLanguage,
    onSave: (ShopConfig) -> Unit
) {
    var shopName by remember(config) { mutableStateOf(config.shopName) }
    var address by remember(config) { mutableStateOf(config.address) }
    var phone by remember(config) { mutableStateOf(config.phoneNumber) }
    var whatsapp by remember(config) { mutableStateOf(config.whatsappNumber) }
    var hours by remember(config) { mutableStateOf(config.openingHours) }
    var upiId by remember(config) { mutableStateOf(config.upiId) }
    var mapsUrl by remember(config) { mutableStateOf(config.mapsUrl) }
    var bannerEn by remember(config) { mutableStateOf(config.festivalBannerEn) }
    var bannerHi by remember(config) { mutableStateOf(config.festivalBannerHi) }
    var packagingText by remember(config) { mutableStateOf((config.packagingChargePaise / 100L).toString()) }
    var deliveryText by remember(config) { mutableStateOf((config.deliveryChargePaise / 100L).toString()) }
    var freeAboveText by remember(config) { mutableStateOf((config.freeDeliveryAbovePaise / 100L).toString()) }
    var deliveryEnabled by remember(config) { mutableStateOf(config.deliveryEnabled) }
    var codEnabled by remember(config) { mutableStateOf(config.codEnabled) }
    var upiEnabled by remember(config) { mutableStateOf(config.upiEnabled) }
    var packagingEnabled by remember(config) { mutableStateOf(config.packagingEnabled) }
    var loyaltyEnabled by remember(config) { mutableStateOf(config.loyaltyEnabled) }
    var loyaltyRateText by remember(config) { mutableStateOf(config.loyaltyPointsPer100.toString()) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(shopName, { shopName = it }, label = { Text("Shop Name") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(address, { address = it }, label = { Text("Shop Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(whatsapp, { whatsapp = it }, label = { Text("WhatsApp Number (with 91)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(hours, { hours = it }, label = { Text("Opening Hours") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(upiId, { upiId = it }, label = { Text("Merchant UPI ID (e.g. shop@upi)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(mapsUrl, { mapsUrl = it }, label = { Text("Google Maps Link") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(bannerEn, { bannerEn = it }, label = { Text("Festival Offer Banner (English)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(bannerHi, { bannerHi = it }, label = { Text("Festival Offer Banner (Hindi)") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    packagingText, { packagingText = it.filter(Char::isDigit) },
                    label = { Text("Packaging (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    deliveryText, { deliveryText = it.filter(Char::isDigit) },
                    label = { Text("Delivery (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            OutlinedTextField(
                freeAboveText, { freeAboveText = it.filter(Char::isDigit) },
                label = { Text("Free Delivery Above (₹, 0 = off)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item { ToggleRow("Enable Home Delivery", deliveryEnabled) { deliveryEnabled = it } }
        item { ToggleRow("Enable Cash on Delivery (COD)", codEnabled) { codEnabled = it } }
        item { ToggleRow("Enable UPI Payment Option", upiEnabled) { upiEnabled = it } }
        item { ToggleRow("Apply Packaging Charge", packagingEnabled) { packagingEnabled = it } }
        item { ToggleRow("Enable Loyalty Rewards", loyaltyEnabled) { loyaltyEnabled = it } }
        if (loyaltyEnabled) {
            item {
                OutlinedTextField(
                    loyaltyRateText, { loyaltyRateText = it.filter(Char::isDigit) },
                    label = { Text("Points per ₹100 spent") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            Button(
                onClick = {
                    onSave(
                        config.copy(
                            shopName = shopName.trim().ifEmpty { "Aditya Sweets & Namkeen" },
                            address = address.trim(),
                            phoneNumber = phone.trim(),
                            whatsappNumber = whatsapp.trim(),
                            openingHours = hours.trim(),
                            upiId = upiId.trim(),
                            mapsUrl = mapsUrl.trim(),
                            festivalBannerEn = bannerEn.trim(),
                            festivalBannerHi = bannerHi.trim(),
                            packagingChargePaise = (packagingText.toLongOrNull() ?: 0L) * 100L,
                            deliveryChargePaise = (deliveryText.toLongOrNull() ?: 0L) * 100L,
                            freeDeliveryAbovePaise = (freeAboveText.toLongOrNull() ?: 0L) * 100L,
                            deliveryEnabled = deliveryEnabled,
                            codEnabled = codEnabled,
                            upiEnabled = upiEnabled,
                            packagingEnabled = packagingEnabled,
                            loyaltyEnabled = loyaltyEnabled,
                            loyaltyPointsPer100 = loyaltyRateText.toLongOrNull() ?: 0L
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_save_config_btn")
            ) {
                Text(if (language == AppLanguage.HINDI) "सेटिंग्स सेव करें" else "Save Shop Settings")
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ProductEditorDialog(
    existing: Product?,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var nameEn by remember { mutableStateOf(existing?.nameEn.orEmpty()) }
    var nameHi by remember { mutableStateOf(existing?.nameHi.orEmpty()) }
    var priceRupees by remember { mutableStateOf(existing?.let { PriceCalculator.formatAmountPlainDecimal(it.pricePaise).removeSuffix(".00") }.orEmpty()) }
    var category by remember { mutableStateOf(existing?.categoryEnum ?: ProductCategory.SWEETS) }
    var unit by remember { mutableStateOf(existing?.unitEnum ?: PricingUnit.PER_KG) }
    var descEn by remember { mutableStateOf(existing?.descriptionEn.orEmpty()) }
    var descHi by remember { mutableStateOf(existing?.descriptionHi.orEmpty()) }
    var imageKey by remember { mutableStateOf(existing?.imageKey ?: "sweets_kaju") }
    var inStock by remember { mutableStateOf(existing?.inStock ?: true) }
    var sampleImage by remember { mutableStateOf(existing?.sampleImage ?: false) }

    // Zero-permission Android Photo Picker (Google Play compliant!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageKey = uri.toString()
            sampleImage = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Product" else "Edit Product") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(nameEn, { nameEn = it }, label = { Text("Name (English) *") }, singleLine = true)
                OutlinedTextField(nameHi, { nameHi = it }, label = { Text("Name (Hindi) *") }, singleLine = true)
                OutlinedTextField(
                    priceRupees, { priceRupees = it },
                    label = { Text("Price (₹ per kg / piece) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProductCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.titleEn.split(" ").first()) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PricingUnit.entries.forEach { u ->
                        FilterChip(
                            selected = unit == u,
                            onClick = { unit = u },
                            label = { Text(u.shortEn) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                OutlinedTextField(descEn, { descEn = it }, label = { Text("Description (EN)") }, maxLines = 2)
                OutlinedTextField(descHi, { descHi = it }, label = { Text("Description (HI)") }, maxLines = 2)
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == AppLanguage.HINDI) "फ़ोटो चुनें" else "Pick Product Photo")
                }
                ToggleRow("In Stock", inStock) { inStock = it }
            }
        },
        confirmButton = {
            Button(onClick = {
                val paise = PriceCalculator.parseRupeesToPaise(priceRupees) ?: return@Button
                if (nameEn.isBlank() || nameHi.isBlank() || paise <= 0L) return@Button
                onSave(
                    Product(
                        id = existing?.id.orEmpty(),
                        nameEn = nameEn.trim(),
                        nameHi = nameHi.trim(),
                        category = category.name,
                        pricingUnit = unit.name,
                        pricePaise = paise,
                        descriptionEn = descEn.trim(),
                        descriptionHi = descHi.trim(),
                        imageKey = imageKey,
                        inStock = inStock,
                        featured = existing?.featured ?: false,
                        bestSeller = existing?.bestSeller ?: false,
                        sampleImage = sampleImage,
                        sortOrder = existing?.sortOrder ?: 99L
                    )
                )
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
