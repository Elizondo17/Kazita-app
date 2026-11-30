package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.KazitaViewModel

@Composable
fun AuthScreen(viewModel: KazitaViewModel) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val cloudLoading by viewModel.cloudAuthLoading.collectAsState()
    val cloudMessage by viewModel.cloudAuthMessage.collectAsState()

    val backdropBrush = if (brand.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF03281E),
                Color(0xFF063D2E),
                Color(0xFF091411)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                EmeraldDeep,
                Color(0xFF0A664E),
                Color(0xFFEDF4F1)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropBrush)
    ) {
        // Decorative logo-oriented Emerald & Coral glow shapes
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = CoralVibrant.copy(alpha = if (brand.isDark) 0.16f else 0.22f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.12f)
            )
            drawCircle(
                color = Color(0xFF10B981).copy(alpha = if (brand.isDark) 0.12f else 0.18f),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width * 0.08f, size.height * 0.34f)
            )
            drawCircle(
                color = CoralVibrant.copy(alpha = if (brand.isDark) 0.08f else 0.12f),
                radius = size.minDimension * 0.32f,
                center = Offset(size.width * 0.85f, size.height * 0.88f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar with Light / Dark mode switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CoralVibrant.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "kazita • Tiendas en Vivo",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    onClick = {
                        viewModel.setThemeMode(if (brand.isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                    },
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f)),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("auth_theme_toggle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (brand.isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (brand.isDark) "Cambiar a Modo Claro" else "Cambiar a Modo Oscuro",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (brand.isDark) "Claro" else "Oscuro",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Kazita Hero Brand Card oriented around the Emerald + Coral logo
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (brand.isDark) Color(0xFF0E2921) else Color(0xFF08543F)
                ),
                border = BorderStroke(1.5.dp, CoralVibrant.copy(alpha = 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Clean luminous frame so the Emerald + Coral logo shines in Light & Dark modes
                    Surface(
                        color = Color(0xFFE9EEF0),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(2.dp, CoralVibrant.copy(alpha = 0.75f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_kazita_inline),
                            contentDescription = "Logo oficial de Kazita",
                            modifier = Modifier
                                .height(132.dp)
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 14.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Text(
                        text = "Tu comercio en el bolsillo",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Controla stock, precios, ventas por equipo y catálogo directo a WhatsApp en tiempo real.",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FeaturePillChip(
                            icon = Icons.Default.Inventory2,
                            label = "Stock en vivo",
                            modifier = Modifier.weight(1f)
                        )
                        FeaturePillChip(
                            icon = Icons.Default.Share,
                            label = "Catálogo WA",
                            modifier = Modifier.weight(1f)
                        )
                        FeaturePillChip(
                            icon = Icons.Default.BookmarkAdded,
                            label = "Encargos $",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Single Google Sign-In Card (automatically detects Owner/Admin or Seller)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.2.dp, CoralVibrant.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CoralVibrant.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = CoralVibrant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ingresa a tu tienda",
                                color = brand.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp
                            )
                            Text(
                                text = "Detección automática de dueño o vendedor",
                                color = brand.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Text(
                        text = "Inicia sesión con tu cuenta de Google. Kazita derivará automáticamente tu perfil y los permisos de tu comercio.",
                        color = brand.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    if (!cloudMessage.isNullOrBlank()) {
                        Surface(
                            color = brand.errorRed.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, brand.errorRed.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cloudMessage!!,
                                color = brand.errorRed,
                                fontSize = 12.5.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.signInWithGoogle(context) },
                        enabled = !cloudLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralVibrant,
                            disabledContainerColor = CoralVibrant.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("google_signin_button")
                    ) {
                        if (cloudLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Conectando con Google...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Continuar con Google",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturePillChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, CoralVibrant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CoralVibrant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
