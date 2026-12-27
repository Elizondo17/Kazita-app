package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KazitaPalettes
import com.example.data.model.KazitaRole
import com.example.data.model.SolicitudActionRetryState
import com.example.data.model.StartScreenOption
import com.example.data.model.StoreLogoPreset
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberRole
import com.example.data.model.WhatsappNormalizationResult
import com.example.data.model.buildTeamInviteWhatsappMessage
import com.example.data.model.buildTeamInviteWhatsappUrl
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.data.model.hasValidWhatsappNumber
import com.example.data.model.isValidEditableMemberName
import com.example.data.model.normalizeAndValidateWhatsappPhone
import com.example.data.model.normalizeGoogleEmail
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openBatteryOptimizationSettings
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.components.sharePlainText
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.CatalogPhotoPlanner
import com.example.util.LogoColorExtractor

enum class SettingsInitialFocus {
    DEFAULT,
    ADD_SELLER
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreSettingsScreen(
    viewModel: KazitaViewModel,
    initialFocus: SettingsInitialFocus = SettingsInitialFocus.DEFAULT,
    onConsumeInitialFocus: () -> Unit = {},
    onOpenQrPoster: () -> Unit = {},
    onOpenStoreCard: () -> Unit = {},
    onOpenBranding: () -> Unit = {},
    onOpenPaymentInfo: () -> Unit = {},
    onOpenPaymentMethods: () -> Unit = {}
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val pendingStoreSolicitudes by viewModel.pendingStoreSolicitudes.collectAsState()
    val fontScaleLevel by viewModel.fontScaleLevel.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val startScreenOption by viewModel.startScreenOption.collectAsState()
    val keepDrawerVisible by viewModel.keepDrawerVisible.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()
    val superuserWhatsapp by viewModel.superuserWhatsapp.collectAsState()
    val pendingMemberInvite by viewModel.pendingMemberInvite.collectAsState()
    val publicBaseUrl by viewModel.publicBaseUrl.collectAsState()
    val solicitudRetryState by viewModel.solicitudRetryState.collectAsState()
    val solicitudStepInFlight by viewModel.solicitudStepInFlight.collectAsState()
    val storeProducts by viewModel.activeStoreProducts.collectAsState()
    val photoMigrationState by viewModel.catalogPhotoMigrationState.collectAsState()
    val photoQuotaReport by viewModel.catalogPhotoQuotaReport.collectAsState()

    val currentStore = store ?: return
    val isAdmin = session?.role?.isStoreManager == true
    val isSuperuser = session?.role == com.example.data.model.KazitaRole.SUPERUSER
    val canManageOwnersAndAdmins = session?.role?.canManageOwnersAndAdmins == true
    val myMemberProfile = members.firstOrNull {
        it.email.equals(session?.email, ignoreCase = true) || it.id == session?.activeMemberId
    }

    val focusManager = LocalFocusManager.current
    val myDisplayNameInitial = remember(myMemberProfile?.id, myMemberProfile?.name, session?.displayName, session?.email) {
        sanitizeMemberDisplayName(
            rawName = myMemberProfile?.name?.takeIf { it.isNotBlank() } ?: session?.displayName.orEmpty(),
            fallback = session?.email.orEmpty()
        )
    }
    var myNameInput by rememberSaveable(myMemberProfile?.id, myDisplayNameInitial) {
        mutableStateOf(myDisplayNameInitial)
    }
    var myWhatsapp by rememberSaveable(myMemberProfile?.id, myMemberProfile?.whatsappPhone) {
        mutableStateOf(myMemberProfile?.whatsappPhone.orEmpty())
    }
    var superuserWaInput by rememberSaveable(superuserWhatsapp) {
        mutableStateOf(superuserWhatsapp)
    }
    var myShowContactInCatalog by rememberSaveable(myMemberProfile?.id, myMemberProfile?.showContactInCatalog) {
        mutableStateOf(myMemberProfile?.showContactInCatalog ?: false)
    }
    var myHideProfitInUi by rememberSaveable(myMemberProfile?.id, myMemberProfile?.hideProfitInUi) {
        mutableStateOf(myMemberProfile?.hideProfitInUi ?: false)
    }
    var storeName by rememberSaveable(currentStore.id) { mutableStateOf(currentStore.name) }
    var logoPresetId by rememberSaveable(currentStore.id) { mutableStateOf(currentStore.logoPresetId) }
    var customLogoUri by rememberSaveable(currentStore.id) { mutableStateOf(currentStore.customLogoUri) }
    var paletteId by rememberSaveable(currentStore.id) { mutableStateOf(currentStore.paletteId) }
    var primaryHex by rememberSaveable(currentStore.id) { mutableLongStateOf(currentStore.primaryColorHex) }
    var accentHex by rememberSaveable(currentStore.id) { mutableLongStateOf(currentStore.accentColorHex) }
    var useLogoColors by rememberSaveable(currentStore.id) { mutableStateOf(currentStore.useLogoColors) }
    var sellersCanReturn by rememberSaveable(currentStore.id, currentStore.sellersCanRegisterReturns) {
        mutableStateOf(currentStore.sellersCanRegisterReturns)
    }
    var returnWindowDaysText by rememberSaveable(currentStore.id, currentStore.returnWindowDays) {
        mutableStateOf(currentStore.returnWindowDays.toString())
    }

    var showRolePickerDialog by remember { mutableStateOf(false) }
    var showMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<StoreMember?>(null) }
    var dialogDefaultRole by remember { mutableStateOf<StoreMemberRole?>(null) }
    var memberPendingRemoval by remember { mutableStateOf<StoreMember?>(null) }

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

