package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.formatCurrency
import com.example.ui.components.StockBadgeChip
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.SteelSlate
import com.example.ui.theme.StockGreen
import com.example.ui.theme.StoneBackground
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.viewmodel.KazitaViewModel

private enum class StockFilter(val label: String) {
    ALL("Todos"),
    LOW_OR_OUT("Stock Bajo / Agotado"),
    OUT_ONLY("Agotados (0)")
}

@Composable
fun StockManagementScreen(
    viewModel: KazitaViewModel,
    onRequestPinUnlock: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val isProfitUnlocked by viewModel.isProfitUnlocked.collectAsState()

    val isAdmin = session?.role == KazitaRole.OWNER_ADMIN || session?.role == KazitaRole.SUPERUSER
    val canViewFixedProfits = isAdmin || isProfitUnlocked

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(StockFilter.ALL) }
    var editingProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }

    val filtered = remember(products, query, filter) {
        products.filter { prod ->
            val matchesQuery = query.isBlank() ||
                prod.name.contains(query, ignoreCase = true) ||
                prod.category.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                StockFilter.ALL -> true
                StockFilter.LOW_OR_OUT -> prod.isOutOfStock || prod.isLowStock
                StockFilter.OUT_ONLY -> prod.isOutOfStock
            }
            matchesQuery && matchesFilter
        }
    }

    Scaffold(
        containerColor = StoneBackground,
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductDialog = true
                    },
                    containerColor = brand.accent,
                    contentColor = brand.onAccent,
                    modifier = Modifier.testTag("add_product_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar producto")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar por producto o categoría...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SteelSlate) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardWhite, RoundedCornerShape(14.dp))
                        .testTag("stock_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StockFilter.entries.forEach { option ->
                        val selected = filter == option
                        FilterChip(
                            selected = selected,
                            onClick = { filter = option },
                            label = { Text(option.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            )
                        )
                    }
                }
            }

            if (!isAdmin) {
                item {
                    Surface(
                        color = CardWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = brand.accent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isProfitUnlocked) "Ganancia fija visible por unidad"
                                    else "Modo Mostrador: ganancia fija oculta ($•••)",
                                    color = TextSecondaryDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (isProfitUnlocked) viewModel.lockProfits() else onRequestPinUnlock()
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isProfitUnlocked) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Alternar visibilidad de ganancias",
                                    tint = brand.accent
                                )
                            }
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stock_product_card_${prod.id}")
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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = prod.name,
                                    color = TextDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = prod.category,
                                    color = TextMutedLight,
                                    fontSize = 12.sp
                                )
                            }
                            StockBadgeChip(stock = prod.stock, minStock = prod.minStock)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PriceStatPill(
                                label = "Precio Venta",
                                value = formatCurrency(prod.salePrice),
                                valueColor = brand.accent,
                                modifier = Modifier.weight(1f)
                            )
                            if (isAdmin) {
                                PriceStatPill(
                                    label = "Costo Unit.",
                                    value = formatCurrency(prod.unitCost),
                                    valueColor = SteelSlate,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            PriceStatPill(
                                label = "Gan. Fija Vend.",
                                value = if (canViewFixedProfits) formatCurrency(prod.fixedSellerProfit) else "$ •••",
                                valueColor = if (canViewFixedProfits) StockGreen else TextMutedLight,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (isAdmin) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.quickRestockProduct(prod.id, 1) },
                                    border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("restock_plus1_${prod.id}")
                                ) {
                                    Text("+1 Stock", color = brand.primary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.quickRestockProduct(prod.id, 5) },
                                    border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("restock_plus5_${prod.id}")
                                ) {
                                    Text("+5 Stock", color = brand.primary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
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
                                    Icon(Icons.Default.Edit, contentDescription = "Editar producto", tint = SteelSlate)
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
            onDismiss = { showProductDialog = false },
            onSave = { name, category, stock, minStock, salePrice, unitCost, fixedProfit ->
                val ok = viewModel.saveProduct(
                    existingId = editingProduct?.id,
                    name = name,
                    category = category,
                    stock = stock,
                    minStock = minStock,
                    salePrice = salePrice,
                    unitCost = unitCost,
                    fixedSellerProfit = fixedProfit
                )
                if (ok) showProductDialog = false
            }
        )
    }
}

@Composable
private fun PriceStatPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(text = label, color = TextMutedLight, fontSize = 10.5.sp)
            Text(text = value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ProductEditorDialog(
    initial: KazitaProduct?,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, Double, Double, Double) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "General") }
    var stockText by remember { mutableStateOf((initial?.stock ?: 10).toString()) }
    var minStockText by remember { mutableStateOf((initial?.minStock ?: 3).toString()) }
    var salePriceText by remember { mutableStateOf(initial?.salePrice?.toInt()?.toString() ?: "") }
    var unitCostText by remember { mutableStateOf(initial?.unitCost?.toInt()?.toString() ?: "") }
    var fixedProfitText by remember { mutableStateOf(initial?.fixedSellerProfit?.toInt()?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = if (initial == null) "Nuevo Producto" else "Editar Producto",
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del producto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoría") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Stock actual") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minStockText,
                        onValueChange = { minStockText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Stock mín.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = salePriceText,
                    onValueChange = { salePriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Precio de venta ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = unitCostText,
                        onValueChange = { unitCostText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Costo unit. ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fixedProfitText,
                        onValueChange = { fixedProfitText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Ganancia fija ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        category,
                        stockText.toIntOrNull() ?: 0,
                        minStockText.toIntOrNull() ?: 3,
                        salePriceText.toDoubleOrNull() ?: 0.0,
                        unitCostText.toDoubleOrNull() ?: 0.0,
                        fixedProfitText.toDoubleOrNull() ?: 0.0
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar Cambios", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = TextMutedLight)
            }
        }
    )
}
