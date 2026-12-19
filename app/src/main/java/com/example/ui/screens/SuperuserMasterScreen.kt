package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AccessSolicitud
import com.example.data.model.AnnouncementLevel
import com.example.data.model.AnnouncementScope
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AppVersionUtils
import com.example.data.model.AuditLogEntry
import com.example.data.model.BulkStoreActionResultSummary
import com.example.data.model.BulkStoreActionType
import com.example.data.model.IssuerConfig
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.MERCADOPAGO_FIXED_LINK_NOTICE
import com.example.data.model.PAYMENT_RECEIPT_FOOTER_LEGAL
import com.example.data.model.PaymentInfoConfig
import com.example.data.model.STORE_PAYMENT_METHODS
import com.example.data.model.SolicitudActionRetryState
import com.example.data.model.SolicitudStatus
import com.example.data.model.StoreDeletionState
import com.example.data.model.StoreHealthTrafficLight
import com.example.data.model.StoreMember
import com.example.data.model.StorePayment
import com.example.data.model.StorePlanTemplate
import com.example.data.model.StoreStatsSummary
import com.example.data.model.StoreSummary
import com.example.data.model.SuperuserAlertItem
import com.example.data.model.SuperuserAlertType
import com.example.data.model.SuperuserMessageTemplateKey
import com.example.data.model.SuperuserMessageTemplatesConfig
import com.example.data.model.SuperuserStoreFilter
import com.example.data.model.SuperuserStoreNote
import com.example.data.model.SuperuserStoreSort
import com.example.data.model.TermsConfig
import com.example.data.model.WhatsNewVersion
import com.example.data.model.WhatsappNormalizationResult
import com.example.data.model.buildDefaultAnnouncementMessageFromWhatsNew
import com.example.data.model.buildPublicTermsUrl
import com.example.data.model.buildStorePaymentReceiptWhatsappText
import com.example.data.model.buildWhatsappUrlForMessage
import com.example.data.model.calculateRenewalExpiresAtMs
import com.example.data.model.evaluateStoreHealthTrafficLight
import com.example.data.model.filterAndSortSuperuserStores
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.formatShortDate
import com.example.data.model.hasValidWhatsappNumber
import com.example.data.model.normalizeAndValidateWhatsappPhone
import com.example.data.model.normalizeGoogleEmail
import com.example.data.model.renderSuperuserMessageTemplate
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.KazitaTopHeader
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openBatteryOptimizationSettings
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.components.sharePlainText
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.StockAmberTextLight
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.SaleReceiptGenerator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

