package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppFolder
import com.example.data.AppRepository
import com.example.data.IconShape
import com.example.data.InstalledApp
import com.example.ui.theme.GlassDarkBorder
import com.example.ui.theme.GlassDarkFill
import com.example.ui.theme.GlassLightBorder
import com.example.ui.theme.GlassLightFill

@Composable
fun FolderIconTile(
    folder: AppFolder,
    appsByKey: Map<String, InstalledApp>,
    appRepository: AppRepository,
    iconShape: IconShape,
    iconSizeDp: Int,
    monochrome: Boolean,
    showLabel: Boolean,
    isLightWallpaper: Boolean,
    labelColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val size = iconSizeDp.dp
    val shape = remember(iconShape, size) { iconShape.toComposeShape(size) }
    val fill = if (isLightWallpaper) GlassLightFill else GlassDarkFill
    val border = if (isLightWallpaper) GlassLightBorder else GlassDarkBorder
    val previewApps = remember(folder.componentKeys, appsByKey) {
        folder.componentKeys.mapNotNull { appsByKey[it] }.take(4)
    }

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("folder_tile_${folder.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(fill)
                .border(0.8.dp, border, shape)
                .padding(7.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (col in 0..1) {
                            val idx = row * 2 + col
                            val app = previewApps.getOrNull(idx)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color.White.copy(alpha = if (app != null) 0.14f else 0.05f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (app != null) {
                                    var bmp by remember(app.componentKey) {
                                        mutableStateOf<ImageBitmap?>(null)
                                    }
                                    LaunchedEffect(app.componentKey) {
                                        bmp = appRepository.getAppIcon(app)
                                    }
                                    bmp?.let {
                                        Image(
                                            bitmap = it,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelMedium,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 76.dp)
            )
        }
    }
}

@Composable
fun FolderOverlayDialog(
    folder: AppFolder,
    appsByKey: Map<String, InstalledApp>,
    appRepository: AppRepository,
    iconShape: IconShape,
    monochrome: Boolean,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onRename: (String) -> Unit,
    onRemoveApp: (String) -> Unit,
    onDeleteFolder: () -> Unit
) {
    var folderName by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
    val containedApps = remember(folder.componentKeys, appsByKey) {
        folder.componentKeys.mapNotNull { appsByKey[it] }
    }

    Dialog(
        onDismissRequest = {
            if (folderName.trim() != folder.name && folderName.isNotBlank()) {
                onRename(folderName)
            }
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(onClick = {
                    if (folderName.trim() != folder.name && folderName.isNotBlank()) {
                        onRename(folderName)
                    }
                    onDismiss()
                }),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .padding(horizontal = 24.dp)
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 12.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = folderName,
                            onValueChange = {
                                folderName = it
                                if (it.isNotBlank()) onRename(it)
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("folder_name_input")
                        )
                        IconButton(onClick = onDeleteFolder) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete folder",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close folder",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (containedApps.isEmpty()) {
                        Text(
                            text = "No apps in this folder yet. Long-press any app to add it here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.height(240.dp)
                        ) {
                            items(containedApps, key = { it.componentKey }) { app ->
                                Box(contentAlignment = Alignment.TopEnd) {
                                    AppIconTile(
                                        app = app,
                                        appRepository = appRepository,
                                        iconShape = iconShape,
                                        iconSizeDp = 54,
                                        monochrome = monochrome,
                                        showLabel = true,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                        onClick = { onLaunchApp(app) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    IconButton(
                                        onClick = { onRemoveApp(app.componentKey) },
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.RemoveCircleOutline,
                                            contentDescription = "Remove ${app.label} from folder",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
