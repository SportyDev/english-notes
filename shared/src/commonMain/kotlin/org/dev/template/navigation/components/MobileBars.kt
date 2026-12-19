package org.dev.template.navigation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.Tab
import compose.icons.FeatherIcons
import compose.icons.feathericons.DownloadCloud
import compose.icons.feathericons.Droplet
import compose.icons.feathericons.LogOut
import compose.icons.feathericons.Moon
import compose.icons.feathericons.Sun
import org.dev.template.core.preferences.AppBackgroundStyle
import org.dev.template.core.preferences.AppColorPalette
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.sync.SyncStatus

@Composable
fun MobileTopBar(
    title: String,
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
    isLoggingOut: Boolean,
    onForceSync: () -> Unit,
    onLogout: () -> Unit
) {
    var showThemeMenu by remember { mutableStateOf(false) }

    GlassCard(
        cornerRadius = 18.dp,
        strong = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Fila 1: Título y botones de acción (siempre con espacio fijo)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (availableVersion != null) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF38BDF8).copy(alpha = 0.16f))
                                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), CircleShape)
                                .clickable(onClick = onOpenUpdate),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = FeatherIcons.DownloadCloud,
                                contentDescription = availableVersion,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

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
                                contentDescription = "Temas",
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

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f), CircleShape)
                            .clickable(enabled = !isLoggingOut, onClick = onLogout),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoggingOut) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            Icon(
                                imageVector = FeatherIcons.LogOut,
                                contentDescription = "Salir",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            // Fila 2: Badge de estado de sincronización (libre de apretar los botones)
            SyncStatusBadge(
                status = syncStatus,
                pendingCount = pendingCount,
                onForceSync = onForceSync
            )
        }
    }
}

@Composable
fun MobileNavItem(
    tab: Tab,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) primary.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        tab.options.icon?.let { icon ->
            Icon(
                painter = icon,
                contentDescription = tab.options.title,
                tint = if (isSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        if (isSelected) {
            Text(
                text = tab.options.title,
                style = MaterialTheme.typography.labelSmall,
                color = primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}