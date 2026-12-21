package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.Coil
import coil.request.ImageRequest
import coil.request.SuccessResult
import android.graphics.drawable.BitmapDrawable
import com.example.R
import com.example.data.model.BRANDING_OPACITY_MAX_PERCENT
import com.example.data.model.BRANDING_OPACITY_MIN_PERCENT
import com.example.data.model.BRANDING_SIZE_MAX_PERCENT
import com.example.data.model.BRANDING_SIZE_MIN_PERCENT
import com.example.data.model.BrandingAnchor9
import com.example.data.model.BrandingMode
import com.example.data.model.BrandingPlacementRect
import com.example.data.model.BrandingPreset
import com.example.data.model.LogoBackground
import com.example.data.model.LogoBorderColorMode
import com.example.data.model.LogoColorVariant
import com.example.data.model.LogoShape
import com.example.data.model.LogoSizeQualityReport
import com.example.data.model.MAX_BRANDING_PHRASE_CHARS
import com.example.data.model.StoreBrandingConfig
import com.example.data.model.WatermarkScope
import com.example.data.model.computeCenterSealAnchor
import com.example.data.model.computePlacementRectFromPercent
import com.example.data.model.snapBrandingPercent
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.LogoBrandingProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

private enum class BrandingPreviewBg(val labelRes: Int) {
    LIGHT(R.string.branding_bg_light),
    DARK(R.string.branding_bg_dark),
    PRODUCT(R.string.branding_bg_product),
    SAMPLE(R.string.branding_bg_sample)
}

private enum class BrandingPreviewFormat(val labelRes: Int, val aspect: Float) {
    STORY(R.string.branding_fmt_story, 9f / 16f),
    SQUARE(R.string.branding_fmt_square, 1f),
    VERTICAL(R.string.branding_fmt_vertical, 4f / 5f)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrandingScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val savedBranding by viewModel.activeStoreBranding.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    val activeStore = store
    val storePrimaryInt = remember(activeStore?.primaryColorHex) {
        activeStore?.primaryColorHex?.toInt() ?: AndroidColor.parseColor("#065F46")
    }
    val storeAccentInt = remember(activeStore?.accentColorHex) {
        activeStore?.accentColorHex?.toInt() ?: AndroidColor.parseColor("#D97706")
    }

    var draft by remember(activeStore?.id) {
        mutableStateOf(
            if (activeStore != null && savedBranding.storeId == activeStore.id) savedBranding
            else if (activeStore != null) viewModel.effectiveBrandingForStore(activeStore)
            else savedBranding
        )
    }
    var hydrated by remember(activeStore?.id) { mutableStateOf(false) }
    LaunchedEffect(savedBranding, activeStore?.id) {
        if (!hydrated && activeStore != null && savedBranding.storeId == activeStore.id) {
            draft = savedBranding
            hydrated = true
        }
    }
    LaunchedEffect(activeStore?.id) {
        viewModel.refreshLocalBrandingForActiveStore()
    }

    var previewBg by remember { mutableStateOf(BrandingPreviewBg.SAMPLE) }
    var previewFormat by remember { mutableStateOf(BrandingPreviewFormat.SQUARE) }
    var activeVerticalGuide by remember { mutableStateOf<Float?>(null) }
    var activeHorizontalGuide by remember { mutableStateOf<Float?>(null) }
    var logoQualityWarning by remember { mutableStateOf<LogoSizeQualityReport?>(null) }
    var processedWatermarkBmp by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkLogoLum by remember { mutableStateOf(0.5) }
    var productPhotoBmp by remember { mutableStateOf<Bitmap?>(null) }
    var pickTarget by remember { mutableStateOf("watermark") }

