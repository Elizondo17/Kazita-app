package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.ReceivableSortOrder
import com.example.data.model.buildDebtReminderWhatsappUrl
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.ui.components.RecordSalePaymentDialog
import com.example.ui.components.SalePaymentsHistoryDialog
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun AccountsReceivableScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val receivableRows by viewModel.activeReceivableRows.collectAsState()
    val salePayments by viewModel.salePayments.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    var sortOrderName by rememberSaveable { mutableStateOf(ReceivableSortOrder.HIGHEST_BALANCE.name) }
    val sortOrder = runCatching { ReceivableSortOrder.valueOf(sortOrderName) }.getOrDefault(ReceivableSortOrder.HIGHEST_BALANCE)
    var sellerFilterId by rememberSaveable { mutableStateOf<String?>(null) }

    var collectionTargetSale by remember { mutableStateOf<KazitaSale?>(null) }
    var paymentsHistorySale by remember { mutableStateOf<KazitaSale?>(null) }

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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .testTag("accounts_receivable_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("receivables_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = brand.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.receivables_screen_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = stringResource(R.string.receivables_screen_subtitle),
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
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
                    modifier = Modifier
                        .weight(1f)
                        .testTag("receivables_total_kpi")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.receivables_total_kpi), color = brand.textMuted, fontSize = 11.5.sp)
                        Text(formatCurrency(totalReceivable), color = StockAmber, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = sortOrder == ReceivableSortOrder.HIGHEST_BALANCE,
                    onClick = { sortOrderName = ReceivableSortOrder.HIGHEST_BALANCE.name },
                    label = { Text(stringResource(R.string.receivables_sort_highest), fontSize = 12.sp) },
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
                    label = { Text(stringResource(R.string.receivables_sort_oldest), fontSize = 12.sp) },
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
                        label = { Text("Todos", fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    members.filter { it.active }.forEach { member ->
                        FilterChip(
                            selected = sellerFilterId == member.id,
                            onClick = { sellerFilterId = member.id },
                            label = { Text(member.name, fontSize = 12.sp) },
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
                                    color = StockAmber,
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (targetSale != null) {
                                Button(
                                    onClick = { collectionTargetSale = targetSale },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("receivable_collect_${cli.id}")
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.sale_record_collection_button), color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                                    Text("Cobros", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val url = buildDebtReminderWhatsappUrl(
                                    storeName = store?.name.orEmpty(),
                                    clientName = cli.name,
                                    rawPhone = cli.contact,
                                    pendingBalance = row.totalPendingBalance
                                )
                                if (!url.isNullOrBlank()) {
                                    openSafeExternalUrl(context, url)
                                }
                            },
                            enabled = cli.contact.isNotBlank(),
                            border = BorderStroke(
                                1.dp,
                                if (cli.contact.isNotBlank()) WhatsAppGreen.copy(alpha = 0.7f) else brand.border
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("receivable_whatsapp_${cli.id}")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = if (cli.contact.isNotBlank()) WhatsAppGreen else brand.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (cli.contact.isNotBlank()) {
                                    stringResource(R.string.receivables_remind_whatsapp_button)
                                } else {
                                    "Sin teléfono para recordar"
                                },
                                color = if (cli.contact.isNotBlank()) WhatsAppGreen else brand.textMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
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
}
