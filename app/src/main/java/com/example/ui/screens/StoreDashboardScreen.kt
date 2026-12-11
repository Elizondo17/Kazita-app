package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.model.ClosingPeriod
import com.example.data.model.GettingStartedChecklistState
import com.example.data.model.GettingStartedStepId
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.PreOrderStatus
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.ui.components.CollapsibleLowStockAlertRow
import com.example.ui.components.RecordSalePaymentDialog
import com.example.ui.components.SalePaymentStatusPill
import com.example.ui.components.SalePaymentsHistoryDialog
import com.example.ui.components.ShareReceiptDialog
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.viewmodel.KazitaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun StoreDashboardScreen(
    viewModel: KazitaViewModel,
    onNavigateNewSale: () -> Unit,
    onNavigateLiveCatalog: () -> Unit,
    onNavigateStock: () -> Unit,
    onNavigatePreOrders: () -> Unit,
    onNavigateSettings: () -> Unit = {},
    onNavigateAccountsReceivable: () -> Unit = {},
    onNavigateSocialPost: () -> Unit = {}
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
    val visibleLowStockAlerts by viewModel.activeVisibleLowStockAlerts.collectAsState()
    val checklist by viewModel.gettingStartedChecklist.collectAsState()
    val pendingSyncSaleIds by viewModel.pendingSyncSaleIds.collectAsState()
    val failedOfflineSales by viewModel.failedOfflineSales.collectAsState()
    val receivableRows by viewModel.activeReceivableRows.collectAsState()
    val salePayments by viewModel.salePayments.collectAsState()
    val closingRangeSales by viewModel.closingRangeSales.collectAsState()

    var receiptDialogSale by remember { mutableStateOf<KazitaSale?>(null) }
    var collectionTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var paymentsHistorySale by remember { mutableStateOf<KazitaSale?>(null) }

    LaunchedEffect(store?.id) {
        if (store != null) {
            viewModel.loadClosingPeriodData(ClosingPeriod.TODAY)
        }
    }

    val isAdminView = session?.role?.isStoreManager == true
    val showSensitive = !isSensitiveHidden
    val showSellerProfit = if (isAdminView) !isSensitiveHidden else !isSellerProfitHidden

    val stockValuedTotal = products.sumOf { it.unitCost * it.stock.coerceAtLeast(0) }
    val todayClosing = remember(sales, closingRangeSales, products, session, activeSeller) {
        viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
    }
    val todaySalesTotal = todayClosing?.totalSold ?: 0.0
    val activeDepositsTotal = preOrders
        .filter { it.status != PreOrderStatus.ENTREGADO }
        .sumOf { it.depositAmount }
    val outOfStockCount = products.count { it.isOutOfStock }
    val readyToNotifyPreOrders = preOrders.filter { it.status == PreOrderStatus.STOCK_DISPONIBLE_AVISAR }

    val sellerTodaySales = todayClosing?.totalSold ?: 0.0
    val sellerTodayProfit = todayClosing?.totalSellerCommissions ?: 0.0

    val bottomContentPadding = rememberImeSafeListBottomPadding(extraBottom = 88.dp)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (failedOfflineSales.isNotEmpty()) {
            items(failedOfflineSales, key = { "dash_failed_${it.localId}" }) { failed ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.errorRed.copy(alpha = 0.09f)),
                    border = BorderStroke(1.3.dp, brand.errorRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_failed_sale_card_${failed.localId}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${stringResource(R.string.offline_failed_sync_title)} • ${formatCurrency(failed.totalAmount)}",
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        Text(
                            text = failed.errorMessage,
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.retryFailedOfflineSale(failed.localId) },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.offline_failed_retry_button),
                                    color = brand.onAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.prepareEditFailedOfflineSale(failed.localId)
                                    onNavigateNewSale()
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.offline_failed_edit_button),
                                    color = brand.primaryContent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            TextButton(
                                onClick = { viewModel.dismissFailedOfflineSale(failed.localId) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.offline_failed_dismiss_button),
                                    color = brand.errorRed,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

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
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_quick_actions_row"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onNavigateNewSale,
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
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
                                text = stringResource(R.string.quick_action_sell),
                                color = brand.onAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        OutlinedButton(
                            onClick = onNavigateLiveCatalog,
                            border = BorderStroke(1.2.dp, brand.onPrimary.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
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
                                text = stringResource(R.string.quick_action_catalog),
                                color = brand.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        OutlinedButton(
                            onClick = onNavigateSocialPost,
                            border = BorderStroke(1.2.dp, brand.onPrimary.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_social_post_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = brand.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.quick_action_social_post),
                                color = brand.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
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
                            title = "Stock en Atención",
                            value = "${visibleLowStockAlerts.size} bajo • $outOfStockCount sin stock",
                            accentColor = if (visibleLowStockAlerts.isNotEmpty() || outOfStockCount > 0) StockAmber else brand.positiveGreen,
                            icon = Icons.Default.WarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (checklist?.shouldShowCard == true) {
            item {
                GettingStartedChecklistCard(
                    state = checklist!!,
                    onStepClick = { stepId ->
                        when (stepId) {
                            GettingStartedStepId.SAVE_PHONE,
                            GettingStartedStepId.ADD_SELLER -> onNavigateSettings()
                            GettingStartedStepId.ADD_PRODUCT -> onNavigateStock()
                            GettingStartedStepId.PUBLISH_CATALOG,
                            GettingStartedStepId.SHARE_CATALOG -> onNavigateLiveCatalog()
                        }
                    },
                    onDismiss = { viewModel.dismissGettingStartedChecklist() }
                )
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

        if (receivableRows.isNotEmpty()) {
            val totalReceivables = receivableRows.sumOf { it.totalPendingBalance }
            item {
                Card(
                    onClick = onNavigateAccountsReceivable,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.2.dp, StockAmber.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_receivables_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = StockAmber)
                            Column {
                                Text(
                                    text = "${stringResource(R.string.nav_accounts_receivable)} (${receivableRows.size})",
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Por cobrar: ${formatCurrency(totalReceivables)}",
                                    color = StockAmber,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = brand.textMuted)
                    }
                }
            }
        }

        // Collapsible low-stock alert row (OWNER / ADMIN / SUPERUSER only; never SELLER)
        if (isAdminView && visibleLowStockAlerts.isNotEmpty()) {
            item {
                CollapsibleLowStockAlertRow(
                    products = visibleLowStockAlerts,
                    onDismissProduct = { viewModel.dismissLowStockAlert(it) },
                    onDismissAll = { viewModel.dismissAllLowStockAlerts() }
                )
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_sales_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.empty_sales_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = stringResource(R.string.empty_sales_body),
                            color = brand.textMuted,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                        Button(
                            onClick = onNavigateNewSale,
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("empty_sales_cta_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddShoppingCart,
                                contentDescription = null,
                                tint = brand.onAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.empty_sales_cta),
                                color = brand.onAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            items(sales.take(10), key = { it.id }) { sale ->
                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(sale.createdAtMs))
                val isPendingSync = sale.id in pendingSyncSaleIds
                val balancePending = sale.resolvedBalancePending()
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sale_history_card_${sale.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = sale.shortReceiptCode(),
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    SalePaymentStatusPill(
                                        status = sale.resolvedPaymentStatus(),
                                        balancePending = balancePending
                                    )
                                    if (isPendingSync) {
                                        Surface(
                                            color = StockAmber.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier.testTag("sale_pending_sync_${sale.id}")
                                        ) {
                                            Text(
                                                text = stringResource(R.string.sale_pending_sync_chip),
                                                color = StockAmber,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = sale.itemsSummary,
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(sale.resolvedPaymentMethod().label)
                                        if (sale.clientName.isNotBlank()) append(" • ${sale.clientName}")
                                        append(" • ${sale.sellerName} • $timeStr hs")
                                    },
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

                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { receiptDialogSale = sale },
                                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("share_receipt_btn_${sale.id}")
                            ) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.receipt_share_short_button),
                                    color = brand.primaryContent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (balancePending > 0.01) {
                                Button(
                                    onClick = { collectionTargetSale = sale },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("record_collection_btn_${sale.id}")
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Cobrar",
                                        color = brand.onAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            if (balancePending > 0.01 || sale.resolvedAmountPaid() > 0.01) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.loadPaymentsForSale(sale.id)
                                        paymentsHistorySale = sale
                                    },
                                    border = BorderStroke(1.dp, brand.border),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("sale_payments_btn_${sale.id}")
                                ) {
                                    Icon(Icons.Default.History, contentDescription = "Historial de cobros", tint = brand.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val targetReceipt = receiptDialogSale
    if (targetReceipt != null) {
        ShareReceiptDialog(
            sale = targetReceipt,
            storeName = store?.name.orEmpty(),
            onDismiss = { receiptDialogSale = null }
        )
    }

    val targetCollection = collectionTargetSale
    if (targetCollection != null) {
        RecordSalePaymentDialog(
            sale = targetCollection,
            onDismiss = { collectionTargetSale = null },
            onConfirm = { amount, method, note ->
                if (viewModel.recordSaleCollection(targetCollection.id, amount, method, note)) {
                    collectionTargetSale = null
                }
            }
        )
    }

    val historySale = paymentsHistorySale
    if (historySale != null) {
        val latestSale = sales.firstOrNull { it.id == historySale.id } ?: historySale
        val filteredPayments = salePayments.filter { it.saleId == latestSale.id }
        SalePaymentsHistoryDialog(
            sale = latestSale,
            payments = filteredPayments,
            canVoid = isAdminView,
            onDismiss = { paymentsHistorySale = null },
            onVoidPayment = { payment -> viewModel.voidSaleCollection(payment.id) },
            onRecordNewPayment = {
                paymentsHistorySale = null
                collectionTargetSale = latestSale
            }
        )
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

@Composable
private fun GettingStartedChecklistCard(
    state: GettingStartedChecklistState,
    onStepClick: (GettingStartedStepId) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.2.dp, brand.accent.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("getting_started_checklist_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.checklist_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp
                    )
                    Text(
                        text = stringResource(
                            R.string.checklist_progress_label,
                            state.completedCount,
                            state.totalCount
                        ),
                        color = brand.accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("getting_started_dismiss_button")
                ) {
                    Text(
                        text = stringResource(R.string.checklist_dismiss),
                        color = brand.textMuted,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    )
                }
            }

            state.steps.forEach { step ->
                val labelRes = when (step.id) {
                    GettingStartedStepId.SAVE_PHONE -> R.string.checklist_step_phone
                    GettingStartedStepId.ADD_PRODUCT -> R.string.checklist_step_product
                    GettingStartedStepId.PUBLISH_CATALOG -> R.string.checklist_step_catalog_publish
                    GettingStartedStepId.SHARE_CATALOG -> R.string.checklist_step_catalog_share
                    GettingStartedStepId.ADD_SELLER -> R.string.checklist_step_seller
                }
                Surface(
                    color = if (step.completed) {
                        brand.positiveGreen.copy(alpha = 0.08f)
                    } else {
                        brand.surfaceVariant
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (step.completed) brand.positiveGreen.copy(alpha = 0.35f) else brand.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onStepClick(step.id) }
                        .testTag("getting_started_step_${step.id.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (step.completed) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.RadioButtonUnchecked
                            },
                            contentDescription = null,
                            tint = if (step.completed) brand.positiveGreen else brand.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(labelRes),
                            color = if (step.completed) brand.textMuted else brand.textPrimary,
                            fontWeight = if (step.completed) FontWeight.Medium else FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = brand.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