    val fallbackStoreLogo = activeStore?.customLogoUri.orEmpty()
    val firstProductPhoto = remember(products) {
        products.firstOrNull { !it.deleted && it.active && it.photoUrl.isNotBlank() }?.photoUrl.orEmpty()
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val uriStr = uri.toString()
            draft = when (pickTarget) {
                "header" -> draft.copy(headerLogoUri = uriStr).markCustom()
                "filler" -> draft.copy(fillerLogoUri = uriStr).markCustom()
                else -> draft.copy(watermarkLogoUri = uriStr).markCustom()
            }
        }
    }

    fun editDraft(transform: (StoreBrandingConfig) -> StoreBrandingConfig) {
        if (!isManager) return
        draft = transform(draft).normalized()
    }

    // Load & process active watermark logo for live preview + quality check
    LaunchedEffect(
        draft.watermarkLogoUri,
        fallbackStoreLogo,
        draft.autoCropMargins,
        draft.removeWhiteBg,
        draft.whiteBgThreshold
    ) {
        val uri = draft.resolveWatermarkLogoUri(fallbackStoreLogo)
        if (uri.isBlank()) {
            processedWatermarkBmp = null
            logoQualityWarning = null
            watermarkLogoLum = 0.5
            return@LaunchedEffect
        }
        val result = withContext(Dispatchers.IO) {
            val rawPair = LogoBrandingProcessor.loadRawLogoSafely(context, uri, maxSidePx = 512)
            if (rawPair == null) return@withContext null
            val processed = LogoBrandingProcessor.processLogoBitmap(rawPair.first, rawPair.second, draft)
            if (processed.bitmap !== rawPair.first && !rawPair.first.isRecycled) {
                runCatching { rawPair.first.recycle() }
            }
            processed
        }
        if (result != null) {
            processedWatermarkBmp = result.bitmap
            logoQualityWarning = result.qualityReport
            watermarkLogoLum = result.avgLuminance
        } else {
            processedWatermarkBmp = null
            logoQualityWarning = null
        }
    }

    // Load sample store product photo when PRODUCT background is chosen
    LaunchedEffect(previewBg, firstProductPhoto) {
        if (previewBg != BrandingPreviewBg.PRODUCT || firstProductPhoto.isBlank()) {
            productPhotoBmp = null
            return@LaunchedEffect
        }
        productPhotoBmp = withContext(Dispatchers.IO) {
            runCatching {
                val loader = Coil.imageLoader(context)
                val req = ImageRequest.Builder(context)
                    .data(firstProductPhoto)
                    .size(540)
                    .allowHardware(false)
                    .build()
                val res = loader.execute(req)
                ((res as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
            }.getOrNull()
        }
    }

    // Render live preview bitmap with guides
    val previewBitmap = remember(
        draft,
        previewBg,
        previewFormat,
        processedWatermarkBmp,
        productPhotoBmp,
        activeVerticalGuide,
        activeHorizontalGuide,
        activeStore?.name,
        storePrimaryInt,
        storeAccentInt
    ) {
        renderBrandingPreviewBitmap(
            config = draft,
            bgMode = previewBg,
            format = previewFormat,
            logoBmp = processedWatermarkBmp,
            logoLum = watermarkLogoLum,
            productBmp = productPhotoBmp,
            storeName = activeStore?.name.orEmpty().ifBlank { "Mi tienda" },
            storePrimary = storePrimaryInt,
            storeAccent = storeAccentInt,
            verticalGuide = activeVerticalGuide,
            horizontalGuide = activeHorizontalGuide
        )
    }

    val minLegibleWarning = draft.isBelowMinLegibleSize(cols = 2)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .testTag("branding_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.branding_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = brand.textSecondary
            )
            if (!isManager) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = brand.surfaceVariant,
                    border = BorderStroke(1.dp, brand.border)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = brand.textSecondary)
                        Text(
                            text = stringResource(R.string.branding_seller_readonly),
                            style = MaterialTheme.typography.bodySmall,
                            color = brand.textSecondary
                        )
                    }
                }
            }
        }

        // Live Interactive Preview
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.branding_preview_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = brand.textPrimary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BrandingPreviewBg.entries.forEach { bg ->
                            FilterChip(
                                selected = previewBg == bg,
                                onClick = { previewBg = bg },
                                label = { Text(stringResource(bg.labelRes), fontSize = 12.sp) },
                                modifier = Modifier.testTag("branding_bg_${bg.name.lowercase()}")
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BrandingPreviewFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = previewFormat == fmt,
                                onClick = { previewFormat = fmt },
                                label = { Text(stringResource(fmt.labelRes), fontSize = 12.sp) },
                                modifier = Modifier.testTag("branding_fmt_${fmt.name.lowercase()}")
                            )
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val boxWidth = maxWidth.coerceAtMost(300.dp)
                        Box(
                            modifier = Modifier
                                .width(boxWidth)
                                .aspectRatio(previewFormat.aspect)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, brand.border, RoundedCornerShape(14.dp))
                                .testTag("branding_preview_box")
                                .pointerInput(isManager) {
                                    if (!isManager) return@pointerInput
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            val rx = (offset.x / size.width.coerceAtLeast(1)) * 100f
                                            val ry = (offset.y / size.height.coerceAtLeast(1)) * 100f
                                            val snap = snapBrandingPercent(rx, ry)
                                            activeVerticalGuide = snap.snappedVerticalGuide
                                            activeHorizontalGuide = snap.snappedHorizontalGuide
                                            editDraft {
                                                it.copy(
                                                    posXPercent = snap.xPercent,
                                                    posYPercent = snap.yPercent
                                                ).markCustom()
                                            }
                                        },
                                        onDragEnd = {
                                            activeVerticalGuide = null
                                            activeHorizontalGuide = null
                                        },
                                        onDragCancel = {
                                            activeVerticalGuide = null
                                            activeHorizontalGuide = null
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val rx = (change.position.x / size.width.coerceAtLeast(1)) * 100f
                                            val ry = (change.position.y / size.height.coerceAtLeast(1)) * 100f
                                            val snap = snapBrandingPercent(rx, ry)
                                            activeVerticalGuide = snap.snappedVerticalGuide
                                            activeHorizontalGuide = snap.snappedHorizontalGuide
                                            editDraft {
                                                it.copy(
                                                    posXPercent = snap.xPercent,
                                                    posYPercent = snap.yPercent
                                                ).markCustom()
                                            }
                                        }
                                    )
                                }
                        ) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.branding_preview_title),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.branding_preview_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = brand.textMuted
                    )

                    if (logoQualityWarning?.isTooSmall == true) {
                        BrandingWarningRow(stringResource(R.string.branding_warning_small_logo))
                    }
                    if (minLegibleWarning) {
                        BrandingWarningRow(stringResource(R.string.branding_warning_min_legible))
                    }
                }
            }
        }

        // Presets
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_presets)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BrandingPreset.entries.filter { it != BrandingPreset.CUSTOM }.forEach { preset ->
                        FilterChip(
                            selected = draft.preset == preset,
                            onClick = {
                                if (isManager) draft = StoreBrandingConfig.applyPreset(draft, preset)
                            },
                            enabled = isManager,
                            label = { Text(preset.label, fontSize = 12.sp) },
                            modifier = Modifier.testTag("branding_preset_${preset.name.lowercase()}")
                        )
                    }
                    if (draft.preset == BrandingPreset.CUSTOM) {
                        FilterChip(
                            selected = true,
                            onClick = {},
                            label = { Text(BrandingPreset.CUSTOM.label, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        // Mode & custom phrase
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_mode)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BrandingMode.entries.forEach { m ->
                        FilterChip(
                            selected = draft.mode == m,
                            onClick = { editDraft { it.copy(modeRaw = m.name).markCustom() } },
                            enabled = isManager,
                            label = { Text(m.label, fontSize = 12.sp) },
                            modifier = Modifier.testTag("branding_mode_${m.name.lowercase()}")
                        )
                    }
                }
                if (draft.mode == BrandingMode.CUSTOM_PHRASE) {
                    OutlinedTextField(
                        value = draft.customPhrase,
                        onValueChange = { raw ->
                            editDraft {
                                it.copy(customPhrase = raw.take(MAX_BRANDING_PHRASE_CHARS)).markCustom()
                            }
                        },
                        enabled = isManager,
                        singleLine = true,
                        label = { Text(stringResource(R.string.branding_phrase_label)) },
                        supportingText = { Text("${draft.customPhrase.length}/$MAX_BRANDING_PHRASE_CHARS") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("branding_phrase_input")
                    )
                }
            }
        }

        // 3 Independent Logo Slots
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_logos)) {
                LogoSlotRow(
                    label = stringResource(R.string.branding_logo_header),
                    hasCustom = draft.headerLogoUri.isNotBlank(),
                    enabled = isManager,
                    onPick = {
                        pickTarget = "header"
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onReset = { editDraft { it.copy(headerLogoUri = "").markCustom() } },
                    testTag = "branding_pick_header"
                )
                LogoSlotRow(
                    label = stringResource(R.string.branding_logo_watermark),
                    hasCustom = draft.watermarkLogoUri.isNotBlank(),
                    enabled = isManager,
                    onPick = {
                        pickTarget = "watermark"
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onReset = { editDraft { it.copy(watermarkLogoUri = "").markCustom() } },
                    testTag = "branding_pick_watermark"
                )
                LogoSlotRow(
                    label = stringResource(R.string.branding_logo_filler),
                    hasCustom = draft.fillerLogoUri.isNotBlank(),
                    enabled = isManager,
                    onPick = {
                        pickTarget = "filler"
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onReset = { editDraft { it.copy(fillerLogoUri = "").markCustom() } },
                    testTag = "branding_pick_filler"
                )
            }
        }

        // Color Variant & Automatic Cleanup
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_variant)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LogoColorVariant.entries.forEach { v ->
                        FilterChip(
                            selected = draft.colorVariant == v,
                            onClick = { editDraft { it.copy(colorVariantRaw = v.name).markCustom() } },
                            enabled = isManager,
                            label = { Text(v.label, fontSize = 12.sp) },
                            modifier = Modifier.testTag("branding_variant_${v.name.lowercase()}")
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.branding_auto_crop),
                        style = MaterialTheme.typography.bodyMedium,
                        color = brand.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = draft.autoCropMargins,
                        onCheckedChange = { c -> editDraft { it.copy(autoCropMargins = c).markCustom() } },
                        enabled = isManager,
                        modifier = Modifier.testTag("branding_auto_crop_switch")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.branding_remove_white_bg),
                        style = MaterialTheme.typography.bodyMedium,
                        color = brand.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = draft.removeWhiteBg,
                        onCheckedChange = { c -> editDraft { it.copy(removeWhiteBg = c).markCustom() } },
                        enabled = isManager,
                        modifier = Modifier.testTag("branding_remove_white_switch")
                    )
                }
                if (draft.removeWhiteBg) {
                    Text(
                        stringResource(R.string.branding_white_threshold, draft.whiteBgThreshold),
                        style = MaterialTheme.typography.bodySmall,
                        color = brand.textSecondary
                    )
                    Slider(
                        value = draft.whiteBgThreshold.toFloat(),
                        onValueChange = { v -> editDraft { it.copy(whiteBgThreshold = v.toInt()).markCustom() } },
                        valueRange = 200f..255f,
                        enabled = isManager
                    )
                }
            }
        }

        // Shape & Container
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_shape)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LogoShape.entries.forEach { sh ->
                        FilterChip(
                            selected = draft.shape == sh,
                            onClick = { editDraft { it.copy(shapeRaw = sh.name).markCustom() } },
                            enabled = isManager,
                            label = { Text(sh.label, fontSize = 12.sp) },
                            modifier = Modifier.testTag("branding_shape_${sh.name.lowercase()}")
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.branding_apply_shape_header),
                        style = MaterialTheme.typography.bodyMedium,
                        color = brand.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = draft.applyShapeToHeader,
                        onCheckedChange = { c -> editDraft { it.copy(applyShapeToHeader = c).markCustom() } },
                        enabled = isManager
                    )
                }
                Text(stringResource(R.string.branding_bg_label), style = MaterialTheme.typography.labelLarge, color = brand.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LogoBackground.entries.forEach { bg ->
                        FilterChip(
                            selected = draft.background == bg,
                            onClick = { editDraft { it.copy(backgroundRaw = bg.name).markCustom() } },
                            enabled = isManager,
                            label = { Text(bg.label, fontSize = 12.sp) }
                        )
                    }
                }
                Text(stringResource(R.string.branding_border_label), style = MaterialTheme.typography.labelLarge, color = brand.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LogoBorderColorMode.entries.forEach { bm ->
                        FilterChip(
                            selected = draft.borderColorMode == bm,
                            onClick = { editDraft { it.copy(borderColorModeRaw = bm.name).markCustom() } },
                            enabled = isManager,
                            label = { Text(bm.label, fontSize = 12.sp) }
                        )
                    }
                }
                if (draft.borderColorMode != LogoBorderColorMode.NONE) {
                    Text(
                        stringResource(R.string.branding_border_width, draft.borderWidthPx.toInt()),
                        style = MaterialTheme.typography.bodySmall,
                        color = brand.textSecondary
                    )
                    Slider(
                        value = draft.borderWidthPx,
                        onValueChange = { v -> editDraft { it.copy(borderWidthPx = v).markCustom() } },
                        valueRange = 0f..6f,
                        enabled = isManager
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.branding_soft_shadow), color = brand.textPrimary)
                    Switch(
                        checked = draft.softShadow,
                        onCheckedChange = { c -> editDraft { it.copy(softShadow = c).markCustom() } },
                        enabled = isManager
                    )
                }
                Text(
                    stringResource(R.string.branding_padding, draft.innerPaddingPercent.toInt()),
                    style = MaterialTheme.typography.bodySmall,
                    color = brand.textSecondary
                )
                Slider(
                    value = draft.innerPaddingPercent,
                    onValueChange = { v -> editDraft { it.copy(innerPaddingPercent = v).markCustom() } },
                    valueRange = 0f..25f,
                    enabled = isManager
                )
            }
        }

        // 9-Position Grid Selector
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_position)) {
                val rows = BrandingAnchor9.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { anchor ->
                                val selected = abs(draft.posXPercent - anchor.xPercent) < 2f &&
                                    abs(draft.posYPercent - anchor.yPercent) < 2f
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = isManager) {
                                            editDraft {
                                                it.copy(
                                                    posXPercent = anchor.xPercent,
                                                    posYPercent = anchor.yPercent
                                                ).markCustom()
                                            }
                                        }
                                        .testTag("branding_pos_${anchor.name.lowercase()}"),
                                    color = if (selected) brand.primary else brand.surfaceVariant,
                                    border = BorderStroke(1.dp, if (selected) brand.primary else brand.border)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = anchor.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) brand.onPrimary else brand.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Size & Opacity
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_size)) {
                Text(
                    stringResource(R.string.branding_size_label, draft.sizePercent.toInt()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = brand.textPrimary
                )
                Slider(
                    value = draft.sizePercent,
                    onValueChange = { v -> editDraft { it.copy(sizePercent = v).markCustom() } },
                    valueRange = BRANDING_SIZE_MIN_PERCENT..BRANDING_SIZE_MAX_PERCENT,
                    enabled = isManager,
                    modifier = Modifier.testTag("branding_size_slider")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        stringResource(R.string.branding_size_small) to 12f,
                        stringResource(R.string.branding_size_medium) to 20f,
                        stringResource(R.string.branding_size_large) to 30f
                    ).forEach { (lbl, pct) ->
                        FilterChip(
                            selected = abs(draft.sizePercent - pct) < 1f,
                            onClick = { editDraft { it.copy(sizePercent = pct).markCustom() } },
                            enabled = isManager,
                            label = { Text(lbl) }
                        )
                    }
                }
                Text(
                    stringResource(R.string.branding_opacity_label, draft.opacityPercent.toInt()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = brand.textPrimary
                )
                Slider(
                    value = draft.opacityPercent,
                    onValueChange = { v -> editDraft { it.copy(opacityPercent = v).markCustom() } },
                    valueRange = BRANDING_OPACITY_MIN_PERCENT..BRANDING_OPACITY_MAX_PERCENT,
                    enabled = isManager,
                    modifier = Modifier.testTag("branding_opacity_slider")
                )
            }
        }

        // Scope, Center Seal & Empty Cells
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_scope)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WatermarkScope.entries.forEach { sc ->
                        FilterChip(
                            selected = draft.scope == sc,
                            onClick = { editDraft { it.copy(scopeRaw = sc.name).markCustom() } },
                            enabled = isManager,
                            label = { Text(sc.label, fontSize = 12.sp) },
                            modifier = Modifier.testTag("branding_scope_${sc.name.lowercase()}")
                        )
                    }
                }
                if (draft.scope == WatermarkScope.CENTER_SEAL || draft.scope == WatermarkScope.BOTH) {
                    Text(
                        stringResource(R.string.branding_seal_size, draft.centerSealSizePercent.toInt()),
                        style = MaterialTheme.typography.bodySmall,
                        color = brand.textSecondary
                    )
                    Slider(
                        value = draft.centerSealSizePercent,
                        onValueChange = { v -> editDraft { it.copy(centerSealSizePercent = v).markCustom() } },
                        valueRange = BRANDING_SIZE_MIN_PERCENT..BRANDING_SIZE_MAX_PERCENT,
                        enabled = isManager
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.branding_fill_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = brand.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = draft.fillEmptyWithBrand,
                        onCheckedChange = { c -> editDraft { it.copy(fillEmptyWithBrand = c).markCustom() } },
                        enabled = isManager
                    )
                }
            }
        }

        // Targets
        item {
            BrandingSectionCard(title = stringResource(R.string.branding_section_targets)) {
                BrandingTargetRow(
                    label = stringResource(R.string.branding_target_social),
                    checked = draft.applyToSocialPosts,
                    enabled = isManager,
                    onCheckedChange = { c -> editDraft { it.copy(applyToSocialPosts = c) } }
                )
                BrandingTargetRow(
                    label = stringResource(R.string.branding_target_pdf),
                    checked = draft.applyToPdfCatalog,
                    enabled = isManager,
                    onCheckedChange = { c -> editDraft { it.copy(applyToPdfCatalog = c) } }
                )
                BrandingTargetRow(
                    label = stringResource(R.string.branding_target_web),
                    checked = draft.applyToWebCatalog,
                    enabled = isManager,
                    onCheckedChange = { c -> editDraft { it.copy(applyToWebCatalog = c) } }
                )
            }
        }

        if (isManager) {
            item {
                Button(
                    onClick = { viewModel.saveStoreBranding(draft) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("branding_save_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brand.primary,
                        contentColor = brand.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Outlined.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.branding_save_cta), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(24.dp))
            }
        } else {
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun BrandingSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val brand = LocalKazitaBrand.current
    Card(
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, brand.border),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary
            )
            content()
        }
    }
}

