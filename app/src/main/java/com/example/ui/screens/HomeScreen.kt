package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.PriceCalculator
import com.example.domain.Product
import com.example.domain.ProductCatalogue
import com.example.domain.ProductCategory
import com.example.ui.ShopUiState
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ProductPhoto
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardamomContainer
import com.example.ui.theme.CardamomGreen
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MaroonDeep
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.WhatsAppGreen

@Composable
fun HomeScreen(
    state: ShopUiState,
    onToggleLanguage: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenMenu: (ProductCategory?, Boolean) -> Unit,
    onSelectProduct: (Product) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onShareProduct: (Product) -> Unit,
    onQuickWhatsApp: () -> Unit,
    onCallShop: () -> Unit,
    onOpenMaps: () -> Unit,
    onOpenBulkEnquiry: () -> Unit
) {
    val lang = state.language
    val isHi = lang == AppLanguage.HINDI
    val featured = state.products.filter { it.featured }
    val bestSellers = state.products.filter { it.bestSeller && it.categoryEnum == ProductCategory.SWEETS }
    val samosa = state.products.firstOrNull { it.id == "samosa" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    BrandLogoMark(size = 46.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = state.shopConfig.shopName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHi) "शुद्ध पारंपरिक मिठाई व नमकीन" else "Traditional Sweets & Namkeen",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = if (isHi) DevanagariFontFamily else MaterialTheme.typography.bodySmall.fontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                LanguageTogglePill(language = lang, onToggle = onToggleLanguage)
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = {
                    onSearchChange(it)
                    if (it.length >= 2) onOpenMenu(null, false)
                },
                placeholder = {
                    Text(
                        if (isHi) "काजू कतली, समोसा, जलेबी खोजें..." else "Search Kaju Katli, Samosa, Jalebi...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_search_input")
            )
        }

        // Royal Hero Welcome Banner
        item {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_mithai) else null
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_mithai,
                    contentDescription = "Assorted traditional Indian mithai banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    MaroonDeep.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Surface(
                        color = SaffronPrimary,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = if (isHi) "ताज़ा • शुद्ध • पारंपरिक" else "Fresh • Pure • Traditional",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "स्वाद में परंपरा, मिठास में अपनापन",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = DevanagariFontFamily
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isHi) "सही वजन अनुसार तुरंत कीमत देखें व ऑर्डर करें" else "Tradition in taste, warmth in every sweet",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Configurable Festival Offer Banner (only displayed if shopkeeper sets one!)
        val bannerText = if (isHi) state.shopConfig.festivalBannerHi else state.shopConfig.festivalBannerEn
        if (bannerText.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GoldContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = OnGoldContainer)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = bannerText,
                            style = MaterialTheme.typography.titleSmall,
                            color = OnGoldContainer
                        )
                    }
                }
            }
        }

        // Quick Action Row: WhatsApp & Call
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onQuickWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("home_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHi) "व्हाट्सऐप ऑर्डर" else "WhatsApp Order",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onCallShop,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("home_call_button")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHi) "दुकान पर कॉल" else "Call Shop",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Quick Categories
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    CategoryPill(
                        label = if (isHi) "मिठाइयाँ" else "Sweets",
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = { onOpenMenu(ProductCategory.SWEETS, false) }
                    )
                }
                item {
                    CategoryPill(
                        label = if (isHi) "नमकीन" else "Namkeen",
                        icon = Icons.Rounded.LocalDining,
                        onClick = { onOpenMenu(ProductCategory.NAMKEEN, false) }
                    )
                }
                item {
                    CategoryPill(
                        label = if (isHi) "गरम नाश्ता" else "Hot Snacks",
                        icon = Icons.Rounded.Whatshot,
                        onClick = { onOpenMenu(ProductCategory.HOT_SNACKS, false) }
                    )
                }
                item {
                    CategoryPill(
                        label = if (isHi) "पसंदीदा" else "Favourites",
                        icon = Icons.Filled.Favorite,
                        onClick = { onOpenMenu(null, true) }
                    )
                }
            }
        }

        // Hot & Fresh Samosa Spotlight
        if (samosa != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onSelectProduct(samosa) }
                        .testTag("samosa_spotlight_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductPhoto(
                            imageKey = samosa.imageKey,
                            contentDescription = samosa.localizedName(lang),
                            showSampleBadge = samosa.sampleImage,
                            language = lang,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Whatshot,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isHi) "गरम और ताज़ा" else "HOT & FRESH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = samosa.localizedName(lang),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "${PriceCalculator.formatRupees(samosa.pricePaise)} ${if (isHi) samosa.unitEnum.shortHi else samosa.unitEnum.shortEn}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isHi) "चटनी के साथ कुरकुरे समोसे तुरंत जोड़ें →" else "Tap to choose piece count & order fresh →",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // Featured Products Horizontal Row
        item {
            SectionHeader(
                title = if (isHi) "खास मिठाइयाँ व नाश्ता" else "Featured Picks",
                actionLabel = if (isHi) "सब देखें" else "See All",
                onAction = { onOpenMenu(null, false) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featured, key = { it.id }) { product ->
                    CompactProductCard(
                        product = product,
                        language = lang,
                        onClick = { onSelectProduct(product) }
                    )
                }
            }
        }

        // Best-Selling Sweets
        item {
            SectionHeader(
                title = if (isHi) "सबसे लोकप्रिय मिठाइयाँ" else "Best-Selling Sweets",
                actionLabel = if (isHi) "मेन्यू" else "Menu",
                onAction = { onOpenMenu(ProductCategory.SWEETS, false) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bestSellers, key = { "best_${it.id}" }) { product ->
                    CompactProductCard(
                        product = product,
                        language = lang,
                        onClick = { onSelectProduct(product) }
                    )
                }
            }
        }

        // Festival & Gift Packs
        item {
            SectionHeader(
                title = if (isHi) "त्योहारी गिफ्ट पैक" else "Festival & Gift Packs",
                actionLabel = if (isHi) "बल्क ऑर्डर" else "Bulk Enquiry",
                onAction = onOpenBulkEnquiry
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ProductCatalogue.giftBoxIdeas, key = { it.id }) { idea ->
                    Card(
                        modifier = Modifier
                            .width(240.dp)
                            .clickable { onOpenMenu(ProductCategory.SWEETS, false) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column {
                            ProductPhoto(
                                imageKey = idea.imageKey,
                                contentDescription = if (isHi) idea.titleHi else idea.titleEn,
                                showSampleBadge = true,
                                language = lang,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                            )
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) idea.titleHi else idea.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isHi) idea.subtitleHi else idea.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Shop Contact Information Card (strictly configurable, never invented!)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHi) "दुकान की जानकारी" else "Shop Information",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoLine(
                        icon = Icons.Filled.LocationOn,
                        text = state.shopConfig.address.ifBlank {
                            if (isHi) "पता अभी दुकानदार द्वारा सेट नहीं किया गया है" else "Address not yet configured by shopkeeper"
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    InfoLine(
                        icon = Icons.Rounded.Schedule,
                        text = state.shopConfig.openingHours.ifBlank {
                            if (isHi) "समय अभी दुकानदार द्वारा सेट नहीं किया गया है" else "Opening hours not yet configured"
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    InfoLine(
                        icon = Icons.Filled.Call,
                        text = state.shopConfig.phoneNumber.ifBlank {
                            if (isHi) "फ़ोन नंबर अभी सेट नहीं किया गया है" else "Phone number not yet configured"
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onOpenMaps,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_maps_button")
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHi) "Google Maps पर देखें" else "Open in Google Maps")
                    }
                }
            }
        }

        // Sample photography notice
        item {
            Surface(
                color = CardamomContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = if (isHi) {
                        "सूचना: प्रोडक्ट की तस्वीरें अभी नमूने के लिए हैं। दुकानदार एडमिन पैनल से अपनी असली तस्वीरें अपलोड कर सकते हैं।"
                    } else {
                        "Note: Current product photos are clearly marked sample images and can be replaced anytime by the shop owner in the Admin Panel."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CardamomGreen,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun CompactProductCard(
    product: Product,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(168.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            ProductPhoto(
                imageKey = product.imageKey,
                contentDescription = product.localizedName(language),
                showSampleBadge = product.sampleImage,
                language = language,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.localizedName(language),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = if (language == AppLanguage.HINDI) DevanagariFontFamily else MaterialTheme.typography.titleSmall.fontFamily
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${PriceCalculator.formatRupees(product.pricePaise)} / ${if (product.unitEnum.name == "PER_KG") (if (language == AppLanguage.HINDI) "किग्रा" else "kg") else (if (language == AppLanguage.HINDI) "पीस" else "pc")}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun InfoLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
