package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppUpdateGateState
import com.example.data.model.KazitaPalettes
import com.example.data.model.KazitaRole
import com.example.data.model.StartScreenOption
import com.example.data.model.WhatsNewDestination
import com.example.data.model.WhatsNewVersion
import com.example.data.model.buildWhatsNewHighlightsEntries
import com.example.data.model.hasValidWhatsappNumber
import com.example.data.model.sanitizeMemberDisplayName
import com.example.data.model.sanitizeWhatsappNumber
import com.example.ui.components.AnnouncementGateDialogOverlay
import com.example.ui.components.KazitaLogoutConfirmDialog
import com.example.ui.components.KazitaTopHeader
import com.example.ui.components.MandatoryUpdateBlockingScreen
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.WhatsNewHistoryScreen
import com.example.ui.components.WhatsNewModalOverlay
import com.example.ui.components.WhatsappOrderReviewDialog
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.screens.AccountsReceivableScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClientReactivationScreen
import com.example.ui.screens.CommissionsScreen
import com.example.ui.screens.DailyClosingScreen
import com.example.ui.screens.DiscountCodesScreen
import com.example.ui.screens.ExpensesAndCashScreen
import com.example.ui.screens.LiveCatalogScreen
import com.example.ui.screens.StoreQrPosterScreen
import com.example.ui.screens.NewSaleScreen
import com.example.ui.screens.PendingReviewScreen
import com.example.ui.screens.PlanBlockedScreen
import com.example.ui.screens.PreOrderSectionTab
import com.example.ui.screens.PreOrdersScreen
import com.example.ui.screens.PromotionsScreen
import com.example.ui.screens.ReturnReceiptShareDialog
import com.example.ui.screens.SettingsInitialFocus
import com.example.ui.screens.SocialPostScreen
import com.example.ui.screens.StockManagementScreen
import com.example.ui.screens.StoreCardScreen
import com.example.ui.screens.StoreDashboardScreen
import com.example.ui.screens.StoreSettingsScreen
import com.example.ui.screens.SuperuserMasterScreen
import com.example.ui.screens.BrandingScreen
import com.example.ui.screens.GiftCardsScreen
import com.example.ui.screens.PaymentMethodsSettingsScreen
import com.example.ui.screens.StorePaymentInfoSettingsScreen
import com.example.ui.screens.TrashScreen
import com.example.service.KazitaExpiryCheckWorker
import com.example.service.KazitaNotificationHelper
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.KazitaTheme
import com.example.ui.theme.KazitaWindowWidthClass
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.LocalKazitaWindowWidthClass
import com.example.ui.theme.StockAmber
import com.example.ui.theme.StockAmberTextLight
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.resolveIsDarkTheme
import com.example.ui.viewmodel.KazitaViewModel
import kotlinx.coroutines.launch

enum class KazitaNavTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Resumen", Icons.Default.Dashboard),
    STOCK("Stock", Icons.Default.Inventory2),
    NEW_SALE("Vender", Icons.Default.AddShoppingCart),
    CATALOG("Catálogo", Icons.Default.Share),
    PRE_ORDERS("Encargos", Icons.Default.BookmarkAdded)
}

class MainActivity : ComponentActivity() {
    private var pendingDeepLinkDestination by mutableStateOf<String?>(null)
    private var pendingSharedWhatsappText by mutableStateOf<String?>(null)

