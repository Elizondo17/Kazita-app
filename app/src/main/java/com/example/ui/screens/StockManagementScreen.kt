package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.formatCurrency
import com.example.ui.components.CollapsibleLowStockAlertRow
import com.example.ui.components.ProductColorChipsRow
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel

private enum class StockFilter(val label: String) {
    ALL("Todos"),
    LOW_OR_OUT("Stock Bajo / Agotado"),
    OUT_ONLY("Agotados (0)"),
    HIDDEN("Ocultos")
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun StockManagementScreen(
    viewModel: KazitaViewModel,
    onCreateSocialPost: (List<String>) -> Unit = {},
    onSelectionModeChanged: (Boolean) -> Unit = {}
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val session by viewModel.sessionUser.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val visibleLowStockAlerts by viewModel.activeVisibleLowStockAlerts.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()

    val isAdmin = session?.role?.isStoreManager == true
    val callerIsOwner = session?.role == KazitaRole.OWNER || session?.role == KazitaRole.SUPERUSER
    val showSensitive = !isSensitiveHidden
    val showProfit = if (isAdmin) !isSensitiveHidden else !isSellerProfitHidden

    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(StockFilter.ALL) }
    var editingProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }
    var productPendingDelete by remember { mutableStateOf<KazitaProduct?>(null) }
    var selectedPostIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }

    androidx.compose.runtime.LaunchedEffect(selectedPostIds.isNotEmpty()) {
        onSelectionModeChanged(selectedPostIds.isNotEmpty())
    }

    val availableFilters = remember(isAdmin) {
        if (isAdmin) StockFilter.entries else StockFilter.entries.filterNot { it == StockFilter.HIDDEN }
    }

    val filtered = remember(products, query, filter) {
        products.filter { prod ->
            val matchesQuery = query.isBlank() ||
                prod.name.contains(query, ignoreCase = true) ||
                prod.category.contains(query, ignoreCase = true) ||
                prod.detectedColors.any { it.contains(query, ignoreCase = true) }
            val matchesFilter = when (filter) {
                StockFilter.ALL -> true
                StockFilter.LOW_OR_OUT -> prod.isOutOfStock || prod.isLowStock
                StockFilter.OUT_ONLY -> prod.isOutOfStock
                StockFilter.HIDDEN -> !prod.visible
            }
            matchesQuery && matchesFilter
        }
    }

    fun togglePostSelection(productId: String) {
        selectedPostIds = if (productId in selectedPostIds) {
            selectedPostIds.filterNot { it == productId }
        } else {
            if (selectedPostIds.size >= 12) {
                viewModel.notifyFeedbackMessage("Podés elegir hasta 12 productos por publicación.")
                selectedPostIds
            } else {
                selectedPostIds + productId
            }
        }
    }

    Scaffold(
        containerColor = brand.background,
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            if (isAdmin && selectedPostIds.isEmpty()) {
                FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductDialog = true
                    },
                    containerColor = brand.accent,
                    contentColor = brand.onAccent,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("add_product_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar producto")
                }
            }
        },
        bottomBar = {
            if (selectedPostIds.isNotEmpty()) {
                Surface(
                    color = brand.surface,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .testTag("stock_social_selection_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { selectedPostIds = emptyList() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("stock_social_selection_cancel")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.social_post_selection_cancel), maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                val ids = selectedPostIds
                                selectedPostIds = emptyList()
                                onCreateSocialPost(ids)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("stock_social_selection_create")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.social_post_selection_bar_cta, selectedPostIds.size),
                                color = brand.onAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .testTag("stock_lazy_column"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 104.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar por producto, categoría o color...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = brand.secondaryContent) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brand.surface, RoundedCornerShape(14.dp))
                        .bringIntoViewOnFocus()
                        .testTag("stock_search_input")
                )
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableFilters.forEach { option ->
                        val selected = filter == option
                        FilterChip(
                            selected = selected,
                            onClick = { filter = option },
                            label = {
                                Text(
                                    text = option.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            )
                        )
                    }
                }
            }

            if (isAdmin && visibleLowStockAlerts.isNotEmpty()) {
                item {
                    CollapsibleLowStockAlertRow(
                        products = visibleLowStockAlerts,
                        onDismissProduct = { viewModel.dismissLowStockAlert(it) },
                        onDismissAll = { viewModel.dismissAllLowStockAlerts() }
                    )
                }
            }

            if (products.isNotEmpty() && selectedPostIds.isEmpty()) {
                item {
                    Surface(
                        color = brand.primary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                            Text(
                                text = stringResource(R.string.social_post_long_press_hint),
                                color = brand.textSecondary,
                                fontSize = 11.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_products_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.empty_products_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = if (products.isEmpty()) {
                                    stringResource(R.string.empty_products_body)
                                } else {
                                    stringResource(R.string.empty_products_filter_body)
                                },
                                color = brand.textMuted,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                            if (products.isEmpty() && isAdmin) {
                                Button(
                                    onClick = {
                                        editingProduct = null
                                        showProductDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("empty_products_cta_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.empty_products_cta),
                                        color = brand.onAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (products.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = {
                                        query = ""
                                        filter = StockFilter.ALL
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("Limpiar filtros", color = brand.primaryContent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { prod ->
                val isSelectedForPost = prod.id in selectedPostIds
                val priceResolved = prod.resolveEffectivePrice()
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelectedForPost) brand.accent.copy(alpha = 0.08f) else brand.surface
                    ),
                    border = BorderStroke(
                        width = if (isSelectedForPost) 1.8.dp else 1.dp,
                        color = when {
                            isSelectedForPost -> brand.accent
                            prod.visible -> brand.border
                            else -> brand.textMuted.copy(alpha = 0.5f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                if (selectedPostIds.isNotEmpty()) {
                                    togglePostSelection(prod.id)
                                }
                            },
                            onLongClick = {
                                togglePostSelection(prod.id)
                            }
                        )
                        .testTag("stock_product_card_${prod.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            ProductThumbnailBox(
                                photoUrl = prod.photoUrl,
                                productName = prod.name,
                                category = prod.category,
                                size = 58.dp,
                                dimmed = prod.isOutOfStock
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = prod.name,
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StockBadgeChip(
                                        stock = prod.stock,
                                        minStock = prod.minStock,
                                        isOutOfStock = prod.isOutOfStock,
                                        allowPreOrderWithoutStock = prod.allowPreOrderWithoutStock
                                    )
                                }
                                Text(
                                    text = prod.category +
                                        (if (!prod.visible) " • Oculto" else "") +
                                        (if (prod.allowPreOrderWithoutStock) " • Permite encargo" else ""),
                                    color = brand.textMuted,
                                    fontSize = 11.5.sp
                                )
                                ProductColorChipsRow(colors = prod.detectedColors)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PriceStatPill(
                                label = if (priceResolved.hasActiveOffer) "Oferta (-${priceResolved.discountPercent}%)" else "Precio Venta",
                                value = formatCurrency(priceResolved.effectivePrice),
                                valueColor = brand.accent,
                                strikethroughValue = if (priceResolved.hasActiveOffer) formatCurrency(priceResolved.basePrice) else null,
                                modifier = Modifier.weight(1f)
                            )
                            if (isAdmin && showSensitive) {
                                PriceStatPill(
                                    label = "Costo Unit.",
                                    value = formatCurrency(prod.unitCost),
                                    valueColor = brand.secondaryContent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (showProfit) {
                                val profitPerUnit = prod.effectiveSellerProfitPerUnit()
                                val profitText = when {
                                    !prod.commission.enabled && profitPerUnit <= 0.0 -> "Sin comisión"
                                    isAdmin && prod.commission.isPercent && prod.commission.enabled ->
                                        "${prod.commission.value.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }}% (${formatCurrency(profitPerUnit)})"
                                    else -> formatCurrency(profitPerUnit)
                                }
                                PriceStatPill(
                                    label = if (prod.commission.isPercent && prod.commission.enabled) "Gan. Vend. (%)" else "Gan. Vend.",
                                    value = profitText,
                                    valueColor = if (prod.commission.enabled || profitPerUnit > 0.0) brand.positiveGreen else brand.textMuted,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (isAdmin) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.quickRestockProduct(prod.id, -1) },
                                    enabled = prod.stock > 0,
                                    border = BorderStroke(1.dp, brand.border),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("restock_minus1_${prod.id}")
                                ) {
                                    Text("-1", color = brand.secondaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.quickRestockProduct(prod.id, 1) },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("restock_plus1_${prod.id}")
                                ) {
                                    Text("+1", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.quickRestockProduct(prod.id, 5) },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("restock_plus5_${prod.id}")
                                ) {
                                    Text("+5", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                                IconButton(
                                    onClick = { viewModel.toggleProductVisibility(prod.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("toggle_visibility_${prod.id}")
                                ) {
                                    Icon(
                                        imageVector = if (prod.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (prod.visible) "Ocultar producto" else "Mostrar producto",
                                        tint = if (prod.visible) brand.primaryContent else brand.textMuted
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingProduct = prod
                                        showProductDialog = true
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("edit_product_${prod.id}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar producto", tint = brand.secondaryContent)
                                }
                                IconButton(
                                    onClick = { productPendingDelete = prod },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("delete_product_${prod.id}")
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar producto", tint = brand.errorRed)
                                }
                            }

                            if (callerIsOwner) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleProductAllowPreOrder(prod.id) },
                                    border = BorderStroke(
                                        1.dp,
                                        if (prod.allowPreOrderWithoutStock) brand.accent.copy(alpha = 0.7f) else brand.border
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                        .testTag("toggle_preorder_${prod.id}")
                                ) {
                                    Text(
                                        text = if (prod.allowPreOrderWithoutStock) {
                                            "Encargo sin stock: PERMITIDO (toca para desactivar)"
                                        } else {
                                            "Encargo sin stock: DESACTIVADO (solo dueño)"
                                        },
                                        color = if (prod.allowPreOrderWithoutStock) brand.accent else brand.textMuted,
                                        fontSize = 11.5.sp,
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
    }

    if (showProductDialog) {
        ProductEditorDialog(
            initial = editingProduct,
            callerIsOwner = callerIsOwner,
            onDismiss = { showProductDialog = false },
            onSave = { name, category, stock, minStock, salePrice, unitCost, fixedProfit, photoUrl, colors, visible, allowPreOrder, preOrderDepositAmount, commission, offer ->
                val ok = viewModel.saveProduct(
                    existingId = editingProduct?.id,
                    name = name,
                    category = category,
                    stock = stock,
                    minStock = minStock,
                    salePrice = salePrice,
                    unitCost = unitCost,
                    fixedSellerProfit = fixedProfit,
                    photoUrl = photoUrl,
                    detectedColors = colors,
                    visible = visible,
                    allowPreOrderWithoutStock = allowPreOrder,
                    preOrderDepositAmount = preOrderDepositAmount,
                    commission = commission,
                    offer = offer
                )
                if (ok) showProductDialog = false
            }
        )
    }

    val deletingTarget = productPendingDelete
    if (deletingTarget != null) {
        AlertDialog(
            onDismissRequest = { productPendingDelete = null },
            containerColor = brand.surface,
            title = {
                Text(
                    text = "Eliminar producto",
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary
                )
            },
            text = {
                Text(
                    text = "¿Eliminar '${deletingTarget.name}'? Se borrará del stock y del catálogo público, pero tus ventas y encargos pasados se conservarán intactos.",
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteProduct(deletingTarget.id)
                        productPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_product_button")
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { productPendingDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }
}

@Composable
private fun PriceStatPill(
    label: String,
    value: String,
    valueColor: Color,
    strikethroughValue: String? = null,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    Surface(
        color = brand.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, brand.border),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(text = label, color = brand.textMuted, fontSize = 10.5.sp)
            if (!strikethroughValue.isNullOrBlank()) {
                Text(
                    text = strikethroughValue,
                    color = brand.textMuted,
                    fontSize = 11.sp,
                    textDecoration = TextDecoration.LineThrough
                )
            }
            Text(text = value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
