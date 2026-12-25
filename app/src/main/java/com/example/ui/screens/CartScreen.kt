package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.CartItem
import com.example.domain.DeliveryMode
import com.example.domain.OrderFormatter
import com.example.domain.PaymentMethod
import com.example.domain.PriceCalculator
import com.example.domain.PricingUnit
import com.example.ui.ShopUiState
import com.example.ui.components.ProductPhoto
import com.example.ui.theme.CardamomContainer
import com.example.ui.theme.CardamomGreen
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartScreen(
    state: ShopUiState,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onSelectDeliveryMode: (DeliveryMode) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerPhoneChange: (String) -> Unit,
    onDeliveryAddressChange: (String) -> Unit,
    onInstructionsChange: (String) -> Unit,
    onPlaceOrder: (launchWhatsApp: Boolean, launchUpi: Boolean) -> Unit,
    onExploreMenu: () -> Unit,
    onShareInvoice: (String) -> Unit,
    onSendWhatsAppMessage: (String) -> Unit,
    onLaunchUpiForLastOrder: () -> Unit,
    onDismissOrderDialog: () -> Unit
) {
    val lang = state.language
    val isHi = lang == AppLanguage.HINDI
    val totals = state.cartTotals

    // Order Confirmation Summary Dialog (never falsely claims payment/order is verified!)
    val createdOrder = state.lastGeneratedOrder
    if (createdOrder != null) {
        val waMsg = state.lastWhatsAppMessage.orEmpty()
        AlertDialog(
            onDismissRequest = onDismissOrderDialog,
            icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CardamomGreen, modifier = Modifier.size(36.dp)) },
            title = {
                Text(if (isHi) "ऑर्डर अनुरोध तैयार है" else "Order Request Created")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${if (isHi) "ऑर्डर नंबर" else "Order No"}: ${createdOrder.orderNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${if (isHi) "कुल राशि" else "Total Bill"}: ${PriceCalculator.formatRupees(createdOrder.grandTotalPaise)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Surface(color = GoldContainer, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = if (isHi) {
                                "स्थिति: लंबित। दुकानदार द्वारा स्वीकार और भुगतान जाँचने के बाद ही ऑर्डर कन्फर्म माना जाएगा।"
                            } else {
                                "Status: Pending. Confirmation and payment verification happen only after the shopkeeper accepts your order."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = OnGoldContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Button(
                        onClick = { onSendWhatsAppMessage(waMsg) },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHi) "व्हाट्सऐप पर भेजें" else "Send on WhatsApp")
                    }
                    if (createdOrder.paymentMethodEnum == PaymentMethod.UPI && state.shopConfig.upiId.isNotBlank()) {
                        OutlinedButton(
                            onClick = onLaunchUpiForLastOrder,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(if (isHi) "UPI ऐप से भुगतान करें" else "Open UPI App")
                        }
                    }
                    OutlinedButton(
                        onClick = { onShareInvoice(OrderFormatter.buildInvoiceText(createdOrder, state.shopConfig)) },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHi) "रसीद शेयर करें" else "Share Receipt")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissOrderDialog) {
                    Text(if (isHi) "ठीक है" else "Done")
                }
            }
        )
    }

    if (state.cart.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.size(96.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = if (isHi) "आपका कार्ट खाली है" else "Your Cart is Empty",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isHi) "ताज़ी मिठाइयाँ, नमकीन या गरमा गरम समोसे जोड़ें।" else "Add freshly prepared sweets, namkeen, or hot samosas to begin your order.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onExploreMenu,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(50.dp).testTag("empty_cart_explore_btn")
            ) {
                Text(if (isHi) "मेन्यू देखें" else "Browse Menu")
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHi) "आपका कार्ट (${state.cart.size})" else "Your Cart (${state.cart.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onClearCart) {
                    Text(if (isHi) "खाली करें" else "Clear All", color = ErrorCrimson)
                }
            }
        }

        // Cart Items
        items(state.cart, key = { it.key }) { item ->
            CartItemRow(
                item = item,
                language = lang,
                onDecrease = {
                    val step = if (item.pricingUnit == PricingUnit.PER_KG) 250 else 1
                    onUpdateQuantity(item.key, item.quantityOrGrams - step)
                },
                onIncrease = {
                    val step = if (item.pricingUnit == PricingUnit.PER_KG) 250 else 1
                    onUpdateQuantity(item.key, item.quantityOrGrams + step)
                },
                onRemove = { onRemoveItem(item.key) }
            )
        }

        // Delivery Mode Selector
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isHi) "ऑर्डर कैसे लेना चाहेंगे?" else "Pickup or Delivery",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = state.deliveryMode == DeliveryMode.PICKUP,
                            onClick = { onSelectDeliveryMode(DeliveryMode.PICKUP) },
                            leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            label = { Text(if (isHi) DeliveryMode.PICKUP.labelHi else DeliveryMode.PICKUP.labelEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("mode_pickup_chip")
                        )
                        FilterChip(
                            selected = state.deliveryMode == DeliveryMode.DELIVERY,
                            enabled = state.shopConfig.deliveryEnabled,
                            onClick = { onSelectDeliveryMode(DeliveryMode.DELIVERY) },
                            leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            label = { Text(if (isHi) DeliveryMode.DELIVERY.labelHi else DeliveryMode.DELIVERY.labelEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("mode_delivery_chip")
                        )
                    }
                    if (!state.shopConfig.deliveryEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isHi) "होम डिलीवरी अभी दुकानदार द्वारा बंद है।" else "Home delivery is currently paused by the shopkeeper.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorCrimson
                        )
                    }
                }
            }
        }

        // Customer Details
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHi) "ग्राहक विवरण" else "Customer Details",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (state.savedAddresses.isNotEmpty() && state.deliveryMode == DeliveryMode.DELIVERY) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.savedAddresses, key = { it.id }) { addr ->
                                AssistChip(
                                    onClick = {
                                        onCustomerNameChange(addr.recipientName)
                                        onCustomerPhoneChange(addr.phone)
                                        onDeliveryAddressChange(
                                            if (addr.landmark.isNotBlank()) "${addr.addressLine}, Near ${addr.landmark}" else addr.addressLine
                                        )
                                    },
                                    label = { Text(addr.label) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = state.customerName,
                        onValueChange = onCustomerNameChange,
                        label = { Text(if (isHi) "पूरा नाम *" else "Full Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                    )
                    OutlinedTextField(
                        value = state.customerPhone,
                        onValueChange = { if (it.length <= 13) onCustomerPhoneChange(it) },
                        label = { Text(if (isHi) "मोबाइल नंबर (10 अंक) *" else "Mobile Number (10 digits) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input")
                    )
                    if (state.deliveryMode == DeliveryMode.DELIVERY) {
                        OutlinedTextField(
                            value = state.deliveryAddress,
                            onValueChange = onDeliveryAddressChange,
                            label = { Text(if (isHi) "डिलीवरी पता *" else "Delivery Address *") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                        )
                    }
                    OutlinedTextField(
                        value = state.specialInstructions,
                        onValueChange = onInstructionsChange,
                        label = { Text(if (isHi) "विशेष निर्देश (वैकल्पिक)" else "Special Instructions (Optional)") },
                        placeholder = { Text(if (isHi) "जैसे: कम मीठा, गिफ्ट बॉक्स में पैक करें" else "e.g., Less sweet, pack in gift box") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_notes_input")
                    )
                }
            }
        }

        // Payment Preference
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isHi) "भुगतान विकल्प" else "Payment Preference",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val availableMethods = buildList {
                            add(PaymentMethod.WHATSAPP)
                            if (state.deliveryMode == DeliveryMode.PICKUP) add(PaymentMethod.PAY_AT_PICKUP)
                            if (state.deliveryMode == DeliveryMode.DELIVERY && state.shopConfig.codEnabled) add(PaymentMethod.COD)
                            if (state.shopConfig.upiEnabled && state.shopConfig.upiId.isNotBlank()) add(PaymentMethod.UPI)
                        }
                        availableMethods.forEach { method ->
                            FilterChip(
                                selected = state.paymentMethod == method,
                                onClick = { onSelectPaymentMethod(method) },
                                label = { Text(if (isHi) method.labelHi else method.labelEn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bill Breakdown
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHi) "बिल विवरण" else "Item-wise Bill",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    state.cart.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.localizedName(lang)} (${PriceCalculator.formatQuantityLabel(item.pricingUnit, item.quantityOrGrams, lang)})",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = PriceCalculator.formatRupees(item.lineTotalPaise),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    BillRow(
                        label = if (isHi) "उप-कुल (Subtotal)" else "Subtotal",
                        amount = PriceCalculator.formatRupees(totals.subtotalPaise)
                    )
                    if (totals.packagingChargePaise > 0L) {
                        BillRow(
                            label = if (isHi) "पैकेजिंग शुल्क" else "Packaging Charge",
                            amount = PriceCalculator.formatRupees(totals.packagingChargePaise)
                        )
                    }
                    if (state.deliveryMode == DeliveryMode.DELIVERY) {
                        BillRow(
                            label = if (isHi) "डिलीवरी शुल्क" else "Delivery Charge",
                            amount = if (totals.qualifiesForFreeDelivery || totals.deliveryChargePaise == 0L) {
                                if (isHi) "निःशुल्क" else "FREE"
                            } else {
                                PriceCalculator.formatRupees(totals.deliveryChargePaise)
                            },
                            highlightGreen = totals.qualifiesForFreeDelivery || totals.deliveryChargePaise == 0L
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHi) "कुल बिल" else "Grand Total",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = PriceCalculator.formatRupees(totals.grandTotalPaise),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("cart_grand_total")
                        )
                    }
                    if (totals.estimatedLoyaltyPoints > 0L) {
                        Surface(color = CardamomContainer, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = if (isHi) {
                                    "इस ऑर्डर पर अनुमानित रिवार्ड पॉइंट्स: ${totals.estimatedLoyaltyPoints}"
                                } else {
                                    "Estimated loyalty points: ${totals.estimatedLoyaltyPoints}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CardamomGreen,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Verification disclaimer
        item {
            Surface(color = GoldContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = OnGoldContainer, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHi) {
                            "यह ऑर्डर अनुरोध दुकानदार की पुष्टि के बाद ही पक्का होगा। बिना जाँच के भुगतान को पूर्ण नहीं माना जाता।"
                        } else {
                            "Orders are submitted as pending requests and are confirmed only after the shopkeeper reviews and verifies payment."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OnGoldContainer
                    )
                }
            }
        }

        // Action CTAs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onPlaceOrder(true, false) },
                    enabled = !state.isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("checkout_whatsapp_btn")
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHi) "व्हाट्सऐप पर ऑर्डर भेजें • ${PriceCalculator.formatRupees(totals.grandTotalPaise)}"
                        else "Order on WhatsApp • ${PriceCalculator.formatRupees(totals.grandTotalPaise)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Button(
                    onClick = { onPlaceOrder(false, state.paymentMethod == PaymentMethod.UPI) },
                    enabled = !state.isBusy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("checkout_place_order_btn")
                ) {
                    Text(
                        text = if (isHi) "ऑर्डर अनुरोध दर्ज करें" else "Place Order Request",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    language: AppLanguage,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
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
                imageKey = item.imageKey,
                contentDescription = item.localizedName(language),
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.localizedName(language), style = MaterialTheme.typography.titleSmall)
                Text(
                    text = PriceCalculator.formatQuantityLabel(item.pricingUnit, item.quantityOrGrams, language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = PriceCalculator.formatRupees(item.lineTotalPaise),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrease, modifier = Modifier.testTag("cart_minus_${item.key}")) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                }
                IconButton(onClick = onIncrease, modifier = Modifier.testTag("cart_plus_${item.key}")) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase")
                }
                IconButton(onClick = onRemove, modifier = Modifier.testTag("cart_remove_${item.key}")) {
                    Icon(Icons.Filled.Delete, contentDescription = "Remove item", tint = ErrorCrimson)
                }
            }
        }
    }
}

@Composable
private fun BillRow(label: String, amount: String, highlightGreen: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (highlightGreen) CardamomGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}
