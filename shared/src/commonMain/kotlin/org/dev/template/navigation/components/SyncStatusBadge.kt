package org.dev.template.navigation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.RefreshCw
import compose.icons.feathericons.UploadCloud
import compose.icons.feathericons.Wifi
import compose.icons.feathericons.WifiOff
import org.dev.template.core.sync.SyncStatus

@Composable
fun SyncStatusBadge(
    status: SyncStatus,
    pendingCount: Int,
    onForceSync: () -> Unit
) {
    val isClickable = status == SyncStatus.ONLINE && pendingCount > 0

    val (label, color, icon) = when {
        status == SyncStatus.SYNCING -> Triple(
            "Sincronizando...",
            MaterialTheme.colorScheme.primary,
            FeatherIcons.RefreshCw
        )
        status == SyncStatus.OFFLINE && pendingCount > 0 -> Triple(
            "Offline • $pendingCount",
            Color(0xFFF59E0B),
            FeatherIcons.WifiOff
        )
        status == SyncStatus.OFFLINE -> Triple(
            "Sin conexión",
            Color(0xFFF59E0B),
            FeatherIcons.WifiOff
        )
        pendingCount > 0 -> Triple(
            "Sincronizar ($pendingCount)",
            MaterialTheme.colorScheme.primary,
            FeatherIcons.UploadCloud
        )
        else -> Triple(
            "En línea",
            Color(0xFF10B981),
            FeatherIcons.Wifi
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.40f), RoundedCornerShape(50.dp))
            .clickable(enabled = isClickable) { onForceSync() }
            .padding(horizontal = 13.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (status == SyncStatus.SYNCING) {
            CircularProgressIndicator(
                modifier = Modifier.size(13.dp),
                strokeWidth = 2.dp,
                color = color
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}