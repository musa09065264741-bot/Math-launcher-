package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LauncherDestination
import com.example.ui.components.AppContextMenuSheet
import com.example.ui.components.FolderOverlayDialog
import com.example.ui.components.HybridShadeOverlay
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.screens.AppDrawerSheet
import com.example.ui.screens.CustomizationStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreenStudioScreen
import com.example.ui.state.LauncherViewModel
import com.example.ui.theme.MathsLauncherTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            val prefs = uiState.preferences
            val animMillis = (260 * prefs.animationSpeed).toInt().coerceIn(130, 420)

            LaunchedEffect(Unit) {
                viewModel.toastMessages.collect { msg ->
                    snackbarHostState.showSnackbar(msg)
                }
            }

            // Apply launcher-window brightness slider without requiring WRITE_SETTINGS permission
            LaunchedEffect(uiState.windowBrightness) {
                val lp = window.attributes
                lp.screenBrightness = if (uiState.windowBrightness < 0f) -1f else uiState.windowBrightness
                window.attributes = lp
            }

            MathsLauncherTheme(
                themeMode = prefs.themeMode,
                dynamicColor = prefs.dynamicColor,
                accentPreset = prefs.accentPreset
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Shared live wallpaper layer beneath home, drawer, and quick panel
                    WallpaperBackdrop(
                        wallpaperId = prefs.wallpaperId,
                        customUri = prefs.customWallpaperUri,
                        dimAmount = prefs.wallpaperDim
                    )

                    Crossfade(
                        targetState = uiState.destination,
                        animationSpec = tween(durationMillis = animMillis),
                        label = "destinationCrossfade"
                    ) { destination ->
                        when (destination) {
                            is LauncherDestination.Home -> {
                                HomeScreen(
                                    uiState = uiState,
                                    appRepository = viewModel.appRepository,
                                    onOpenDrawer = { viewModel.setDrawerOpen(true) },
                                    onOpenShade = { viewModel.setShadeOpen(true) },
                                    onOpenStudio = { section -> viewModel.openStudio(section) },
                                    onOpenLockStudio = {
                                        viewModel.navigateTo(LauncherDestination.LockScreenStudio(false))
                                    },
                                    onLaunchApp = viewModel::launchApp,
                                    onLongPressApp = { app, page ->
                                        viewModel.showAppContextMenu(app, page)
                                    },
                                    onOpenFolder = viewModel::openFolder,
                                    onMathInputChange = viewModel::onMathWidgetInputChange,
                                    onRefreshWeather = { viewModel.refreshWeather() }
                                )
                            }

                            is LauncherDestination.CustomizationStudio -> {
                                CustomizationStudioScreen(
                                    uiState = uiState,
                                    initialSection = destination.initialSection,
                                    viewModel = viewModel,
                                    onBack = { viewModel.navigateHome() },
                                    onOpenLockStudio = {
                                        viewModel.navigateTo(LauncherDestination.LockScreenStudio(false))
                                    },
                                    onPreviewShade = {
                                        viewModel.navigateHome()
                                        viewModel.setShadeOpen(true)
                                    }
                                )
                            }

                            is LauncherDestination.LockScreenStudio -> {
                                LockScreenStudioScreen(
                                    uiState = uiState,
                                    initialAodMode = destination.initialAodMode,
                                    viewModel = viewModel,
                                    onBack = { viewModel.navigateHome() }
                                )
                            }
                        }
                    }

                    // Smooth App Library Drawer overlay
                    AnimatedVisibility(
                        visible = uiState.isDrawerOpen,
                        enter = slideInVertically(tween(animMillis)) { it / 3 } + fadeIn(tween(animMillis)),
                        exit = slideOutVertically(tween(animMillis)) { it / 3 } + fadeOut(tween(animMillis))
                    ) {
                        BackHandler(enabled = uiState.isDrawerOpen) {
                            viewModel.setDrawerOpen(false)
                        }
                        AppDrawerSheet(
                            apps = uiState.filteredDrawerApps,
                            isLoading = uiState.isLoadingApps,
                            searchQuery = uiState.drawerSearchQuery,
                            preferences = prefs,
                            appRepository = viewModel.appRepository,
                            onSearchChange = viewModel::updateSearchQuery,
                            onToggleSort = viewModel::setDrawerSortMode,
                            onLaunchApp = viewModel::launchApp,
                            onLongPressApp = { app -> viewModel.showAppContextMenu(app, 0) },
                            onDismiss = { viewModel.setDrawerOpen(false) }
                        )
                    }

                    // Smooth Hybrid Quick Panel / Status Center overlay
                    AnimatedVisibility(
                        visible = uiState.isShadeOpen,
                        enter = slideInVertically(tween(animMillis)) { -it / 3 } + fadeIn(tween(animMillis)),
                        exit = slideOutVertically(tween(animMillis)) { -it / 3 } + fadeOut(tween(animMillis))
                    ) {
                        BackHandler(enabled = uiState.isShadeOpen) {
                            viewModel.setShadeOpen(false)
                        }
                        HybridShadeOverlay(
                            preferences = prefs,
                            telemetry = uiState.telemetry,
                            notifications = uiState.notifications,
                            isMediaActive = uiState.isMediaActive,
                            windowBrightness = uiState.windowBrightness,
                            onDismiss = { viewModel.setShadeOpen(false) },
                            onToggleFlashlight = viewModel::toggleFlashlight,
                            onVolumeChange = viewModel::setMediaVolume,
                            onBrightnessChange = viewModel::setWindowBrightness,
                            onOpenStudio = { section -> viewModel.openStudio(section) },
                            onOpenLockStudio = {
                                viewModel.navigateTo(LauncherDestination.LockScreenStudio(false))
                            },
                            onMediaPrev = viewModel::dispatchMediaPrev,
                            onMediaPlayPause = viewModel::dispatchMediaPlayPause,
                            onMediaNext = viewModel::dispatchMediaNext,
                            onToggleFocus = viewModel::toggleIosFocus,
                            onCameraClick = viewModel::openCameraShortcut,
                            onRotationClick = viewModel::openRotationShortcut,
                            onScreenCastClick = viewModel::openScreenCastShortcut,
                            onExpandNotification = viewModel::toggleNotificationExpanded,
                            onDismissNotification = viewModel::dismissNotification,
                            onClearAllNotifications = viewModel::clearAllNotifications,
                            onRestoreNotifications = viewModel::restoreNotifications,
                            onNotificationAction = viewModel::handleNotificationAction
                        )
                    }

                    // Folder dialog overlay
                    val activeFolder = uiState.activeFolderId?.let { id ->
                        prefs.folders.firstOrNull { it.id == id }
                    }
                    if (activeFolder != null) {
                        FolderOverlayDialog(
                            folder = activeFolder,
                            appsByKey = uiState.appsByKey,
                            appRepository = viewModel.appRepository,
                            iconShape = prefs.iconShape,
                            monochrome = prefs.monochromeIcons,
                            onDismiss = { viewModel.openFolder(null) },
                            onLaunchApp = viewModel::launchApp,
                            onRename = { newName -> viewModel.renameFolder(activeFolder.id, newName) },
                            onRemoveApp = { key -> viewModel.removeAppFromFolder(activeFolder.id, key) },
                            onDeleteFolder = { viewModel.deleteFolder(activeFolder.id) }
                        )
                    }

                    // Long-press app actions sheet
                    val menuApp = uiState.selectedAppForMenu
                    if (menuApp != null) {
                        val isInDock = menuApp.componentKey in prefs.dockKeys
                        val isOnHome = prefs.homeAppKeys.values.any { menuApp.componentKey in it }
                        AppContextMenuSheet(
                            app = menuApp,
                            appRepository = viewModel.appRepository,
                            iconShape = prefs.iconShape,
                            isInDock = isInDock,
                            isOnHome = isOnHome,
                            folders = prefs.folders,
                            onDismiss = { viewModel.showAppContextMenu(null) },
                            onToggleDock = { viewModel.togglePinToDock(menuApp) },
                            onToggleHome = { viewModel.toggleAppOnHome(menuApp, uiState.selectedAppMenuPage) },
                            onAddToFolder = { folderId -> viewModel.addAppToFolder(menuApp, folderId) },
                            onCreateFolder = { name ->
                                viewModel.createFolderWithApp(menuApp, name, uiState.selectedAppMenuPage)
                            },
                            onOpenAppInfo = { viewModel.openAppInfo(menuApp) },
                            onUninstall = { viewModel.requestUninstall(menuApp) }
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }
}
