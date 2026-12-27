package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MAX_PAYMENT_METHODS_CONFIG
import com.example.data.model.MAX_PAYMENT_METHOD_LABEL_CHARS
import com.example.data.model.MAX_PAYMENT_METHOD_NAME_CHARS
import com.example.data.model.MAX_PAYMENT_METHOD_PERCENT
import com.example.data.model.PaymentAdjustmentType
import com.example.data.model.PaymentMethodRule
import com.example.data.model.PaymentMethodsSettings
import com.example.data.model.ReceiptBankInfoVisibility
import com.example.data.model.SalePaymentMethod
import com.example.data.model.defaultPaymentMethodRules
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PaymentMethodsSettingsScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val savedSettings by viewModel.activeStorePaymentMethodsSettings.collectAsState()
    val isManager = session?.role?.isStoreManager == true

    var methods by remember(savedSettings.updatedAtMs, savedSettings.storeId) {
        mutableStateOf(savedSettings.methods.ifEmpty { defaultPaymentMethodRules() })
    }
    var includeInCommission by remember(savedSettings.updatedAtMs, savedSettings.storeId) {
        mutableStateOf(savedSettings.includeAdjustmentInCommission)
    }
    var receiptVisibility by remember(savedSettings.updatedAtMs, savedSettings.storeId) {
        mutableStateOf(savedSettings.receiptBankInfoVisibility)
    }

    val coreIds = remember {
        setOf("EFECTIVO", "TRANSFERENCIA", "DEBITO", "CREDITO", "MERCADO_PAGO", "QR", "VALE")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_methods_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = brand.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, brand.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Payment,
                        contentDescription = null,
                        tint = brand.primaryContent,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.payment_methods_settings_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = brand.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.payment_methods_settings_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = brand.textSecondary
                        )
                    }
                }
            }
        }

        if (!isManager) {
            item {
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border)
                ) {
                    Text(
                        text = stringResource(R.string.payment_methods_readonly_notice),
                        color = brand.textPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }
        }

        itemsIndexed(methods, key = { _, rule -> rule.id }) { index, rule ->
            val isCustom = rule.id !in coreIds
            PaymentMethodRuleCard(
                rule = rule,
                editable = isManager,
                isCustom = isCustom,
                onChange = { updated ->
                    methods = methods.toMutableList().apply { set(index, updated) }
                },
                onRemove = if (isCustom && isManager) {
                    { methods = methods.filterIndexed { i, _ -> i != index } }
                } else null
            )
        }

        if (isManager && methods.size < MAX_PAYMENT_METHODS_CONFIG) {
            item {
                OutlinedButton(
                    onClick = {
                        val customId = "OTRO_${UUID.randomUUID().toString().take(4).uppercase()}"
                        methods = methods + PaymentMethodRule(
                            id = customId,
                            name = "Otro",
                            baseMethodRaw = SalePaymentMethod.OTRO.name,
                            enabled = true
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("payment_methods_add_other_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.payment_methods_add_other))
                }
            }
        }

        item {
            Surface(
                color = brand.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, brand.border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = stringResource(R.string.payment_methods_commission_toggle),
                                fontWeight = FontWeight.SemiBold,
                                color = brand.textPrimary,
                                fontSize = 14.sp
                            )
                            Text(
                                text = stringResource(R.string.payment_methods_commission_hint),
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = includeInCommission,
                            onCheckedChange = { if (isManager) includeInCommission = it },
                            enabled = isManager,
                            modifier = Modifier.testTag("payment_methods_commission_switch")
                        )
                    }

                    Text(
                        text = stringResource(R.string.payment_methods_receipt_alias_title),
                        fontWeight = FontWeight.SemiBold,
                        color = brand.textPrimary,
                        fontSize = 14.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReceiptBankInfoVisibility.entries.forEach { option ->
                            FilterChip(
                                selected = receiptVisibility == option,
                                onClick = { if (isManager) receiptVisibility = option },
                                enabled = isManager,
                                label = { Text(option.label, fontSize = 12.sp) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("payment_methods_alias_vis_${option.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        if (isManager) {
            item {
                Button(
                    onClick = {
                        viewModel.savePaymentMethodsSettings(
                            PaymentMethodsSettings(
                                storeId = savedSettings.storeId,
                                methods = methods,
                                includeAdjustmentInCommission = includeInCommission,
                                receiptBankInfoVisibilityRaw = receiptVisibility.name
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("payment_methods_save_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.payment_methods_save_button),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaymentMethodRuleCard(
    rule: PaymentMethodRule,
    editable: Boolean,
    isCustom: Boolean,
    onChange: (PaymentMethodRule) -> Unit,
    onRemove: (() -> Unit)?
) {
    val brand = LocalKazitaBrand.current
    var percentText by remember(rule.id) {
        mutableStateOf(if (rule.percent > 0.0) formatRuleNum(rule.percent) else "")
    }
    var minPurchaseText by remember(rule.id) {
        mutableStateOf(if (rule.minPurchase > 0.0) formatRuleNum(rule.minPurchase) else "")
    }

    Surface(
        color = brand.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (rule.enabled) brand.border else brand.border.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.name,
                        fontWeight = FontWeight.Bold,
                        color = brand.textPrimary,
                        fontSize = 15.sp
                    )
                    val previewLabel = rule.effectiveLabel()
                    if (previewLabel.isNotBlank() && rule.enabled) {
                        Text(
                            text = previewLabel,
                            color = if (rule.adjustmentType == PaymentAdjustmentType.DISCOUNT) brand.primaryContent else brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onRemove != null) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.testTag("payment_method_remove_${rule.id.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Quitar medio",
                                tint = brand.textSecondary
                            )
                        }
                    }
                    Switch(
                        checked = rule.enabled,
                        onCheckedChange = { if (editable) onChange(rule.copy(enabled = it)) },
                        enabled = editable,
                        modifier = Modifier.testTag("payment_method_enabled_${rule.id.lowercase()}")
                    )
                }
            }

            if (rule.enabled) {
                if (isCustom || rule.id == "OTRO") {
                    OutlinedTextField(
                        value = rule.name,
                        onValueChange = { if (editable) onChange(rule.copy(name = it.take(MAX_PAYMENT_METHOD_NAME_CHARS))) },
                        enabled = editable,
                        singleLine = true,
                        label = { Text(stringResource(R.string.payment_methods_custom_name_label)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PaymentAdjustmentType.entries.forEach { adjType ->
                        FilterChip(
                            selected = rule.adjustmentType == adjType,
                            onClick = {
                                if (editable) {
                                    onChange(
                                        rule.copy(
                                            adjustmentTypeRaw = adjType.name,
                                            percent = if (adjType == PaymentAdjustmentType.NONE) 0.0 else rule.percent
                                        )
                                    )
                                    if (adjType == PaymentAdjustmentType.NONE) percentText = ""
                                }
                            },
                            enabled = editable,
                            label = { Text(adjType.label, fontSize = 12.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("payment_method_adj_${rule.id.lowercase()}_${adjType.name.lowercase()}")
                        )
                    }
                }

                if (rule.adjustmentType != PaymentAdjustmentType.NONE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = percentText,
                            onValueChange = { raw ->
                                if (!editable) return@OutlinedTextField
                                val clean = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
                                percentText = clean
                                val parsed = clean.toDoubleOrNull()?.coerceIn(0.0, MAX_PAYMENT_METHOD_PERCENT) ?: 0.0
                                onChange(rule.copy(percent = parsed))
                            },
                            enabled = editable,
                            singleLine = true,
                            label = { Text(stringResource(R.string.payment_methods_percent_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("payment_method_percent_${rule.id.lowercase()}")
                        )
                        OutlinedTextField(
                            value = minPurchaseText,
                            onValueChange = { raw ->
                                if (!editable) return@OutlinedTextField
                                val clean = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
                                minPurchaseText = clean
                                val parsed = clean.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                                onChange(rule.copy(minPurchase = parsed))
                            },
                            enabled = editable,
                            singleLine = true,
                            label = { Text(stringResource(R.string.payment_methods_min_purchase_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = rule.label,
                        onValueChange = { if (editable) onChange(rule.copy(label = it.take(MAX_PAYMENT_METHOD_LABEL_CHARS))) },
                        enabled = editable,
                        singleLine = true,
                        label = { Text(stringResource(R.string.payment_methods_custom_label)) },
                        placeholder = { Text(rule.effectiveLabel()) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.payment_methods_stackable_label),
                            color = brand.textPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = rule.stackableWithPromos,
                            onCheckedChange = { if (editable) onChange(rule.copy(stackableWithPromos = it)) },
                            enabled = editable
                        )
                    }
                }
            }
        }
    }
}

private fun formatRuleNum(v: Double): String {
    return if (kotlin.math.abs(v - kotlin.math.round(v)) < 0.01) {
        kotlin.math.round(v).toInt().toString()
    } else {
        String.format(java.util.Locale.US, "%.1f", v)
    }
}
