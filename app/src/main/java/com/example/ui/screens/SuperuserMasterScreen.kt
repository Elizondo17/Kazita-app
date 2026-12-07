package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AccessSolicitud
import com.example.data.model.AnnouncementLevel
import com.example.data.model.AnnouncementScope
import com.example.data.model.AuditLogEntry
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.SolicitudStatus
import com.example.data.model.StoreDeletionState
import com.example.data.model.StoreSummary
import com.example.data.model.WhatsappNormalizationResult
import com.example.data.model.formatShortDate
import com.example.data.model.hasValidWhatsappNumber
import com.example.data.model.normalizeAndValidateWhatsappPhone
import com.example.ui.components.KazitaTopHeader
import com.example.ui.components.openBatteryOptimizationSettings
import com.example.ui.components.sharePlainText
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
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

    var selectedTab by remember { mutableStateOf(SuperuserTab.STORES) }
    var solicitudFilter by remember { mutableStateOf<SolicitudStatus?>(null) }
    var showCreateStoreDialog by remember { mutableStateOf(false) }
    var approvingSolicitud by remember { mutableStateOf<AccessSolicitud?>(null) }
    var rejectingSolicitud by remember { mutableStateOf<AccessSolicitud?>(null) }
    var manualDateStore by remember { mutableStateOf<StoreSummary?>(null) }
    var deleteCandidateStore by remember { mutableStateOf<StoreSummary?>(null) }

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
    val activeStores = remember(stores) { stores.filter { it.active } }
    val archivedStores = remember(stores) { stores.filter { !it.active } }
    val pendingSolsCount = pendingSolicitudes.size
    val unreadInboxCount = inbox.count { !it.read } + teamNotifications.count { !it.read } + expiryWarnings.size

    Scaffold(
        containerColor = brand.background,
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

            when (selectedTab) {
                SuperuserTab.STORES -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("superuser_stores_lazy_column"),
                        contentPadding = PaddingValues(16.dp),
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
                                                            Text("Rechazar", color = brand.errorRed, fontWeight = FontWeight.Bold)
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
                                                            Text("Aprobar", color = Color.White, fontWeight = FontWeight.Bold)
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
                                        text = "No hay tiendas activas en este momento.",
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
                                    isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                    isSuperuser = session?.role == KazitaRole.SUPERUSER,
                                    onToggleActive = { viewModel.toggleStoreActiveBySuperuser(store.id) },
                                    onArchiveStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = true) },
                                    onRestoreStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = false) },
                                    onRequestDeleteStore = {
                                        deleteCandidateStore = store
                                        viewModel.prepareDeleteStore(store)
                                    },
                                    onAdjustOwners = { delta -> viewModel.adjustStoreQuotas(store.id, deltaOwners = delta) },
                                    onAdjustAdmins = { delta -> viewModel.adjustStoreQuotas(store.id, deltaAdmins = delta) },
                                    onAdjustSellers = { delta -> viewModel.adjustStoreQuotas(store.id, deltaSellers = delta) },
                                    onAddDays = { days -> viewModel.extendStorePlanDays(store.id, days) },
                                    onManualDate = { manualDateStore = store },
                                    onOpenOwnStore = { viewModel.openSuperuserOwnStore() }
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
                                    isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                                    isSuperuser = session?.role == KazitaRole.SUPERUSER,
                                    onToggleActive = { viewModel.toggleStoreActiveBySuperuser(store.id) },
                                    onArchiveStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = true) },
                                    onRestoreStore = { viewModel.setStoreArchivedBySuperuser(store.id, archived = false) },
                                    onRequestDeleteStore = {
                                        deleteCandidateStore = store
                                        viewModel.prepareDeleteStore(store)
                                    },
                                    onAdjustOwners = { delta -> viewModel.adjustStoreQuotas(store.id, deltaOwners = delta) },
                                    onAdjustAdmins = { delta -> viewModel.adjustStoreQuotas(store.id, deltaAdmins = delta) },
                                    onAdjustSellers = { delta -> viewModel.adjustStoreQuotas(store.id, deltaSellers = delta) },
                                    onAddDays = { days -> viewModel.extendStorePlanDays(store.id, days) },
                                    onManualDate = { manualDateStore = store },
                                    onOpenOwnStore = { viewModel.openSuperuserOwnStore() }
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
                        contentPadding = PaddingValues(16.dp),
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                        current = announcements.firstOrNull { it.id == "current" } ?: announcements.firstOrNull(),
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
}

