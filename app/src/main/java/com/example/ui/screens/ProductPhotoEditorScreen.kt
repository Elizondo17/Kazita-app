package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.CropAspectRatio
import com.example.data.model.MAX_PHOTO_PREVIEW_DIM_PX
import com.example.data.model.NormalizedCropRect
import com.example.data.model.PhotoEditorMath
import com.example.data.model.PhotoSaveOutcome
import com.example.data.model.ProductBgFillMode
import com.example.data.model.ProductPhotoEditParams
import com.example.ui.theme.KazitaTheme
import com.example.ui.theme.LocalKazitaBrand
import com.example.util.ProductBackgroundRemover
import com.example.util.ProductPhotoEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private enum class PhotoEditorTab { CROP, COLOR, BACKGROUND }
private enum class CropCorner { NONE, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

/**
 * Editor de fotos de productos a pantalla completa (NO destructivo).
 * Permite girar 90°, enderezar -15°..+15° sin bordes vacíos, espejo H/V,
 * recorte libre o con proporciones, pellizcar zoom/arrastrar, brillo/contraste/saturación/
 * calidez/nitidez, "Mejorar" automático, deshacer/rehacer, comparar antes/después,
 * "Restaurar original", "Usar así" (cuando se abre tras sacar/elegir foto)
 * y "Quitar fondo" (solo si ML Kit está disponible en el teléfono).
 */
@Composable
fun ProductPhotoEditorDialog(
    storeId: String,
    photoKey: String,
    sourceUri: String,
    openedFromNewPick: Boolean = false,
    storeBrandColor: Color = Color(0xFF1F7A6E),
    onDismiss: () -> Unit,
    onUseAsIs: (() -> Unit)? = null,
    onSaved: (PhotoSaveOutcome) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bgAvailable = remember(context) { ProductBackgroundRemover.isAvailable(context) }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var bgPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isProcessingBg by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var hasSavedOriginal by remember { mutableStateOf(false) }

    var initialParams by remember { mutableStateOf(ProductPhotoEditParams()) }
    var history by remember { mutableStateOf(listOf(ProductPhotoEditParams())) }
    var historyIndex by remember { mutableIntStateOf(0) }
    val currentParams = history.getOrElse(historyIndex) { ProductPhotoEditParams() }

    var showDiscardConfirm by remember { mutableStateOf(false) }
    var showOriginalCompare by remember { mutableStateOf(false) }

    val hasUnsavedChanges = currentParams != initialParams

    fun pushParams(next: ProductPhotoEditParams) {
        if (next == currentParams) return
        val base = history.take(historyIndex + 1)
        val trimmed = if (base.size >= 25) base.drop(base.size - 24) else base
        history = trimmed + next
        historyIndex = history.lastIndex
    }

    fun requestClose() {
        if (isSaving) return
        if (hasUnsavedChanges) {
            showDiscardConfirm = true
        } else {
            onDismiss()
        }
    }

    LaunchedEffect(sourceUri, photoKey) {
        isLoading = true
        errorMessage = null
        val (loaded, meta, fromOrig) = ProductPhotoEngine.loadOrientedForEditor(
            context = context,
            storeId = storeId,
            photoKey = photoKey,
            sourceUri = sourceUri,
            maxDimPx = MAX_PHOTO_PREVIEW_DIM_PX
        )
        previewBitmap = loaded
        hasSavedOriginal = fromOrig || ProductPhotoEngine.hasOriginalSaved(context, storeId, photoKey)
        val seed = meta?.editParams ?: ProductPhotoEditParams()
        initialParams = seed
        history = listOf(seed)
        historyIndex = 0
        isLoading = false
        if (loaded == null) {
            errorMessage = context.getString(R.string.photo_editor_load_error)
        }
    }

    // Regenerar vista previa de fondo quitado solo cuando el usuario elige un modo != NONE
    LaunchedEffect(previewBitmap, currentParams.bgFillMode, bgAvailable) {
        val base = previewBitmap
        if (base == null || currentParams.bgFillMode == ProductBgFillMode.NONE || !bgAvailable) {
            bgPreviewBitmap?.let { if (!it.isRecycled && it !== base) it.recycle() }
            bgPreviewBitmap = null
            return@LaunchedEffect
        }
        isProcessingBg = true
        val fillArgb = ProductPhotoEngine.resolveFillColor(
            currentParams.bgFillMode,
            currentParams.bgColorHex,
            storeBrandColor.toArgb()
        )
        val res = ProductBackgroundRemover.replaceBackground(context, base, fillArgb)
        isProcessingBg = false
        res.onSuccess { bmp ->
            val old = bgPreviewBitmap
            bgPreviewBitmap = bmp
            if (old != null && old !== base && !old.isRecycled) old.recycle()
        }.onFailure { err ->
            errorMessage = err.message ?: context.getString(R.string.photo_editor_bg_error)
            pushParams(currentParams.copy(bgFillModeRaw = ProductBgFillMode.NONE.name))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            bgPreviewBitmap?.let { if (!it.isRecycled) it.recycle() }
            previewBitmap?.let { if (!it.isRecycled) it.recycle() }
        }
    }

    Dialog(
        onDismissRequest = ::requestClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(enabled = true) { requestClose() }

        ProductPhotoEditorContent(
            bitmap = if (showOriginalCompare) previewBitmap else (bgPreviewBitmap ?: previewBitmap),
            params = if (showOriginalCompare) ProductPhotoEditParams() else currentParams,
            canUndo = historyIndex > 0,
            canRedo = historyIndex < history.lastIndex,
            isLoading = isLoading,
            isSaving = isSaving,
            isProcessingBg = isProcessingBg,
            errorMessage = errorMessage,
            hasSavedOriginal = hasSavedOriginal,
            showUseAsIs = openedFromNewPick && onUseAsIs != null,
            bgRemovalAvailable = bgAvailable,
            storeBrandColor = storeBrandColor,
            compareShowingOriginal = showOriginalCompare,
            onToggleCompare = { showOriginalCompare = !showOriginalCompare },
            onClose = ::requestClose,
            onUseAsIs = { onUseAsIs?.invoke() },
            onUndo = { if (historyIndex > 0) historyIndex-- },
            onRedo = { if (historyIndex < history.lastIndex) historyIndex++ },
            onUpdateParams = ::pushParams,
            onAutoEnhance = {
                val base = previewBitmap ?: return@ProductPhotoEditorContent
                scope.launch {
                    val suggestion = withContext(Dispatchers.Default) {
                        ProductPhotoEngine.computeAutoEnhance(base)
                    }
                    pushParams(
                        currentParams.copy(
                            brightness = suggestion.brightness,
                            contrast = suggestion.contrast,
                            saturation = suggestion.saturation,
                            autoEnhanced = true
                        )
                    )
                }
            },
            onRestoreOriginal = {
                if (hasSavedOriginal) {
                    isSaving = true
                    scope.launch {
                        val res = ProductPhotoEngine.restoreOriginal(context, storeId, photoKey)
                        isSaving = false
                        res.onSuccess { onSaved(it) }
                            .onFailure { errorMessage = it.message ?: context.getString(R.string.photo_editor_restore_error) }
                    }
                } else {
                    pushParams(ProductPhotoEditParams())
                }
            },
            onSave = {
                isSaving = true
                errorMessage = null
                scope.launch {
                    val res = ProductPhotoEngine.saveEditedPhoto(
                        context = context,
                        storeId = storeId,
                        photoKey = photoKey,
                        sourceUri = sourceUri,
                        params = currentParams,
                        storeBrandColorArgb = storeBrandColor.toArgb()
                    )
                    isSaving = false
                    res.onSuccess { onSaved(it) }
                        .onFailure { errorMessage = it.message ?: context.getString(R.string.photo_editor_save_error) }
                }
            },
            onDismissError = { errorMessage = null }
        )
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            title = { Text(stringResource(R.string.photo_editor_discard_title)) },
            text = { Text(stringResource(R.string.photo_editor_discard_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardConfirm = false
                        onDismiss()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.photo_editor_discard_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.photo_editor_keep_editing))
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProductPhotoEditorContent(
    bitmap: Bitmap?,
    params: ProductPhotoEditParams,
    canUndo: Boolean,
    canRedo: Boolean,
    isLoading: Boolean,
    isSaving: Boolean,
    isProcessingBg: Boolean,
    errorMessage: String?,
    hasSavedOriginal: Boolean,
    showUseAsIs: Boolean,
    bgRemovalAvailable: Boolean,
    storeBrandColor: Color,
    compareShowingOriginal: Boolean,
    onToggleCompare: () -> Unit,
    onClose: () -> Unit,
    onUseAsIs: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onUpdateParams: (ProductPhotoEditParams) -> Unit,
    onAutoEnhance: () -> Unit,
    onRestoreOriginal: () -> Unit,
    onSave: () -> Unit,
    onDismissError: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val darkBg = Color(0xFF101318)
    val panelBg = Color(0xFF1A1F27)
    val onDark = Color(0xFFF3F5F8)
    val onDarkMuted = Color(0xFFA9B2BF)

    var selectedTab by remember(bgRemovalAvailable) { mutableStateOf(PhotoEditorTab.CROP) }
    var viewZoom by remember { mutableFloatStateOf(1f) }
    var viewPan by remember { mutableStateOf(Offset.Zero) }
    var activeCorner by remember { mutableStateOf(CropCorner.NONE) }

    val availableTabs = remember(bgRemovalAvailable) {
        if (bgRemovalAvailable) listOf(PhotoEditorTab.CROP, PhotoEditorTab.COLOR, PhotoEditorTab.BACKGROUND)
        else listOf(PhotoEditorTab.CROP, PhotoEditorTab.COLOR)
    }

    val liveColorFilter = remember(params.brightness, params.contrast, params.saturation, params.warmth) {
        ColorFilter.colorMatrix(
            ColorMatrix(
                PhotoEditorMath.buildColorMatrixValues(
                    brightness = params.brightness,
                    contrast = params.contrast,
                    saturation = params.saturation,
                    warmth = params.warmth
                )
            )
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .testTag("photo_editor_root")
    ) {
        val isWide = maxWidth >= 700.dp

        val topBar: @Composable () -> Unit = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(panelBg)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("photo_editor_close")
                ) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.photo_editor_close_cd), tint = onDark)
                }
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo && !isSaving,
                    modifier = Modifier.testTag("photo_editor_undo")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Undo,
                        contentDescription = stringResource(R.string.photo_editor_undo_cd),
                        tint = if (canUndo) onDark else onDarkMuted.copy(alpha = 0.35f)
                    )
                }
                IconButton(
                    onClick = onRedo,
                    enabled = canRedo && !isSaving,
                    modifier = Modifier.testTag("photo_editor_redo")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Redo,
                        contentDescription = stringResource(R.string.photo_editor_redo_cd),
                        tint = if (canRedo) onDark else onDarkMuted.copy(alpha = 0.35f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (showUseAsIs) {
                    TextButton(
                        onClick = onUseAsIs,
                        enabled = !isSaving,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("photo_editor_use_as_is")
                    ) {
                        Text(
                            text = stringResource(R.string.photo_editor_use_as_is),
                            color = onDarkMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Button(
                    onClick = onSave,
                    enabled = bitmap != null && !isLoading && !isSaving && !isProcessingBg,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .heightIn(min = 48.dp)
                        .testTag("photo_editor_save")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = brand.onAccent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.photo_editor_save),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        val canvasArea: @Composable (Modifier) -> Unit = { mod ->
            Box(
                modifier = mod
                    .background(darkBg)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(color = brand.accent)
                    }
                    bitmap == null -> {
                        Text(
                            text = stringResource(R.string.photo_editor_load_error),
                            color = onDarkMuted,
                            fontSize = 14.sp
                        )
                    }
                    else -> {
                        val quarter = PhotoEditorMath.normalizeQuarterTurns(params.rotationQuarterTurns)
                        val rotW = if (quarter % 2 == 1) bitmap.height.toFloat() else bitmap.width.toFloat()
                        val rotH = if (quarter % 2 == 1) bitmap.width.toFloat() else bitmap.height.toFloat()
                        val straightenZoom = PhotoEditorMath.computeStraightenZoomFactor(rotW, rotH, params.straightenDegrees)
                        val imgAspect = (rotW / rotH.coerceAtLeast(1f)).coerceIn(0.25f, 4f)

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val nextZoom = (viewZoom * zoom).coerceIn(1f, 3.5f)
                                        viewZoom = nextZoom
                                        viewPan = if (nextZoom <= 1.01f) Offset.Zero
                                        else Offset(
                                            (viewPan.x + pan.x).coerceIn(-300f, 300f),
                                            (viewPan.y + pan.y).coerceIn(-300f, 300f)
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            val availW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                            val availH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                            val fitW = min(availW, availH * imgAspect)
                            val fitH = fitW / imgAspect

                            val boxWidthDp = with(androidx.compose.ui.platform.LocalDensity.current) { fitW.toDp() }
                            val boxHeightDp = with(androidx.compose.ui.platform.LocalDensity.current) { fitH.toDp() }

                            Box(
                                modifier = Modifier
                                    .size(boxWidthDp, boxHeightDp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .graphicsLayer {
                                        scaleX = viewZoom
                                        scaleY = viewZoom
                                        translationX = viewPan.x
                                        translationY = viewPan.y
                                    }
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = stringResource(R.string.photo_editor_preview_cd),
                                    contentScale = ContentScale.Fit,
                                    colorFilter = liveColorFilter,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            rotationZ = quarter * 90f + params.straightenDegrees
                                            val sx = (if (params.flipHorizontal) -1f else 1f) * straightenZoom
                                            val sy = (if (params.flipVertical) -1f else 1f) * straightenZoom
                                            scaleX = sx
                                            scaleY = sy
                                        }
                                )

                                // Superposición de recorte, máscara oscura, grilla de tercios y esquinas arrastrables
                                val rect = params.cropRect
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(params.aspectRatio, rotW, rotH, params.straightenDegrees) {
                                            detectDragGestures(
                                                onDragStart = { start ->
                                                    val l = rect.left * size.width
                                                    val t = rect.top * size.height
                                                    val r = rect.right * size.width
                                                    val b = rect.bottom * size.height
                                                    val threshold = 48.dp.toPx()
                                                    activeCorner = when {
                                                        (start - Offset(l, t)).getDistance() <= threshold -> CropCorner.TOP_LEFT
                                                        (start - Offset(r, t)).getDistance() <= threshold -> CropCorner.TOP_RIGHT
                                                        (start - Offset(l, b)).getDistance() <= threshold -> CropCorner.BOTTOM_LEFT
                                                        (start - Offset(r, b)).getDistance() <= threshold -> CropCorner.BOTTOM_RIGHT
                                                        else -> CropCorner.NONE
                                                    }
                                                },
                                                onDragEnd = { activeCorner = CropCorner.NONE },
                                                onDragCancel = { activeCorner = CropCorner.NONE },
                                                onDrag = { change, drag ->
                                                    if (activeCorner == CropCorner.NONE) return@detectDragGestures
                                                    change.consume()
                                                    val dx = drag.x / size.width.coerceAtLeast(1)
                                                    val dy = drag.y / size.height.coerceAtLeast(1)
                                                    val cur = params.cropRect
                                                    val next = when (activeCorner) {
                                                        CropCorner.TOP_LEFT -> NormalizedCropRect(cur.left + dx, cur.top + dy, cur.right, cur.bottom)
                                                        CropCorner.TOP_RIGHT -> NormalizedCropRect(cur.left, cur.top + dy, cur.right + dx, cur.bottom)
                                                        CropCorner.BOTTOM_LEFT -> NormalizedCropRect(cur.left + dx, cur.top, cur.right, cur.bottom + dy)
                                                        CropCorner.BOTTOM_RIGHT -> NormalizedCropRect(cur.left, cur.top, cur.right + dx, cur.bottom + dy)
                                                        CropCorner.NONE -> cur
                                                    }
                                                    val clamped = enforceAspectIfNeeded(next.clamped(), params.aspectRatio, rotW, rotH, activeCorner)
                                                    onUpdateParams(params.withCrop(clamped))
                                                }
                                            )
                                        }
                                ) {
                                    val w = size.width
                                    val h = size.height
                                    val l = rect.left * w
                                    val t = rect.top * h
                                    val r = rect.right * w
                                    val b = rect.bottom * h
                                    val shade = Color.Black.copy(alpha = 0.48f)
                                    // Máscara exterior
                                    drawRect(shade, Offset.Zero, Size(w, t))
                                    drawRect(shade, Offset(0f, b), Size(w, h - b))
                                    drawRect(shade, Offset(0f, t), Size(l, b - t))
                                    drawRect(shade, Offset(r, t), Size(w - r, b - t))

                                    // Marco de recorte
                                    drawRect(
                                        color = Color.White,
                                        topLeft = Offset(l, t),
                                        size = Size(r - l, b - t),
                                        style = Stroke(width = 2.dp.toPx())
                                    )

                                    // Grilla de tercios (o guía fina al enderezar)
                                    val gridColor = Color.White.copy(alpha = if (abs(params.straightenDegrees) > 0.2f) 0.55f else 0.35f)
                                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                                    for (i in 1..2) {
                                        val gx = l + (r - l) * (i / 3f)
                                        val gy = t + (b - t) * (i / 3f)
                                        drawLine(gridColor, Offset(gx, t), Offset(gx, b), strokeWidth = 1.dp.toPx(), pathEffect = dash)
                                        drawLine(gridColor, Offset(l, gy), Offset(r, gy), strokeWidth = 1.dp.toPx(), pathEffect = dash)
                                    }

                                    // Manijas visibles en las 4 esquinas
                                    val arm = 18.dp.toPx()
                                    val cornerStroke = 3.5.dp.toPx()
                                    drawLine(Color.White, Offset(l, t), Offset(l + arm, t), cornerStroke)
                                    drawLine(Color.White, Offset(l, t), Offset(l, t + arm), cornerStroke)
                                    drawLine(Color.White, Offset(r, t), Offset(r - arm, t), cornerStroke)
                                    drawLine(Color.White, Offset(r, t), Offset(r, t + arm), cornerStroke)
                                    drawLine(Color.White, Offset(l, b), Offset(l + arm, b), cornerStroke)
                                    drawLine(Color.White, Offset(l, b), Offset(l, b - arm), cornerStroke)
                                    drawLine(Color.White, Offset(r, b), Offset(r - arm, b), cornerStroke)
                                    drawLine(Color.White, Offset(r, b), Offset(r, b - arm), cornerStroke)
                                }
                            }
                        }
                    }
                }

                // Indicador de procesamiento de fondo
                if (isProcessingBg) {
                    Surface(
                        color = panelBg.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = brand.accent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Text(stringResource(R.string.photo_editor_bg_processing), color = onDark, fontSize = 13.sp)
                        }
                    }
                }

                // Chip de comparar Antes / Después y resetear zoom
                if (bitmap != null && !isLoading) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (viewZoom > 1.05f) {
                            Surface(
                                color = panelBg.copy(alpha = 0.85f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        viewZoom = 1f
                                        viewPan = Offset.Zero
                                    }
                            ) {
                                Text(
                                    text = "1x",
                                    color = onDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                                )
                            }
                        }
                        Surface(
                            color = if (compareShowingOriginal) brand.accent else panelBg.copy(alpha = 0.85f),
                            shape = CircleShape,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(onClick = onToggleCompare)
                                .testTag("photo_editor_compare")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Compare, contentDescription = null, tint = if (compareShowingOriginal) brand.onAccent else onDark, modifier = Modifier.size(16.dp))
                                Text(
                                    text = stringResource(if (compareShowingOriginal) R.string.photo_editor_original_badge else R.string.photo_editor_compare),
                                    color = if (compareShowingOriginal) brand.onAccent else onDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        val controlsPanel: @Composable (Modifier) -> Unit = { mod ->
            Column(
                modifier = mod
                    .background(panelBg)
                    .navigationBarsPadding()
            ) {
                if (errorMessage != null) {
                    Surface(
                        color = brand.errorRed.copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(errorMessage, color = Color(0xFFFFB4AB), fontSize = 12.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = onDismissError) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar error", tint = Color(0xFFFFB4AB), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                TabRow(
                    selectedTabIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0),
                    containerColor = panelBg,
                    contentColor = brand.accent
                ) {
                    availableTabs.forEach { tab ->
                        val labelRes = when (tab) {
                            PhotoEditorTab.CROP -> R.string.photo_editor_tab_crop
                            PhotoEditorTab.COLOR -> R.string.photo_editor_tab_color
                            PhotoEditorTab.BACKGROUND -> R.string.photo_editor_tab_bg
                        }
                        val icon = when (tab) {
                            PhotoEditorTab.CROP -> Icons.Default.Crop
                            PhotoEditorTab.COLOR -> Icons.Default.Tune
                            PhotoEditorTab.BACKGROUND -> Icons.Default.AutoFixHigh
                        }
                        Tab(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            text = { Text(stringResource(labelRes), fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            selectedContentColor = brand.accent,
                            unselectedContentColor = onDarkMuted,
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        PhotoEditorTab.CROP -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                EditorActionIconButton(
                                    icon = Icons.AutoMirrored.Filled.RotateLeft,
                                    label = stringResource(R.string.photo_editor_rotate_left),
                                    onDark = onDark,
                                    onClick = {
                                        onUpdateParams(params.copy(rotationQuarterTurns = PhotoEditorMath.normalizeQuarterTurns(params.rotationQuarterTurns - 1)))
                                    },
                                    modifier = Modifier.testTag("photo_editor_rotate_left")
                                )
                                EditorActionIconButton(
                                    icon = Icons.AutoMirrored.Filled.RotateRight,
                                    label = stringResource(R.string.photo_editor_rotate_right),
                                    onDark = onDark,
                                    onClick = {
                                        onUpdateParams(params.copy(rotationQuarterTurns = PhotoEditorMath.normalizeQuarterTurns(params.rotationQuarterTurns + 1)))
                                    },
                                    modifier = Modifier.testTag("photo_editor_rotate_right")
                                )
                                EditorActionIconButton(
                                    icon = Icons.Default.Flip,
                                    label = stringResource(R.string.photo_editor_flip_h),
                                    onDark = if (params.flipHorizontal) brand.accent else onDark,
                                    onClick = { onUpdateParams(params.copy(flipHorizontal = !params.flipHorizontal)) },
                                    modifier = Modifier.testTag("photo_editor_flip_h")
                                )
                                EditorActionIconButton(
                                    icon = Icons.Default.Flip,
                                    label = stringResource(R.string.photo_editor_flip_v),
                                    onDark = if (params.flipVertical) brand.accent else onDark,
                                    rotateIcon90 = true,
                                    onClick = { onUpdateParams(params.copy(flipVertical = !params.flipVertical)) },
                                    modifier = Modifier.testTag("photo_editor_flip_v")
                                )
                            }

                            EditorSliderRow(
                                label = stringResource(R.string.photo_editor_straighten),
                                value = params.straightenDegrees,
                                range = -15f..15f,
                                valueText = "${if (params.straightenDegrees > 0f) "+" else ""}${params.straightenDegrees.roundToInt()}°",
                                onDark = onDark,
                                onDarkMuted = onDarkMuted,
                                accent = brand.accent,
                                onValueChange = { onUpdateParams(params.copy(straightenDegrees = it)) }
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CropAspectRatio.entries.forEach { aspect ->
                                    val selected = params.aspectRatio == aspect
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            val b = bitmap
                                            val nextCrop = if (b != null && aspect != CropAspectRatio.FREE) {
                                                val quarter = PhotoEditorMath.normalizeQuarterTurns(params.rotationQuarterTurns)
                                                val rw = if (quarter % 2 == 1) b.height.toFloat() else b.width.toFloat()
                                                val rh = if (quarter % 2 == 1) b.width.toFloat() else b.height.toFloat()
                                                PhotoEditorMath.computeCenteredCropRect(rw, rh, aspect)
                                            } else {
                                                NormalizedCropRect()
                                            }
                                            onUpdateParams(params.withCrop(nextCrop).copy(aspectRatioRaw = aspect.name))
                                        },
                                        label = { Text(aspect.label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = darkBg,
                                            labelColor = onDarkMuted,
                                            selectedContainerColor = brand.accent,
                                            selectedLabelColor = brand.onAccent
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        PhotoEditorTab.COLOR -> {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onAutoEnhance,
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("photo_editor_auto_enhance")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.photo_editor_enhance), color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = { onUpdateParams(params.resetColor()) },
                                    border = BorderStroke(1.dp, onDarkMuted.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("photo_editor_reset_color")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = onDark, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.photo_editor_reset_adjustments), color = onDark, maxLines = 1, softWrap = false)
                                }
                            }
                            EditorSliderRow(stringResource(R.string.photo_editor_brightness), params.brightness, -100f..100f, params.brightness.roundToInt().toString(), onDark, onDarkMuted, brand.accent) {
                                onUpdateParams(params.copy(brightness = it))
                            }
                            EditorSliderRow(stringResource(R.string.photo_editor_contrast), params.contrast, -100f..100f, params.contrast.roundToInt().toString(), onDark, onDarkMuted, brand.accent) {
                                onUpdateParams(params.copy(contrast = it))
                            }
                            EditorSliderRow(stringResource(R.string.photo_editor_saturation), params.saturation, -100f..100f, params.saturation.roundToInt().toString(), onDark, onDarkMuted, brand.accent) {
                                onUpdateParams(params.copy(saturation = it))
                            }
                            EditorSliderRow(stringResource(R.string.photo_editor_warmth), params.warmth, -100f..100f, params.warmth.roundToInt().toString(), onDark, onDarkMuted, brand.accent) {
                                onUpdateParams(params.copy(warmth = it))
                            }
                            EditorSliderRow(stringResource(R.string.photo_editor_sharpness), params.sharpness, 0f..100f, params.sharpness.roundToInt().toString(), onDark, onDarkMuted, brand.accent) {
                                onUpdateParams(params.copy(sharpness = it))
                            }
                        }

                        PhotoEditorTab.BACKGROUND -> {
                            Text(
                                text = stringResource(R.string.photo_editor_bg_hint),
                                color = onDarkMuted,
                                fontSize = 12.sp
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProductBgFillMode.entries.forEach { mode ->
                                    val selected = params.bgFillMode == mode
                                    val swatch = when (mode) {
                                        ProductBgFillMode.NONE -> Color.Transparent
                                        ProductBgFillMode.WHITE -> Color.White
                                        ProductBgFillMode.GRAY -> Color(0xFFF0F2F5)
                                        ProductBgFillMode.STORE_COLOR -> storeBrandColor
                                    }
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onUpdateParams(params.copy(bgFillModeRaw = mode.name)) },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch)
                                                    .border(1.dp, onDarkMuted, CircleShape)
                                            )
                                        },
                                        label = { Text(mode.label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = darkBg,
                                            labelColor = onDarkMuted,
                                            selectedContainerColor = brand.accent,
                                            selectedLabelColor = brand.onAccent
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (hasSavedOriginal || params.hasAnyEdit()) {
                        TextButton(
                            onClick = onRestoreOriginal,
                            enabled = !isSaving,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .heightIn(min = 48.dp)
                                .testTag("photo_editor_restore_original")
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, tint = onDarkMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.photo_editor_restore_original), color = onDarkMuted, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            topBar()
            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    canvasArea(Modifier.weight(1.3f).fillMaxHeight())
                    controlsPanel(Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                canvasArea(Modifier.fillMaxWidth().weight(1f))
                controlsPanel(Modifier.fillMaxWidth().heightIn(max = 310.dp))
            }
        }
    }
}

private fun enforceAspectIfNeeded(
    rect: NormalizedCropRect,
    aspect: CropAspectRatio,
    imageWidth: Float,
    imageHeight: Float,
    corner: CropCorner
): NormalizedCropRect {
    val ratio = aspect.ratio ?: return rect
    val imgRatio = imageWidth.coerceAtLeast(1f) / imageHeight.coerceAtLeast(1f)
    val desiredNormW = rect.height * (ratio / imgRatio)
    val w = desiredNormW.coerceIn(0.08f, 1f)
    val h = (w * (imgRatio / ratio)).coerceIn(0.08f, 1f)
    return when (corner) {
        CropCorner.TOP_LEFT -> NormalizedCropRect(rect.right - w, rect.bottom - h, rect.right, rect.bottom).clamped()
        CropCorner.TOP_RIGHT -> NormalizedCropRect(rect.left, rect.bottom - h, rect.left + w, rect.bottom).clamped()
        CropCorner.BOTTOM_LEFT -> NormalizedCropRect(rect.right - w, rect.top, rect.right, rect.top + h).clamped()
        CropCorner.BOTTOM_RIGHT -> NormalizedCropRect(rect.left, rect.top, rect.left + w, rect.top + h).clamped()
        CropCorner.NONE -> rect
    }
}

@Composable
private fun EditorActionIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onDark: Color,
    rotateIcon90: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .heightIn(min = 48.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = onDark,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = if (rotateIcon90) 90f else 0f }
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, color = onDark, fontSize = 11.sp, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun EditorSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    onDark: Color,
    onDarkMuted: Color,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = onDark, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = onDarkMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = onDarkMuted.copy(alpha = 0.25f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 780)
@Composable
private fun ProductPhotoEditorPhonePreview() {
    KazitaTheme {
        ProductPhotoEditorContent(
            bitmap = null,
            params = ProductPhotoEditParams(aspectRatioRaw = CropAspectRatio.SQUARE_1_1.name, straightenDegrees = 3f),
            canUndo = true,
            canRedo = false,
            isLoading = false,
            isSaving = false,
            isProcessingBg = false,
            errorMessage = null,
            hasSavedOriginal = true,
            showUseAsIs = true,
            bgRemovalAvailable = true,
            storeBrandColor = Color(0xFF1F7A6E),
            compareShowingOriginal = false,
            onToggleCompare = {},
            onClose = {},
            onUseAsIs = {},
            onUndo = {},
            onRedo = {},
            onUpdateParams = {},
            onAutoEnhance = {},
            onRestoreOriginal = {},
            onSave = {},
            onDismissError = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 840, heightDp = 520)
@Composable
private fun ProductPhotoEditorWidePreview() {
    KazitaTheme {
        ProductPhotoEditorContent(
            bitmap = null,
            params = ProductPhotoEditParams(brightness = 12f, contrast = 15f),
            canUndo = false,
            canRedo = false,
            isLoading = true,
            isSaving = false,
            isProcessingBg = false,
            errorMessage = null,
            hasSavedOriginal = false,
            showUseAsIs = false,
            bgRemovalAvailable = false,
            storeBrandColor = Color(0xFF1F7A6E),
            compareShowingOriginal = false,
            onToggleCompare = {},
            onClose = {},
            onUseAsIs = {},
            onUndo = {},
            onRedo = {},
            onUpdateParams = {},
            onAutoEnhance = {},
            onRestoreOriginal = {},
            onSave = {},
            onDismissError = {}
        )
    }
}
