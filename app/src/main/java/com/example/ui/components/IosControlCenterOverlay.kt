package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.data.IosControlTile
import com.example.data.LauncherNotification
import com.example.data.LauncherPreferences
import com.example.data.StudioSection
import com.example.data.SystemActionsHelper
import com.example.ui.theme.SpaceGrotesk
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IosControlCenterOverlay(
    preferences: LauncherPreferences,
    telemetry: DeviceTelemetry,
    notifications: List<LauncherNotification>,
    isMediaActive: Boolean,
    windowBrightness: Float,
    onDismiss: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onToggleFocus: () -> Unit,
    onCameraClick: () -> Unit,
    onRotationClick: () -> Unit,
    onScreenCastClick: () -> Unit,
    onOpenStudio: (StudioSection) -> Unit,
    onOpenLockStudio: () -> Unit,
    onExpandNotification: (String) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onRestoreNotifications: () -> Unit,
    onNotificationAction: (LauncherNotification) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val effectiveBrightness = if (windowBrightness < 0f) 0.65f else windowBrightness
    val nowDate = remember(telemetry.currentTimeMillis / 30_000L) { Date(telemetry.currentTimeMillis) }
    val timeText = remember(nowDate) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(nowDate) }
    val dateText = remember(telemetry.currentTimeMillis / 60_000L) {
        SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(nowDate)
    }

    // Group notifications by groupKey for clean iOS stacking presentation
    val groupedNotifications = remember(notifications) {
        notifications.groupBy { it.groupKey }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xC90D1633),
                        Color(0xD41B1948),
                        Color(0xDC3C1D5F)
                    )
                )
            )
            .clickable(onClick = onDismiss)
            .testTag("ios_control_center_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .clickable(enabled = false) {}
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top Clock & Circular Action Row (matches reference)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = SpaceGrotesk,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Light,
                            lineHeight = 50.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IosHeaderCircleButton(
                        icon = Icons.Outlined.PowerSettingsNew,
                        contentDescription = "Close Control Center",
                        onClick = onDismiss,
                        testTag = "ios_cc_close_button"
                    )
                    IosHeaderCircleButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = "Customize iOS UI",
                        onClick = { onOpenStudio(StudioSection.HYBRID) },
                        testTag = "ios_cc_settings_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Top 2-column grid: Connectivity Pod + Media Playback Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Connectivity 2x2 Frosted Pod
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0x2EFFFFFF))
                        .border(0.7.dp, Color(0x33FFFFFF), RoundedCornerShape(28.dp))
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IosConnectivityCircle(
                                icon = Icons.Rounded.AirplanemodeActive,
                                label = "Airplane",
                                bg = Color(0x52FFFFFF),
                                onClick = { SystemActionsHelper.openAirplaneSettings(context) },
                                testTag = "ios_cc_airplane"
                            )
                            IosConnectivityCircle(
                                icon = Icons.Rounded.Wifi,
                                label = "Wi-Fi",
                                bg = Color(0xFF0A84FF),
                                onClick = { SystemActionsHelper.openInternetPanel(context) },
                                testTag = "ios_cc_wifi"
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IosConnectivityCircle(
                                icon = Icons.Rounded.Bluetooth,
                                label = "Bluetooth",
                                bg = Color(0xFF0A84FF),
                                onClick = { SystemActionsHelper.openBluetoothSettings(context) },
                                testTag = "ios_cc_bluetooth"
                            )
                            IosConnectivityCircle(
                                icon = Icons.Rounded.CellTower,
                                label = "Mobile Data",
                                bg = Color(0xFF30D158),
                                onClick = { SystemActionsHelper.openMobileDataSettings(context) },
                                testTag = "ios_cc_data"
                            )
                        }
                    }
                }

                // Media Playback Frosted Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0x2EFFFFFF))
                        .border(0.7.dp, Color(0x33FFFFFF), RoundedCornerShape(28.dp))
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = if (isMediaActive) "Media Playing" else "No Music Playing",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onMediaPrev,
                            modifier = Modifier.testTag("ios_cc_media_prev")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FastRewind,
                                contentDescription = "Previous track",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onMediaPlayPause,
                            modifier = Modifier.testTag("ios_cc_media_play")
                        ) {
                            Icon(
                                imageVector = if (isMediaActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or pause media",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        IconButton(
                            onClick = onMediaNext,
                            modifier = Modifier.testTag("ios_cc_media_next")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = "Next track",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Middle Row: Two Vertical Pill Sliders (Brightness & Volume) + 2x2 Quick Circular Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VerticalPillSlider(
                    value = effectiveBrightness,
                    onValueChange = onBrightnessChange,
                    fillColor = Color.White,
                    icon = Icons.Rounded.WbSunny,
                    iconTint = Color(0xFFFFC107),
                    contentDescription = "Launcher brightness",
                    testTag = "ios_cc_brightness_slider",
                    modifier = Modifier
                        .weight(0.48f)
                        .height(152.dp)
                )

                VerticalPillSlider(
                    value = telemetry.mediaVolumeFraction,
                    onValueChange = onVolumeChange,
                    fillColor = Color(0xFF0A84FF),
                    icon = Icons.Rounded.VolumeUp,
                    iconTint = Color(0xFF081427),
                    contentDescription = "Media volume",
                    testTag = "ios_cc_volume_slider",
                    modifier = Modifier
                        .weight(0.48f)
                        .height(152.dp)
                )

                // Customizable 2x2 circular action tiles
                val tiles = (preferences.iosControlTiles + listOf(
                    IosControlTile.TORCH,
                    IosControlTile.CAMERA,
                    IosControlTile.ROTATION,
                    IosControlTile.SCREEN_CAST
                )).distinct().take(4)

                Column(
                    modifier = Modifier
                        .weight(1.04f)
                        .height(152.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IosQuickActionTile(
                            tile = tiles[0],
                            telemetry = telemetry,
                            onToggleFlashlight = onToggleFlashlight,
                            onCameraClick = onCameraClick,
                            onRotationClick = onRotationClick,
                            onScreenCastClick = onScreenCastClick,
                            onOpenLockStudio = onOpenLockStudio,
                            onOpenStudio = { onOpenStudio(StudioSection.HYBRID) },
                            modifier = Modifier.weight(1f)
                        )
                        IosQuickActionTile(
                            tile = tiles[1],
                            telemetry = telemetry,
                            onToggleFlashlight = onToggleFlashlight,
                            onCameraClick = onCameraClick,
                            onRotationClick = onRotationClick,
                            onScreenCastClick = onScreenCastClick,
                            onOpenLockStudio = onOpenLockStudio,
                            onOpenStudio = { onOpenStudio(StudioSection.HYBRID) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IosQuickActionTile(
                            tile = tiles[2],
                            telemetry = telemetry,
                            onToggleFlashlight = onToggleFlashlight,
                            onCameraClick = onCameraClick,
                            onRotationClick = onRotationClick,
                            onScreenCastClick = onScreenCastClick,
                            onOpenLockStudio = onOpenLockStudio,
                            onOpenStudio = { onOpenStudio(StudioSection.HYBRID) },
                            modifier = Modifier.weight(1f)
                        )
                        IosQuickActionTile(
                            tile = tiles[3],
                            telemetry = telemetry,
                            onToggleFlashlight = onToggleFlashlight,
                            onCameraClick = onCameraClick,
                            onRotationClick = onRotationClick,
                            onScreenCastClick = onScreenCastClick,
                            onOpenLockStudio = onOpenLockStudio,
                            onOpenStudio = { onOpenStudio(StudioSection.HYBRID) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Focus Mode Pill Bar (matches reference)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        if (preferences.iosFocusEnabled) Color(0xDDF4F6FB) else Color(0x2EFFFFFF)
                    )
                    .border(0.7.dp, Color(0x33FFFFFF), RoundedCornerShape(30.dp))
                    .clickable(onClick = onToggleFocus)
                    .padding(horizontal = 20.dp)
                    .testTag("ios_cc_focus_pill"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = "Focus mode",
                    tint = if (preferences.iosFocusEnabled) Color(0xFF5E5CE6) else Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = if (preferences.iosFocusEnabled) "Focus · On" else "Focus",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (preferences.iosFocusEnabled) Color(0xFF101320) else Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { SystemActionsHelper.openFocusDndSettings(context) },
                    modifier = Modifier.testTag("ios_cc_focus_settings")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open Android Do Not Disturb settings",
                        tint = if (preferences.iosFocusEnabled) Color(0xFF333B52) else Color.White.copy(alpha = 0.78f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Notifications Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = Color.White
                )

                if (notifications.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(Color(0x36FFFFFF))
                            .border(0.6.dp, Color(0x2EFFFFFF), RoundedCornerShape(17.dp))
                            .clickable(onClick = onClearAllNotifications)
                            .padding(horizontal = 14.dp)
                            .testTag("ios_notif_clear_all"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Clear All",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = Color.White
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(Color(0x26FFFFFF))
                            .clickable(onClick = onRestoreNotifications)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Refresh",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (notifications.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x29FFFFFF))
                        .border(0.6.dp, Color(0x28FFFFFF), RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsOff,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "No launcher notifications right now.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    groupedNotifications.forEach { (_, items) ->
                        items.forEach { item ->
                            IosNotificationCard(
                                notification = item,
                                nowMillis = telemetry.currentTimeMillis,
                                groupCount = items.size,
                                onToggleExpand = { onExpandNotification(item.id) },
                                onActionClick = { onNotificationAction(item) },
                                onDismiss = { onDismissNotification(item.id) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Honest Creator Program / Android notification boundary note
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x22FFFFFF))
                    .clickable { SystemActionsHelper.openNotificationSettings(context) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Shows launcher-side events only. Third-party notification interception requires NotificationListenerService, omitted to stay Google Play Creator Program compliant. Tap for Android settings.",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    ),
                    color = Color.White.copy(alpha = 0.76f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Subtle iOS home indicator handle with comfortable tap target
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .minimumInteractiveComponentSize()
                    .width(140.dp)
                    .height(48.dp)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.7f))
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun IosHeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0x30FFFFFF))
            .border(0.6.dp, Color(0x33FFFFFF), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun IosConnectivityCircle(
    icon: ImageVector,
    label: String,
    bg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(54.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .testTag(testTag),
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
private fun VerticalPillSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    fillColor: Color,
    icon: ImageVector,
    iconTint: Color,
    contentDescription: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var heightPx by remember { mutableFloatStateOf(360f) }
    val clamped = value.coerceIn(0.05f, 1f)
    val latestValue by rememberUpdatedState(clamped)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0x33FFFFFF))
            .border(0.7.dp, Color(0x2EFFFFFF), RoundedCornerShape(26.dp))
            .pointerInput(Unit) {
                var dragValue = latestValue
                detectVerticalDragGestures(
                    onDragStart = {
                        heightPx = size.height.toFloat().coerceAtLeast(1f)
                        dragValue = latestValue
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        val delta = -dragAmount / heightPx
                        dragValue = (dragValue + delta).coerceIn(0.05f, 1f)
                        latestOnValueChange(dragValue)
                    }
                )
            }
            .testTag(testTag),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Rising fill bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(clamped)
                .background(fillColor)
        )
        // Bottom glyph
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier
                .padding(bottom = 18.dp)
                .size(26.dp)
        )
    }
}

@Composable
private fun IosQuickActionTile(
    tile: IosControlTile,
    telemetry: DeviceTelemetry,
    onToggleFlashlight: () -> Unit,
    onCameraClick: () -> Unit,
    onRotationClick: () -> Unit,
    onScreenCastClick: () -> Unit,
    onOpenLockStudio: () -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isActive = when (tile) {
        IosControlTile.TORCH -> telemetry.flashlightEnabled
        IosControlTile.BATTERY -> telemetry.isCharging
        else -> false
    }
    val icon: ImageVector = when (tile) {
        IosControlTile.TORCH -> if (telemetry.flashlightEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff
        IosControlTile.CAMERA -> Icons.Rounded.CameraAlt
        IosControlTile.ROTATION -> Icons.Rounded.ScreenLockRotation
        IosControlTile.SCREEN_CAST -> Icons.Rounded.Cast
        IosControlTile.BATTERY -> if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Outlined.BatteryStd
        IosControlTile.DISPLAY -> Icons.Outlined.Brightness6
        IosControlTile.SETTINGS -> Icons.Outlined.Settings
        IosControlTile.LOCK_STUDIO -> Icons.Outlined.LockClock
    }
    val onClick: () -> Unit = when (tile) {
        IosControlTile.TORCH -> onToggleFlashlight
        IosControlTile.CAMERA -> onCameraClick
        IosControlTile.ROTATION -> onRotationClick
        IosControlTile.SCREEN_CAST -> onScreenCastClick
        IosControlTile.BATTERY -> { { SystemActionsHelper.openBatterySettings(context) } }
        IosControlTile.DISPLAY -> { { SystemActionsHelper.openDisplaySettings(context) } }
        IosControlTile.SETTINGS -> onOpenStudio
        IosControlTile.LOCK_STUDIO -> onOpenLockStudio
    }

    Box(
        modifier = modifier
            .height(68.dp)
            .clip(CircleShape)
            .background(if (isActive) Color.White else Color(0x2EFFFFFF))
            .border(0.7.dp, Color(0x33FFFFFF), CircleShape)
            .clickable(onClick = onClick)
            .testTag("ios_cc_tile_${tile.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tile.title,
            tint = if (isActive) Color(0xFF0A0E17) else Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
fun IosNotificationCard(
    notification: LauncherNotification,
    nowMillis: Long,
    groupCount: Int = 1,
    onToggleExpand: () -> Unit,
    onActionClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ageStr = remember(notification.timestampMillis, nowMillis / 30_000L) {
        val diffMin = ((nowMillis - notification.timestampMillis) / 60_000L).coerceAtLeast(1L)
        if (diffMin < 60L) "${diffMin}m ago" else "${diffMin / 60L}h ago"
    }
    val previewLogo = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_maths_launcher_fg)
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring())
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xB8E5D4F7))
            .border(0.6.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
            .clickable(onClick = onToggleExpand)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("ios_notif_card_${notification.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App emblem
            if (notification.groupKey == "maths") {
                AsyncImage(
                    model = R.drawable.ic_maths_launcher_fg,
                    contentDescription = notification.appLabel,
                    placeholder = previewLogo,
                    error = previewLogo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                val (bg, icon) = when (notification.groupKey) {
                    "weather" -> Color(0xFF0A84FF) to Icons.Rounded.WbSunny
                    "focus" -> Color(0xFF5E5CE6) to Icons.Rounded.NightsStay
                    else -> Color(0xFF283149) to Icons.Outlined.Settings
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = notification.appLabel,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (groupCount > 1) "${notification.appLabel} ($groupCount)" else notification.appLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = Color(0xFF12121A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = ageStr,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = Color(0xFF3E3852)
                    )
                }
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = Color(0xFF221F30),
                    maxLines = if (notification.isExpanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        AnimatedVisibility(visible = notification.isExpanded) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Text(
                    text = notification.body,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = Color(0xFF2D283E)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x2812121A))
                            .clickable(onClick = onActionClick)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = Color(0xFF12121A)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x1812121A))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss notification",
                            tint = Color(0xFF221F30),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
