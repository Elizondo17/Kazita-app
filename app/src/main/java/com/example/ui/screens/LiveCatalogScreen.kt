package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.focus.FocusDirection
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CartLineItem
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.StoreMember
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.hasValidWhatsappNumber
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.ProductColorChipsRow
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openWhatsAppChat
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.components.sharePlainText
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveCatalogScreen(
    viewModel: KazitaViewModel,
    onOpenSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()
    val isBlocked by viewModel.isActiveStoreBlocked.collectAsState()
    val publishedSnapshot by viewModel.publishedCatalogSnapshot.collectAsState()
    val isPublishingCatalog by viewModel.isPublishingCatalog.collectAsState()
    val isGeneratingCatalogPdf by viewModel.isGeneratingCatalogPdf.collectAsState()

    val currentStore = store
    if (isBlocked || currentStore == null) return

    LaunchedEffect(currentStore.id) {
        viewModel.refreshPublishedCatalogSnapshot()
    }

    val isSellerRole = session?.role == KazitaRole.SELLER
    val isManagerRole = session?.role?.isStoreManager == true
    var chosenSeller by remember(activeSeller, members, isSellerRole) {
        mutableStateOf(activeSeller ?: members.firstOrNull())
    }
    val selectedSeller = if (isSellerRole) activeSeller else chosenSeller
    val sellerHasWhatsapp = selectedSeller != null && hasValidWhatsappNumber(selectedSeller.whatsappPhone)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Todos") }
    var buyerName by rememberSaveable { mutableStateOf("") }
    var buyerNotes by rememberSaveable { mutableStateOf("") }
    val cartQty = remember { mutableStateMapOf<String, Int>() }
    var preOrderProduct by remember { mutableStateOf<KazitaProduct?>(null) }

    val activePublishedSnapshot = publishedSnapshot?.takeIf { it.storeId == currentStore.id }
    val displayItems: List<PublicCatalogSnapshotItem> = remember(activePublishedSnapshot, products) {
        if (activePublishedSnapshot != null) {
            activePublishedSnapshot.items.filter { it.visible }
        } else {
            products
                .filter { it.active && it.visible }
                .sortedBy { it.name.lowercase() }
                .map { prod ->
                    val resolved = prod.resolveEffectivePrice()
                    PublicCatalogSnapshotItem(
                        id = prod.id,
                        name = prod.name,
                        category = prod.category.ifBlank { "General" },
                        photoUrl = prod.photoUrl,
                        salePrice = resolved.effectivePrice,
                        stock = prod.stock.coerceAtLeast(0),
                        availabilityStatus = prod.publicAvailabilityStatusCode(),
                        visible = true,
                        allowPreOrderWithoutStock = prod.allowPreOrderWithoutStock,
                        originalPrice = if (resolved.hasActiveOffer) resolved.basePrice else 0.0,
                        offerLabel = if (resolved.hasActiveOffer) resolved.activeLabel else "",
                        offerEndsAtMs = if (resolved.hasActiveOffer) resolved.endsAtMs else 0L
                    )
                }
        }
    }

    val categories = remember(displayItems) {
        listOf("Todos") + displayItems
            .map { it.category.trim().ifBlank { "General" } }
            .distinct()
            .sortedBy { it.lowercase() }
    }

    val filteredItems = remember(displayItems, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        displayItems.filter { item ->
            val cat = item.category.trim().ifBlank { "General" }
            val matchesCat = selectedCategory == "Todos" || cat.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = q.isBlank() ||
                item.name.lowercase().contains(q) ||
                cat.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    val cartLines = remember(displayItems, products, cartQty.toMap()) {
        cartQty.entries.mapNotNull { (id, q) ->
            val snapItem = displayItems.firstOrNull { it.id == id } ?: return@mapNotNull null
            if (q <= 0 || snapItem.stock <= 0) return@mapNotNull null
            val resolvedPrice = snapItem.resolveCatalogEffectivePrice()
            val liveProd = products.firstOrNull { it.id == id } ?: KazitaProduct(
                id = snapItem.id,
                storeId = currentStore.id,
                name = snapItem.name,
                category = snapItem.category,
                photoUrl = snapItem.photoUrl,
                stock = snapItem.stock,
                salePrice = resolvedPrice.effectivePrice,
                inStock = snapItem.stock > 0
            )
            CartLineItem(liveProd, q.coerceAtMost(snapItem.stock.coerceAtLeast(0)))
        }
    }
    val cartTotal = cartLines.sumOf { it.subtotal }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = if (cartLines.isEmpty() || selectedSeller == null) {
                    rememberImeSafeListBottomPadding(extraBottom = 88.dp)
                } else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StoreLogoAvatar(
                                logoPresetId = currentStore.logoPresetId,
                                customLogoUri = currentStore.customLogoUri,
                                primaryColor = brand.primary,
                                accentColor = brand.accent,
                                size = 42.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Catálogo • ${currentStore.name}",
                                    color = brand.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = if (activePublishedSnapshot != null && activePublishedSnapshot.updatedAtMs > 0L) {
                                        "Actualizado: ${formatDateTimeShort(activePublishedSnapshot.updatedAtMs)}"
                                    } else {
                                        "Sin publicar aún • Vista previa de productos visibles"
                                    },
                                    color = brand.onPrimary.copy(alpha = 0.9f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.testTag("catalog_updated_at_label")
                                )
                                Text(
                                    text = "Instantánea pública económica (sin tiempo real). Los pedidos llegan por WhatsApp.",
                                    color = brand.onPrimary.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                            }
                            IconButton(
                                onClick = { viewModel.refreshPublishedCatalogSnapshot() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Recargar catálogo publicado",
                                    tint = brand.onPrimary
                                )
                            }
                        }

                        if (isManagerRole) {
                            Button(
                                onClick = { viewModel.publishCatalogSnapshotOnly() },
                                enabled = !isPublishingCatalog,
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("publish_catalog_button")
                            ) {
                                if (isPublishingCatalog) {
                                    CircularProgressIndicator(
                                        color = brand.onAccent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Actualizando catálogo...", color = brand.onAccent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Actualizar catálogo", color = brand.onAccent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        val publicCatalogUrl = viewModel.buildPublicCatalogUrl(currentStore, selectedSeller)
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selectedSeller != null) {
                                    Text(
                                        text = stringResource(
                                            R.string.catalog_attendant_label,
                                            extractAttendantFirstName(selectedSeller.name)
                                        ),
                                        color = brand.onPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                                Text(
                                    text = publicCatalogUrl,
                                    color = brand.onPrimary.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                                if (selectedSeller != null && !sellerHasWhatsapp) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Sin WhatsApp propio: se usará el del dueño en la web o el menú compartir.",
                                            color = brand.onPrimary.copy(alpha = 0.85f),
                                            fontSize = 11.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = onOpenSettings) {
                                            Text("Agregar", color = brand.onPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        val shareMsg = viewModel.buildCatalogShareText(currentStore, selectedSeller)
                                        sharePlainText(context, shareMsg, "Compartir enlace del catálogo")
                                        viewModel.markCatalogSharedAction()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.surface.copy(alpha = 0.22f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("share_catalog_native_button")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Compartir enlace",
                                        color = brand.onPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.shareCatalogAsPdf(context, selectedSeller) },
                                        enabled = !isGeneratingCatalogPdf,
                                        border = BorderStroke(1.dp, brand.onPrimary.copy(alpha = 0.85f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("share_catalog_pdf_button")
                                    ) {
                                        if (isGeneratingCatalogPdf) {
                                            CircularProgressIndicator(
                                                color = brand.onPrimary,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Compartir PDF", color = brand.onPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    }
                                    if (selectedSeller != null) {
                                        OutlinedButton(
                                            onClick = {
                                                val shareMsg = viewModel.buildCatalogShareWhatsappMessage(selectedSeller, products)
                                                if (shareMsg.isNotBlank()) {
                                                    val waTarget = if (selectedSeller.showContactInCatalog) selectedSeller.whatsappPhone else ""
                                                    openWhatsAppChat(context, waTarget, shareMsg)
                                                    viewModel.markCatalogSharedAction()
                                                }
                                            },
                                            border = BorderStroke(1.dp, brand.onPrimary.copy(alpha = 0.85f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("share_catalog_whatsapp_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (sellerHasWhatsapp && selectedSeller.showContactInCatalog) "WhatsApp" else "Enviar",
                                                color = brand.onPrimary,
                                                fontSize = 11.5.sp,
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
                }
            }

            if (!isSellerRole && members.size > 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Enlace personalizado para vendedor:",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            members.forEach { m ->
                                val isSel = m.id == selectedSeller?.id
                                FilterChip(
                                    selected = isSel,
                                    onClick = { chosenSeller = m },
                                    label = {
                                        Text(
                                            text = "${extractAttendantFirstName(m.name)} (${m.effectiveSellerCode()})",
                                            fontSize = 11.5.sp,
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        label = { Text("Buscar producto o categoría") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("catalog_search_input")
                    )
                    if (categories.size > 1) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory.equals(cat, ignoreCase = true),
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontSize = 12.sp, maxLines = 1, softWrap = false) },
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

            if (filteredItems.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (displayItems.isEmpty()) {
                                    "Sin productos visibles."
                                } else {
                                    "No encontramos productos con ese filtro."
                                },
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (isManagerRole && activePublishedSnapshot == null) {
                                    "Pulsa 'Actualizar catálogo' para publicar la primera instantánea."
                                } else if (displayItems.isEmpty()) {
                                    "Activa la visibilidad de al menos un producto en Stock y vuelve a actualizar el catálogo."
                                } else {
                                    "Prueba con otra búsqueda o categoría."
                                },
                                color = brand.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    val qty = cartQty[item.id] ?: 0
                    val liveProd = products.firstOrNull { it.id == item.id }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, if (qty > 0) brand.accent else brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductThumbnailBox(
                                photoUrl = item.photoUrl,
                                productName = item.name,
                                category = item.category,
                                size = 56.dp,
                                dimmed = item.isOutOfStock
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = item.name,
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = item.category.ifBlank { "General" },
                                    color = brand.textMuted,
                                    fontSize = 11.5.sp
                                )
                                val priceInfo = item.resolveCatalogEffectivePrice()
                                if (priceInfo.hasActiveOffer) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = formatCurrency(priceInfo.basePrice),
                                            color = brand.textMuted,
                                            fontSize = 12.sp,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                        Surface(
                                            color = brand.accent.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "-${priceInfo.discountPercent}%",
                                                color = brand.accent,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.5.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = formatCurrency(priceInfo.effectivePrice),
                                    color = brand.accent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                                val canPreOrderItem = item.allowPreOrderWithoutStock ||
                                    item.availabilityStatus == "POR_ENCARGO" ||
                                    (liveProd?.allowPreOrderWithoutStock == true)
                                StockBadgeChip(
                                    stock = item.stock,
                                    minStock = if (item.isLowStock) item.stock else 0,
                                    isOutOfStock = item.isOutOfStock,
                                    allowPreOrderWithoutStock = canPreOrderItem
                                )
                                if (liveProd != null && liveProd.detectedColors.isNotEmpty()) {
                                    ProductColorChipsRow(colors = liveProd.detectedColors)
                                }
                            }

                            if (item.isOutOfStock) {
                                val canPreOrder = item.availabilityStatus == "POR_ENCARGO" ||
                                    (liveProd?.allowPreOrderWithoutStock == true)
                                if (canPreOrder && liveProd != null) {
                                    Button(
                                        onClick = { preOrderProduct = liveProd },
                                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("catalog_preorder_button_${item.id}")
                                    ) {
                                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Encargar (c/ seña)", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                    }
                                } else {
                                    Surface(
                                        color = if (canPreOrder) StockAmber.copy(alpha = 0.14f) else brand.errorRed.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("catalog_outofstock_disabled_${item.id}")
                                    ) {
                                        Text(
                                            text = if (canPreOrder) "Por encargo" else "Sin encargo",
                                            color = if (canPreOrder) StockAmber else brand.errorRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            } else {
                                val maxQty = item.stock.coerceAtLeast(0)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (qty > 0) {
                                                if (qty == 1) cartQty.remove(item.id) else cartQty[item.id] = qty - 1
                                            }
                                        },
                                        enabled = qty > 0,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Quitar", tint = brand.secondaryContent)
                                    }
                                    Text(
                                        text = qty.toString(),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    IconButton(
                                        onClick = { if (qty < maxQty) cartQty[item.id] = qty + 1 },
                                        enabled = qty < maxQty,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("catalog_add_${item.id}")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Agregar", tint = brand.accent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (cartLines.isNotEmpty() && selectedSeller != null) {
            Surface(
                color = brand.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Resumen del pedido (${cartLines.sumOf { it.quantity }} u. • ${formatCurrency(cartTotal)})",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = buyerName,
                        onValueChange = { buyerName = it },
                        label = { Text("Tu nombre (para el pedido)") },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("catalog_buyer_name_input")
                    )
                    OutlinedTextField(
                        value = buyerNotes,
                        onValueChange = { buyerNotes = it },
                        label = { Text("Notas de entrega o pago (opcional)") },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("catalog_buyer_notes_input")
                    )
                    Button(
                        onClick = {
                            val msg = viewModel.buildCatalogWhatsappOrderMessage(
                                cartLines = cartLines,
                                seller = selectedSeller,
                                customerName = buyerName,
                                customerNotes = buyerNotes
                            )
                            if (msg.isNotBlank()) {
                                openWhatsAppChat(context, selectedSeller.whatsappPhone, msg)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("send_catalog_order_whatsapp_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (sellerHasWhatsapp) {
                                "Compartir por WhatsApp con ${extractAttendantFirstName(selectedSeller.name)} (${formatCurrency(cartTotal)})"
                            } else {
                                "Compartir Pedido (${formatCurrency(cartTotal)})"
                            },
                            color = Color.White,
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

    val targetPoProd = preOrderProduct
    val sellerForPo = selectedSeller
    if (targetPoProd != null && sellerForPo != null) {
        PreOrderRequestDialog(
            product = targetPoProd,
            seller = sellerForPo,
            onDismiss = { preOrderProduct = null },
            onConfirm = { qty, customerName, customerPhone, deposit, notes ->
                val created = viewModel.createPreOrderFromOutOfStock(
                    product = targetPoProd,
                    quantity = qty,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    depositAmount = deposit,
                    seller = sellerForPo,
                    notes = notes
                )
                if (created != null) {
                    preOrderProduct = null
                    val msg = viewModel.buildPreOrderWhatsappMessage(created, sellerForPo)
                    if (msg.isNotBlank()) {
                        openWhatsAppChat(context, sellerForPo.whatsappPhone, msg)
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreOrderRequestDialog(
    product: KazitaProduct,
    seller: StoreMember,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, Double, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var qtyText by rememberSaveable(product.id) { mutableStateOf("1") }
    var customerName by rememberSaveable(product.id) { mutableStateOf("") }
    var customerPhone by rememberSaveable(product.id) { mutableStateOf("") }
    val defaultDeposit = remember(product.salePrice) {
        (product.salePrice * 0.3).toInt().coerceAtLeast(1).toString()
    }
    var depositText by rememberSaveable(product.id) { mutableStateOf(defaultDeposit) }
    var notes by rememberSaveable(product.id) { mutableStateOf("") }

    val qty = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val totalEstimated = product.salePrice * qty
    val depositVal = depositText.toDoubleOrNull() ?: 0.0
    val isFormValid = customerName.trim().length >= 2 &&
        hasValidWhatsappNumber(customerPhone) &&
        depositVal > 0.0

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Pedir por Encargo", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = brand.textPrimary)
                Text(
                    text = "${product.name} • ${formatCurrency(product.salePrice)} c/u",
                    color = brand.accent,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    onConfirm(qty, customerName, customerPhone, depositVal, notes)
                },
                enabled = isFormValid,
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_preorder_whatsapp_button")
            ) {
                Text("Registrar y Enviar WA", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    ) {
        Surface(
            color = StockAmber.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("preorder_deposit_required_notice")
        ) {
            Text(
                text = "⚠️ Todo encargo requiere previa seña para confirmarse. El aviso llega al WhatsApp de ${sanitizeMemberDisplayName(seller.name, seller.email)}.",
                color = brand.textPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(10.dp)
            )
        }
        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("Nombre del cliente") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
        OutlinedTextField(
            value = customerPhone,
            onValueChange = { customerPhone = it },
            label = { Text("WhatsApp del cliente") },
            placeholder = { Text("+5491155551234") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Cant.") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Right) }
                ),
                singleLine = true,
                modifier = Modifier
                    .weight(0.38f)
                    .bringIntoViewOnFocus()
            )
            OutlinedTextField(
                value = depositText,
                onValueChange = { depositText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Seña obligatoria ($)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                singleLine = true,
                modifier = Modifier
                    .weight(0.62f)
                    .bringIntoViewOnFocus()
                    .testTag("preorder_deposit_input")
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterChip(
                selected = false,
                onClick = { depositText = (totalEstimated * 0.3).toInt().coerceAtLeast(1).toString() },
                label = { Text("30% (${formatCurrency(totalEstimated * 0.3)})", fontSize = 11.sp, maxLines = 1, softWrap = false) }
            )
            FilterChip(
                selected = false,
                onClick = { depositText = (totalEstimated * 0.5).toInt().coerceAtLeast(1).toString() },
                label = { Text("50% (${formatCurrency(totalEstimated * 0.5)})", fontSize = 11.sp, maxLines = 1, softWrap = false) }
            )
        }
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notas (color, talle, plazo)") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
    }
}
