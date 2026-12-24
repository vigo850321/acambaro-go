package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.supabase.ProductionServices
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AcambaroFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        saveTokenLocally(applicationContext, token)
        serviceScope.launch {
            ProductionServices.syncFcmToken(token)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        ensureChannels(applicationContext)

        val title = message.data["title"]
            ?: message.notification?.title
            ?: "Acámbaro Go"
        val body = message.data["body"]
            ?: message.notification?.body
            ?: "Tienes una nueva actualización."
        val serverRequestsSilent = message.data["silent"] == "true"
        val localSoundEnabled = isSoundEnabled(applicationContext)
        val useSilentChannel = serverRequestsSilent || !localSoundEnabled
        val channelId = if (useSilentChannel) CHANNEL_SILENT else CHANNEL_SOUND

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            title.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.logo_acambaro_go)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(if (useSilentChannel) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .apply { if (useSilentChannel) setSilent(true) }
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify(System.currentTimeMillis().toInt(), notification)
    }

    companion object {
        const val CHANNEL_SOUND = "acambaro_orders_sound"
        const val CHANNEL_SILENT = "acambaro_orders_silent"
        private const val PREFS = "acambaro_push_prefs"
        private const val KEY_FCM_TOKEN = "fcm_token"
        private const val KEY_SOUND_ENABLED = "sound_enabled"

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val soundChannel = NotificationChannel(
                CHANNEL_SOUND,
                "Pedidos y viajes (con sonido)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas sonoras de nuevos pedidos, ofertas y cambios de estado."
            }
            val silentChannel = NotificationChannel(
                CHANNEL_SILENT,
                "Pedidos y viajes (silencioso)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alertas silenciosas cuando el local desactiva el sonido."
                setSound(null, null)
            }
            manager.createNotificationChannel(soundChannel)
            manager.createNotificationChannel(silentChannel)
        }

        fun saveSoundEnabled(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_SOUND_ENABLED, enabled)
                .apply()
        }

        fun isSoundEnabled(context: Context): Boolean =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_SOUND_ENABLED, true)

        fun saveTokenLocally(context: Context, token: String) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_FCM_TOKEN, token)
                .apply()
        }

        fun cachedToken(context: Context): String? =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_FCM_TOKEN, null)

        fun fetchAndSyncToken(context: Context, scope: CoroutineScope) {
            ensureChannels(context)
            runCatching {
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    if (!token.isNullOrBlank()) {
                        saveTokenLocally(context, token)
                        scope.launch(Dispatchers.IO) {
                            ProductionServices.syncFcmToken(token)
                        }
                    }
                }
            }
        }
    }
}
