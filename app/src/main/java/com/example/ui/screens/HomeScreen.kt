package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppFolder
import com.example.data.AppRepository
import com.example.data.BundledWallpapers
import com.example.data.HomeWidgetType
import com.example.data.InstalledApp
import com.example.data.InterfaceStyle
import com.example.data.StudioSection
import com.example.ui.components.AppIconTile
import com.example.ui.components.FolderIconTile
import com.example.ui.components.HomeWidgetCard
import com.example.ui.components.IosHomeWidgetShowcase
import com.example.ui.components.MathClockCard
import com.example.ui.state.LauncherUiState
import com.example.ui.theme.GlassDarkBorder
import com.example.ui.theme.GlassDarkFill
import com.example.ui.theme.GlassLightBorder
import com.example.ui.theme.GlassLightFill
import com.example.ui.theme.JetBrainsMono

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    appRepository: AppRepository,
    onOpenDrawer: () -> Unit,
    onOpenShade: () -> Unit,
    onOpenStudio: (StudioSection) -> Unit,
    onOpenLockStudio: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp, Int) -> Unit,
    onOpenFolder: (String) -> Unit,
    onMathInputChange: (String) -> Unit,
    onRefreshWeather: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val isIos = prefs.interfaceStyle == InterfaceStyle.IOS
    val pageCount = prefs.pageCount.coerceIn(1, 4)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val wallpaper = BundledWallpapers.byId(prefs.wallpaperId)
    val isLightWallpaper = wallpaper.isLight && prefs.customWallpaperUri.isNullOrBlank()
    val foreground = if (isLightWallpaper) Color(0xFF121722) else Color(0xFFF3F6FB)
    val subtleFg = foreground.copy(alpha = 0.72f)
    val appsByKey = uiState.appsByKey

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { verticalDragAccum = 0f },
                    onVerticalDrag = { _, dragAmount -> verticalDragAccum += dragAmount },
                    onDragEnd = {
                        if (verticalDragAccum < -85f) {
                            onOpenDrawer()
                        } else if (verticalDragAccum > 85f) {
                            onOpenShade()
                        }
                        verticalDragAccum = 0f
                    }
                )
            }
            .testTag("home_screen")
    ) {
        // Minimal top launcher utility bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .then(
                        if (isIos) {
                            Modifier
                                .background(
                                    if (isLightWallpaper) Color(0x38FFFFFF) else Color(0x2BFFFFFF)
                                )
                                .border(0.6.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable(onClick = onOpenShade)
                    .padding(horizontal = 12.dp)
                    .testTag("home_top_panel_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isIos) Color(0xFF30D158) else MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${prefs.interfaceStyle.title.uppercase()}  ·  ${uiState.telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.sp
                    ),
                    color = if (isIos) foreground.copy(alpha = 0.9f) else subtleFg
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onOpenStudio(StudioSection.APPEARANCE) },
                    modifier = Modifier.testTag("home_open_studio_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = stringResource(R.string.cd_open_studio),
                        tint = foreground.copy(alpha = 0.88f),
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("home_open_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Apps,
                        contentDescription = stringResource(R.string.cd_open_drawer),
                        tint = foreground.copy(alpha = 0.88f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Main paged workspace
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 18.dp),
            pageSpacing = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            val pageWidgets = prefs.widgets.filter { it.page == page }
            val pageApps = prefs.homeAppKeys[page].orEmpty().mapNotNull { appsByKey[it] }
            val pageFolders = prefs.folders.filter { it.page == page }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                if (page == 0) {
                    MathClockCard()
                }

                if (isIos && page == 0) {
                    IosHomeWidgetShowcase(
                        currentTimeMillis = uiState.telemetry.currentTimeMillis,
                        weather = uiState.weather,
                        onRefreshWeather = onRefreshWeather,
                        onOpenStudio = { onOpenStudio(StudioSection.APPEARANCE) },
                        onOpenLockStudio = onOpenLockStudio
                    )
                }

                val displayWidgets = if (isIos && page == 0) {
                    pageWidgets.filter {
                        it.type != HomeWidgetType.CLOCK_DATE && it.type != HomeWidgetType.QUICK_SEARCH
                    }
                } else {
                    pageWidgets
                }

                displayWidgets.forEach { widget ->
                    HomeWidgetCard(
                        type = widget.type,
                        isLightWallpaper = isLightWallpaper,
                        telemetry = uiState.telemetry,
                        mathInput = uiState.mathWidgetInput,
                        mathResult = uiState.mathWidgetResult,
                        onMathInputChange = onMathInputChange,
                        onSearchTap = onOpenDrawer,
                        onOpenLockStudio = onOpenLockStudio
                    )
                }

                // Combined app & folder grid obeying user's gridColumns customization
                val totalEntries: List<HomeGridEntry> = buildList {
                    pageApps.forEach { add(HomeGridEntry.AppEntry(it)) }
                    pageFolders.forEach { add(HomeGridEntry.FolderEntry(it)) }
                }

                if (totalEntries.isEmpty() && displayWidgets.isEmpty() && !(isIos && page == 0)) {
                    EmptyPageHint(
                        foreground = foreground,
                        onAddApps = onOpenDrawer,
                        onCustomize = { onOpenStudio(StudioSection.LAYOUT) }
                    )
                } else if (totalEntries.isNotEmpty()) {
                    val cols = prefs.gridColumns.coerceIn(3, 5)
                    val rows = totalEntries.chunked(cols)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { entry ->
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        when (entry) {
                                            is HomeGridEntry.AppEntry -> AppIconTile(
                                                app = entry.app,
                                                appRepository = appRepository,
                                                iconShape = prefs.iconShape,
                                                iconSizeDp = prefs.iconSizeDp,
                                                monochrome = prefs.monochromeIcons,
                                                showLabel = prefs.showAppLabels,
                                                labelColor = foreground,
                                                onClick = { onLaunchApp(entry.app) },
                                                onLongClick = { onLongPressApp(entry.app, page) },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            is HomeGridEntry.FolderEntry -> FolderIconTile(
                                                folder = entry.folder,
                                                appsByKey = appsByKey,
                                                appRepository = appRepository,
                                                iconShape = prefs.iconShape,
                                                iconSizeDp = prefs.iconSizeDp,
                                                monochrome = prefs.monochromeIcons,
                                                showLabel = prefs.showAppLabels,
                                                isLightWallpaper = isLightWallpaper,
                                                labelColor = foreground,
                                                onClick = { onOpenFolder(entry.folder.id) },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                                repeat(cols - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Page dots & discreet swipe-up drawer cue
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable(onClick = onOpenDrawer)
                .testTag("home_drawer_hint"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pageCount > 1) {
                repeat(pageCount) { index ->
                    val active = pagerState.currentPage == index
                    val dotColor by animateColorAsState(
                        targetValue = if (active) foreground else foreground.copy(alpha = 0.28f),
                        animationSpec = tween(200),
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .width(if (active) 18.dp else 6.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.cd_open_drawer),
                    tint = subtleFg,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Customizable frosted-glass bottom dock
        if (prefs.dockVisible) {
            val dockApps = prefs.dockKeys.mapNotNull { appsByKey[it] }.take(5)
            val dockFill = when {
                isIos && isLightWallpaper -> Color(0x52FFFFFF)
                isIos -> Color(0x3DFFFFFF)
                isLightWallpaper -> GlassLightFill
                else -> GlassDarkFill
            }
            val dockBorder = when {
                isIos -> Color(0x40FFFFFF)
                isLightWallpaper -> GlassLightBorder
                else -> GlassDarkBorder
            }
            val dockCorner = if (isIos) 32.dp else 30.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .clip(RoundedCornerShape(dockCorner))
                        .background(dockFill)
                        .border(0.8.dp, dockBorder, RoundedCornerShape(dockCorner))
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("home_bottom_dock"),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dockApps.isEmpty()) {
                        Text(
                            text = "Long-press any app to pin it here",
                            style = MaterialTheme.typography.labelMedium,
                            color = subtleFg,
                            modifier = Modifier
                                .clickable(onClick = onOpenDrawer)
                                .padding(vertical = 12.dp)
                        )
                    } else {
                        dockApps.forEach { app ->
                            AppIconTile(
                                app = app,
                                appRepository = appRepository,
                                iconShape = prefs.iconShape,
                                iconSizeDp = (prefs.iconSizeDp - 2).coerceIn(44, 58),
                                monochrome = prefs.monochromeIcons,
                                showLabel = false,
                                labelColor = foreground,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onLongPressApp(app, pagerState.currentPage) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private sealed interface HomeGridEntry {
    data class AppEntry(val app: InstalledApp) : HomeGridEntry
    data class FolderEntry(val folder: AppFolder) : HomeGridEntry
}

@Composable
private fun EmptyPageHint(
    foreground: Color,
    onAddApps: () -> Unit,
    onCustomize: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.Widgets,
            contentDescription = null,
            tint = foreground.copy(alpha = 0.5f),
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Clean Canvas",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = foreground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Add apps from the Library or enable widgets in Maths Studio.",
            style = MaterialTheme.typography.bodyMedium,
            color = foreground.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onAddApps)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("App Library", style = MaterialTheme.typography.labelLarge, color = Color(0xFF0A0D12))
            }
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, foreground.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    .clickable(onClick = onCustomize)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Customize", style = MaterialTheme.typography.labelLarge, color = foreground)
            }
        }
    }
}
