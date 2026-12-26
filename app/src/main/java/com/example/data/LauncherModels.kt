package com.example.data

import androidx.compose.runtime.Immutable
import com.example.R

@Immutable
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSystemApp: Boolean,
    val lastUpdateTime: Long
) {
    /** Stable key identifying a launchable activity across restarts and installs. */
    val componentKey: String get() = "$packageName/$activityName"
}

@Immutable
data class AppFolder(
    val id: String,
    val name: String,
    val componentKeys: List<String>,
    val page: Int = 0
)

enum class HomeWidgetType(val displayName: String, val subtitle: String) {
    CLOCK_DATE("Precision Clock", "Live time, day & date"),
    QUICK_SEARCH("Quick Search", "Instant jump into App Library"),
    BATTERY_STATUS("Power Telemetry", "Real device battery & charging"),
    MATH_CALC("Quick Formula", "Evaluate arithmetic directly on Home")
}

@Immutable
data class HomeWidgetConfig(
    val id: String,
    val type: HomeWidgetType,
    val page: Int = 0
)

enum class InterfaceStyle(val title: String, val subtitle: String) {
    ANDROID("Android", "Structured Material cards & pill controls"),
    IOS("iOS", "Translucent rounded tiles & compact bars"),
    HYBRID("Hybrid", "Mix Android utility with iOS visual polish")
}

enum class PanelVisualStyle(val title: String) {
    ANDROID("Android Style"),
    IOS("iOS Style")
}

enum class ThemeMode(val title: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

enum class AccentPreset(val title: String, val primaryHex: Long, val secondaryHex: Long) {
    SAPPHIRE("Sapphire", 0xFF5BA4FF, 0xFF8EC5FF),
    ICE_TEAL("Glacier", 0xFF4CD4C8, 0xFF8AE6DD),
    AMBER("Bronze", 0xFFD4A373, 0xFFE8C6A3),
    EMERALD("Mint", 0xFF52D18F, 0xFF93E8BC),
    PLATINUM("Mono", 0xFFD9DEE7, 0xFFAAB3C2)
}

enum class IconShape(val title: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Circle"),
    ROUNDED("Rounded"),
    TEARDROP("Drop")
}

enum class ClockStyle(val title: String) {
    MODERN("Modern"),
    EDITORIAL("Editorial"),
    MINIMAL_MONO("Mono"),
    STACKED("Stacked")
}

enum class ClockFontChoice(val title: String) {
    SPACE_GROTESK("Space Grotesk"),
    PLUS_JAKARTA("Jakarta Sans"),
    JETBRAINS_MONO("JetBrains Mono")
}

enum class ClockPosition(val title: String) {
    TOP("Top"),
    CENTER("Center"),
    BOTTOM("Bottom")
}

enum class SortMode(val title: String) {
    ALPHABETICAL("A–Z"),
    RECENTLY_UPDATED("Recent")
}

@Immutable
data class WallpaperOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val drawableRes: Int? = null,
    val isLight: Boolean = false,
    val solidHex: Long? = null,
    val isProceduralIosWave: Boolean = false
)

object BundledWallpapers {
    val all: List<WallpaperOption> = listOf(
        WallpaperOption(
            id = "ios_wave",
            title = "Liquid Glass",
            subtitle = "Cobalt, indigo & magenta iOS wave",
            isLight = false,
            isProceduralIosWave = true
        ),
        WallpaperOption(
            id = "obsidian",
            title = "Obsidian Wave",
            subtitle = "Sculpted dark satin & sapphire rim",
            drawableRes = R.drawable.img_wallpaper_obsidian,
            isLight = false
        ),
        WallpaperOption(
            id = "geometry",
            title = "Golden Ratio",
            subtitle = "Architectural charcoal & bronze edge",
            drawableRes = R.drawable.img_wallpaper_geometry,
            isLight = false
        ),
        WallpaperOption(
            id = "aurora",
            title = "Alpine Mist",
            subtitle = "Twilight slate & serene horizon",
            drawableRes = R.drawable.img_wallpaper_aurora,
            isLight = false
        ),
        WallpaperOption(
            id = "alabaster",
            title = "Alabaster Arc",
            subtitle = "Warm minimalist daylight relief",
            drawableRes = R.drawable.img_wallpaper_alabaster,
            isLight = true
        ),
        WallpaperOption(
            id = "pure_carbon",
            title = "Carbon Zero",
            subtitle = "Ultra-clean matte deep black",
            solidHex = 0xFF090B0F,
            isLight = false
        )
    )

    fun byId(id: String): WallpaperOption =
        all.firstOrNull { it.id == id } ?: all.first()
}

