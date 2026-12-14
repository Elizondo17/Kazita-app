package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.CommissionType
import com.example.data.model.ImportRowAction
import com.example.data.model.ImportRowSeverity
import com.example.data.model.KazitaProduct
import com.example.data.model.ProductImportField
import com.example.data.model.ProductImportMode
import com.example.data.model.ProductImportRowPreview
import com.example.data.model.ProductImportSessionState
import com.example.data.model.ProductImportUndoRecord
import com.example.data.model.ProductOffer
import com.example.data.model.ProductOfferType
import com.example.data.model.SPARK_QUOTA_WARNING_PRODUCTS
import com.example.data.model.SellerCommission
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.data.model.resolveEffectivePriceForOffer
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.util.ProductColorDetector
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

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

fun shareImportCsvFile(
    context: Context,
    fileName: String,
    csvBytes: ByteArray,
    chooserTitle: String
) {
    val dir = File(context.cacheDir, "product_imports").apply { mkdirs() }
    val outFile = File(dir, fileName)
    FileOutputStream(outFile).use { fos ->
        fos.write(csvBytes)
    }
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        outFile
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, fileName)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductBulkImportDialog(
    state: ProductImportSessionState,
    activeUndoRecord: ProductImportUndoRecord?,
    isUndoing: Boolean,
    isPublishingCatalog: Boolean,
    onDismiss: () -> Unit,
    onPickFile: () -> Unit,
    onDownloadTemplate: () -> Unit,
    onSelectSheet: (Int) -> Unit,
    onRemapColumn: (Int, ProductImportField) -> Unit,
    onSelectMode: (ProductImportMode) -> Unit,
    onToggleRowSelection: (Int) -> Unit,
    onSelectAllValid: (Boolean) -> Unit,
    onStartImport: () -> Unit,
    onResumeImport: () -> Unit,
    onDownloadErrorRows: (List<String>, List<ProductImportRowPreview>) -> Unit,
    onPublishCatalog: () -> Unit,
    onRequestUndoImport: () -> Unit,
    onResetToPickAnother: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var showOnlyErrors by rememberSaveable { mutableStateOf(false) }
    var visibleLimit by rememberSaveable(state) { mutableIntStateOf(40) }
    var openMappingColIdx by remember { mutableStateOf<Int?>(null) }

    val canDismiss = state !is ProductImportSessionState.Running && !isUndoing

    KazitaFormDialog(
        onDismissRequest = { if (canDismiss) onDismiss() },
        modifier = Modifier.testTag("product_bulk_import_dialog"),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = brand.accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.import_sheet_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = brand.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (canDismiss) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("import_close_icon")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = brand.textMuted)
                    }
                }
            }
        },
        buttons = {
            when (state) {
                is ProductImportSessionState.Ready -> {
                    val selectedActionableCount = state.preview.rows.count {
                        it.rowNumber in state.selectedRowNumbers &&
                            it.severity != ImportRowSeverity.ERROR &&
                            (it.action == ImportRowAction.CREATE || it.action == ImportRowAction.UPDATE)
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = onStartImport,
                        enabled = selectedActionableCount > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("import_execute_button")
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.import_start_button, selectedActionableCount),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                is ProductImportSessionState.PausedWithError -> {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cerrar", color = brand.textMuted, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = onResumeImport,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("import_resume_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.import_resume_button),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                is ProductImportSessionState.Running -> {
                    Text(
                        text = stringResource(
                            R.string.import_running_progress,
                            state.processedCount,
                            state.totalCount,
                            state.currentBatch,
                            state.totalBatches
                        ),
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                }
                else -> {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isUndoing,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("import_done_button")
                    ) {
                        Text("Cerrar", color = brand.primaryContent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    ) {
        when (state) {
            ProductImportSessionState.Idle,
            is ProductImportSessionState.LoadError -> {
                Text(
                    text = stringResource(R.string.import_sheet_subtitle),
                    color = brand.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                if (state is ProductImportSessionState.LoadError) {
                    Surface(
                        color = brand.errorRed.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_load_error_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = brand.errorRed)
                            Text(state.message, color = brand.errorRed, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Button(
                    onClick = onPickFile,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("import_pick_file_button")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.import_pick_file_button),
                        color = brand.onAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onDownloadTemplate,
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("import_download_template_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.import_download_template_button),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (activeUndoRecord != null) {
                    HorizontalDivider(color = brand.border)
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
                            Text(
                                text = "Última importación: ${activeUndoRecord.createdCount} productos creados (disponible 24 hs).",
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                            OutlinedButton(
                                onClick = onRequestUndoImport,
                                enabled = !isUndoing,
                                border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("import_undo_button")
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.import_undo_button),
                                    color = brand.errorRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            is ProductImportSessionState.Parsing -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = brand.accent, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.import_loading_file, state.fileName),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            is ProductImportSessionState.Ready -> {
                val sheet = state.currentSheet
                val selectedActionableCount = state.preview.rows.count {
                    it.rowNumber in state.selectedRowNumbers &&
                        it.severity != ImportRowSeverity.ERROR &&
                        (it.action == ImportRowAction.CREATE || it.action == ImportRowAction.UPDATE)
                }
                val hasNameMapped = state.columnMapping.values.any { it == ProductImportField.NAME }
                val hasPriceMapped = state.columnMapping.values.any { it == ProductImportField.SALE_PRICE }
                val needsPriceColumn = state.mode != ProductImportMode.UPDATE_STOCK_AND_PRICES

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.import_file_meta,
                            state.workbook.fileName,
                            sheet.rows.size,
                            sheet.detectedEncoding
                        ),
                        color = brand.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onPickFile,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.import_change_file_button), color = brand.accent, fontSize = 12.sp)
                    }
                }

                if (state.workbook.sheets.size > 1) {
                    Text(
                        text = stringResource(R.string.import_sheet_selector_label),
                        color = brand.textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        state.workbook.sheets.forEachIndexed { idx, sData ->
                            FilterChip(
                                selected = idx == state.selectedSheetIndex,
                                onClick = { onSelectSheet(idx) },
                                label = { Text("${sData.name} (${sData.rows.size})", fontSize = 11.5.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.primary,
                                    selectedLabelColor = brand.onPrimary
                                ),
                                modifier = Modifier.testTag("import_sheet_chip_$idx")
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.import_mode_label),
                    color = brand.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProductImportMode.entries.forEach { mode ->
                        val selected = state.mode == mode
                        Surface(
                            color = if (selected) brand.primary.copy(alpha = 0.1f) else brand.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) brand.primary else brand.border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectMode(mode) }
                                .testTag("import_mode_${mode.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = mode.label,
                                    color = if (selected) brand.primaryContent else brand.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mode.subtitle,
                                    color = brand.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.import_mapping_title),
                    color = brand.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sheet.headers.forEachIndexed { colIdx, headerTitle ->
                        val mappedField = state.columnMapping[colIdx] ?: ProductImportField.IGNORE
                        val isMapped = mappedField != ProductImportField.IGNORE
                        Box {
                            Surface(
                                color = if (isMapped) brand.primary.copy(alpha = 0.12f) else brand.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isMapped) brand.primary else brand.border),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { openMappingColIdx = colIdx }
                                    .testTag("import_col_map_$colIdx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = headerTitle,
                                            color = brand.textMuted,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = mappedField.label,
                                            color = if (isMapped) brand.primaryContent else brand.textSecondary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = brand.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = openMappingColIdx == colIdx,
                                onDismissRequest = { openMappingColIdx = null }
                            ) {
                                ProductImportField.entries.forEach { targetField ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = targetField.label,
                                                fontWeight = if (mappedField == targetField) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            openMappingColIdx = null
                                            onRemapColumn(colIdx, targetField)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (!hasNameMapped || (needsPriceColumn && !hasPriceMapped)) {
                    Surface(
                        color = StockAmber.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StockAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = StockAmber)
                            Text(
                                text = stringResource(R.string.import_mapping_missing_required),
                                color = brand.textPrimary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                if (selectedActionableCount > SPARK_QUOTA_WARNING_PRODUCTS) {
                    Surface(
                        color = StockAmber.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StockAmber),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_spark_warning_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = StockAmber)
                            Text(
                                text = stringResource(
                                    R.string.import_spark_warning,
                                    selectedActionableCount,
                                    selectedActionableCount * 2
                                ),
                                color = brand.textPrimary,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(color = brand.positiveGreen.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_summary_valid, state.preview.validCount),
                            color = brand.positiveGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (state.preview.warningCount > 0) {
                        Surface(color = StockAmber.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = stringResource(R.string.import_summary_warnings, state.preview.warningCount),
                                color = brand.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (state.preview.errorCount > 0) {
                        Surface(color = brand.errorRed.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = stringResource(R.string.import_summary_errors, state.preview.errorCount),
                                color = brand.errorRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(color = brand.accent.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_summary_selected, selectedActionableCount),
                            color = brand.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = showOnlyErrors,
                        onClick = { showOnlyErrors = !showOnlyErrors },
                        label = {
                            Text(
                                text = stringResource(R.string.import_only_errors_filter, state.preview.errorCount),
                                fontSize = 11.5.sp
                            )
                        },
                        modifier = Modifier.testTag("import_filter_only_errors")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(
                            onClick = { onSelectAllValid(true) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.import_select_all_valid), fontSize = 11.sp, color = brand.primaryContent)
                        }
                        TextButton(
                            onClick = { onSelectAllValid(false) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.import_clear_selection), fontSize = 11.sp, color = brand.textMuted)
                        }
                    }
                }

                val displayRows = remember(state.preview.rows, showOnlyErrors) {
                    if (showOnlyErrors) {
                        state.preview.rows.filter { it.severity == ImportRowSeverity.ERROR }
                    } else {
                        state.preview.rows
                    }
                }

                if (displayRows.isEmpty()) {
                    Text(
                        text = if (showOnlyErrors) "No hay filas con error." else "Sin filas para previsualizar.",
                        color = brand.textMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    displayRows.take(visibleLimit).forEach { row ->
                        val isSelectable = row.severity != ImportRowSeverity.ERROR && row.action != ImportRowAction.SKIP
                        val checked = row.rowNumber in state.selectedRowNumbers
                        val badgeColor = when (row.severity) {
                            ImportRowSeverity.VALID -> brand.positiveGreen
                            ImportRowSeverity.WARNING -> StockAmber
                            ImportRowSeverity.ERROR -> brand.errorRed
                        }
                        val badgeLabel = when (row.severity) {
                            ImportRowSeverity.VALID -> stringResource(R.string.import_badge_valid)
                            ImportRowSeverity.WARNING -> stringResource(R.string.import_badge_warning)
                            ImportRowSeverity.ERROR -> stringResource(R.string.import_badge_error)
                        }
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (row.severity == ImportRowSeverity.ERROR) brand.errorRed.copy(alpha = 0.45f) else brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_preview_row_${row.rowNumber}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { if (isSelectable) onToggleRowSelection(row.rowNumber) },
                                    enabled = isSelectable,
                                    colors = CheckboxDefaults.colors(checkedColor = brand.accent),
                                    modifier = Modifier.testTag("import_row_checkbox_${row.rowNumber}")
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "#${row.rowNumber} ${row.parsed.name.ifBlank { "(Sin nombre)" }}",
                                            color = brand.textPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            color = badgeColor.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = badgeLabel,
                                                color = if (row.severity == ImportRowSeverity.WARNING) brand.textPrimary else badgeColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    val priceDisplay = if (row.parsed.salePrice > 0.0) formatCurrency(row.parsed.salePrice) else "$0"
                                    Text(
                                        text = "${row.parsed.category} · $priceDisplay · Stock: ${row.parsed.stock}",
                                        color = brand.textSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = row.statusMessage,
                                        color = if (row.severity == ImportRowSeverity.ERROR) brand.errorRed else brand.textMuted,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }
                    if (displayRows.size > visibleLimit) {
                        OutlinedButton(
                            onClick = { visibleLimit += 60 },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Ver más filas (${displayRows.size - visibleLimit} restantes)", color = brand.primaryContent, fontSize = 12.sp)
                        }
                    }
                }
            }

            is ProductImportSessionState.Running -> {
                val fraction = if (state.totalCount > 0) {
                    (state.processedCount.toFloat() / state.totalCount.toFloat()).coerceIn(0f, 1f)
                } else 0f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.import_running_progress,
                            state.processedCount,
                            state.totalCount,
                            state.currentBatch,
                            state.totalBatches
                        ),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    LinearProgressIndicator(
                        progress = { fraction },
                        color = brand.accent,
                        trackColor = brand.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            is ProductImportSessionState.PausedWithError -> {
                Surface(
                    color = brand.errorRed.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_paused_error_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Se detuvo en el lote ${state.failedBatchIndex + 1} de ${state.totalBatches} (${state.completedCount}/${state.totalCount} guardados).",
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = state.errorMessage,
                            color = brand.textPrimary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Los lotes anteriores ya quedaron guardados. Podés reanudar desde el lote pendiente sin duplicar productos.",
                            color = brand.textMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            is ProductImportSessionState.Completed -> {
                val res = state.result
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.positiveGreen, modifier = Modifier.size(24.dp))
                    Text(
                        text = stringResource(R.string.import_result_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.testTag("import_completed_summary")
                ) {
                    Surface(color = brand.positiveGreen.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_result_created, res.createdCount),
                            color = brand.positiveGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(color = brand.primary.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_result_updated, res.updatedCount),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(color = brand.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_result_skipped, res.skippedCount),
                            color = brand.textSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    if (res.errorRows.isNotEmpty()) {
                        Surface(color = brand.errorRed.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = stringResource(R.string.import_result_errors, res.errorRows.size),
                                color = brand.errorRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (res.createdCount > 0 || res.updatedCount > 0 || res.unpublishedHintCount > 0) {
                    val hintCount = maxOf(res.unpublishedHintCount, res.createdCount + res.updatedCount)
                    Surface(
                        color = brand.accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_unpublished_catalog_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.import_unpublished_banner, hintCount),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                            Button(
                                onClick = onPublishCatalog,
                                enabled = !isPublishingCatalog,
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("import_update_catalog_button")
                            ) {
                                Icon(Icons.Default.Public, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPublishingCatalog) "Publicando…" else stringResource(R.string.import_update_catalog_button),
                                    color = brand.onAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (res.errorRows.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { onDownloadErrorRows(state.headers, res.errorRows) },
                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("import_download_errors_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.import_download_errors_button),
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (res.undoRecord != null || activeUndoRecord != null) {
                    OutlinedButton(
                        onClick = onRequestUndoImport,
                        enabled = !isUndoing,
                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("import_completed_undo_button")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.import_undo_button),
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TextButton(
                    onClick = onResetToPickAnother,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.import_change_file_button), color = brand.primaryContent)
                }
            }
        }
    }
}


fun shareImportCsvFile(
    context: Context,
    fileName: String,
    csvBytes: ByteArray,
    chooserTitle: String
) {
    val dir = File(context.cacheDir, "product_imports").apply { mkdirs() }
    val outFile = File(dir, fileName)
    FileOutputStream(outFile).use { fos ->
        fos.write(csvBytes)
    }
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        outFile
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, fileName)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductBulkImportDialog(
    state: ProductImportSessionState,
    activeUndoRecord: ProductImportUndoRecord?,
    isUndoing: Boolean,
    isPublishingCatalog: Boolean,
    onDismiss: () -> Unit,
    onPickFile: () -> Unit,
    onDownloadTemplate: () -> Unit,
    onSelectSheet: (Int) -> Unit,
    onRemapColumn: (Int, ProductImportField) -> Unit,
    onSelectMode: (ProductImportMode) -> Unit,
    onToggleRowSelection: (Int) -> Unit,
    onSelectAllValid: (Boolean) -> Unit,
    onStartImport: () -> Unit,
    onResumeImport: () -> Unit,
    onDownloadErrorRows: (List<String>, List<ProductImportRowPreview>) -> Unit,
    onPublishCatalog: () -> Unit,
    onRequestUndoImport: () -> Unit,
    onResetToPickAnother: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var showOnlyErrors by rememberSaveable { mutableStateOf(false) }
    var visibleLimit by rememberSaveable(state) { mutableIntStateOf(40) }
    var openMappingColIdx by remember { mutableStateOf<Int?>(null) }

    val canDismiss = state !is ProductImportSessionState.Running && !isUndoing

    KazitaFormDialog(
        onDismissRequest = { if (canDismiss) onDismiss() },
        modifier = Modifier.testTag("product_bulk_import_dialog"),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = brand.accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.import_sheet_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = brand.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (canDismiss) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("import_close_icon")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = brand.textMuted)
                    }
                }
            }
        },
        buttons = {
            when (state) {
                is ProductImportSessionState.Ready -> {
                    val selectedActionableCount = state.preview.rows.count {
                        it.rowNumber in state.selectedRowNumbers &&
                            it.severity != ImportRowSeverity.ERROR &&
                            (it.action == ImportRowAction.CREATE || it.action == ImportRowAction.UPDATE)
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = onStartImport,
                        enabled = selectedActionableCount > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("import_execute_button")
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.import_start_button, selectedActionableCount),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                is ProductImportSessionState.PausedWithError -> {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cerrar", color = brand.textMuted, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = onResumeImport,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("import_resume_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.import_resume_button),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                is ProductImportSessionState.Running -> {
                    Text(
                        text = stringResource(
                            R.string.import_running_progress,
                            state.processedCount,
                            state.totalCount,
                            state.currentBatch,
                            state.totalBatches
                        ),
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                }
                else -> {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isUndoing,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("import_done_button")
                    ) {
                        Text("Cerrar", color = brand.primaryContent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    ) {
        when (state) {
            ProductImportSessionState.Idle,
            is ProductImportSessionState.LoadError -> {
                Text(
                    text = stringResource(R.string.import_sheet_subtitle),
                    color = brand.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                if (state is ProductImportSessionState.LoadError) {
                    Surface(
                        color = brand.errorRed.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_load_error_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = brand.errorRed)
                            Text(state.message, color = brand.errorRed, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Button(
                    onClick = onPickFile,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("import_pick_file_button")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.import_pick_file_button),
                        color = brand.onAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onDownloadTemplate,
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("import_download_template_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.import_download_template_button),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (activeUndoRecord != null) {
                    HorizontalDivider(color = brand.border)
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
                            Text(
                                text = "Última importación: ${activeUndoRecord.createdCount} productos creados (disponible 24 hs).",
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                            OutlinedButton(
                                onClick = onRequestUndoImport,
                                enabled = !isUndoing,
                                border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("import_undo_button")
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.import_undo_button),
                                    color = brand.errorRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            is ProductImportSessionState.Parsing -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = brand.accent, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.import_loading_file, state.fileName),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            is ProductImportSessionState.Ready -> {
                val sheet = state.currentSheet
                val selectedActionableCount = state.preview.rows.count {
                    it.rowNumber in state.selectedRowNumbers &&
                        it.severity != ImportRowSeverity.ERROR &&
                        (it.action == ImportRowAction.CREATE || it.action == ImportRowAction.UPDATE)
                }
                val hasNameMapped = state.columnMapping.values.any { it == ProductImportField.NAME }
                val hasPriceMapped = state.columnMapping.values.any { it == ProductImportField.SALE_PRICE }
                val needsPriceColumn = state.mode != ProductImportMode.UPDATE_STOCK_AND_PRICES

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.import_file_meta,
                            state.workbook.fileName,
                            sheet.rows.size,
                            sheet.detectedEncoding
                        ),
                        color = brand.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onPickFile,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.import_change_file_button), color = brand.accent, fontSize = 12.sp)
                    }
                }

                if (state.workbook.sheets.size > 1) {
                    Text(
                        text = stringResource(R.string.import_sheet_selector_label),
                        color = brand.textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        state.workbook.sheets.forEachIndexed { idx, sData ->
                            FilterChip(
                                selected = idx == state.selectedSheetIndex,
                                onClick = { onSelectSheet(idx) },
                                label = { Text("${sData.name} (${sData.rows.size})", fontSize = 11.5.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.primary,
                                    selectedLabelColor = brand.onPrimary
                                ),
                                modifier = Modifier.testTag("import_sheet_chip_$idx")
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.import_mode_label),
                    color = brand.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProductImportMode.entries.forEach { mode ->
                        val selected = state.mode == mode
                        Surface(
                            color = if (selected) brand.primary.copy(alpha = 0.1f) else brand.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) brand.primary else brand.border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectMode(mode) }
                                .testTag("import_mode_${mode.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = mode.label,
                                    color = if (selected) brand.primaryContent else brand.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mode.subtitle,
                                    color = brand.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.import_mapping_title),
                    color = brand.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sheet.headers.forEachIndexed { colIdx, headerTitle ->
                        val mappedField = state.columnMapping[colIdx] ?: ProductImportField.IGNORE
                        val isMapped = mappedField != ProductImportField.IGNORE
                        Box {
                            Surface(
                                color = if (isMapped) brand.primary.copy(alpha = 0.12f) else brand.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isMapped) brand.primary else brand.border),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { openMappingColIdx = colIdx }
                                    .testTag("import_col_map_$colIdx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = headerTitle,
                                            color = brand.textMuted,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = mappedField.label,
                                            color = if (isMapped) brand.primaryContent else brand.textSecondary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = brand.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = openMappingColIdx == colIdx,
                                onDismissRequest = { openMappingColIdx = null }
                            ) {
                                ProductImportField.entries.forEach { targetField ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = targetField.label,
                                                fontWeight = if (mappedField == targetField) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            openMappingColIdx = null
                                            onRemapColumn(colIdx, targetField)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (!hasNameMapped || (needsPriceColumn && !hasPriceMapped)) {
                    Surface(
                        color = StockAmber.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StockAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = StockAmber)
                            Text(
                                text = stringResource(R.string.import_mapping_missing_required),
                                color = brand.textPrimary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                if (selectedActionableCount > SPARK_QUOTA_WARNING_PRODUCTS) {
                    Surface(
                        color = StockAmber.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StockAmber),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_spark_warning_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = StockAmber)
                            Text(
                                text = stringResource(
                                    R.string.import_spark_warning,
                                    selectedActionableCount,
                                    selectedActionableCount * 2
                                ),
                                color = brand.textPrimary,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(color = brand.positiveGreen.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_summary_valid, state.preview.validCount),
                            color = brand.positiveGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (state.preview.warningCount > 0) {
                        Surface(color = StockAmber.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = stringResource(R.string.import_summary_warnings, state.preview.warningCount),
                                color = brand.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (state.preview.errorCount > 0) {
                        Surface(color = brand.errorRed.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = stringResource(R.string.import_summary_errors, state.preview.errorCount),
                                color = brand.errorRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(color = brand.accent.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_summary_selected, selectedActionableCount),
                            color = brand.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = showOnlyErrors,
                        onClick = { showOnlyErrors = !showOnlyErrors },
                        label = {
                            Text(
                                text = stringResource(R.string.import_only_errors_filter, state.preview.errorCount),
                                fontSize = 11.5.sp
                            )
                        },
                        modifier = Modifier.testTag("import_filter_only_errors")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(
                            onClick = { onSelectAllValid(true) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.import_select_all_valid), fontSize = 11.sp, color = brand.primaryContent)
                        }
                        TextButton(
                            onClick = { onSelectAllValid(false) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.import_clear_selection), fontSize = 11.sp, color = brand.textMuted)
                        }
                    }
                }

                val displayRows = remember(state.preview.rows, showOnlyErrors) {
                    if (showOnlyErrors) {
                        state.preview.rows.filter { it.severity == ImportRowSeverity.ERROR }
                    } else {
                        state.preview.rows
                    }
                }

                if (displayRows.isEmpty()) {
                    Text(
                        text = if (showOnlyErrors) "No hay filas con error." else "Sin filas para previsualizar.",
                        color = brand.textMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    displayRows.take(visibleLimit).forEach { row ->
                        val isSelectable = row.severity != ImportRowSeverity.ERROR && row.action != ImportRowAction.SKIP
                        val checked = row.rowNumber in state.selectedRowNumbers
                        val badgeColor = when (row.severity) {
                            ImportRowSeverity.VALID -> brand.positiveGreen
                            ImportRowSeverity.WARNING -> StockAmber
                            ImportRowSeverity.ERROR -> brand.errorRed
                        }
                        val badgeLabel = when (row.severity) {
                            ImportRowSeverity.VALID -> stringResource(R.string.import_badge_valid)
                            ImportRowSeverity.WARNING -> stringResource(R.string.import_badge_warning)
                            ImportRowSeverity.ERROR -> stringResource(R.string.import_badge_error)
                        }
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (row.severity == ImportRowSeverity.ERROR) brand.errorRed.copy(alpha = 0.45f) else brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_preview_row_${row.rowNumber}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { if (isSelectable) onToggleRowSelection(row.rowNumber) },
                                    enabled = isSelectable,
                                    colors = CheckboxDefaults.colors(checkedColor = brand.accent),
                                    modifier = Modifier.testTag("import_row_checkbox_${row.rowNumber}")
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "#${row.rowNumber} ${row.parsed.name.ifBlank { "(Sin nombre)" }}",
                                            color = brand.textPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            color = badgeColor.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = badgeLabel,
                                                color = if (row.severity == ImportRowSeverity.WARNING) brand.textPrimary else badgeColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    val priceDisplay = if (row.parsed.salePrice > 0.0) formatCurrency(row.parsed.salePrice) else "$0"
                                    Text(
                                        text = "${row.parsed.category} · $priceDisplay · Stock: ${row.parsed.stock}",
                                        color = brand.textSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = row.statusMessage,
                                        color = if (row.severity == ImportRowSeverity.ERROR) brand.errorRed else brand.textMuted,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }
                    if (displayRows.size > visibleLimit) {
                        OutlinedButton(
                            onClick = { visibleLimit += 60 },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Ver más filas (${displayRows.size - visibleLimit} restantes)", color = brand.primaryContent, fontSize = 12.sp)
                        }
                    }
                }
            }

            is ProductImportSessionState.Running -> {
                val fraction = if (state.totalCount > 0) {
                    (state.processedCount.toFloat() / state.totalCount.toFloat()).coerceIn(0f, 1f)
                } else 0f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.import_running_progress,
                            state.processedCount,
                            state.totalCount,
                            state.currentBatch,
                            state.totalBatches
                        ),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    LinearProgressIndicator(
                        progress = { fraction },
                        color = brand.accent,
                        trackColor = brand.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            is ProductImportSessionState.PausedWithError -> {
                Surface(
                    color = brand.errorRed.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_paused_error_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Se detuvo en el lote ${state.failedBatchIndex + 1} de ${state.totalBatches} (${state.completedCount}/${state.totalCount} guardados).",
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = state.errorMessage,
                            color = brand.textPrimary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Los lotes anteriores ya quedaron guardados. Podés reanudar desde el lote pendiente sin duplicar productos.",
                            color = brand.textMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            is ProductImportSessionState.Completed -> {
                val res = state.result
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.positiveGreen, modifier = Modifier.size(24.dp))
                    Text(
                        text = stringResource(R.string.import_result_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.testTag("import_completed_summary")
                ) {
                    Surface(color = brand.positiveGreen.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_result_created, res.createdCount),
                            color = brand.positiveGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(color = brand.primary.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_result_updated, res.updatedCount),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(color = brand.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = stringResource(R.string.import_result_skipped, res.skippedCount),
                            color = brand.textSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    if (res.errorRows.isNotEmpty()) {
                        Surface(color = brand.errorRed.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = stringResource(R.string.import_result_errors, res.errorRows.size),
                                color = brand.errorRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (res.createdCount > 0 || res.updatedCount > 0 || res.unpublishedHintCount > 0) {
                    val hintCount = maxOf(res.unpublishedHintCount, res.createdCount + res.updatedCount)
                    Surface(
                        color = brand.accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_unpublished_catalog_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.import_unpublished_banner, hintCount),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                            Button(
                                onClick = onPublishCatalog,
                                enabled = !isPublishingCatalog,
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("import_update_catalog_button")
                            ) {
                                Icon(Icons.Default.Public, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPublishingCatalog) "Publicando…" else stringResource(R.string.import_update_catalog_button),
                                    color = brand.onAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (res.errorRows.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { onDownloadErrorRows(state.headers, res.errorRows) },
                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("import_download_errors_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.import_download_errors_button),
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (res.undoRecord != null || activeUndoRecord != null) {
                    OutlinedButton(
                        onClick = onRequestUndoImport,
                        enabled = !isUndoing,
                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("import_completed_undo_button")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.import_undo_button),
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TextButton(
                    onClick = onResetToPickAnother,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.import_change_file_button), color = brand.primaryContent)
                }
            }
        }
    }
}

