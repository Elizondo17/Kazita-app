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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KazitaSampleData
import com.example.data.model.formatShortDate
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun PlanBlockedScreen(viewModel: KazitaViewModel) {
    val brand = LocalKazitaBrand.current
    val store by viewModel.activeStore.collectAsState()
    val session by viewModel.sessionUser.collectAsState()

    val isSuspended = store?.active == false
    val expiryText = store?.expiresAtMs?.takeIf { it > 0L }?.let { formatShortDate(it) }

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
                    text = if (isSuspended) {
                        stringResource(R.string.store_deactivated_message)
                    } else {
                        "Tu plan venció, contacta al soporte"
                    },
                    color = brand.textPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("plan_blocked_title")
                )

                Text(
                    text = if (isSuspended) {
                        "El acceso a esta tienda, su equipo y su catálogo público fue pausado temporalmente sin borrar tus datos."
                    } else {
                        "El acceso a la aplicación, al catálogo público y a todas las funciones de la tienda está completamente bloqueado hasta regularizar o reactivar el plan."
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
                            text = if (isSuspended) {
                                "Estado: Tienda archivada / desactivada por administración."
                            } else {
                                "Fecha de vencimiento: ${expiryText ?: "Vencida"}"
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
                        Text("Reintentar", color = brand.primaryContent, fontWeight = FontWeight.Bold)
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
                        Text("Salir", color = brand.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
