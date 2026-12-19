package org.dev.template.feature_settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.RefreshCw
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.theme.LocalMonoFontFamily
import org.dev.template.core.sync.SyncStatus

@Composable
fun SyncSettingsCard(
    syncStatus: SyncStatus,
    lastSync: String,
    pendingCount: Int,
    isSyncing: Boolean,
    onForceSync: () -> Unit
) {
    val monoFont = LocalMonoFontFamily.current
    val (badgeLabel, badgeColor) = when (syncStatus) {
        SyncStatus.ONLINE -> "EN LÍNEA" to Color(0xFF10B981)
        SyncStatus.SYNCING -> "SINCRONIZANDO" to Color(0xFF38BDF8)
        SyncStatus.OFFLINE -> "SIN CONEXIÓN" to Color(0xFFEF4444)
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
                Text(
                    text = "Base de Datos y Sincronización",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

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

            Text(
                text = "Modo Offline-First: los cambios se guardan localmente al instante y se sincronizan en tiempo real con la nube cuando hay conexión.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "ÚLTIMA SINCRONIZACIÓN",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = monoFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = lastSync,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = monoFont,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "PENDIENTES",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = monoFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (pendingCount == 0) "0 (Al día)" else "$pendingCount por subir",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Bold,
                        color = if (pendingCount == 0) Color(0xFF10B981) else Color(0xFFF59E0B)
                    )
                }
            }

            Button(
                onClick = onForceSync,
                enabled = !isSyncing,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(44.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sincronizando con la nube...")
                } else {
                    Icon(FeatherIcons.RefreshCw, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Forzar Sincronización Completa", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}