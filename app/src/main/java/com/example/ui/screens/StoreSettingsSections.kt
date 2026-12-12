package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.AccessSolicitud
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberRole
import com.example.data.model.StoreSummary
import com.example.data.model.formatShortDate
import com.example.data.model.normalizeGoogleEmail
import com.example.data.model.sanitizeMemberDisplayName
import com.example.ui.components.KazitaFormDialog
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.theme.LocalKazitaBrand

@Composable
fun SettingsSectionLabel(title: String) {
    val brand = LocalKazitaBrand.current
    Text(
        text = title.uppercase(),
        color = brand.textMuted,
        fontWeight = FontWeight.Bold,
        fontSize = 11.5.sp,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
    )
}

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreSolicitudReviewCard(
    solicitud: AccessSolicitud,
    allowedRoles: List<StoreMemberRole> = listOf(StoreMemberRole.ADMIN, StoreMemberRole.SELLER),
    onApprove: (StoreMemberRole) -> Unit,
    onReject: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var selectedRole by rememberSaveable(solicitud.id) {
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
            Text(sanitizeMemberDisplayName(solicitud.nombre, solicitud.correo), color = brand.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(solicitud.correo, color = brand.textSecondary, fontSize = 12.sp)
            Text(
                text = "Solicitó el ${formatShortDate(solicitud.fechaMs)} • Código: ${solicitud.codigoTienda}",
                color = brand.textMuted,
                fontSize = 11.5.sp
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                allowedRoles.forEach { roleOpt ->
                    FilterChip(
                        selected = selectedRole == roleOpt,
                        onClick = { selectedRole = roleOpt },
                        label = { Text(roleOpt.label, fontSize = 11.5.sp, maxLines = 1, softWrap = false) },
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
                    Text("Rechazar", color = brand.errorRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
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
                    Text("Aceptar (${selectedRole.label})", color = brand.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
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
                                text = if (isHidden) "Métricas privadas ocultas" else "Métricas privadas visibles",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Oculta ganancia del vendedor, costo base y valor del stock sin mostrar etiquetas ni puntos (sin PIN).",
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
                                contentDescription = if (isHidden) "Mostrar métricas privadas" else "Ocultar métricas privadas",
                                tint = if (isHidden) brand.accent else brand.secondaryContent
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeamMemberDialog(
    initial: StoreMember?,
    allowedRoles: List<StoreMemberRole>,
    defaultRole: StoreMemberRole? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, StoreMemberRole, String, String) -> Unit
) {
    val brand = LocalKazitaBrand.current
    val focusManager = LocalFocusManager.current
    var name by rememberSaveable(initial?.id) {
        mutableStateOf(
            if (initial != null) sanitizeMemberDisplayName(initial.name, initial.email) else ""
        )
    }
    var email by rememberSaveable(initial?.id) { mutableStateOf(initial?.email ?: "") }
    var role by rememberSaveable(initial?.id, defaultRole) {
        mutableStateOf(
            initial?.role?.takeIf { it in allowedRoles }
                ?: defaultRole?.takeIf { it in allowedRoles }
                ?: allowedRoles.lastOrNull()
                ?: StoreMemberRole.SELLER
        )
    }
    var phone by rememberSaveable(initial?.id) { mutableStateOf(initial?.whatsappPhone ?: "") }
    val preservedCode = remember(initial?.id) { initial?.effectiveSellerCode().orEmpty() }

    KazitaFormDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    initial != null -> "Editar Integrante"
                    defaultRole == StoreMemberRole.OWNER -> "Nuevo Dueño"
                    else -> "Nuevo Integrante"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = brand.textPrimary
            )
        },
        buttons = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar", color = brand.textMuted, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = { onSave(name.trim(), normalizeGoogleEmail(email), role, phone, preservedCode) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_member_dialog_button")
            ) {
                Text("Guardar", color = brand.onAccent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre completo") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("member_name_input")
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo Google") },
            placeholder = { Text(stringResource(R.string.team_member_email_example)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewOnFocus()
                .testTag("member_email_input")
        )
        Text(
            text = stringResource(R.string.team_member_email_google_notice),
            color = brand.primaryContent,
            fontSize = 11.5.sp,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .testTag("member_email_google_hint")
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("WhatsApp personal (opcional, con código de país)") },
            placeholder = { Text("+5491155551234") },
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
                .testTag("member_phone_input")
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
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            allowedRoles.forEach { r ->
                FilterChip(
                    selected = role == r,
                    onClick = { role = r },
                    label = { Text(r.label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    ),
                    modifier = Modifier.testTag("member_role_chip_${r.name.lowercase()}")
                )
            }
        }
    }
}
