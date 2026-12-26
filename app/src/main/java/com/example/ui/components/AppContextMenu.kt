package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddToHomeScreen
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RemoveFromQueue
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppFolder
import com.example.data.AppRepository
import com.example.data.IconShape
import com.example.data.InstalledApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContextMenuSheet(
    app: InstalledApp,
    appRepository: AppRepository,
    iconShape: IconShape,
    isInDock: Boolean,
    isOnHome: Boolean,
    folders: List<AppFolder>,
    onDismiss: () -> Unit,
    onToggleDock: () -> Unit,
    onToggleHome: () -> Unit,
    onAddToFolder: (String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCreateFolderInput by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                AppIconTile(
                    app = app,
                    appRepository = appRepository,
                    iconShape = iconShape,
                    iconSizeDp = 46,
                    monochrome = false,
                    showLabel = false,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    onClick = onOpenAppInfo
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            ContextActionRow(
                icon = Icons.Outlined.PushPin,
                label = if (isInDock) "Unpin from Dock" else "Pin to Dock",
                onClick = onToggleDock,
                testTag = "context_toggle_dock"
            )
            ContextActionRow(
                icon = if (isOnHome) Icons.Outlined.RemoveFromQueue else Icons.Outlined.AddToHomeScreen,
                label = if (isOnHome) "Remove from Home" else "Add to Home Screen",
                onClick = onToggleHome,
                testTag = "context_toggle_home"
            )
            ContextActionRow(
                icon = Icons.Outlined.CreateNewFolder,
                label = "Add to New Folder",
                onClick = { showCreateFolderInput = !showCreateFolderInput },
                testTag = "context_new_folder"
            )

            if (showCreateFolderInput) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        placeholder = { Text("Folder name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onCreateFolder(newFolderName.ifBlank { "Folder" })
                            showCreateFolderInput = false
                        }
                    ) {
                        Text("Create")
                    }
                }
            }

            folders.forEach { folder ->
                val alreadyInside = app.componentKey in folder.componentKeys
                if (!alreadyInside) {
                    ContextActionRow(
                        icon = Icons.Outlined.FolderOpen,
                        label = "Move to \"${folder.name}\"",
                        onClick = { onAddToFolder(folder.id) },
                        testTag = "context_folder_${folder.id}"
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            ContextActionRow(
                icon = Icons.Outlined.Info,
                label = "App Info",
                onClick = onOpenAppInfo,
                testTag = "context_app_info"
            )

            if (!app.isSystemApp) {
                ContextActionRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Uninstall",
                    tint = MaterialTheme.colorScheme.error,
                    onClick = onUninstall,
                    testTag = "context_uninstall"
                )
            } else {
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun ContextActionRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint
        )
    }
}
