package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.SolicitudStatus
import com.example.data.model.hasValidWhatsappNumber
import com.example.ui.components.bringIntoViewOnFocus
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.KazitaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun PendingReviewScreen(viewModel: KazitaViewModel) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val session by viewModel.sessionUser.collectAsState()
    val mySolicitud by viewModel.mySolicitud.collectAsState()
    val superuserWhatsapp by viewModel.superuserWhatsapp.collectAsState()
    val isCheckingAccessStatus by viewModel.isCheckingAccessStatus.collectAsState()
    val accessCheckNotice by viewModel.accessCheckNotice.collectAsState()

    val focusManager = LocalFocusManager.current
    val isRejected = session?.isRejectedAccess == true || mySolicitud?.status == SolicitudStatus.RECHAZADA
    val hasSupportWhatsapp = !isRejected && hasValidWhatsappNumber(superuserWhatsapp)
    var storeCodeInput by rememberSaveable(mySolicitud?.codigoTienda) {
        mutableStateOf(mySolicitud?.codigoTienda.orEmpty())
    }

    LaunchedEffect(session?.uid, session?.email, session?.isCloudAuthenticated, isRejected) {
        if (!isRejected && session?.isCloudAuthenticated == true) {
            while (isActive) {
                delay(6_000L)
                viewModel.refreshAccessStatus(silent = true)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = EmeraldDeep,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_kazita),
                        contentDescription = "Kazita",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(if (isRejected) brand.errorRed.copy(alpha = 0.2f) else CoralVibrant.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isRejected) Icons.Default.Block else Icons.Default.HourglassTop,
                            contentDescription = null,
                            tint = if (isRejected) brand.errorRed else CoralVibrant,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = if (isRejected) "Solicitud rechazada" else "Tu solicitud está en revisión",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("pending_review_title")
                    )

                    Text(
                        text = if (isRejected) {
                            mySolicitud?.motivoRechazo?.takeIf { it.isNotBlank() }
                                ?: "Tu solicitud fue rechazada por el administrador de Kazita."
                        } else {
                            "Registramos tu correo ${session?.email.orEmpty()}. Cuando el administrador apruebe tu acceso o un dueño te agregue a su tienda, entrarás automáticamente."
                        },
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )

                    if (!isRejected) {
                        Text(
                            text = stringResource(R.string.pending_auto_check_hint),
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("pending_auto_check_hint")
                        )
                    }
                }
            }

            if (!isRejected && !accessCheckNotice.isNullOrBlank()) {
                Surface(
                    color = brand.surfaceVariant,
                    border = BorderStroke(1.dp, brand.border),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = accessCheckNotice.orEmpty(),
                        color = brand.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .padding(12.dp)
                            .testTag("pending_access_notice_text")
                    )
                }
            }

            if (!isRejected && mySolicitud != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Código de tienda (opcional)",
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Si tienes un código de tienda compartido por un dueño o administrador, ingrésalo aquí. Tu solicitud llegará directo al dueño de esa tienda.",
                            color = brand.textMuted,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = storeCodeInput,
                            onValueChange = { storeCodeInput = it.uppercase().take(40) },
                            label = { Text("Código de tienda (ej: KAZITA)") },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    viewModel.submitSolicitudStoreCode(storeCodeInput)
                                }
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bringIntoViewOnFocus()
                                .testTag("pending_store_code_input")
                        )
                        Button(
                            onClick = { viewModel.submitSolicitudStoreCode(storeCodeInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_solicitud_code_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar código", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            if (!isRejected && mySolicitud == null && session?.isCloudAuthenticated == true) {
                Surface(
                    color = brand.errorRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tu solicitud aún no pudo confirmarse en la nube. Toca 'Verificar estado' para reintentar.",
                        color = brand.errorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (hasSupportWhatsapp) {
                Button(
                    onClick = {
                        viewModel.buildPendingReviewWhatsappUrl()?.let { url ->
                            openSafeExternalUrl(context, url)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("pending_whatsapp_notify_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.pending_review_whatsapp_button),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.refreshAccessStatus(silent = false) },
                    enabled = !isCheckingAccessStatus,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("refresh_access_status_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = brand.onPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCheckingAccessStatus) "Verificando..." else "Verificar estado",
                        color = brand.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                OutlinedButton(
                    onClick = { viewModel.logout() },
                    border = BorderStroke(1.dp, brand.border),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("pending_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = brand.textPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cambiar cuenta", color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}