@Immutable
data class LauncherPreferences(
    val wallpaperId: String = "obsidian",
    val customWallpaperUri: String? = null,
    val wallpaperDim: Float = 0.14f,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val accentPreset: AccentPreset = AccentPreset.SAPPHIRE,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val iconSizeDp: Int = 56,
    val monochromeIcons: Boolean = false,
    val showAppLabels: Boolean = true,
    val gridColumns: Int = 4,
    val dockVisible: Boolean = true,
    val animationSpeed: Float = 1.0f, // 0.5f = Fast, 1.0f = Smooth, 1.4f = Relaxed
    val pageCount: Int = 2,
    val dockKeys: List<String> = emptyList(),
    val homeAppKeys: Map<Int, List<String>> = emptyMap(),
    val folders: List<AppFolder> = emptyList(),
    val widgets: List<HomeWidgetConfig> = listOf(
        HomeWidgetConfig(id = "w_clock_0", type = HomeWidgetType.CLOCK_DATE, page = 0),
        HomeWidgetConfig(id = "w_search_0", type = HomeWidgetType.QUICK_SEARCH, page = 0),
        HomeWidgetConfig(id = "w_math_1", type = HomeWidgetType.MATH_CALC, page = 1),
        HomeWidgetConfig(id = "w_battery_1", type = HomeWidgetType.BATTERY_STATUS, page = 1)
    ),
    val drawerSortMode: SortMode = SortMode.ALPHABETICAL,
    // Hybrid Interface System
    val interfaceStyle: InterfaceStyle = InterfaceStyle.HYBRID,
    val controlCenterStyle: PanelVisualStyle = PanelVisualStyle.IOS,
    val notificationStyle: PanelVisualStyle = PanelVisualStyle.ANDROID,
    // Lock Screen Studio
    val lockClockStyle: ClockStyle = ClockStyle.MODERN,
    val lockClockFont: ClockFontChoice = ClockFontChoice.SPACE_GROTESK,
    val lockClockPosition: ClockPosition = ClockPosition.TOP,
    val lockClockColorHex: Long = 0xFFF4F6FB,
    val lockWallpaperId: String = "aurora",
    val lockShowDate: Boolean = true,
    val lockShowBatteryWidget: Boolean = true,
    val lockShowFormulaWidget: Boolean = true,
    // AOD Studio
    val aodClockStyle: ClockStyle = ClockStyle.MINIMAL_MONO,
    val aodClockColorHex: Long = 0xFF9BB4D8,
    val aodClockPosition: ClockPosition = ClockPosition.CENTER,
    val aodShowDate: Boolean = true,
    val aodShowBattery: Boolean = true,
    // iOS Identity Settings (backward-compatible defaults)
    val iosWeatherCity: String = "Abuja",
    val lockShowNotifications: Boolean = true,
    val iosFocusEnabled: Boolean = false,
    val iosControlTiles: List<IosControlTile> = listOf(
        IosControlTile.TORCH,
        IosControlTile.CAMERA,
        IosControlTile.ROTATION,
        IosControlTile.SCREEN_CAST
    )
) {
    val effectiveControlStyle: PanelVisualStyle
        get() = when (interfaceStyle) {
            InterfaceStyle.ANDROID -> PanelVisualStyle.ANDROID
            InterfaceStyle.IOS -> PanelVisualStyle.IOS
            InterfaceStyle.HYBRID -> controlCenterStyle
        }

    val effectiveNotificationStyle: PanelVisualStyle
        get() = when (interfaceStyle) {
            InterfaceStyle.ANDROID -> PanelVisualStyle.ANDROID
            InterfaceStyle.IOS -> PanelVisualStyle.IOS
            InterfaceStyle.HYBRID -> notificationStyle
        }
}

@Immutable
data class DeviceTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val mediaVolumeFraction: Float = 0.5f,
    val flashlightAvailable: Boolean = false,
    val flashlightEnabled: Boolean = false,
    val isDefaultLauncher: Boolean = false,
    val currentTimeMillis: Long = System.currentTimeMillis()
)

enum class StudioSection(val title: String) {
    WALLPAPER("Wallpaper"),
    APPEARANCE("Theme & Icons"),
    LAYOUT("Home & Dock"),
    HYBRID("Hybrid UI")
}

sealed interface LauncherDestination {
    data object Home : LauncherDestination
    data class CustomizationStudio(val initialSection: StudioSection = StudioSection.APPEARANCE) :
        LauncherDestination
    data class LockScreenStudio(val initialAodMode: Boolean = false) : LauncherDestination
}

@Immutable
data class WeatherSnapshot(
    val city: String = "Abuja",
    val temperatureC: Int? = null,
    val highC: Int? = null,
    val lowC: Int? = null,
    val condition: String = "Tap to load",
    val isDay: Boolean = true,
    val isLoading: Boolean = false,
    val errorText: String? = null
)

enum class NotificationAction {
    NONE,
    OPEN_HOME_PICKER,
    OPEN_BATTERY,
    OPEN_FOCUS_SETTINGS,
    OPEN_WEATHER_REFRESH,
    OPEN_STUDIO
}

@Immutable
data class LauncherNotification(
    val id: String,
    val groupKey: String,
    val appLabel: String,
    val title: String,
    val body: String,
    val timestampMillis: Long,
    val isExpanded: Boolean = false,
    val action: NotificationAction = NotificationAction.NONE
)

enum class AppCategory(val title: String) {
    PRODUCTIVITY("Productivity"),
    SOCIAL("Social & Comms"),
    MEDIA("Media & Photo"),
    UTILITIES("Tools & Study"),
    SYSTEM("System"),
    OTHER("Other")
}

enum class IosControlTile(val title: String) {
    TORCH("Torch"),
    CAMERA("Camera"),
    ROTATION("Rotate"),
    SCREEN_CAST("Cast"),
    BATTERY("Battery"),
    DISPLAY("Display"),
    SETTINGS("Settings"),
    LOCK_STUDIO("Lock UI")
}

