package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AccentPreset
import com.example.data.BundledWallpapers
import com.example.data.HomeWidgetType
import com.example.data.IconShape
import com.example.data.InterfaceStyle
import com.example.data.IosControlTile
import com.example.data.PanelVisualStyle
import com.example.data.StudioSection
import com.example.data.SystemActionsHelper
import com.example.data.ThemeMode
import com.example.ui.components.WallpaperThumbnail
import com.example.ui.components.toComposeShape
import com.example.ui.state.LauncherUiState
import com.example.ui.state.LauncherViewModel
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusPositive

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizationStudioScreen(
    uiState: LauncherUiState,
    initialSection: StudioSection,
    viewModel: LauncherViewModel,
    onBack: () -> Unit,
    onOpenLockStudio: () -> Unit,
    onPreviewShade: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedSection by remember(initialSection) { mutableStateOf(initialSection) }
    val prefs = uiState.preferences
    val context = LocalContext.current

    // Zero-permission Android Photo Picker for custom user wallpaper selection
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setCustomWallpaperUri(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("customization_studio_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("studio_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_navigate_back),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            val previewLogo = if (LocalInspectionMode.current) {
                painterResource(R.drawable.ic_maths_launcher_fg)
            } else {
                null
            }
            AsyncImage(
                model = R.drawable.ic_maths_launcher_fg,
                contentDescription = stringResource(R.string.app_name),
                placeholder = previewLogo,
                error = previewLogo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .border(
                        width = 0.6.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(11.dp)
                    )
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.studio_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = SpaceGrotesk),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "CENTRALIZED CUSTOMIZATION HUB",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Section tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioSection.entries.forEach { section ->
                val active = section == selectedSection
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedSection = section }
                        .padding(horizontal = 18.dp)
                        .testTag("studio_tab_${section.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Scrollable studio content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedSection) {
                StudioSection.WALLPAPER -> {
                    StudioCard(title = "Curated Collection") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BundledWallpapers.all.forEach { option ->
                                val selected = prefs.customWallpaperUri.isNullOrBlank() &&
                                    prefs.wallpaperId == option.id
                                Column(
                                    modifier = Modifier
                                        .width(116.dp)
                                        .clickable { viewModel.selectWallpaper(option) }
                                        .testTag("wallpaper_option_${option.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(9f / 16f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(
                                                width = if (selected) 2.5.dp else 0.8.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                    ) {
                                        WallpaperThumbnail(
                                            option = option,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(8.dp)
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = option.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pick_custom_wallpaper_button")
                            ) {
                                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Choose Photo")
                            }

                            Button(
                                onClick = { viewModel.applyCurrentWallpaperToSystem(lockScreenOnly = false) },
                                enabled = !uiState.isApplyingWallpaper,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("apply_system_wallpaper_button")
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
                                    Text("Set System")
                                }
                            }
                        }
                    }

                    StudioCard(title = "Readability Scrim") {
                        LabeledSlider(
                            label = "Wallpaper Dim",
                            valueText = "${(prefs.wallpaperDim * 100).toInt()}%",
                            value = prefs.wallpaperDim,
                            valueRange = 0f..0.55f,
                            onValueChange = viewModel::setWallpaperDim
                        )
                    }
                }

                StudioSection.APPEARANCE -> {
                    StudioCard(title = "Theme & Accent") {
                        OptionChipRow(
                            items = ThemeMode.entries,
                            selected = prefs.themeMode,
                            label = { it.title },
                            onSelect = viewModel::setThemeMode
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SwitchRow(
                            title = "Material You Dynamic Color",
                            subtitle = "Adapt surfaces to Android 12+ wallpaper colors",
                            checked = prefs.dynamicColor,
                            onCheckedChange = viewModel::setDynamicColor
                        )
                        if (!prefs.dynamicColor) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Accent Palette",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AccentPreset.entries.forEach { preset ->
                                    val active = preset == prefs.accentPreset
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clickable { viewModel.setAccentPreset(preset) }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.primaryHex))
                                                .border(
                                                    width = if (active) 2.5.dp else 0.dp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (active) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color(0xFF0A0D12),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = preset.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    StudioCard(title = "Icon System") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconShape.entries.forEach { shape ->
                                val selected = shape == prefs.iconShape
                                val composeShape = shape.toComposeShape(44.dp)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { viewModel.setIconShape(shape) }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                        .testTag("icon_shape_${shape.name.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(composeShape)
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant,
                                                composeShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = shape.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        LabeledSlider(
                            label = "Icon Size",
                            valueText = "${prefs.iconSizeDp} dp",
                            value = prefs.iconSizeDp.toFloat(),
                            valueRange = 44f..68f,
                            onValueChange = { viewModel.setIconSizeDp(it.toInt()) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SwitchRow(
                            title = "Monochrome Icons",
                            subtitle = "Apply minimalist grayscale finish to app icons",
                            checked = prefs.monochromeIcons,
                            onCheckedChange = viewModel::setMonochromeIcons
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        SwitchRow(
                            title = "Show App Labels",
                            subtitle = "Display app titles below icons on Home",
                            checked = prefs.showAppLabels,
                            onCheckedChange = viewModel::setShowAppLabels
                        )
                    }
                }

                StudioSection.LAYOUT -> {
                    // Default home launcher real status & picker
                    StudioCard(title = stringResource(R.string.default_launcher_title)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Home,
                                    contentDescription = null,
                                    tint = if (uiState.telemetry.isDefaultLauncher) StatusPositive
                                    else MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (uiState.telemetry.isDefaultLauncher) {
                                            stringResource(R.string.default_launcher_active)
                                        } else {
                                            "Not set as default HOME app"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Opens when you press the Home gesture",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { SystemActionsHelper.openDefaultHomePicker(context) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("set_default_launcher_button")
                            ) {
                                Text(stringResource(R.string.set_default_launcher))
                            }
                        }
                    }

                    StudioCard(title = "Home Screen Grid & Dock") {
                        Text(
                            text = "Grid Columns",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OptionChipRow(
                            items = listOf(3, 4, 5),
                            selected = prefs.gridColumns,
                            label = { "$it Columns" },
                            onSelect = viewModel::setGridColumns
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Home Pages",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OptionChipRow(
                            items = listOf(1, 2, 3, 4),
                            selected = prefs.pageCount,
                            label = { "$it" },
                            onSelect = viewModel::setPageCount
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SwitchRow(
                            title = "Floating Bottom Dock",
                            subtitle = "Show frosted dock bar with pinned apps",
                            checked = prefs.dockVisible,
                            onCheckedChange = viewModel::setDockVisible
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Text(
                            text = "Transition Speed",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OptionChipRow(
                            items = listOf(0.6f, 1.0f, 1.4f),
                            selected = when {
                                prefs.animationSpeed < 0.8f -> 0.6f
                                prefs.animationSpeed > 1.2f -> 1.4f
                                else -> 1.0f
                            },
                            label = {
                                when {
                                    it < 0.8f -> "Snappy"
                                    it > 1.2f -> "Relaxed"
                                    else -> "Smooth"
                                }
                            },
                            onSelect = viewModel::setAnimationSpeed
                        )
                    }

                    StudioCard(title = "Home Widgets") {
                        HomeWidgetType.entries.forEachIndexed { idx, type ->
                            val enabled = prefs.widgets.any { it.type == type }
                            SwitchRow(
                                title = type.displayName,
                                subtitle = type.subtitle,
                                checked = enabled,
                                onCheckedChange = {
                                    viewModel.toggleWidget(
                                        type,
                                        page = if (type == HomeWidgetType.MATH_CALC || type == HomeWidgetType.BATTERY_STATUS) 1 else 0
                                    )
                                }
                            )
                            if (idx < HomeWidgetType.entries.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Link into dedicated Lock Screen Studio
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenLockStudio)
                            .testTag("open_lock_studio_card"),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(22.dp),
                        tonalElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LockClock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lock Screen Studio & AOD",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Clock styles, typography, wallpaper & AOD previews",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                StudioSection.HYBRID -> {
                    StudioCard(title = "Interface Architecture") {
                        InterfaceStyle.entries.forEach { style ->
                            val selected = prefs.interfaceStyle == style
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        width = if (selected) 1.2.dp else 0.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.setInterfaceStyle(style) }
                                    .padding(14.dp)
                                    .testTag("interface_style_${style.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${style.title} Style",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = style.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (prefs.interfaceStyle == InterfaceStyle.HYBRID) {
                        StudioCard(title = "Mix Hybrid Elements") {
                            Text(
                                text = "Control Center Layout",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OptionChipRow(
                                items = PanelVisualStyle.entries,
                                selected = prefs.controlCenterStyle,
                                label = { it.title },
                                onSelect = viewModel::setControlCenterStyle
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Status Card Presentation",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OptionChipRow(
                                items = PanelVisualStyle.entries,
                                selected = prefs.notificationStyle,
                                label = { it.title },
                                onSelect = viewModel::setNotificationStyle
                            )
                        }
                    }

                    if (prefs.interfaceStyle == InterfaceStyle.IOS) {
                        var cityInput by remember(prefs.iosWeatherCity) {
                            mutableStateOf(prefs.iosWeatherCity)
                        }
                        val quickCities = remember {
                            listOf("Abuja", "London", "New York", "Lagos", "Tokyo")
                        }

                        StudioCard(title = "iOS Identity Options") {
                            OutlinedButton(
                                onClick = {
                                    viewModel.selectWallpaper(BundledWallpapers.byId("ios_wave"))
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ios_apply_liquid_glass_wallpaper")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Wallpaper,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Use Liquid Glass Wallpaper")
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Weather Widget City",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OptionChipRow(
                                items = quickCities,
                                selected = prefs.iosWeatherCity,
                                label = { it },
                                onSelect = { city ->
                                    cityInput = city
                                    viewModel.setIosWeatherCity(city)
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = cityInput,
                                    onValueChange = { cityInput = it },
                                    singleLine = true,
                                    label = { Text("Custom city") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ios_weather_city_input")
                                )
                                Button(
                                    onClick = { viewModel.setIosWeatherCity(cityInput) },
                                    enabled = cityInput.isNotBlank(),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("ios_weather_city_update")
                                ) {
                                    Text("Update")
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Control Center Quick Tiles",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${prefs.iosControlTiles.size}/4",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IosControlTile.entries.forEach { tile ->
                                    val active = tile in prefs.iosControlTiles
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (active) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                            )
                                            .border(
                                                width = if (active) 1.dp else 0.dp,
                                                color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable { viewModel.toggleIosControlTile(tile) }
                                            .padding(horizontal = 14.dp)
                                            .testTag("ios_tile_chip_${tile.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tile.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onPreviewShade,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("preview_hybrid_panel_button")
                    ) {
                        Text("Open Quick Panel Preview")
                    }

                    StudioCard(title = "Platform Transparency") {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.os_limit_control_center),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
internal fun StudioCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    letterSpacing = 1.2.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
internal fun <T> OptionChipRow(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val isSelected = item == selected
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    )
                    .border(
                        width = if (isSelected) 1.dp else 0.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onSelect(item) }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(item),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(
                valueText,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            valueRange = valueRange,
            onValueChange = onValueChange
        )
    }
}
