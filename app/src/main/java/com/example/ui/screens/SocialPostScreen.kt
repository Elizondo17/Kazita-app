package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaPromotion
import com.example.data.model.MAX_SOCIAL_POST_PRODUCTS
import com.example.data.model.ProductOffer
import com.example.data.model.ProductOfferType
import com.example.data.model.PromotionType
import com.example.data.model.SOFT_WARN_SOCIAL_POST_PRODUCTS
import com.example.data.model.SocialPhotoFraming
import com.example.data.model.SocialPostFormat
import com.example.data.model.SocialPostGridOption
import com.example.data.model.SocialPostPreferences
import com.example.data.model.SocialPostTemplate
import com.example.data.model.SocialPriceTagStyle
import com.example.data.model.SocialStockDisplay
import com.example.data.model.SocialWatermarkSize
import com.example.data.model.StoreSummary
import com.example.data.model.WatermarkCorner
import com.example.data.model.buildSocialPostWhatsappText
import com.example.data.model.chooseWatermarkCorner
import com.example.data.model.chunkCollagePages
import com.example.data.model.computeCollageFrame
import com.example.data.model.formatCurrency
import com.example.data.model.recommendGridFormatHint
import com.example.data.model.resolveCollageGridForPage
import com.example.data.model.resolveEffectivePriceForOffer
import com.example.data.model.resolveSocialStockBadgeText
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.KazitaTheme
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.SocialPostGenerator
import com.example.util.SocialPostRenderRequest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialPostScreen(
    viewModel: KazitaViewModel,
    preselectedProductIds: List<String> = emptyList(),
    onOpenBranding: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val brand = LocalKazitaBrand.current
    val scope = rememberCoroutineScope()

    val store by viewModel.activeStore.collectAsState()
    val session by viewModel.sessionUser.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val promotions by viewModel.activeStorePromotions.collectAsState()
    val savedPrefs by viewModel.socialPostPrefs.collectAsState()
    val activeStoreBranding by viewModel.activeStoreBranding.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    val activeMember = remember(members, session) {
        val cleanEmail = session?.email.orEmpty()
        members.firstOrNull {
            it.id == session?.activeMemberId || it.email.equals(cleanEmail, ignoreCase = true)
        }
    }

    var prefs by remember { mutableStateOf(savedPrefs) }
    var prefsHydrated by remember { mutableStateOf(false) }
    LaunchedEffect(savedPrefs) {
        if (!prefsHydrated) {
            prefs = savedPrefs
            prefsHydrated = true
        }
    }

    fun updatePrefs(transform: (SocialPostPreferences) -> SocialPostPreferences) {
        val next = transform(prefs)
        prefs = next
        viewModel.updateSocialPostPreferences(next)
    }

    var includeOutOfStock by rememberSaveable {
        mutableStateOf(
            preselectedProductIds.any { id ->
                products.firstOrNull { it.id == id }?.stock == 0
            }
        )
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Todas") }

    var selectedIds by rememberSaveable {
        val validPre = preselectedProductIds
            .distinct()
            .filter { id -> products.any { it.id == id && it.active && it.visible } }
            .take(MAX_SOCIAL_POST_PRODUCTS)
        mutableStateOf(
            if (validPre.isNotEmpty()) validPre
            else products.filter { it.active && it.visible && it.stock > 0 }.take(4).map { it.id }
        )
    }

    val hiddenPriceIds = remember { mutableStateMapOf<String, Boolean>() }
    val postOfferOverrides = remember { mutableStateMapOf<String, ProductOffer>() }
    var offerEditingProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var isExporting by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    val visibleProducts = remember(products) {
        products.filter { it.active && it.visible }
    }
    val categories = remember(visibleProducts) {
        listOf("Todas") + visibleProducts.map { it.category.trim().ifBlank { "General" } }.distinct().sorted()
    }
    val selectorProducts = remember(visibleProducts, includeOutOfStock, searchQuery, selectedCategory) {
        visibleProducts.filter { prod ->
            val stockOk = includeOutOfStock || prod.stock > 0 || prod.id in selectedIds
            val catOk = selectedCategory == "Todas" || prod.category.equals(selectedCategory, ignoreCase = true)
            val queryOk = searchQuery.isBlank() ||
                prod.name.contains(searchQuery, ignoreCase = true) ||
                prod.category.contains(searchQuery, ignoreCase = true)
            stockOk && catOk && queryOk
        }
    }
    val selectedProducts = remember(selectedIds, visibleProducts) {
        selectedIds.mapNotNull { id -> visibleProducts.firstOrNull { it.id == id } }.take(MAX_SOCIAL_POST_PRODUCTS)
    }
    val pages = remember(selectedProducts, prefs.formatName, prefs.gridOptionName) {
        chunkCollagePages(
            products = selectedProducts,
            format = prefs.format(),
            chosenOption = prefs.gridOption(),
            maxTotal = MAX_SOCIAL_POST_PRODUCTS
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
    LaunchedEffect(pages.size) {
        val maxIdx = (pages.size - 1).coerceAtLeast(0)
        if (pagerState.currentPage > maxIdx) {
            pagerState.scrollToPage(maxIdx)
        }
    }

    val hasOutOfStockSelected = selectedProducts.any { it.stock <= 0 }
    val catalogUrl = remember(store, activeMember) {
        store?.let { viewModel.buildPublicCatalogUrl(it, activeMember) }.orEmpty()
    }
    val gridFormatHint = remember(prefs.gridOptionName, prefs.formatName) {
        recommendGridFormatHint(prefs.gridOption(), prefs.format())
    }

    fun moveSelectedProduct(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        if (fromIndex !in selectedIds.indices || toIndex !in selectedIds.indices) return
        val mutable = selectedIds.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        selectedIds = mutable
    }

    var featuredPromoId by rememberSaveable { mutableStateOf("") }
    val validPromotions = remember(promotions) {
        promotions.filter { it.isCurrentlyValid() }
    }
    val featuredPromotion = remember(validPromotions, featuredPromoId) {
        validPromotions.firstOrNull { it.id == featuredPromoId }
    }
    val featuredPromoBanner = remember(featuredPromotion, products) {
        featuredPromotion?.let { "${it.shortBadgeLabel()} · ${it.ruleSummary(products)}" }.orEmpty()
    }
    val promoBadgesByProductId = remember(selectedProducts, validPromotions, featuredPromotion) {
        buildMap {
            if (featuredPromotion != null) {
                selectedProducts.forEach { prod ->
                    if (featuredPromotion.matchesProduct(prod)) {
                        put(prod.id, featuredPromotion.shortBadgeLabel())
                    }
                }
            } else {
                selectedProducts.forEach { prod ->
                    val matchingPromo = validPromotions.firstOrNull { promo ->
                        promo.type != PromotionType.COMBO && promo.matchesProduct(prod)
                    }
                    if (matchingPromo != null) {
                        put(prod.id, matchingPromo.shortBadgeLabel())
                    }
                }
            }
        }
    }

    val headlineShortcuts = listOf(
        stringResource(R.string.social_post_headline_chip_1),
        stringResource(R.string.social_post_headline_chip_2),
        stringResource(R.string.social_post_headline_chip_3),
        stringResource(R.string.social_post_headline_chip_4),
        stringResource(R.string.social_post_headline_chip_5)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 860.dp)
                .fillMaxWidth()
                .testTag("social_post_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.social_post_screen_subtitle),
                    color = brand.textMuted,
                    fontSize = 12.5.sp
                )
            }

            // 1. Live Collage Carousel Preview Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("social_post_live_preview_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.social_post_preview_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            if (pages.size > 1) {
                                Text(
                                    text = "Parte ${pagerState.currentPage + 1} de ${pages.size}",
                                    color = brand.accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (pages.size > 1) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                pages.indices.forEach { idx ->
                                    FilterChip(
                                        selected = pagerState.currentPage == idx,
                                        onClick = { scope.launch { pagerState.animateScrollToPage(idx) } },
                                        label = { Text("Parte ${idx + 1}/${pages.size}", fontSize = 11.5.sp) }
                                    )
                                }
                            }
                        }

                        if (selectedProducts.isEmpty() || store == null) {
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Elegí al menos 1 producto abajo para ver la vista previa.",
                                    color = brand.textMuted,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        } else {
                            HorizontalPager(
                                state = pagerState,
                                pageSpacing = 12.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("social_post_preview_pager")
                            ) { pageIdx ->
                                val pageProducts = pages.getOrElse(pageIdx) { selectedProducts }
                                SocialPostLivePreviewBox(
                                    store = store!!,
                                    pageProducts = pageProducts,
                                    pageIndex = pageIdx,
                                    totalPages = pages.size,
                                    prefs = prefs,
                                    catalogUrl = catalogUrl,
                                    contactWhatsapp = activeMember?.whatsappPhone.orEmpty(),
                                    hiddenPriceIds = hiddenPriceIds.filterValues { it }.keys,
                                    offerOverrides = postOfferOverrides,
                                    promoBadgesByProductId = promoBadgesByProductId,
                                    featuredPromoBanner = featuredPromoBanner
                                )
                            }
                        }

                        // Export Action Row
                        if (pages.size > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val st = store ?: return@Button
                                        if (selectedProducts.isEmpty() || isExporting) return@Button
                                        isExporting = true
                                        scope.launch {
                                            try {
                                                val req = SocialPostRenderRequest(
                                                    store = st,
                                                    products = selectedProducts,
                                                    prefs = prefs,
                                                    catalogUrl = catalogUrl,
                                                    contactWhatsapp = activeMember?.whatsappPhone.orEmpty(),
                                                    hiddenPriceProductIds = hiddenPriceIds.filterValues { it }.keys,
                                                    offerOverrides = postOfferOverrides.toMap(),
                                                    promoBadgesByProductId = promoBadgesByProductId,
                                                    featuredPromoBanner = featuredPromoBanner,
                                                    brandingConfig = store?.let { viewModel.effectiveBrandingForStore(it) } ?: activeStoreBranding,
                                                    onWatermarkDisplaced = { viewModel.notifyFeedbackMessage(context.getString(R.string.branding_displaced_notice)) }
                                                )
                                                val files = SocialPostGenerator.generateSocialPostFiles(context, req)
                                                val caption = buildSocialPostWhatsappText(
                                                    storeName = st.name,
                                                    products = selectedProducts,
                                                    catalogUrl = catalogUrl,
                                                    showPrices = prefs.showPrices,
                                                    promoCodeNote = prefs.promoCodeNote,
                                                    offerOverrides = postOfferOverrides.toMap(),
                                                    featuredPromotion = featuredPromotion,
                                                    allProductsForPromo = products
                                                )
                                                SocialPostGenerator.shareSocialPostImages(context, files, caption)
                                            } finally {
                                                isExporting = false
                                            }
                                        }
                                    },
                                    enabled = selectedProducts.isNotEmpty() && !isExporting,
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("social_post_share_button")
                                ) {
                                    if (isExporting) {
                                        CircularProgressIndicator(color = brand.onAccent, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = stringResource(R.string.social_post_share_all_button, pages.size),
                                            color = brand.onAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val st = store ?: return@OutlinedButton
                                        if (selectedProducts.isEmpty() || isExporting) return@OutlinedButton
                                        val activeIdx = pagerState.currentPage.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
                                        isExporting = true
                                        scope.launch {
                                            try {
                                                val req = SocialPostRenderRequest(
                                                    store = st,
                                                    products = selectedProducts,
                                                    prefs = prefs,
                                                    catalogUrl = catalogUrl,
                                                    contactWhatsapp = activeMember?.whatsappPhone.orEmpty(),
                                                    hiddenPriceProductIds = hiddenPriceIds.filterValues { it }.keys,
                                                    offerOverrides = postOfferOverrides.toMap(),
                                                    promoBadgesByProductId = promoBadgesByProductId,
                                                    featuredPromoBanner = featuredPromoBanner,
                                                    brandingConfig = store?.let { viewModel.effectiveBrandingForStore(it) } ?: activeStoreBranding,
                                                    onWatermarkDisplaced = { viewModel.notifyFeedbackMessage(context.getString(R.string.branding_displaced_notice)) }
                                                )
                                                val files = SocialPostGenerator.generateSocialPostFiles(
                                                    context = context,
                                                    request = req,
                                                    onlyPageIndex = activeIdx
                                                )
                                                val pageProds = pages.getOrElse(activeIdx) { selectedProducts }
                                                val caption = buildSocialPostWhatsappText(
                                                    storeName = st.name,
                                                    products = pageProds,
                                                    catalogUrl = catalogUrl,
                                                    showPrices = prefs.showPrices,
                                                    promoCodeNote = prefs.promoCodeNote,
                                                    offerOverrides = postOfferOverrides.toMap(),
                                                    featuredPromotion = featuredPromotion,
                                                    allProductsForPromo = products
                                                )
                                                SocialPostGenerator.shareSocialPostImages(context, files, caption)
                                            } finally {
                                                isExporting = false
                                            }
                                        }
                                    },
                                    enabled = selectedProducts.isNotEmpty() && !isExporting,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("social_post_share_this_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.social_post_share_this_button),
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    val st = store ?: return@OutlinedButton
                                    if (selectedProducts.isEmpty() || isExporting) return@OutlinedButton
                                    isExporting = true
                                    scope.launch {
                                        try {
                                            val req = SocialPostRenderRequest(
                                                store = st,
                                                products = selectedProducts,
                                                prefs = prefs,
                                                catalogUrl = catalogUrl,
                                                contactWhatsapp = activeMember?.whatsappPhone.orEmpty(),
                                                hiddenPriceProductIds = hiddenPriceIds.filterValues { it }.keys,
                                                offerOverrides = postOfferOverrides.toMap(),
                                                promoBadgesByProductId = promoBadgesByProductId,
                                                featuredPromoBanner = featuredPromoBanner,
                                                brandingConfig = store?.let { viewModel.effectiveBrandingForStore(it) } ?: activeStoreBranding,
                                                onWatermarkDisplaced = { viewModel.notifyFeedbackMessage(context.getString(R.string.branding_displaced_notice)) }
                                            )
                                            val files = SocialPostGenerator.generateSocialPostFiles(context, req)
                                            val (ok, msg) = SocialPostGenerator.saveImagesToGallery(context, files)
                                            viewModel.notifyFeedbackMessage(msg)
                                            if (!ok && files.isNotEmpty()) {
                                                val caption = buildSocialPostWhatsappText(
                                                    storeName = st.name,
                                                    products = selectedProducts,
                                                    catalogUrl = catalogUrl,
                                                    showPrices = prefs.showPrices,
                                                    promoCodeNote = prefs.promoCodeNote,
                                                    offerOverrides = postOfferOverrides.toMap(),
                                                    featuredPromotion = featuredPromotion,
                                                    allProductsForPromo = products
                                                )
                                                SocialPostGenerator.shareSocialPostImages(context, files, caption)
                                            }
                                        } finally {
                                            isExporting = false
                                        }
                                    }
                                },
                                enabled = selectedProducts.isNotEmpty() && !isExporting,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("social_post_save_gallery_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.social_post_save_all_button), color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val st = store ?: return@Button
                                        if (selectedProducts.isEmpty() || isExporting) return@Button
                                        isExporting = true
                                        scope.launch {
                                            try {
                                                val req = SocialPostRenderRequest(
                                                    store = st,
                                                    products = selectedProducts,
                                                    prefs = prefs,
                                                    catalogUrl = catalogUrl,
                                                    contactWhatsapp = activeMember?.whatsappPhone.orEmpty(),
                                                    hiddenPriceProductIds = hiddenPriceIds.filterValues { it }.keys,
                                                    offerOverrides = postOfferOverrides.toMap(),
                                                    promoBadgesByProductId = promoBadgesByProductId,
                                                    featuredPromoBanner = featuredPromoBanner,
                                                    brandingConfig = store?.let { viewModel.effectiveBrandingForStore(it) } ?: activeStoreBranding,
                                                    onWatermarkDisplaced = { viewModel.notifyFeedbackMessage(context.getString(R.string.branding_displaced_notice)) }
                                                )
                                                val files = SocialPostGenerator.generateSocialPostFiles(context, req)
                                                val caption = buildSocialPostWhatsappText(
                                                    storeName = st.name,
                                                    products = selectedProducts,
                                                    catalogUrl = catalogUrl,
                                                    showPrices = prefs.showPrices,
                                                    promoCodeNote = prefs.promoCodeNote,
                                                    offerOverrides = postOfferOverrides.toMap(),
                                                    featuredPromotion = featuredPromotion,
                                                    allProductsForPromo = products
                                                )
                                                SocialPostGenerator.shareSocialPostImages(context, files, caption)
                                            } finally {
                                                isExporting = false
                                            }
                                        }
                                    },
                                    enabled = selectedProducts.isNotEmpty() && !isExporting,
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("social_post_share_button")
                                ) {
                                    if (isExporting) {
                                        CircularProgressIndicator(color = brand.onAccent, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.social_post_share_button), color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val st = store ?: return@OutlinedButton
                                        if (selectedProducts.isEmpty() || isExporting) return@OutlinedButton
                                        isExporting = true
                                        scope.launch {
                                            try {
                                                val req = SocialPostRenderRequest(
                                                    store = st,
                                                    products = selectedProducts,
                                                    prefs = prefs,
                                                    catalogUrl = catalogUrl,
                                                    contactWhatsapp = activeMember?.whatsappPhone.orEmpty(),
                                                    hiddenPriceProductIds = hiddenPriceIds.filterValues { it }.keys,
                                                    offerOverrides = postOfferOverrides.toMap(),
                                                    promoBadgesByProductId = promoBadgesByProductId,
                                                    featuredPromoBanner = featuredPromoBanner,
                                                    brandingConfig = store?.let { viewModel.effectiveBrandingForStore(it) } ?: activeStoreBranding,
                                                    onWatermarkDisplaced = { viewModel.notifyFeedbackMessage(context.getString(R.string.branding_displaced_notice)) }
                                                )
                                                val files = SocialPostGenerator.generateSocialPostFiles(context, req)
                                                val (ok, msg) = SocialPostGenerator.saveImagesToGallery(context, files)
                                                viewModel.notifyFeedbackMessage(msg)
                                                if (!ok && files.isNotEmpty()) {
                                                    val caption = buildSocialPostWhatsappText(
                                                        storeName = st.name,
                                                        products = selectedProducts,
                                                        catalogUrl = catalogUrl,
                                                        showPrices = prefs.showPrices,
                                                        promoCodeNote = prefs.promoCodeNote,
                                                        offerOverrides = postOfferOverrides.toMap(),
                                                        featuredPromotion = featuredPromotion,
                                                        allProductsForPromo = products
                                                    )
                                                    SocialPostGenerator.shareSocialPostImages(context, files, caption)
                                                }
                                            } finally {
                                                isExporting = false
                                            }
                                        }
                                    },
                                    enabled = selectedProducts.isNotEmpty() && !isExporting,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("social_post_save_gallery_button")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Galería", color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val st = store ?: return@OutlinedButton
                                if (selectedProducts.isEmpty()) return@OutlinedButton
                                val caption = buildSocialPostWhatsappText(
                                    storeName = st.name,
                                    products = selectedProducts,
                                    catalogUrl = catalogUrl,
                                    showPrices = prefs.showPrices,
                                    promoCodeNote = prefs.promoCodeNote,
                                    offerOverrides = postOfferOverrides.toMap(),
                                    featuredPromotion = featuredPromotion,
                                    allProductsForPromo = products
                                )
                                SocialPostGenerator.copyCaptionToClipboard(context, caption)
                                viewModel.notifyFeedbackMessage(context.getString(R.string.social_post_copied_caption_ok))
                            },
                            enabled = selectedProducts.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("social_post_copy_text_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = brand.secondaryContent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.social_post_copy_text_button), color = brand.secondaryContent, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            // 2. Design, Collage Grid, Photo Framing, Price Tag & Watermark Controls
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.social_post_format_label),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SocialPostFormat.entries.forEach { fmt ->
                                FilterChip(
                                    selected = prefs.format() == fmt,
                                    onClick = { updatePrefs { it.copy(formatName = fmt.name) } },
                                    label = { Text(fmt.label, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = brand.primary,
                                        selectedLabelColor = brand.onPrimary
                                    ),
                                    modifier = Modifier.testTag("social_format_chip_${fmt.name.lowercase()}")
                                )
                            }
                        }

                        // H1: Grid selector "Productos por imagen" with visual mini-grid icons
                        Text(
                            text = stringResource(R.string.social_post_grid_label),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SocialPostGridOption.entries.forEach { opt ->
                                val isChosen = prefs.gridOption() == opt
                                FilterChip(
                                    selected = isChosen,
                                    onClick = { updatePrefs { it.copy(gridOptionName = opt.name) } },
                                    leadingIcon = {
                                        if (opt == SocialPostGridOption.AUTO) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            MiniGridIcon(
                                                cols = opt.cols,
                                                rows = opt.rows,
                                                tint = if (isChosen) brand.onPrimary else brand.textPrimary
                                            )
                                        }
                                    },
                                    label = { Text(opt.label, fontSize = 11.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = brand.primary,
                                        selectedLabelColor = brand.onPrimary,
                                        selectedLeadingIconColor = brand.onPrimary
                                    ),
                                    modifier = Modifier.testTag("social_grid_chip_${opt.name.lowercase()}")
                                )
                            }
                        }

                        if (!gridFormatHint.isNullOrBlank()) {
                            Surface(
                                color = brand.primary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("social_grid_format_hint")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Text(gridFormatHint, color = brand.textPrimary, fontSize = 12.sp)
                                }
                            }
                        }

                        // H1: Photo framing ("Llenar" / "Entera")
                        Text(
                            text = stringResource(R.string.social_post_photo_framing_label),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SocialPhotoFraming.entries.forEach { framing ->
                                FilterChip(
                                    selected = prefs.photoFraming() == framing,
                                    onClick = { updatePrefs { it.copy(photoFramingName = framing.name) } },
                                    label = { Text(framing.label, fontSize = 12.sp) },
                                    modifier = Modifier.testTag("social_framing_chip_${framing.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.social_post_template_label),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SocialPostTemplate.entries.forEach { tpl ->
                                FilterChip(
                                    selected = prefs.template() == tpl,
                                    onClick = { updatePrefs { it.copy(templateName = tpl.name) } },
                                    label = { Text(tpl.label, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = brand.accent,
                                        selectedLabelColor = brand.onAccent
                                    ),
                                    modifier = Modifier.testTag("social_template_chip_${tpl.name.lowercase()}")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = prefs.headline,
                            onValueChange = { v -> updatePrefs { it.copy(headline = v.take(48)) } },
                            label = { Text(stringResource(R.string.social_post_headline_label)) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("social_headline_input")
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            headlineShortcuts.forEach { chip ->
                                FilterChip(
                                    selected = prefs.headline.equals(chip, ignoreCase = true),
                                    onClick = { updatePrefs { it.copy(headline = chip) } },
                                    label = { Text(chip, fontSize = 11.5.sp) }
                                )
                            }
                        }

                        if (validPromotions.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.social_post_featured_promo_label),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = featuredPromoId.isBlank(),
                                    onClick = { featuredPromoId = "" },
                                    label = { Text("Ninguna", fontSize = 11.5.sp) },
                                    modifier = Modifier.testTag("social_featured_promo_none")
                                )
                                validPromotions.forEach { promo ->
                                    val isChosen = featuredPromoId == promo.id
                                    FilterChip(
                                        selected = isChosen,
                                        onClick = {
                                            featuredPromoId = promo.id
                                            if (promo.type == PromotionType.COMBO) {
                                                val comboIds = promo.comboItems
                                                    .mapNotNull { item -> visibleProducts.firstOrNull { it.id == item.productId }?.id }
                                                    .distinct()
                                                    .take(MAX_SOCIAL_POST_PRODUCTS)
                                                if (comboIds.isNotEmpty()) {
                                                    selectedIds = comboIds
                                                }
                                            }
                                            if (prefs.headline.isBlank() || headlineShortcuts.any { it.equals(prefs.headline, ignoreCase = true) }) {
                                                updatePrefs { it.copy(headline = promo.name.trim().take(48)) }
                                            }
                                        },
                                        label = {
                                            Text(
                                                "${promo.shortBadgeLabel()} · ${promo.name.take(22)}",
                                                fontSize = 11.5.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF0F766E),
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("social_featured_promo_${promo.id}")
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.social_post_show_names), color = brand.textPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            Switch(
                                checked = prefs.showNames,
                                onCheckedChange = { checked -> updatePrefs { it.copy(showNames = checked) } },
                                modifier = Modifier.testTag("social_show_names_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.social_post_show_prices), color = brand.textPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            Switch(
                                checked = prefs.showPrices,
                                onCheckedChange = { checked -> updatePrefs { it.copy(showPrices = checked) } },
                                modifier = Modifier.testTag("social_show_prices_switch")
                            )
                        }

                        if (prefs.showPrices) {
                            Text(
                                text = stringResource(R.string.social_post_price_tag_style_label),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SocialPriceTagStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = prefs.priceTagStyle() == style,
                                        onClick = { updatePrefs { it.copy(priceTagStyleName = style.name) } },
                                        label = { Text(style.label, fontSize = 12.sp) },
                                        modifier = Modifier.testTag("social_price_style_${style.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.social_post_stock_badge_label),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SocialStockDisplay.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.stockDisplay() == mode,
                                    onClick = { updatePrefs { it.copy(stockDisplayName = mode.name) } },
                                    label = { Text(mode.label, fontSize = 12.sp) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.social_post_fill_empty_brand),
                                color = brand.textPrimary,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Switch(
                                checked = prefs.fillEmptyWithBrand,
                                onCheckedChange = { checked -> updatePrefs { it.copy(fillEmptyWithBrand = checked) } },
                                modifier = Modifier.testTag("social_fill_brand_switch")
                            )
                        }

                        HorizontalDivider(color = brand.border.copy(alpha = 0.6f))

                        // H5: Watermark controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.social_post_watermark_label),
                                color = brand.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Switch(
                                checked = prefs.watermarkEnabled,
                                onCheckedChange = { checked -> updatePrefs { it.copy(watermarkEnabled = checked) } },
                                modifier = Modifier.testTag("social_watermark_switch")
                            )
                        }
                        if (prefs.watermarkEnabled) {
                            Text(
                                text = stringResource(R.string.social_post_watermark_size_label),
                                color = brand.textSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SocialWatermarkSize.entries.forEach { sz ->
                                    FilterChip(
                                        selected = prefs.watermarkSize() == sz,
                                        onClick = { updatePrefs { it.copy(watermarkSizeName = sz.name) } },
                                        label = { Text(sz.label, fontSize = 12.sp) }
                                    )
                                }
                            }
                            Text(
                                text = stringResource(
                                    R.string.social_post_watermark_opacity_label,
                                    (prefs.clampedWatermarkOpacity() * 100f).roundToInt()
                                ),
                                color = brand.textSecondary,
                                fontSize = 12.5.sp
                            )
                            Slider(
                                value = prefs.clampedWatermarkOpacity(),
                                onValueChange = { v -> updatePrefs { it.copy(watermarkOpacity = v.coerceIn(0.30f, 0.80f)) } },
                                valueRange = 0.30f..0.80f,
                                colors = SliderDefaults.colors(
                                    thumbColor = brand.accent,
                                    activeTrackColor = brand.accent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("social_watermark_opacity_slider")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.social_post_watermark_diagonal),
                                color = brand.textPrimary,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Switch(
                                checked = prefs.diagonalWatermark,
                                onCheckedChange = { checked -> updatePrefs { it.copy(diagonalWatermark = checked) } },
                                modifier = Modifier.testTag("social_diagonal_watermark_switch")
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenBranding,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("social_open_branding_button")
                        ) {
                            Text(
                                text = stringResource(R.string.branding_open_from_other),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider(color = brand.border.copy(alpha = 0.6f))

                        OutlinedTextField(
                            value = prefs.ctaText,
                            onValueChange = { v -> updatePrefs { it.copy(ctaText = v.take(60)) } },
                            label = { Text(stringResource(R.string.social_post_cta_label)) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("social_cta_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.social_post_show_phone), color = brand.textPrimary, fontSize = 13.sp)
                            Switch(
                                checked = prefs.includePhone,
                                onCheckedChange = { checked -> updatePrefs { it.copy(includePhone = checked) } }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.social_post_include_qr), color = brand.textPrimary, fontSize = 13.sp)
                            Switch(
                                checked = prefs.includeQr,
                                onCheckedChange = { checked -> updatePrefs { it.copy(includeQr = checked) } },
                                modifier = Modifier.testTag("social_qr_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.social_post_include_link), color = brand.textPrimary, fontSize = 13.sp)
                            Switch(
                                checked = prefs.includeLink,
                                onCheckedChange = { checked -> updatePrefs { it.copy(includeLink = checked) } }
                            )
                        }

                        OutlinedTextField(
                            value = prefs.promoValidity,
                            onValueChange = { v -> updatePrefs { it.copy(promoValidity = v.take(60)) } },
                            label = { Text(stringResource(R.string.social_post_promo_validity_label)) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                        )
                        OutlinedTextField(
                            value = prefs.promoCodeNote,
                            onValueChange = { v -> updatePrefs { it.copy(promoCodeNote = v.take(70)) } },
                            label = { Text(stringResource(R.string.social_post_promo_code_label)) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("social_promo_code_note_input")
                        )
                    }
                }
            }

            // 2.5 Drag & Drop Reorder across pages
            if (selectedProducts.size > 1) {
                item {
                    CollageReorderCard(
                        selectedProducts = selectedProducts,
                        pages = pages,
                        onMove = ::moveSelectedProduct
                    )
                }
            }

            // 3. Product Multi-Selector (1..36, soft warn at 24)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.social_post_select_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Surface(
                                color = brand.primary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.social_post_selected_count, selectedProducts.size),
                                    color = brand.primaryContent,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (selectedProducts.size > SOFT_WARN_SOCIAL_POST_PRODUCTS) {
                            Surface(
                                color = brand.warningAmber.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, brand.warningAmber.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("social_post_soft_limit_warning")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = brand.warningAmber, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.social_post_soft_limit_warning, selectedProducts.size),
                                        color = brand.textPrimary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        if (pages.size > 1) {
                            Surface(
                                color = brand.accent.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.accent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.social_post_multi_image_notice, selectedProducts.size, pages.size),
                                        color = brand.textPrimary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        if (hasOutOfStockSelected) {
                            Surface(
                                color = brand.warningAmber.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, brand.warningAmber.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("social_post_out_of_stock_warning")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = brand.warningAmber, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = stringResource(R.string.social_post_out_of_stock_warning),
                                        color = brand.textPrimary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.social_post_include_out_of_stock), color = brand.textSecondary, fontSize = 13.sp)
                            Switch(
                                checked = includeOutOfStock,
                                onCheckedChange = { includeOutOfStock = it },
                                modifier = Modifier.testTag("social_post_out_of_stock_switch")
                            )
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(stringResource(R.string.social_post_search_placeholder)) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = brand.textMuted) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("social_post_search_input")
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontSize = 11.5.sp) }
                                )
                            }
                        }

                        selectorProducts.forEach { prod ->
                            val isSelected = prod.id in selectedIds
                            val eff = prod.resolveEffectivePriceWithOverride(postOfferOverrides[prod.id])
                            Surface(
                                color = if (isSelected) brand.primary.copy(alpha = 0.08f) else brand.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (isSelected) brand.primary else brand.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedIds = if (isSelected) {
                                            selectedIds - prod.id
                                        } else if (selectedIds.size < MAX_SOCIAL_POST_PRODUCTS) {
                                            selectedIds + prod.id
                                        } else {
                                            viewModel.notifyFeedbackMessage(context.getString(R.string.social_post_max_limit_error))
                                            selectedIds
                                        }
                                    }
                                    .testTag("social_select_prod_${prod.id}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ProductThumbnailBox(
                                            photoUrl = prod.photoUrl,
                                            productName = prod.name,
                                            category = prod.category,
                                            size = 44.dp,
                                            dimmed = prod.isOutOfStock
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = prod.name,
                                                color = brand.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = formatCurrency(eff.effectivePrice),
                                                    color = brand.accent,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.5.sp
                                                )
                                                if (eff.hasActiveOffer) {
                                                    Text(
                                                        text = formatCurrency(eff.basePrice),
                                                        color = brand.textMuted,
                                                        fontSize = 11.sp,
                                                        textDecoration = TextDecoration.LineThrough
                                                    )
                                                    Text(
                                                        text = "-${eff.discountPercent}%",
                                                        color = brand.primaryContent,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                }
                                                if (prod.stock <= 0) {
                                                    Text("• Sin stock", color = brand.warningAmber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                        Icon(
                                            imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = if (isSelected) "Seleccionado" else "Seleccionar",
                                            tint = if (isSelected) brand.primaryContent else brand.textMuted
                                        )
                                    }

                                    if (isSelected) {
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (prefs.showPrices) {
                                                val showThisPrice = prod.id !in hiddenPriceIds
                                                FilterChip(
                                                    selected = showThisPrice,
                                                    onClick = {
                                                        if (showThisPrice) hiddenPriceIds[prod.id] = true
                                                        else hiddenPriceIds.remove(prod.id)
                                                    },
                                                    label = { Text(if (showThisPrice) "Con precio" else "Sin precio", fontSize = 11.sp) }
                                                )
                                            }
                                            if (isManager) {
                                                OutlinedButton(
                                                    onClick = { offerEditingProduct = prod },
                                                    shape = RoundedCornerShape(999.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("social_post_inline_offer_btn_${prod.id}")
                                                ) {
                                                    Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(14.dp), tint = brand.accent)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = if (eff.hasActiveOffer) "Editar oferta" else stringResource(R.string.social_post_inline_offer_button),
                                                        color = brand.accent,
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
                }
            }
        }
    }

    val targetOfferProd = offerEditingProduct
    if (targetOfferProd != null && isManager) {
        InlineSocialOfferDialog(
            product = targetOfferProd,
            initialOffer = postOfferOverrides[targetOfferProd.id] ?: targetOfferProd.offer,
            onDismiss = { offerEditingProduct = null },
            onApply = { offer, saveToCatalog ->
                if (saveToCatalog) {
                    postOfferOverrides.remove(targetOfferProd.id)
                    viewModel.saveProductOffer(targetOfferProd.id, offer)
                } else if (offer == null) {
                    postOfferOverrides.remove(targetOfferProd.id)
                } else {
                    postOfferOverrides[targetOfferProd.id] = offer
                }
                offerEditingProduct = null
            }
        )
    }
}

@Composable
private fun MiniGridIcon(
    cols: Int,
    rows: Int,
    tint: Color
) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val c = cols.coerceAtLeast(1)
        val r = rows.coerceAtLeast(1)
        val gap = 1.6.dp.toPx()
        val cellW = (size.width - gap * (c - 1)) / c
        val cellH = (size.height - gap * (r - 1)) / r
        for (row in 0 until r) {
            for (col in 0 until c) {
                drawRect(
                    color = tint,
                    topLeft = Offset(col * (cellW + gap), row * (cellH + gap)),
                    size = Size(cellW, cellH)
                )
            }
        }
    }
}

@Composable
private fun CollageReorderCard(
    selectedProducts: List<KazitaProduct>,
    pages: List<List<KazitaProduct>>,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val itemBounds = remember { mutableStateMapOf<Int, Rect>() }
    var draggingIdx by remember { mutableIntStateOf(-1) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    // Map global sequential index across pages cleanly
    val pageRanges = remember(pages) {
        var cursor = 0
        pages.mapIndexed { pageIdx, list ->
            val start = cursor
            cursor += list.size
            Triple(pageIdx, start, list)
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, brand.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("social_post_reorder_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.social_post_reorder_title),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            pageRanges.forEach { (pageIdx, startOffset, pageItems) ->
                if (pages.size > 1) {
                    Text(
                        text = stringResource(R.string.social_post_reorder_page_header, pageIdx + 1, pages.size),
                        color = brand.accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                pageItems.forEachIndexed { localIdx, prod ->
                    val globalIdx = startOffset + localIdx
                    val isDragging = draggingIdx == globalIdx
                    Surface(
                        color = if (isDragging) brand.accent.copy(alpha = 0.14f) else brand.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isDragging) brand.accent else brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(0, if (isDragging) dragOffsetY.roundToInt() else 0) }
                            .onGloballyPositioned { coords ->
                                itemBounds[globalIdx] = coords.boundsInWindow()
                            }
                            .pointerInput(globalIdx, selectedProducts.size) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingIdx = globalIdx
                                        dragOffsetY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY += dragAmount.y
                                        val currentRect = itemBounds[draggingIdx] ?: return@detectDragGesturesAfterLongPress
                                        val pointerY = currentRect.center.y + dragOffsetY
                                        val targetEntry = itemBounds.entries.firstOrNull { (idx, rect) ->
                                            idx != draggingIdx && pointerY in rect.top..rect.bottom
                                        }
                                        if (targetEntry != null) {
                                            val from = draggingIdx
                                            val to = targetEntry.key
                                            onMove(from, to)
                                            draggingIdx = to
                                            dragOffsetY = 0f
                                        }
                                    },
                                    onDragEnd = {
                                        draggingIdx = -1
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = {
                                        draggingIdx = -1
                                        dragOffsetY = 0f
                                    }
                                )
                            }
                            .testTag("social_reorder_row_${prod.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DragIndicator,
                                contentDescription = "Arrastrar",
                                tint = brand.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${globalIdx + 1}.",
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = prod.name,
                                color = brand.textPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { if (globalIdx > 0) onMove(globalIdx, globalIdx - 1) },
                                enabled = globalIdx > 0,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = "Subir",
                                    tint = if (globalIdx > 0) brand.primaryContent else brand.textMuted.copy(alpha = 0.35f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { if (globalIdx < selectedProducts.lastIndex) onMove(globalIdx, globalIdx + 1) },
                                enabled = globalIdx < selectedProducts.lastIndex,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = "Bajar",
                                    tint = if (globalIdx < selectedProducts.lastIndex) brand.primaryContent else brand.textMuted.copy(alpha = 0.35f),
                                    modifier = Modifier.size(18.dp)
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
private fun SocialPostLivePreviewBox(
    store: StoreSummary,
    pageProducts: List<KazitaProduct>,
    pageIndex: Int,
    totalPages: Int,
    prefs: SocialPostPreferences,
    catalogUrl: String,
    contactWhatsapp: String,
    hiddenPriceIds: Set<String>,
    offerOverrides: Map<String, ProductOffer>,
    promoBadgesByProductId: Map<String, String> = emptyMap(),
    featuredPromoBanner: String = ""
) {
    val format = prefs.format()
    val template = prefs.template()
    val aspectRatio = format.widthPx.toFloat() / format.heightPx.toFloat()
    val storePrimary = Color(store.primaryColorHex)
    val storeAccent = Color(store.accentColorHex)

    val bgBrush = when (template) {
        SocialPostTemplate.CLASICA -> Brush.linearGradient(listOf(Color(0xFFF8FAFC), storePrimary.copy(alpha = 0.14f)))
        SocialPostTemplate.MODERNA -> Brush.linearGradient(listOf(Color.White, Color(0xFFF1F5F9)))
        SocialPostTemplate.OSCURA -> Brush.linearGradient(listOf(Color(0xFF090D16), Color(0xFF1E293B)))
        SocialPostTemplate.VIBRANTE -> Brush.linearGradient(listOf(storePrimary, storeAccent))
    }
    val titleColor = if (template == SocialPostTemplate.OSCURA || template == SocialPostTemplate.VIBRANTE) Color.White else Color(0xFF0F172A)
    val subtitleColor = if (template == SocialPostTemplate.OSCURA || template == SocialPostTemplate.VIBRANTE) Color.White.copy(alpha = 0.86f) else Color(0xFF475569)
    val spec = resolveCollageGridForPage(
        itemCount = pageProducts.size,
        format = format,
        chosenOption = prefs.gridOption()
    )
    val qrPreviewBmp = remember(prefs.includeQr, prefs.fillEmptyWithBrand, catalogUrl) {
        if ((prefs.includeQr || prefs.fillEmptyWithBrand) && catalogUrl.isNotBlank()) {
            SocialPostGenerator.createQrCodeBitmap(catalogUrl, sizePx = 140)?.asImageBitmap()
        } else null
    }
    val cleanStoreName = store.name.trim().ifBlank { "Kazita" }
    val showStamp = !store.kazitaBrandHidden

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio.coerceIn(0.55f, 1.1f))
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(1.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(
                horizontal = 10.dp,
                vertical = if (format == SocialPostFormat.STORY_9_16) 16.dp else 10.dp
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header (preserved)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (template == SocialPostTemplate.VIBRANTE) Color.White else storePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            if (store.customLogoUri.isNotBlank()) {
                                AsyncImage(
                                    model = store.customLogoUri,
                                    contentDescription = cleanStoreName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = cleanStoreName.firstOrNull()?.uppercaseChar()?.toString() ?: "K",
                                    color = if (template == SocialPostTemplate.VIBRANTE) storePrimary else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        Column {
                            Text(
                                text = cleanStoreName,
                                color = titleColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = prefs.headline.trim().ifBlank { "Disponibles ahora" },
                                color = subtitleColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (totalPages > 1) {
                        Surface(color = storeAccent, shape = RoundedCornerShape(999.dp)) {
                            Text(
                                text = "Parte ${pageIndex + 1} de $totalPages",
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (prefs.promoValidity.isNotBlank()) {
                    Text(
                        text = "🗓️ ${prefs.promoValidity.trim()}",
                        color = if (template == SocialPostTemplate.OSCURA) Color(0xFFFDE68A) else storeAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (featuredPromoBanner.isNotBlank()) {
                    Surface(
                        color = Color(0xFF0F766E),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🔥 $featuredPromoBanner",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Middle: Tight Collage Box centered cleanly between Header & Footer
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                val density = LocalDensity.current
                val availW = with(density) { maxWidth.toPx() }
                val availH = with(density) { maxHeight.toPx() }
                val frame = computeCollageFrame(availW, availH, spec.columns, spec.rows)
                val collageW = with(density) { frame.width.toDp() }
                val collageH = with(density) { frame.height.toDp() }

                val collageShape = RoundedCornerShape(10.dp)
                val dividerDark = Color(0xFF111827)

                Box(
                    modifier = Modifier
                        .size(width = collageW, height = collageH)
                        .clip(collageShape)
                        .border(1.2.dp, dividerDark, collageShape)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        for (r in 0 until spec.rows) {
                            val rowStartIdx = r * spec.columns
                            val rowItems = if (rowStartIdx < pageProducts.size) {
                                pageProducts.subList(rowStartIdx, minOf(rowStartIdx + spec.columns, pageProducts.size))
                            } else emptyList()

                            if (rowItems.isEmpty() && prefs.fillEmptyWithBrand) {
                                // Merge remaining empty rows into 1 big brand cell
                                if (r == (pageProducts.size + spec.columns - 1) / spec.columns) {
                                    val remainingRows = spec.rows - r
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(remainingRows.toFloat())
                                    ) {
                                        PreviewBrandFillerCell(
                                            store = store,
                                            cleanStoreName = cleanStoreName,
                                            contactWhatsapp = contactWhatsapp,
                                            includePhone = prefs.includePhone,
                                            qrBitmap = qrPreviewBmp
                                        )
                                    }
                                    break
                                }
                            } else {
                                if (r > 0) {
                                    HorizontalDivider(thickness = 1.dp, color = dividerDark)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    for (c in 0 until spec.columns) {
                                        if (c < rowItems.size) {
                                            if (c > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxHeight()
                                                        .width(1.dp)
                                                        .background(dividerDark)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            ) {
                                                PreviewCollageProductCell(
                                                    store = store,
                                                    cleanStoreName = cleanStoreName,
                                                    product = rowItems[c],
                                                    prefs = prefs,
                                                    hiddenPrice = rowItems[c].id in hiddenPriceIds,
                                                    overrideOffer = offerOverrides[rowItems[c].id],
                                                    promoBadge = promoBadgesByProductId[rowItems[c].id].orEmpty(),
                                                    compact = spec.columns >= 3 || spec.rows >= 3
                                                )
                                            }
                                        } else if (prefs.fillEmptyWithBrand) {
                                            val spanCols = spec.columns - c
                                            if (c > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxHeight()
                                                        .width(1.dp)
                                                        .background(dividerDark)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(spanCols.toFloat())
                                                    .fillMaxHeight()
                                            ) {
                                                PreviewBrandFillerCell(
                                                    store = store,
                                                    cleanStoreName = cleanStoreName,
                                                    contactWhatsapp = contactWhatsapp,
                                                    includePhone = prefs.includePhone,
                                                    qrBitmap = qrPreviewBmp
                                                )
                                            }
                                            break
                                        } else {
                                            if (c > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxHeight()
                                                        .width(1.dp)
                                                        .background(dividerDark)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .background(storePrimary.copy(alpha = 0.08f))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Diagonal pattern preview overlay
                    if (prefs.diagonalWatermark) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            rotate(-28f, pivot = center) {
                                val stepY = 44.dp.toPx()
                                val stepX = 76.dp.toPx()
                                var y = -size.height * 0.4f
                                while (y < size.height * 1.4f) {
                                    var x = -size.width * 0.4f
                                    while (x < size.width * 1.4f) {
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.12f),
                                            radius = 2.dp.toPx(),
                                            center = Offset(x, y)
                                        )
                                        x += stepX
                                    }
                                    y += stepY
                                }
                            }
                        }
                    }
                }
            }

            // Optional discount code strip + Footer (preserved + >=15% QR + H6 badge)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (prefs.promoCodeNote.isNotBlank()) {
                    Surface(
                        color = storeAccent,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🏷️ ${prefs.promoCodeNote.trim()}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Surface(
                    color = if (template == SocialPostTemplate.MODERNA || template == SocialPostTemplate.OSCURA) Color(0xFF0F172A) else storePrimary,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = prefs.ctaText.trim().ifBlank { "Consultá por WhatsApp 📲" },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (prefs.includePhone && contactWhatsapp.isNotBlank()) {
                                Text(
                                    text = "WhatsApp: $contactWhatsapp",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 9.sp,
                                    maxLines = 1
                                )
                            }
                            if (prefs.includeLink && catalogUrl.isNotBlank()) {
                                Text(
                                    text = catalogUrl.removePrefix("https://").removePrefix("http://"),
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 8.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (showStamp) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.made_with_kazita_stamp),
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        if (prefs.includeQr) {
                            if (qrPreviewBmp != null) {
                                Surface(color = Color.White, shape = RoundedCornerShape(6.dp)) {
                                    Image(
                                        bitmap = qrPreviewBmp,
                                        contentDescription = "QR del catálogo",
                                        modifier = Modifier
                                            .padding(3.dp)
                                            .size(46.dp)
                                    )
                                }
                            } else {
                                Icon(Icons.Default.QrCode2, contentDescription = "QR", tint = Color.White, modifier = Modifier.size(38.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewCollageProductCell(
    store: StoreSummary,
    cleanStoreName: String,
    product: KazitaProduct,
    prefs: SocialPostPreferences,
    hiddenPrice: Boolean,
    overrideOffer: ProductOffer?,
    promoBadge: String = "",
    compact: Boolean
) {
    val storePrimary = Color(store.primaryColorHex)
    val storeAccent = Color(store.accentColorHex)
    val eff = product.resolveEffectivePriceWithOverride(overrideOffer)
    val stockBadge = resolveSocialStockBadgeText(product, prefs.stockDisplay())
    val showPrice = prefs.showPrices && !hiddenPrice && eff.effectivePrice > 0.0
    val showName = prefs.showNames && product.name.isNotBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(storePrimary.copy(alpha = 0.14f))
    ) {
        if (product.photoUrl.isNotBlank()) {
            AsyncImage(
                model = product.photoUrl,
                contentDescription = product.name,
                contentScale = if (prefs.photoFraming() == SocialPhotoFraming.FIT) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(storePrimary.copy(alpha = 0.30f), storePrimary.copy(alpha = 0.10f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                    color = storePrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 20.sp else 26.sp
                )
            }
        }

        if (product.stock <= 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
        }

        // Bottom dark gradient
        if (showName || showPrice) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.48f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.64f))
                        )
                    )
            )
        }

        // Stock badge + Promo badge top-left
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (!stockBadge.isNullOrBlank()) {
                val bg = when {
                    stockBadge.equals("Agotado", ignoreCase = true) -> Color(0xFFDC2626)
                    stockBadge.contains("Últimas", ignoreCase = true) -> Color(0xFFF59E0B)
                    stockBadge.contains("encargo", ignoreCase = true) -> Color(0xFF0F766E)
                    else -> Color(0xFF065F46)
                }
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = stockBadge,
                        color = Color.White,
                        fontSize = if (compact) 6.5.sp else 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
            if (promoBadge.isNotBlank()) {
                Surface(
                    color = Color(0xFF0F766E),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = promoBadge,
                        color = Color.White,
                        fontSize = if (compact) 6.5.sp else 7.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }

        // Offer % badge top-right
        if (eff.hasActiveOffer) {
            Surface(
                color = Color(0xFFDC2626),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Text(
                    text = "-${eff.discountPercent}%",
                    color = Color.White,
                    fontSize = if (compact) 7.sp else 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }

        // H5 per-cell watermark in collision-free corner
        if (prefs.watermarkEnabled) {
            val wmCorner = chooseWatermarkCorner(
                hasStockTopLeft = !stockBadge.isNullOrBlank() || promoBadge.isNotBlank(),
                hasOfferTopRight = eff.hasActiveOffer,
                hasPriceBottomRight = showPrice,
                hasNameBottom = showName
            )
            val wmAlign = when (wmCorner) {
                WatermarkCorner.TOP_RIGHT -> Alignment.TopEnd
                WatermarkCorner.TOP_LEFT -> Alignment.TopStart
                WatermarkCorner.BOTTOM_LEFT -> Alignment.BottomStart
                WatermarkCorner.BOTTOM_RIGHT -> Alignment.BottomEnd
            }
            val topExtra = if ((wmCorner == WatermarkCorner.TOP_RIGHT && eff.hasActiveOffer) ||
                (wmCorner == WatermarkCorner.TOP_LEFT && !stockBadge.isNullOrBlank())
            ) 18.dp else 4.dp

            Surface(
                color = Color.Black.copy(alpha = 0.35f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(wmAlign)
                    .padding(start = 4.dp, end = 4.dp, top = topExtra, bottom = 4.dp)
                    .alpha(prefs.clampedWatermarkOpacity())
            ) {
                Text(
                    text = cleanStoreName.take(10),
                    color = Color.White,
                    fontSize = if (prefs.watermarkSize() == SocialWatermarkSize.MEDIUM) 7.5.sp else 6.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }

        // Bottom row: Name (left) + Price Tag (right)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            if (showName) {
                Text(
                    text = product.name,
                    color = Color.White,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 7.5.sp else 9.sp,
                        lineHeight = if (compact) 9.sp else 10.5.sp,
                        shadow = Shadow(color = Color.Black, offset = Offset(0f, 1f), blurRadius = 3f)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = if (showPrice) 3.dp else 0.dp)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (showPrice) {
                val tagColor = if (eff.hasActiveOffer) Color(0xFFDC2626) else storeAccent
                val tagShape = when (prefs.priceTagStyle()) {
                    SocialPriceTagStyle.TAG -> RoundedCornerShape(topStart = 2.dp, bottomStart = 2.dp, topEnd = 5.dp, bottomEnd = 5.dp)
                    SocialPriceTagStyle.PILL -> RoundedCornerShape(999.dp)
                    SocialPriceTagStyle.CIRCLE -> CircleShape
                }
                Surface(
                    color = tagColor,
                    shape = tagShape,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(
                            horizontal = if (prefs.priceTagStyle() == SocialPriceTagStyle.CIRCLE) 6.dp else 5.dp,
                            vertical = if (prefs.priceTagStyle() == SocialPriceTagStyle.CIRCLE) 4.dp else 2.dp
                        )
                    ) {
                        if (eff.hasActiveOffer) {
                            Text(
                                text = formatCurrency(eff.basePrice),
                                color = Color.White.copy(alpha = 0.86f),
                                fontSize = if (compact) 5.5.sp else 6.5.sp,
                                textDecoration = TextDecoration.LineThrough,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = formatCurrency(eff.effectivePrice),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compact) 7.5.sp else 9.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewBrandFillerCell(
    store: StoreSummary,
    cleanStoreName: String,
    contactWhatsapp: String,
    includePhone: Boolean,
    qrBitmap: androidx.compose.ui.graphics.ImageBitmap?
) {
    val storePrimary = Color(store.primaryColorHex)
    val storeAccent = Color(store.accentColorHex)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(storePrimary, storePrimary.copy(alpha = 0.85f)))
            )
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cleanStoreName.firstOrNull()?.uppercaseChar()?.toString() ?: "K",
                    color = storePrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
            Text(
                text = cleanStoreName,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.social_post_consultanos),
                color = storeAccent.copy(alpha = 0.95f),
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp
            )
            if (includePhone && contactWhatsapp.isNotBlank()) {
                Text(
                    text = contactWhatsapp,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 7.sp,
                    maxLines = 1
                )
            }
            if (qrBitmap != null) {
                Surface(color = Color.White, shape = RoundedCornerShape(4.dp)) {
                    Image(
                        bitmap = qrBitmap,
                        contentDescription = "QR",
                        modifier = Modifier.padding(2.dp).size(22.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineSocialOfferDialog(
    product: KazitaProduct,
    initialOffer: ProductOffer?,
    onDismiss: () -> Unit,
    onApply: (offer: ProductOffer?, saveToCatalog: Boolean) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val stateKey = "${product.id}|${initialOffer?.type.orEmpty()}|${initialOffer?.value ?: 0.0}"
    var enabled by rememberSaveable(stateKey) { mutableStateOf(initialOffer != null) }
    var typeName by rememberSaveable(stateKey) { mutableStateOf((initialOffer?.offerType() ?: ProductOfferType.PERCENT).name) }
    val type = runCatching { ProductOfferType.valueOf(typeName) }.getOrDefault(ProductOfferType.PERCENT)
    var valueText by rememberSaveable(stateKey) {
        mutableStateOf(initialOffer?.value?.takeIf { it > 0.0 }?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "10")
    }
    var labelText by rememberSaveable(stateKey) { mutableStateOf(initialOffer?.label.orEmpty()) }
    var durationDays by rememberSaveable(stateKey) { mutableIntStateOf(0) }
    var saveToCatalog by rememberSaveable(stateKey) { mutableStateOf(false) }

    val parsedVal = valueText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val endsAtMs = if (durationDays > 0) System.currentTimeMillis() + durationDays.toLong() * 86_400_000L else (initialOffer?.endsAtMs ?: 0L)
    val candidateOffer = if (enabled && parsedVal > 0.0) {
        ProductOffer(
            type = type.name,
            value = parsedVal,
            endsAtMs = if (durationDays == 0) 0L else endsAtMs,
            label = labelText.trim()
        )
    } else null
    val previewEff = resolveEffectivePriceForOffer(product.salePrice, candidateOffer)

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Oferta: ${product.name}",
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary,
                fontSize = 16.sp
            )
        },
        content = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.offer_enable_toggle), color = brand.textPrimary, fontWeight = FontWeight.SemiBold)
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }

            if (enabled) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProductOfferType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { typeName = t.name },
                            label = { Text(t.label, fontSize = 11.5.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it },
                    label = { Text(stringResource(R.string.offer_value_label)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewOnFocus()
                )

                OutlinedTextField(
                    value = labelText,
                    onValueChange = { labelText = it.take(32) },
                    label = { Text(stringResource(R.string.offer_label_hint)) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewOnFocus()
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0 to "Sin límite", 1 to "24 hs", 3 to "3 días", 7 to "7 días").forEach { (d, lbl) ->
                        FilterChip(
                            selected = durationDays == d,
                            onClick = { durationDays = d },
                            label = { Text(lbl, fontSize = 11.sp) }
                        )
                    }
                }

                if (previewEff.hasActiveOffer) {
                    Text(
                        text = stringResource(
                            R.string.offer_preview_result,
                            formatCurrency(previewEff.basePrice),
                            formatCurrency(previewEff.effectivePrice),
                            previewEff.discountPercent
                        ),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.offer_invalid_error),
                        color = brand.errorRed,
                        fontSize = 12.sp
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { saveToCatalog = false },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = !saveToCatalog, onClick = { saveToCatalog = false })
                    Text(stringResource(R.string.social_post_offer_scope_post_only), fontSize = 12.5.sp, color = brand.textPrimary)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { saveToCatalog = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = saveToCatalog, onClick = { saveToCatalog = true })
                    Text(stringResource(R.string.social_post_offer_scope_save_catalog), fontSize = 12.5.sp, color = brand.textPrimary)
                }
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    val offerToApply = if (!enabled) null else if (previewEff.hasActiveOffer) candidateOffer else return@Button
                    onApply(offerToApply, saveToCatalog)
                },
                enabled = !enabled || previewEff.hasActiveOffer,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Aplicar", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    )
}

private fun samplePreviewStore(hiddenBrand: Boolean = false) = StoreSummary(
    id = "preview_store",
    storeCode = "MS4K9R",
    name = "Moda Sur",
    kazitaBrandHidden = hiddenBrand
)

private fun samplePreviewProducts(count: Int): List<KazitaProduct> = (1..count).map { idx ->
    KazitaProduct(
        id = "prev_$idx",
        storeId = "preview_store",
        name = when (idx) {
            1 -> "Remera Oversize Algodón"
            2 -> "Buzo Friza Invierno"
            3 -> "Gorra Bordada Urbana"
            else -> "Producto Colección #$idx"
        },
        salePrice = 9500.0 + idx * 1500.0,
        stock = if (idx == 5) 0 else if (idx == 2) 1 else 6,
        minStock = 2,
        allowPreOrderWithoutStock = idx == 5,
        offer = if (idx == 2 || idx == 4) ProductOffer(type = ProductOfferType.PERCENT.name, value = 20.0) else null
    )
}

@Preview(showBackground = true, widthDp = 380, name = "Collage 1 producto")
@Composable
private fun SocialCollagePreview1() {
    KazitaTheme {
        SocialPostLivePreviewBox(
            store = samplePreviewStore(),
            pageProducts = samplePreviewProducts(1),
            pageIndex = 0,
            totalPages = 1,
            prefs = SocialPostPreferences(formatName = SocialPostFormat.SQUARE_1_1.name),
            catalogUrl = "https://leonelizondo16.github.io/Kazita/catalogo.html?tienda=MS4K9R",
            contactWhatsapp = "+5491155551234",
            hiddenPriceIds = emptySet(),
            offerOverrides = emptyMap()
        )
    }
}

@Preview(showBackground = true, widthDp = 380, name = "Collage 4 productos con oferta y sin precio")
@Composable
private fun SocialCollagePreview4() {
    KazitaTheme {
        SocialPostLivePreviewBox(
            store = samplePreviewStore(),
            pageProducts = samplePreviewProducts(4),
            pageIndex = 0,
            totalPages = 1,
            prefs = SocialPostPreferences(
                formatName = SocialPostFormat.PORTRAIT_4_5.name,
                gridOptionName = SocialPostGridOption.GRID_2X2.name,
                priceTagStyleName = SocialPriceTagStyle.TAG.name
            ),
            catalogUrl = "https://leonelizondo16.github.io/Kazita/catalogo.html?tienda=MS4K9R",
            contactWhatsapp = "+5491155551234",
            hiddenPriceIds = setOf("prev_3"),
            offerOverrides = emptyMap()
        )
    }
}

@Preview(showBackground = true, widthDp = 380, name = "Collage 6 productos Estado con relleno de marca")
@Composable
private fun SocialCollagePreview6WithBrandFiller() {
    KazitaTheme {
        SocialPostLivePreviewBox(
            store = samplePreviewStore(),
            pageProducts = samplePreviewProducts(7),
            pageIndex = 0,
            totalPages = 2,
            prefs = SocialPostPreferences(
                formatName = SocialPostFormat.STORY_9_16.name,
                gridOptionName = SocialPostGridOption.GRID_2X4.name,
                priceTagStyleName = SocialPriceTagStyle.PILL.name
            ),
            catalogUrl = "https://leonelizondo16.github.io/Kazita/catalogo.html?tienda=MS4K9R",
            contactWhatsapp = "+5491155551234",
            hiddenPriceIds = emptySet(),
            offerOverrides = emptyMap()
        )
    }
}

@Preview(showBackground = true, widthDp = 380, name = "Collage 9 productos Sello redondo")
@Composable
private fun SocialCollagePreview9() {
    KazitaTheme {
        SocialPostLivePreviewBox(
            store = samplePreviewStore(hiddenBrand = true),
            pageProducts = samplePreviewProducts(9),
            pageIndex = 0,
            totalPages = 1,
            prefs = SocialPostPreferences(
                formatName = SocialPostFormat.SQUARE_1_1.name,
                gridOptionName = SocialPostGridOption.GRID_3X3.name,
                priceTagStyleName = SocialPriceTagStyle.CIRCLE.name,
                diagonalWatermark = true
            ),
            catalogUrl = "https://leonelizondo16.github.io/Kazita/catalogo.html?tienda=MS4K9R",
            contactWhatsapp = "+5491155551234",
            hiddenPriceIds = emptySet(),
            offerOverrides = emptyMap()
        )
    }
}
