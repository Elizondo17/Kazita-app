package com.example.ui.components

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CartLineItem
import com.example.data.model.DiscountEvaluationResult
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSale
import com.example.data.model.MAX_WHATSAPP_ORDER_LINES
import com.example.data.model.PartialPaymentAllocation
import com.example.data.model.ProductOffer
import com.example.data.model.ProductOfferType
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentRecord
import com.example.data.model.SalePaymentStatus
import com.example.data.model.StoreClient
import com.example.data.model.StoreLogoPreset
import com.example.data.model.StoreSummary
import com.example.data.model.WhatsappLineDestination
import com.example.data.model.WhatsappLineMatchStatus
import com.example.data.model.WhatsappParsedOrderLine
import com.example.data.model.buildWhatsappOrderReplyMessage
import com.example.data.model.computePartialPaymentAllocation
import com.example.data.model.resolveEffectivePriceForOffer
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.normalizeDiscountCode
import com.example.data.model.normalizeProductLookupKey
import com.example.data.model.parseWhatsappCatalogOrder
import com.example.data.model.parseWhatsappWaitlistMessage
import com.example.data.model.sanitizeMemberDisplayName
import com.example.data.model.sanitizeWhatsappNumber
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.ProductColorDetector
import com.example.util.SaleReceiptGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun rememberImeSafeListBottomPadding(extraBottom: Dp = 24.dp): Dp {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return navBottom + extraBottom
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.bringIntoViewOnFocus(): Modifier = composed {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    this
        .bringIntoViewRequester(bringIntoViewRequester)
        .onFocusEvent { focusState ->
            if (focusState.isFocused) {
                scope.launch {
                    bringIntoViewRequester.bringIntoView()
                    delay(180L)
                    bringIntoViewRequester.bringIntoView()
                }
            }
        }
}

@Composable
fun KazitaFormDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false
    ),
    buttons: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val brand = LocalKazitaBrand.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = brand.surface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, brand.border),
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp)
                    ) {
                        title()
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        content = content
                    )
                    HorizontalDivider(
                        color = brand.border,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        content = buttons
                    )
                }
            }
        }
    }
}

