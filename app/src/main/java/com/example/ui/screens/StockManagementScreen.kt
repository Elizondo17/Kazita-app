package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.R
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.ProductOffer
import com.example.data.model.ProductVariant
import com.example.data.model.StockFilterOption
import com.example.data.model.StockSortOption
import com.example.data.model.buildImportErrorsCsv
import com.example.data.model.buildImportTemplateCsv
import com.example.data.model.filterAndSortStockProducts
import com.example.data.model.formatCurrency
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import com.example.ui.components.CollapsibleLowStockAlertRow
import com.example.ui.components.AddToWaitlistDialog
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.ProductOfferQuickDialog
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.KazitaWindowWidthClass
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.LocalKazitaWindowWidthClass
import com.example.ui.theme.StockAmber
import com.example.ui.viewmodel.KazitaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StockManagementScreen(
    viewModel: KazitaViewModel,
    onCreateSocialPost: (List<String>) -> Unit = {},
    onSelectionModeChanged: (Boolean) -> Unit = {}
) {
    val brand = LocalKazitaBrand.current
    val context = LocalContext.current
    val widthClass = LocalKazitaWindowWidthClass.current
    val focusManager = LocalFocusManager.current
    val session by viewModel.sessionUser.collectAsState()
    val activeStore by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val clients by viewModel.activeStoreClients.collectAsState()
    val waitlistCounts by viewModel.activeWaitlistCountByProduct.collectAsState()
    val visibleLowStockAlerts by viewModel.activeVisibleLowStockAlerts.collectAsState()
    val variantsByProductId by viewModel.variantsByProductId.collectAsState()
    val variantsLoadingIds by viewModel.variantsLoadingIds.collectAsState()
    val outOfStockVariantAlerts by viewModel.activeOutOfStockVariantAlerts.collectAsState()
    val productImportState by viewModel.productImportState.collectAsState()
    val activeImportUndoRecord by viewModel.activeStoreImportUndoRecord.collectAsState()
    val isUndoingProductImport by viewModel.isUndoingProductImport.collectAsState()
    val isPublishingCatalog by viewModel.isPublishingCatalog.collectAsState()

    val isAdmin = session?.role?.isStoreManager == true
    val callerIsOwner = session?.role == KazitaRole.OWNER || session?.role == KazitaRole.SUPERUSER
    val isSplitDetailMode = widthClass != KazitaWindowWidthClass.COMPACT && isAdmin

    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(StockFilterOption.ALL) }
    var selectedCategory by rememberSaveable { mutableStateOf("") }
    var sortOption by rememberSaveable { mutableStateOf(StockSortOption.NAME) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showStockOverflowMenu by remember { mutableStateOf(false) }

    var editingProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }
    var variantsManagerProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var expandedVariantProductIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var exactQtyVariant by remember { mutableStateOf<Pair<KazitaProduct, ProductVariant>?>(null) }
    var showImportDialog by rememberSaveable { mutableStateOf(false) }
    var showUndoImportConfirm by rememberSaveable { mutableStateOf(false) }
    var quickEditProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var exactQtyProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var offerDialogProducts by remember { mutableStateOf<List<KazitaProduct>?>(null) }
    var productPendingDelete by remember { mutableStateOf<KazitaProduct?>(null) }
    var waitlistTargetProduct by remember { mutableStateOf<KazitaProduct?>(null) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }
    var showBatchPhotoDialog by remember { mutableStateOf(false) }
    var selectedPostIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.loadProductImportFromUri(uri)
            showImportDialog = true
        }
    }

    LaunchedEffect(selectedPostIds.isNotEmpty()) {
        onSelectionModeChanged(selectedPostIds.isNotEmpty())
    }

    val availableFilters = remember(isAdmin) {
        if (isAdmin) StockFilterOption.entries else StockFilterOption.entries.filterNot { it == StockFilterOption.HIDDEN }
    }
    val categories = remember(products) {
        products.map { it.category.trim() }.filter { it.isNotBlank() }.distinct().sortedBy { it.lowercase() }
    }
    val filtered = remember(products, query, filter, selectedCategory, sortOption, isAdmin, variantsByProductId) {
        filterAndSortStockProducts(
            products = products,
            query = query,
            filter = filter,
            categoryFilter = selectedCategory,
            sort = sortOption,
            includeHiddenFilter = isAdmin,
            variantsByProductId = variantsByProductId
        )
    }

    fun toggleSelection(productId: String) {
        selectedPostIds = if (productId in selectedPostIds) {
            selectedPostIds.filterNot { it == productId }
        } else {
            selectedPostIds + productId
        }
    }

    Scaffold(
        containerColor = brand.background,
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            if (isAdmin && selectedPostIds.isEmpty()) {
                FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductDialog = true
                    },
                    containerColor = brand.accent,
                    contentColor = brand.onAccent,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("add_product_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar producto")
                }
            }
        },
        bottomBar = {
            if (selectedPostIds.isNotEmpty()) {
                Surface(
                    color = brand.surface,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .testTag("stock_social_selection_bar")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.stock_bulk_selected_label, selectedPostIds.size),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            TextButton(
                                onClick = { selectedPostIds = emptyList() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("stock_social_selection_cancel")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.social_post_selection_cancel), maxLines = 1, softWrap = false)
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val ids = selectedPostIds.take(12)
                                    if (selectedPostIds.size > 12) {
                                        viewModel.notifyFeedbackMessage("Se incluyen los primeros 12 productos en la publicación.")
                                    }
                                    selectedPostIds = emptyList()
                                    onCreateSocialPost(ids)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("stock_social_selection_create")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.social_post_selection_bar_cta, selectedPostIds.size.coerceAtMost(12)),
                                    color = brand.onAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            if (isAdmin) {
                                val selectedProducts = products.filter { it.id in selectedPostIds }
                                val anyVisible = selectedProducts.any { it.visible }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.bulkSetProductsVisibility(selectedPostIds, !anyVisible)
                                        selectedPostIds = emptyList()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("stock_bulk_visibility_button")
                                ) {
                                    Icon(
                                        imageVector = if (anyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = brand.primaryContent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(if (anyVisible) R.string.stock_bulk_hide else R.string.stock_bulk_show),
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                OutlinedButton(
                                    onClick = { offerDialogProducts = selectedProducts },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("stock_bulk_offer_button")
                                ) {
                                    Icon(Icons.Default.LocalOffer, contentDescription = null, tint = brand.accent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.stock_bulk_offer),
                                        color = brand.accent,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showBatchPhotoDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("stock_bulk_edit_photos_button")
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.stock_bulk_edit_photos),
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showBulkDeleteConfirm = true },
                                    border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("stock_bulk_delete_button")
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.stock_bulk_delete),
                                        color = brand.errorRed,
                                        fontWeight = FontWeight.SemiBold,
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
        }
    ) { innerPadding ->
        val stockListColumn: @Composable (Modifier) -> Unit = { listModifier ->
            LazyColumn(
                modifier = listModifier.testTag("stock_lazy_column"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = rememberImeSafeListBottomPadding(extraBottom = 104.dp)
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(stringResource(R.string.variants_search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = brand.secondaryContent) },
                        trailingIcon = if (query.isNotBlank()) {
                            {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", tint = brand.textMuted)
                                }
                            }
                        } else null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .background(brand.surface, RoundedCornerShape(12.dp))
                            .bringIntoViewOnFocus()
                            .testTag("stock_search_input")
                    )
                    Box {
                        OutlinedButton(
                            onClick = { showSortMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, brand.border),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("stock_sort_button")
                        ) {
                            Icon(Icons.Default.Sort, contentDescription = "Ordenar productos", tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = sortOption.label,
                                color = brand.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            StockSortOption.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = opt.label,
                                            fontWeight = if (sortOption == opt) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        sortOption = opt
                                        showSortMenu = false
                                    },
                                    modifier = Modifier.testTag("stock_sort_option_${opt.name.lowercase()}")
                                )
                            }
                        }
                    }
                    if (isAdmin) {
                        Box {
                            IconButton(
                                onClick = { showStockOverflowMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("stock_overflow_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.stock_overflow_menu_desc),
                                    tint = brand.primaryContent
                                )
                            }
                            DropdownMenu(
                                expanded = showStockOverflowMenu,
                                onDismissRequest = { showStockOverflowMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.stock_menu_import_products), fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null, tint = brand.accent) },
                                    onClick = {
                                        showStockOverflowMenu = false
                                        showImportDialog = true
                                    },
                                    modifier = Modifier.testTag("stock_menu_import_products")
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.stock_menu_download_template)) },
                                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = brand.primaryContent) },
                                    onClick = {
                                        showStockOverflowMenu = false
                                        shareImportCsvFile(
                                            context = context,
                                            fileName = "plantilla_productos_kazita.csv",
                                            csvBytes = buildImportTemplateCsv(),
                                            chooserTitle = context.getString(R.string.import_template_chooser)
                                        )
                                    },
                                    modifier = Modifier.testTag("stock_menu_download_template")
                                )
                                if (activeImportUndoRecord != null) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = stringResource(R.string.stock_menu_undo_import),
                                                color = brand.errorRed,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed) },
                                        onClick = {
                                            showStockOverflowMenu = false
                                            showUndoImportConfirm = true
                                        },
                                        modifier = Modifier.testTag("stock_menu_undo_import")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableFilters.forEach { option ->
                        val selected = filter == option
                        FilterChip(
                            selected = selected,
                            onClick = { filter = option },
                            label = {
                                Text(
                                    text = option.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier.testTag("stock_filter_${option.name.lowercase()}")
                        )
                    }
                    if (categories.size > 1) {
                        categories.forEach { cat ->
                            val selected = selectedCategory.equals(cat, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = if (selected) "" else cat },
                                label = {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.accent,
                                    selectedLabelColor = brand.onAccent
                                )
                            )
                        }
                    }
                }
            }

            if (isAdmin && visibleLowStockAlerts.isNotEmpty()) {
                item {
                    CollapsibleLowStockAlertRow(
                        products = visibleLowStockAlerts,
                        onDismissProduct = { viewModel.dismissLowStockAlert(it) },
                        onDismissAll = { viewModel.dismissAllLowStockAlerts() }
                    )
                }
            }
            if (isAdmin && outOfStockVariantAlerts.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.warningAmber.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, brand.warningAmber.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("variants_out_of_stock_alert_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.variants_out_of_stock_alert_title, outOfStockVariantAlerts.size),
                                color = brand.warningAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            outOfStockVariantAlerts.take(4).forEach { alert ->
                                Text(
                                    text = stringResource(R.string.variants_out_of_stock_alert_item, alert.variantLabel, alert.productName),
                                    color = brand.textPrimary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable {
                                        val target = products.firstOrNull { it.id == alert.productId }
                                        if (target != null) {
                                            viewModel.loadProductVariantsIfNeeded(target.id, includeDeleted = true, includePrivateCost = isAdmin)
                                            variantsManagerProduct = target
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_products_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.empty_products_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = if (products.isEmpty()) {
                                    stringResource(R.string.empty_products_body)
                                } else {
                                    stringResource(R.string.empty_products_filter_body)
                                },
                                color = brand.textMuted,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                            if (products.isEmpty() && isAdmin) {
                                Button(
                                    onClick = {
                                        editingProduct = null
                                        showProductDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("empty_products_cta_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.empty_products_cta),
                                        color = brand.onAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showImportDialog = true },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("empty_products_import_button")
                                ) {
                                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.stock_menu_import_products),
                                        color = brand.primaryContent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (products.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = {
                                        query = ""
                                        filter = StockFilterOption.ALL
                                        selectedCategory = ""
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("Limpiar filtros", color = brand.primaryContent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { prod ->
                    val isSelected = prod.id in selectedPostIds
                    val isExpanded = prod.id in expandedVariantProductIds
                    CompactStockProductRow(
                        product = prod,
                        isAdmin = isAdmin,
                        isSelected = isSelected,
                        waitingCount = waitlistCounts[prod.id] ?: 0,
                        isVariantsExpanded = isExpanded,
                        variantsList = variantsByProductId[prod.id].orEmpty(),
                        isVariantsLoading = prod.id in variantsLoadingIds,
                        onToggleExpandVariants = {
                            val next = if (isExpanded) {
                                expandedVariantProductIds - prod.id
                            } else {
                                viewModel.loadProductVariantsIfNeeded(prod.id, includeDeleted = false, includePrivateCost = isAdmin)
                                expandedVariantProductIds + prod.id
                            }
                            expandedVariantProductIds = next
                        },
                        onAdjustVariantDelta = { variantId, delta ->
                            viewModel.adjustVariantStock(prod.id, variantId, delta)
                        },
                        onRequestVariantExactQty = { variant ->
                            exactQtyVariant = prod to variant
                        },
                        onOpenVariantsManager = {
                            viewModel.loadProductVariantsIfNeeded(prod.id, includeDeleted = true, includePrivateCost = isAdmin)
                            variantsManagerProduct = prod
                        },
                        onRowClick = {
                            if (selectedPostIds.isNotEmpty()) {
                                toggleSelection(prod.id)
                            } else if (isAdmin) {
                                quickEditProduct = prod
                            }
                        },
                        onRowLongClick = { toggleSelection(prod.id) },
                        onStepStock = { delta -> viewModel.quickRestockProduct(prod.id, delta) },
                        onTapExactQty = { exactQtyProduct = prod },
                        onMenuEdit = {
                            editingProduct = prod
                            showProductDialog = true
                        },
                        onMenuToggleVisibility = { viewModel.toggleProductVisibility(prod.id) },
                        onMenuOffer = { offerDialogProducts = listOf(prod) },
                        onMenuWaitlist = { waitlistTargetProduct = prod },
                        onMenuDelete = { productPendingDelete = prod }
                    )
                }
            }
        }
        }

        if (isSplitDetailMode) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .testTag("stock_split_container")
            ) {
                stockListColumn(
                    Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                )
                VerticalDivider(color = brand.border)
                Surface(
                    color = brand.surface,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .testTag("stock_split_detail_pane")
                ) {
                    val splitTarget = quickEditProduct?.let { sel ->
                        products.firstOrNull { it.id == sel.id } ?: sel
                    }
                    if (splitTarget != null) {
                        QuickProductEditSheetContent(
                            product = splitTarget,
                            callerIsOwner = callerIsOwner,
                            onDismiss = { quickEditProduct = null },
                            onSaveQuick = { price, stock, minStock, visible, allowPreOrder ->
                                val ok = viewModel.updateProductQuickFields(
                                    productId = splitTarget.id,
                                    salePrice = price,
                                    stock = stock,
                                    minStock = minStock,
                                    visible = visible,
                                    allowPreOrderWithoutStock = allowPreOrder,
                                    offer = splitTarget.offer
                                )
                                if (ok) quickEditProduct = null
                            },
                            onOpenOffer = {
                                offerDialogProducts = listOf(splitTarget)
                            },
                            onOpenFullEdit = {
                                editingProduct = splitTarget
                                showProductDialog = true
                            },
                            onOpenVariantsManager = {
                                viewModel.loadProductVariantsIfNeeded(splitTarget.id, includeDeleted = true, includePrivateCost = isAdmin)
                                variantsManagerProduct = splitTarget
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = brand.primaryContent.copy(alpha = 0.65f),
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = stringResource(R.string.stock_split_empty_hint),
                                    color = brand.textMuted,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            stockListColumn(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            )
        }
    }

    val quickTarget = quickEditProduct
    if (!isSplitDetailMode && quickTarget != null && isAdmin) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { quickEditProduct = null },
            sheetState = sheetState,
            containerColor = brand.surface
        ) {
            QuickProductEditSheetContent(
                product = quickTarget,
                callerIsOwner = callerIsOwner,
                onDismiss = { quickEditProduct = null },
                onSaveQuick = { price, stock, minStock, visible, allowPreOrder ->
                    val ok = viewModel.updateProductQuickFields(
                        productId = quickTarget.id,
                        salePrice = price,
                        stock = stock,
                        minStock = minStock,
                        visible = visible,
                        allowPreOrderWithoutStock = allowPreOrder,
                        offer = quickTarget.offer
                    )
                    if (ok) quickEditProduct = null
                },
                onOpenOffer = {
                    quickEditProduct = null
                    offerDialogProducts = listOf(quickTarget)
                },
                onOpenFullEdit = {
                    quickEditProduct = null
                    editingProduct = quickTarget
                    showProductDialog = true
                },
                onOpenVariantsManager = {
                    quickEditProduct = null
                    viewModel.loadProductVariantsIfNeeded(quickTarget.id, includeDeleted = true, includePrivateCost = isAdmin)
                    variantsManagerProduct = quickTarget
                }
            )
        }
    }

    val exactTarget = exactQtyProduct
    if (exactTarget != null && isAdmin) {
        ExactQuantityDialog(
            title = stringResource(R.string.stock_exact_qty_title, exactTarget.name),
            label = stringResource(R.string.stock_exact_qty_label),
            initialQty = exactTarget.stock,
            minQty = 0,
            maxQty = 99999,
            inputTestTag = "stock_exact_qty_input",
            confirmTestTag = "confirm_exact_stock_button",
            onDismiss = { exactQtyProduct = null },
            onConfirm = { newQty ->
                if (viewModel.setExactProductStock(exactTarget.id, newQty)) {
                    exactQtyProduct = null
                }
            }
        )
    }

    val offerTargets = offerDialogProducts
    if (!offerTargets.isNullOrEmpty() && isAdmin) {
        val isSingle = offerTargets.size == 1
        val title = if (isSingle) {
            "Oferta • ${offerTargets.first().name}"
        } else {
            stringResource(R.string.stock_bulk_offer_title, offerTargets.size)
        }
        ProductOfferQuickDialog(
            title = title,
            initialOffer = if (isSingle) offerTargets.first().offer else null,
            referencePrice = if (isSingle) offerTargets.first().salePrice else null,
            onDismiss = { offerDialogProducts = null },
            onApply = { offer ->
                if (isSingle) {
                    viewModel.saveProductOffer(offerTargets.first().id, offer)
                } else {
                    viewModel.bulkApplyProductOffer(offerTargets.map { it.id }, offer)
                    selectedPostIds = emptyList()
                }
                offerDialogProducts = null
            }
        )
    }

    if (showProductDialog) {
        val currentEdit = editingProduct
        ProductEditorDialog(
            initial = currentEdit,
            callerIsOwner = callerIsOwner,
            storeId = activeStore?.id.orEmpty(),
            variantCount = currentEdit?.variantCount ?: 0,
            onOpenVariantsManager = if (currentEdit != null) {
                {
                    showProductDialog = false
                    viewModel.loadProductVariantsIfNeeded(currentEdit.id, includeDeleted = true, includePrivateCost = isAdmin)
                    variantsManagerProduct = currentEdit
                }
            } else null,
            onDismiss = { showProductDialog = false },
            onSave = { name, category, stock, minStock, salePrice, unitCost, fixedProfit, photoUrl, colors, visible, allowPreOrder, preOrderDepositAmount, commission, offer, description, photoVersion, galleryPhotos ->
                val ok = viewModel.saveProduct(
                    existingId = editingProduct?.id,
                    name = name,
                    category = category,
                    stock = stock,
                    minStock = minStock,
                    salePrice = salePrice,
                    unitCost = unitCost,
                    fixedSellerProfit = fixedProfit,
                    photoUrl = photoUrl,
                    detectedColors = colors,
                    visible = visible,
                    allowPreOrderWithoutStock = allowPreOrder,
                    preOrderDepositAmount = preOrderDepositAmount,
                    commission = commission,
                    offer = offer,
                    description = description,
                    photoVersion = photoVersion,
                    galleryPhotos = galleryPhotos
                )
                if (ok) showProductDialog = false
            }
        )
    }

    val vmProd = variantsManagerProduct
    if (vmProd != null && isAdmin) {
        val latestProd = products.firstOrNull { it.id == vmProd.id } ?: vmProd
        ProductVariantsManagerDialog(
            product = latestProd,
            initialVariants = variantsByProductId[latestProd.id].orEmpty(),
            storeId = activeStore?.id.orEmpty(),
            callerIsManager = isAdmin,
            onDismiss = { variantsManagerProduct = null },
            onSave = { attrs, updatedVariants, _ ->
                if (viewModel.saveProductVariants(latestProd.id, attrs, updatedVariants)) {
                    variantsManagerProduct = null
                }
            }
        )
    }

    val exactVarPair = exactQtyVariant
    if (exactVarPair != null && isAdmin) {
        val (p, v) = exactVarPair
        ExactQuantityDialog(
            title = "${p.name} · ${v.resolvedLabel(p.variantAttributes.map { it.name })}",
            label = stringResource(R.string.stock_exact_qty_label),
            initialQty = v.stock,
            minQty = 0,
            maxQty = 99999,
            inputTestTag = "variant_exact_qty_input",
            confirmTestTag = "confirm_exact_variant_stock_button",
            onDismiss = { exactQtyVariant = null },
            onConfirm = { newQty ->
                if (viewModel.setExactVariantStock(p.id, v.id, newQty)) {
                    exactQtyVariant = null
                }
            }
        )
    }

    if (showBatchPhotoDialog) {
        val batchTargets = remember(products, selectedPostIds) {
            products.filter { it.id in selectedPostIds }
        }
        BatchPhotoEditorDialog(
            storeId = activeStore?.id.orEmpty(),
            products = batchTargets,
            onDismiss = { showBatchPhotoDialog = false },
            onCompleted = { result ->
                if (result.updatedPhotosByProductId.isNotEmpty()) {
                    viewModel.applyProductPhotoBatchUpdate(result.updatedPhotosByProductId)
                }
            },
            onRevertProductPhoto = { productId, restoredUrl, restoredVersion ->
                viewModel.applySingleProductPhotoRevert(productId, restoredUrl, restoredVersion)
            }
        )
    }

    val deletingTarget = productPendingDelete
    if (deletingTarget != null) {
        AlertDialog(
            onDismissRequest = { productPendingDelete = null },
            containerColor = brand.surface,
            title = {
                Text(
                    text = "Eliminar producto",
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary
                )
            },
            text = {
                Text(
                    text = "¿Eliminar '${deletingTarget.name}'? Se borrará del stock y del catálogo público, pero tus ventas y encargos pasados se conservarán intactos.",
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteProduct(deletingTarget.id)
                        productPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_product_button")
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { productPendingDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }

    if (showBulkDeleteConfirm && selectedPostIds.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteConfirm = false },
            containerColor = brand.surface,
            title = {
                Text(
                    text = stringResource(R.string.stock_bulk_delete_title, selectedPostIds.size),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.stock_bulk_delete_body, selectedPostIds.size),
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.bulkDeleteProducts(selectedPostIds)
                        selectedPostIds = emptyList()
                        showBulkDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_bulk_delete_products_button")
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showBulkDeleteConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }

    if (showImportDialog && isAdmin) {
        ProductBulkImportDialog(
            state = productImportState,
            activeUndoRecord = activeImportUndoRecord,
            isUndoing = isUndoingProductImport,
            isPublishingCatalog = isPublishingCatalog,
            onDismiss = {
                viewModel.resetProductImportState()
                showImportDialog = false
            },
            onPickFile = {
                importFileLauncher.launch(arrayOf("*/*"))
            },
            onDownloadTemplate = {
                shareImportCsvFile(
                    context = context,
                    fileName = "plantilla_productos_kazita.csv",
                    csvBytes = buildImportTemplateCsv(),
                    chooserTitle = context.getString(R.string.import_template_chooser)
                )
            },
            onSelectSheet = viewModel::selectProductImportSheet,
            onRemapColumn = viewModel::remapProductImportColumn,
            onSelectMode = viewModel::setProductImportMode,
            onToggleRowSelection = viewModel::toggleProductImportRowSelection,
            onSelectAllValid = viewModel::setAllActionableImportRowsSelected,
            onStartImport = { viewModel.executeProductImport() },
            onResumeImport = { viewModel.resumeProductImport() },
            onDownloadErrorRows = { headers, errorRows ->
                shareImportCsvFile(
                    context = context,
                    fileName = "errores_importacion_kazita.csv",
                    csvBytes = buildImportErrorsCsv(headers, errorRows),
                    chooserTitle = context.getString(R.string.import_errors_chooser)
                )
            },
            onPublishCatalog = { viewModel.publishCatalogSnapshotOnly() },
            onRequestUndoImport = { showUndoImportConfirm = true },
            onResetToPickAnother = { viewModel.resetProductImportState() }
        )
    }

    val undoRecord = activeImportUndoRecord
    if (showUndoImportConfirm && undoRecord != null && isAdmin) {
        AlertDialog(
            onDismissRequest = { if (!isUndoingProductImport) showUndoImportConfirm = false },
            containerColor = brand.surface,
            title = {
                Text(
                    text = stringResource(R.string.import_undo_confirm_title),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.import_undo_confirm_body, undoRecord.createdCount),
                    color = brand.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.undoLastProductImport()
                        showUndoImportConfirm = false
                    },
                    enabled = !isUndoingProductImport,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_undo_product_import_button")
                ) {
                    Text(
                        text = stringResource(R.string.import_undo_confirm_cta),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUndoImportConfirm = false },
                    enabled = !isUndoingProductImport,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactStockProductRow(
    product: KazitaProduct,
    isAdmin: Boolean,
    isSelected: Boolean,
    waitingCount: Int = 0,
    isVariantsExpanded: Boolean = false,
    variantsList: List<ProductVariant> = emptyList(),
    isVariantsLoading: Boolean = false,
    onToggleExpandVariants: () -> Unit = {},
    onAdjustVariantDelta: (variantId: String, delta: Int) -> Unit = { _, _ -> },
    onRequestVariantExactQty: (ProductVariant) -> Unit = {},
    onOpenVariantsManager: () -> Unit = {},
    onRowClick: () -> Unit,
    onRowLongClick: () -> Unit,
    onStepStock: (Int) -> Unit,
    onTapExactQty: () -> Unit,
    onMenuEdit: () -> Unit,
    onMenuToggleVisibility: () -> Unit,
    onMenuOffer: () -> Unit,
    onMenuWaitlist: () -> Unit = {},
    onMenuDelete: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val priceResolved = product.resolveEffectivePrice()
    var showOverflow by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) brand.accent.copy(alpha = 0.10f) else brand.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = when {
                isSelected -> brand.accent
                !product.visible -> brand.textMuted.copy(alpha = 0.45f)
                else -> brand.border
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 74.dp)
            .combinedClickable(
                onClick = onRowClick,
                onLongClick = onRowLongClick
            )
            .testTag("stock_product_card_${product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                ProductThumbnailBox(
                    photoUrl = product.photoUrl,
                    productName = product.name,
                    category = product.category,
                    size = 48.dp,
                    dimmed = product.isOutOfStock
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Seleccionado",
                        tint = brand.accent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(18.dp)
                            .background(brand.surface, RoundedCornerShape(999.dp))
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = product.name + if (!product.visible) " (Oculto)" else "",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = product.category.ifBlank { "General" },
                        color = brand.textMuted,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text("•", color = brand.textMuted, fontSize = 11.5.sp)
                    if (priceResolved.hasActiveOffer) {
                        Text(
                            text = formatCurrency(priceResolved.basePrice),
                            color = brand.textMuted,
                            fontSize = 11.sp,
                            textDecoration = TextDecoration.LineThrough,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = formatCurrency(priceResolved.effectivePrice),
                        color = brand.accent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        maxLines = 1
                    )
                    if (priceResolved.hasActiveOffer) {
                        Surface(
                            color = brand.accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "-${priceResolved.discountPercent}%",
                                color = brand.accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (product.hasVariants || !isAdmin || product.isOutOfStock || product.isLowStock || waitingCount > 0) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (product.hasVariants) {
                            Surface(
                                color = brand.primary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .clickable { onToggleExpandVariants() }
                                    .testTag("stock_variants_badge_${product.id}")
                            ) {
                                Text(
                                    text = stringResource(R.string.variants_count_badge, product.variantCount.coerceAtLeast(variantsList.count { !it.deleted })),
                                    color = brand.primaryContent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (!isAdmin || product.isOutOfStock || product.isLowStock) {
                            CompactStockStatusBadge(product = product, showExactCount = !isAdmin)
                        }
                        if (waitingCount > 0) {
                            Surface(
                                color = brand.warningAmber.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.testTag("stock_waitlist_badge_${product.id}")
                            ) {
                                Text(
                                    text = stringResource(R.string.waitlist_waiting_count, waitingCount),
                                    color = brand.warningAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isAdmin) {
                if (product.hasVariants) {
                    Surface(
                        color = brand.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onToggleExpandVariants() }
                            .testTag("stock_expand_variants_${product.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${product.stock}",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = if (isVariantsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = stringResource(R.string.variants_manage_button),
                                tint = brand.primaryContent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    HoldRepeatStockStepper(
                        productId = product.id,
                        stock = product.stock,
                        onStep = onStepStock,
                        onTapNumber = onTapExactQty
                    )
                }
                Box {
                    IconButton(
                        onClick = { showOverflow = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("stock_menu_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Más acciones para ${product.name}",
                            tint = brand.secondaryContent
                        )
                    }
                    DropdownMenu(
                        expanded = showOverflow,
                        onDismissRequest = { showOverflow = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.stock_menu_edit)) },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                showOverflow = false
                                onMenuEdit()
                            },
                            modifier = Modifier.testTag("edit_product_${product.id}")
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(
                                        if (product.visible) R.string.stock_menu_hide else R.string.stock_menu_show
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (product.visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                showOverflow = false
                                onMenuToggleVisibility()
                            },
                            modifier = Modifier.testTag("toggle_visibility_${product.id}")
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.stock_menu_offer)) },
                            leadingIcon = { Icon(Icons.Default.LocalOffer, contentDescription = null, tint = brand.accent) },
                            onClick = {
                                showOverflow = false
                                onMenuOffer()
                            },
                            modifier = Modifier.testTag("offer_product_${product.id}")
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.waitlist_add_short_cta)) },
                            leadingIcon = { Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = brand.warningAmber) },
                            onClick = {
                                showOverflow = false
                                onMenuWaitlist()
                            },
                            modifier = Modifier.testTag("waitlist_product_${product.id}")
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.stock_menu_delete), color = brand.errorRed) },
                            leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed) },
                            onClick = {
                                showOverflow = false
                                onMenuDelete()
                            },
                            modifier = Modifier.testTag("delete_product_${product.id}")
                        )
                    }
                }
            }
        }
        if (product.hasVariants && isVariantsExpanded) {
            Box(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)) {
                StockExpandedVariantGrid(
                    product = product,
                    variants = variantsList,
                    isLoading = isVariantsLoading,
                    isAdmin = isAdmin,
                    onAdjustDelta = onAdjustVariantDelta,
                    onRequestExactQty = onRequestVariantExactQty,
                    onOpenManager = onOpenVariantsManager
                )
            }
        }
    }
}

@Composable
private fun CompactStockStatusBadge(
    product: KazitaProduct,
    showExactCount: Boolean
) {
    val brand = LocalKazitaBrand.current
    val amberText = brand.warningAmber
    val amberBg = StockAmber.copy(alpha = if (brand.isDark) 0.22f else 0.15f)
    when {
        product.isOutOfStock && product.allowPreOrderWithoutStock -> {
            StockBadgeChip(
                stock = product.stock,
                minStock = product.minStock,
                isOutOfStock = true,
                allowPreOrderWithoutStock = true
            )
        }
        product.isOutOfStock -> {
            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = "Sin stock",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        product.isLowStock -> {
            Surface(color = amberBg, shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = if (showExactCount) "Poco stock (${product.stock} u.)" else "Poco stock",
                    color = amberText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        showExactCount -> {
            Surface(color = brand.positiveGreen.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
                Text(
                    text = "Disponible (${product.stock} u.)",
                    color = brand.positiveGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun HoldRepeatStockStepper(
    productId: String,
    stock: Int,
    onStep: (Int) -> Unit,
    onTapNumber: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val scope = rememberCoroutineScope()

    Surface(
        color = brand.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, brand.border)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(enabled = stock > 0) { onStep(-1) }
                    .pointerInput(productId, stock) {
                        detectTapGestures(
                            onLongPress = {
                                val job = scope.launch {
                                    while (true) {
                                        onStep(-1)
                                        delay(130L)
                                    }
                                }
                                job.invokeOnCompletion { }
                            }
                        )
                    }
                    .testTag("restock_minus1_$productId")
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Restar 1 unidad",
                    tint = if (stock > 0) brand.secondaryContent else brand.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { onTapNumber() }
                    .padding(horizontal = 6.dp)
                    .testTag("stock_qty_$productId")
            ) {
                Text(
                    text = stock.toString(),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    maxLines = 1
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onStep(1) }
                    .pointerInput(productId) {
                        detectTapGestures(
                            onLongPress = {
                                val job = scope.launch {
                                    while (true) {
                                        onStep(1)
                                        delay(130L)
                                    }
                                }
                                job.invokeOnCompletion { }
                            }
                        )
                    }
                    .testTag("restock_plus1_$productId")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Sumar 1 unidad",
                    tint = brand.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickProductEditSheetContent(
    product: KazitaProduct,
    callerIsOwner: Boolean,
    onDismiss: () -> Unit,
    onSaveQuick: (price: Double, stock: Int, minStock: Int, visible: Boolean, allowPreOrder: Boolean) -> Unit,
    onOpenOffer: () -> Unit,
    onOpenFullEdit: () -> Unit,
    onOpenVariantsManager: () -> Unit = {}
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var priceText by rememberSaveable(product.id) {
        mutableStateOf(if (product.salePrice % 1.0 == 0.0) product.salePrice.toInt().toString() else product.salePrice.toString())
    }
    var stockText by rememberSaveable(product.id) { mutableStateOf(product.stock.toString()) }
    var minStockText by rememberSaveable(product.id) { mutableStateOf(product.minStock.toString()) }
    var visible by rememberSaveable(product.id) { mutableStateOf(product.visible) }
    var allowPreOrder by rememberSaveable(product.id) { mutableStateOf(product.allowPreOrderWithoutStock) }

    val parsedPrice = priceText.toDoubleOrNull() ?: 0.0
    val canSave = parsedPrice > 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = product.name,
            color = brand.textPrimary,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp
        )
        if (product.description.isNotBlank()) {
            Text(
                text = product.description,
                color = brand.textMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier.testTag("quick_edit_description_text")
            )
        }
        Text(
            text = stringResource(R.string.stock_quick_edit_title),
            color = brand.textMuted,
            fontSize = 12.5.sp
        )
        OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("Precio de venta ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("quick_edit_price_input")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = stockText,
                onValueChange = { if (!product.hasVariants) stockText = it.filter { ch -> ch.isDigit() } },
                enabled = !product.hasVariants,
                label = { Text(if (product.hasVariants) "Stock total (variantes)" else "Stock actual") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .bringIntoViewOnFocus()
                    .testTag("quick_edit_stock_input")
            )
            OutlinedTextField(
                value = minStockText,
                onValueChange = { minStockText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Stock mínimo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .bringIntoViewOnFocus()
                    .testTag("quick_edit_min_stock_input")
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { visible = !visible },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Visible en catálogo público", color = brand.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Switch(
                checked = visible,
                onCheckedChange = { visible = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = brand.accent)
            )
        }
        if (callerIsOwner) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { allowPreOrder = !allowPreOrder },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Permitir encargo sin stock", color = brand.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Switch(
                    checked = allowPreOrder,
                    onCheckedChange = { allowPreOrder = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = brand.accent)
                )
            }
        }
        HorizontalDivider(color = brand.border)
        if (callerIsOwner) {
            OutlinedButton(
                onClick = onOpenVariantsManager,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("quick_edit_variants_button")
            ) {
                Text(
                    text = if (product.hasVariants) {
                        "${stringResource(R.string.variants_manage_button)} (${product.variantCount})"
                    } else {
                        stringResource(R.string.variants_toggle_label)
                    },
                    color = brand.primaryContent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        OutlinedButton(
            onClick = onOpenOffer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Default.LocalOffer, contentDescription = null, tint = brand.accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (product.offer != null) "Editar o quitar oferta" else stringResource(R.string.stock_menu_offer),
                color = brand.accent,
                fontWeight = FontWeight.Bold
            )
        }
        TextButton(
            onClick = onOpenFullEdit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text(
                text = stringResource(R.string.stock_quick_edit_full_btn),
                color = brand.primaryContent,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = {
                    onSaveQuick(
                        parsedPrice,
                        stockText.toIntOrNull() ?: 0,
                        minStockText.toIntOrNull() ?: 0,
                        visible,
                        allowPreOrder
                    )
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("confirm_quick_edit_button")
            ) {
                Text("Guardar", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExactQuantityDialog(
    title: String,
    label: String,
    initialQty: Int,
    minQty: Int,
    maxQty: Int,
    inputTestTag: String,
    confirmTestTag: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var qtyText by rememberSaveable(initialQty) { mutableStateOf(initialQty.toString()) }
    val parsed = qtyText.toIntOrNull()
    val isValid = parsed != null && parsed in minQty..maxQty

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, fontWeight = FontWeight.Bold, color = brand.textPrimary, fontSize = 17.sp)
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { if (parsed != null) onConfirm(parsed.coerceIn(minQty, maxQty)) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(confirmTestTag)
            ) {
                Text("Guardar", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    ) {
        OutlinedTextField(
            value = qtyText,
            onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
            label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            singleLine = true,
            isError = qtyText.isNotBlank() && !isValid,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag(inputTestTag)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Stock Row 360dp Light", showBackground = true, widthDp = 360)
@androidx.compose.ui.tooling.preview.Preview(name = "Stock Row 1200dp", showBackground = true, widthDp = 1200)
@Composable
private fun StockCompactRowPreview() {
    com.example.ui.theme.KazitaTheme(themeMode = com.example.ui.theme.ThemeMode.LIGHT) {
        val sample = KazitaProduct(
            id = "prev_1",
            name = "Campera Urbana Oversize",
            category = "Indumentaria",
            stock = 3,
            minStock = 4,
            salePrice = 45000.0
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalKazitaBrand.current.background)
                .padding(12.dp)
        ) {
            CompactStockProductRow(
                product = sample,
                isAdmin = true,
                isSelected = false,
                onRowClick = {},
                onRowLongClick = {},
                onStepStock = {},
                onTapExactQty = {},
                onMenuEdit = {},
                onMenuToggleVisibility = {},
                onMenuOffer = {},
                onMenuDelete = {}
            )
        }
    }
}

