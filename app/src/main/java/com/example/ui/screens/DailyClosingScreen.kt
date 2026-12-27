package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CashMovementType
import com.example.data.model.CashRegisterBreakdown
import com.example.data.model.CashSession
import com.example.data.model.ClosingBarChartBucket
import com.example.data.model.ClosingPeriod
import com.example.data.model.CommissionPeriodOption
import com.example.data.model.CommissionPayout
import com.example.data.model.ExpenseCategory
import com.example.data.model.KazitaExpense
import com.example.data.model.KazitaRole
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SellerCommissionEntry
import com.example.data.model.StoreMemberRole
import com.example.data.model.computeCashDifference
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.formatShortDate
import com.example.data.model.normalizeGoogleEmail
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.components.sharePlainText
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.SaleReceiptGenerator
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyClosingScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val returns by viewModel.activeStoreReturns.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val expenses by viewModel.activeStoreExpenses.collectAsState()
    val closingExpenses by viewModel.closingRangeExpenses.collectAsState()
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

    val summary = remember(selectedPeriod, sales, returns, products, expenses, closingExpenses, isLoading) {
        viewModel.computeClosingForPeriod(selectedPeriod)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 860.dp)
                .fillMaxWidth()
                .testTag("daily_closing_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.closing_screen_subtitle),
                    color = brand.textMuted,
                    fontSize = 12.5.sp
                )
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    softWrap = false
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
                                accentColor = if (summary.totalOnCredit > 0.01) brand.warningAmber else brand.textMuted,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("closing_kpi_credit")
                            )
                        }
                        if (summary.giftCardsSoldCount > 0 || summary.giftCardsSoldTotal > 0.01) {
                            ClosingStatTile(
                                label = "${stringResource(R.string.closing_kpi_gift_cards_sold)} (${summary.giftCardsSoldCount}) — no suma a ventas",
                                value = formatCurrency(summary.giftCardsSoldTotal),
                                accentColor = brand.primaryContent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("closing_kpi_gift_cards_sold")
                            )
                        }
                        if (summary.totalReturns > 0.01 || summary.returnsCount > 0 || summary.salesCount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ClosingStatTile(
                                    label = stringResource(R.string.closing_kpi_returns),
                                    value = if (summary.totalReturns > 0.01) "−${formatCurrency(summary.totalReturns)}" else formatCurrency(0.0),
                                    accentColor = if (summary.totalReturns > 0.01) brand.errorRed else brand.textMuted,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("closing_kpi_returns")
                                )
                                ClosingStatTile(
                                    label = stringResource(R.string.closing_kpi_net_sales),
                                    value = formatCurrency(summary.netSales),
                                    accentColor = brand.accent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("closing_kpi_net_sales")
                                )
                            }
                        }
                        if (showManagerProfit) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ClosingStatTile(
                                    label = stringResource(R.string.closing_kpi_expenses),
                                    value = formatCurrency(summary.totalExpenses),
                                    accentColor = if (summary.totalExpenses > 0.01) brand.errorRed else brand.textMuted,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("closing_kpi_expenses")
                                )
                                ClosingStatTile(
                                    label = stringResource(R.string.closing_kpi_net_profit),
                                    value = formatCurrency(summary.netProfit),
                                    subtitle = "Costo: ${formatCurrency(summary.estimatedCostTotal)} • Com.: ${formatCurrency(summary.totalSellerCommissions)}",
                                    accentColor = if (summary.netProfit >= 0.0) brand.positiveGreen else brand.errorRed,
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .testTag("closing_net_profit_card")
                                )
                            }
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

                // Period comparison + Canvas bar chart
                if (summary.chartBuckets.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("closing_comparison_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CompareArrows, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.closing_comparison_title),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                }
                                PeriodComparisonRow(
                                    label = "Ventas",
                                    currentVal = summary.totalSold,
                                    prevVal = summary.previousPeriodSold,
                                    positiveIsGood = true
                                )
                                if (showManagerProfit) {
                                    PeriodComparisonRow(
                                        label = "Gastos",
                                        currentVal = summary.totalExpenses,
                                        prevVal = summary.previousPeriodExpenses,
                                        positiveIsGood = false
                                    )
                                    PeriodComparisonRow(
                                        label = "Ganancia neta",
                                        currentVal = summary.netProfit,
                                        prevVal = summary.previousPeriodNetProfit,
                                        positiveIsGood = true
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("closing_chart_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.BarChart, contentDescription = null, tint = brand.accent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.closing_chart_title),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                }
                                ClosingComparisonBarChartCanvas(
                                    buckets = summary.chartBuckets,
                                    showExpensesAndProfit = showManagerProfit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("closing_bar_chart_canvas")
                                )
                            }
                        }
                    }
                }

                // Expenses by category (managers only, when unhidden)
                if (showManagerProfit && summary.expensesByCategory.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("closing_expenses_category_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.closing_expenses_title),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                }
                                summary.expensesByCategory.entries
                                    .sortedByDescending { it.value }
                                    .forEach { (category, amount) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(category.label, color = brand.textSecondary, fontSize = 13.sp)
                                            Text(
                                                text = formatCurrency(amount),
                                                color = brand.errorRed,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                            }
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
                                if (summary.paymentMethodDiscountsTotal > 0.01) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            stringResource(R.string.closing_payment_discounts_label),
                                            color = brand.positiveGreen,
                                            fontSize = 12.5.sp
                                        )
                                        Text(
                                            text = "−${formatCurrency(summary.paymentMethodDiscountsTotal)}",
                                            color = brand.positiveGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                                if (summary.paymentMethodSurchargesTotal > 0.01) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            stringResource(R.string.closing_payment_surcharges_label),
                                            color = brand.accent,
                                            fontSize = 12.5.sp
                                        )
                                        Text(
                                            text = "+${formatCurrency(summary.paymentMethodSurchargesTotal)}",
                                            color = brand.accent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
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
                                                Text(sanitizeMemberDisplayName(stat.sellerName), color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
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
                                    Icon(Icons.Default.Inventory2, contentDescription = null, tint = brand.warningAmber, modifier = Modifier.size(18.dp))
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
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodComparisonRow(
    label: String,
    currentVal: Double,
    prevVal: Double,
    positiveIsGood: Boolean
) {
    val brand = LocalKazitaBrand.current
    val diff = currentVal - prevVal
    val diffText = when {
        kotlin.math.abs(diff) < 0.5 -> "Igual"
        diff > 0 -> "+${formatCurrency(diff)}"
        else -> "-${formatCurrency(kotlin.math.abs(diff))}"
    }
    val deltaColor = when {
        kotlin.math.abs(diff) < 0.5 -> brand.textMuted
        (diff > 0) == positiveIsGood -> brand.positiveGreen
        else -> brand.errorRed
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(
                text = "Anterior: ${formatCurrency(prevVal)}",
                color = brand.textMuted,
                fontSize = 11.5.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatCurrency(currentVal),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = diffText,
                color = deltaColor,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClosingComparisonBarChartCanvas(
    buckets: List<ClosingBarChartBucket>,
    showExpensesAndProfit: Boolean,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    val salesColor = brand.accent
    val expensesColor = brand.errorRed
    val profitColor = brand.positiveGreen
    val gridColor = brand.border

    val maxMagnitude = remember(buckets, showExpensesAndProfit) {
        val rawMax = buckets.maxOfOrNull { bucket ->
            val candidates = mutableListOf(bucket.salesTotal.coerceAtLeast(0.0))
            if (showExpensesAndProfit) {
                candidates.add(bucket.expensesTotal.coerceAtLeast(0.0))
                candidates.add(kotlin.math.abs(bucket.netProfitTotal))
            }
            candidates.maxOrNull() ?: 0.0
        } ?: 0.0
        maxOf(rawMax, 1.0)
    }

    val accessibilityText = buckets.joinToString(". ") { b ->
        if (showExpensesAndProfit) {
            "${b.label}: ventas ${formatCurrency(b.salesTotal)}, gastos ${formatCurrency(b.expensesTotal)}, ganancia ${formatCurrency(b.netProfitTotal)}"
        } else {
            "${b.label}: ventas ${formatCurrency(b.salesTotal)}"
        }
    }

    Column(
        modifier = modifier.semantics { contentDescription = accessibilityText },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
        ) {
            val h = size.height
            val w = size.width
            val bottomPad = 8f
            val topPad = 8f
            val usableH = (h - bottomPad - topPad).coerceAtLeast(20f)
            val baseY = h - bottomPad

            // 3 subtle horizontal guide lines
            for (step in 0..2) {
                val y = topPad + (usableH * step / 2f)
                drawLine(
                    color = gridColor.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 2f
                )
            }

            val groupCount = buckets.size.coerceAtLeast(1)
            val groupWidth = w / groupCount
            val barsPerGroup = if (showExpensesAndProfit) 3 else 1
            val barSlotWidth = (groupWidth * 0.62f) / barsPerGroup
            val barWidth = (barSlotWidth * 0.72f).coerceIn(14f, 44f)
            val gapBetweenBars = barWidth * 0.35f
            val totalBarsWidth = barsPerGroup * barWidth + (barsPerGroup - 1) * gapBetweenBars

            buckets.forEachIndexed { idx, bucket ->
                val startX = idx * groupWidth + (groupWidth - totalBarsWidth) / 2f
                val series = if (showExpensesAndProfit) {
                    listOf(
                        bucket.salesTotal.coerceAtLeast(0.0) to salesColor,
                        bucket.expensesTotal.coerceAtLeast(0.0) to expensesColor,
                        bucket.netProfitTotal.coerceAtLeast(0.0) to profitColor
                    )
                } else {
                    listOf(bucket.salesTotal.coerceAtLeast(0.0) to salesColor)
                }
                series.forEachIndexed { barIdx, (value, color) ->
                    val ratio = (value / maxMagnitude).toFloat().coerceIn(0f, 1f)
                    val barH = if (value > 0.0) maxOf(ratio * usableH, 6f) else 3f
                    val x = startX + barIdx * (barWidth + gapBetweenBars)
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, baseY - barH),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            buckets.forEach { bucket ->
                Text(
                    text = bucket.label,
                    color = brand.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ChartLegendItem(label = "Ventas", color = salesColor)
            if (showExpensesAndProfit) {
                ChartLegendItem(label = "Gastos", color = expensesColor)
                ChartLegendItem(label = "Ganancia neta", color = profitColor)
            }
        }
    }
}

@Composable
private fun ChartLegendItem(label: String, color: Color) {
    val brand = LocalKazitaBrand.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            color = brand.textMuted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium
        )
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

// ===========================================================================
// Fase 6.2: Gastos y caja (Strictly Owner / Admin / Superuser)
// ===========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpensesAndCashScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val isManager = session?.role?.isStoreManager == true

    BackHandler(onBack = onBack)

    if (!isManager) {
        LaunchedEffect(Unit) { onBack() }
        Box(modifier = Modifier.fillMaxSize().background(brand.background))
        return
    }

    val expenses by viewModel.activeStoreExpenses.collectAsState()
    val cashSessions by viewModel.activeStoreCashSessions.collectAsState()
    val openSession by viewModel.activeOpenCashSession.collectAsState()
    val cashMovements by viewModel.activeStoreCashMovements.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val salePayments by viewModel.salePayments.collectAsState()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedCategoryFilterName by rememberSaveable { mutableStateOf("") }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<KazitaExpense?>(null) }
    var expensePendingDelete by remember { mutableStateOf<KazitaExpense?>(null) }

    var showOpenCashDialog by remember { mutableStateOf(false) }
    var movementDialogType by remember { mutableStateOf<CashMovementType?>(null) }
    var showCloseCashDialog by remember { mutableStateOf(false) }

    val selectedCategoryFilter = remember(selectedCategoryFilterName) {
        ExpenseCategory.entries.firstOrNull { it.name == selectedCategoryFilterName }
    }
    val filteredExpenses = remember(expenses, selectedCategoryFilter) {
        if (selectedCategoryFilter == null) expenses
        else expenses.filter { it.category == selectedCategoryFilter }
    }
    val activeBreakdown = remember(openSession, sales, salePayments, cashMovements, expenses) {
        viewModel.computeActiveCashBreakdown()
    }
    val openSessionMovements = remember(openSession, cashMovements) {
        val id = openSession?.id ?: return@remember emptyList()
        cashMovements.filter { it.sessionId == id }
    }
    val closedSessions = remember(cashSessions) {
        cashSessions.filter { !it.isOpen }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 860.dp)
                .fillMaxWidth()
                .testTag("expenses_cash_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 88.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = {
                            Text(
                                text = stringResource(R.string.expenses_tab_label),
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary,
                            selectedLeadingIconColor = brand.onPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("expenses_cash_tab_expenses")
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = {
                            Text(
                                text = stringResource(R.string.cashbox_tab_label),
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.PointOfSale, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary,
                            selectedLeadingIconColor = brand.onPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("expenses_cash_tab_cash")
                    )
                }
            }

            if (selectedTab == 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val totalFiltered = filteredExpenses.sumOf { it.amount }
                        Column {
                            Text(
                                text = "Total mostrado",
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = formatCurrency(totalFiltered),
                                color = brand.errorRed,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                modifier = Modifier.testTag("expenses_total_amount")
                            )
                        }
                        Button(
                            onClick = {
                                editingExpense = null
                                showExpenseDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("expenses_add_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.expenses_add_button),
                                color = brand.onAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategoryFilter == null,
                            onClick = { selectedCategoryFilterName = "" },
                            label = { Text("Todos", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        ExpenseCategory.entries.forEach { cat ->
                            val selected = selectedCategoryFilter == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategoryFilterName = cat.name },
                                label = { Text(cat.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.primary,
                                    selectedLabelColor = brand.onPrimary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("expense_filter_${cat.name.lowercase()}")
                            )
                        }
                    }
                }

                if (filteredExpenses.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.expenses_empty_state),
                                color = brand.textMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(filteredExpenses, key = { it.id }) { exp ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expense_card_${exp.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = brand.primary.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = exp.category.label,
                                                color = brand.primaryContent,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = exp.paymentMethod.label,
                                            color = brand.textMuted,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    if (exp.note.isNotBlank()) {
                                        Text(
                                            text = exp.note,
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${formatDateTimeShort(exp.expenseDateMs)} • ${sanitizeMemberDisplayName(exp.recordedByName, "Equipo")}",
                                        color = brand.textMuted,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatCurrency(exp.amount),
                                        color = brand.errorRed,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                    Row {
                                        IconButton(
                                            onClick = {
                                                editingExpense = exp
                                                showExpenseDialog = true
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Editar gasto", tint = brand.primaryContent)
                                        }
                                        IconButton(
                                            onClick = { expensePendingDelete = exp },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("delete_expense_${exp.id}")
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar gasto", tint = brand.errorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // CAJA TAB
                if (openSession == null || activeBreakdown == null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cashbox_closed_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = brand.textMuted)
                                    Column {
                                        Text(
                                            text = stringResource(R.string.cashbox_open_title),
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = "Abrí el turno de caja con el efectivo inicial para controlar ventas en efectivo, retiros y diferencia al cierre.",
                                            color = brand.textMuted,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                                Button(
                                    onClick = { showOpenCashDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("cashbox_open_button")
                                ) {
                                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.cashbox_open_cta),
                                        color = brand.onAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val active = openSession!!
                    val bd = activeBreakdown
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.4.dp, brand.primary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cashbox_open_card")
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
                                            text = "Caja abierta",
                                            color = brand.positiveGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.5.sp
                                        )
                                        Text(
                                            text = "Desde ${formatDateTimeShort(active.openedAtMs)} • ${sanitizeMemberDisplayName(active.openedByName, "Equipo")}",
                                            color = brand.textMuted,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = stringResource(R.string.cashbox_expected_label),
                                            color = brand.textMuted,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = formatCurrency(bd.expectedCash),
                                            color = brand.primaryContent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 21.sp,
                                            modifier = Modifier.testTag("cashbox_expected_amount")
                                        )
                                    }
                                }
                                HorizontalDivider(color = brand.border)
                                CashBreakdownRow("Efectivo inicial", bd.openingCash, brand.textPrimary)
                                CashBreakdownRow("+ Ventas en efectivo", bd.cashSales, brand.positiveGreen)
                                CashBreakdownRow("+ Cobros en efectivo", bd.cashCollections, brand.positiveGreen)
                                CashBreakdownRow("+ Ingresos manuales", bd.cashInflows, brand.positiveGreen)
                                CashBreakdownRow("- Gastos en efectivo", bd.cashExpenses, brand.errorRed)
                                CashBreakdownRow("- Retiros", bd.cashWithdrawals, brand.errorRed)

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { movementDialogType = CashMovementType.INGRESO },
                                        border = BorderStroke(1.dp, brand.positiveGreen.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("cashbox_add_inflow_button")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = brand.positiveGreen, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.cashbox_movement_inflow), color = brand.positiveGreen, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { movementDialogType = CashMovementType.RETIRO },
                                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("cashbox_add_withdrawal_button")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.cashbox_movement_withdrawal), color = brand.errorRed, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = { showCloseCashDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("cashbox_close_button")
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.cashbox_close_cta),
                                        color = brand.onAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (openSessionMovements.isNotEmpty()) {
                        item {
                            Text(
                                text = "Movimientos de esta caja (${openSessionMovements.size})",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        items(openSessionMovements, key = { it.id }) { mov ->
                            val isInflow = mov.type == CashMovementType.INGRESO
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = brand.surface),
                                border = BorderStroke(1.dp, brand.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mov.type.label + if (mov.note.isNotBlank()) " • ${mov.note}" else "",
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "${formatDateTimeShort(mov.createdAtMs)} • ${sanitizeMemberDisplayName(mov.recordedByName, "Equipo")}",
                                            color = brand.textMuted,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    Text(
                                        text = (if (isInflow) "+" else "-") + formatCurrency(mov.amount),
                                        color = if (isInflow) brand.positiveGreen else brand.errorRed,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (closedSessions.isNotEmpty()) {
                    item {
                        Text(
                            text = "Cajas anteriores",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    items(closedSessions, key = { it.id }) { cs ->
                        val diffColor = when {
                            kotlin.math.abs(cs.cashDifference) < 0.5 -> brand.positiveGreen
                            cs.cashDifference > 0.0 -> brand.positiveGreen
                            else -> brand.errorRed
                        }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("closed_cash_session_${cs.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${formatDateTimeShort(cs.openedAtMs)} → ${formatDateTimeShort(cs.closedAtMs)}",
                                        color = brand.textSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (kotlin.math.abs(cs.cashDifference) < 0.5) {
                                            "Exacto"
                                        } else if (cs.cashDifference > 0) {
                                            "+${formatCurrency(cs.cashDifference)}"
                                        } else {
                                            "-${formatCurrency(kotlin.math.abs(cs.cashDifference))}"
                                        },
                                        color = diffColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                                Text(
                                    text = "Inicial: ${formatCurrency(cs.openingCash)} • Esperado: ${formatCurrency(cs.expectedCashAtClose)} • Contado: ${formatCurrency(cs.closingCountedCash)}",
                                    color = brand.textMuted,
                                    fontSize = 12.sp
                                )
                                if (cs.discrepancyNote.isNotBlank()) {
                                    Text(
                                        text = "Nota: ${cs.discrepancyNote}",
                                        color = brand.textSecondary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExpenseDialog) {
        ExpenseEditorDialog(
            initial = editingExpense,
            onDismiss = { showExpenseDialog = false },
            onSave = { amount, category, method, note ->
                if (viewModel.saveExpense(editingExpense?.id, amount, category, method, System.currentTimeMillis(), note)) {
                    showExpenseDialog = false
                }
            }
        )
    }

    val pendingDelete = expensePendingDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { expensePendingDelete = null },
            containerColor = brand.surface,
            title = { Text("Eliminar gasto", fontWeight = FontWeight.Bold, color = brand.textPrimary) },
            text = {
                Text(
                    text = "¿Eliminar el gasto de ${formatCurrency(pendingDelete.amount)} (${pendingDelete.category.label})?",
                    color = brand.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteExpense(pendingDelete.id)
                        expensePendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { expensePendingDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }

    if (showOpenCashDialog) {
        OpenCashSessionDialog(
            onDismiss = { showOpenCashDialog = false },
            onConfirm = { openingAmount ->
                if (viewModel.openCashRegister(openingAmount)) {
                    showOpenCashDialog = false
                }
            }
        )
    }

    val movType = movementDialogType
    if (movType != null) {
        CashMovementDialog(
            type = movType,
            onDismiss = { movementDialogType = null },
            onConfirm = { amount, note ->
                if (viewModel.addCashMovement(movType, amount, note)) {
                    movementDialogType = null
                }
            }
        )
    }

    if (showCloseCashDialog && activeBreakdown != null) {
        CloseCashSessionDialog(
            breakdown = activeBreakdown,
            onDismiss = { showCloseCashDialog = false },
            onConfirm = { countedCash, note ->
                if (viewModel.closeCashRegister(countedCash, note)) {
                    showCloseCashDialog = false
                }
            }
        )
    }
}

@Composable
private fun CashBreakdownRow(
    label: String,
    amount: Double,
    valueColor: Color
) {
    val brand = LocalKazitaBrand.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = brand.textSecondary, fontSize = 12.5.sp)
        Text(formatCurrency(amount), color = valueColor, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpenseEditorDialog(
    initial: KazitaExpense?,
    onDismiss: () -> Unit,
    onSave: (Double, ExpenseCategory, SalePaymentMethod, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var amountText by rememberSaveable(initial?.id) {
        mutableStateOf(if (initial != null && initial.amount > 0) initial.amount.toInt().toString() else "")
    }
    var categoryName by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.category?.name ?: ExpenseCategory.OTROS.name)
    }
    var methodName by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.paymentMethod?.name ?: SalePaymentMethod.EFECTIVO.name)
    }
    var note by rememberSaveable(initial?.id) { mutableStateOf(initial?.note.orEmpty()) }

    val selectedCategory = runCatching { ExpenseCategory.valueOf(categoryName) }.getOrDefault(ExpenseCategory.OTROS)
    val selectedMethod = runCatching { SalePaymentMethod.valueOf(methodName) }.getOrDefault(SalePaymentMethod.EFECTIVO)

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) stringResource(R.string.expenses_add_button) else "Editar gasto",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = brand.textPrimary
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = {
                    val amount = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    onSave(amount, selectedCategory, selectedMethod, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_expense_confirm_button")
            ) {
                Text("Guardar", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
            label = { Text("Monto ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("expense_amount_input")
        )
        Text("Categoría", color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExpenseCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { categoryName = cat.name },
                    label = { Text(cat.label, fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    )
                )
            }
        }
        Text("Forma de pago", color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                SalePaymentMethod.EFECTIVO,
                SalePaymentMethod.TRANSFERENCIA,
                SalePaymentMethod.TARJETA,
                SalePaymentMethod.OTRO
            ).forEach { method ->
                FilterChip(
                    selected = selectedMethod == method,
                    onClick = { methodName = method.name },
                    label = { Text(method.label, fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    )
                )
            }
        }
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(240) },
            label = { Text("Detalle o nota (opcional)") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            maxLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("expense_note_input")
        )
    }
}

@Composable
private fun OpenCashSessionDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var openingText by rememberSaveable { mutableStateOf("0") }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.cashbox_open_cta),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = brand.textPrimary
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = {
                    val amount = openingText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    onConfirm(amount)
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cashbox_confirm_open_button")
            ) {
                Text(stringResource(R.string.cashbox_open_cta), color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        OutlinedTextField(
            value = openingText,
            onValueChange = { openingText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
            label = { Text(stringResource(R.string.cashbox_opening_amount_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("cashbox_opening_input")
        )
    }
}

@Composable
private fun CashMovementDialog(
    type: CashMovementType,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var amountText by rememberSaveable(type.name) { mutableStateOf("") }
    var note by rememberSaveable(type.name) { mutableStateOf("") }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${type.label} de caja",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = brand.textPrimary
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = {
                    val amount = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    onConfirm(amount, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cashbox_movement_confirm_button")
            ) {
                Text("Confirmar", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
            label = { Text("Monto ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("cashbox_movement_amount_input")
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(240) },
            label = { Text("Motivo o nota (opcional)") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            maxLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("cashbox_movement_note_input")
        )
    }
}

@Composable
private fun CloseCashSessionDialog(
    breakdown: CashRegisterBreakdown,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var countedText by rememberSaveable {
        mutableStateOf(breakdown.expectedCash.coerceAtLeast(0.0).toInt().toString())
    }
    var discrepancyNote by rememberSaveable { mutableStateOf("") }

    val countedVal = countedText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val difference = computeCashDifference(countedVal, breakdown.expectedCash)
    val diffColor = when {
        kotlin.math.abs(difference) < 0.5 -> brand.positiveGreen
        difference > 0.0 -> brand.positiveGreen
        else -> brand.errorRed
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.cashbox_close_cta),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = brand.textPrimary
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = { onConfirm(countedVal, discrepancyNote) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cashbox_confirm_close_button")
            ) {
                Text(stringResource(R.string.cashbox_close_cta), color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Text(
            text = "${stringResource(R.string.cashbox_expected_label)}: ${formatCurrency(breakdown.expectedCash)}",
            color = brand.textSecondary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp
        )
        OutlinedTextField(
            value = countedText,
            onValueChange = { countedText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
            label = { Text(stringResource(R.string.cashbox_counted_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("cashbox_counted_input")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.cashbox_difference_label),
                color = brand.textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Text(
                text = if (kotlin.math.abs(difference) < 0.5) {
                    "Exacto ($0)"
                } else if (difference > 0) {
                    "+${formatCurrency(difference)}"
                } else {
                    "-${formatCurrency(kotlin.math.abs(difference))}"
                },
                color = diffColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                modifier = Modifier.testTag("cashbox_close_difference_text")
            )
        }
        OutlinedTextField(
            value = discrepancyNote,
            onValueChange = { discrepancyNote = it.take(240) },
            label = { Text("Nota del cierre o diferencia (opcional)") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            maxLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommissionsScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val returns by viewModel.activeStoreReturns.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val payouts by viewModel.activeStoreCommissionPayouts.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    val isSeller = session?.role == KazitaRole.SELLER

    BackHandler(onBack = onBack)

    if (isSeller && isSellerProfitHidden) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brand.background)
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .testTag("commissions_seller_hidden_card")
            ) {
                Text(
                    text = stringResource(R.string.commissions_seller_hidden_notice),
                    color = brand.textSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
        return
    }

    val sellerOptions = remember(members, sales, session, isManager) {
        if (!isManager) {
            val email = session?.email.orEmpty()
            val name = sanitizeMemberDisplayName(session?.displayName.orEmpty(), fallback = email.substringBefore("@"))
            listOf(Triple(email, name, session?.activeMemberId.orEmpty()))
        } else {
            val fromMembers = members
                .filter { it.active && (it.role == StoreMemberRole.SELLER || it.role == StoreMemberRole.ADMIN || it.role == StoreMemberRole.OWNER) }
                .map { Triple(normalizeGoogleEmail(it.email), sanitizeMemberDisplayName(it.name, fallback = it.email.substringBefore("@")), it.id) }
            val knownEmails = fromMembers.map { it.first }.toSet()
            val fromSales = sales
                .map { normalizeGoogleEmail(it.sellerEmail) to sanitizeMemberDisplayName(it.sellerName, fallback = it.sellerEmail.substringBefore("@")) }
                .distinctBy { it.first }
                .filter { it.first.isNotBlank() && it.first !in knownEmails }
                .map { Triple(it.first, it.second, "") }
            (fromMembers + fromSales).distinctBy { it.first }
        }
    }

    var selectedSellerEmail by rememberSaveable(isManager, session?.email) {
        mutableStateOf(
            if (isManager) sellerOptions.firstOrNull()?.first.orEmpty()
            else normalizeGoogleEmail(session?.email.orEmpty())
        )
    }
    LaunchedEffect(sellerOptions) {
        if (selectedSellerEmail.isBlank() && sellerOptions.isNotEmpty()) {
            selectedSellerEmail = sellerOptions.first().first
        }
    }

    val activeSellerTriple = sellerOptions.firstOrNull {
        it.first.equals(selectedSellerEmail, ignoreCase = true)
    } ?: sellerOptions.firstOrNull()

    var selectedPeriodName by rememberSaveable { mutableStateOf(CommissionPeriodOption.MONTH.name) }
    val selectedPeriod = runCatching { CommissionPeriodOption.valueOf(selectedPeriodName) }.getOrDefault(CommissionPeriodOption.MONTH)

    val defaultEndMs = remember { System.currentTimeMillis() }
    val defaultStartMs = remember { defaultEndMs - 14L * 24L * 60L * 60L * 1000L }
    var customStartMs by rememberSaveable { mutableLongStateOf(defaultStartMs) }
    var customEndMs by rememberSaveable { mutableLongStateOf(defaultEndMs) }

    var showPayoutDialog by remember { mutableStateOf(false) }

    val summary = remember(activeSellerTriple, selectedPeriod, customStartMs, customEndMs, sales, returns, products, payouts) {
        val target = activeSellerTriple ?: return@remember null
        viewModel.computeCommissionSettlementForSeller(
            sellerEmail = target.first,
            sellerName = target.second,
            sellerId = target.third,
            periodOption = selectedPeriod,
            customStartMs = customStartMs,
            customEndMs = customEndMs
        )
    }

    val filteredPayouts = remember(payouts, activeSellerTriple, isManager, session?.email) {
        val targetEmail = activeSellerTriple?.first ?: normalizeGoogleEmail(session?.email.orEmpty())
        payouts.filter { p ->
            normalizeGoogleEmail(p.sellerEmail) == targetEmail ||
                (activeSellerTriple?.third?.isNotBlank() == true && p.sellerId == activeSellerTriple.third)
        }
    }

    fun pickDate(initialMs: Long, isEndOfDay: Boolean, onPicked: (Long) -> Unit) {
        val cal = Calendar.getInstance().apply { timeInMillis = if (initialMs > 0L) initialMs else System.currentTimeMillis() }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, day)
                    if (isEndOfDay) {
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        set(Calendar.MILLISECOND, 999)
                    } else {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                }
                onPicked(picked.timeInMillis)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 860.dp)
                .fillMaxWidth()
                .testTag("commissions_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isManager && sellerOptions.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Vendedor", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            sellerOptions.forEach { (email, name, _) ->
                                val selected = email.equals(activeSellerTriple?.first, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedSellerEmail = email },
                                    label = { Text(name, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 12.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = brand.primary,
                                        selectedLabelColor = brand.onPrimary
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("commissions_seller_chip_${email}")
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Período", color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CommissionPeriodOption.entries.forEach { opt ->
                            val selected = selectedPeriod == opt
                            FilterChip(
                                selected = selected,
                                onClick = { selectedPeriodName = opt.name },
                                label = { Text(opt.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 12.5.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.accent,
                                    selectedLabelColor = brand.onAccent
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("commissions_period_${opt.name.lowercase()}")
                            )
                        }
                    }
                    if (selectedPeriod == CommissionPeriodOption.CUSTOM) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    pickDate(customStartMs, isEndOfDay = false) { picked ->
                                        customStartMs = picked
                                        if (customEndMs < picked) customEndMs = picked + 86_399_999L
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("commissions_custom_start_btn")
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Desde ${formatShortDate(customStartMs)}", fontSize = 12.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    pickDate(customEndMs, isEndOfDay = true) { picked ->
                                        customEndMs = if (picked >= customStartMs) picked else customStartMs
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("commissions_custom_end_btn")
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hasta ${formatShortDate(customEndMs)}", fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (summary != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("commissions_summary_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.commissions_gross_label), color = brand.textSecondary, fontSize = 13.sp)
                                Text(
                                    text = formatCurrency(summary.grossCommission),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    modifier = Modifier.testTag("commissions_gross_value")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stringResource(R.string.commissions_returns_deduction_label), color = brand.textSecondary, fontSize = 13.sp)
                                Text(
                                    text = if (summary.returnsDeduction > 0.01) "−${formatCurrency(summary.returnsDeduction)}" else formatCurrency(0.0),
                                    color = if (summary.returnsDeduction > 0.01) brand.errorRed else brand.textMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    modifier = Modifier.testTag("commissions_deduction_value")
                                )
                            }
                            HorizontalDivider(color = brand.border)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(stringResource(R.string.commissions_net_to_pay_label), color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = formatCurrency(summary.netToPay),
                                    color = brand.positiveGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    modifier = Modifier.testTag("commissions_net_value")
                                )
                            }
                            val hasPendingItems = summary.unsettledSales.isNotEmpty() || summary.unsettledReturns.isNotEmpty()
                            if (isManager && hasPendingItems) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { showPayoutDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("register_commission_payout_btn")
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.commissions_register_payout_cta),
                                        color = brand.onAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (!hasPendingItems) {
                                Text(
                                    text = "No hay comisiones pendientes de liquidar en este período.",
                                    color = brand.textMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                if (summary.entries.isNotEmpty()) {
                    item {
                        Text(
                            text = "Movimientos pendientes (${summary.entries.size})",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    items(summary.entries, key = { "${it::class.simpleName}_${it.id}" }) { entry ->
                        when (entry) {
                            is SellerCommissionEntry.SaleEntry -> {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                                    border = BorderStroke(1.dp, brand.border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("commission_sale_entry_${entry.sale.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = entry.sale.shortReceiptCode(),
                                                    color = brand.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                if (entry.isEstimated) {
                                                    Surface(
                                                        color = brand.warningAmber.copy(alpha = 0.16f),
                                                        shape = RoundedCornerShape(999.dp),
                                                        modifier = Modifier.testTag("commissions_estimated_badge_${entry.sale.id}")
                                                    ) {
                                                        Text(
                                                            text = stringResource(R.string.commissions_estimated_badge),
                                                            color = brand.warningAmber,
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "${formatDateTimeShort(entry.sale.createdAtMs)} • Venta ${formatCurrency(entry.sale.totalAmount)}",
                                                color = brand.textMuted,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        Text(
                                            text = "+${formatCurrency(entry.commissionAmount)}",
                                            color = brand.positiveGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                            is SellerCommissionEntry.ReturnEntry -> {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                                    border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("commission_return_entry_${entry.returnRecord.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "Devolución ${entry.returnRecord.shortReturnCode()} (${entry.returnRecord.saleReceiptCode})",
                                                color = brand.errorRed,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "${formatDateTimeShort(entry.returnRecord.createdAtMs)} • ${entry.returnRecord.reason.label}",
                                                color = brand.textMuted,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        Text(
                                            text = "−${formatCurrency(entry.reversedAmount)}",
                                            color = brand.errorRed,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (filteredPayouts.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.commissions_payout_history_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                }
                items(filteredPayouts, key = { it.id }) { payout ->
                    val settledSales = remember(payout.id, sales) {
                        val set = payout.saleIds.toSet()
                        sales.filter { it.id in set }
                    }
                    val settledReturns = remember(payout.id, returns) {
                        val set = payout.returnIds.toSet()
                        returns.filter { it.id in set }
                    }
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("commission_payout_card_${payout.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${payout.shortPayoutCode()} • ${payout.periodLabel}",
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = "${formatDateTimeShort(payout.paidAtMs)} • ${payout.paymentMethod.label}",
                                        color = brand.textMuted,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Text(
                                    text = formatCurrency(payout.netAmount),
                                    color = brand.positiveGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                            if (payout.note.isNotBlank()) {
                                Text(payout.note, color = brand.textSecondary, fontSize = 12.sp)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        SaleReceiptGenerator.shareCommissionPayoutWhatsappText(
                                            context = context,
                                            payout = payout,
                                            storeName = store?.name.orEmpty(),
                                            settledSales = settledSales,
                                            settledReturns = settledReturns
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("share_payout_wa_${payout.id}")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.commissions_share_wa_cta), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val file = SaleReceiptGenerator.generateCommissionPayoutPdf(
                                            context = context,
                                            payout = payout,
                                            storeName = store?.name.orEmpty(),
                                            settledSales = settledSales,
                                            settledReturns = settledReturns,
                                            kazitaBrandHidden = store?.kazitaBrandHidden ?: false
                                        )
                                        SaleReceiptGenerator.shareCommissionPayoutPdf(
                                            context = context,
                                            pdfFile = file,
                                            payout = payout,
                                            storeName = store?.name.orEmpty(),
                                            settledSales = settledSales,
                                            settledReturns = settledReturns
                                        )
                                    },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("share_payout_pdf_${payout.id}")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.commissions_share_pdf_cta), color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPayoutDialog && summary != null && activeSellerTriple != null && isManager) {
        CommissionPayoutConfirmDialog(
            sellerName = summary.sellerName,
            netAmount = summary.netToPay,
            onDismiss = { showPayoutDialog = false },
            onConfirm = { method, note ->
                val created = viewModel.registerCommissionPayout(
                    sellerEmail = activeSellerTriple.first,
                    sellerName = activeSellerTriple.second,
                    sellerId = activeSellerTriple.third,
                    periodOption = selectedPeriod,
                    customStartMs = customStartMs,
                    customEndMs = customEndMs,
                    paymentMethod = method,
                    note = note
                )
                if (created != null) {
                    showPayoutDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CommissionPayoutConfirmDialog(
    sellerName: String,
    netAmount: Double,
    onDismiss: () -> Unit,
    onConfirm: (SalePaymentMethod, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var selectedMethod by rememberSaveable { mutableStateOf(SalePaymentMethod.EFECTIVO) }
    var note by rememberSaveable { mutableStateOf("") }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.commissions_register_payout_cta),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = brand.textPrimary,
                modifier = Modifier.testTag("commissions_confirm_payout_dialog")
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { onConfirm(selectedMethod, note) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("commissions_confirm_payout_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Confirmar pago", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    ) {
        Text(
            text = "$sellerName • Neto a pagar: ${formatCurrency(netAmount)}",
            color = brand.positiveGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                SalePaymentMethod.EFECTIVO,
                SalePaymentMethod.TRANSFERENCIA,
                SalePaymentMethod.TARJETA,
                SalePaymentMethod.OTRO
            ).forEach { m ->
                FilterChip(
                    selected = selectedMethod == m,
                    onClick = { selectedMethod = m },
                    label = { Text(m.label, fontSize = 12.sp) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("payout_method_${m.name.lowercase()}")
                )
            }
        }
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(240) },
            label = { Text("Nota o referencia (opcional)") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            maxLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
    }
}


