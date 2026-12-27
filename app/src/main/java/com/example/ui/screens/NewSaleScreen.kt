package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaPromotion
import com.example.data.model.KazitaSale
import com.example.data.model.PromotionType
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentStatus
import com.example.data.model.availableComboUnits
import com.example.data.model.comboRegularPrice
import com.example.data.model.computePartialPaymentAllocation
import com.example.data.model.computeProratedSellerProfit
import com.example.data.model.formatCompactSaleStockLabel
import com.example.data.model.formatCurrency
import com.example.data.model.normalizeDiscountCode
import com.example.data.model.sanitizeMemberDisplayName
import com.example.data.model.sortProductsRecentlySoldFirst
import com.example.ui.components.AddToWaitlistDialog
import com.example.ui.components.ClientEditorDialog
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.PartialPaymentAllocationBanner
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.ShareReceiptDialog
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.QrCode2
import com.example.data.model.GiftCardRedemptionCheck
import com.example.data.model.normalizeGiftCardCode
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.readClipboardOrderText
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.components.rememberPhoneContactPickerLauncher
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.viewmodel.KazitaViewModel

private fun encodeCartQtyMap(map: Map<String, Int>): String =
    map.entries
        .filter { it.key.isNotBlank() && it.value > 0 }
        .joinToString(";") { "${it.key}=${it.value}" }

