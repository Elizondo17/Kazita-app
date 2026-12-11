package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GENERAL_POOL_SELLER_ID
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.PreOrderStatus
import com.example.data.model.StoreClient
import com.example.data.model.StoreMember
import com.example.data.model.buildDebtReminderWhatsappUrl
import com.example.data.model.computePartialPaymentAllocation
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.ClientEditorDialog
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.PartialPaymentAllocationBanner
import com.example.ui.components.RecordSalePaymentDialog
import com.example.ui.components.SalePaymentsHistoryDialog
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.components.openWhatsAppChat
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

enum class PreOrderSectionTab {
    PREORDERS,
    CLIENTS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreOrdersScreen(
    viewModel: KazitaViewModel,
    activeSection: PreOrderSectionTab = PreOrderSectionTab.PREORDERS,
    onSelectSection: ((PreOrderSectionTab) -> Unit)? = null
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val preOrders by viewModel.activeStorePreOrders.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val clients by viewModel.activeStoreClients.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val publicCatalogOrders by viewModel.activePublicCatalogOrders.collectAsState()
    val receivableRows by viewModel.activeReceivableRows.collectAsState()
    val salePayments by viewModel.salePayments.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    val isSeller = session?.role == KazitaRole.SELLER
    val activeMembers = remember(members) { members.filter { it.active } }
    val pendingWebOrders = remember(publicCatalogOrders, preOrders) {
        val importedIds = preOrders.map { it.id }.toSet()
        publicCatalogOrders.filter { "po_pub_${it.id}" !in importedIds }
    }

    var localTab by rememberSaveable { mutableStateOf(activeSection) }
    LaunchedEffect(activeSection) {
        localTab = activeSection
    }
    val activeTab = if (onSelectSection != null) activeSection else localTab
    val setActiveTab: (PreOrderSectionTab) -> Unit = { next ->
        localTab = next
        onSelectSection?.invoke(next)
    }
    var selectedStatus by rememberSaveable { mutableStateOf<PreOrderStatus?>(null) }
    var onlyGeneralPool by rememberSaveable { mutableStateOf(false) }

    var depositDialogPreOrder by remember { mutableStateOf<KazitaPreOrder?>(null) }
    var reassignPreOrderTarget by remember { mutableStateOf<KazitaPreOrder?>(null) }
    var showClientDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<StoreClient?>(null) }
    var reassignClientTarget by remember { mutableStateOf<StoreClient?>(null) }
    var clientPendingDelete by remember { mutableStateOf<StoreClient?>(null) }
    var collectionTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var paymentsHistorySale by remember { mutableStateOf<KazitaSale?>(null) }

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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .imePadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = rememberImeSafeListBottomPadding(extraBottom = 88.dp)
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section switcher: Encargos vs Clientes
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeTab == PreOrderSectionTab.PREORDERS,
                    onClick = { setActiveTab(PreOrderSectionTab.PREORDERS) },
                    label = { Text("Encargos (${preOrders.size})", fontWeight = FontWeight.Bold) },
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
                    label = { Text("Clientes (${clients.size})", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_clients_list")
                )
            }
        }

        if (activeTab == PreOrderSectionTab.PREORDERS) {
            item {
                Surface(
                    color = StockAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preorders_deposit_policy_banner")
                ) {
                    Text(
                        text = "Política de Encargos: todos los encargos requieren previa seña para confirmar reserva o reposición.",
                        color = brand.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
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
                                    text = "Vendedor: ${sanitizeMemberDisplayName(po.sellerName)}" + if (po.sourceRaw == "PUBLIC_WEB") " • Web" else "",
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
        } else {
            // CLIENTS TAB (Fase 6B: Seller-isolated vs Store-wide for Managers)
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
                            text = if (isSeller) "Solo ves y gestionas tus propios clientes." else "Puedes reasignar clientes entre vendedores.",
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

            if (clients.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No hay clientes registrados todavía. Se crean automáticamente al registrar encargos o con 'Nuevo'.",
                            color = brand.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(clients, key = { it.id }) { cli ->
                    val receivableRow = receivableRows.firstOrNull { it.client.id == cli.id }
                    val pendingBalance = receivableRow?.totalPendingBalance ?: cli.creditBalance.coerceAtLeast(0.0)
                    val firstUnpaidSale = receivableRow?.unpaidSales?.firstOrNull()
                    val latestClientSale = sales.firstOrNull { it.clientId == cli.id }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(
                            width = if (pendingBalance > 0.01) 1.3.dp else 1.dp,
                            color = if (pendingBalance > 0.01) StockAmber.copy(alpha = 0.7f) else brand.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_card_${cli.id}")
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
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = brand.accent, modifier = Modifier.size(20.dp))
                                    Column {
                                        Text(cli.name, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        if (cli.contact.isNotBlank()) {
                                            Text(cli.contact, color = brand.textSecondary, fontSize = 12.5.sp)
                                        }
                                    }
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
                                        color = if (pendingBalance > 0.01) StockAmber else brand.positiveGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingClient = cli
                                        showClientDialog = true
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("edit_client_${cli.id}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar cliente", tint = brand.secondaryContent)
                                }
                                IconButton(
                                    onClick = { clientPendingDelete = cli },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("delete_client_${cli.id}")
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar cliente", tint = brand.errorRed)
                                }
                            }
                            Text(
                                text = "Vendedor: ${sanitizeMemberDisplayName(cli.sellerName)} • ${cli.preOrderCount} encargo(s)" +
                                    if (receivableRow != null) " • ${receivableRow.unpaidSales.size} venta(s) con saldo (desde ${formatShortDate(receivableRow.oldestUnpaidAtMs)})" else "",
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                            if (cli.notes.isNotBlank()) {
                                Text(cli.notes, color = brand.textSecondary, fontSize = 12.sp)
                            }
                            if (cli.reassignedBy.isNotBlank()) {
                                Text(
                                    text = "Reasignado por ${cli.reassignedBy}",
                                    color = brand.textMuted,
                                    fontSize = 10.5.sp
                                )
                            }
                            if (pendingBalance > 0.01 && firstUnpaidSale != null) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { collectionTargetSale = firstUnpaidSale },
                                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("client_collect_${cli.id}")
                                    ) {
                                        Icon(Icons.Default.Payments, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.sale_record_collection_button),
                                            color = brand.onAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.loadPaymentsForSale(firstUnpaidSale.id)
                                            paymentsHistorySale = firstUnpaidSale
                                        },
                                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("client_payments_history_${cli.id}")
                                    ) {
                                        Icon(Icons.Default.History, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Cobros", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                    }
                                }
                            } else if (latestClientSale != null && (latestClientSale.resolvedBalancePending() > 0.01 || latestClientSale.resolvedAmountPaid() > 0.01)) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.loadPaymentsForSale(latestClientSale.id)
                                        paymentsHistorySale = latestClientSale
                                    },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("client_payments_history_${cli.id}")
                                ) {
                                    Icon(Icons.Default.History, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.sale_payments_history_title), color = brand.primaryContent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (pendingBalance > 0.01 && receivableRow != null) {
                                            val url = buildDebtReminderWhatsappUrl(
                                                storeName = store?.name.orEmpty(),
                                                clientName = cli.name,
                                                rawPhone = cli.contact,
                                                pendingBalance = pendingBalance
                                            )
                                            if (!url.isNullOrBlank()) {
                                                openSafeExternalUrl(context, url)
                                            }
                                        } else {
                                            openWhatsAppChat(
                                                context,
                                                cli.contact,
                                                "Hola ${cli.name}, ¡te escribimos de ${store?.name ?: "Kazita"}!"
                                            )
                                        }
                                    },
                                    enabled = cli.contact.isNotBlank(),
                                    border = BorderStroke(
                                        1.dp,
                                        if (cli.contact.isNotBlank()) WhatsAppGreen.copy(alpha = 0.7f) else brand.border
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("client_whatsapp_${cli.id}")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        tint = if (cli.contact.isNotBlank()) WhatsAppGreen else brand.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = when {
                                            cli.contact.isBlank() -> "Sin teléfono"
                                            pendingBalance > 0.01 -> "Recordar"
                                            else -> "WhatsApp"
                                        },
                                        color = if (cli.contact.isNotBlank()) WhatsAppGreen else brand.textMuted,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                if (isManager) {
                                    OutlinedButton(
                                        onClick = { reassignClientTarget = cli },
                                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("reassign_client_${cli.id}")
                                    ) {
                                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reasignar", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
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
                border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("assign_to_general_pool_option")
            ) {
                Text("Grupo General (Sin asignar)", color = StockAmber, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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

