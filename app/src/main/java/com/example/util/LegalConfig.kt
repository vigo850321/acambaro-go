package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.BuildConfig

object LegalConfig {
    val privacyPolicyUrl: String
        get() = BuildConfig.PRIVACY_POLICY_URL.trim().takeIf { it.startsWith("https://") }
            ?: "https://acambarogo.mx/privacidad"

    val termsUrl: String
        get() = BuildConfig.TERMS_URL.trim().takeIf { it.startsWith("https://") }
            ?: "https://acambarogo.mx/terminos"

    fun openSafeHttpsUrl(context: Context, rawUrl: String): Boolean {
        val clean = rawUrl.trim()
        val parsed = runCatching { Uri.parse(clean) }.getOrNull() ?: return false
        if (parsed.scheme?.lowercase() != "https" || parsed.host.isNullOrBlank()) {
            Toast.makeText(context, "Enlace no válido.", Toast.LENGTH_SHORT).show()
            return false
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, parsed).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No se encontró navegador para abrir el enlace.", Toast.LENGTH_SHORT).show()
            false
        }
    }
}
