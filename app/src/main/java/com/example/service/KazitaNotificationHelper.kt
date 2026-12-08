package com.example.service

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AccessSolicitud
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.SolicitudStatus
import com.example.data.model.StoreExpiryWarning
import com.example.data.model.StoreSummary
import com.example.data.model.formatShortDate
import com.example.data.repository.KazitaLocalSandboxStore
import kotlin.math.abs

object KazitaNotificationHelper {

    const val EXTRA_OPEN_DESTINATION = "open_destination"
    const val DEST_SUPERUSER_SOLICITUDES = "superuser_solicitudes"

    fun collectExpiryWarningsForSession(
        stores: List<StoreSummary>,
        role: KazitaRole,
        activeStoreId: String,
        nowMs: Long = System.currentTimeMillis()
    ): List<StoreExpiryWarning> {
        if (role == KazitaRole.SELLER) return emptyList()
        val relevantStores = when (role) {
            KazitaRole.SUPERUSER -> stores.filter { !it.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true) || it.expiresAtMs > 0L }
            KazitaRole.OWNER, KazitaRole.ADMIN -> stores.filter { it.id == activeStoreId }
            KazitaRole.SELLER -> emptyList()
        }
        return relevantStores.mapNotNull { store ->
            val milestone = store.expiryAlertMilestoneDaysAt(nowMs) ?: return@mapNotNull null
            val remaining = store.remainingDaysAt(nowMs) ?: return@mapNotNull null
            StoreExpiryWarning(
                storeId = store.id,
                storeName = store.name,
                storeCode = store.effectiveStoreCode(),
                expiresAtMs = store.expiresAtMs,
                remainingDays = remaining,
                milestoneDays = milestone,
                primaryOwnerEmail = store.ownerEmail
            )
        }.sortedBy { it.remainingDays }
    }

    fun dispatchExpiryWarnings(
        context: Context,
        localStore: KazitaLocalSandboxStore,
        warnings: List<StoreExpiryWarning>,
        isSuperuser: Boolean
    ) {
        warnings.forEach { warning ->
            if (!localStore.hasDeliveredLocalNotification(warning.dedupeKey)) {
                localStore.markLocalNotificationDelivered(warning.dedupeKey)
                val title = if (warning.milestoneDays <= 3) {
                    "Vencimiento próximo (${warning.remainingDays}d): ${warning.storeName}"
                } else {
                    "Aviso de vencimiento (${warning.remainingDays}d): ${warning.storeName}"
                }
                val body = if (isSuperuser) {
                    val primaryHint = warning.primaryOwnerEmail.takeIf { it.isNotBlank() }?.let { " • Principal: $it" }.orEmpty()
                    "La tienda ${warning.storeName} (${warning.storeCode}) vence el ${formatShortDate(warning.expiresAtMs)}$primaryHint."
                } else {
                    "El plan de ${warning.storeName} vence en ${warning.remainingDays} día(s) (${formatShortDate(warning.expiresAtMs)}). Contacta administración para renovar."
                }
                showLocalNotification(
                    context = context,
                    channelId = KazitaFirebaseMessagingService.CHANNEL_EXPIRY,
                    notificationId = abs(warning.dedupeKey.hashCode()),
                    title = title,
                    body = body
                )
            }
        }
    }

    fun lowStockNotificationId(storeId: String, productId: String): Int =
        abs("lowstock_${storeId}_${productId}".hashCode())

    fun cancelLowStockNotification(context: Context, storeId: String, productId: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        manager.cancel(lowStockNotificationId(storeId, productId))
    }

    fun showLowStockNotification(
        context: Context,
        localStore: KazitaLocalSandboxStore,
        storeId: String,
        productId: String,
        productName: String,
        stock: Int,
        minStock: Int
    ) {
        val bucket = if (stock <= 0) "OUT" else "LOW"
        val dedupeKey = "low_${storeId}_${productId}_${bucket}_$stock"
        if (localStore.hasDeliveredLocalNotification(dedupeKey)) return
        localStore.markLocalNotificationDelivered(dedupeKey)

        val title = if (stock <= 0) {
            "Producto agotado: $productName"
        } else {
            "Stock bajo ($stock u.): $productName"
        }
        val body = if (stock <= 0) {
            "$productName llegó a 0 unidades en stock. Revisa reposición o encargos."
        } else {
            "$productName alcanzó el mínimo configurado ($stock / mín. $minStock u.)."
        }
        showLocalNotification(
            context = context,
            channelId = KazitaFirebaseMessagingService.CHANNEL_STOCK_ALERTS,
            notificationId = lowStockNotificationId(storeId, productId),
            title = title,
            body = body
        )
    }

    fun showTeamNotification(
        context: Context,
        localStore: KazitaLocalSandboxStore,
        notifId: String,
        title: String,
        body: String
    ) {
        val dedupeKey = "team_$notifId"
        if (localStore.hasDeliveredLocalNotification(dedupeKey)) return
        localStore.markLocalNotificationDelivered(dedupeKey)
        showLocalNotification(
            context = context,
            channelId = KazitaFirebaseMessagingService.CHANNEL_ANNOUNCEMENTS,
            notificationId = abs(dedupeKey.hashCode()),
            title = title.ifBlank { "Aviso de Kazita" },
            body = body
        )
    }

    fun showNewPreOrderNotification(
        context: Context,
        localStore: KazitaLocalSandboxStore,
        orderId: String,
        customerName: String,
        productName: String,
        quantity: Int
    ) {
        val dedupeKey = "pub_order_$orderId"
        if (localStore.hasDeliveredLocalNotification(dedupeKey)) return
        localStore.markLocalNotificationDelivered(dedupeKey)
        showLocalNotification(
            context = context,
            channelId = KazitaFirebaseMessagingService.CHANNEL_PREORDERS,
            notificationId = abs(dedupeKey.hashCode()),
            title = "Nuevo encargo web: $productName",
            body = "$customerName encargó ${quantity}x $productName desde el catálogo público."
        )
    }

    fun showNewSolicitudNotification(
        context: Context,
        localStore: KazitaLocalSandboxStore,
        solicitudId: String,
        applicantName: String,
        applicantEmail: String
    ): Boolean {
        if (solicitudId.isBlank() || localStore.hasNotifiedSolicitud(solicitudId)) return false
        localStore.markSolicitudNotified(solicitudId)
        val displayName = applicantName.trim().ifBlank { applicantEmail.trim().substringBefore("@") }
        val dedupeKey = "sol_$solicitudId"
        showLocalNotification(
            context = context,
            channelId = KazitaFirebaseMessagingService.CHANNEL_REQUESTS,
            notificationId = abs(dedupeKey.hashCode()),
            title = "Nueva solicitud de acceso",
            body = "$displayName ($applicantEmail) solicitó acceso en Kazita.",
            openDestination = DEST_SUPERUSER_SOLICITUDES
        )
        return true
    }

    fun dispatchNewSolicitudesNotifications(
        context: Context,
        localStore: KazitaLocalSandboxStore,
        solicitudes: List<AccessSolicitud>
    ): Int {
        var notifiedCount = 0
        solicitudes
            .filter { it.status == SolicitudStatus.PENDIENTE }
            .forEach { sol ->
                if (
                    showNewSolicitudNotification(
                        context = context,
                        localStore = localStore,
                        solicitudId = sol.id,
                        applicantName = sol.nombre,
                        applicantEmail = sol.correo
                    )
                ) {
                    notifiedCount += 1
                }
            }
        return notifiedCount
    }

    fun showLocalNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        openDestination: String? = null
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        KazitaFirebaseMessagingService.ensureChannels(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (!openDestination.isNullOrBlank()) {
                putExtra(EXTRA_OPEN_DESTINATION, openDestination)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_kazita)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        manager.notify(notificationId, notification)
    }
}
