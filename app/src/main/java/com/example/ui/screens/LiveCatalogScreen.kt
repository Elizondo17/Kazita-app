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
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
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
import com.example.data.model.StoreMember
import com.example.data.model.formatCurrency
import com.example.ui.components.StockBadgeChip
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.openWhatsAppChat
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.SteelSlate
import com.example.ui.theme.StoneBackground
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun LiveCatalogScreen(viewModel: KazitaViewModel) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val store by viewModel.activeStore.collectAsState()
    val products by viewModel.activeStoreProducts.collectAsState()
    val members by viewModel.activeStoreMembers.collectAsState()
    val activeSeller by viewModel.activeSellerMember.collectAsState()

    var selectedSeller by remember(activeSeller, members) {
        mutableStateOf(activeSeller ?: members.firstOrNull())
    }
    var buyerName by remember { mutableStateOf("") }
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
            .background(StoneBackground)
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
                            if (store != null) {
                                StoreLogoAvatar(
                                    logoPresetId = store!!.logoPresetId,
                                    customLogoUri = store!!.customLogoUri,
                                    primaryColor = brand.primary,
                                    accentColor = brand.accent,
                                    size = 42.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Catálogo en Vivo • ${store?.name ?: "Kazita"}",
                                    color = brand.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Cada pedido llega directo al WhatsApp del vendedor asignado",
                                    color = brand.onPrimary.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        if (selectedSeller != null) {
                            val linkPreview = "https://kazita.app/c/${selectedSeller!!.catalogCode.lowercase()}"
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "WhatsApp de ${selectedSeller!!.name}: ${selectedSeller!!.whatsappPhone}",
                                            color = brand.onPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = linkPreview,
                                            color = brand.onPrimary.copy(alpha = 0.85f),
                                            fontSize = 11.sp
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val shareMsg = "¡Hola! Mira nuestro catálogo con stock en vivo de *${store?.name ?: "Kazita"}*.\n" +
                                                "Escríbeme directo aquí para pedir o encargar: $linkPreview"
                                            openWhatsAppChat(context, "", shareMsg)
                                        },
                                        border = BorderStroke(1.dp, brand.onPrimary.copy(alpha = 0.8f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("share_catalog_whatsapp_button")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Compartir", color = brand.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (members.size > 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Simular enlace de vendedor:",
                            color = TextDark,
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
                                    onClick = { selectedSeller = m },
                                    label = { Text("${m.name} (${m.catalogCode})", fontSize = 11.5.sp) },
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
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, if (qty > 0) brand.accent else CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = prod.name,
                                color = TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = formatCurrency(prod.salePrice),
                                color = brand.accent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            StockBadgeChip(stock = prod.stock, minStock = prod.minStock)
                        }

                        if (prod.isOutOfStock) {
                            Button(
                                onClick = { preOrderProduct = prod },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("catalog_preorder_button_${prod.id}")
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pedir por Encargo", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                    Icon(Icons.Default.Remove, contentDescription = "Quitar", tint = SteelSlate)
                                }
                                Text(
                                    text = qty.toString(),
                                    color = TextDark,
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
                color = CardWhite,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = buyerName,
                        onValueChange = { buyerName = it },
                        label = { Text("Tu nombre (opcional para el pedido)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val msg = viewModel.buildCatalogWhatsappOrderMessage(cartLines, selectedSeller!!, buyerName)
                            openWhatsAppChat(context, selectedSeller!!.whatsappPhone, msg)
                        },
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
                            text = "Enviar Pedido a ${selectedSeller!!.name} (${formatCurrency(cartTotal)})",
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
                    val msg = "Hola ${sellerForPo.name}! Solicito encargo en *${store?.name ?: "Kazita"}*:\n" +
                        "• ${created.quantity}x ${created.productName} (${formatCurrency(created.totalOrderAmount)})\n" +
                        "• Cliente: ${created.customerName} (${created.customerPhone})\n" +
                        "• Seña propuesta: ${formatCurrency(created.depositAmount)}\n" +
                        "• Estado: ${created.status.label}"
                    openWhatsAppChat(context, sellerForPo.whatsappPhone, msg)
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
    var customerPhone by remember { mutableStateOf("+54911") }
    var depositText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Column {
                Text("Pedir por Encargo", fontWeight = FontWeight.Bold, color = TextDark)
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
                Text(
                    text = "Se registrará en Encargos y enviará consulta al WhatsApp de ${seller.name}.",
                    color = TextSecondaryDark,
                    fontSize = 12.sp
                )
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
                        modifier = Modifier.weight(0.4f)
                    )
                    OutlinedTextField(
                        value = depositText,
                        onValueChange = { depositText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Seña ($ opcional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.6f)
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
                    onConfirm(
                        qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                        customerName,
                        customerPhone,
                        depositText.toDoubleOrNull() ?: 0.0,
                        notes
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Registrar y Enviar WA", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = TextMutedLight)
            }
        }
    )
}
