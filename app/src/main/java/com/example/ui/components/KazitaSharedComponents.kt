package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.StoreLogoPreset
import com.example.data.model.StoreSummary
import com.example.data.model.sanitizeWhatsappNumber
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.util.ProductColorDetector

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
    onOpenMenu: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onBackToSuperuserPanel: (() -> Unit)? = null,
    onLogout: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = brand.primary,
            titleContentColor = brand.onPrimary,
            actionIconContentColor = brand.onPrimary
        ),
        navigationIcon = {
            if (onOpenMenu != null) {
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
                        size = 38.dp
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_kazita),
                        contentDescription = "Kazita",
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = store?.name ?: "kazita",
                        color = brand.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "kazita",
                            color = brand.accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "• ${role.label}",
                            color = brand.onPrimary.copy(alpha = 0.82f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        actions = {
            if (onBackToSuperuserPanel != null) {
                IconButton(
                    onClick = onBackToSuperuserPanel,
                    modifier = Modifier.testTag("back_to_superuser_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver a Gestión de Plataforma",
                        tint = brand.onPrimary
                    )
                }
            }
            if (onOpenSettings != null) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("header_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Ajustes de Tienda",
                        tint = brand.onPrimary
                    )
                }
            }
            IconButton(
                onClick = onLogout,
                modifier = Modifier.testTag("header_logout_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Cambiar cuenta o rol",
                    tint = brand.onPrimary.copy(alpha = 0.88f)
                )
            }
        }
    )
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
    val amberText = if (brand.isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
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
    val amberTint = if (brand.isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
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
