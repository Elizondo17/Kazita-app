package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KazitaRole
import com.example.data.model.PreOrderStatus
import com.example.data.model.formatCurrency
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.SteelSlate
import com.example.ui.theme.StockAmber
import com.example.ui.theme.StockGreen
import com.example.ui.theme.StockRed
import com.example.ui.theme.StoneBackground
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.viewmodel.KazitaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StoreDashboardScreen(
    viewModel: KazitaViewModel,
    onNavigateNewSale: () -> Unit,
    onNavigateLiveCatalog: () -> Unit,
    onNavigateStock: () -> Unit,
    onNavigatePreOrders: () -> Unit,
    onRequestPinUnlock: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val preOrders by viewModel.activeStorePreOrders.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()
    val isProfitUnlocked by viewModel.isProfitUnlocked.collectAsState()
    val restockBanner by viewModel.restockAlertBanner.collectAsState()

    val isAdminView = session?.role == KazitaRole.OWNER_ADMIN || session?.role == KazitaRole.SUPERUSER

    val stockValuedTotal = products.sumOf { it.salePrice * it.stock.coerceAtLeast(0) }
    val todaySalesTotal = sales.sumOf { it.totalAmount }
    val activeDepositsTotal = preOrders
        .filter { it.status != PreOrderStatus.ENTREGADO }
        .sumOf { it.depositAmount }
    val lowOrOutProducts = products.filter { it.isOutOfStock || it.isLowStock }
    val readyToNotifyPreOrders = preOrders.filter { it.status == PreOrderStatus.STOCK_DISPONIBLE_AVISAR }

    val sellerTodaySales = if (activeSeller != null) {
        val fromSales = sales.filter { it.sellerId == activeSeller?.id }.sumOf { it.totalAmount }
        maxOf(fromSales, activeSeller?.todaySalesTotal ?: 0.0)
    } else todaySalesTotal

    val sellerTodayProfit = if (activeSeller != null) {
        val fromSales = sales.filter { it.sellerId == activeSeller?.id }.sumOf { it.sellerProfitEarned }
        maxOf(fromSales, activeSeller?.todayFixedProfitTotal ?: 0.0)
    } else sales.sumOf { it.sellerProfitEarned }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StoneBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!restockBanner.isNullOrBlank()) {
            item {
                Surface(
                    color = brand.accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, brand.accent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restock_alert_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = brand.accent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reposición Detectada",
                                color = TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = restockBanner!!,
                                color = TextSecondaryDark,
                                fontSize = 12.sp
                            )
                        }
                        Button(
                            onClick = {
                                viewModel.dismissRestockAlert()
                                onNavigatePreOrders()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Avisar", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Store Identity Hero Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = brand.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (store != null) {
                            StoreLogoAvatar(
                                logoPresetId = store!!.logoPresetId,
                                customLogoUri = store!!.customLogoUri,
                                primaryColor = brand.primary,
                                accentColor = brand.accent,
                                size = 48.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mi Resumen de Hoy",
                                color = brand.onPrimary.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = store?.name ?: "Kazita",
                                color = brand.onPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!isAdminView && activeSeller != null) {
                                Text(
                                    text = "Vendedor: ${activeSeller!!.name} • ${activeSeller!!.whatsappPhone}",
                                    color = brand.onPrimary.copy(alpha = 0.85f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Primary Quick Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onNavigateNewSale,
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("dashboard_new_sale_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddShoppingCart,
                                contentDescription = null,
                                tint = brand.onAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Nueva Venta",
                                color = brand.onAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                        OutlinedButton(
                            onClick = onNavigateLiveCatalog,
                            border = BorderStroke(1.2.dp, brand.onPrimary.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("dashboard_catalog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = brand.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Catálogo WA",
                                color = brand.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Seller "Modo Mostrador" Privacy Card (PIN-protected Profit)
        if (!isAdminView) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.2.dp, brand.accent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = brand.accent
                                )
                                Column {
                                    Text(
                                        text = "Modo Mostrador",
                                        color = TextDark,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp
                                    )
                                    Text(
                                        text = if (isProfitUnlocked) "Ganancias visibles (toca el ojo para ocultar)"
                                        else "Oculta tu ganancia frente a clientes con PIN",
                                        color = TextMutedLight,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (isProfitUnlocked) viewModel.lockProfits() else onRequestPinUnlock()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("dashboard_eye_pin_button")
                            ) {
                                Icon(
                                    imageVector = if (isProfitUnlocked) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (isProfitUnlocked) "Ocultar ganancia" else "Ver ganancia con PIN",
                                    tint = if (isProfitUnlocked) brand.accent else SteelSlate
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricTileCard(
                                title = "Total Vendido Hoy",
                                value = formatCurrency(sellerTodaySales),
                                accentColor = brand.primary,
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTileCard(
                                title = "Mi Ganancia ($)",
                                value = if (isProfitUnlocked) formatCurrency(sellerTodayProfit) else "$ ••••",
                                accentColor = brand.accent,
                                icon = if (isProfitUnlocked) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("seller_profit_metric")
                            )
                        }
                    }
                }
            }
        }

        // Admin / Store KPIs Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTileCard(
                        title = "Ventas del Día",
                        value = formatCurrency(todaySalesTotal),
                        accentColor = brand.accent,
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTileCard(
                        title = "Señas en Caja (Apartado)",
                        value = formatCurrency(activeDepositsTotal),
                        accentColor = SteelSlate,
                        icon = Icons.Default.BookmarkAdded,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (isAdminView) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTileCard(
                            title = "Stock Valorado ($)",
                            value = formatCurrency(stockValuedTotal),
                            accentColor = brand.primary,
                            icon = Icons.Default.Inventory2,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTileCard(
                            title = "Alertas de Stock",
                            value = "${lowOrOutProducts.size} prod.",
                            accentColor = if (lowOrOutProducts.isNotEmpty()) StockAmber else StockGreen,
                            icon = Icons.Default.WarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Pre-orders ready to notify customer via WhatsApp
        if (readyToNotifyPreOrders.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.5.dp, brand.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = brand.accent)
                            Text(
                                text = "¡Encargos listos para avisar (${readyToNotifyPreOrders.size})!",
                                color = TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        readyToNotifyPreOrders.take(3).forEach { po ->
                            Text(
                                text = "• ${po.customerName}: ${po.quantity}x ${po.productName} (Seña ${formatCurrency(po.depositAmount)})",
                                color = TextSecondaryDark,
                                fontSize = 12.5.sp
                            )
                        }
                        Button(
                            onClick = onNavigatePreOrders,
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Ir a Encargos y Avisar por WhatsApp", color = brand.onAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Low / Out of stock watchlist
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Alertas de Stock (${lowOrOutProducts.size})",
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                OutlinedButton(
                    onClick = onNavigateStock,
                    border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Ver Todo", color = brand.primary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }

        if (lowOrOutProducts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Todo tu catálogo tiene stock saludable.",
                        color = StockGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(lowOrOutProducts.take(4), key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, CardBorder),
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
                                fontSize = 14.5.sp
                            )
                            Text(
                                text = "${prod.category} • Precio ${formatCurrency(prod.salePrice)}",
                                color = TextMutedLight,
                                fontSize = 12.sp
                            )
                        }
                        StockBadgeChip(stock = prod.stock, minStock = prod.minStock)
                    }
                }
            }
        }

        // Recent Sales
        item {
            Text(
                text = "Últimas Ventas (${sales.size})",
                color = TextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        if (sales.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aún no hay ventas registradas hoy. Toca 'Nueva Venta' para comenzar.",
                        color = TextMutedLight,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(sales.take(5), key = { it.id }) { sale ->
                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(sale.createdAtMs))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = sale.itemsSummary,
                                color = TextDark,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Vendedor: ${sale.sellerName} • $timeStr hs",
                                color = TextMutedLight,
                                fontSize = 11.5.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrency(sale.totalAmount),
                                color = brand.accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                            if (isAdminView || isProfitUnlocked) {
                                Text(
                                    text = "Gan. ${formatCurrency(sale.sellerProfitEarned)}",
                                    color = StockGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    text = "Gan. $•••",
                                    color = TextMutedLight,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTileCard(
    title: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    color = TextSecondaryDark,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                color = accentColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
