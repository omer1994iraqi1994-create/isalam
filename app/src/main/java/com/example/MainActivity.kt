package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.alarm.NotificationHelper
import com.example.ui.components.DawnSkyScaffoldBackground
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.IstaiqizFajrTheme
import com.example.ui.theme.LocalFajrPalette
import com.example.ui.viewmodel.FajrViewModel

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private const val ROUTE_HOME = "home"
private const val ROUTE_ADHKAR = "adhkar"
private const val ROUTE_TRACKER = "tracker"
private const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannels(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: FajrViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            IstaiqizFajrTheme(themeMode = uiState.settings.themeMode) {
                IstaiqizFajrApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun IstaiqizFajrApp(viewModel: FajrViewModel) {
    val context = LocalContext.current
    val palette = LocalFajrPalette.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshSystemReadiness()
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshSystemReadiness()
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val tabs = remember {
        listOf(
            NavTab(ROUTE_HOME, "الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home),
            NavTab(ROUTE_ADHKAR, "الأذكار", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
            NavTab(ROUTE_TRACKER, "المتابعة", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
            NavTab(ROUTE_SETTINGS, "الإعدادات", Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    DawnSkyScaffoldBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = palette.goldAccent,
                                indicatorColor = palette.goldAccent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onToggleAlarm = viewModel::toggleAlarm,
                            onSelectCity = viewModel::selectCity,
                            onDetectLocation = viewModel::detectLocationNow,
                            onTestWakeUp = viewModel::triggerTestWakeUp,
                            onFixPermissionsClick = {
                                navController.navigate(ROUTE_SETTINGS) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    composable(ROUTE_ADHKAR) {
                        AdhkarScreen()
                    }
                    composable(ROUTE_TRACKER) {
                        TrackerScreen(
                            uiState = uiState,
                            onLogDate = viewModel::logFajrStatus
                        )
                    }
                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onToggleAlarm = viewModel::toggleAlarm,
                            onSetRepeatDaily = viewModel::setRepeatDaily,
                            onSetPreAlarmMinutes = viewModel::setPreAlarmMinutes,
                            onSetVolumePercent = viewModel::setVolumePercent,
                            onSetVibrationEnabled = viewModel::setVibrationEnabled,
                            onSelectVoice = viewModel::selectVoice,
                            onTogglePreviewVoice = viewModel::togglePreviewVoice,
                            onPickCustomAudio = viewModel::onCustomAudioPicked,
                            onSelectCity = viewModel::selectCity,
                            onDetectLocation = viewModel::detectLocationNow,
                            onSelectMethod = viewModel::setCalculationMethod,
                            onSetFajrMinuteOffset = viewModel::setFajrMinuteOffset,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onTestWakeUp = viewModel::triggerTestWakeUp,
                            onPermissionsUpdated = viewModel::refreshSystemReadiness
                        )
                    }
                }
            }
        }
    }
}