    private fun extractSharedWhatsappText(incoming: Intent?): String? {
        if (incoming?.action != Intent.ACTION_SEND) return null
        val mime = incoming.type.orEmpty()
        if (mime.isNotBlank() && !mime.startsWith("text/")) return null
        return incoming.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.takeIf { it.isNotBlank() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { com.google.firebase.FirebaseApp.initializeApp(this) }
        pendingDeepLinkDestination = intent?.getStringExtra(KazitaNotificationHelper.EXTRA_OPEN_DESTINATION)
        pendingSharedWhatsappText = extractSharedWhatsappText(intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: KazitaViewModel = viewModel()
            val activeStore by viewModel.activeStore.collectAsState()
            val showMasterPanel by viewModel.showSuperuserMasterPanel.collectAsState()
            val fontScaleLevel by viewModel.fontScaleLevel.collectAsState()
            val themeMode by viewModel.themeMode.collectAsState()
            val isDarkTheme = resolveIsDarkTheme(themeMode)

            DisposableEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            val primaryHex = if (showMasterPanel || activeStore == null) {
                KazitaPalettes.MODELO_5.primaryHex
            } else {
                activeStore!!.primaryColorHex
            }
            val accentHex = if (showMasterPanel || activeStore == null) {
                KazitaPalettes.MODELO_5.accentHex
            } else {
                activeStore!!.accentColorHex
            }

            KazitaTheme(
                primaryColorHex = primaryHex,
                accentColorHex = accentHex,
                themeMode = themeMode,
                fontScaleLevel = fontScaleLevel
            ) {
                KazitaAppRoot(
                    viewModel = viewModel,
                    deepLinkDestination = pendingDeepLinkDestination,
                    onConsumeDeepLink = { pendingDeepLinkDestination = null },
                    sharedWhatsappOrderText = pendingSharedWhatsappText,
                    onConsumeSharedWhatsappOrderText = { pendingSharedWhatsappText = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val dest = intent.getStringExtra(KazitaNotificationHelper.EXTRA_OPEN_DESTINATION)
        if (!dest.isNullOrBlank()) {
            pendingDeepLinkDestination = dest
        }
        val shared = extractSharedWhatsappText(intent)
        if (!shared.isNullOrBlank()) {
            pendingSharedWhatsappText = shared
        }
    }
}

@Composable
fun KazitaAppRoot(
    viewModel: KazitaViewModel,
    deepLinkDestination: String? = null,
    onConsumeDeepLink: () -> Unit = {},
    sharedWhatsappOrderText: String? = null,
    onConsumeSharedWhatsappOrderText: () -> Unit = {}
) {
    val context = LocalContext.current
    val session by viewModel.sessionUser.collectAsState()
    val activeStore by viewModel.activeStore.collectAsState()
    val showMasterPanel by viewModel.showSuperuserMasterPanel.collectAsState()
    val isActiveStoreBlocked by viewModel.isActiveStoreBlocked.collectAsState()
    val activeUpdateGate by viewModel.activeUpdateGate.collectAsState()
    val showOnboardingTour by viewModel.showOnboardingTour.collectAsState()
    val superuserWhatsapp by viewModel.superuserWhatsapp.collectAsState()
    val pendingSolicitudesCount by viewModel.pendingSolicitudesCount.collectAsState()
    val feedback by viewModel.actionFeedback.collectAsState()
    val isOffline by viewModel.isOffline.collectAsState()
    val isShowingCachedData by viewModel.isShowingCachedData.collectAsState()
    val startScreenOption by viewModel.startScreenOption.collectAsState()
    val keepDrawerVisible by viewModel.keepDrawerVisible.collectAsState()
    val receivableRows by viewModel.activeReceivableRows.collectAsState()
    val brand = LocalKazitaBrand.current

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthClass = when {
            maxWidth >= 840.dp -> KazitaWindowWidthClass.EXPANDED
            maxWidth >= 600.dp -> KazitaWindowWidthClass.MEDIUM
            else -> KazitaWindowWidthClass.COMPACT
        }
        CompositionLocalProvider(LocalKazitaWindowWidthClass provides widthClass) {
            KazitaAppContentShell(
                viewModel = viewModel,
                deepLinkDestination = deepLinkDestination,
                onConsumeDeepLink = onConsumeDeepLink,
                sharedWhatsappOrderText = sharedWhatsappOrderText,
                onConsumeSharedWhatsappOrderText = onConsumeSharedWhatsappOrderText,
                widthClass = widthClass,
                keepDrawerVisible = keepDrawerVisible,
                snackbarHostState = snackbarHostState,
                drawerState = drawerState,
                coroutineScope = coroutineScope
            )
        }
    }
}

@Composable
private fun KazitaAppContentShell(
    viewModel: KazitaViewModel,
    deepLinkDestination: String?,
    onConsumeDeepLink: () -> Unit,
    sharedWhatsappOrderText: String?,
    onConsumeSharedWhatsappOrderText: () -> Unit,
    widthClass: KazitaWindowWidthClass,
    keepDrawerVisible: Boolean,
    snackbarHostState: SnackbarHostState,
    drawerState: androidx.compose.material3.DrawerState,
    coroutineScope: kotlinx.coroutines.CoroutineScope
) {
    val context = LocalContext.current
    val session by viewModel.sessionUser.collectAsState()
    val activeStore by viewModel.activeStore.collectAsState()
    val showMasterPanel by viewModel.showSuperuserMasterPanel.collectAsState()
    val isActiveStoreBlocked by viewModel.isActiveStoreBlocked.collectAsState()
    val activeUpdateGate by viewModel.activeUpdateGate.collectAsState()
    val announcementPreview by viewModel.announcementPreview.collectAsState()
    val showOnboardingTour by viewModel.showOnboardingTour.collectAsState()
    val superuserWhatsapp by viewModel.superuserWhatsapp.collectAsState()
    val pendingSolicitudesCount by viewModel.pendingSolicitudesCount.collectAsState()
    val feedback by viewModel.actionFeedback.collectAsState()
    val isOffline by viewModel.isOffline.collectAsState()
    val isShowingCachedData by viewModel.isShowingCachedData.collectAsState()
    val startScreenOption by viewModel.startScreenOption.collectAsState()
    val receivableRows by viewModel.activeReceivableRows.collectAsState()
    val whatsNewVersions by viewModel.whatsNewVersions.collectAsState()
    val whatsNewSheetPresentation by viewModel.whatsNewSheetPresentation.collectAsState()
    val whatsNewPreviewPresentation by viewModel.whatsNewPreviewPresentation.collectAsState()
    val whatsNewHistoryVersions by viewModel.whatsNewHistoryVersions.collectAsState()
    val brand = LocalKazitaBrand.current

    var currentTabName by rememberSaveable { mutableStateOf(KazitaNavTab.DASHBOARD.name) }
    val currentTab = runCatching { KazitaNavTab.valueOf(currentTabName) }.getOrDefault(KazitaNavTab.DASHBOARD)
    var preOrderSectionName by rememberSaveable { mutableStateOf(PreOrderSectionTab.PREORDERS.name) }
    val preOrderSection = runCatching { PreOrderSectionTab.valueOf(preOrderSectionName) }.getOrDefault(PreOrderSectionTab.PREORDERS)
    var openedViaStandaloneClients by rememberSaveable { mutableStateOf(false) }
    var stockInSelectionMode by remember { mutableStateOf(false) }
    var saleCartActive by remember { mutableStateOf(false) }
    var userHasManuallyNavigated by rememberSaveable { mutableStateOf(false) }

    var showSettingsScreen by rememberSaveable { mutableStateOf(false) }
    var settingsInitialFocus by rememberSaveable { mutableStateOf(SettingsInitialFocus.DEFAULT) }
    var showHelpScreen by rememberSaveable { mutableStateOf(false) }
    var showWhatsNewHistoryScreen by rememberSaveable { mutableStateOf(false) }
    var showDailyClosingScreen by rememberSaveable { mutableStateOf(false) }
    var showAccountsReceivableScreen by rememberSaveable { mutableStateOf(false) }
    var showClientReactivationScreen by rememberSaveable { mutableStateOf(false) }
    var showExpensesCashScreen by rememberSaveable { mutableStateOf(false) }
    var showSocialPostScreen by rememberSaveable { mutableStateOf(false) }
    var socialPostPreselectedIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var showDiscountCodesScreen by rememberSaveable { mutableStateOf(false) }
    var showPromotionsScreen by rememberSaveable { mutableStateOf(false) }
    var showCommissionsScreen by rememberSaveable { mutableStateOf(false) }
    var showQrPosterScreen by rememberSaveable { mutableStateOf(false) }
    var showStoreCardScreen by rememberSaveable { mutableStateOf(false) }
    var showTrashScreen by rememberSaveable { mutableStateOf(false) }
    var showBrandingScreen by rememberSaveable { mutableStateOf(false) }
    var showPaymentInfoScreen by rememberSaveable { mutableStateOf(false) }
    var showPaymentMethodsScreen by rememberSaveable { mutableStateOf(false) }
    var showGiftCardsScreen by rememberSaveable { mutableStateOf(false) }
    var openReceivablesOnInstallments by rememberSaveable { mutableStateOf(false) }
    var showLogoutConfirmDialog by rememberSaveable { mutableStateOf(false) }

    fun clearSubScreens() {
        showSettingsScreen = false
        settingsInitialFocus = SettingsInitialFocus.DEFAULT
        showHelpScreen = false
        showWhatsNewHistoryScreen = false
        showDailyClosingScreen = false
        showAccountsReceivableScreen = false
        openReceivablesOnInstallments = false
        showClientReactivationScreen = false
        showExpensesCashScreen = false
        showSocialPostScreen = false
        showDiscountCodesScreen = false
        showPromotionsScreen = false
        showCommissionsScreen = false
        showQrPosterScreen = false
        showStoreCardScreen = false
        showTrashScreen = false
        showBrandingScreen = false
        showPaymentInfoScreen = false
        showPaymentMethodsScreen = false
        showGiftCardsScreen = false
    }

    val sessionRouteKey = "${session?.uid.orEmpty()}|${session?.role?.name.orEmpty()}|${session?.activeStoreId.orEmpty()}|$showMasterPanel"
    var lastSessionRouteKey by rememberSaveable { mutableStateOf(sessionRouteKey) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        viewModel.refreshClock()
        viewModel.trySilentCloudSignIn()
    }

    LaunchedEffect(sharedWhatsappOrderText) {
        val incoming = sharedWhatsappOrderText
        if (!incoming.isNullOrBlank()) {
            viewModel.openWhatsappOrderReview(incoming)
            onConsumeSharedWhatsappOrderText()
        }
    }

    LaunchedEffect(session?.isCloudAuthenticated) {
        if (session?.isCloudAuthenticated == true && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(session?.role, session?.activeStoreId, session?.isPendingAccessReview, session?.isRejectedAccess) {
        val activeSession = session
        if (activeSession != null &&
            !activeSession.isPendingAccessReview &&
            !activeSession.isRejectedAccess &&
            activeSession.role != KazitaRole.SELLER
        ) {
            KazitaExpiryCheckWorker.schedule(context)
        }
    }

    LaunchedEffect(deepLinkDestination, session?.role, session?.isPendingAccessReview, session?.isRejectedAccess) {
        val activeSession = session ?: return@LaunchedEffect
        if (deepLinkDestination == KazitaNotificationHelper.DEST_SUPERUSER_SOLICITUDES) {
            if (activeSession.role == KazitaRole.SUPERUSER && !activeSession.isPendingAccessReview && !activeSession.isRejectedAccess) {
                if (drawerState.isOpen) drawerState.close()
                viewModel.openSuperuserSolicitudesInbox()
            }
            onConsumeDeepLink()
        }
    }

    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearFeedback()
        } else {
            snackbarHostState.currentSnackbarData?.dismiss()
        }
    }

    val resolvedStartTabName = session?.let {
        StartScreenOption.resolveTargetTabName(it.role, startScreenOption)
    } ?: KazitaNavTab.DASHBOARD.name

    LaunchedEffect(sessionRouteKey) {
        if (lastSessionRouteKey != sessionRouteKey) {
            lastSessionRouteKey = sessionRouteKey
            userHasManuallyNavigated = false
            clearSubScreens()
            socialPostPreselectedIds = emptyList()
            preOrderSectionName = PreOrderSectionTab.PREORDERS.name
            openedViaStandaloneClients = false
            stockInSelectionMode = false
            saleCartActive = false
            currentTabName = resolvedStartTabName
            if (drawerState.isOpen) {
                drawerState.close()
            }
        }
    }

    LaunchedEffect(currentTabName) {
        if (currentTab != KazitaNavTab.NEW_SALE) {
            saleCartActive = false
        }
    }

    LaunchedEffect(sessionRouteKey, startScreenOption) {
        val hasSubScreen = showSettingsScreen || showHelpScreen || showWhatsNewHistoryScreen ||
            showDailyClosingScreen || showAccountsReceivableScreen || showClientReactivationScreen ||
            showExpensesCashScreen || showSocialPostScreen || showDiscountCodesScreen || showPromotionsScreen ||
            showCommissionsScreen || showQrPosterScreen || showStoreCardScreen || showTrashScreen || showBrandingScreen ||
            showPaymentInfoScreen || showPaymentMethodsScreen || showGiftCardsScreen
        if (session != null && !userHasManuallyNavigated && !hasSubScreen) {
            currentTabName = resolvedStartTabName
        }
    }

    val gate = activeUpdateGate
    val userHighlights = remember(whatsNewVersions, session?.role) {
        buildWhatsNewHighlightsEntries(whatsNewVersions, session?.role, maxItems = 3)
    }
    if (gate is AppUpdateGateState.MandatoryBlocked) {
        MandatoryUpdateBlockingScreen(
            announcement = gate.announcement,
            highlights = userHighlights
        )
        return
    }

    val currentUser = session
    if (currentUser == null) {
        Scaffold(
            containerColor = brand.background,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AuthScreen(viewModel = viewModel)
            }
        }
        AnnouncementGateDialogOverlay(
            gateState = gate,
            onDismiss = { viewModel.dismissAnnouncement(it) },
            highlights = userHighlights
        )
        return
    }

    if (currentUser.isPendingAccessReview || currentUser.isRejectedAccess) {
        Scaffold(
            containerColor = brand.background,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                PendingReviewScreen(viewModel = viewModel)
            }
        }
        AnnouncementGateDialogOverlay(
            gateState = gate,
            onDismiss = { viewModel.dismissAnnouncement(it) },
            highlights = userHighlights
        )
        return
    }

    fun navigateFromWhatsNew(dest: WhatsNewDestination, targetRole: KazitaRole, isPreview: Boolean) {
        if (isPreview) {
            viewModel.dismissWhatsNewPreview()
        } else {
            viewModel.dismissWhatsNewSheet()
        }
        val activeUser = session ?: return
        if (!dest.isAllowedFor(targetRole) || dest == WhatsNewDestination.NONE) return
        if (dest == WhatsNewDestination.SUPERUSER_PANEL) {
            if (activeUser.role == KazitaRole.SUPERUSER) {
                viewModel.backToSuperuserMasterPanel()
            }
            return
        }
        if (activeUser.role == KazitaRole.SUPERUSER && showMasterPanel) {
            viewModel.openSuperuserOwnStore()
        }
        userHasManuallyNavigated = true
        clearSubScreens()
        when (dest) {
            WhatsNewDestination.DASHBOARD -> if (activeUser.role.isStoreManager) {
                currentTabName = KazitaNavTab.DASHBOARD.name
            }
            WhatsNewDestination.NEW_SALE -> currentTabName = KazitaNavTab.NEW_SALE.name
            WhatsNewDestination.STOCK -> currentTabName = KazitaNavTab.STOCK.name
            WhatsNewDestination.CATALOG -> currentTabName = KazitaNavTab.CATALOG.name
            WhatsNewDestination.PRE_ORDERS -> {
                openedViaStandaloneClients = false
                preOrderSectionName = PreOrderSectionTab.PREORDERS.name
                currentTabName = KazitaNavTab.PRE_ORDERS.name
            }
            WhatsNewDestination.CLIENTS -> {
                openedViaStandaloneClients = true
                preOrderSectionName = PreOrderSectionTab.CLIENTS.name
                currentTabName = KazitaNavTab.PRE_ORDERS.name
            }
            WhatsNewDestination.SOCIAL_POST -> {
                socialPostPreselectedIds = emptyList()
                showSocialPostScreen = true
            }
            WhatsNewDestination.ACCOUNTS_RECEIVABLE -> showAccountsReceivableScreen = true
            WhatsNewDestination.CLIENT_REACTIVATION -> showClientReactivationScreen = true
            WhatsNewDestination.DAILY_CLOSING -> if (activeUser.role.isStoreManager) {
                showDailyClosingScreen = true
            }
            WhatsNewDestination.EXPENSES_CASH -> if (activeUser.role.isStoreManager) {
                showExpensesCashScreen = true
            }
            WhatsNewDestination.DISCOUNT_CODES -> if (activeUser.role.isStoreManager) {
                showDiscountCodesScreen = true
            }
            WhatsNewDestination.SETTINGS -> showSettingsScreen = true
            WhatsNewDestination.QR_POSTER -> showQrPosterScreen = true
            WhatsNewDestination.WAITLIST -> {
                openedViaStandaloneClients = false
                preOrderSectionName = PreOrderSectionTab.WAITLIST.name
                currentTabName = KazitaNavTab.PRE_ORDERS.name
            }
            WhatsNewDestination.STORE_CARD -> if (activeUser.role.isStoreManager) {
                showStoreCardScreen = true
            }
            WhatsNewDestination.TRASH -> if (activeUser.role.isStoreManager) {
                showTrashScreen = true
            }
            WhatsNewDestination.BRANDING -> if (activeUser.role.isStoreManager) {
                showBrandingScreen = true
            }
            WhatsNewDestination.INSTALLMENTS -> {
                openReceivablesOnInstallments = true
                showAccountsReceivableScreen = true
            }
            WhatsNewDestination.PAYMENT_INFO -> if (activeUser.role.isStoreManager) {
                showPaymentInfoScreen = true
            }
            WhatsNewDestination.GIFT_CARDS -> {
                showGiftCardsScreen = true
            }
            WhatsNewDestination.SUPERUSER_PANEL, WhatsNewDestination.NONE -> Unit
        }
    }

    fun openWhatsNewHistoryFromModal(isPreview: Boolean) {
        if (isPreview) {
            viewModel.dismissWhatsNewPreview()
        } else {
            viewModel.dismissWhatsNewSheet()
        }
        if (session?.role == KazitaRole.SUPERUSER && showMasterPanel) {
            viewModel.openSuperuserOwnStore()
        }
        userHasManuallyNavigated = true
        clearSubScreens()
        showHelpScreen = true
        showWhatsNewHistoryScreen = true
    }

    if (currentUser.role == KazitaRole.SUPERUSER && showMasterPanel) {
        Scaffold(
            containerColor = brand.background,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                SuperuserMasterScreen(viewModel = viewModel)
            }
        }
        val activeMasterOverlay = whatsNewPreviewPresentation ?: whatsNewSheetPresentation?.takeIf { !showOnboardingTour }
        activeMasterOverlay?.let { presentation ->
            WhatsNewModalOverlay(
                presentation = presentation,
                onDismiss = {
                    if (presentation.isPreview) viewModel.dismissWhatsNewPreview() else viewModel.dismissWhatsNewSheet()
                },
                onTryDestination = { dest ->
                    navigateFromWhatsNew(dest, presentation.targetRole, presentation.isPreview)
                },
                onSeeAll = { openWhatsNewHistoryFromModal(presentation.isPreview) }
            )
        }
        announcementPreview?.let { (previewRole, previewGate) ->
            val previewHighlights = remember(whatsNewVersions, previewRole) {
                buildWhatsNewHighlightsEntries(whatsNewVersions, previewRole, maxItems = 3)
            }
            if (previewGate is AppUpdateGateState.MandatoryBlocked) {
                MandatoryUpdateBlockingScreen(
                    announcement = previewGate.announcement,
                    highlights = previewHighlights,
                    isPreview = true,
                    previewRole = previewRole,
                    onClosePreview = { viewModel.dismissAnnouncementPreview() }
                )
            } else {
                AnnouncementGateDialogOverlay(
                    gateState = previewGate,
                    onDismiss = { viewModel.dismissAnnouncementPreview() },
                    highlights = previewHighlights,
                    isPreview = true,
                    previewRole = previewRole
                )
            }
        }
        return
    }

    if (isActiveStoreBlocked) {
        Scaffold(
            containerColor = brand.background,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                PlanBlockedScreen(viewModel = viewModel)
            }
        }
        AnnouncementGateDialogOverlay(
            gateState = gate,
            onDismiss = { viewModel.dismissAnnouncement(it) },
            highlights = userHighlights
        )
        return
    }