@Composable
private fun StoreQuotaCard(
    store: StoreSummary,
    isOwnStore: Boolean,
    isSuperuser: Boolean,
    onToggleActive: () -> Unit,
    onArchiveStore: () -> Unit,
    onRestoreStore: () -> Unit,
    onRequestDeleteStore: () -> Unit,
    onAdjustOwners: (Int) -> Unit,
    onAdjustAdmins: (Int) -> Unit,
    onAdjustSellers: (Int) -> Unit,
    onAddDays: (Int) -> Unit,
    onManualDate: () -> Unit,
    onOpenOwnStore: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val remainingDays = store.remainingDaysAt()
    val isExpired = store.isExpiredAt()
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (store.active) brand.surface else brand.surfaceVariant.copy(alpha = 0.72f)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                !store.active -> brand.errorRed.copy(alpha = 0.45f)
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
                        text = "Dueño: ${store.ownerName} • ${store.ownerEmail}",
                        color = brand.textSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Código tienda: ${store.effectiveStoreCode()}",
                        color = brand.textMuted,
                        fontSize = 11.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        val badgeColor = when {
                            !store.active || isExpired -> brand.errorRed
                            remainingDays != null && remainingDays <= 5L -> StockAmber
                            else -> brand.positiveGreen
                        }
                        val statusText = when {
                            !store.active -> "Archivada"
                            isExpired -> "Vencida"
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
                                if (store.active) {
                                    DropdownMenuItem(
                                        text = { Text("Archivar tienda", fontWeight = FontWeight.SemiBold) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Archive, contentDescription = null, tint = StockAmber)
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

            // Phase 2: Usage days extension + manual date
            if (!isOwnStore) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Renovar / Definir vencimiento:",
                        color = brand.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(30, 60, 90).forEach { days ->
                            OutlinedButton(
                                onClick = { onAddDays(days) },
                                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("extend_${days}d_${store.id}")
                            ) {
                                Text("+$days días", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = onManualDate,
                            border = BorderStroke(1.dp, CoralVibrant.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("manual_date_${store.id}")
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = CoralVibrant, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Fecha manual", color = CoralVibrant, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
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
                        Text("Rechazar", color = brand.errorRed, fontWeight = FontWeight.Bold)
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
                        Text("Aprobar", color = Color.White, fontWeight = FontWeight.Bold)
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
        contentPadding = PaddingValues(16.dp),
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
                val accentColor = if (isUrgent) brand.errorRed else StockAmber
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

@Composable
private fun SuperuserAnnouncementConfigSection(
    stores: List<StoreSummary>,
    publicBaseUrl: String,
    onSavePublicBaseUrl: (String) -> Unit,
    superuserWhatsapp: String,
    onSaveSuperuserWhatsapp: (String) -> Unit,
    current: com.example.data.model.AppAnnouncementConfig?,
    onPublish: (Boolean, AnnouncementLevel, AnnouncementScope, String, String, Int, String, Int, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    var editablePublicUrl by remember(publicBaseUrl) { mutableStateOf(publicBaseUrl) }
    var editableSuperuserWa by remember(superuserWhatsapp) { mutableStateOf(superuserWhatsapp) }
    var active by remember(current?.active) { mutableStateOf(current?.active ?: true) }
    var level by remember(current?.levelRaw) { mutableStateOf(current?.level ?: AnnouncementLevel.INFORMATIVO) }
    var scope by remember(current?.targetScope) { mutableStateOf(current?.scope ?: AnnouncementScope.ALL) }
    var targetStoreId by remember(current?.targetStoreId) {
        mutableStateOf(current?.targetStoreId?.ifBlank { stores.firstOrNull()?.id ?: "" } ?: stores.firstOrNull()?.id ?: "")
    }
    var recVerName by remember(current?.recommendedVersionName) { mutableStateOf(current?.recommendedVersionName ?: BuildConfig.VERSION_NAME) }
    var recVerCode by remember(current?.recommendedVersionCode) { mutableStateOf((current?.recommendedVersionCode ?: BuildConfig.VERSION_CODE).toString()) }
    var minVerName by remember(current?.minimumVersionName) { mutableStateOf(current?.minimumVersionName ?: BuildConfig.VERSION_NAME) }
    var minVerCode by remember(current?.minimumVersionCode) { mutableStateOf((current?.minimumVersionCode ?: BuildConfig.VERSION_CODE).toString()) }
    var title by remember(current?.title) { mutableStateOf(current?.title ?: "") }
    var message by remember(current?.message) { mutableStateOf(current?.message ?: "") }
    var downloadUrl by remember(current?.downloadUrl, publicBaseUrl) { mutableStateOf(current?.downloadUrl ?: publicBaseUrl) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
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
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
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
                        Text("Guardar WhatsApp de Solicitudes", color = Color.White, fontWeight = FontWeight.Bold)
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
                            fontWeight = FontWeight.Bold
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
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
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
                        Text("Guardar Enlace Global", color = Color.White, fontWeight = FontWeight.Bold)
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = CoralVibrant)
                            Column {
                                Text("Avisos y Actualización (Fase 4)", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                                Text("Versión actual de esta app: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", color = brand.textMuted, fontSize = 11.5.sp)
                            }
                        }
                        Switch(checked = active, onCheckedChange = { active = it })
                    }

                    Text("Nivel del aviso:", color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnnouncementLevel.entries.forEach { lv ->
                            FilterChip(
                                selected = level == lv,
                                onClick = { level = lv },
                                label = { Text(lv.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralVibrant, selectedLabelColor = Color.White),
                                modifier = Modifier.testTag("announcement_level_${lv.name.lowercase()}")
                            )
                        }
                    }

                    Text("Alcance:", color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AnnouncementScope.entries.forEach { sc ->
                            FilterChip(
                                selected = scope == sc,
                                onClick = { scope = sc },
                                label = { Text(sc.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldDeep, selectedLabelColor = Color.White)
                            )
                        }
                    }

                    if (scope == AnnouncementScope.STORE && stores.isNotEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = recVerName,
                            onValueChange = { recVerName = it },
                            label = { Text("Ver. recomendada") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recVerCode,
                            onValueChange = { recVerCode = it.filter(Char::isDigit) },
                            label = { Text("Code rec.") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minVerName,
                            onValueChange = { minVerName = it },
                            label = { Text("Ver. mínima") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minVerCode,
                            onValueChange = { minVerCode = it.filter(Char::isDigit) },
                            label = { Text("Code mín.") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Título del aviso") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Mensaje para los usuarios") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = downloadUrl,
                        onValueChange = { downloadUrl = it },
                        label = { Text("Enlace de descarga APK") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onPublish(
                                active,
                                level,
                                scope,
                                targetStoreId,
                                recVerName,
                                recVerCode.toIntOrNull() ?: 0,
                                minVerName,
                                minVerCode.toIntOrNull() ?: 0,
                                title,
                                message,
                                downloadUrl
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("publish_announcement_button")
                    ) {
                        Text(if (active) "Publicar Aviso y Enviar Push" else "Guardar Desactivado", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateStoreDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int, Int, Int, Int) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var storeName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var ownerEmail by remember { mutableStateOf("") }
    var maxOwners by remember { mutableIntStateOf(2) }
    var maxAdmins by remember { mutableIntStateOf(2) }
    var maxSellers by remember { mutableIntStateOf(5) }
    var usageDays by remember { mutableIntStateOf(30) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = { Text("Habilitar Nuevo Dueño / Tienda", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text("Nombre de la tienda") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Nombre del dueño") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ownerEmail, onValueChange = { ownerEmail = it }, label = { Text("Correo Google del dueño") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuotaStepperBox("Dueños", maxOwners, maxOwners, { if (maxOwners > 1) maxOwners-- }, { if (maxOwners < 20) maxOwners++ }, Modifier.weight(1f))
                    QuotaStepperBox("Admins", maxAdmins, maxAdmins, { if (maxAdmins > 0) maxAdmins-- }, { if (maxAdmins < 50) maxAdmins++ }, Modifier.weight(1f))
                    QuotaStepperBox("Vend.", maxSellers, maxSellers, { if (maxSellers > 0) maxSellers-- }, { if (maxSellers < 150) maxSellers++ }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(30, 60, 90).forEach { d ->
                        FilterChip(
                            selected = usageDays == d,
                            onClick = { usageDays = d },
                            label = { Text("$d d", fontSize = 12.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(storeName, ownerName, ownerEmail, maxOwners, maxAdmins, maxSellers, usageDays) },
                enabled = storeName.trim().length >= 2 && ownerEmail.contains("@"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Habilitar Tienda", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
        }
    )
}

@Composable
private fun ApproveSolicitudDialog(
    solicitud: AccessSolicitud,
    onDismiss: () -> Unit,
    onApprove: (String, Int, Int, Int, Int) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var storeName by remember { mutableStateOf(solicitud.codigoTienda.ifBlank { "Tienda de ${solicitud.nombre}" }) }
    var maxOwners by remember { mutableIntStateOf(2) }
    var maxAdmins by remember { mutableIntStateOf(2) }
    var maxSellers by remember { mutableIntStateOf(5) }
    var usageDays by remember { mutableIntStateOf(30) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = { Text("Aprobar Solicitud", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Dueño: ${solicitud.nombre} (${solicitud.correo})", color = brand.textSecondary, fontSize = 12.5.sp)
                OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text("Nombre de la nueva tienda") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuotaStepperBox("Dueños", maxOwners, maxOwners, { if (maxOwners > 1) maxOwners-- }, { if (maxOwners < 20) maxOwners++ }, Modifier.weight(1f))
                    QuotaStepperBox("Admins", maxAdmins, maxAdmins, { if (maxAdmins > 0) maxAdmins-- }, { if (maxAdmins < 50) maxAdmins++ }, Modifier.weight(1f))
                    QuotaStepperBox("Vend.", maxSellers, maxSellers, { if (maxSellers > 0) maxSellers-- }, { if (maxSellers < 150) maxSellers++ }, Modifier.weight(1f))
                }
                Text("Días iniciales:", color = brand.textSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60, 90).forEach { d ->
                        FilterChip(selected = usageDays == d, onClick = { usageDays = d }, label = { Text("+$d d", fontSize = 12.sp) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApprove(storeName, maxOwners, maxAdmins, maxSellers, usageDays) },
                enabled = storeName.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Crear Tienda", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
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
    var reason by remember { mutableStateOf("No autorizado por el momento.") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = { Text("Rechazar Solicitud", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${solicitud.nombre} (${solicitud.correo})", color = brand.textSecondary, fontSize = 12.5.sp)
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Motivo (opcional)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onReject(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Rechazar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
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
    val initialText = if (store.expiresAtMs > 0L) {
        SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-AR")).format(java.util.Date(store.expiresAtMs))
    } else ""
    var dateText by remember { mutableStateOf(initialText) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = { Text("Fecha Manual • ${store.name}", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Formato DD/MM/AAAA (deja vacío para sin vencimiento).", color = brand.textSecondary, fontSize = 12.sp)
                OutlinedTextField(
                    value = dateText,
                    onValueChange = {
                        dateText = it
                        errorMsg = null
                    },
                    label = { Text("Fecha (DD/MM/AAAA)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = brand.errorRed, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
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
                Text("Guardar Fecha", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
        }
    )
}

@Composable
private fun PlatformAuditSection(logs: List<AuditLogEntry>) {
    val brand = LocalKazitaBrand.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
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

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isDeleting,
            dismissOnClickOutside = !isDeleting
        ),
        containerColor = brand.surface,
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
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = StockAmber, modifier = Modifier.size(18.dp))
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
                                        Icon(Icons.Default.Archive, contentDescription = null, tint = StockAmber, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Archivar tienda en su lugar", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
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
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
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
            }
        },
        confirmButton = {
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
                        Text("Eliminar definitivamente", color = Color.White, fontWeight = FontWeight.Bold)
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
                        Text("Reintentar eliminación", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                else -> Unit
            }
        },
        dismissButton = {
            if (!isDeleting) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cancel_permanent_delete_button")
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        }
    )
}

