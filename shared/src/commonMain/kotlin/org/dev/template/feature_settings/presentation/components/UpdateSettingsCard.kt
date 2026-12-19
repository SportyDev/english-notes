package org.dev.template.feature_settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.DownloadCloud
import compose.icons.feathericons.RefreshCw
import kotlinx.coroutines.launch
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.theme.LocalMonoFontFamily
import org.dev.template.core.update.AppVersionInfo
import org.dev.template.core.update.UpdateManager
import org.dev.template.core.update.UpdateState
import org.koin.compose.koinInject

@Composable
fun UpdateSettingsCard() {
    val updateManager = koinInject<UpdateManager>()
    val state by updateManager.state.collectAsState()
    val scope = rememberCoroutineScope()
    val monoFont = LocalMonoFontFamily.current

    val (badgeLabel, badgeColor) = when (state) {
        is UpdateState.Available, is UpdateState.Downloading -> "NUEVA VERSIÓN" to Color(0xFF38BDF8)
        is UpdateState.Checking -> "BUSCANDO..." to MaterialTheme.colorScheme.primary
        is UpdateState.Error -> "SIN CONEXIÓN" to Color(0xFFF59E0B)
        else -> "AL DÍA" to Color(0xFF10B981)
    }

    GlassCard(
        cornerRadius = 14.dp,
        strong = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = FeatherIcons.DownloadCloud,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Actualizaciones",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Versión instalada: v${AppVersionInfo.VERSION_NAME}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = monoFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor.copy(alpha = 0.14f))
                        .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(badgeColor))
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }

            when (val s = state) {
                is UpdateState.Available -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Versión v${s.manifest.latestVersion} disponible",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (s.manifest.releaseNotes.isNotBlank()) {
                            Text(
                                text = s.manifest.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = { scope.launch { updateManager.startDownloadAndInstall(s.manifest) } },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Icon(FeatherIcons.DownloadCloud, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Descargar e Instalar v${s.manifest.latestVersion}", fontWeight = FontWeight.SemiBold)
                    }
                }

                is UpdateState.Downloading -> {
                    val percent = (s.progress * 100).toInt()
                    Text(
                        text = "Descargando v${s.manifest.latestVersion}... $percent%",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = monoFont,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LinearProgressIndicator(
                        progress = { s.progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
                    )
                }

                is UpdateState.Error -> {
                    Text(
                        text = s.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF59E0B)
                    )
                    OutlinedButton(
                        onClick = { scope.launch { updateManager.checkForUpdates(silent = false) } },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Icon(FeatherIcons.RefreshCw, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reintentar búsqueda")
                    }
                }

                else -> {
                    OutlinedButton(
                        onClick = { scope.launch { updateManager.checkForUpdates(silent = false) } },
                        enabled = s !is UpdateState.Checking,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        if (s is UpdateState.Checking) {
                            CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Comprobando...")
                        } else {
                            Icon(FeatherIcons.RefreshCw, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buscar actualizaciones")
                        }
                    }
                }
            }
        }
    }
}