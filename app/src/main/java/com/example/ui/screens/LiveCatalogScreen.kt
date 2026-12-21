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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.tooling.preview.Preview
import com.example.data.model.POSTER_HEADLINE_ALT
import com.example.data.model.POSTER_HEADLINE_DEFAULT
import com.example.data.model.QrPosterFormat
import com.example.data.model.QrPosterOrientation
import com.example.data.model.QrPosterStyle
import com.example.data.model.QrPosterTarget
import com.example.data.model.StoreQrPosterSettings
import com.example.data.model.StoreSummary
import com.example.data.model.buildPermanentCatalogQrUrl
import com.example.data.model.buildWhatsappChatQrUrl
import com.example.data.model.computeQrPosterLayout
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
import com.example.ui.theme.KazitaTheme
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.CatalogPhotoPlanner
import com.example.util.CatalogQrPosterGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveCatalogScreen(
    viewModel: KazitaViewModel,
    onOpenSettings: () -> Unit = {},
    onNavigateSocialPost: () -> Unit = {},
    onOpenQrPoster: () -> Unit = {},
    onOpenStoreCard: () -> Unit = {},
    onOpenBranding: () -> Unit = {}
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
    val unpublishedPhotosCount = remember(products, activePublishedSnapshot) {
        CatalogPhotoPlanner.countUnpublishedCatalogPhotos(products, activePublishedSnapshot)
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

                    if (unpublishedPhotosCount > 0) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("catalog_unpublished_photos_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.catalog_unpublished_photos_count, unpublishedPhotosCount),
                                    color = brand.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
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
                            onClick = onOpenQrPoster,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_qr_poster_button")
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.qr_poster_open_cta),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenStoreCard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_store_card_button")
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.store_card_open_cta),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenBranding,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_branding_button")
                        ) {
                            Text(
                                text = stringResource(R.string.branding_open_from_other),
                                color = brand.primaryContent,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreQrPosterScreen(
    viewModel: KazitaViewModel
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val scope = rememberCoroutineScope()

    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val persistedSettings by viewModel.activeStorePosterSettings.collectAsState()
    val isBlocked by viewModel.isActiveStoreBlocked.collectAsState()

    val currentStore = store
    if (isBlocked || currentStore == null) return

    val isManager = session?.role?.isStoreManager == true

    LaunchedEffect(currentStore.id, session?.isCloudAuthenticated) {
        if (session?.isCloudAuthenticated != true) {
            viewModel.refreshLocalPosterSettingsForActiveStore()
        }
    }

    val initialSettings = remember(persistedSettings, currentStore.id) {
        persistedSettings.sanitized(currentStore.id)
    }

    var headline by remember(currentStore.id, initialSettings.headline, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.headline)
    }
    var selectedTarget by remember(currentStore.id, initialSettings.targetRaw, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.target)
    }
    var selectedFormat by remember(currentStore.id, initialSettings.formatRaw, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.format)
    }
    var selectedOrientation by remember(currentStore.id, initialSettings.orientationRaw, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.orientation)
    }
    var selectedStyle by remember(currentStore.id, initialSettings.styleRaw, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.style)
    }
    var showWhatsapp by remember(currentStore.id, initialSettings.showWhatsapp, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.showWhatsapp)
    }
    var whatsappPhone by remember(currentStore.id, initialSettings.whatsappPhone, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.whatsappPhone)
    }
    var showWhatsappQr by remember(currentStore.id, initialSettings.showWhatsappQr, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.showWhatsappQr)
    }
    var customNote by remember(currentStore.id, initialSettings.customNote, initialSettings.updatedAtMs) {
        mutableStateOf(initialSettings.customNote)
    }
    val permanentUrl = remember(currentStore.id, currentStore.storeCode, currentStore.name, selectedTarget) {
        viewModel.buildPermanentQrUrlForTarget(currentStore, selectedTarget)
    }

    var logoBitmap by remember(currentStore.customLogoUri) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(currentStore.customLogoUri) {
        logoBitmap = withContext(Dispatchers.IO) {
            CatalogQrPosterGenerator.loadStoreLogoSafely(context, currentStore.customLogoUri, 512)
        }
    }

    var isBusy by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    val draftSettings = remember(
        currentStore.id,
        headline,
        selectedTarget,
        selectedFormat,
        selectedOrientation,
        selectedStyle,
        showWhatsapp,
        whatsappPhone,
        showWhatsappQr,
        customNote
    ) {
        StoreQrPosterSettings(
            storeId = currentStore.id,
            headline = headline,
            formatRaw = selectedFormat.name,
            orientationRaw = selectedOrientation.name,
            styleRaw = selectedStyle.name,
            showWhatsapp = showWhatsapp,
            whatsappPhone = whatsappPhone,
            customNote = customNote,
            showWhatsappQr = showWhatsappQr,
            targetRaw = selectedTarget.name
        ).sanitized(currentStore.id)
    }

    val waUrl = remember(draftSettings.whatsappPhone) { buildWhatsappChatQrUrl(draftSettings.whatsappPhone) }
    val layoutMetrics = remember(draftSettings.format, draftSettings.orientation, draftSettings.showWhatsappQr, waUrl) {
        computeQrPosterLayout(
            format = draftSettings.format,
            orientation = draftSettings.orientation,
            hasWhatsappQr = draftSettings.showWhatsappQr && waUrl.isNotBlank()
        )
    }

    val bottomPadding = rememberImeSafeListBottomPadding(extraBottom = 96.dp)
    val madeWithKazitaText = stringResource(R.string.made_with_kazita_stamp)
    val waCaptionText = stringResource(R.string.qr_poster_whatsapp_qr_caption)
    val stableLegendText = stringResource(
        if (selectedTarget == QrPosterTarget.TARJETA) R.string.qr_poster_stable_legend_card
        else R.string.qr_poster_stable_legend
    )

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live preview card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                tint = brand.primaryContent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stableLegendText,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        QrPosterPreviewSurface(
                            store = currentStore,
                            logoBitmap = logoBitmap,
                            settings = draftSettings,
                            catalogUrl = permanentUrl,
                            madeWithKazitaLabel = madeWithKazitaText,
                            whatsappQrCaption = waCaptionText,
                            stableLegend = stableLegendText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = if (selectedOrientation == QrPosterOrientation.VERTICAL) 320.dp else 440.dp)
                                .aspectRatio(layoutMetrics.aspectRatio)
                                .testTag("qr_poster_live_preview")
                        )

                        Text(
                            text = stringResource(R.string.qr_poster_min_size_info, (draftSettings.format.minQrMm / 10.0).toInt()),
                            color = brand.textSecondary,
                            fontSize = 11.5.sp
                        )

                        Text(
                            text = stringResource(
                                if (selectedTarget == QrPosterTarget.TARJETA) {
                                    R.string.qr_poster_url_caption_card
                                } else {
                                    R.string.qr_poster_url_caption_catalog
                                },
                                permanentUrl
                            ),
                            color = brand.textSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("qr_poster_url_label")
                        )
                    }
                }
            }

            // Feedback banner
            feedbackBanner?.let { msg ->
                item {
                    Surface(
                        color = brand.primary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            color = brand.textPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Output actions (all active store members can print / share PDF / save PNG)
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isBusy) return@Button
                            feedbackBanner = null
                            runCatching {
                                CatalogQrPosterGenerator.printPoster(
                                    context = context,
                                    store = currentStore,
                                    logoBitmap = logoBitmap,
                                    settings = draftSettings,
                                    catalogUrl = permanentUrl
                                )
                            }.onFailure {
                                feedbackBanner = context.getString(R.string.qr_poster_print_error)
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("qr_poster_print_button")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.qr_poster_print_cta), color = brand.onPrimary, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (isBusy) return@OutlinedButton
                            isBusy = true
                            feedbackBanner = null
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    runCatching {
                                        CatalogQrPosterGenerator.generatePosterPdf(
                                            context = context,
                                            store = currentStore,
                                            logoBitmap = logoBitmap,
                                            settings = draftSettings,
                                            catalogUrl = permanentUrl
                                        )
                                    }
                                }
                                isBusy = false
                                res.onSuccess { pdfFile ->
                                    CatalogQrPosterGenerator.sharePosterPdf(context, pdfFile, currentStore.name)
                                }.onFailure {
                                    feedbackBanner = context.getString(R.string.qr_poster_pdf_error)
                                }
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("qr_poster_share_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.qr_poster_share_pdf_cta), color = brand.primaryContent, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (isBusy) return@OutlinedButton
                            isBusy = true
                            feedbackBanner = null
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    runCatching {
                                        val bmp = CatalogQrPosterGenerator.generatePosterPng300Dpi(
                                            context = context,
                                            store = currentStore,
                                            logoBitmap = logoBitmap,
                                            settings = draftSettings,
                                            catalogUrl = permanentUrl
                                        )
                                        try {
                                            CatalogQrPosterGenerator.savePosterPngToGallery(
                                                context = context,
                                                bitmap = bmp,
                                                storeCode = currentStore.effectiveStoreCode()
                                            ).getOrThrow()
                                        } finally {
                                            if (!bmp.isRecycled) bmp.recycle()
                                        }
                                    }
                                }
                                isBusy = false
                                feedbackBanner = if (res.isSuccess) {
                                    context.getString(R.string.qr_poster_png_saved)
                                } else {
                                    context.getString(R.string.qr_poster_png_error)
                                }
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("qr_poster_save_png_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(Icons.Default.Image, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.qr_poster_save_png_cta), color = brand.primaryContent, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (permanentUrl.isNotBlank()) {
                                openSafeExternalUrl(context, permanentUrl)
                            }
                        },
                        enabled = permanentUrl.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("qr_poster_test_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = brand.primaryContent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.qr_poster_test_link_cta),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (!isManager) {
                item {
                    Surface(
                        color = brand.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qr_poster_seller_readonly_banner")
                    ) {
                        Text(
                            text = stringResource(R.string.qr_poster_readonly_seller_hint),
                            color = brand.textSecondary,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            } else {
                // Customization form (Owner / Admin / Superuser only)
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.qr_poster_target_label),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedTarget == QrPosterTarget.CATALOGO,
                                    onClick = { selectedTarget = QrPosterTarget.CATALOGO },
                                    label = { Text(stringResource(R.string.qr_poster_target_catalog)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = brand.primary,
                                        selectedLabelColor = brand.onPrimary
                                    ),
                                    modifier = Modifier.testTag("qr_poster_target_catalog")
                                )
                                FilterChip(
                                    selected = selectedTarget == QrPosterTarget.TARJETA,
                                    onClick = { selectedTarget = QrPosterTarget.TARJETA },
                                    label = { Text(stringResource(R.string.qr_poster_target_card)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = brand.primary,
                                        selectedLabelColor = brand.onPrimary
                                    ),
                                    modifier = Modifier.testTag("qr_poster_target_card")
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = stringResource(R.string.qr_poster_headline_label),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            OutlinedTextField(
                                value = headline,
                                onValueChange = { headline = it.take(80) },
                                singleLine = true,
                                label = { Text(stringResource(R.string.qr_poster_headline_label)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qr_poster_headline_input")
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    POSTER_HEADLINE_DEFAULT to stringResource(R.string.qr_poster_headline_chip_catalog),
                                    POSTER_HEADLINE_ALT to stringResource(R.string.qr_poster_headline_chip_whatsapp)
                                ).forEachIndexed { idx, (value, label) ->
                                    FilterChip(
                                        selected = headline.trim() == value,
                                        onClick = { headline = value },
                                        label = { Text(label, fontSize = 12.sp) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("qr_poster_headline_chip_$idx")
                                    )
                                }
                            }

                            // Format
                            Text(
                                text = stringResource(R.string.qr_poster_format_label),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                QrPosterFormat.entries.forEach { fmt ->
                                    FilterChip(
                                        selected = selectedFormat == fmt,
                                        onClick = { selectedFormat = fmt },
                                        label = { Text(fmt.label, fontWeight = FontWeight.SemiBold) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("qr_poster_format_${fmt.name.lowercase()}")
                                    )
                                }
                            }

                            // Orientation
                            Text(
                                text = stringResource(R.string.qr_poster_orientation_label),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                QrPosterOrientation.entries.forEach { ori ->
                                    FilterChip(
                                        selected = selectedOrientation == ori,
                                        onClick = { selectedOrientation = ori },
                                        label = { Text(ori.label, fontWeight = FontWeight.SemiBold) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("qr_poster_orientation_${ori.name.lowercase()}")
                                    )
                                }
                            }

                            // Style
                            Text(
                                text = stringResource(R.string.qr_poster_style_label),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                QrPosterStyle.entries.forEach { st ->
                                    FilterChip(
                                        selected = selectedStyle == st,
                                        onClick = { selectedStyle = st },
                                        label = { Text(st.label, fontWeight = FontWeight.SemiBold) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("qr_poster_style_${st.name.lowercase()}")
                                    )
                                }
                            }

                            // Optional WhatsApp text & 2nd QR
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.qr_poster_show_whatsapp_toggle),
                                    color = brand.textPrimary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = showWhatsapp,
                                    onCheckedChange = { showWhatsapp = it },
                                    modifier = Modifier.testTag("qr_poster_show_whatsapp_switch")
                                )
                            }

                            if (showWhatsapp || showWhatsappQr) {
                                OutlinedTextField(
                                    value = whatsappPhone,
                                    onValueChange = { whatsappPhone = it.take(20) },
                                    singleLine = true,
                                    label = { Text(stringResource(R.string.qr_poster_whatsapp_phone_label)) },
                                    placeholder = { Text("5491112345678") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("qr_poster_whatsapp_input")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.qr_poster_show_whatsapp_qr_toggle),
                                    color = brand.textPrimary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = showWhatsappQr,
                                    onCheckedChange = { showWhatsappQr = it },
                                    modifier = Modifier.testTag("qr_poster_show_whatsapp_qr_switch")
                                )
                            }

                            OutlinedTextField(
                                value = customNote,
                                onValueChange = { raw ->
                                    val limited = raw.replace("\r", "").split("\n").take(2).joinToString("\n").take(120)
                                    customNote = limited
                                },
                                maxLines = 2,
                                label = { Text(stringResource(R.string.qr_poster_custom_note_label)) },
                                placeholder = { Text("Lun a Vie 9 a 19 hs\nAv. Siempre Viva 742") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qr_poster_note_input")
                            )

                            Button(
                                onClick = {
                                    if (viewModel.saveStorePosterSettings(draftSettings)) {
                                        feedbackBanner = "Diseño guardado para toda la tienda."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("qr_poster_save_button")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.qr_poster_save_cta),
                                    color = brand.onAccent,
                                    fontWeight = FontWeight.Bold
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
private fun QrPosterPreviewSurface(
    store: StoreSummary,
    logoBitmap: android.graphics.Bitmap?,
    settings: StoreQrPosterSettings,
    catalogUrl: String,
    madeWithKazitaLabel: String,
    whatsappQrCaption: String,
    stableLegend: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, LocalKazitaBrand.current.border),
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas { canvas ->
                CatalogQrPosterGenerator.drawPosterOnCanvas(
                    canvas = canvas.nativeCanvas,
                    widthPx = size.width,
                    heightPx = size.height,
                    store = store,
                    logoBitmap = logoBitmap,
                    settings = settings,
                    catalogUrl = catalogUrl,
                    madeWithKazitaLabel = madeWithKazitaLabel,
                    whatsappQrCaption = whatsappQrCaption,
                    stableLegend = stableLegend
                )
            }
        }
    }
}

private fun samplePosterStore() = StoreSummary(
    id = "preview_store",
    name = "Moda Sur",
    storeCode = "MSUR24",
    primaryColorHex = 0xFF064E3B,
    accentColorHex = 0xFF10B981
)

@Preview(showBackground = true, name = "Cartel QR - Clásico", widthDp = 320, heightDp = 452)
@Composable
private fun QrPosterClasicoPreview() {
    KazitaTheme {
        val store = samplePosterStore()
        QrPosterPreviewSurface(
            store = store,
            logoBitmap = null,
            settings = StoreQrPosterSettings(
                storeId = store.id,
                headline = POSTER_HEADLINE_DEFAULT,
                formatRaw = QrPosterFormat.A4.name,
                orientationRaw = QrPosterOrientation.VERTICAL.name,
                styleRaw = QrPosterStyle.CLASICO.name,
                showWhatsapp = true,
                whatsappPhone = "5491112345678",
                customNote = "Lun a Sáb 10 a 20 hs\nAv. Corrientes 1234"
            ),
            catalogUrl = buildPermanentCatalogQrUrl("https://kazita.app", store.storeCode),
            madeWithKazitaLabel = "Hecho con Kazita",
            whatsappQrCaption = "Escribinos por WhatsApp",
            stableLegend = "Este QR no cambia aunque actualices el catálogo",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(showBackground = true, name = "Cartel QR - Moderno", widthDp = 320, heightDp = 452)
@Composable
private fun QrPosterModernoPreview() {
    KazitaTheme {
        val store = samplePosterStore()
        QrPosterPreviewSurface(
            store = store,
            logoBitmap = null,
            settings = StoreQrPosterSettings(
                storeId = store.id,
                headline = POSTER_HEADLINE_ALT,
                formatRaw = QrPosterFormat.A4.name,
                orientationRaw = QrPosterOrientation.VERTICAL.name,
                styleRaw = QrPosterStyle.MODERNO.name,
                showWhatsapp = true,
                whatsappPhone = "5491112345678",
                showWhatsappQr = true,
                customNote = "Envíos en el día"
            ),
            catalogUrl = buildPermanentCatalogQrUrl("https://kazita.app", store.storeCode),
            madeWithKazitaLabel = "Hecho con Kazita",
            whatsappQrCaption = "Escribinos por WhatsApp",
            stableLegend = "Este QR no cambia aunque actualices el catálogo",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(showBackground = true, name = "Cartel QR - Oscuro", widthDp = 320, heightDp = 452)
@Composable
private fun QrPosterOscuroPreview() {
    KazitaTheme {
        val store = samplePosterStore()
        QrPosterPreviewSurface(
            store = store,
            logoBitmap = null,
            settings = StoreQrPosterSettings(
                storeId = store.id,
                headline = POSTER_HEADLINE_DEFAULT,
                formatRaw = QrPosterFormat.A4.name,
                orientationRaw = QrPosterOrientation.VERTICAL.name,
                styleRaw = QrPosterStyle.OSCURO.name,
                customNote = "Av. Corrientes 1234"
            ),
            catalogUrl = buildPermanentCatalogQrUrl("https://kazita.app", store.storeCode),
            madeWithKazitaLabel = "Hecho con Kazita",
            whatsappQrCaption = "Escribinos por WhatsApp",
            stableLegend = "Este QR no cambia aunque actualices el catálogo",
            modifier = Modifier.fillMaxSize()
        )
    }
}


