package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "maths_launcher_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_SIZE_DP = intPreferencesKey("icon_size_dp")
        val MONOCHROME_ICONS = booleanPreferencesKey("monochrome_icons")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val DOCK_VISIBLE = booleanPreferencesKey("dock_visible")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val PAGE_COUNT = intPreferencesKey("page_count")
        val DOCK_KEYS_JSON = stringPreferencesKey("dock_keys_json")
        val HOME_APPS_JSON = stringPreferencesKey("home_apps_json")
        val FOLDERS_JSON = stringPreferencesKey("folders_json")
        val WIDGETS_JSON = stringPreferencesKey("widgets_json")
        val DRAWER_SORT_MODE = stringPreferencesKey("drawer_sort_mode")

        // Hybrid Interface
        val INTERFACE_STYLE = stringPreferencesKey("interface_style")
        val CONTROL_CENTER_STYLE = stringPreferencesKey("control_center_style")
        val NOTIFICATION_STYLE = stringPreferencesKey("notification_style")

        // Lock Screen Studio
        val LOCK_CLOCK_STYLE = stringPreferencesKey("lock_clock_style")
        val LOCK_CLOCK_FONT = stringPreferencesKey("lock_clock_font")
        val LOCK_CLOCK_POSITION = stringPreferencesKey("lock_clock_position")
        val LOCK_CLOCK_COLOR = longPreferencesKey("lock_clock_color")
        val LOCK_WALLPAPER_ID = stringPreferencesKey("lock_wallpaper_id")
        val LOCK_SHOW_DATE = booleanPreferencesKey("lock_show_date")
        val LOCK_SHOW_BATTERY = booleanPreferencesKey("lock_show_battery")
        val LOCK_SHOW_FORMULA = booleanPreferencesKey("lock_show_formula")

        // AOD Studio
        val AOD_CLOCK_STYLE = stringPreferencesKey("aod_clock_style")
        val AOD_CLOCK_COLOR = longPreferencesKey("aod_clock_color")
        val AOD_CLOCK_POSITION = stringPreferencesKey("aod_clock_position")
        val AOD_SHOW_DATE = booleanPreferencesKey("aod_show_date")
        val AOD_SHOW_BATTERY = booleanPreferencesKey("aod_show_battery")

        // iOS Identity Settings
        val IOS_WEATHER_CITY = stringPreferencesKey("ios_weather_city")
        val LOCK_SHOW_NOTIFICATIONS = booleanPreferencesKey("lock_show_notifications")
        val IOS_FOCUS_ENABLED = booleanPreferencesKey("ios_focus_enabled")
        val IOS_CONTROL_TILES_JSON = stringPreferencesKey("ios_control_tiles_json")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data.map { p ->
        val defaults = LauncherPreferences()
        LauncherPreferences(
            wallpaperId = p[Keys.WALLPAPER_ID] ?: defaults.wallpaperId,
            customWallpaperUri = p[Keys.CUSTOM_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
            wallpaperDim = p[Keys.WALLPAPER_DIM] ?: defaults.wallpaperDim,
            themeMode = enumOrDefault(p[Keys.THEME_MODE], defaults.themeMode),
            dynamicColor = p[Keys.DYNAMIC_COLOR] ?: defaults.dynamicColor,
            accentPreset = enumOrDefault(p[Keys.ACCENT_PRESET], defaults.accentPreset),
            iconShape = enumOrDefault(p[Keys.ICON_SHAPE], defaults.iconShape),
            iconSizeDp = (p[Keys.ICON_SIZE_DP] ?: defaults.iconSizeDp).coerceIn(44, 68),
            monochromeIcons = p[Keys.MONOCHROME_ICONS] ?: defaults.monochromeIcons,
            showAppLabels = p[Keys.SHOW_APP_LABELS] ?: defaults.showAppLabels,
            gridColumns = (p[Keys.GRID_COLUMNS] ?: defaults.gridColumns).coerceIn(3, 5),
            dockVisible = p[Keys.DOCK_VISIBLE] ?: defaults.dockVisible,
            animationSpeed = (p[Keys.ANIMATION_SPEED] ?: defaults.animationSpeed).coerceIn(0.5f, 1.5f),
            pageCount = (p[Keys.PAGE_COUNT] ?: defaults.pageCount).coerceIn(1, 4),
            dockKeys = decodeStringList(p[Keys.DOCK_KEYS_JSON]),
            homeAppKeys = decodeHomeAppsMap(p[Keys.HOME_APPS_JSON]),
            folders = decodeFolders(p[Keys.FOLDERS_JSON]),
            widgets = p[Keys.WIDGETS_JSON]?.let { decodeWidgets(it) } ?: defaults.widgets,
            drawerSortMode = enumOrDefault(p[Keys.DRAWER_SORT_MODE], defaults.drawerSortMode),
            interfaceStyle = enumOrDefault(p[Keys.INTERFACE_STYLE], defaults.interfaceStyle),
            controlCenterStyle = enumOrDefault(
                p[Keys.CONTROL_CENTER_STYLE],
                defaults.controlCenterStyle
            ),
            notificationStyle = enumOrDefault(
                p[Keys.NOTIFICATION_STYLE],
                defaults.notificationStyle
            ),
            lockClockStyle = enumOrDefault(p[Keys.LOCK_CLOCK_STYLE], defaults.lockClockStyle),
            lockClockFont = enumOrDefault(p[Keys.LOCK_CLOCK_FONT], defaults.lockClockFont),
            lockClockPosition = enumOrDefault(
                p[Keys.LOCK_CLOCK_POSITION],
                defaults.lockClockPosition
            ),
            lockClockColorHex = p[Keys.LOCK_CLOCK_COLOR] ?: defaults.lockClockColorHex,
            lockWallpaperId = p[Keys.LOCK_WALLPAPER_ID] ?: defaults.lockWallpaperId,
            lockShowDate = p[Keys.LOCK_SHOW_DATE] ?: defaults.lockShowDate,
            lockShowBatteryWidget = p[Keys.LOCK_SHOW_BATTERY] ?: defaults.lockShowBatteryWidget,
            lockShowFormulaWidget = p[Keys.LOCK_SHOW_FORMULA] ?: defaults.lockShowFormulaWidget,
            aodClockStyle = enumOrDefault(p[Keys.AOD_CLOCK_STYLE], defaults.aodClockStyle),
            aodClockColorHex = p[Keys.AOD_CLOCK_COLOR] ?: defaults.aodClockColorHex,
            aodClockPosition = enumOrDefault(p[Keys.AOD_CLOCK_POSITION], defaults.aodClockPosition),
            aodShowDate = p[Keys.AOD_SHOW_DATE] ?: defaults.aodShowDate,
            aodShowBattery = p[Keys.AOD_SHOW_BATTERY] ?: defaults.aodShowBattery,
            iosWeatherCity = p[Keys.IOS_WEATHER_CITY]?.takeIf { it.isNotBlank() } ?: defaults.iosWeatherCity,
            lockShowNotifications = p[Keys.LOCK_SHOW_NOTIFICATIONS] ?: defaults.lockShowNotifications,
            iosFocusEnabled = p[Keys.IOS_FOCUS_ENABLED] ?: defaults.iosFocusEnabled,
            iosControlTiles = decodeControlTiles(p[Keys.IOS_CONTROL_TILES_JSON], defaults.iosControlTiles)
        )
    }

    suspend fun update(transform: (LauncherPreferences) -> LauncherPreferences) {
        context.launcherDataStore.edit { p ->
            val current = mapFrom(p)
            val next = transform(current)
            p[Keys.WALLPAPER_ID] = next.wallpaperId
            p[Keys.CUSTOM_WALLPAPER_URI] = next.customWallpaperUri.orEmpty()
            p[Keys.WALLPAPER_DIM] = next.wallpaperDim
            p[Keys.THEME_MODE] = next.themeMode.name
            p[Keys.DYNAMIC_COLOR] = next.dynamicColor
            p[Keys.ACCENT_PRESET] = next.accentPreset.name
            p[Keys.ICON_SHAPE] = next.iconShape.name
            p[Keys.ICON_SIZE_DP] = next.iconSizeDp
            p[Keys.MONOCHROME_ICONS] = next.monochromeIcons
            p[Keys.SHOW_APP_LABELS] = next.showAppLabels
            p[Keys.GRID_COLUMNS] = next.gridColumns
            p[Keys.DOCK_VISIBLE] = next.dockVisible
            p[Keys.ANIMATION_SPEED] = next.animationSpeed
            p[Keys.PAGE_COUNT] = next.pageCount
            p[Keys.DOCK_KEYS_JSON] = encodeStringList(next.dockKeys)
            p[Keys.HOME_APPS_JSON] = encodeHomeAppsMap(next.homeAppKeys)
            p[Keys.FOLDERS_JSON] = encodeFolders(next.folders)
            p[Keys.WIDGETS_JSON] = encodeWidgets(next.widgets)
            p[Keys.DRAWER_SORT_MODE] = next.drawerSortMode.name
            p[Keys.INTERFACE_STYLE] = next.interfaceStyle.name
            p[Keys.CONTROL_CENTER_STYLE] = next.controlCenterStyle.name
            p[Keys.NOTIFICATION_STYLE] = next.notificationStyle.name
            p[Keys.LOCK_CLOCK_STYLE] = next.lockClockStyle.name
            p[Keys.LOCK_CLOCK_FONT] = next.lockClockFont.name
            p[Keys.LOCK_CLOCK_POSITION] = next.lockClockPosition.name
            p[Keys.LOCK_CLOCK_COLOR] = next.lockClockColorHex
            p[Keys.LOCK_WALLPAPER_ID] = next.lockWallpaperId
            p[Keys.LOCK_SHOW_DATE] = next.lockShowDate
            p[Keys.LOCK_SHOW_BATTERY] = next.lockShowBatteryWidget
            p[Keys.LOCK_SHOW_FORMULA] = next.lockShowFormulaWidget
            p[Keys.AOD_CLOCK_STYLE] = next.aodClockStyle.name
            p[Keys.AOD_CLOCK_COLOR] = next.aodClockColorHex
            p[Keys.AOD_CLOCK_POSITION] = next.aodClockPosition.name
            p[Keys.AOD_SHOW_DATE] = next.aodShowDate
            p[Keys.AOD_SHOW_BATTERY] = next.aodShowBattery
            p[Keys.IOS_WEATHER_CITY] = next.iosWeatherCity
            p[Keys.LOCK_SHOW_NOTIFICATIONS] = next.lockShowNotifications
            p[Keys.IOS_FOCUS_ENABLED] = next.iosFocusEnabled
            p[Keys.IOS_CONTROL_TILES_JSON] = encodeStringList(next.iosControlTiles.map { it.name })
        }
    }

    private fun mapFrom(p: Preferences): LauncherPreferences {
        val defaults = LauncherPreferences()
        return LauncherPreferences(
            wallpaperId = p[Keys.WALLPAPER_ID] ?: defaults.wallpaperId,
            customWallpaperUri = p[Keys.CUSTOM_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
            wallpaperDim = p[Keys.WALLPAPER_DIM] ?: defaults.wallpaperDim,
            themeMode = enumOrDefault(p[Keys.THEME_MODE], defaults.themeMode),
            dynamicColor = p[Keys.DYNAMIC_COLOR] ?: defaults.dynamicColor,
            accentPreset = enumOrDefault(p[Keys.ACCENT_PRESET], defaults.accentPreset),
            iconShape = enumOrDefault(p[Keys.ICON_SHAPE], defaults.iconShape),
            iconSizeDp = (p[Keys.ICON_SIZE_DP] ?: defaults.iconSizeDp).coerceIn(44, 68),
            monochromeIcons = p[Keys.MONOCHROME_ICONS] ?: defaults.monochromeIcons,
            showAppLabels = p[Keys.SHOW_APP_LABELS] ?: defaults.showAppLabels,
            gridColumns = (p[Keys.GRID_COLUMNS] ?: defaults.gridColumns).coerceIn(3, 5),
            dockVisible = p[Keys.DOCK_VISIBLE] ?: defaults.dockVisible,
            animationSpeed = (p[Keys.ANIMATION_SPEED] ?: defaults.animationSpeed).coerceIn(0.5f, 1.5f),
            pageCount = (p[Keys.PAGE_COUNT] ?: defaults.pageCount).coerceIn(1, 4),
            dockKeys = decodeStringList(p[Keys.DOCK_KEYS_JSON]),
            homeAppKeys = decodeHomeAppsMap(p[Keys.HOME_APPS_JSON]),
            folders = decodeFolders(p[Keys.FOLDERS_JSON]),
            widgets = p[Keys.WIDGETS_JSON]?.let { decodeWidgets(it) } ?: defaults.widgets,
            drawerSortMode = enumOrDefault(p[Keys.DRAWER_SORT_MODE], defaults.drawerSortMode),
            interfaceStyle = enumOrDefault(p[Keys.INTERFACE_STYLE], defaults.interfaceStyle),
            controlCenterStyle = enumOrDefault(p[Keys.CONTROL_CENTER_STYLE], defaults.controlCenterStyle),
            notificationStyle = enumOrDefault(p[Keys.NOTIFICATION_STYLE], defaults.notificationStyle),
            lockClockStyle = enumOrDefault(p[Keys.LOCK_CLOCK_STYLE], defaults.lockClockStyle),
            lockClockFont = enumOrDefault(p[Keys.LOCK_CLOCK_FONT], defaults.lockClockFont),
            lockClockPosition = enumOrDefault(p[Keys.LOCK_CLOCK_POSITION], defaults.lockClockPosition),
            lockClockColorHex = p[Keys.LOCK_CLOCK_COLOR] ?: defaults.lockClockColorHex,
            lockWallpaperId = p[Keys.LOCK_WALLPAPER_ID] ?: defaults.lockWallpaperId,
            lockShowDate = p[Keys.LOCK_SHOW_DATE] ?: defaults.lockShowDate,
            lockShowBatteryWidget = p[Keys.LOCK_SHOW_BATTERY] ?: defaults.lockShowBatteryWidget,
            lockShowFormulaWidget = p[Keys.LOCK_SHOW_FORMULA] ?: defaults.lockShowFormulaWidget,
            aodClockStyle = enumOrDefault(p[Keys.AOD_CLOCK_STYLE], defaults.aodClockStyle),
            aodClockColorHex = p[Keys.AOD_CLOCK_COLOR] ?: defaults.aodClockColorHex,
            aodClockPosition = enumOrDefault(p[Keys.AOD_CLOCK_POSITION], defaults.aodClockPosition),
            aodShowDate = p[Keys.AOD_SHOW_DATE] ?: defaults.aodShowDate,
            aodShowBattery = p[Keys.AOD_SHOW_BATTERY] ?: defaults.aodShowBattery,
            iosWeatherCity = p[Keys.IOS_WEATHER_CITY]?.takeIf { it.isNotBlank() } ?: defaults.iosWeatherCity,
            lockShowNotifications = p[Keys.LOCK_SHOW_NOTIFICATIONS] ?: defaults.lockShowNotifications,
            iosFocusEnabled = p[Keys.IOS_FOCUS_ENABLED] ?: defaults.iosFocusEnabled,
            iosControlTiles = decodeControlTiles(p[Keys.IOS_CONTROL_TILES_JSON], defaults.iosControlTiles)
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T {
        if (value == null) return default
        return runCatching { enumValueOf<T>(value) }.getOrDefault(default)
    }

    private fun encodeStringList(list: List<String>): String =
        JSONArray().apply { list.forEach { put(it) } }.toString()

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun encodeHomeAppsMap(map: Map<Int, List<String>>): String {
        val obj = JSONObject()
        map.forEach { (page, keys) ->
            obj.put(page.toString(), JSONArray().apply { keys.forEach { put(it) } })
        }
        return obj.toString()
    }

    private fun decodeHomeAppsMap(raw: String?): Map<Int, List<String>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val page = key.toIntOrNull() ?: return@forEach
                    val arr = obj.optJSONArray(key) ?: return@forEach
                    put(page, List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() })
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeFolders(folders: List<AppFolder>): String {
        val arr = JSONArray()
        folders.forEach { folder ->
            arr.put(
                JSONObject().apply {
                    put("id", folder.id)
                    put("name", folder.name)
                    put("page", folder.page)
                    put("keys", JSONArray().apply { folder.componentKeys.forEach { put(it) } })
                }
            )
        }
        return arr.toString()
    }

    private fun decodeFolders(raw: String?): List<AppFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                val keysArr = o.optJSONArray("keys") ?: JSONArray()
                AppFolder(
                    id = o.optString("id", "folder_$idx"),
                    name = o.optString("name", "Folder"),
                    componentKeys = List(keysArr.length()) { keysArr.optString(it) }
                        .filter { it.isNotBlank() },
                    page = o.optInt("page", 0)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeWidgets(widgets: List<HomeWidgetConfig>): String {
        val arr = JSONArray()
        widgets.forEach { widget ->
            arr.put(
                JSONObject().apply {
                    put("id", widget.id)
                    put("type", widget.type.name)
                    put("page", widget.page)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeWidgets(raw: String?): List<HomeWidgetConfig> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                HomeWidgetConfig(
                    id = o.optString("id", "widget_$idx"),
                    type = enumOrDefault(o.optString("type"), HomeWidgetType.CLOCK_DATE),
                    page = o.optInt("page", 0)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun decodeControlTiles(raw: String?, defaults: List<IosControlTile>): List<IosControlTile> {
        val names = decodeStringList(raw)
        if (names.isEmpty()) return defaults
        val parsed = names.mapNotNull { name ->
            runCatching { enumValueOf<IosControlTile>(name) }.getOrNull()
        }.distinct().take(4)
        return if (parsed.isEmpty()) defaults else parsed
    }
}
