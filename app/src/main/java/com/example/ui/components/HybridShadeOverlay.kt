package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AirplanemodeActive
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.data.LauncherPreferences
import com.example.data.PanelVisualStyle
import com.example.data.StudioSection
import com.example.data.SystemActionsHelper
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusPositive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HybridShadeOverlay(
    preferences: LauncherPreferences,
    telemetry: DeviceTelemetry,
    notifications: List<com.example.data.LauncherNotification> = emptyList(),
    isMediaActive: Boolean = false,
    windowBrightness: Float,
    onDismiss: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenStudio: (StudioSection) -> Unit,
    onOpenLockStudio: () -> Unit,
    onMediaPrev: () -> Unit = {},
    onMediaPlayPause: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onToggleFocus: () -> Unit = {},
    onCameraClick: () -> Unit = {},
    onRotationClick: () -> Unit = {},
    onScreenCastClick: () -> Unit = {},
    onExpandNotification: (String) -> Unit = {},
    onDismissNotification: (String) -> Unit = {},
    onClearAllNotifications: () -> Unit = {},
    onRestoreNotifications: () -> Unit = {},
    onNotificationAction: (com.example.data.LauncherNotification) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val controlStyle = preferences.effectiveControlStyle
    val notifStyle = preferences.effectiveNotificationStyle

    // Full iOS Identity uses the dedicated Control Center + Notification Center matching reference
    if (controlStyle == PanelVisualStyle.IOS && notifStyle == PanelVisualStyle.IOS) {
        IosControlCenterOverlay(
            preferences = preferences,
            telemetry = telemetry,
            notifications = notifications,
            isMediaActive = isMediaActive,
            windowBrightness = windowBrightness,
            onDismiss = onDismiss,
            onToggleFlashlight = onToggleFlashlight,
            onVolumeChange = onVolumeChange,
            onBrightnessChange = onBrightnessChange,
            onMediaPrev = onMediaPrev,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onToggleFocus = onToggleFocus,
            onCameraClick = onCameraClick,
            onRotationClick = onRotationClick,
            onScreenCastClick = onScreenCastClick,
            onOpenStudio = onOpenStudio,
            onOpenLockStudio = onOpenLockStudio,
            onExpandNotification = onExpandNotification,
            onDismissNotification = onDismissNotification,
            onClearAllNotifications = onClearAllNotifications,
            onRestoreNotifications = onRestoreNotifications,
            onNotificationAction = onNotificationAction,
            modifier = modifier
        )
        return
    }

    val effectiveBrightness = if (windowBrightness < 0f) 0.72f else windowBrightness

    val dateStr = remember(telemetry.currentTimeMillis / 60_000L) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(telemetry.currentTimeMillis))
    }
    val timeStr = remember(telemetry.currentTimeMillis / 30_000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(telemetry.currentTimeMillis))
    }

    val panelTint = if (controlStyle == PanelVisualStyle.IOS) {
        Color(0xD90E131D)
    } else {
        MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(panelTint)
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .clickable(enabled = false) {}
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .testTag("hybrid_shade_panel")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = SpaceGrotesk),
                        color = Color(0xFFF3F6FB)
                    )
                    Text(
                        text = "$dateStr  ·  ${preferences.interfaceStyle.title.uppercase(Locale.getDefault())} MODE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onOpenStudio(StudioSection.HYBRID) }) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Configure Hybrid UI",
                            tint = Color(0xFFE6ECF6),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close_overlay),
                            tint = Color(0xFFE6ECF6),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Control Center section adapts cleanly between Android Style and iOS Style
            if (controlStyle == PanelVisualStyle.IOS) {
                IosControlCenterBlock(
                    telemetry = telemetry,
                    brightness = effectiveBrightness,
                    onToggleFlashlight = onToggleFlashlight,
                    onVolumeChange = onVolumeChange,
                    onBrightnessChange = onBrightnessChange,
                    onOpenInternet = { SystemActionsHelper.openInternetPanel(context) },
                    onOpenBluetooth = { SystemActionsHelper.openBluetoothSettings(context) },
                    onOpenAirplane = { SystemActionsHelper.openAirplaneSettings(context) },
                    onOpenDisplay = { SystemActionsHelper.openDisplaySettings(context) },
                    onOpenBattery = { SystemActionsHelper.openBatterySettings(context) },
                    onOpenSettings = { SystemActionsHelper.openSystemSettings(context) },
                    onOpenLockStudio = onOpenLockStudio
                )
            } else {
                AndroidQuickSettingsBlock(
                    telemetry = telemetry,
                    brightness = effectiveBrightness,
                    onToggleFlashlight = onToggleFlashlight,
                    onVolumeChange = onVolumeChange,
                    onBrightnessChange = onBrightnessChange,
                    onOpenInternet = { SystemActionsHelper.openInternetPanel(context) },
                    onOpenBluetooth = { SystemActionsHelper.openBluetoothSettings(context) },
                    onOpenAirplane = { SystemActionsHelper.openAirplaneSettings(context) },
                    onOpenDisplay = { SystemActionsHelper.openDisplaySettings(context) },
                    onOpenBattery = { SystemActionsHelper.openBatterySettings(context) },
                    onOpenSettings = { SystemActionsHelper.openSystemSettings(context) },
                    onOpenLockStudio = onOpenLockStudio
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Launcher-side status & honest notification disclosure (adapts to notificationStyle!)
            Text(
                text = if (notifStyle == PanelVisualStyle.IOS) "STATUS CENTER" else "LAUNCHER STATUS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    letterSpacing = 1.3.sp
                ),
                color = Color(0xFF9BA6B8),
                modifier = Modifier.padding(bottom = 10.dp)
            )

            StatusCard(
                style = notifStyle,
                icon = if (telemetry.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryStd,
                title = "Device Power · ${telemetry.batteryPercent}%",
                subtitle = if (telemetry.isCharging) "Connected to charger · Tap for battery settings" else "On battery · Tap for usage summary",
                accent = if (telemetry.isCharging) StatusPositive else MaterialTheme.colorScheme.primary,
                onClick = { SystemActionsHelper.openBatterySettings(context) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            StatusCard(
                style = notifStyle,
                icon = Icons.Outlined.Settings,
                title = if (telemetry.isDefaultLauncher) "Maths Launcher Active" else "Not Default Home App",
                subtitle = if (telemetry.isDefaultLauncher) {
                    "Tap to review default home app settings"
                } else {
                    "Tap to select Maths Launcher as your Android HOME app"
                },
                accent = if (telemetry.isDefaultLauncher) StatusPositive else Color(0xFFEAB354),
                onClick = { SystemActionsHelper.openDefaultHomePicker(context) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            StatusCard(
                style = notifStyle,
                icon = Icons.Outlined.Info,
                title = "Android Notification Privacy",
                subtitle = stringResource(R.string.os_limit_control_center),
                accent = Color(0xFF9BA6B8),
                onClick = { SystemActionsHelper.openNotificationSettings(context) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun IosControlCenterBlock(
    telemetry: DeviceTelemetry,
    brightness: Float,
    onToggleFlashlight: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenInternet: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenAirplane: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLockStudio: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Connectivity 2x2 tile
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0x26FFFFFF))
                    .border(0.6.dp, Color(0x2EFFFFFF), RoundedCornerShape(26.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IosCircleAction(Icons.Outlined.Wifi, "Internet", MaterialTheme.colorScheme.primary, onOpenInternet)
                    IosCircleAction(Icons.Outlined.Bluetooth, "Bluetooth", Color(0xFF60A5FA), onOpenBluetooth)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IosCircleAction(Icons.Outlined.AirplanemodeActive, "Airplane", Color(0xFFEAB354), onOpenAirplane)
                    IosCircleAction(Icons.Outlined.Settings, "Settings", Color(0xFF9BA6B8), onOpenSettings)
                }
            }

            // Right utility tiles
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IosSquareTile(
                        icon = if (telemetry.flashlightEnabled) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                        label = "Torch",
                        active = telemetry.flashlightEnabled,
                        onClick = onToggleFlashlight,
                        modifier = Modifier.weight(1f)
                    )
                    IosSquareTile(
                        icon = Icons.Outlined.LockClock,
                        label = "Lock UI",
                        active = false,
                        onClick = onOpenLockStudio,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IosSquareTile(
                        icon = Icons.Outlined.Brightness6,
                        label = "Display",
                        active = false,
                        onClick = onOpenDisplay,
                        modifier = Modifier.weight(1f)
                    )
                    IosSquareTile(
                        icon = Icons.Outlined.BatteryStd,
                        label = "${telemetry.batteryPercent}%",
                        active = telemetry.isCharging,
                        onClick = onOpenBattery,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Sliders
        GlassSliderCard(
            icon = Icons.Outlined.Brightness6,
            label = "Launcher Brightness",
            value = brightness,
            onValueChange = onBrightnessChange,
            rounded = 22
        )
        GlassSliderCard(
            icon = Icons.Outlined.VolumeUp,
            label = "Media Volume",
            value = telemetry.mediaVolumeFraction,
            onValueChange = onVolumeChange,
            rounded = 22
        )
    }
}

@Composable
private fun IosCircleAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.24f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun IosSquareTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (active) Color(0xFFF3F6FB) else Color(0x26FFFFFF)
    val fg = if (active) Color(0xFF0A0D12) else Color(0xFFF3F6FB)
    Column(
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .border(0.6.dp, Color(0x2AFFFFFF), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = fg, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

@Composable
private fun AndroidQuickSettingsBlock(
    telemetry: DeviceTelemetry,
    brightness: Float,
    onToggleFlashlight: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenInternet: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenAirplane: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLockStudio: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Brightness pill first (classic modern Android quick settings hierarchy)
        GlassSliderCard(
            icon = Icons.Outlined.Brightness6,
            label = "Launcher Brightness",
            value = brightness,
            onValueChange = onBrightnessChange,
            rounded = 28
        )
        GlassSliderCard(
            icon = Icons.Outlined.VolumeUp,
            label = "Media Volume",
            value = telemetry.mediaVolumeFraction,
            onValueChange = onVolumeChange,
            rounded = 28
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AndroidPillTile(Icons.Outlined.Wifi, "Internet", "Panel", false, onOpenInternet, Modifier.weight(1f))
            AndroidPillTile(Icons.Outlined.Bluetooth, "Bluetooth", "Settings", false, onOpenBluetooth, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AndroidPillTile(
                icon = if (telemetry.flashlightEnabled) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                title = "Flashlight",
                subtitle = if (telemetry.flashlightEnabled) "On" else "Off",
                active = telemetry.flashlightEnabled,
                onClick = onToggleFlashlight,
                modifier = Modifier.weight(1f)
            )
            AndroidPillTile(
                icon = Icons.Outlined.BatteryStd,
                title = "Battery",
                subtitle = "${telemetry.batteryPercent}%",
                active = telemetry.isCharging,
                onClick = onOpenBattery,
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AndroidPillTile(Icons.Outlined.AirplanemodeActive, "Airplane", "Settings", false, onOpenAirplane, Modifier.weight(1f))
            AndroidPillTile(Icons.Outlined.Brightness6, "Display", "System", false, onOpenDisplay, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AndroidPillTile(Icons.Outlined.LockClock, "Lock Studio", "Preview", false, onOpenLockStudio, Modifier.weight(1f))
            AndroidPillTile(Icons.Outlined.Settings, "System", "Settings", false, onOpenSettings, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AndroidPillTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (active) MaterialTheme.colorScheme.primary else Color(0xFF1A2230)
    val fg = if (active) Color(0xFF0A0D12) else Color(0xFFF3F6FB)
    Row(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = fg, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fg
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = fg.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun GlassSliderCard(
    icon: ImageVector,
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    rounded: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(rounded.dp))
            .background(Color(0x22FFFFFF))
            .border(0.6.dp, Color(0x26FFFFFF), RoundedCornerShape(rounded.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = Color(0xFFE6ECF6), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = label, style = MaterialTheme.typography.labelLarge, color = Color(0xFFE6ECF6))
            }
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = Color(0xFFB6C2D4)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f)
            )
        )
    }
}

@Composable
private fun StatusCard(
    style: PanelVisualStyle,
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    val shape = if (style == PanelVisualStyle.IOS) RoundedCornerShape(22.dp) else RoundedCornerShape(16.dp)
    val bg = if (style == PanelVisualStyle.IOS) Color(0x26FFFFFF) else Color(0xFF171E2A)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .border(0.6.dp, Color(0x24FFFFFF), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(if (style == PanelVisualStyle.IOS) RoundedCornerShape(10.dp) else CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = Color(0xFFF3F6FB))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFAEB9CB)
            )
        }
    }
}
