package com.example.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

/**
 * Loads real launchable Android applications via PackageManager using targeted <queries>
 * intent visibility (compliant without QUERY_ALL_PACKAGES).
 */
class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val ownPackage: String = context.packageName

    // Bounded bitmap cache keeps launcher memory footprint lean and scrolling silky smooth
    private val iconCache = object : LruCache<String, ImageBitmap>(180) {}

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }

        val apps = resolveInfos
            .mapNotNull { info ->
                val activityInfo = info.activityInfo ?: return@mapNotNull null
                val pkg = activityInfo.packageName ?: return@mapNotNull null
                if (pkg == ownPackage) return@mapNotNull null

                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifEmpty { pkg.substringAfterLast('.') }

                val appInfo = activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

                val lastUpdate = try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        packageManager.getPackageInfo(
                            pkg,
                            PackageManager.PackageInfoFlags.of(0L)
                        ).lastUpdateTime
                    } else {
                        @Suppress("DEPRECATION")
                        packageManager.getPackageInfo(pkg, 0).lastUpdateTime
                    }
                } catch (_: Exception) {
                    0L
                }

                InstalledApp(
                    packageName = pkg,
                    activityName = activityInfo.name,
                    label = label,
                    isSystemApp = isSystem,
                    lastUpdateTime = lastUpdate
                )
            }
            .distinctBy { it.componentKey }
            .sortedBy { it.label.lowercase() }

        apps
    }

    suspend fun getAppIcon(app: InstalledApp): ImageBitmap? = withContext(Dispatchers.IO) {
        iconCache.get(app.componentKey)?.let { return@withContext it }

        val drawable = try {
            packageManager.getActivityIcon(ComponentName(app.packageName, app.activityName))
        } catch (_: Exception) {
            try {
                packageManager.getApplicationIcon(app.packageName)
            } catch (_: Exception) {
                null
            }
        } ?: return@withContext null

        val bitmap = drawableToBitmap(drawable, targetSizePx = 144)
        val imageBitmap = bitmap.asImageBitmap()
        iconCache.put(app.componentKey, imageBitmap)
        imageBitmap
    }

    fun clearIconCache(packageName: String? = null) {
        if (packageName == null) {
            iconCache.evictAll()
        } else {
            val snapshot = iconCache.snapshot()
            snapshot.keys.filter { it.startsWith("$packageName/") }.forEach {
                iconCache.remove(it)
            }
        }
    }

    /** Emits package names whenever an app is installed, updated, or removed on device. */
    fun observePackageChanges(): Flow<String?> = callbackFlow {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val pkg = intent?.data?.schemeSpecificPart
                clearIconCache(pkg)
                trySend(pkg)
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
                // Already unregistered
            }
        }
    }

    fun launchApp(app: InstalledApp): Boolean {
        return try {
            val launchIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(launchIntent)
            true
        } catch (_: Exception) {
            // Fallback to getLaunchIntentForPackage
            try {
                val fallback = packageManager.getLaunchIntentForPackage(app.packageName)
                    ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (fallback != null) {
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openAppInfo(app: InstalledApp): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", app.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun requestUninstall(app: InstalledApp): Boolean {
        if (app.isSystemApp) return false
        return try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", app.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetSizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null &&
            drawable.bitmap.width <= targetSizePx * 2
        ) {
            return drawable.bitmap
        }
        val width = targetSizePx.coerceAtLeast(1)
        val height = targetSizePx.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, width, height)
        drawable.draw(canvas)
        return bitmap
    }
}