private fun decodeCartQtyMap(raw: String): Map<String, Int> {
    if (raw.isBlank()) return emptyMap()
    val result = LinkedHashMap<String, Int>()
    raw.split(";").forEach { entry ->
        val idx = entry.indexOf('=')
        if (idx > 0) {
            val k = entry.substring(0, idx)
            val v = entry.substring(idx + 1).toIntOrNull() ?: 0
            if (k.isNotBlank() && v > 0) {
                result[k] = v
            }
        }
    }
    return result
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NewSaleScreen(
    viewModel: KazitaViewModel,
    onSaleCompleted: () -> Unit,
    isExpandedCounterMode: Boolean = false,
    onCartActiveChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val clients by viewModel.activeStoreClients.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val isSellerProfitHidden by viewModel.isSellerProfitHidden.collectAsState()
    val lastCompletedSale by viewModel.lastCompletedSale.collectAsState()
    val failedOfflineSales by viewModel.failedOfflineSales.collectAsState()
    val pendingEditCart by viewModel.pendingEditSaleCart.collectAsState()
    val discountCodes by viewModel.activeStoreDiscountCodes.collectAsState()
    val promotions by viewModel.activeStorePromotions.collectAsState()
    val variantsByProductId by viewModel.variantsByProductId.collectAsState()
    val variantsLoadingIds by viewModel.variantsLoadingIds.collectAsState()

    val focusManager = LocalFocusManager.current
    val isAdmin = session?.role?.isStoreManager == true
    val showProfit = if (isAdmin) !isSensitiveHidden else !isSellerProfitHidden

    var selectedSellerId by rememberSaveable(activeSeller?.id, members.size) {
        mutableStateOf(activeSeller?.id ?: members.firstOrNull()?.id ?: "")
    }
    var search by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("") }
    var cartQtyEncoded by rememberSaveable { mutableStateOf("") }
    val cartQtyMap = remember(cartQtyEncoded) { decodeCartQtyMap(cartQtyEncoded) }
    var variantSelectorProduct by remember { mutableStateOf<KazitaProduct?>(null) }

    fun totalQtyForProduct(productId: String): Int =
        cartQtyMap.entries.sumOf { (k, v) ->
            if (k == productId || k.startsWith("$productId:")) v else 0
        }

    fun setCartQty(cartKey: String, qty: Int) {
        val next = cartQtyMap.toMutableMap()
        if (qty <= 0) {
            next.remove(cartKey)
        } else {
            next[cartKey] = qty
        }
        cartQtyEncoded = encodeCartQtyMap(next)
    }

    var pendingSaleSource by rememberSaveable { mutableStateOf("") }
    var pendingSaleSourceRef by rememberSaveable { mutableStateOf("") }

    fun clearCart() {
        cartQtyEncoded = ""
        pendingSaleSource = ""
        pendingSaleSourceRef = ""
    }

    var selectedPaymentMethod by rememberSaveable { mutableStateOf(SalePaymentMethod.EFECTIVO) }
    var selectedPaymentStatus by rememberSaveable { mutableStateOf(SalePaymentStatus.PAGADA) }
    var partialAmountText by rememberSaveable { mutableStateOf("") }
    var selectedClientId by rememberSaveable { mutableStateOf<String?>(null) }
    var discountInputText by rememberSaveable { mutableStateOf("") }
    var appliedDiscountCodeStr by rememberSaveable { mutableStateOf("") }
    var discountFeedbackError by rememberSaveable { mutableStateOf<String?>(null) }

    val paymentInfo by viewModel.activeStorePaymentInfo.collectAsState()
    val paymentMethodsSettings by viewModel.activeStorePaymentMethodsSettings.collectAsState()
    val enabledPaymentRules = remember(paymentMethodsSettings) {
        paymentMethodsSettings.enabledMethods().ifEmpty { com.example.data.model.defaultPaymentMethodRules().filter { it.enabled } }
    }
    var selectedPaymentRuleId by rememberSaveable { mutableStateOf("") }
    val selectedPaymentRule = remember(enabledPaymentRules, selectedPaymentRuleId, selectedPaymentMethod) {
        enabledPaymentRules.firstOrNull { it.id == selectedPaymentRuleId }
            ?: enabledPaymentRules.firstOrNull { it.baseMethod == selectedPaymentMethod }
            ?: enabledPaymentRules.firstOrNull()
    }
    val validatedGiftCardCheck by viewModel.validatedGiftCardCheck.collectAsState()
    val isValidatingGiftCard by viewModel.isValidatingGiftCard.collectAsState()

    var showCheckoutSheet by rememberSaveable { mutableStateOf(false) }
    var showQuickPayDialog by remember { mutableStateOf(false) }
    var giftCardInputText by rememberSaveable { mutableStateOf("") }
    var showClientPickerDialog by remember { mutableStateOf(false) }
    var showInlineClientEditor by remember { mutableStateOf(false) }
    var qtyDialogProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var receiptDialogSale by remember { mutableStateOf<KazitaSale?>(null) }
    var waitlistTargetProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    val listState = rememberLazyListState()

    val launchQuickPhoneContact = rememberPhoneContactPickerLauncher { pickedName, pickedPhone ->
        val safeName = pickedName.ifBlank { pickedPhone }.trim()
        if (safeName.length >= 2) {
            val newClientId = viewModel.saveClientAndReturnId(
                existingId = null,
                name = safeName,
                contact = pickedPhone,
                notes = ""
            )
            if (!newClientId.isNullOrBlank()) {
                selectedClientId = newClientId
            }
        }
    }

    LaunchedEffect(lastCompletedSale?.id, failedOfflineSales.firstOrNull()?.localId) {
        if (lastCompletedSale != null || failedOfflineSales.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(pendingEditCart) {
        val pending = pendingEditCart ?: return@LaunchedEffect
        val consumed = viewModel.consumePendingEditSaleCart() ?: return@LaunchedEffect
        val restored = LinkedHashMap<String, Int>()
        consumed.lines.forEach { line ->
            val prod = products.firstOrNull { it.id == line.productId }
            val maxStock = if (line.variantId.isNotBlank()) {
                variantsByProductId[line.productId]?.firstOrNull { it.id == line.variantId }?.stock ?: (prod?.stock ?: line.quantity)
            } else {
                prod?.stock ?: line.quantity
            }
            if (maxStock > 0) {
                val key = if (line.variantId.isNotBlank()) "${line.productId}:${line.variantId}" else line.productId
                restored[key] = line.quantity.coerceAtMost(maxStock)
            }
            if (line.variantId.isNotBlank()) {
                viewModel.loadProductVariantsIfNeeded(line.productId, includeDeleted = false)
            }
        }
        cartQtyEncoded = encodeCartQtyMap(restored)
        if (consumed.sellerId.isNotBlank()) selectedSellerId = consumed.sellerId
        selectedPaymentMethod = SalePaymentMethod.fromRaw(consumed.paymentMethodRaw)
        selectedPaymentStatus = SalePaymentStatus.fromRaw(consumed.paymentStatusRaw)
        partialAmountText = if (selectedPaymentStatus == SalePaymentStatus.PARCIAL && consumed.amountPaid > 0.0) {
            if (consumed.amountPaid % 1.0 == 0.0) consumed.amountPaid.toInt().toString() else consumed.amountPaid.toString()
        } else ""
        selectedClientId = consumed.clientId.takeIf { it.isNotBlank() }
        discountInputText = consumed.discountCode
        appliedDiscountCodeStr = consumed.discountCode
        pendingSaleSource = consumed.source
        pendingSaleSourceRef = consumed.sourceRef
        discountFeedbackError = null
        if (restored.isNotEmpty() && !isExpandedCounterMode) {
            showCheckoutSheet = true
        }
    }

    val selectedClient = remember(clients, selectedClientId) {
        selectedClientId?.let { id -> clients.firstOrNull { it.id == id } }
    }

    val categories = remember(products) {
        products.map { it.category.trim() }.filter { it.isNotBlank() }.distinct().sortedBy { it.lowercase() }
    }

    val activePromotions = remember(promotions) {
        val now = System.currentTimeMillis()
        promotions.filter { it.isCurrentlyValid(now) }
    }
    val activeCombos = remember(activePromotions, search) {
        val q = search.trim()
        activePromotions.filter { it.type == PromotionType.COMBO }.filter { promo ->
            q.isBlank() || promo.name.contains(q, ignoreCase = true) ||
                promo.comboItems.any { it.productName.contains(q, ignoreCase = true) }
        }
    }
    val isCombosTabSelected = selectedCategory == "__COMBOS__"

    val availableProducts = remember(products, sales, search, selectedCategory, isCombosTabSelected) {
        sortProductsRecentlySoldFirst(
            products = products,
            sales = sales,
            query = search,
            categoryFilter = if (isCombosTabSelected) "" else selectedCategory
        )
    }

    val cartLines = remember(products, cartQtyMap, variantsByProductId) {
        val byProdId = products.associateBy { it.id }
        cartQtyMap.entries.mapNotNull { (key, qty) ->
            if (qty <= 0) return@mapNotNull null
            val colonIdx = key.indexOf(':')
            val pid = if (colonIdx > 0) key.substring(0, colonIdx) else key
            val vid = if (colonIdx > 0) key.substring(colonIdx + 1) else ""
            val prod = byProdId[pid] ?: return@mapNotNull null
            if (prod.isOutOfStock) return@mapNotNull null
            if (vid.isNotBlank()) {
                val v = variantsByProductId[pid]?.firstOrNull { it.id == vid && !it.deleted }
                if (v != null) {
                    val maxQty = v.stock.coerceAtLeast(0)
                    if (maxQty <= 0 && !prod.allowPreOrderWithoutStock) return@mapNotNull null
                    val safeQty = if (maxQty > 0) qty.coerceAtMost(maxQty) else qty
                    CartLineItem(
                        product = prod,
                        quantity = safeQty,
                        variantId = v.id,
                        variantLabel = v.resolvedLabel(prod.variantAttributes.map { it.name }),
                        variantPriceOverride = v.priceOverride,
                        variantPhotoUrl = v.photoUrl,
                        variantStock = v.stock
                    )
                } else {
                    CartLineItem(prod, qty.coerceAtMost(prod.stock.coerceAtLeast(1)), variantId = vid)
                }
            } else {
                val maxQty = prod.stock.coerceAtLeast(0)
                CartLineItem(prod, qty.coerceAtMost(maxQty))
            }
        }
    }
    LaunchedEffect(cartLines.isNotEmpty()) {
        onCartActiveChanged(cartLines.isNotEmpty())
    }
    DisposableEffect(Unit) {
        onDispose { onCartActiveChanged(false) }
    }
    val cartTotalUnits = cartLines.sumOf { it.quantity }
    val cartPricing = remember(cartLines, promotions, discountCodes, appliedDiscountCodeStr) {
        viewModel.evaluatePricingForCart(cartLines, appliedDiscountCodeStr)
    }
    val cartSubtotal = cartPricing.prePromoSubtotal
    val appliedDiscountEval = if (appliedDiscountCodeStr.isBlank()) null else cartPricing.discountEvaluation
    val appliedDiscountAmount = cartPricing.codeDiscountAmount
    val subtotalBeforeMethod = cartPricing.finalTotal
    val hasPromosOrCodeApplied = cartPricing.appliedPromotions.isNotEmpty() || cartPricing.codeDiscountAmount > 0.01
    val paymentAdjustment = remember(subtotalBeforeMethod, selectedPaymentRule, hasPromosOrCodeApplied) {
        com.example.data.model.computePaymentAdjustment(
            subtotalAfterPromos = subtotalBeforeMethod,
            rule = selectedPaymentRule,
            hasPromosOrCodeApplied = hasPromosOrCodeApplied
        )
    }
    val paymentAdjustmentLine = remember(selectedPaymentRule, paymentAdjustment) {
        com.example.data.model.formatPaymentAdjustmentLine(selectedPaymentRule, paymentAdjustment)
    }
    val totalAmount = (subtotalBeforeMethod + paymentAdjustment).coerceAtLeast(0.0)
    val totalSellerProfit = remember(cartPricing, paymentMethodsSettings.includeAdjustmentInCommission, subtotalBeforeMethod, totalAmount, paymentAdjustment) {
        val base = computeProratedSellerProfit(cartPricing)
        if (paymentMethodsSettings.includeAdjustmentInCommission && subtotalBeforeMethod > 0.01 && kotlin.math.abs(paymentAdjustment) >= 0.5) {
            (kotlin.math.round(base * (totalAmount / subtotalBeforeMethod) * 100.0) / 100.0).coerceAtLeast(0.0)
        } else base
    }
    val partialAllocation = computePartialPaymentAllocation(
        totalAmount = totalAmount,
        paidAmount = partialAmountText.toDoubleOrNull() ?: 0.0
    )

    fun performConfirmSale() {
        val paidInput = if (selectedPaymentStatus == SalePaymentStatus.PARCIAL) {
            partialAmountText.toDoubleOrNull() ?: 0.0
        } else null
        val codeToApply = (appliedDiscountEval as? DiscountEvaluationResult.Applied)?.discountCode?.code.orEmpty()
        val validGift = validatedGiftCardCheck as? GiftCardRedemptionCheck.Valid
        val giftCodeToApply = if (selectedPaymentMethod == SalePaymentMethod.VALE && validGift != null) {
            validGift.card.code
        } else ""
        val giftAmtToApply = if (selectedPaymentMethod == SalePaymentMethod.VALE && validGift != null) {
            minOf(validGift.card.balance, totalAmount)
        } else 0.0
        val lineAdjustments = com.example.data.model.prorateLineAdjustments(
            cartPricing.lines.map { it.netSubtotalBeforeCode },
            paymentAdjustment
        )
        if (viewModel.completeSale(
                cartLines = cartLines,
                sellerId = selectedSellerId,
                paymentMethod = selectedPaymentMethod,
                paymentStatus = selectedPaymentStatus,
                amountPaidInput = paidInput,
                clientId = selectedClient?.id,
                discountCodeInput = codeToApply,
                source = pendingSaleSource,
                sourceRef = pendingSaleSourceRef,
                giftCardCode = giftCodeToApply,
                giftCardAppliedAmount = giftAmtToApply,
                paymentMethodId = selectedPaymentRule?.id.orEmpty(),
                paymentMethodLabel = selectedPaymentRule?.name.orEmpty(),
                paymentAdjustment = paymentAdjustment,
                lineAdjustments = lineAdjustments
            )
        ) {
            clearCart()
            selectedPaymentMethod = SalePaymentMethod.EFECTIVO
            selectedPaymentRuleId = ""
            selectedPaymentStatus = SalePaymentStatus.PAGADA
            partialAmountText = ""
            selectedClientId = null
            discountInputText = ""
            appliedDiscountCodeStr = ""
            discountFeedbackError = null
            giftCardInputText = ""
            viewModel.clearValidatedGiftCard()
            showCheckoutSheet = false
        }
    }

    val productListContent: @Composable (Modifier) -> Unit = { listModifier ->
        LazyColumn(
            state = listState,
            modifier = listModifier.testTag("sale_products_lazy_column"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = if (isExpandedCounterMode) 24.dp else 96.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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

            if (isAdmin && members.size > 1) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("sale_seller_selector_section")
                    ) {
                        Text(
                            text = "Vendedor que registra la venta:",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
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
            }

            item {
                OutlinedButton(
                    onClick = {
                        val clip = runCatching { readClipboardOrderText(context) }.getOrNull()
                        if (clip.isNullOrBlank()) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.whatsapp_order_empty_clipboard),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            viewModel.openWhatsappOrderReview(clip)
                        }
                    },
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sale_paste_whatsapp_order_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = null,
                        tint = brand.primaryContent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.whatsapp_order_paste_button),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(stringResource(R.string.sale_search_placeholder)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = brand.secondaryContent) },
                    trailingIcon = if (search.isNotBlank()) {
                        {
                            IconButton(onClick = { search = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", tint = brand.textMuted)
                            }
                        }
                    } else null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brand.surface, RoundedCornerShape(12.dp))
                        .bringIntoViewOnFocus()
                        .testTag("sale_search_input")
                )
            }

            if (categories.size > 1 || activeCombos.isNotEmpty()) {
                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory.isBlank(),
                            onClick = { selectedCategory = "" },
                            label = {
                                Text(
                                    text = stringResource(R.string.sale_category_all),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            )
                        )
                        if (activeCombos.isNotEmpty()) {
                            FilterChip(
                                selected = isCombosTabSelected,
                                onClick = { selectedCategory = if (isCombosTabSelected) "" else "__COMBOS__" },
                                label = {
                                    Text(
                                        text = "${stringResource(R.string.sale_combos_tab)} (${activeCombos.size})",
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.accent,
                                    selectedLabelColor = brand.onAccent
                                ),
                                modifier = Modifier.testTag("sale_category_combos")
                            )
                        }
                        categories.forEach { cat ->
                            val selected = selectedCategory.equals(cat, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = if (selected) "" else cat },
                                label = {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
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

            if (isCombosTabSelected) {
                if (activeCombos.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No hay combos activos que coincidan con la búsqueda.",
                                color = brand.textMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(activeCombos, key = { "combo_${it.id}" }) { combo ->
                        val totalAvail = availableComboUnits(combo, products)
                        val remainingForCart = remember(combo, products, cartQtyMap) {
                            val prodsWithCart = products.map { p ->
                                val used = cartQtyMap[p.id] ?: 0
                                p.copy(stock = (p.stock - used).coerceAtLeast(0))
                            }
                            availableComboUnits(combo, prodsWithCart)
                        }
                        val regularPrice = comboRegularPrice(combo, products)
                        val comboPrice = kotlin.math.round(combo.fixedPrice).coerceAtLeast(0.0)
                        val canAdd = remainingForCart > 0

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = brand.surface),
                            border = BorderStroke(1.2.dp, if (canAdd) brand.accent.copy(alpha = 0.65f) else brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (totalAvail > 0) 1f else 0.65f)
                                .testTag("sale_combo_card_${combo.id}")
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
                                    Surface(
                                        color = brand.accent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "COMBO",
                                            color = brand.accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = if (remainingForCart > 0) "Disponibles: $remainingForCart" else "Sin stock para más combos",
                                        color = if (remainingForCart > 0) brand.positiveGreen else brand.errorRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Text(
                                    text = combo.name,
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp
                                )
                                Text(
                                    text = combo.ruleSummary(products),
                                    color = brand.textSecondary,
                                    fontSize = 12.5.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (regularPrice > comboPrice + 0.5) {
                                            Text(
                                                text = formatCurrency(regularPrice),
                                                color = brand.textMuted,
                                                fontSize = 12.5.sp,
                                                textDecoration = TextDecoration.LineThrough
                                            )
                                        }
                                        Text(
                                            text = formatCurrency(comboPrice),
                                            color = brand.accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            if (canAdd) {
                                                val next = cartQtyMap.toMutableMap()
                                                val byId = products.associateBy { it.id }
                                                combo.comboItems.forEach { ci ->
                                                    val p = byId[ci.productId]
                                                    if (p != null) {
                                                        val cur = next[p.id] ?: 0
                                                        next[p.id] = (cur + ci.quantity).coerceAtMost(p.stock)
                                                    }
                                                }
                                                cartQtyEncoded = encodeCartQtyMap(next)
                                            }
                                        },
                                        enabled = canAdd,
                                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sale_add_combo_${combo.id}")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.sale_add_combo_cta),
                                            color = brand.onAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {

            items(availableProducts, key = { it.id }) { prod ->
                val qty = totalQtyForProduct(prod.id)
                val maxQty = prod.stock.coerceAtLeast(0)
                val outOfStock = prod.isOutOfStock
                val unitProfit = prod.effectiveSellerProfitPerUnit()
                val priceInfo = prod.resolveEffectivePrice()
                val stockBadge = if (prod.hasVariants) {
                    "${prod.variantCount} var. • $maxQty u."
                } else {
                    formatCompactSaleStockLabel(prod.stock, prod.minStock, prod.allowPreOrderWithoutStock)
                }
                val amberText = brand.warningAmber

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (qty > 0) brand.accent.copy(alpha = 0.08f) else brand.surface
                    ),
                    border = BorderStroke(
                        width = if (qty > 0) 1.6.dp else 1.dp,
                        color = if (qty > 0) brand.accent else brand.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (outOfStock && !prod.allowPreOrderWithoutStock) 0.68f else 1f)
                        .combinedClickable(
                            onClick = {
                                if (prod.hasVariants) {
                                    viewModel.loadProductVariantsIfNeeded(prod.id, includeDeleted = false)
                                    variantSelectorProduct = prod
                                } else if (!outOfStock && qty < maxQty) {
                                    setCartQty(prod.id, qty + 1)
                                } else if (outOfStock) {
                                    viewModel.notifyFeedbackMessage("Sin stock disponible para '${prod.name}'.")
                                } else {
                                    viewModel.notifyFeedbackMessage("Ya agregaste todo el stock disponible (${maxQty} u.).")
                                }
                            },
                            onLongClick = {
                                if (prod.hasVariants) {
                                    viewModel.loadProductVariantsIfNeeded(prod.id, includeDeleted = false)
                                    variantSelectorProduct = prod
                                } else if (!outOfStock) {
                                    qtyDialogProduct = prod
                                }
                            }
                        )
                        .testTag("sale_product_card_${prod.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = prod.name,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (priceInfo.hasActiveOffer) {
                                    Text(
                                        text = formatCurrency(priceInfo.basePrice),
                                        color = brand.textMuted,
                                        fontSize = 11.5.sp,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                }
                                Text(
                                    text = formatCurrency(priceInfo.effectivePrice),
                                    color = brand.accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                                Surface(
                                    color = when {
                                        outOfStock -> MaterialTheme.colorScheme.errorContainer
                                        prod.stock <= prod.minStock -> StockAmber.copy(alpha = if (brand.isDark) 0.22f else 0.15f)
                                        else -> brand.positiveGreen.copy(alpha = 0.14f)
                                    },
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = stockBadge,
                                        color = when {
                                            outOfStock -> MaterialTheme.colorScheme.onErrorContainer
                                            prod.stock <= prod.minStock -> amberText
                                            else -> brand.positiveGreen
                                        },
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                val matchingPromo = activePromotions.firstOrNull {
                                    it.type != PromotionType.COMBO && it.matchesProduct(prod)
                                }
                                if (matchingPromo != null) {
                                    Surface(
                                        color = brand.accent.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = matchingPromo.shortBadgeLabel(),
                                            color = brand.accent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (showProfit && !outOfStock) {
                                Text(
                                    text = "Gan. vend.: ${formatCurrency(unitProfit)} c/u",
                                    color = if (unitProfit > 0.0) brand.positiveGreen else brand.textMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (!outOfStock) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (qty > 0 && !prod.hasVariants) {
                                    IconButton(
                                        onClick = { setCartQty(prod.id, qty - 1) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("sale_minus_${prod.id}")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Restar unidad", tint = brand.secondaryContent)
                                    }
                                }
                                if (qty > 0) {
                                    Surface(
                                        color = brand.accent,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .heightIn(min = 36.dp)
                                            .clickable {
                                                if (prod.hasVariants) {
                                                    viewModel.loadProductVariantsIfNeeded(prod.id, includeDeleted = false)
                                                    variantSelectorProduct = prod
                                                } else {
                                                    qtyDialogProduct = prod
                                                }
                                            }
                                            .testTag("sale_qty_badge_${prod.id}")
                                    ) {
                                        Text(
                                            text = qty.toString(),
                                            color = brand.onAccent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        if (prod.hasVariants) {
                                            viewModel.loadProductVariantsIfNeeded(prod.id, includeDeleted = false)
                                            variantSelectorProduct = prod
                                        } else if (qty < maxQty) {
                                            setCartQty(prod.id, qty + 1)
                                        }
                                    },
                                    enabled = prod.hasVariants || qty < maxQty,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sale_plus_${prod.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = if (prod.hasVariants) "Elegir variante" else "Sumar unidad",
                                        tint = if (prod.hasVariants || qty < maxQty) brand.accent else brand.textMuted.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        } else {
                            IconButton(
                                onClick = { waitlistTargetProduct = prod },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sale_waitlist_button_${prod.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = stringResource(R.string.waitlist_add_short_cta),
                                    tint = brand.warningAmber
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }

    val checkoutFormContent: @Composable (Modifier) -> Unit = { panelModifier ->
        Column(
            modifier = panelModifier
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (cartLines.isEmpty()) {
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = brand.textMuted, modifier = Modifier.size(28.dp))
                        Text(
                            text = stringResource(R.string.sale_empty_cart_hint),
                            color = brand.textMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                Text(
                    text = "Productos (${cartTotalUnits} u.)",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
                cartPricing.lines.forEach { priced ->
                    val line = priced.line
                    Surface(
                        color = brand.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = line.displayName,
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (priced.promoDiscount > 0.01) {
                                        "${formatCurrency(priced.prePromoUnitPrice)} c/u • ${formatCurrency(priced.netSubtotalBeforeCode)} (Promo −${formatCurrency(priced.promoDiscount)})"
                                    } else {
                                        "${formatCurrency(priced.prePromoUnitPrice)} c/u • ${formatCurrency(priced.netSubtotalBeforeCode)}"
                                    },
                                    color = if (priced.promoDiscount > 0.01) brand.positiveGreen else brand.textMuted,
                                    fontSize = 11.5.sp
                                )
                            }
                            IconButton(
                                onClick = { setCartQty(line.cartKey, line.quantity - 1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Restar", tint = brand.secondaryContent, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = line.quantity.toString(),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                modifier = Modifier.clickable {
                                    if (line.variantId.isBlank()) qtyDialogProduct = line.product
                                }
                            )
                            IconButton(
                                onClick = {
                                    if (line.quantity < line.availableStock) {
                                        setCartQty(line.cartKey, line.quantity + 1)
                                    }
                                },
                                enabled = line.quantity < line.availableStock,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Sumar", tint = brand.accent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                if (cartPricing.appliedPromotions.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sale_applied_promos_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cartPricing.appliedPromotions.forEach { ap ->
                            Surface(
                                color = brand.positiveGreen.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, brand.positiveGreen.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = ap.label,
                                    color = brand.positiveGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (cartPricing.upsellHints.isNotEmpty()) {
                    Surface(
                        color = brand.accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sale_promo_upsell_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            cartPricing.upsellHints.forEach { hint ->
                                Text(
                                    text = "Tip: ${hint.message}",
                                    color = brand.accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = brand.border)

                Text(
                    text = stringResource(R.string.sale_payment_method_label),
                    color = brand.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    enabledPaymentRules.forEach { rule ->
                        val isSelected = selectedPaymentRule?.id == rule.id
                        val pctBadge = if (rule.adjustmentType != com.example.data.model.PaymentAdjustmentType.NONE && rule.percent > 0.0) {
                            val sign = if (rule.adjustmentType == com.example.data.model.PaymentAdjustmentType.DISCOUNT) "−" else "+"
                            " ($sign${com.example.data.model.formatAdjustmentPercent(rule.percent)}%)"
                        } else ""
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedPaymentRuleId = rule.id
                                selectedPaymentMethod = rule.baseMethod
                                if (rule.baseMethod != SalePaymentMethod.VALE) {
                                    viewModel.clearValidatedGiftCard()
                                }
                            },
                            label = { Text("${rule.name}$pctBadge", fontSize = 12.sp, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sale_payment_method_${rule.id.lowercase()}")
                        )
                    }
                }
                if (paymentAdjustmentLine.isNotBlank()) {
                    Surface(
                        color = if (paymentAdjustment < 0.0) {
                            brand.positiveGreen.copy(alpha = 0.12f)
                        } else {
                            brand.accent.copy(alpha = 0.12f)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (paymentAdjustment < 0.0) brand.positiveGreen.copy(alpha = 0.45f) else brand.accent.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sale_payment_adjustment_banner")
                    ) {
                        Text(
                            text = paymentAdjustmentLine,
                            color = if (paymentAdjustment < 0.0) brand.positiveGreen else brand.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                if (selectedPaymentMethod == SalePaymentMethod.VALE) {
                    Surface(
                        color = brand.primary.copy(alpha = 0.07f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = giftCardInputText,
                                    onValueChange = {
                                        giftCardInputText = normalizeGiftCardCode(it)
                                        viewModel.clearValidatedGiftCard()
                                    },
                                    label = { Text(stringResource(R.string.gift_cards_code_label)) },
                                    placeholder = { Text("Ej: 9K4M2P7X8R") },
                                    leadingIcon = { Icon(Icons.Default.CardGiftcard, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    modifier = Modifier
                                        .weight(1f)
                                        .bringIntoViewOnFocus()
                                        .testTag("sale_gift_card_code_input")
                                )
                                Button(
                                    onClick = { viewModel.validateGiftCardForSale(giftCardInputText, totalAmount) },
                                    enabled = !isValidatingGiftCard && giftCardInputText.length == 10,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("sale_validate_gift_card_button")
                                ) {
                                    Text(if (isValidatingGiftCard) "..." else "Validar", maxLines = 1, softWrap = false)
                                }
                            }
                            when (val check = validatedGiftCardCheck) {
                                is GiftCardRedemptionCheck.Valid -> {
                                    val applied = minOf(check.card.balance, totalAmount)
                                    val rest = (check.card.balance - applied).coerceAtLeast(0.0)
                                    Text(
                                        text = "✓ Vale válido • Se aplican ${formatCurrency(applied)} • Saldo restante: ${formatCurrency(rest)}",
                                        color = brand.positiveGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.testTag("sale_gift_card_valid_text")
                                    )
                                }
                                is GiftCardRedemptionCheck.Invalid -> {
                                    Text(
                                        text = check.reason,
                                        color = brand.errorRed,
                                        fontSize = 12.sp,
                                        modifier = Modifier.testTag("sale_gift_card_error_text")
                                    )
                                }
                                null -> {
                                    Text(
                                        text = stringResource(R.string.gift_cards_online_required_hint),
                                        color = brand.textMuted,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showQuickPayDialog = true },
                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sale_show_quick_pay_button")
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.quick_pay_show_button),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = stringResource(R.string.sale_payment_status_label),
                    color = brand.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SalePaymentStatus.entries.forEach { status ->
                        FilterChip(
                            selected = selectedPaymentStatus == status,
                            onClick = { selectedPaymentStatus = status },
                            label = {
                                Text(
                                    text = if (status == SalePaymentStatus.PARCIAL) "Seña / Parcial" else status.label,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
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
                    OutlinedButton(
                        onClick = launchQuickPhoneContact,
                        border = BorderStroke(1.dp, brand.border),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sale_pick_contact_button")
                    ) {
                        Icon(Icons.Default.Contacts, contentDescription = null, tint = brand.secondaryContent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Contactos",
                            color = brand.secondaryContent,
                            fontWeight = FontWeight.SemiBold,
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val breakdownParts = buildList {
                            if (cartPricing.promoDiscountTotal > 0.01) {
                                add("Promos −${formatCurrency(cartPricing.promoDiscountTotal)}")
                            }
                            if (appliedDiscountAmount > 0.01) {
                                add("Cód. −${formatCurrency(appliedDiscountAmount)}")
                            }
                        }
                        Text(
                            text = if (breakdownParts.isNotEmpty()) {
                                "Antes ${formatCurrency(cartSubtotal)} • ${breakdownParts.joinToString(" • ")}"
                            } else {
                                "Total ($cartTotalUnits u.)"
                            },
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = formatCurrency(totalAmount),
                            color = brand.accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            modifier = Modifier.testTag("sale_checkout_total_text")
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
                    onClick = { performConfirmSale() },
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

    if (isExpandedCounterMode) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(brand.background)
                .imePadding()
                .testTag("sale_counter_mode_row")
        ) {
            productListContent(
                Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
            )
            VerticalDivider(color = brand.border)
            Surface(
                color = brand.surface,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("sale_counter_mode_pane")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sale_counter_mode_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    checkoutFormContent(Modifier.weight(1f))
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(brand.background)
                .imePadding()
        ) {
            productListContent(Modifier.weight(1f))

            if (cartLines.isNotEmpty()) {
                Surface(
                    color = brand.surface,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .testTag("sale_bottom_checkout_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val bottomInfo = buildString {
                                append("$cartTotalUnits u.")
                                if (cartPricing.promoDiscountTotal > 0.01) {
                                    append(" • Promo −${formatCurrency(cartPricing.promoDiscountTotal)}")
                                } else if (cartPricing.upsellHints.isNotEmpty()) {
                                    append(" • ${cartPricing.upsellHints.first().message}")
                                }
                            }
                            Text(
                                text = bottomInfo,
                                color = if (cartPricing.promoDiscountTotal > 0.01) brand.positiveGreen else brand.textSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = if (cartPricing.promoDiscountTotal > 0.01) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatCurrency(totalAmount),
                                color = brand.accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = { showCheckoutSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("sale_review_checkout_button")
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.sale_review_checkout_cta),
                                color = brand.onAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }

    if (!isExpandedCounterMode && showCheckoutSheet && cartLines.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCheckoutSheet = false },
            sheetState = sheetState,
            containerColor = brand.surface,
            modifier = Modifier.testTag("sale_checkout_sheet")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                checkoutFormContent(Modifier.fillMaxWidth())
            }
        }
    }

    val targetQtyProd = qtyDialogProduct
    if (targetQtyProd != null) {
        val maxStock = targetQtyProd.stock.coerceAtLeast(0)
        var exactQtyText by rememberSaveable(targetQtyProd.id) {
            mutableStateOf((cartQtyMap[targetQtyProd.id] ?: 1).coerceIn(0, maxStock).toString())
        }
        val parsed = exactQtyText.toIntOrNull()
        val isValid = parsed != null && parsed in 0..maxStock
        KazitaFormDialog(
            onDismissRequest = { qtyDialogProduct = null },
            title = {
                Text(
                    text = stringResource(R.string.sale_qty_dialog_title, targetQtyProd.name),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    fontSize = 17.sp
                )
            },
            buttons = {
                TextButton(onClick = { qtyDialogProduct = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = {
                        if (parsed != null) {
                            setCartQty(targetQtyProd.id, parsed.coerceIn(0, maxStock))
                            qtyDialogProduct = null
                        }
                    },
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_sale_qty_button")
                ) {
                    Text("Aplicar", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }
        ) {
            Text(
                text = stringResource(R.string.sale_qty_dialog_max, maxStock),
                color = brand.textSecondary,
                fontSize = 12.5.sp
            )
            OutlinedTextField(
                value = exactQtyText,
                onValueChange = { exactQtyText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Cantidad (0 para quitar)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                singleLine = true,
                isError = exactQtyText.isNotBlank() && !isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
                    .testTag("sale_qty_dialog_input")
            )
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
            kazitaBrandHidden = store?.kazitaBrandHidden == true,
            paymentInfo = paymentInfo,
            bankInfoVisibility = paymentMethodsSettings.receiptBankInfoVisibility,
            onDismiss = { receiptDialogSale = null }
        )
    }

    val wlProd = waitlistTargetProduct
    if (wlProd != null) {
        AddToWaitlistDialog(
            products = products,
            clients = clients,
            preselectedProduct = wlProd,
            onDismiss = { waitlistTargetProduct = null },
            onConfirm = { prodId, prodName, custName, custPhone, qty, cliId, note ->
                if (viewModel.addWaitlistEntry(prodId, prodName, custName, custPhone, qty, cliId, note)) {
                    waitlistTargetProduct = null
                }
            }
        )
    }

    val varTarget = variantSelectorProduct
    if (varTarget != null) {
        val loadedVariants = variantsByProductId[varTarget.id].orEmpty()
        VariantSaleSelectorSheet(
            product = varTarget,
            variants = loadedVariants,
            isLoading = varTarget.id in variantsLoadingIds,
            onDismiss = { variantSelectorProduct = null },
            onAddLines = { addedLines ->
                val next = cartQtyMap.toMutableMap()
                addedLines.forEach { line ->
                    val key = line.cartKey
                    val prev = next[key] ?: 0
                    val cap = if (line.availableStock > 0) line.availableStock else (prev + line.quantity)
                    next[key] = (prev + line.quantity).coerceAtMost(cap)
                }
                cartQtyEncoded = encodeCartQtyMap(next)
                variantSelectorProduct = null
            }
        )
    }

    if (showQuickPayDialog) {
        val quickPayRule = enabledPaymentRules.firstOrNull {
            it.id == "TRANSFERENCIA" || it.baseMethod == SalePaymentMethod.TRANSFERENCIA
        }
        val quickPayAdj = com.example.data.model.computePaymentAdjustment(
            subtotalAfterPromos = subtotalBeforeMethod,
            rule = quickPayRule,
            hasPromosOrCodeApplied = hasPromosOrCodeApplied
        )
        val quickPayTotal = (subtotalBeforeMethod + quickPayAdj).coerceAtLeast(0.0)
        QuickPayFullscreenDialog(
            paymentInfo = paymentInfo,
            storeName = store?.name.orEmpty(),
            amount = quickPayTotal,
            referenceLabel = "Venta (${cartTotalUnits} u.)",
            clientPhone = selectedClient?.contact.orEmpty(),
            onDismiss = { showQuickPayDialog = false },
            onMarkPaid = {
                selectedPaymentMethod = SalePaymentMethod.TRANSFERENCIA
                selectedPaymentRuleId = quickPayRule?.id ?: "TRANSFERENCIA"
                viewModel.clearValidatedGiftCard()
                showQuickPayDialog = false
            }
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "POS Card Dark 600dp", showBackground = true, widthDp = 600)
@Composable
private fun NewSaleSummaryBarPreview() {
    com.example.ui.theme.KazitaTheme(themeMode = com.example.ui.theme.ThemeMode.DARK) {
        Surface(
            color = LocalKazitaBrand.current.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("3 unidades", color = LocalKazitaBrand.current.textMuted, fontSize = 12.sp)
                    Text("$42.500", color = LocalKazitaBrand.current.accent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = LocalKazitaBrand.current.accent)
                ) {
                    Text("Revisar y cobrar", color = LocalKazitaBrand.current.onAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

