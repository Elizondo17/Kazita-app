package com.example

import android.Manifest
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
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppUpdateGateState
import com.example.data.model.KazitaPalettes
import com.example.data.model.KazitaRole
import com.example.ui.components.AnnouncementGateDialogOverlay
import com.example.ui.components.KazitaTopHeader
import com.example.ui.components.MandatoryUpdateBlockingScreen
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
import com.example.ui.theme.KazitaTheme
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.theme.resolveIsDarkTheme
import com.example.ui.viewmodel.KazitaViewModel

enum class KazitaNavTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Resumen", Icons.Default.Dashboard),
    STOCK("Stock", Icons.Default.Inventory2),
    NEW_SALE("Vender", Icons.Default.AddShoppingCart),
    CATALOG("Catálogo", Icons.Default.Share),
    PRE_ORDERS("Encargos", Icons.Default.BookmarkAdded)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { com.google.firebase.FirebaseApp.initializeApp(this) }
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
                KazitaAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun KazitaAppRoot(viewModel: KazitaViewModel) {
    val context = LocalContext.current
    val session by viewModel.sessionUser.collectAsState()
    val activeStore by viewModel.activeStore.collectAsState()
    val showMasterPanel by viewModel.showSuperuserMasterPanel.collectAsState()
    val isActiveStoreBlocked by viewModel.isActiveStoreBlocked.collectAsState()
    val activeUpdateGate by viewModel.activeUpdateGate.collectAsState()
    val feedback by viewModel.actionFeedback.collectAsState()
    val brand = LocalKazitaBrand.current

    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(KazitaNavTab.DASHBOARD) }
    var showSettingsScreen by remember { mutableStateOf(false) }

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

    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(session?.role, session?.activeStoreId, showMasterPanel) {
        showSettingsScreen = false
        currentTab = KazitaNavTab.DASHBOARD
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

    BackHandler(enabled = showSettingsScreen || currentTab != KazitaNavTab.DASHBOARD) {
        if (showSettingsScreen) {
            showSettingsScreen = false
        } else {
            currentTab = KazitaNavTab.DASHBOARD
        }
    }

    BackHandler(enabled = currentUser.role == KazitaRole.SUPERUSER && !showMasterPanel && !showSettingsScreen && currentTab == KazitaNavTab.DASHBOARD) {
        viewModel.backToSuperuserMasterPanel()
    }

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
                onOpenSettings = {
                    showSettingsScreen = !showSettingsScreen
                },
                onBackToSuperuserPanel = if (currentUser.role == KazitaRole.SUPERUSER) {
                    { viewModel.backToSuperuserMasterPanel() }
                } else null,
                onLogout = { viewModel.logout() }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = brand.surface,
                tonalElevation = 4.dp
            ) {
                KazitaNavTab.entries.forEach { tab ->
                    val selected = !showSettingsScreen && currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            showSettingsScreen = false
                            currentTab = tab
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = brand.primaryContent,
                            selectedTextColor = brand.primaryContent,
                            indicatorColor = brand.primary.copy(alpha = if (brand.isDark) 0.28f else 0.14f),
                            unselectedIconColor = brand.textMuted,
                            unselectedTextColor = brand.textMuted
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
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
                        onNavigateNewSale = { currentTab = KazitaNavTab.NEW_SALE },
                        onNavigateLiveCatalog = { currentTab = KazitaNavTab.CATALOG },
                        onNavigateStock = { currentTab = KazitaNavTab.STOCK },
                        onNavigatePreOrders = { currentTab = KazitaNavTab.PRE_ORDERS }
                    )
                    KazitaNavTab.STOCK -> StockManagementScreen(viewModel = viewModel)
                    KazitaNavTab.NEW_SALE -> NewSaleScreen(
                        viewModel = viewModel,
                        onSaleCompleted = { currentTab = KazitaNavTab.DASHBOARD }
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

    AnnouncementGateDialogOverlay(
        gateState = gate,
        onDismiss = { viewModel.dismissAnnouncement(it) }
    )
}
