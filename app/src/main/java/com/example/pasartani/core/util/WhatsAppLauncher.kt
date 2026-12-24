package com.example.pasartani.core.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object WhatsAppLauncher {
    fun openWhatsApp(context: Context, phoneNumber: String, message: String = "") {
        val cleanPhone = phoneNumber.filter { it.isDigit() }
        val encodedText = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$cleanPhone?text=$encodedText")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
