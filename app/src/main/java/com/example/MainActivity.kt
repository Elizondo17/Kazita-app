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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppUpdateGateState
import com.example.data.model.KazitaPalettes
import com.example.data.model.KazitaRole
import com.example.ui.components.AnnouncementGateDialogOverlay
import com.example.ui.components.KazitaTopHeader
import com.example.ui.components.MandatoryUpdateBlockingScreen
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LiveCatalogScreen
import com.example.ui.screens.NewSaleScreen
import com.example.ui.screens.PendingReviewScreen
import com.example.ui.screens.PlanBlockedScreen
import com.example.ui.screens.PreOrdersScreen
import com.example.ui.screens.StockManagementScreen
import com.example.ui.screens.StoreDashboardScreen
import com.example.ui.screens.StoreSettingsScreen
import com.example.ui.screens.SuperuserMasterScreen
import com.example.service.KazitaExpiryCheckWorker
import com.example.service.KazitaNotificationHelper
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.KazitaTheme
import com.example.ui.theme.LocalKazitaBrand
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { com.google.firebase.FirebaseApp.initializeApp(this) }
        pendingDeepLinkDestination = intent?.getStringExtra(KazitaNotificationHelper.EXTRA_OPEN_DESTINATION)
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
                    onConsumeDeepLink = { pendingDeepLinkDestination = null }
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
    }
}

@Composable
fun KazitaAppRoot(
    viewModel: KazitaViewModel,
    deepLinkDestination: String? = null,
    onConsumeDeepLink: () -> Unit = {}
) {
    val context = LocalContext.current
    val session by viewModel.sessionUser.collectAsState()
    val activeStore by viewModel.activeStore.collectAsState()
    val showMasterPanel by viewModel.showSuperuserMasterPanel.collectAsState()
    val isActiveStoreBlocked by viewModel.isActiveStoreBlocked.collectAsState()
    val activeUpdateGate by viewModel.activeUpdateGate.collectAsState()
    val pendingSolicitudesCount by viewModel.pendingSolicitudesCount.collectAsState()
    val feedback by viewModel.actionFeedback.collectAsState()
    val brand = LocalKazitaBrand.current

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var currentTabName by rememberSaveable { mutableStateOf(KazitaNavTab.DASHBOARD.name) }
    val currentTab = runCatching { KazitaNavTab.valueOf(currentTabName) }.getOrDefault(KazitaNavTab.DASHBOARD)
    var showSettingsScreen by rememberSaveable { mutableStateOf(false) }

    val sessionRouteKey = "${session?.uid.orEmpty()}|${session?.role?.name.orEmpty()}|${session?.activeStoreId.orEmpty()}|$showMasterPanel"
    var lastSessionRouteKey by rememberSaveable { mutableStateOf(sessionRouteKey) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        viewModel.refreshClock()
        viewModel.trySilentCloudSignIn()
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
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(sessionRouteKey) {
        if (lastSessionRouteKey != sessionRouteKey) {
            lastSessionRouteKey = sessionRouteKey
            showSettingsScreen = false
            currentTabName = KazitaNavTab.DASHBOARD.name
            if (drawerState.isOpen) {
                drawerState.close()
            }
        }
    }

    val gate = activeUpdateGate
    if (gate is AppUpdateGateState.MandatoryBlocked) {
        MandatoryUpdateBlockingScreen(announcement = gate.announcement)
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
            onDismiss = { viewModel.dismissAnnouncement(it) }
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
            onDismiss = { viewModel.dismissAnnouncement(it) }
        )
        return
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
            onDismiss = { viewModel.dismissAnnouncement(it) }
        )
        return
    }

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    BackHandler(enabled = !drawerState.isOpen && (showSettingsScreen || currentTab != KazitaNavTab.DASHBOARD)) {
        if (showSettingsScreen) {
            showSettingsScreen = false
        } else {
            currentTabName = KazitaNavTab.DASHBOARD.name
        }
    }

    BackHandler(enabled = !drawerState.isOpen && currentUser.role == KazitaRole.SUPERUSER && !showMasterPanel && !showSettingsScreen && currentTab == KazitaNavTab.DASHBOARD) {
        viewModel.backToSuperuserMasterPanel()
    }

    val isManager = currentUser.role.isStoreManager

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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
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
                                    Text(
                                        text = currentUser.displayName.ifBlank { currentUser.email },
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

                    KazitaNavTab.entries.forEach { tab ->
                        val selected = !showSettingsScreen && currentTab == tab
                        NavigationDrawerItem(
                            selected = selected,
                            onClick = {
                                showSettingsScreen = false
                                currentTabName = tab.name
                                coroutineScope.launch { drawerState.close() }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = drawerItemColors,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = brand.border
                    )

                    val settingsLabel = if (isManager) "Ajustes de Tienda" else "Mi Perfil y Preferencias"
                    val settingsIcon = if (isManager) Icons.Default.Settings else Icons.Default.Person
                    NavigationDrawerItem(
                        selected = showSettingsScreen,
                        onClick = {
                            showSettingsScreen = true
                            coroutineScope.launch { drawerState.close() }
                        },
                        icon = { Icon(settingsIcon, contentDescription = null) },
                        label = {
                            Text(
                                text = settingsLabel,
                                fontWeight = if (showSettingsScreen) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("nav_tab_settings")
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

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        color = brand.border
                    )

                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            viewModel.logout()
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
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            containerColor = brand.background,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                KazitaTopHeader(
                    store = activeStore,
                    role = currentUser.role,
                    onOpenMenu = {
                        coroutineScope.launch { drawerState.open() }
                    },
                    onOpenSettings = null,
                    onBackToSuperuserPanel = if (currentUser.role == KazitaRole.SUPERUSER) {
                        { viewModel.backToSuperuserMasterPanel() }
                    } else null,
                    onLogout = { viewModel.logout() }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showSettingsScreen) {
                    StoreSettingsScreen(viewModel = viewModel)
                } else {
                    when (currentTab) {
                        KazitaNavTab.DASHBOARD -> StoreDashboardScreen(
                            viewModel = viewModel,
                            onNavigateNewSale = { currentTabName = KazitaNavTab.NEW_SALE.name },
                            onNavigateLiveCatalog = { currentTabName = KazitaNavTab.CATALOG.name },
                            onNavigateStock = { currentTabName = KazitaNavTab.STOCK.name },
                            onNavigatePreOrders = { currentTabName = KazitaNavTab.PRE_ORDERS.name }
                        )
                        KazitaNavTab.STOCK -> StockManagementScreen(viewModel = viewModel)
                        KazitaNavTab.NEW_SALE -> NewSaleScreen(
                            viewModel = viewModel,
                            onSaleCompleted = { currentTabName = KazitaNavTab.DASHBOARD.name }
                        )
                        KazitaNavTab.CATALOG -> LiveCatalogScreen(
                            viewModel = viewModel,
                            onOpenSettings = { showSettingsScreen = true }
                        )
                        KazitaNavTab.PRE_ORDERS -> PreOrdersScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }

    AnnouncementGateDialogOverlay(
        gateState = gate,
        onDismiss = { viewModel.dismissAnnouncement(it) }
    )
}
