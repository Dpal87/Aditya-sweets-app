package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.OrderFormatter
import com.example.domain.OrderRecord
import com.example.domain.OrderStatus
import com.example.domain.PriceCalculator
import com.example.ui.ShopUiState
import com.example.ui.components.OrderStatusBadge
import com.example.ui.theme.CardamomGreen
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SaffronPrimary

@Composable
fun OrdersScreen(
    state: ShopUiState,
    onRepeatOrder: (OrderRecord) -> Unit,
    onCancelOrder: (OrderRecord) -> Unit,
    onShareInvoice: (String) -> Unit,
    onSubmitFeedback: (OrderRecord, Int, String) -> Unit,
    onExploreMenu: () -> Unit
) {
    val lang = state.language
    val isHi = lang == AppLanguage.HINDI
    var feedbackOrder by remember { mutableStateOf<OrderRecord?>(null) }
    var rating by remember { mutableIntStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }

    feedbackOrder?.let { target ->
        AlertDialog(
            onDismissRequest = { feedbackOrder = null },
            title = { Text(if (isHi) "ऑर्डर रेट करें" else "Rate Your Order") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(target.orderNumber, style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Filled.Star else Icons.Filled.StarBorder,
                                    contentDescription = "Rate $star star",
                                    tint = SaffronPrimary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        label = { Text(if (isHi) "आपका अनुभव" else "Your feedback") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitFeedback(target, rating, feedbackText)
                    feedbackOrder = null
                    feedbackText = ""
                }) {
                    Text(if (isHi) "भेजें" else "Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { feedbackOrder = null }) {
                    Text(if (isHi) "बंद करें" else "Cancel")
                }
            }
        )
    }

    if (state.customerOrders.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isHi) "अभी कोई ऑर्डर नहीं" else "No Orders Yet",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isHi) "आपके व्हाट्सऐप और ऐप ऑर्डर यहाँ दिखेंगे।" else "Orders you place will appear here with status tracking and easy repeat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(onClick = onExploreMenu, modifier = Modifier.height(50.dp)) {
                Text(if (isHi) "ऑर्डर शुरू करें" else "Start Ordering")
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
            Text(
                text = if (isHi) "मेरे ऑर्डर" else "Order History",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (state.currentUser == null) {
                    if (isHi) "गेस्ट ऑर्डर (इस डिवाइस पर सेव)" else "Guest orders saved on this device"
                } else {
                    if (isHi) "आपका लाइव ऑर्डर स्टेटस" else "Synced with your Google account"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(state.customerOrders, key = { it.orderNumber + it.id }) { order ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = order.orderNumber,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isHi) order.deliveryModeEnum.labelHi else order.deliveryModeEnum.labelEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OrderStatusBadge(status = order.statusEnum, language = lang)
                    }

                    // Order step progress indicator
                    if (order.statusEnum != OrderStatus.CANCELLED) {
                        OrderProgressStrip(currentStatus = order.statusEnum)
                    }

                    Text(
                        text = order.itemsSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${if (isHi) "भुगतान" else "Payment"}: ${if (isHi) order.paymentMethodEnum.labelHi else order.paymentMethodEnum.labelEn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = PriceCalculator.formatRupees(order.grandTotalPaise),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onRepeatOrder(order) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("repeat_order_${order.orderNumber}")
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isHi) "दोहराएं" else "Repeat", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onShareInvoice(OrderFormatter.buildInvoiceText(order, state.shopConfig)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isHi) "रसीद" else "Receipt", maxLines = 1)
                        }
                    }

                    if (order.statusEnum == OrderStatus.PENDING) {
                        TextButton(
                            onClick = { onCancelOrder(order) },
                            modifier = Modifier.align(Alignment.End).height(48.dp)
                        ) {
                            Text(if (isHi) "ऑर्डर रद्द करें" else "Cancel Order", color = ErrorCrimson)
                        }
                    } else if (order.statusEnum == OrderStatus.COMPLETED && order.rating == null) {
                        Button(
                            onClick = { feedbackOrder = order },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(if (isHi) "रेटिंग व फीडबैक दें" else "Rate & Review Order")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderProgressStrip(currentStatus: OrderStatus) {
    val steps = listOf(
        OrderStatus.PENDING,
        OrderStatus.ACCEPTED,
        OrderStatus.PREPARING,
        OrderStatus.READY,
        OrderStatus.COMPLETED
    )
    val currentIdx = steps.indexOf(currentStatus).coerceAtLeast(0)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, _ ->
            val reached = index <= currentIdx
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        if (reached) CardamomGreen else MaterialTheme.colorScheme.outlineVariant,
                        CircleShape
                    )
            )
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(
                            if (index < currentIdx) CardamomGreen else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}
