package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class KazitaFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("KazitaFCM", "Refreshed FCM token received")
        runCatching {
            if (FirebaseApp.getApps(applicationContext).isEmpty()) return
            val user = Firebase.auth.currentUser ?: return
            val email = user.email?.trim()?.lowercase() ?: return
            val dbId = applicationContext.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(dbId)
            db.collection("user_fcm_tokens").document(user.uid).set(
                mapOf(
                    "uid" to user.uid,
                    "email" to email,
                    "token" to token,
                    "updatedAtMs" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        ensureChannels(applicationContext)

        val type = message.data["type"].orEmpty()
        val channelId = when (type) {
            "NEW_REQUEST", "STORE_ACCESS_REQUEST" -> CHANNEL_REQUESTS
            "STORE_EXPIRY", "STORE_EXPIRING" -> CHANNEL_EXPIRY
            "LOW_STOCK_ALERT" -> CHANNEL_STOCK_ALERTS
            "PUBLIC_PREORDER" -> CHANNEL_PREORDERS
            "APP_ANNOUNCEMENT" -> CHANNEL_ANNOUNCEMENTS
            else -> CHANNEL_ANNOUNCEMENTS
        }

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "Kazita"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Tienes una nueva notificación en Kazita."

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_kazita)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        manager.notify((System.currentTimeMillis() % 100000).toInt(), notification)
    }

    companion object {
        const val CHANNEL_REQUESTS = "kazita_requests"
        const val CHANNEL_EXPIRY = "kazita_expiry"
        const val CHANNEL_STOCK_ALERTS = "kazita_stock_alerts"
        const val CHANNEL_PREORDERS = "kazita_preorders"
        const val CHANNEL_ANNOUNCEMENTS = "kazita_announcements"

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_REQUESTS,
                    "Solicitudes de acceso",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Avisos inmediatos de nuevas solicitudes para abrir o unirse a una tienda en Kazita"
                },
                NotificationChannel(
                    CHANNEL_EXPIRY,
                    "Vencimiento de plan",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Recordatorios de vencimiento a 5 días y 3 días"
                },
                NotificationChannel(
                    CHANNEL_STOCK_ALERTS,
                    "Alertas de stock",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Avisos automáticos cuando un producto llega a stock mínimo o agotado"
                },
                NotificationChannel(
                    CHANNEL_PREORDERS,
                    "Encargos de catálogo",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Nuevos encargos recibidos desde el catálogo público por vendedor"
                },
                NotificationChannel(
                    CHANNEL_ANNOUNCEMENTS,
                    "Avisos y actualizaciones",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Comunicados oficiales y actualizaciones de la aplicación Kazita"
                }
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }
}
