package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CartLineItem
import com.example.data.model.DiscountEvaluationResult
import com.example.data.model.KazitaSale
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentStatus
import com.example.data.model.computePartialPaymentAllocation
import com.example.data.model.formatCurrency
import com.example.data.model.normalizeDiscountCode
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.ClientEditorDialog
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.PartialPaymentAllocationBanner
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.ShareReceiptDialog
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewSaleScreen(
    viewModel: KazitaViewModel,
    onSaleCompleted: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val clients by viewModel.activeStoreClients.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()
    val lastCompletedSale by viewModel.lastCompletedSale.collectAsState()
    val failedOfflineSales by viewModel.failedOfflineSales.collectAsState()
    val pendingEditCart by viewModel.pendingEditSaleCart.collectAsState()

    val focusManager = LocalFocusManager.current
    val isAdmin = session?.role?.isStoreManager == true
    val showProfit = if (isAdmin) !isSensitiveHidden else !isSellerProfitHidden

    var selectedSellerId by rememberSaveable(activeSeller?.id, members.size) {
        mutableStateOf(activeSeller?.id ?: members.firstOrNull()?.id ?: "")
    }
    var search by rememberSaveable { mutableStateOf("") }
    val cartQtyMap = remember { mutableStateMapOf<String, Int>() }

    val discountCodes by viewModel.activeStoreDiscountCodes.collectAsState()

    var selectedPaymentMethod by rememberSaveable { mutableStateOf(SalePaymentMethod.EFECTIVO) }
    var selectedPaymentStatus by rememberSaveable { mutableStateOf(SalePaymentStatus.PAGADA) }
    var partialAmountText by rememberSaveable { mutableStateOf("") }
    var selectedClientId by rememberSaveable { mutableStateOf<String?>(null) }
    var discountInputText by rememberSaveable { mutableStateOf("") }
    var appliedDiscountCodeStr by rememberSaveable { mutableStateOf("") }
    var discountFeedbackError by rememberSaveable { mutableStateOf<String?>(null) }

    var showClientPickerDialog by remember { mutableStateOf(false) }
    var showInlineClientEditor by remember { mutableStateOf(false) }
    var receiptDialogSale by remember { mutableStateOf<KazitaSale?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(lastCompletedSale?.id, failedOfflineSales.firstOrNull()?.localId) {
        if (lastCompletedSale != null || failedOfflineSales.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(pendingEditCart) {
        val pending = pendingEditCart ?: return@LaunchedEffect
        val consumed = viewModel.consumePendingEditSaleCart() ?: return@LaunchedEffect
        cartQtyMap.clear()
        consumed.lines.forEach { line ->
            val maxStock = products.firstOrNull { it.id == line.productId }?.stock ?: line.quantity
            if (maxStock > 0) {
                cartQtyMap[line.productId] = line.quantity.coerceAtMost(maxStock)
            }
        }
        if (consumed.sellerId.isNotBlank()) selectedSellerId = consumed.sellerId
        selectedPaymentMethod = SalePaymentMethod.fromRaw(consumed.paymentMethodRaw)
        selectedPaymentStatus = SalePaymentStatus.fromRaw(consumed.paymentStatusRaw)
        partialAmountText = if (selectedPaymentStatus == SalePaymentStatus.PARCIAL && consumed.amountPaid > 0.0) {
            if (consumed.amountPaid % 1.0 == 0.0) consumed.amountPaid.toInt().toString() else consumed.amountPaid.toString()
        } else ""
        selectedClientId = consumed.clientId.takeIf { it.isNotBlank() }
        discountInputText = consumed.discountCode
        appliedDiscountCodeStr = consumed.discountCode
        discountFeedbackError = null
    }

    val selectedClient = remember(clients, selectedClientId) {
        selectedClientId?.let { id -> clients.firstOrNull { it.id == id } }
    }

    val availableProducts = remember(products, search) {
        products
            .filter { search.isBlank() || it.name.contains(search, ignoreCase = true) }
            .sortedWith(compareBy<com.example.data.model.KazitaProduct> { it.isOutOfStock }.thenBy { it.name.lowercase() })
    }

    val cartLines = products.mapNotNull { prod ->
        val qty = cartQtyMap[prod.id] ?: 0
        if (qty > 0 && !prod.isOutOfStock) {
            val maxQty = prod.stock.coerceAtLeast(0)
            CartLineItem(prod, qty.coerceAtMost(maxQty))
        } else null
    }
    val cartSubtotal = cartLines.sumOf { it.subtotal }
    val appliedDiscountEval = remember(appliedDiscountCodeStr, cartLines, discountCodes) {
        if (appliedDiscountCodeStr.isBlank() || cartLines.isEmpty()) {
            null
        } else {
            viewModel.evaluateDiscountCode(appliedDiscountCodeStr, cartLines)
        }
    }
    val appliedDiscountAmount = (appliedDiscountEval as? DiscountEvaluationResult.Applied)?.discountAmount ?: 0.0
    val totalAmount = (appliedDiscountEval as? DiscountEvaluationResult.Applied)?.finalTotal ?: cartSubtotal
    val rawSellerProfit = cartLines.sumOf { it.sellerProfitSubtotal }
    val totalSellerProfit = if (cartSubtotal > 0.01 && appliedDiscountAmount > 0.01) {
        (kotlin.math.round((rawSellerProfit * (totalAmount / cartSubtotal)) * 100.0) / 100.0).coerceAtLeast(0.0)
    } else {
        rawSellerProfit
    }
    val partialAllocation = computePartialPaymentAllocation(
        totalAmount = totalAmount,
        paidAmount = partialAmountText.toDoubleOrNull() ?: 0.0
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .imePadding()
    ) {
        val maxCheckoutHeight = (maxHeight * 0.52f).coerceIn(200.dp, 360.dp)
        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sale_products_lazy_column"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = if (cartLines.isEmpty()) rememberImeSafeListBottomPadding(16.dp) else 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            // Failed offline sales recovery cards
            if (failedOfflineSales.isNotEmpty()) {
                items(failedOfflineSales, key = { "failed_${it.localId}" }) { failed ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.errorRed.copy(alpha = 0.09f)),
                        border = BorderStroke(1.3.dp, brand.errorRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("failed_sale_card_${failed.localId}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = brand.errorRed)
                                Text(
                                    text = stringResource(R.string.offline_failed_sync_title),
                                    color = brand.errorRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                            Text(
                                text = "${formatCurrency(failed.totalAmount)} • ${failed.lines.joinToString(", ") { "${it.quantity}x ${it.productName}" }}",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = failed.errorMessage,
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.retryFailedOfflineSale(failed.localId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("failed_sale_retry_${failed.localId}")
                                ) {
                                    Text(
                                        text = stringResource(R.string.offline_failed_retry_button),
                                        color = brand.onAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                OutlinedButton(
                                    onClick = { viewModel.prepareEditFailedOfflineSale(failed.localId) },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("failed_sale_edit_${failed.localId}")
                                ) {
                                    Text(
                                        text = stringResource(R.string.offline_failed_edit_button),
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                TextButton(
                                    onClick = { viewModel.dismissFailedOfflineSale(failed.localId) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("failed_sale_dismiss_${failed.localId}")
                                ) {
                                    Text(
                                        text = stringResource(R.string.offline_failed_dismiss_button),
                                        color = brand.errorRed,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Receipt share banner after completing a sale
            lastCompletedSale?.let { completed ->
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.positiveGreen.copy(alpha = 0.12f)),
                        border = BorderStroke(1.5.dp, brand.positiveGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("last_sale_receipt_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.positiveGreen)
                                    Text(
                                        text = stringResource(R.string.receipt_last_sale_banner_title, completed.shortReceiptCode()),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.clearLastCompletedSale() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Cerrar aviso", tint = brand.textMuted)
                                }
                            }
                            Text(
                                text = "Total ${formatCurrency(completed.totalAmount)} • ${completed.resolvedPaymentMethod().label}" +
                                    if (completed.resolvedBalancePending() > 0.01) " • Saldo pendiente ${formatCurrency(completed.resolvedBalancePending())}" else "",
                                color = brand.textSecondary,
                                fontSize = 12.5.sp
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { receiptDialogSale = completed },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("share_last_sale_receipt_button")
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.receipt_share_button),
                                        color = brand.onAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                if (isAdmin) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.clearLastCompletedSale()
                                            onSaleCompleted()
                                        },
                                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sale_go_dashboard_button")
                                    ) {
                                        Text(
                                            text = "Ir al Resumen",
                                            color = brand.primaryContent,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Vendedor que registra la venta:",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        members.forEach { member ->
                            val selected = member.id == selectedSellerId
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSellerId = member.id },
                                label = {
                                    Text(
                                        text = sanitizeMemberDisplayName(member.name, member.email),
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Buscar producto en stock...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = brand.secondaryContent) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brand.surface, RoundedCornerShape(14.dp))
                        .bringIntoViewOnFocus()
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
                            val priceInfo = prod.resolveEffectivePrice()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (priceInfo.hasActiveOffer) {
                                    Text(
                                        text = formatCurrency(priceInfo.basePrice),
                                        color = brand.textMuted,
                                        fontSize = 12.sp,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                }
                                Text(
                                    text = formatCurrency(priceInfo.effectivePrice),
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
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .heightIn(max = maxCheckoutHeight)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (cartLines.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.sale_payment_method_label),
                        color = brand.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SalePaymentMethod.entries.forEach { method ->
                            FilterChip(
                                selected = selectedPaymentMethod == method,
                                onClick = { selectedPaymentMethod = method },
                                label = { Text(method.label, fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.primary,
                                    selectedLabelColor = brand.onPrimary
                                ),
                                modifier = Modifier.testTag("sale_payment_method_${method.name.lowercase()}")
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.sale_payment_status_label),
                        color = brand.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SalePaymentStatus.entries.forEach { status ->
                            FilterChip(
                                selected = selectedPaymentStatus == status,
                                onClick = { selectedPaymentStatus = status },
                                label = { Text(status.label, fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.accent,
                                    selectedLabelColor = brand.onAccent
                                ),
                                modifier = Modifier.testTag("sale_payment_status_${status.name.lowercase()}")
                            )
                        }
                    }

                    if (selectedPaymentStatus == SalePaymentStatus.PARCIAL) {
                        OutlinedTextField(
                            value = partialAmountText,
                            onValueChange = { partialAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(stringResource(R.string.sale_partial_amount_label)) },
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
                                .testTag("sale_partial_amount_input")
                        )
                        PartialPaymentAllocationBanner(allocation = partialAllocation)
                    }

                    val clientMandatory = selectedPaymentStatus != SalePaymentStatus.PAGADA
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showClientPickerDialog = true },
                            border = BorderStroke(
                                1.dp,
                                if (clientMandatory && selectedClient == null) brand.errorRed else brand.border
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sale_client_selector")
                        ) {
                            Text(
                                text = selectedClient?.name?.let { "Cliente: $it" }
                                    ?: if (clientMandatory) "Elegir cliente *" else "Cliente (opcional)",
                                color = if (clientMandatory && selectedClient == null) brand.errorRed else brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { showInlineClientEditor = true },
                            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sale_add_inline_client_button")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.sale_add_inline_client_button),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    if (clientMandatory && selectedClient == null) {
                        Text(
                            text = stringResource(R.string.sale_client_required_hint),
                            color = brand.errorRed,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = discountInputText,
                            onValueChange = {
                                discountInputText = normalizeDiscountCode(it)
                                discountFeedbackError = null
                            },
                            label = { Text(stringResource(R.string.discount_code_sale_label)) },
                            placeholder = { Text(stringResource(R.string.discount_code_sale_hint)) },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .bringIntoViewOnFocus()
                                .testTag("sale_discount_code_input")
                        )
                        if (appliedDiscountCodeStr.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    appliedDiscountCodeStr = ""
                                    discountInputText = ""
                                    discountFeedbackError = null
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sale_clear_discount_button")
                            ) {
                                Text("Quitar", color = brand.errorRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        } else {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    when (val eval = viewModel.evaluateDiscountCode(discountInputText, cartLines)) {
                                        is DiscountEvaluationResult.Applied -> {
                                            appliedDiscountCodeStr = eval.discountCode.code
                                            discountFeedbackError = null
                                        }
                                        is DiscountEvaluationResult.Invalid -> {
                                            appliedDiscountCodeStr = ""
                                            discountFeedbackError = eval.reason
                                        }
                                    }
                                },
                                enabled = discountInputText.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sale_apply_discount_button")
                            ) {
                                Text("Aplicar", color = brand.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    val discountMessage = discountFeedbackError ?: (appliedDiscountEval as? DiscountEvaluationResult.Invalid)?.reason
                    if (!discountMessage.isNullOrBlank()) {
                        Text(
                            text = discountMessage,
                            color = brand.errorRed,
                            fontSize = 11.5.sp,
                            modifier = Modifier.testTag("sale_discount_error_text")
                        )
                    } else if (appliedDiscountAmount > 0.01) {
                        Text(
                            text = "Código $appliedDiscountCodeStr aplicado: -${formatCurrency(appliedDiscountAmount)}",
                            color = brand.positiveGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("sale_discount_applied_text")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (appliedDiscountAmount > 0.01) {
                                "Subtotal ${formatCurrency(cartSubtotal)} • Desc. -${formatCurrency(appliedDiscountAmount)}"
                            } else {
                                "Total de la venta (${cartLines.sumOf { it.quantity }} u.)"
                            },
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = formatCurrency(totalAmount),
                            color = brand.accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp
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
                        val paidInput = if (selectedPaymentStatus == SalePaymentStatus.PARCIAL) {
                            partialAmountText.toDoubleOrNull() ?: 0.0
                        } else null
                        val codeToApply = (appliedDiscountEval as? DiscountEvaluationResult.Applied)?.discountCode?.code.orEmpty()
                        if (viewModel.completeSale(
                                cartLines = cartLines,
                                sellerId = selectedSellerId,
                                paymentMethod = selectedPaymentMethod,
                                paymentStatus = selectedPaymentStatus,
                                amountPaidInput = paidInput,
                                clientId = selectedClient?.id,
                                discountCodeInput = codeToApply
                            )
                        ) {
                            cartQtyMap.clear()
                            selectedPaymentMethod = SalePaymentMethod.EFECTIVO
                            selectedPaymentStatus = SalePaymentStatus.PAGADA
                            partialAmountText = ""
                            selectedClientId = null
                            discountInputText = ""
                            appliedDiscountCodeStr = ""
                            discountFeedbackError = null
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
                        fontSize = 15.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        }
    }

    if (showClientPickerDialog) {
        KazitaFormDialog(
            onDismissRequest = { showClientPickerDialog = false },
            title = { Text("Elegir cliente", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = brand.textPrimary) },
            buttons = {
                TextButton(onClick = { showClientPickerDialog = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Cerrar", color = brand.textMuted, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = {
                        showClientPickerDialog = false
                        showInlineClientEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sale_add_inline_client_button),
                        color = brand.onAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        ) {
            if (selectedPaymentStatus == SalePaymentStatus.PAGADA) {
                OutlinedButton(
                    onClick = {
                        selectedClientId = null
                        showClientPickerDialog = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Sin cliente", color = brand.textSecondary, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                }
            }
            if (clients.isEmpty()) {
                Text(
                    text = "Todavía no hay clientes cargados. Tocá '+ Nuevo cliente' para crear uno.",
                    color = brand.textMuted,
                    fontSize = 12.5.sp
                )
            } else {
                clients.forEach { cli ->
                    OutlinedButton(
                        onClick = {
                            selectedClientId = cli.id
                            showClientPickerDialog = false
                        },
                        border = BorderStroke(
                            1.dp,
                            if (cli.id == selectedClientId) brand.accent else brand.border
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("pick_sale_client_${cli.id}")
                    ) {
                        Text(
                            text = if (cli.contact.isNotBlank()) "${cli.name} • ${cli.contact}" else cli.name,
                            color = brand.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showInlineClientEditor) {
        ClientEditorDialog(
            initial = null,
            onDismiss = { showInlineClientEditor = false },
            onSave = { name, contact, notes ->
                val createdId = viewModel.saveClientAndReturnId(null, name, contact, notes)
                if (!createdId.isNullOrBlank()) {
                    selectedClientId = createdId
                    showInlineClientEditor = false
                    viewModel.clearFeedback()
                }
            }
        )
    }

    val targetReceipt = receiptDialogSale
    if (targetReceipt != null) {
        ShareReceiptDialog(
            sale = targetReceipt,
            storeName = store?.name.orEmpty(),
            onDismiss = { receiptDialogSale = null }
        )
    }
}
