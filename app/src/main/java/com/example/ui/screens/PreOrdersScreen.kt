package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CartLineItem
import com.example.data.model.CleanupSaleCandidate
import com.example.data.model.ClientReactivationRange
import com.example.data.model.GENERAL_POOL_SELLER_ID
import com.example.data.model.IncompleteSaleCategory
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.MILLIS_PER_DAY
import com.example.data.model.PendingCleanupState
import com.example.data.model.PreOrderCleanupAgeFilter
import com.example.data.model.PreOrderDepositDisposition
import com.example.data.model.PreOrderStatus
import com.example.data.model.StoreClient
import com.example.data.model.StoreMember
import com.example.data.model.WaitlistEntry
import com.example.data.model.WaitlistStatus
import com.example.data.model.buildClientReactivationWhatsappUrl
import com.example.data.model.buildDebtReminderWhatsappUrl
import com.example.data.model.buildWaitlistArrivalWhatsappMessage
import com.example.data.model.classifySalesForCleanup
import com.example.data.model.computePartialPaymentAllocation
import com.example.data.model.computeReactivationCandidates
import com.example.data.model.filterUnsoldPreOrdersForCleanup
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.formatShortDate
import com.example.data.model.isValidCleanupConfirmationText
import com.example.data.model.requiresTypedCleanupConfirmation
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.AddToWaitlistDialog
import com.example.ui.components.ClientEditorDialog
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.PartialPaymentAllocationBanner
import com.example.ui.components.RecordSalePaymentDialog
import com.example.ui.components.SalePaymentsHistoryDialog
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.components.openWhatsAppChat
import com.example.ui.components.readClipboardOrderText
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.KazitaWindowWidthClass
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.LocalKazitaWindowWidthClass
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

enum class PreOrderSectionTab {
    PREORDERS,
    CLIENTS,
    WAITLIST
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PreOrdersScreen(
    viewModel: KazitaViewModel,
    activeSection: PreOrderSectionTab = PreOrderSectionTab.PREORDERS,
    standaloneClientsMode: Boolean = false,
    onSelectSection: ((PreOrderSectionTab) -> Unit)? = null
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val widthClass = LocalKazitaWindowWidthClass.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val preOrders by viewModel.activeStorePreOrders.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val clients by viewModel.activeStoreClients.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val publicCatalogOrders by viewModel.activePublicCatalogOrders.collectAsState()
    val receivableRows by viewModel.activeReceivableRows.collectAsState()
    val salePayments by viewModel.salePayments.collectAsState()
    val waitlistEntries by viewModel.activeWaitlistEntries.collectAsState()
    val waitlistWaitingCount by viewModel.activeWaitlistTotalWaiting.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    val isSeller = session?.role == KazitaRole.SELLER
    val canSellerRegisterReturn = !isManager && isSeller && store?.sellersCanRegisterReturns == true
    val showCommissionInReturnDialog = if (isManager) !isSensitiveHidden else !isSellerProfitHidden
    val activeMembers = remember(members) { members.filter { it.active } }
    val pendingWebOrders = remember(publicCatalogOrders, preOrders) {
        val importedIds = preOrders.map { it.id }.toSet()
        publicCatalogOrders.filter { "po_pub_${it.id}" !in importedIds }
    }

    var localTab by rememberSaveable { mutableStateOf(activeSection) }
    LaunchedEffect(activeSection) {
        localTab = activeSection
    }
    val activeTab = if (standaloneClientsMode) PreOrderSectionTab.CLIENTS else if (onSelectSection != null) activeSection else localTab
    val setActiveTab: (PreOrderSectionTab) -> Unit = { next ->
        localTab = next
        onSelectSection?.invoke(next)
    }
    var selectedStatus by rememberSaveable { mutableStateOf<PreOrderStatus?>(null) }
    var onlyGeneralPool by rememberSaveable { mutableStateOf(false) }
    var policyExpanded by rememberSaveable { mutableStateOf(false) }
    var clientSearchQuery by rememberSaveable { mutableStateOf("") }

    var depositDialogPreOrder by remember { mutableStateOf<KazitaPreOrder?>(null) }
    var reassignPreOrderTarget by remember { mutableStateOf<KazitaPreOrder?>(null) }
    var selectedClientDetailId by remember { mutableStateOf<String?>(null) }
    var showClientDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<StoreClient?>(null) }
    var reassignClientTarget by remember { mutableStateOf<StoreClient?>(null) }
    var clientPendingDelete by remember { mutableStateOf<StoreClient?>(null) }
    var collectionTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var paymentsHistorySale by remember { mutableStateOf<KazitaSale?>(null) }
    var returnTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var showPreOrdersOverflowMenu by remember { mutableStateOf(false) }
    var showCleanupSheet by rememberSaveable { mutableStateOf(false) }
    var preOrderPendingDelete by remember { mutableStateOf<KazitaPreOrder?>(null) }
    var showAddWaitlistDialog by remember { mutableStateOf(false) }
    var waitlistPreselectedClient by remember { mutableStateOf<StoreClient?>(null) }
    var selectedWaitlistStatus by rememberSaveable { mutableStateOf<WaitlistStatus?>(WaitlistStatus.ESPERANDO) }

    val depositsHeld = preOrders
        .filter { it.status != PreOrderStatus.ENTREGADO }
        .sumOf { it.depositAmount }
    val deliveredSalesTotal = sales.sumOf { it.totalAmount }
    val generalPoolCount = preOrders.count { it.isGeneralPool }

    val filtered = remember(preOrders, selectedStatus, onlyGeneralPool) {
        preOrders.filter { po ->
            val matchesStatus = selectedStatus == null || po.status == selectedStatus
            val matchesPool = !onlyGeneralPool || po.isGeneralPool
            matchesStatus && matchesPool
        }
    }
    val filteredClients = remember(clients, clientSearchQuery) {
        val q = clientSearchQuery.trim().lowercase()
        if (q.isBlank()) clients
        else clients.filter { cli ->
            cli.name.lowercase().contains(q) || cli.contact.lowercase().contains(q)
        }
    }

    val isSplitClientsMode = widthClass != KazitaWindowWidthClass.COMPACT && activeTab == PreOrderSectionTab.CLIENTS

