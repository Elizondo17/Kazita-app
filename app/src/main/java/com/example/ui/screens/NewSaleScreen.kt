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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartLineItem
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
    val isProfitUnlocked by viewModel.isProfitUnlocked.collectAsState()

    val isAdmin = session?.role == KazitaRole.OWNER_ADMIN || session?.role == KazitaRole.SUPERUSER
    val showProfit = isAdmin || isProfitUnlocked

    var selectedSellerId by remember(activeSeller, members) {
        mutableStateOf(activeSeller?.id ?: members.firstOrNull()?.id ?: "")
    }
    var search by remember { mutableStateOf("") }
    val cartQtyMap = remember { mutableStateMapOf<String, Int>() }

    val availableProducts = remember(products, search) {
        products.filter {
            it.stock > 0 && (search.isBlank() || it.name.contains(search, ignoreCase = true))
        }
    }

    val cartLines = remember(products, cartQtyMap.toMap()) {
        cartQtyMap.entries.mapNotNull { (prodId, qty) ->
            val prod = products.firstOrNull { it.id == prodId }
            if (prod != null && qty > 0) CartLineItem(prod, qty.coerceAtMost(prod.stock)) else null
        }
    }
    val totalAmount = cartLines.sumOf { it.subtotal }
    val totalSellerProfit = cartLines.sumOf { it.sellerProfitSubtotal }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StoneBackground)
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
                        color = TextDark,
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
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SteelSlate) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardWhite, RoundedCornerShape(14.dp))
                )
            }

            items(availableProducts, key = { it.id }) { prod ->
                val qty = cartQtyMap[prod.id] ?: 0
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(
                        width = if (qty > 0) 1.5.dp else 1.dp,
                        color = if (qty > 0) brand.accent else CardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = prod.name,
                                color = TextDark,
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
                                StockBadgeChip(stock = prod.stock, minStock = prod.minStock)
                            }
                            if (showProfit) {
                                Text(
                                    text = "Ganancia fija: ${formatCurrency(prod.fixedSellerProfit)} c/u",
                                    color = StockGreen,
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
                                Icon(Icons.Default.Remove, contentDescription = "Restar unidad", tint = SteelSlate)
                            }
                            Text(
                                text = qty.toString(),
                                color = TextDark,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            IconButton(
                                onClick = {
                                    if (qty < prod.stock) {
                                        cartQtyMap[prod.id] = qty + 1
                                    }
                                },
                                enabled = qty < prod.stock,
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
            color = CardWhite,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, CardBorder),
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
                            color = TextSecondaryDark,
                            fontSize = 12.sp
                        )
                        Text(
                            text = formatCurrency(totalAmount),
                            color = brand.accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Ganancia vendedor",
                            color = TextMutedLight,
                            fontSize = 11.sp
                        )
                        Text(
                            text = if (showProfit) formatCurrency(totalSellerProfit) else "$ ••••",
                            color = if (showProfit) StockGreen else TextMutedLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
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
