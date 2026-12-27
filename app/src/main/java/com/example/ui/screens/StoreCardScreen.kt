package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DAY_OF_WEEK_LABELS_ES
import com.example.data.model.DayBusinessHours
import com.example.data.model.DayScheduleSlot
import com.example.data.model.STORE_CARD_ADDRESS_MAX
import com.example.data.model.STORE_CARD_MAX_FEATURED_PRODUCTS
import com.example.data.model.STORE_CARD_PAYMENT_METHOD_OPTIONS
import com.example.data.model.STORE_CARD_TAGLINE_MAX
import com.example.data.model.STORE_CARD_TIMEZONES
import com.example.data.model.StoreFeaturedProduct
import com.example.data.model.StorePublicProfile
import com.example.data.model.defaultBusinessHours
import com.example.data.model.evaluateStoreOpenStatus
import com.example.data.model.formatCurrency
import com.example.data.model.sanitizeHttpsUrl
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.KazitaWindowWidthClass
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.LocalKazitaWindowWidthClass
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreCardScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val widthClass = LocalKazitaWindowWidthClass.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val savedProfile by viewModel.activeStorePublicProfile.collectAsState()
    val paymentMethodsSettings by viewModel.activeStorePaymentMethodsSettings.collectAsState()
    val publicPaymentBenefits = remember(paymentMethodsSettings) {
        com.example.data.model.buildPublicPaymentBenefits(paymentMethodsSettings)
    }

    val isManager = session?.role?.isStoreManager == true
    val currentStore = store ?: return
    val permanentUrl = remember(currentStore.storeCode, currentStore.id) {
        viewModel.buildPermanentStoreCardQrUrl(currentStore)
    }

    var draft by remember(currentStore.id) {
        mutableStateOf(
            savedProfile?.takeIf { it.storeId == currentStore.id }
                ?: StorePublicProfile(
                    storeId = currentStore.id,
                    storeCode = currentStore.effectiveStoreCode(),
                    storeName = currentStore.name,
                    logoUrl = sanitizeHttpsUrl(currentStore.customLogoUri),
                    primaryColorHex = String.format(java.util.Locale.ROOT, "#%06X", 0xFFFFFF and currentStore.primaryColorHex.toInt()),
                    accentColorHex = String.format(java.util.Locale.ROOT, "#%06X", 0xFFFFFF and currentStore.accentColorHex.toInt()),
                    hours = defaultBusinessHours(),
                    kazitaBrandHidden = currentStore.kazitaBrandHidden
                )
        )
    }
    var hydratedFromCloud by remember(currentStore.id) { mutableStateOf(false) }
    LaunchedEffect(savedProfile?.updatedAtMs, currentStore.id) {
        val sp = savedProfile
        if (sp != null && sp.storeId == currentStore.id && !hydratedFromCloud) {
            draft = sp
            hydratedFromCloud = true
        }
    }

    var urlError by remember { mutableStateOf<String?>(null) }

    val shareCard: () -> Unit = {
        val shareText = "${currentStore.name}\n$permanentUrl"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(
            Intent.createChooser(intent, context.getString(R.string.store_card_share_chooser))
        )
    }

    val previewCard: @Composable () -> Unit = {
        val openStatus = remember(draft.hours, draft.timeZoneId) {
            evaluateStoreOpenStatus(draft.hours, draft.timeZoneId)
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = brand.surface),
            border = BorderStroke(1.dp, brand.border),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("store_card_live_preview")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(brand.primary, brand.accent)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StoreLogoAvatar(
                            logoPresetId = currentStore.logoPresetId,
                            customLogoUri = currentStore.customLogoUri,
                            primaryColor = brand.primary,
                            accentColor = brand.accent,
                            size = 64.dp
                        )
                        Text(
                            text = currentStore.name,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        if (draft.tagline.isNotBlank()) {
                            Text(
                                text = draft.tagline,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 12.5.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (openStatus.isOpen) WhatsAppGreen else Color.Black.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = openStatus.label,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = permanentUrl,
                        color = brand.primaryContent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (draft.address.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = brand.textMuted, modifier = Modifier.size(16.dp))
                            Text(draft.address, color = brand.textSecondary, fontSize = 12.sp)
                        }
                    }
                    if (draft.paymentMethods.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            draft.paymentMethods.forEach { method ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = brand.surfaceVariant
                                ) {
                                    Text(
                                        text = method,
                                        color = brand.textSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (publicPaymentBenefits.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.store_card_payment_benefits_title),
                            color = brand.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            publicPaymentBenefits.forEach { benefit ->
                                val isDisc = benefit.type == com.example.data.model.PaymentAdjustmentType.DISCOUNT.name
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isDisc) brand.positiveGreen.copy(alpha = 0.14f) else brand.accent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = benefit.label.ifBlank { benefit.method },
                                        color = if (isDisc) brand.positiveGreen else brand.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (draft.featuredProducts.isNotEmpty()) {
                        Text(
                            text = "Destacados: ${draft.featuredProducts.size}",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        draft.featuredProducts.take(3).forEach { fp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(fp.name, color = brand.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(formatCurrency(fp.price), color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    val editorFields: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!isManager) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = brand.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_card_readonly_banner")
                ) {
                    Text(
                        text = stringResource(R.string.store_card_readonly_hint),
                        color = brand.textSecondary,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.store_card_publish_toggle),
                                fontWeight = FontWeight.Bold,
                                color = brand.textPrimary,
                                fontSize = 14.sp
                            )
                            Text(
                                text = stringResource(R.string.store_card_publish_hint),
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                        }
                        Switch(
                            checked = draft.published,
                            onCheckedChange = { draft = draft.copy(published = it) },
                            modifier = Modifier.testTag("store_card_publish_switch")
                        )
                    }
                }

                OutlinedTextField(
                    value = draft.tagline,
                    onValueChange = { draft = draft.copy(tagline = it.take(STORE_CARD_TAGLINE_MAX)) },
                    label = { Text(stringResource(R.string.store_card_tagline_label)) },
                    supportingText = { Text("${draft.tagline.length}/$STORE_CARD_TAGLINE_MAX") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_card_tagline_input")
                )

                OutlinedTextField(
                    value = draft.whatsappPhone,
                    onValueChange = { draft = draft.copy(whatsappPhone = it.take(24)) },
                    label = { Text(stringResource(R.string.store_card_whatsapp_label)) },
                    placeholder = { Text("+5491155551234") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_card_whatsapp_input")
                )

                OutlinedTextField(
                    value = draft.address,
                    onValueChange = { draft = draft.copy(address = it.take(STORE_CARD_ADDRESS_MAX)) },
                    label = { Text(stringResource(R.string.store_card_address_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_card_address_input")
                )

                OutlinedTextField(
                    value = draft.instagramUrl,
                    onValueChange = { draft = draft.copy(instagramUrl = it); urlError = null },
                    label = { Text(stringResource(R.string.store_card_instagram_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = draft.facebookUrl,
                    onValueChange = { draft = draft.copy(facebookUrl = it); urlError = null },
                    label = { Text(stringResource(R.string.store_card_facebook_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = draft.tiktokUrl,
                    onValueChange = { draft = draft.copy(tiktokUrl = it); urlError = null },
                    label = { Text(stringResource(R.string.store_card_tiktok_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = draft.websiteUrl,
                    onValueChange = { draft = draft.copy(websiteUrl = it); urlError = null },
                    label = { Text(stringResource(R.string.store_card_website_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = draft.reviewsUrl,
                    onValueChange = { draft = draft.copy(reviewsUrl = it); urlError = null },
                    label = { Text(stringResource(R.string.store_card_reviews_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!urlError.isNullOrBlank()) {
                    Text(
                        text = urlError.orEmpty(),
                        color = brand.errorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Zona horaria
                Text(
                    text = stringResource(R.string.store_card_timezone_label),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    fontSize = 13.sp
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    STORE_CARD_TIMEZONES.take(6).forEach { tz ->
                        val shortLabel = tz.substringAfterLast('/').replace('_', ' ')
                        FilterChip(
                            selected = draft.timeZoneId == tz,
                            onClick = { draft = draft.copy(timeZoneId = tz) },
                            label = { Text(shortLabel, fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            )
                        )
                    }
                }

                // Medios de pago
                Text(
                    text = stringResource(R.string.store_card_payments_title),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    fontSize = 13.sp
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    STORE_CARD_PAYMENT_METHOD_OPTIONS.forEach { method ->
                        val selected = method in draft.paymentMethods
                        FilterChip(
                            selected = selected,
                            onClick = {
                                val next = if (selected) {
                                    draft.paymentMethods - method
                                } else {
                                    (draft.paymentMethods + method).distinct().take(10)
                                }
                                draft = draft.copy(paymentMethods = next)
                            },
                            label = { Text(method, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.accent,
                                selectedLabelColor = brand.onAccent
                            )
                        )
                    }
                }

                // Horarios por día
                Text(
                    text = stringResource(R.string.store_card_hours_title),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    fontSize = 13.sp
                )
                val normalizedHours = remember(draft.hours) {
                    (1..7).map { d ->
                        draft.hours.firstOrNull { it.dayOfWeek == d }
                            ?: DayBusinessHours(dayOfWeek = d, closed = d == 7, slots = if (d == 7) emptyList() else listOf(DayScheduleSlot("09:00", "18:00")))
                    }
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        normalizedHours.forEach { day ->
                            val dayLabel = DAY_OF_WEEK_LABELS_ES[day.dayOfWeek] ?: "Día ${day.dayOfWeek}"
                            val updateDay: (DayBusinessHours) -> Unit = { updatedDay ->
                                val nextHours = normalizedHours.map {
                                    if (it.dayOfWeek == day.dayOfWeek) updatedDay else it
                                }
                                draft = draft.copy(hours = nextHours)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(dayLabel, fontWeight = FontWeight.Bold, color = brand.textPrimary, fontSize = 13.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = if (day.closed) stringResource(R.string.store_card_hours_closed) else "Abierto",
                                            color = brand.textSecondary,
                                            fontSize = 11.5.sp
                                        )
                                        Switch(
                                            checked = !day.closed,
                                            onCheckedChange = { open ->
                                                updateDay(
                                                    day.copy(
                                                        closed = !open,
                                                        slots = if (open && day.slots.isEmpty()) {
                                                            listOf(DayScheduleSlot("09:00", "18:00"))
                                                        } else {
                                                            day.slots
                                                        }
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                                if (!day.closed) {
                                    day.slots.forEachIndexed { idx, slot ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = slot.open,
                                                onValueChange = { next ->
                                                    val nextSlots = day.slots.toMutableList()
                                                    nextSlots[idx] = slot.copy(open = next.take(5))
                                                    updateDay(day.copy(slots = nextSlots))
                                                },
                                                label = { Text("Desde") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = slot.close,
                                                onValueChange = { next ->
                                                    val nextSlots = day.slots.toMutableList()
                                                    nextSlots[idx] = slot.copy(close = next.take(5))
                                                    updateDay(day.copy(slots = nextSlots))
                                                },
                                                label = { Text("Hasta") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (day.slots.size > 1) {
                                                IconButton(
                                                    onClick = {
                                                        updateDay(day.copy(slots = day.slots.filterIndexed { i, _ -> i != idx }))
                                                    },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Quitar tramo", tint = brand.errorRed)
                                                }
                                            }
                                        }
                                    }
                                    if (day.slots.size < 4) {
                                        TextButton(
                                            onClick = {
                                                updateDay(day.copy(slots = day.slots + DayScheduleSlot("16:00", "20:00")))
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.store_card_hours_add_slot), fontSize = 12.sp)
                                        }
                                    }
                                }
                                if (day.dayOfWeek < 7) HorizontalDivider(color = brand.border.copy(alpha = 0.6f))
                            }
                        }
                    }
                }

                // Productos destacados (hasta 6, sin costos)
                Text(
                    text = stringResource(R.string.store_card_featured_title),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    fontSize = 13.sp
                )
                val selectedIds = draft.featuredProducts.map { it.productId }.toSet()
                val visibleProducts = remember(products) { products.filter { it.visible } }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    visibleProducts.take(24).forEach { prod ->
                        val isPicked = prod.id in selectedIds
                        FilterChip(
                            selected = isPicked,
                            onClick = {
                                val next = if (isPicked) {
                                    draft.featuredProducts.filterNot { it.productId == prod.id }
                                } else if (draft.featuredProducts.size < STORE_CARD_MAX_FEATURED_PRODUCTS) {
                                    val varInfo = if (prod.hasVariants && prod.variantAttributes.isNotEmpty()) {
                                        val s = com.example.data.model.ProductVariantMath.formatCompactAttributesSummary(prod.variantAttributes)
                                        if (s.isNotBlank()) " ($s)" else ""
                                    } else ""
                                    draft.featuredProducts + StoreFeaturedProduct(
                                        productId = prod.id,
                                        name = (prod.name + varInfo).take(100),
                                        price = prod.resolveEffectivePrice().effectivePrice,
                                        photoUrl = sanitizeHttpsUrl(prod.photoUrl)
                                    )
                                } else {
                                    draft.featuredProducts
                                }
                                draft = draft.copy(featuredProducts = next)
                            },
                            label = { Text(prod.name.take(20), fontSize = 12.sp) },
                            leadingIcon = if (isPicked) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }

                Button(
                    onClick = {
                        val urlsToCheck = listOf(
                            draft.instagramUrl,
                            draft.facebookUrl,
                            draft.tiktokUrl,
                            draft.websiteUrl,
                            draft.reviewsUrl
                        )
                        val hasBadUrl = urlsToCheck.any { it.isNotBlank() && sanitizeHttpsUrl(it).isBlank() }
                        if (hasBadUrl) {
                            urlError = context.getString(R.string.store_card_https_error)
                            return@Button
                        }
                        urlError = null
                        viewModel.saveStorePublicProfile(draft)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("store_card_save_button")
                ) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.store_card_save_cta),
                        color = brand.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = shareCard,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("store_card_share_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.store_card_share_cta), fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
                OutlinedButton(
                    onClick = { openSafeExternalUrl(context, permanentUrl) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("store_card_open_web_button")
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Abrir", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
            Text(
                text = stringResource(R.string.store_card_link_stable_hint),
                color = brand.textMuted,
                fontSize = 11.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (widthClass != KazitaWindowWidthClass.COMPACT) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.45f)
                    .imePadding(),
                contentPadding = PaddingValues(bottom = rememberImeSafeListBottomPadding(extraBottom = 32.dp)),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.store_card_preview_title),
                        fontWeight = FontWeight.Bold,
                        color = brand.textPrimary,
                        fontSize = 14.sp
                    )
                }
                item { previewCard() }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(0.55f)
                    .imePadding(),
                contentPadding = PaddingValues(bottom = rememberImeSafeListBottomPadding(extraBottom = 48.dp))
            ) {
                item { editorFields() }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 64.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.store_card_preview_title),
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary,
                    fontSize = 14.sp
                )
            }
            item { previewCard() }
            item { editorFields() }
        }
    }
}
