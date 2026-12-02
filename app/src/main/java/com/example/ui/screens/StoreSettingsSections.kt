package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccessSolicitud
import com.example.data.model.AuditLogEntry
import com.example.data.model.KazitaSampleData
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberRole
import com.example.data.model.StoreSummary
import com.example.data.model.formatShortDate
import com.example.ui.theme.LocalKazitaBrand

@Composable
fun ShareKazitaStoreCard(
    store: StoreSummary,
    shareUrl: String,
    onShareClick: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.2.dp, brand.primaryContent.copy(alpha = 0.45f)),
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
                Icon(Icons.Default.Share, contentDescription = null, tint = brand.accent, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Compartir Kazita (Código: ${store.effectiveStoreCode()})",
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    )
                    Text(
                        text = "Quien descargue con este enlace podrá ingresar el código ${store.effectiveStoreCode()} para enviarte su solicitud directamente.",
                        color = brand.textMuted,
                        fontSize = 11.5.sp
                    )
                }
            }
            Surface(
                color = brand.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = shareUrl,
                    color = brand.textSecondary,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Button(
                onClick = onShareClick,
                colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_share_kazita_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compartir Kazita", color = brand.onPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OwnerPublicCatalogCard(
    store: StoreSummary,
    onTogglePublicCatalog: (Boolean) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val publicUrl = "${KazitaSampleData.effectivePublicCatalogBaseUrl()}?tienda=${store.effectiveStoreCode()}"
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, brand.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(Icons.Default.Public, contentDescription = null, tint = brand.accent, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = "Catálogo Público Web",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        )
                        Text(
                            text = if (store.publicCatalogEnabled) {
                                "Activo • Tus vendedores pueden compartir su enlace"
                            } else {
                                "Desactivado • Los enlaces públicos no reciben encargos"
                            },
                            color = brand.textMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }
                Switch(
                    checked = store.publicCatalogEnabled,
                    onCheckedChange = onTogglePublicCatalog,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = brand.accent
                    ),
                    modifier = Modifier.testTag("owner_public_catalog_switch")
                )
            }
            Text(
                text = "Enlace general: $publicUrl",
                color = brand.textSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun StoreSolicitudReviewCard(
    solicitud: AccessSolicitud,
    allowedRoles: List<StoreMemberRole> = listOf(StoreMemberRole.ADMIN, StoreMemberRole.SELLER),
    onApprove: (StoreMemberRole) -> Unit,
    onReject: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var selectedRole by remember(solicitud.id) {
        mutableStateOf(allowedRoles.lastOrNull() ?: StoreMemberRole.SELLER)
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.2.dp, brand.accent.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("store_solicitud_card_${solicitud.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(solicitud.nombre, color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(solicitud.correo, color = brand.textSecondary, fontSize = 12.sp)
            Text(
                text = "Solicitó el ${formatShortDate(solicitud.fechaMs)} • Código: ${solicitud.codigoTienda}",
                color = brand.textMuted,
                fontSize = 11.5.sp
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allowedRoles.forEach { roleOpt ->
                    FilterChip(
                        selected = selectedRole == roleOpt,
                        onClick = { selectedRole = roleOpt },
                        label = { Text(roleOpt.label, fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("reject_store_solicitud_${solicitud.id}")
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = brand.errorRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rechazar", color = brand.errorRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = { onApprove(selectedRole) },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("approve_store_solicitud_seller_${solicitud.id}")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Aceptar (${selectedRole.label})", color = brand.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StoreAuditLogsCollapsibleCard(logs: List<AuditLogEntry>) {
    val brand = LocalKazitaBrand.current
    var expanded by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, brand.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .testTag("store_audit_logs_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = brand.secondaryContent, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = "Registro de Auditoría (${logs.size})",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "Movimientos críticos, códigos y reasignaciones",
                            color = brand.textMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Ocultar auditoría" else "Ver auditoría",
                    tint = brand.secondaryContent
                )
            }
            if (expanded) {
                if (logs.isEmpty()) {
                    Text(
                        text = "Sin eventos registrados todavía.",
                        color = brand.textMuted,
                        fontSize = 12.sp
                    )
                } else {
                    logs.take(15).forEach { entry ->
                        Surface(
                            color = brand.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, brand.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${entry.actionType} • ${formatShortDate(entry.createdAtMs)}",
                                    color = brand.accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = entry.summary,
                                    color = brand.textPrimary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Por: ${entry.actorEmail} (${entry.actorRole})",
                                    color = brand.textMuted,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscreetCounterEyeBottomCard(
    isHidden: Boolean,
    onToggleHidden: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surfaceVariant),
        border = BorderStroke(1.dp, brand.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .testTag("settings_advanced_counter_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Opciones avanzadas de mostrador",
                    color = brand.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer opciones avanzadas" else "Expandir opciones avanzadas",
                    tint = brand.secondaryContent
                )
            }

            if (expanded) {
                Surface(
                    color = brand.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isHidden) "Valores ocultos (••••)" else "Valores visibles",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Oculta ganancias, costos y stock como •••• en toda la app (sin PIN).",
                                color = brand.textMuted,
                                fontSize = 11.5.sp
                            )
                        }
                        IconButton(
                            onClick = onToggleHidden,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("settings_eye_hide_button")
                        ) {
                            Icon(
                                imageVector = if (isHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isHidden) "Mostrar ganancias y stock" else "Ocultar ganancias y stock",
                                tint = if (isHidden) brand.accent else brand.secondaryContent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeamMemberDialog(
    initial: StoreMember?,
    allowedRoles: List<StoreMemberRole>,
    onDismiss: () -> Unit,
    onSave: (String, String, StoreMemberRole, String, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var role by remember {
        mutableStateOf(
            initial?.role?.takeIf { it in allowedRoles } ?: allowedRoles.lastOrNull() ?: StoreMemberRole.SELLER
        )
    }
    var phone by remember { mutableStateOf(initial?.whatsappPhone ?: "") }
    val preservedCode = remember(initial?.id) { initial?.effectiveSellerCode().orEmpty() }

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
                    label = { Text("WhatsApp personal (opcional, con código de país)") },
                    placeholder = { Text("+5491155551234") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (preservedCode.isNotBlank()) {
                        "Código personal asignado: $preservedCode (solo el dueño puede regenerarlo)."
                    } else {
                        "Se generará automáticamente un código personal único al guardar."
                    },
                    color = brand.textMuted,
                    fontSize = 11.5.sp
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allowedRoles.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            ),
                            modifier = Modifier.testTag("member_role_chip_${r.name.lowercase()}")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email, role, phone, preservedCode) },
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
