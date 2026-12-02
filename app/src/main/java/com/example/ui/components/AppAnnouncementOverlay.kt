package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AppUpdateGateState
import com.example.data.model.KazitaSampleData
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalKazitaBrand

@Composable
fun MandatoryUpdateBlockingScreen(
    announcement: AppAnnouncementConfig
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = brand.surface),
            border = BorderStroke(1.5.dp, CoralVibrant),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .testTag("mandatory_update_screen")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(CoralVibrant.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = CoralVibrant,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = "Debes actualizar",
                    color = brand.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("mandatory_update_title")
                )

                Text(
                    text = announcement.message.ifBlank {
                        "Hay una nueva versión obligatoria de Kazita disponible. Descárgala para continuar."
                    },
                    color = brand.textSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = brand.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Tu versión instalada: v${BuildConfig.VERSION_NAME} (Comp. ${BuildConfig.VERSION_CODE})",
                            color = brand.textMuted,
                            fontSize = 12.sp
                        )
                        if (announcement.minimumVersionName.isNotBlank() || announcement.minimumVersionCode > 0) {
                            Text(
                                text = "Versión mínima requerida: v${announcement.minimumVersionName.ifBlank { "-" }} (Comp. ${announcement.minimumVersionCode})",
                                color = CoralVibrant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        openDownloadUrl(
                            context = context,
                            rawUrl = announcement.downloadUrl.ifBlank { KazitaSampleData.effectiveHostingBaseUrl() }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("mandatory_update_download_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Descargar actualización", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun AnnouncementGateDialogOverlay(
    gateState: AppUpdateGateState,
    onDismiss: (AppAnnouncementConfig) -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current

    when (gateState) {
        is AppUpdateGateState.RecommendedPrompt -> {
            val ann = gateState.announcement
            AlertDialog(
                onDismissRequest = { onDismiss(ann) },
                containerColor = brand.surface,
                icon = {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = CoralVibrant)
                },
                title = {
                    Text(
                        text = ann.title.ifBlank { "Actualización recomendada" },
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(ann.message, color = brand.textSecondary, fontSize = 13.5.sp)
                        if (ann.recommendedVersionName.isNotBlank()) {
                            Text(
                                text = "Versión recomendada: v${ann.recommendedVersionName}",
                                color = CoralVibrant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            openDownloadUrl(context, ann.downloadUrl.ifBlank { KazitaSampleData.effectiveHostingBaseUrl() })
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("recommended_update_download_button")
                    ) {
                        Text("Actualizar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { onDismiss(ann) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("recommended_update_later_button")
                    ) {
                        Text("Más tarde", color = brand.textMuted, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
        is AppUpdateGateState.InformativeBanner -> {
            val ann = gateState.announcement
            AlertDialog(
                onDismissRequest = { onDismiss(ann) },
                containerColor = brand.surface,
                icon = {
                    Icon(Icons.Default.Campaign, contentDescription = null, tint = EmeraldDeep)
                },
                title = {
                    Text(
                        text = ann.title.ifBlank { "Aviso de Kazita" },
                        color = brand.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(ann.message, color = brand.textSecondary, fontSize = 13.5.sp)
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (ann.downloadUrl.isNotBlank()) {
                            TextButton(
                                onClick = { openDownloadUrl(context, ann.downloadUrl) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Ver enlace", color = CoralVibrant, fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = { onDismiss(ann) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("informative_notice_close_button")
                        ) {
                            Text("Cerrar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
        else -> Unit
    }
}

fun openDownloadUrl(context: Context, rawUrl: String) {
    val clean = rawUrl.trim()
    if (clean.isBlank()) {
        Toast.makeText(context, "No hay enlace de descarga configurado.", Toast.LENGTH_SHORT).show()
        return
    }
    val safeUrl = if (clean.startsWith("http://") || clean.startsWith("https://")) clean else "https://$clean"
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
    }.onFailure {
        Toast.makeText(context, "No se pudo abrir el enlace de descarga.", Toast.LENGTH_SHORT).show()
    }
}
