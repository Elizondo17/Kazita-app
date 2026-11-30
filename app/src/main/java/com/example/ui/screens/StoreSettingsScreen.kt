package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KazitaPalettes
import com.example.data.model.KazitaRole
import com.example.data.model.StoreLogoPreset
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberRole
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.LogoColorExtractor

@Composable
fun StoreSettingsScreen(
    viewModel: KazitaViewModel,
    onRequestPinUnlock: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val fontScaleLevel by viewModel.fontScaleLevel.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isProfitUnlocked by viewModel.isProfitUnlocked.collectAsState()

    val currentStore = store ?: return
    val isAdmin = session?.role == KazitaRole.OWNER_ADMIN || session?.role == KazitaRole.SUPERUSER

    var storeName by remember(currentStore.id) { mutableStateOf(currentStore.name) }
    var logoPresetId by remember(currentStore.id) { mutableStateOf(currentStore.logoPresetId) }
    var customLogoUri by remember(currentStore.id) { mutableStateOf(currentStore.customLogoUri) }
    var paletteId by remember(currentStore.id) { mutableStateOf(currentStore.paletteId) }
    var primaryHex by remember(currentStore.id) { mutableLongStateOf(currentStore.primaryColorHex) }
    var accentHex by remember(currentStore.id) { mutableLongStateOf(currentStore.accentColorHex) }
    var useLogoColors by remember(currentStore.id) { mutableStateOf(currentStore.useLogoColors) }
    var pinCode by remember(currentStore.id) { mutableStateOf(currentStore.pinCode) }

    var showMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<StoreMember?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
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
            customLogoUri = uriStr
            if (useLogoColors) {
                LogoColorExtractor.extractFromUri(context, uriStr)?.let { extracted ->
                    primaryHex = extracted.primaryHex
                    accentHex = extracted.accentHex
                }
            }
        }
    }

    val previewPrimary = Color(primaryHex)
    val previewPrimaryReadable = if (brand.isDark) lerp(previewPrimary, Color(0xFF6EE7B7), 0.55f) else previewPrimary
    val previewAccent = Color(accentHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Modo Mostrador (Ojo + PIN) inside Settings (All roles)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.2.dp, brand.accent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(brand.accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = brand.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Modo Mostrador • Ganancias ($)",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = if (isProfitUnlocked) {
                                    "Ganancias visibles • Toca el ojo para ocultar"
                                } else {
                                    "Ganancias ocultas ($ ••••) • Toca el ojo e ingresa PIN"
                                },
                                color = brand.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (isProfitUnlocked) viewModel.lockProfits() else onRequestPinUnlock()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_eye_pin_button")
                    ) {
                        Icon(
                            imageVector = if (isProfitUnlocked) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (isProfitUnlocked) "Ocultar ganancias" else "Mostrar ganancias con PIN",
                            tint = if (isProfitUnlocked) brand.accent else brand.secondaryContent
                        )
                    }
                }
            }
        }

        // 2. Light / Dark Appearance Mode (All roles)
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (brand.isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = brand.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Apariencia (Modo Claro / Oscuro)",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = themeMode == mode
                            val icon = when (mode) {
                                ThemeMode.LIGHT -> Icons.Default.LightMode
                                ThemeMode.DARK -> Icons.Default.DarkMode
                                ThemeMode.SYSTEM -> Icons.Default.SettingsBrightness
                            }
                            val tag = when (mode) {
                                ThemeMode.LIGHT -> "theme_light_chip"
                                ThemeMode.DARK -> "theme_dark_chip"
                                ThemeMode.SYSTEM -> "theme_system_chip"
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setThemeMode(mode) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(mode.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.primary,
                                    selectedLabelColor = brand.onPrimary,
                                    selectedLeadingIconColor = brand.onPrimary
                                ),
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            // 3. Store Identity & Logo Picker
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Marca y Logo de tu Tienda",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StoreLogoAvatar(
                                logoPresetId = logoPresetId,
                                customLogoUri = customLogoUri,
                                primaryColor = previewPrimary,
                                accentColor = previewAccent,
                                size = 58.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    border = BorderStroke(1.dp, previewPrimaryReadable.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("pick_store_logo_button")
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = previewPrimaryReadable, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Subir Logo desde Galería", color = previewPrimaryReadable, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                                if (customLogoUri.isNotBlank()) {
                                    TextButton(
                                        onClick = { customLogoUri = "" },
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Text("Usar ícono de ejemplo", color = brand.textMuted, fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it },
                            label = { Text("Nombre editable del comercio") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_store_name_input")
                        )

                        Text("Logos de ejemplo:", color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StoreLogoPreset.entries.forEach { preset ->
                                val selected = customLogoUri.isBlank() && logoPresetId == preset.id
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        customLogoUri = ""
                                        logoPresetId = preset.id
                                        if (useLogoColors) {
                                            primaryHex = preset.defaultPrimaryHex
                                            accentHex = preset.defaultAccentHex
                                        }
                                    },
                                    label = { Text(preset.label, fontSize = 11.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = previewPrimary,
                                        selectedLabelColor = LogoColorExtractor.contrastingContentColor(previewPrimary)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 4. Color Palettes & Logo Color Extraction
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = previewAccent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Paletas de Colores",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = previewAccent)
                                    Column {
                                        Text(
                                            text = "Aplicar colores similares al logo",
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "Extrae tonos dominantes del logo elegido",
                                            color = brand.textMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Switch(
                                    checked = useLogoColors,
                                    onCheckedChange = { checked ->
                                        useLogoColors = checked
                                        if (checked) {
                                            val extracted = if (customLogoUri.isNotBlank()) {
                                                LogoColorExtractor.extractFromUri(context, customLogoUri)
                                            } else null
                                            if (extracted != null) {
                                                primaryHex = extracted.primaryHex
                                                accentHex = extracted.accentHex
                                            } else {
                                                val preset = StoreLogoPreset.fromId(logoPresetId)
                                                primaryHex = preset.defaultPrimaryHex
                                                accentHex = preset.defaultAccentHex
                                            }
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = previewPrimary
                                    ),
                                    modifier = Modifier.testTag("use_logo_colors_switch")
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            KazitaPalettes.ALL.forEach { pal ->
                                val isSelected = !useLogoColors && paletteId == pal.id
                                val palColor = Color(pal.primaryHex)
                                val palIconColor = if (brand.isDark) lerp(palColor, Color(0xFF6EE7B7), 0.55f) else palColor
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            useLogoColors = false
                                            paletteId = pal.id
                                            primaryHex = pal.primaryHex
                                            accentHex = pal.accentHex
                                        }
                                        .testTag("palette_option_${pal.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) palColor.copy(alpha = if (brand.isDark) 0.24f else 0.08f) else brand.surfaceVariant,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) palIconColor else brand.border
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(palColor)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(pal.accentHex))
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pal.name, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(pal.subtitle, color = brand.textMuted, fontSize = 11.sp)
                                        }
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = "Seleccionada", tint = palIconColor)
                                        }
                                    }
                                }
                            }
                        }

                        // Live Preview Banner
                        Surface(
                            color = previewPrimary,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Vista previa: ${storeName.ifBlank { "Kazita" }}",
                                        color = LogoColorExtractor.contrastingContentColor(previewPrimary),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Contraste automático aplicado",
                                        color = LogoColorExtractor.contrastingContentColor(previewPrimary).copy(alpha = 0.8f),
                                        fontSize = 11.sp
                                    )
                                }
                                Surface(
                                    color = previewAccent,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "$ 14.500",
                                        color = LogoColorExtractor.contrastingContentColor(previewAccent),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.5.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = pinCode,
                            onValueChange = { pinCode = it.filter { ch -> ch.isDigit() }.take(4) },
                            label = { Text("PIN Modo Mostrador (4 dígitos)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                viewModel.updateStoreBrandSettings(
                                    name = storeName,
                                    logoPresetId = logoPresetId,
                                    customLogoUri = customLogoUri,
                                    paletteId = paletteId,
                                    primaryColorHex = primaryHex,
                                    accentColorHex = accentHex,
                                    useLogoColors = useLogoColors,
                                    pinCode = pinCode
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = previewAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("save_brand_settings_button")
                        ) {
                            Icon(
                                Icons.Default.Save,
                                contentDescription = null,
                                tint = LogoColorExtractor.contrastingContentColor(previewAccent),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Guardar Cambios de Tienda",
                                color = LogoColorExtractor.contrastingContentColor(previewAccent),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 5. Accessibility Font Scale Selector (All roles)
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
                    Text(
                        text = "Tamaño de Letra en Mostrador",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FontScaleLevel.entries.forEach { level ->
                            FilterChip(
                                selected = fontScaleLevel == level,
                                onClick = { viewModel.setFontScaleLevel(level) },
                                label = { Text(level.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.primary,
                                    selectedLabelColor = brand.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        }

        // 6. Team & Quotas Section
        item {
            val adminsCount = members.count { it.role == StoreMemberRole.ADMIN }
            val sellersCount = members.count { it.role == StoreMemberRole.SELLER }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Equipo y Cupos Autorizados",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Admins: $adminsCount/${currentStore.maxAdmins} • Vendedores: $sellersCount/${currentStore.maxSellers}",
                                color = brand.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (isAdmin) {
                            Button(
                                onClick = {
                                    editingMember = null
                                    showMemberDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("add_team_member_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Agregar", color = brand.onPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        items(members, key = { it.id }) { member ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(member.name, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        Text(
                            text = "${member.role.label} • WhatsApp: ${member.whatsappPhone}",
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Código Catálogo: ${member.catalogCode} • ${member.email}",
                            color = brand.textMuted,
                            fontSize = 11.sp
                        )
                    }
                    if (isAdmin) {
                        IconButton(
                            onClick = {
                                editingMember = member
                                showMemberDialog = true
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar miembro", tint = brand.secondaryContent)
                        }
                    }
                }
            }
        }
    }

    if (showMemberDialog) {
        TeamMemberDialog(
            initial = editingMember,
            onDismiss = { showMemberDialog = false },
            onSave = { name, email, role, phone, code ->
                val ok = viewModel.addOrUpdateStoreMember(
                    existingId = editingMember?.id,
                    name = name,
                    email = email,
                    role = role,
                    whatsappPhone = phone,
                    catalogCode = code
                )
                if (ok) showMemberDialog = false
            }
        )
    }
}

@Composable
private fun TeamMemberDialog(
    initial: StoreMember?,
    onDismiss: () -> Unit,
    onSave: (String, String, StoreMemberRole, String, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var role by remember { mutableStateOf(initial?.role ?: StoreMemberRole.SELLER) }
    var phone by remember { mutableStateOf(initial?.whatsappPhone ?: "+54911") }
    var code by remember { mutableStateOf(initial?.catalogCode ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = {
            Text(
                text = if (initial == null) "Nuevo Integrante" else "Editar Integrante",
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo Google") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("WhatsApp (con código de país)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Código catálogo (ej: LUCAS-01)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StoreMemberRole.entries.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email, role, phone, code) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
        }
    )
}