@Composable
fun KazitaLogoutConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        modifier = Modifier.testTag("logout_confirm_dialog"),
        title = {
            Text(
                text = stringResource(R.string.logout_confirm_title),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.logout_confirm_body),
                color = brand.textSecondary,
                fontSize = 13.5.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_logout_button")
            ) {
                Text(
                    text = stringResource(R.string.logout_confirm_action),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_logout_button")
            ) {
                Text(
                    text = stringResource(R.string.logout_cancel_action),
                    color = brand.textMuted,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    )
}

@Composable
fun StoreLogoAvatar(
    logoPresetId: String,
    customLogoUri: String,
    primaryColor: Color,
    accentColor: Color,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customBitmap: ImageBitmap? = remember(customLogoUri) {
        if (customLogoUri.isBlank()) null
        else runCatching {
            context.contentResolver.openInputStream(Uri.parse(customLogoUri))?.use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    val preset = StoreLogoPreset.fromId(logoPresetId)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(if (customBitmap != null) Color.White else primaryColor)
            .border(1.5.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        when {
            customBitmap != null -> {
                Image(
                    bitmap = customBitmap,
                    contentDescription = "Logo de tienda",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            preset == StoreLogoPreset.KAZITA_DEFAULT -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_kazita),
                    contentDescription = "Logo Kazita",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            else -> {
                val icon = when (preset) {
                    StoreLogoPreset.BOUTIQUE_BAG -> Icons.Default.ShoppingBag
                    StoreLogoPreset.BAZAR_HOME -> Icons.Default.Home
                    StoreLogoPreset.TECH_GADGET -> Icons.Default.Devices
                    StoreLogoPreset.COFFEE_MARKET -> Icons.Default.Coffee
                    else -> Icons.Default.Storefront
                }
                Icon(
                    imageVector = icon,
                    contentDescription = preset.label,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.56f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KazitaTopHeader(
    store: StoreSummary?,
    role: KazitaRole,
    screenTitle: String = "",
    onOpenMenu: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onBackToSuperuserPanel: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null
) {
    val brand = LocalKazitaBrand.current
    var showLogoutConfirm by remember { mutableStateOf(false) }
    val resolvedTitle = screenTitle.trim().ifBlank { store?.name ?: "Kazita" }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = brand.primary,
            titleContentColor = brand.onPrimary,
            actionIconContentColor = brand.onPrimary
        ),
        navigationIcon = {
            when {
                onBack != null -> {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("header_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = brand.onPrimary
                        )
                    }
                }
                onOpenMenu != null -> {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("header_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Abrir menú lateral",
                            tint = brand.onPrimary
                        )
                    }
                }
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (store != null) {
                    StoreLogoAvatar(
                        logoPresetId = store.logoPresetId,
                        customLogoUri = store.customLogoUri,
                        primaryColor = brand.primary,
                        accentColor = brand.accent,
                        size = 30.dp
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_kazita),
                        contentDescription = "Kazita",
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Text(
                    text = resolvedTitle,
                    color = brand.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("header_screen_title")
                )
            }
        },
        actions = {
            // Superuser Master Panel tiene su propia barra sin menú lateral, conserva el acceso directo con confirmación
            if (onOpenMenu == null && onBack == null && onLogout != null) {
                IconButton(
                    onClick = { showLogoutConfirm = true },
                    modifier = Modifier.testTag("header_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Cerrar sesión",
                        tint = brand.onPrimary
                    )
                }
            }
        }
    )

    if (showLogoutConfirm && onLogout != null) {
        KazitaLogoutConfirmDialog(
            onDismiss = { showLogoutConfirm = false },
            onConfirmLogout = {
                showLogoutConfirm = false
                onLogout()
            }
        )
    }
}

private data class StockBadgeStyle(
    val label: String,
    val bgColor: Color,
    val textColor: Color,
    val icon: ImageVector?
)

@Composable
fun StockBadgeChip(
    stock: Int,
    minStock: Int,
    isOutOfStock: Boolean = stock <= 0,
    allowPreOrderWithoutStock: Boolean = false,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    val safeStock = stock.coerceAtLeast(0)
    val amberText = brand.warningAmber
    val amberBg = StockAmber.copy(alpha = if (brand.isDark) 0.22f else 0.16f)

    val style = when {
        (isOutOfStock || safeStock <= 0) && allowPreOrderWithoutStock -> StockBadgeStyle(
            label = "Por encargo",
            bgColor = amberBg,
            textColor = amberText,
            icon = Icons.Default.BookmarkAdded
        )
        isOutOfStock || safeStock <= 0 -> StockBadgeStyle(
            label = "Sin stock",
            bgColor = MaterialTheme.colorScheme.errorContainer,
            textColor = MaterialTheme.colorScheme.onErrorContainer,
            icon = Icons.Default.ErrorOutline
        )
        safeStock <= minStock -> StockBadgeStyle(
            label = "Poco stock ($safeStock u.)",
            bgColor = amberBg,
            textColor = amberText,
            icon = null
        )
        else -> StockBadgeStyle(
            label = "Disponible ($safeStock u.)",
            bgColor = brand.positiveGreen.copy(alpha = 0.14f),
            textColor = brand.positiveGreen,
            icon = null
        )
    }
    Surface(
        color = style.bgColor,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (style.icon != null) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = style.textColor,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = style.label,
                color = style.textColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CollapsibleLowStockAlertRow(
    products: List<KazitaProduct>,
    onDismissProduct: (String) -> Unit,
    onDismissAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (products.isEmpty()) return
    val brand = LocalKazitaBrand.current
    val amberTint = brand.warningAmber
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = StockAmber.copy(alpha = if (brand.isDark) 0.14f else 0.08f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("low_stock_collapsed_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("low_stock_collapsed_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = "Alerta de stock bajo",
                    tint = amberTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Stock bajo (${products.size})",
                    color = amberTint,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer stock bajo" else "Ver productos con stock bajo",
                    tint = amberTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 8.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HorizontalDivider(color = StockAmber.copy(alpha = 0.28f))
                    products.forEach { prod ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("low_stock_item_${prod.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = prod.name,
                                color = brand.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${prod.stock} u. (mín. ${prod.minStock})",
                                color = amberTint,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            IconButton(
                                onClick = { onDismissProduct(prod.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("dismiss_low_stock_${prod.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Ocultar alerta de ${prod.name}",
                                    tint = brand.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onDismissAll,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dismiss_all_low_stock_button")
                        ) {
                            Text(
                                text = "Ocultar todo",
                                color = amberTint,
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

@Composable
fun ProductThumbnailBox(
    photoUrl: String,
    productName: String,
    category: String,
    size: Dp = 56.dp,
    dimmed: Boolean = false,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    val context = LocalContext.current
    val isLocalContentUri = photoUrl.startsWith("content://") || photoUrl.startsWith("file://")
    val localBitmap: ImageBitmap? = remember(photoUrl) {
        if (!isLocalContentUri) null
        else runCatching {
            context.contentResolver.openInputStream(Uri.parse(photoUrl))?.use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    Box(
        modifier = modifier
            .size(size)
            .alpha(if (dimmed) 0.6f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .background(brand.surfaceVariant)
            .border(1.dp, brand.border, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        when {
            localBitmap != null -> {
                Image(
                    bitmap = localBitmap,
                    contentDescription = "Foto de $productName",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            photoUrl.startsWith("http://") || photoUrl.startsWith("https://") -> {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Foto de $productName",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            else -> {
                val icon = when {
                    category.contains("indumentaria", ignoreCase = true) ||
                        category.contains("ropa", ignoreCase = true) -> Icons.Default.ShoppingBag
                    category.contains("hogar", ignoreCase = true) ||
                        category.contains("bazar", ignoreCase = true) -> Icons.Default.Home
                    else -> Icons.Default.Inventory2
                }
                Icon(
                    imageVector = icon,
                    contentDescription = productName,
                    tint = brand.secondaryContent,
                    modifier = Modifier.size(size * 0.48f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductColorChipsRow(
    colors: List<String>,
    modifier: Modifier = Modifier
) {
    if (colors.isEmpty()) return
    val brand = LocalKazitaBrand.current
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        colors.take(4).forEach { colorName ->
            Surface(
                color = brand.surfaceVariant,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(0.8.dp, brand.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(ProductColorDetector.colorNameToColor(colorName))
                            .border(0.6.dp, brand.border, CircleShape)
                    )
                    Text(
                        text = colorName,
                        color = brand.textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

fun sharePlainText(context: Context, text: String, chooserTitle: String = "Compartir") {
    if (text.isBlank()) return
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    } catch (_: Exception) {
        Toast.makeText(context, "No se pudo abrir el menú para compartir.", Toast.LENGTH_SHORT).show()
    }
}

fun openWhatsAppChat(context: Context, rawPhone: String, message: String) {
    val digits = sanitizeWhatsappNumber(rawPhone)
    if (digits.isBlank()) {
        sharePlainText(context, message, "Compartir")
        return
    }
    val encoded = Uri.encode(message)
    val targetUrl = "https://wa.me/$digits?text=$encoded"
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
        context.startActivity(intent)
    } catch (_: Exception) {
        sharePlainText(context, message, "Enviar por WhatsApp")
    }
}

fun openSafeExternalUrl(context: Context, url: String) {
    val clean = url.trim()
    if (!clean.startsWith("https://", ignoreCase = true) && !clean.startsWith("http://", ignoreCase = true)) {
        Toast.makeText(context, "Enlace no disponible.", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No se encontró una app compatible para abrir el enlace.", Toast.LENGTH_SHORT).show()
    }
}

fun openBatteryOptimizationSettings(context: Context) {
    val opened = runCatching {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.isSuccess
    if (!opened) {
        runCatching {
            val detailsIntent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(detailsIntent)
        }.onFailure {
            Toast.makeText(context, "Abre Ajustes > Aplicaciones > Kazita > Batería.", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun ShareReceiptDialog(
    sale: KazitaSale,
    storeName: String,
    kazitaBrandHidden: Boolean = false,
    paymentInfo: com.example.data.model.StorePaymentInfo? = null,
    bankInfoVisibility: com.example.data.model.ReceiptBankInfoVisibility = com.example.data.model.ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val scope = rememberCoroutineScope()
    var isGeneratingPdf by remember { mutableStateOf(false) }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = brand.accent)
                Text(
                    text = stringResource(R.string.receipt_share_dialog_title, sale.shortReceiptCode()),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    fontSize = 16.sp
                )
            }
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cerrar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
        }
    ) {
        Button(
            onClick = {
                SaleReceiptGenerator.shareReceiptWhatsappText(
                    context = context,
                    sale = sale,
                    storeName = storeName,
                    paymentInfo = paymentInfo,
                    bankInfoVisibility = bankInfoVisibility
                )
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("receipt_share_whatsapp_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.receipt_share_whatsapp_option),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        OutlinedButton(
            onClick = {
                if (!isGeneratingPdf) {
                    isGeneratingPdf = true
                    scope.launch {
                        val res = runCatching {
                            withContext(Dispatchers.IO) {
                                SaleReceiptGenerator.generateReceiptPdf(
                                    context = context,
                                    sale = sale,
                                    storeName = storeName,
                                    kazitaBrandHidden = kazitaBrandHidden,
                                    paymentInfo = paymentInfo,
                                    bankInfoVisibility = bankInfoVisibility
                                )
                            }
                        }
                        isGeneratingPdf = false
                        res.onSuccess { pdfFile ->
                            SaleReceiptGenerator.shareReceiptPdf(
                                context = context,
                                pdfFile = pdfFile,
                                sale = sale,
                                storeName = storeName,
                                paymentInfo = paymentInfo,
                                bankInfoVisibility = bankInfoVisibility
                            )
                            onDismiss()
                        }.onFailure { err ->
                            Toast.makeText(
                                context,
                                err.message ?: "No se pudo generar el comprobante PDF.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            },
            enabled = !isGeneratingPdf,
            border = BorderStroke(1.2.dp, brand.primaryContent.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("receipt_share_pdf_button")
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isGeneratingPdf) "Generando PDF..." else stringResource(R.string.receipt_share_pdf_option),
                color = brand.primaryContent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            color = brand.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, brand.border)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "${storeName.ifBlank { "Kazita" }} • ${formatDateTimeShort(sale.createdAtMs)}",
                    color = brand.textSecondary,
                    fontSize = 11.5.sp
                )
                if (sale.clientName.isNotBlank()) {
                    Text(
                        text = "Cliente: ${sale.clientName}",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = "Total: ${formatCurrency(sale.totalAmount)} (${sale.resolvedPaymentMethod().label})",
                    color = brand.accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                val pending = sale.resolvedBalancePending()
                if (pending > 0.01) {
                    Text(
                        text = "Saldo pendiente: ${formatCurrency(pending)}",
                        color = brand.warningAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SalePaymentStatusPill(
    status: SalePaymentStatus,
    balancePending: Double,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    val (bg, fg, label) = when (status) {
        SalePaymentStatus.PAGADA -> Triple(brand.positiveGreen.copy(alpha = 0.14f), brand.positiveGreen, "Pagada")
        SalePaymentStatus.PARCIAL -> Triple(StockAmber.copy(alpha = 0.16f), brand.warningAmber, "Debe ${formatCurrency(balancePending)}")
        SalePaymentStatus.PENDIENTE -> Triple(brand.errorRed.copy(alpha = 0.14f), brand.errorRed, "A cuenta ${formatCurrency(balancePending)}")
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun PartialPaymentAllocationBanner(
    allocation: PartialPaymentAllocation,
    paidLabel: String = "Cobrado ahora",
    remainingLabel: String = "Saldo pendiente",
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    val remainingColor = if (allocation.remainingBalance > 0.01) brand.warningAmber else brand.positiveGreen
    Surface(
        color = brand.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, brand.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(paidLabel, color = brand.textMuted, fontSize = 11.sp)
                Text(
                    text = formatCurrency(allocation.paidAmount),
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(remainingLabel, color = brand.textMuted, fontSize = 11.sp)
                Text(
                    text = formatCurrency(allocation.remainingBalance),
                    color = remainingColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun ClientEditorDialog(
    initial: StoreClient?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var name by rememberSaveable(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var contact by rememberSaveable(initial?.id) { mutableStateOf(initial?.contact ?: "") }
    var notes by rememberSaveable(initial?.id) { mutableStateOf(initial?.notes ?: "") }

    val launchContactPicker = rememberPhoneContactPickerLauncher { pickedName, pickedPhone ->
        if (pickedName.isNotBlank()) name = pickedName
        if (pickedPhone.isNotBlank()) contact = pickedPhone
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Nuevo Cliente" else "Editar Cliente",
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary,
                fontSize = 18.sp
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { onSave(name, contact, notes) },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_client_button")
            ) {
                Text("Guardar", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    ) {
        OutlinedButton(
            onClick = launchContactPicker,
            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("pick_contact_button")
        ) {
            Icon(Icons.Default.Contacts, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Elegir contacto del teléfono",
                color = brand.primaryContent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre del cliente *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Next) }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("client_name_input")
        )
        OutlinedTextField(
            value = contact,
            onValueChange = { contact = it },
            label = { Text("Teléfono / WhatsApp (opcional)") },
            placeholder = { Text("+5491155551234") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Next) }
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("client_contact_input")
        )
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notas / historial (opcional)") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordSalePaymentDialog(
    sale: KazitaSale,
    suggestedAmount: Double? = null,
    onShowQuickPay: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, method: SalePaymentMethod, note: String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    val maxPending = sale.resolvedBalancePending()
    val initialAmount = suggestedAmount?.takeIf { it > 0.01 && it <= maxPending + 0.01 } ?: maxPending
    var amountText by rememberSaveable(sale.id, maxPending, suggestedAmount) {
        mutableStateOf(
            if (initialAmount % 1.0 == 0.0) initialAmount.toInt().toString() else initialAmount.toString()
        )
    }
    var selectedMethodName by rememberSaveable(sale.id) {
        mutableStateOf(sale.resolvedPaymentMethod().name)
    }
    val selectedMethod = runCatching { SalePaymentMethod.valueOf(selectedMethodName) }
        .getOrDefault(sale.resolvedPaymentMethod())
    var note by rememberSaveable(sale.id) { mutableStateOf("") }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val isValidAmount = parsedAmount > 0.01 && parsedAmount <= maxPending + 0.01
    val allocation = computePartialPaymentAllocation(maxPending, parsedAmount)

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.collection_dialog_title),
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary,
                fontSize = 18.sp
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { onConfirm(parsedAmount.coerceAtMost(maxPending), selectedMethod, note) },
                enabled = isValidAmount,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_collection_button")
            ) {
                Text(
                    text = stringResource(R.string.collection_confirm_button),
                    color = brand.onAccent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    ) {
        Text(
            text = buildString {
                if (sale.clientName.isNotBlank()) append(sale.clientName).append(" • ")
                append(sale.shortReceiptCode())
                append(" • Pendiente: ")
                append(formatCurrency(maxPending))
            },
            color = brand.textSecondary,
            fontSize = 12.5.sp
        )
        if (suggestedAmount != null && suggestedAmount > 0.01 && suggestedAmount < maxPending - 0.01) {
            Text(
                text = "Sugerido: próxima cuota (${formatCurrency(suggestedAmount)})",
                color = brand.primaryContent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
        if (onShowQuickPay != null) {
            OutlinedButton(
                onClick = onShowQuickPay,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("collection_show_quick_pay_button")
            ) {
                Text(
                    text = stringResource(R.string.quick_pay_show_button),
                    color = brand.primaryContent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text(stringResource(R.string.collection_amount_label)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Next) }
            ),
            singleLine = true,
            isError = amountText.isNotBlank() && !isValidAmount,
            supportingText = if (parsedAmount > maxPending + 0.01) {
                { Text("No podés cobrar más que el saldo (${formatCurrency(maxPending)}).", color = brand.errorRed) }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("collection_amount_input")
        )
        PartialPaymentAllocationBanner(
            allocation = allocation,
            paidLabel = "Abono actual",
            remainingLabel = "Saldo restante"
        )
        Text(
            text = stringResource(R.string.sale_payment_method_label),
            color = brand.textPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SalePaymentMethod.entries.forEach { method ->
                FilterChip(
                    selected = selectedMethod == method,
                    onClick = { selectedMethodName = method.name },
                    label = { Text(method.label, fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier.testTag("collection_method_${method.name.lowercase()}")
                )
            }
        }
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text(stringResource(R.string.collection_note_label)) },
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
                .testTag("collection_note_input")
        )
    }
}

@Composable
fun SalePaymentsHistoryDialog(
    sale: KazitaSale,
    payments: List<SalePaymentRecord>,
    canVoid: Boolean,
    onDismiss: () -> Unit,
    onVoidPayment: (SalePaymentRecord) -> Unit,
    onRecordNewPayment: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val voidedIds = remember(payments) {
        payments.filter { it.isVoidEntry && it.voidedPaymentId.isNotBlank() }
            .map { it.voidedPaymentId }
            .toSet()
    }
    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${stringResource(R.string.sale_payments_history_title)} • ${sale.shortReceiptCode()}",
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary,
                fontSize = 16.sp
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cerrar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            if (sale.resolvedBalancePending() > 0.01) {
                Button(
                    onClick = onRecordNewPayment,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sale_record_collection_button),
                        color = brand.onAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    ) {
        Text(
            text = "Total: ${formatCurrency(sale.totalAmount)} • Pagado: ${formatCurrency(sale.resolvedAmountPaid())} • Saldo: ${formatCurrency(sale.resolvedBalancePending())}",
            color = brand.textSecondary,
            fontSize = 12.sp
        )
        if (payments.isEmpty()) {
            Text(
                text = "Sin cobros adicionales registrados todavía.",
                color = brand.textMuted,
                fontSize = 12.5.sp
            )
        } else {
            payments.forEach { p ->
                val isVoided = p.id in voidedIds
                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, brand.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = when {
                                    p.isVoidEntry -> "Anulación (-${formatCurrency(p.amount)})"
                                    isVoided -> "${formatCurrency(p.amount)} • Anulado"
                                    else -> "${formatCurrency(p.amount)} • ${p.paymentMethod.label}"
                                },
                                color = if (p.isVoidEntry || isVoided) brand.errorRed else brand.positiveGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = formatDateTimeShort(p.createdAtMs) +
                                    if (p.note.isNotBlank()) " • ${p.note}" else "",
                                color = brand.textMuted,
                                fontSize = 11.sp
                            )
                        }
                        if (canVoid && !p.isVoidEntry && !isVoided) {
                            TextButton(
                                onClick = { onVoidPayment(p) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("void_payment_${p.id}")
                            ) {
                                Icon(Icons.Default.Undo, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.sale_void_collection_button),
                                    color = brand.errorRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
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

@Composable
fun rememberPhoneContactPickerLauncher(
    onPicked: (name: String, phone: String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        runCatching {
            var pickedName = ""
            var pickedPhone = ""
            context.contentResolver.query(
                uri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    if (nameIdx >= 0) pickedName = cursor.getString(nameIdx)?.trim().orEmpty()
                    if (numIdx >= 0) pickedPhone = cursor.getString(numIdx)?.trim().orEmpty()
                }
            }
            if (pickedName.isNotBlank() || pickedPhone.isNotBlank()) {
                onPicked(pickedName, pickedPhone)
            }
        }
    }
    return {
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
        launcher.launch(intent)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductOfferQuickDialog(
    title: String,
    initialOffer: ProductOffer? = null,
    referencePrice: Double? = null,
    onDismiss: () -> Unit,
    onApply: (ProductOffer?) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var type by rememberSaveable { mutableStateOf(initialOffer?.offerType() ?: ProductOfferType.PERCENT) }
    var valueText by rememberSaveable {
        val v = initialOffer?.value ?: 0.0
        mutableStateOf(if (v <= 0.0) "" else if (v % 1.0 == 0.0) v.toInt().toString() else v.toString())
    }
    var label by rememberSaveable { mutableStateOf(initialOffer?.label.orEmpty()) }
    var durationDays by rememberSaveable { mutableStateOf<Int?>(if ((initialOffer?.endsAtMs ?: 0L) == 0L) 0 else null) }
    var endsAtMs by rememberSaveable { mutableStateOf(initialOffer?.endsAtMs ?: 0L) }

    val parsedValue = valueText.toDoubleOrNull() ?: 0.0
    val candidate = if (parsedValue > 0.0) {
        ProductOffer(type = type.name, value = parsedValue, endsAtMs = endsAtMs, label = label.trim())
    } else null
    val validCandidate = candidate != null && (
        referencePrice == null ||
            resolveEffectivePriceForOffer(referencePrice, candidate).hasActiveOffer
        )

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary,
                fontSize = 18.sp
            )
        },
        buttons = {
            if (initialOffer != null) {
                TextButton(
                    onClick = { onApply(null) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Quitar oferta", color = brand.errorRed, maxLines = 1, softWrap = false)
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { if (validCandidate) onApply(candidate) },
                enabled = validCandidate,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_quick_offer_button")
            ) {
                Text("Aplicar", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    ) {
        Text(
            text = stringResource(R.string.offer_type_label),
            color = brand.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ProductOfferType.entries.forEach { opt ->
                FilterChip(
                    selected = type == opt,
                    onClick = { type = opt },
                    label = { Text(opt.label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    )
                )
            }
        }
        OutlinedTextField(
            value = valueText,
            onValueChange = { valueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text(stringResource(R.string.offer_value_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("quick_offer_value_input")
        )
        OutlinedTextField(
            value = label,
            onValueChange = { label = it.take(24) },
            label = { Text(stringResource(R.string.offer_label_hint)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0 to "Sin límite", 2 to "48 hs", 7 to "7 días", 30 to "30 días").forEach { (days, text) ->
                FilterChip(
                    selected = durationDays == days,
                    onClick = {
                        durationDays = days
                        endsAtMs = if (days == 0) 0L else System.currentTimeMillis() + days * 86_400_000L
                    },
                    label = { Text(text, fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.accent,
                        selectedLabelColor = brand.onAccent
                    )
                )
            }
        }
        if (referencePrice != null && candidate != null) {
            val preview = resolveEffectivePriceForOffer(referencePrice, candidate)
            Text(
                text = if (preview.hasActiveOffer) {
                    stringResource(
                        R.string.offer_preview_result,
                        formatCurrency(preview.basePrice),
                        formatCurrency(preview.effectivePrice),
                        preview.discountPercent
                    )
                } else {
                    stringResource(R.string.offer_invalid_error)
                },
                color = if (preview.hasActiveOffer) brand.positiveGreen else brand.errorRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

fun readClipboardOrderText(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    return clip.getItemAt(0)?.coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotBlank() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WhatsappOrderReviewDialog(
    rawText: String,
    viewModel: KazitaViewModel,
    onDismiss: () -> Unit,
    onSalePrepared: () -> Unit,
    onPreOrderCreated: () -> Unit,
    onWaitlistAdded: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val clients by viewModel.activeStoreClients.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val discountCodes by viewModel.activeStoreDiscountCodes.collectAsState()
    val promotions by viewModel.activeStorePromotions.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()
    val preOrders by viewModel.activeStorePreOrders.collectAsState()

    val isManager = session?.role?.isStoreManager == true
    val activeMembers = remember(members) { members.filter { it.active } }

    val parsedWaitlist = remember(rawText, store?.id, products, clients) {
        parseWhatsappWaitlistMessage(
            rawText = rawText,
            products = products,
            clients = clients,
            currentStoreCode = store?.storeCode.orEmpty()
        )
    }
    if (parsedWaitlist != null) {
        var wlProductId by remember(rawText, store?.id) { mutableStateOf(parsedWaitlist.productId) }
        var wlProductName by remember(rawText, store?.id) { mutableStateOf(parsedWaitlist.productName) }
        var wlName by remember(rawText, store?.id) { mutableStateOf(parsedWaitlist.customerName) }
        var wlPhone by remember(rawText, store?.id) { mutableStateOf(parsedWaitlist.customerPhone) }
        var wlQtyText by remember(rawText, store?.id) { mutableStateOf(parsedWaitlist.quantity.coerceAtLeast(1).toString()) }
        var wlNote by remember(rawText, store?.id) { mutableStateOf("") }
        var wlError by remember { mutableStateOf<String?>(null) }

        val matchedProd = remember(wlProductId, products) { products.firstOrNull { it.id == wlProductId } }

        KazitaFormDialog(
            onDismissRequest = onDismiss,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.waitlist_add_from_wa_title),
                        fontWeight = FontWeight.ExtraBold,
                        color = brand.textPrimary,
                        modifier = Modifier.testTag("whatsapp_waitlist_review_dialog")
                    )
                    Text(
                        text = stringResource(R.string.waitlist_out_of_stock_hint),
                        fontSize = 12.sp,
                        color = brand.textSecondary
                    )
                }
            },
            buttons = {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textSecondary)
                }
                Button(
                    onClick = {
                        val qty = wlQtyText.toIntOrNull()?.coerceIn(1, 999) ?: 1
                        val digits = wlPhone.filter { it.isDigit() }
                        when {
                            wlProductId.isBlank() -> wlError = "Elegí un producto."
                            wlName.isBlank() && wlPhone.isBlank() -> wlError = "Ingresá nombre o teléfono."
                            wlPhone.isNotBlank() && digits.length < 6 -> wlError = "Revisá el teléfono."
                            else -> {
                                val ok = viewModel.addWaitlistEntry(
                                    productId = wlProductId,
                                    productNameSnapshot = matchedProd?.name ?: wlProductName.ifBlank { "Producto" },
                                    customerName = wlName,
                                    customerPhone = wlPhone,
                                    quantity = qty,
                                    clientId = parsedWaitlist.matchedClientId.orEmpty(),
                                    note = wlNote
                                )
                                if (ok) {
                                    onDismiss()
                                    onWaitlistAdded?.invoke()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("whatsapp_waitlist_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.waitlist_add_from_wa_cta),
                        color = brand.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        ) {
            if (parsedWaitlist.storeCodeMismatch) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = brand.errorRed.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ojo: la referencia parece ser de otra tienda (${parsedWaitlist.refStoreCode}).",
                        color = brand.errorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = brand.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.waitlist_product_picker_label),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = brand.textSecondary
                    )
                    Text(
                        text = matchedProd?.name ?: wlProductName.ifBlank { "Sin producto reconocido" },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = brand.textPrimary
                    )
                }
            }
            if (matchedProd == null && products.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    products.take(8).forEach { prod ->
                        FilterChip(
                            selected = wlProductId == prod.id,
                            onClick = {
                                wlProductId = prod.id
                                wlProductName = prod.name
                                wlError = null
                            },
                            label = { Text(prod.name.take(22), fontSize = 12.sp) }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = wlName,
                onValueChange = { wlName = it; wlError = null },
                label = { Text(stringResource(R.string.waitlist_customer_name_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_waitlist_name_input")
            )
            OutlinedTextField(
                value = wlPhone,
                onValueChange = { wlPhone = it; wlError = null },
                label = { Text(stringResource(R.string.waitlist_customer_phone_label)) },
                placeholder = { Text("+5491155551234") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_waitlist_phone_input")
            )
            OutlinedTextField(
                value = wlQtyText,
                onValueChange = { wlQtyText = it.filter { ch -> ch.isDigit() }.take(3) },
                label = { Text(stringResource(R.string.waitlist_quantity_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_waitlist_qty_input")
            )
            OutlinedTextField(
                value = wlNote,
                onValueChange = { wlNote = it.take(240) },
                label = { Text(stringResource(R.string.waitlist_note_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            if (!wlError.isNullOrBlank()) {
                Text(
                    text = wlError.orEmpty(),
                    color = brand.errorRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        return
    }

    val parsedOrder = remember(rawText, store?.id, promotions) {
        parseWhatsappCatalogOrder(
            rawText = rawText,
            products = products,
            clients = clients,
            discountCodes = discountCodes,
            currentStoreCode = store?.storeCode.orEmpty(),
            promotions = promotions
        )
    }

    var editableLines by remember(rawText, store?.id) { mutableStateOf(parsedOrder.lines) }
    var selectedClientId by remember(rawText, store?.id) { mutableStateOf(parsedOrder.matchedClientId) }
    var clientSearchQuery by remember(rawText, store?.id) { mutableStateOf("") }
    var customerName by remember(rawText, store?.id) { mutableStateOf(parsedOrder.customerName) }
    var customerPhone by remember(rawText, store?.id) { mutableStateOf(parsedOrder.customerPhone) }
    var discountCodeInput by remember(rawText, store?.id) { mutableStateOf(parsedOrder.discountCodeInput) }
    var orderNote by remember(rawText, store?.id) { mutableStateOf(parsedOrder.note) }
    var selectedSellerId by remember(rawText, store?.id) {
        val defaultSeller = activeMembers.firstOrNull {
            it.email.equals(session?.email.orEmpty(), ignoreCase = true)
        }?.id ?: activeMembers.firstOrNull()?.id.orEmpty()
        mutableStateOf(defaultSeller)
    }

    var pickerTargetLineKey by remember { mutableStateOf<String?>(null) }
    var showCreateClientDialog by remember { mutableStateOf(false) }
    var showDepositDialog by remember { mutableStateOf(false) }

    val duplicateMatch = remember(parsedOrder.sourceRef, sales, preOrders) {
        viewModel.findDuplicateWhatsappOrder(parsedOrder.sourceRef)
    }

    val productMap = remember(products) { products.associateBy { it.id } }
    val selectedClient = remember(clients, selectedClientId) {
        selectedClientId?.let { id -> clients.firstOrNull { it.id == id } }
    }

    val filteredClients = remember(clients, clientSearchQuery) {
        val q = normalizeProductLookupKey(clientSearchQuery)
        val qDigits = sanitizeWhatsappNumber(clientSearchQuery)
        if (q.isBlank() && qDigits.isBlank()) {
            clients.take(4)
        } else {
            clients.filter { cli ->
                val nameMatch = q.isNotBlank() && normalizeProductLookupKey(cli.name).contains(q)
                val phoneMatch = qDigits.isNotBlank() && sanitizeWhatsappNumber(cli.contact).contains(qDigits)
                nameMatch || phoneMatch
            }.take(5)
        }
    }

    val nowMs = System.currentTimeMillis()
    val recognizedLines = remember(editableLines, productMap) {
        editableLines.mapNotNull { line ->
            val prod = line.matchedProductId?.let { productMap[it] }
            if (prod != null) line to prod else null
        }
    }
    val unresolvedLines = remember(editableLines, productMap) {
        editableLines.filter { it.matchedProductId == null || productMap[it.matchedProductId] == null }
    }

    val variantsByProductId by viewModel.variantsByProductId.collectAsState()
    LaunchedEffect(recognizedLines) {
        recognizedLines.forEach { (_, prod) ->
            if (prod.hasVariants) {
                viewModel.loadProductVariantsIfNeeded(prod.id, includeDeleted = false)
            }
        }
    }

    val allMatchedCartLines = remember(recognizedLines, variantsByProductId) {
        recognizedLines.map { (line, prod) ->
            val v = if (line.variantId.isNotBlank()) {
                variantsByProductId[prod.id]?.firstOrNull { it.id == line.variantId && !it.deleted }
            } else null
            CartLineItem(
                product = prod,
                quantity = line.parsedQty.coerceAtLeast(1),
                variantId = line.variantId,
                variantLabel = line.variantLabel.ifBlank { v?.resolvedLabel(prod.variantAttributes.map { it.name }).orEmpty() },
                variantPriceOverride = v?.priceOverride,
                variantPhotoUrl = v?.photoUrl.orEmpty(),
                variantStock = v?.stock
            )
        }
    }
    val cartPricing = remember(discountCodeInput, allMatchedCartLines, discountCodes, promotions) {
        viewModel.evaluatePricingForCart(allMatchedCartLines, discountCodeInput)
    }
    val discountEval = if (discountCodeInput.isBlank() || allMatchedCartLines.isEmpty()) null else cartPricing.discountEvaluation
    val appTotal = cartPricing.finalTotal

    val hasOverstockConflictOnSale = recognizedLines.any { (line, prod) ->
        val vStock = if (line.variantId.isNotBlank()) {
            variantsByProductId[prod.id]?.firstOrNull { it.id == line.variantId && !it.deleted }?.stock
        } else null
        val avail = vStock ?: prod.stock
        line.destination == WhatsappLineDestination.SALE && line.parsedQty > avail
    }

    val saleCartLines = remember(recognizedLines, variantsByProductId) {
        val merged = linkedMapOf<String, Triple<KazitaProduct, String, Pair<String, Int>>>()
        recognizedLines.forEach { (line, prod) ->
            val v = if (line.variantId.isNotBlank()) {
                variantsByProductId[prod.id]?.firstOrNull { it.id == line.variantId && !it.deleted }
            } else null
            val avail = v?.stock ?: prod.stock
            if (line.destination == WhatsappLineDestination.SALE && avail > 0 && line.parsedQty <= avail) {
                val key = if (line.variantId.isNotBlank()) "${prod.id}:${line.variantId}" else prod.id
                val prev = merged[key]?.third?.second ?: 0
                val lbl = line.variantLabel.ifBlank { v?.resolvedLabel(prod.variantAttributes.map { it.name }).orEmpty() }
                merged[key] = Triple(prod, line.variantId, lbl to (prev + line.parsedQty).coerceAtMost(avail))
            }
        }
        merged.values.map { (prod, vid, lblQty) ->
            val v = if (vid.isNotBlank()) variantsByProductId[prod.id]?.firstOrNull { it.id == vid } else null
            CartLineItem(
                product = prod,
                quantity = lblQty.second,
                variantId = vid,
                variantLabel = lblQty.first,
                variantPriceOverride = v?.priceOverride,
                variantPhotoUrl = v?.photoUrl.orEmpty(),
                variantStock = v?.stock
            )
        }
    }
    val preOrderPairs = remember(recognizedLines) {
        recognizedLines.filter { (line, _) -> line.destination == WhatsappLineDestination.PRE_ORDER }
            .map { (line, prod) -> prod to line.parsedQty.coerceAtLeast(1) }
    }
    val targetPreOrderPairs = remember(preOrderPairs, recognizedLines) {
        preOrderPairs.ifEmpty {
            recognizedLines.map { (line, prod) -> prod to line.parsedQty.coerceAtLeast(1) }
        }
    }

    fun updateLine(localKey: String, transform: (WhatsappParsedOrderLine) -> WhatsappParsedOrderLine) {
        editableLines = editableLines.map { if (it.localKey == localKey) transform(it) else it }
    }

    fun removeLine(localKey: String) {
        editableLines = editableLines.filterNot { it.localKey == localKey }
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen)
                Text(
                    text = stringResource(R.string.whatsapp_order_review_title),
                    fontWeight = FontWeight.ExtraBold,
                    color = brand.textPrimary,
                    fontSize = 18.sp
                )
            }
        },
        buttons = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val resolvedClientId = selectedClient?.id
                            val ok = viewModel.prepareSaleFromWhatsappOrder(
                                saleLines = saleCartLines,
                                clientId = resolvedClientId,
                                discountCodeInput = discountCodeInput,
                                sellerId = selectedSellerId,
                                sourceRef = parsedOrder.sourceRef
                            )
                            if (ok) onSalePrepared()
                        },
                        enabled = saleCartLines.isNotEmpty() && !hasOverstockConflictOnSale,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("whatsapp_review_create_sale_button")
                    ) {
                        Text(
                            text = stringResource(R.string.whatsapp_order_create_sale_btn),
                            color = brand.onAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    OutlinedButton(
                        onClick = { showDepositDialog = true },
                        enabled = targetPreOrderPairs.isNotEmpty(),
                        border = BorderStroke(1.2.dp, brand.primaryContent.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("whatsapp_review_create_preorder_button")
                    ) {
                        Text(
                            text = stringResource(R.string.whatsapp_order_create_preorder_btn),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val summaryList = recognizedLines.joinToString(", ") { (line, prod) ->
                                "${line.parsedQty}x ${prod.name}"
                            }
                            val replyMsg = buildWhatsappOrderReplyMessage(
                                customerName = selectedClient?.name?.ifBlank { customerName } ?: customerName,
                                itemsListText = summaryList,
                                totalFormatted = formatCurrency(appTotal)
                            )
                            val phoneTarget = customerPhone.ifBlank { selectedClient?.contact.orEmpty() }
                            openWhatsAppChat(context, phoneTarget, replyMsg)
                        },
                        enabled = recognizedLines.isNotEmpty(),
                        border = BorderStroke(1.2.dp, WhatsAppGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("whatsapp_review_reply_button")
                    ) {
                        Icon(
                            Icons.Default.Chat,
                            contentDescription = null,
                            tint = WhatsAppGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.whatsapp_order_reply_wa_btn),
                            color = WhatsAppGreen,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("whatsapp_review_close_button")
                    ) {
                        Text("Cerrar", color = brand.textMuted, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    ) {
        if (duplicateMatch != null) {
            Surface(
                color = StockAmber.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, StockAmber),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_review_duplicate_banner")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = StockAmber)
                    Text(
                        text = stringResource(R.string.whatsapp_order_duplicate_banner, duplicateMatch.summaryLabel),
                        color = brand.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (parsedOrder.storeCodeMismatch) {
            Surface(
                color = brand.errorRed.copy(alpha = 0.10f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, brand.errorRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(
                        R.string.whatsapp_order_store_code_mismatch,
                        parsedOrder.refStoreCode,
                        store?.storeCode.orEmpty()
                    ),
                    color = brand.errorRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (parsedOrder.truncatedToMaxLines) {
            Text(
                text = stringResource(R.string.whatsapp_order_max_lines_notice, MAX_WHATSAPP_ORDER_LINES),
                color = brand.textMuted,
                fontSize = 11.5.sp
            )
        }

        // Cliente
        Text(
            text = stringResource(R.string.whatsapp_order_client_section),
            color = brand.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp
        )
        Surface(
            color = brand.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, brand.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedClient != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_selected_client_card"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedClient.name,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            if (selectedClient.contact.isNotBlank()) {
                                Text(
                                    text = selectedClient.contact,
                                    color = brand.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        TextButton(
                            onClick = { selectedClientId = null },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Cambiar", color = brand.primaryContent, fontSize = 12.sp)
                        }
                    }
                } else {
                    if (customerName.isNotBlank() || customerPhone.isNotBlank()) {
                        Text(
                            text = listOfNotNull(
                                customerName.takeIf { it.isNotBlank() },
                                customerPhone.takeIf { it.isNotBlank() }?.let { "Tel: $it" }
                            ).joinToString(" • "),
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedTextField(
                        value = clientSearchQuery,
                        onValueChange = { clientSearchQuery = it },
                        placeholder = { Text(stringResource(R.string.whatsapp_order_client_search_placeholder), fontSize = 12.5.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_client_search_input")
                    )
                    if (filteredClients.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            filteredClients.forEach { cli ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        selectedClientId = cli.id
                                        customerName = cli.name
                                        if (cli.contact.isNotBlank()) customerPhone = cli.contact
                                    },
                                    label = {
                                        Text(
                                            text = if (cli.contact.isNotBlank()) "${cli.name} (${cli.contact})" else cli.name,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("whatsapp_pick_client_${cli.id}")
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { showCreateClientDialog = true },
                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("whatsapp_create_client_button")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.whatsapp_order_create_client_btn),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }

        if (isManager && activeMembers.size > 1) {
            Text(
                text = "Vendedor que atiende:",
                color = brand.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeMembers.forEach { member ->
                    FilterChip(
                        selected = member.id == selectedSellerId,
                        onClick = { selectedSellerId = member.id },
                        label = { Text(sanitizeMemberDisplayName(member.name, member.email), fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary
                        )
                    )
                }
            }
        }

        // Productos reconocidos
        Text(
            text = stringResource(R.string.whatsapp_order_matched_items_title, recognizedLines.size),
            color = brand.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp
        )
        if (recognizedLines.isEmpty()) {
            Text(
                text = "Todavía no hay productos asignados. Asigná las líneas de abajo o cerrá para cargar a mano.",
                color = brand.textMuted,
                fontSize = 12.sp
            )
        }
        recognizedLines.forEach { (line, prod) ->
            val matchedVar = if (line.variantId.isNotBlank()) {
                variantsByProductId[prod.id]?.firstOrNull { it.id == line.variantId && !it.deleted }
            } else null
            val availStock = matchedVar?.stock ?: prod.stock
            val currentUnitPrice = matchedVar?.effectivePriceWithOffer(prod.salePrice, prod.offer, nowMs)?.effectivePrice
                ?: prod.effectiveSalePrice(nowMs)
            val priceChanged = line.catalogUnitPrice != null &&
                kotlin.math.abs(line.catalogUnitPrice - currentUnitPrice) > 0.5
            val overStock = line.destination == WhatsappLineDestination.SALE && line.parsedQty > availStock
            val isPreOrderLine = line.destination == WhatsappLineDestination.PRE_ORDER
            val displayVarLabel = line.variantLabel.ifBlank { matchedVar?.resolvedLabel(prod.variantAttributes.map { it.name }).orEmpty() }
            val lineDisplayName = if (displayVarLabel.isNotBlank()) "${prod.name} · $displayVarLabel" else prod.name

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (overStock) brand.errorRed.copy(alpha = 0.08f) else brand.surfaceVariant
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = when {
                        overStock -> brand.errorRed
                        line.matchStatus == WhatsappLineMatchStatus.DOUBTFUL -> StockAmber
                        else -> brand.border
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_line_card_${line.localKey}")
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lineDisplayName,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "${formatCurrency(currentUnitPrice)} c/u • Stock: $availStock u.",
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        if (isPreOrderLine) {
                            Surface(
                                color = StockAmber.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.whatsapp_order_preorder_destination_tag),
                                    color = StockAmber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (priceChanged && line.catalogUnitPrice != null) {
                        Text(
                            text = stringResource(
                                R.string.whatsapp_order_price_changed_badge,
                                formatCurrency(line.catalogUnitPrice),
                                formatCurrency(currentUnitPrice)
                            ),
                            color = StockAmber,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.testTag("whatsapp_price_changed_${line.localKey}")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (line.parsedQty > 1) {
                                        updateLine(line.localKey) { it.copy(parsedQty = it.parsedQty - 1) }
                                    } else {
                                        removeLine(line.localKey)
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("whatsapp_qty_minus_${line.localKey}")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Restar", tint = brand.secondaryContent)
                            }
                            Text(
                                text = line.parsedQty.toString(),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            IconButton(
                                onClick = { updateLine(line.localKey) { it.copy(parsedQty = it.parsedQty + 1) } },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("whatsapp_qty_plus_${line.localKey}")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Sumar", tint = brand.accent)
                            }
                        }
                        TextButton(
                            onClick = { pickerTargetLineKey = line.localKey },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("whatsapp_change_product_${line.localKey}")
                        ) {
                            Text("Cambiar", color = brand.primaryContent, fontSize = 12.sp)
                        }
                    }

                    if (line.matchStatus == WhatsappLineMatchStatus.DOUBTFUL && line.suggestionProductIds.size > 1) {
                        Text(
                            text = "Coincidencia parecida (tocá para elegir):",
                            color = StockAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            line.suggestionProductIds.mapNotNull { productMap[it] }.forEach { cand ->
                                FilterChip(
                                    selected = cand.id == prod.id,
                                    onClick = {
                                        updateLine(line.localKey) {
                                            it.copy(
                                                matchedProductId = cand.id,
                                                matchStatus = WhatsappLineMatchStatus.CONFIDENT
                                            )
                                        }
                                    },
                                    label = { Text(cand.name, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    if (overStock) {
                        Text(
                            text = stringResource(R.string.whatsapp_order_overstock_badge, prod.stock),
                            color = brand.errorRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.testTag("whatsapp_overstock_${line.localKey}")
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (prod.stock > 0) {
                                OutlinedButton(
                                    onClick = {
                                        updateLine(line.localKey) { it.copy(parsedQty = prod.stock) }
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("whatsapp_adjust_stock_${line.localKey}")
                                ) {
                                    Text("${stringResource(R.string.whatsapp_order_overstock_adjust)} (${prod.stock})", fontSize = 11.5.sp)
                                }
                            }
                            if (prod.allowPreOrderWithoutStock) {
                                OutlinedButton(
                                    onClick = {
                                        updateLine(line.localKey) { it.copy(destination = WhatsappLineDestination.PRE_ORDER) }
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("whatsapp_move_preorder_${line.localKey}")
                                ) {
                                    Text(stringResource(R.string.whatsapp_order_overstock_preorder), fontSize = 11.5.sp)
                                }
                            }
                            TextButton(
                                onClick = { removeLine(line.localKey) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("whatsapp_remove_line_${line.localKey}")
                            ) {
                                Text(stringResource(R.string.whatsapp_order_overstock_remove), color = brand.errorRed, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }

        // Líneas sin reconocer
        if (unresolvedLines.isNotEmpty()) {
            Text(
                text = stringResource(R.string.whatsapp_order_unrecognized_title, unresolvedLines.size),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp
            )
            unresolvedLines.forEach { line ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = StockAmber.copy(alpha = 0.09f)),
                    border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("whatsapp_unrecognized_card_${line.localKey}")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${line.parsedQty}x ${line.parsedName}",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        val suggestions = line.suggestionProductIds.mapNotNull { productMap[it] }
                        if (suggestions.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                suggestions.forEach { cand ->
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            updateLine(line.localKey) {
                                                it.copy(
                                                    matchedProductId = cand.id,
                                                    matchStatus = WhatsappLineMatchStatus.CONFIDENT,
                                                    destination = if (cand.stock <= 0 && cand.allowPreOrderWithoutStock) {
                                                        WhatsappLineDestination.PRE_ORDER
                                                    } else {
                                                        WhatsappLineDestination.SALE
                                                    }
                                                )
                                            }
                                        },
                                        label = { Text(cand.name, fontSize = 11.5.sp) },
                                        modifier = Modifier.testTag("whatsapp_suggest_${line.localKey}_${cand.id}")
                                    )
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { pickerTargetLineKey = line.localKey },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("whatsapp_assign_product_${line.localKey}")
                            ) {
                                Text(stringResource(R.string.whatsapp_order_assign_product), fontSize = 12.sp)
                            }
                            TextButton(
                                onClick = { removeLine(line.localKey) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("whatsapp_remove_unrecognized_${line.localKey}")
                            ) {
                                Text(stringResource(R.string.whatsapp_order_overstock_remove), color = brand.errorRed, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Código de descuento y Total actual
        OutlinedTextField(
            value = discountCodeInput,
            onValueChange = { discountCodeInput = normalizeDiscountCode(it) },
            label = { Text("Código de descuento (opcional)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("whatsapp_discount_code_input")
        )
        when (discountEval) {
            is DiscountEvaluationResult.Applied -> {
                Text(
                    text = "Código ${discountEval.discountCode.code} aplicado: -${formatCurrency(discountEval.discountAmount)}",
                    color = brand.positiveGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("whatsapp_discount_status")
                )
            }
            is DiscountEvaluationResult.Invalid -> {
                Text(
                    text = discountEval.reason,
                    color = brand.errorRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("whatsapp_discount_status")
                )
            }
            null -> Unit
        }

        if (cartPricing.appliedPromotions.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cartPricing.appliedPromotions.forEach { ap ->
                    Surface(
                        color = brand.positiveGreen.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = ap.label,
                            color = brand.positiveGreen,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
        if (cartPricing.upsellHints.isNotEmpty()) {
            Text(
                text = cartPricing.upsellHints.joinToString(" • ") { it.message },
                color = brand.accent,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (orderNote.isNotBlank()) {
            Text(
                text = "Nota: $orderNote",
                color = brand.textSecondary,
                fontSize = 12.sp
            )
        }

        Surface(
            color = brand.primary.copy(alpha = 0.08f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total actual en tu app",
                        color = brand.textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (parsedOrder.statedTotal != null && kotlin.math.abs(parsedOrder.statedTotal - appTotal) > 0.5) {
                        Text(
                            text = "En mensaje: ${formatCurrency(parsedOrder.statedTotal)}",
                            color = brand.textMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                Text(
                    text = formatCurrency(appTotal),
                    color = brand.primaryContent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    modifier = Modifier.testTag("whatsapp_review_total_text")
                )
            }
        }
    }

    pickerTargetLineKey?.let { targetKey ->
        WhatsappProductPickerDialog(
            products = products.filter { it.active },
            onDismiss = { pickerTargetLineKey = null },
            onSelect = { picked ->
                updateLine(targetKey) {
                    it.copy(
                        matchedProductId = picked.id,
                        matchStatus = WhatsappLineMatchStatus.CONFIDENT,
                        destination = if (picked.stock <= 0 && picked.allowPreOrderWithoutStock) {
                            WhatsappLineDestination.PRE_ORDER
                        } else {
                            WhatsappLineDestination.SALE
                        }
                    )
                }
                pickerTargetLineKey = null
            }
        )
    }

    if (showCreateClientDialog) {
        ClientEditorDialog(
            initial = StoreClient(name = customerName, contact = customerPhone),
            onDismiss = { showCreateClientDialog = false },
            onSave = { name, contact, notes ->
                val createdId = viewModel.saveClientAndReturnId(
                    existingId = null,
                    name = name,
                    contact = contact,
                    notes = notes
                )
                if (!createdId.isNullOrBlank()) {
                    selectedClientId = createdId
                    customerName = name.trim()
                    customerPhone = contact.trim()
                    showCreateClientDialog = false
                }
            }
        )
    }

    if (showDepositDialog) {
        WhatsappCreatePreOrderDepositDialog(
            targetItems = targetPreOrderPairs,
            initialCustomerName = selectedClient?.name?.ifBlank { customerName } ?: customerName,
            initialCustomerPhone = selectedClient?.contact?.ifBlank { customerPhone } ?: customerPhone,
            onDismiss = { showDepositDialog = false },
            onConfirm = { name, phone, deposit ->
                val created = viewModel.createPreOrdersFromWhatsappOrder(
                    preOrderItems = targetPreOrderPairs,
                    customerName = name,
                    customerPhone = phone,
                    depositTotal = deposit,
                    sellerId = selectedSellerId,
                    notes = orderNote,
                    sourceRef = parsedOrder.sourceRef
                )
                if (created.isNotEmpty()) {
                    showDepositDialog = false
                    onPreOrderCreated()
                }
            }
        )
    }
}

@Composable
private fun WhatsappProductPickerDialog(
    products: List<KazitaProduct>,
    onDismiss: () -> Unit,
    onSelect: (KazitaProduct) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(products, query) {
        val normQ = normalizeProductLookupKey(query)
        if (normQ.isBlank()) products
        else products.filter {
            normalizeProductLookupKey(it.name).contains(normQ) ||
                normalizeProductLookupKey(it.category).contains(normQ)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = {
            Text(
                text = stringResource(R.string.whatsapp_order_assign_product),
                color = brand.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar producto…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("whatsapp_product_picker_search")
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { prod ->
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onSelect(prod) }
                                .testTag("whatsapp_picker_item_${prod.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Stock: ${prod.stock} u.", color = brand.textMuted, fontSize = 11.5.sp)
                                }
                                Text(formatCurrency(prod.effectiveSalePrice()), color = brand.primaryContent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
        }
    )
}

@Composable
private fun WhatsappCreatePreOrderDepositDialog(
    targetItems: List<Pair<KazitaProduct, Int>>,
    initialCustomerName: String,
    initialCustomerPhone: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String, deposit: Double) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val totalOrder = targetItems.sumOf { (prod, qty) -> prod.effectiveSalePrice() * qty.coerceAtLeast(1) }
    val suggestedDeposit = targetItems.sumOf { (prod, qty) ->
        if (prod.preOrderDepositAmount > 0.0) prod.preOrderDepositAmount * qty.coerceAtLeast(1) else 0.0
    }.takeIf { it > 0.0 } ?: kotlin.math.round(totalOrder * 0.30).coerceAtLeast(1.0)

    var name by remember { mutableStateOf(initialCustomerName) }
    var phone by remember { mutableStateOf(initialCustomerPhone) }
    var depositText by remember {
        mutableStateOf(
            if (suggestedDeposit % 1.0 == 0.0) suggestedDeposit.toInt().toString() else suggestedDeposit.toString()
        )
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.whatsapp_order_create_preorder_btn),
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            val parsedDeposit = depositText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = { onConfirm(name, phone, parsedDeposit) },
                enabled = name.trim().length >= 2 && parsedDeposit > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("whatsapp_preorder_confirm_button")
            ) {
                Text("Confirmar encargo", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Text(
            text = "Total: ${formatCurrency(totalOrder)} (${targetItems.size} producto/s)",
            color = brand.textSecondary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre del cliente *") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("whatsapp_preorder_name_input")
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("WhatsApp con código de país *") },
            placeholder = { Text("+5491155551234") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("whatsapp_preorder_phone_input")
        )
        OutlinedTextField(
            value = depositText,
            onValueChange = { depositText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("Seña cobrada *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("whatsapp_preorder_deposit_input")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddToWaitlistDialog(
    products: List<KazitaProduct>,
    clients: List<StoreClient>,
    preselectedProduct: KazitaProduct? = null,
    preselectedClient: StoreClient? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        productId: String,
        productName: String,
        customerName: String,
        customerPhone: String,
        quantity: Int,
        clientId: String,
        note: String
    ) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var selectedProductId by remember(preselectedProduct?.id) {
        mutableStateOf(
            preselectedProduct?.id
                ?: products.firstOrNull { it.stock <= 0 }?.id
                ?: products.firstOrNull()?.id.orEmpty()
        )
    }
    var selectedClientId by remember(preselectedClient?.id) {
        mutableStateOf(preselectedClient?.id.orEmpty())
    }
    var customerName by remember(preselectedClient?.id) {
        mutableStateOf(preselectedClient?.name.orEmpty())
    }
    var customerPhone by remember(preselectedClient?.id) {
        mutableStateOf(preselectedClient?.contact.orEmpty())
    }
    var qtyText by remember { mutableStateOf("1") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val selectedProduct = remember(selectedProductId, products) {
        products.firstOrNull { it.id == selectedProductId } ?: preselectedProduct
    }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.waitlist_add_dialog_title),
                    fontWeight = FontWeight.ExtraBold,
                    color = brand.textPrimary,
                    modifier = Modifier.testTag("add_waitlist_dialog")
                )
                if (selectedProduct != null) {
                    Text(
                        text = selectedProduct.name,
                        fontSize = 12.sp,
                        color = brand.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        buttons = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = brand.textSecondary)
            }
            Button(
                onClick = {
                    val digits = customerPhone.filter { it.isDigit() }
                    val prod = selectedProduct
                    when {
                        prod == null -> errorMsg = "Elegí un producto."
                        customerName.isBlank() && customerPhone.isBlank() -> errorMsg = "Ingresá nombre o teléfono."
                        customerPhone.isNotBlank() && digits.length < 6 -> errorMsg = "Revisá el teléfono (mín. 6 dígitos)."
                        else -> {
                            onConfirm(
                                prod.id,
                                prod.name,
                                customerName.trim(),
                                customerPhone.trim(),
                                qtyText.toIntOrNull()?.coerceIn(1, 999) ?: 1,
                                selectedClientId,
                                note.trim()
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("add_waitlist_confirm_button")
            ) {
                Text(
                    text = stringResource(R.string.waitlist_save_cta),
                    color = brand.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) {
        if (preselectedProduct == null && products.isNotEmpty()) {
            Text(
                text = stringResource(R.string.waitlist_product_picker_label),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = brand.textSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val sortedProds = remember(products) { products.sortedBy { it.stock > 0 } }
                sortedProds.take(10).forEach { prod ->
                    FilterChip(
                        selected = selectedProductId == prod.id,
                        onClick = {
                            selectedProductId = prod.id
                            errorMsg = null
                        },
                        label = {
                            val tag = if (prod.stock <= 0) " (0)" else ""
                            Text("${prod.name.take(20)}$tag", fontSize = 12.sp)
                        }
                    )
                }
            }
        }
        if (preselectedClient == null && clients.isNotEmpty()) {
            Text(
                text = "Clientes rápidos",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = brand.textSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                clients.take(6).forEach { cli ->
                    FilterChip(
                        selected = selectedClientId == cli.id,
                        onClick = {
                            selectedClientId = cli.id
                            customerName = cli.name
                            customerPhone = cli.contact
                            errorMsg = null
                        },
                        label = { Text(cli.name.take(18), fontSize = 12.sp) }
                    )
                }
            }
        }
        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it; errorMsg = null },
            label = { Text(stringResource(R.string.waitlist_customer_name_label)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_waitlist_name_input")
        )
        OutlinedTextField(
            value = customerPhone,
            onValueChange = { customerPhone = it; errorMsg = null },
            label = { Text(stringResource(R.string.waitlist_customer_phone_label)) },
            placeholder = { Text("+5491155551234") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_waitlist_phone_input")
        )
        OutlinedTextField(
            value = qtyText,
            onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(3) },
            label = { Text(stringResource(R.string.waitlist_quantity_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_waitlist_qty_input")
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(240) },
            label = { Text(stringResource(R.string.waitlist_note_label)) },
            modifier = Modifier.fillMaxWidth()
        )
        if (!errorMsg.isNullOrBlank()) {
            Text(
                text = errorMsg.orEmpty(),
                color = brand.errorRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
