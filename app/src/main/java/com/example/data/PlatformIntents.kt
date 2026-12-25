package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.domain.OrderFormatter

object PlatformIntents {

    fun openWhatsApp(context: Context, whatsappNumber: String, message: String): Boolean {
        val uri = Uri.parse(OrderFormatter.buildWhatsAppUri(whatsappNumber, message))
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            shareText(context, message, "Send order via")
            false
        }
    }

    fun dialPhone(context: Context, phoneNumber: String): Boolean {
        val clean = phoneNumber.filter { it.isDigit() || it == '+' }
        if (clean.isEmpty()) {
            Toast.makeText(context, "Shop phone number not configured yet.", Toast.LENGTH_SHORT).show()
            return false
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open phone dialer.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun openUpiPayment(
        context: Context,
        upiId: String,
        shopName: String,
        amountPaise: Long,
        orderNumber: String
    ): Boolean {
        if (upiId.isBlank() || !upiId.contains("@")) {
            Toast.makeText(context, "UPI ID not configured by shopkeeper yet.", Toast.LENGTH_SHORT).show()
            return false
        }
        val upiUri = Uri.parse(OrderFormatter.buildUpiUri(upiId, shopName, amountPaise, orderNumber))
        val intent = Intent(Intent.ACTION_VIEW, upiUri)
        val chooser = Intent.createChooser(intent, "Pay with UPI App").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            Toast.makeText(context, "No UPI app found on this device.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun openMaps(context: Context, mapsUrl: String, address: String): Boolean {
        val targetUri = when {
            mapsUrl.isNotBlank() -> Uri.parse(mapsUrl)
            address.isNotBlank() -> Uri.parse("geo:0,0?q=${Uri.encode(address)}")
            else -> {
                Toast.makeText(context, "Shop location not configured by shopkeeper yet.", Toast.LENGTH_SHORT).show()
                return false
            }
        }
        val intent = Intent(Intent.ACTION_VIEW, targetUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open maps app.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun shareText(context: Context, text: String, chooserTitle: String = "Share") {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "No app available to share.", Toast.LENGTH_SHORT).show()
        }
    }
}
