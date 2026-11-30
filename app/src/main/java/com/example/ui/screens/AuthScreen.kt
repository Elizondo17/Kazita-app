package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.StoreMemberRole
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.SteelSlate
import com.example.ui.theme.StockRed
import com.example.ui.theme.StoneBackground
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMutedLight
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.viewmodel.KazitaViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(viewModel: KazitaViewModel) {
    val context = LocalContext.current
    val stores by viewModel.stores.collectAsState()
    val allMembers by viewModel.sandboxMembersPreview.collectAsState()
    val cloudLoading by viewModel.cloudAuthLoading.collectAsState()
    val cloudMessage by viewModel.cloudAuthMessage.collectAsState()

    var selectedStoreId by remember(stores) {
        mutableStateOf(stores.firstOrNull()?.id ?: KazitaSampleData.SUPERUSER_STORE_ID)
    }
    val sellerCandidates = remember(allMembers, selectedStoreId) {
        allMembers.filter { it.storeId == selectedStoreId && it.role == StoreMemberRole.SELLER }
            .ifEmpty { allMembers.filter { it.role == StoreMemberRole.SELLER } }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StoneBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Logo 1 (Official in-app Kazita logo)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEAEEF0)),
                border = BorderStroke(1.5.dp, EmeraldDeep.copy(alpha = 0.22f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_kazita_inline),
                        contentDescription = "Logo oficial de Kazita",
                        modifier = Modifier
                            .height(112.dp)
                            .fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = "Gestión multi-tienda, stock en vivo y catálogo por WhatsApp",
                        color = TextSecondaryDark,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Google Cloud Sign-In Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Acceso en la Nube (Google)",
                            color = TextDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        )
                    }
                    Text(
                        text = "Ingresa con tu correo Google habilitado (Super Usuario, Dueño o Vendedor) para sincronizar tu tienda en tiempo real con Firebase Firestore.",
                        color = TextSecondaryDark,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    )

                    if (!cloudMessage.isNullOrBlank()) {
                        Surface(
                            color = StockRed.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cloudMessage!!,
                                color = StockRed,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.signInWithGoogle(context) },
                        enabled = !cloudLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("google_signin_button")
                    ) {
                        if (cloudLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Verificando Google...", color = Color.White, fontWeight = FontWeight.Bold)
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
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            // Prototype Role Switcher Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Selector de Rol (Prototipo)",
                                color = TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = "Prueba permisos, cupos, PIN y aislamiento con datos precargados",
                                color = TextMutedLight,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = { viewModel.resetPrototypeSampleData() },
                            modifier = Modifier.testTag("reset_sample_data_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Restaurar datos de ejemplo",
                                tint = SteelSlate
                            )
                        }
                    }

                    // 1. Super Usuario
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.enterPrototypeRole(KazitaRole.SUPERUSER) }
                            .testTag("role_superuser_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldDeep.copy(alpha = 0.08f),
                        border = BorderStroke(1.2.dp, EmeraldDeep.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldDeep),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Entrar como Super Usuario",
                                    color = EmeraldDeep,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                                Text(
                                    text = "${KazitaSampleData.SUPERUSER_EMAIL} • Cupos y Tienda Propia",
                                    color = TextSecondaryDark,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    Text(
                        text = "Tienda para probar como Dueño o Vendedor:",
                        color = TextDark,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stores.forEach { st ->
                            val selected = st.id == selectedStoreId
                            FilterChip(
                                selected = selected,
                                onClick = { selectedStoreId = st.id },
                                label = {
                                    Text(
                                        text = st.name,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldDeep,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // 2. Dueño / Admin
                    OutlinedButton(
                        onClick = {
                            viewModel.enterPrototypeRole(
                                role = KazitaRole.OWNER_ADMIN,
                                storeId = selectedStoreId
                            )
                        },
                        border = BorderStroke(1.2.dp, CoralVibrant),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("role_owner_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = CoralVibrant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Entrar como Dueño / Admin",
                            color = CoralVibrant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    // 3. Vendedor (with distinct WhatsApp numbers)
                    Text(
                        text = "O elige un Vendedor (con su WhatsApp propio):",
                        color = TextSecondaryDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sellerCandidates.forEach { seller ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.enterPrototypeRole(
                                            role = KazitaRole.SELLER,
                                            storeId = seller.storeId,
                                            memberId = seller.id
                                        )
                                    }
                                    .testTag("role_seller_${seller.id}"),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Badge,
                                        contentDescription = null,
                                        tint = SteelSlate,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = seller.name,
                                            color = TextDark,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                        Text(
                                            text = "WhatsApp: ${seller.whatsappPhone} • PIN Mostrador: 1234",
                                            color = TextMutedLight,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Modo mostrador protegido",
                                        tint = CoralVibrant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
