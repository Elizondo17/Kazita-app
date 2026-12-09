package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ClosingPeriod
import com.example.data.model.KazitaRole
import com.example.data.model.SalePaymentMethod
import com.example.data.model.formatCurrency
import com.example.ui.components.sharePlainText
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun DailyClosingScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val isLoading by viewModel.isLoadingClosingRange.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()

    var selectedPeriodName by rememberSaveable { mutableStateOf(ClosingPeriod.TODAY.name) }
    val selectedPeriod = runCatching { ClosingPeriod.valueOf(selectedPeriodName) }.getOrDefault(ClosingPeriod.TODAY)

    val isManager = session?.role?.isStoreManager == true
    val isSeller = session?.role == KazitaRole.SELLER
    val showManagerProfit = isManager && !isSensitiveHidden
    val showSellerCommission = isSeller && !isSellerProfitHidden

    LaunchedEffect(selectedPeriod, session?.activeStoreId) {
        viewModel.loadClosingPeriodData(selectedPeriod)
    }

    BackHandler(onBack = onBack)

    val summary = remember(selectedPeriod, sales, products, isLoading) {
        viewModel.computeClosingForPeriod(selectedPeriod)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .testTag("daily_closing_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("closing_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = brand.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.closing_screen_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = stringResource(R.string.closing_screen_subtitle),
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClosingPeriod.entries.forEach { period ->
                    val selected = selectedPeriod == period
                    FilterChip(
                        selected = selected,
                        onClick = { selectedPeriodName = period.name },
                        label = {
                            Text(
                                text = when (period) {
                                    ClosingPeriod.TODAY -> stringResource(R.string.closing_period_today)
                                    ClosingPeriod.YESTERDAY -> stringResource(R.string.closing_period_yesterday)
                                    ClosingPeriod.WEEK -> stringResource(R.string.closing_period_week)
                                    ClosingPeriod.MONTH -> stringResource(R.string.closing_period_month)
                                },
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.5.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("closing_period_${period.name.lowercase()}")
                    )
                }
            }
        }

        if (isLoading) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = brand.accent
                )
            }
        }

        if (selectedPeriod.isLargeRange) {
            item {
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.closing_large_range_notice, 500),
                        color = brand.textSecondary,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (summary != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClosingStatTile(
                            label = stringResource(R.string.closing_kpi_sales_count),
                            value = "${summary.salesCount}",
                            accentColor = brand.primaryContent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("closing_kpi_count")
                        )
                        ClosingStatTile(
                            label = stringResource(R.string.closing_kpi_total_sold),
                            value = formatCurrency(summary.totalSold),
                            accentColor = brand.accent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("closing_kpi_sold")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClosingStatTile(
                            label = stringResource(R.string.closing_kpi_collected),
                            value = formatCurrency(summary.totalCollected),
                            accentColor = brand.positiveGreen,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("closing_kpi_collected")
                        )
                        ClosingStatTile(
                            label = stringResource(R.string.closing_kpi_on_credit),
                            value = formatCurrency(summary.totalOnCredit),
                            accentColor = if (summary.totalOnCredit > 0.01) StockAmber else brand.textMuted,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("closing_kpi_credit")
                        )
                    }
                    if (showManagerProfit) {
                        ClosingStatTile(
                            label = stringResource(R.string.closing_kpi_net_profit),
                            value = formatCurrency(summary.netProfit),
                            subtitle = "Costo est.: ${formatCurrency(summary.estimatedCostTotal)} • Comisiones: ${formatCurrency(summary.totalSellerCommissions)}",
                            accentColor = brand.positiveGreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("closing_net_profit_card")
                        )
                    } else if (showSellerCommission) {
                        ClosingStatTile(
                            label = stringResource(R.string.closing_kpi_seller_commission),
                            value = formatCurrency(summary.totalSellerCommissions),
                            accentColor = brand.positiveGreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("closing_seller_commission_card")
                        )
                    }
                }
            }

            if (summary.salesCount == 0) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.closing_empty_period),
                            color = brand.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                // Breakdown by Payment Method
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Payments, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = stringResource(R.string.closing_payment_breakdown_title),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            }
                            SalePaymentMethod.entries.forEach { method ->
                                val amount = summary.paymentMethodBreakdown[method] ?: 0.0
                                if (amount > 0.0 || summary.salesCount > 0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(method.label, color = brand.textSecondary, fontSize = 13.sp)
                                        Text(
                                            text = formatCurrency(amount),
                                            color = if (amount > 0.0) brand.textPrimary else brand.textMuted,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Top Sold Products
                if (summary.topProducts.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = brand.accent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.closing_top_products_title),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                }
                                summary.topProducts.forEachIndexed { idx, prod ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${prod.productName} (${prod.unitsSold} u.)",
                                            color = brand.textPrimary,
                                            fontSize = 12.5.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatCurrency(prod.revenue),
                                            color = brand.accent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Sales by seller (managers only)
                if (isManager && summary.sellerStats.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("closing_sellers_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.People, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.closing_sellers_title),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                }
                                summary.sellerStats.forEach { stat ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(stat.sellerName, color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            Text("${stat.salesCount} venta(s)", color = brand.textMuted, fontSize = 11.5.sp)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(formatCurrency(stat.totalSold), color = brand.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            if (showManagerProfit) {
                                                Text(
                                                    text = "Com.: ${formatCurrency(stat.commissionEarned)}",
                                                    color = brand.positiveGreen,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = brand.border.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }
            }

            // 30-day no-rotation products (managers only)
            if (isManager) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("closing_no_rotation_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Inventory2, contentDescription = null, tint = StockAmber, modifier = Modifier.size(18.dp))
                                Text(
                                    text = stringResource(R.string.closing_no_rotation_title, summary.noRotationProducts.size),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            if (summary.noRotationProducts.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.closing_no_rotation_empty),
                                    color = brand.positiveGreen,
                                    fontSize = 12.5.sp
                                )
                            } else {
                                summary.noRotationProducts.take(10).forEach { prod ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "• ${prod.name}",
                                            color = brand.textSecondary,
                                            fontSize = 12.5.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${prod.stock} u. • ${formatCurrency(prod.salePrice)}",
                                            color = brand.textMuted,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val txt = viewModel.buildClosingWhatsappTextForPeriod(selectedPeriod)
                        if (txt.isNotBlank()) {
                            sharePlainText(context, txt, context.getString(R.string.closing_share_whatsapp_button))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("closing_share_whatsapp_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.closing_share_whatsapp_button),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ClosingStatTile(
    label: String,
    value: String,
    accentColor: Color,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, brand.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, color = brand.textMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            Text(value, color = accentColor, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = brand.textMuted, fontSize = 10.5.sp)
            }
        }
    }
}
