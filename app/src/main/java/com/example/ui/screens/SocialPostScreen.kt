package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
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
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.KazitaProduct
import com.example.data.model.ProductOffer
import com.example.data.model.ProductOfferType
import com.example.data.model.SocialPostFormat
import com.example.data.model.SocialPostPreferences
import com.example.data.model.SocialPostTemplate
import com.example.data.model.SocialStockDisplay
import com.example.data.model.StoreSummary
import com.example.data.model.buildSocialPostWhatsappText
import com.example.data.model.chunkSocialPostPages
import com.example.data.model.computeSocialPostGridSpec
import com.example.data.model.formatCurrency
import com.example.data.model.resolveEffectivePriceForOffer
import com.example.data.model.resolveSocialStockBadgeText
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.SocialPostGenerator
import com.example.util.SocialPostRenderRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialPostScreen(
    viewModel: KazitaViewModel,
    preselectedProductIds: List<String> = emptyList(),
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
    val savedPrefs by viewModel.socialPostPrefs.collectAsState()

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
            .take(12)
        mutableStateOf(
            if (validPre.isNotEmpty()) validPre
            else products.filter { it.active && it.visible && it.stock > 0 }.take(4).map { it.id }
        )
    }

    val hiddenPriceIds = remember { mutableStateMapOf<String, Boolean>() }
    val postOfferOverrides = remember { mutableStateMapOf<String, ProductOffer>() }
    var offerEditingProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var previewPageIdx by remember { mutableIntStateOf(0) }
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
        selectedIds.mapNotNull { id -> visibleProducts.firstOrNull { it.id == id } }.take(12)
    }
    val pages = remember(selectedProducts) {
        chunkSocialPostPages(selectedProducts, maxTotal = 12, maxPerPage = 9)
    }
    LaunchedEffect(pages.size) {
        if (previewPageIdx >= pages.size) {
            previewPageIdx = (pages.size - 1).coerceAtLeast(0)
        }
    }
    val hasOutOfStockSelected = selectedProducts.any { it.stock <= 0 }
    val catalogUrl = remember(store, activeMember) {
        store?.let { viewModel.buildPublicCatalogUrl(it, activeMember) }.orEmpty()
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

        // 1. Live Preview Card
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
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                pages.indices.forEach { idx ->
                                    FilterChip(
                                        selected = previewPageIdx == idx,
                                        onClick = { previewPageIdx = idx },
                                        label = { Text("Parte ${idx + 1}/${pages.size}", fontSize = 11.5.sp) }
                                    )
                                }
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
                        val pageProducts = pages.getOrElse(previewPageIdx) { selectedProducts }
                        SocialPostLivePreviewBox(
                            store = store!!,
                            pageProducts = pageProducts,
                            pageIndex = previewPageIdx,
                            totalPages = pages.size,
                            prefs = prefs,
                            catalogUrl = catalogUrl,
                            contactWhatsapp = activeMember?.whatsappPhone.orEmpty(),
                            hiddenPriceIds = hiddenPriceIds.filterValues { it }.keys,
                            offerOverrides = postOfferOverrides
                        )
                    }

                    // Export Action Row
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
                                            offerOverrides = postOfferOverrides.toMap()
                                        )
                                        val files = SocialPostGenerator.generateSocialPostFiles(context, req)
                                        val caption = buildSocialPostWhatsappText(
                                            storeName = st.name,
                                            products = selectedProducts,
                                            catalogUrl = catalogUrl,
                                            showPrices = prefs.showPrices,
                                            promoCodeNote = prefs.promoCodeNote,
                                            offerOverrides = postOfferOverrides.toMap()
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
                                            offerOverrides = postOfferOverrides.toMap()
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
                                                offerOverrides = postOfferOverrides.toMap()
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
                                offerOverrides = postOfferOverrides.toMap()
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

        // 2. Design & Text Customization Options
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

        // 3. Product Multi-Selector (1..12)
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

                    if (selectedProducts.size > 9) {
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
                            modifier = Modifier.fillMaxWidth().testTag("social_post_out_of_stock_warning")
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
                                    } else if (selectedIds.size < 12) {
                                        selectedIds + prod.id
                                    } else {
                                        viewModel.notifyFeedbackMessage("Podés elegir hasta 12 productos por publicación.")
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
private fun SocialPostLivePreviewBox(
    store: StoreSummary,
    pageProducts: List<KazitaProduct>,
    pageIndex: Int,
    totalPages: Int,
    prefs: SocialPostPreferences,
    catalogUrl: String,
    contactWhatsapp: String,
    hiddenPriceIds: Set<String>,
    offerOverrides: Map<String, ProductOffer>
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
    val cardBg = if (template == SocialPostTemplate.OSCURA) Color(0xFF1E293B) else Color.White
    val cardBodyColor = if (template == SocialPostTemplate.OSCURA) Color.White else Color(0xFF0F172A)
    val priceColor = when (template) {
        SocialPostTemplate.OSCURA -> Color(0xFF34D399)
        SocialPostTemplate.MODERNA -> storeAccent
        else -> storePrimary
    }

    val spec = computeSocialPostGridSpec(pageProducts.size)
    val qrPreviewBmp = remember(prefs.includeQr, catalogUrl) {
        if (prefs.includeQr && catalogUrl.isNotBlank()) {
            SocialPostGenerator.createQrCodeBitmap(catalogUrl, sizePx = 128)?.asImageBitmap()
        } else null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio.coerceIn(0.55f, 1.1f))
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(1.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(
                horizontal = 12.dp,
                vertical = if (format == SocialPostFormat.STORY_9_16) 18.dp else 12.dp
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                            Text(
                                text = store.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "K",
                                color = if (template == SocialPostTemplate.VIBRANTE) storePrimary else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                        Column {
                            Text(
                                text = store.name.trim().ifBlank { "Kazita" },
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
            }

            // Product Grid
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val rows = pageProducts.chunked(spec.columns)
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { prod ->
                            val eff = prod.resolveEffectivePriceWithOverride(offerOverrides[prod.id])
                            val stockBadge = resolveSocialStockBadgeText(prod, prefs.stockDisplay())
                            Surface(
                                color = cardBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.8.dp, Color.Black.copy(alpha = 0.08f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(storePrimary.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (prod.photoUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = prod.photoUrl,
                                                contentDescription = prod.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Text(
                                                text = prod.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                                color = if (template == SocialPostTemplate.OSCURA) Color.White else storePrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp
                                            )
                                        }
                                        if (eff.hasActiveOffer) {
                                            Surface(
                                                color = storeAccent,
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(4.dp)
                                            ) {
                                                Text(
                                                    text = "-${eff.discountPercent}%",
                                                    color = Color.White,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        if (!stockBadge.isNullOrBlank()) {
                                            Surface(
                                                color = if (stockBadge.contains("Últimas")) Color(0xFFFEF3C7) else Color(0xFFECFDF5),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(4.dp)
                                            ) {
                                                Text(
                                                    text = stockBadge,
                                                    color = if (stockBadge.contains("Últimas")) Color(0xFFB45309) else Color(0xFF047857),
                                                    fontSize = 7.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = prod.name,
                                        color = cardBodyColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (spec.columns >= 3) 9.sp else 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (prefs.showPrices && prod.id !in hiddenPriceIds) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = formatCurrency(eff.effectivePrice),
                                                color = priceColor,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = if (spec.columns >= 3) 9.5.sp else 11.5.sp,
                                                maxLines = 1
                                            )
                                            if (eff.hasActiveOffer) {
                                                Text(
                                                    text = formatCurrency(eff.basePrice),
                                                    color = Color(0xFF94A3B8),
                                                    fontSize = 8.5.sp,
                                                    textDecoration = TextDecoration.LineThrough,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        repeat(spec.columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Optional code strip + Footer CTA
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
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(
                    color = if (template == SocialPostTemplate.MODERNA || template == SocialPostTemplate.OSCURA) Color(0xFF0F172A) else storePrimary,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prefs.ctaText.trim().ifBlank { "Consultá por WhatsApp 📲" },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (prefs.includePhone && contactWhatsapp.isNotBlank()) {
                                Text(
                                    text = "WhatsApp: $contactWhatsapp",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 9.5.sp,
                                    maxLines = 1
                                )
                            }
                            if (prefs.includeLink && catalogUrl.isNotBlank()) {
                                Text(
                                    text = catalogUrl.removePrefix("https://").removePrefix("http://"),
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 8.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (prefs.includeQr) {
                            if (qrPreviewBmp != null) {
                                Surface(color = Color.White, shape = RoundedCornerShape(6.dp)) {
                                    Image(
                                        bitmap = qrPreviewBmp,
                                        contentDescription = "QR del catálogo",
                                        modifier = Modifier.padding(3.dp).size(36.dp)
                                    )
                                }
                            } else {
                                Icon(Icons.Default.QrCode2, contentDescription = "QR", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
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
    var durationDays by rememberSaveable(stateKey) { mutableIntStateOf(0) } // 0 = sin limite, 1 = hoy, 3 = 3d, 7 = 7d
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