    val listState = rememberLazyListState()
    val hasSolicitudesRetryBanner = canManageOwnersAndAdmins &&
        solicitudRetryState is SolicitudActionRetryState.RejectionStep1Failed &&
        (solicitudRetryState as SolicitudActionRetryState.RejectionStep1Failed).storeIdForOwnerScope == currentStore.id
    val hasPendingSolicitudesSection = canManageOwnersAndAdmins && pendingStoreSolicitudes.isNotEmpty()
    val teamSectionIndex = remember(
        session != null,
        myMemberProfile != null,
        isSuperuser,
        isAdmin,
        hasSolicitudesRetryBanner,
        hasPendingSolicitudesSection,
        pendingStoreSolicitudes.size
    ) {
        var idx = 2 // SettingsSectionLabel("Apariencia y pantalla") + Apariencia card
        if (session != null) idx += 1 // Nombre en el Equipo
        if (myMemberProfile != null) idx += 1 // Mi WhatsApp
        if (isSuperuser) idx += 2 // Superuser WhatsApp + Battery optimization card
        if (isAdmin) idx += 1 // ShareKazitaStoreCard
        idx += 1 // Cartel con QR card (all active store members)
        if (hasSolicitudesRetryBanner) idx += 1 // SolicitudRetryBannerCard
        if (hasPendingSolicitudesSection) idx += 1 + pendingStoreSolicitudes.size
        if (isAdmin) idx += 3 // Nombre de Tienda + Logo + Paleta
        idx += 1 // Tamaño de Letra
        if (session != null) idx += 1 // Pantalla de inicio
        if (isAdmin) idx += 1 // Plan y Vencimiento
        idx
    }

