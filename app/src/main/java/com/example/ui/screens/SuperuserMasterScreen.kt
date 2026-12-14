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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.SolicitudActionRetryState
import com.example.data.model.SolicitudStatus
import com.example.data.model.StoreDeletionState
import com.example.data.model.StoreMember
import com.example.data.model.StorePayment
import com.example.data.model.StoreSummary
import com.example.data.model.WhatsNewVersion
import com.example.data.model.WhatsappNormalizationResult
import com.example.data.model.buildDefaultAnnouncementMessageFromWhatsNew
import com.example.data.model.calculateRenewalExpiresAtMs
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.formatShortDate
import com.example.data.model.hasValidWhatsappNumber
import com.example.data.model.normalizeAndValidateWhatsappPhone
import com.example.data.model.normalizeGoogleEmail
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
import java.text.SimpleDateFormat
import java.util.Locale

private enum class SuperuserTab(val label: String) {
    STORES("Tiendas"),
    SOLICITUDES("Solicitudes"),
    INBOX("Avisos"),
    UPDATES("App / Versión"),
    AUDIT("Auditoría")
}

private enum class SuperuserStoreFilter(val label: String, val tagKey: String) {
    ALL("Todas", "all"),
    ACTIVE("Activas", "active"),
    EXPIRING("Vencen pronto", "expiring"),
    BLOCKED("Bloqueadas", "blocked"),
    ARCHIVED("Archivadas", "archived")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuperuserMasterScreen(viewModel: KazitaViewModel) {
    val context = LocalContext.current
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
    val solicitudRetryState by viewModel.solicitudRetryState.collectAsState()
    val solicitudStepInFlight by viewModel.solicitudStepInFlight.collectAsState()
    val whatsNewVersions by viewModel.whatsNewVersions.collectAsState()

    var selectedTab by rememberSaveable { mutableStateOf(SuperuserTab.STORES) }
    var storeFilter by rememberSaveable { mutableStateOf(SuperuserStoreFilter.ALL) }
    var solicitudFilter by rememberSaveable { mutableStateOf<SolicitudStatus?>(null) }
    var showCreateStoreDialog by remember { mutableStateOf(false) }
    var approvingSolicitud by remember { mutableStateOf<AccessSolicitud?>(null) }
    var rejectingSolicitud by remember { mutableStateOf<AccessSolicitud?>(null) }
    var manualDateStore by remember { mutableStateOf<StoreSummary?>(null) }
    var deleteCandidateStore by remember { mutableStateOf<StoreSummary?>(null) }
    var blockPaymentCandidateStore by remember { mutableStateOf<StoreSummary?>(null) }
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

    val pendingSolicitudes = remember(solicitudes) {
        solicitudes.filter { it.status == SolicitudStatus.PENDIENTE }
    }
    val nowMs = System.currentTimeMillis()
    val expiring7dStores = remember(stores, nowMs) {
        stores.filter { it.isExpiringWithinDaysAt(days = 7L, nowMs = nowMs) }
            .sortedBy { it.expiresAtMs }
    }
    val filteredStores = remember(stores, storeFilter, nowMs) {
        when (storeFilter) {
            SuperuserStoreFilter.ALL -> stores
            SuperuserStoreFilter.ACTIVE -> stores.filter { it.active && !it.isExpiredAt(nowMs) }
            SuperuserStoreFilter.EXPIRING -> stores.filter { it.isExpiringWithinDaysAt(days = 7L, nowMs = nowMs) }
            SuperuserStoreFilter.BLOCKED -> stores.filter { it.isPaymentBlocked() || (it.active && it.isExpiredAt(nowMs)) }
            SuperuserStoreFilter.ARCHIVED -> stores.filter { it.isArchivedOnly() }
        }
    }
    val activeStores = remember(filteredStores) {
        filteredStores.filter { it.active }
    }
    val paymentBlockedStores = remember(filteredStores) {
        filteredStores.filter { it.isPaymentBlocked() }
    }
    val archivedStores = remember(filteredStores) {
        filteredStores.filter { it.isArchivedOnly() }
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
                                        Badge(containerColor = CoralVibrant, contentColor = Color.White) {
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
                SuperuserTab.STORES -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("superuser_stores_lazy_column"),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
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
                                        onClick = { showCreateStoreDialog = true },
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
                                        text = "Control Maestro: define por tienda la vigencia (días/vencimiento) y los cupos máximos de Admins y Vendedores.",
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
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SuperuserStoreFilter.entries.forEach { f ->
                                    val count = when (f) {
                                        SuperuserStoreFilter.ALL -> stores.size
                                        SuperuserStoreFilter.ACTIVE -> stores.count { it.active && !it.isExpiredAt(nowMs) }
                                        SuperuserStoreFilter.EXPIRING -> expiring7dStores.size
                                        SuperuserStoreFilter.BLOCKED -> stores.count { it.isPaymentBlocked() || (it.active && it.isExpiredAt(nowMs)) }
                                        SuperuserStoreFilter.ARCHIVED -> stores.count { it.isArchivedOnly() }
                                    }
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
                        }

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
                                    StoreQuotaCard(
                                        store = store,
                                        payments = storePaymentsByStore[store.id].orEmpty(),
                                        ownerMembers = ownersByStore[store.id].orEmpty(),
                                        isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                        isSuperuser = session?.role == KazitaRole.SUPERUSER,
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
                                StoreQuotaCard(
                                    store = store,
                                    payments = storePaymentsByStore[store.id].orEmpty(),
                                    ownerMembers = ownersByStore[store.id].orEmpty(),
                                    isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                    isSuperuser = session?.role == KazitaRole.SUPERUSER,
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
                                StoreQuotaCard(
                                    store = store,
                                    payments = storePaymentsByStore[store.id].orEmpty(),
                                    ownerMembers = ownersByStore[store.id].orEmpty(),
                                    isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                    isSuperuser = session?.role == KazitaRole.SUPERUSER,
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
                                    }
                                )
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

    if (showCreateStoreDialog) {
        CreateStoreDialog(
            onDismiss = { showCreateStoreDialog = false },
            onCreate = { name, ownerName, ownerEmail, maxOwners, maxAdmins, maxSellers, days ->
                if (viewModel.createStoreBySuperuser(name, ownerName, ownerEmail, maxOwners, maxAdmins, maxSellers, days)) {
                    showCreateStoreDialog = false
                }
            }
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

    registerPaymentCandidateStore?.let { store ->
        RegisterStorePaymentDialog(
            store = store,
            onDismiss = { registerPaymentCandidateStore = null },
            onSavePayment = { amount, paidAtMs, days, note ->
                if (viewModel.registerStorePayment(store.id, amount, paidAtMs, days, note)) {
                    registerPaymentCandidateStore = null
                }
            }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoreQuotaCard(
    store: StoreSummary,
    payments: List<StorePayment>,
    ownerMembers: List<StoreMember> = emptyList(),
    isOwnStore: Boolean,
    isSuperuser: Boolean,
    onLoadStoreOwners: () -> Unit = {},
    onSetPrimaryOwner: (email: String, name: String, uid: String) -> Unit = { _, _, _ -> },
    onRequestRemoveOwner: (email: String, member: StoreMember?) -> Unit = { _, _ -> },
    onToggleActive: () -> Unit,
    onArchiveStore: () -> Unit,
    onRestoreStore: () -> Unit,
    onRequestBlockPayment: () -> Unit,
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
    onToggleKazitaBrandHidden: (Boolean) -> Unit = {}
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

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (store.active) brand.surface else brand.surfaceVariant.copy(alpha = 0.72f)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                !store.active || isExpired -> brand.errorRed.copy(alpha = 0.55f)
                isOwnStore -> brand.primaryContent.copy(alpha = 0.55f)
                else -> brand.border
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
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
                Column(modifier = Modifier.weight(1f)) {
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                                text = "Vence: ${formatShortDate(pay.newExpiresAtMs)}${if (pay.note.isNotBlank()) " • ${pay.note}" else ""}",
                                                color = brand.textMuted,
                                                fontSize = 11.sp
                                            )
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
private fun CreateStoreDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int, Int, Int, Int) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var storeName by rememberSaveable { mutableStateOf("") }
    var ownerName by rememberSaveable { mutableStateOf("") }
    var ownerEmail by rememberSaveable { mutableStateOf("") }
    var maxOwners by rememberSaveable { mutableIntStateOf(2) }
    var maxAdmins by rememberSaveable { mutableIntStateOf(2) }
    var maxSellers by rememberSaveable { mutableIntStateOf(5) }
    var usageDays by rememberSaveable { mutableIntStateOf(30) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = { Text("Habilitar Nuevo Dueño / Tienda", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
        content = {
            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text("Nombre de la tienda") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
            )
            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it },
                label = { Text("Nombre del dueño") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
            )
            OutlinedTextField(
                value = ownerEmail,
                onValueChange = { ownerEmail = it },
                label = { Text("Correo Google del dueño") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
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
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(30, 60, 90).forEach { d ->
                    FilterChip(
                        selected = usageDays == d,
                        onClick = { usageDays = d },
                        label = { Text("$d d", fontSize = 12.sp) }
                    )
                }
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { onCreate(storeName, ownerName, ownerEmail, maxOwners, maxAdmins, maxSellers, usageDays) },
                enabled = storeName.trim().length >= 2 && ownerEmail.contains("@"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Habilitar Tienda", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )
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
    onSavePayment: (amount: Double, paidAtMs: Long, days: Int, note: String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-AR")) }
    val todayLabel = remember { dateFormatter.format(System.currentTimeMillis()) }

    var amountText by rememberSaveable(store.id) { mutableStateOf("") }
    var dateText by rememberSaveable(store.id) { mutableStateOf(todayLabel) }
    var daysText by rememberSaveable(store.id) { mutableStateOf("30") }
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
                        else -> onSavePayment(amount, parsedDateMs, days, noteText)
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




