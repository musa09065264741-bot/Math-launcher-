package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppCategory
import com.example.data.AppRepository
import com.example.data.InstalledApp
import com.example.data.InterfaceStyle
import com.example.data.LauncherPreferences
import com.example.data.SortMode
import com.example.ui.components.AppIconTile
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk

@Composable
fun AppDrawerSheet(
    apps: List<InstalledApp>,
    isLoading: Boolean,
    searchQuery: String,
    preferences: LauncherPreferences,
    appRepository: AppRepository,
    onSearchChange: (String) -> Unit,
    onToggleSort: (SortMode) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isIos = preferences.interfaceStyle == InterfaceStyle.IOS
    var iosTab by remember { mutableStateOf(IosLibraryTab.CATEGORIES) }
    var expandedCategory by remember { mutableStateOf<AppCategory?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isIos) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xEB0B132B), Color(0xEC1B153A))
                        )
                    )
                } else {
                    Modifier.background(Color(0xE80A0E16))
                }
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .padding(horizontal = 18.dp)
            .testTag("app_drawer_screen")
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top handle + title row
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(40.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f))
                .clickable(onClick = onDismiss)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.drawer_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = SpaceGrotesk),
                    color = Color(0xFFF3F6FB)
                )
                Text(
                    text = "${apps.size} APPLICATIONS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.sp
                    ),
                    color = Color(0xFF8C98AC)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isIos) {
                    // Sort toggle chip for Android / Hybrid modes
                    val nextSort = if (preferences.drawerSortMode == SortMode.ALPHABETICAL) {
                        SortMode.RECENTLY_UPDATED
                    } else {
                        SortMode.ALPHABETICAL
                    }
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onToggleSort(nextSort) }
                            .padding(horizontal = 10.dp)
                            .testTag("drawer_sort_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapVert,
                            contentDescription = "Sort applications",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = preferences.drawerSortMode.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFE6ECF6)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close_overlay),
                        tint = Color(0xFFD0D9E8),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0x1FFFFFFF))
                .border(0.8.dp, Color(0x28FFFFFF), RoundedCornerShape(26.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = Color(0xFFA0AEC2),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_apps_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF7D899E)
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFF3F6FB)),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drawer_search_input")
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Clear,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = Color(0xFFA0AEC2),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            apps.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SearchOff,
                        contentDescription = null,
                        tint = Color(0xFF6B778C),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isBlank()) {
                            "No launchable apps found on this device."
                        } else {
                            "No apps match \"$searchQuery\""
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFA4B0C2),
                        textAlign = TextAlign.Center
                    )
                }
            }
            isIos -> {
                IosAppLibraryContent(
                    apps = apps,
                    searchQuery = searchQuery,
                    selectedTab = iosTab,
                    onSelectTab = { iosTab = it },
                    expandedCategory = expandedCategory,
                    onExpandCategory = { expandedCategory = it },
                    preferences = preferences,
                    appRepository = appRepository,
                    onLaunchApp = onLaunchApp,
                    onLongPressApp = onLongPressApp,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(preferences.gridColumns.coerceIn(3, 5)),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(apps, key = { it.componentKey }) { app ->
                        AppIconTile(
                            app = app,
                            appRepository = appRepository,
                            iconShape = preferences.iconShape,
                            iconSizeDp = preferences.iconSizeDp.coerceAtMost(58),
                            monochrome = preferences.monochromeIcons,
                            showLabel = true,
                            labelColor = Color(0xFFEBF0F7),
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
