package com.example.data

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Wraps real, policy-compliant Android system integrations (zero prohibited permissions).
 */
object SystemActionsHelper {

    fun isDefaultLauncher(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun openDefaultHomePicker(context: Context) {
        val intents = listOf(
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in intents) {
            if (tryStart(context, intent)) return
        }
    }

    fun openInternetPanel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (tryStart(context, Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))) return
        }
        tryStart(context, Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    fun openVolumePanel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (tryStart(context, Intent(Settings.Panel.ACTION_VOLUME))) return
        }
        tryStart(context, Intent(Settings.ACTION_SOUND_SETTINGS))
    }

    fun openBluetoothSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openDisplaySettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }

    fun openBatterySettings(context: Context) {
        tryStart(context, Intent(Intent.ACTION_POWER_USAGE_SUMMARY)) ||
            tryStart(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openAirplaneSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
    }

    fun openNotificationSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openSystemSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openMobileDataSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            if (tryStart(context, Intent(Settings.ACTION_DATA_USAGE_SETTINGS))) return
        }
        if (tryStart(context, Intent(Settings.ACTION_DATA_ROAMING_SETTINGS))) return
        openInternetPanel(context)
    }

    fun openCameraApp(context: Context): Boolean {
        return tryStart(context, Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)) ||
            tryStart(context, Intent(MediaStore.ACTION_IMAGE_CAPTURE))
    }

    fun openFocusDndSettings(context: Context) {
        tryStart(context, Intent(Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS)) ||
            tryStart(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) ||
            tryStart(context, Intent(Settings.ACTION_SOUND_SETTINGS))
    }

    fun openScreenCastSettings(context: Context) {
        if (!tryStart(context, Intent(Settings.ACTION_CAST_SETTINGS))) {
            openDisplaySettings(context)
        }
    }

    fun isMediaPlaying(context: Context): Boolean {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return audio.isMusicActive
    }

    fun dispatchMediaKey(context: Context, keyCode: Int): Boolean {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return try {
            val now = SystemClock.uptimeMillis()
            audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun categorizeApp(app: InstalledApp): AppCategory {
        val key = "${app.label} ${app.packageName}".lowercase()
        return when {
            key.containsAny("whatsapp", "telegram", "message", "sms", "dialer", "phone", "call", "contact", "chat", "discord", "instagram", "facebook", "twitter", "snap", "reddit", "signal", "mail", "gmail") -> AppCategory.SOCIAL
            key.containsAny("calc", "note", "doc", "sheet", "slide", "calendar", "clock", "math", "study", "school", "physics", "chem", "pdf", "office", "drive", "tasks", "keep", "notion", "book") -> AppCategory.PRODUCTIVITY
            key.containsAny("youtube", "music", "spotify", "netflix", "video", "gallery", "photo", "camera", "movie", "media", "podcast", "audio", "recorder") -> AppCategory.MEDIA
            key.containsAny("settings", "system", "security", "update", "google play", "store", "vending") -> AppCategory.SYSTEM
            key.containsAny("file", "browser", "chrome", "firefox", "edge", "maps", "weather", "compass", "translate", "search", "tool", "utility", "qr", "scan", "download") -> AppCategory.UTILITIES
            app.isSystemApp -> AppCategory.SYSTEM
            else -> AppCategory.OTHER
        }
    }

    private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }

    /**
     * Fetches real current weather from Open-Meteo (free, no API key required).
     */
    suspend fun fetchWeatherForCity(city: String): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanCity = city.trim().ifEmpty { "Abuja" }
            val encoded = URLEncoder.encode(cleanCity, "UTF-8")
            val geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json"
            val geoJson = JSONObject(httpGet(geoUrl))
            val results = geoJson.optJSONArray("results")
                ?: error("City not found")
            if (results.length() == 0) error("City not found")
            val place = results.getJSONObject(0)
            val lat = place.getDouble("latitude")
            val lon = place.getDouble("longitude")
            val resolvedName = place.optString("name", cleanCity)

            val weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code,is_day" +
                "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"
            val forecastJson = JSONObject(httpGet(weatherUrl))
            val current = forecastJson.getJSONObject("current")
            val temp = current.getDouble("temperature_2m").roundToInt()
            val code = current.optInt("weather_code", 0)
            val isDay = current.optInt("is_day", 1) == 1

            val daily = forecastJson.optJSONObject("daily")
            val high = daily?.optJSONArray("temperature_2m_max")?.optDouble(0)?.roundToInt()
            val low = daily?.optJSONArray("temperature_2m_min")?.optDouble(0)?.roundToInt()

            WeatherSnapshot(
                city = resolvedName,
                temperatureC = temp,
                highC = high,
                lowC = low,
                condition = weatherCodeLabel(code),
                isDay = isDay,
                isLoading = false,
                errorText = null
            )
        }
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) error("HTTP $code")
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun weatherCodeLabel(code: Int): String = when (code) {
        0 -> "Clear"
        1 -> "Mostly Clear"
        2 -> "Partly Cloudy"
        3 -> "Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67 -> "Rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair"
    }

    private fun tryStart(context: Context, intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun readBatterySnapshot(context: Context): Pair<Int, Boolean> {
        val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        val chargeStatus = status?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = chargeStatus == BatteryManager.BATTERY_STATUS_CHARGING ||
            chargeStatus == BatteryManager.BATTERY_STATUS_FULL
        return percent.coerceIn(0, 100) to charging
    }

    fun getMediaVolumeFraction(context: Context): Float {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0.5f
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setMediaVolumeFraction(context: Context, fraction: Float) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt()
        try {
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: SecurityException) {
            // Do Not Disturb mode may restrict programmatic volume adjustment
        }
    }

    private fun findTorchCameraId(context: Context): String? {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
            return null
        }
        val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            ?: return null
        return try {
            camManager.cameraIdList.firstOrNull { id ->
                val chars = camManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) ==
                    CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            }
        } catch (_: Exception) {
            null
        }
    }

    fun isFlashlightAvailable(context: Context): Boolean = findTorchCameraId(context) != null

    fun setFlashlightEnabled(context: Context, enable: Boolean): Boolean {
        val camId = findTorchCameraId(context) ?: return false
        val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            ?: return false
        return try {
            camManager.setTorchMode(camId, enable)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Applies a real bundled or Photo Picker wallpaper to the Android system.
     * Uses WallpaperManager.FLAG_SYSTEM / FLAG_LOCK (supported on API 24+).
     */
    suspend fun applySystemWallpaper(
        context: Context,
        option: WallpaperOption?,
        customUri: String?,
        applyToLockScreen: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val manager = WallpaperManager.getInstance(context)
            val bitmap: Bitmap = when {
                !customUri.isNullOrBlank() -> {
                    val uri = Uri.parse(customUri)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    } ?: error("Could not read selected image.")
                }
                option?.drawableRes != null -> {
                    BitmapFactory.decodeResource(context.resources, option.drawableRes)
                        ?: error("Could not decode bundled wallpaper.")
                }
                option?.solidHex != null -> {
                    val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bmp)
                    canvas.drawColor(option.solidHex.toInt())
                    bmp
                }
                else -> error("No wallpaper selected.")
            }

            val flag = if (applyToLockScreen) {
                WallpaperManager.FLAG_LOCK
            } else {
                WallpaperManager.FLAG_SYSTEM
            }
            manager.setBitmap(bitmap, null, true, flag)
            Unit
        }
    }

    /**
     * Pure Kotlin arithmetic evaluator for Maths Launcher's interactive Quick Formula widget.
     * Supports +, -, *, /, ^, %, parentheses, decimals, and unicode × ÷ −.
     */
    fun evaluateExpression(rawInput: String): String? {
        val cleaned = rawInput
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", Math.PI.toString())
            .replace(" ", "")
        if (cleaned.isEmpty()) return null
        return try {
            val parser = ExprParser(cleaned)
            val value = parser.parse()
            if (parser.pos != cleaned.length || !value.isFinite()) return null
            if (value == value.toLong().toDouble()) {
                value.toLong().toString()
            } else {
                "%.6f".format(value).trimEnd('0').trimEnd('.')
            }
        } catch (_: Exception) {
            null
        }
    }

    private class ExprParser(private val s: String) {
        var pos = 0

        fun parse(): Double = parseAddSub()

        private fun parseAddSub(): Double {
            var left = parseMulDiv()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; left += parseMulDiv() }
                    '-' -> { pos++; left -= parseMulDiv() }
                    else -> break
                }
            }
            return left
        }

        private fun parseMulDiv(): Double {
            var left = parsePower()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; left *= parsePower() }
                    '/' -> {
                        pos++
                        val d = parsePower()
                        if (d == 0.0) return Double.NaN
                        left /= d
                    }
                    '%' -> {
                        pos++
                        val d = parsePower()
                        if (d == 0.0) return Double.NaN
                        left %= d
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parsePower(): Double {
            var base = parseUnary()
            if (pos < s.length && s[pos] == '^') {
                pos++
                val exp = parsePower()
                base = base.pow(exp)
            }
            return base
        }

        private fun parseUnary(): Double {
            if (pos < s.length) {
                if (s[pos] == '+') { pos++; return parseUnary() }
                if (s[pos] == '-') { pos++; return -parseUnary() }
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            if (pos < s.length && s[pos] == '(') {
                pos++
                val v = parseAddSub()
                if (pos >= s.length || s[pos] != ')') error("Missing ')'")
                pos++
                return v
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) error("Unexpected char")
            return s.substring(start, pos).toDouble()
        }
    }
}
