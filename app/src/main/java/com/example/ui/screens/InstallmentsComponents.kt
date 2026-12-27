package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.InstallmentFilter
import com.example.data.model.InstallmentFrequency
import com.example.data.model.InstallmentStatus
import com.example.data.model.KazitaSale
import com.example.data.model.MAX_INSTALLMENT_COUNT
import com.example.data.model.MIN_INSTALLMENT_COUNT
import com.example.data.model.SalePaymentRecord
import com.example.data.model.StoreInstallmentEntry
import com.example.data.model.buildInstallmentPlan
import com.example.data.model.buildInstallmentReminderWhatsappUrl
import com.example.data.model.computeStoreInstallmentEntries
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstallmentPlanDialog(
    sale: KazitaSale,
    onDismiss: () -> Unit,
    onConfirm: (
        count: Int,
        firstDueAtMs: Long,
        frequency: InstallmentFrequency,
        downPayment: Double,
        surchargeAmount: Double
    ) -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val saleBalance = sale.resolvedBalancePending()
    val existing = sale.installmentPlan

    var count by rememberSaveable(sale.id) {
        mutableIntStateOf((existing?.count ?: 3).coerceIn(MIN_INSTALLMENT_COUNT, MAX_INSTALLMENT_COUNT))
    }
    var countText by rememberSaveable(sale.id) { mutableStateOf(count.toString()) }
    var freqName by rememberSaveable(sale.id) {
        mutableStateOf(existing?.frequency?.name ?: InstallmentFrequency.MONTHLY.name)
    }
    val frequency = InstallmentFrequency.fromRaw(freqName)
    var firstDueAtMs by rememberSaveable(sale.id) {
        mutableLongStateOf(
            existing?.firstDueAtMs?.takeIf { it > 0L }
                ?: (System.currentTimeMillis() + 30L * 86_400_000L)
        )
    }
    var downPaymentText by rememberSaveable(sale.id) {
        mutableStateOf(
            if ((existing?.downPayment ?: 0.0) > 0.01) existing!!.downPayment.toInt().toString() else ""
        )
    }
    var surchargeText by rememberSaveable(sale.id) {
        mutableStateOf(
            if ((existing?.surchargeAmount ?: 0.0) > 0.01) existing!!.surchargeAmount.toInt().toString() else ""
        )
    }

    val downPayment = (downPaymentText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, saleBalance)
    val surcharge = (surchargeText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val safeCount = count.coerceIn(MIN_INSTALLMENT_COUNT, MAX_INSTALLMENT_COUNT)

    val previewPlan = remember(saleBalance, safeCount, firstDueAtMs, frequency, downPayment, surcharge) {
        buildInstallmentPlan(
            saleBalance = saleBalance,
            count = safeCount,
            firstDueAtMs = firstDueAtMs,
            frequency = frequency,
            downPayment = downPayment,
            surchargeAmount = surcharge
        )
    }

    val isValid = saleBalance > 0.01 &&
        safeCount in MIN_INSTALLMENT_COUNT..MAX_INSTALLMENT_COUNT &&
        downPayment <= saleBalance + 0.01 &&
        previewPlan.totalScheduledAmount > 0.01

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) {
                    stringResource(R.string.installments_dialog_title)
                } else {
                    stringResource(R.string.installments_dialog_edit_title)
                },
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary,
                fontSize = 18.sp
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = { onConfirm(safeCount, firstDueAtMs, frequency, downPayment, surcharge) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_installment_plan_button")
            ) {
                Text(
                    text = stringResource(R.string.installments_save_button),
                    color = brand.onAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) {
        Text(
            text = buildString {
                if (sale.clientName.isNotBlank()) append(sale.clientName).append(" • ")
                append(sale.shortReceiptCode())
                append(" • Saldo: ")
                append(formatCurrency(saleBalance))
            },
            color = brand.textSecondary,
            fontSize = 12.5.sp
        )

        OutlinedTextField(
            value = countText,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(2)
                countText = digits
                val parsed = digits.toIntOrNull()
                if (parsed != null) {
                    count = parsed.coerceIn(MIN_INSTALLMENT_COUNT, MAX_INSTALLMENT_COUNT)
                }
            },
            label = { Text(stringResource(R.string.installments_count_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            supportingText = {
                Text(
                    text = "Entre $MIN_INSTALLMENT_COUNT y $MAX_INSTALLMENT_COUNT cuotas",
                    color = brand.textMuted,
                    fontSize = 11.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("installment_count_input")
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(2, 3, 4, 6, 12).forEach { preset ->
                FilterChip(
                    selected = safeCount == preset,
                    onClick = {
                        count = preset
                        countText = preset.toString()
                    },
                    label = { Text("$preset", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Text(
            text = stringResource(R.string.installments_frequency_label),
            color = brand.textPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            InstallmentFrequency.entries.forEach { freq ->
                FilterChip(
                    selected = frequency == freq,
                    onClick = { freqName = freq.name },
                    label = { Text(freq.label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("installment_freq_${freq.name.lowercase()}")
                )
            }
        }

        OutlinedButton(
            onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = firstDueAtMs }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        val picked = Calendar.getInstance().apply {
                            set(year, month, day, 23, 59, 59)
                            set(Calendar.MILLISECOND, 999)
                        }
                        firstDueAtMs = picked.timeInMillis
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("installment_first_due_button")
        ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Primera cuota: ${formatShortDate(firstDueAtMs)}",
                color = brand.primaryContent,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = downPaymentText,
                onValueChange = { downPaymentText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.installments_down_payment_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .bringIntoViewOnFocus()
                    .testTag("installment_down_payment_input")
            )
            OutlinedTextField(
                value = surchargeText,
                onValueChange = { surchargeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.installments_surcharge_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .bringIntoViewOnFocus()
                    .testTag("installment_surcharge_input")
            )
        }

        Surface(
            color = brand.primary.copy(alpha = 0.08f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Vista previa (${previewPlan.count} cuotas • Total ${formatCurrency(previewPlan.totalScheduledAmount)})",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
                Text(
                    text = stringResource(R.string.installments_no_interest_hint),
                    color = brand.textMuted,
                    fontSize = 11.sp
                )
                HorizontalDivider(color = brand.border.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 4.dp))
                previewPlan.items.take(6).forEach { item ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "Cuota ${item.number} • ${formatShortDate(item.dueAtMs)}",
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = formatCurrency(item.amount),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
                if (previewPlan.items.size > 6) {
                    Text(
                        text = "... y ${previewPlan.items.size - 6} cuotas más (última: ${formatCurrency(previewPlan.items.last().amount)} el ${formatShortDate(previewPlan.items.last().dueAtMs)})",
                        color = brand.textMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstallmentsSectionContent(
    sales: List<KazitaSale>,
    allPayments: List<SalePaymentRecord>,
    storeName: String,
    bankAlias: String = "",
    filter: InstallmentFilter,
    onFilterChange: (InstallmentFilter) -> Unit,
    onCollectSale: (KazitaSale) -> Unit,
    onShowQuickPay: (sale: KazitaSale, amount: Double, refLabel: String) -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current

    val entries = remember(sales, allPayments, filter) {
        computeStoreInstallmentEntries(sales, allPayments, filter)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                InstallmentFilter.TODAY,
                InstallmentFilter.NEXT_7_DAYS,
                InstallmentFilter.OVERDUE,
                InstallmentFilter.ALL
            ).forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { onFilterChange(f) },
                    label = { Text(f.label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (f == InstallmentFilter.OVERDUE) brand.errorRed else brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("installment_filter_${f.name.lowercase()}")
                )
            }
        }

        if (entries.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("installments_empty_card")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.positiveGreen, modifier = Modifier.size(34.dp))
                    Text(
                        text = stringResource(R.string.installments_empty_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = stringResource(R.string.installments_empty_body),
                        color = brand.textMuted,
                        fontSize = 12.5.sp
                    )
                }
            }
        } else {
            entries.forEach { entry ->
                InstallmentEntryCard(
                    entry = entry,
                    storeName = storeName,
                    onCollect = { onCollectSale(entry.sale) },
                    onShowQuickPay = {
                        onShowQuickPay(
                            entry.sale,
                            entry.installment.remainingAmount,
                            "Cuota ${entry.installment.item.number}/${entry.totalInstallments} (${entry.sale.shortReceiptCode()})"
                        )
                    },
                    onRemindWhatsapp = {
                        val url = buildInstallmentReminderWhatsappUrl(
                            rawPhone = entry.sale.clientPhone,
                            clientName = entry.sale.clientName.ifBlank { "Cliente" },
                            installmentNumber = entry.installment.item.number,
                            totalInstallments = entry.totalInstallments,
                            dueAtMs = entry.installment.item.dueAtMs,
                            amount = entry.installment.remainingAmount,
                            storeName = storeName,
                            bankAlias = bankAlias
                        )
                        openSafeExternalUrl(context, url)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InstallmentEntryCard(
    entry: StoreInstallmentEntry,
    storeName: String,
    onCollect: () -> Unit,
    onShowQuickPay: () -> Unit,
    onRemindWhatsapp: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val ev = entry.installment
    val isOverdue = ev.status == InstallmentStatus.OVERDUE
    val badgeColor = when (ev.status) {
        InstallmentStatus.PAID -> brand.positiveGreen
        InstallmentStatus.OVERDUE -> brand.errorRed
        InstallmentStatus.PARTIAL -> StockAmber
        InstallmentStatus.PENDING -> brand.primaryContent
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.2.dp, if (isOverdue) brand.errorRed.copy(alpha = 0.65f) else brand.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("installment_entry_${entry.sale.id}_${ev.item.number}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.sale.clientName.ifBlank { "Cliente sin asignar" },
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Cuota ${ev.item.number}/${entry.totalInstallments} • ${entry.sale.shortReceiptCode()} • Vence ${formatShortDate(ev.item.dueAtMs)}",
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                }
                Surface(
                    color = badgeColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isOverdue) Icons.Default.Warning else Icons.Default.Schedule,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${ev.status.label} • ${formatCurrency(ev.remainingAmount)}",
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            if (ev.paidAmount > 0.01) {
                Text(
                    text = "Abonado: ${formatCurrency(ev.paidAmount)} de ${formatCurrency(ev.item.amount)}",
                    color = brand.textSecondary,
                    fontSize = 11.5.sp
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onCollect,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cobrar", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = onShowQuickPay,
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.quick_pay_show_button_short), color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = onRemindWhatsapp,
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.installments_remind_whatsapp_short), color = WhatsAppGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}
