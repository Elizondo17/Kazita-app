package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.PreOrderStatus
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.viewmodel.KazitaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StoreDashboardScreen(
    viewModel: KazitaViewModel,
    onNavigateNewSale: () -> Unit,
    onNavigateLiveCatalog: () -> Unit,
    onNavigateStock: () -> Unit,
    onNavigatePreOrders: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val preOrders by viewModel.activeStorePreOrders.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()
    val restockBanner by viewModel.restockAlertBanner.collectAsState()
    val expiryWarnings by viewModel.storeExpiryWarnings.collectAsState()
    val teamNotifications by viewModel.teamNotifications.collectAsState()

    val isAdminView = session?.role?.isStoreManager == true
    val showSensitive = !isSensitiveHidden
    val showSellerProfit = if (isAdminView) !isSensitiveHidden else !isSellerProfitHidden

    val stockValuedTotal = products.sumOf { it.unitCost * it.stock.coerceAtLeast(0) }
    val todaySalesTotal = sales.sumOf { it.totalAmount }
    val activeDepositsTotal = preOrders
        .filter { it.status != PreOrderStatus.ENTREGADO }
        .sumOf { it.depositAmount }
    val lowOrOutProducts = products.filter { it.isOutOfStock || it.isLowStock }
    val readyToNotifyPreOrders = preOrders.filter { it.status == PreOrderStatus.STOCK_DISPONIBLE_AVISAR }

    val sellerTodaySales = if (activeSeller != null) {
        val fromSales = sales.filter { it.sellerId == activeSeller?.id }.sumOf { it.totalAmount }
        maxOf(fromSales, activeSeller?.todaySalesTotal ?: 0.0)
    } else todaySalesTotal

    val sellerTodayProfit = if (activeSeller != null) {
        val fromSales = sales.filter { it.sellerId == activeSeller?.id }.sumOf { it.sellerProfitEarned }
        maxOf(fromSales, activeSeller?.todayFixedProfitTotal ?: 0.0)
    } else sales.sumOf { it.sellerProfitEarned }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!restockBanner.isNullOrBlank()) {
            item {
                Surface(
                    color = brand.accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, brand.accent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restock_alert_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = brand.accent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reposición Detectada",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = restockBanner!!,
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Button(
                            onClick = {
                                viewModel.dismissRestockAlert()
                                onNavigatePreOrders()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Avisar", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (isAdminView && expiryWarnings.isNotEmpty()) {
            items(expiryWarnings, key = { it.dedupeKey }) { warning ->
                val isUrgent = warning.milestoneDays <= 3
                val alertColor = if (isUrgent) brand.errorRed else StockAmber
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = alertColor.copy(alpha = 0.12f)),
                    border = BorderStroke(1.5.dp, alertColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_expiry_warning_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "Aviso de vencimiento",
                            tint = alertColor
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (isUrgent) {
                                    "⚠️ Vencimiento inminente: ${warning.remainingDays} día(s)"
                                } else {
                                    "Aviso de vencimiento: faltan ${warning.remainingDays} día(s)"
                                },
                                color = alertColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Tu tienda vence el ${formatShortDate(warning.expiresAtMs)}. Contacta a ${KazitaSampleData.SUPERUSER_EMAIL} para renovar y evitar bloqueo.",
                                color = brand.textPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        if (teamNotifications.isNotEmpty()) {
            val unreadTeam = teamNotifications.filter { !it.read }
            val visibleNotifs = if (unreadTeam.isNotEmpty()) unreadTeam.take(3) else teamNotifications.take(2)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, if (unreadTeam.isNotEmpty()) brand.accent else brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_team_notifications_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = if (unreadTeam.isNotEmpty()) brand.accent else brand.primaryContent
                                )
                                Text(
                                    text = if (unreadTeam.isNotEmpty()) {
                                        "Avisos del Equipo (${unreadTeam.size} sin leer)"
                                    } else {
                                        "Avisos del Equipo"
                                    },
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            }
                        }
                        visibleNotifs.forEach { notif ->
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (!notif.read) brand.accent.copy(alpha = 0.55f) else brand.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = notif.title.ifBlank { "Aviso de Kazita" },
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        if (notif.body.isNotBlank()) {
                                            Text(
                                                text = notif.body,
                                                color = brand.textSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Text(
                                            text = formatShortDate(notif.createdAtMs),
                                            color = brand.textMuted,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                    if (!notif.read) {
                                        IconButton(
                                            onClick = { viewModel.markTeamNotificationRead(notif.id) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("mark_team_notif_read_${notif.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MarkEmailRead,
                                                contentDescription = "Marcar aviso como leído",
                                                tint = brand.primaryContent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = "Modo sin servidor (plan Spark): las alertas de vencimiento, avisos y stock llegan al abrir la app o en revisiones periódicas en segundo plano; si la app está cerrada por completo no llegan push automáticos.",
                            color = brand.textMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        if (isAdminView && expiryWarnings.isNotEmpty()) {
            items(expiryWarnings, key = { it.dedupeKey }) { warning ->
                val isUrgent = warning.milestoneDays <= 3
                val alertColor = if (isUrgent) brand.errorRed else StockAmber
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = alertColor.copy(alpha = 0.12f)),
                    border = BorderStroke(1.5.dp, alertColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_expiry_warning_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "Aviso de vencimiento",
                            tint = alertColor
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (isUrgent) {
                                    "⚠️ Vencimiento inminente: ${warning.remainingDays} día(s)"
                                } else {
                                    "Aviso de vencimiento: faltan ${warning.remainingDays} día(s)"
                                },
                                color = alertColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Tu tienda vence el ${formatShortDate(warning.expiresAtMs)}. Contacta a ${KazitaSampleData.SUPERUSER_EMAIL} para renovar y evitar bloqueo.",
                                color = brand.textPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        if (teamNotifications.isNotEmpty()) {
            val unreadTeam = teamNotifications.filter { !it.read }
            val visibleNotifs = if (unreadTeam.isNotEmpty()) unreadTeam.take(3) else teamNotifications.take(2)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, if (unreadTeam.isNotEmpty()) brand.accent else brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_team_notifications_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = if (unreadTeam.isNotEmpty()) brand.accent else brand.primaryContent
                                )
                                Text(
                                    text = if (unreadTeam.isNotEmpty()) {
                                        "Avisos del Equipo (${unreadTeam.size} sin leer)"
                                    } else {
                                        "Avisos del Equipo"
                                    },
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            }
                        }
                        visibleNotifs.forEach { notif ->
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (!notif.read) brand.accent.copy(alpha = 0.55f) else brand.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = notif.title.ifBlank { "Aviso de Kazita" },
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        if (notif.body.isNotBlank()) {
                                            Text(
                                                text = notif.body,
                                                color = brand.textSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Text(
                                            text = formatShortDate(notif.createdAtMs),
                                            color = brand.textMuted,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                    if (!notif.read) {
                                        IconButton(
                                            onClick = { viewModel.markTeamNotificationRead(notif.id) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("mark_team_notif_read_${notif.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MarkEmailRead,
                                                contentDescription = "Marcar aviso como leído",
                                                tint = brand.primaryContent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = "Modo sin servidor (plan Spark): las alertas de vencimiento, avisos y stock llegan al abrir la app o en revisiones periódicas en segundo plano; si la app está cerrada por completo no llegan push automáticos.",
                            color = brand.textMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Store Identity Hero Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = brand.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (store != null) {
                            StoreLogoAvatar(
                                logoPresetId = store!!.logoPresetId,
                                customLogoUri = store!!.customLogoUri,
                                primaryColor = brand.primary,
                                accentColor = brand.accent,
                                size = 48.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mi Resumen de Hoy",
                                color = brand.onPrimary.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = store?.name ?: "Kazita",
                                color = brand.onPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!isAdminView && activeSeller != null) {
                                val phoneLabel = activeSeller!!.whatsappPhone.takeIf { it.isNotBlank() }?.let { "+$it" } ?: "WhatsApp opcional"
                                Text(
                                    text = "Vendedor: ${activeSeller!!.name} • $phoneLabel",
                                    color = brand.onPrimary.copy(alpha = 0.85f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Primary Quick Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onNavigateNewSale,
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("dashboard_new_sale_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddShoppingCart,
                                contentDescription = null,
                                tint = brand.onAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Nueva Venta",
                                color = brand.onAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                        OutlinedButton(
                            onClick = onNavigateLiveCatalog,
                            border = BorderStroke(1.2.dp, brand.onPrimary.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("dashboard_catalog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = brand.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Catálogo WA",
                                color = brand.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Seller Sales & Profit Metrics (Profit tile & label omitted completely when hidden)
        if (!isAdminView) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTileCard(
                        title = "Total Vendido Hoy",
                        value = formatCurrency(sellerTodaySales),
                        accentColor = brand.primaryContent,
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                    if (showSellerProfit) {
                        MetricTileCard(
                            title = "Mi Ganancia ($)",
                            value = formatCurrency(sellerTodayProfit),
                            accentColor = brand.accent,
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("seller_profit_metric")
                        )
                    }
                }
            }
        }

        // Admin / Store KPIs Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTileCard(
                        title = "Ventas del Día",
                        value = formatCurrency(todaySalesTotal),
                        accentColor = brand.accent,
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTileCard(
                        title = "Señas en Caja (Apartado)",
                        value = formatCurrency(activeDepositsTotal),
                        accentColor = brand.secondaryContent,
                        icon = Icons.Default.BookmarkAdded,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (isAdminView) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (showSensitive) {
                            MetricTileCard(
                                title = "Stock Valorado ($)",
                                value = formatCurrency(stockValuedTotal),
                                accentColor = brand.primaryContent,
                                icon = Icons.Default.Inventory2,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_stock_valued_metric")
                            )
                        }
                        MetricTileCard(
                            title = "Alertas de Stock",
                            value = "${lowOrOutProducts.size} prod.",
                            accentColor = if (lowOrOutProducts.isNotEmpty()) StockAmber else brand.positiveGreen,
                            icon = Icons.Default.WarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Pre-orders ready to notify customer via WhatsApp
        if (readyToNotifyPreOrders.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.5.dp, brand.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = brand.accent)
                            Text(
                                text = "¡Encargos listos para avisar (${readyToNotifyPreOrders.size})!",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        readyToNotifyPreOrders.take(3).forEach { po ->
                            Text(
                                text = "• ${po.customerName}: ${po.quantity}x ${po.productName} (Seña ${formatCurrency(po.depositAmount)})",
                                color = brand.textSecondary,
                                fontSize = 12.5.sp
                            )
                        }
                        Button(
                            onClick = onNavigatePreOrders,
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Ir a Encargos y Avisar por WhatsApp", color = brand.onAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Low / Out of stock watchlist
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Alertas de Stock (${lowOrOutProducts.size})",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                OutlinedButton(
                    onClick = onNavigateStock,
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Ver Todo", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }

        if (lowOrOutProducts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Todo tu catálogo tiene stock saludable.",
                        color = brand.positiveGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(lowOrOutProducts.take(4), key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = prod.name,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            )
                            Text(
                                text = "${prod.category} • Precio ${formatCurrency(prod.salePrice)}",
                                color = brand.textMuted,
                                fontSize = 12.sp
                            )
                        }
                        StockBadgeChip(
                            stock = prod.stock,
                            minStock = prod.minStock,
                            isOutOfStock = prod.isOutOfStock
                        )
                    }
                }
            }
        }

        // Recent Sales
        item {
            Text(
                text = "Últimas Ventas (${sales.size})",
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        if (sales.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aún no hay ventas registradas hoy. Toca 'Nueva Venta' para comenzar.",
                        color = brand.textMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(sales.take(5), key = { it.id }) { sale ->
                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(sale.createdAtMs))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = sale.itemsSummary,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Vendedor: ${sale.sellerName} • $timeStr hs",
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrency(sale.totalAmount),
                                color = brand.accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                            if (showSellerProfit) {
                                Text(
                                    text = "Gan. ${formatCurrency(sale.sellerProfitEarned)}",
                                    color = brand.positiveGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTileCard(
    title: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, brand.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    color = brand.textSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                color = accentColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
