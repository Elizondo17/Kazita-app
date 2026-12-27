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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CartLineItem
import com.example.data.model.ClosingPeriod
import com.example.data.model.GettingStartedChecklistState
import com.example.data.model.GettingStartedStepId
import com.example.data.model.KazitaExchangeLine
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaReturn
import com.example.data.model.KazitaReturnReason
import com.example.data.model.KazitaReturnResolution
import com.example.data.model.KazitaReturnStatus
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.PreOrderStatus
import com.example.data.model.SalePaymentMethod
import com.example.data.model.computeSaleReturnOrExchange
import com.example.data.model.countUnpublishedCatalogChanges
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.data.model.formatTimeShort
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.CollapsibleLowStockAlertRow
import com.example.ui.components.KazitaFormDialog
import com.example.data.model.WaitlistStatus
import com.example.data.model.buildWaitlistArrivalWhatsappMessage
import com.example.ui.components.RecordSalePaymentDialog
import com.example.ui.components.SalePaymentStatusPill
import com.example.ui.components.SalePaymentsHistoryDialog
import com.example.ui.components.ShareReceiptDialog
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.openWhatsAppChat
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.KazitaWindowWidthClass
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.LocalKazitaWindowWidthClass
import com.example.ui.theme.WhatsAppGreen
import com.example.data.model.computeInstallmentDashboardAlert
import com.example.data.model.isGiftCardSale
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.SaleReceiptGenerator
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
    onNavigateInstallments: () -> Unit = onNavigateAccountsReceivable,
    onNavigateSocialPost: () -> Unit = {},
    onNavigateWaitlist: () -> Unit = onNavigatePreOrders
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val widthClass = LocalKazitaWindowWidthClass.current
    val warningColor = brand.warningAmber

    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val returns by viewModel.activeStoreReturns.collectAsState()
    val preOrders by viewModel.activeStorePreOrders.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()
    val restockBanner by viewModel.restockAlertBanner.collectAsState()
    val restockWaitlistAlert by viewModel.restockWaitlistAlert.collectAsState()
    val waitlistTotalWaiting by viewModel.activeWaitlistTotalWaiting.collectAsState()
    val expiryWarnings by viewModel.storeExpiryWarnings.collectAsState()
    val teamNotifications by viewModel.teamNotifications.collectAsState()
    val visibleLowStockAlerts by viewModel.activeVisibleLowStockAlerts.collectAsState()
    val checklist by viewModel.gettingStartedChecklist.collectAsState()
    val pendingSyncSaleIds by viewModel.pendingSyncSaleIds.collectAsState()
    val failedOfflineSales by viewModel.failedOfflineSales.collectAsState()
    val receivableRows by viewModel.activeReceivableRows.collectAsState()
    val salePayments by viewModel.salePayments.collectAsState()
    val installmentAlert = remember(sales, salePayments) {
        computeInstallmentDashboardAlert(sales, salePayments)
    }
    val closingRangeSales by viewModel.closingRangeSales.collectAsState()
    val publishedCatalogSnapshot by viewModel.publishedCatalogSnapshot.collectAsState()
    val paymentInfo by viewModel.activeStorePaymentInfo.collectAsState()
    val paymentMethodsSettings by viewModel.activeStorePaymentMethodsSettings.collectAsState()

    var receiptDialogSale by remember { mutableStateOf<KazitaSale?>(null) }
    var collectionTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var paymentsHistorySale by remember { mutableStateOf<KazitaSale?>(null) }
    var dashboardMenuExpanded by remember { mutableStateOf(false) }
    var showCleanupSheet by rememberSaveable { mutableStateOf(false) }
    var deleteTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var returnTargetSale by remember { mutableStateOf<KazitaSale?>(null) }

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
    val canSellerRegisterReturn = !isAdminView &&
        session?.role == KazitaRole.SELLER &&
        store?.sellersCanRegisterReturns == true
    val showSensitive = !isSensitiveHidden
    val showSellerProfit = if (isAdminView) !isSensitiveHidden else !isSellerProfitHidden

    val todayClosing = remember(sales, returns, closingRangeSales, products, session, activeSeller) {
        viewModel.computeClosingForPeriod(ClosingPeriod.TODAY)
    }
    val todaySalesCount = todayClosing?.salesCount ?: 0
    val todaySalesTotal = todayClosing?.totalSold ?: 0.0
    val todayReturnsTotal = todayClosing?.totalReturns ?: 0.0
    val todayNetSales = todayClosing?.netSales ?: todaySalesTotal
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
                .fillMaxWidth()
                .testTag("dashboard_lazy_column"),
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

        val wlAlert = restockWaitlistAlert
        if (wlAlert != null && wlAlert.entries.isNotEmpty()) {
            item {
                val nextEntry = wlAlert.entries.first()
                Card(
                    colors = CardDefaults.cardColors(containerColor = WhatsAppGreen.copy(alpha = 0.12f)),
                    border = BorderStroke(1.5.dp, WhatsAppGreen),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restock_waitlist_alert_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = WhatsAppGreen
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    R.string.waitlist_restock_banner_title,
                                    wlAlert.productName,
                                    wlAlert.waitingCount
                                ),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "Siguiente: ${nextEntry.customerName.ifBlank { nextEntry.customerPhone }}",
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Button(
                            onClick = {
                                val msg = buildWaitlistArrivalWhatsappMessage(
                                    entry = nextEntry,
                                    storeName = store?.name.orEmpty(),
                                    currentProductName = wlAlert.productName
                                )
                                openWhatsAppChat(context, nextEntry.customerPhone, msg)
                                viewModel.updateWaitlistStatus(nextEntry.id, WaitlistStatus.AVISADO)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("restock_waitlist_notify_next_button")
                        ) {
                            Text(
                                text = stringResource(R.string.waitlist_notify_wa_cta),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        } else if (waitlistTotalWaiting > 0) {
            item {
                Card(
                    onClick = onNavigateWaitlist,
                    colors = CardDefaults.cardColors(containerColor = warningColor.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, warningColor.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_waitlist_summary_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = warningColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.waitlist_dashboard_summary, waitlistTotalWaiting),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Ver",
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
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
            if (todayReturnsTotal > 0.01) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricTileCard(
                        title = stringResource(R.string.closing_kpi_returns),
                        value = "−${formatCurrency(todayReturnsTotal)}",
                        accentColor = brand.errorRed,
                        icon = Icons.AutoMirrored.Filled.Undo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_today_returns_metric")
                    )
                    MetricTileCard(
                        title = stringResource(R.string.closing_kpi_net_sales),
                        value = formatCurrency(todayNetSales),
                        accentColor = brand.primaryContent,
                        icon = Icons.Default.ShoppingBag,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_today_net_sales_metric")
                    )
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

            if (installmentAlert.overdueCount > 0) {
                item {
                    CompactAlertNavCard(
                        icon = Icons.Default.Warning,
                        title = "${stringResource(R.string.installments_alert_overdue)} (${installmentAlert.overdueCount})",
                        subtitle = "Total atrasado: ${formatCurrency(installmentAlert.overdueAmount)}",
                        tintColor = brand.errorRed,
                        onClick = onNavigateInstallments,
                        modifier = Modifier.testTag("dashboard_alert_installments_overdue")
                    )
                }
            }
            if (installmentAlert.dueTodayCount > 0) {
                item {
                    CompactAlertNavCard(
                        icon = Icons.Default.CalendarMonth,
                        title = "${stringResource(R.string.installments_alert_due_today)} (${installmentAlert.dueTodayCount})",
                        subtitle = "A cobrar hoy: ${formatCurrency(installmentAlert.dueTodayAmount)}",
                        tintColor = warningColor,
                        onClick = onNavigateInstallments,
                        modifier = Modifier.testTag("dashboard_alert_installments_today")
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
                    formatTimeShort(sale.createdAtMs)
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
                                val retStatus = sale.resolvedReturnStatus()
                                if (retStatus != KazitaReturnStatus.NINGUNA) {
                                    Surface(
                                        color = brand.errorRed.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.testTag("sale_return_status_${sale.id}")
                                    ) {
                                        Text(
                                            text = if (retStatus == KazitaReturnStatus.TOTAL) "Devuelta" else "Dev. parcial",
                                            color = brand.errorRed,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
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
                            if (sale.promoDiscountAmount > 0.01) {
                                Text(
                                    text = "Promo −${formatCurrency(sale.promoDiscountAmount)}",
                                    color = brand.positiveGreen,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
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
                                val canReturnThisSale = sale.hasReturnableItems() && (
                                    isAdminView ||
                                        (canSellerRegisterReturn && sale.sellerEmail.equals(session?.email, ignoreCase = true))
                                    )
                                if (canReturnThisSale) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.return_or_exchange_cta)) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                                contentDescription = null,
                                                tint = brand.primaryContent
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            returnTargetSale = sale
                                        },
                                        modifier = Modifier.testTag("return_sale_btn_${sale.id}")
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
            paymentInfo = paymentInfo,
            bankInfoVisibility = paymentMethodsSettings.receiptBankInfoVisibility,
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

    val targetReturnSale = returnTargetSale
    if (targetReturnSale != null && (isAdminView || canSellerRegisterReturn)) {
        val variantsByProductId by viewModel.variantsByProductId.collectAsState()
        SaleReturnOrExchangeDialog(
            sale = targetReturnSale,
            products = products,
            returnWindowDays = store?.returnWindowDays ?: 30,
            showCommissionAdjustment = showSellerProfit,
            variantsByProductId = variantsByProductId,
            onRequestLoadVariants = { pid -> viewModel.loadProductVariantsIfNeeded(pid, includeDeleted = false) },
            onDismiss = { returnTargetSale = null },
            onConfirm = { returnedQtyMap, returnToStockMap, resolution, exchangeItems, paymentMethod, reason, reasonNote ->
                val created = viewModel.registerSaleReturnOrExchange(
                    saleId = targetReturnSale.id,
                    returnedQtyByLineIndex = returnedQtyMap,
                    returnToStockByLineIndex = returnToStockMap,
                    resolution = resolution,
                    exchangeCartLines = exchangeItems.mapNotNull { ex ->
                        products.firstOrNull { it.id == ex.productId }?.let {
                            CartLineItem(
                                product = it,
                                quantity = ex.quantity,
                                variantId = ex.variantId,
                                variantLabel = ex.variantLabel,
                                variantPriceOverride = if (ex.variantId.isNotBlank()) ex.unitPrice else null
                            )
                        }
                    },
                    paymentMethod = paymentMethod,
                    reason = reason,
                    reasonNote = reasonNote
                )
                if (created != null) {
                    returnTargetSale = null
                }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SaleReturnOrExchangeDialog(
    sale: KazitaSale,
    products: List<KazitaProduct>,
    returnWindowDays: Int,
    showCommissionAdjustment: Boolean,
    variantsByProductId: Map<String, List<com.example.data.model.ProductVariant>> = emptyMap(),
    onRequestLoadVariants: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (
        returnedQtyByLineIndex: Map<Int, Int>,
        returnToStockByLineIndex: Map<Int, Boolean>,
        resolution: KazitaReturnResolution,
        exchangeItems: List<KazitaExchangeLine>,
        paymentMethod: SalePaymentMethod,
        reason: KazitaReturnReason,
        reasonNote: String
    ) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val lines = remember(sale) { sale.resolvedLineItems() }
    val returnQtyMap = remember(sale.id) { mutableStateMapOf<Int, Int>() }
    val returnToStockMap = remember(sale.id) { mutableStateMapOf<Int, Boolean>() }
    var selectedReason by rememberSaveable(sale.id) { mutableStateOf(KazitaReturnReason.TALLE) }
    var reasonNote by rememberSaveable(sale.id) { mutableStateOf("") }
    var selectedResolution by rememberSaveable(sale.id) { mutableStateOf(KazitaReturnResolution.REEMBOLSO) }
    var selectedMethod by rememberSaveable(sale.id) { mutableStateOf(SalePaymentMethod.EFECTIVO) }
    var exchangeSearch by rememberSaveable(sale.id) { mutableStateOf("") }
    val exchangeQtyByProdId = remember(sale.id) { mutableStateMapOf<String, Int>() }
    val quickVariantExchangeOverrides = remember(sale.id) { mutableStateMapOf<String, KazitaExchangeLine>() }
    var sizeExchangeTargetLine by remember { mutableStateOf<Pair<Int, com.example.data.model.SaleReceiptLine>?>(null) }

    val exchangeLines = remember(exchangeQtyByProdId.toMap(), quickVariantExchangeOverrides.toMap(), products) {
        val base = exchangeQtyByProdId.entries.mapNotNull { (pid, qty) ->
            if (qty <= 0) return@mapNotNull null
            val prod = products.firstOrNull { it.id == pid } ?: return@mapNotNull null
            val unitPrice = prod.effectiveSalePrice()
            KazitaExchangeLine(
                productId = prod.id,
                productName = prod.name,
                quantity = qty,
                unitPrice = unitPrice,
                subtotal = kotlin.math.round((unitPrice * qty) * 100.0) / 100.0
            )
        }
        base + quickVariantExchangeOverrides.values
    }

    val calc = remember(
        sale,
        products,
        returnQtyMap.toMap(),
        returnToStockMap.toMap(),
        selectedResolution,
        exchangeLines,
        returnWindowDays
    ) {
        computeSaleReturnOrExchange(
            sale = sale,
            products = products,
            returnedQtyByLineIndex = returnQtyMap,
            returnToStockByLineIndex = returnToStockMap,
            resolution = selectedResolution,
            exchangeLines = exchangeLines,
            returnWindowDays = returnWindowDays
        )
    }

    val hasClientForCredit = sale.clientId.isNotBlank()
    val filteredExchangeProducts = remember(products, exchangeSearch) {
        val q = exchangeSearch.trim().lowercase()
        products.filter { p ->
            p.active && p.stock > 0 && (q.isBlank() || p.name.lowercase().contains(q) || p.category.lowercase().contains(q))
        }.take(6)
    }
    val canSubmit = calc.lineCalcs.isNotEmpty() &&
        (selectedResolution != KazitaReturnResolution.CAMBIO || exchangeLines.isNotEmpty()) &&
        (selectedResolution != KazitaReturnResolution.SALDO_A_FAVOR || hasClientForCredit)

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${stringResource(R.string.return_or_exchange_title)} • ${sale.shortReceiptCode()}",
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        content = {
            if (calc.exceededReturnWindow) {
                Surface(
                    color = brand.warningAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.warningAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("return_window_warning_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = brand.warningAmber, modifier = Modifier.size(18.dp))
                        Text(
                            text = stringResource(R.string.return_window_exceeded_warning, calc.daysSinceSale, returnWindowDays.coerceIn(1, 365)),
                            color = brand.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            lines.forEachIndexed { idx, line ->
                val remaining = line.remainingReturnableQuantity()
                val curRet = (returnQtyMap[idx] ?: 0).coerceIn(0, remaining)
                val toStock = returnToStockMap[idx] ?: true
                if (remaining > 0) {
                    Surface(
                        color = brand.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (curRet > 0) brand.accent else brand.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${line.quantity}x ${line.displayNameWithVariant()}",
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Disponible p/ devolver: $remaining • ${formatCurrency(line.subtotal)}",
                                        color = brand.textMuted,
                                        fontSize = 11.5.sp
                                    )
                                    if (products.firstOrNull { it.id == line.productId }?.hasVariants == true) {
                                        TextButton(
                                            onClick = {
                                                onRequestLoadVariants(line.productId)
                                                sizeExchangeTargetLine = idx to line
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("return_size_color_exchange_btn_$idx")
                                        ) {
                                            Text(
                                                text = stringResource(R.string.variants_exchange_button),
                                                color = brand.accent,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (curRet > 1) returnQtyMap[idx] = curRet - 1
                                            else returnQtyMap.remove(idx)
                                        },
                                        enabled = curRet > 0,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("sale_return_minus_$idx")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Menos", tint = brand.secondaryContent)
                                    }
                                    Text(
                                        text = "$curRet/$remaining",
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    IconButton(
                                        onClick = {
                                            if (curRet < remaining) returnQtyMap[idx] = curRet + 1
                                        },
                                        enabled = curRet < remaining,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("sale_return_plus_$idx")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Más", tint = brand.accent)
                                    }
                                }
                            }
                            if (curRet > 0) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FilterChip(
                                        selected = toStock,
                                        onClick = { returnToStockMap[idx] = true },
                                        label = { Text(stringResource(R.string.return_to_stock_label), fontSize = 11.5.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("return_line_stock_on_$idx")
                                    )
                                    FilterChip(
                                        selected = !toStock,
                                        onClick = { returnToStockMap[idx] = false },
                                        label = { Text(stringResource(R.string.return_discard_shrinkage_label), fontSize = 11.5.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("return_line_stock_off_$idx")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.return_reason_section),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                KazitaReturnReason.entries.forEach { reason ->
                    FilterChip(
                        selected = selectedReason == reason,
                        onClick = { selectedReason = reason },
                        label = { Text(reason.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("return_reason_${reason.name.lowercase()}")
                    )
                }
            }
            OutlinedTextField(
                value = reasonNote,
                onValueChange = { reasonNote = it.take(240) },
                label = { Text(stringResource(R.string.return_reason_note_label)) },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("return_reason_note_input")
            )

            Text(
                text = stringResource(R.string.return_resolution_section),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            val paidWithGiftCard = sale.giftCardAppliedAmount > 0.01 ||
                sale.resolvedPaymentMethod() == SalePaymentMethod.VALE ||
                isGiftCardSale(sale)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                KazitaReturnResolution.entries.forEach { res ->
                    val enabled = (res != KazitaReturnResolution.SALDO_A_FAVOR || hasClientForCredit) &&
                        !(paidWithGiftCard && res == KazitaReturnResolution.REEMBOLSO)
                    FilterChip(
                        selected = selectedResolution == res,
                        onClick = { if (enabled) selectedResolution = res },
                        enabled = enabled,
                        label = { Text(res.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.accent,
                            selectedLabelColor = brand.onAccent
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("return_resolution_${res.name.lowercase()}")
                    )
                }
            }
            if (paidWithGiftCard) {
                Text(
                    text = stringResource(R.string.gift_cards_return_no_cash_hint),
                    color = brand.warningAmber,
                    fontSize = 11.5.sp
                )
            }
            if (!hasClientForCredit) {
                Text(
                    text = "Saldo a favor requiere que la venta tenga cliente asignado.",
                    color = brand.textMuted,
                    fontSize = 11.sp
                )
            }

            if (selectedResolution == KazitaReturnResolution.CAMBIO) {
                OutlinedTextField(
                    value = exchangeSearch,
                    onValueChange = { exchangeSearch = it },
                    label = { Text(stringResource(R.string.return_exchange_search_label)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("return_exchange_search_input")
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    filteredExchangeProducts.forEach { prod ->
                        val curExQty = exchangeQtyByProdId[prod.id] ?: 0
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (curExQty > 0) brand.accent else brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${formatCurrency(prod.effectiveSalePrice())} • Stock ${prod.stock}", color = brand.textMuted, fontSize = 11.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (curExQty > 0) {
                                        IconButton(
                                            onClick = {
                                                if (curExQty > 1) exchangeQtyByProdId[prod.id] = curExQty - 1
                                                else exchangeQtyByProdId.remove(prod.id)
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Quitar cambio", tint = brand.secondaryContent)
                                        }
                                        Text("$curExQty", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                    }
                                    IconButton(
                                        onClick = {
                                            if (curExQty < prod.stock) exchangeQtyByProdId[prod.id] = curExQty + 1
                                        },
                                        enabled = curExQty < prod.stock,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("exchange_add_${prod.id}")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Sumar cambio", tint = brand.accent)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (selectedResolution == KazitaReturnResolution.REEMBOLSO ||
                (selectedResolution == KazitaReturnResolution.CAMBIO && kotlin.math.abs(calc.netDifference) > 0.01)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        SalePaymentMethod.EFECTIVO,
                        SalePaymentMethod.TRANSFERENCIA,
                        SalePaymentMethod.TARJETA,
                        SalePaymentMethod.OTRO
                    ).forEach { m ->
                        FilterChip(
                            selected = selectedMethod == m,
                            onClick = { selectedMethod = m },
                            label = { Text(m.label, fontSize = 11.5.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("return_method_${m.name.lowercase()}")
                        )
                    }
                }
            }

            Surface(
                color = brand.primary.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("return_summary_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Pagado devuelto: ${formatCurrency(calc.totalReturnedAmount)}",
                        color = brand.accent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        modifier = Modifier.testTag("sale_return_refund_preview")
                    )
                    if (calc.receivableReductionAmount > 0.01) {
                        Text(
                            text = "Descuenta saldo pendiente: −${formatCurrency(calc.receivableReductionAmount)}",
                            color = brand.positiveGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (calc.cashRefundAmount > 0.01) {
                        Text(
                            text = "A reembolsar (${selectedMethod.label}): ${formatCurrency(calc.cashRefundAmount)}",
                            color = brand.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (calc.storeCreditGranted > 0.01) {
                        Text(
                            text = "Saldo a favor del cliente: ${formatCurrency(calc.storeCreditGranted)}",
                            color = brand.positiveGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (calc.customerChargeAmount > 0.01) {
                        Text(
                            text = "Diferencia a cobrar (${selectedMethod.label}): ${formatCurrency(calc.customerChargeAmount)}",
                            color = brand.warningAmber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (showCommissionAdjustment && calc.totalCommissionReversed > 0.01) {
                        Text(
                            text = "Comisión a revertir: −${formatCurrency(calc.totalCommissionReversed)}",
                            color = brand.textSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    onConfirm(
                        returnQtyMap.toMap(),
                        returnToStockMap.toMap(),
                        selectedResolution,
                        exchangeLines,
                        selectedMethod,
                        selectedReason,
                        reasonNote
                    )
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_sale_return_button")
            ) {
                Text(stringResource(R.string.return_confirm_cta), color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )

    val szTarget = sizeExchangeTargetLine
    if (szTarget != null) {
        val (lineIdx, line) = szTarget
        val prod = products.firstOrNull { it.id == line.productId }
        if (prod != null) {
            SizeColorExchangeDialog(
                product = prod,
                oldVariantId = line.variantId,
                oldVariantLabel = line.variantLabel,
                oldUnitPricePaid = line.unitPrice,
                variants = variantsByProductId[prod.id].orEmpty(),
                onDismiss = { sizeExchangeTargetLine = null },
                onConfirmExchange = { newVariant, _ ->
                    returnQtyMap[lineIdx] = (returnQtyMap[lineIdx] ?: 1).coerceIn(1, line.remainingReturnableQuantity().coerceAtLeast(1))
                    returnToStockMap[lineIdx] = true
                    selectedReason = KazitaReturnReason.TALLE
                    selectedResolution = KazitaReturnResolution.CAMBIO
                    val qty = returnQtyMap[lineIdx] ?: 1
                    val newUnitPrice = newVariant.effectivePrice(prod.salePrice)
                    val newLabel = newVariant.resolvedLabel(prod.variantAttributes.map { it.name })
                    quickVariantExchangeOverrides["${prod.id}:${newVariant.id}"] = KazitaExchangeLine(
                        productId = prod.id,
                        productName = com.example.data.model.ProductVariantMath.formatProductWithVariant(prod.name, newLabel),
                        quantity = qty,
                        unitPrice = newUnitPrice,
                        subtotal = kotlin.math.round((newUnitPrice * qty) * 100.0) / 100.0,
                        variantId = newVariant.id,
                        variantLabel = newLabel
                    )
                    sizeExchangeTargetLine = null
                }
            )
        }
    }
}

@Composable
internal fun ReturnReceiptShareDialog(
    returnRecord: KazitaReturn,
    storeName: String,
    kazitaBrandHidden: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = {
            Text(
                text = stringResource(R.string.return_receipt_title),
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.testTag("return_receipt_share_dialog"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${returnRecord.shortReturnCode()} • ${returnRecord.resolution.label} (${formatCurrency(returnRecord.totalReturnedAmount)})",
                    color = brand.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
                Button(
                    onClick = {
                        SaleReceiptGenerator.shareReturnReceiptWhatsappText(context, returnRecord, storeName)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("return_receipt_share_wa_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.return_receipt_share_wa), color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        val file = SaleReceiptGenerator.generateReturnReceiptPdf(
                            context = context,
                            returnRecord = returnRecord,
                            storeName = storeName,
                            kazitaBrandHidden = kazitaBrandHidden
                        )
                        SaleReceiptGenerator.shareReturnReceiptPdf(context, file, returnRecord, storeName)
                    },
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("return_receipt_share_pdf_btn")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.return_receipt_share_pdf), color = brand.primaryContent, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cerrar", color = brand.textMuted)
            }
        }
    )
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

