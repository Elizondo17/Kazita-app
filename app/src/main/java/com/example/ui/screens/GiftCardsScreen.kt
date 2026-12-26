package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GiftCardRecord
import com.example.data.model.GiftCardStatus
import com.example.data.model.SalePaymentMethod
import com.example.data.model.buildGiftCardWhatsappText
import com.example.data.model.buildGiftCardWhatsappUrl
import com.example.data.model.defaultGiftCardExpiryMs
import com.example.data.model.effectiveGiftCardStatus
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.components.rememberImeSafeListBottomPadding
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel
import com.example.util.GiftCardGenerator
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GiftCardsScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val allCards by viewModel.activeStoreGiftCards.collectAsState()
    val isManager = session?.role?.isStoreManager == true

    BackHandler(onBack = onBack)

    var showCreateDialog by remember { mutableStateOf(false) }
    var statusFilterName by rememberSaveable { mutableStateOf("ALL") }
    var voidTarget by remember { mutableStateOf<GiftCardRecord?>(null) }
    var voidReason by remember { mutableStateOf("") }

    val activeStoreId = store?.id.orEmpty()
    val storeCards = remember(allCards, activeStoreId) {
        allCards.filter { it.storeId == activeStoreId }.sortedByDescending { it.createdAtMs }
    }
    val filteredCards = remember(storeCards, statusFilterName) {
        if (statusFilterName == "ALL") storeCards
        else storeCards.filter { effectiveGiftCardStatus(it).name == statusFilterName }
    }
    val activeOutstanding = remember(storeCards) {
        storeCards
            .filter { effectiveGiftCardStatus(it) == GiftCardStatus.ACTIVE }
            .sumOf { it.balance.coerceAtLeast(0.0) }
    }

    val shareGiftCardImage: (GiftCardRecord) -> Unit = { card ->
        runCatching {
            val file = GiftCardGenerator.generateGiftCardPngFile(
                context = context,
                card = card,
                storeName = store?.name.orEmpty(),
                storeLogoUri = store?.customLogoUri.orEmpty(),
                kazitaBrandHidden = store?.kazitaBrandHidden == true
            )
            GiftCardGenerator.shareFile(
                context = context,
                file = file,
                mimeType = "image/png",
                caption = buildGiftCardWhatsappText(card, store?.name.orEmpty())
            )
        }.onFailure {
            Toast.makeText(context, "No se pudo generar la imagen del vale.", Toast.LENGTH_SHORT).show()
        }
    }

    val shareGiftCardPdf: (GiftCardRecord) -> Unit = { card ->
        runCatching {
            val file = GiftCardGenerator.generateGiftCardPdfFile(
                context = context,
                card = card,
                storeName = store?.name.orEmpty(),
                storeLogoUri = store?.customLogoUri.orEmpty(),
                kazitaBrandHidden = store?.kazitaBrandHidden == true
            )
            GiftCardGenerator.shareFile(
                context = context,
                file = file,
                mimeType = "application/pdf",
                caption = buildGiftCardWhatsappText(card, store?.name.orEmpty())
            )
        }.onFailure {
            Toast.makeText(context, "No se pudo generar el PDF del vale.", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 820.dp)
                .fillMaxWidth()
                .testTag("gift_cards_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = rememberImeSafeListBottomPadding(extraBottom = 24.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = brand.textPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.gift_cards_screen_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = stringResource(R.string.gift_cards_screen_subtitle),
                            color = brand.textMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Saldo en circulación", color = brand.textMuted, fontSize = 11.5.sp)
                            Text(formatCurrency(activeOutstanding), color = brand.primaryContent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Vales emitidos", color = brand.textMuted, fontSize = 11.5.sp)
                            Text("${storeCards.size}", color = brand.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("sell_gift_card_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.gift_cards_sell_button),
                        color = brand.onAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = statusFilterName == "ALL",
                        onClick = { statusFilterName = "ALL" },
                        label = { Text("Todos", fontSize = 12.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    GiftCardStatus.entries.forEach { st ->
                        FilterChip(
                            selected = statusFilterName == st.name,
                            onClick = { statusFilterName = st.name },
                            label = { Text(st.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            if (filteredCards.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = brand.textMuted, modifier = Modifier.size(36.dp))
                            Text(
                                text = stringResource(R.string.gift_cards_empty_title),
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = stringResource(R.string.gift_cards_empty_body),
                                color = brand.textMuted,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            } else {
                items(filteredCards, key = { it.code }) { card ->
                    val status = effectiveGiftCardStatus(card)
                    val badgeColor = when (status) {
                        GiftCardStatus.ACTIVE -> brand.positiveGreen
                        GiftCardStatus.USED -> brand.textMuted
                        GiftCardStatus.EXPIRED -> StockAmber
                        GiftCardStatus.VOIDED -> brand.errorRed
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = brand.surface),
                        border = BorderStroke(1.dp, brand.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gift_card_item_${card.code}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = card.code,
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = buildString {
                                            append("Saldo: ").append(formatCurrency(card.balance))
                                            append(" / ").append(formatCurrency(card.amount))
                                        },
                                        color = brand.textSecondary,
                                        fontSize = 12.5.sp
                                    )
                                }
                                Surface(
                                    color = badgeColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = status.label,
                                        color = badgeColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (card.recipientName.isNotBlank() || card.buyerName.isNotBlank()) {
                                Text(
                                    text = buildString {
                                        if (card.recipientName.isNotBlank()) append("Para: ${card.recipientName}")
                                        if (card.recipientName.isNotBlank() && card.buyerName.isNotBlank()) append(" • ")
                                        if (card.buyerName.isNotBlank()) append("Compró: ${card.buyerName}")
                                    },
                                    color = brand.textMuted,
                                    fontSize = 12.sp
                                )
                            }
                            if (card.expiresAtMs > 0L) {
                                Text(
                                    text = "Vence: ${formatShortDate(card.expiresAtMs)}",
                                    color = brand.textMuted,
                                    fontSize = 11.5.sp
                                )
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { shareGiftCardImage(card) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PNG", fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = { shareGiftCardPdf(card) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDF", fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = {
                                        openSafeExternalUrl(context, buildGiftCardWhatsappUrl(card, store?.name.orEmpty()))
                                    },
                                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.7f)),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", color = WhatsAppGreen, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                                if (isManager && status != GiftCardStatus.VOIDED) {
                                    OutlinedButton(
                                        onClick = {
                                            voidReason = ""
                                            voidTarget = card
                                        },
                                        border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("void_gift_card_${card.code}")
                                    ) {
                                        Icon(Icons.Default.Block, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Anular", color = brand.errorRed, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        SellGiftCardDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { amount, expiryMs, buyer, recipient, method ->
                val created = viewModel.sellGiftCard(amount, expiryMs, buyer, recipient, method)
                if (created != null) {
                    showCreateDialog = false
                    shareGiftCardImage(created)
                }
            }
        )
    }

    val targetToVoid = voidTarget
    if (targetToVoid != null) {
        KazitaFormDialog(
            onDismissRequest = { voidTarget = null },
            title = {
                Text("Anular vale ${targetToVoid.code}", fontWeight = FontWeight.Bold, color = brand.textPrimary, fontSize = 17.sp)
            },
            buttons = {
                TextButton(onClick = { voidTarget = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Cancelar", color = brand.textMuted)
                }
                Button(
                    onClick = {
                        viewModel.voidGiftCard(targetToVoid.code, voidReason)
                        voidTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.errorRed),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Anular vale", color = brand.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
        ) {
            Text(
                text = "El vale dejará de funcionar de inmediato y no se puede reactivar.",
                color = brand.textSecondary,
                fontSize = 13.sp
            )
            OutlinedTextField(
                value = voidReason,
                onValueChange = { voidReason = it.take(160) },
                label = { Text("Motivo (opcional)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewOnFocus()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SellGiftCardDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        amount: Double,
        expiresAtMs: Long,
        buyerName: String,
        recipientName: String,
        paymentMethod: SalePaymentMethod
    ) -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    var amountText by remember { mutableStateOf("") }
    var buyerName by remember { mutableStateOf("") }
    var recipientName by remember { mutableStateOf("") }
    var expiresAtMs by remember { mutableLongStateOf(defaultGiftCardExpiryMs()) }
    var methodName by remember { mutableStateOf(SalePaymentMethod.EFECTIVO.name) }
    val method = runCatching { SalePaymentMethod.valueOf(methodName) }.getOrDefault(SalePaymentMethod.EFECTIVO)
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.gift_cards_sell_dialog_title), fontWeight = FontWeight.Bold, color = brand.textPrimary, fontSize = 18.sp)
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
            Button(
                onClick = { onConfirm(parsedAmount, expiresAtMs, buyerName, recipientName, method) },
                enabled = parsedAmount > 0.01,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_sell_gift_card_button")
            ) {
                Text("Crear y compartir", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text(stringResource(R.string.gift_cards_amount_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("gift_card_amount_input")
        )
        OutlinedTextField(
            value = buyerName,
            onValueChange = { buyerName = it.take(80) },
            label = { Text("Comprador (opcional)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
        OutlinedTextField(
            value = recipientName,
            onValueChange = { recipientName = it.take(80) },
            label = { Text("Destinatario (opcional)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
        )
        OutlinedButton(
            onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = expiresAtMs }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        val picked = Calendar.getInstance().apply {
                            set(year, month, day, 23, 59, 59)
                            set(Calendar.MILLISECOND, 999)
                        }
                        expiresAtMs = picked.timeInMillis
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Vence el ${formatShortDate(expiresAtMs)}")
        }
        Text("¿Cómo lo pagaron?", color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SalePaymentMethod.entries.filter { it != SalePaymentMethod.VALE }.forEach { pm ->
                FilterChip(
                    selected = method == pm,
                    onClick = { methodName = pm.name },
                    label = { Text(pm.label, fontSize = 12.sp) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
        Text(
            text = stringResource(R.string.gift_cards_closing_note),
            color = brand.textMuted,
            fontSize = 11.5.sp
        )
    }
}