    val resolvedStartTab = runCatching { KazitaNavTab.valueOf(resolvedStartTabName) }.getOrDefault(KazitaNavTab.DASHBOARD)

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    BackHandler(
        enabled = !drawerState.isOpen && (
            showWhatsNewHistoryScreen || showHelpScreen || showSettingsScreen || showDailyClosingScreen ||
                showAccountsReceivableScreen || showClientReactivationScreen ||
                showExpensesCashScreen || showSocialPostScreen || showDiscountCodesScreen || showPromotionsScreen ||
                showCommissionsScreen || showQrPosterScreen || showStoreCardScreen || showTrashScreen || showBrandingScreen ||
                showPaymentInfoScreen || showPaymentMethodsScreen || showGiftCardsScreen ||
                currentTab != resolvedStartTab ||
                (currentTab == KazitaNavTab.PRE_ORDERS && preOrderSection != PreOrderSectionTab.PREORDERS)
            )
    ) {
        when {
            showWhatsNewHistoryScreen -> showWhatsNewHistoryScreen = false
            showSocialPostScreen -> {
                showSocialPostScreen = false
                socialPostPreselectedIds = emptyList()
            }
            showPromotionsScreen -> showPromotionsScreen = false
            showDiscountCodesScreen -> showDiscountCodesScreen = false
            showCommissionsScreen -> showCommissionsScreen = false
            showQrPosterScreen -> showQrPosterScreen = false
            showStoreCardScreen -> showStoreCardScreen = false
            showTrashScreen -> showTrashScreen = false
            showBrandingScreen -> showBrandingScreen = false
            showPaymentInfoScreen -> showPaymentInfoScreen = false
            showPaymentMethodsScreen -> showPaymentMethodsScreen = false
            showGiftCardsScreen -> showGiftCardsScreen = false
            showHelpScreen -> showHelpScreen = false
            showSettingsScreen -> {
                showSettingsScreen = false
                settingsInitialFocus = SettingsInitialFocus.DEFAULT
            }
            showDailyClosingScreen -> showDailyClosingScreen = false
            showAccountsReceivableScreen -> {
                showAccountsReceivableScreen = false
                openReceivablesOnInstallments = false
            }
            showClientReactivationScreen -> showClientReactivationScreen = false
            showExpensesCashScreen -> showExpensesCashScreen = false
            else -> {
                preOrderSectionName = PreOrderSectionTab.PREORDERS.name
                openedViaStandaloneClients = false
                currentTabName = resolvedStartTab.name
            }
        }
    }

