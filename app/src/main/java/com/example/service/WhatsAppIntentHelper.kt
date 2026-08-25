package com.example.service

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import java.net.URLEncoder

object WhatsAppIntentHelper {

    private const val PACKAGE_WHATSAPP = "com.whatsapp"
    private const val PACKAGE_WHATSAPP_BUSINESS = "com.whatsapp.w4b"

    fun isWhatsAppInstalled(context: Context): Boolean {
        return isPackageInstalled(context, PACKAGE_WHATSAPP) || isPackageInstalled(context, PACKAGE_WHATSAPP_BUSINESS)
    }

    fun isWhatsAppBusinessInstalled(context: Context): Boolean {
        return isPackageInstalled(context, PACKAGE_WHATSAPP_BUSINESS)
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Clean phone number to E.164 without plus or dashes for WhatsApp API links
     * Example: "+1 (415) 555-2671" -> "14155552671"
     */
    fun sanitizePhoneNumber(raw: String): String {
        return raw.replace(Regex("[^0-9]"), "")
    }

    /**
     * Creates legitimate ACTION_VIEW intent using WhatsApp's official deep link URL
     * format: https://api.whatsapp.com/send?phone={number}&text={text}
     * or custom intent with package selector.
     */
    fun createDirectChatIntent(
        context: Context,
        rawPhoneNumber: String,
        messageText: String,
        mediaUri: Uri? = null,
        preferBusiness: Boolean = false
    ): Intent {
        val cleanNumber = sanitizePhoneNumber(rawPhoneNumber)
        val encodedText = try {
            URLEncoder.encode(messageText, "UTF-8")
        } catch (e: Exception) {
            messageText
        }

        if (mediaUri != null) {
            // Media share intent
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = context.contentResolver.getType(mediaUri) ?: "image/*"
                putExtra(Intent.EXTRA_STREAM, mediaUri)
                putExtra(Intent.EXTRA_TEXT, messageText)
                putExtra("jid", "$cleanNumber@s.whatsapp.net")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            // Target package if installed
            val targetPkg = when {
                preferBusiness && isWhatsAppBusinessInstalled(context) -> PACKAGE_WHATSAPP_BUSINESS
                isPackageInstalled(context, PACKAGE_WHATSAPP) -> PACKAGE_WHATSAPP
                isPackageInstalled(context, PACKAGE_WHATSAPP_BUSINESS) -> PACKAGE_WHATSAPP_BUSINESS
                else -> null
            }
            if (targetPkg != null) {
                shareIntent.setPackage(targetPkg)
            }
            return shareIntent
        } else {
            // Official deep link URI
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanNumber&text=$encodedText")
            val intent = Intent(Intent.ACTION_VIEW, uri)

            val targetPkg = when {
                preferBusiness && isWhatsAppBusinessInstalled(context) -> PACKAGE_WHATSAPP_BUSINESS
                isPackageInstalled(context, PACKAGE_WHATSAPP) -> PACKAGE_WHATSAPP
                isPackageInstalled(context, PACKAGE_WHATSAPP_BUSINESS) -> PACKAGE_WHATSAPP_BUSINESS
                else -> null
            }
            if (targetPkg != null) {
                intent.setPackage(targetPkg)
            }
            return intent
        }
    }
}
