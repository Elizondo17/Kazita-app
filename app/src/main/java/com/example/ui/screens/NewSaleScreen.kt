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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartLineItem
import com.example.data.model.formatCurrency
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.StockBadgeChip
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun NewSaleScreen(
    viewModel: KazitaViewModel,
    onSaleCompleted: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()

    val isAdmin = session?.role?.isStoreManager == true
    val showProfit = if (isAdmin) !isSensitiveHidden else !isSellerProfitHidden

    var selectedSellerId by remember(activeSeller, members) {
        mutableStateOf(activeSeller?.id ?: members.firstOrNull()?.id ?: "")
    }
    var search by remember { mutableStateOf("") }
    val cartQtyMap = remember { mutableStateMapOf<String, Int>() }

    val availableProducts = remember(products, search) {
        products
            .filter { search.isBlank() || it.name.contains(search, ignoreCase = true) }
            .sortedWith(compareBy<com.example.data.model.KazitaProduct> { it.isOutOfStock }.thenBy { it.name.lowercase() })
    }

    val cartLines = remember(products, cartQtyMap.toMap()) {
        cartQtyMap.entries.mapNotNull { (prodId, qty) ->
            val prod = products.firstOrNull { it.id == prodId }
            if (prod != null && qty > 0 && !prod.isOutOfStock) {
                val maxQty = prod.stock.coerceAtLeast(0)
                CartLineItem(prod, qty.coerceAtMost(maxQty))
            } else null
        }
    }
    val totalAmount = cartLines.sumOf { it.subtotal }
    val totalSellerProfit = cartLines.sumOf { it.sellerProfitSubtotal }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Vendedor que registra la venta:",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        members.forEach { member ->
                            val selected = member.id == selectedSellerId
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSellerId = member.id },
                                label = {
                                    Text(
                                        text = member.name,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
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
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Buscar producto en stock...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = brand.secondaryContent) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brand.surface, RoundedCornerShape(14.dp))
                )
            }

            items(availableProducts, key = { it.id }) { prod ->
                val qty = cartQtyMap[prod.id] ?: 0
                val maxQty = prod.stock.coerceAtLeast(0)
                val outOfStock = prod.isOutOfStock
                val unitProfit = prod.effectiveSellerProfitPerUnit()
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(
                        width = if (qty > 0) 1.5.dp else 1.dp,
                        color = if (qty > 0) brand.accent else brand.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (outOfStock) 0.72f else 1f)
                        .testTag("sale_product_card_${prod.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductThumbnailBox(
                            photoUrl = prod.photoUrl,
                            productName = prod.name,
                            category = prod.category,
                            size = 48.dp,
                            dimmed = outOfStock
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = prod.name,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = formatCurrency(prod.salePrice),
                                    color = brand.accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                                StockBadgeChip(
                                    stock = prod.stock,
                                    minStock = prod.minStock,
                                    isOutOfStock = outOfStock,
                                    allowPreOrderWithoutStock = prod.allowPreOrderWithoutStock
                                )
                            }
                            if (showProfit && !outOfStock) {
                                Text(
                                    text = "Ganancia vend.: ${formatCurrency(unitProfit)} c/u",
                                    color = if (unitProfit > 0.0) brand.positiveGreen else brand.textMuted,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (qty > 0) {
                                        if (qty == 1) cartQtyMap.remove(prod.id) else cartQtyMap[prod.id] = qty - 1
                                    }
                                },
                                enabled = qty > 0,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sale_minus_${prod.id}")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Restar unidad", tint = brand.secondaryContent)
                            }
                            Text(
                                text = qty.toString(),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            IconButton(
                                onClick = {
                                    if (qty < maxQty) {
                                        cartQtyMap[prod.id] = qty + 1
                                    }
                                },
                                enabled = qty < maxQty,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sale_plus_${prod.id}")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Sumar unidad", tint = brand.accent)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Checkout Summary Bar
        Surface(
            color = brand.surface,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, brand.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total de la venta (${cartLines.sumOf { it.quantity }} u.)",
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = formatCurrency(totalAmount),
                            color = brand.accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                    }
                    if (showProfit) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Ganancia vendedor",
                                color = brand.textMuted,
                                fontSize = 11.sp
                            )
                            Text(
                                text = formatCurrency(totalSellerProfit),
                                color = brand.positiveGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (viewModel.completeSale(cartLines, selectedSellerId)) {
                            cartQtyMap.clear()
                            onSaleCompleted()
                        }
                    },
                    enabled = cartLines.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("confirm_sale_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirmar Venta ${if (totalAmount > 0) formatCurrency(totalAmount) else ""}",
                        color = brand.onAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
