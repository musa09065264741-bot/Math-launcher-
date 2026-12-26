package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCategory
import com.example.data.AppRepository
import com.example.data.InstalledApp
import com.example.data.LauncherPreferences
import com.example.data.SystemActionsHelper
import com.example.ui.components.AppIconTile
import com.example.ui.theme.JetBrainsMono

internal enum class IosLibraryTab(val title: String) {
    CATEGORIES("Categories"),
    RECENT("Recent"),
    ALPHABETICAL("A–Z")
}

@Composable
internal fun IosAppLibraryContent(
    apps: List<InstalledApp>,
    searchQuery: String,
    selectedTab: IosLibraryTab,
    onSelectTab: (IosLibraryTab) -> Unit,
    expandedCategory: AppCategory?,
    onExpandCategory: (AppCategory?) -> Unit,
    preferences: LauncherPreferences,
    appRepository: AppRepository,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val cols = preferences.gridColumns.coerceIn(3, 5)
    val isSearching = searchQuery.isNotBlank()

    Column(modifier = modifier.fillMaxSize()) {
        if (!isSearching) {
            // Frosted iOS segmented tab bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x24FFFFFF))
                    .border(0.6.dp, Color(0x26FFFFFF), RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IosLibraryTab.entries.forEach { tab ->
                    val active = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) Color(0x45FFFFFF) else Color.Transparent)
                            .clickable {
                                onExpandCategory(null)
                                onSelectTab(tab)
                            }
                            .testTag("ios_library_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else Color.White.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        when {
            isSearching -> {
                val sorted = remember(apps) { apps.sortedBy { it.label.lowercase() } }
                AlphabeticalAppGrid(
                    apps = sorted,
                    cols = cols,
                    preferences = preferences,
                    appRepository = appRepository,
                    onLaunchApp = onLaunchApp,
                    onLongPressApp = onLongPressApp
                )
            }

            selectedTab == IosLibraryTab.CATEGORIES && expandedCategory != null -> {
                val categoryApps = remember(apps, expandedCategory) {
                    apps.filter { SystemActionsHelper.categorizeApp(it) == expandedCategory }
                        .sortedBy { it.label.lowercase() }
                }
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x2BFFFFFF))
                        .border(0.6.dp, Color(0x30FFFFFF), RoundedCornerShape(24.dp))
                        .clickable { onExpandCategory(null) }
                        .padding(horizontal = 14.dp)
                        .testTag("ios_library_back_categories"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to categories",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = expandedCategory.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${categoryApps.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = Color.White.copy(alpha = 0.68f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(categoryApps, key = { it.componentKey }) { app ->
                        AppIconTile(
                            app = app,
                            appRepository = appRepository,
                            iconShape = preferences.iconShape,
                            iconSizeDp = preferences.iconSizeDp.coerceAtMost(58),
                            monochrome = preferences.monochromeIcons,
                            showLabel = true,
                            labelColor = Color(0xFFF3F6FB),
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            selectedTab == IosLibraryTab.CATEGORIES -> {
                val grouped = remember(apps) {
                    val map = apps.groupBy { SystemActionsHelper.categorizeApp(it) }
                    AppCategory.entries.mapNotNull { category ->
                        val items = map[category]?.sortedBy { it.label.lowercase() }.orEmpty()
                        if (items.isNotEmpty()) category to items else null
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(grouped, key = { it.first.name }) { (category, categoryApps) ->
                        IosCategoryPod(
                            category = category,
                            apps = categoryApps,
                            appRepository = appRepository,
                            monochrome = preferences.monochromeIcons,
                            onClick = { onExpandCategory(category) }
                        )
                    }
                }
            }

            selectedTab == IosLibraryTab.RECENT -> {
                val recent = remember(apps) { apps.sortedByDescending { it.lastUpdateTime } }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(recent, key = { it.componentKey }) { app ->
                        AppIconTile(
                            app = app,
                            appRepository = appRepository,
                            iconShape = preferences.iconShape,
                            iconSizeDp = preferences.iconSizeDp.coerceAtMost(58),
                            monochrome = preferences.monochromeIcons,
                            showLabel = true,
                            labelColor = Color(0xFFF3F6FB),
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            else -> {
                val sorted = remember(apps) { apps.sortedBy { it.label.lowercase() } }
                AlphabeticalAppGrid(
                    apps = sorted,
                    cols = cols,
                    preferences = preferences,
                    appRepository = appRepository,
                    onLaunchApp = onLaunchApp,
                    onLongPressApp = onLongPressApp
                )
            }
        }
    }
}

@Composable
private fun IosCategoryPod(
    category: AppCategory,
    apps: List<InstalledApp>,
    appRepository: AppRepository,
    monochrome: Boolean,
    onClick: () -> Unit
) {
    val previewApps = apps.take(4)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("ios_category_pod_${category.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0x28FFFFFF))
                .border(0.8.dp, Color(0x30FFFFFF), RoundedCornerShape(28.dp))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniAppIcon(
                        app = previewApps.getOrNull(0),
                        appRepository = appRepository,
                        monochrome = monochrome,
                        modifier = Modifier.weight(1f)
                    )
                    MiniAppIcon(
                        app = previewApps.getOrNull(1),
                        appRepository = appRepository,
                        monochrome = monochrome,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniAppIcon(
                        app = previewApps.getOrNull(2),
                        appRepository = appRepository,
                        monochrome = monochrome,
                        modifier = Modifier.weight(1f)
                    )
                    MiniAppIcon(
                        app = previewApps.getOrNull(3),
                        appRepository = appRepository,
                        monochrome = monochrome,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${apps.size} apps",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color.White.copy(alpha = 0.62f)
        )
    }
}

@Composable
private fun MiniAppIcon(
    app: InstalledApp?,
    appRepository: AppRepository,
    monochrome: Boolean,
    modifier: Modifier = Modifier
) {
    if (app == null) {
        Spacer(modifier = modifier.aspectRatio(1f))
        return
    }
    var bitmap by remember(app.componentKey) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(app.componentKey) {
        bitmap = appRepository.getAppIcon(app)
    }
    val colorFilter = remember(monochrome) {
        if (monochrome) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x30FFFFFF)),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = app.label.take(1).uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

@Composable
private fun AlphabeticalAppGrid(
    apps: List<InstalledApp>,
    cols: Int,
    preferences: LauncherPreferences,
    appRepository: AppRepository,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit
) {
    val grouped = remember(apps) {
        apps.groupBy { app ->
            val first = app.label.trim().firstOrNull()?.uppercaseChar()
            if (first != null && first in 'A'..'Z') first.toString() else "#"
        }.toSortedMap()
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(cols),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        grouped.forEach { (letter, groupApps) ->
            item(
                key = "hdr_$letter",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = Color(0xFF7CB7FF),
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }
            items(groupApps, key = { it.componentKey }) { app ->
                AppIconTile(
                    app = app,
                    appRepository = appRepository,
                    iconShape = preferences.iconShape,
                    iconSizeDp = preferences.iconSizeDp.coerceAtMost(58),
                    monochrome = preferences.monochromeIcons,
                    showLabel = true,
                    labelColor = Color(0xFFF3F6FB),
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onLongPressApp(app) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