    LaunchedEffect(initialFocus, currentStore.id) {
        if (initialFocus == SettingsInitialFocus.ADD_SELLER) {
            listState.animateScrollToItem(teamSectionIndex)
            val sellersCount = members.count { it.active && it.role == StoreMemberRole.SELLER }
            if (isAdmin && sellersCount < currentStore.maxSellers) {
                editingMember = null
                dialogDefaultRole = StoreMemberRole.SELLER
                showMemberDialog = true
            }
            onConsumeInitialFocus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .testTag("settings_lazy_column"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 88.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        // 1. Apariencia y navegación (All roles)
        item {
            SettingsSectionLabel(title = "Apariencia y pantalla")
        }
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
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                label = {
                                    Text(
                                        text = mode.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.primary,
                                    selectedLabelColor = brand.onPrimary,
                                    selectedLeadingIconColor = brand.onPrimary
                                ),
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                    Surface(
                        color = brand.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_keep_drawer_visible),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = stringResource(R.string.settings_keep_drawer_visible_hint),
                                    color = brand.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = keepDrawerVisible,
                                onCheckedChange = { viewModel.setKeepDrawerVisible(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = brand.primary
                                ),
                                modifier = Modifier.testTag("settings_keep_drawer_visible_switch")
                            )
                        }
                    }
                }
            }
        }

        // 1b. Mi cuenta: Nombre editable visible en el catálogo, menú y comprobantes (sin roles ni paréntesis)
        if (session != null) {
            item {
                val cleanedPreview = sanitizeMemberDisplayName(myNameInput)
                val isValidName = isValidEditableMemberName(myNameInput)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("my_account_name_card")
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
                                imageVector = Icons.Default.PersonOutline,
                                contentDescription = null,
                                tint = brand.primaryContent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.my_name_section_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                        }
                        Text(
                            text = stringResource(R.string.my_name_field_hint),
                            color = brand.textMuted,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = myNameInput,
                            onValueChange = { myNameInput = it },
                            label = { Text(stringResource(R.string.my_name_field_label)) },
                            isError = myNameInput.isNotBlank() && !isValidName,
                            supportingText = if (myNameInput.isNotBlank() && !isValidName) {
                                { Text(stringResource(R.string.my_name_invalid_error), color = brand.errorRed, fontSize = 11.sp) }
                            } else null,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    if (viewModel.updateOwnMemberName(myNameInput)) {
                                        myNameInput = sanitizeMemberDisplayName(myNameInput)
                                    }
                                }
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("my_name_input")
                        )
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                if (viewModel.updateOwnMemberName(myNameInput)) {
                                    myNameInput = cleanedPreview
                                }
                            },
                            enabled = isValidName,
                            colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_my_name_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.my_name_save_button),
                                color = brand.onPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // 2. Mi WhatsApp Personal & Preferencias de Perfil (Opcional para todos los roles)
        if (myMemberProfile != null) {
            item {
                val hasValidWa = hasValidWhatsappNumber(myWhatsapp)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(
                        1.dp,
                        if (hasValidWa) WhatsAppGreen.copy(alpha = 0.55f) else brand.border
                    ),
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
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneAndroid,
                                    contentDescription = null,
                                    tint = if (hasValidWa) WhatsAppGreen else brand.secondaryContent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Mi WhatsApp y Preferencias",
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp
                                )
                            }
                            Surface(
                                color = if (hasValidWa) WhatsAppGreen.copy(alpha = 0.14f) else brand.surfaceVariant,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (hasValidWa) "Configurado" else "Opcional",
                                    color = if (hasValidWa) WhatsAppGreen else brand.textMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "Si cargas tu WhatsApp (con código de país, sin + ni 0 inicial), podrás usar 'Compartir por WhatsApp' directo. Si queda vacío, siempre se usará el menú de compartir del dispositivo.",
                            color = brand.textMuted,
                            fontSize = 12.sp
                        )
                        val phoneValidation = normalizeAndValidateWhatsappPhone(myWhatsapp)
                        val phoneErrorMsg = when (phoneValidation) {
                            is WhatsappNormalizationResult.Valid -> null
                            is WhatsappNormalizationResult.MissingCountryCode -> phoneValidation.message
                            is WhatsappNormalizationResult.Invalid -> phoneValidation.message
                        }
                        OutlinedTextField(
                            value = myWhatsapp,
                            onValueChange = { myWhatsapp = it },
                            label = { Text("WhatsApp personal (opcional, ej: 5491155551234)") },
                            placeholder = { Text("5491155551234") },
                            isError = phoneErrorMsg != null,
                            supportingText = phoneErrorMsg?.let { msg ->
                                { Text(msg, color = brand.errorRed, fontSize = 11.sp) }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("my_whatsapp_input")
                        )
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Mostrar mi contacto en el catálogo",
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Solo si está activado tu número aparecerá en el catálogo público.",
                                        color = brand.textMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Switch(
                                    checked = myShowContactInCatalog,
                                    onCheckedChange = { checked ->
                                        myShowContactInCatalog = checked
                                        viewModel.updateOwnMemberProfile(myWhatsapp, checked, myHideProfitInUi)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = WhatsAppGreen
                                    ),
                                    modifier = Modifier.testTag("show_contact_in_catalog_switch")
                                )
                            }
                        }
                        if (myMemberProfile.role == StoreMemberRole.SELLER) {
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, brand.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Ocultar mi ganancia en pantalla",
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "Oculta tu comisión y ganancia del día sin mostrar etiquetas ni puntos.",
                                            color = brand.textMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Switch(
                                        checked = myHideProfitInUi,
                                        onCheckedChange = { checked ->
                                            myHideProfitInUi = checked
                                            viewModel.updateOwnMemberProfile(myWhatsapp, myShowContactInCatalog, checked)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = brand.accent
                                        ),
                                        modifier = Modifier.testTag("seller_hide_profit_switch")
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.updateOwnWhatsappPhone(myWhatsapp)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_my_whatsapp_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Guardar WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // 2b. Superuser-only WhatsApp de soporte (app_config/contact) y aviso de batería en segundo plano
        if (isSuperuser) {
            item {
                val hasValidSuperWa = hasValidWhatsappNumber(superuserWaInput)
                val superWaValidation = normalizeAndValidateWhatsappPhone(superuserWaInput)
                val superWaError = when (superWaValidation) {
                    is WhatsappNormalizationResult.Valid -> null
                    is WhatsappNormalizationResult.MissingCountryCode -> superWaValidation.message
                    is WhatsappNormalizationResult.Invalid -> superWaValidation.message
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(
                        1.dp,
                        if (hasValidSuperWa) WhatsAppGreen.copy(alpha = 0.55f) else brand.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("superuser_whatsapp_config_card")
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
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneAndroid,
                                    contentDescription = null,
                                    tint = if (hasValidSuperWa) WhatsAppGreen else brand.secondaryContent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.superuser_whatsapp_card_title),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Surface(
                                color = if (hasValidSuperWa) WhatsAppGreen.copy(alpha = 0.14f) else brand.surfaceVariant,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (hasValidSuperWa) "Configurado" else "Opcional",
                                    color = if (hasValidSuperWa) WhatsAppGreen else brand.textMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "Quienes estén en 'Tu solicitud está en revisión' verán el botón 'Avisar por WhatsApp' para escribirte directo. Si queda vacío, el botón se oculta.",
                            color = brand.textMuted,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = superuserWaInput,
                            onValueChange = { superuserWaInput = it },
                            label = { Text("WhatsApp de soporte (con código de país, ej: 5491155551234)") },
                            placeholder = { Text("5491155551234") },
                            isError = superWaError != null,
                            supportingText = superWaError?.let { msg ->
                                { Text(msg, color = brand.errorRed, fontSize = 11.sp) }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("superuser_whatsapp_input")
                        )
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.saveSuperuserWhatsapp(superuserWaInput)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_superuser_whatsapp_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Guardar WhatsApp de Soporte",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("battery_optimization_help_card")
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
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = brand.primaryContent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.battery_optimization_card_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            text = stringResource(R.string.battery_optimization_card_body),
                            color = brand.textMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                        OutlinedButton(
                            onClick = { openBatteryOptimizationSettings(context) },
                            border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_battery_settings_button")
                        ) {
                            Text(
                                text = stringResource(R.string.battery_optimization_button),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 3. Compartir Kazita (Owners & Admins ONLY — hidden from Sellers)
        if (isAdmin) {
            item {
                ShareKazitaStoreCard(
                    store = currentStore,
                    shareUrl = viewModel.buildAppShareUrl(),
                    onShareClick = {
                        sharePlainText(context, viewModel.buildAppShareText(), "Compartir Kazita")
                    }
                )
            }
        }

        // 3b. Cartel con QR para imprimir (visible para todo el equipo; solo dueño/admin configuran)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = brand.primaryContent,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.qr_poster_settings_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = stringResource(R.string.qr_poster_settings_subtitle),
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenQrPoster,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_qr_poster_button")
                    ) {
                        Text(
                            text = stringResource(R.string.qr_poster_open_cta),
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        tint = brand.primaryContent,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.store_card_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = stringResource(R.string.store_card_settings_subtitle),
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenStoreCard,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_store_card_button")
                    ) {
                        Text(
                            text = "Abrir",
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = brand.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.branding_open_from_other),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = stringResource(R.string.branding_open_from_other_desc),
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenBranding,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_branding_button")
                    ) {
                        Text(
                            text = "Abrir",
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = brand.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.quick_pay_settings_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = stringResource(R.string.quick_pay_settings_subtitle),
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenPaymentInfo,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_payment_info_button")
                    ) {
                        Text(
                            text = "Abrir",
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = brand.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.payment_methods_settings_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = stringResource(R.string.payment_methods_settings_subtitle),
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenPaymentMethods,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_payment_methods_button")
                    ) {
                        Text(
                            text = "Abrir",
                            color = brand.primaryContent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            if (isAdmin) {
                val localPhotosCount = remember(storeProducts) {
                    storeProducts.count {
                        it.active && CatalogPhotoPlanner.isLocalOrNonPublicPhoto(it.photoUrl)
                    }
                }
                val activeQuotaWarning = photoQuotaReport?.needsWarning == true ||
                    photoMigrationState.quotaReport?.needsWarning == true ||
                    localPhotosCount > CatalogPhotoPlanner.STORE_PHOTO_QUOTA_WARN_COUNT

                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_catalog_photos_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = brand.primaryContent,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.catalog_photos_card_title),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                                Text(
                                    text = stringResource(R.string.catalog_photos_card_subtitle),
                                    color = brand.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (activeQuotaWarning) {
                            Surface(
                                color = brand.warningAmber.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_catalog_photos_quota_warning")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.catalog_photos_quota_warning),
                                        color = brand.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.prepareAllCatalogPhotos(
                                                resume = false,
                                                reducedQuality = true
                                            )
                                        },
                                        enabled = !photoMigrationState.isRunning,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_reduce_catalog_photos_quality_button")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.catalog_photos_reduce_quality_cta),
                                            color = brand.primaryContent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (photoMigrationState.isRunning && photoMigrationState.totalCount > 0) {
                            val progress = (photoMigrationState.processedCount.toFloat() / photoMigrationState.totalCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = stringResource(
                                        R.string.catalog_photos_progress,
                                        photoMigrationState.processedCount,
                                        photoMigrationState.totalCount
                                    ),
                                    color = brand.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        photoMigrationState.message?.takeIf { it.isNotBlank() }?.let { msg ->
                            Text(
                                text = msg,
                                color = brand.textSecondary,
                                fontSize = 12.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.prepareAllCatalogPhotos(
                                        resume = false,
                                        reducedQuality = false
                                    )
                                },
                                enabled = !photoMigrationState.isRunning,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_prepare_catalog_photos_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.catalog_photos_prepare_cta),
                                    color = brand.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            if (photoMigrationState.canResume) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.prepareAllCatalogPhotos(
                                            resume = true,
                                            reducedQuality = false
                                        )
                                    },
                                    enabled = !photoMigrationState.isRunning,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_resume_catalog_photos_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.catalog_photos_resume_cta),
                                        color = brand.primaryContent,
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

        // 5. Solicitudes dirigidas a esta tienda por Código de Tienda (Owner-only)
        if (canManageOwnersAndAdmins &&
            solicitudRetryState is SolicitudActionRetryState.RejectionStep1Failed &&
            (solicitudRetryState as SolicitudActionRetryState.RejectionStep1Failed).storeIdForOwnerScope == currentStore.id
        ) {
            item {
                SolicitudRetryBannerCard(
                    retryState = solicitudRetryState,
                    inFlight = solicitudStepInFlight,
                    onRetry = { viewModel.retryPendingSolicitudAction() },
                    onDismiss = { viewModel.dismissSolicitudRetryState() }
                )
            }
        }

        if (canManageOwnersAndAdmins && pendingStoreSolicitudes.isNotEmpty()) {
            item {
                Text(
                    text = "Solicitudes para Tu Tienda (${pendingStoreSolicitudes.size})",
                    color = brand.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            items(pendingStoreSolicitudes, key = { it.id }) { sol ->
                StoreSolicitudReviewCard(
                    solicitud = sol,
                    allowedRoles = if (isSuperuser) {
                        StoreMemberRole.entries
                    } else {
                        listOf(StoreMemberRole.ADMIN, StoreMemberRole.SELLER)
                    },
                    onApprove = { role -> viewModel.approveStoreSolicitudByOwner(sol, role) },
                    onReject = { viewModel.rejectStoreSolicitudByOwner(sol.id) }
                )
            }
        }

        // 5. Nombre de Tienda independiente + Logo independiente + Paleta independiente
        if (isAdmin) {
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
                            text = "Nombre de tu Tienda",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it },
                            label = { Text("Nombre editable del comercio") },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    viewModel.updateStoreName(storeName)
                                }
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("settings_store_name_input")
                        )
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.updateStoreName(storeName)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = previewPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_store_name_button")
                        ) {
                            Icon(
                                Icons.Default.Save,
                                contentDescription = null,
                                tint = LogoColorExtractor.contrastingContentColor(previewPrimary),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Guardar Nombre",
                                color = LogoColorExtractor.contrastingContentColor(previewPrimary),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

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
                            text = "Logo de tu Tienda",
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

                        Text("Logos de ejemplo:", color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                    label = { Text(preset.label, fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = previewPrimary,
                                        selectedLabelColor = LogoColorExtractor.contrastingContentColor(previewPrimary)
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.updateStoreLogo(
                                    logoPresetId = logoPresetId,
                                    customLogoUri = customLogoUri
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = previewPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_store_logo_button")
                        ) {
                            Icon(
                                Icons.Default.Save,
                                contentDescription = null,
                                tint = LogoColorExtractor.contrastingContentColor(previewPrimary),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Guardar Logo",
                                color = LogoColorExtractor.contrastingContentColor(previewPrimary),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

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

                        Button(
                            onClick = {
                                viewModel.updateStorePaletteAndColors(
                                    paletteId = paletteId,
                                    primaryColorHex = primaryHex,
                                    accentColorHex = accentHex,
                                    useLogoColors = useLogoColors
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = previewAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("save_store_palette_button")
                        ) {
                            Icon(
                                Icons.Default.Save,
                                contentDescription = null,
                                tint = LogoColorExtractor.contrastingContentColor(previewAccent),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Guardar Paleta y Colores",
                                color = LogoColorExtractor.contrastingContentColor(previewAccent),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 7. Accessibility Font Scale Selector (All roles)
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
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FontScaleLevel.entries.forEach { level ->
                            FilterChip(
                                selected = fontScaleLevel == level,
                                onClick = { viewModel.setFontScaleLevel(level) },
                                label = { Text(level.label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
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

        // 7b. Pantalla de inicio (DataStore, respetando rol)
        if (session != null) {
            item {
                val allowedOptions = StartScreenOption.allowedForRole(session!!.role)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_screen_settings_card")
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
                                imageVector = Icons.Default.Home,
                                contentDescription = null,
                                tint = brand.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.start_screen_section_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                        }
                        Text(
                            text = if (isAdmin) {
                                stringResource(R.string.start_screen_hint_manager)
                            } else {
                                stringResource(R.string.start_screen_hint_seller)
                            },
                            color = brand.textMuted,
                            fontSize = 12.sp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            allowedOptions.forEach { option ->
                                val chipLabel = when (option) {
                                    StartScreenOption.AUTO -> if (isAdmin) {
                                        stringResource(R.string.start_screen_auto_manager)
                                    } else {
                                        stringResource(R.string.start_screen_auto_seller)
                                    }
                                    else -> option.label
                                }
                                FilterChip(
                                    selected = startScreenOption == option,
                                    onClick = { viewModel.setStartScreenOption(option) },
                                    label = {
                                        Text(
                                            text = chipLabel,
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
                                    modifier = Modifier.testTag("start_screen_chip_${option.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Plan Status + Team & Quotas Section
        if (isAdmin) {
            item {
                val remainingDays = currentStore.remainingDaysAt()
                val storePaymentsMap by viewModel.storePaymentsByStore.collectAsState()
                val issuerCfg by viewModel.issuerConfig.collectAsState()
                val ownStorePayments = storePaymentsMap[currentStore.id].orEmpty()
                var paymentsExpanded by rememberSaveable(currentStore.id) { mutableStateOf(false) }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(brand.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = brand.primaryContent
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Plan y Vencimiento de Tienda",
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = if (remainingDays == null) {
                                        "Plan activo sin vencimiento"
                                    } else {
                                        "Vence: ${formatShortDate(currentStore.expiresAtMs)} ($remainingDays días restantes)"
                                    },
                                    color = if (remainingDays != null && remainingDays <= 5L) brand.accent else brand.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val next = !paymentsExpanded
                                paymentsExpanded = next
                                if (next) viewModel.loadPaymentsForStore(currentStore.id)
                            },
                            border = BorderStroke(1.dp, brand.border),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("plan_payments_toggle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = brand.primaryContent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.plan_payments_section_title) +
                                    if (ownStorePayments.isNotEmpty()) " (${ownStorePayments.size})" else "",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (paymentsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = brand.textSecondary
                            )
                        }

                        if (paymentsExpanded) {
                            if (ownStorePayments.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.plan_payments_empty),
                                    color = brand.textMuted,
                                    fontSize = 12.sp,
                                    modifier = Modifier.testTag("plan_payments_empty_text")
                                )
                            } else {
                                ownStorePayments.forEachIndexed { idx, pay ->
                                    Surface(
                                        color = brand.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, brand.border.copy(alpha = 0.7f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("plan_payment_receipt_row_${pay.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = pay.effectiveReceiptNumber(),
                                                    color = brand.primaryContent,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.5.sp
                                                )
                                                Text(
                                                    text = formatCurrency(pay.amount),
                                                    color = brand.positiveGreen,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp
                                                )
                                            }
                                            Text(
                                                text = "${pay.concept.ifBlank { "Renovación de plan" }} · ${formatShortDate(pay.effectivePeriodStartMs())} al ${formatShortDate(pay.effectivePeriodEndMs())}",
                                                color = brand.textPrimary,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Pago: ${formatShortDate(pay.paidAtMs)}" +
                                                    (if (pay.paymentMethod.isNotBlank()) " · ${pay.paymentMethod}" else "") +
                                                    (if (pay.note.isNotBlank()) " · ${pay.note}" else ""),
                                                color = brand.textMuted,
                                                fontSize = 11.sp
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        com.example.util.SaleReceiptGenerator.shareStorePaymentReceiptWhatsappText(
                                                            context = context,
                                                            payment = pay,
                                                            storeNameFallback = currentStore.name,
                                                            ownerNameFallback = currentStore.ownerName,
                                                            issuerNameFallback = issuerCfg.name,
                                                            issuerContactFallback = issuerCfg.contact
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("plan_payment_share_wa_${pay.id}")
                                                ) {
                                                    Icon(Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(stringResource(R.string.payment_receipt_share_whatsapp), color = WhatsAppGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        val pdf = com.example.util.SaleReceiptGenerator.generateStorePaymentReceiptPdf(
                                                            context = context,
                                                            payment = pay,
                                                            storeNameFallback = currentStore.name,
                                                            ownerNameFallback = currentStore.ownerName,
                                                            issuerNameFallback = issuerCfg.name,
                                                            issuerContactFallback = issuerCfg.contact
                                                        )
                                                        com.example.util.SaleReceiptGenerator.shareStorePaymentReceiptPdf(
                                                            context = context,
                                                            pdfFile = pdf,
                                                            payment = pay,
                                                            storeNameFallback = currentStore.name,
                                                            ownerNameFallback = currentStore.ownerName,
                                                            issuerNameFallback = issuerCfg.name,
                                                            issuerContactFallback = issuerCfg.contact
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("plan_payment_share_pdf_${pay.id}")
                                                ) {
                                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(stringResource(R.string.payment_receipt_share_pdf), color = brand.primaryContent, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                                }
                                            }
                                            Text(
                                                text = stringResource(R.string.payment_receipt_legal_footer),
                                                color = brand.textMuted,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                    if (idx < ownStorePayments.lastIndex) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "settings_team_section_header") {
            SettingsSectionLabel(title = "Equipo y cupos")
        }
        item {
            val ownersCount = (
                currentStore.resolvedOwnerEmails() +
                    members.filter { it.active && it.role == StoreMemberRole.OWNER }
                        .map { normalizeGoogleEmail(it.email) }
                ).filter { it.isNotBlank() }.distinct().size
            val adminsCount = members.count { it.active && it.role == StoreMemberRole.ADMIN }
            val sellersCount = members.count { it.active && it.role == StoreMemberRole.SELLER }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                val canAddOwner = (isSuperuser || canManageOwnersAndAdmins) && ownersCount < currentStore.maxOwners
                val canAddAdmin = (isSuperuser || canManageOwnersAndAdmins) && adminsCount < currentStore.maxAdmins
                val canAddSeller = isAdmin && sellersCount < currentStore.maxSellers
                val canAddAny = when {
                    isSuperuser || canManageOwnersAndAdmins -> canAddOwner || canAddAdmin || canAddSeller
                    else -> canAddSeller
                }
                val cupoMensaje = when {
                    !isAdmin -> null
                    canAddAny -> null
                    !canManageOwnersAndAdmins ->
                        "Cupo de vendedores lleno ($sellersCount de ${currentStore.maxSellers}). Contactá al Superusuario para aumentar el límite."
                    else ->
                        "Cupo de equipo completo ($ownersCount de ${currentStore.maxOwners} dueños, $adminsCount de ${currentStore.maxAdmins} admins, $sellersCount de ${currentStore.maxSellers} vendedores)."
                }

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
                                text = if (isAdmin) "Equipo y Cupos Autorizados" else "Mi Perfil de Vendedor",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = when {
                                    !isAdmin -> "Solo ves tu propio perfil asignado en ${currentStore.name}"
                                    isSuperuser || canManageOwnersAndAdmins ->
                                        "Dueños: $ownersCount de ${currentStore.maxOwners} • Admins: $adminsCount de ${currentStore.maxAdmins} • Vendedores: $sellersCount de ${currentStore.maxSellers}"
                                    else -> "Vendedores: $sellersCount de ${currentStore.maxSellers}"
                                },
                                color = brand.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("team_quota_summary_text")
                            )
                        }
                        if (isAdmin) {
                            Button(
                                onClick = {
                                    if (canAddAny) {
                                        editingMember = null
                                        if (isSuperuser || canManageOwnersAndAdmins) {
                                            showRolePickerDialog = true
                                        } else {
                                            dialogDefaultRole = StoreMemberRole.SELLER
                                            showMemberDialog = true
                                        }
                                    }
                                },
                                enabled = canAddAny,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = brand.primary,
                                    disabledContainerColor = brand.surfaceVariant
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("add_team_member_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = if (canAddAny) brand.onPrimary else brand.textSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.team_add_member_single_cta),
                                    color = if (canAddAny) brand.onPrimary else brand.textSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    cupoMensaje?.let {
                        Text(
                            text = it,
                            color = brand.errorRed,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("team_quota_full_message")
                        )
                    }
                }
            }
        }

        items(members, key = { it.id }) { member ->
            val callerEmail = normalizeGoogleEmail(session?.email.orEmpty())
            val isCallerPrimaryOwner = session?.role == KazitaRole.OWNER &&
                callerEmail == normalizeGoogleEmail(currentStore.ownerEmail)
            val isPrimaryOwner = normalizeGoogleEmail(member.email) == normalizeGoogleEmail(currentStore.ownerEmail)
            val isSelf = member.id == session?.activeMemberId || normalizeGoogleEmail(member.email) == callerEmail
            val canModifyMember = when {
                isSuperuser -> true
                canManageOwnersAndAdmins -> member.role != StoreMemberRole.OWNER
                isAdmin -> member.role == StoreMemberRole.SELLER
                else -> false
            }
            val canToggleThisMember = canModifyMember && !isPrimaryOwner
            val canRemoveThisMember = when {
                member.role == StoreMemberRole.OWNER ->
                    (isSuperuser || isCallerPrimaryOwner) && !isPrimaryOwner && !isSelf
                else -> canModifyMember && !isPrimaryOwner
            }
            val hasAnyOverflowAction = canModifyMember || canManageOwnersAndAdmins || canToggleThisMember || canRemoveThisMember
            var memberMenuExpanded by remember(member.id) { mutableStateOf(false) }
            val cleanMemberName = sanitizeMemberDisplayName(member.name, member.email)
            val initialLetter = cleanMemberName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M"

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, if (member.active) brand.border else brand.errorRed.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("team_member_card_${member.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(brand.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initialLetter,
                            color = brand.primaryContent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        FlowRow(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(cleanMemberName, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Surface(
                                color = brand.primary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = member.role.label,
                                    color = brand.primaryContent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            if (!member.active) {
                                Surface(
                                    color = brand.errorRed.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Inactivo",
                                        color = brand.errorRed,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (isPrimaryOwner) {
                                Surface(
                                    color = brand.accent.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("primary_owner_badge_${member.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = brand.accent,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.team_primary_owner_badge),
                                            color = brand.accent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${member.whatsappPhone.ifBlank { "Sin WhatsApp" }} • Cód: ${member.effectiveSellerCode()}",
                            color = brand.textSecondary,
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = member.email,
                            color = brand.textMuted,
                            fontSize = 11.sp
                        )
                    }
                    if (hasAnyOverflowAction) {
                        Box {
                            IconButton(
                                onClick = { memberMenuExpanded = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("member_options_menu_${member.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Más acciones para $cleanMemberName",
                                    tint = brand.textSecondary
                                )
                            }
                            DropdownMenu(
                                expanded = memberMenuExpanded,
                                onDismissRequest = { memberMenuExpanded = false }
                            ) {
                                if (canModifyMember) {
                                    DropdownMenuItem(
                                        text = { Text("Editar") },
                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = brand.secondaryContent) },
                                        onClick = {
                                            memberMenuExpanded = false
                                            editingMember = member
                                            dialogDefaultRole = member.role
                                            showMemberDialog = true
                                        },
                                        modifier = Modifier.testTag("edit_member_${member.id}")
                                    )
                                }
                                if (canManageOwnersAndAdmins) {
                                    DropdownMenuItem(
                                        text = { Text("Regenerar código personal") },
                                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, tint = brand.primaryContent) },
                                        onClick = {
                                            memberMenuExpanded = false
                                            viewModel.regenerateSellerCode(member.id)
                                        },
                                        modifier = Modifier.testTag("regenerate_seller_code_${member.id}")
                                    )
                                }
                                if (canToggleThisMember) {
                                    DropdownMenuItem(
                                        text = { Text(if (member.active) "Desactivar" else "Reactivar") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (member.active) Icons.Default.PersonOff else Icons.Default.PersonOutline,
                                                contentDescription = null,
                                                tint = if (member.active) brand.accent else brand.positiveGreen
                                            )
                                        },
                                        onClick = {
                                            memberMenuExpanded = false
                                            viewModel.toggleMemberActive(member.id)
                                        },
                                        modifier = Modifier.testTag("toggle_member_${member.id}")
                                    )
                                }
                                if (canRemoveThisMember) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (member.role == StoreMemberRole.OWNER) "Quitar dueño" else "Quitar",
                                                color = brand.errorRed
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = brand.errorRed) },
                                        onClick = {
                                            memberMenuExpanded = false
                                            memberPendingRemoval = member
                                        },
                                        modifier = Modifier.testTag("remove_member_${member.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            item(key = "settings_returns_section") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_returns_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_returns_section_title),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = brand.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                Text(
                                    text = stringResource(R.string.settings_sellers_can_return_label),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = stringResource(R.string.settings_sellers_can_return_hint),
                                    color = brand.textMuted,
                                    fontSize = 11.5.sp
                                )
                            }
                            Switch(
                                checked = sellersCanReturn,
                                onCheckedChange = { checked ->
                                    sellersCanReturn = checked
                                    val days = returnWindowDaysText.toIntOrNull()?.coerceIn(1, 365) ?: currentStore.returnWindowDays
                                    viewModel.updateStoreReturnSettings(
                                        sellersCanRegisterReturns = checked,
                                        returnWindowDays = days
                                    )
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = brand.onAccent,
                                    checkedTrackColor = brand.accent
                                ),
                                modifier = Modifier.testTag("sellers_can_register_returns_switch")
                            )
                        }
                        OutlinedTextField(
                            value = returnWindowDaysText,
                            onValueChange = { next ->
                                val clean = next.filter { it.isDigit() }.take(3)
                                returnWindowDaysText = clean
                            },
                            label = { Text(stringResource(R.string.settings_return_window_days_label)) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("return_window_days_input")
                        )
                        Button(
                            onClick = {
                                val safeDays = (returnWindowDaysText.toIntOrNull() ?: 30).coerceIn(1, 365)
                                returnWindowDaysText = safeDays.toString()
                                viewModel.updateStoreReturnSettings(
                                    sellersCanRegisterReturns = sellersCanReturn,
                                    returnWindowDays = safeDays
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_return_settings_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.settings_return_window_save_cta),
                                color = brand.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 9. Discrete Settings Eye (NO PIN, collapsed by default at bottom of Settings)
        item {
            DiscreetCounterEyeBottomCard(
                isHidden = isSensitiveHidden,
                onToggleHidden = { viewModel.toggleSensitiveValuesHidden() }
            )
        }
    }
    }

    if (showRolePickerDialog) {
        val ownersCount = (
            currentStore.resolvedOwnerEmails() +
                members.filter { it.active && it.role == StoreMemberRole.OWNER }
                    .map { normalizeGoogleEmail(it.email) }
            ).filter { it.isNotBlank() }.distinct().size
        val adminsCount = members.count { it.active && it.role == StoreMemberRole.ADMIN }
        val sellersCount = members.count { it.active && it.role == StoreMemberRole.SELLER }
        AlertDialog(
            onDismissRequest = { showRolePickerDialog = false },
            containerColor = brand.surface,
            title = {
                Text(
                    text = stringResource(R.string.team_add_choose_role_title),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    modifier = Modifier.testTag("team_role_picker_dialog")
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(StoreMemberRole.SELLER, sellersCount, currentStore.maxSellers),
                        Triple(StoreMemberRole.ADMIN, adminsCount, currentStore.maxAdmins),
                        Triple(StoreMemberRole.OWNER, ownersCount, currentStore.maxOwners)
                    ).forEach { (roleOpt, usedCount, maxCount) ->
                        val hasRoom = usedCount < maxCount
                        OutlinedButton(
                            onClick = {
                                showRolePickerDialog = false
                                editingMember = null
                                dialogDefaultRole = roleOpt
                                showMemberDialog = true
                            },
                            enabled = hasRoom,
                            border = BorderStroke(1.dp, if (hasRoom) brand.primaryContent.copy(alpha = 0.6f) else brand.border),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pick_role_${roleOpt.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = roleOpt.label,
                                    color = if (hasRoom) brand.textPrimary else brand.textMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (hasRoom) "$usedCount de $maxCount" else "Cupo lleno ($usedCount/$maxCount)",
                                    color = if (hasRoom) brand.primaryContent else brand.errorRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showRolePickerDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }

    if (showMemberDialog) {
        val ownersCount = (
            currentStore.resolvedOwnerEmails() +
                members.filter { it.active && it.role == StoreMemberRole.OWNER }
                    .map { normalizeGoogleEmail(it.email) }
            ).filter { it.isNotBlank() }.distinct().size
        val adminsCount = members.count { it.active && it.role == StoreMemberRole.ADMIN }
        val sellersCount = members.count { it.active && it.role == StoreMemberRole.SELLER }
        val allowedRoles = if (editingMember != null) {
            when {
                isSuperuser -> StoreMemberRole.entries
                canManageOwnersAndAdmins -> listOf(StoreMemberRole.ADMIN, StoreMemberRole.SELLER)
                else -> listOf(StoreMemberRole.SELLER)
            }
        } else {
            buildList {
                if ((isSuperuser || canManageOwnersAndAdmins) && ownersCount < currentStore.maxOwners) add(StoreMemberRole.OWNER)
                if ((isSuperuser || canManageOwnersAndAdmins) && adminsCount < currentStore.maxAdmins) add(StoreMemberRole.ADMIN)
                if (isAdmin && sellersCount < currentStore.maxSellers) add(StoreMemberRole.SELLER)
            }.ifEmpty {
                listOf(StoreMemberRole.SELLER)
            }
        }
        TeamMemberDialog(
            initial = editingMember,
            allowedRoles = allowedRoles,
            defaultRole = dialogDefaultRole,
            onDismiss = {
                showMemberDialog = false
                dialogDefaultRole = null
            },
            onSave = { name, email, role, phone, code ->
                val ok = viewModel.addOrUpdateStoreMember(
                    existingId = editingMember?.id,
                    name = name,
                    email = email,
                    role = role,
                    whatsappPhone = phone,
                    catalogCode = code
                )
                if (ok) {
                    showMemberDialog = false
                    dialogDefaultRole = null
                }
            }
        )
    }

    val removingTarget = memberPendingRemoval
    if (removingTarget != null) {
        AlertDialog(
            onDismissRequest = { memberPendingRemoval = null },
            containerColor = brand.surface,
            title = {
                Text(
                    text = if (removingTarget.role == StoreMemberRole.OWNER) "Quitar dueño" else "Quitar integrante",
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.team_remove_member_confirm_with_email,
                        removingTarget.name,
                        removingTarget.email,
                        removingTarget.role.label
                    ),
                    color = brand.textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.testTag("confirm_remove_member_text")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.removeStoreMember(removingTarget.id)
                        memberPendingRemoval = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_remove_member_button")
                ) {
                    Text("Quitar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { memberPendingRemoval = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", color = brand.textMuted)
                }
            }
        )
    }

    val invitePayload = pendingMemberInvite
    if (invitePayload != null) {
        val invitePreview = buildTeamInviteWhatsappMessage(
            storeName = invitePayload.storeName,
            memberEmail = invitePayload.memberEmail,
            downloadUrl = publicBaseUrl
        )
        AlertDialog(
            onDismissRequest = { viewModel.dismissPendingMemberInvite() },
            containerColor = brand.surface,
            title = {
                Text(
                    text = "${invitePayload.role.label} agregado",
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    modifier = Modifier.testTag("invite_member_whatsapp_dialog")
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${invitePayload.memberName} (${invitePayload.memberEmail}) ya puede entrar directo con Google.",
                        color = brand.textSecondary,
                        fontSize = 13.sp
                    )
                    Surface(
                        color = brand.surfaceVariant,
                        border = BorderStroke(1.dp, brand.border),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = invitePreview,
                            color = brand.textPrimary,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .padding(12.dp)
                                .testTag("invite_member_whatsapp_preview")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val url = buildTeamInviteWhatsappUrl(
                            storeName = invitePayload.storeName,
                            memberEmail = invitePayload.memberEmail,
                            downloadUrl = publicBaseUrl
                        )
                        openSafeExternalUrl(context, url)
                        viewModel.dismissPendingMemberInvite()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("invite_member_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.invite_whatsapp_button),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissPendingMemberInvite() },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cerrar", color = brand.textMuted)
                }
            }
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Settings Palette Dark 840dp", showBackground = true, widthDp = 840)
@Composable
private fun StoreSettingsPalettePreview() {
    com.example.ui.theme.KazitaTheme(themeMode = com.example.ui.theme.ThemeMode.DARK) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalKazitaBrand.current.background)
                .padding(16.dp)
        ) {
            SettingsSectionLabel(title = "Apariencia y tienda")
        }
    }
}

