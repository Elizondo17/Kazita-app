package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.CartLineItem
import com.example.data.model.KazitaProduct
import com.example.data.model.MAX_PRODUCT_VARIANTS
import com.example.data.model.MAX_VARIANT_ATTRIBUTES
import com.example.data.model.ProductVariant
import com.example.data.model.ProductVariantMath
import com.example.data.model.VARIANT_COMMON_COLORS
import com.example.data.model.VARIANT_LETTER_SIZE_PRESET
import com.example.data.model.VARIANT_NUMERIC_SIZE_PRESET
import com.example.data.model.VARIANT_UNIQUE_SIZE_PRESET
import com.example.data.model.VariantAttributeDef
import com.example.data.model.formatCurrency
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import java.util.Locale

private fun parseHexColorOrNull(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductVariantsManagerDialog(
    product: KazitaProduct,
    initialVariants: List<ProductVariant>,
    storeId: String,
    callerIsManager: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        attributes: List<VariantAttributeDef>,
        variants: List<ProductVariant>,
        removedHardDeleteIds: List<String>
    ) -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current

    var attrs by remember(product.id) {
        mutableStateOf(
            if (product.variantAttributes.isNotEmpty()) {
                product.variantAttributes
            } else {
                listOf(
                    VariantAttributeDef("Talle", emptyList()),
                    VariantAttributeDef("Color", emptyList())
                )
            }
        )
    }
    var variants by remember(product.id) { mutableStateOf(initialVariants) }
    var valueDrafts by remember { mutableStateOf(mapOf<Int, String>()) }
    var showConvertPicker by remember { mutableStateOf(false) }
    var hasConvertedStock by remember { mutableStateOf(product.hasVariants || product.stock <= 0) }
    var bulkTarget by remember { mutableStateOf("ALL") }
    var bulkStockText by remember { mutableStateOf("") }
    var bulkPriceText by remember { mutableStateOf("") }
    var bulkMinText by remember { mutableStateOf("") }
    var pendingColorForPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }
    var editorTargetForColor by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    val colorAttr = attrs.firstOrNull { it.name.equals("Color", ignoreCase = true) }

    val colorPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val targetColor = pendingColorForPhoto
        if (uri != null && targetColor != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            editorTargetForColor = Triple(targetColor.first, targetColor.second, uri.toString())
        }
    }

    val activeVariants = remember(variants) { variants.filter { !it.deleted } }
    val trashedVariants = remember(variants) { variants.filter { it.deleted } }
    val totalStock = remember(variants) { ProductVariantMath.computeTotalStock(variants) }
    val estimatedCombos = remember(attrs) {
        val clean = ProductVariantMath.sanitizeAttributes(attrs)
        if (clean.isEmpty()) 0 else clean.fold(1) { acc, a -> (acc * a.values.size).coerceAtMost(999) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = brand.background,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .padding(vertical = 18.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brand.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.variants_manager_title, product.name.ifBlank { "Producto" }),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activeVariants.size} activas • Stock total: $totalStock u.",
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = brand.textPrimary)
                    }
                }

                HorizontalDivider(color = brand.border)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Atributos y atajos
                    attrs.forEachIndexed { idx, attr ->
                        Surface(
                            color = brand.surface,
                            border = BorderStroke(1.dp, brand.border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = attr.name,
                                        onValueChange = { nextName ->
                                            attrs = attrs.mapIndexed { i, a ->
                                                if (i == idx) a.copy(name = nextName.take(24)) else a
                                            }
                                        },
                                        label = { Text(stringResource(R.string.variants_attr_name_label)) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (attrs.size > 1) {
                                        IconButton(onClick = { attrs = attrs.filterIndexed { i, _ -> i != idx } }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Quitar atributo", tint = brand.errorRed)
                                        }
                                    }
                                }

                                val isSizeAttr = attr.name.contains("talle", ignoreCase = true) || attr.name.contains("talla", ignoreCase = true)
                                val isColorAttr = attr.name.contains("color", ignoreCase = true)
                                if (isSizeAttr) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            R.string.variants_preset_letters to VARIANT_LETTER_SIZE_PRESET,
                                            R.string.variants_preset_numbers to VARIANT_NUMERIC_SIZE_PRESET,
                                            R.string.variants_preset_unique to VARIANT_UNIQUE_SIZE_PRESET
                                        ).forEach { (labelRes, preset) ->
                                            FilterChip(
                                                selected = false,
                                                onClick = {
                                                    val merged = (attr.values + preset).distinctBy { it.lowercase(Locale.ROOT) }.take(20)
                                                    attrs = attrs.mapIndexed { i, a -> if (i == idx) a.copy(values = merged) else a }
                                                },
                                                label = { Text(stringResource(labelRes), fontSize = 11.5.sp) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        }
                                    }
                                }
                                if (isColorAttr) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        VARIANT_COMMON_COLORS.forEach { preset ->
                                            val already = attr.values.any { it.equals(preset.name, ignoreCase = true) }
                                            val swatch = parseHexColorOrNull(preset.hex) ?: brand.primary
                                            FilterChip(
                                                selected = already,
                                                onClick = {
                                                    val nextVals = if (already) {
                                                        attr.values.filterNot { it.equals(preset.name, ignoreCase = true) }
                                                    } else {
                                                        (attr.values + preset.name).take(20)
                                                    }
                                                    attrs = attrs.mapIndexed { i, a -> if (i == idx) a.copy(values = nextVals) else a }
                                                },
                                                leadingIcon = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clip(CircleShape)
                                                            .background(swatch)
                                                            .border(1.dp, brand.border, CircleShape)
                                                    )
                                                },
                                                label = { Text(preset.name, fontSize = 11.sp) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        }
                                    }
                                }

                                // Valores propios
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val draft = valueDrafts[idx].orEmpty()
                                    OutlinedTextField(
                                        value = draft,
                                        onValueChange = { txt -> valueDrafts = valueDrafts + (idx to txt.take(24)) },
                                        label = { Text(stringResource(R.string.variants_add_value_label)) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val clean = draft.trim()
                                            if (clean.isNotEmpty()) {
                                                val nextVals = (attr.values + clean).distinctBy { it.lowercase(Locale.ROOT) }.take(20)
                                                attrs = attrs.mapIndexed { i, a -> if (i == idx) a.copy(values = nextVals) else a }
                                                valueDrafts = valueDrafts + (idx to "")
                                            }
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(stringResource(R.string.variants_add_value_button))
                                    }
                                }

                                if (attr.values.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        attr.values.forEach { v ->
                                            FilterChip(
                                                selected = true,
                                                onClick = {
                                                    val nextVals = attr.values.filterNot { it == v }
                                                    attrs = attrs.mapIndexed { i, a -> if (i == idx) a.copy(values = nextVals) else a }
                                                },
                                                label = { Text(v, fontSize = 11.5.sp) },
                                                trailingIcon = {
                                                    Icon(Icons.Default.Close, contentDescription = "Quitar $v", modifier = Modifier.size(14.dp))
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = brand.accent.copy(alpha = 0.16f),
                                                    selectedLabelColor = brand.textPrimary
                                                ),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (attrs.size < MAX_VARIANT_ATTRIBUTES) {
                        OutlinedButton(
                            onClick = { attrs = attrs + VariantAttributeDef("Opción ${attrs.size + 1}", emptyList()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.variants_add_attr_button))
                        }
                    }

                    Button(
                        onClick = {
                            val generated = ProductVariantMath.generateCombinations(
                                productId = product.id,
                                storeId = storeId,
                                attributes = attrs,
                                existing = variants
                            )
                            variants = generated + trashedVariants
                            if (!hasConvertedStock && product.stock > 0 && generated.isNotEmpty()) {
                                showConvertPicker = true
                            }
                        },
                        enabled = estimatedCombos > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("variants_generate_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.variants_generate_button, estimatedCombos.coerceAtMost(MAX_PRODUCT_VARIANTS)),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (estimatedCombos > MAX_PRODUCT_VARIANTS) {
                        Text(
                            text = stringResource(R.string.variants_limit_notice, MAX_PRODUCT_VARIANTS),
                            color = StockAmber,
                            fontSize = 11.5.sp
                        )
                    }

                    // Foto por color
                    if (colorAttr != null && colorAttr.values.isNotEmpty() && activeVariants.isNotEmpty()) {
                        Surface(
                            color = brand.surface,
                            border = BorderStroke(1.dp, brand.border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.variants_photo_by_color_title),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    colorAttr.values.forEach { colorVal ->
                                        val samplePhoto = activeVariants.firstOrNull { v ->
                                            v.attrs.entries.any { it.key.equals(colorAttr.name, ignoreCase = true) && it.value == colorVal }
                                        }?.photoUrl.orEmpty()
                                        val swatch = parseHexColorOrNull(ProductVariantMath.resolveVariantColorHex(colorVal)) ?: brand.surfaceVariant
                                        Surface(
                                            color = brand.surfaceVariant,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .clickable {
                                                    pendingColorForPhoto = colorAttr.name to colorVal
                                                    colorPhotoPicker.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                .padding(2.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                if (samplePhoto.isNotBlank()) {
                                                    ProductThumbnailBox(
                                                        photoUrl = samplePhoto,
                                                        productName = colorVal,
                                                        category = product.category,
                                                        size = 44.dp
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(44.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(swatch),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            Icons.Default.PhotoLibrary,
                                                            contentDescription = stringResource(R.string.variants_photo_pick_cd, colorVal),
                                                            tint = Color.White.copy(alpha = 0.85f),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                                Text(colorVal, fontSize = 11.sp, color = brand.textPrimary, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Acciones masivas
                    if (activeVariants.isNotEmpty()) {
                        Surface(
                            color = brand.surface,
                            border = BorderStroke(1.dp, brand.border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.variants_bulk_title),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                val groupOptions = remember(attrs) {
                                    buildList {
                                        add("ALL" to "Todas")
                                        attrs.forEach { attr ->
                                            attr.values.forEach { v -> add("${attr.name}=$v" to "${attr.name}: $v") }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    groupOptions.forEach { (key, label) ->
                                        FilterChip(
                                            selected = bulkTarget == key,
                                            onClick = { bulkTarget = key },
                                            label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = bulkStockText,
                                        onValueChange = { bulkStockText = it.filter { c -> c.isDigit() }.take(5) },
                                        label = { Text(stringResource(R.string.variants_bulk_stock_label), fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = bulkPriceText,
                                        onValueChange = { bulkPriceText = it.filter { c -> c.isDigit() || c == '.' }.take(8) },
                                        label = { Text(stringResource(R.string.variants_bulk_price_label), fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = bulkMinText,
                                        onValueChange = { bulkMinText = it.filter { c -> c.isDigit() }.take(4) },
                                        label = { Text(stringResource(R.string.variants_bulk_min_label), fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        val targetIds = if (bulkTarget == "ALL") {
                                            activeVariants.map { it.id }.toSet()
                                        } else {
                                            val k = bulkTarget.substringBefore("=")
                                            val vl = bulkTarget.substringAfter("=")
                                            activeVariants.filter { v -> v.attrs[k] == vl }.map { it.id }.toSet()
                                        }
                                        variants = ProductVariantMath.applyBulkValues(
                                            variants = variants,
                                            targetVariantIds = targetIds,
                                            setStock = bulkStockText.toIntOrNull(),
                                            setPriceOverride = bulkPriceText.toDoubleOrNull(),
                                            setMinStock = bulkMinText.toIntOrNull()
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.variants_bulk_apply), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Lista/grilla de variantes activas
                    activeVariants.forEach { variant ->
                        Surface(
                            color = brand.surface,
                            border = BorderStroke(1.dp, if (variant.stock <= 0) StockAmber.copy(alpha = 0.5f) else brand.border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = variant.resolvedLabel(attrs.map { it.name }),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = variant.visible,
                                        onCheckedChange = { vis ->
                                            variants = variants.map { if (it.id == variant.id) it.copy(visible = vis) else it }
                                        }
                                    )
                                    IconButton(
                                        onClick = {
                                            variants = variants.map {
                                                if (it.id == variant.id) {
                                                    it.copy(deleted = true, deletedAtMs = System.currentTimeMillis())
                                                } else it
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = stringResource(R.string.variants_delete_cd),
                                            tint = brand.errorRed
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = variant.stock.toString(),
                                        onValueChange = { txt ->
                                            val st = txt.filter { it.isDigit() }.toIntOrNull()?.coerceIn(0, 1_000_000) ?: 0
                                            variants = variants.map { if (it.id == variant.id) it.copy(stock = st) else it }
                                        },
                                        label = { Text("Stock", fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = variant.priceOverride?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }.orEmpty(),
                                        onValueChange = { txt ->
                                            val p = txt.filter { it.isDigit() || it == '.' }.toDoubleOrNull()?.takeIf { it > 0.0 }
                                            variants = variants.map { if (it.id == variant.id) it.copy(priceOverride = p) else it }
                                        },
                                        label = { Text(stringResource(R.string.variants_price_optional), fontSize = 10.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1.2f)
                                    )
                                    OutlinedTextField(
                                        value = variant.minStock?.toString().orEmpty(),
                                        onValueChange = { txt ->
                                            val m = txt.filter { it.isDigit() }.toIntOrNull()
                                            variants = variants.map { if (it.id == variant.id) it.copy(minStock = m) else it }
                                        },
                                        label = { Text(stringResource(R.string.variants_min_optional), fontSize = 10.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (callerIsManager) {
                                    OutlinedTextField(
                                        value = variant.unitCostOverride?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }.orEmpty(),
                                        onValueChange = { txt ->
                                            val c = txt.filter { it.isDigit() || it == '.' }.toDoubleOrNull()?.takeIf { it >= 0.0 }
                                            variants = variants.map { if (it.id == variant.id) it.copy(unitCostOverride = c) else it }
                                        },
                                        label = { Text(stringResource(R.string.variants_cost_optional), fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // Papelera de variantes
                    if (trashedVariants.isNotEmpty()) {
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.variants_trash_section, trashedVariants.size),
                                    color = brand.textSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                                trashedVariants.forEach { tv ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${tv.resolvedLabel()} (${tv.stock} u.)",
                                            color = brand.textMuted,
                                            fontSize = 12.5.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = {
                                                variants = variants.map {
                                                    if (it.id == tv.id) it.copy(deleted = false, deletedAtMs = 0L, deletedBy = "") else it
                                                }
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.variants_restore_button))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = brand.border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brand.surface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Cancelar", color = brand.textMuted)
                    }
                    Button(
                        onClick = { onSave(attrs, variants, emptyList()) },
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("variants_save_button")
                    ) {
                        Text(
                            text = stringResource(R.string.variants_save_button),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showConvertPicker) {
        AlertDialog(
            onDismissRequest = { showConvertPicker = false },
            title = { Text(stringResource(R.string.variants_convert_title, product.stock)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(stringResource(R.string.variants_convert_hint, product.stock), fontSize = 13.sp)
                    activeVariants.forEach { v ->
                        OutlinedButton(
                            onClick = {
                                variants = ProductVariantMath.convertStockToVariant(variants, v.id, product.stock)
                                hasConvertedStock = true
                                showConvertPicker = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text(v.resolvedLabel(attrs.map { it.name }))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showConvertPicker = false }) { Text("Después") }
            }
        )
    }

    val colorEdit = editorTargetForColor
    if (colorEdit != null) {
        val (attrName, colorVal, pickedUri) = colorEdit
        ProductPhotoEditorDialog(
            storeId = storeId,
            photoKey = "${product.id}_color_${colorVal.lowercase(Locale.ROOT).replace(" ", "_")}",
            sourceUri = pickedUri,
            openedFromNewPick = true,
            storeBrandColor = brand.accent,
            onDismiss = { editorTargetForColor = null },
            onUseAsIs = {
                variants = ProductVariantMath.propagatePhotoToColor(variants, attrName, colorVal, pickedUri)
                editorTargetForColor = null
            },
            onSaved = { outcome ->
                variants = ProductVariantMath.propagatePhotoToColor(variants, attrName, colorVal, outcome.savedUri)
                editorTargetForColor = null
            }
        )
    }
}

/**
 * Grilla expandida dentro de cada tarjeta de producto en Stock para ajustes +1, −1 y cantidad exacta por variante.
 */
@Composable
fun StockExpandedVariantGrid(
    product: KazitaProduct,
    variants: List<ProductVariant>,
    isLoading: Boolean,
    isAdmin: Boolean,
    onAdjustDelta: (variantId: String, delta: Int) -> Unit,
    onRequestExactQty: (ProductVariant) -> Unit,
    onOpenManager: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(brand.surfaceVariant.copy(alpha = 0.65f))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isLoading && variants.isEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(6.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = brand.accent)
                Text("Cargando variantes…", fontSize = 12.sp, color = brand.textSecondary)
            }
        } else {
            val active = variants.filter { !it.deleted }
            active.forEach { v ->
                val colorHex = v.attrs.entries.firstOrNull { it.key.equals("Color", ignoreCase = true) }?.value
                    ?.let { ProductVariantMath.resolveVariantColorHex(it) }
                val swatch = parseHexColorOrNull(colorHex)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (swatch != null) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.dp, brand.border, CircleShape)
                            )
                        }
                        Column {
                            Text(
                                text = v.resolvedLabel(product.variantAttributes.map { it.name }),
                                color = brand.textPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val effPrice = v.priceOverride?.takeIf { it > 0.0 }
                            if (effPrice != null) {
                                Text(formatCurrency(effPrice), fontSize = 11.sp, color = brand.textSecondary)
                            }
                        }
                    }
                    if (isAdmin) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onAdjustDelta(v.id, -1) },
                                enabled = v.stock > 0
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Restar 1", modifier = Modifier.size(18.dp))
                            }
                            TextButton(
                                onClick = { onRequestExactQty(v) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = "${v.stock} u.",
                                    color = if (v.stock <= 0) brand.errorRed else brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            IconButton(onClick = { onAdjustDelta(v.id, 1) }) {
                                Icon(Icons.Default.Add, contentDescription = "Sumar 1", modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        Text(
                            text = "${v.stock} u.",
                            color = if (v.stock <= 0) brand.errorRed else brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }
            if (isAdmin) {
                TextButton(
                    onClick = onOpenManager,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.variants_manage_button), color = brand.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * Hoja de selección de variantes en Vender: chips por atributo + grilla rápida para agregar varias cantidades de una vez.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VariantSaleSelectorSheet(
    product: KazitaProduct,
    variants: List<ProductVariant>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onAddLines: (List<CartLineItem>) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val active = remember(variants) { variants.filter { !it.deleted && it.visible } }
    val attrDefs = remember(product, active) {
        if (product.variantAttributes.isNotEmpty()) product.variantAttributes
        else {
            val keys = active.flatMap { it.attrs.keys }.distinct()
            keys.map { k -> VariantAttributeDef(k, active.mapNotNull { it.attrs[k] }.distinct()) }
        }
    }
    var useGridMode by remember { mutableStateOf(false) }
    var selectedValues by remember(product.id) {
        mutableStateOf(
            attrDefs.mapNotNull { a -> a.values.firstOrNull()?.let { a.name to it } }.toMap()
        )
    }
    var quickQtyByVariant by remember(product.id) { mutableStateOf(mapOf<String, Int>()) }
    var singleQty by remember { mutableIntStateOf(1) }

    val selectedVariant = remember(active, selectedValues) {
        active.firstOrNull { v -> selectedValues.all { (k, vl) -> v.attrs[k] == vl } }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = brand.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProductThumbnailBox(
                    photoUrl = selectedVariant?.effectivePhotoUrl(product.photoUrl) ?: product.photoUrl,
                    productName = product.name,
                    category = product.category,
                    size = 56.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val effPrice = selectedVariant?.effectivePrice(product.salePrice) ?: product.effectiveSalePrice()
                    Text(formatCurrency(effPrice), color = brand.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !useGridMode,
                    onClick = { useGridMode = false },
                    label = { Text(stringResource(R.string.variants_sale_tab_chips)) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = useGridMode,
                    onClick = { useGridMode = true },
                    label = { Text(stringResource(R.string.variants_sale_tab_grid)) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }

            if (isLoading && active.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = brand.accent)
                }
            } else if (!useGridMode) {
                attrDefs.forEach { attr ->
                    Text(attr.name, color = brand.textSecondary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isColor = attr.name.equals("Color", ignoreCase = true)
                        attr.values.forEach { value ->
                            val isSelected = selectedValues[attr.name] == value
                            val comboHasStock = active.any { v ->
                                v.attrs[attr.name] == value && v.stock > 0
                            }
                            val swatch = if (isColor) parseHexColorOrNull(ProductVariantMath.resolveVariantColorHex(value)) else null
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedValues = selectedValues + (attr.name to value) },
                                leadingIcon = swatch?.let { c ->
                                    {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(c)
                                                .border(1.dp, brand.border, CircleShape)
                                        )
                                    }
                                },
                                label = { Text(value, fontSize = 12.5.sp) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .alpha(if (comboHasStock || product.allowPreOrderWithoutStock) 1f else 0.5f)
                            )
                        }
                    }
                }
                val v = selectedVariant
                if (v != null) {
                    val stockLabel = when {
                        v.stock > 0 -> "Stock: ${v.stock} u."
                        product.allowPreOrderWithoutStock -> stringResource(R.string.variants_sale_preorder)
                        else -> stringResource(R.string.variants_sale_no_stock)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${v.resolvedLabel(attrDefs.map { it.name })} • $stockLabel",
                            color = if (v.stock > 0) brand.textPrimary else StockAmber,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (singleQty > 1) singleQty-- }) {
                                Icon(Icons.Default.Remove, contentDescription = "Restar 1")
                            }
                            Text("$singleQty", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 6.dp))
                            IconButton(
                                onClick = {
                                    val max = if (v.stock > 0) v.stock else if (product.allowPreOrderWithoutStock) 99 else 0
                                    if (singleQty < max) singleQty++
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Sumar 1")
                            }
                        }
                    }
                    Button(
                        onClick = {
                            onAddLines(
                                listOf(
                                    CartLineItem(
                                        product = product,
                                        quantity = singleQty.coerceAtLeast(1),
                                        variantId = v.id,
                                        variantLabel = v.resolvedLabel(attrDefs.map { it.name }),
                                        variantPriceOverride = v.priceOverride,
                                        variantPhotoUrl = v.photoUrl,
                                        variantStock = v.stock
                                    )
                                )
                            )
                            onDismiss()
                        },
                        enabled = v.stock > 0 || product.allowPreOrderWithoutStock,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("variant_sale_add_button")
                    ) {
                        Text(
                            text = stringResource(R.string.variants_sale_add_cta, singleQty),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    active.forEach { v ->
                        val q = quickQtyByVariant[v.id] ?: 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (v.stock > 0 || product.allowPreOrderWithoutStock) 1f else 0.5f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(v.resolvedLabel(attrDefs.map { it.name }), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = brand.textPrimary)
                                Text(
                                    text = if (v.stock > 0) "${v.stock} u. • ${formatCurrency(v.effectivePrice(product.salePrice))}"
                                    else if (product.allowPreOrderWithoutStock) stringResource(R.string.variants_sale_preorder)
                                    else stringResource(R.string.variants_sale_no_stock),
                                    fontSize = 11.5.sp,
                                    color = if (v.stock > 0) brand.textSecondary else StockAmber
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { quickQtyByVariant = quickQtyByVariant + (v.id to (q - 1).coerceAtLeast(0)) },
                                    enabled = q > 0
                                ) { Icon(Icons.Default.Remove, contentDescription = "Restar 1") }
                                Text("$q", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 4.dp))
                                IconButton(
                                    onClick = {
                                        val max = if (v.stock > 0) v.stock else if (product.allowPreOrderWithoutStock) 99 else 0
                                        if (q < max) quickQtyByVariant = quickQtyByVariant + (v.id to q + 1)
                                    },
                                    enabled = v.stock > 0 || product.allowPreOrderWithoutStock
                                ) { Icon(Icons.Default.Add, contentDescription = "Sumar 1") }
                            }
                        }
                    }
                }
                val totalSelected = quickQtyByVariant.values.sum()
                Button(
                    onClick = {
                        val lines = active.mapNotNull { v ->
                            val q = quickQtyByVariant[v.id] ?: 0
                            if (q <= 0) null
                            else CartLineItem(
                                product = product,
                                quantity = q,
                                variantId = v.id,
                                variantLabel = v.resolvedLabel(attrDefs.map { it.name }),
                                variantPriceOverride = v.priceOverride,
                                variantPhotoUrl = v.photoUrl,
                                variantStock = v.stock
                            )
                        }
                        if (lines.isNotEmpty()) {
                            onAddLines(lines)
                            onDismiss()
                        }
                    },
                    enabled = totalSelected > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.variants_sale_add_cta, totalSelected), color = brand.onAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Atajo "Cambio de talle o color": elige otra variante del mismo producto y muestra la diferencia de precio.
 */
@Composable
fun SizeColorExchangeDialog(
    product: KazitaProduct,
    oldVariantId: String,
    oldVariantLabel: String,
    oldUnitPricePaid: Double,
    variants: List<ProductVariant>,
    onDismiss: () -> Unit,
    onConfirmExchange: (newVariant: ProductVariant, priceDifference: Double) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val candidates = remember(variants, oldVariantId) {
        variants.filter { !it.deleted && it.visible && it.id != oldVariantId && it.stock > 0 }
    }
    var selected by remember { mutableStateOf(candidates.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = brand.accent)
                Text(stringResource(R.string.variants_exchange_title, oldVariantLabel.ifBlank { product.name }))
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.variants_exchange_select_new), fontSize = 13.sp, color = brand.textSecondary)
                if (candidates.isEmpty()) {
                    Text("No hay otras variantes con stock disponible.", fontSize = 13.sp, color = StockAmber)
                } else {
                    candidates.forEach { v ->
                        val isSel = selected?.id == v.id
                        val effPrice = v.effectivePrice(product.salePrice)
                        val diff = effPrice - oldUnitPricePaid
                        Surface(
                            color = if (isSel) brand.accent.copy(alpha = 0.14f) else brand.surfaceVariant,
                            border = BorderStroke(1.dp, if (isSel) brand.accent else brand.border),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected = v }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(v.resolvedLabel(product.variantAttributes.map { it.name }), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = brand.textPrimary)
                                    Text("${v.stock} u. • ${formatCurrency(effPrice)}", fontSize = 11.5.sp, color = brand.textSecondary)
                                }
                                Text(
                                    text = when {
                                        kotlin.math.abs(diff) < 0.5 -> stringResource(R.string.variants_exchange_diff_even)
                                        diff > 0 -> stringResource(R.string.variants_exchange_diff_pay, formatCurrency(diff))
                                        else -> stringResource(R.string.variants_exchange_diff_favor, formatCurrency(-diff))
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (diff > 0.5) StockAmber else brand.accent
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosen = selected ?: return@Button
                    val diff = chosen.effectivePrice(product.salePrice) - oldUnitPricePaid
                    onConfirmExchange(chosen, diff)
                },
                enabled = selected != null,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.variants_exchange_confirm), color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancelar") }
        }
    )
}
