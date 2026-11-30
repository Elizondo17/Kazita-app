package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.StoreSummary
import com.example.ui.components.KazitaTopHeader
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.SteelSlate
import com.example.ui.theme.StockAmber
import com.example.ui.theme.StockGreen
import com.example.ui.theme.StoneBackground
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun SuperuserMasterScreen(viewModel: KazitaViewModel) {
    val stores by viewModel.stores.collectAsState()
    val session by viewModel.sessionUser.collectAsState()
    var showCreateStoreDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = StoneBackground,
        topBar = {
            KazitaTopHeader(
                store = null,
                role = KazitaRole.SUPERUSER,
                isProfitUnlocked = false,
                showEyeToggle = false,
                onLogout = { viewModel.logout() }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = CoralVibrant)
                            Text(
                                text = "Gestión de Plataforma",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Text(
                            text = "Sesión maestra: ${session?.email ?: KazitaSampleData.SUPERUSER_EMAIL}",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.5.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.openSuperuserOwnStore() },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("go_to_own_store_button")
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ir a Mi Tienda Propia", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = { showCreateStoreDialog = true },
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_create_store_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Habilitar Nuevo Dueño / Tienda", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            item {
                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Privacidad Total (Privacy-First): sobre tiendas de terceros solo ves nombre, dueño habilitado, estado y cupos. Costos, precios, stock, ventas y señas están estrictamente bloqueados.",
                            color = TextSecondaryDark,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Tiendas Registradas (${stores.size})",
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            items(stores, key = { it.id }) { store ->
                StoreQuotaCard(
                    store = store,
                    isOwnStore = store.ownerEmail.equals(KazitaSampleData.SUPERUSER_EMAIL, ignoreCase = true),
                    onToggleActive = { viewModel.toggleStoreActiveBySuperuser(store.id) },
                    onAdjustAdmins = { delta -> viewModel.adjustStoreQuotas(store.id, deltaAdmins = delta, deltaSellers = 0) },
                    onAdjustSellers = { delta -> viewModel.adjustStoreQuotas(store.id, deltaAdmins = 0, deltaSellers = delta) },
                    onOpenOwnStore = { viewModel.openSuperuserOwnStore() }
                )
            }
        }
    }

    if (showCreateStoreDialog) {
        CreateStoreDialog(
            onDismiss = { showCreateStoreDialog = false },
            onCreate = { name, ownerName, ownerEmail, maxAdmins, maxSellers ->
                viewModel.createStoreBySuperuser(name, ownerName, ownerEmail, maxAdmins, maxSellers)
                showCreateStoreDialog = false
            }
        )
    }
}

@Composable
private fun StoreQuotaCard(
    store: StoreSummary,
    isOwnStore: Boolean,
    onToggleActive: () -> Unit,
    onAdjustAdmins: (Int) -> Unit,
    onAdjustSellers: (Int) -> Unit,
    onOpenOwnStore: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, if (isOwnStore) EmeraldDeep.copy(alpha = 0.45f) else CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = store.name,
                            color = TextDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (isOwnStore) {
                            Surface(color = EmeraldDeep.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Propia",
                                    color = EmeraldDeep,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Dueño: ${store.ownerName} • ${store.ownerEmail}",
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )
                    Surface(
                        color = if (store.active) StockGreen.copy(alpha = 0.14f) else StockAmber.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(
                            text = if (store.active) "Activa" else "Suspendida",
                            color = if (store.active) StockGreen else StockAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                Switch(
                    checked = store.active,
                    onCheckedChange = { onToggleActive() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldDeep
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuotaStepperBox(
                    title = "Admins",
                    current = store.currentAdminsCount,
                    max = store.maxAdmins,
                    onMinus = { onAdjustAdmins(-1) },
                    onPlus = { onAdjustAdmins(1) },
                    modifier = Modifier.weight(1f)
                )
                QuotaStepperBox(
                    title = "Vendedores",
                    current = store.currentSellersCount,
                    max = store.maxSellers,
                    onMinus = { onAdjustSellers(-1) },
                    onPlus = { onAdjustSellers(1) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (isOwnStore) {
                Button(
                    onClick = onOpenOwnStore,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Administrar Mi Tienda", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = SteelSlate, modifier = Modifier.size(15.dp))
                    Text(
                        text = "Catálogo, costos, stock y ventas bloqueados por privacidad.",
                        color = TextMutedLight,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QuotaStepperBox(
    title: String,
    current: Int,
    max: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$current/$max $title",
                color = TextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onMinus,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Restar cupo $title", tint = SteelSlate)
                }
                IconButton(
                    onClick = onPlus,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Sumar cupo $title", tint = CoralVibrant)
                }
            }
        }
    }
}

@Composable
private fun CreateStoreDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int, Int) -> Unit
) {
    var storeName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var ownerEmail by remember { mutableStateOf("") }
    var maxAdmins by remember { mutableIntStateOf(2) }
    var maxSellers by remember { mutableIntStateOf(5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("Habilitar Nuevo Dueño / Tienda", fontWeight = FontWeight.Bold, color = TextDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Nombre de la tienda") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Nombre del dueño") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ownerEmail,
                    onValueChange = { ownerEmail = it },
                    label = { Text("Correo Google del dueño") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuotaStepperBox(
                        title = "Máx Admins",
                        current = maxAdmins,
                        max = maxAdmins,
                        onMinus = { if (maxAdmins > 1) maxAdmins-- },
                        onPlus = { if (maxAdmins < 50) maxAdmins++ },
                        modifier = Modifier.weight(1f)
                    )
                    QuotaStepperBox(
                        title = "Máx Vendedores",
                        current = maxSellers,
                        max = maxSellers,
                        onMinus = { if (maxSellers > 1) maxSellers-- },
                        onPlus = { if (maxSellers < 100) maxSellers++ },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(storeName, ownerName, ownerEmail, maxAdmins, maxSellers) },
                enabled = storeName.trim().length >= 2 && ownerEmail.contains("@"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Habilitar Tienda", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = TextMutedLight)
            }
        }
    )
}
