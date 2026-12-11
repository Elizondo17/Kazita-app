package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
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
import com.example.data.model.CommissionType
import com.example.data.model.KazitaProduct
import com.example.data.model.ProductOffer
import com.example.data.model.ProductOfferType
import com.example.data.model.SellerCommission
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.data.model.resolveEffectivePriceForOffer
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.theme.LocalKazitaBrand
import com.example.util.ProductColorDetector
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductEditorDialog(
    initial: KazitaProduct?,
    callerIsOwner: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        category: String,
        stock: Int,
        minStock: Int,
        salePrice: Double,
        unitCost: Double,
        fixedSellerProfit: Double,
        photoUrl: String,
        detectedColors: List<String>,
        visible: Boolean,
        allowPreOrderWithoutStock: Boolean,
        preOrderDepositAmount: Double,
        commission: SellerCommission,
        offer: ProductOffer?
    ) -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    var name by rememberSaveable(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var category by rememberSaveable(initial?.id) { mutableStateOf(initial?.category ?: "General") }
    var stockText by rememberSaveable(initial?.id) { mutableStateOf((initial?.stock ?: 10).toString()) }
    var minStockText by rememberSaveable(initial?.id) { mutableStateOf((initial?.minStock ?: 3).toString()) }
    var salePriceText by rememberSaveable(initial?.id) { mutableStateOf(initial?.salePrice?.toInt()?.toString() ?: "") }
    var unitCostText by rememberSaveable(initial?.id) { mutableStateOf(initial?.unitCost?.toInt()?.toString() ?: "") }
    var commissionEnabled by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.commission?.enabled ?: ((initial?.fixedSellerProfit ?: 0.0) > 0.0))
    }
    var commissionType by rememberSaveable(initial?.id) {
        mutableStateOf(
            if (initial?.commission?.isPercent == true) CommissionType.PERCENT else CommissionType.FIXED
        )
    }
    var commissionValueText by rememberSaveable(initial?.id) {
        val raw = initial?.commission?.value?.takeIf { it > 0.0 } ?: initial?.fixedSellerProfit ?: 0.0
        mutableStateOf(
            if (raw <= 0.0) "" else if (raw % 1.0 == 0.0) raw.toInt().toString() else raw.toString()
        )
    }
    var photoUrl by rememberSaveable(initial?.id) { mutableStateOf(initial?.photoUrl ?: "") }
    var detectedColors by rememberSaveable(initial?.id) { mutableStateOf(initial?.detectedColors ?: emptyList()) }
    var customColorInput by rememberSaveable(initial?.id) { mutableStateOf("") }
    var visible by rememberSaveable(initial?.id) { mutableStateOf(initial?.visible ?: true) }
    var allowPreOrder by rememberSaveable(initial?.id) { mutableStateOf(initial?.allowPreOrderWithoutStock ?: false) }
    var preOrderDepositText by rememberSaveable(initial?.id) { mutableStateOf(initial?.preOrderDepositAmount?.toString() ?: "") }
    var detectingColors by remember { mutableStateOf(false) }

    var offerEnabled by rememberSaveable(initial?.id) { mutableStateOf(initial?.offer != null && initial.offer.value > 0.0) }
    var offerType by rememberSaveable(initial?.id) { mutableStateOf(initial?.offer?.offerType() ?: ProductOfferType.PERCENT) }
    var offerValueText by rememberSaveable(initial?.id) {
        val raw = initial?.offer?.value ?: 0.0
        mutableStateOf(if (raw <= 0.0) "" else if (raw % 1.0 == 0.0) raw.toInt().toString() else raw.toString())
    }
    var offerLabel by rememberSaveable(initial?.id) { mutableStateOf(initial?.offer?.label.orEmpty()) }
    var offerEndsAtMs by rememberSaveable(initial?.id) { mutableStateOf(initial?.offer?.endsAtMs ?: 0L) }
    var selectedDurationDays by rememberSaveable(initial?.id) {
        mutableStateOf<Int?>(if ((initial?.offer?.endsAtMs ?: 0L) == 0L) 0 else null)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val picked = uri.toString()
            photoUrl = picked
            val auto = ProductColorDetector.detectFromUriSync(context, picked)
            if (auto.isNotEmpty()) {
                detectedColors = auto
            }
        }
    }

    val currentSalePrice = salePriceText.toDoubleOrNull() ?: 0.0
    val currentOfferVal = offerValueText.toDoubleOrNull() ?: 0.0
    val builtOfferCandidate = if (offerEnabled && currentOfferVal > 0.0) {
        ProductOffer(
            type = offerType.name,
            value = currentOfferVal,
            endsAtMs = offerEndsAtMs,
            label = offerLabel.trim()
        )
    } else null
    val isOfferValidOrDisabled = !offerEnabled || resolveEffectivePriceForOffer(currentSalePrice, builtOfferCandidate).hasActiveOffer

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Nuevo Producto" else "Editar Producto",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = brand.textPrimary
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    val safeUnitCost = unitCostText.toDoubleOrNull() ?: 0.0
                    val safeCommValue = commissionValueText.toDoubleOrNull() ?: 0.0
                    val builtCommission = SellerCommission(
                        type = commissionType.name,
                        value = if (commissionEnabled) safeCommValue.coerceAtLeast(0.0) else 0.0,
                        enabled = commissionEnabled && safeCommValue > 0.0
                    )
                    val resolvedFixedProfit = if (!builtCommission.enabled) {
                        0.0
                    } else if (builtCommission.isPercent) {
                        (safeUnitCost * builtCommission.value / 100.0).coerceAtLeast(0.0)
                    } else {
                        builtCommission.value.coerceAtLeast(0.0)
                    }
                    onSave(
                        name,
                        category,
                        stockText.toIntOrNull() ?: 0,
                        minStockText.toIntOrNull() ?: 3,
                        currentSalePrice,
                        safeUnitCost,
                        resolvedFixedProfit,
                        photoUrl,
                        detectedColors,
                        visible,
                        allowPreOrder,
                        preOrderDepositText.toDoubleOrNull() ?: 0.0,
                        builtCommission,
                        if (offerEnabled) builtOfferCandidate else null
                    )
                },
                enabled = isOfferValidOrDisabled,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar Cambios", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    ) {
                val liveStock = stockText.toIntOrNull() ?: initial?.stock ?: 0
                val liveMinStock = minStockText.toIntOrNull() ?: initial?.minStock ?: 3
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProductThumbnailBox(
                        photoUrl = photoUrl,
                        productName = name.ifBlank { "Producto" },
                        category = category,
                        size = 64.dp,
                        dimmed = liveStock <= 0
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (initial != null || liveStock <= liveMinStock) {
                            StockBadgeChip(
                                stock = liveStock,
                                minStock = liveMinStock,
                                isOutOfStock = liveStock <= 0,
                                allowPreOrderWithoutStock = allowPreOrder
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("product_pick_photo_button")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Elegir Foto", color = brand.primaryContent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (photoUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    detectingColors = true
                                    scope.launch {
                                        val colors = ProductColorDetector.detectColorsFromUrlOrUri(context, photoUrl)
                                        if (colors.isNotEmpty()) {
                                            detectedColors = colors
                                        }
                                        detectingColors = false
                                    }
                                },
                                enabled = !detectingColors,
                                border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .testTag("product_detect_colors_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.accent, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (detectingColors) "Analizando..." else "Detectar colores",
                                    color = brand.accent,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = photoUrl,
                    onValueChange = { photoUrl = it },
                    label = { Text("URL o foto del producto (opcional)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewOnFocus()
                )

                Text(
                    text = "Colores detectados (tocá X para quitar o agregá):",
                    color = brand.textSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (detectedColors.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        detectedColors.forEach { colorName ->
                            InputChip(
                                selected = true,
                                onClick = { detectedColors = detectedColors.filterNot { it == colorName } },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(ProductColorDetector.colorNameToColor(colorName))
                                            .border(0.6.dp, brand.border, CircleShape)
                                    )
                                },
                                trailingIcon = {
                                    Icon(Icons.Default.Close, contentDescription = "Quitar color", modifier = Modifier.size(14.dp))
                                },
                                label = { Text(colorName, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = customColorInput,
                        onValueChange = { customColorInput = it.take(20) },
                        label = { Text("Agregar color (ej: Coral)") },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                val clean = customColorInput.trim()
                                if (clean.isNotBlank() && detectedColors.size < 6 && detectedColors.none { it.equals(clean, ignoreCase = true) }) {
                                    detectedColors = detectedColors + clean
                                    customColorInput = ""
                                }
                                focusManager.clearFocus()
                            }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .bringIntoViewOnFocus()
                    )
                    IconButton(
                        onClick = {
                            val clean = customColorInput.trim()
                            if (clean.isNotBlank() && detectedColors.size < 6 && detectedColors.none { it.equals(clean, ignoreCase = true) }) {
                                detectedColors = detectedColors + clean
                                customColorInput = ""
                            }
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar color", tint = brand.primaryContent)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del producto") },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewOnFocus()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoría") },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewOnFocus()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Stock actual") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Right) }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .bringIntoViewOnFocus()
                    )
                    OutlinedTextField(
                        value = minStockText,
                        onValueChange = { minStockText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Stock mín.") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .bringIntoViewOnFocus()
                    )
                }
                OutlinedTextField(
                    value = salePriceText,
                    onValueChange = { salePriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Precio de venta ($)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewOnFocus()
                )
                OutlinedTextField(
                    value = unitCostText,
                    onValueChange = { unitCostText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Costo base unitario ($) — privado dueño/admin") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewOnFocus()
                )

                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Comisión para vendedores", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Habilita ganancia fija ($) o porcentual (%)", color = brand.textMuted, fontSize = 11.sp)
                            }
                            Switch(
                                checked = commissionEnabled,
                                onCheckedChange = { commissionEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = brand.accent),
                                modifier = Modifier.testTag("product_commission_enabled_switch")
                            )
                        }
                        if (commissionEnabled) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                CommissionType.entries.forEach { cType ->
                                    FilterChip(
                                        selected = commissionType == cType,
                                        onClick = { commissionType = cType },
                                        label = { Text(cType.label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = brand.primary,
                                            selectedLabelColor = brand.onPrimary
                                        ),
                                        modifier = Modifier.testTag("commission_type_${cType.name.lowercase()}")
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = commissionValueText,
                                onValueChange = { commissionValueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = {
                                    Text(
                                        if (commissionType == CommissionType.PERCENT) "Porcentaje (%)" else "Monto fijo ($)"
                                    )
                                },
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
                                    .testTag("product_commission_value_input")
                            )
                            val unitCostVal = unitCostText.toDoubleOrNull() ?: 0.0
                            val commVal = commissionValueText.toDoubleOrNull() ?: 0.0
                            val estimatedUnitProfit = if (commissionType == CommissionType.PERCENT) {
                                (unitCostVal * commVal / 100.0).coerceAtLeast(0.0)
                            } else {
                                commVal.coerceAtLeast(0.0)
                            }
                            Text(
                                text = if (commissionType == CommissionType.PERCENT) {
                                    "Porcentaje calculado sobre el costo base del producto (= ${formatCurrency(estimatedUnitProfit)} c/u)."
                                } else {
                                    "Ganancia fija por unidad: ${formatCurrency(estimatedUnitProfit)} c/u."
                                },
                                color = brand.positiveGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Visible en catálogo", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Los vendedores y clientes solo ven productos visibles", color = brand.textMuted, fontSize = 11.sp)
                            }
                            Switch(
                                checked = visible,
                                onCheckedChange = { visible = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = brand.primary),
                                modifier = Modifier.testTag("product_visible_switch")
                            )
                        }

                        if (callerIsOwner) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Permitir encargo sin stock", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Solo dueño • Muestra 'Por encargo' al agotarse", color = brand.textMuted, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = allowPreOrder,
                                    onCheckedChange = { allowPreOrder = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = brand.accent),
                                    modifier = Modifier.testTag("product_allow_preorder_switch")
                                )
                            }
                            if (callerIsOwner) {
                                OutlinedTextField(
                                    value = preOrderDepositText,
                                    onValueChange = { preOrderDepositText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Seña para encargo ($) — opcional") },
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
                            }
                        } else {
                            Text(
                                text = "Encargo sin stock: ${if (allowPreOrder) "Permitido (solo modificable por el dueño)" else "Desactivado (solo dueño)"}",
                                color = brand.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                // Workstream B: Oferta del producto (Dueño y Admin)
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.offer_section_title), color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Se aplica al catálogo y ventas hasta su fecha límite", color = brand.textMuted, fontSize = 11.sp)
                            }
                            Switch(
                                checked = offerEnabled,
                                onCheckedChange = { offerEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = brand.accent),
                                modifier = Modifier.testTag("product_offer_enabled_switch")
                            )
                        }
                        if (offerEnabled) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ProductOfferType.entries.forEach { oType ->
                                    FilterChip(
                                        selected = offerType == oType,
                                        onClick = { offerType = oType },
                                        label = { Text(oType.label, fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = brand.primary,
                                            selectedLabelColor = brand.onPrimary
                                        ),
                                        modifier = Modifier.testTag("product_offer_type_${oType.name.lowercase()}")
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = offerValueText,
                                onValueChange = { offerValueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text(stringResource(R.string.offer_value_label)) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bringIntoViewOnFocus()
                                    .testTag("product_offer_value_input")
                            )
                            OutlinedTextField(
                                value = offerLabel,
                                onValueChange = { offerLabel = it.take(36) },
                                label = { Text(stringResource(R.string.offer_label_hint)) },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { focusManager.clearFocus() }
                                ),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bringIntoViewOnFocus()
                                    .testTag("product_offer_label_input")
                            )
                            Text(
                                text = stringResource(R.string.offer_end_date_label) + ": " +
                                    if (offerEndsAtMs > 0L) formatShortDate(offerEndsAtMs) else stringResource(R.string.offer_no_expiry),
                                color = brand.textSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    0 to stringResource(R.string.offer_no_expiry),
                                    1 to "Hoy (24 hs)",
                                    3 to "3 días",
                                    7 to "7 días",
                                    15 to "15 días"
                                ).forEach { (days, label) ->
                                    val isChipSelected = if (days == 0) {
                                        offerEndsAtMs == 0L
                                    } else {
                                        selectedDurationDays == days && offerEndsAtMs > 0L
                                    }
                                    FilterChip(
                                        selected = isChipSelected,
                                        onClick = {
                                            selectedDurationDays = days
                                            offerEndsAtMs = if (days == 0) 0L else System.currentTimeMillis() + days.toLong() * 86_400_000L
                                        },
                                        label = { Text(label, fontSize = 11.sp, maxLines = 1, softWrap = false) }
                                    )
                                }
                            }
                            val liveSalePrice = salePriceText.toDoubleOrNull() ?: 0.0
                            val liveOfferValue = offerValueText.toDoubleOrNull() ?: 0.0
                            val previewCandidate = if (liveOfferValue > 0.0) {
                                ProductOffer(
                                    type = offerType.name,
                                    value = liveOfferValue,
                                    endsAtMs = offerEndsAtMs,
                                    label = offerLabel.trim()
                                )
                            } else null
                            val previewEff = resolveEffectivePriceForOffer(liveSalePrice, previewCandidate)
                            if (previewEff.hasActiveOffer) {
                                Text(
                                    text = stringResource(
                                        R.string.offer_preview_result,
                                        formatCurrency(previewEff.basePrice),
                                        formatCurrency(previewEff.effectivePrice),
                                        previewEff.discountPercent
                                    ),
                                    color = brand.positiveGreen,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (liveSalePrice > 0.0 && liveOfferValue > 0.0) {
                                Text(
                                    text = stringResource(R.string.offer_invalid_error),
                                    color = brand.errorRed,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
    }
}
