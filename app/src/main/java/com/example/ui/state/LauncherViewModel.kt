package com.example.ui.state

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentPreset
import com.example.data.AppFolder
import com.example.data.AppRepository
import com.example.data.BundledWallpapers
import com.example.data.ClockFontChoice
import com.example.data.ClockPosition
import com.example.data.ClockStyle
import com.example.data.DeviceTelemetry
import com.example.data.HomeWidgetConfig
import com.example.data.HomeWidgetType
import com.example.data.IconShape
import com.example.data.InstalledApp
import com.example.data.InterfaceStyle
import com.example.data.LauncherDestination
import com.example.data.LauncherPreferences
import com.example.data.PanelVisualStyle
import com.example.data.PreferencesRepository
import com.example.data.SortMode
import com.example.data.StudioSection
import com.example.data.SystemActionsHelper
import com.example.data.ThemeMode
import com.example.data.WallpaperOption
import android.view.KeyEvent
import com.example.data.IosControlTile
import com.example.data.LauncherNotification
import com.example.data.NotificationAction
import com.example.data.WeatherSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@Immutable
data class LauncherUiState(
    val isLoadingApps: Boolean = true,
    val installedApps: List<InstalledApp> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val destination: LauncherDestination = LauncherDestination.Home,
    val isDrawerOpen: Boolean = false,
    val isShadeOpen: Boolean = false,
    val drawerSearchQuery: String = "",
    val activeFolderId: String? = null,
    val selectedAppForMenu: InstalledApp? = null,
    val selectedAppMenuPage: Int = 0,
    val windowBrightness: Float = -1f, // -1 means system default
    val isApplyingWallpaper: Boolean = false,
    val mathWidgetInput: String = "",
    val mathWidgetResult: String = "",
    val weather: WeatherSnapshot = WeatherSnapshot(),
    val notifications: List<LauncherNotification> = emptyList(),
    val isMediaActive: Boolean = false
) {
    val appsByKey: Map<String, InstalledApp>
        get() = installedApps.associateBy { it.componentKey }

    val filteredDrawerApps: List<InstalledApp>
        get() {
            val base = if (drawerSearchQuery.isBlank()) {
                installedApps
            } else {
                val q = drawerSearchQuery.trim().lowercase()
                installedApps.filter {
                    it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
                }
            }
            return when (preferences.drawerSortMode) {
                SortMode.ALPHABETICAL -> base.sortedBy { it.label.lowercase() }
                SortMode.RECENTLY_UPDATED -> base.sortedByDescending { it.lastUpdateTime }
            }
        }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    val appRepository = AppRepository(context)
    private val preferencesRepository = PreferencesRepository(context)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private var hasSeededInitialLayout = false

    private var dismissedNotificationIds: Set<String> = emptySet()

    init {
        observePreferences()
        loadAppsAndSeedIfNeeded()
        observePackageBroadcasts()
        startTelemetryTicker()
        refreshTelemetry()
        refreshWeather()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
    }

    private fun loadAppsAndSeedIfNeeded() {
        viewModelScope.launch {
            val apps = appRepository.loadInstalledApps()
            val prefs = preferencesRepository.preferencesFlow.first()

            _uiState.update {
                it.copy(
                    isLoadingApps = false,
                    installedApps = apps
                )
            }

            // Seed real device apps into dock and home pages only when layout is completely empty
            if (!hasSeededInitialLayout && apps.isNotEmpty() &&
                prefs.dockKeys.isEmpty() && prefs.homeAppKeys.isEmpty()
            ) {
                hasSeededInitialLayout = true
                val preferredDock = apps.filter { app ->
                    val name = app.label.lowercase()
                    name.contains("phone") || name.contains("dialer") ||
                        name.contains("message") || name.contains("sms") ||
                        name.contains("chrome") || name.contains("browser") ||
                        name.contains("camera") || name.contains("settings")
                }.take(4)

                val dockSelection = (preferredDock + apps)
                    .distinctBy { it.componentKey }
                    .take(4)
                    .map { it.componentKey }

                val remaining = apps.map { it.componentKey }.filterNot { it in dockSelection }
                val page0Apps = remaining.take(8)
                val page1Apps = remaining.drop(8).take(8)
                val folderApps = remaining.drop(16).take(4)

                preferencesRepository.update { current ->
                    val seededFolders = if (current.folders.isEmpty() && folderApps.size >= 2) {
                        listOf(
                            AppFolder(
                                id = "folder_utilities",
                                name = "Utilities",
                                componentKeys = folderApps,
                                page = 1
                            )
                        )
                    } else {
                        current.folders
                    }
                    current.copy(
                        dockKeys = dockSelection,
                        homeAppKeys = buildMap {
                            if (page0Apps.isNotEmpty()) put(0, page0Apps)
                            if (page1Apps.isNotEmpty()) put(1, page1Apps)
                        },
                        folders = seededFolders
                    )
                }
            } else {
                hasSeededInitialLayout = true
            }
        }
    }

    private fun observePackageBroadcasts() {
        viewModelScope.launch {
            appRepository.observePackageChanges().collect {
                val updatedApps = appRepository.loadInstalledApps()
                _uiState.update { it.copy(installedApps = updatedApps) }
            }
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                refreshTelemetry()
                delay(15_000L)
            }
        }
    }

    fun refreshTelemetry() {
        val (battery, charging) = SystemActionsHelper.readBatterySnapshot(context)
        val volume = SystemActionsHelper.getMediaVolumeFraction(context)
        val torchAvailable = SystemActionsHelper.isFlashlightAvailable(context)
        val isDefault = SystemActionsHelper.isDefaultLauncher(context)
        val mediaActive = SystemActionsHelper.isMediaPlaying(context)
        val now = System.currentTimeMillis()

        _uiState.update { state ->
            val updatedNotifications = buildLauncherNotifications(
                prefs = state.preferences,
                battery = battery,
                charging = charging,
                isDefault = isDefault,
                weather = state.weather,
                existing = state.notifications,
                nowMillis = now
            )
            state.copy(
                telemetry = state.telemetry.copy(
                    batteryPercent = battery,
                    isCharging = charging,
                    mediaVolumeFraction = volume,
                    flashlightAvailable = torchAvailable,
                    isDefaultLauncher = isDefault,
                    currentTimeMillis = now
                ),
                isMediaActive = mediaActive,
                notifications = updatedNotifications
            )
        }
    }

    private fun buildLauncherNotifications(
        prefs: LauncherPreferences,
        battery: Int,
        charging: Boolean,
        isDefault: Boolean,
        weather: WeatherSnapshot,
        existing: List<LauncherNotification>,
        nowMillis: Long
    ): List<LauncherNotification> {
        val expandedIds = existing.filter { it.isExpanded }.map { it.id }.toSet()
        val prevTimestamps = existing.associate { it.id to it.timestampMillis }
        val list = mutableListOf<LauncherNotification>()

        fun addIfNotDismissed(item: LauncherNotification) {
            if (item.id !in dismissedNotificationIds) {
                list.add(
                    item.copy(
                        isExpanded = item.id in expandedIds,
                        timestampMillis = prevTimestamps[item.id] ?: item.timestampMillis
                    )
                )
            }
        }

        addIfNotDismissed(
            LauncherNotification(
                id = "maths_welcome",
                groupKey = "maths",
                appLabel = "Maths Launcher",
                title = "Welcome back! Keep learning",
                body = "Swipe up for App Library, tap the top bar for Control Center, or open Maths Studio to tailor your layout.",
                timestampMillis = nowMillis - 60_000L,
                action = NotificationAction.OPEN_STUDIO
            )
        )

        addIfNotDismissed(
            LauncherNotification(
                id = "device_power",
                groupKey = "system",
                appLabel = "Battery",
                title = if (charging) "Charging · $battery%" else "Device Power · $battery%",
                body = if (charging) "Connected to power. Tap to inspect battery usage settings." else "Tap to open Android battery usage summary.",
                timestampMillis = nowMillis - 120_000L,
                action = NotificationAction.OPEN_BATTERY
            )
        )

        if (!isDefault) {
            addIfNotDismissed(
                LauncherNotification(
                    id = "default_home",
                    groupKey = "system",
                    appLabel = "Home Setup",
                    title = "Set as Default Home App",
                    body = "Tap to choose Maths Launcher as your default Android launcher for seamless Home gestures.",
                    timestampMillis = nowMillis - 240_000L,
                    action = NotificationAction.OPEN_HOME_PICKER
                )
            )
        }

        if (prefs.iosFocusEnabled) {
            addIfNotDismissed(
                LauncherNotification(
                    id = "focus_active",
                    groupKey = "focus",
                    appLabel = "Focus",
                    title = "Focus mode is active",
                    body = "Launcher Focus state is turned on. Tap to manage Android Do Not Disturb settings.",
                    timestampMillis = nowMillis - 180_000L,
                    action = NotificationAction.OPEN_FOCUS_SETTINGS
                )
            )
        }

        if (weather.temperatureC != null) {
            addIfNotDismissed(
                LauncherNotification(
                    id = "weather_update",
                    groupKey = "weather",
                    appLabel = "Weather",
                    title = "${weather.city} · ${weather.temperatureC}°C",
                    body = "${weather.condition}. Tap to refresh live Open-Meteo forecast.",
                    timestampMillis = nowMillis - 300_000L,
                    action = NotificationAction.OPEN_WEATHER_REFRESH
                )
            )
        }

        return list
    }

    fun onResume() {
        refreshTelemetry()
        viewModelScope.launch {
            val apps = appRepository.loadInstalledApps()
            _uiState.update { it.copy(installedApps = apps) }
        }
    }

    // Navigation & overlays
    fun navigateTo(destination: LauncherDestination) {
        _uiState.update {
            it.copy(
                destination = destination,
                isDrawerOpen = false,
                isShadeOpen = false,
                selectedAppForMenu = null,
                activeFolderId = null
            )
        }
    }

    fun navigateHome() {
        _uiState.update {
            it.copy(
                destination = LauncherDestination.Home,
                isDrawerOpen = false,
                isShadeOpen = false,
                activeFolderId = null,
                selectedAppForMenu = null
            )
        }
    }

    fun setDrawerOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isDrawerOpen = open,
                isShadeOpen = if (open) false else it.isShadeOpen,
                drawerSearchQuery = if (!open) "" else it.drawerSearchQuery,
                selectedAppForMenu = if (open) null else it.selectedAppForMenu
            )
        }
    }

    fun setShadeOpen(open: Boolean) {
        if (open) refreshTelemetry()
        _uiState.update {
            it.copy(
                isShadeOpen = open,
                isDrawerOpen = if (open) false else it.isDrawerOpen,
                selectedAppForMenu = if (open) null else it.selectedAppForMenu
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(drawerSearchQuery = query) }
    }

    fun openFolder(folderId: String?) {
        _uiState.update { it.copy(activeFolderId = folderId) }
    }

    fun showAppContextMenu(app: InstalledApp?, currentPage: Int = 0) {
        _uiState.update {
            it.copy(selectedAppForMenu = app, selectedAppMenuPage = currentPage)
        }
    }

    // App launching & system actions
    fun launchApp(app: InstalledApp) {
        val launched = appRepository.launchApp(app)
        if (launched) {
            _uiState.update {
                it.copy(
                    isDrawerOpen = false,
                    isShadeOpen = false,
                    activeFolderId = null,
                    selectedAppForMenu = null
                )
            }
        } else {
            emitToast("Unable to launch ${app.label}")
        }
    }

    fun openAppInfo(app: InstalledApp) {
        appRepository.openAppInfo(app)
        _uiState.update { it.copy(selectedAppForMenu = null) }
    }

    fun requestUninstall(app: InstalledApp) {
        if (!appRepository.requestUninstall(app)) {
            emitToast("System apps cannot be uninstalled")
        }
        _uiState.update { it.copy(selectedAppForMenu = null) }
    }

    fun toggleFlashlight() {
        val current = _uiState.value.telemetry
        if (!current.flashlightAvailable) {
            emitToast("Flashlight hardware unavailable on this device")
            return
        }
        val target = !current.flashlightEnabled
        val ok = SystemActionsHelper.setFlashlightEnabled(context, target)
        if (ok) {
            _uiState.update { it.copy(telemetry = it.telemetry.copy(flashlightEnabled = target)) }
        } else {
            emitToast("Could not toggle flashlight")
        }
    }

    fun setMediaVolume(fraction: Float) {
        SystemActionsHelper.setMediaVolumeFraction(context, fraction)
        _uiState.update { it.copy(telemetry = it.telemetry.copy(mediaVolumeFraction = fraction)) }
    }

    fun setWindowBrightness(fraction: Float) {
        _uiState.update { it.copy(windowBrightness = fraction.coerceIn(0.08f, 1f)) }
    }

    // Home screen dock, apps, folders, and widgets
    fun togglePinToDock(app: InstalledApp) {
        viewModelScope.launch {
            preferencesRepository.update { prefs ->
                val exists = app.componentKey in prefs.dockKeys
                val nextDock = if (exists) {
                    prefs.dockKeys.filterNot { it == app.componentKey }
                } else {
                    if (prefs.dockKeys.size >= 5) {
                        emitToast("Dock holds up to 5 apps — unpin one first")
                        return@update prefs
                    }
                    prefs.dockKeys + app.componentKey
                }
                prefs.copy(dockKeys = nextDock)
            }
            _uiState.update { it.copy(selectedAppForMenu = null) }
        }
    }

    fun toggleAppOnHome(app: InstalledApp, targetPage: Int) {
        viewModelScope.launch {
            val safePage = targetPage.coerceIn(0, (_uiState.value.preferences.pageCount - 1).coerceAtLeast(0))
            preferencesRepository.update { prefs ->
                val alreadyOnPage = prefs.homeAppKeys.entries.firstOrNull { app.componentKey in it.value }
                val updatedMap = prefs.homeAppKeys.toMutableMap()
                if (alreadyOnPage != null) {
                    updatedMap[alreadyOnPage.key] = alreadyOnPage.value.filterNot { it == app.componentKey }
                    emitToast("Removed ${app.label} from Home")
                } else {
                    val pageList = updatedMap[safePage].orEmpty()
                    updatedMap[safePage] = pageList + app.componentKey
                    emitToast("Added ${app.label} to Page ${safePage + 1}")
                }
                prefs.copy(homeAppKeys = updatedMap)
            }
            _uiState.update { it.copy(selectedAppForMenu = null) }
        }
    }

    fun createFolderWithApp(app: InstalledApp, name: String, page: Int) {
        val cleanName = name.trim().ifEmpty { "Folder" }
        viewModelScope.launch {
            preferencesRepository.update { prefs ->
                val folder = AppFolder(
                    id = "folder_${UUID.randomUUID().toString().take(8)}",
                    name = cleanName,
                    componentKeys = listOf(app.componentKey),
                    page = page.coerceIn(0, (prefs.pageCount - 1).coerceAtLeast(0))
                )
                prefs.copy(folders = prefs.folders + folder)
            }
            emitToast("Created folder \"$cleanName\"")
            _uiState.update { it.copy(selectedAppForMenu = null) }
        }
    }

    fun addAppToFolder(app: InstalledApp, folderId: String) {
        viewModelScope.launch {
            preferencesRepository.update { prefs ->
                val nextFolders = prefs.folders.map { folder ->
                    if (folder.id == folderId && app.componentKey !in folder.componentKeys) {
                        folder.copy(componentKeys = folder.componentKeys + app.componentKey)
                    } else {
                        folder
                    }
                }
                prefs.copy(folders = nextFolders)
            }
            emitToast("Added ${app.label} to folder")
            _uiState.update { it.copy(selectedAppForMenu = null) }
        }
    }

    fun removeAppFromFolder(folderId: String, componentKey: String) {
        viewModelScope.launch {
            preferencesRepository.update { prefs ->
                val nextFolders = prefs.folders.mapNotNull { folder ->
                    if (folder.id == folderId) {
                        val updated = folder.componentKeys.filterNot { it == componentKey }
                        if (updated.isEmpty()) null else folder.copy(componentKeys = updated)
                    } else {
                        folder
                    }
                }
                prefs.copy(folders = nextFolders)
            }
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        val clean = newName.trim().ifEmpty { return }
        viewModelScope.launch {
            preferencesRepository.update { prefs ->
                prefs.copy(
                    folders = prefs.folders.map {
                        if (it.id == folderId) it.copy(name = clean) else it
                    }
                )
            }
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            preferencesRepository.update { prefs ->
                prefs.copy(folders = prefs.folders.filterNot { it.id == folderId })
            }
            _uiState.update { it.copy(activeFolderId = null) }
        }
    }

    fun toggleWidget(type: HomeWidgetType, page: Int = 0) {
        viewModelScope.launch {
            preferencesRepository.update { prefs ->
                val existing = prefs.widgets.firstOrNull { it.type == type }
                val updated = if (existing != null) {
                    prefs.widgets.filterNot { it.id == existing.id }
                } else {
                    val safePage = page.coerceIn(0, (prefs.pageCount - 1).coerceAtLeast(0))
                    prefs.widgets + HomeWidgetConfig(
                        id = "w_${type.name.lowercase()}_${UUID.randomUUID().toString().take(4)}",
                        type = type,
                        page = safePage
                    )
                }
                prefs.copy(widgets = updated)
            }
        }
    }

    // Math quick-calc widget state
    fun onMathWidgetInputChange(input: String) {
        val result = SystemActionsHelper.evaluateExpression(input).orEmpty()
        _uiState.update {
            it.copy(
                mathWidgetInput = input,
                mathWidgetResult = result
            )
        }
    }

    // Customization studio updates
    fun selectWallpaper(option: WallpaperOption) {
        viewModelScope.launch {
            preferencesRepository.update {
                it.copy(wallpaperId = option.id, customWallpaperUri = null)
            }
        }
    }

    fun setCustomWallpaperUri(uri: Uri) {
        // Persist read grant if provider allows it (Photo Picker grants persistable URIs on supported builds)
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
            // Transient URI grant still works for current session & WallpaperManager copy
        }
        viewModelScope.launch {
            preferencesRepository.update { it.copy(customWallpaperUri = uri.toString()) }
            emitToast("Custom wallpaper applied to Maths Launcher")
        }
    }

    fun applyCurrentWallpaperToSystem(lockScreenOnly: Boolean = false) {
        val prefs = _uiState.value.preferences
        val option = if (lockScreenOnly) {
            BundledWallpapers.byId(prefs.lockWallpaperId)
        } else {
            BundledWallpapers.byId(prefs.wallpaperId)
        }
        val customUri = if (lockScreenOnly) null else prefs.customWallpaperUri

        viewModelScope.launch {
            _uiState.update { it.copy(isApplyingWallpaper = true) }
            val result = SystemActionsHelper.applySystemWallpaper(
                context = context,
                option = option,
                customUri = customUri,
                applyToLockScreen = lockScreenOnly
            )
            _uiState.update { it.copy(isApplyingWallpaper = false) }
            result.onSuccess {
                val target = if (lockScreenOnly) "lock screen" else "system home screen"
                emitToast("Applied wallpaper to Android $target")
            }.onFailure {
                emitToast("Could not update system wallpaper")
            }
        }
    }

    fun setWallpaperDim(dim: Float) {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(wallpaperDim = dim.coerceIn(0f, 0.55f)) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.update { it.copy(themeMode = mode) } }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(dynamicColor = enabled) } }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { preferencesRepository.update { it.copy(accentPreset = preset) } }
    }

    fun setIconShape(shape: IconShape) {
        viewModelScope.launch { preferencesRepository.update { it.copy(iconShape = shape) } }
    }

    fun setIconSizeDp(sizeDp: Int) {
        viewModelScope.launch { preferencesRepository.update { it.copy(iconSizeDp = sizeDp.coerceIn(44, 68)) } }
    }

    fun setMonochromeIcons(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(monochromeIcons = enabled) } }
    }

    fun setShowAppLabels(show: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(showAppLabels = show) } }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { preferencesRepository.update { it.copy(gridColumns = columns.coerceIn(3, 5)) } }
    }

    fun setDockVisible(visible: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(dockVisible = visible) } }
    }

    fun setPageCount(count: Int) {
        viewModelScope.launch { preferencesRepository.update { it.copy(pageCount = count.coerceIn(1, 4)) } }
    }

    fun setAnimationSpeed(speed: Float) {
        viewModelScope.launch { preferencesRepository.update { it.copy(animationSpeed = speed.coerceIn(0.5f, 1.5f)) } }
    }

    fun setDrawerSortMode(mode: SortMode) {
        viewModelScope.launch { preferencesRepository.update { it.copy(drawerSortMode = mode) } }
    }

    // Hybrid Interface System
    fun setInterfaceStyle(style: InterfaceStyle) {
        viewModelScope.launch { preferencesRepository.update { it.copy(interfaceStyle = style) } }
    }

    fun setControlCenterStyle(style: PanelVisualStyle) {
        viewModelScope.launch { preferencesRepository.update { it.copy(controlCenterStyle = style) } }
    }

    fun setNotificationStyle(style: PanelVisualStyle) {
        viewModelScope.launch { preferencesRepository.update { it.copy(notificationStyle = style) } }
    }

    // Lock Screen Studio
    fun setLockClockStyle(style: ClockStyle) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockClockStyle = style) } }
    }

    fun setLockClockFont(font: ClockFontChoice) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockClockFont = font) } }
    }

    fun setLockClockPosition(position: ClockPosition) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockClockPosition = position) } }
    }

    fun setLockClockColor(colorHex: Long) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockClockColorHex = colorHex) } }
    }

    fun setLockWallpaper(wallpaperId: String) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockWallpaperId = wallpaperId) } }
    }

    fun setLockShowDate(show: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockShowDate = show) } }
    }

    fun setLockShowBatteryWidget(show: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockShowBatteryWidget = show) } }
    }

    fun setLockShowFormulaWidget(show: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockShowFormulaWidget = show) } }
    }

    // AOD Studio
    fun setAodClockStyle(style: ClockStyle) {
        viewModelScope.launch { preferencesRepository.update { it.copy(aodClockStyle = style) } }
    }

    fun setAodClockColor(colorHex: Long) {
        viewModelScope.launch { preferencesRepository.update { it.copy(aodClockColorHex = colorHex) } }
    }

    fun setAodClockPosition(position: ClockPosition) {
        viewModelScope.launch { preferencesRepository.update { it.copy(aodClockPosition = position) } }
    }

    fun setAodShowDate(show: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(aodShowDate = show) } }
    }

    fun setAodShowBattery(show: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(aodShowBattery = show) } }
    }

    fun openStudio(section: StudioSection = StudioSection.APPEARANCE) {
        navigateTo(LauncherDestination.CustomizationStudio(section))
    }

    // iOS Identity actions
    fun refreshWeather(cityOverride: String? = null) {
        viewModelScope.launch {
            val targetCity = cityOverride?.trim()?.takeIf { it.isNotEmpty() }
                ?: _uiState.value.preferences.iosWeatherCity
            _uiState.update {
                it.copy(
                    weather = it.weather.copy(
                        city = targetCity,
                        isLoading = true,
                        errorText = null
                    )
                )
            }
            val result = SystemActionsHelper.fetchWeatherForCity(targetCity)
            result.onSuccess { snap ->
                _uiState.update { it.copy(weather = snap) }
                refreshTelemetry()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        weather = it.weather.copy(
                            city = targetCity,
                            isLoading = false,
                            errorText = if (err.message == "City not found") "City not found" else "Offline · Tap"
                        )
                    )
                }
            }
        }
    }

    fun setIosWeatherCity(city: String) {
        val clean = city.trim().ifEmpty { return }
        viewModelScope.launch {
            preferencesRepository.update { it.copy(iosWeatherCity = clean) }
            refreshWeather(clean)
        }
    }

    fun setLockShowNotifications(show: Boolean) {
        viewModelScope.launch { preferencesRepository.update { it.copy(lockShowNotifications = show) } }
    }

    fun toggleIosFocus() {
        viewModelScope.launch {
            var next = false
            preferencesRepository.update {
                next = !it.iosFocusEnabled
                it.copy(iosFocusEnabled = next)
            }
            if (next) {
                dismissedNotificationIds = dismissedNotificationIds - "focus_active"
            }
            refreshTelemetry()
            emitToast(if (next) "Focus mode on (launcher)" else "Focus mode off")
        }
    }

    fun toggleIosControlTile(tile: IosControlTile) {
        viewModelScope.launch {
            preferencesRepository.update { prefs ->
                val current = prefs.iosControlTiles
                val updated = if (tile in current) {
                    if (current.size <= 1) return@update prefs
                    current.filterNot { it == tile }
                } else {
                    if (current.size >= 4) {
                        current.drop(1) + tile
                    } else {
                        current + tile
                    }
                }
                prefs.copy(iosControlTiles = updated)
            }
        }
    }

    fun toggleNotificationExpanded(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { item ->
                    if (item.id == id) item.copy(isExpanded = !item.isExpanded) else item
                }
            )
        }
    }

    fun dismissNotification(id: String) {
        dismissedNotificationIds = dismissedNotificationIds + id
        _uiState.update { state ->
            state.copy(notifications = state.notifications.filterNot { it.id == id })
        }
    }

    fun clearAllNotifications() {
        dismissedNotificationIds = dismissedNotificationIds + _uiState.value.notifications.map { it.id }
        _uiState.update { it.copy(notifications = emptyList()) }
        emitToast("Notifications cleared")
    }

    fun restoreNotifications() {
        dismissedNotificationIds = emptySet()
        refreshTelemetry()
    }

    fun handleNotificationAction(notification: LauncherNotification) {
        when (notification.action) {
            NotificationAction.OPEN_HOME_PICKER -> SystemActionsHelper.openDefaultHomePicker(context)
            NotificationAction.OPEN_BATTERY -> SystemActionsHelper.openBatterySettings(context)
            NotificationAction.OPEN_FOCUS_SETTINGS -> SystemActionsHelper.openFocusDndSettings(context)
            NotificationAction.OPEN_WEATHER_REFRESH -> {
                refreshWeather()
                emitToast("Refreshing forecast…")
            }
            NotificationAction.OPEN_STUDIO -> openStudio(StudioSection.HYBRID)
            NotificationAction.NONE -> toggleNotificationExpanded(notification.id)
        }
    }

    fun dispatchMediaPrev() {
        SystemActionsHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        refreshMediaStatusSoon()
    }

    fun dispatchMediaPlayPause() {
        SystemActionsHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        refreshMediaStatusSoon()
    }

    fun dispatchMediaNext() {
        SystemActionsHelper.dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
        refreshMediaStatusSoon()
    }

    private fun refreshMediaStatusSoon() {
        viewModelScope.launch {
            delay(250L)
            _uiState.update {
                it.copy(isMediaActive = SystemActionsHelper.isMediaPlaying(context))
            }
        }
    }

    fun openCameraShortcut() {
        if (!SystemActionsHelper.openCameraApp(context)) {
            emitToast("No camera app available")
        }
    }

    fun openRotationShortcut() {
        SystemActionsHelper.openDisplaySettings(context)
        emitToast("Auto-rotate is controlled in Display Settings")
    }

    fun openScreenCastShortcut() {
        SystemActionsHelper.openScreenCastSettings(context)
        emitToast("Android protects direct screen recording start — opened Cast/Display")
    }

    private fun emitToast(message: String) {
        _toastMessages.tryEmit(message)
    }
}