    BackHandler(
        enabled = !drawerState.isOpen && currentUser.role == KazitaRole.SUPERUSER &&
            !showMasterPanel && !showWhatsNewHistoryScreen && !showSettingsScreen && !showHelpScreen &&
            !showDailyClosingScreen && !showAccountsReceivableScreen &&
            !showClientReactivationScreen && !showExpensesCashScreen &&
            !showSocialPostScreen && !showDiscountCodesScreen && !showPromotionsScreen &&
            !showCommissionsScreen && !showQrPosterScreen && !showStoreCardScreen && !showTrashScreen && !showBrandingScreen &&
            !showPaymentInfoScreen && !showPaymentMethodsScreen && !showGiftCardsScreen &&
            currentTab == resolvedStartTab
    ) {
        viewModel.backToSuperuserMasterPanel()
    }

    val isManager = currentUser.role.isStoreManager
    val usePermanentDrawer = widthClass == KazitaWindowWidthClass.EXPANDED && keepDrawerVisible

    val drawerSheetBody: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .testTag("drawer_scroll_column")
        ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(brand.primary)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (activeStore != null) {
                                    StoreLogoAvatar(
                                        logoPresetId = activeStore!!.logoPresetId,
                                        customLogoUri = activeStore!!.customLogoUri,
                                        primaryColor = brand.primary,
                                        accentColor = brand.accent,
                                        size = 40.dp
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeStore?.name ?: "Kazita",
                                        color = brand.onPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("drawer_store_name")
                                    )
                                    val drawerDisplayName = sanitizeMemberDisplayName(currentUser.displayName)
                                        .ifBlank { currentUser.email }
                                    Text(
                                        text = drawerDisplayName,
                                        color = brand.onPrimary.copy(alpha = 0.88f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("drawer_user_name")
                                    )
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, brand.accent.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = currentUser.role.label,
                                    color = brand.onPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("drawer_user_role")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val drawerItemColors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = brand.primary.copy(alpha = if (brand.isDark) 0.28f else 0.12f),
                        selectedIconColor = brand.primaryContent,
                        selectedTextColor = brand.primaryContent,
                        unselectedContainerColor = Color.Transparent,
                        unselectedIconColor = brand.textSecondary,
                        unselectedTextColor = brand.textPrimary
                    )

                    val isSubScreenSelected = showSettingsScreen || showHelpScreen || showWhatsNewHistoryScreen ||
                        showDailyClosingScreen || showAccountsReceivableScreen ||
                        showClientReactivationScreen || showExpensesCashScreen ||
                        showSocialPostScreen || showDiscountCodesScreen || showPromotionsScreen ||
                        showCommissionsScreen || showQrPosterScreen || showStoreCardScreen || showTrashScreen || showBrandingScreen ||
                        showPaymentInfoScreen || showPaymentMethodsScreen || showGiftCardsScreen

                    fun selectRootTab(
                        tab: KazitaNavTab,
                        preSection: PreOrderSectionTab = PreOrderSectionTab.PREORDERS,
                        standaloneClients: Boolean = false
                    ) {
                        userHasManuallyNavigated = true
                        clearSubScreens()
                        preOrderSectionName = preSection.name
                        openedViaStandaloneClients = standaloneClients
                        currentTabName = tab.name
                        coroutineScope.launch { drawerState.close() }
                    }

                    // Grupo 1: Vender (Vender, Catálogo 2da, Crear publicación, Stock, Encargos)
                    DrawerGroupHeader(
                        title = stringResource(R.string.drawer_section_vender),
                        modifier = Modifier.testTag("drawer_section_vender")
                    )

                    val venderSelected = !isSubScreenSelected && currentTab == KazitaNavTab.NEW_SALE
                    NavigationDrawerItem(
                        selected = venderSelected,
                        onClick = { selectRootTab(KazitaNavTab.NEW_SALE) },
                        icon = { Icon(KazitaNavTab.NEW_SALE.icon, contentDescription = null) },
                        label = {
                            Text(
                                text = KazitaNavTab.NEW_SALE.label,
                                fontWeight = if (venderSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_new_sale")
                    )

                    val catalogSelected = !isSubScreenSelected && currentTab == KazitaNavTab.CATALOG
                    NavigationDrawerItem(
                        selected = catalogSelected,
                        onClick = { selectRootTab(KazitaNavTab.CATALOG) },
                        icon = { Icon(KazitaNavTab.CATALOG.icon, contentDescription = null) },
                        label = {
                            Text(
                                text = KazitaNavTab.CATALOG.label,
                                fontWeight = if (catalogSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_catalog")
                    )

                    NavigationDrawerItem(
                        selected = showSocialPostScreen,
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            socialPostPreselectedIds = emptyList()
                            showSocialPostScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_social_post),
                                fontWeight = if (showSocialPostScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_social_post")
                    )

                    NavigationDrawerItem(
                        selected = showBrandingScreen,
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            showBrandingScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.branding_drawer_label),
                                fontWeight = if (showBrandingScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_branding")
                    )

                    val stockSelected = !isSubScreenSelected && currentTab == KazitaNavTab.STOCK
                    NavigationDrawerItem(
                        selected = stockSelected,
                        onClick = { selectRootTab(KazitaNavTab.STOCK) },
                        icon = { Icon(KazitaNavTab.STOCK.icon, contentDescription = null) },
                        label = {
                            Text(
                                text = KazitaNavTab.STOCK.label,
                                fontWeight = if (stockSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_stock")
                    )

                    val preOrdersSelected = !isSubScreenSelected &&
                        currentTab == KazitaNavTab.PRE_ORDERS &&
                        preOrderSection == PreOrderSectionTab.PREORDERS
                    NavigationDrawerItem(
                        selected = preOrdersSelected,
                        onClick = { selectRootTab(KazitaNavTab.PRE_ORDERS, PreOrderSectionTab.PREORDERS) },
                        icon = { Icon(KazitaNavTab.PRE_ORDERS.icon, contentDescription = null) },
                        label = {
                            Text(
                                text = KazitaNavTab.PRE_ORDERS.label,
                                fontWeight = if (preOrdersSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_pre_orders")
                    )

                    NavigationDrawerItem(
                        selected = showPromotionsScreen,
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            showPromotionsScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.LocalOffer, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_promotions),
                                fontWeight = if (showPromotionsScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_promotions")
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        color = brand.border
                    )

                    // Grupo 2: Clientes (Clientes, Cuentas por cobrar)
                    DrawerGroupHeader(
                        title = stringResource(R.string.drawer_section_clientes),
                        modifier = Modifier.testTag("drawer_section_clientes")
                    )

                    val clientsSelected = !isSubScreenSelected &&
                        currentTab == KazitaNavTab.PRE_ORDERS &&
                        preOrderSection == PreOrderSectionTab.CLIENTS
                    NavigationDrawerItem(
                        selected = clientsSelected,
                        onClick = { selectRootTab(KazitaNavTab.PRE_ORDERS, PreOrderSectionTab.CLIENTS, standaloneClients = true) },
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_clients),
                                fontWeight = if (clientsSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_clients")
                    )

                    NavigationDrawerItem(
                        selected = showAccountsReceivableScreen,
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            showAccountsReceivableScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_accounts_receivable),
                                fontWeight = if (showAccountsReceivableScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        badge = if (receivableRows.isNotEmpty()) {
                            {
                                Badge(
                                    containerColor = StockAmberTextLight,
                                    contentColor = Color.White,
                                    modifier = Modifier.testTag("drawer_receivables_badge")
                                ) {
                                    Text(
                                        text = receivableRows.size.toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else null,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_accounts_receivable")
                    )

                    NavigationDrawerItem(
                        selected = showClientReactivationScreen,
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            showClientReactivationScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_client_reactivation),
                                fontWeight = if (showClientReactivationScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_reactivation")
                    )

                    // Grupo 3: Mi negocio (Solo dueño y admin / superusuario)
                    if (isManager) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            color = brand.border
                        )

                        DrawerGroupHeader(
                            title = stringResource(R.string.drawer_section_mi_negocio),
                            modifier = Modifier.testTag("drawer_section_mi_negocio")
                        )

                        NavigationDrawerItem(
                            selected = showDailyClosingScreen,
                            onClick = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showDailyClosingScreen = true
                                coroutineScope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_daily_closing),
                                    fontWeight = if (showDailyClosingScreen) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("nav_tab_daily_closing")
                        )

                        NavigationDrawerItem(
                            selected = showExpensesCashScreen,
                            onClick = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showExpensesCashScreen = true
                                coroutineScope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.PointOfSale, contentDescription = null) },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_expenses_cash),
                                    fontWeight = if (showExpensesCashScreen) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("nav_tab_expenses_cash")
                        )

                        val dashboardSelected = !isSubScreenSelected && currentTab == KazitaNavTab.DASHBOARD
                        NavigationDrawerItem(
                            selected = dashboardSelected,
                            onClick = { selectRootTab(KazitaNavTab.DASHBOARD) },
                            icon = { Icon(KazitaNavTab.DASHBOARD.icon, contentDescription = null) },
                            label = {
                                Text(
                                    text = KazitaNavTab.DASHBOARD.label,
                                    fontWeight = if (dashboardSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("nav_tab_dashboard")
                        )

                        NavigationDrawerItem(
                            selected = showDiscountCodesScreen,
                            onClick = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showDiscountCodesScreen = true
                                coroutineScope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null) },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_discount_codes),
                                    fontWeight = if (showDiscountCodesScreen) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("nav_tab_discount_codes")
                        )

                        NavigationDrawerItem(
                            selected = showCommissionsScreen,
                            onClick = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showCommissionsScreen = true
                                coroutineScope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.Payments, contentDescription = null) },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_commissions_manager),
                                    fontWeight = if (showCommissionsScreen) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("nav_tab_commissions")
                        )

                        NavigationDrawerItem(
                            selected = showTrashScreen,
                            onClick = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showTrashScreen = true
                                coroutineScope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.DeleteSweep, contentDescription = null) },
                            label = {
                                Text(
                                    text = stringResource(R.string.trash_drawer_label),
                                    fontWeight = if (showTrashScreen) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("nav_tab_trash")
                        )
                    }

                    NavigationDrawerItem(
                        selected = showGiftCardsScreen,
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            showGiftCardsScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.gift_cards_drawer_label),
                                fontWeight = if (showGiftCardsScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_gift_cards")
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        color = brand.border
                    )

                    // Grupo 4: Cuenta
                    DrawerGroupHeader(
                        title = stringResource(R.string.drawer_section_cuenta),
                        modifier = Modifier.testTag("drawer_section_cuenta")
                    )

                    if (!isManager) {
                        NavigationDrawerItem(
                            selected = showCommissionsScreen,
                            onClick = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showCommissionsScreen = true
                                coroutineScope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.Payments, contentDescription = null) },
                            label = {
                                Text(
                                    text = stringResource(R.string.nav_commissions_seller),
                                    fontWeight = if (showCommissionsScreen) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("nav_tab_commissions")
                        )
                    }

                    val settingsLabel = if (isManager) "Ajustes de Tienda" else "Mi Perfil y Preferencias"
                    val settingsIcon = if (isManager) Icons.Default.Settings else Icons.Default.Person
                    NavigationDrawerItem(
                        selected = showSettingsScreen && !showHelpScreen && !showDailyClosingScreen &&
                            !showAccountsReceivableScreen && !showClientReactivationScreen &&
                            !showExpensesCashScreen && !showSocialPostScreen && !showDiscountCodesScreen &&
                            !showPromotionsScreen && !showCommissionsScreen && !showQrPosterScreen && !showStoreCardScreen && !showTrashScreen && !showBrandingScreen && !showPaymentInfoScreen && !showPaymentMethodsScreen && !showGiftCardsScreen,
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            showSettingsScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(settingsIcon, contentDescription = null) },
                        label = {
                            Text(
                                text = settingsLabel,
                                fontWeight = if (showSettingsScreen && !showHelpScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_settings")
                    )

                    NavigationDrawerItem(
                        selected = showHelpScreen,
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            showHelpScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.AutoMirrored.Filled.Help, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_help),
                                fontWeight = if (showHelpScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_help")
                    )

                    if (currentUser.role == KazitaRole.SUPERUSER) {
                        NavigationDrawerItem(
                            selected = false,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                viewModel.backToSuperuserMasterPanel()
                            },
                            icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                            label = { Text("Panel Superusuario", fontWeight = FontWeight.SemiBold) },
                            badge = if (pendingSolicitudesCount > 0) {
                                {
                                    Badge(
                                        containerColor = CoralVibrant,
                                        contentColor = Color.White,
                                        modifier = Modifier.testTag("drawer_superuser_pending_badge")
                                    ) {
                                        Text(
                                            text = pendingSolicitudesCount.toString(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else null,
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("drawer_superuser_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            showLogoutConfirmDialog = true
                        },
                        icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = brand.errorRed) },
                        label = {
                            Text(
                                text = "Cerrar sesión",
                                color = brand.errorRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("drawer_logout_button")
                    )
                }
    }

    val drawerScreenBody: @Composable () -> Unit = {
        val isSubScreenActive = showWhatsNewHistoryScreen || showSocialPostScreen || showDiscountCodesScreen ||
            showPromotionsScreen || showCommissionsScreen || showQrPosterScreen || showStoreCardScreen || showTrashScreen || showBrandingScreen || showPaymentInfoScreen || showPaymentMethodsScreen || showGiftCardsScreen || showHelpScreen || showDailyClosingScreen ||
            showAccountsReceivableScreen || showClientReactivationScreen || showExpensesCashScreen || showSettingsScreen
        val activeScreenTitle = when {
            showWhatsNewHistoryScreen -> stringResource(R.string.whats_new_history_title)
            showSocialPostScreen -> stringResource(R.string.social_post_screen_title)
            showPromotionsScreen -> stringResource(R.string.promotions_screen_title)
            showDiscountCodesScreen -> stringResource(R.string.discount_codes_screen_title)
            showCommissionsScreen -> if (isManager) {
                stringResource(R.string.commissions_screen_title_manager)
            } else {
                stringResource(R.string.commissions_screen_title_seller)
            }
            showQrPosterScreen -> stringResource(R.string.qr_poster_title)
            showStoreCardScreen -> stringResource(R.string.store_card_title)
            showTrashScreen -> stringResource(R.string.trash_title)
            showBrandingScreen -> stringResource(R.string.branding_title)
            showPaymentInfoScreen -> stringResource(R.string.quick_pay_settings_title)
            showPaymentMethodsScreen -> stringResource(R.string.payment_methods_settings_title)
            showGiftCardsScreen -> stringResource(R.string.gift_cards_screen_title)
            showHelpScreen -> stringResource(R.string.help_screen_title)
            showDailyClosingScreen -> stringResource(R.string.closing_screen_title)
            showAccountsReceivableScreen -> stringResource(R.string.receivables_screen_title)
            showClientReactivationScreen -> stringResource(R.string.reactivation_screen_title)
            showExpensesCashScreen -> stringResource(R.string.expenses_cash_screen_title)
            showSettingsScreen -> if (isManager) {
                stringResource(R.string.settings_screen_owner_title)
            } else {
                stringResource(R.string.settings_screen_seller_title)
            }
            else -> when (currentTab) {
                KazitaNavTab.DASHBOARD -> stringResource(R.string.dashboard_screen_title)
                KazitaNavTab.STOCK -> stringResource(R.string.stock_screen_title)
                KazitaNavTab.NEW_SALE -> stringResource(R.string.new_sale_screen_title)
                KazitaNavTab.CATALOG -> stringResource(R.string.catalog_screen_title)
                KazitaNavTab.PRE_ORDERS -> when (preOrderSection) {
                    PreOrderSectionTab.CLIENTS -> stringResource(R.string.clients_screen_title)
                    PreOrderSectionTab.WAITLIST -> stringResource(R.string.waitlist_title)
                    PreOrderSectionTab.PREORDERS -> stringResource(R.string.pre_orders_screen_title)
                }
            }
        }
        val handleHeaderBack: () -> Unit = {
            when {
                showWhatsNewHistoryScreen -> showWhatsNewHistoryScreen = false
                showSocialPostScreen -> {
                    showSocialPostScreen = false
                    socialPostPreselectedIds = emptyList()
                }
                showPromotionsScreen -> showPromotionsScreen = false
                showDiscountCodesScreen -> showDiscountCodesScreen = false
                showCommissionsScreen -> showCommissionsScreen = false
                showQrPosterScreen -> showQrPosterScreen = false
                showStoreCardScreen -> showStoreCardScreen = false
                showTrashScreen -> showTrashScreen = false
                showBrandingScreen -> showBrandingScreen = false
                showPaymentInfoScreen -> showPaymentInfoScreen = false
                showPaymentMethodsScreen -> showPaymentMethodsScreen = false
                showGiftCardsScreen -> showGiftCardsScreen = false
                showHelpScreen -> showHelpScreen = false
                showSettingsScreen -> {
                    showSettingsScreen = false
                    settingsInitialFocus = SettingsInitialFocus.DEFAULT
                }
                showDailyClosingScreen -> showDailyClosingScreen = false
                showAccountsReceivableScreen -> {
                    showAccountsReceivableScreen = false
                    openReceivablesOnInstallments = false
                }
                showClientReactivationScreen -> showClientReactivationScreen = false
                showExpensesCashScreen -> showExpensesCashScreen = false
            }
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            containerColor = brand.background,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(
                            bottom = if (currentTab == KazitaNavTab.NEW_SALE && !isSubScreenActive) 84.dp else 0.dp
                        )
                )
            },
            floatingActionButton = {
                val showSellFab = !isSubScreenActive &&
                    currentTab != KazitaNavTab.NEW_SALE &&
                    !(currentTab == KazitaNavTab.STOCK && stockInSelectionMode)
                if (showSellFab) {
                    val horizontalOffset = if (currentTab == KazitaNavTab.STOCK && isManager) 72.dp else 0.dp
                    ExtendedFloatingActionButton(
                        onClick = {
                            userHasManuallyNavigated = true
                            clearSubScreens()
                            currentTabName = KazitaNavTab.NEW_SALE.name
                        },
                        containerColor = brand.accent,
                        contentColor = brand.onAccent,
                        icon = { Icon(Icons.Default.AddShoppingCart, contentDescription = null) },
                        text = {
                            Text(
                                text = stringResource(R.string.global_sell_fab_label),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(end = horizontalOffset)
                            .testTag("global_sell_fab")
                    )
                }
            },
            topBar = {
                KazitaTopHeader(
                    store = activeStore,
                    role = currentUser.role,
                    screenTitle = activeScreenTitle,
                    onOpenMenu = if (isSubScreenActive || usePermanentDrawer) null else {
                        { coroutineScope.launch { drawerState.open() } }
                    },
                    onBack = if (isSubScreenActive) handleHeaderBack else null
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isOffline || isShowingCachedData) {
                    Surface(
                        color = StockAmber.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StockAmber.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_banner_container")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isOffline) {
                                Surface(
                                    color = StockAmberTextLight,
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.testTag("offline_status_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                        Text(
                                            text = stringResource(R.string.offline_status_chip),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (isShowingCachedData) {
                                Text(
                                    text = stringResource(R.string.offline_cached_data_banner),
                                    color = brand.textPrimary,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("offline_cached_data_banner")
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (showWhatsNewHistoryScreen) {
                        WhatsNewHistoryScreen(
                            versions = whatsNewHistoryVersions,
                            userRole = currentUser.role,
                            onTryDestination = { dest ->
                                navigateFromWhatsNew(dest, currentUser.role, isPreview = false)
                            },
                            onBack = { showWhatsNewHistoryScreen = false }
                        )
                    } else if (showSocialPostScreen) {
                        SocialPostScreen(
                            viewModel = viewModel,
                            preselectedProductIds = socialPostPreselectedIds,
                            onOpenBranding = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showBrandingScreen = true
                            },
                            onBack = {
                                showSocialPostScreen = false
                                socialPostPreselectedIds = emptyList()
                            }
                        )
                    } else if (showPromotionsScreen) {
                        PromotionsScreen(
                            viewModel = viewModel,
                            onBack = { showPromotionsScreen = false }
                        )
                    } else if (showDiscountCodesScreen) {
                        DiscountCodesScreen(
                            viewModel = viewModel,
                            onBack = { showDiscountCodesScreen = false }
                        )
                    } else if (showCommissionsScreen) {
                        CommissionsScreen(
                            viewModel = viewModel,
                            onBack = { showCommissionsScreen = false }
                        )
                    } else if (showQrPosterScreen) {
                        StoreQrPosterScreen(
                            viewModel = viewModel
                        )
                    } else if (showStoreCardScreen) {
                        StoreCardScreen(
                            viewModel = viewModel,
                            onBack = { showStoreCardScreen = false }
                        )
                    } else if (showTrashScreen && isManager) {
                        TrashScreen(
                            viewModel = viewModel,
                            onBack = { showTrashScreen = false }
                        )
                    } else if (showBrandingScreen) {
                        BrandingScreen(
                            viewModel = viewModel,
                            onBack = { showBrandingScreen = false }
                        )
                    } else if (showPaymentInfoScreen) {
                        StorePaymentInfoSettingsScreen(
                            viewModel = viewModel,
                            onBack = { showPaymentInfoScreen = false }
                        )
                    } else if (showPaymentMethodsScreen) {
                        PaymentMethodsSettingsScreen(
                            viewModel = viewModel,
                            onBack = { showPaymentMethodsScreen = false }
                        )
                    } else if (showGiftCardsScreen) {
                        GiftCardsScreen(
                            viewModel = viewModel,
                            onBack = { showGiftCardsScreen = false }
                        )
                    } else if (showHelpScreen) {
                        KazitaHelpScreen(
                            superuserWhatsapp = superuserWhatsapp,
                            storeName = activeStore?.name.orEmpty(),
                            userEmail = currentUser.email,
                            hasWhatsNewHistory = whatsNewHistoryVersions.isNotEmpty(),
                            onOpenWhatsNewHistory = { showWhatsNewHistoryScreen = true },
                            onBack = { showHelpScreen = false }
                        )
                    } else if (showDailyClosingScreen) {
                        DailyClosingScreen(
                            viewModel = viewModel,
                            onBack = { showDailyClosingScreen = false }
                        )
                    } else if (showAccountsReceivableScreen) {
                        AccountsReceivableScreen(
                            viewModel = viewModel,
                            initialShowInstallments = openReceivablesOnInstallments,
                            onBack = {
                                showAccountsReceivableScreen = false
                                openReceivablesOnInstallments = false
                            }
                        )
                    } else if (showClientReactivationScreen) {
                        ClientReactivationScreen(
                            viewModel = viewModel,
                            onBack = { showClientReactivationScreen = false }
                        )
                    } else if (showExpensesCashScreen && isManager) {
                        ExpensesAndCashScreen(
                            viewModel = viewModel,
                            onBack = { showExpensesCashScreen = false }
                        )
                    } else if (showSettingsScreen) {
                        StoreSettingsScreen(
                            viewModel = viewModel,
                            initialFocus = settingsInitialFocus,
                            onConsumeInitialFocus = { settingsInitialFocus = SettingsInitialFocus.DEFAULT },
                            onOpenQrPoster = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showQrPosterScreen = true
                            },
                            onOpenStoreCard = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showStoreCardScreen = true
                            },
                            onOpenBranding = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showBrandingScreen = true
                            },
                            onOpenPaymentInfo = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showPaymentInfoScreen = true
                            },
                            onOpenPaymentMethods = {
                                userHasManuallyNavigated = true
                                clearSubScreens()
                                showPaymentMethodsScreen = true
                            }
                        )
                    } else {
                        when (currentTab) {
                            KazitaNavTab.DASHBOARD -> StoreDashboardScreen(
                                viewModel = viewModel,
                                onNavigateNewSale = {
                                    userHasManuallyNavigated = true
                                    currentTabName = KazitaNavTab.NEW_SALE.name
                                },
                                onNavigateLiveCatalog = {
                                    userHasManuallyNavigated = true
                                    currentTabName = KazitaNavTab.CATALOG.name
                                },
                                onNavigateStock = {
                                    userHasManuallyNavigated = true
                                    currentTabName = KazitaNavTab.STOCK.name
                                },
                                onNavigatePreOrders = {
                                    userHasManuallyNavigated = true
                                    openedViaStandaloneClients = false
                                    preOrderSectionName = PreOrderSectionTab.PREORDERS.name
                                    currentTabName = KazitaNavTab.PRE_ORDERS.name
                                },
                                onNavigateSettings = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    showSettingsScreen = true
                                },
                                onNavigateAddSeller = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    settingsInitialFocus = SettingsInitialFocus.ADD_SELLER
                                    showSettingsScreen = true
                                },
                                onNavigateAccountsReceivable = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    showAccountsReceivableScreen = true
                                },
                                onNavigateInstallments = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    openReceivablesOnInstallments = true
                                    showAccountsReceivableScreen = true
                                },
                                onNavigateSocialPost = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    socialPostPreselectedIds = emptyList()
                                    showSocialPostScreen = true
                                },
                                onNavigateWaitlist = {
                                    userHasManuallyNavigated = true
                                    openedViaStandaloneClients = false
                                    preOrderSectionName = PreOrderSectionTab.WAITLIST.name
                                    currentTabName = KazitaNavTab.PRE_ORDERS.name
                                }
                            )
                            KazitaNavTab.STOCK -> StockManagementScreen(
                                viewModel = viewModel,
                                onCreateSocialPost = { ids ->
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    socialPostPreselectedIds = ids
                                    showSocialPostScreen = true
                                },
                                onSelectionModeChanged = { stockInSelectionMode = it }
                            )
                            KazitaNavTab.NEW_SALE -> NewSaleScreen(
                                viewModel = viewModel,
                                onSaleCompleted = {
                                    userHasManuallyNavigated = true
                                    currentTabName = resolvedStartTab.name
                                },
                                isExpandedCounterMode = (widthClass == KazitaWindowWidthClass.EXPANDED),
                                onCartActiveChanged = { saleCartActive = it }
                            )
                            KazitaNavTab.CATALOG -> LiveCatalogScreen(
                                viewModel = viewModel,
                                onOpenSettings = {
                                    userHasManuallyNavigated = true
                                    showSettingsScreen = true
                                },
                                onNavigateSocialPost = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    socialPostPreselectedIds = emptyList()
                                    showSocialPostScreen = true
                                },
                                onOpenQrPoster = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    showQrPosterScreen = true
                                },
                                onOpenStoreCard = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    showStoreCardScreen = true
                                },
                                onOpenBranding = {
                                    userHasManuallyNavigated = true
                                    clearSubScreens()
                                    showBrandingScreen = true
                                }
                            )
                            KazitaNavTab.PRE_ORDERS -> PreOrdersScreen(
                                viewModel = viewModel,
                                activeSection = preOrderSection,
                                standaloneClientsMode = openedViaStandaloneClients && preOrderSection == PreOrderSectionTab.CLIENTS,
                                onSelectSection = {
                                    openedViaStandaloneClients = false
                                    preOrderSectionName = it.name
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (usePermanentDrawer) {
        PermanentNavigationDrawer(
            drawerContent = {
                PermanentDrawerSheet(
                    drawerContainerColor = brand.surface,
                    drawerContentColor = brand.textPrimary,
                    modifier = Modifier
                        .width(280.dp)
                        .testTag("permanent_navigation_drawer")
                ) {
                    drawerSheetBody()
                }
            }
        ) {
            drawerScreenBody()
        }
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = brand.surface,
                    drawerContentColor = brand.textPrimary,
                    modifier = Modifier
                        .widthIn(max = 310.dp)
                        .testTag("navigation_drawer_sheet")
                ) {
                    drawerSheetBody()
                }
            }
        ) {
            drawerScreenBody()
        }
    }

    if (showLogoutConfirmDialog) {
        KazitaLogoutConfirmDialog(
            onDismiss = { showLogoutConfirmDialog = false },
            onConfirmLogout = {
                showLogoutConfirmDialog = false
                viewModel.logout()
            }
        )
    }

    if (showOnboardingTour) {
        OnboardingTourOverlay(
            onCompleteOrSkip = { viewModel.completeOrSkipOnboardingTour() }
        )
    }

    val isSubScreenOpenNow = showWhatsNewHistoryScreen || showSocialPostScreen || showDiscountCodesScreen ||
        showPromotionsScreen || showCommissionsScreen || showQrPosterScreen || showStoreCardScreen || showTrashScreen || showBrandingScreen || showPaymentInfoScreen || showPaymentMethodsScreen || showGiftCardsScreen || showHelpScreen || showDailyClosingScreen ||
        showAccountsReceivableScreen || showClientReactivationScreen || showExpensesCashScreen || showSettingsScreen
    val isInSaleWithCart = !isSubScreenOpenNow && currentTab == KazitaNavTab.NEW_SALE && saleCartActive
    val activeWhatsNewOverlay = whatsNewPreviewPresentation ?: whatsNewSheetPresentation?.takeIf {
        !showOnboardingTour &&
            !isActiveStoreBlocked &&
            gate !is AppUpdateGateState.MandatoryBlocked &&
            !isInSaleWithCart
    }
    activeWhatsNewOverlay?.let { presentation ->
        WhatsNewModalOverlay(
            presentation = presentation,
            onDismiss = {
                if (presentation.isPreview) viewModel.dismissWhatsNewPreview() else viewModel.dismissWhatsNewSheet()
            },
            onTryDestination = { dest ->
                navigateFromWhatsNew(dest, presentation.targetRole, presentation.isPreview)
            },
            onSeeAll = { openWhatsNewHistoryFromModal(presentation.isPreview) }
        )
    }

    AnnouncementGateDialogOverlay(
        gateState = gate,
        onDismiss = { viewModel.dismissAnnouncement(it) },
        highlights = userHighlights
    )

    val pendingWhatsappOrderText by viewModel.pendingWhatsappOrderText.collectAsState()
    if (!pendingWhatsappOrderText.isNullOrBlank() &&
        !showOnboardingTour &&
        !isActiveStoreBlocked &&
        gate !is AppUpdateGateState.MandatoryBlocked
    ) {
        WhatsappOrderReviewDialog(
            rawText = pendingWhatsappOrderText!!,
            viewModel = viewModel,
            onDismiss = { viewModel.dismissWhatsappOrderReview() },
            onSalePrepared = {
                userHasManuallyNavigated = true
                clearSubScreens()
                currentTabName = KazitaNavTab.NEW_SALE.name
            },
            onPreOrderCreated = {
                userHasManuallyNavigated = true
                clearSubScreens()
                openedViaStandaloneClients = false
                preOrderSectionName = PreOrderSectionTab.PREORDERS.name
                currentTabName = KazitaNavTab.PRE_ORDERS.name
            },
            onWaitlistAdded = {
                userHasManuallyNavigated = true
                clearSubScreens()
                openedViaStandaloneClients = false
                preOrderSectionName = PreOrderSectionTab.WAITLIST.name
                currentTabName = KazitaNavTab.PRE_ORDERS.name
            }
        )
    }

    val lastCompletedReturn by viewModel.lastCompletedReturn.collectAsState()
    lastCompletedReturn?.let { completedReturn ->
        ReturnReceiptShareDialog(
            returnRecord = completedReturn,
            storeName = activeStore?.name.orEmpty(),
            kazitaBrandHidden = activeStore?.kazitaBrandHidden ?: false,
            onDismiss = { viewModel.clearLastCompletedReturn() }
        )
    }
}

@Composable
private fun OnboardingTourOverlay(
    onCompleteOrSkip: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }

    BackHandler {
        onCompleteOrSkip()
    }

    val slideIcon = when (stepIndex) {
        0 -> Icons.Default.Storefront
        1 -> Icons.Default.Inventory2
        else -> Icons.Default.Share
    }
    val slideTitle = when (stepIndex) {
        0 -> stringResource(R.string.onboarding_slide1_title)
        1 -> stringResource(R.string.onboarding_slide2_title)
        else -> stringResource(R.string.onboarding_slide3_title)
    }
    val slideBody = when (stepIndex) {
        0 -> stringResource(R.string.onboarding_slide1_body)
        1 -> stringResource(R.string.onboarding_slide2_body)
        else -> stringResource(R.string.onboarding_slide3_body)
    }

    Surface(
        color = brand.background,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("onboarding_tour_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.onboarding_step_indicator, stepIndex + 1),
                    color = brand.textMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("onboarding_step_indicator")
                )
                TextButton(
                    onClick = onCompleteOrSkip,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        color = brand.primaryContent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.2.dp, brand.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(brand.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = slideIcon,
                            contentDescription = null,
                            tint = brand.primaryContent,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Text(
                        text = slideTitle,
                        color = brand.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("onboarding_slide_title")
                    )
                    Text(
                        text = slideBody,
                        color = brand.textSecondary,
                        fontSize = 14.5.sp,
                        lineHeight = 21.sp,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (idx in 0..2) {
                            Box(
                                modifier = Modifier
                                    .size(if (idx == stepIndex) 10.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == stepIndex) brand.accent else brand.border)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (stepIndex > 0) {
                    OutlinedButton(
                        onClick = { stepIndex -= 1 },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("onboarding_prev_button")
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_prev),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Button(
                    onClick = {
                        if (stepIndex < 2) {
                            stepIndex += 1
                        } else {
                            onCompleteOrSkip()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag(if (stepIndex < 2) "onboarding_next_button" else "onboarding_finish_button")
                ) {
                    Text(
                        text = if (stepIndex < 2) {
                            stringResource(R.string.onboarding_next)
                        } else {
                            stringResource(R.string.onboarding_finish)
                        },
                        color = brand.onAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun KazitaHelpScreen(
    superuserWhatsapp: String,
    storeName: String,
    userEmail: String,
    hasWhatsNewHistory: Boolean,
    onOpenWhatsNewHistory: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val faqs = listOf(
        stringResource(R.string.help_faq_1_q) to stringResource(R.string.help_faq_1_a),
        stringResource(R.string.help_faq_2_q) to stringResource(R.string.help_faq_2_a),
        stringResource(R.string.help_faq_3_q) to stringResource(R.string.help_faq_3_a),
        stringResource(R.string.help_faq_4_q) to stringResource(R.string.help_faq_4_a),
        stringResource(R.string.help_faq_5_q) to stringResource(R.string.help_faq_5_a)
    )
    var expandedIndex by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.background)
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("help_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.help_screen_subtitle),
            color = brand.textMuted,
            fontSize = 12.5.sp
        )

        if (hasWhatsNewHistory) {
            Card(
                onClick = onOpenWhatsNewHistory,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.2.dp, brand.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_whats_new_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(brand.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = brand.primaryContent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.help_whats_new_card_title),
                            color = brand.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = stringResource(R.string.help_whats_new_card_subtitle),
                            color = brand.textMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        faqs.forEachIndexed { idx, (question, answer) ->
            val isExpanded = expandedIndex == idx
            Card(
                onClick = { expandedIndex = if (isExpanded) -1 else idx },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = brand.surface),
                border = BorderStroke(1.dp, if (isExpanded) brand.primary else brand.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_faq_card_$idx")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = question,
                            color = brand.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = brand.primaryContent
                        )
                    }
                    if (isExpanded) {
                        Text(
                            text = answer,
                            color = brand.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }

        val cleanDigits = sanitizeWhatsappNumber(superuserWhatsapp)
        if (hasValidWhatsappNumber(cleanDigits)) {
            Button(
                onClick = {
                    val msg = "¡Hola! 😊 Necesito ayuda con Kazita" +
                        (if (storeName.isNotBlank()) " en *$storeName*" else "") +
                        (if (userEmail.isNotBlank()) " ($userEmail)" else "") + "."
                    val encoded = java.net.URLEncoder.encode(msg, "UTF-8").replace("+", "%20")
                    openSafeExternalUrl(context, "https://wa.me/$cleanDigits?text=$encoded")
                },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("help_talk_admin_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.help_talk_admin_button),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DrawerGroupHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val brand = LocalKazitaBrand.current
    Text(
        text = title.uppercase(),
        color = brand.textMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 16.dp, top = 6.dp, bottom = 4.dp)
    )
}

