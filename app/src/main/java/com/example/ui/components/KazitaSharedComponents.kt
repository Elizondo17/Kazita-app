package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KazitaRole
import com.example.data.model.StoreLogoPreset
import com.example.data.model.StoreSummary
import com.example.data.model.sanitizeWhatsappNumber
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.StockGreen
import com.example.ui.theme.StockRed
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMutedLight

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
    isProfitUnlocked: Boolean,
    showEyeToggle: Boolean = true,
    onToggleEye: () -> Unit = {},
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
            if (showEyeToggle) {
                IconButton(
                    onClick = onToggleEye,
                    modifier = Modifier.testTag("counter_eye_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isProfitUnlocked) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (isProfitUnlocked) "Ocultar ganancias" else "Mostrar ganancias con PIN",
                        tint = if (isProfitUnlocked) brand.accent else brand.onPrimary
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

@Composable
fun StockBadgeChip(stock: Int, minStock: Int) {
    val (label, bgColor, textColor) = when {
        stock <= 0 -> Triple("Agotado (0 u.)", StockRed.copy(alpha = 0.14f), StockRed)
        stock <= minStock -> Triple("Stock bajo ($stock u.)", StockAmber.copy(alpha = 0.16f), StockAmber)
        else -> Triple("En stock ($stock u.)", StockGreen.copy(alpha = 0.14f), StockGreen)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PinKeypadDialog(
    onDismiss: () -> Unit,
    onVerifyPin: (String) -> Boolean
) {
    val brand = LocalKazitaBrand.current
    var pin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun appendDigit(digit: String) {
        if (pin.length >= 4) return
        errorText = null
        val next = pin + digit
        pin = next
        if (next.length == 4) {
            if (onVerifyPin(next)) {
                onDismiss()
            } else {
                errorText = "PIN incorrecto. Intenta nuevamente."
                pin = ""
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = brand.primary)
                Column {
                    Text(
                        text = "Modo Mostrador • PIN",
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Ingresa tu PIN de 4 dígitos para ver ganancias",
                        color = TextMutedLight,
                        fontSize = 12.sp
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 4 PIN dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { idx ->
                        val filled = idx < pin.length
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (filled) brand.accent else Color(0xFFE5E7EB))
                                .border(
                                    1.5.dp,
                                    if (filled) brand.accent else Color(0xFF94A3B8),
                                    CircleShape
                                )
                        )
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = StockRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "PIN inicial de prueba: 1234",
                        color = TextMutedLight,
                        fontSize = 11.5.sp
                    )
                }

                // Android Numeric Keypad Grid
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "DEL")
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row.forEach { key ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            when (key) {
                                                "C" -> {
                                                    pin = ""
                                                    errorText = null
                                                }
                                                "DEL" -> {
                                                    if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                                }
                                                else -> appendDigit(key)
                                            }
                                        }
                                        .testTag("pin_key_$key"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (key == "C" || key == "DEL") Color(0xFFF1F5F9) else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = "Borrar",
                                                tint = TextDark,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                color = if (key == "C") StockRed else TextDark,
                                                fontSize = 18.sp,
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
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = TextMutedLight, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

fun openWhatsAppChat(context: Context, rawPhone: String, message: String) {
    val digits = sanitizeWhatsappNumber(rawPhone)
    val encoded = Uri.encode(message)
    val targetUrl = if (digits.isNotBlank()) {
        "https://wa.me/$digits?text=$encoded"
    } else {
        "https://api.whatsapp.com/send?text=$encoded"
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
        context.startActivity(intent)
    } catch (_: Exception) {
        runCatching {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Enviar por WhatsApp"))
        }.onFailure {
            Toast.makeText(context, "No se pudo abrir WhatsApp en este dispositivo.", Toast.LENGTH_SHORT).show()
        }
    }
}
