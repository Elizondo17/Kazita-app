package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DiscountCode
import com.example.data.model.DiscountCodeType
import com.example.data.model.DiscountScopeType
import com.example.data.model.KazitaProduct
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.data.model.isValidDiscountCodeFormat
import com.example.data.model.normalizeDiscountCode
import com.example.data.model.suggestDiscountCodeFromStoreName
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openWhatsAppChat
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun DiscountCodesScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val store by viewModel.activeStore.collectAsState()
    val session by viewModel.sessionUser.collectAsState()
    val codes by viewModel.activeStoreDiscountCodes.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()

    val canManage = session?.role?.isStoreManager == true
    val activeMember = remember(members, session) {
        val email = session?.email.orEmpty()
        members.firstOrNull { it.email.equals(email, ignoreCase = true) } ?: members.firstOrNull()
    }

    var showEditor by remember { mutableStateOf(false) }
    var editingCode by remember { mutableStateOf<DiscountCode?>(null) }
    var pendingDeleteCode by remember { mutableStateOf<DiscountCode?>(null) }

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 780.dp)
                .fillMaxWidth()
                .testTag("discount_codes_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.discount_codes_subtitle),
                    color = brand.textMuted,
                    fontSize = 12.5.sp,
                    modifier = Modifier.weight(1f)
                )
                if (canManage) {
                    Button(
                        onClick = {
                            editingCode = null
                            showEditor = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("create_discount_code_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Crear", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
            if (!canManage) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border)
                    ) {
                        Text(
                            text = "Solo los dueños y administradores pueden crear o editar códigos de descuento.",
                            color = brand.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else if (codes.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("discount_codes_empty_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.ConfirmationNumber,
                                contentDescription = null,
                                tint = brand.accent,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = stringResource(R.string.discount_codes_empty_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = stringResource(R.string.discount_codes_empty_body),
                                color = brand.textMuted,
                                fontSize = 13.sp
                            )
                            Button(
                                onClick = {
                                    editingCode = null
                                    showEditor = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("discount_codes_empty_cta")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = brand.onAccent)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.discount_codes_create_cta), color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            } else {
                items(codes, key = { it.code }) { dc ->
                    val now = System.currentTimeMillis()
                    val isExpired = dc.endsAtMs > 0L && now > dc.endsAtMs
                    val isScheduled = dc.startsAtMs > 0L && now < dc.startsAtMs
                    val isLimitReached = dc.maxUses > 0 && dc.usedCount >= dc.maxUses
                    val statusLabel = when {
                        !dc.active -> "Pausado"
                        isExpired -> "Vencido"
                        isLimitReached -> "Sin cupos"
                        isScheduled -> "Programado"
                        else -> "Activo"
                    }
                    val statusColor = when {
                        !dc.active || isExpired || isLimitReached -> brand.errorRed
                        isScheduled -> brand.warningAmber
                        else -> brand.positiveGreen
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, if (dc.active && !isExpired && !isLimitReached) brand.accent.copy(alpha = 0.55f) else brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("discount_code_card_${dc.code}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    Surface(
                                        color = brand.accent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = dc.code,
                                            color = brand.accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        color = statusColor.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = statusLabel,
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Switch(
                                    checked = dc.active,
                                    onCheckedChange = { viewModel.toggleDiscountCodeActive(dc.code) },
                                    modifier = Modifier.testTag("discount_code_toggle_${dc.code}")
                                )
                            }

                            Text(
                                text = dc.valueSummary(),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )

                            val details = buildList {
                                val usesTxt = if (dc.maxUses > 0) "Usos: ${dc.usedCount}/${dc.maxUses}" else "Usos: ${dc.usedCount} (sin límite)"
                                add(usesTxt)
                                if (dc.minPurchase > 0.0) add("Mínimo ${formatCurrency(dc.minPurchase)}")
                                add(
                                    if (dc.scope == DiscountScopeType.SELECTED_PRODUCTS) {
                                        "${dc.productIds.size} producto(s)"
                                    } else {
                                        "Toda la tienda"
                                    }
                                )
                                if (dc.startsAtMs > 0L) add("Desde ${formatShortDate(dc.startsAtMs)}")
                                if (dc.endsAtMs > 0L) add("Hasta ${formatShortDate(dc.endsAtMs)}")
                                if (dc.allowStacking) add("Combinable con ofertas")
                            }.joinToString(" • ")

                            Text(
                                text = details,
                                color = brand.textMuted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                    OutlinedButton(
                                        onClick = {
                                            val s = store ?: return@OutlinedButton
                                            val url = viewModel.buildPublicCatalogUrl(s, activeMember)
                                            val extra = buildString {
                                                if (dc.endsAtMs > 0L) append(" Válido hasta el ${formatShortDate(dc.endsAtMs)}.")
                                                if (dc.minPurchase > 0.0) append(" Compra mínima ${formatCurrency(dc.minPurchase)}.")
                                            }
                                            val msg = "¡Hola! 😊 Te comparto el código *${dc.code}* para llevarte *${dc.valueSummary()}* en *${s.name}*.$extra\nMirá el catálogo acá:\n$url"
                                            openWhatsAppChat(context, "", msg)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, WhatsAppGreen),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("discount_code_share_${dc.code}")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Compartir", color = WhatsAppGreen, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                                    }
                                    IconButton(
                                        onClick = {
                                            editingCode = dc
                                            showEditor = true
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("discount_code_edit_${dc.code}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar código", tint = brand.secondaryContent)
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteCode = dc },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("discount_code_delete_${dc.code}")
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar código", tint = brand.errorRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
    }

    if (showEditor) {
        DiscountCodeEditorDialog(
            storeName = store?.name.orEmpty(),
            products = products,
            initial = editingCode,
            onDismiss = { showEditor = false },
            onSave = { model, isNew ->
                if (viewModel.saveDiscountCode(model, isNew)) {
                    showEditor = false
                }
            }
        )
    }

    val deleteTarget = pendingDeleteCode
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteCode = null },
            containerColor = brand.surface,
            title = { Text("Eliminar código", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
            text = {
                Text(
                    text = "¿Querés eliminar el código ${deleteTarget.code}? Las ventas anteriores conservan el historial intacto.",
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDiscountCode(deleteTarget.code)
                        pendingDeleteCode = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteCode = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiscountCodeEditorDialog(
    storeName: String,
    products: List<KazitaProduct>,
    initial: DiscountCode?,
    onDismiss: () -> Unit,
    onSave: (DiscountCode, Boolean) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val isNew = initial == null
    val initialKey = initial?.code ?: "__new__"
    val suggested = remember(storeName) { suggestDiscountCodeFromStoreName(storeName) }

    var codeText by rememberSaveable(initialKey) {
        mutableStateOf(initial?.code ?: suggested)
    }
    var typeName by rememberSaveable(initialKey) {
        mutableStateOf((initial?.type ?: DiscountCodeType.PERCENT).name)
    }
    val type = runCatching { DiscountCodeType.valueOf(typeName) }.getOrDefault(DiscountCodeType.PERCENT)
    var valueText by rememberSaveable(initialKey) {
        mutableStateOf(
            if (initial == null || initial.value <= 0.0) "10"
            else if (initial.value % 1.0 == 0.0) initial.value.toInt().toString()
            else initial.value.toString()
        )
    }
    var active by rememberSaveable(initialKey) { mutableStateOf(initial?.active ?: true) }
    var maxUsesText by rememberSaveable(initialKey) {
        mutableStateOf(if (initial != null && initial.maxUses > 0) initial.maxUses.toString() else "")
    }
    var minPurchaseText by rememberSaveable(initialKey) {
        mutableStateOf(
            if (initial != null && initial.minPurchase > 0.0) {
                if (initial.minPurchase % 1.0 == 0.0) initial.minPurchase.toInt().toString()
                else initial.minPurchase.toString()
            } else ""
        )
    }
    var scopeName by rememberSaveable(initialKey) {
        mutableStateOf((initial?.scope ?: DiscountScopeType.ALL).name)
    }
    val scope = runCatching { DiscountScopeType.valueOf(scopeName) }.getOrDefault(DiscountScopeType.ALL)
    val selectedProdIds = remember(initialKey) {
        mutableStateListOf<String>().apply {
            if (initial != null) addAll(initial.productIds)
        }
    }
    var allowStacking by rememberSaveable(initialKey) { mutableStateOf(initial?.allowStacking ?: false) }
    var endsAtMs by rememberSaveable(initialKey) { mutableStateOf(initial?.endsAtMs ?: 0L) }
    var selectedDurationPresetDays by rememberSaveable(initialKey) {
        mutableStateOf<Int?>(if (initial?.endsAtMs == 0L || initial == null) 0 else null)
    }

    val normalizedCode = normalizeDiscountCode(codeText)
    val parsedValue = valueText.toDoubleOrNull() ?: 0.0
    val codeValid = isValidDiscountCodeFormat(normalizedCode)
    val valueValid = parsedValue > 0.0 && (type != DiscountCodeType.PERCENT || parsedValue <= 100.0)
    val scopeValid = scope == DiscountScopeType.ALL || selectedProdIds.isNotEmpty()
    val canSave = codeValid && valueValid && scopeValid

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isNew) stringResource(R.string.discount_code_new_title) else stringResource(R.string.discount_code_edit_title),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        content = {
            OutlinedTextField(
                value = codeText,
                onValueChange = { if (isNew) codeText = normalizeDiscountCode(it) },
                enabled = isNew,
                label = { Text(stringResource(R.string.discount_code_field_label)) },
                placeholder = { Text(suggested) },
                supportingText = {
                    Text(
                        if (codeValid) "Código: $normalizedCode" else "Usá 4 a 12 letras o números sin espacios.",
                        color = if (codeValid) brand.textMuted else brand.errorRed
                    )
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("discount_code_input")
            )

            if (isNew) {
                FilterChip(
                    selected = normalizedCode == suggested,
                    onClick = { codeText = suggested },
                    label = { Text("Sugerido: $suggested", fontSize = 11.5.sp) }
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DiscountCodeType.entries.forEach { option ->
                    FilterChip(
                        selected = type == option,
                        onClick = { typeName = option.name },
                        label = { Text(option.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = valueText,
                onValueChange = { valueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(if (type == DiscountCodeType.PERCENT) "Descuento (%)" else "Descuento ($)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                isError = valueText.isNotBlank() && !valueValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("discount_code_value_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = maxUsesText,
                    onValueChange = { maxUsesText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Límite usos") },
                    placeholder = { Text("Sin límite") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .bringIntoViewOnFocus()
                        .testTag("discount_code_max_uses_input")
                )
                OutlinedTextField(
                    value = minPurchaseText,
                    onValueChange = { minPurchaseText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Compra mín. ($)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .bringIntoViewOnFocus()
                        .testTag("discount_code_min_purchase_input")
                )
            }

            Text("Vigencia", color = brand.textSecondary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val now = System.currentTimeMillis()
                val presets = listOf(
                    Triple(0, "Sin fin", 0L),
                    Triple(7, "7 días", now + 7L * 24L * 3600L * 1000L),
                    Triple(15, "15 días", now + 15L * 24L * 3600L * 1000L),
                    Triple(30, "30 días", now + 30L * 24L * 3600L * 1000L)
                )
                presets.forEach { (days, label, ts) ->
                    val selected = if (days == 0) {
                        endsAtMs == 0L
                    } else {
                        selectedDurationPresetDays == days && endsAtMs > 0L
                    }
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedDurationPresetDays = days
                            endsAtMs = ts
                        },
                        label = { Text(label, fontSize = 11.5.sp) }
                    )
                }
            }
            if (endsAtMs > 0L) {
                Text(
                    text = "Vence el ${formatShortDate(endsAtMs)}",
                    color = brand.accent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text("Aplica a", color = brand.textSecondary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DiscountScopeType.entries.forEach { option ->
                    FilterChip(
                        selected = scope == option,
                        onClick = { scopeName = option.name },
                        label = { Text(option.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.accent,
                            selectedLabelColor = brand.onAccent
                        )
                    )
                }
            }

            if (scope == DiscountScopeType.SELECTED_PRODUCTS) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    products.forEach { prod ->
                        val checked = prod.id in selectedProdIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedProdIds.remove(prod.id) else selectedProdIds.add(prod.id)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { on ->
                                    if (on && !checked) selectedProdIds.add(prod.id)
                                    else if (!on) selectedProdIds.remove(prod.id)
                                }
                            )
                            Text(prod.name, color = brand.textPrimary, fontSize = 12.5.sp)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.discount_code_allow_stacking), color = brand.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Si está desactivado, no se suma a productos ya en oferta.", color = brand.textMuted, fontSize = 11.sp)
                }
                Switch(checked = allowStacking, onCheckedChange = { allowStacking = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Código activo", color = brand.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Switch(checked = active, onCheckedChange = { active = it })
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    val model = DiscountCode(
                        code = normalizedCode,
                        typeRaw = type.name,
                        value = parsedValue,
                        active = active,
                        startsAtMs = initial?.startsAtMs ?: 0L,
                        endsAtMs = endsAtMs,
                        maxUses = maxUsesText.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        usedCount = initial?.usedCount ?: 0,
                        minPurchase = minPurchaseText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                        scopeRaw = scope.name,
                        productIds = if (scope == DiscountScopeType.SELECTED_PRODUCTS) selectedProdIds.toList() else emptyList(),
                        allowStacking = allowStacking
                    )
                    onSave(model, isNew)
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("discount_code_save_button")
            ) {
                Text("Guardar", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )
}
