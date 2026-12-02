package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.PublicOff
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartLineItem
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaRole
import com.example.data.model.StoreMember
import com.example.data.model.formatCurrency
import com.example.data.model.hasValidWhatsappNumber
import com.example.ui.components.ProductColorChipsRow
import com.example.ui.components.ProductThumbnailBox
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.openWhatsAppChat
import com.example.ui.components.sharePlainText
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.StockAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun LiveCatalogScreen(
    viewModel: KazitaViewModel,
    onOpenSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()
    val isBlocked by viewModel.isActiveStoreBlocked.collectAsState()
    val isSensitiveHidden by viewModel.isSensitiveValuesHidden.collectAsState()

    val currentStore = store
    if (isBlocked || currentStore == null) return

    val isSellerRole = session?.role == KazitaRole.SELLER
    var chosenSeller by remember(activeSeller, members, isSellerRole) {
        mutableStateOf(activeSeller ?: members.firstOrNull())
    }
    val selectedSeller = if (isSellerRole) activeSeller else chosenSeller
    val sellerHasWhatsapp = selectedSeller != null && hasValidWhatsappNumber(selectedSeller.whatsappPhone)

    var buyerName by remember { mutableStateOf("") }
    var buyerNotes by remember { mutableStateOf("") }
    val cartQty = remember { mutableStateMapOf<String, Int>() }
    var preOrderProduct by remember { mutableStateOf<KazitaProduct?>(null) }

    val cartLines = remember(products, cartQty.toMap()) {
        cartQty.entries.mapNotNull { (id, q) ->
            val p = products.firstOrNull { it.id == id }
            if (p != null && q > 0 && p.stock > 0) CartLineItem(p, q.coerceAtMost(p.stock)) else null
        }
    }
    val cartTotal = cartLines.sumOf { it.subtotal }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StoreLogoAvatar(
                                logoPresetId = currentStore.logoPresetId,
                                customLogoUri = currentStore.customLogoUri,
                                primaryColor = brand.primary,
                                accentColor = brand.accent,
                                size = 42.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Catálogo en Vivo • ${currentStore.name}",
                                    color = brand.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Los pedidos y encargos (con previa seña) llegan exclusivamente a tu WhatsApp.",
                                    color = brand.onPrimary.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        if (!currentStore.publicCatalogEnabled) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("public_catalog_disabled_banner")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.PublicOff, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "El catálogo público web está desactivado por el dueño. Actívalo en Ajustes para compartir enlaces.",
                                            color = brand.onPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (session?.role?.canManageOwnersAndAdmins == true) {
                                        OutlinedButton(
                                            onClick = onOpenSettings,
                                            border = BorderStroke(1.dp, brand.onPrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Activar en Ajustes", color = brand.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedSeller != null) {
                            val publicCatalogUrl = viewModel.buildPublicCatalogUrl(currentStore, selectedSeller)
                            if (sellerHasWhatsapp) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Te atiende: ${selectedSeller.name} • Código: ${selectedSeller.effectiveSellerCode()}",
                                            color = brand.onPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                        Text(
                                            text = publicCatalogUrl,
                                            color = brand.onPrimary.copy(alpha = 0.85f),
                                            fontSize = 11.sp
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    val shareMsg = viewModel.buildCatalogShareWhatsappMessage(selectedSeller, products)
                                                    if (shareMsg.isNotBlank()) {
                                                        sharePlainText(context, shareMsg, "Compartir mi catálogo")
                                                    }
                                                },
                                                enabled = currentStore.publicCatalogEnabled,
                                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("share_catalog_native_button")
                                            ) {
                                                Icon(Icons.Default.Share, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Compartir mi catálogo", color = brand.onAccent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    val shareMsg = viewModel.buildCatalogShareWhatsappMessage(selectedSeller, products)
                                                    if (shareMsg.isNotBlank()) {
                                                        openWhatsAppChat(context, "", shareMsg)
                                                    }
                                                },
                                                enabled = currentStore.publicCatalogEnabled,
                                                border = BorderStroke(1.dp, brand.onPrimary.copy(alpha = 0.85f)),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("share_catalog_whatsapp_button")
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("WhatsApp", color = brand.onPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    color = brand.errorRed.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, brand.onPrimary.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("missing_seller_whatsapp_banner")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = "Falta configurar el WhatsApp personal de ${selectedSeller.name} para compartir el catálogo y recibir pedidos.",
                                                color = brand.onPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = onOpenSettings,
                                            border = BorderStroke(1.dp, brand.onPrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("configure_seller_whatsapp_button")
                                        ) {
                                            Icon(Icons.Default.Settings, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Configurar Mi WhatsApp en Ajustes", color = brand.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isSellerRole && members.size > 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Catálogo asignado al vendedor:",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            members.forEach { m ->
                                val isSel = m.id == selectedSeller?.id
                                FilterChip(
                                    selected = isSel,
                                    onClick = { chosenSeller = m },
                                    label = { Text("${m.name} (${m.effectiveSellerCode()})", fontSize = 11.5.sp) },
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

            items(products, key = { it.id }) { prod ->
                val qty = cartQty[prod.id] ?: 0
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, if (qty > 0) brand.accent else brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductThumbnailBox(
                            photoUrl = prod.photoUrl,
                            productName = prod.name,
                            category = prod.category,
                            size = 56.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = prod.name,
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = formatCurrency(prod.salePrice),
                                color = brand.accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            StockBadgeChip(
                                stock = prod.stock,
                                minStock = prod.minStock,
                                hideNumbers = isSensitiveHidden
                            )
                            if (prod.detectedColors.isNotEmpty()) {
                                ProductColorChipsRow(colors = prod.detectedColors)
                            }
                        }

                        if (prod.isOutOfStock) {
                            if (prod.allowPreOrderWithoutStock) {
                                Button(
                                    onClick = { preOrderProduct = prod },
                                    enabled = sellerHasWhatsapp,
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("catalog_preorder_button_${prod.id}")
                                ) {
                                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Encargar (c/ seña)", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                }
                            } else {
                                Surface(
                                    color = brand.errorRed.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("catalog_outofstock_disabled_${prod.id}")
                                ) {
                                    Text(
                                        text = "Sin encargo",
                                        color = brand.errorRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (qty > 0) {
                                            if (qty == 1) cartQty.remove(prod.id) else cartQty[prod.id] = qty - 1
                                        }
                                    },
                                    enabled = qty > 0,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Quitar", tint = brand.secondaryContent)
                                }
                                Text(
                                    text = qty.toString(),
                                    color = brand.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                IconButton(
                                    onClick = { if (qty < prod.stock) cartQty[prod.id] = qty + 1 },
                                    enabled = qty < prod.stock,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("catalog_add_${prod.id}")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Agregar", tint = brand.accent)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (cartLines.isNotEmpty() && selectedSeller != null) {
            Surface(
                color = brand.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Resumen del pedido (${cartLines.sumOf { it.quantity }} u. • ${formatCurrency(cartTotal)})",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = buyerName,
                        onValueChange = { buyerName = it },
                        label = { Text("Tu nombre (para el pedido)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_buyer_name_input")
                    )
                    OutlinedTextField(
                        value = buyerNotes,
                        onValueChange = { buyerNotes = it },
                        label = { Text("Notas de entrega o pago (opcional)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_buyer_notes_input")
                    )
                    Button(
                        onClick = {
                            val msg = viewModel.buildCatalogWhatsappOrderMessage(
                                cartLines = cartLines,
                                seller = selectedSeller,
                                customerName = buyerName,
                                customerNotes = buyerNotes
                            )
                            if (msg.isNotBlank()) {
                                openWhatsAppChat(context, selectedSeller.whatsappPhone, msg)
                            }
                        },
                        enabled = sellerHasWhatsapp,
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("send_catalog_order_whatsapp_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (sellerHasWhatsapp) {
                                "Enviar Pedido a ${selectedSeller.name} (${formatCurrency(cartTotal)})"
                            } else {
                                "Configura tu WhatsApp para enviar"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }

    val targetPoProd = preOrderProduct
    val sellerForPo = selectedSeller
    if (targetPoProd != null && sellerForPo != null) {
        PreOrderRequestDialog(
            product = targetPoProd,
            seller = sellerForPo,
            onDismiss = { preOrderProduct = null },
            onConfirm = { qty, customerName, customerPhone, deposit, notes ->
                val created = viewModel.createPreOrderFromOutOfStock(
                    product = targetPoProd,
                    quantity = qty,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    depositAmount = deposit,
                    seller = sellerForPo,
                    notes = notes
                )
                if (created != null) {
                    preOrderProduct = null
                    val msg = viewModel.buildPreOrderWhatsappMessage(created, sellerForPo)
                    if (msg.isNotBlank()) {
                        openWhatsAppChat(context, sellerForPo.whatsappPhone, msg)
                    }
                }
            }
        )
    }
}

@Composable
private fun PreOrderRequestDialog(
    product: KazitaProduct,
    seller: StoreMember,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, Double, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var qtyText by remember { mutableStateOf("1") }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    val defaultDeposit = remember(product.salePrice) {
        (product.salePrice * 0.3).toInt().coerceAtLeast(1).toString()
    }
    var depositText by remember { mutableStateOf(defaultDeposit) }
    var notes by remember { mutableStateOf("") }

    val qty = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val totalEstimated = product.salePrice * qty
    val depositVal = depositText.toDoubleOrNull() ?: 0.0
    val isFormValid = customerName.trim().length >= 2 &&
        hasValidWhatsappNumber(customerPhone) &&
        depositVal > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = brand.surface,
        title = {
            Column {
                Text("Pedir por Encargo", fontWeight = FontWeight.Bold, color = brand.textPrimary)
                Text(
                    text = "${product.name} • ${formatCurrency(product.salePrice)} c/u",
                    color = brand.accent,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = StockAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preorder_deposit_required_notice")
                ) {
                    Text(
                        text = "⚠️ Todo encargo requiere previa seña para confirmarse. El aviso llega al WhatsApp de ${seller.name}.",
                        color = brand.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Nombre del cliente") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("WhatsApp del cliente") },
                    placeholder = { Text("+5491155551234") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Cant.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.38f)
                    )
                    OutlinedTextField(
                        value = depositText,
                        onValueChange = { depositText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Seña obligatoria ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.62f)
                            .testTag("preorder_deposit_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = false,
                        onClick = { depositText = (totalEstimated * 0.3).toInt().coerceAtLeast(1).toString() },
                        label = { Text("30% (${formatCurrency(totalEstimated * 0.3)})", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = false,
                        onClick = { depositText = (totalEstimated * 0.5).toInt().coerceAtLeast(1).toString() },
                        label = { Text("50% (${formatCurrency(totalEstimated * 0.5)})", fontSize = 11.sp) }
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas (color, talle, plazo)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(qty, customerName, customerPhone, depositVal, notes)
                },
                enabled = isFormValid,
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_preorder_whatsapp_button")
            ) {
                Text("Registrar y Enviar WA", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted)
            }
        }
    )
}
