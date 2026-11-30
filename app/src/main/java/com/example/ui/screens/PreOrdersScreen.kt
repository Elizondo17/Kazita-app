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
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.data.model.KazitaPreOrder
import com.example.data.model.PreOrderStatus
import com.example.data.model.formatCurrency
import com.example.ui.components.openWhatsAppChat
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.SteelSlate
import com.example.ui.theme.StockGreen
import com.example.ui.theme.StoneBackground
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun PreOrdersScreen(viewModel: KazitaViewModel) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val store by viewModel.activeStore.collectAsState()
    val preOrders by viewModel.activeStorePreOrders.collectAsState()
    val sales by viewModel.activeStoreSales.collectAsState()

    var selectedStatus by remember { mutableStateOf<PreOrderStatus?>(null) }
    var depositDialogPreOrder by remember { mutableStateOf<KazitaPreOrder?>(null) }

    val depositsHeld = preOrders
        .filter { it.status != PreOrderStatus.ENTREGADO }
        .sumOf { it.depositAmount }
    val deliveredSalesTotal = sales.sumOf { it.totalAmount }

    val filtered = remember(preOrders, selectedStatus) {
        if (selectedStatus == null) preOrders else preOrders.filter { it.status == selectedStatus }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StoneBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Explicit separation of Señas en Caja vs Ventas Entregadas
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.BookmarkAdded, contentDescription = null, tint = SteelSlate, modifier = Modifier.size(16.dp))
                            Text("Señas en Caja", color = TextSecondaryDark, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text(
                            text = formatCurrency(depositsHeld),
                            color = SteelSlate,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        )
                        Text("Adelantos pendientes", color = TextMutedLight, fontSize = 10.5.sp)
                    }
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.accent, modifier = Modifier.size(16.dp))
                            Text("Ventas Entregadas", color = TextSecondaryDark, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text(
                            text = formatCurrency(deliveredSalesTotal),
                            color = brand.accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        )
                        Text("Ganancia acreditada", color = TextMutedLight, fontSize = 10.5.sp)
                    }
                }
            }
        }

        // Status filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedStatus == null,
                    onClick = { selectedStatus = null },
                    label = { Text("Todos (${preOrders.size})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    )
                )
                PreOrderStatus.entries.forEach { st ->
                    val count = preOrders.count { it.status == st }
                    FilterChip(
                        selected = selectedStatus == st,
                        onClick = { selectedStatus = st },
                        label = { Text("${st.label.substringBefore(" /")} ($count)", fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(st.badgeColorHex),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { po ->
            val statusColor = Color(po.status.badgeColorHex)
            val isReadyAlert = po.status == PreOrderStatus.STOCK_DISPONIBLE_AVISAR
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(
                    width = if (isReadyAlert) 2.dp else 1.dp,
                    color = if (isReadyAlert) brand.accent else CardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("preorder_card_${po.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "${po.quantity}x ${po.productName}",
                                color = TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = "Cliente: ${po.customerName} (${po.customerPhone})",
                                color = TextSecondaryDark,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = "Vendedor: ${po.sellerName}",
                                color = TextMutedLight,
                                fontSize = 11.5.sp
                            )
                        }
                        Surface(
                            color = statusColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = po.status.label,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Total", color = TextMutedLight, fontSize = 10.5.sp)
                                Text(formatCurrency(po.totalOrderAmount), color = TextDark, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            }
                        }
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Seña", color = TextMutedLight, fontSize = 10.5.sp)
                                Text(formatCurrency(po.depositAmount), color = StockGreen, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            }
                        }
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Resta", color = TextMutedLight, fontSize = 10.5.sp)
                                Text(formatCurrency(po.remainingBalance), color = brand.accent, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            }
                        }
                    }

                    if (po.notes.isNotBlank()) {
                        Text(
                            text = "Nota: ${po.notes}",
                            color = TextMutedLight,
                            fontSize = 11.5.sp
                        )
                    }

                    if (po.status != PreOrderStatus.ENTREGADO) {
                        if (isReadyAlert) {
                            Button(
                                onClick = {
                                    val msg = "¡Hola ${po.customerName}! Ya ingresó stock de *${po.productName}* en *${store?.name ?: "Kazita"}*.\n" +
                                        "Tu encargo (${po.quantity} u.) ya tiene tu seña de ${formatCurrency(po.depositAmount)} aplicada; " +
                                        "resta ${formatCurrency(po.remainingBalance)}. ¿Pasas a retirarlo o coordinamos envío?"
                                    openWhatsAppChat(context, po.customerPhone, msg)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("notify_restock_whatsapp_${po.id}")
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Avisar por WhatsApp al Cliente", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { depositDialogPreOrder = po },
                                border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("update_deposit_${po.id}")
                            ) {
                                Icon(Icons.Default.Payments, contentDescription = null, tint = brand.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Registrar Seña", color = brand.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Button(
                                onClick = { viewModel.completePreOrderDelivery(po.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("deliver_preorder_${po.id}")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Entregar", color = brand.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        if (!isReadyAlert) {
                            TextButton(
                                onClick = {
                                    val msg = "Hola ${po.customerName}! Sobre tu encargo de ${po.quantity}x *${po.productName}* en *${store?.name ?: "Kazita"}*: " +
                                        "estado actual '${po.status.label}'."
                                    openWhatsAppChat(context, po.customerPhone, msg)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Escribir al cliente por WhatsApp", color = WhatsAppGreen, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    val editingDeposit = depositDialogPreOrder
    if (editingDeposit != null) {
        DepositUpdateDialog(
            preOrder = editingDeposit,
            onDismiss = { depositDialogPreOrder = null },
            onSave = { amount, status ->
                viewModel.updatePreOrderDepositAndStatus(editingDeposit.id, amount, status)
                depositDialogPreOrder = null
            }
        )
    }
}

@Composable
private fun DepositUpdateDialog(
    preOrder: KazitaPreOrder,
    onDismiss: () -> Unit,
    onSave: (Double, PreOrderStatus) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var amountText by remember { mutableStateOf(preOrder.depositAmount.toInt().toString()) }
    var selectedStatus by remember {
        mutableStateOf(
            if (preOrder.status == PreOrderStatus.PENDIENTE_SENA) PreOrderStatus.SENADO_EN_CONSULTA
            else preOrder.status
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("Registrar Seña ($)", fontWeight = FontWeight.Bold, color = TextDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${preOrder.customerName} • Total pedido ${formatCurrency(preOrder.totalOrderAmount)}",
                    color = TextSecondaryDark,
                    fontSize = 12.5.sp
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Monto de seña ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Estado del encargo:", color = TextDark, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        PreOrderStatus.PENDIENTE_SENA,
                        PreOrderStatus.SENADO_EN_CONSULTA,
                        PreOrderStatus.STOCK_DISPONIBLE_AVISAR
                    ).forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label, fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(st.badgeColorHex),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(amountText.toDoubleOrNull() ?: preOrder.depositAmount, selectedStatus)
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar Seña", color = brand.onAccent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = TextMutedLight)
            }
        }
    )
}
