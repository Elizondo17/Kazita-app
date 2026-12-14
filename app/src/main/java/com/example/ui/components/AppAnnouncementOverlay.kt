package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AppUpdateGateState
import com.example.data.model.KazitaRole
import com.example.data.model.KazitaSampleData
import com.example.data.model.WhatsNewAudience
import com.example.data.model.WhatsNewDestination
import com.example.data.model.WhatsNewEntry
import com.example.data.model.WhatsNewPresentation
import com.example.data.model.WhatsNewVersion
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.KazitaTheme
import com.example.ui.theme.KazitaWindowWidthClass
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.LocalKazitaWindowWidthClass
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.launch

@Composable
fun MandatoryUpdateBlockingScreen(
    announcement: AppAnnouncementConfig,
    highlights: List<WhatsNewEntry> = emptyList(),
    isPreview: Boolean = false,
    previewRole: KazitaRole? = null,
    onClosePreview: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val customTitle = announcement.title.trim()

    if (isPreview && onClosePreview != null) {
        BackHandler { onClosePreview() }
    }

    val scrollState = androidx.compose.foundation.rememberScrollState()
    androidx.compose.runtime.LaunchedEffect(announcement.id, isPreview) {
        scrollState.scrollTo(0)
    }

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isPreview && previewRole != null) {
                        Surface(
                            color = brand.accent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.testTag("announcement_preview_badge")
                        ) {
                            Text(
                                text = stringResource(R.string.update_preview_badge, previewRole.label),
                                color = brand.accent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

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

                    if (customTitle.isNotBlank() && !customTitle.equals("Debes actualizar", ignoreCase = true)) {
                        Text(
                            text = customTitle,
                            color = brand.textPrimary,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Text(
                        text = announcement.message.ifBlank {
                            "Hay una nueva versión obligatoria de Kazita disponible. Descargala para continuar."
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

                    if (highlights.isNotEmpty()) {
                        AnnouncementHighlightsCard(highlights = highlights.take(3))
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
                    Text(
                        text = stringResource(R.string.update_action_download),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }

                if (isPreview && onClosePreview != null) {
                    OutlinedButton(
                        onClick = onClosePreview,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("announcement_preview_close_button")
                    ) {
                        Text(
                            text = stringResource(R.string.update_preview_close_button),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnouncementHighlightsCard(
    highlights: List<WhatsNewEntry>,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    Surface(
        color = brand.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("announcement_highlights_box")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.update_banner_highlights_title),
                color = brand.textMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            highlights.take(3).forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = resolveWhatsNewIcon(item.icon),
                        contentDescription = null,
                        tint = brand.primaryContent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = item.title,
                        color = brand.textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AnnouncementGateDialogOverlay(
    gateState: AppUpdateGateState,
    onDismiss: (AppAnnouncementConfig) -> Unit,
    highlights: List<WhatsNewEntry> = emptyList(),
    isPreview: Boolean = false,
    previewRole: KazitaRole? = null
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isPreview && previewRole != null) {
                            Surface(
                                color = brand.accent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.testTag("announcement_preview_badge")
                            ) {
                                Text(
                                    text = stringResource(R.string.update_preview_badge, previewRole.label),
                                    color = brand.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = ann.title.ifBlank { "Actualización recomendada" },
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(ann.message, color = brand.textSecondary, fontSize = 13.5.sp)
                        if (ann.recommendedVersionName.isNotBlank() || ann.recommendedVersionCode > 0) {
                            val verSuffix = if (ann.recommendedVersionCode > 0) " (Comp. ${ann.recommendedVersionCode})" else ""
                            Text(
                                text = "Versión recomendada: v${ann.recommendedVersionName.ifBlank { "-" }}$verSuffix",
                                color = CoralVibrant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        if (highlights.isNotEmpty()) {
                            AnnouncementHighlightsCard(highlights = highlights.take(3))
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
                        Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.update_action_download),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { onDismiss(ann) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("recommended_update_later_button")
                    ) {
                        Text(
                            text = if (isPreview) stringResource(R.string.update_preview_close_button) else stringResource(R.string.update_action_later),
                            color = brand.textMuted,
                            fontWeight = FontWeight.SemiBold
                        )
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isPreview && previewRole != null) {
                            Surface(
                                color = brand.accent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.testTag("announcement_preview_badge")
                            ) {
                                Text(
                                    text = stringResource(R.string.update_preview_badge, previewRole.label),
                                    color = brand.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = ann.title.ifBlank { "Aviso de Kazita" },
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(ann.message, color = brand.textSecondary, fontSize = 13.5.sp)
                        if (highlights.isNotEmpty() && ann.recommendedVersionCode > 0) {
                            AnnouncementHighlightsCard(highlights = highlights.take(3))
                        }
                    }
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (ann.downloadUrl.isNotBlank()) {
                            Button(
                                onClick = { openDownloadUrl(context, ann.downloadUrl) },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralVibrant),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("informative_notice_download_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.update_action_download),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        TextButton(
                            onClick = { onDismiss(ann) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("informative_notice_close_button")
                        ) {
                            Text(
                                text = if (isPreview) stringResource(R.string.update_preview_close_button) else stringResource(R.string.update_action_close),
                                color = EmeraldDeep,
                                fontWeight = FontWeight.Bold
                            )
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


fun resolveWhatsNewIcon(iconKey: String): ImageVector =
    when (iconKey.trim().lowercase()) {
        "auto_awesome", "collage" -> Icons.Default.AutoAwesome
        "cleaning_services", "cleanup" -> Icons.Default.CleaningServices
        "menu", "drawer" -> Icons.Default.Menu
        "person", "edit_name", "account" -> Icons.Default.Person
        "inventory", "stock" -> Icons.Default.Inventory2
        "sell", "shopping_cart", "new_sale" -> Icons.Default.AddShoppingCart
        "storefront", "catalog" -> Icons.Default.Storefront
        "notifications_active", "reactivation" -> Icons.Default.NotificationsActive
        "wallet", "expenses" -> Icons.Default.AccountBalanceWallet
        "local_offer", "discount" -> Icons.Default.LocalOffer
        "admin", "superuser" -> Icons.Default.AdminPanelSettings
        "settings" -> Icons.Default.Settings
        "receipt" -> Icons.AutoMirrored.Filled.ReceiptLong
        else -> Icons.Default.Campaign
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewModalOverlay(
    presentation: WhatsNewPresentation,
    onDismiss: () -> Unit,
    onTryDestination: (WhatsNewDestination) -> Unit,
    onSeeAll: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val widthClass = LocalKazitaWindowWidthClass.current

    if (widthClass == KazitaWindowWidthClass.COMPACT) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = brand.surface,
            contentColor = brand.textPrimary,
            modifier = Modifier.testTag("whats_new_bottom_sheet")
        ) {
            WhatsNewSheetContent(
                presentation = presentation,
                onDismiss = onDismiss,
                onTryDestination = onTryDestination,
                onSeeAll = onSeeAll
            )
        }
    } else {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = brand.surface,
                contentColor = brand.textPrimary,
                border = BorderStroke(1.2.dp, brand.border),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 540.dp)
                    .padding(vertical = 20.dp)
                    .testTag("whats_new_dialog")
            ) {
                WhatsNewSheetContent(
                    presentation = presentation,
                    onDismiss = onDismiss,
                    onTryDestination = onTryDestination,
                    onSeeAll = onSeeAll
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WhatsNewSheetContent(
    presentation: WhatsNewPresentation,
    onDismiss: () -> Unit,
    onTryDestination: (WhatsNewDestination) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    val pagerState = rememberPagerState(pageCount = { presentation.entries.size.coerceAtLeast(1) })
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("whats_new_sheet_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (presentation.isPreview) {
            Surface(
                color = brand.accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("whats_new_preview_badge")
            ) {
                Text(
                    text = stringResource(R.string.whats_new_preview_badge, presentation.targetRole.label),
                    color = brand.accent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.whats_new_title, presentation.installedVersionName),
                color = brand.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 26.sp,
                modifier = Modifier.testTag("whats_new_sheet_title")
            )
            if (presentation.includedVersions.size > 1) {
                val versionChips = presentation.includedVersions.joinToString(" · ") { "v${it.versionName}" }
                Text(
                    text = versionChips,
                    color = brand.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("whats_new_carousel_pager")
        ) { pageIdx ->
            val entry = presentation.entries[pageIdx]
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surfaceVariant),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whats_new_card_$pageIdx")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(brand.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = resolveWhatsNewIcon(entry.icon),
                            contentDescription = null,
                            tint = brand.primaryContent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = entry.title,
                        color = brand.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 22.sp,
                        modifier = Modifier.testTag("whats_new_card_title_$pageIdx")
                    )
                    Text(
                        text = entry.text,
                        color = brand.textSecondary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.testTag("whats_new_card_text_$pageIdx")
                    )
                    if (entry.destination.isAllowedFor(presentation.targetRole)) {
                        OutlinedButton(
                            onClick = { onTryDestination(entry.destination) },
                            border = BorderStroke(1.2.dp, brand.primaryContent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("whats_new_try_button_$pageIdx")
                        ) {
                            Text(
                                text = stringResource(R.string.whats_new_try_button),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = brand.primaryContent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (presentation.entries.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whats_new_page_indicators"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (pagerState.currentPage > 0) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        }
                    },
                    enabled = pagerState.currentPage > 0,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Anterior",
                        tint = if (pagerState.currentPage > 0) brand.primaryContent else brand.textMuted.copy(alpha = 0.35f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    presentation.entries.indices.forEach { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .size(if (active) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) brand.accent else brand.border)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        if (pagerState.currentPage < presentation.entries.lastIndex) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    enabled = pagerState.currentPage < presentation.entries.lastIndex,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Siguiente",
                        tint = if (pagerState.currentPage < presentation.entries.lastIndex) brand.primaryContent else brand.textMuted.copy(alpha = 0.35f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("whats_new_skip_button")
            ) {
                Text(
                    text = stringResource(R.string.whats_new_skip_button),
                    color = brand.textMuted,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .heightIn(min = 48.dp)
                    .testTag("whats_new_got_it_button")
            ) {
                Text(
                    text = stringResource(R.string.whats_new_got_it_button),
                    color = brand.onAccent,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TextButton(
                onClick = onSeeAll,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("whats_new_see_all_button")
            ) {
                Text(
                    text = stringResource(R.string.whats_new_see_all_link),
                    color = brand.primaryContent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}

@Composable
fun WhatsNewHistoryScreen(
    versions: List<WhatsNewVersion>,
    userRole: KazitaRole,
    onTryDestination: (WhatsNewDestination) -> Unit,
    onBack: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("whats_new_history_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.whats_new_history_title),
            color = brand.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )

        if (versions.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, brand.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.whats_new_history_empty),
                    color = brand.textSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            versions.forEach { ver ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = brand.surface),
                    border = BorderStroke(1.dp, brand.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("whats_new_history_version_${ver.releaseSeq}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.whats_new_version_header, ver.versionName),
                                color = brand.primaryContent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            if (ver.fecha.isNotBlank()) {
                                Text(
                                    text = ver.fecha,
                                    color = brand.textMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        ver.entries.forEach { entry ->
                            Surface(
                                color = brand.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = resolveWhatsNewIcon(entry.icon),
                                            contentDescription = null,
                                            tint = brand.primaryContent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = entry.title,
                                            color = brand.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Text(
                                        text = entry.text,
                                        color = brand.textSecondary,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    if (entry.destination.isAllowedFor(userRole)) {
                                        TextButton(
                                            onClick = { onTryDestination(entry.destination) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.whats_new_try_button),
                                                color = brand.primaryContent,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                tint = brand.primaryContent,
                                                modifier = Modifier.size(15.dp)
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
    }
}

private fun sampleWhatsNewPresentation(cardCount: Int): WhatsNewPresentation {
    val allEntries = listOf(
        WhatsNewEntry(
            icon = "auto_awesome",
            title = "Publicaciones en collage",
            text = "Armá grillas de fotos pegadas con precio, logo y QR en Crear publicación para compartir en estados.",
            audience = WhatsNewAudience.ALL,
            destination = WhatsNewDestination.SOCIAL_POST
        ),
        WhatsNewEntry(
            icon = "cleaning_services",
            title = "Limpiar pendientes",
            text = "Eliminá encargos sin entregar o ventas fallidas desde Encargos o Resumen, devolviendo stock o seña.",
            audience = WhatsNewAudience.OWNER_ADMIN,
            destination = WhatsNewDestination.PRE_ORDERS
        ),
        WhatsNewEntry(
            icon = "inventory",
            title = "Stock y Vender más ágiles",
            text = "Sumá o restá unidades al toque con el stepper y cargá ventas sumando productos con un toque.",
            audience = WhatsNewAudience.ALL,
            destination = WhatsNewDestination.STOCK
        ),
        WhatsNewEntry(
            icon = "person",
            title = "Tu nombre sin rol en comprobantes",
            text = "Editá Mi nombre en Ajustes para mostrar solo tu nombre en pedidos y el teclado ya no tapa campos.",
            audience = WhatsNewAudience.ALL,
            destination = WhatsNewDestination.SETTINGS
        )
    )
    return WhatsNewPresentation(
        installedVersionCode = 40,
        installedVersionName = "1.4.0",
        entries = allEntries.take(cardCount),
        includedVersions = listOf(
            WhatsNewVersion(releaseSeq = 3, versionName = "1.4.0", fecha = "2026-12-13", important = true),
            WhatsNewVersion(releaseSeq = 2, versionName = "1.3.35", fecha = "2026-12-08", important = true)
        ).take(if (cardCount > 2) 2 else 1),
        targetRole = KazitaRole.OWNER,
        isPreview = false
    )
}

@Preview(name = "Novedades - 1 tarjeta (Claro)", showBackground = true)
@Composable
private fun PreviewWhatsNewSingleCardLight() {
    KazitaTheme(themeMode = ThemeMode.LIGHT, fontScaleLevel = FontScaleLevel.NORMAL) {
        Surface(color = LocalKazitaBrand.current.surface) {
            WhatsNewSheetContent(
                presentation = sampleWhatsNewPresentation(1),
                onDismiss = {},
                onTryDestination = {},
                onSeeAll = {}
            )
        }
    }
}

@Preview(name = "Novedades - 4 tarjetas (Claro)", showBackground = true)
@Composable
private fun PreviewWhatsNewFourCardsLight() {
    KazitaTheme(themeMode = ThemeMode.LIGHT, fontScaleLevel = FontScaleLevel.NORMAL) {
        Surface(color = LocalKazitaBrand.current.surface) {
            WhatsNewSheetContent(
                presentation = sampleWhatsNewPresentation(4),
                onDismiss = {},
                onTryDestination = {},
                onSeeAll = {}
            )
        }
    }
}

@Preview(name = "Novedades - Modo Oscuro", showBackground = true)
@Composable
private fun PreviewWhatsNewDark() {
    KazitaTheme(themeMode = ThemeMode.DARK, fontScaleLevel = FontScaleLevel.NORMAL) {
        Surface(color = LocalKazitaBrand.current.surface) {
            WhatsNewSheetContent(
                presentation = sampleWhatsNewPresentation(4),
                onDismiss = {},
                onTryDestination = {},
                onSeeAll = {}
            )
        }
    }
}

@Preview(name = "Novedades - Letra Grande", showBackground = true, fontScale = 1.5f)
@Composable
private fun PreviewWhatsNewLargeFont() {
    KazitaTheme(themeMode = ThemeMode.LIGHT, fontScaleLevel = FontScaleLevel.ULTRA_GRANDE) {
        Surface(color = LocalKazitaBrand.current.surface) {
            WhatsNewSheetContent(
                presentation = sampleWhatsNewPresentation(4),
                onDismiss = {},
                onTryDestination = {},
                onSeeAll = {}
            )
        }
    }
}