@Composable
private fun BrandingWarningRow(message: String) {
    val brand = LocalKazitaBrand.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = brand.warningAmber.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, brand.warningAmber.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = brand.warningAmber, modifier = Modifier.size(18.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = brand.textPrimary)
        }
    }
}

@Composable
private fun LogoSlotRow(
    label: String,
    hasCustom: Boolean,
    enabled: Boolean,
    onPick: () -> Unit,
    onReset: () -> Unit,
    testTag: String
) {
    val brand = LocalKazitaBrand.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = brand.textPrimary)
            Text(
                text = if (hasCustom) stringResource(R.string.branding_logo_custom_badge) else stringResource(R.string.branding_logo_main_badge),
                style = MaterialTheme.typography.bodySmall,
                color = brand.textMuted
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (hasCustom) {
                OutlinedButton(
                    onClick = onReset,
                    enabled = enabled,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(stringResource(R.string.branding_logo_use_main), fontSize = 12.sp)
                }
            }
            OutlinedButton(
                onClick = onPick,
                enabled = enabled,
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.branding_logo_pick), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun BrandingTargetRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val brand = LocalKazitaBrand.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = if (enabled) onCheckedChange else null,
            enabled = enabled
        )
        Text(label, style = MaterialTheme.typography.bodyMedium, color = brand.textPrimary)
    }
}

