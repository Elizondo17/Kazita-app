package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.StorePaymentInfo
import com.example.data.model.buildQuickPayWhatsappUrl
import com.example.data.model.formatCurrency
import com.example.data.model.validateStorePaymentInfo
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.SocialPostGenerator

@Composable
fun StorePaymentInfoSettingsScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val savedInfo by viewModel.activeStorePaymentInfo.collectAsState()
    val canEdit = session?.role?.isStoreManager == true

    BackHandler(onBack = onBack)

    var alias by rememberSaveable(savedInfo.storeId, savedInfo.updatedAtMs) { mutableStateOf(savedInfo.alias) }
    var holderName by rememberSaveable(savedInfo.storeId, savedInfo.updatedAtMs) { mutableStateOf(savedInfo.holderName) }
    var bankName by rememberSaveable(savedInfo.storeId, savedInfo.updatedAtMs) { mutableStateOf(savedInfo.bankName) }
    var cbuCvu by rememberSaveable(savedInfo.storeId, savedInfo.updatedAtMs) { mutableStateOf(savedInfo.cbuCvu) }
    var mercadoPagoLink by rememberSaveable(savedInfo.storeId, savedInfo.updatedAtMs) { mutableStateOf(savedInfo.mercadoPagoLink) }
    var qrImageUri by rememberSaveable(savedInfo.storeId, savedInfo.updatedAtMs) { mutableStateOf(savedInfo.qrImageUri) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showPreview by remember { mutableStateOf(false) }

    val qrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            qrImageUri = uri.toString()
        }
    }

    val draft = StorePaymentInfo(
        storeId = store?.id.orEmpty(),
        alias = alias,
        holderName = holderName,
        bankName = bankName,
        cbuCvu = cbuCvu,
        mercadoPagoLink = mercadoPagoLink,
        qrImageUri = qrImageUri
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("store_payment_info_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = brand.textPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.quick_pay_settings_title),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = stringResource(R.string.quick_pay_settings_subtitle),
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                }
            }

            if (!canEdit) {
                Surface(
                    color = brand.primary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.quick_pay_readonly_notice),
                        color = brand.textSecondary,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = alias,
                        onValueChange = { alias = it.take(80) },
                        label = { Text(stringResource(R.string.quick_pay_alias_label)) },
                        singleLine = true,
                        enabled = canEdit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("payment_info_alias_input")
                    )
                    OutlinedTextField(
                        value = holderName,
                        onValueChange = { holderName = it.take(80) },
                        label = { Text(stringResource(R.string.quick_pay_holder_label)) },
                        singleLine = true,
                        enabled = canEdit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("payment_info_holder_input")
                    )
                    OutlinedTextField(
                        value = bankName,
                        onValueChange = { bankName = it.take(80) },
                        label = { Text(stringResource(R.string.quick_pay_bank_label)) },
                        singleLine = true,
                        enabled = canEdit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("payment_info_bank_input")
                    )
                    OutlinedTextField(
                        value = cbuCvu,
                        onValueChange = { cbuCvu = it.filter { ch -> ch.isDigit() || ch == ' ' || ch == '-' }.take(32) },
                        label = { Text(stringResource(R.string.quick_pay_cbu_label)) },
                        singleLine = true,
                        enabled = canEdit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("payment_info_cbu_input")
                    )
                    OutlinedTextField(
                        value = mercadoPagoLink,
                        onValueChange = { mercadoPagoLink = it.take(300) },
                        label = { Text(stringResource(R.string.quick_pay_mp_link_label)) },
                        placeholder = { Text("https://mpago.la/...") },
                        singleLine = true,
                        enabled = canEdit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewOnFocus()
                            .testTag("payment_info_mp_link_input")
                    )

                    Text(
                        text = stringResource(R.string.quick_pay_qr_image_label),
                        color = brand.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    if (qrImageUri.isNotBlank()) {
                        AsyncImage(
                            model = qrImageUri,
                            contentDescription = stringResource(R.string.quick_pay_qr_content_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .align(Alignment.CenterHorizontally)
                        )
                    }
                    if (canEdit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    qrPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("payment_info_pick_qr_button")
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (qrImageUri.isBlank()) "Elegir QR" else "Cambiar QR", maxLines = 1, softWrap = false)
                            }
                            if (qrImageUri.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { qrImageUri = "" },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Quitar QR", tint = brand.errorRed)
                                }
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.quick_pay_no_keys_hint),
                        color = brand.textMuted,
                        fontSize = 11.5.sp
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage.orEmpty(), color = brand.errorRed, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            }

            if (canEdit) {
                Button(
                    onClick = {
                        val err = validateStorePaymentInfo(draft)
                        if (err != null) {
                            errorMessage = err
                        } else {
                            errorMessage = null
                            viewModel.saveStorePaymentInfo(draft)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("payment_info_save_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar datos de cobro", color = brand.onAccent, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { showPreview = true },
                enabled = draft.hasAnyPaymentData(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("payment_info_preview_button")
            ) {
                Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Probar pantalla de cobro")
            }
        }
    }

    if (showPreview) {
        QuickPayFullscreenDialog(
            paymentInfo = draft,
            storeName = store?.name.orEmpty(),
            amount = 15000.0,
            referenceLabel = "Vista previa",
            clientPhone = "",
            onDismiss = { showPreview = false },
            onMarkPaid = { showPreview = false }
        )
    }
}

@Composable
fun QuickPayFullscreenDialog(
    paymentInfo: StorePaymentInfo,
    storeName: String,
    amount: Double,
    referenceLabel: String = "",
    clientPhone: String = "",
    onDismiss: () -> Unit,
    onMarkPaid: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = context as? Activity

    // Mantiene la pantalla encendida y sube el brillo mientras se muestra el cobro rápido.
    DisposableEffect(activity) {
        val window = activity?.window
        val prevBrightness = window?.attributes?.screenBrightness ?: -1f
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window?.attributes = window?.attributes?.apply {
            screenBrightness = 1f
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.attributes = window?.attributes?.apply {
                screenBrightness = prevBrightness
            }
        }
    }

    val linkQrBitmap = remember(paymentInfo.mercadoPagoLink, paymentInfo.qrImageUri) {
        if (paymentInfo.qrImageUri.isBlank() && paymentInfo.mercadoPagoLink.isNotBlank()) {
            SocialPostGenerator.createQrCodeBitmap(paymentInfo.mercadoPagoLink.trim(), sizePx = 560)
        } else null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color.White,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("quick_pay_fullscreen_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = storeName.trim().ifBlank { "Cobro rápido" },
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color(0xFF0F172A))
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    if (amount > 0.01) {
                        Text(
                            text = "TOTAL A PAGAR",
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = formatCurrency(amount),
                            color = Color(0xFF064E3B),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 44.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (referenceLabel.isNotBlank()) {
                        Text(
                            text = referenceLabel,
                            color = Color(0xFF475569),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (paymentInfo.qrImageUri.isNotBlank()) {
                        AsyncImage(
                            model = paymentInfo.qrImageUri,
                            contentDescription = stringResource(R.string.quick_pay_qr_content_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(250.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(4.dp)
                        )
                    } else if (linkQrBitmap != null) {
                        Image(
                            bitmap = linkQrBitmap.asImageBitmap(),
                            contentDescription = stringResource(R.string.quick_pay_qr_content_desc),
                            modifier = Modifier
                                .size(240.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Text(
                            text = "Escaneá el QR para pagar por Mercado Pago",
                            color = Color(0xFF475569),
                            fontSize = 12.5.sp
                        )
                    }

                    if (paymentInfo.alias.isNotBlank()) {
                        Surface(
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ALIAS", color = Color(0xFF64748B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = paymentInfo.alias.trim(),
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Alias", paymentInfo.alias.trim()))
                                        Toast.makeText(context, "Alias copiado", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("quick_pay_copy_alias_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copiar alias", tint = Color(0xFF064E3B))
                                }
                            }
                        }
                    }

                    if (paymentInfo.holderName.isNotBlank()) {
                        Text(
                            text = "Titular: ${paymentInfo.holderName.trim()}",
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (paymentInfo.bankName.isNotBlank()) {
                        Text(
                            text = paymentInfo.bankName.trim(),
                            color = Color(0xFF475569),
                            fontSize = 13.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (paymentInfo.cbuCvu.isNotBlank()) {
                        Text(
                            text = "CBU/CVU: ${paymentInfo.cbuCvu.trim()}",
                            color = Color(0xFF475569),
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (!paymentInfo.hasAnyPaymentData()) {
                        Text(
                            text = stringResource(R.string.quick_pay_missing_data_hint),
                            color = Color(0xFFB45309),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onMarkPaid != null) {
                        Button(
                            onClick = onMarkPaid,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF064E3B)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("quick_pay_mark_paid_button")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.quick_pay_mark_paid_button),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val url = buildQuickPayWhatsappUrl(
                                rawPhone = clientPhone,
                                info = paymentInfo,
                                storeName = storeName,
                                amount = amount,
                                referenceLabel = referenceLabel
                            )
                            openSafeExternalUrl(context, url)
                        },
                        border = BorderStroke(1.2.dp, WhatsAppGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("quick_pay_share_whatsapp_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.quick_pay_share_whatsapp_button),
                            color = WhatsAppGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Tocá la pantalla para cerrar", color = Color(0xFF64748B), fontSize = 12.5.sp)
                    }
                }
            }
        }
    }
}
