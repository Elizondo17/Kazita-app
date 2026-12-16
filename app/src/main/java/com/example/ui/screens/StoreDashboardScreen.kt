package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ClosingPeriod
import com.example.data.model.GettingStartedChecklistState
import com.example.data.model.GettingStartedStepId
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.PreOrderStatus
import com.example.data.model.countUnpublishedCatalogChanges
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.CollapsibleLowStockAlertRow
import com.example.ui.components.RecordSalePaymentDialog
import com.example.ui.components.SalePaymentStatusPill
import com.example.ui.components.SalePaymentsHistoryDialog
import com.example.ui.components.ShareReceiptDialog
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.KazitaWindowWidthClass
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.LocalKazitaWindowWidthClass
import com.example.ui.viewmodel.KazitaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreDashboardScreen(
    viewModel: KazitaViewModel,
    onNavigateNewSale: () -> Unit,
    onNavigateLiveCatalog: () -> Unit,
    onNavigateStock: () -> Unit,
    onNavigatePreOrders: () -> Unit,
    onNavigateSettings: () -> Unit = {},
    onNavigateAddSeller: () -> Unit = onNavigateSettings,
    onNavigateAccountsReceivable: () -> Unit = {},
    onNavigateSocialPost: () -> Unit = {}
) {
    val brand = LocalKazitaBrand.current
    val widthClass = LocalKazitaWindowWidthClass.current
    val warningColor = brand.warningAmber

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
    val publishedCatalogSnapshot by viewModel.publishedCatalogSnapshot.collectAsState()

    var receiptDialogSale by remember { mutableStateOf<KazitaSale?>(null) }
    var collectionTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var paymentsHistorySale by remember { mutableStateOf<KazitaSale?>(null) }
    var dashboardMenuExpanded by remember { mutableStateOf(false) }
    var showCleanupSheet by rememberSaveable { mutableStateOf(false) }
    var deleteTargetSale by remember { mutableStateOf<KazitaSale?>(null) }

    LaunchedEffect(store?.id) {
        val currentStore = store
        if (currentStore != null) {
            viewModel.loadClosingPeriodData(ClosingPeriod.TODAY)
            if (publishedCatalogSnapshot?.storeId != currentStore.id) {
                viewModel.refreshPublishedCatalogSnapshot()
            }
        }
    }

    val isAdminView = session?.role?.isStoreManager == true
    val showSensitive = !isSensitiveHidden
    val showSellerProfit = if (isAdminView) !isSensitiveHidden else !isSellerProfitHidden

    val todayClosing = remember(sales, closingRangeSales, products, session, activeSeller) {
        viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
    }
    val todaySalesCount = todayClosing?.salesCount ?: 0
    val todaySalesTotal = todayClosing?.totalSold ?: 0.0
    val todayCollected = todayClosing?.totalCollected ?: 0.0
    val todayOnCredit = todayClosing?.totalOnCredit ?: 0.0
    val todayNetProfit = todayClosing?.netProfit ?: 0.0
    val sellerTodayProfit = todayClosing?.totalSellerCommissions ?: 0.0

    val activePreOrders = remember(preOrders) {
        preOrders.filter { it.status != PreOrderStatus.ENTREGADO }
    }
    val activeDepositsTotal = remember(activePreOrders) {
        activePreOrders.sumOf { it.depositAmount }
    }
    val readyToNotifyPreOrders = remember(activePreOrders) {
        activePreOrders.filter { it.status == PreOrderStatus.STOCK_DISPONIBLE_AVISAR }
    }
    val outOfStockCount = remember(products) { products.count { it.isOutOfStock } }
    val activeSnapshotForStore = remember(publishedCatalogSnapshot, store?.id) {
        publishedCatalogSnapshot?.takeIf { it.storeId == store?.id }
    }
    val unpublishedCatalogChanges = remember(products, activeSnapshotForStore) {
        countUnpublishedCatalogChanges(products, activeSnapshotForStore)
    }

    val hasAlertsToReview = (isAdminView && (visibleLowStockAlerts.isNotEmpty() || outOfStockCount > 0)) ||
        receivableRows.isNotEmpty() ||
        activePreOrders.isNotEmpty() ||
        (isAdminView && unpublishedCatalogChanges > 0)

    val bottomContentPadding = rememberImeSafeListBottomPadding(extraBottom = 92.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 1040.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = bottomContentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        modifier = Modifier.padding(12.dp),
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
                                text = "Reposición detectada",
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
                val alertColor = if (isUrgent) brand.errorRed else warningColor
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = alertColor.copy(alpha = 0.12f)),
                    border = BorderStroke(1.4.dp, alertColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_expiry_warning_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "Aviso de vencimiento",
                            tint = alertColor
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isUrgent) {
                                    "Vencimiento inminente: ${warning.remainingDays} día(s)"
                                } else {
                                    "Tu tienda vence en ${warning.remainingDays} día(s)"
                                },
                                color = alertColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "Vence el ${formatShortDate(warning.expiresAtMs)}. Escribile a ${KazitaSampleData.SUPERUSER_EMAIL} para renovar.",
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
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = if (unreadTeam.isNotEmpty()) brand.accent else brand.primaryContent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (unreadTeam.isNotEmpty()) {
                                    "Avisos del equipo (${unreadTeam.size} sin leer)"
                                } else {
                                    "Avisos del equipo"
                                },
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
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
                    }
                }
            }
        }

        // Store Hero Card + Quick Actions
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = brand.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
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
                                size = 46.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hoy en tu tienda",
                                color = brand.onPrimary.copy(alpha = 0.82f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = store?.name ?: "Kazita",
                                color = brand.onPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!isAdminView && activeSeller != null) {
                                val cleanSellerName = sanitizeMemberDisplayName(activeSeller!!.name, activeSeller!!.email)
                                Text(
                                    text = cleanSellerName,
                                    color = brand.onPrimary.copy(alpha = 0.86f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isAdminView) {
                            Box {
                                IconButton(
                                    onClick = { dashboardMenuExpanded = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("dashboard_more_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = stringResource(R.string.cleanup_pending_menu_item),
                                        tint = brand.onPrimary
                                    )
                                }
                                DropdownMenu(
                                    expanded = dashboardMenuExpanded,
                                    onDismissRequest = { dashboardMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.cleanup_pending_menu_item)) },
                                        leadingIcon = {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = null)
                                        },
                                        onClick = {
                                            dashboardMenuExpanded = false
                                            showCleanupSheet = true
                                        },
                                        modifier = Modifier.testTag("dashboard_cleanup_pending_menu_item")
                                    )
                                }
                            }
                        }
                    }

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
                            shape = RoundedCornerShape(12.dp),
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
                            border = BorderStroke(1.2.dp, brand.onPrimary.copy(alpha = 0.72f)),
                            shape = RoundedCornerShape(12.dp),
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
                            border = BorderStroke(1.2.dp, brand.onPrimary.copy(alpha = 0.72f)),
                            shape = RoundedCornerShape(12.dp),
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

        // Today KPIs (Omit profit/commission tiles completely when hidden — never show dots)
        item {
            val showSecondRow = todayOnCredit > 0.01 ||
                (isAdminView && showSensitive) ||
                (!isAdminView && showSellerProfit) ||
                activeDepositsTotal > 0.01

            if (widthClass != KazitaWindowWidthClass.COMPACT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTileCard(
                        title = stringResource(R.string.dashboard_today_collected),
                        value = formatCurrency(todayCollected),
                        accentColor = brand.positiveGreen,
                        icon = Icons.Default.Payments,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_today_collected_metric")
                    )
                    MetricTileCard(
                        title = stringResource(R.string.dashboard_today_sales_count),
                        value = "$todaySalesCount (${formatCurrency(todaySalesTotal)})",
                        accentColor = brand.primaryContent,
                        icon = Icons.Default.ShoppingBag,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_today_sales_metric")
                    )
                    if (showSecondRow) {
                        MetricTileCard(
                            title = stringResource(R.string.dashboard_today_on_credit),
                            value = formatCurrency(todayOnCredit),
                            accentColor = if (todayOnCredit > 0.01) warningColor else brand.textSecondary,
                            icon = Icons.Default.AccountBalanceWallet,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_today_credit_metric")
                        )
                        if (isAdminView && showSensitive) {
                            MetricTileCard(
                                title = stringResource(R.string.dashboard_today_profit),
                                value = formatCurrency(todayNetProfit),
                                accentColor = brand.accent,
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_today_profit_metric")
                            )
                        } else if (!isAdminView && showSellerProfit) {
                            MetricTileCard(
                                title = stringResource(R.string.dashboard_today_commission),
                                value = formatCurrency(sellerTodayProfit),
                                accentColor = brand.accent,
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("seller_profit_metric")
                            )
                        } else if (activeDepositsTotal > 0.01) {
                            MetricTileCard(
                                title = "Señas activas",
                                value = formatCurrency(activeDepositsTotal),
                                accentColor = brand.secondaryContent,
                                icon = Icons.Default.BookmarkAdded,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTileCard(
                            title = stringResource(R.string.dashboard_today_collected),
                            value = formatCurrency(todayCollected),
                            accentColor = brand.positiveGreen,
                            icon = Icons.Default.Payments,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_today_collected_metric")
                        )
                        MetricTileCard(
                            title = stringResource(R.string.dashboard_today_sales_count),
                            value = "$todaySalesCount (${formatCurrency(todaySalesTotal)})",
                            accentColor = brand.primaryContent,
                            icon = Icons.Default.ShoppingBag,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_today_sales_metric")
                        )
                    }

                    if (showSecondRow) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricTileCard(
                                title = stringResource(R.string.dashboard_today_on_credit),
                                value = formatCurrency(todayOnCredit),
                                accentColor = if (todayOnCredit > 0.01) warningColor else brand.textSecondary,
                                icon = Icons.Default.AccountBalanceWallet,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_today_credit_metric")
                            )

                            if (isAdminView && showSensitive) {
                                MetricTileCard(
                                    title = stringResource(R.string.dashboard_today_profit),
                                    value = formatCurrency(todayNetProfit),
                                    accentColor = brand.accent,
                                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dashboard_today_profit_metric")
                                )
                            } else if (!isAdminView && showSellerProfit) {
                                MetricTileCard(
                                    title = stringResource(R.string.dashboard_today_commission),
                                    value = formatCurrency(sellerTodayProfit),
                                    accentColor = brand.accent,
                                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("seller_profit_metric")
                                )
                            } else if (activeDepositsTotal > 0.01) {
                                MetricTileCard(
                                    title = "Señas activas",
                                    value = formatCurrency(activeDepositsTotal),
                                    accentColor = brand.secondaryContent,
                                    icon = Icons.Default.BookmarkAdded,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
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
                            GettingStartedStepId.SAVE_PHONE -> onNavigateSettings()
                            GettingStartedStepId.ADD_SELLER -> onNavigateAddSeller()
                            GettingStartedStepId.ADD_PRODUCT -> onNavigateStock()
                            GettingStartedStepId.PUBLISH_CATALOG,
                            GettingStartedStepId.SHARE_CATALOG -> onNavigateLiveCatalog()
                        }
                    },
                    onDismiss = { viewModel.dismissGettingStartedChecklist() }
                )
            }
        }

        // Compact Clickable Alerts Section
        if (hasAlertsToReview) {
            item {
                Text(
                    text = stringResource(R.string.dashboard_alerts_title),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    modifier = Modifier.testTag("dashboard_alerts_title")
                )
            }

            if (isAdminView && unpublishedCatalogChanges > 0) {
                item {
                    CompactAlertNavCard(
                        icon = Icons.Default.CloudUpload,
                        title = "Catálogo con $unpublishedCatalogChanges cambios sin publicar",
                        subtitle = "Tocá para actualizar precios y stock en tu catálogo",
                        tintColor = warningColor,
                        onClick = onNavigateLiveCatalog,
                        modifier = Modifier.testTag("dashboard_alert_catalog_changes")
                    )
                }
            }

            if (receivableRows.isNotEmpty()) {
                val totalReceivables = receivableRows.sumOf { it.totalPendingBalance }
                item {
                    CompactAlertNavCard(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "${stringResource(R.string.nav_accounts_receivable)} (${receivableRows.size})",
                        subtitle = "Por cobrar: ${formatCurrency(totalReceivables)}",
                        tintColor = warningColor,
                        onClick = onNavigateAccountsReceivable,
                        modifier = Modifier.testTag("dashboard_receivables_card")
                    )
                }
            }

            if (activePreOrders.isNotEmpty()) {
                val readyCount = readyToNotifyPreOrders.size
                val preOrderSubtitle = buildString {
                    if (readyCount > 0) {
                        append("$readyCount listo(s) para avisar por WhatsApp")
                    } else {
                        append("${activePreOrders.size} activo(s)")
                    }
                    if (activeDepositsTotal > 0.01) {
                        append(" • Señas ${formatCurrency(activeDepositsTotal)}")
                    }
                }
                item {
                    CompactAlertNavCard(
                        icon = if (readyCount > 0) Icons.Default.NotificationsActive else Icons.Default.BookmarkAdded,
                        title = "Encargos pendientes (${activePreOrders.size})",
                        subtitle = preOrderSubtitle,
                        tintColor = if (readyCount > 0) brand.accent else brand.primaryContent,
                        onClick = onNavigatePreOrders,
                        modifier = Modifier.testTag("dashboard_alert_preorders")
                    )
                }
            }

            if (isAdminView && (visibleLowStockAlerts.isNotEmpty() || outOfStockCount > 0)) {
                item {
                    CompactAlertNavCard(
                        icon = Icons.Default.Inventory2,
                        title = "Stock para revisar",
                        subtitle = "${visibleLowStockAlerts.size} con poco stock • $outOfStockCount sin stock",
                        tintColor = if (outOfStockCount > 0) brand.errorRed else warningColor,
                        onClick = onNavigateStock,
                        modifier = Modifier.testTag("dashboard_alert_stock")
                    )
                }
            }

            if (isAdminView && visibleLowStockAlerts.isNotEmpty()) {
                item {
                    CollapsibleLowStockAlertRow(
                        products = visibleLowStockAlerts,
                        onDismissProduct = { viewModel.dismissLowStockAlert(it) },
                        onDismissAll = { viewModel.dismissAllLowStockAlerts() }
                    )
                }
            }
        }

        // Compact Recent Sales
        item {
            Text(
                text = "${stringResource(R.string.dashboard_recent_sales_title)} (${sales.size})",
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp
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
                val timeStr = remember(sale.createdAtMs) {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(sale.createdAtMs))
                }
                val isPendingSync = sale.id in pendingSyncSaleIds
                val balancePending = sale.resolvedBalancePending()
                val hasPaymentHistory = balancePending > 0.01 || sale.resolvedAmountPaid() > 0.01
                var menuExpanded by remember(sale.id) { mutableStateOf(false) }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sale_history_card_${sale.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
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
                                        color = warningColor.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.testTag("sale_pending_sync_${sale.id}")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.sale_pending_sync_chip),
                                            color = warningColor,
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(sale.resolvedPaymentMethod().label)
                                    if (sale.clientName.isNotBlank()) append(" • ${sale.clientName}")
                                    val firstName = extractAttendantFirstName(sale.sellerName)
                                    append(" • $firstName • $timeStr hs")
                                },
                                color = brand.textMuted,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrency(sale.totalAmount),
                                color = brand.accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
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

                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sale_menu_${sale.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opciones de la venta",
                                    tint = brand.textSecondary
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.receipt_share_short_button)) },
                                    leadingIcon = {
                                        Icon(Icons.Default.ReceiptLong, contentDescription = null)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        receiptDialogSale = sale
                                    },
                                    modifier = Modifier.testTag("share_receipt_btn_${sale.id}")
                                )
                                if (balancePending > 0.01) {
                                    DropdownMenuItem(
                                        text = { Text("Cobrar saldo") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Payments, contentDescription = null)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            collectionTargetSale = sale
                                        },
                                        modifier = Modifier.testTag("record_collection_btn_${sale.id}")
                                    )
                                }
                                if (hasPaymentHistory) {
                                    DropdownMenuItem(
                                        text = { Text("Historial de cobros") },
                                        leadingIcon = {
                                            Icon(Icons.Default.History, contentDescription = null)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            viewModel.loadPaymentsForSale(sale.id)
                                            paymentsHistorySale = sale
                                        },
                                        modifier = Modifier.testTag("sale_payments_btn_${sale.id}")
                                    )
                                }
                                if (isAdminView) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = stringResource(R.string.cleanup_delete_single_sale),
                                                color = brand.errorRed
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = null,
                                                tint = brand.errorRed
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            deleteTargetSale = sale
                                        },
                                        modifier = Modifier.testTag("delete_sale_btn_${sale.id}")
                                    )
                                }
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
            kazitaBrandHidden = store?.kazitaBrandHidden == true,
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

    val targetDeleteSale = deleteTargetSale
    if (targetDeleteSale != null && isAdminView) {
        SingleSaleDeleteDialog(
            sale = targetDeleteSale,
            onDismiss = { deleteTargetSale = null },
            onConfirm = { returnStock ->
                viewModel.deleteSingleSale(targetDeleteSale.id, returnStock)
                deleteTargetSale = null
            }
        )
    }

    if (showCleanupSheet && isAdminView) {
        CleanupPendingModalSheet(
            viewModel = viewModel,
            initialTabIndex = 1,
            onDismiss = { showCleanupSheet = false }
        )
    }
}

