package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KazitaRole
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.countUnpublishedCatalogChanges
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCatalogAgeLabel
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.hasValidWhatsappNumber
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.components.openWhatsAppChat
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.components.sharePlainText
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveCatalogScreen(
    viewModel: KazitaViewModel,
    onOpenSettings: () -> Unit = {},
    onNavigateSocialPost: () -> Unit = {}
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val warningColor = brand.warningAmber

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

    var isPublishedProductsExpanded by rememberSaveable { mutableStateOf(false) }

    val activePublishedSnapshot = publishedSnapshot?.takeIf { it.storeId == currentStore.id }
    val unpublishedChangesCount = remember(products, activePublishedSnapshot) {
        countUnpublishedCatalogChanges(products, activePublishedSnapshot)
    }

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

    val publicCatalogUrl = viewModel.buildPublicCatalogUrl(currentStore, selectedSeller)
    val bottomPadding = rememberImeSafeListBottomPadding(extraBottom = 88.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 780.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        // Catalog Status & Update Card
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
                            size = 44.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Catálogo • ${currentStore.name}",
                                color = brand.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatCatalogAgeLabel(activePublishedSnapshot?.updatedAtMs ?: 0L),
                                color = brand.onPrimary.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("catalog_updated_at_label")
                            )
                        }
                        IconButton(
                            onClick = { viewModel.refreshPublishedCatalogSnapshot() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Recargar estado del catálogo",
                                tint = brand.onPrimary
                            )
                        }
                    }

                    // Sync status pill (unpublished changes vs up-to-date)
                    val isPendingChanges = unpublishedChangesCount > 0
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(if (isPendingChanges) "catalog_pending_changes_badge" else "catalog_up_to_date_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isPendingChanges) Icons.Default.WarningAmber else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isPendingChanges) Color(0xFFFDE68A) else Color(0xFFA7F3D0),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isPendingChanges) {
                                    stringResource(R.string.catalog_pending_changes_badge, unpublishedChangesCount)
                                } else {
                                    stringResource(R.string.catalog_up_to_date_badge)
                                },
                                color = brand.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.catalog_update_helper,
                            formatDateTimeShort(activePublishedSnapshot?.updatedAtMs ?: 0L)
                        ),
                        color = brand.onPrimary.copy(alpha = 0.85f),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )

                    if (isManagerRole) {
                        Button(
                            onClick = { viewModel.publishCatalogSnapshotOnly() },
                            enabled = !isPublishingCatalog,
                            colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                            shape = RoundedCornerShape(12.dp),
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
                                Text("Actualizando catálogo...", color = brand.onAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.catalog_update_button),
                                    color = brand.onAccent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sharing Hub Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedSeller != null) {
                        Text(
                            text = stringResource(
                                R.string.catalog_attendant_label,
                                extractAttendantFirstName(selectedSeller.name)
                            ),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                    Surface(
                        color = brand.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = publicCatalogUrl,
                            color = brand.textSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }

                    if (selectedSeller != null && !sellerHasWhatsapp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sin WhatsApp propio: se usará el del dueño cuando te escriban.",
                                color = warningColor,
                                fontSize = 11.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Agregar", color = brand.primaryContent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (!isSellerRole && members.size > 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Enlace personalizado para vendedor:",
                                color = brand.textSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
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

                    // 1) Enviar por WhatsApp
                    if (selectedSeller != null) {
                        Button(
                            onClick = {
                                val shareMsg = viewModel.buildCatalogShareWhatsappMessage(selectedSeller, products)
                                if (shareMsg.isNotBlank()) {
                                    val waTarget = if (selectedSeller.showContactInCatalog) selectedSeller.whatsappPhone else ""
                                    openWhatsAppChat(context, waTarget, shareMsg)
                                    viewModel.markCatalogSharedAction()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("share_catalog_whatsapp_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Enviar por WhatsApp",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // 2) Compartir enlace, 3) Compartir PDF, 4) Crear publicación, 5) Ver como cliente
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val shareMsg = viewModel.buildCatalogShareText(currentStore, selectedSeller)
                                sharePlainText(context, shareMsg, "Compartir enlace del catálogo")
                                viewModel.markCatalogSharedAction()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("share_catalog_native_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Compartir enlace", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = { viewModel.shareCatalogAsPdf(context, selectedSeller) },
                            enabled = !isGeneratingCatalogPdf,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("share_catalog_pdf_button")
                        ) {
                            if (isGeneratingCatalogPdf) {
                                CircularProgressIndicator(color = brand.primaryContent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(17.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Compartir PDF", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = onNavigateSocialPost,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("catalog_create_social_post_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.accent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.quick_action_social_post),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        OutlinedButton(
                            onClick = { openSafeExternalUrl(context, publicCatalogUrl) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("catalog_view_as_client_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = brand.secondaryContent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.catalog_view_as_client_button),
                                color = brand.textPrimary,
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

        // Collapsible Published Products Preview (collapsed by default, no +/- order counters)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable { isPublishedProductsExpanded = !isPublishedProductsExpanded }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("catalog_published_products_toggle"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.catalog_published_products_toggle, displayItems.size),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = if (isPublishedProductsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = brand.primaryContent
                        )
                    }

                    if (isPublishedProductsExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (displayItems.isEmpty()) {
                                Text(
                                    text = "Todavía no hay productos visibles en el catálogo.",
                                    color = brand.textMuted,
                                    fontSize = 12.5.sp
                                )
                            } else {
                                displayItems.forEach { item ->
                                    val priceInfo = item.resolveCatalogEffectivePrice()
                                    val canPreOrderItem = item.allowPreOrderWithoutStock || item.availabilityStatus == "POR_ENCARGO"
                                    Surface(
                                        color = brand.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, brand.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            ProductThumbnailBox(
                                                photoUrl = item.photoUrl,
                                                productName = item.name,
                                                category = item.category,
                                                size = 44.dp,
                                                dimmed = item.isOutOfStock
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = item.name,
                                                    color = brand.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (priceInfo.hasActiveOffer) {
                                                        Text(
                                                            text = formatCurrency(priceInfo.basePrice),
                                                            color = brand.textMuted,
                                                            fontSize = 11.sp,
                                                            textDecoration = TextDecoration.LineThrough
                                                        )
                                                    }
                                                    Text(
                                                        text = formatCurrency(priceInfo.effectivePrice),
                                                        color = brand.accent,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            }
                                            StockBadgeChip(
                                                stock = item.stock,
                                                minStock = if (item.isLowStock) item.stock else 0,
                                                isOutOfStock = item.isOutOfStock,
                                                allowPreOrderWithoutStock = canPreOrderItem
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onNavigateSocialPost,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("catalog_pick_for_post_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.accent, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.catalog_pick_for_post_button),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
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

@androidx.compose.ui.tooling.preview.Preview(name = "Catalog Preview 360dp", showBackground = true, widthDp = 360)
@Composable
private fun LiveCatalogCardPreview() {
    com.example.ui.theme.KazitaTheme(themeMode = com.example.ui.theme.ThemeMode.LIGHT) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LocalKazitaBrand.current.surface),
            border = BorderStroke(1.dp, LocalKazitaBrand.current.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StoreLogoAvatar(
                    logoPresetId = "boutique_bag",
                    customLogoUri = "",
                    primaryColor = LocalKazitaBrand.current.primary,
                    accentColor = LocalKazitaBrand.current.accent,
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Moda Sur", fontWeight = FontWeight.Bold, color = LocalKazitaBrand.current.textPrimary)
                    Text("Actualizado hace 5 min", fontSize = 12.sp, color = LocalKazitaBrand.current.textMuted)
                }
                StockBadgeChip(stock = 6, minStock = 2, isOutOfStock = false)
            }
        }
    }
}

