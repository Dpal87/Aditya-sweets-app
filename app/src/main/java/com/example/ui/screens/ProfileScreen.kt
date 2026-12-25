package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Loyalty
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.onGoogleSignInClicked
import com.example.data.signOutGoogle
import com.example.domain.AppLanguage
import com.example.domain.ProductCatalogue
import com.example.domain.SavedAddress
import com.example.ui.ShopUiState
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnGoldContainer

@Composable
fun ProfileScreen(
    state: ShopUiState,
    onToggleLanguage: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSaveAddress: (String, String, String, String, String) -> Unit,
    onDeleteAddress: (SavedAddress) -> Unit,
    onSubmitEnquiry: (String, String, String, String, String, String) -> Unit,
    onOpenMaps: () -> Unit,
    onCallShop: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val lang = state.language
    val isHi = lang == AppLanguage.HINDI

    var isSigningIn by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }
    var showEnquiryDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var expandedFaqIndex by remember { mutableStateOf<Int?>(null) }

    if (showAddAddressDialog) {
        var label by remember { mutableStateOf("Home") }
        var recipient by remember { mutableStateOf(state.customerName) }
        var phone by remember { mutableStateOf(state.customerPhone) }
        var line by remember { mutableStateOf("") }
        var landmark by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddAddressDialog = false },
            title = { Text(if (isHi) "नया पता जोड़ें" else "Add Delivery Address") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(label, { label = it }, label = { Text(if (isHi) "नाम (घर/ऑफिस)" else "Label (Home/Office)") }, singleLine = true)
                    OutlinedTextField(recipient, { recipient = it }, label = { Text(if (isHi) "प्राप्तकर्ता नाम" else "Recipient Name") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text(if (isHi) "मोबाइल" else "Mobile Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                    OutlinedTextField(line, { line = it }, label = { Text(if (isHi) "पूरा पता" else "Address Line") }, minLines = 2)
                    OutlinedTextField(landmark, { landmark = it }, label = { Text(if (isHi) "पास की पहचान (वैकल्पिक)" else "Landmark (Optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveAddress(label, recipient, phone, line, landmark)
                    showAddAddressDialog = false
                }) {
                    Text(if (isHi) "सेव करें" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAddressDialog = false }) { Text(if (isHi) "रद्द" else "Cancel") }
            }
        )
    }

    if (showEnquiryDialog) {
        var eventType by remember { mutableStateOf("Wedding / Marriage") }
        var name by remember { mutableStateOf(state.customerName) }
        var phone by remember { mutableStateOf(state.customerPhone) }
        var eventDate by remember { mutableStateOf("") }
        var guests by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showEnquiryDialog = false },
            title = { Text(if (isHi) "शादी व बल्क ऑर्डर पूछताछ" else "Wedding & Bulk Enquiry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(eventType, { eventType = it }, label = { Text(if (isHi) "अवसर (शादी/जन्मदिन/त्योहार)" else "Event Type") }, singleLine = true)
                    OutlinedTextField(name, { name = it }, label = { Text(if (isHi) "आपका नाम *" else "Your Name *") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text(if (isHi) "मोबाइल नंबर *" else "Mobile Number *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                    OutlinedTextField(eventDate, { eventDate = it }, label = { Text(if (isHi) "तारीख" else "Event Date") }, singleLine = true)
                    OutlinedTextField(guests, { guests = it }, label = { Text(if (isHi) "अनुमानित मेहमान" else "Estimated Guests") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(notes, { notes = it }, label = { Text(if (isHi) "मिठाइयों की पसंद" else "Sweet Box Notes") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitEnquiry(eventType, name, phone, eventDate, guests, notes)
                    showEnquiryDialog = false
                }) {
                    Text(if (isHi) "भेजें" else "Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEnquiryDialog = false }) { Text(if (isHi) "रद्द" else "Cancel") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(if (isHi) "गोपनीयता नीति व सहायता" else "Privacy Policy & Support") },
            text = {
                Text(
                    if (isHi) {
                        "आदित्य स्वीट्स एंड नमकीन केवल आपके ऑर्डर पूरा करने के लिए आपका नाम, मोबाइल नंबर और डिलीवरी पता उपयोग करता है। आपका डेटा किसी तीसरे पक्ष को नहीं बेचा जाता। WhatsApp ऑर्डर सीधे आपके फ़ोन से दुकानदार को भेजे जाते हैं।"
                    } else {
                        "Aditya Sweets & Namkeen uses your name, phone number, and delivery address solely to process and fulfill your sweet orders. We never sell your personal details. Guest WhatsApp orders are sent directly from your device to the shopkeeper."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(if (isHi) "समझ गया" else "Close")
                }
            }
        )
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
                text = if (isHi) "प्रोफ़ाइल व सहायता" else "Profile & Support",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Google Sign-In Account Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.currentUser?.displayName
                                    ?: if (isHi) "गेस्ट ग्राहक" else "Guest Customer",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = state.currentUser?.email
                                    ?: if (isHi) "WhatsApp ऑर्डर बिना लॉगिन के उपलब्ध हैं" else "WhatsApp guest ordering works without login",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (state.currentUser == null) {
                        Button(
                            onClick = {
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onShowMessage(if (isHi) "सफलतापूर्वक साइन-इन हुआ!" else "Signed in with Google!")
                                    },
                                    onAuthError = { err ->
                                        isSigningIn = false
                                        onShowMessage(err)
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isSigningIn = false }
                                )
                            },
                            enabled = !isSigningIn,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(if (isHi) "Google से साइन-इन करें" else "Sign in with Google")
                            }
                        }
                        Text(
                            text = if (isHi) {
                                "नोट: मोबाइल OTP लॉगिन के लिए Firebase Console में Phone Auth सक्षम करें। अभी Google साइन-इन सक्रिय है।"
                            } else {
                                "Note: Optional cloud login uses Google Sign-In. Phone OTP login can be enabled later in Firebase Console."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        OutlinedButton(
                            onClick = {
                                signOutGoogle(credentialManager, scope) {
                                    onShowMessage(if (isHi) "साइन-आउट किया गया।" else "Signed out.")
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHi) "साइन-आउट करें" else "Sign Out")
                        }
                    }
                }
            }
        }

        // Loyalty Card (shown if configured by shopkeeper)
        if (state.shopConfig.loyaltyEnabled) {
            item {
                Surface(color = GoldContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Loyalty, contentDescription = null, tint = OnGoldContainer, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isHi) "लॉयल्टी रिवार्ड्स सक्रिय" else "Loyalty Rewards Active",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnGoldContainer
                            )
                            Text(
                                text = if (isHi) {
                                    "प्रत्येक ₹100 के ऑर्डर पर ${state.shopConfig.loyaltyPointsPer100} पॉइंट्स"
                                } else {
                                    "Earn ${state.shopConfig.loyaltyPointsPer100} points per ₹100 spent"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = OnGoldContainer
                            )
                        }
                    }
                }
            }
        }

        // Quick Tools: Language, Admin, Bulk Enquiry, Maps, Privacy
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.Rounded.Translate,
                        title = if (isHi) "भाषा बदलें (हिन्दी → English)" else "Switch Language (English → हिन्दी)",
                        onClick = onToggleLanguage,
                        testTag = "profile_language_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileMenuItem(
                        icon = Icons.Rounded.Celebration,
                        title = if (isHi) "शादी, जन्मदिन व बल्क ऑर्डर पूछताछ" else "Wedding, Birthday & Bulk Enquiry",
                        onClick = { showEnquiryDialog = true },
                        testTag = "profile_enquiry_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileMenuItem(
                        icon = Icons.Filled.LocationOn,
                        title = if (isHi) "Google Maps पर दुकान लोकेशन" else "Shop Location on Google Maps",
                        onClick = onOpenMaps
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileMenuItem(
                        icon = Icons.Filled.AdminPanelSettings,
                        title = if (isHi) "दुकानदार एडमिन पैनल" else "Shopkeeper Admin Dashboard",
                        subtitle = if (state.isAdmin) (if (isHi) "एडमिन अधिकृत" else "Authorized") else (if (isHi) "सुरक्षित लॉगिन आवश्यक" else "Restricted to verified admin"),
                        onClick = onOpenAdminPanel,
                        testTag = "profile_admin_item"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileMenuItem(
                        icon = Icons.Filled.PrivacyTip,
                        title = if (isHi) "गोपनीयता नीति व सहायता" else "Privacy Policy & Support",
                        onClick = { showPrivacyDialog = true }
                    )
                }
            }
        }

        // Saved Addresses
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHi) "सेव किए गए पते" else "Saved Delivery Addresses",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(onClick = { showAddAddressDialog = true }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isHi) "जोड़ें" else "Add")
                        }
                    }
                    if (state.savedAddresses.isEmpty()) {
                        Text(
                            text = if (isHi) "अभी कोई पता सेव नहीं है।" else "No saved addresses yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        state.savedAddresses.forEach { addr ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(addr.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                        Text("${addr.recipientName} • ${addr.phone}", style = MaterialTheme.typography.bodySmall)
                                        Text(addr.addressLine, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteAddress(addr) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete address", tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAQ Accordion
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHi) "अक्सर पूछे जाने वाले प्रश्न" else "Frequently Asked Questions",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    ProductCatalogue.faqs.forEachIndexed { idx, faq ->
                        val expanded = expandedFaqIndex == idx
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedFaqIndex = if (expanded) null else idx }
                                .padding(vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isHi) faq.questionHi else faq.questionEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null
                                )
                            }
                            if (expanded) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isHi) faq.answerHi else faq.answerEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (idx < ProductCatalogue.faqs.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
