package org.dev.template.navigation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.DownloadCloud
import compose.icons.feathericons.Droplet
import compose.icons.feathericons.Moon
import compose.icons.feathericons.Sun
import org.dev.template.core.preferences.AppBackgroundStyle
import org.dev.template.core.preferences.AppColorPalette
import org.dev.template.core.sync.SyncStatus

@Composable
fun TopHeaderBar(
    title: String,
    subtitle: String,
    currentTime: String,
    syncStatus: SyncStatus,
    pendingCount: Int,
    isDark: Boolean,
    currentPalette: AppColorPalette,
    onSelectPalette: (AppColorPalette) -> Unit,
    currentBgStyle: AppBackgroundStyle,
    onSelectBgStyle: (AppBackgroundStyle) -> Unit,
    availableVersion: String?,
    onOpenUpdate: () -> Unit,
    onToggleTheme: () -> Unit,
    onForceSync: () -> Unit
) {
    val translucentSurface = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
    val dividerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
    var showThemeMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(translucentSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(67.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (availableVersion != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFF38BDF8).copy(alpha = 0.16f))
                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(50.dp))
                            .clickable(onClick = onOpenUpdate)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = FeatherIcons.DownloadCloud,
                            contentDescription = "Actualización disponible",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = availableVersion,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF38BDF8)
                        )
                    }
                }

                SyncStatusBadge(
                    status = syncStatus,
                    pendingCount = pendingCount,
                    onForceSync = onForceSync
                )

                Box {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f), CircleShape)
                            .clickable { showThemeMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = FeatherIcons.Droplet,
                            contentDescription = "Temas y fondos",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showThemeMenu,
                        onDismissRequest = { showThemeMenu = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        ThemeAndBackgroundMenuContent(
                            currentPalette = currentPalette,
                            onSelectPalette = onSelectPalette,
                            currentBgStyle = currentBgStyle,
                            onSelectBgStyle = onSelectBgStyle
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f), CircleShape)
                        .clickable(onClick = onToggleTheme),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDark) FeatherIcons.Sun else FeatherIcons.Moon,
                        contentDescription = "Cambiar tema",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(dividerColor)
        )
    }
}