private enum class SuperuserTab(val label: String) {
    ALERTS("Alertas"),
    STORES("Tiendas"),
    SOLICITUDES("Solicitudes"),
    INBOX("Avisos"),
    UPDATES("App / Versión"),
    AUDIT("Auditoría")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuperuserMasterScreen(viewModel: KazitaViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val brand = LocalKazitaBrand.current
    val stores by viewModel.stores.collectAsState()
    val solicitudes by viewModel.solicitudes.collectAsState()
    val inbox by viewModel.superuserInbox.collectAsState()
    val announcements by viewModel.announcements.collectAsState()
    val platformAuditLogs by viewModel.platformAuditLogs.collectAsState()
    val pendingBadge by viewModel.pendingSolicitudesCount.collectAsState()
    val expiryWarnings by viewModel.storeExpiryWarnings.collectAsState()
    val teamNotifications by viewModel.teamNotifications.collectAsState()
    val session by viewModel.sessionUser.collectAsState()
    val publicBaseUrl by viewModel.publicBaseUrl.collectAsState()
    val superuserWhatsapp by viewModel.superuserWhatsapp.collectAsState()
    val requestedTabIndex by viewModel.requestedSuperuserTabIndex.collectAsState()
    val storeDeletionState by viewModel.storeDeletionState.collectAsState()
    val storePaymentsByStore by viewModel.storePaymentsByStore.collectAsState()
    val ownersByStore by viewModel.superuserOwnersByStore.collectAsState()
    val managersByStore by viewModel.superuserManagersByStore.collectAsState()
    val solicitudRetryState by viewModel.solicitudRetryState.collectAsState()
    val solicitudStepInFlight by viewModel.solicitudStepInFlight.collectAsState()
    val whatsNewVersions by viewModel.whatsNewVersions.collectAsState()

    val superuserAlerts by viewModel.superuserAlerts.collectAsState()
    val storeStatsByStore by viewModel.storeStatsByStore.collectAsState()
    val storeNotesByStore by viewModel.storeNotesByStore.collectAsState()
    val storePlans by viewModel.storePlans.collectAsState()
    val messageTemplates by viewModel.messageTemplates.collectAsState()
    val issuerConfig by viewModel.issuerConfig.collectAsState()
    val publishedTermsConfig by viewModel.publishedTermsConfig.collectAsState()
    val termsConfig by viewModel.termsConfig.collectAsState()
    val paymentInfoConfig by viewModel.paymentInfoConfig.collectAsState()
    val isRefreshingStoreStats by viewModel.isRefreshingStoreStats.collectAsState()
    val showHealthMonetaryAmounts by viewModel.showHealthMonetaryAmounts.collectAsState()
    val bulkActionInFlight by viewModel.bulkActionInFlight.collectAsState()
    val bulkActionResult by viewModel.bulkActionResult.collectAsState()
    val latestKnownAppVersionCode by viewModel.latestKnownAppVersionCode.collectAsState()

    var selectedTab by rememberSaveable { mutableStateOf(SuperuserTab.ALERTS) }
    var storeQuery by rememberSaveable { mutableStateOf("") }
    var storeFilter by rememberSaveable { mutableStateOf(SuperuserStoreFilter.ALL) }
    var storeSort by rememberSaveable { mutableStateOf(SuperuserStoreSort.NAME) }
    var selectedStoreIds by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var solicitudFilter by rememberSaveable { mutableStateOf<SolicitudStatus?>(null) }

    var showGuidedWizardDialog by remember { mutableStateOf(false) }
    var showPlansDialog by remember { mutableStateOf(false) }
    var showTemplatesDialog by remember { mutableStateOf(false) }
    var showIssuerDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showPaymentInfoDialog by remember { mutableStateOf(false) }
    var createdReceiptPair by remember { mutableStateOf<Pair<StoreSummary, StorePayment>?>(null) }
    var healthAndNotesStore by remember { mutableStateOf<StoreSummary?>(null) }
    var activeBulkAction by remember { mutableStateOf<BulkStoreActionType?>(null) }
    var whatsappStepperStores by remember { mutableStateOf<List<StoreSummary>?>(null) }

    var approvingSolicitud by remember { mutableStateOf<AccessSolicitud?>(null) }
    var rejectingSolicitud by remember { mutableStateOf<AccessSolicitud?>(null) }
    var manualDateStore by remember { mutableStateOf<StoreSummary?>(null) }
    var deleteCandidateStore by remember { mutableStateOf<StoreSummary?>(null) }
    var blockPaymentCandidateStore by remember { mutableStateOf<StoreSummary?>(null) }
    var changeCodeCandidateStore by remember { mutableStateOf<StoreSummary?>(null) }
    var registerPaymentCandidateStore by remember { mutableStateOf<StoreSummary?>(null) }
    var removeOwnerCandidate by remember { mutableStateOf<Triple<StoreSummary, String, StoreMember?>?>(null) }

    LaunchedEffect(requestedTabIndex) {
        val targetIndex = requestedTabIndex ?: return@LaunchedEffect
        SuperuserTab.entries.getOrNull(targetIndex)?.let { target ->
            selectedTab = target
        }
        viewModel.consumeRequestedSuperuserTab()
    }

    LaunchedEffect(storeDeletionState) {
        if (storeDeletionState is StoreDeletionState.Idle) {
            deleteCandidateStore = null
        }
    }

    LaunchedEffect(stores) {
        val existingIds = stores.map { it.id }.toSet()
        if (selectedStoreIds.any { it !in existingIds }) {
            selectedStoreIds = selectedStoreIds.filter { it in existingIds }.toSet()
        }
        healthAndNotesStore?.let { openStore ->
            stores.firstOrNull { it.id == openStore.id }?.let { fresh ->
                healthAndNotesStore = fresh
            }
        }
    }

    val pendingSolicitudes = remember(solicitudes) {
        solicitudes.filter { it.status == SolicitudStatus.PENDIENTE }
    }
    val nowMs = System.currentTimeMillis()
    val expiring7dStores = remember(stores, nowMs) {
        stores.filter { it.isExpiringWithinDaysAt(days = 7L, nowMs = nowMs) }
            .sortedBy { it.expiresAtMs }
    }
    LaunchedEffect(storeFilter) {
        if (storeFilter == SuperuserStoreFilter.PENDING_TERMS) {
            viewModel.loadAllStoresManagersForSuperuser()
        }
    }

    val publishedTermsVersion = publishedTermsConfig?.version ?: 0
    val displayedStores = remember(
        stores,
        storeQuery,
        storeFilter,
        storeSort,
        storeStatsByStore,
        storeNotesByStore,
        latestKnownAppVersionCode,
        managersByStore,
        publishedTermsVersion,
        nowMs
    ) {
        filterAndSortSuperuserStores(
            stores = stores,
            query = storeQuery,
            filter = storeFilter,
            sort = storeSort,
            statsByStore = storeStatsByStore,
            notesByStore = storeNotesByStore,
            latestVersionCode = latestKnownAppVersionCode,
            nowMs = nowMs,
            managersByStore = managersByStore,
            publishedTermsVersion = publishedTermsVersion
        )
    }
    val useSectionedStoreLayout = storeSort == SuperuserStoreSort.NAME &&
        storeQuery.isBlank() &&
        storeFilter in setOf(
            SuperuserStoreFilter.ALL,
            SuperuserStoreFilter.ACTIVE,
            SuperuserStoreFilter.EXPIRING,
            SuperuserStoreFilter.BLOCKED,
            SuperuserStoreFilter.ARCHIVED
        )
    val activeStores = remember(displayedStores) {
        displayedStores.filter { it.active }
    }
    val paymentBlockedStores = remember(displayedStores) {
        displayedStores.filter { it.isPaymentBlocked() }
    }
    val archivedStores = remember(displayedStores) {
        displayedStores.filter { it.isArchivedOnly() }
    }
    val selectedStoresList = remember(stores, selectedStoreIds) {
        stores.filter { it.id in selectedStoreIds }
    }
    val pendingSolsCount = pendingSolicitudes.size
    val unreadInboxCount = inbox.count { !it.read } + teamNotifications.count { !it.read } + expiryWarnings.size

    Scaffold(
        containerColor = brand.background,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            KazitaTopHeader(
                store = null,
                role = KazitaRole.SUPERUSER,
                onLogout = { viewModel.logout() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = brand.surface,
                contentColor = brand.primaryContent,
                edgePadding = 8.dp
            ) {
                SuperuserTab.entries.forEach { tab ->
                    val badgeCount = when (tab) {
                        SuperuserTab.ALERTS -> superuserAlerts.size
                        SuperuserTab.SOLICITUDES -> pendingSolsCount
                        SuperuserTab.INBOX -> unreadInboxCount
                        else -> 0
                    }
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        modifier = Modifier.testTag("superuser_tab_${tab.name.lowercase()}"),
                        text = {
                            if (badgeCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = CoralVibrant,
                                            contentColor = Color.White,
                                            modifier = Modifier.testTag("superuser_tab_badge_${tab.name.lowercase()}")
                                        ) {
                                            Text(badgeCount.toString(), fontSize = 10.sp)
                                        }
                                    }
                                ) {
                                    Text(tab.label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            } else {
                                Text(tab.label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    )
                }
            }

            if (solicitudRetryState !is SolicitudActionRetryState.Idle) {
                SolicitudRetryBannerCard(
                    retryState = solicitudRetryState,
                    inFlight = solicitudStepInFlight,
                    onRetry = { viewModel.retryPendingSolicitudAction() },
                    onDismiss = { viewModel.dismissSolicitudRetryState() },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            when (selectedTab) {
                SuperuserTab.ALERTS -> {
                    SuperuserAlertsSection(
                        alerts = superuserAlerts,
                        stores = stores,
                        onOpenStore = { store ->
                            selectedTab = SuperuserTab.STORES
                            healthAndNotesStore = store
                        },
                        onOpenSolicitudes = {
                            selectedTab = SuperuserTab.SOLICITUDES
                        },
                        onGoToStoresTab = {
                            selectedTab = SuperuserTab.STORES
                        },
                        onSendWhatsappReminder = { store, templateKey ->
                            scope.launch {
                                val url = viewModel.resolveWhatsappUrlForStore(store, templateKey)
                                openSafeExternalUrl(context, url)
                            }
                        },
                        onSnoozeAlert = { alertId, days ->
                            viewModel.snoozeSuperuserAlert(alertId, days)
                        }
                    )
                }

                SuperuserTab.STORES -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (selectedStoreIds.isNotEmpty()) {
                            Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp)) {
                                BulkSelectionActionBar(
                                    selectedCount = selectedStoresList.size,
                                    totalDisplayed = displayedStores.size,
                                    inFlight = bulkActionInFlight,
                                    onSelectAllDisplayed = {
                                        selectedStoreIds = displayedStores.map { it.id }.toSet()
                                    },
                                    onClearSelection = { selectedStoreIds = emptySet() },
                                    onActionSelected = { actionType ->
                                        if (actionType == BulkStoreActionType.WHATSAPP) {
                                            whatsappStepperStores = selectedStoresList
                                        } else {
                                            activeBulkAction = actionType
                                        }
                                    }
                                )
                            }
                        }
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("superuser_stores_lazy_column"),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = CoralVibrant)
                                            Text(
                                                text = "Gestión de Plataforma",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            )
                                        }
                                        if (pendingBadge > 0) {
                                            Surface(
                                                onClick = { selectedTab = SuperuserTab.SOLICITUDES },
                                                color = CoralVibrant,
                                                shape = RoundedCornerShape(999.dp),
                                                modifier = Modifier.testTag("superuser_panel_pending_badge")
                                            ) {
                                                Text(
                                                    text = "$pendingBadge pend.",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "Sesión maestra: ${session?.email ?: KazitaSampleData.SUPERUSER_EMAIL}",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12.5.sp
                                    )
                                    Button(
                                        onClick = { viewModel.openSuperuserOwnStore() },
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("go_to_own_store_button")
                                    ) {
                                        Icon(Icons.Default.Storefront, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ir a Mi Tienda Propia", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { showGuidedWizardDialog = true },
                                        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("open_create_store_button")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Habilitar Nuevo Dueño / Tienda", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            sharePlainText(context, viewModel.buildAppShareText(), "Compartir Kazita")
                                        },
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("superuser_share_kazita_button")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Compartir Kazita (Enlace General)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    FlowRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("su_stores_tools_row"),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { viewModel.refreshAllStoreStatsSummaries() },
                                            enabled = !isRefreshingStoreStats,
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("su_refresh_all_health_button")
                                        ) {
                                            if (isRefreshingStoreStats) {
                                                CircularProgressIndicator(
                                                    color = Color.White,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            } else {
                                                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.su_stores_refresh_health),
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { showPlansDialog = true },
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("su_open_plans_button")
                                        ) {
                                            Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.su_stores_plans_btn),
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { showTemplatesDialog = true },
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("su_open_templates_button")
                                        ) {
                                            Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.su_stores_templates_btn),
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { showPaymentInfoDialog = true },
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("su_open_payment_info_button")
                                        ) {
                                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.su_payment_info_btn),
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { showIssuerDialog = true },
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("su_open_issuer_button")
                                        ) {
                                            Icon(Icons.Default.Business, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.su_issuer_btn),
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { showTermsDialog = true },
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("su_open_terms_button")
                                        ) {
                                            Icon(Icons.Default.Description, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.su_terms_btn),
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = brand.surface),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (pendingSolicitudes.isNotEmpty()) CoralVibrant.copy(alpha = 0.65f) else brand.border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("superuser_pending_requests_card")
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
                                        Text(
                                            text = "Solicitudes pendientes",
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Badge(
                                            containerColor = if (pendingBadge > 0) CoralVibrant else brand.surfaceVariant,
                                            contentColor = if (pendingBadge > 0) Color.White else brand.textMuted,
                                            modifier = Modifier.testTag("superuser_pending_requests_badge")
                                        ) {
                                            Text(
                                                text = pendingBadge.toString(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    if (pendingSolicitudes.isEmpty()) {
                                        Text(
                                            text = "No hay solicitudes pendientes por revisar.",
                                            color = brand.textMuted,
                                            fontSize = 12.5.sp
                                        )
                                    } else {
                                        pendingSolicitudes.take(5).forEach { sol ->
                                            Surface(
                                                color = brand.surfaceVariant,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, brand.border),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            text = sol.nombre.ifBlank { sol.correo.substringBefore("@") },
                                                            color = brand.textPrimary,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.sp
                                                        )
                                                        Text(
                                                            text = sol.correo,
                                                            color = brand.textSecondary,
                                                            fontSize = 12.sp
                                                        )
                                                        if (sol.codigoTienda.isNotBlank()) {
                                                            Text(
                                                                text = "Código ingresado: ${sol.codigoTienda}",
                                                                color = brand.primaryContent,
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = { rejectingSolicitud = sol },
                                                            border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .heightIn(min = 48.dp)
                                                                .testTag("panel_reject_solicitud_${sol.id}")
                                                        ) {
                                                            Icon(Icons.Default.Close, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Rechazar", color = brand.errorRed, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                                        }
                                                        Button(
                                                            onClick = { approvingSolicitud = sol },
                                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .heightIn(min = 48.dp)
                                                                .testTag("panel_approve_solicitud_${sol.id}")
                                                        ) {
                                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Aprobar", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (pendingSolicitudes.size > 5) {
                                            TextButton(
                                                onClick = { selectedTab = SuperuserTab.SOLICITUDES },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Text(
                                                    text = "Ver todas las solicitudes (${pendingSolicitudes.size})",
                                                    color = brand.primaryContent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, brand.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = "Control Maestro: mantené apretada una tienda para elegir varias. Tocá «Salud y notas» para ver métricas e info de contacto.",
                                        color = brand.textSecondary,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        if (expiring7dStores.isNotEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                                    border = BorderStroke(1.2.dp, StockAmber.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("expiring_7d_section")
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
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Default.Warning, contentDescription = null, tint = brand.warningAmber, modifier = Modifier.size(20.dp))
                                                Text(
                                                    text = "Vencen en los próximos 7 días",
                                                    color = brand.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.5.sp
                                                )
                                            }
                                            Badge(containerColor = StockAmberTextLight, contentColor = Color.White) {
                                                Text(expiring7dStores.size.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        expiring7dStores.forEach { expStore ->
                                            val remDays = expStore.remainingDaysAt(nowMs) ?: 0L
                                            Surface(
                                                color = brand.surfaceVariant,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, brand.border),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("expiring_7d_item_${expStore.id}")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = expStore.name,
                                                                color = brand.textPrimary,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 14.sp
                                                            )
                                                            Text(
                                                                text = "Vence ${formatShortDate(expStore.expiresAtMs)} (en ${remDays}d)",
                                                                color = brand.warningAmber,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = 12.sp
                                                            )
                                                            if (expStore.ownerEmail.isNotBlank()) {
                                                                Text(
                                                                    text = "Principal: ${expStore.ownerEmail}",
                                                                    color = brand.textMuted,
                                                                    fontSize = 11.sp
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                viewModel.resolvePaymentReminderWhatsappUrl(expStore) { url ->
                                                                    openSafeExternalUrl(context, url)
                                                                }
                                                            },
                                                            border = BorderStroke(1.dp, WhatsAppGreen),
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .heightIn(min = 48.dp)
                                                                .testTag("expiring_remind_${expStore.id}")
                                                        ) {
                                                            Icon(Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Recordar", color = WhatsAppGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                                        }
                                                        Button(
                                                            onClick = { registerPaymentCandidateStore = expStore },
                                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .heightIn(min = 48.dp)
                                                                .testTag("expiring_register_payment_${expStore.id}")
                                                        ) {
                                                            Icon(Icons.Default.Payments, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Cobrar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = storeQuery,
                                    onValueChange = { storeQuery = it },
                                    placeholder = { Text(stringResource(R.string.su_stores_search_placeholder), fontSize = 13.sp) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = brand.textMuted) },
                                    trailingIcon = {
                                        if (storeQuery.isNotEmpty()) {
                                            IconButton(onClick = { storeQuery = "" }, modifier = Modifier.size(48.dp)) {
                                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", tint = brand.textMuted)
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("su_stores_search_input")
                                )

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SuperuserStoreFilter.entries.forEach { f ->
                                        val count = filterAndSortSuperuserStores(
                                            stores = stores,
                                            query = storeQuery,
                                            filter = f,
                                            sort = storeSort,
                                            statsByStore = storeStatsByStore,
                                            notesByStore = storeNotesByStore,
                                            latestVersionCode = latestKnownAppVersionCode,
                                            nowMs = nowMs,
                                            managersByStore = managersByStore,
                                            publishedTermsVersion = publishedTermsVersion
                                        ).size
                                        FilterChip(
                                            selected = storeFilter == f,
                                            onClick = { storeFilter = f },
                                            label = { Text("${f.label} ($count)", fontSize = 12.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = brand.primary,
                                                selectedLabelColor = brand.onPrimary
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("filter_chip_${f.tagKey}")
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.su_stores_sort_label)}:",
                                        color = brand.textSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        SuperuserStoreSort.entries.forEach { sortOpt ->
                                            FilterChip(
                                                selected = storeSort == sortOpt,
                                                onClick = { storeSort = sortOpt },
                                                label = { Text(sortOpt.label, fontSize = 11.5.sp) },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("su_sort_${sortOpt.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!useSectionedStoreLayout) {
                            item {
                                Text(
                                    text = "Tiendas (${displayedStores.size})",
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    modifier = Modifier.testTag("filtered_stores_section_header")
                                )
                            }
                            if (displayedStores.isEmpty()) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                                        border = BorderStroke(1.dp, brand.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "No hay tiendas que coincidan con tu búsqueda o filtro.",
                                            color = brand.textMuted,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            } else {
                                items(displayedStores, key = { it.id }) { store ->
                                    val stats = storeStatsByStore[store.id]
                                    val note = storeNotesByStore[store.id]
                                    val trafficLight = evaluateStoreHealthTrafficLight(store, stats, nowMs)
                                    StoreQuotaCard(
                                        store = store,
                                        payments = storePaymentsByStore[store.id].orEmpty(),
                                        ownerMembers = ownersByStore[store.id].orEmpty(),
                                        isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                        isSuperuser = session?.role == KazitaRole.SUPERUSER,
                                        selectionMode = selectedStoreIds.isNotEmpty(),
                                        isSelected = store.id in selectedStoreIds,
                                        trafficLight = trafficLight,
                                        storeNote = note,
                                        onToggleSelect = {
                                            selectedStoreIds = if (store.id in selectedStoreIds) {
                                                selectedStoreIds - store.id
                                            } else {
                                                selectedStoreIds + store.id
                                            }
                                        },
                                        onOpenHealthAndNotes = { healthAndNotesStore = store },
                                        onLoadStoreOwners = { viewModel.loadStoreOwnersForSuperuser(store.id) },
                                        onSetPrimaryOwner = { email, name, uid ->
                                            viewModel.setPrimaryStoreOwner(store.id, email, name, uid)
                                        },
                                        onRequestRemoveOwner = { email, member ->
                                            removeOwnerCandidate = Triple(store, email, member)
                                        },
                                        onToggleActive = { viewModel.toggleStoreActiveBySuperuser(store.id) },
                                        onArchiveStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = true) },
                                        onRestoreStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = false) },
                                        onRequestBlockPayment = { blockPaymentCandidateStore = store },
                                        onRequestChangeStoreCode = { changeCodeCandidateStore = store },
                                        onUnblockPayment = { viewModel.unblockStoreFromPayment(store.id) },
                                        onRequestRegisterPayment = { registerPaymentCandidateStore = store },
                                        onRemindPayment = {
                                            viewModel.resolvePaymentReminderWhatsappUrl(store) { url ->
                                                openSafeExternalUrl(context, url)
                                            }
                                        },
                                        onLoadPayments = { viewModel.loadPaymentsForStore(store.id) },
                                        onRequestDeleteStore = {
                                            deleteCandidateStore = store
                                            viewModel.prepareDeleteStore(store)
                                        },
                                        onAdjustOwners = { delta -> viewModel.adjustStoreQuotas(store.id, deltaOwners = delta) },
                                        onAdjustAdmins = { delta -> viewModel.adjustStoreQuotas(store.id, deltaAdmins = delta) },
                                        onAdjustSellers = { delta -> viewModel.adjustStoreQuotas(store.id, deltaSellers = delta) },
                                        onAddDays = { days -> viewModel.extendStorePlanDays(store.id, days) },
                                        onManualDate = { manualDateStore = store },
                                        onOpenOwnStore = { viewModel.openSuperuserOwnStore() },
                                        onToggleKazitaBrandHidden = { hidden ->
                                            viewModel.setStoreKazitaBrandHidden(store.id, hidden)
                                        },
                                        managerMembers = managersByStore[store.id].orEmpty(),
                                        publishedTermsVersion = publishedTermsVersion,
                                        issuerConfig = issuerConfig,
                                        onResendReceiptWhatsapp = { payment ->
                                            scope.launch {
                                                val phone = viewModel.resolveWhatsappPhoneForStore(store)
                                                SaleReceiptGenerator.shareStorePaymentReceiptWhatsappText(
                                                    context = context,
                                                    payment = payment,
                                                    ownerPhone = phone,
                                                    storeNameFallback = store.name,
                                                    ownerNameFallback = store.ownerName,
                                                    issuerNameFallback = issuerConfig.name,
                                                    issuerContactFallback = issuerConfig.contact
                                                )
                                            }
                                        },
                                        onResendReceiptPdf = { payment ->
                                            val pdf = SaleReceiptGenerator.generateStorePaymentReceiptPdf(
                                                context = context,
                                                payment = payment,
                                                storeNameFallback = store.name,
                                                ownerNameFallback = store.ownerName,
                                                issuerNameFallback = issuerConfig.name,
                                                issuerContactFallback = issuerConfig.contact
                                            )
                                            SaleReceiptGenerator.shareStorePaymentReceiptPdf(
                                                context = context,
                                                pdfFile = pdf,
                                                payment = payment,
                                                storeNameFallback = store.name,
                                                ownerNameFallback = store.ownerName,
                                                issuerNameFallback = issuerConfig.name,
                                                issuerContactFallback = issuerConfig.contact
                                            )
                                        }
                                    )
                                }
                            }
                        } else {
                            if (activeStores.isNotEmpty() || (storeFilter != SuperuserStoreFilter.BLOCKED && storeFilter != SuperuserStoreFilter.ARCHIVED)) {
                                item {
                                    Text(
                                        text = "Tiendas Activas (${activeStores.size})",
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.testTag("active_stores_section_header")
                                    )
                                }

                                if (activeStores.isEmpty()) {
                                    item {
                                        Card(
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                                            border = BorderStroke(1.dp, brand.border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "No hay tiendas activas en este filtro.",
                                                color = brand.textMuted,
                                                fontSize = 13.sp,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                } else {
                                    items(activeStores, key = { it.id }) { store ->
                                        val stats = storeStatsByStore[store.id]
                                        val note = storeNotesByStore[store.id]
                                        val trafficLight = evaluateStoreHealthTrafficLight(store, stats, nowMs)
                                        StoreQuotaCard(
                                            store = store,
                                            payments = storePaymentsByStore[store.id].orEmpty(),
                                            ownerMembers = ownersByStore[store.id].orEmpty(),
                                            isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                            isSuperuser = session?.role == KazitaRole.SUPERUSER,
                                            selectionMode = selectedStoreIds.isNotEmpty(),
                                            isSelected = store.id in selectedStoreIds,
                                            trafficLight = trafficLight,
                                            storeNote = note,
                                            onToggleSelect = {
                                                selectedStoreIds = if (store.id in selectedStoreIds) {
                                                    selectedStoreIds - store.id
                                                } else {
                                                    selectedStoreIds + store.id
                                                }
                                            },
                                            onOpenHealthAndNotes = { healthAndNotesStore = store },
                                            onLoadStoreOwners = { viewModel.loadStoreOwnersForSuperuser(store.id) },
                                            onSetPrimaryOwner = { email, name, uid ->
                                                viewModel.setPrimaryStoreOwner(store.id, email, name, uid)
                                            },
                                            onRequestRemoveOwner = { email, member ->
                                                removeOwnerCandidate = Triple(store, email, member)
                                            },
                                            onToggleActive = { viewModel.toggleStoreActiveBySuperuser(store.id) },
                                            onArchiveStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = true) },
                                            onRestoreStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = false) },
                                            onRequestBlockPayment = { blockPaymentCandidateStore = store },
                                            onRequestChangeStoreCode = { changeCodeCandidateStore = store },
                                            onUnblockPayment = { viewModel.unblockStoreFromPayment(store.id) },
                                            onRequestRegisterPayment = { registerPaymentCandidateStore = store },
                                            onRemindPayment = {
                                                viewModel.resolvePaymentReminderWhatsappUrl(store) { url ->
                                                    openSafeExternalUrl(context, url)
                                                }
                                            },
                                            onLoadPayments = { viewModel.loadPaymentsForStore(store.id) },
                                            onRequestDeleteStore = {
                                                deleteCandidateStore = store
                                                viewModel.prepareDeleteStore(store)
                                            },
                                            onAdjustOwners = { delta -> viewModel.adjustStoreQuotas(store.id, deltaOwners = delta) },
                                            onAdjustAdmins = { delta -> viewModel.adjustStoreQuotas(store.id, deltaAdmins = delta) },
                                            onAdjustSellers = { delta -> viewModel.adjustStoreQuotas(store.id, deltaSellers = delta) },
                                            onAddDays = { days -> viewModel.extendStorePlanDays(store.id, days) },
                                            onManualDate = { manualDateStore = store },
                                            onOpenOwnStore = { viewModel.openSuperuserOwnStore() },
                                            onToggleKazitaBrandHidden = { hidden ->
                                                viewModel.setStoreKazitaBrandHidden(store.id, hidden)
                                            },
                                            managerMembers = managersByStore[store.id].orEmpty(),
                                            publishedTermsVersion = publishedTermsVersion,
                                            issuerConfig = issuerConfig,
                                            onResendReceiptWhatsapp = { payment ->
                                                scope.launch {
                                                    val phone = viewModel.resolveWhatsappPhoneForStore(store)
                                                    SaleReceiptGenerator.shareStorePaymentReceiptWhatsappText(
                                                        context = context,
                                                        payment = payment,
                                                        ownerPhone = phone,
                                                        storeNameFallback = store.name,
                                                        ownerNameFallback = store.ownerName,
                                                        issuerNameFallback = issuerConfig.name,
                                                        issuerContactFallback = issuerConfig.contact
                                                    )
                                                }
                                            },
                                            onResendReceiptPdf = { payment ->
                                                val pdf = SaleReceiptGenerator.generateStorePaymentReceiptPdf(
                                                    context = context,
                                                    payment = payment,
                                                    storeNameFallback = store.name,
                                                    ownerNameFallback = store.ownerName,
                                                    issuerNameFallback = issuerConfig.name,
                                                    issuerContactFallback = issuerConfig.contact
                                                )
                                                SaleReceiptGenerator.shareStorePaymentReceiptPdf(
                                                    context = context,
                                                    pdfFile = pdf,
                                                    payment = payment,
                                                    storeNameFallback = store.name,
                                                    ownerNameFallback = store.ownerName,
                                                    issuerNameFallback = issuerConfig.name,
                                                    issuerContactFallback = issuerConfig.contact
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            if (paymentBlockedStores.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Bloqueadas por falta de pago (${paymentBlockedStores.size})",
                                        color = brand.errorRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .testTag("blocked_stores_section_header")
                                    )
                                }

                                items(paymentBlockedStores, key = { it.id }) { store ->
                                    val stats = storeStatsByStore[store.id]
                                    val note = storeNotesByStore[store.id]
                                    val trafficLight = evaluateStoreHealthTrafficLight(store, stats, nowMs)
                                    StoreQuotaCard(
                                        store = store,
                                        payments = storePaymentsByStore[store.id].orEmpty(),
                                        ownerMembers = ownersByStore[store.id].orEmpty(),
                                        isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                        isSuperuser = session?.role == KazitaRole.SUPERUSER,
                                        selectionMode = selectedStoreIds.isNotEmpty(),
                                        isSelected = store.id in selectedStoreIds,
                                        trafficLight = trafficLight,
                                        storeNote = note,
                                        onToggleSelect = {
                                            selectedStoreIds = if (store.id in selectedStoreIds) {
                                                selectedStoreIds - store.id
                                            } else {
                                                selectedStoreIds + store.id
                                            }
                                        },
                                        onOpenHealthAndNotes = { healthAndNotesStore = store },
                                        onLoadStoreOwners = { viewModel.loadStoreOwnersForSuperuser(store.id) },
                                        onSetPrimaryOwner = { email, name, uid ->
                                            viewModel.setPrimaryStoreOwner(store.id, email, name, uid)
                                        },
                                        onRequestRemoveOwner = { email, member ->
                                            removeOwnerCandidate = Triple(store, email, member)
                                        },
                                        onToggleActive = { viewModel.toggleStoreActiveBySuperuser(store.id) },
                                        onArchiveStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = true) },
                                        onRestoreStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = false) },
                                        onRequestBlockPayment = { blockPaymentCandidateStore = store },
                                        onRequestChangeStoreCode = { changeCodeCandidateStore = store },
                                        onUnblockPayment = { viewModel.unblockStoreFromPayment(store.id) },
                                        onRequestRegisterPayment = { registerPaymentCandidateStore = store },
                                        onRemindPayment = {
                                            viewModel.resolvePaymentReminderWhatsappUrl(store) { url ->
                                                openSafeExternalUrl(context, url)
                                            }
                                        },
                                        onLoadPayments = { viewModel.loadPaymentsForStore(store.id) },
                                        onRequestDeleteStore = {
                                            deleteCandidateStore = store
                                            viewModel.prepareDeleteStore(store)
                                        },
                                        onAdjustOwners = { delta -> viewModel.adjustStoreQuotas(store.id, deltaOwners = delta) },
                                        onAdjustAdmins = { delta -> viewModel.adjustStoreQuotas(store.id, deltaAdmins = delta) },
                                        onAdjustSellers = { delta -> viewModel.adjustStoreQuotas(store.id, deltaSellers = delta) },
                                        onAddDays = { days -> viewModel.extendStorePlanDays(store.id, days) },
                                        onManualDate = { manualDateStore = store },
                                        onOpenOwnStore = { viewModel.openSuperuserOwnStore() },
                                        onToggleKazitaBrandHidden = { hidden ->
                                            viewModel.setStoreKazitaBrandHidden(store.id, hidden)
                                        },
                                        managerMembers = managersByStore[store.id].orEmpty(),
                                        publishedTermsVersion = publishedTermsVersion,
                                        issuerConfig = issuerConfig,
                                        onResendReceiptWhatsapp = { payment ->
                                            scope.launch {
                                                val phone = viewModel.resolveWhatsappPhoneForStore(store)
                                                SaleReceiptGenerator.shareStorePaymentReceiptWhatsappText(
                                                    context = context,
                                                    payment = payment,
                                                    ownerPhone = phone,
                                                    storeNameFallback = store.name,
                                                    ownerNameFallback = store.ownerName,
                                                    issuerNameFallback = issuerConfig.name,
                                                    issuerContactFallback = issuerConfig.contact
                                                )
                                            }
                                        },
                                        onResendReceiptPdf = { payment ->
                                            val pdf = SaleReceiptGenerator.generateStorePaymentReceiptPdf(
                                                context = context,
                                                payment = payment,
                                                storeNameFallback = store.name,
                                                ownerNameFallback = store.ownerName,
                                                issuerNameFallback = issuerConfig.name,
                                                issuerContactFallback = issuerConfig.contact
                                            )
                                            SaleReceiptGenerator.shareStorePaymentReceiptPdf(
                                                context = context,
                                                pdfFile = pdf,
                                                payment = payment,
                                                storeNameFallback = store.name,
                                                ownerNameFallback = store.ownerName,
                                                issuerNameFallback = issuerConfig.name,
                                                issuerContactFallback = issuerConfig.contact
                                            )
                                        }
                                    )
                                }
                            }

                            if (archivedStores.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Tiendas Archivadas (${archivedStores.size})",
                                        color = brand.textSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .testTag("archived_stores_section_header")
                                    )
                                }

                                items(archivedStores, key = { it.id }) { store ->
                                    val stats = storeStatsByStore[store.id]
                                    val note = storeNotesByStore[store.id]
                                    val trafficLight = evaluateStoreHealthTrafficLight(store, stats, nowMs)
                                    StoreQuotaCard(
                                        store = store,
                                        payments = storePaymentsByStore[store.id].orEmpty(),
                                        ownerMembers = ownersByStore[store.id].orEmpty(),
                                        isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                        isSuperuser = session?.role == KazitaRole.SUPERUSER,
                                        selectionMode = selectedStoreIds.isNotEmpty(),
                                        isSelected = store.id in selectedStoreIds,
                                        trafficLight = trafficLight,
                                        storeNote = note,
                                        onToggleSelect = {
                                            selectedStoreIds = if (store.id in selectedStoreIds) {
                                                selectedStoreIds - store.id
                                            } else {
                                                selectedStoreIds + store.id
                                            }
                                        },
                                        onOpenHealthAndNotes = { healthAndNotesStore = store },
                                        onLoadStoreOwners = { viewModel.loadStoreOwnersForSuperuser(store.id) },
                                        onSetPrimaryOwner = { email, name, uid ->
                                            viewModel.setPrimaryStoreOwner(store.id, email, name, uid)
                                        },
                                        onRequestRemoveOwner = { email, member ->
                                            removeOwnerCandidate = Triple(store, email, member)
                                        },
                                        onToggleActive = { viewModel.toggleStoreActiveBySuperuser(store.id) },
                                        onArchiveStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = true) },
                                        onRestoreStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = false) },
                                        onRequestBlockPayment = { blockPaymentCandidateStore = store },
                                        onRequestChangeStoreCode = { changeCodeCandidateStore = store },
                                        onUnblockPayment = { viewModel.unblockStoreFromPayment(store.id) },
                                        onRequestRegisterPayment = { registerPaymentCandidateStore = store },
                                        onRemindPayment = {
                                            viewModel.resolvePaymentReminderWhatsappUrl(store) { url ->
                                                openSafeExternalUrl(context, url)
                                            }
                                        },
                                        onLoadPayments = { viewModel.loadPaymentsForStore(store.id) },
                                        onRequestDeleteStore = {
                                            deleteCandidateStore = store
                                            viewModel.prepareDeleteStore(store)
                                        },
                                        onAdjustOwners = { delta -> viewModel.adjustStoreQuotas(store.id, deltaOwners = delta) },
                                        onAdjustAdmins = { delta -> viewModel.adjustStoreQuotas(store.id, deltaAdmins = delta) },
                                        onAdjustSellers = { delta -> viewModel.adjustStoreQuotas(store.id, deltaSellers = delta) },
                                        onAddDays = { days -> viewModel.extendStorePlanDays(store.id, days) },
                                        onManualDate = { manualDateStore = store },
                                        onOpenOwnStore = { viewModel.openSuperuserOwnStore() },
                                        onToggleKazitaBrandHidden = { hidden ->
                                            viewModel.setStoreKazitaBrandHidden(store.id, hidden)
                                        },
                                        managerMembers = managersByStore[store.id].orEmpty(),
                                        publishedTermsVersion = publishedTermsVersion,
                                        issuerConfig = issuerConfig,
                                        onResendReceiptWhatsapp = { payment ->
                                            scope.launch {
                                                val phone = viewModel.resolveWhatsappPhoneForStore(store)
                                                SaleReceiptGenerator.shareStorePaymentReceiptWhatsappText(
                                                    context = context,
                                                    payment = payment,
                                                    ownerPhone = phone,
                                                    storeNameFallback = store.name,
                                                    ownerNameFallback = store.ownerName,
                                                    issuerNameFallback = issuerConfig.name,
                                                    issuerContactFallback = issuerConfig.contact
                                                )
                                            }
                                        },
                                        onResendReceiptPdf = { payment ->
                                            val pdf = SaleReceiptGenerator.generateStorePaymentReceiptPdf(
                                                context = context,
                                                payment = payment,
                                                storeNameFallback = store.name,
                                                ownerNameFallback = store.ownerName,
                                                issuerNameFallback = issuerConfig.name,
                                                issuerContactFallback = issuerConfig.contact
                                            )
                                            SaleReceiptGenerator.shareStorePaymentReceiptPdf(
                                                context = context,
                                                pdfFile = pdf,
                                                payment = payment,
                                                storeNameFallback = store.name,
                                                ownerNameFallback = store.ownerName,
                                                issuerNameFallback = issuerConfig.name,
                                                issuerContactFallback = issuerConfig.contact
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                    }
                }

                SuperuserTab.SOLICITUDES -> {
                    val filteredSolicitudes = remember(solicitudes, solicitudFilter) {
                        if (solicitudFilter == null) solicitudes else solicitudes.filter { it.status == solicitudFilter }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Solicitudes de Acceso ($pendingSolsCount pendientes)",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                        }
                        item {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = solicitudFilter == null,
                                    onClick = { solicitudFilter = null },
                                    label = { Text("Todas (${solicitudes.size})", fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = brand.primary,
                                        selectedLabelColor = brand.onPrimary
                                    )
                                )
                                SolicitudStatus.entries.forEach { st ->
                                    val count = solicitudes.count { it.status == st }
                                    FilterChip(
                                        selected = solicitudFilter == st,
                                        onClick = { solicitudFilter = st },
                                        label = { Text("${st.label.substringBefore(" de")} ($count)", fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = brand.primary,
                                            selectedLabelColor = brand.onPrimary
                                        )
                                    )
                                }
                            }
                        }
                        if (filteredSolicitudes.isEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                                    border = BorderStroke(1.dp, brand.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No hay solicitudes en esta categoría.",
                                        color = brand.textMuted,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(filteredSolicitudes, key = { it.id }) { sol ->
                                SolicitudCard(
                                    solicitud = sol,
                                    onApprove = { approvingSolicitud = sol },
                                    onReject = { rejectingSolicitud = sol }
                                )
                            }
                        }
                    }
                }

                SuperuserTab.INBOX -> {
                    SuperuserInboxSection(
                        inbox = inbox,
                        expiryWarnings = expiryWarnings,
                        teamNotifications = teamNotifications,
                        onMarkRead = { id -> viewModel.markInboxNoticeRead(id) },
                        onMarkTeamNotifRead = { id -> viewModel.markTeamNotificationRead(id) }
                    )
                }

                SuperuserTab.UPDATES -> {
                    SuperuserAnnouncementConfigSection(
                        stores = stores,
                        publicBaseUrl = publicBaseUrl,
                        onSavePublicBaseUrl = { url -> viewModel.savePublicBaseUrl(url) },
                        superuserWhatsapp = superuserWhatsapp,
                        onSaveSuperuserWhatsapp = { phone -> viewModel.saveSuperuserWhatsapp(phone) },
                        announcements = announcements,
                        whatsNewVersions = whatsNewVersions,
                        onPreviewWhatsNewRole = { role -> viewModel.previewWhatsNewForRole(role) },
                        onResetWhatsNewSeen = { viewModel.resetWhatsNewSeenForTesting() },
                        onPreviewAnnouncement = { role, level, scope, targetStoreId, recName, recCode, minName, minCode, title, msg, url ->
                            viewModel.previewAnnouncementForRole(
                                role = role,
                                level = level,
                                scope = scope,
                                targetStoreId = targetStoreId,
                                recommendedVersionName = recName,
                                recommendedVersionCode = recCode,
                                minimumVersionName = minName,
                                minimumVersionCode = minCode,
                                title = title,
                                message = msg,
                                downloadUrl = url
                            )
                        },
                        onPublish = { active, level, scope, targetStoreId, recName, recCode, minName, minCode, title, msg, url ->
                            viewModel.publishAppAnnouncement(
                                active = active,
                                level = level,
                                scope = scope,
                                targetStoreId = targetStoreId,
                                recommendedVersionName = recName,
                                recommendedVersionCode = recCode,
                                minimumVersionName = minName,
                                minimumVersionCode = minCode,
                                title = title,
                                message = msg,
                                downloadUrl = url
                            )
                        },
                        onToggleAnnouncementActive = { id, nextActive ->
                            viewModel.toggleAnnouncementActive(id, nextActive)
                        },
                        onDeleteAnnouncement = { id ->
                            viewModel.deleteAnnouncement(id)
                        }
                    )
                }

                SuperuserTab.AUDIT -> {
                    PlatformAuditSection(logs = platformAuditLogs)
                }
            }
        }
    }

    if (showGuidedWizardDialog) {
        GuidedCreateStoreWizardDialog(
            plans = storePlans,
            publicBaseUrl = publicBaseUrl,
            messageTemplates = messageTemplates,
            onCheckCode = { code -> viewModel.checkGuidedStoreCodeAvailable(code) },
            onCheckEmail = { email -> viewModel.checkGuidedOwnerEmailAvailable(email) },
            onCreateStore = { name, code, ownerName, ownerEmail, phone, maxO, maxA, maxS, days ->
                viewModel.createStoreWithGuidedWizard(
                    storeName = name,
                    customCode = code,
                    ownerName = ownerName,
                    ownerEmail = ownerEmail,
                    ownerPhone = phone,
                    maxOwners = maxO,
                    maxAdmins = maxA,
                    maxSellers = maxS,
                    durationDays = days
                )
            },
            onSendWhatsappUrl = { url -> openSafeExternalUrl(context, url) },
            onDismiss = { showGuidedWizardDialog = false }
        )
    }

    if (showPlansDialog) {
        EditablePlansDialog(
            initialPlans = storePlans,
            onDismiss = { showPlansDialog = false },
            onSave = { updated ->
                viewModel.saveStorePlans(updated)
                showPlansDialog = false
            }
        )
    }

    if (showTemplatesDialog) {
        EditableMessageTemplatesDialog(
            initialConfig = messageTemplates,
            sampleStore = stores.firstOrNull { !it.isArchivedOnly() } ?: stores.firstOrNull(),
            publicBaseUrl = publicBaseUrl,
            paymentInfo = paymentInfoConfig,
            onResetDefault = { viewModel.resetMessageTemplatesToDefault() },
            onSave = { updated ->
                viewModel.saveMessageTemplates(updated)
                showTemplatesDialog = false
            },
            onDismiss = { showTemplatesDialog = false }
        )
    }

    if (showIssuerDialog) {
        IssuerConfigDialog(
            initialConfig = issuerConfig,
            onSave = { name, contact ->
                viewModel.saveIssuerConfig(name, contact)
                showIssuerDialog = false
            },
            onDismiss = { showIssuerDialog = false }
        )
    }

    if (showPaymentInfoDialog) {
        PaymentInfoConfigDialog(
            initialConfig = paymentInfoConfig,
            onSave = { updated ->
                viewModel.savePaymentInfoConfig(updated)
                showPaymentInfoDialog = false
            },
            onDismiss = { showPaymentInfoDialog = false }
        )
    }

    if (showTermsDialog) {
        TermsEditorDialog(
            initialConfig = termsConfig,
            publishedVersion = publishedTermsVersion,
            publicTermsUrl = buildPublicTermsUrl(publicBaseUrl),
            onPublish = { title, body ->
                viewModel.publishNewTermsVersion(title, body)
                showTermsDialog = false
            },
            onOpenWeb = { url -> openSafeExternalUrl(context, url) },
            onDismiss = { showTermsDialog = false }
        )
    }

    healthAndNotesStore?.let { targetStore ->
        StoreHealthAndNotesDialog(
            store = targetStore,
            stats = storeStatsByStore[targetStore.id],
            note = storeNotesByStore[targetStore.id] ?: SuperuserStoreNote(storeId = targetStore.id),
            latestVersionCode = latestKnownAppVersionCode,
            isRefreshing = isRefreshingStoreStats,
            showAmounts = showHealthMonetaryAmounts,
            isCloudSession = session?.isCloudAuthenticated == true,
            templates = messageTemplates,
            publicBaseUrl = publicBaseUrl,
            onToggleShowAmounts = { viewModel.toggleShowHealthMonetaryAmounts(it) },
            onRefreshStats = { viewModel.refreshStoreStatsSummary(targetStore.id) },
            onSaveNote = { updatedNote -> viewModel.saveStoreNote(updatedNote) },
            onSendWhatsappTemplate = { key ->
                scope.launch {
                    val url = viewModel.resolveWhatsappUrlForStore(targetStore, key)
                    openSafeExternalUrl(context, url)
                }
            },
            onDismiss = { healthAndNotesStore = null }
        )
    }

    activeBulkAction?.let { bulkType ->
        BulkStoreActionDialog(
            actionType = bulkType,
            selectedStores = selectedStoresList,
            plans = storePlans,
            publicBaseUrl = publicBaseUrl,
            inFlight = bulkActionInFlight,
            onConfirmRenew = { days, recordPay, amount, note ->
                viewModel.bulkRenewStores(selectedStoresList, days, recordPay, amount, note)
                activeBulkAction = null
                selectedStoreIds = emptySet()
            },
            onConfirmBlock = { blockPayment, msg ->
                viewModel.bulkSetStoresBlockedForPayment(selectedStoresList, blockPayment, msg)
                activeBulkAction = null
                selectedStoreIds = emptySet()
            },
            onConfirmArchive = { archive ->
                viewModel.bulkArchiveStores(selectedStoresList, archive)
                activeBulkAction = null
                selectedStoreIds = emptySet()
            },
            onConfirmPlan = { maxO, maxA, maxS ->
                viewModel.bulkUpdateStoreQuotas(selectedStoresList, maxO, maxA, maxS)
                activeBulkAction = null
                selectedStoreIds = emptySet()
            },
            onConfirmVersionNotice = { title, msg, recName, recCode, url, level, minName, minCode ->
                viewModel.bulkSendVersionAnnouncements(
                    targetStores = selectedStoresList,
                    title = title,
                    message = msg,
                    recommendedVersionName = recName,
                    recommendedVersionCode = recCode,
                    downloadUrl = url,
                    level = level,
                    minimumVersionName = minName,
                    minimumVersionCode = minCode
                )
                activeBulkAction = null
                selectedStoreIds = emptySet()
            },
            onDismiss = { activeBulkAction = null }
        )
    }

    whatsappStepperStores?.let { stepperList ->
        if (stepperList.isNotEmpty()) {
            BulkWhatsappStepperDialog(
                stores = stepperList,
                templates = messageTemplates,
                buildPreview = { st, key, customText ->
                    viewModel.buildRenderedWhatsappMessageForStore(st, key, customText)
                },
                onOpenWhatsapp = { st, key, customText ->
                    scope.launch {
                        val url = viewModel.resolveWhatsappUrlForStore(st, key, customText)
                        openSafeExternalUrl(context, url)
                    }
                },
                onDismiss = {
                    whatsappStepperStores = null
                    selectedStoreIds = emptySet()
                }
            )
        } else {
            whatsappStepperStores = null
        }
    }

    bulkActionResult?.let { result ->
        BulkActionResultDialog(
            result = result,
            onDismiss = { viewModel.clearBulkActionResult() }
        )
    }

    approvingSolicitud?.let { sol ->
        ApproveSolicitudDialog(
            solicitud = sol,
            onDismiss = { approvingSolicitud = null },
            onApprove = { storeName, maxOwners, maxAdmins, maxSellers, days ->
                if (viewModel.approveSolicitud(sol, storeName, maxOwners, maxAdmins, maxSellers, days)) {
                    approvingSolicitud = null
                }
            }
        )
    }

    rejectingSolicitud?.let { sol ->
        RejectSolicitudDialog(
            solicitud = sol,
            onDismiss = { rejectingSolicitud = null },
            onReject = { reason ->
                viewModel.rejectSolicitud(sol.id, reason)
                rejectingSolicitud = null
            }
        )
    }

    manualDateStore?.let { store ->
        ManualExpirationDateDialog(
            store = store,
            onDismiss = { manualDateStore = null },
            onSave = { nextMs ->
                viewModel.setStoreExpirationMs(store.id, nextMs)
                manualDateStore = null
            }
        )
    }

    val targetForDelete = deleteCandidateStore
    if (targetForDelete != null && storeDeletionState !is StoreDeletionState.Idle) {
        DeleteStoreConfirmationDialog(
            store = targetForDelete,
            deletionState = storeDeletionState,
            onArchiveInstead = {
                viewModel.setStoreArchivedBySuperuser(targetForDelete.id, archived = true)
                viewModel.dismissDeleteStoreDialog()
                deleteCandidateStore = null
            },
            onConfirmDelete = { typedName ->
                viewModel.confirmDeleteStorePermanently(targetForDelete, typedName)
            },
            onRetryDelete = {
                viewModel.confirmDeleteStorePermanently(targetForDelete, targetForDelete.name)
            },
            onDismiss = {
                viewModel.dismissDeleteStoreDialog()
                if (storeDeletionState !is StoreDeletionState.Deleting) {
                    deleteCandidateStore = null
                }
            }
        )
    }

    blockPaymentCandidateStore?.let { store ->
        BlockStoreForPaymentDialog(
            store = store,
            onDismiss = { blockPaymentCandidateStore = null },
            onConfirmBlock = { message ->
                viewModel.blockStoreForPayment(store.id, message)
                blockPaymentCandidateStore = null
            }
        )
    }

    changeCodeCandidateStore?.let { store ->
        var nextCodeInput by remember(store.id) { mutableStateOf(store.effectiveStoreCode()) }
        AlertDialog(
            onDismissRequest = { changeCodeCandidateStore = null },
            title = { Text(stringResource(R.string.superuser_change_store_code_title, store.name)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.superuser_change_store_code_warning),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    OutlinedTextField(
                        value = nextCodeInput,
                        onValueChange = { raw ->
                            nextCodeInput = raw.uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
                        },
                        singleLine = true,
                        label = { Text(stringResource(R.string.superuser_change_store_code_label)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("change_store_code_input_${store.id}")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (viewModel.changeStoreCodeBySuperuser(store.id, nextCodeInput)) {
                            changeCodeCandidateStore = null
                        }
                    },
                    enabled = nextCodeInput.length in 4..12 && nextCodeInput != store.effectiveStoreCode(),
                    modifier = Modifier.testTag("confirm_change_store_code_${store.id}")
                ) {
                    Text(stringResource(R.string.superuser_change_store_code_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { changeCodeCandidateStore = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    registerPaymentCandidateStore?.let { store ->
        RegisterStorePaymentDialog(
            store = store,
            onDismiss = { registerPaymentCandidateStore = null },
            onSavePayment = { amount, paidAtMs, days, note, paymentMethod ->
                val ok = viewModel.registerStorePayment(
                    storeId = store.id,
                    amount = amount,
                    paidAtMs = paidAtMs,
                    days = days,
                    note = note,
                    paymentMethod = paymentMethod,
                    onReceiptCreated = { receipt ->
                        createdReceiptPair = store to receipt
                    }
                )
                if (ok) {
                    registerPaymentCandidateStore = null
                }
            }
        )
    }

    createdReceiptPair?.let { (store, receipt) ->
        CreatedReceiptShareDialog(
            store = store,
            payment = receipt,
            issuerConfig = issuerConfig,
            onShareWhatsapp = {
                scope.launch {
                    val phone = viewModel.resolveWhatsappPhoneForStore(store)
                    SaleReceiptGenerator.shareStorePaymentReceiptWhatsappText(
                        context = context,
                        payment = receipt,
                        ownerPhone = phone,
                        storeNameFallback = store.name,
                        ownerNameFallback = store.ownerName,
                        issuerNameFallback = issuerConfig.name,
                        issuerContactFallback = issuerConfig.contact
                    )
                }
            },
            onSharePdf = {
                val pdf = SaleReceiptGenerator.generateStorePaymentReceiptPdf(
                    context = context,
                    payment = receipt,
                    storeNameFallback = store.name,
                    ownerNameFallback = store.ownerName,
                    issuerNameFallback = issuerConfig.name,
                    issuerContactFallback = issuerConfig.contact
                )
                SaleReceiptGenerator.shareStorePaymentReceiptPdf(
                    context = context,
                    pdfFile = pdf,
                    payment = receipt,
                    storeNameFallback = store.name,
                    ownerNameFallback = store.ownerName,
                    issuerNameFallback = issuerConfig.name,
                    issuerContactFallback = issuerConfig.contact
                )
            },
            onDismiss = { createdReceiptPair = null }
        )
    }

    removeOwnerCandidate?.let { (store, targetEmail, member) ->
        RemoveOwnerBySuperuserDialog(
            store = store,
            targetEmail = targetEmail,
            ownerMembers = ownersByStore[store.id].orEmpty(),
            onDismiss = { removeOwnerCandidate = null },
            onConfirm = { replacementPrimary ->
                val ok = viewModel.removeOwnerWithQuota(
                    storeId = store.id,
                    memberId = member?.id.orEmpty(),
                    targetEmail = targetEmail,
                    replacementPrimaryEmail = replacementPrimary
                )
                if (ok) removeOwnerCandidate = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun StoreQuotaCard(
    store: StoreSummary,
    payments: List<StorePayment>,
    ownerMembers: List<StoreMember> = emptyList(),
    isOwnStore: Boolean,
    isSuperuser: Boolean,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    trafficLight: StoreHealthTrafficLight = StoreHealthTrafficLight.GREEN,
    storeNote: SuperuserStoreNote? = null,
    onToggleSelect: () -> Unit = {},
    onOpenHealthAndNotes: () -> Unit = {},
    onLoadStoreOwners: () -> Unit = {},
    onSetPrimaryOwner: (email: String, name: String, uid: String) -> Unit = { _, _, _ -> },
    onRequestRemoveOwner: (email: String, member: StoreMember?) -> Unit = { _, _ -> },
    onToggleActive: () -> Unit,
    onArchiveStore: () -> Unit,
    onRestoreStore: () -> Unit,
    onRequestBlockPayment: () -> Unit,
    onRequestChangeStoreCode: () -> Unit = {},
    onUnblockPayment: () -> Unit,
    onRequestRegisterPayment: () -> Unit,
    onRemindPayment: () -> Unit,
    onLoadPayments: () -> Unit,
    onRequestDeleteStore: () -> Unit,
    onAdjustOwners: (Int) -> Unit,
    onAdjustAdmins: (Int) -> Unit,
    onAdjustSellers: (Int) -> Unit,
    onAddDays: (Int) -> Unit,
    onManualDate: () -> Unit,
    onOpenOwnStore: () -> Unit,
    onToggleKazitaBrandHidden: (Boolean) -> Unit = {},
    managerMembers: List<StoreMember> = emptyList(),
    publishedTermsVersion: Int = 0,
    issuerConfig: IssuerConfig = IssuerConfig(),
    onResendReceiptWhatsapp: (StorePayment) -> Unit = {},
    onResendReceiptPdf: (StorePayment) -> Unit = {}
) {
    val brand = LocalKazitaBrand.current
    val remainingDays = store.remainingDaysAt()
    val isExpired = store.isExpiredAt()
    val isPaymentBlocked = store.isPaymentBlocked()
    var menuExpanded by remember { mutableStateOf(false) }
    var paymentsExpanded by remember { mutableStateOf(false) }
    val resolvedOwnerEmails = remember(store.ownerEmail, store.ownerEmails) {
        store.resolvedOwnerEmails()
    }
    LaunchedEffect(store.id, resolvedOwnerEmails.size) {
        if (isSuperuser && resolvedOwnerEmails.size > 1) {
            onLoadStoreOwners()
        }
    }

    val trafficColor = when (trafficLight) {
        StoreHealthTrafficLight.GREEN -> brand.positiveGreen
        StoreHealthTrafficLight.AMBER -> brand.warningAmber
        StoreHealthTrafficLight.RED -> brand.errorRed
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> brand.primary.copy(alpha = 0.08f)
                store.active -> brand.surface
                else -> brand.surfaceVariant.copy(alpha = 0.72f)
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = when {
                isSelected -> brand.primaryContent
                !store.active || isExpired -> brand.errorRed.copy(alpha = 0.55f)
                isOwnStore -> brand.primaryContent.copy(alpha = 0.55f)
                else -> brand.border
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(selectionMode, store.id) {
                detectTapGestures(
                    onLongPress = { onToggleSelect() }
                )
            }
            .testTag("store_quota_card_${store.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleSelect() },
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("store_select_checkbox_${store.id}")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    if (selectionMode) onToggleSelect() else onOpenHealthAndNotes()
                                },
                                onLongClick = { onToggleSelect() }
                            )
                            .testTag("store_quota_card_header_${store.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = store.name,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            if (isOwnStore) {
                                Surface(color = brand.primary.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "Propia",
                                        color = brand.primaryContent,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Dueño: ${sanitizeMemberDisplayName(store.ownerName)} • ${store.ownerEmail}",
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Código tienda: ${store.effectiveStoreCode()}",
                            color = brand.textMuted,
                            fontSize = 11.sp
                        )
                        if (store.lastPaymentAtMs > 0L) {
                            Text(
                                text = "Último pago: ${formatCurrency(store.lastPaymentAmount)} (${formatShortDate(store.lastPaymentAtMs)})",
                                color = brand.positiveGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        val badgeColor = when {
                            isPaymentBlocked || !store.active || isExpired -> brand.errorRed
                            remainingDays != null && remainingDays <= 5L -> brand.warningAmber
                            else -> brand.positiveGreen
                        }
                        val statusText = when {
                            isPaymentBlocked -> "Bloqueada por pago"
                            !store.active -> "Archivada"
                            isExpired -> "Vencida / pendiente de pago"
                            remainingDays == null -> "Activa • Sin vencimiento"
                            else -> "Activa • Vence ${formatShortDate(store.expiresAtMs)} (${remainingDays}d)"
                        }
                        Surface(
                            color = badgeColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.testTag("store_status_badge_${store.id}")
                        ) {
                            Text(
                                text = statusText,
                                color = badgeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = trafficColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.testTag("store_health_dot_${store.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(trafficColor)
                                )
                                Text(
                                    text = "Salud: ${trafficLight.label}",
                                    color = trafficColor,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (storeNote != null && storeNote.nextContactAtMs > 0L) {
                            Surface(
                                color = CoralVibrant.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "Contacto ${formatShortDate(storeNote.nextContactAtMs)}",
                                    color = CoralVibrant,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        storeNote?.tags?.take(3)?.forEach { tag ->
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, brand.border)
                            ) {
                                Text(
                                    text = "#$tag",
                                    color = brand.textSecondary,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Switch(
                        checked = store.active,
                        onCheckedChange = { onToggleActive() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldDeep
                        ),
                        modifier = Modifier.testTag("store_active_switch_${store.id}")
                    )
                    if (isSuperuser) {
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("store_options_menu_${store.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opciones de tienda ${store.name}",
                                    tint = brand.textSecondary
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Registrar pago", fontWeight = FontWeight.SemiBold, color = EmeraldDeep) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Payments, contentDescription = null, tint = EmeraldDeep)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onRequestRegisterPayment()
                                    },
                                    modifier = Modifier.testTag("menu_register_payment_${store.id}")
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.superuser_change_store_code_menu), fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = brand.textPrimary)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onRequestChangeStoreCode()
                                    },
                                    modifier = Modifier.testTag("menu_change_store_code_${store.id}")
                                )
                                if (isPaymentBlocked) {
                                    DropdownMenuItem(
                                        text = { Text("Desbloquear", fontWeight = FontWeight.SemiBold, color = EmeraldDeep) },
                                        leadingIcon = {
                                            Icon(Icons.Default.LockOpen, contentDescription = null, tint = EmeraldDeep)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onUnblockPayment()
                                        },
                                        modifier = Modifier.testTag("menu_unblock_store_${store.id}")
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = { Text("Bloquear por falta de pago", fontWeight = FontWeight.SemiBold, color = brand.errorRed) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Block, contentDescription = null, tint = brand.errorRed)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onRequestBlockPayment()
                                        },
                                        modifier = Modifier.testTag("menu_block_payment_store_${store.id}")
                                    )
                                }
                                HorizontalDivider()
                                if (store.active) {
                                    DropdownMenuItem(
                                        text = { Text("Archivar tienda", fontWeight = FontWeight.SemiBold) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Archive, contentDescription = null, tint = brand.warningAmber)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onArchiveStore()
                                        },
                                        modifier = Modifier.testTag("menu_archive_store_${store.id}")
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = { Text("Restaurar tienda", fontWeight = FontWeight.SemiBold) },
                                        leadingIcon = {
                                            Icon(Icons.Default.RestoreFromTrash, contentDescription = null, tint = EmeraldDeep)
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onRestoreStore()
                                        },
                                        modifier = Modifier.testTag("menu_restore_store_${store.id}")
                                    )
                                }
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Eliminar definitivamente",
                                            color = brand.errorRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = brand.errorRed)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onRequestDeleteStore()
                                    },
                                    modifier = Modifier.testTag("menu_delete_store_${store.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Quotas: Dueños / Admins / Vendedores
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuotaStepperBox(
                    title = "Dueños",
                    current = store.currentOwnersCount,
                    max = store.maxOwners,
                    onMinus = { onAdjustOwners(-1) },
                    onPlus = { onAdjustOwners(1) },
                    modifier = Modifier.weight(1f)
                )
                QuotaStepperBox(
                    title = "Admins",
                    current = store.currentAdminsCount,
                    max = store.maxAdmins,
                    onMinus = { onAdjustAdmins(-1) },
                    onPlus = { onAdjustAdmins(1) },
                    modifier = Modifier.weight(1f)
                )
                QuotaStepperBox(
                    title = "Vend.",
                    current = store.currentSellersCount,
                    max = store.maxSellers,
                    onMinus = { onAdjustSellers(-1) },
                    onPlus = { onAdjustSellers(1) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (isSuperuser) {
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_owners_section_${store.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.superuser_owners_section_title,
                                    resolvedOwnerEmails.size,
                                    store.maxOwners
                                ),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                            IconButton(
                                onClick = onLoadStoreOwners,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("refresh_store_owners_${store.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Actualizar dueños de ${store.name}",
                                    tint = brand.primaryContent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        resolvedOwnerEmails.forEach { emailItem ->
                            val matchedMember = ownerMembers.firstOrNull {
                                normalizeGoogleEmail(it.email) == emailItem
                            }
                            val isPrimary = emailItem == normalizeGoogleEmail(store.ownerEmail)
                            val ownerDisplayName = sanitizeMemberDisplayName(
                                matchedMember?.name?.takeIf { it.isNotBlank() }
                                    ?: if (isPrimary && store.ownerName.isNotBlank()) store.ownerName else emailItem.substringBefore("@")
                            ).ifBlank { emailItem.substringBefore("@") }

                            Surface(
                                color = brand.surface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isPrimary) brand.primaryContent.copy(alpha = 0.55f) else brand.border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("store_owner_row_${store.id}_$emailItem")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ownerDisplayName,
                                                color = brand.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = emailItem,
                                                color = brand.textSecondary,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        if (isPrimary) {
                                            Surface(
                                                color = brand.primary.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(999.dp),
                                                modifier = Modifier.testTag("superuser_primary_badge_${store.id}_$emailItem")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = null,
                                                        tint = brand.primaryContent,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.team_primary_owner_badge),
                                                        color = brand.primaryContent,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (!isPrimary) {
                                            OutlinedButton(
                                                onClick = {
                                                    onSetPrimaryOwner(
                                                        emailItem,
                                                        ownerDisplayName,
                                                        matchedMember?.uid.orEmpty()
                                                    )
                                                },
                                                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("make_primary_owner_${store.id}_$emailItem")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = brand.primaryContent,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = stringResource(R.string.superuser_make_primary_button),
                                                    color = brand.primaryContent,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                        if (resolvedOwnerEmails.size > 1) {
                                            OutlinedButton(
                                                onClick = { onRequestRemoveOwner(emailItem, matchedMember) },
                                                border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("remove_store_owner_${store.id}_$emailItem")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = null,
                                                    tint = brand.errorRed,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = stringResource(R.string.superuser_remove_owner_button),
                                                    color = brand.errorRed,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (resolvedOwnerEmails.size <= 1) {
                            Text(
                                text = stringResource(R.string.superuser_min_one_owner_hint),
                                color = brand.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Phase 2: Usage days extension + manual date
            if (!isOwnStore) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Renovar / Definir vencimiento:",
                        color = brand.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(30, 60, 90).forEach { days ->
                            OutlinedButton(
                                onClick = { onAddDays(days) },
                                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("extend_${days}d_${store.id}")
                            ) {
                                Text("+$days días", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        }
                        OutlinedButton(
                            onClick = onManualDate,
                            border = BorderStroke(1.dp, CoralVibrant.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("manual_date_${store.id}")
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = CoralVibrant, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Fecha manual", color = CoralVibrant, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }

                if (isSuperuser && publishedTermsVersion > 0) {
                    val effectiveManagers = managerMembers.ifEmpty { ownerMembers }
                    val activeManagers = effectiveManagers.filter { it.active }
                    val hasAnyAcceptedCurrent = activeManagers.any { it.termsAcceptedVersion >= publishedTermsVersion }
                    Surface(
                        color = if (hasAnyAcceptedCurrent) EmeraldDeep.copy(alpha = 0.08f) else StockAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (hasAnyAcceptedCurrent) EmeraldDeep.copy(alpha = 0.3f) else StockAmber.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("store_terms_status_${store.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.terms_screen_title),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = if (hasAnyAcceptedCurrent) {
                                        stringResource(R.string.terms_version_badge, publishedTermsVersion)
                                    } else {
                                        stringResource(R.string.su_terms_status_pending)
                                    },
                                    color = if (hasAnyAcceptedCurrent) EmeraldDeep else StockAmberTextLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            if (activeManagers.isNotEmpty()) {
                                activeManagers.forEach { mgr ->
                                    val label = mgr.name.ifBlank { mgr.email.substringBefore("@") }
                                    val statusText = if (mgr.termsAcceptedVersion >= publishedTermsVersion && mgr.termsAcceptedAtMs > 0L) {
                                        stringResource(
                                            R.string.su_terms_status_accepted,
                                            mgr.termsAcceptedVersion,
                                            formatDateTimeShort(mgr.termsAcceptedAtMs)
                                        )
                                    } else {
                                        stringResource(R.string.su_terms_status_pending)
                                    }
                                    Text(
                                        text = "• $label (${mgr.role.label}): $statusText",
                                        color = if (mgr.termsAcceptedVersion >= publishedTermsVersion) brand.textSecondary else StockAmberTextLight,
                                        fontSize = 11.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.su_terms_status_pending),
                                    color = StockAmberTextLight,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                if (isSuperuser) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRemindPayment,
                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.75f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("remind_payment_${store.id}")
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Recordar pago", color = WhatsAppGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = onRequestRegisterPayment,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("register_payment_btn_${store.id}")
                        ) {
                            Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Registrar pago", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val next = !paymentsExpanded
                            paymentsExpanded = next
                            if (next) onLoadPayments()
                        },
                        border = BorderStroke(1.dp, brand.border),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("store_payments_toggle_${store.id}")
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = brand.textSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Historial de pagos (${payments.size})",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (paymentsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = brand.textSecondary
                        )
                    }

                    if (paymentsExpanded) {
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("store_payments_history_${store.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (payments.isEmpty()) {
                                    Text(
                                        text = "Sin pagos registrados aún para esta tienda.",
                                        color = brand.textMuted,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    payments.forEach { pay ->
                                        val receiptCode = pay.effectiveReceiptNumber()
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = formatCurrency(pay.amount),
                                                    color = brand.positiveGreen,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp
                                                )
                                                Text(
                                                    text = "${formatShortDate(pay.paidAtMs)} • +${pay.days}d",
                                                    color = brand.textSecondary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.5.sp
                                                )
                                            }
                                            Text(
                                                text = "$receiptCode${if (pay.paymentMethod.isNotBlank()) " • ${pay.paymentMethod}" else ""} • Vence: ${formatShortDate(pay.newExpiresAtMs)}${if (pay.note.isNotBlank()) " • ${pay.note}" else ""}",
                                                color = brand.textMuted,
                                                fontSize = 11.sp
                                            )
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onResendReceiptWhatsapp(pay) },
                                                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.7f)),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("resend_receipt_wa_${pay.id}")
                                                ) {
                                                    Icon(Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = stringResource(R.string.payment_receipt_resend),
                                                        color = WhatsAppGreen,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 11.sp,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { onResendReceiptPdf(pay) },
                                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("resend_receipt_pdf_${pay.id}")
                                                ) {
                                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = stringResource(R.string.payment_receipt_share_pdf),
                                                        color = brand.primaryContent,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 11.sp,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                        if (pay != payments.last()) {
                                            HorizontalDivider(color = brand.border.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isSuperuser) {
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.superuser_hide_kazita_brand_label),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = stringResource(R.string.superuser_hide_kazita_brand_hint),
                                color = brand.textMuted,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                        Switch(
                            checked = store.kazitaBrandHidden,
                            onCheckedChange = onToggleKazitaBrandHidden,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CoralVibrant
                            ),
                            modifier = Modifier.testTag("store_hide_kazita_brand_${store.id}")
                        )
                    }
                }
            }

            if (isSuperuser) {
                OutlinedButton(
                    onClick = onOpenHealthAndNotes,
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("store_health_notes_btn_${store.id}")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.su_health_sheet_title),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }

            if (isOwnStore) {
                Button(
                    onClick = onOpenOwnStore,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Administrar Mi Tienda", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brand.surfaceVariant, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = brand.secondaryContent, modifier = Modifier.size(15.dp))
                    Text(
                        text = "Catálogo, costos, stock y ventas bloqueados por privacidad.",
                        color = brand.textMuted,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QuotaStepperBox(
    title: String,
    current: Int,
    max: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    Surface(
        color = brand.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, brand.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "$current/$max $title",
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(onClick = onMinus, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = "Restar cupo $title", tint = brand.secondaryContent, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onPlus, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Sumar cupo $title", tint = CoralVibrant, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun SolicitudCard(
    solicitud: AccessSolicitud,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val statusColor = when (solicitud.status) {
        SolicitudStatus.PENDIENTE -> CoralVibrant
        SolicitudStatus.APROBADA -> brand.positiveGreen
        SolicitudStatus.RECHAZADA -> brand.errorRed
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, if (solicitud.status == SolicitudStatus.PENDIENTE) CoralVibrant.copy(alpha = 0.6f) else brand.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("solicitud_card_${solicitud.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(solicitud.nombre, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(solicitud.correo, color = brand.textSecondary, fontSize = 12.sp)
                }
                Surface(color = statusColor.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = solicitud.status.label,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "Fecha: ${formatShortDate(solicitud.fechaMs)} • " +
                    if (solicitud.targetStoreId.isNotBlank()) {
                        "Dirigida a tienda (${solicitud.codigoTienda})"
                    } else {
                        "Nueva tienda (Plataforma)" + if (solicitud.codigoTienda.isNotBlank()) " • Ref: ${solicitud.codigoTienda}" else ""
                    },
                color = brand.textMuted,
                fontSize = 11.5.sp
            )
            if (solicitud.status == SolicitudStatus.PENDIENTE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("reject_solicitud_${solicitud.id}")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rechazar", color = brand.errorRed, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("approve_solicitud_${solicitud.id}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Aprobar", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun SuperuserInboxSection(
    inbox: List<com.example.data.model.SuperuserInboxNotice>,
    expiryWarnings: List<com.example.data.model.StoreExpiryWarning>,
    teamNotifications: List<com.example.data.model.KazitaTeamNotification>,
    onMarkRead: (String) -> Unit,
    onMarkTeamNotifRead: (String) -> Unit
) {
    val brand = LocalKazitaBrand.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = brand.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Modo sin servidor (plan Spark): solicitudes, avisos de equipo y vencimientos (5 y 3 días) llegan al abrir la app y en revisiones periódicas locales en segundo plano. Si la app está cerrada por completo no llegan push automáticos.",
                        color = brand.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        if (expiryWarnings.isNotEmpty()) {
            item {
                Text(
                    text = "Vencimientos Próximos (${expiryWarnings.size})",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            items(expiryWarnings, key = { it.dedupeKey }) { warning ->
                val isUrgent = warning.milestoneDays <= 3
                val accentColor = if (isUrgent) brand.errorRed else brand.warningAmber
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.1f)),
                    border = BorderStroke(1.2.dp, accentColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "${warning.storeName} (${warning.storeCode}) • Faltan ${warning.remainingDays} día(s)",
                            color = accentColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Hito de ${warning.milestoneDays} días — Vence el ${formatShortDate(warning.expiresAtMs)}.",
                            color = brand.textPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        if (teamNotifications.isNotEmpty()) {
            item {
                Text(
                    text = "Avisos del Equipo (${teamNotifications.count { !it.read }} sin leer)",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            items(teamNotifications, key = { "team_${it.id}" }) { notif ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, if (!notif.read) CoralVibrant.copy(alpha = 0.6f) else brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = notif.title.ifBlank { "Aviso de Kazita" },
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (notif.body.isNotBlank()) {
                                Text(notif.body, color = brand.textSecondary, fontSize = 12.sp)
                            }
                            Text(formatShortDate(notif.createdAtMs), color = brand.textMuted, fontSize = 11.sp)
                        }
                        if (!notif.read) {
                            IconButton(
                                onClick = { onMarkTeamNotifRead(notif.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("superuser_mark_team_notif_read_${notif.id}")
                            ) {
                                Icon(Icons.Default.MarkEmailRead, contentDescription = "Marcar aviso leído", tint = brand.primaryContent)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Bandeja de Solicitudes (${inbox.count { !it.read }} sin leer)",
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        if (inbox.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tu bandeja de avisos está al día.",
                        color = brand.textMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(inbox, key = { it.id }) { notice ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, if (!notice.read) CoralVibrant.copy(alpha = 0.6f) else brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = if (!notice.read) CoralVibrant else brand.textMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(notice.title, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(notice.body, color = brand.textSecondary, fontSize = 12.sp)
                                Text(formatShortDate(notice.createdAtMs), color = brand.textMuted, fontSize = 11.sp)
                            }
                        }
                        if (!notice.read) {
                            IconButton(onClick = { onMarkRead(notice.id) }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.MarkEmailRead, contentDescription = "Marcar leído", tint = brand.primaryContent)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shareToWhatsAppChooser(
    context: android.content.Context,
    message: String,
    chooserTitle: String
) {
    val clean = message.trim()
    if (clean.isBlank()) return
    val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
    for (pkg in packages) {
        val launched = runCatching {
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, clean)
                setPackage(pkg)
            }
            context.startActivity(intent)
        }.isSuccess
        if (launched) return
    }
    sharePlainText(context, clean, chooserTitle)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SuperuserAnnouncementConfigSection(
    stores: List<StoreSummary>,
    publicBaseUrl: String,
    onSavePublicBaseUrl: (String) -> Unit,
    superuserWhatsapp: String,
    onSaveSuperuserWhatsapp: (String) -> Unit,
    announcements: List<AppAnnouncementConfig>,
    whatsNewVersions: List<WhatsNewVersion>,
    onPreviewWhatsNewRole: (KazitaRole) -> Unit,
    onResetWhatsNewSeen: () -> Unit,
    onPreviewAnnouncement: (KazitaRole, AnnouncementLevel, AnnouncementScope, String, String, Int, String, Int, String, String, String) -> Unit,
    onPublish: (Boolean, AnnouncementLevel, AnnouncementScope, String, String, Int, String, Int, String, String, String) -> Boolean,
    onToggleAnnouncementActive: (String, Boolean) -> Unit,
    onDeleteAnnouncement: (String) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val brand = LocalKazitaBrand.current
    val latest = announcements.firstOrNull()
    val defaultWhatsNewSummary = remember(whatsNewVersions) {
        buildDefaultAnnouncementMessageFromWhatsNew(whatsNewVersions)
    }

    var editablePublicUrl by rememberSaveable(publicBaseUrl) { mutableStateOf(publicBaseUrl) }
    var editableSuperuserWa by rememberSaveable(superuserWhatsapp) { mutableStateOf(superuserWhatsapp) }
    var active by rememberSaveable(latest?.id, latest?.active) { mutableStateOf(latest?.active ?: true) }
    var levelName by rememberSaveable(latest?.id, latest?.levelRaw) {
        mutableStateOf((latest?.level ?: AnnouncementLevel.RECOMENDADA).name)
    }
    val level = runCatching { AnnouncementLevel.valueOf(levelName) }.getOrDefault(AnnouncementLevel.RECOMENDADA)
    var scopeName by rememberSaveable(latest?.id, latest?.targetScope) {
        mutableStateOf((latest?.scope ?: AnnouncementScope.ALL).name)
    }
    val scope = runCatching { AnnouncementScope.valueOf(scopeName) }.getOrDefault(AnnouncementScope.ALL)
    var targetStoreId by rememberSaveable(latest?.id, latest?.targetStoreId) {
        mutableStateOf(latest?.targetStoreId?.ifBlank { stores.firstOrNull()?.id ?: "" } ?: stores.firstOrNull()?.id ?: "")
    }
    var recVerName by rememberSaveable(latest?.id, latest?.recommendedVersionName) {
        mutableStateOf(latest?.recommendedVersionName?.ifBlank { BuildConfig.VERSION_NAME } ?: BuildConfig.VERSION_NAME)
    }
    var recVerCode by rememberSaveable(latest?.id, latest?.recommendedVersionCode) {
        mutableStateOf((latest?.recommendedVersionCode?.takeIf { it > 0 } ?: BuildConfig.VERSION_CODE).toString())
    }
    var minVerName by rememberSaveable(latest?.id, latest?.minimumVersionName) {
        mutableStateOf(latest?.minimumVersionName ?: "")
    }
    var minVerCode by rememberSaveable(latest?.id, latest?.minimumVersionCode) {
        mutableStateOf(latest?.minimumVersionCode?.takeIf { it > 0 }?.toString() ?: "")
    }
    var title by rememberSaveable(latest?.id, latest?.title) {
        mutableStateOf(latest?.title ?: "")
    }
    var message by rememberSaveable(latest?.id, latest?.message) {
        mutableStateOf(latest?.message?.ifBlank { defaultWhatsNewSummary } ?: defaultWhatsNewSummary)
    }
    var downloadUrl by rememberSaveable(latest?.id, latest?.downloadUrl, publicBaseUrl) {
        mutableStateOf(latest?.downloadUrl?.ifBlank { publicBaseUrl } ?: publicBaseUrl)
    }
    var previewRoleName by rememberSaveable { mutableStateOf(KazitaRole.OWNER.name) }
    val previewRole = runCatching { KazitaRole.valueOf(previewRoleName) }.getOrDefault(KazitaRole.OWNER)
    var pendingDeleteAnnouncement by remember { mutableStateOf<AppAnnouncementConfig?>(null) }

    LaunchedEffect(defaultWhatsNewSummary, latest?.id) {
        if (latest == null && message.isBlank() && defaultWhatsNewSummary.isNotBlank()) {
            message = defaultWhatsNewSummary
        }
    }

    val recCodeInt = recVerCode.toIntOrNull() ?: 0
    val minCodeInt = minVerCode.toIntOrNull() ?: 0
    val hasMinExceedsRecError = recCodeInt > 0 && minCodeInt > 0 && minCodeInt > recCodeInt
    val hasMandatoryMinZeroError = level == AnnouncementLevel.OBLIGATORIA && minCodeInt <= 0
    val waChooserTitle = stringResource(R.string.superuser_share_whatsapp_chooser)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val hasValidWa = hasValidWhatsappNumber(editableSuperuserWa)
            val waValidation = normalizeAndValidateWhatsappPhone(editableSuperuserWa)
            val waErrorMsg = when (waValidation) {
                is WhatsappNormalizationResult.Valid -> null
                is WhatsappNormalizationResult.MissingCountryCode -> waValidation.message
                is WhatsappNormalizationResult.Invalid -> waValidation.message
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, if (hasValidWa) WhatsAppGreen.copy(alpha = 0.55f) else brand.border),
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
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(20.dp))
                        Text(
                            text = stringResource(R.string.superuser_whatsapp_card_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Text(
                        text = "Quienes esperen aprobación verán el botón 'Avisar por WhatsApp' apuntando a este número. Si lo dejás vacío, el botón permanece oculto.",
                        color = brand.textMuted,
                        fontSize = 11.5.sp
                    )
                    OutlinedTextField(
                        value = editableSuperuserWa,
                        onValueChange = { editableSuperuserWa = it },
                        label = { Text("WhatsApp con código de país (ej: 5491155551234)") },
                        placeholder = { Text("5491155551234") },
                        isError = waErrorMsg != null,
                        supportingText = waErrorMsg?.let { msg ->
                            { Text(msg, color = brand.errorRed, fontSize = 11.sp) }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onSaveSuperuserWhatsapp(editableSuperuserWa)
                            }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("superuser_panel_whatsapp_input")
                    )
                    Button(
                        onClick = { onSaveSuperuserWhatsapp(editableSuperuserWa) },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_superuser_panel_whatsapp_button")
                    ) {
                        Text("Guardar WhatsApp de Solicitudes", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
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
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(20.dp))
                        Text(
                            text = stringResource(R.string.battery_optimization_card_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Text(
                        text = stringResource(R.string.battery_optimization_card_body),
                        color = brand.textMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                    OutlinedButton(
                        onClick = { openBatteryOptimizationSettings(context) },
                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("panel_open_battery_settings_button")
                    ) {
                        Text(
                            text = stringResource(R.string.battery_optimization_button),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Enlace Oficial de Descarga (Sin Recompilar)",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Se guarda en app_config/kazita y actualiza el botón Compartir Kazita y los catálogos públicos al instante.",
                        color = brand.textMuted,
                        fontSize = 11.5.sp
                    )
                    OutlinedTextField(
                        value = editablePublicUrl,
                        onValueChange = { editablePublicUrl = it },
                        label = { Text("URL pública base") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onSavePublicBaseUrl(editablePublicUrl)
                            }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("public_base_url_input")
                    )
                    Button(
                        onClick = { onSavePublicBaseUrl(editablePublicUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_public_base_url_button")
                    ) {
                        Text("Guardar Enlace Global", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("superuser_test_whats_new_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(20.dp))
                        Text(
                            text = stringResource(R.string.superuser_test_whats_new_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Text(
                        text = stringResource(R.string.superuser_test_whats_new_subtitle),
                        color = brand.textMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onPreviewWhatsNewRole(KazitaRole.OWNER) },
                            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("superuser_preview_whats_new_owner")
                        ) {
                            Text(
                                text = stringResource(R.string.superuser_test_whats_new_owner),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { onPreviewWhatsNewRole(KazitaRole.SELLER) },
                            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("superuser_preview_whats_new_seller")
                        ) {
                            Text(
                                text = stringResource(R.string.superuser_test_whats_new_seller),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { onPreviewWhatsNewRole(KazitaRole.SUPERUSER) },
                            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("superuser_preview_whats_new_superuser")
                        ) {
                            Text(
                                text = stringResource(R.string.superuser_test_whats_new_superuser),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onResetWhatsNewSeen,
                        border = BorderStroke(1.dp, CoralVibrant.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("superuser_reset_whats_new_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = CoralVibrant, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.superuser_reset_whats_new_button),
                            color = CoralVibrant,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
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
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = CoralVibrant)
                            Column {
                                Text("Avisos de versión", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                                Text("Esta app: v${BuildConfig.VERSION_NAME} (Comp. ${BuildConfig.VERSION_CODE})", color = brand.textMuted, fontSize = 11.5.sp)
                            }
                        }
                        Switch(checked = active, onCheckedChange = { active = it })
                    }

                    Text("Nivel del aviso:", color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AnnouncementLevel.entries.forEach { lv ->
                            FilterChip(
                                selected = level == lv,
                                onClick = { levelName = lv.name },
                                label = { Text(lv.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralVibrant, selectedLabelColor = Color.White),
                                modifier = Modifier.testTag("announcement_level_${lv.name.lowercase()}")
                            )
                        }
                    }

                    Text("Alcance:", color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AnnouncementScope.entries.forEach { sc ->
                            FilterChip(
                                selected = scope == sc,
                                onClick = { scopeName = sc.name },
                                label = { Text(sc.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldDeep, selectedLabelColor = Color.White),
                                modifier = Modifier.testTag("announcement_scope_${sc.name.lowercase()}")
                            )
                        }
                    }

                    if (scope == AnnouncementScope.STORE && stores.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            stores.forEach { st ->
                                FilterChip(
                                    selected = targetStoreId == st.id,
                                    onClick = { targetStoreId = st.id },
                                    label = { Text(st.name, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            recVerName = BuildConfig.VERSION_NAME
                            recVerCode = BuildConfig.VERSION_CODE.toString()
                        },
                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("use_current_app_version_button")
                    ) {
                        Text(
                            text = stringResource(R.string.superuser_use_current_version_button),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = recVerName,
                            onValueChange = { recVerName = it },
                            label = { Text("Ver. recomendada") },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .bringIntoViewOnFocus()
                                .testTag("announcement_rec_ver_name_input")
                        )
                        OutlinedTextField(
                            value = recVerCode,
                            onValueChange = { recVerCode = it.filter(Char::isDigit) },
                            label = { Text("Code rec.") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.6f)
                                .bringIntoViewOnFocus()
                                .testTag("announcement_rec_ver_code_input")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minVerName,
                            onValueChange = { minVerName = it },
                            label = { Text("Ver. mínima") },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .bringIntoViewOnFocus()
                                .testTag("announcement_min_ver_name_input")
                        )
                        OutlinedTextField(
                            value = minVerCode,
                            onValueChange = { minVerCode = it.filter(Char::isDigit) },
                            label = { Text("Code mín.") },
                            isError = hasMinExceedsRecError || hasMandatoryMinZeroError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.6f)
                                .bringIntoViewOnFocus()
                                .testTag("announcement_min_ver_code_input")
                        )
                    }

                    if (hasMinExceedsRecError) {
                        Text(
                            text = "El código mínimo ($minCodeInt) no puede ser mayor al recomendado ($recCodeInt).",
                            color = brand.errorRed,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else if (hasMandatoryMinZeroError) {
                        Text(
                            text = "Un aviso obligatorio necesita un Code mín. numérico mayor a 0.",
                            color = brand.errorRed,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Título del aviso") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("announcement_title_input")
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Mensaje para los usuarios") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("announcement_message_input")
                    )
                    if (defaultWhatsNewSummary.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { message = defaultWhatsNewSummary },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.superuser_prefill_whats_new_button),
                                    color = brand.primaryContent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = downloadUrl,
                        onValueChange = { downloadUrl = it },
                        label = { Text("Enlace de descarga APK") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("announcement_download_url_input")
                    )

                    Text("Vista previa por rol:", color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(KazitaRole.OWNER, KazitaRole.ADMIN, KazitaRole.SELLER).forEach { r ->
                            FilterChip(
                                selected = previewRole == r,
                                onClick = { previewRoleName = r.name },
                                label = { Text(r.label, fontSize = 12.sp) },
                                modifier = Modifier.testTag("announcement_preview_role_${r.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onPreviewAnnouncement(
                                    previewRole,
                                    level,
                                    scope,
                                    targetStoreId,
                                    recVerName,
                                    recCodeInt,
                                    minVerName,
                                    minCodeInt,
                                    title,
                                    message,
                                    downloadUrl
                                )
                            },
                            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("preview_announcement_button")
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.superuser_preview_notice_button),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val waText = AppVersionUtils.formatWhatsAppAnnouncementMessage(
                                    summary = message.ifBlank { title.ifBlank { defaultWhatsNewSummary } },
                                    downloadUrl = downloadUrl.ifBlank { publicBaseUrl }
                                )
                                shareToWhatsAppChooser(context, waText, waChooserTitle)
                            },
                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.75f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .heightIn(min = 48.dp)
                                .testTag("share_announcement_whatsapp_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.superuser_share_whatsapp_notice_button),
                                color = WhatsAppGreen,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onPublish(
                                active,
                                level,
                                scope,
                                targetStoreId,
                                recVerName,
                                recCodeInt,
                                minVerName,
                                minCodeInt,
                                title,
                                message,
                                downloadUrl
                            )
                        },
                        enabled = !hasMinExceedsRecError && !hasMandatoryMinZeroError,
                        colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("publish_announcement_button")
                    ) {
                        Text(
                            text = if (active) {
                                stringResource(R.string.superuser_publish_notice_button)
                            } else {
                                stringResource(R.string.superuser_save_inactive_notice_button)
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = stringResource(R.string.superuser_publish_notice_helper),
                        color = brand.textMuted,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("superuser_announcement_history_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(20.dp))
                        Text(
                            text = stringResource(R.string.superuser_notice_history_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    if (announcements.isEmpty()) {
                        Text(
                            text = stringResource(R.string.superuser_notice_history_empty),
                            color = brand.textMuted,
                            fontSize = 12.5.sp
                        )
                    } else {
                        announcements.sortedByDescending { it.publishedAtMs }.forEach { ann ->
                            val storeLabel = if (ann.scope == AnnouncementScope.STORE) {
                                stores.firstOrNull { it.id == ann.targetStoreId }?.name ?: ann.targetStoreId
                            } else null
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (ann.active) CoralVibrant.copy(alpha = 0.5f) else brand.border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("announcement_history_item_${ann.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = ann.title.ifBlank { ann.level.label },
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            color = if (ann.active) EmeraldDeep.copy(alpha = 0.16f) else brand.border.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = if (ann.active) "Activo" else "Inactivo",
                                                color = if (ann.active) EmeraldDeep else brand.textMuted,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    val dateTxt = if (ann.publishedAtMs > 0L) formatDateTimeShort(ann.publishedAtMs) else "Sin fecha"
                                    val scopeTxt = if (storeLabel != null) "${ann.scope.label} ($storeLabel)" else ann.scope.label
                                    Text(
                                        text = "$dateTxt · ${ann.level.label} · $scopeTxt",
                                        color = brand.textMuted,
                                        fontSize = 11.5.sp
                                    )
                                    val verParts = buildList {
                                        if (ann.recommendedVersionCode > 0 || ann.recommendedVersionName.isNotBlank()) {
                                            add("Rec: v${ann.recommendedVersionName.ifBlank { "-" }} (${ann.recommendedVersionCode})")
                                        }
                                        if (ann.minimumVersionCode > 0 || ann.minimumVersionName.isNotBlank()) {
                                            add("Mín: v${ann.minimumVersionName.ifBlank { "-" }} (${ann.minimumVersionCode})")
                                        }
                                    }
                                    if (verParts.isNotEmpty()) {
                                        Text(
                                            text = verParts.joinToString(" · "),
                                            color = CoralVibrant,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (ann.message.isNotBlank()) {
                                        Text(
                                            text = ann.message,
                                            color = brand.textSecondary,
                                            fontSize = 12.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onToggleAnnouncementActive(ann.id, !ann.active) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("toggle_announcement_${ann.id}")
                                        ) {
                                            Text(
                                                text = if (ann.active) {
                                                    stringResource(R.string.superuser_notice_deactivate)
                                                } else {
                                                    stringResource(R.string.superuser_notice_activate)
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { pendingDeleteAnnouncement = ann },
                                            border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.65f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("delete_announcement_${ann.id}")
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.superuser_notice_delete),
                                                color = brand.errorRed,
                                                fontSize = 12.sp,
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
        }
    }

    pendingDeleteAnnouncement?.let { toDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAnnouncement = null },
            containerColor = brand.surface,
            title = {
                Text(
                    text = stringResource(R.string.superuser_notice_delete_confirm_title),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.superuser_notice_delete_confirm_body, toDelete.title.ifBlank { toDelete.id }),
                    color = brand.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDeleteAnnouncement = null
                        onDeleteAnnouncement(toDelete.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_announcement_button")
                ) {
                    Text(stringResource(R.string.superuser_notice_delete), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteAnnouncement = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ApproveSolicitudDialog(
    solicitud: AccessSolicitud,
    onDismiss: () -> Unit,
    onApprove: (String, Int, Int, Int, Int) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var storeName by rememberSaveable(solicitud.id) { mutableStateOf(solicitud.codigoTienda.ifBlank { "Tienda de ${solicitud.nombre}" }) }
    var maxOwners by rememberSaveable(solicitud.id) { mutableIntStateOf(2) }
    var maxAdmins by rememberSaveable(solicitud.id) { mutableIntStateOf(2) }
    var maxSellers by rememberSaveable(solicitud.id) { mutableIntStateOf(5) }
    var usageDays by rememberSaveable(solicitud.id) { mutableIntStateOf(30) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = { Text("Aprobar Solicitud", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
        content = {
            Text("Dueño: ${sanitizeMemberDisplayName(solicitud.nombre)} (${solicitud.correo})", color = brand.textSecondary, fontSize = 12.5.sp)
            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text("Nombre de la nueva tienda") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuotaStepperBox("Dueños", maxOwners, maxOwners, { if (maxOwners > 1) maxOwners-- }, { if (maxOwners < 20) maxOwners++ }, Modifier.weight(1f))
                QuotaStepperBox("Admins", maxAdmins, maxAdmins, { if (maxAdmins > 0) maxAdmins-- }, { if (maxAdmins < 50) maxAdmins++ }, Modifier.weight(1f))
                QuotaStepperBox("Vend.", maxSellers, maxSellers, { if (maxSellers > 0) maxSellers-- }, { if (maxSellers < 150) maxSellers++ }, Modifier.weight(1f))
            }
            Text("Días iniciales:", color = brand.textSecondary, fontSize = 12.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(30, 60, 90).forEach { d ->
                    FilterChip(selected = usageDays == d, onClick = { usageDays = d }, label = { Text("+$d d", fontSize = 12.sp) })
                }
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { onApprove(storeName, maxOwners, maxAdmins, maxSellers, usageDays) },
                enabled = storeName.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Crear Tienda", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )
}

@Composable
private fun RejectSolicitudDialog(
    solicitud: AccessSolicitud,
    onDismiss: () -> Unit,
    onReject: (String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var reason by rememberSaveable(solicitud.id) { mutableStateOf("No autorizado por el momento.") }
    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rechazar Solicitud", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
        content = {
            Text("${sanitizeMemberDisplayName(solicitud.nombre)} (${solicitud.correo})", color = brand.textSecondary, fontSize = 12.5.sp)
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Motivo (opcional)") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { onReject(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Rechazar", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )
}

@Composable
private fun ManualExpirationDateDialog(
    store: StoreSummary,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val initialText = if (store.expiresAtMs > 0L) {
        SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-AR")).format(java.util.Date(store.expiresAtMs))
    } else ""
    var dateText by rememberSaveable(store.id) { mutableStateOf(initialText) }
    var errorMsg by rememberSaveable(store.id) { mutableStateOf<String?>(null) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = { Text("Fecha Manual • ${store.name}", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
        content = {
            Text("Formato DD/MM/AAAA (deja vacío para sin vencimiento).", color = brand.textSecondary, fontSize = 12.sp)
            OutlinedTextField(
                value = dateText,
                onValueChange = {
                    dateText = it
                    errorMsg = null
                },
                label = { Text("Fecha (DD/MM/AAAA)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
            )
            if (errorMsg != null) {
                Text(errorMsg!!, color = brand.errorRed, fontSize = 12.sp)
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    val trimmed = dateText.trim()
                    if (trimmed.isBlank()) {
                        onSave(0L)
                    } else {
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-AR")).apply { isLenient = false }
                        val parsed = runCatching { sdf.parse(trimmed) }.getOrNull()
                        if (parsed == null) {
                            errorMsg = "Fecha inválida. Usa DD/MM/AAAA."
                        } else {
                            // End of selected day
                            onSave(parsed.time + 86_399_000L)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar Fecha", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )
}

@Composable
private fun PlatformAuditSection(logs: List<AuditLogEntry>) {
    val brand = LocalKazitaBrand.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(20.dp))
                Text(
                    text = "Auditoría de Plataforma (${logs.size})",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
        if (logs.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No hay movimientos de plataforma registrados todavía.",
                        color = brand.textMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${log.actionType} • ${formatShortDate(log.createdAtMs)}",
                            color = CoralVibrant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                        Text(log.summary, color = brand.textPrimary, fontSize = 13.sp)
                        Text(
                            text = "Actor: ${log.actorEmail} • Objetivo: ${log.targetId}",
                            color = brand.textMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteStoreConfirmationDialog(
    store: StoreSummary,
    deletionState: StoreDeletionState,
    onArchiveInstead: () -> Unit,
    onConfirmDelete: (String) -> Unit,
    onRetryDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var typedName by remember(store.id) { mutableStateOf("") }
    val isDeleting = deletionState is StoreDeletionState.Deleting

    KazitaFormDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = !isDeleting,
            dismissOnClickOutside = !isDeleting
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null, tint = brand.errorRed)
                Text(
                    text = "Eliminar definitivamente",
                    color = brand.errorRed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        },
        content = {
            when (deletionState) {
                is StoreDeletionState.PreparingImpact -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = brand.primaryContent,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "Analizando documentos y personas afectadas de '${store.name}'...",
                            color = brand.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                is StoreDeletionState.ReadyToConfirm -> {
                    val impact = deletionState.impact
                    Surface(
                        color = brand.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_store_impact_summary")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Impacto en '${impact.storeName}' (${store.effectiveStoreCode()})",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "• Documentos totales a borrar: ${impact.totalDocuments}",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = "• Personas afectadas: ${impact.estimatedPeopleAffected}",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = "Detalle: ${impact.membersCount} miembros, ${impact.productsCount} productos (+${impact.productPrivateDocsCount} privados), ${impact.clientsCount} clientes, ${impact.salesCount} ventas, ${impact.preOrdersCount} encargos, ${impact.auditLogsCount} auditoría, ${impact.publicCatalogDocsCount} catálogo, ${impact.storeCodesCount + impact.ownerClaimsCount + impact.userAccessDocsCount} accesos/códigos.",
                                color = brand.textSecondary,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    if (impact.hasActiveOwnersOrSellers || impact.isCurrentlyActive) {
                        Surface(
                            color = StockAmber.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("delete_store_active_staff_warning")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = brand.warningAmber, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Conviene archivar primero",
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    text = "Esta tienda tiene ${impact.activeOwnersCount} dueño(s) y ${impact.activeSellersCount} vendedor(es) activos. Archivarla bloquea su acceso y el catálogo al instante sin perder datos.",
                                    color = brand.textSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                                OutlinedButton(
                                    onClick = onArchiveInstead,
                                    border = BorderStroke(1.dp, StockAmber),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("delete_dialog_archive_instead_button")
                                ) {
                                    Icon(Icons.Default.Archive, contentDescription = null, tint = brand.warningAmber, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Archivar tienda en su lugar", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }

                    Text(
                        text = "Acción irreversible. Para confirmar, escribí exactamente el nombre de la tienda:",
                        color = brand.textSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = store.name,
                        color = brand.errorRed,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    OutlinedTextField(
                        value = typedName,
                        onValueChange = { typedName = it },
                        label = { Text("Nombre exacto de la tienda") },
                        placeholder = { Text(store.name) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("delete_store_name_confirm_input")
                    )
                }

                is StoreDeletionState.Deleting -> {
                    val ratio = if (deletionState.totalDocsEstimate > 0) {
                        (deletionState.deletedDocs.toFloat() / deletionState.totalDocsEstimate.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Text(
                        text = deletionState.stageLabel,
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.testTag("delete_store_progress_stage")
                    )
                    LinearProgressIndicator(
                        progress = { ratio },
                        color = brand.errorRed,
                        trackColor = brand.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${deletionState.deletedDocs} / ${deletionState.totalDocsEstimate} documentos procesados (lotes máx. 400)",
                        color = brand.textSecondary,
                        fontSize = 12.sp
                    )
                }

                is StoreDeletionState.Failed -> {
                    Surface(
                        color = brand.errorRed.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_store_error_box")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Falló en: ${deletionState.stageLabel}",
                                color = brand.errorRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Ruta: ${deletionState.failedPath}",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = deletionState.errorMessage,
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "Se eliminaron ${deletionState.deletedDocs} documentos antes del corte. Podés reintentar para continuar desde los documentos restantes.",
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                StoreDeletionState.Idle -> Unit
            }
        },
        buttons = {
            if (!isDeleting) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cancel_permanent_delete_button")
                ) {
                    Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
                }
            }
            when (deletionState) {
                is StoreDeletionState.ReadyToConfirm -> {
                    val exactMatch = typedName.trim() == store.name.trim()
                    Button(
                        onClick = { onConfirmDelete(typedName) },
                        enabled = exactMatch,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("confirm_permanent_delete_button")
                    ) {
                        Text("Eliminar definitivamente", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
                is StoreDeletionState.Failed -> {
                    Button(
                        onClick = onRetryDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("retry_permanent_delete_button")
                    ) {
                        Text("Reintentar eliminación", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
                else -> Unit
            }
        }
    )
}

@Composable
private fun BlockStoreForPaymentDialog(
    store: StoreSummary,
    onDismiss: () -> Unit,
    onConfirmBlock: (String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var blockMessage by rememberSaveable(store.id) { mutableStateOf(store.blockMessage) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Block, contentDescription = null, tint = brand.errorRed)
                Text(
                    text = "Bloquear por falta de pago",
                    color = brand.errorRed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        },
        content = {
            Text(
                text = "Vas a bloquear a '${store.name}' por falta de pago. El equipo no podrá vender ni editar, y su catálogo público mostrará 'Catálogo no disponible por el momento'.",
                color = brand.textSecondary,
                fontSize = 13.sp
            )
            OutlinedTextField(
                value = blockMessage,
                onValueChange = { if (it.length <= 300) blockMessage = it },
                label = { Text("Mensaje para el dueño (opcional)") },
                placeholder = { Text("Ej: Cuota vencida de mayo") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("block_payment_message_input")
            )
        },
        buttons = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_block_payment_button")
            ) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { onConfirmBlock(blockMessage) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_block_payment_button")
            ) {
                Text("Bloquear", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegisterStorePaymentDialog(
    store: StoreSummary,
    onDismiss: () -> Unit,
    onSavePayment: (amount: Double, paidAtMs: Long, days: Int, note: String, paymentMethod: String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-AR")) }
    val todayLabel = remember { dateFormatter.format(System.currentTimeMillis()) }

    var amountText by rememberSaveable(store.id) { mutableStateOf("") }
    var dateText by rememberSaveable(store.id) { mutableStateOf(todayLabel) }
    var daysText by rememberSaveable(store.id) { mutableStateOf("30") }
    var selectedMethod by rememberSaveable(store.id) { mutableStateOf(STORE_PAYMENT_METHODS.first()) }
    var noteText by rememberSaveable(store.id) { mutableStateOf("") }
    var validationError by rememberSaveable(store.id) { mutableStateOf<String?>(null) }

    val parsedDays = daysText.trim().toIntOrNull()?.coerceIn(1, 3650) ?: 30
    val previewExpiryMs = remember(store.expiresAtMs, parsedDays) {
        calculateRenewalExpiresAtMs(store.expiresAtMs, parsedDays)
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Payments, contentDescription = null, tint = EmeraldDeep)
                Text(
                    text = "Registrar pago",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        },
        content = {
            Text(
                text = "Tienda: ${store.name}",
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it; validationError = null },
                label = { Text("Monto pagado ($)") },
                placeholder = { Text("Ej: 15000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("payment_amount_input")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it; validationError = null },
                    label = { Text("Fecha (dd/MM/yyyy)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .bringIntoViewOnFocus()
                        .testTag("payment_date_input")
                )
                OutlinedButton(
                    onClick = { dateText = dateFormatter.format(System.currentTimeMillis()) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("payment_date_today_chip")
                ) {
                    Text("Hoy", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }
            OutlinedTextField(
                value = daysText,
                onValueChange = { daysText = it.filter(Char::isDigit).take(4); validationError = null },
                label = { Text("Días renovados") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("payment_days_input")
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(30, 60, 90).forEach { preset ->
                    FilterChip(
                        selected = daysText == preset.toString(),
                        onClick = { daysText = preset.toString() },
                        label = { Text("+$preset d", fontSize = 12.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("payment_days_preset_$preset")
                    )
                }
            }
            Text(
                text = stringResource(R.string.payment_receipt_method_label),
                color = brand.textSecondary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                STORE_PAYMENT_METHODS.forEach { method ->
                    FilterChip(
                        selected = selectedMethod == method,
                        onClick = { selectedMethod = method },
                        label = { Text(method, fontSize = 12.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("payment_method_chip_${method.lowercase().replace(" ", "_")}")
                    )
                }
            }
            OutlinedTextField(
                value = noteText,
                onValueChange = { if (it.length <= 300) noteText = it },
                label = { Text("Nota (opcional)") },
                placeholder = { Text("Ej: Transferencia Mercado Pago") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("payment_note_input")
            )
            Surface(
                color = EmeraldDeep.copy(alpha = 0.1f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Nuevo vencimiento estimado: ${formatShortDate(previewExpiryMs)} (reactiva y desbloquea la tienda)",
                    color = EmeraldDeep,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
            validationError?.let { err ->
                Text(text = err, color = brand.errorRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        },
        buttons = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_register_payment_button")
            ) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    val amount = amountText.trim().replace(",", ".").toDoubleOrNull()
                    val days = daysText.trim().toIntOrNull()
                    val parsedDateMs = runCatching {
                        dateFormatter.parse(dateText.trim())?.time
                    }.getOrNull()
                    when {
                        amount == null || amount < 0.0 ->
                            validationError = "Ingresá un monto válido (0 o mayor)."
                        days == null || days <= 0 ->
                            validationError = "Ingresá al menos 1 día renovado."
                        parsedDateMs == null ->
                            validationError = "Usá el formato dd/MM/yyyy para la fecha."
                        else -> onSavePayment(amount, parsedDateMs, days, noteText, selectedMethod)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_register_payment_button")
            ) {
                Text("Guardar pago", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )
}

@Composable
internal fun SolicitudRetryBannerCard(
    retryState: SolicitudActionRetryState,
    inFlight: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    val (stepLabel, exactError) = when (retryState) {
        SolicitudActionRetryState.Idle -> return
        is SolicitudActionRetryState.ApprovalStep1Failed -> retryState.stepLabel to retryState.exactError
        is SolicitudActionRetryState.ApprovalStep2Failed -> retryState.stepLabel to retryState.exactError
        is SolicitudActionRetryState.RejectionStep1Failed -> retryState.stepLabel to retryState.exactError
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CoralVibrant.copy(alpha = 0.10f)),
        border = BorderStroke(1.2.dp, CoralVibrant.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("solicitud_retry_banner")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = CoralVibrant,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.solicitud_retry_banner_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = stepLabel,
                        color = CoralVibrant,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
            Text(
                text = exactError,
                color = brand.textPrimary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.testTag("solicitud_retry_error_detail")
            )
            if (retryState is SolicitudActionRetryState.ApprovalStep2Failed) {
                Text(
                    text = "La tienda '${retryState.createdStore.name}' ya fue creada en el Paso 1; al reintentar solo se completará la solicitud sin duplicar la tienda.",
                    color = brand.textMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRetry,
                    enabled = !inFlight,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("retry_solicitud_step_button")
                ) {
                    if (inFlight) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.solicitud_retry_button),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    enabled = !inFlight,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("dismiss_solicitud_retry_button")
                ) {
                    Text(
                        text = stringResource(R.string.solicitud_retry_dismiss_button),
                        color = brand.textMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RemoveOwnerBySuperuserDialog(
    store: StoreSummary,
    targetEmail: String,
    ownerMembers: List<StoreMember>,
    onDismiss: () -> Unit,
    onConfirm: (replacementPrimaryEmail: String?) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val cleanTarget = normalizeGoogleEmail(targetEmail)
    val isPrimary = cleanTarget == normalizeGoogleEmail(store.ownerEmail)
    val remainingOwners = remember(store.ownerEmail, store.ownerEmails, cleanTarget) {
        store.resolvedOwnerEmails().filterNot { it == cleanTarget }
    }
    var selectedReplacement by remember(cleanTarget, remainingOwners) {
        mutableStateOf(remainingOwners.firstOrNull().orEmpty())
    }
    val canConfirm = remainingOwners.isNotEmpty() && (!isPrimary || selectedReplacement in remainingOwners)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = {
            Text("Quitar dueño de ${store.name}", fontWeight = FontWeight.Bold, color = brand.textPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "¿Confirmás quitar al dueño $cleanTarget de '${store.name}'? Perderá acceso y su bloqueo en owner_claims se liberará.",
                    color = brand.textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.testTag("confirm_remove_owner_text")
                )
                if (isPrimary && remainingOwners.isNotEmpty()) {
                    Text(
                        text = "Es el dueño principal actual. Elegí qué dueño pasará a ser el dueño principal:",
                        color = brand.errorRed,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    remainingOwners.forEach { candidate ->
                        val memberName = ownerMembers
                            .firstOrNull { normalizeGoogleEmail(it.email) == candidate }
                            ?.name
                            ?.takeIf { it.isNotBlank() }
                            ?: candidate.substringBefore("@")
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReplacement = candidate }
                                .padding(vertical = 4.dp)
                                .testTag("replacement_primary_option_$candidate")
                        ) {
                            RadioButton(
                                selected = selectedReplacement == candidate,
                                onClick = { selectedReplacement = candidate }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(memberName, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(candidate, color = brand.textSecondary, fontSize = 11.5.sp)
                            }
                        }
                    }
                } else if (remainingOwners.isEmpty()) {
                    Text(
                        text = stringResource(R.string.superuser_min_one_owner_hint),
                        color = brand.errorRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(if (isPrimary) selectedReplacement else null) },
                enabled = canConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_remove_owner_button")
            ) {
                Text("Quitar dueño", color = Color.White, fontWeight = FontWeight.Bold)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SuperuserAlertsSection(
    alerts: List<SuperuserAlertItem>,
    stores: List<StoreSummary>,
    onOpenStore: (StoreSummary) -> Unit,
    onOpenSolicitudes: () -> Unit,
    onGoToStoresTab: () -> Unit,
    onSendWhatsappReminder: (StoreSummary, SuperuserMessageTemplateKey) -> Unit,
    onSnoozeAlert: (alertId: String, days: Int) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val storesById = remember(stores) { stores.associateBy { it.id } }
    var snoozeDialogAlert by remember { mutableStateOf<SuperuserAlertItem?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("superuser_alerts_lazy_column"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = CoralVibrant)
                            Text(
                                text = stringResource(R.string.su_alerts_title),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                        }
                        Badge(
                            containerColor = if (alerts.isNotEmpty()) CoralVibrant else Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                            modifier = Modifier.testTag("superuser_alerts_count_badge")
                        ) {
                            Text(alerts.size.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = stringResource(R.string.su_alerts_subtitle),
                        color = Color.White.copy(alpha = 0.86f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (alerts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("superuser_alerts_empty_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.positiveGreen)
                            Text(
                                text = stringResource(R.string.su_alerts_empty_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Text(
                            text = stringResource(R.string.su_alerts_empty_body),
                            color = brand.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(alerts, key = { it.id }) { alert ->
                val matchingStore = alert.storeId.takeIf { it.isNotBlank() }?.let { storesById[it] }
                val priorityColor = when {
                    alert.priority >= 8 -> brand.errorRed
                    alert.priority >= 5 -> brand.warningAmber
                    else -> brand.primaryContent
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.2.dp, priorityColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("superuser_alert_card_${alert.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = priorityColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = alert.type.label,
                                    color = priorityColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = alert.title,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            )
                            Text(
                                text = alert.subtitle,
                                color = brand.textSecondary,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp
                            )
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    when {
                                        alert.type == SuperuserAlertType.PENDING_SOLICITUD -> onOpenSolicitudes()
                                        matchingStore != null -> onOpenStore(matchingStore)
                                        else -> onGoToStoresTab()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("alert_view_${alert.id}")
                            ) {
                                Text(
                                    text = if (alert.type == SuperuserAlertType.PENDING_SOLICITUD) {
                                        stringResource(R.string.su_alerts_action_view_solicitudes)
                                    } else {
                                        stringResource(R.string.su_alerts_action_view_store)
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            if (matchingStore != null) {
                                OutlinedButton(
                                    onClick = { onSendWhatsappReminder(matchingStore, alert.defaultTemplateKey) },
                                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.75f)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("alert_whatsapp_${alert.id}")
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.su_alerts_action_whatsapp),
                                        color = WhatsAppGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { snoozeDialogAlert = alert },
                                border = BorderStroke(1.dp, brand.border),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("alert_snooze_${alert.id}")
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = brand.textSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.su_alerts_action_snooze),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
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
    }

    snoozeDialogAlert?.let { targetAlert ->
        KazitaFormDialog(
            onDismissRequest = { snoozeDialogAlert = null },
            title = {
                Text(
                    text = stringResource(R.string.su_alerts_action_snooze),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            buttons = {
                TextButton(onClick = { snoozeDialogAlert = null }) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        ) {
            Text(
                text = targetAlert.title,
                color = brand.textSecondary,
                fontSize = 13.sp
            )
            listOf(
                1 to stringResource(R.string.su_alerts_snooze_1d),
                3 to stringResource(R.string.su_alerts_snooze_3d),
                7 to stringResource(R.string.su_alerts_snooze_7d)
            ).forEach { (days, label) ->
                OutlinedButton(
                    onClick = {
                        snoozeDialogAlert = null
                        onSnoozeAlert(targetAlert.id, days)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("alert_snooze_${days}d_${targetAlert.id}")
                ) {
                    Text(
                        text = label,
                        color = brand.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BulkSelectionActionBar(
    selectedCount: Int,
    totalDisplayed: Int,
    inFlight: Boolean,
    onSelectAllDisplayed: () -> Unit,
    onClearSelection: () -> Unit,
    onActionSelected: (BulkStoreActionType) -> Unit
) {
    val brand = LocalKazitaBrand.current
    Surface(
        color = EmeraldDeep.copy(alpha = 0.12f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, EmeraldDeep.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("su_bulk_action_bar")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.su_stores_multi_selected, selectedCount),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.testTag("su_bulk_selected_count")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (selectedCount < totalDisplayed) {
                        TextButton(
                            onClick = onSelectAllDisplayed,
                            enabled = !inFlight,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("su_bulk_select_all_button")
                        ) {
                            Text("Elegir todas ($totalDisplayed)", color = brand.primaryContent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(
                        onClick = onClearSelection,
                        enabled = !inFlight,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("su_bulk_clear_button")
                    ) {
                        Text("Limpiar", color = brand.errorRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (inFlight) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = CoralVibrant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onActionSelected(BulkStoreActionType.RENEW) },
                    enabled = !inFlight,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("su_bulk_btn_renew")
                ) {
                    Text(stringResource(R.string.su_stores_bulk_renew), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onActionSelected(BulkStoreActionType.BLOCK) },
                    enabled = !inFlight,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("su_bulk_btn_block")
                ) {
                    Text(stringResource(R.string.su_stores_bulk_block), color = brand.errorRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onActionSelected(BulkStoreActionType.ARCHIVE) },
                    enabled = !inFlight,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("su_bulk_btn_archive")
                ) {
                    Text(stringResource(R.string.su_stores_bulk_archive), color = brand.warningAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onActionSelected(BulkStoreActionType.CHANGE_PLAN) },
                    enabled = !inFlight,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("su_bulk_btn_plan")
                ) {
                    Text(stringResource(R.string.su_stores_bulk_plan), color = brand.primaryContent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onActionSelected(BulkStoreActionType.WHATSAPP) },
                    enabled = !inFlight,
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("su_bulk_btn_whatsapp")
                ) {
                    Text(stringResource(R.string.su_stores_bulk_whatsapp), color = WhatsAppGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onActionSelected(BulkStoreActionType.SEND_VERSION_NOTICE) },
                    enabled = !inFlight,
                    border = BorderStroke(1.dp, CoralVibrant.copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("su_bulk_btn_version")
                ) {
                    Text(stringResource(R.string.su_stores_bulk_version), color = CoralVibrant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BulkStoreActionDialog(
    actionType: BulkStoreActionType,
    selectedStores: List<StoreSummary>,
    plans: List<StorePlanTemplate>,
    publicBaseUrl: String,
    inFlight: Boolean,
    onConfirmRenew: (days: Int, recordPay: Boolean, amount: Double, note: String) -> Unit,
    onConfirmBlock: (blockPayment: Boolean, message: String) -> Unit,
    onConfirmArchive: (archive: Boolean) -> Unit,
    onConfirmPlan: (maxOwners: Int, maxAdmins: Int, maxSellers: Int) -> Unit,
    onConfirmVersionNotice: (
        title: String,
        message: String,
        recName: String,
        recCode: Int,
        url: String,
        level: AnnouncementLevel,
        minName: String,
        minCode: Int
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var renewDays by rememberSaveable(actionType) { mutableIntStateOf(30) }
    var recordPayment by rememberSaveable(actionType) { mutableStateOf(false) }
    var paymentAmountText by rememberSaveable(actionType) { mutableStateOf("") }
    var paymentNoteText by rememberSaveable(actionType) { mutableStateOf("") }

    var blockMode by rememberSaveable(actionType) { mutableStateOf(true) }
    var blockMsgText by rememberSaveable(actionType) {
        mutableStateOf("Tu tienda quedó temporalmente pausada por falta de pago. Escribinos para reactivarla.")
    }
    var archiveMode by rememberSaveable(actionType) { mutableStateOf(true) }

    val defaultPlan = plans.firstOrNull() ?: StorePlanTemplate(id = "default", name = "Estándar", maxOwners = 2, maxAdmins = 2, maxSellers = 5, durationDays = 30)
    var maxOwners by rememberSaveable(actionType) { mutableIntStateOf(defaultPlan.maxOwners) }
    var maxAdmins by rememberSaveable(actionType) { mutableIntStateOf(defaultPlan.maxAdmins) }
    var maxSellers by rememberSaveable(actionType) { mutableIntStateOf(defaultPlan.maxSellers) }

    var verTitle by rememberSaveable(actionType) { mutableStateOf("Nueva versión de Kazita") }
    var verMsg by rememberSaveable(actionType) { mutableStateOf("Hay mejoras importantes disponibles. Actualizá desde el enlace.") }
    var verRecName by rememberSaveable(actionType) { mutableStateOf(BuildConfig.VERSION_NAME) }
    var verRecCode by rememberSaveable(actionType) { mutableStateOf(BuildConfig.VERSION_CODE.toString()) }
    var verMinName by rememberSaveable(actionType) { mutableStateOf("") }
    var verMinCode by rememberSaveable(actionType) { mutableStateOf("") }
    var verUrl by rememberSaveable(actionType) { mutableStateOf(publicBaseUrl) }
    var verLevelName by rememberSaveable(actionType) { mutableStateOf(AnnouncementLevel.RECOMENDADA.name) }
    val verLevel = AnnouncementLevel.fromRaw(verLevelName)

    val actionTitle = when (actionType) {
        BulkStoreActionType.RENEW -> stringResource(R.string.su_stores_bulk_renew)
        BulkStoreActionType.BLOCK -> if (blockMode) "Bloquear por pago" else "Desbloquear"
        BulkStoreActionType.UNBLOCK -> "Desbloquear"
        BulkStoreActionType.ARCHIVE -> if (archiveMode) "Archivar" else "Restaurar"
        BulkStoreActionType.CHANGE_PLAN -> stringResource(R.string.su_stores_bulk_plan)
        BulkStoreActionType.WHATSAPP -> stringResource(R.string.su_stores_bulk_whatsapp)
        BulkStoreActionType.SEND_VERSION_NOTICE -> stringResource(R.string.su_stores_bulk_version)
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.su_bulk_confirm_title),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        content = {
            Surface(
                color = CoralVibrant.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CoralVibrant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.su_bulk_confirm_count, actionTitle, selectedStores.size),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    modifier = Modifier
                        .padding(12.dp)
                        .testTag("su_bulk_confirm_count_text")
                )
            }
            Text(
                text = selectedStores.take(6).joinToString(", ") { it.name } +
                    if (selectedStores.size > 6) " y ${selectedStores.size - 6} más" else "",
                color = brand.textMuted,
                fontSize = 12.sp
            )

            when (actionType) {
                BulkStoreActionType.RENEW -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(15, 30, 60, 90, 180, 365).forEach { d ->
                            FilterChip(
                                selected = renewDays == d,
                                onClick = { renewDays = d },
                                label = { Text("+$d días", fontSize = 12.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Registrar pago en cada tienda",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Switch(
                            checked = recordPayment,
                            onCheckedChange = { recordPayment = it },
                            modifier = Modifier.testTag("su_bulk_renew_record_payment_switch")
                        )
                    }
                    if (recordPayment) {
                        OutlinedTextField(
                            value = paymentAmountText,
                            onValueChange = { paymentAmountText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                            label = { Text("Monto por tienda") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("su_bulk_renew_amount_input")
                        )
                        OutlinedTextField(
                            value = paymentNoteText,
                            onValueChange = { paymentNoteText = it },
                            label = { Text("Nota de pago (opcional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                BulkStoreActionType.BLOCK, BulkStoreActionType.UNBLOCK -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = blockMode,
                            onClick = { blockMode = true },
                            label = { Text("Bloquear por pago") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = !blockMode,
                            onClick = { blockMode = false },
                            label = { Text("Desbloquear") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    if (blockMode) {
                        OutlinedTextField(
                            value = blockMsgText,
                            onValueChange = { blockMsgText = it },
                            label = { Text("Mensaje para el dueño") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                BulkStoreActionType.ARCHIVE -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = archiveMode,
                            onClick = { archiveMode = true },
                            label = { Text("Archivar tiendas") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = !archiveMode,
                            onClick = { archiveMode = false },
                            label = { Text("Restaurar tiendas") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                BulkStoreActionType.CHANGE_PLAN -> {
                    if (plans.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            plans.forEach { plan ->
                                FilterChip(
                                    selected = maxOwners == plan.maxOwners && maxAdmins == plan.maxAdmins && maxSellers == plan.maxSellers,
                                    onClick = {
                                        maxOwners = plan.maxOwners
                                        maxAdmins = plan.maxAdmins
                                        maxSellers = plan.maxSellers
                                    },
                                    label = { Text("${plan.name} (${plan.maxOwners}/${plan.maxAdmins}/${plan.maxSellers})") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        QuotaStepperBox("Dueños", maxOwners, maxOwners, { if (maxOwners > 1) maxOwners-- }, { if (maxOwners < 20) maxOwners++ }, Modifier.weight(1f))
                        QuotaStepperBox("Admins", maxAdmins, maxAdmins, { if (maxAdmins > 0) maxAdmins-- }, { if (maxAdmins < 50) maxAdmins++ }, Modifier.weight(1f))
                        QuotaStepperBox("Vend.", maxSellers, maxSellers, { if (maxSellers > 0) maxSellers-- }, { if (maxSellers < 150) maxSellers++ }, Modifier.weight(1f))
                    }
                }

                BulkStoreActionType.SEND_VERSION_NOTICE -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AnnouncementLevel.entries.forEach { lv ->
                            FilterChip(
                                selected = verLevel == lv,
                                onClick = { verLevelName = lv.name },
                                label = { Text(lv.label, fontSize = 12.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = verTitle,
                        onValueChange = { verTitle = it },
                        label = { Text("Título") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = verMsg,
                        onValueChange = { verMsg = it },
                        label = { Text("Mensaje") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = verRecName,
                            onValueChange = { verRecName = it },
                            label = { Text("Ver. rec.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = verRecCode,
                            onValueChange = { verRecCode = it.filter(Char::isDigit) },
                            label = { Text("Code rec.") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                    if (verLevel == AnnouncementLevel.OBLIGATORIA) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = verMinName,
                                onValueChange = { verMinName = it },
                                label = { Text("Ver. mín.") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = verMinCode,
                                onValueChange = { verMinCode = it.filter(Char::isDigit) },
                                label = { Text("Code mín.") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = verUrl,
                        onValueChange = { verUrl = it },
                        label = { Text("Enlace de descarga") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                BulkStoreActionType.WHATSAPP -> Unit
            }
        },
        buttons = {
            TextButton(
                onClick = onDismiss,
                enabled = !inFlight,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = {
                    when (actionType) {
                        BulkStoreActionType.RENEW -> {
                            val amountVal = paymentAmountText.replace(',', '.').toDoubleOrNull() ?: 0.0
                            onConfirmRenew(renewDays, recordPayment, amountVal, paymentNoteText)
                        }
                        BulkStoreActionType.BLOCK, BulkStoreActionType.UNBLOCK -> {
                            onConfirmBlock(blockMode, blockMsgText)
                        }
                        BulkStoreActionType.ARCHIVE -> {
                            onConfirmArchive(archiveMode)
                        }
                        BulkStoreActionType.CHANGE_PLAN -> {
                            onConfirmPlan(maxOwners, maxAdmins, maxSellers)
                        }
                        BulkStoreActionType.SEND_VERSION_NOTICE -> {
                            onConfirmVersionNotice(
                                verTitle,
                                verMsg,
                                verRecName,
                                verRecCode.toIntOrNull() ?: 0,
                                verUrl,
                                verLevel,
                                verMinName,
                                verMinCode.toIntOrNull() ?: 0
                            )
                        }
                        BulkStoreActionType.WHATSAPP -> Unit
                    }
                },
                enabled = !inFlight,
                colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("su_bulk_confirm_button")
            ) {
                Text("Confirmar (${selectedStores.size})", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BulkWhatsappStepperDialog(
    stores: List<StoreSummary>,
    templates: SuperuserMessageTemplatesConfig,
    buildPreview: (StoreSummary, SuperuserMessageTemplateKey, String?) -> String,
    onOpenWhatsapp: (StoreSummary, SuperuserMessageTemplateKey, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var currentIndex by rememberSaveable(stores.map { it.id }) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, (stores.size - 1).coerceAtLeast(0))
    val currentStore = stores.getOrNull(safeIndex) ?: return
    var selectedKeyName by rememberSaveable { mutableStateOf(SuperuserMessageTemplateKey.PAYMENT_REMINDER.name) }
    val selectedKey = SuperuserMessageTemplateKey.entries.firstOrNull { it.name == selectedKeyName }
        ?: SuperuserMessageTemplateKey.PAYMENT_REMINDER
    var editedMessage by remember(currentStore.id, selectedKey) {
        mutableStateOf(buildPreview(currentStore, selectedKey, templates.textFor(selectedKey)))
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.su_bulk_whatsapp_step, safeIndex + 1, stores.size, currentStore.name),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("bulk_wa_step_title")
            )
        },
        modifier = Modifier.testTag("bulk_whatsapp_stepper_dialog"),
        content = {
            Text(
                text = "Dueño: ${sanitizeMemberDisplayName(currentStore.ownerName)} • ${currentStore.ownerEmail}",
                color = brand.textSecondary,
                fontSize = 12.sp
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SuperuserMessageTemplateKey.entries.forEach { key ->
                    FilterChip(
                        selected = selectedKey == key,
                        onClick = { selectedKeyName = key.name },
                        label = { Text(key.label, fontSize = 11.5.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = editedMessage,
                onValueChange = { editedMessage = it },
                label = { Text("Mensaje para enviar") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bulk_wa_message_input")
            )
            Button(
                onClick = { onOpenWhatsapp(currentStore, selectedKey, editedMessage) },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("bulk_wa_open_button")
            ) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.su_bulk_whatsapp_send), color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cerrar", color = brand.textMuted)
            }
            Button(
                onClick = {
                    if (safeIndex + 1 < stores.size) {
                        currentIndex = safeIndex + 1
                    } else {
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("bulk_wa_next_button")
            ) {
                Text(
                    text = if (safeIndex + 1 < stores.size) stringResource(R.string.su_bulk_whatsapp_next) else "Finalizar",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun BulkActionResultDialog(
    result: BulkStoreActionResultSummary,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    KazitaFormDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("bulk_result_dialog"),
        title = {
            Text(
                text = stringResource(R.string.su_bulk_result_title),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        buttons = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Entendido", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Text(
            text = "${result.actionLabel}: ${result.succeededCount} aplicadas correctamente.",
            color = brand.positiveGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp
        )
        if (result.failures.isNotEmpty()) {
            Text(
                text = "${result.failedCount} fallaron:",
                color = brand.errorRed,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            result.failures.forEach { fail ->
                Surface(
                    color = brand.errorRed.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(fail.storeName, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Text(fail.errorMessage, color = brand.errorRed, fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoreHealthAndNotesDialog(
    store: StoreSummary,
    stats: StoreStatsSummary?,
    note: SuperuserStoreNote,
    latestVersionCode: Int,
    isRefreshing: Boolean,
    showAmounts: Boolean,
    isCloudSession: Boolean,
    templates: SuperuserMessageTemplatesConfig,
    publicBaseUrl: String,
    onToggleShowAmounts: (Boolean) -> Unit,
    onRefreshStats: () -> Unit,
    onSaveNote: (SuperuserStoreNote) -> Unit,
    onSendWhatsappTemplate: (SuperuserMessageTemplateKey) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    LaunchedEffect(store.id) {
        if (isCloudSession && stats == null) {
            onRefreshStats()
        }
    }

    val trafficLight = evaluateStoreHealthTrafficLight(store, stats)
    val trafficColor = when (trafficLight) {
        StoreHealthTrafficLight.GREEN -> brand.positiveGreen
        StoreHealthTrafficLight.AMBER -> brand.warningAmber
        StoreHealthTrafficLight.RED -> brand.errorRed
    }

    var notesText by remember(store.id, note.updatedAtMs) { mutableStateOf(note.notes) }
    var contactName by remember(store.id, note.updatedAtMs) { mutableStateOf(note.contactName) }
    var contactPhone by remember(store.id, note.updatedAtMs) { mutableStateOf(note.contactPhone) }
    var contactEmail by remember(store.id, note.updatedAtMs) { mutableStateOf(note.contactEmail) }
    var tagsText by remember(store.id, note.updatedAtMs) { mutableStateOf(note.tags.joinToString(", ")) }
    var nextContactAtMs by remember(store.id, note.updatedAtMs) { mutableStateOf(note.nextContactAtMs) }
    var nextContactNote by remember(store.id, note.updatedAtMs) { mutableStateOf(note.nextContactNote) }
    var selectedWaKeyName by remember(store.id) { mutableStateOf(SuperuserMessageTemplateKey.PAYMENT_REMINDER.name) }
    val selectedWaKey = SuperuserMessageTemplateKey.entries.firstOrNull { it.name == selectedWaKeyName }
        ?: SuperuserMessageTemplateKey.PAYMENT_REMINDER

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = store.name,
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.su_health_sheet_title),
                    color = brand.textMuted,
                    fontSize = 12.sp
                )
            }
        },
        modifier = Modifier.testTag("store_health_notes_dialog"),
        content = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = trafficColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("health_traffic_light_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(trafficColor)
                        )
                        Text(
                            text = "Semáforo: ${trafficLight.label}",
                            color = trafficColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
                OutlinedButton(
                    onClick = onRefreshStats,
                    enabled = !isRefreshing,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("health_refresh_button")
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.su_health_refresh_btn), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Surface(
                color = brand.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (stats == null) {
                        Text(
                            text = stringResource(R.string.su_health_no_stats),
                            color = brand.textMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.testTag("health_no_stats_text")
                        )
                    } else {
                        val (sales7dCount, sales7dAmount) = stats.salesLast7Days()
                        val active7d = stats.activeMembersLast7DaysCount()
                        val (upToDateCount, totalKnown) = stats.versionAdoptionCounts(latestVersionCode)

                        Text(
                            text = stringResource(R.string.su_health_sales_7d, sales7dCount),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            modifier = Modifier.testTag("health_sales_7d_count")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.su_health_show_amounts),
                                color = brand.textSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Switch(
                                checked = showAmounts,
                                onCheckedChange = onToggleShowAmounts,
                                modifier = Modifier.testTag("health_show_amounts_switch")
                            )
                        }
                        if (showAmounts) {
                            Text(
                                text = "Monto ventas (7 días): ${formatCurrency(sales7dAmount)}",
                                color = brand.positiveGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                modifier = Modifier.testTag("health_sales_7d_amount")
                            )
                        }
                        Text(
                            text = stringResource(R.string.su_health_active_members_7d, active7d),
                            color = brand.textSecondary,
                            fontSize = 12.5.sp,
                            modifier = Modifier.testTag("health_active_members_7d")
                        )
                        Text(
                            text = stringResource(R.string.su_health_version_adoption, upToDateCount, totalKnown),
                            color = if (totalKnown > 0 && upToDateCount < totalKnown) brand.warningAmber else brand.positiveGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            modifier = Modifier.testTag("health_version_adoption_text")
                        )
                        if (stats.effectiveActivityMs() > 0L) {
                            Text(
                                text = "Última actividad: ${formatDateTimeShort(stats.effectiveActivityMs())}",
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                        }
                        if (stats.members.isNotEmpty()) {
                            HorizontalDivider(color = brand.border.copy(alpha = 0.6f))
                            Text(
                                text = "Versiones por miembro:",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            stats.members.entries.sortedByDescending { it.value.seen }.forEach { (key, tel) ->
                                val isLatest = tel.v >= latestVersionCode && tel.v > 0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = key.take(18),
                                        color = brand.textSecondary,
                                        fontSize = 11.5.sp
                                    )
                                    Text(
                                        text = "v${tel.vn.ifBlank { "-" }} (${tel.v}) · ${if (isLatest) "Al día" else "Vieja"}",
                                        color = if (isLatest) brand.positiveGreen else brand.warningAmber,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = brand.border)

            Text(
                text = stringResource(R.string.su_notes_section_title),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            OutlinedTextField(
                value = contactName,
                onValueChange = { contactName = it },
                label = { Text("Nombre de contacto") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("store_note_contact_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("Teléfono WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("store_note_contact_phone_input")
                )
                OutlinedTextField(
                    value = contactEmail,
                    onValueChange = { contactEmail = it },
                    label = { Text("Correo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("store_note_contact_email_input")
                )
            }
            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                label = { Text("Etiquetas (separadas por coma)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("store_note_tags_input")
            )
            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                label = { Text("Notas internas de seguimiento") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("store_note_text_input")
            )

            Text(
                text = "Próximo contacto: ${if (nextContactAtMs > 0L) formatShortDate(nextContactAtMs) else "Sin agendar"}",
                color = brand.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = nextContactAtMs == 0L,
                    onClick = { nextContactAtMs = 0L },
                    label = { Text("Sin fecha", fontSize = 11.sp) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                listOf(3, 7, 15, 30).forEach { d ->
                    FilterChip(
                        selected = false,
                        onClick = { nextContactAtMs = System.currentTimeMillis() + d.toLong() * 86_400_000L },
                        label = { Text("En $d días", fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = nextContactNote,
                onValueChange = { nextContactNote = it },
                label = { Text("Motivo del próximo contacto (opcional)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("store_note_next_contact_input")
            )
            Button(
                onClick = {
                    val parsedTags = tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onSaveNote(
                        note.copy(
                            storeId = store.id,
                            notes = notesText,
                            contactName = contactName,
                            contactPhone = contactPhone,
                            contactEmail = contactEmail,
                            nextContactAtMs = nextContactAtMs,
                            nextContactNote = nextContactNote,
                            tags = parsedTags
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("store_note_save_button")
            ) {
                Text(stringResource(R.string.su_notes_save_btn), color = Color.White, fontWeight = FontWeight.Bold)
            }

            HorizontalDivider(color = brand.border)

            Text(
                text = "Enviar mensaje rápido por WhatsApp:",
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SuperuserMessageTemplateKey.entries.forEach { key ->
                    FilterChip(
                        selected = selectedWaKey == key,
                        onClick = { selectedWaKeyName = key.name },
                        label = { Text(key.label, fontSize = 11.5.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            val liveMsg = remember(store, selectedWaKey, templates, contactName, publicBaseUrl) {
                val rawOwner = contactName.ifBlank { store.ownerName.ifBlank { store.ownerEmail.substringBefore("@") } }
                renderSuperuserMessageTemplate(
                    templateText = templates.textFor(selectedWaKey),
                    dueno = rawOwner.substringBefore(" "),
                    tienda = store.name,
                    fecha = if (store.expiresAtMs > 0L) formatShortDate(store.expiresAtMs) else "pronto",
                    monto = if (store.lastPaymentAmount > 0.0) formatCurrency(store.lastPaymentAmount) else "a confirmar",
                    enlace = publicBaseUrl,
                    codigo = store.effectiveStoreCode()
                )
            }
            Text(
                text = liveMsg,
                color = brand.textSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
            OutlinedButton(
                onClick = { onSendWhatsappTemplate(selectedWaKey) },
                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("store_health_send_whatsapp_button")
            ) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Enviar por WhatsApp", color = WhatsAppGreen, fontWeight = FontWeight.Bold)
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cerrar", color = brand.textMuted)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuidedCreateStoreWizardDialog(
    plans: List<StorePlanTemplate>,
    publicBaseUrl: String,
    messageTemplates: SuperuserMessageTemplatesConfig,
    onCheckCode: suspend (String) -> Pair<Boolean, String>,
    onCheckEmail: suspend (String) -> Triple<Boolean, AccessSolicitud?, String>,
    onCreateStore: suspend (
        name: String,
        code: String,
        ownerName: String,
        ownerEmail: String,
        phone: String,
        maxOwners: Int,
        maxAdmins: Int,
        maxSellers: Int,
        durationDays: Int
    ) -> KazitaViewModel.GuidedStoreWizardResult,
    onSendWhatsappUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val scope = rememberCoroutineScope()
    var step by rememberSaveable { mutableIntStateOf(1) }
    var storeName by rememberSaveable { mutableStateOf("") }
    var storeCode by rememberSaveable { mutableStateOf("") }
    var codeStatusMsg by rememberSaveable { mutableStateOf("") }
    var codeCheckOk by rememberSaveable { mutableStateOf<Boolean?>(null) }

    var ownerName by rememberSaveable { mutableStateOf("") }
    var ownerEmail by rememberSaveable { mutableStateOf("") }
    var ownerPhone by rememberSaveable { mutableStateOf("") }
    var emailErrorMsg by rememberSaveable { mutableStateOf("") }
    var matchingSolicitud by remember { mutableStateOf<AccessSolicitud?>(null) }

    val initialPlan = plans.firstOrNull() ?: StorePlanTemplate("basico", "Básico", 1, 1, 3, 30)
    var selectedPlanId by rememberSaveable { mutableStateOf(initialPlan.id) }
    var maxOwners by rememberSaveable { mutableIntStateOf(initialPlan.maxOwners) }
    var maxAdmins by rememberSaveable { mutableIntStateOf(initialPlan.maxAdmins) }
    var maxSellers by rememberSaveable { mutableIntStateOf(initialPlan.maxSellers) }
    var usageDays by rememberSaveable { mutableIntStateOf(initialPlan.durationDays) }

    var isBusy by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var createdResult by remember { mutableStateOf<KazitaViewModel.GuidedStoreWizardResult?>(null) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (createdResult != null) stringResource(R.string.su_wizard_done_title)
                    else stringResource(R.string.su_wizard_title),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (createdResult == null) {
                    Text(
                        text = stringResource(R.string.su_wizard_step_label, step),
                        color = brand.primaryContent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("wizard_step_indicator")
                    )
                }
            }
        },
        modifier = Modifier.testTag("guided_create_store_dialog"),
        content = {
            val done = createdResult
            if (done != null && done.store != null) {
                val st = done.store
                Surface(
                    color = brand.positiveGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, brand.positiveGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${st.name} (${st.effectiveStoreCode()})",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Dueño: ${st.ownerName} • ${st.ownerEmail}",
                            color = brand.textSecondary,
                            fontSize = 12.5.sp
                        )
                        if (done.solicitudAutoApproved) {
                            Text(
                                text = "La solicitud pendiente del dueño quedó aprobada automáticamente.",
                                color = brand.positiveGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                        if (!done.warningMessage.isNullOrBlank()) {
                            Text(
                                text = done.warningMessage,
                                color = brand.warningAmber,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        val msg = renderSuperuserMessageTemplate(
                            templateText = messageTemplates.textFor(SuperuserMessageTemplateKey.WELCOME),
                            dueno = st.ownerName.substringBefore(" "),
                            tienda = st.name,
                            fecha = formatShortDate(st.expiresAtMs),
                            monto = "",
                            enlace = publicBaseUrl,
                            codigo = st.effectiveStoreCode()
                        )
                        onSendWhatsappUrl(buildWhatsappUrlForMessage(done.whatsappPhone, msg))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("wizard_send_welcome_wa_button")
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.su_wizard_send_welcome_wa), color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                when (step) {
                    1 -> {
                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it },
                            label = { Text("Nombre de la tienda") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_store_name_input")
                        )
                        OutlinedTextField(
                            value = storeCode,
                            onValueChange = {
                                storeCode = it.uppercase()
                                codeCheckOk = null
                                codeStatusMsg = ""
                            },
                            label = { Text("Código de tienda (ej. KAZ123, o vacío = automático)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_store_code_input")
                        )
                        val codeAvailableLabel = stringResource(R.string.su_wizard_code_available)
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isBusy = true
                                    val (ok, info) = onCheckCode(storeCode)
                                    codeCheckOk = ok
                                    codeStatusMsg = if (ok) {
                                        storeCode = info
                                        "$codeAvailableLabel: $info"
                                    } else {
                                        info
                                    }
                                    isBusy = false
                                }
                            },
                            enabled = storeCode.trim().isNotBlank() && !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("wizard_check_code_button")
                        ) {
                            Text(stringResource(R.string.su_wizard_check_code), fontWeight = FontWeight.Bold)
                        }
                        if (codeStatusMsg.isNotBlank()) {
                            Text(
                                text = codeStatusMsg,
                                color = if (codeCheckOk == true) brand.positiveGreen else brand.errorRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("wizard_code_status_text")
                            )
                        }
                    }

                    2 -> {
                        OutlinedTextField(
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            label = { Text("Nombre del dueño") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_owner_name_input")
                        )
                        OutlinedTextField(
                            value = ownerEmail,
                            onValueChange = {
                                ownerEmail = it
                                emailErrorMsg = ""
                                matchingSolicitud = null
                            },
                            label = { Text("Correo Google del dueño") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_owner_email_input")
                        )
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isBusy = true
                                    val (ok, sol, err) = onCheckEmail(ownerEmail)
                                    matchingSolicitud = sol
                                    emailErrorMsg = if (ok) "" else err
                                    if (ok && ownerName.isBlank() && sol != null && sol.nombre.isNotBlank()) {
                                        ownerName = sol.nombre
                                    }
                                    isBusy = false
                                }
                            },
                            enabled = ownerEmail.contains("@") && !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("wizard_check_email_button")
                        ) {
                            Text("Verificar correo y solicitudes", fontWeight = FontWeight.Bold)
                        }
                        if (emailErrorMsg.isNotBlank()) {
                            Text(
                                text = emailErrorMsg,
                                color = brand.errorRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("wizard_email_error_text")
                            )
                        }
                        matchingSolicitud?.let { sol ->
                            Surface(
                                color = brand.positiveGreen.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, brand.positiveGreen.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_matching_solicitud_banner")
                            ) {
                                Text(
                                    text = "${stringResource(R.string.su_wizard_matching_solicitud)} (${sol.correo})",
                                    color = brand.textPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = ownerPhone,
                            onValueChange = { ownerPhone = it },
                            label = { Text("WhatsApp del dueño (ej. +54911..., opcional)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_owner_phone_input")
                        )
                    }

                    3 -> {
                        if (plans.isNotEmpty()) {
                            Text("Elegí un plan base:", color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                plans.forEach { plan ->
                                    FilterChip(
                                        selected = selectedPlanId == plan.id,
                                        onClick = {
                                            selectedPlanId = plan.id
                                            maxOwners = plan.maxOwners
                                            maxAdmins = plan.maxAdmins
                                            maxSellers = plan.maxSellers
                                            usageDays = plan.durationDays
                                        },
                                        label = { Text("${plan.name} (${plan.durationDays}d)", fontSize = 12.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("wizard_plan_${plan.id}")
                                    )
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuotaStepperBox("Dueños", maxOwners, maxOwners, { if (maxOwners > 1) maxOwners-- }, { if (maxOwners < 20) maxOwners++ }, Modifier.weight(1f))
                            QuotaStepperBox("Admins", maxAdmins, maxAdmins, { if (maxAdmins > 0) maxAdmins-- }, { if (maxAdmins < 50) maxAdmins++ }, Modifier.weight(1f))
                            QuotaStepperBox("Vend.", maxSellers, maxSellers, { if (maxSellers > 0) maxSellers-- }, { if (maxSellers < 150) maxSellers++ }, Modifier.weight(1f))
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(15, 30, 60, 90, 180, 365).forEach { d ->
                                FilterChip(
                                    selected = usageDays == d,
                                    onClick = { usageDays = d },
                                    label = { Text("$d d", fontSize = 12.sp) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    else -> {
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Tienda: ${storeName.trim()}", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Código: ${storeCode.ifBlank { "Se generará automático" }}", color = brand.textSecondary, fontSize = 12.5.sp)
                                Text("Dueño: ${ownerName.ifBlank { ownerEmail.substringBefore("@") }} ($ownerEmail)", color = brand.textSecondary, fontSize = 12.5.sp)
                                if (ownerPhone.isNotBlank()) {
                                    Text("WhatsApp: $ownerPhone", color = brand.textSecondary, fontSize = 12.5.sp)
                                }
                                Text("Cupos: $maxOwners dueños · $maxAdmins admins · $maxSellers vendedores", color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                                Text("Vigencia inicial: $usageDays días", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
                if (!submitError.isNullOrBlank()) {
                    Text(
                        text = submitError.orEmpty(),
                        color = brand.errorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        buttons = {
            if (createdResult != null) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cerrar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                if (step > 1) {
                    TextButton(
                        onClick = { step--; submitError = null },
                        enabled = !isBusy,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.su_wizard_back), color = brand.textMuted)
                    }
                } else {
                    TextButton(onClick = onDismiss, enabled = !isBusy, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Cancelar", color = brand.textMuted)
                    }
                }

                if (step < 4) {
                    Button(
                        onClick = {
                            submitError = null
                            if (step == 2) {
                                scope.launch {
                                    isBusy = true
                                    val (ok, sol, err) = onCheckEmail(ownerEmail)
                                    matchingSolicitud = sol
                                    emailErrorMsg = if (ok) "" else err
                                    if (ok) {
                                        if (ownerName.isBlank() && sol != null && sol.nombre.isNotBlank()) {
                                            ownerName = sol.nombre
                                        }
                                        step = 3
                                    }
                                    isBusy = false
                                }
                            } else {
                                step++
                            }
                        },
                        enabled = !isBusy && when (step) {
                            1 -> storeName.trim().length >= 2
                            2 -> ownerEmail.trim().contains("@")
                            else -> true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("wizard_next_button")
                    ) {
                        Text(stringResource(R.string.su_wizard_next), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            scope.launch {
                                isBusy = true
                                submitError = null
                                val res = onCreateStore(
                                    storeName,
                                    storeCode,
                                    ownerName,
                                    ownerEmail,
                                    ownerPhone,
                                    maxOwners,
                                    maxAdmins,
                                    maxSellers,
                                    usageDays
                                )
                                if (res.errorMessage != null) {
                                    submitError = res.errorMessage
                                } else {
                                    createdResult = res
                                }
                                isBusy = false
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("wizard_confirm_create_button")
                    ) {
                        Text(stringResource(R.string.su_wizard_create_btn), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    )
}

@Composable
private fun EditablePlansDialog(
    initialPlans: List<StorePlanTemplate>,
    onDismiss: () -> Unit,
    onSave: (List<StorePlanTemplate>) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var editablePlans by remember(initialPlans) { mutableStateOf(initialPlans) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.su_plans_dialog_title), color = brand.textPrimary, fontWeight = FontWeight.Bold)
        },
        modifier = Modifier.testTag("editable_plans_dialog"),
        content = {
            editablePlans.forEachIndexed { idx, plan ->
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = plan.name,
                                onValueChange = { nextName ->
                                    editablePlans = editablePlans.mapIndexed { i, p ->
                                        if (i == idx) p.copy(name = nextName) else p
                                    }
                                },
                                label = { Text("Nombre del plan") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("plan_name_input_$idx")
                            )
                            if (editablePlans.size > 1) {
                                IconButton(
                                    onClick = { editablePlans = editablePlans.filterIndexed { i, _ -> i != idx } },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar plan", tint = brand.errorRed)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuotaStepperBox(
                                title = "Dueños",
                                current = plan.maxOwners,
                                max = plan.maxOwners,
                                onMinus = {
                                    if (plan.maxOwners > 1) {
                                        editablePlans = editablePlans.mapIndexed { i, p ->
                                            if (i == idx) p.copy(maxOwners = p.maxOwners - 1) else p
                                        }
                                    }
                                },
                                onPlus = {
                                    if (plan.maxOwners < 20) {
                                        editablePlans = editablePlans.mapIndexed { i, p ->
                                            if (i == idx) p.copy(maxOwners = p.maxOwners + 1) else p
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            QuotaStepperBox(
                                title = "Admins",
                                current = plan.maxAdmins,
                                max = plan.maxAdmins,
                                onMinus = {
                                    if (plan.maxAdmins > 0) {
                                        editablePlans = editablePlans.mapIndexed { i, p ->
                                            if (i == idx) p.copy(maxAdmins = p.maxAdmins - 1) else p
                                        }
                                    }
                                },
                                onPlus = {
                                    if (plan.maxAdmins < 50) {
                                        editablePlans = editablePlans.mapIndexed { i, p ->
                                            if (i == idx) p.copy(maxAdmins = p.maxAdmins + 1) else p
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            QuotaStepperBox(
                                title = "Vend.",
                                current = plan.maxSellers,
                                max = plan.maxSellers,
                                onMinus = {
                                    if (plan.maxSellers > 0) {
                                        editablePlans = editablePlans.mapIndexed { i, p ->
                                            if (i == idx) p.copy(maxSellers = p.maxSellers - 1) else p
                                        }
                                    }
                                },
                                onPlus = {
                                    if (plan.maxSellers < 150) {
                                        editablePlans = editablePlans.mapIndexed { i, p ->
                                            if (i == idx) p.copy(maxSellers = p.maxSellers + 1) else p
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = plan.durationDays.toString(),
                            onValueChange = { raw ->
                                val parsed = raw.filter(Char::isDigit).toIntOrNull() ?: 30
                                editablePlans = editablePlans.mapIndexed { i, p ->
                                    if (i == idx) p.copy(durationDays = parsed.coerceIn(1, 3650)) else p
                                }
                            },
                            label = { Text("Días de duración") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            if (editablePlans.size < 8) {
                OutlinedButton(
                    onClick = {
                        val nextIdx = editablePlans.size + 1
                        editablePlans = editablePlans + StorePlanTemplate(
                            id = "plan_$nextIdx",
                            name = "Plan $nextIdx",
                            maxOwners = 1,
                            maxAdmins = 1,
                            maxSellers = 5,
                            durationDays = 30
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Agregar otro plan", fontWeight = FontWeight.Bold)
                }
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = { onSave(editablePlans) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_plans_button")
            ) {
                Text(stringResource(R.string.su_plans_save), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditableMessageTemplatesDialog(
    initialConfig: SuperuserMessageTemplatesConfig,
    sampleStore: StoreSummary?,
    publicBaseUrl: String,
    paymentInfo: PaymentInfoConfig = PaymentInfoConfig(),
    onResetDefault: () -> Unit,
    onSave: (SuperuserMessageTemplatesConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var draftConfig by remember(initialConfig) { mutableStateOf(initialConfig) }
    var selectedKeyName by rememberSaveable { mutableStateOf(SuperuserMessageTemplateKey.WELCOME.name) }
    val selectedKey = SuperuserMessageTemplateKey.entries.firstOrNull { it.name == selectedKeyName }
        ?: SuperuserMessageTemplateKey.WELCOME

    val currentTemplateText = draftConfig.textFor(selectedKey)
    val previewText = remember(currentTemplateText, sampleStore, publicBaseUrl, paymentInfo) {
        renderSuperuserMessageTemplate(
            templateText = currentTemplateText,
            dueno = sampleStore?.ownerName?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Sofía",
            tienda = sampleStore?.name ?: "Kazita Moda",
            fecha = sampleStore?.expiresAtMs?.takeIf { it > 0L }?.let { formatShortDate(it) } ?: "25/04/2026",
            monto = sampleStore?.lastPaymentAmount?.takeIf { it > 0.0 }?.let { formatCurrency(it) } ?: "$ 15.000",
            enlace = publicBaseUrl,
            codigo = sampleStore?.effectiveStoreCode()?.ifBlank { "KAZ123" } ?: "KAZ123",
            alias = paymentInfo.alias.ifBlank { "mi.alias.kazita" },
            cbu = paymentInfo.cbuCvu.ifBlank { "0000003100000000000000" },
            titular = paymentInfo.holderName.ifBlank { "Titular" },
            linkpago = paymentInfo.paymentLink
        )
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.su_templates_dialog_title), color = brand.textPrimary, fontWeight = FontWeight.Bold)
        },
        modifier = Modifier.testTag("editable_templates_dialog"),
        content = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SuperuserMessageTemplateKey.entries.forEach { key ->
                    FilterChip(
                        selected = selectedKey == key,
                        onClick = { selectedKeyName = key.name },
                        label = { Text(key.label, fontSize = 11.5.sp) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("template_key_chip_${key.fieldKey}")
                    )
                }
            }
            Text(
                text = "Tocá una variable para insertarla:",
                color = brand.textSecondary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "{dueno}", "{tienda}", "{fecha}", "{monto}",
                    "{enlace}", "{codigo}", "{alias}", "{cbu}", "{titular}", "{linkpago}"
                ).forEach { token ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            val sep = if (currentTemplateText.isEmpty() || currentTemplateText.endsWith(" ")) "" else " "
                            draftConfig = draftConfig.withUpdated(selectedKey, currentTemplateText + sep + token)
                        },
                        label = { Text(token, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = currentTemplateText,
                onValueChange = { draftConfig = draftConfig.withUpdated(selectedKey, it) },
                label = { Text("Texto de la plantilla (${selectedKey.label})") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("template_editor_input")
            )
            Surface(
                color = brand.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.su_templates_preview_label),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = previewText,
                        color = brand.textPrimary,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.testTag("template_live_preview")
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    draftConfig = SuperuserMessageTemplatesConfig.defaults()
                    onResetDefault()
                },
                border = BorderStroke(1.dp, CoralVibrant.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("templates_reset_button")
            ) {
                Text(stringResource(R.string.su_templates_reset_default), color = CoralVibrant, fontWeight = FontWeight.Bold)
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = { onSave(draftConfig) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("templates_save_button")
            ) {
                Text("Guardar plantillas", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreatedReceiptShareDialog(
    store: StoreSummary,
    payment: StorePayment,
    issuerConfig: IssuerConfig,
    onShareWhatsapp: () -> Unit,
    onSharePdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val previewText = remember(store, payment, issuerConfig) {
        buildStorePaymentReceiptWhatsappText(
            payment = payment,
            storeNameFallback = store.name,
            ownerNameFallback = store.ownerName,
            issuerNameFallback = issuerConfig.name,
            issuerContactFallback = issuerConfig.contact
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.payment_receipt_created_title),
                color = brand.textPrimary,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.payment_receipt_created_subtitle),
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = previewText,
                        color = brand.textPrimary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Text(
                    text = PAYMENT_RECEIPT_FOOTER_LEGAL,
                    color = brand.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        confirmButton = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onShareWhatsapp,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("created_receipt_share_wa")
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.payment_receipt_share_whatsapp), color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onSharePdf,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("created_receipt_share_pdf")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.payment_receipt_share_pdf), fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cerrar", color = brand.textMuted)
            }
        }
    )
}

@Composable
private fun IssuerConfigDialog(
    initialConfig: IssuerConfig,
    onSave: (name: String, contact: String) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var name by remember(initialConfig) { mutableStateOf(initialConfig.name) }
    var contact by remember(initialConfig) { mutableStateOf(initialConfig.contact) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.su_issuer_dialog_title), color = brand.textPrimary, fontWeight = FontWeight.Bold)
        },
        modifier = Modifier.testTag("issuer_config_dialog"),
        content = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 120) name = it },
                label = { Text(stringResource(R.string.su_issuer_name_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("issuer_name_input")
            )
            OutlinedTextField(
                value = contact,
                onValueChange = { if (it.length <= 200) contact = it },
                label = { Text(stringResource(R.string.su_issuer_contact_label)) },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("issuer_contact_input")
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = { onSave(name, contact) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("issuer_save_button")
            ) {
                Text(stringResource(R.string.su_issuer_save), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun PaymentInfoConfigDialog(
    initialConfig: PaymentInfoConfig,
    onSave: (PaymentInfoConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    var alias by remember(initialConfig) { mutableStateOf(initialConfig.alias) }
    var cbuCvu by remember(initialConfig) { mutableStateOf(initialConfig.cbuCvu) }
    var holderName by remember(initialConfig) { mutableStateOf(initialConfig.holderName) }
    var bankName by remember(initialConfig) { mutableStateOf(initialConfig.bankName) }
    var paymentLink by remember(initialConfig) { mutableStateOf(initialConfig.paymentLink) }
    var showOnBlocked by remember(initialConfig) { mutableStateOf(initialConfig.showOnBlockedScreen) }
    var validationError by remember { mutableStateOf<String?>(null) }

    fun copyField(label: String, value: String) {
        if (value.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(context, context.getString(R.string.su_payment_info_copied, label), Toast.LENGTH_SHORT).show()
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.su_payment_info_dialog_title), color = brand.textPrimary, fontWeight = FontWeight.Bold)
        },
        modifier = Modifier.testTag("payment_info_dialog"),
        content = {
            @Composable
            fun CopyableField(
                label: String,
                value: String,
                onValueChange: (String) -> Unit,
                maxLen: Int,
                tag: String,
                keyboardType: KeyboardType = KeyboardType.Text
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { if (it.length <= maxLen) { onValueChange(it); validationError = null } },
                    label = { Text(label) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    trailingIcon = {
                        IconButton(
                            onClick = { copyField(label, value) },
                            enabled = value.isNotBlank(),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar $label",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(tag)
                )
            }

            CopyableField(
                label = stringResource(R.string.su_payment_info_alias_label),
                value = alias,
                onValueChange = { alias = it },
                maxLen = 120,
                tag = "payment_info_alias_input"
            )
            CopyableField(
                label = stringResource(R.string.su_payment_info_cbu_label),
                value = cbuCvu,
                onValueChange = { cbuCvu = it },
                maxLen = 60,
                tag = "payment_info_cbu_input",
                keyboardType = KeyboardType.Number
            )
            CopyableField(
                label = stringResource(R.string.su_payment_info_holder_label),
                value = holderName,
                onValueChange = { holderName = it },
                maxLen = 120,
                tag = "payment_info_holder_input"
            )
            CopyableField(
                label = stringResource(R.string.su_payment_info_bank_label),
                value = bankName,
                onValueChange = { bankName = it },
                maxLen = 120,
                tag = "payment_info_bank_input"
            )
            CopyableField(
                label = stringResource(R.string.su_payment_info_link_label),
                value = paymentLink,
                onValueChange = { paymentLink = it },
                maxLen = 500,
                tag = "payment_info_link_input",
                keyboardType = KeyboardType.Uri
            )
            Surface(
                color = StockAmber.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = MERCADOPAGO_FIXED_LINK_NOTICE,
                    color = StockAmberTextLight,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showOnBlocked = !showOnBlocked }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.su_payment_info_show_blocked_toggle),
                    color = brand.textPrimary,
                    fontSize = 12.5.sp,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Switch(
                    checked = showOnBlocked,
                    onCheckedChange = { showOnBlocked = it },
                    modifier = Modifier.testTag("payment_info_show_blocked_switch")
                )
            }
            validationError?.let { err ->
                Text(text = err, color = brand.errorRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = {
                    val trimmedLink = paymentLink.trim()
                    if (trimmedLink.isNotBlank() && !trimmedLink.startsWith("https://")) {
                        validationError = "El enlace de Mercado Pago debe empezar con https://"
                        return@Button
                    }
                    onSave(
                        PaymentInfoConfig(
                            alias = alias.trim(),
                            cbuCvu = cbuCvu.trim(),
                            holderName = holderName.trim(),
                            bankName = bankName.trim(),
                            paymentLink = trimmedLink,
                            showOnBlockedScreen = showOnBlocked
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("payment_info_save_button")
            ) {
                Text(stringResource(R.string.su_payment_info_save), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun TermsEditorDialog(
    initialConfig: TermsConfig,
    publishedVersion: Int,
    publicTermsUrl: String,
    onPublish: (title: String, body: String) -> Unit,
    onOpenWeb: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var title by remember(initialConfig) { mutableStateOf(initialConfig.title) }
    var body by remember(initialConfig) { mutableStateOf(initialConfig.body) }
    var previewMode by remember { mutableStateOf(false) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.su_terms_dialog_title),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (publishedVersion > 0) {
                    Surface(
                        color = brand.primary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.terms_version_badge, publishedVersion),
                            color = brand.primaryContent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        },
        modifier = Modifier.testTag("terms_editor_dialog"),
        content = {
            Surface(
                color = StockAmber.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.su_terms_base_notice),
                    color = StockAmberTextLight,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !previewMode,
                    onClick = { previewMode = false },
                    label = { Text(stringResource(R.string.su_terms_edit_tab)) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = previewMode,
                    onClick = { previewMode = true },
                    label = { Text(stringResource(R.string.su_terms_preview_tab)) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = { onOpenWeb(publicTermsUrl) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Web", fontSize = 12.sp)
                }
            }
            if (!previewMode) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 160) title = it },
                    label = { Text(stringResource(R.string.su_terms_title_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("terms_title_input")
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { if (it.length <= 20000) body = it },
                    label = { Text(stringResource(R.string.su_terms_body_label)) },
                    minLines = 8,
                    maxLines = 16,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("terms_body_input")
                )
            } else {
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title.ifBlank { TermsConfig.DEFAULT_TITLE },
                            color = brand.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = body,
                            color = brand.textPrimary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = { onPublish(title, body) },
                enabled = body.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("terms_publish_button")
            ) {
                Text(stringResource(R.string.su_terms_publish_button), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}