    val mainListContent: @Composable (Modifier) -> Unit = { listModifier ->
        LazyColumn(
            modifier = listModifier.imePadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 88.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        // Section switcher: Encargos vs Clientes (oculto si se entró directo a Clientes desde el menú)
        if (!standaloneClientsMode || (isManager && activeTab == PreOrderSectionTab.PREORDERS)) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!standaloneClientsMode) {
                        FilterChip(
                            selected = activeTab == PreOrderSectionTab.PREORDERS,
                            onClick = { setActiveTab(PreOrderSectionTab.PREORDERS) },
                            label = { Text("Encargos (${preOrders.size})", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_preorders_list")
                        )
                        FilterChip(
                            selected = activeTab == PreOrderSectionTab.CLIENTS,
                            onClick = { setActiveTab(PreOrderSectionTab.CLIENTS) },
                            label = { Text("Clientes (${clients.size})", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_clients_list")
                        )
                        FilterChip(
                            selected = activeTab == PreOrderSectionTab.WAITLIST,
                            onClick = { setActiveTab(PreOrderSectionTab.WAITLIST) },
                            label = {
                                Text(
                                    text = stringResource(R.string.waitlist_tab_count_label, waitlistWaitingCount),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_waitlist_list")
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    if (isManager && activeTab == PreOrderSectionTab.PREORDERS) {
                        Box {
                            IconButton(
                                onClick = { showPreOrdersOverflowMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("preorders_more_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.cleanup_pending_menu_item),
                                    tint = brand.textPrimary
                                )
                            }
                            DropdownMenu(
                                expanded = showPreOrdersOverflowMenu,
                                onDismissRequest = { showPreOrdersOverflowMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.cleanup_pending_menu_item)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = null,
                                            tint = brand.errorRed
                                        )
                                    },
                                    onClick = {
                                        showPreOrdersOverflowMenu = false
                                        showCleanupSheet = true
                                    },
                                    modifier = Modifier.testTag("preorders_cleanup_pending_menu_item")
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeTab == PreOrderSectionTab.PREORDERS) {
            item {
                OutlinedButton(
                    onClick = {
                        val clip = runCatching { readClipboardOrderText(context) }.getOrNull()
                        if (clip.isNullOrBlank()) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.whatsapp_order_empty_clipboard),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            viewModel.openWhatsappOrderReview(clip)
                        }
                    },
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("preorders_paste_whatsapp_order_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = null,
                        tint = brand.primaryContent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.whatsapp_order_paste_button),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
            item {
                Surface(
                    color = StockAmber.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { policyExpanded = !policyExpanded }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("preorders_policy_toggle"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.preorders_policy_toggle),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Icon(
                                imageVector = if (policyExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (policyExpanded) "Ocultar política de encargos" else "Ver política de encargos",
                                tint = brand.textSecondary
                            )
                        }
                        if (policyExpanded) {
                            Text(
                                text = "Política de Encargos: todos los encargos requieren previa seña para confirmar reserva o reposición.",
                                color = brand.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                                    .testTag("preorders_deposit_policy_banner")
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.BookmarkAdded, contentDescription = null, tint = brand.secondaryContent, modifier = Modifier.size(16.dp))
                                Text("Señas en Caja", color = brand.textSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(
                                text = formatCurrency(depositsHeld),
                                color = brand.secondaryContent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            )
                            Text("Adelantos pendientes", color = brand.textMuted, fontSize = 10.5.sp)
                        }
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.accent, modifier = Modifier.size(16.dp))
                                Text("Ventas Entregadas", color = brand.textSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text(
                                text = formatCurrency(deliveredSalesTotal),
                                color = brand.accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            )
                            Text("Ganancia acreditada", color = brand.textMuted, fontSize = 10.5.sp)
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
                    FilterChip(
                        selected = selectedStatus == null && !onlyGeneralPool,
                        onClick = {
                            selectedStatus = null
                            onlyGeneralPool = false
                        },
                        label = { Text("Todos (${preOrders.size})", fontSize = 12.sp, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary
                        )
                    )
                    if (isManager) {
                        FilterChip(
                            selected = onlyGeneralPool,
                            onClick = { onlyGeneralPool = !onlyGeneralPool },
                            label = { Text("Grupo General ($generalPoolCount)", fontSize = 12.sp, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StockAmber,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("filter_general_pool_chip")
                        )
                    }
                    PreOrderStatus.entries.forEach { st ->
                        val count = preOrders.count { it.status == st }
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = if (selectedStatus == st) null else st },
                            label = { Text("${st.label.substringBefore(" /")} ($count)", fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(st.badgeColorHex),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (isManager && pendingWebOrders.isNotEmpty()) {
                item {
                    Text(
                        text = "Nuevos encargos desde el Catálogo Público (${pendingWebOrders.size})",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                }
                items(pendingWebOrders, key = { "pub_${it.id}" }) { ord ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.2.dp, brand.accent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("public_order_card_${ord.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${ord.quantity}x ${ord.productName} (${formatCurrency(ord.unitPrice * ord.quantity)})",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            )
                            Text(
                                text = "Cliente: ${ord.customerName} • Tel: ${ord.customerPhone}",
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                            if (ord.sellerCode.isNotBlank()) {
                                Text(
                                    text = "Código de vendedor: ${ord.sellerCode}",
                                    color = brand.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                            if (ord.notes.isNotBlank()) {
                                Text(
                                    text = "Notas: ${ord.notes}",
                                    color = brand.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Button(
                                onClick = { viewModel.importPublicCatalogOrderToPreOrder(ord) },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("import_public_order_${ord.id}")
                            ) {
                                Text("Incorporar a Encargos", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { po ->
                val statusColor = Color(po.status.badgeColorHex)
                val isReadyAlert = po.status == PreOrderStatus.STOCK_DISPONIBLE_AVISAR
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(
                        width = if (isReadyAlert) 2.dp else 1.dp,
                        color = if (isReadyAlert) brand.accent else brand.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preorder_card_${po.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "${po.quantity}x ${po.productName}",
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp
                                )
                                Text(
                                    text = "Cliente: ${po.customerName} (${po.customerPhone})",
                                    color = brand.textSecondary,
                                    fontSize = 12.5.sp
                                )
                                Text(
                                    text = "Vendedor: ${sanitizeMemberDisplayName(po.sellerName)}" + when (po.sourceRaw) {
                                        "PUBLIC_WEB" -> " • Web"
                                        "WHATSAPP" -> " • WhatsApp"
                                        else -> ""
                                    },
                                    color = brand.textMuted,
                                    fontSize = 11.5.sp
                                )
                                if (po.isGeneralPool) {
                                    Surface(
                                        color = StockAmber.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Grupo General (Sin asignar)",
                                            color = StockAmber,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (po.reassignedBy.isNotBlank()) {
                                    Text(
                                        text = "Reasignado por ${po.reassignedBy}",
                                        color = brand.textMuted,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                            Surface(
                                color = statusColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = po.status.label,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, brand.border),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("Total", color = brand.textMuted, fontSize = 10.5.sp)
                                    Text(formatCurrency(po.totalOrderAmount), color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                }
                            }
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, brand.border),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("Seña", color = brand.textMuted, fontSize = 10.5.sp)
                                    Text(formatCurrency(po.depositAmount), color = brand.positiveGreen, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                }
                            }
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, brand.border),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("Resta", color = brand.textMuted, fontSize = 10.5.sp)
                                    Text(formatCurrency(po.remainingBalance), color = brand.accent, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                }
                            }
                        }

                        if (po.notes.isNotBlank()) {
                            Text(
                                text = "Nota: ${po.notes}",
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                        }

                        if (isManager) {
                            OutlinedButton(
                                onClick = { reassignPreOrderTarget = po },
                                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("reassign_preorder_${po.id}")
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (po.isGeneralPool) "Asignar a un vendedor" else "Reasignar vendedor",
                                    color = brand.primaryContent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (po.status != PreOrderStatus.ENTREGADO) {
                            if (isReadyAlert) {
                                Button(
                                    onClick = {
                                        val msg = "¡Hola ${po.customerName}! Ya ingresó stock de *${po.productName}* en *${store?.name ?: "Kazita"}*.\n" +
                                            "Tu encargo (${po.quantity} u.) ya tiene tu seña de ${formatCurrency(po.depositAmount)} aplicada; " +
                                            "resta ${formatCurrency(po.remainingBalance)}. ¿Pasas a retirarlo o coordinamos envío?"
                                        openWhatsAppChat(context, po.customerPhone, msg)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("notify_restock_whatsapp_${po.id}")
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Avisar por WhatsApp al Cliente", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { depositDialogPreOrder = po },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("update_deposit_${po.id}")
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Registrar Seña", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                                Button(
                                    onClick = { viewModel.completePreOrderDelivery(po.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("deliver_preorder_${po.id}")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Entregar", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                                if (isManager) {
                                    OutlinedButton(
                                        onClick = { preOrderPendingDelete = po },
                                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.55f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("delete_preorder_${po.id}")
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Eliminar", color = brand.errorRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                    }
                                }
                            }

                            if (!isReadyAlert) {
                                TextButton(
                                    onClick = {
                                        val msg = "Hola ${po.customerName}! Sobre tu encargo de ${po.quantity}x *${po.productName}* en *${store?.name ?: "Kazita"}* " +
                                            "(sujeto a previa seña de ${formatCurrency(po.depositAmount)}, saldo ${formatCurrency(po.remainingBalance)}): " +
                                            "estado actual '${po.status.label}'."
                                        openWhatsAppChat(context, po.customerPhone, msg)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Escribir al cliente por WhatsApp", color = WhatsAppGreen, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeTab == PreOrderSectionTab.WAITLIST) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.waitlist_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = stringResource(R.string.waitlist_screen_subtitle),
                            color = brand.textMuted,
                            fontSize = 11.5.sp
                        )
                    }
                    Button(
                        onClick = {
                            waitlistPreselectedClient = null
                            showAddWaitlistDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("waitlist_add_manual_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.waitlist_add_short_cta), color = brand.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedWaitlistStatus == null,
                        onClick = { selectedWaitlistStatus = null },
                        label = { Text("Todos (${waitlistEntries.size})", fontSize = 12.sp) }
                    )
                    WaitlistStatus.entries.forEach { st ->
                        val count = waitlistEntries.count { it.status == st }
                        FilterChip(
                            selected = selectedWaitlistStatus == st,
                            onClick = { selectedWaitlistStatus = st },
                            label = { Text("${st.label} ($count)", fontSize = 12.sp) },
                            modifier = Modifier.testTag("waitlist_filter_${st.name.lowercase()}")
                        )
                    }
                }
            }
            val filteredWaitlist = waitlistEntries.filter {
                selectedWaitlistStatus == null || it.status == selectedWaitlistStatus
            }
            if (filteredWaitlist.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = brand.textMuted)
                            Text(
                                text = stringResource(R.string.waitlist_empty),
                                color = brand.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            } else {
                val groupedWaitlist = filteredWaitlist.groupBy { it.productId }
                groupedWaitlist.forEach { (prodId, entries) ->
                    val prod = products.firstOrNull { it.id == prodId }
                    val groupTitle = prod?.name ?: entries.firstOrNull()?.productNameSnapshot.orEmpty().ifBlank { "Producto" }
                    val waitingInGroup = entries.count { it.status == WaitlistStatus.ESPERANDO }
                    item(key = "wl_group_$prodId") {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("waitlist_group_$prodId")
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = groupTitle,
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        )
                                        if (prod != null) {
                                            Text(
                                                text = if (prod.stock > 0) "Stock disponible: ${prod.stock} u." else "Sin stock",
                                                color = if (prod.stock > 0) WhatsAppGreen else StockAmber,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = brand.primary.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (waitingInGroup > 0) "$waitingInGroup esperando" else "${entries.size}",
                                            color = brand.primaryContent,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = brand.border)
                                entries.forEach { entry ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.customerName.ifBlank { entry.customerPhone },
                                                    color = brand.textPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.5.sp
                                                )
                                                Text(
                                                    text = buildString {
                                                        append("${entry.quantity} u.")
                                                        if (entry.customerPhone.isNotBlank()) append(" · ${entry.customerPhone}")
                                                        append(" · ${formatShortDate(entry.createdAtMs)}")
                                                    },
                                                    color = brand.textMuted,
                                                    fontSize = 11.5.sp
                                                )
                                                if (entry.note.isNotBlank()) {
                                                    Text(
                                                        text = entry.note,
                                                        color = brand.textSecondary,
                                                        fontSize = 11.5.sp
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = when (entry.status) {
                                                    WaitlistStatus.ESPERANDO -> StockAmber.copy(alpha = 0.16f)
                                                    WaitlistStatus.AVISADO -> brand.primary.copy(alpha = 0.14f)
                                                    WaitlistStatus.COMPRO -> WhatsAppGreen.copy(alpha = 0.16f)
                                                    WaitlistStatus.CANCELADO -> brand.surfaceVariant
                                                }
                                            ) {
                                                Text(
                                                    text = entry.status.label,
                                                    color = brand.textPrimary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (entry.customerPhone.isNotBlank() &&
                                                (entry.status == WaitlistStatus.ESPERANDO || entry.status == WaitlistStatus.AVISADO)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        val msg = buildWaitlistArrivalWhatsappMessage(
                                                            entry = entry,
                                                            storeName = store?.name.orEmpty(),
                                                            currentProductName = groupTitle
                                                        )
                                                        openWhatsAppChat(context, entry.customerPhone, msg)
                                                        if (entry.status == WaitlistStatus.ESPERANDO) {
                                                            viewModel.updateWaitlistStatus(entry.id, WaitlistStatus.AVISADO)
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("waitlist_notify_${entry.id}")
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(stringResource(R.string.waitlist_notify_wa_cta), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                            if (entry.status == WaitlistStatus.ESPERANDO || entry.status == WaitlistStatus.AVISADO) {
                                                OutlinedButton(
                                                    onClick = { viewModel.updateWaitlistStatus(entry.id, WaitlistStatus.COMPRO) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("waitlist_bought_${entry.id}")
                                                ) {
                                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(stringResource(R.string.waitlist_mark_bought), fontSize = 12.sp)
                                                }
                                                TextButton(
                                                    onClick = { viewModel.updateWaitlistStatus(entry.id, WaitlistStatus.CANCELADO) },
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("waitlist_cancel_${entry.id}")
                                                ) {
                                                    Icon(Icons.Default.Close, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(stringResource(R.string.waitlist_mark_cancelled), color = brand.errorRed, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                        if (entry != entries.last()) {
                                            HorizontalDivider(color = brand.border.copy(alpha = 0.6f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // CLIENTS TAB (Fase 3.5b: buscador + filas compactas + hoja de detalle)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSeller) "Mis Clientes (${clients.size})" else "Clientes de la Tienda (${clients.size})",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isSeller) "Solo ves y gestionas tus propios clientes." else "Tocá un cliente para ver sus ventas, cobros o reasignarlo.",
                            color = brand.textMuted,
                            fontSize = 11.5.sp
                        )
                    }
                    Button(
                        onClick = {
                            editingClient = null
                            showClientDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_client_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Nuevo", color = brand.onAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                val focusManager = LocalFocusManager.current
                OutlinedTextField(
                    value = clientSearchQuery,
                    onValueChange = { clientSearchQuery = it },
                    placeholder = { Text(stringResource(R.string.clients_search_placeholder), fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = brand.textMuted)
                    },
                    trailingIcon = {
                        if (clientSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { clientSearchQuery = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", tint = brand.textMuted)
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewOnFocus()
                        .testTag("clients_search_input")
                )
            }

            if (filteredClients.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (clients.isEmpty()) {
                                "No hay clientes registrados todavía. Se crean automáticamente al registrar encargos o con 'Nuevo'."
                            } else {
                                "No encontramos clientes con '$clientSearchQuery'."
                            },
                            color = brand.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredClients, key = { it.id }) { cli ->
                    val receivableRow = receivableRows.firstOrNull { it.client.id == cli.id }
                    val pendingBalance = receivableRow?.totalPendingBalance ?: cli.creditBalance.coerceAtLeast(0.0)
                    val initialLetter = cli.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "C"

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(
                            width = if (pendingBalance > 0.01) 1.2.dp else 1.dp,
                            color = if (pendingBalance > 0.01) StockAmber.copy(alpha = 0.65f) else brand.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedClientDetailId = cli.id }
                            .testTag("client_card_${cli.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(brand.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initialLetter,
                                    color = brand.primaryContent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = cli.name,
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = cli.contact.ifBlank { "Sin teléfono" },
                                    color = brand.textMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = if (pendingBalance > 0.01) StockAmber.copy(alpha = 0.16f) else brand.positiveGreen.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (pendingBalance > 0.01) {
                                        formatCurrency(pendingBalance)
                                    } else {
                                        stringResource(R.string.client_paid_up_pill)
                                    },
                                    color = if (pendingBalance > 0.01) brand.warningAmber else brand.positiveGreen,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }

    val renderClientDetailBody: @Composable (StoreClient, Modifier, () -> Unit) -> Unit = { targetClient, detailModifier, onCloseDetail ->
        val receivableRow = receivableRows.firstOrNull { it.client.id == targetClient.id }
        val pendingBalance = receivableRow?.totalPendingBalance ?: targetClient.creditBalance.coerceAtLeast(0.0)
        val firstUnpaidSale = receivableRow?.unpaidSales?.firstOrNull()
        val latestClientSale = sales.firstOrNull { it.clientId == targetClient.id }
        Column(
            modifier = detailModifier
                .verticalScroll(rememberScrollState())
                .testTag("client_detail_sheet_${targetClient.id}"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = targetClient.name,
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = targetClient.contact.ifBlank { "Sin teléfono registrado" },
                        color = brand.textSecondary,
                        fontSize = 13.sp
                    )
                }
                Surface(
                    color = if (pendingBalance > 0.01) StockAmber.copy(alpha = 0.16f) else brand.positiveGreen.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = if (pendingBalance > 0.01) {
                            stringResource(R.string.client_pending_balance_pill, formatCurrency(pendingBalance))
                        } else {
                            stringResource(R.string.client_paid_up_pill)
                        },
                        color = if (pendingBalance > 0.01) brand.warningAmber else brand.positiveGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Text(
                text = "Vendedor: ${sanitizeMemberDisplayName(targetClient.sellerName)} • ${targetClient.preOrderCount} encargo(s)" +
                    if (receivableRow != null) " • ${receivableRow.unpaidSales.size} venta(s) con saldo (desde ${formatShortDate(receivableRow.oldestUnpaidAtMs)})" else "",
                color = brand.textMuted,
                fontSize = 12.sp
            )
            if (targetClient.storeCreditBalance > 0.01) {
                Surface(
                    color = brand.primary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("client_store_credit_${targetClient.id}")
                ) {
                    Text(
                        text = stringResource(R.string.store_credit_balance_pill, formatCurrency(targetClient.storeCreditBalance)),
                        color = brand.primaryContent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            if (targetClient.notes.isNotBlank()) {
                Text(targetClient.notes, color = brand.textSecondary, fontSize = 13.sp)
            }
            if (targetClient.reassignedBy.isNotBlank()) {
                Text(
                    text = "Reasignado por ${targetClient.reassignedBy}",
                    color = brand.textMuted,
                    fontSize = 11.5.sp
                )
            }
            val clientInstallmentSales = remember(receivableRow) {
                receivableRow?.unpaidSales?.filter { it.installmentPlan != null }.orEmpty()
            }
            if (clientInstallmentSales.isNotEmpty()) {
                Surface(
                    color = brand.primary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Plan de cuotas activo",
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        clientInstallmentSales.forEach { s ->
                            val plan = s.installmentPlan!!
                            Text(
                                text = "${s.shortReceiptCode()} • ${plan.count} cuotas (${plan.frequency.label}) • Falta ${formatCurrency(s.resolvedBalancePending())}",
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = brand.border)
            if (pendingBalance > 0.01 && firstUnpaidSale != null) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onCloseDetail()
                            collectionTargetSale = firstUnpaidSale
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("client_collect_${targetClient.id}")
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.sale_record_collection_button), color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            onCloseDetail()
                            viewModel.loadPaymentsForSale(firstUnpaidSale.id)
                            paymentsHistorySale = firstUnpaidSale
                        },
                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("client_payments_history_${targetClient.id}")
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cobros", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            } else if (latestClientSale != null && (latestClientSale.resolvedBalancePending() > 0.01 || latestClientSale.resolvedAmountPaid() > 0.01)) {
                OutlinedButton(
                    onClick = {
                        onCloseDetail()
                        viewModel.loadPaymentsForSale(latestClientSale.id)
                        paymentsHistorySale = latestClientSale
                    },
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("client_payments_history_${targetClient.id}")
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.sale_payments_history_title), color = brand.primaryContent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
            if (targetClient.contact.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        if (pendingBalance > 0.01 && receivableRow != null) {
                            val payInfo = viewModel.activeStorePaymentInfo.value
                            val url = buildDebtReminderWhatsappUrl(
                                storeName = store?.name.orEmpty(),
                                clientName = targetClient.name,
                                rawPhone = targetClient.contact,
                                pendingBalance = pendingBalance,
                                bankAlias = payInfo.alias,
                                holderName = payInfo.holderName
                            )
                            if (!url.isNullOrBlank()) {
                                openSafeExternalUrl(context, url)
                            }
                        } else {
                            openWhatsAppChat(
                                context,
                                targetClient.contact,
                                "Hola ${targetClient.name}, ¡te escribimos de ${store?.name ?: "Kazita"}!"
                            )
                        }
                    },
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("client_whatsapp_${targetClient.id}")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (pendingBalance > 0.01) "Recordar saldo por WhatsApp" else "Escribir por WhatsApp",
                        color = WhatsAppGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isManager) {
                    OutlinedButton(
                        onClick = {
                            onCloseDetail()
                            reassignClientTarget = targetClient
                        },
                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reassign_client_${targetClient.id}")
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reasignar", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                OutlinedButton(
                    onClick = {
                        onCloseDetail()
                        editingClient = targetClient
                        showClientDialog = true
                    },
                    border = BorderStroke(1.dp, brand.secondaryContent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("edit_client_${targetClient.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = brand.secondaryContent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar", color = brand.secondaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        onCloseDetail()
                        waitlistPreselectedClient = targetClient
                        showAddWaitlistDialog = true
                    },
                    border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("client_add_waitlist_${targetClient.id}")
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = StockAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.waitlist_add_short_cta), color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        onCloseDetail()
                        clientPendingDelete = targetClient
                    },
                    border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("delete_client_${targetClient.id}")
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar", color = brand.errorRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            if (isManager || canSellerRegisterReturn) {
                val returnableClientSales = sales.filter { s ->
                    s.clientId == targetClient.id &&
                        s.hasReturnableItems() &&
                        (isManager || s.sellerEmail.equals(session?.email, ignoreCase = true))
                }.take(5)
                if (returnableClientSales.isNotEmpty()) {
                    HorizontalDivider(color = brand.border)
                    Text(
                        text = stringResource(R.string.return_or_exchange_cta),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    returnableClientSales.forEach { saleItem ->
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${saleItem.shortReceiptCode()} • ${formatCurrency(saleItem.totalAmount)}",
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    )
                                    Text(
                                        text = formatDateTimeShort(saleItem.createdAtMs),
                                        color = brand.textMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        onCloseDetail()
                                        returnTargetSale = saleItem
                                    },
                                    border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("client_return_sale_btn_${saleItem.id}")
                                ) {
                                    Text(
                                        text = stringResource(R.string.return_or_exchange_cta),
                                        color = brand.accent,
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
        }
    }

    val splitDetailClient = selectedClientDetailId?.let { targetId ->
        clients.firstOrNull { it.id == targetId }
    }

    if (isSplitClientsMode) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(brand.background)
                .testTag("clients_split_container")
        ) {
            mainListContent(
                Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
            )
            VerticalDivider(color = brand.border)
            Surface(
                color = brand.surface,
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .testTag("clients_split_detail_pane")
            ) {
                if (splitDetailClient != null) {
                    renderClientDetailBody(
                        splitDetailClient,
                        Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(20.dp),
                        { /* Keep detail pane open in split layout until deleted or switched */ }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = brand.primaryContent.copy(alpha = 0.65f),
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = stringResource(R.string.clients_split_empty_hint),
                                color = brand.textMuted,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brand.background),
            contentAlignment = Alignment.TopCenter
        ) {
            mainListContent(
                Modifier
                    .fillMaxHeight()
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
            )
        }
    }

    val editingDeposit = depositDialogPreOrder
    if (editingDeposit != null) {
        DepositUpdateDialog(
            preOrder = editingDeposit,
            onDismiss = { depositDialogPreOrder = null },
            onSave = { amount, status ->
                viewModel.updatePreOrderDepositAndStatus(editingDeposit.id, amount, status)
                depositDialogPreOrder = null
            }
        )
    }

    val poToReassign = reassignPreOrderTarget
    if (poToReassign != null) {
        ReassignSellerDialog(
            title = "Reasignar Encargo",
            subtitle = "${poToReassign.quantity}x ${poToReassign.productName} • ${poToReassign.customerName}",
            members = activeMembers,
            includeGeneralPool = true,
            onDismiss = { reassignPreOrderTarget = null },
            onSelect = { targetMemberId ->
                viewModel.reassignPreOrder(poToReassign.id, targetMemberId)
                reassignPreOrderTarget = null
            }
        )
    }

    val clientToReassign = reassignClientTarget
    if (clientToReassign != null) {
        ReassignSellerDialog(
            title = "Reasignar Cliente",
            subtitle = if (clientToReassign.contact.isNotBlank()) "${clientToReassign.name} (${clientToReassign.contact})" else clientToReassign.name,
            members = activeMembers,
            includeGeneralPool = false,
            onDismiss = { reassignClientTarget = null },
            onSelect = { targetMemberId ->
                if (targetMemberId != null) {
                    viewModel.reassignClient(clientToReassign.id, targetMemberId)
                }
                reassignClientTarget = null
            }
        )
    }

    if (showClientDialog) {
        ClientEditorDialog(
            initial = editingClient,
            onDismiss = { showClientDialog = false },
            onSave = { name, contact, notes ->
                if (viewModel.saveClient(editingClient?.id, name, contact, notes)) {
                    showClientDialog = false
                }
            }
        )
    }

    val deletingClient = clientPendingDelete
    if (deletingClient != null) {
        AlertDialog(
            onDismissRequest = { clientPendingDelete = null },
            containerColor = brand.surface,
            title = {
                Text("Eliminar cliente", fontWeight = FontWeight.Bold, color = brand.textPrimary)
            },
            text = {
                Text(
                    text = "¿Eliminar a '${deletingClient.name}' de la lista de clientes?",
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteClient(deletingClient.id)
                        clientPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_client_button")
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { clientPendingDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }
    val detailClient = selectedClientDetailId?.let { targetId ->
        clients.firstOrNull { it.id == targetId }
    }
    if (!isSplitClientsMode && detailClient != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedClientDetailId = null },
            sheetState = sheetState,
            containerColor = brand.surface
        ) {
            renderClientDetailBody(
                detailClient,
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                { selectedClientDetailId = null }
            )
        }
    }

    val targetForCollection = collectionTargetSale
    if (targetForCollection != null) {
        RecordSalePaymentDialog(
            sale = targetForCollection,
            onDismiss = { collectionTargetSale = null },
            onConfirm = { amount, method, note ->
                if (viewModel.recordSaleCollection(targetForCollection.id, amount, method, note)) {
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
            canVoid = isManager,
            onDismiss = { paymentsHistorySale = null },
            onVoidPayment = { payment -> viewModel.voidSaleCollection(payment.id) },
            onRecordNewPayment = {
                paymentsHistorySale = null
                collectionTargetSale = latestSale
            }
        )
    }

    val deletingPreOrder = preOrderPendingDelete
    if (deletingPreOrder != null && isManager) {
        SinglePreOrderDeleteDialog(
            preOrder = deletingPreOrder,
            onDismiss = { preOrderPendingDelete = null },
            onConfirm = { disposition ->
                viewModel.deleteSinglePreOrder(deletingPreOrder.id, disposition)
                preOrderPendingDelete = null
            }
        )
    }

    val targetReturnSale = returnTargetSale
    if (targetReturnSale != null && (isManager || canSellerRegisterReturn)) {
        val variantsByProductId by viewModel.variantsByProductId.collectAsState()
        SaleReturnOrExchangeDialog(
            sale = targetReturnSale,
            products = products,
            returnWindowDays = store?.returnWindowDays ?: 30,
            showCommissionAdjustment = showCommissionInReturnDialog,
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

    if (showCleanupSheet && isManager) {
        CleanupPendingModalSheet(
            viewModel = viewModel,
            initialTabIndex = 0,
            onDismiss = {
                viewModel.resetPendingCleanupState()
                showCleanupSheet = false
            }
        )
    }

    if (showAddWaitlistDialog) {
        AddToWaitlistDialog(
            products = products,
            clients = clients,
            preselectedClient = waitlistPreselectedClient,
            onDismiss = {
                showAddWaitlistDialog = false
                waitlistPreselectedClient = null
            },
            onConfirm = { prodId, prodName, custName, custPhone, qty, cliId, note ->
                val ok = viewModel.addWaitlistEntry(
                    productId = prodId,
                    productNameSnapshot = prodName,
                    customerName = custName,
                    customerPhone = custPhone,
                    quantity = qty,
                    clientId = cliId,
                    note = note
                )
                if (ok) {
                    showAddWaitlistDialog = false
                    waitlistPreselectedClient = null
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DepositUpdateDialog(
    preOrder: KazitaPreOrder,
    onDismiss: () -> Unit,
    onSave: (Double, PreOrderStatus) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var amountText by rememberSaveable(preOrder.id) { mutableStateOf(preOrder.depositAmount.toInt().toString()) }
    var selectedStatus by rememberSaveable(preOrder.id) {
        mutableStateOf(
            if (preOrder.status == PreOrderStatus.PENDIENTE_SENA) PreOrderStatus.SENADO_EN_CONSULTA
            else preOrder.status
        )
    }
    val allocation = computePartialPaymentAllocation(
        totalAmount = preOrder.totalOrderAmount,
        paidAmount = amountText.toDoubleOrNull() ?: 0.0
    )

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Seña ($)", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = brand.textPrimary) },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    onSave(amountText.toDoubleOrNull() ?: preOrder.depositAmount, selectedStatus)
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar Seña", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    ) {
        Text(
            text = "${preOrder.customerName} • Total pedido ${formatCurrency(preOrder.totalOrderAmount)}",
            color = brand.textSecondary,
            fontSize = 12.5.sp
        )
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("Monto de seña ($)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
        PartialPaymentAllocationBanner(
            allocation = allocation,
            paidLabel = "Seña registrada",
            remainingLabel = "Saldo pendiente"
        )
        Text("Estado del encargo:", color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                PreOrderStatus.PENDIENTE_SENA,
                PreOrderStatus.SENADO_EN_CONSULTA,
                PreOrderStatus.STOCK_DISPONIBLE_AVISAR
            ).forEach { st ->
                FilterChip(
                    selected = selectedStatus == st,
                    onClick = { selectedStatus = st },
                    label = { Text(st.label, fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(st.badgeColorHex),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun ReassignSellerDialog(
    title: String,
    subtitle: String,
    members: List<StoreMember>,
    includeGeneralPool: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String?) -> Unit
) {
    val brand = LocalKazitaBrand.current
    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = brand.textPrimary)
                Text(subtitle, color = brand.textSecondary, fontSize = 12.sp)
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cerrar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
        }
    ) {
        if (includeGeneralPool) {
            OutlinedButton(
                onClick = { onSelect(GENERAL_POOL_SELLER_ID) },
                border = BorderStroke(1.dp, brand.warningAmber.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("assign_to_general_pool_option")
            ) {
                Text("Grupo General (Sin asignar)", color = brand.warningAmber, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
        members.forEach { member ->
            OutlinedButton(
                onClick = { onSelect(member.id) },
                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("assign_to_member_${member.id}")
            ) {
                Text(
                    text = "${sanitizeMemberDisplayName(member.name, member.email)} (${member.role.label} • ${member.effectiveSellerCode()})",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClientReactivationScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val clients by viewModel.activeStoreClients.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val discountCodes by viewModel.activeStoreDiscountCodes.collectAsState()
    val publicBaseUrl by viewModel.publicBaseUrl.collectAsState()

    var selectedRangeName by rememberSaveable { mutableStateOf(ClientReactivationRange.DAYS_30.name) }
    val selectedRange = runCatching { ClientReactivationRange.valueOf(selectedRangeName) }
        .getOrDefault(ClientReactivationRange.DAYS_30)
    var includeOfferOrCode by rememberSaveable { mutableStateOf(true) }

    val isManager = session?.role?.isStoreManager == true
    val isSeller = session?.role == KazitaRole.SELLER
    val nowMs = System.currentTimeMillis()

    BackHandler(onBack = onBack)

    val candidates = remember(clients, selectedRange, nowMs) {
        computeReactivationCandidates(
            clients = clients,
            range = selectedRange,
            nowMs = nowMs
        )
    }

    val topActiveOfferSummary = remember(products, nowMs) {
        products.firstOrNull { prod ->
            prod.active && prod.visible && prod.resolveEffectivePrice(nowMs).hasActiveOffer
        }?.let { prod ->
            val eff = prod.resolveEffectivePrice(nowMs)
            "${prod.name}: ${eff.activeLabel.ifBlank { "Oferta" }}"
        }.orEmpty()
    }
    val topActiveDiscountCode = remember(discountCodes, nowMs) {
        discountCodes.firstOrNull { dc ->
            dc.active &&
                (dc.endsAtMs <= 0L || dc.endsAtMs >= nowMs) &&
                (dc.maxUses <= 0 || dc.usedCount < dc.maxUses)
        }?.code.orEmpty()
    }
    val storeCatalogUrl = remember(store, publicBaseUrl) {
        val code = store?.effectiveStoreCode().orEmpty()
        val base = publicBaseUrl.trim().trimEnd('/')
        if (code.isNotBlank() && base.isNotBlank()) "$base/catalogo.html?store=$code" else ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 820.dp)
                .fillMaxWidth()
                .testTag("client_reactivation_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 88.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.reactivation_screen_subtitle),
                    color = brand.textMuted,
                    fontSize = 12.5.sp
                )
            }

            if (isSeller) {
                item {
                    Surface(
                        color = brand.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reactivation_seller_scope_hint")
                    ) {
                        Text(
                            text = stringResource(R.string.reactivation_seller_scope_hint),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClientReactivationRange.entries.forEach { range ->
                        val selected = selectedRange == range
                        FilterChip(
                            selected = selected,
                            onClick = { selectedRangeName = range.name },
                            label = {
                                Text(
                                    text = range.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reactivation_range_${range.name.lowercase()}")
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.reactivation_include_offer_toggle),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                )
                                val promoPreview = listOfNotNull(
                                    topActiveOfferSummary.takeIf { it.isNotBlank() },
                                    topActiveDiscountCode.takeIf { it.isNotBlank() }?.let { "Código $it" }
                                ).joinToString(" • ")
                                if (promoPreview.isNotBlank()) {
                                    Text(
                                        text = promoPreview,
                                        color = brand.textMuted,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Switch(
                                checked = includeOfferOrCode,
                                onCheckedChange = { includeOfferOrCode = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = brand.accent),
                                modifier = Modifier.testTag("reactivation_include_offer_toggle")
                            )
                        }
                        if (isManager) {
                            OutlinedButton(
                                onClick = { viewModel.recalculateClientsPurchaseStats() },
                                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("reactivation_recalculate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = brand.primaryContent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.reactivation_recalculate_button),
                                    color = brand.primaryContent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }

            if (candidates.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reactivation_empty_card")
                    ) {
                        Text(
                            text = stringResource(R.string.reactivation_empty_state),
                            color = brand.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(candidates, key = { it.client.id }) { item ->
                    val cli = item.client
                    val initial = cli.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "C"
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reactivation_card_${cli.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(brand.primary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initial,
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = cli.name,
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = cli.contact.ifBlank { "Sin teléfono" },
                                        color = brand.textMuted,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = if (item.isNeverPurchased) {
                                        brand.accent.copy(alpha = 0.16f)
                                    } else {
                                        StockAmber.copy(alpha = 0.16f)
                                    },
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = if (item.isNeverPurchased) {
                                            stringResource(R.string.reactivation_never_bought_badge)
                                        } else {
                                            "Hace ${item.daysSinceLastPurchase ?: 0} d"
                                        },
                                        color = if (item.isNeverPurchased) brand.accent else brand.warningAmber,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                val purchaseInfo = if (item.isNeverPurchased) {
                                    "Sin compras registradas todavía"
                                } else {
                                    "Última compra: ${formatShortDate(cli.lastPurchaseAtMs)} • Gastó ${formatCurrency(cli.totalSpent)}"
                                }
                                Text(
                                    text = purchaseInfo,
                                    color = brand.textSecondary,
                                    fontSize = 12.5.sp
                                )
                                if (cli.lastProductName.isNotBlank()) {
                                    Text(
                                        text = "Último producto: ${cli.lastProductName}",
                                        color = brand.textMuted,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val url = buildClientReactivationWhatsappUrl(
                                            rawPhone = cli.contact,
                                            clientName = cli.name,
                                            storeName = store?.name.orEmpty(),
                                            catalogUrl = storeCatalogUrl,
                                            activeOfferSummary = if (includeOfferOrCode) topActiveOfferSummary else "",
                                            discountCode = if (includeOfferOrCode) topActiveDiscountCode else ""
                                        )
                                        openSafeExternalUrl(context, url)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("reactivation_whatsapp_${cli.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.reactivation_whatsapp_cta),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.markClientReactivationContacted(cli.id) },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("reactivation_mark_contacted_${cli.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = brand.primaryContent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.reactivation_mark_contacted),
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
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

@androidx.compose.ui.tooling.preview.Preview(name = "Reactivation Card 360dp", showBackground = true, widthDp = 360)
@Composable
private fun ClientReactivationPreviewCard() {
    com.example.ui.theme.KazitaTheme(themeMode = com.example.ui.theme.ThemeMode.LIGHT) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LocalKazitaBrand.current.surface),
            border = BorderStroke(1.dp, LocalKazitaBrand.current.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Lucía Fernández", fontWeight = FontWeight.Bold, color = LocalKazitaBrand.current.textPrimary)
                Text("Hace 42 días • Gastó $75.000", fontSize = 12.5.sp, color = LocalKazitaBrand.current.textSecondary)
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                ) {
                    Text("Escribir por WhatsApp", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SinglePreOrderDeleteDialog(
    preOrder: KazitaPreOrder,
    onDismiss: () -> Unit,
    onConfirm: (PreOrderDepositDisposition) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var disposition by rememberSaveable(preOrder.id) {
        mutableStateOf(PreOrderDepositDisposition.RETURN_TO_CLIENT)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = {
            Text(
                text = stringResource(R.string.cleanup_delete_single_preorder),
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(
                        R.string.cleanup_delete_single_preorder_confirm,
                        "${preOrder.quantity}x ${preOrder.productName} (${preOrder.customerName})"
                    ),
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
                if (preOrder.depositAmount > 0.01) {
                    Surface(
                        color = StockAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Tiene seña de ${formatCurrency(preOrder.depositAmount)}. ¿Qué hacés con ese dinero?",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                            PreOrderDepositDisposition.entries.forEach { option ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { disposition = option }
                                        .padding(horizontal = 4.dp)
                                        .testTag("single_preorder_deposit_${option.name}")
                                ) {
                                    RadioButton(
                                        selected = disposition == option,
                                        onClick = { disposition = option }
                                    )
                                    Text(
                                        text = option.label,
                                        color = brand.textPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(disposition) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_single_preorder_button")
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CleanupPendingModalSheet(
    viewModel: KazitaViewModel,
    initialTabIndex: Int = 0,
    onDismiss: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val session by viewModel.sessionUser.collectAsState()
    val preOrders by viewModel.activeStorePreOrders.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val failedOfflineSales by viewModel.failedOfflineSales.collectAsState()
    val cleanupState by viewModel.pendingCleanupState.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    if (!isManager) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }

    var selectedTab by rememberSaveable { mutableStateOf(initialTabIndex.coerceIn(0, 1)) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedAgeFilter by rememberSaveable { mutableStateOf(PreOrderCleanupAgeFilter.ALL) }
    var onlyWithoutDeposit by rememberSaveable { mutableStateOf(false) }
    var includeCreditSales by rememberSaveable { mutableStateOf(false) }
    var depositDisposition by rememberSaveable { mutableStateOf(PreOrderDepositDisposition.RETURN_TO_CLIENT) }
    var returnStockToInventory by rememberSaveable { mutableStateOf(true) }

    var selectedPreOrderIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var selectedSaleCandidateIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var showConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var typedConfirmText by rememberSaveable { mutableStateOf("") }

    val unsoldPreOrders = remember(preOrders, selectedAgeFilter, onlyWithoutDeposit, searchQuery) {
        filterUnsoldPreOrdersForCleanup(
            preOrders = preOrders,
            ageFilter = selectedAgeFilter,
            onlyWithoutDeposit = onlyWithoutDeposit,
            query = searchQuery
        )
    }
    val allUnsoldPreOrdersCount = remember(preOrders) {
        preOrders.count { it.status != PreOrderStatus.ENTREGADO }
    }

    val saleCandidates = remember(sales, failedOfflineSales, includeCreditSales, searchQuery) {
        classifySalesForCleanup(
            sales = sales,
            failedOfflineSales = failedOfflineSales,
            includeOnCreditBalanceSales = includeCreditSales,
            query = searchQuery
        )
    }
    val allSafeIncompleteCount = remember(sales, failedOfflineSales) {
        classifySalesForCleanup(
            sales = sales,
            failedOfflineSales = failedOfflineSales,
            includeOnCreditBalanceSales = false,
            query = ""
        ).size
    }

    val selectedPreOrderSet = remember(selectedPreOrderIds) { selectedPreOrderIds.toSet() }
    val selectedSaleSet = remember(selectedSaleCandidateIds) { selectedSaleCandidateIds.toSet() }

    val chosenPreOrders = remember(preOrders, selectedPreOrderSet) {
        preOrders.filter { it.id in selectedPreOrderSet && it.status != PreOrderStatus.ENTREGADO }
    }
    val chosenSales = remember(sales, failedOfflineSales, selectedSaleSet) {
        classifySalesForCleanup(
            sales = sales,
            failedOfflineSales = failedOfflineSales,
            includeOnCreditBalanceSales = true,
            query = ""
        ).filter { it.id in selectedSaleSet }
    }

    val totalSelectedCount = chosenPreOrders.size + chosenSales.size
    val totalSelectedAmount = chosenPreOrders.sumOf { it.totalOrderAmount.coerceAtLeast(0.0) } +
        chosenSales.sumOf { it.totalAmount.coerceAtLeast(0.0) }
    val selectedDepositsTotal = chosenPreOrders.sumOf { it.depositAmount.coerceAtLeast(0.0) }
    val selectedCloudSales = remember(chosenSales) { chosenSales.mapNotNull { it.cloudSale } }
    val selectedOfflineSales = remember(chosenSales) { chosenSales.mapNotNull { it.failedOfflineSale } }
    val hasCreditOrPaidWarning = remember(chosenSales) {
        chosenSales.any { it.category == IncompleteSaleCategory.ON_CREDIT_BALANCE || it.hasRecordedPayments }
    }

    LaunchedEffect(cleanupState) {
        if (cleanupState is PendingCleanupState.Success) {
            selectedPreOrderIds = emptyList()
            selectedSaleCandidateIds = emptyList()
            typedConfirmText = ""
            showConfirmDialog = false
            viewModel.resetPendingCleanupState()
            onDismiss()
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = {
            if (cleanupState !is PendingCleanupState.Running) {
                onDismiss()
            }
        },
        sheetState = sheetState,
        containerColor = brand.surface,
        modifier = Modifier.testTag("cleanup_pending_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.cleanup_pending_sheet_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = stringResource(R.string.cleanup_pending_sheet_subtitle),
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = { if (cleanupState !is PendingCleanupState.Running) onDismiss() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = brand.textMuted)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = {
                        Text(
                            text = stringResource(R.string.cleanup_tab_preorders, allUnsoldPreOrdersCount),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cleanup_tab_preorders")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = {
                        Text(
                            text = stringResource(R.string.cleanup_tab_sales, allSafeIncompleteCount),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cleanup_tab_sales")
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.cleanup_search_placeholder), fontSize = 12.5.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = brand.textMuted) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", tint = brand.textMuted)
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("cleanup_search_input")
            )

            if (selectedTab == 0) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PreOrderCleanupAgeFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedAgeFilter == filter,
                            onClick = { selectedAgeFilter = filter },
                            label = { Text(filter.label, fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.accent,
                                selectedLabelColor = brand.onAccent
                            ),
                            modifier = Modifier.testTag("cleanup_age_filter_${filter.name}")
                        )
                    }
                    FilterChip(
                        selected = onlyWithoutDeposit,
                        onClick = { onlyWithoutDeposit = !onlyWithoutDeposit },
                        label = {
                            Text(
                                text = stringResource(R.string.cleanup_filter_without_deposit),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StockAmber,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("cleanup_filter_without_deposit")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${unsoldPreOrders.size} encargo(s) visible(s)",
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                    TextButton(
                        onClick = {
                            val visibleIds = unsoldPreOrders.map { it.id }
                            val allSelected = visibleIds.isNotEmpty() && visibleIds.all { it in selectedPreOrderSet }
                            selectedPreOrderIds = if (allSelected) {
                                selectedPreOrderIds.filterNot { it in visibleIds }
                            } else {
                                (selectedPreOrderIds + visibleIds).distinct()
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("cleanup_preorders_select_all")
                    ) {
                        val allSelected = unsoldPreOrders.isNotEmpty() && unsoldPreOrders.all { it.id in selectedPreOrderSet }
                        Text(
                            text = stringResource(if (allSelected) R.string.cleanup_clear_selection else R.string.cleanup_select_all),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = includeCreditSales,
                        onClick = { includeCreditSales = !includeCreditSales },
                        label = {
                            Text(
                                text = stringResource(R.string.cleanup_filter_include_credit),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StockAmber,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("cleanup_include_credit_chip")
                    )
                }
                if (includeCreditSales) {
                    Surface(
                        color = StockAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = StockAmber, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.cleanup_credit_warning),
                                color = brand.textPrimary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${saleCandidates.size} venta(s) listada(s)",
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                    TextButton(
                        onClick = {
                            val safeIds = saleCandidates.filter { it.isSafeToPreselect }.map { it.id }
                            val allSafeSelected = safeIds.isNotEmpty() && safeIds.all { it in selectedSaleSet }
                            selectedSaleCandidateIds = if (allSafeSelected) {
                                selectedSaleCandidateIds.filterNot { it in safeIds }
                            } else {
                                (selectedSaleCandidateIds + safeIds).distinct()
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("cleanup_sales_select_all")
                    ) {
                        val safeIds = saleCandidates.filter { it.isSafeToPreselect }.map { it.id }
                        val allSafeSelected = safeIds.isNotEmpty() && safeIds.all { it in selectedSaleSet }
                        Text(
                            text = stringResource(if (allSafeSelected) R.string.cleanup_clear_selection else R.string.cleanup_select_all),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedTab == 0) {
                    if (unsoldPreOrders.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.cleanup_empty_preorders),
                                color = brand.textMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 18.dp)
                            )
                        }
                    } else {
                        items(unsoldPreOrders, key = { "cl_po_${it.id}" }) { po ->
                            val checked = po.id in selectedPreOrderSet
                            val ageDays = ((System.currentTimeMillis() - po.createdAtMs).coerceAtLeast(0L) / MILLIS_PER_DAY).toInt()
                            Surface(
                                color = if (checked) brand.errorRed.copy(alpha = 0.08f) else brand.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (checked) brand.errorRed else brand.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedPreOrderIds = if (checked) {
                                            selectedPreOrderIds.filterNot { it == po.id }
                                        } else {
                                            selectedPreOrderIds + po.id
                                        }
                                    }
                                    .testTag("cleanup_preorder_item_${po.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { isNowChecked ->
                                            selectedPreOrderIds = if (isNowChecked) {
                                                (selectedPreOrderIds + po.id).distinct()
                                            } else {
                                                selectedPreOrderIds.filterNot { it == po.id }
                                            }
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${po.quantity}x ${po.productName}",
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${po.customerName} · ${po.status.label.substringBefore(" /")} · ${ageDays}d",
                                            color = brand.textMuted,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatCurrency(po.totalOrderAmount),
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                        if (po.depositAmount > 0.01) {
                                            Text(
                                                text = "Seña ${formatCurrency(po.depositAmount)}",
                                                color = brand.positiveGreen,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        } else {
                                            Text(
                                                text = "Sin seña",
                                                color = StockAmber,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (saleCandidates.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.cleanup_empty_sales),
                                color = brand.textMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 18.dp)
                            )
                        }
                    } else {
                        items(saleCandidates, key = { "cl_sale_${it.id}" }) { cand ->
                            val checked = cand.id in selectedSaleSet
                            Surface(
                                color = if (checked) brand.errorRed.copy(alpha = 0.08f) else brand.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (checked) brand.errorRed else brand.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedSaleCandidateIds = if (checked) {
                                            selectedSaleCandidateIds.filterNot { it == cand.id }
                                        } else {
                                            selectedSaleCandidateIds + cand.id
                                        }
                                    }
                                    .testTag("cleanup_sale_item_${cand.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { isNowChecked ->
                                            selectedSaleCandidateIds = if (isNowChecked) {
                                                (selectedSaleCandidateIds + cand.id).distinct()
                                            } else {
                                                selectedSaleCandidateIds.filterNot { it == cand.id }
                                            }
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = cand.title,
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = cand.subtitle,
                                            color = brand.textMuted,
                                            fontSize = 11.5.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatCurrency(cand.totalAmount),
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                        if (cand.hasRecordedPayments) {
                                            Text(
                                                text = "Cobrado ${formatCurrency(cand.amountPaid)}",
                                                color = StockAmber,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = brand.border)

            if (selectedDepositsTotal > 0.01) {
                Surface(
                    color = StockAmber.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${stringResource(R.string.cleanup_deposit_question)} (Total señas: ${formatCurrency(selectedDepositsTotal)})",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PreOrderDepositDisposition.entries.forEach { option ->
                                FilterChip(
                                    selected = depositDisposition == option,
                                    onClick = { depositDisposition = option },
                                    label = { Text(option.label, fontSize = 11.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = brand.primary,
                                        selectedLabelColor = brand.onPrimary
                                    ),
                                    modifier = Modifier.testTag("cleanup_deposit_choice_${option.name}")
                                )
                            }
                        }
                    }
                }
            }

            if (selectedCloudSales.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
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
                        checked = returnStockToInventory,
                        onCheckedChange = { returnStockToInventory = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = brand.accent),
                        modifier = Modifier.testTag("cleanup_return_stock_switch")
                    )
                }
            }

            when (val state = cleanupState) {
                is PendingCleanupState.Running -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = {
                                if (state.totalCount > 0) state.processedCount.toFloat() / state.totalCount.toFloat() else 0f
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = stringResource(
                                R.string.cleanup_progress_running,
                                state.processedCount,
                                state.totalCount,
                                (state.currentBatchIndex + 1).coerceAtMost(state.totalBatches.coerceAtLeast(1)),
                                state.totalBatches.coerceAtLeast(1)
                            ),
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                is PendingCleanupState.Failed -> {
                    Surface(
                        color = brand.errorRed.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.errorRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = state.errorMessage,
                                color = brand.errorRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Button(
                                onClick = { viewModel.retryPendingCleanup() },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("cleanup_retry_button")
                            ) {
                                Text(stringResource(R.string.cleanup_retry_button), color = brand.onAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                else -> Unit
            }

            if (totalSelectedCount > 0) {
                Text(
                    text = "Seleccionados: $totalSelectedCount · Total ${formatCurrency(totalSelectedAmount)}",
                    color = brand.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                )
            }

            Button(
                onClick = {
                    typedConfirmText = ""
                    showConfirmDialog = true
                },
                enabled = totalSelectedCount > 0 && cleanupState !is PendingCleanupState.Running,
                colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("cleanup_confirm_open_button")
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.cleanup_confirm_cta, totalSelectedCount),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showConfirmDialog) {
        val needsTyped = requiresTypedCleanupConfirmation(totalSelectedCount)
        val confirmEnabled = !needsTyped || isValidCleanupConfirmationText(typedConfirmText)
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = brand.surface,
            title = {
                Text(
                    text = stringResource(R.string.cleanup_confirm_cta, totalSelectedCount),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = buildString {
                            if (chosenPreOrders.isNotEmpty()) {
                                append("• ${chosenPreOrders.size} encargo(s) no vendido(s)")
                                if (selectedDepositsTotal > 0.01) {
                                    append(" (${depositDisposition.label}: ${formatCurrency(selectedDepositsTotal)})")
                                }
                                append("\n")
                            }
                            if (chosenSales.isNotEmpty()) {
                                append("• ${chosenSales.size} venta(s)")
                                if (selectedCloudSales.isNotEmpty()) {
                                    append(if (returnStockToInventory) " devolviendo stock" else " sin devolver stock")
                                }
                            }
                        },
                        color = brand.textSecondary,
                        fontSize = 13.sp
                    )
                    if (hasCreditOrPaidWarning) {
                        Surface(
                            color = brand.errorRed.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, brand.errorRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Atención: incluiste ventas con cobros o saldo a cuenta. Al borrarlas se eliminan sus pagos y se descuenta su deuda del cliente.",
                                color = brand.errorRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    if (needsTyped) {
                        Text(
                            text = stringResource(R.string.cleanup_typed_confirm_hint, totalSelectedCount),
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        OutlinedTextField(
                            value = typedConfirmText,
                            onValueChange = { typedConfirmText = it },
                            label = { Text(stringResource(R.string.cleanup_typed_confirm_label)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cleanup_typed_confirm_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        viewModel.cleanupPendingItems(
                            preOrderIds = chosenPreOrders.map { it.id },
                            cloudSaleIds = selectedCloudSales.map { it.id },
                            failedOfflineSaleIds = selectedOfflineSales.map { it.localId },
                            depositDisposition = depositDisposition,
                            returnStockToInventory = returnStockToInventory
                        )
                    },
                    enabled = confirmEnabled,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cleanup_final_confirm_button")
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }
}



