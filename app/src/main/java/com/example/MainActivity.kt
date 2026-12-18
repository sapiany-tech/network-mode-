package com.example

import android.Manifest
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.data.LaunchResult
import com.example.data.NetworkModeLauncher
import com.example.ui.NetworkModeViewModel
import com.example.ui.components.AtmosphericBackground
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.DEVELOPER_FACEBOOK_URL
import com.example.ui.screens.DeviceInfoScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NetworkModeTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NetworkModeTheme {
                NetworkModeApp()
            }
        }
    }
}

private data class NavTab(
    val index: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val appTabs = listOf(
    NavTab(0, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_tab_home"),
    NavTab(1, R.string.nav_guide, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_tab_guide"),
    NavTab(2, R.string.nav_device, Icons.Rounded.Memory, Icons.Outlined.Memory, "nav_tab_device"),
    NavTab(3, R.string.nav_about, Icons.Rounded.Info, Icons.Outlined.Info, "nav_tab_about")
)

@Composable
fun NetworkModeApp(vm: NetworkModeViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current

    // Resolve active locale and RTL/LTR direction dynamically
    val targetLocale = remember(uiState.appLanguage, baseConfig) {
        when (uiState.appLanguage) {
            AppLanguage.ARABIC -> Locale("ar")
            AppLanguage.ENGLISH -> Locale("en")
            AppLanguage.SYSTEM -> {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    baseConfig.locales[0]
                } else {
                    @Suppress("DEPRECATION")
                    baseConfig.locale
                }
            }
        }
    }

    val localizedContext = remember(baseContext, targetLocale) {
        createLocalizedContext(baseContext, targetLocale)
    }

    val layoutDirection = if (targetLocale.language == "ar") {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshAll()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val phonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        vm.refreshAll()
    }

    // Back button returns to Home tab from secondary tabs
    if (uiState.selectedTab != 0) {
        BackHandler { vm.selectTab(0) }
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalLayoutDirection provides layoutDirection
    ) {
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        val msgOpenedTesting = stringResource(R.string.home_msg_opened_testing)
        val msgFallbackSettings = stringResource(R.string.home_msg_fallback_settings)
        val msgDialerOpened = stringResource(R.string.home_msg_dialer_opened)
        val msgCannotOpen = stringResource(R.string.home_msg_cannot_open)

        fun showToast(message: String) {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }

        val handleOpenNetworkMode = {
            when (NetworkModeLauncher.openNetworkMode(baseContext)) {
                LaunchResult.OPENED_TESTING_MENU -> showToast(msgOpenedTesting)
                LaunchResult.OPENED_OFFICIAL_SETTINGS -> showToast(msgFallbackSettings)
                LaunchResult.FAILED -> showToast(msgCannotOpen)
            }
        }

        val handleOpenDialerCode = {
            if (NetworkModeLauncher.openDialerCode(baseContext)) {
                showToast(msgDialerOpened)
            } else {
                showToast(msgCannotOpen)
            }
        }

        val handleOpenAirplane = {
            if (!NetworkModeLauncher.openAirplaneModeSettings(baseContext)) {
                showToast(msgCannotOpen)
            }
        }

        val handleOpenMobileSettings = {
            if (!NetworkModeLauncher.openMobileNetworkSettings(baseContext)) {
                showToast(msgCannotOpen)
            }
        }

        val handleOpenFacebook = {
            if (!NetworkModeLauncher.openExternalUrl(baseContext, DEVELOPER_FACEBOOK_URL)) {
                showToast(msgCannotOpen)
            }
        }

        AtmosphericBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp

                if (useNavRail) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        NavigationRail(
                            containerColor = NavySurface.copy(alpha = 0.90f),
                            contentColor = TextPrimary,
                            modifier = Modifier
                                .fillMaxHeight()
                                .border(0.6.dp, NavyBorder.copy(alpha = 0.5f))
                        ) {
                            appTabs.forEach { tab ->
                                val selected = uiState.selectedTab == tab.index
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab.index) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CyanGlow,
                                        selectedTextColor = CyanGlow,
                                        indicatorColor = ElectricBlue.copy(alpha = 0.24f),
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }

                        Scaffold(
                            containerColor = Color.Transparent,
                            snackbarHost = {
                                SnackbarHost(hostState = snackbarHostState) { data ->
                                    Snackbar(
                                        snackbarData = data,
                                        containerColor = NavyCard,
                                        contentColor = TextPrimary
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { innerPadding ->
                            TabContentHost(
                                selectedTab = uiState.selectedTab,
                                uiState = uiState,
                                onOpenNetworkMode = handleOpenNetworkMode,
                                onOpenDialerCode = handleOpenDialerCode,
                                onOpenAirplane = handleOpenAirplane,
                                onOpenMobileSettings = handleOpenMobileSettings,
                                onRefreshNetwork = { vm.refreshNetworkOnly() },
                                onRefreshDevice = { vm.refreshDeviceInfoOnly() },
                                onRequestPhonePermission = {
                                    phonePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                                },
                                onToggleStep = { vm.toggleStep(it) },
                                onResetSteps = { vm.resetSteps() },
                                onCopiedMessage = { showToast(it) },
                                onSelectLanguage = { vm.setAppLanguage(it) },
                                onOpenFacebook = handleOpenFacebook,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                } else {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = NavyCard,
                                    contentColor = TextPrimary
                                )
                            }
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = NavySurface.copy(alpha = 0.94f),
                                contentColor = TextPrimary,
                                tonalElevation = 0.dp,
                                modifier = Modifier
                                    .background(NavySurface.copy(alpha = 0.94f))
                                    .border(0.6.dp, NavyBorder.copy(alpha = 0.5f))
                            ) {
                                appTabs.forEach { tab ->
                                    val selected = uiState.selectedTab == tab.index
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(tab.index) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CyanGlow,
                                            selectedTextColor = CyanGlow,
                                            indicatorColor = ElectricBlue.copy(alpha = 0.24f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        TabContentHost(
                            selectedTab = uiState.selectedTab,
                            uiState = uiState,
                            onOpenNetworkMode = handleOpenNetworkMode,
                            onOpenDialerCode = handleOpenDialerCode,
                            onOpenAirplane = handleOpenAirplane,
                            onOpenMobileSettings = handleOpenMobileSettings,
                            onRefreshNetwork = { vm.refreshNetworkOnly() },
                            onRefreshDevice = { vm.refreshDeviceInfoOnly() },
                            onRequestPhonePermission = {
                                phonePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                            },
                            onToggleStep = { vm.toggleStep(it) },
                            onResetSteps = { vm.resetSteps() },
                            onCopiedMessage = { showToast(it) },
                            onSelectLanguage = { vm.setAppLanguage(it) },
                            onOpenFacebook = handleOpenFacebook,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabContentHost(
    selectedTab: Int,
    uiState: com.example.ui.MainUiState,
    onOpenNetworkMode: () -> Unit,
    onOpenDialerCode: () -> Unit,
    onOpenAirplane: () -> Unit,
    onOpenMobileSettings: () -> Unit,
    onRefreshNetwork: () -> Unit,
    onRefreshDevice: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onToggleStep: (Int) -> Unit,
    onResetSteps: () -> Unit,
    onCopiedMessage: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenFacebook: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(
            targetState = selectedTab,
            animationSpec = tween(durationMillis = 200),
            label = "tab_crossfade"
        ) { tab ->
            when (tab) {
                0 -> HomeScreen(
                    networkStatus = uiState.networkStatus,
                    onOpenNetworkMode = onOpenNetworkMode,
                    onOpenDialerCode = onOpenDialerCode,
                    onOpenAirplaneMode = onOpenAirplane,
                    onOpenMobileSettings = onOpenMobileSettings,
                    onRefreshNetwork = onRefreshNetwork,
                    onRequestPhonePermission = onRequestPhonePermission
                )
                1 -> GuideScreen(
                    completedSteps = uiState.completedSteps,
                    onToggleStep = onToggleStep,
                    onResetSteps = onResetSteps,
                    onOpenNetworkMode = onOpenNetworkMode,
                    onOpenAirplaneMode = onOpenAirplane
                )
                2 -> DeviceInfoScreen(
                    deviceInfo = uiState.deviceInfo,
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefreshDevice,
                    onCopiedMessage = onCopiedMessage
                )
                else -> AboutScreen(
                    currentLanguage = uiState.appLanguage,
                    onSelectLanguage = onSelectLanguage,
                    onOpenFacebook = onOpenFacebook
                )
            }
        }
    }
}

private fun createLocalizedContext(base: Context, locale: Locale): Context {
    val config = Configuration(base.resources.configuration)
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return base.createConfigurationContext(config)
}