@Composable
private fun SingleSaleDeleteDialog(
    sale: KazitaSale,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var returnStock by rememberSaveable(sale.id) { mutableStateOf(true) }
    val hasPaymentOrCredit = sale.resolvedBalancePending() > 0.01 || sale.resolvedAmountPaid() > 0.01
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = {
            Text(
                text = stringResource(R.string.cleanup_delete_single_sale),
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(
                        R.string.cleanup_delete_single_sale_confirm,
                        sale.shortReceiptCode(),
                        formatCurrency(sale.totalAmount)
                    ),
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
                if (hasPaymentOrCredit) {
                    Surface(
                        color = brand.warningAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, brand.warningAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = brand.warningAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.cleanup_credit_warning),
                                color = brand.textPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { returnStock = !returnStock },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.cleanup_return_stock_toggle),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = returnStock,
                        onCheckedChange = { returnStock = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = brand.accent),
                        modifier = Modifier.testTag("single_sale_return_stock_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(returnStock) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_single_sale_button")
            ) {
                Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = brand.textMuted)
            }
        }
    )
}

@Composable
private fun CompactAlertNavCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tintColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, tintColor.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(tintColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = tintColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = brand.textMuted
            )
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
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(15.dp)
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
                fontSize = 17.5.sp,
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

@androidx.compose.ui.tooling.preview.Preview(name = "Dashboard Light 360dp", showBackground = true, widthDp = 360)
@androidx.compose.ui.tooling.preview.Preview(name = "Dashboard Dark 840dp", showBackground = true, widthDp = 840)
@Composable
private fun StoreDashboardCardsPreview() {
    com.example.ui.theme.KazitaTheme(themeMode = com.example.ui.theme.ThemeMode.LIGHT) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalKazitaBrand.current.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricTileCard(
                    title = "Vendido hoy",
                    value = "$128.500",
                    accentColor = LocalKazitaBrand.current.accent,
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
                MetricTileCard(
                    title = "Ganancia neta hoy",
                    value = "$41.200",
                    accentColor = LocalKazitaBrand.current.positiveGreen,
                    icon = Icons.Default.AccountBalanceWallet,
                    modifier = Modifier.weight(1f)
                )
            }
            CompactAlertNavCard(
                icon = Icons.Default.Inventory2,
                title = "Alertas de stock",
                subtitle = "3 productos con poco o sin stock",
                tintColor = LocalKazitaBrand.current.warningAmber,
                onClick = {}
            )
        }
    }
}