private fun renderBrandingPreviewBitmap(
    config: StoreBrandingConfig,
    bgMode: BrandingPreviewBg,
    format: BrandingPreviewFormat,
    logoBmp: Bitmap?,
    logoLum: Double,
    productBmp: Bitmap?,
    storeName: String,
    storePrimary: Int,
    storeAccent: Int,
    verticalGuide: Float?,
    horizontalGuide: Float?
): Bitmap {
    val w = 540
    val h = (w / format.aspect).toInt().coerceIn(480, 960)
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)

    // Draw background
    when (bgMode) {
        BrandingPreviewBg.LIGHT -> canvas.drawColor(AndroidColor.parseColor("#F1F5F9"))
        BrandingPreviewBg.DARK -> canvas.drawColor(AndroidColor.parseColor("#0F172A"))
        BrandingPreviewBg.PRODUCT -> {
            if (productBmp != null && !productBmp.isRecycled) {
                canvas.drawBitmap(productBmp, null, RectF(0f, 0f, w.toFloat(), h.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
            } else {
                drawSamplePhotoBg(canvas, w.toFloat(), h.toFloat(), storePrimary)
            }
        }
        BrandingPreviewBg.SAMPLE -> drawSamplePhotoBg(canvas, w.toFloat(), h.toFloat(), storePrimary)
    }

    // Subtle 2x2 grid lines to visualize center seal intersection
    val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(60, 255, 255, 255)
        strokeWidth = 2f
    }
    canvas.drawLine(w / 2f, 0f, w / 2f, h.toFloat(), gridPaint)
    canvas.drawLine(0f, h / 2f, w.toFloat(), h / 2f, gridPaint)

    // Draw alignment guides when dragging
    if (verticalGuide != null || horizontalGuide != null) {
        val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(220, 16, 185, 129)
            strokeWidth = 2.5f
        }
        verticalGuide?.let { gx ->
            val x = w * (gx / 100f)
            canvas.drawLine(x, 0f, x, h.toFloat(), guidePaint)
        }
        horizontalGuide?.let { gy ->
            val y = h * (gy / 100f)
            canvas.drawLine(0f, y, w.toFloat(), y, guidePaint)
        }
    }

    // Per-photo mark preview (scaled to 1 cell of a 2x2 collage)
    val cellRect = BrandingPlacementRect(0f, 0f, w / 2f, h / 2f)
    if (config.isPerPhotoActive()) {
        val wmW = (cellRect.width * (config.sizePercent / 100f)).coerceIn(20f, cellRect.width * 0.45f)
        val wmH = if (config.shape == LogoShape.CIRCLE || config.shape == LogoShape.ROUNDED_SQUARE || config.shape == LogoShape.HEXAGON) {
            wmW
        } else (wmW * 0.72f).coerceAtLeast(18f)
        val placed = computePlacementRectFromPercent(
            container = cellRect,
            posXPercent = config.posXPercent,
            posYPercent = config.posYPercent,
            widthPx = wmW,
            heightPx = wmH,
            edgePad = 10f
        )
        val rect = RectF(placed.left, placed.top, placed.right, placed.bottom)
        val zoneLum = LogoBrandingProcessor.calculateBitmapLuminance(out, rect)
        LogoBrandingProcessor.drawBrandedMark(
            canvas = canvas,
            rect = rect,
            config = config,
            logoBitmap = logoBmp,
            storeName = storeName,
            storePrimaryColor = storePrimary,
            storeAccentColor = storeAccent,
            zoneLuminance = zoneLum,
            logoAvgLuminance = logoLum
        )
    }

    // Center seal preview at 2x2 intersection
    if (config.isCenterSealActive()) {
        val (ax, ay) = computeCenterSealAnchor(
            collageRect = BrandingPlacementRect(0f, 0f, w.toFloat(), h.toFloat()),
            cols = 2,
            rows = 2,
            sealXPercent = config.centerSealXPercent,
            sealYPercent = config.centerSealYPercent
        )
        val sw = (w * (config.centerSealSizePercent / 100f)).coerceIn(48f, w * 0.45f)
        val sh = if (config.shape == LogoShape.CIRCLE || config.shape == LogoShape.ROUNDED_SQUARE || config.shape == LogoShape.HEXAGON) sw else sw * 0.78f
        val rect = RectF(ax - sw / 2f, ay - sh / 2f, ax + sw / 2f, ay + sh / 2f)
        val zoneLum = LogoBrandingProcessor.calculateBitmapLuminance(out, rect)
        LogoBrandingProcessor.drawBrandedMark(
            canvas = canvas,
            rect = rect,
            config = config,
            logoBitmap = logoBmp,
            storeName = storeName,
            storePrimaryColor = storePrimary,
            storeAccentColor = storeAccent,
            zoneLuminance = zoneLum,
            logoAvgLuminance = logoLum
        )
    }

    return out
}

private fun drawSamplePhotoBg(canvas: Canvas, w: Float, h: Float, storePrimary: Int) {
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, w, h,
            AndroidColor.parseColor("#334155"),
            AndroidColor.parseColor("#CBD5E1"),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, w, h, bgPaint)
    val blob1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(95, AndroidColor.red(storePrimary), AndroidColor.green(storePrimary), AndroidColor.blue(storePrimary)) }
    val blob2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(80, 255, 255, 255) }
    canvas.drawCircle(w * 0.22f, h * 0.28f, w * 0.30f, blob1)
    canvas.drawCircle(w * 0.78f, h * 0.72f, w * 0.34f, blob2)
}
