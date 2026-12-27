package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.model.KazitaSale
import com.example.data.model.ReceivableClientRow
import com.example.data.model.ReceivableSortOrder
import com.example.data.model.UNASSIGNED_RECEIVABLE_PREFIX
import com.example.data.model.buildDebtReminderWhatsappUrl
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.ClientEditorDialog
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.RecordSalePaymentDialog
import com.example.ui.components.SalePaymentsHistoryDialog
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.components.rememberPhoneContactPickerLauncher
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.QrCode2
import com.example.data.model.InstallmentFilter
import com.example.data.model.nextUnpaidInstallment
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountsReceivableScreen(
    viewModel: KazitaViewModel,
    initialShowInstallments: Boolean = false,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val clients by viewModel.activeStoreClients.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val receivableRows by viewModel.activeReceivableRows.collectAsState()
    val salePayments by viewModel.salePayments.collectAsState()
    val paymentInfo by viewModel.activeStorePaymentInfo.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    var showInstallmentsTab by rememberSaveable(initialShowInstallments) { mutableStateOf(initialShowInstallments) }
    var installmentFilterName by rememberSaveable { mutableStateOf(InstallmentFilter.TODAY.name) }
    val installmentFilter = runCatching { InstallmentFilter.valueOf(installmentFilterName) }.getOrDefault(InstallmentFilter.TODAY)
    var sortOrderName by rememberSaveable { mutableStateOf(ReceivableSortOrder.HIGHEST_BALANCE.name) }
    val sortOrder = runCatching { ReceivableSortOrder.valueOf(sortOrderName) }.getOrDefault(ReceivableSortOrder.HIGHEST_BALANCE)
    var sellerFilterId by rememberSaveable { mutableStateOf<String?>(null) }

    var collectionTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var installmentPlanTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var quickPayState by remember { mutableStateOf<Triple<KazitaSale, Double, String>?>(null) }
    var paymentsHistorySale by remember { mutableStateOf<KazitaSale?>(null) }
    var assignClientTargetRow by remember { mutableStateOf<ReceivableClientRow?>(null) }
    var createClientTargetRow by remember { mutableStateOf<ReceivableClientRow?>(null) }
    var addPhoneTargetRow by remember { mutableStateOf<ReceivableClientRow?>(null) }

    BackHandler(onBack = onBack)

    val filteredSortedRows = remember(receivableRows, sortOrder, sellerFilterId) {
        val scoped = receivableRows.filter { row ->
            sellerFilterId == null ||
                row.client.sellerId == sellerFilterId ||
                row.unpaidSales.any { it.sellerId == sellerFilterId }
        }
        when (sortOrder) {
            ReceivableSortOrder.HIGHEST_BALANCE -> scoped.sortedByDescending { it.totalPendingBalance }
            ReceivableSortOrder.OLDEST_DEBT -> scoped.sortedBy { it.oldestUnpaidAtMs }
        }
    }

    val totalReceivable = filteredSortedRows.sumOf { it.totalPendingBalance }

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
                .testTag("accounts_receivable_screen"),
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
                text = stringResource(R.string.receivables_screen_subtitle),
                color = brand.textMuted,
                fontSize = 12.5.sp
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showInstallmentsTab,
                    onClick = { showInstallmentsTab = false },
                    label = { Text("Saldos", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("receivables_tab_balances")
                )
                FilterChip(
                    selected = showInstallmentsTab,
                    onClick = { showInstallmentsTab = true },
                    label = { Text(stringResource(R.string.installments_tab_label), fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("receivables_tab_installments")
                )
            }
        }

        if (showInstallmentsTab) {
            item {
                InstallmentsSectionContent(
                    sales = sales,
                    allPayments = salePayments,
                    storeName = store?.name.orEmpty(),
                    bankAlias = paymentInfo.alias,
                    filter = installmentFilter,
                    onFilterChange = { installmentFilterName = it.name },
                    onCollectSale = { collectionTargetSale = it },
                    onShowQuickPay = { sale, amount, refLabel ->
                        quickPayState = Triple(sale, amount, refLabel)
                    }
                )
            }
        } else {

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("receivables_total_kpi")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.receivables_total_kpi), color = brand.textMuted, fontSize = 11.5.sp)
                        Text(formatCurrency(totalReceivable), color = brand.warningAmber, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("receivables_debtors_kpi")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.receivables_debtors_kpi), color = brand.textMuted, fontSize = 11.5.sp)
                        Text("${filteredSortedRows.size}", color = brand.primaryContent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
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
                    selected = sortOrder == ReceivableSortOrder.HIGHEST_BALANCE,
                    onClick = { sortOrderName = ReceivableSortOrder.HIGHEST_BALANCE.name },
                    label = { Text(stringResource(R.string.receivables_sort_highest), fontSize = 12.sp, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("receivables_sort_highest")
                )
                FilterChip(
                    selected = sortOrder == ReceivableSortOrder.OLDEST_DEBT,
                    onClick = { sortOrderName = ReceivableSortOrder.OLDEST_DEBT.name },
                    label = { Text(stringResource(R.string.receivables_sort_oldest), fontSize = 12.sp, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("receivables_sort_oldest")
                )
                if (isManager && members.size > 1) {
                    FilterChip(
                        selected = sellerFilterId == null,
                        onClick = { sellerFilterId = null },
                        label = { Text("Todos", fontSize = 12.sp, maxLines = 1, softWrap = false) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    members.filter { it.active }.forEach { member ->
                        FilterChip(
                            selected = sellerFilterId == member.id,
                            onClick = { sellerFilterId = member.id },
                            label = { Text(sanitizeMemberDisplayName(member.name, member.email), fontSize = 12.sp, maxLines = 1, softWrap = false) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        if (filteredSortedRows.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("receivables_empty_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.positiveGreen, modifier = Modifier.size(36.dp))
                        Text(
                            text = stringResource(R.string.receivables_empty_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = stringResource(R.string.receivables_empty_body),
                            color = brand.textMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(filteredSortedRows, key = { it.client.id }) { row ->
                val cli = row.client
                val targetSale = row.unpaidSales.firstOrNull()
                val isUnassignedRow = cli.id.startsWith(UNASSIGNED_RECEIVABLE_PREFIX)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.2.dp, StockAmber.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("receivable_card_${cli.id}")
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
                                        Text(cli.contact, color = brand.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                            Surface(
                                color = StockAmber.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = formatCurrency(row.totalPendingBalance),
                                    color = brand.warningAmber,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (row.unpaidSales.isNotEmpty()) {
                            val codes = row.unpaidSales.take(3).joinToString(", ") { it.shortReceiptCode() }
                            Text(
                                text = "Comprobantes: $codes • Más antiguo: ${formatShortDate(row.oldestUnpaidAtMs)}",
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (targetSale != null) {
                                Button(
                                    onClick = { collectionTargetSale = targetSale },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("receivable_collect_${cli.id}")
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
                                        viewModel.loadPaymentsForSale(targetSale.id)
                                        paymentsHistorySale = targetSale
                                    },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("receivable_history_${cli.id}")
                                ) {
                                    Icon(Icons.Default.History, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cobros", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                                val canEditPlan = isManager || (
                                    targetSale.sellerEmail.equals(session?.email.orEmpty(), ignoreCase = true) &&
                                        targetSale.installmentPlan == null
                                )
                                if (canEditPlan) {
                                    OutlinedButton(
                                        onClick = { installmentPlanTargetSale = targetSale },
                                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("receivable_installments_${cli.id}")
                                    ) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (targetSale.installmentPlan == null) stringResource(R.string.installments_convert_button) else "Editar cuotas",
                                            color = brand.primaryContent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        val suggested = nextUnpaidInstallment(targetSale, salePayments)?.remainingAmount
                                            ?: row.totalPendingBalance
                                        quickPayState = Triple(targetSale, suggested, "Saldo ${targetSale.shortReceiptCode()}")
                                    },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("receivable_quick_pay_${cli.id}")
                                ) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.quick_pay_show_button_short), color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                            }
                            if (isUnassignedRow && row.unpaidSales.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { assignClientTargetRow = row },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("receivable_assign_client_${cli.id}")
                                ) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.receivables_assign_client_button),
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        if (cli.contact.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val url = buildDebtReminderWhatsappUrl(
                                        storeName = store?.name.orEmpty(),
                                        clientName = cli.name,
                                        rawPhone = cli.contact,
                                        pendingBalance = row.totalPendingBalance,
                                        bankAlias = paymentInfo.alias,
                                        holderName = paymentInfo.holderName
                                    )
                                    if (!url.isNullOrBlank()) {
                                        openSafeExternalUrl(context, url)
                                    }
                                },
                                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("receivable_whatsapp_${cli.id}")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.receivables_remind_whatsapp_button),
                                    color = WhatsAppGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { addPhoneTargetRow = row },
                                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("receivable_add_phone_${cli.id}")
                            ) {
                                Icon(
                                    Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = brand.primaryContent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.receivables_add_phone_button),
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

    val targetForCollection = collectionTargetSale
    if (targetForCollection != null) {
        val suggested = nextUnpaidInstallment(targetForCollection, salePayments)?.remainingAmount
        RecordSalePaymentDialog(
            sale = targetForCollection,
            suggestedAmount = suggested,
            onShowQuickPay = {
                val amt = suggested ?: targetForCollection.resolvedBalancePending()
                collectionTargetSale = null
                quickPayState = Triple(targetForCollection, amt, "Pago ${targetForCollection.shortReceiptCode()}")
            },
            onDismiss = { collectionTargetSale = null },
            onConfirm = { amount, method, note ->
                if (viewModel.recordSaleCollection(targetForCollection.id, amount, method, note)) {
                    collectionTargetSale = null
                }
            }
        )
    }

    val targetForInstallments = installmentPlanTargetSale
    if (targetForInstallments != null) {
        InstallmentPlanDialog(
            sale = targetForInstallments,
            onDismiss = { installmentPlanTargetSale = null },
            onConfirm = { count, firstDueAtMs, frequency, downPayment, surchargeAmount ->
                if (viewModel.saveSaleInstallmentPlan(
                        saleId = targetForInstallments.id,
                        count = count,
                        firstDueAtMs = firstDueAtMs,
                        frequency = frequency,
                        downPayment = downPayment,
                        surchargeAmount = surchargeAmount
                    )
                ) {
                    installmentPlanTargetSale = null
                }
            }
        )
    }

    val qp = quickPayState
    if (qp != null) {
        QuickPayFullscreenDialog(
            paymentInfo = paymentInfo,
            storeName = store?.name.orEmpty(),
            amount = qp.second,
            referenceLabel = qp.third,
            clientPhone = qp.first.clientPhone,
            onDismiss = { quickPayState = null },
            onMarkPaid = {
                val saleToCollect = qp.first
                quickPayState = null
                collectionTargetSale = saleToCollect
            }
        )
    }

    val assignTarget = assignClientTargetRow
    if (assignTarget != null) {
        KazitaFormDialog(
            onDismissRequest = { assignClientTargetRow = null },
            title = {
                Text(
                    text = stringResource(R.string.receivables_assign_client_title),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            buttons = {
                TextButton(
                    onClick = { assignClientTargetRow = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cerrar", color = brand.textMuted)
                }
            }
        ) {
            Button(
                onClick = {
                    val rowToCreate = assignTarget
                    assignClientTargetRow = null
                    createClientTargetRow = rowToCreate
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("receivables_new_client_for_sale_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("+ Nuevo cliente", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
            if (clients.isEmpty()) {
                Text(
                    text = "Todavía no tenés clientes guardados.",
                    color = brand.textMuted,
                    fontSize = 12.5.sp
                )
            } else {
                clients.forEach { existingClient ->
                    OutlinedButton(
                        onClick = {
                            if (viewModel.assignClientToReceivableSales(assignTarget.unpaidSales.map { it.id }, existingClient.id)) {
                                assignClientTargetRow = null
                            }
                        },
                        border = BorderStroke(1.dp, brand.border),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("receivables_pick_client_${existingClient.id}")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(existingClient.name, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            if (existingClient.contact.isNotBlank()) {
                                Text(existingClient.contact, color = brand.textMuted, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    val createRow = createClientTargetRow
    if (createRow != null) {
        ClientEditorDialog(
            initial = null,
            onDismiss = { createClientTargetRow = null },
            onSave = { name, contact, notes ->
                val newId = viewModel.saveClientAndReturnId(null, name, contact, notes)
                if (newId != null) {
                    viewModel.assignClientToReceivableSales(createRow.unpaidSales.map { it.id }, newId)
                    createClientTargetRow = null
                }
            }
        )
    }

    val phoneRow = addPhoneTargetRow
    if (phoneRow != null) {
        val focusManager = LocalFocusManager.current
        var phoneInput by rememberSaveable(phoneRow.client.id) { mutableStateOf(phoneRow.client.contact) }
        val contactPickerLauncher = rememberPhoneContactPickerLauncher { _, pickedPhone ->
            if (pickedPhone.isNotBlank()) {
                phoneInput = pickedPhone
            }
        }
        KazitaFormDialog(
            onDismissRequest = { addPhoneTargetRow = null },
            title = {
                Text(
                    text = stringResource(R.string.receivables_add_phone_title),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            buttons = {
                TextButton(
                    onClick = { addPhoneTargetRow = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        if (viewModel.attachPhoneToReceivableSales(phoneRow, phoneInput)) {
                            addPhoneTargetRow = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("receivables_save_phone_button")
                ) {
                    Text("Guardar", color = brand.onAccent, fontWeight = FontWeight.Bold)
                }
            }
        ) {
            Text(
                text = phoneRow.client.name,
                color = brand.textSecondary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            OutlinedButton(
                onClick = contactPickerLauncher,
                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("receivables_pick_contact_phone_btn")
            ) {
                Icon(Icons.Default.Contacts, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Elegir de contactos", color = brand.primaryContent, fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                label = { Text("Teléfono / WhatsApp") },
                placeholder = { Text("Ej: 5491155551234") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("receivables_phone_input")
            )
        }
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
