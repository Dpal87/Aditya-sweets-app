package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.OrderStatus
import com.example.domain.PriceCalculator
import com.example.domain.PricingUnit
import com.example.domain.Product
import com.example.ui.theme.CardamomContainer
import com.example.ui.theme.CardamomGreen
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MaroonDeep
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.SaffronPrimary

fun resolveProductDrawable(imageKey: String): Int = when (imageKey) {
    "hero_mithai" -> R.drawable.img_hero_mithai
    "sweets_syrup" -> R.drawable.img_sweets_syrup
    "snacks_samosa" -> R.drawable.img_snacks_samosa
    else -> R.drawable.img_sweets_kaju
}

@Composable
fun ProductPhoto(
    imageKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    showSampleBadge: Boolean = false,
    language: AppLanguage = AppLanguage.ENGLISH
) {
    val model: Any = remember(imageKey) {
        if (imageKey.startsWith("http://") || imageKey.startsWith("https://") || imageKey.startsWith("content://")) {
            imageKey
        } else {
            resolveProductDrawable(imageKey)
        }
    }
    val fallbackRes = resolveProductDrawable(imageKey)
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null

    Box(modifier = modifier) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = painterResource(fallbackRes),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        if (showSampleBadge) {
            Surface(
                color = Color.Black.copy(alpha = 0.56f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.HINDI) "नमूना चित्र" else "Sample Photo",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun BrandLogoMark(size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.ic_aditya_logo_fg) else null
    AsyncImage(
        model = R.drawable.ic_aditya_logo_fg,
        contentDescription = "Aditya Sweets & Namkeen logo",
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
    )
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = modifier.testTag("language_toggle_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (language == AppLanguage.HINDI) "हिन्दी / EN" else "EN / हिं",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    language: AppLanguage,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onSelect: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box {
                ProductPhoto(
                    imageKey = product.imageKey,
                    contentDescription = product.localizedName(language),
                    showSampleBadge = product.sampleImage,
                    language = language,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                )
                // Availability pill
                Surface(
                    color = if (product.inStock) CardamomContainer else ErrorContainerLight,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = when {
                            product.inStock && language == AppLanguage.HINDI -> "उपलब्ध"
                            product.inStock -> "In Stock"
                            language == AppLanguage.HINDI -> "समाप्त"
                            else -> "Out of Stock"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.inStock) CardamomGreen else ErrorCrimson,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                // Favourite button with full 48dp touch target
                IconButton(
                    onClick = onToggleFavourite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("fav_button_${product.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color.White.copy(alpha = 0.88f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Toggle favourite",
                            tint = if (isFavourite) ErrorCrimson else MaroonDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.localizedName(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = if (language == AppLanguage.HINDI) DevanagariFontFamily else MaterialTheme.typography.titleMedium.fontFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (language == AppLanguage.HINDI) product.nameEn else product.nameHi,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = if (language == AppLanguage.ENGLISH) DevanagariFontFamily else MaterialTheme.typography.bodySmall.fontFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = product.localizedDescription(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = PriceCalculator.formatRupees(product.pricePaise),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI) product.unitEnum.shortHi else product.unitEnum.shortEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("share_product_${product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share product",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Button(
                            onClick = onSelect,
                            enabled = product.inStock,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_cart_btn_${product.id}")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == AppLanguage.HINDI) "जोड़ें" else "Add",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderStatusBadge(status: OrderStatus, language: AppLanguage, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        OrderStatus.PENDING -> GoldContainer to OnGoldContainer
        OrderStatus.ACCEPTED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        OrderStatus.PREPARING -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        OrderStatus.READY -> CardamomContainer to CardamomGreen
        OrderStatus.COMPLETED -> CardamomContainer to CardamomGreen
        OrderStatus.CANCELLED -> ErrorContainerLight to ErrorCrimson
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Text(
            text = if (language == AppLanguage.HINDI) status.labelHi else status.labelEn,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WeightAndPriceCalculatorSheet(
    product: Product,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onAddToCart: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedGrams by remember(product.id) { mutableIntStateOf(250) }
    var useCustomWeight by remember(product.id) { mutableStateOf(false) }
    var customWeightText by remember(product.id) { mutableStateOf("") }
    var pieceQty by remember(product.id) { mutableIntStateOf(1) }

    val effectiveGrams: Int? = if (useCustomWeight) {
        PriceCalculator.isValidCustomWeight(customWeightText)
    } else {
        selectedGrams
    }

    val calculatedPricePaise: Long? = when (product.unitEnum) {
        PricingUnit.PER_KG -> effectiveGrams?.let { PriceCalculator.calculateWeightPricePaise(product.pricePaise, it) }
        PricingUnit.PER_PIECE -> PriceCalculator.calculatePiecePricePaise(product.pricePaise, pieceQty)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProductPhoto(
                    imageKey = product.imageKey,
                    contentDescription = product.localizedName(language),
                    showSampleBadge = product.sampleImage,
                    language = language,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.localizedName(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (language == AppLanguage.HINDI) product.nameEn else product.nameHi,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${PriceCalculator.formatRupees(product.pricePaise)} ${if (language == AppLanguage.HINDI) product.unitEnum.shortHi else product.unitEnum.shortEn}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = product.localizedDescription(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (product.unitEnum == PricingUnit.PER_KG) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Calculate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI) "वजन चुनें (सटीक गणना)" else "Select Weight (Exact Calculator)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriceCalculator.PRESET_WEIGHTS_GRAMS.forEach { grams ->
                        val selected = !useCustomWeight && selectedGrams == grams
                        FilterChip(
                            selected = selected,
                            onClick = {
                                useCustomWeight = false
                                selectedGrams = grams
                            },
                            label = {
                                Text(
                                    text = PriceCalculator.formatWeight(grams, language),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("weight_chip_$grams")
                        )
                    }
                    FilterChip(
                        selected = useCustomWeight,
                        onClick = { useCustomWeight = true },
                        label = {
                            Text(if (language == AppLanguage.HINDI) "कस्टम ग्राम" else "Custom (g)")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("weight_chip_custom")
                    )
                }

                if (useCustomWeight) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customWeightText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 5) {
                                customWeightText = input
                            }
                        },
                        label = {
                            Text(if (language == AppLanguage.HINDI) "ग्राम में वजन (10 - 50000)" else "Custom weight in grams (10 - 50000)")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = customWeightText.isNotBlank() && effectiveGrams == null,
                        supportingText = {
                            if (customWeightText.isNotBlank() && effectiveGrams == null) {
                                Text(
                                    if (language == AppLanguage.HINDI) "कृपया 10g से 50,000g के बीच वजन लिखें।"
                                    else "Enter a weight between 10g and 50,000g."
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_weight_input")
                    )
                }
            } else {
                Text(
                    text = if (language == AppLanguage.HINDI) "संख्या चुनें" else "Select Quantity (Pieces)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (pieceQty > 1) pieceQty-- },
                                modifier = Modifier.testTag("sheet_qty_minus")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                            }
                            Text(
                                text = "$pieceQty",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            IconButton(
                                onClick = { if (pieceQty < PriceCalculator.MAX_PIECE_QTY) pieceQty++ },
                                modifier = Modifier.testTag("sheet_qty_plus")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 4, 5, 10).forEach { quick ->
                            FilterChip(
                                selected = pieceQty == quick,
                                onClick = { pieceQty = quick },
                                label = { Text("$quick") },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(14.dp))

            // Live calculation summary box
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.HINDI) "कुल मूल्य (सटीक गणना)" else "Calculated Price",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        val formulaText = when (product.unitEnum) {
                            PricingUnit.PER_KG -> effectiveGrams?.let {
                                "(${PriceCalculator.formatRupees(product.pricePaise)} × ${it}g) ÷ 1000"
                            } ?: "Enter valid grams"
                            PricingUnit.PER_PIECE -> "${PriceCalculator.formatRupees(product.pricePaise)} × $pieceQty"
                        }
                        Text(
                            text = formulaText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = calculatedPricePaise?.let { PriceCalculator.formatRupees(it) } ?: "—",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("calculated_price_text")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val finalQty = if (product.unitEnum == PricingUnit.PER_KG) effectiveGrams ?: return@Button else pieceQty
                    onAddToCart(finalQty)
                },
                enabled = product.inStock && calculatedPricePaise != null,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("sheet_add_to_cart_button")
            ) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (language == AppLanguage.HINDI) {
                        "कार्ट में जोड़ें • ${calculatedPricePaise?.let { PriceCalculator.formatRupees(it) } ?: ""}"
                    } else {
                        "Add to Cart • ${calculatedPricePaise?.let { PriceCalculator.formatRupees(it) } ?: ""}"
                    },
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                color = Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                )
            }
        }
    }
}
