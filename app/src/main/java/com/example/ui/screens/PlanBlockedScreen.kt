package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KazitaSampleData
import com.example.data.model.formatShortDate
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun PlanBlockedScreen(viewModel: KazitaViewModel) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val store by viewModel.activeStore.collectAsState()
    val session by viewModel.sessionUser.collectAsState()
    val superuserWhatsapp by viewModel.superuserWhatsapp.collectAsState()
    val contactPaymentAlias by viewModel.publicContactPaymentAlias.collectAsState()
    val contactPaymentLink by viewModel.publicContactPaymentLink.collectAsState()

    val isPaymentBlocked = store?.isPaymentBlocked() == true
    val isExpired = store?.isExpiredAt() == true
    val isPaymentOrExpiryIssue = isPaymentBlocked || isExpired
    val isArchivedOnly = store?.isArchivedOnly() == true
    val expiryText = store?.expiresAtMs?.takeIf { it > 0L }?.let { formatShortDate(it) }
    val customBlockMessage = store?.blockMessage?.trim().orEmpty()
    val blockedWhatsappUrl = remember(store, session, superuserWhatsapp) {
        viewModel.buildBlockedStoreWhatsappUrl()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = brand.surface),
            border = BorderStroke(1.5.dp, brand.errorRed.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(brand.errorRed.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LockClock,
                        contentDescription = null,
                        tint = brand.errorRed,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = when {
                        isPaymentOrExpiryIssue -> stringResource(R.string.store_payment_blocked_message)
                        isArchivedOnly -> stringResource(R.string.store_deactivated_message)
                        else -> stringResource(R.string.store_deactivated_message)
                    },
                    color = brand.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("plan_blocked_title")
                )

                Text(
                    text = when {
                        isPaymentOrExpiryIssue && customBlockMessage.isNotBlank() -> customBlockMessage
                        isPaymentOrExpiryIssue ->
                            "No podés registrar ventas ni editar el catálogo hasta regularizar el pago con el administrador."
                        else ->
                            "El acceso a esta tienda, su equipo y su catálogo público fue pausado temporalmente sin borrar tus datos."
                    },
                    color = brand.textSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("plan_blocked_description")
                )

                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Tienda: ${store?.name ?: "Kazita"}",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = when {
                                isPaymentBlocked -> "Estado: Bloqueada por falta de pago."
                                isExpired -> "Fecha de vencimiento: ${expiryText ?: "Vencida"}"
                                else -> "Estado: Tienda archivada / desactivada por administración."
                            },
                            color = brand.textSecondary,
                            fontSize = 12.5.sp
                        )
                        Text(
                            text = "Cuenta: ${session?.email.orEmpty()}",
                            color = brand.textMuted,
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = "Soporte administrativo: ${KazitaSampleData.SUPERUSER_EMAIL}",
                            color = brand.primaryContent,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }

                if (isPaymentOrExpiryIssue && (contactPaymentAlias.isNotBlank() || contactPaymentLink.isNotBlank())) {
                    Surface(
                        color = brand.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plan_blocked_payment_info_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (contactPaymentAlias.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.plan_blocked_alias_label, contactPaymentAlias),
                                        color = brand.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("alias", contactPaymentAlias))
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.su_payment_info_copied, contactPaymentAlias),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("plan_blocked_copy_alias_button")
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.plan_blocked_copy_alias), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                            if (contactPaymentLink.startsWith("https://")) {
                                OutlinedButton(
                                    onClick = { openSafeExternalUrl(context, contactPaymentLink) },
                                    border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("plan_blocked_payment_link_button")
                                ) {
                                    Icon(Icons.Default.OpenInNew, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.plan_blocked_payment_link), color = brand.primaryContent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }

                if (blockedWhatsappUrl != null && isPaymentOrExpiryIssue) {
                    Button(
                        onClick = { openSafeExternalUrl(context, blockedWhatsappUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("plan_blocked_whatsapp_button")
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Avisar por WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.refreshAccessStatus() },
                        border = BorderStroke(1.dp, brand.primaryContent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("plan_blocked_retry_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reintentar", color = brand.primaryContent, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = { viewModel.logout() },
                        border = BorderStroke(1.dp, brand.border),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("plan_blocked_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = brand.textPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salir", color = brand.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
