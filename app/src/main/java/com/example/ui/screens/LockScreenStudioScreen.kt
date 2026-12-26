package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.BundledWallpapers
import com.example.data.ClockFontChoice
import com.example.data.ClockPosition
import com.example.data.ClockStyle
import com.example.data.InterfaceStyle
import com.example.ui.components.IosNotificationCard
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.components.WallpaperThumbnail
import com.example.ui.state.LauncherUiState
import com.example.ui.state.LauncherViewModel
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.SpaceGrotesk
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LockColorSwatches = listOf(
    0xFFF4F6FB,
    0xFF9AC4FF,
    0xFF8BE6D8,
    0xFFE8C6A3,
    0xFF94E0B5,
    0xFF1A202C
)

private val AodColorSwatches = listOf(
    0xFF9BB4D8,
    0xFFCFD8E6,
    0xFF7FD1C8,
    0xFFCBA782,
    0xFF82CFA4
)

@Composable
fun LockScreenStudioScreen(
    uiState: LauncherUiState,
    initialAodMode: Boolean,
    viewModel: LauncherViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var aodTab by remember(initialAodMode) { mutableStateOf(initialAodMode) }
    var fullScreenPreview by remember { mutableStateOf(false) }
    val prefs = uiState.preferences

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("lock_screen_studio")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("lock_studio_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_navigate_back),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (aodTab) stringResource(R.string.aod_workspace_title)
                    else stringResource(R.string.lock_studio_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = SpaceGrotesk),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "PREVIEW & WALLPAPER WORKSPACE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { fullScreenPreview = true },
                modifier = Modifier.testTag("lock_fullscreen_preview_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Fullscreen,
                    contentDescription = "Full-screen preview",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Workspace switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp)
        ) {
            ModeSegment(
                title = "Lock Screen",
                selected = !aodTab,
                onClick = { aodTab = false },
                modifier = Modifier.weight(1f)
            )
            ModeSegment(
                title = "AOD Workspace",
                selected = aodTab,
                onClick = { aodTab = true },
                modifier = Modifier.weight(1f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Interactive Preview Frame
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(210.dp)
                    .aspectRatio(9f / 18.5f)
                    .clip(RoundedCornerShape(30.dp))
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(30.dp)
                    )
                    .clickable { fullScreenPreview = true }
                    .testTag("lock_preview_card")
            ) {
                LockOrAodCanvas(
                    isAod = aodTab,
                    uiState = uiState,
                    compact = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { fullScreenPreview = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Outlined.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Preview")
                }

                if (!aodTab) {
                    Button(
                        onClick = { viewModel.applyCurrentWallpaperToSystem(lockScreenOnly = true) },
                        enabled = !uiState.isApplyingWallpaper,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apply_lock_wallpaper_button")
                    ) {
                        if (uiState.isApplyingWallpaper) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Outlined.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Set Wallpaper")
                        }
                    }
                }
            }

            if (!aodTab) {
                StudioCard(title = "Clock Style & Font") {
                    OptionChipRow(
                        items = ClockStyle.entries,
                        selected = prefs.lockClockStyle,
                        label = { it.title },
                        onSelect = viewModel::setLockClockStyle
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OptionChipRow(
                        items = ClockFontChoice.entries,
                        selected = prefs.lockClockFont,
                        label = { it.title },
                        onSelect = viewModel::setLockClockFont
                    )
                }

                StudioCard(title = "Position & Color") {
                    OptionChipRow(
                        items = ClockPosition.entries,
                        selected = prefs.lockClockPosition,
                        label = { it.title },
                        onSelect = viewModel::setLockClockPosition
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow(
                        colors = LockColorSwatches,
                        selected = prefs.lockClockColorHex,
                        onSelect = viewModel::setLockClockColor
                    )
                }

                StudioCard(title = "Lock Screen Wallpaper") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BundledWallpapers.all.forEach { option ->
                            val selected = prefs.lockWallpaperId == option.id
                            Box(
                                modifier = Modifier
                                    .width(72.dp)
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (selected) 2.dp else 0.6.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.setLockWallpaper(option.id) }
                            ) {
                                WallpaperThumbnail(option = option, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }

                StudioCard(title = "Widgets") {
                    ToggleRow("Show Date", prefs.lockShowDate, viewModel::setLockShowDate)
                    ToggleRow("Battery Slot", prefs.lockShowBatteryWidget, viewModel::setLockShowBatteryWidget)
                    ToggleRow("Math Formula Note", prefs.lockShowFormulaWidget, viewModel::setLockShowFormulaWidget)
                    if (prefs.interfaceStyle == InterfaceStyle.IOS) {
                        ToggleRow(
                            "Notification Previews",
                            prefs.lockShowNotifications,
                            viewModel::setLockShowNotifications
                        )
                    }
                }
            } else {
                StudioCard(title = "AOD Clock Style") {
                    OptionChipRow(
                        items = ClockStyle.entries,
                        selected = prefs.aodClockStyle,
                        label = { it.title },
                        onSelect = viewModel::setAodClockStyle
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OptionChipRow(
                        items = ClockPosition.entries,
                        selected = prefs.aodClockPosition,
                        label = { it.title },
                        onSelect = viewModel::setAodClockPosition
                    )
                }

                StudioCard(title = "Low-Power Tint") {
                    ColorSwatchRow(
                        colors = AodColorSwatches,
                        selected = prefs.aodClockColorHex,
                        onSelect = viewModel::setAodClockColor
                    )
                }

                StudioCard(title = "AOD Elements") {
                    ToggleRow("Show Date", prefs.aodShowDate, viewModel::setAodShowDate)
                    ToggleRow("Show Battery %", prefs.aodShowBattery, viewModel::setAodShowBattery)
                }
            }

            // Honest Android OS limitation notice
            StudioCard(title = "OS Capabilities") {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.os_limit_lock_screen),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (fullScreenPreview) {
        Dialog(
            onDismissRequest = { fullScreenPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { fullScreenPreview = false }
            ) {
                LockOrAodCanvas(
                    isAod = aodTab,
                    uiState = uiState,
                    compact = false
                )
                IconButton(
                    onClick = { fullScreenPreview = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Exit preview",
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LockOrAodCanvas(
    isAod: Boolean,
    uiState: LauncherUiState,
    compact: Boolean
) {
    val prefs = uiState.preferences
    val dateObj = remember(uiState.telemetry.currentTimeMillis) { Date(uiState.telemetry.currentTimeMillis) }
    val timeText = remember(uiState.telemetry.currentTimeMillis / 30_000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(dateObj)
    }
    val hourText = remember(uiState.telemetry.currentTimeMillis / 60_000L) {
        SimpleDateFormat("HH", Locale.getDefault()).format(dateObj)
    }
    val minuteText = remember(uiState.telemetry.currentTimeMillis / 60_000L) {
        SimpleDateFormat("mm", Locale.getDefault()).format(dateObj)
    }
    val dateText = remember(uiState.telemetry.currentTimeMillis / 60_000L) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(dateObj)
    }

    val style = if (isAod) prefs.aodClockStyle else prefs.lockClockStyle
    val position = if (isAod) prefs.aodClockPosition else prefs.lockClockPosition
    val color = Color(if (isAod) prefs.aodClockColorHex else prefs.lockClockColorHex)
    val fontFamily: FontFamily = when (if (isAod) ClockFontChoice.JETBRAINS_MONO else prefs.lockClockFont) {
        ClockFontChoice.SPACE_GROTESK -> SpaceGrotesk
        ClockFontChoice.PLUS_JAKARTA -> PlusJakartaSans
        ClockFontChoice.JETBRAINS_MONO -> JetBrainsMono
    }
    val showDate = if (isAod) prefs.aodShowDate else prefs.lockShowDate
    val showBattery = if (isAod) prefs.aodShowBattery else prefs.lockShowBatteryWidget

    val arrangement = when (position) {
        ClockPosition.TOP -> Arrangement.Top
        ClockPosition.CENTER -> Arrangement.Center
        ClockPosition.BOTTOM -> Arrangement.Bottom
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isAod) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black))
        } else {
            WallpaperBackdrop(
                wallpaperId = prefs.lockWallpaperId,
                customUri = null,
                dimAmount = 0.22f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (compact) 16.dp else 32.dp,
                    vertical = if (compact) 36.dp else 96.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = arrangement
        ) {
            if (showDate) {
                Text(
                    text = dateText.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontSize = if (compact) 8.sp else 12.sp,
                        letterSpacing = 1.6.sp
                    ),
                    color = color.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(if (compact) 6.dp else 10.dp))
            }

            when (style) {
                ClockStyle.STACKED -> {
                    Text(
                        text = hourText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = fontFamily,
                            fontSize = if (compact) 48.sp else 92.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = if (compact) 46.sp else 88.sp
                        ),
                        color = color
                    )
                    Text(
                        text = minuteText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = fontFamily,
                            fontSize = if (compact) 48.sp else 92.sp,
                            fontWeight = FontWeight.Light,
                            lineHeight = if (compact) 46.sp else 88.sp
                        ),
                        color = color.copy(alpha = 0.8f)
                    )
                }
                ClockStyle.EDITORIAL -> {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = fontFamily,
                            fontSize = if (compact) 44.sp else 82.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-3).sp
                        ),
                        color = color
                    )
                }
                ClockStyle.MINIMAL_MONO -> {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMono,
                            fontSize = if (compact) 36.sp else 64.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 4.sp
                        ),
                        color = color
                    )
                }
                ClockStyle.MODERN -> {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = fontFamily,
                            fontSize = if (compact) 42.sp else 76.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-1.5).sp
                        ),
                        color = color
                    )
                }
            }

            if (showBattery || (!isAod && prefs.lockShowFormulaWidget)) {
                Spacer(modifier = Modifier.height(if (compact) 12.dp else 20.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showBattery) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isAod) Color.White.copy(alpha = 0.06f)
                                    else Color.Black.copy(alpha = 0.28f)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BatteryStd,
                                contentDescription = null,
                                tint = color.copy(alpha = 0.85f),
                                modifier = Modifier.size(if (compact) 11.dp else 15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${uiState.telemetry.batteryPercent}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontSize = if (compact) 8.sp else 11.sp
                                ),
                                color = color
                            )
                        }
                    }

                    if (!isAod && prefs.lockShowFormulaWidget) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "φ = 1.618",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontSize = if (compact) 8.sp else 11.sp
                                ),
                                color = color.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // iOS Lock Screen notification previews (launcher-side events only)
        if (!isAod && prefs.lockShowNotifications && prefs.interfaceStyle == InterfaceStyle.IOS &&
            uiState.notifications.isNotEmpty()
        ) {
            val previewItems = uiState.notifications.take(if (compact) 2 else 3)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (compact) 10.dp else 20.dp,
                        vertical = if (compact) 14.dp else 36.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
            ) {
                previewItems.forEach { item ->
                    if (compact) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xB8E5D4F7))
                                .border(0.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.appLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp
                                    ),
                                    color = Color(0xFF14111E),
                                    maxLines = 1
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                                    color = Color(0xFF2B243B),
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        IosNotificationCard(
                            notification = item,
                            nowMillis = uiState.telemetry.currentTimeMillis,
                            onToggleExpand = {},
                            onActionClick = {},
                            onDismiss = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSegment(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ColorSwatchRow(
    colors: List<Long>,
    selected: Long,
    onSelect: (Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        colors.forEach { hex ->
            val isSelected = hex == selected
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Selected",
                        tint = if (hex == 0xFF1A202C) Color.White else Color(0xFF0A0D12),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
