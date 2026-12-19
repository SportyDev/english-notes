package org.dev.template.feature_settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import compose.icons.feathericons.Settings
import kotlinx.coroutines.delay
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.layout.ResponsiveLayout
import org.dev.template.core.presentation.layout.WindowSize
import org.dev.template.core.presentation.theme.LocalMonoFontFamily
import org.dev.template.core.sync.SyncManager
import org.dev.template.core.update.AppVersionInfo
import org.dev.template.feature_settings.presentation.components.MaintenanceSettingsCard
import org.dev.template.feature_settings.presentation.components.SyncSettingsCard
import org.dev.template.feature_settings.presentation.components.UpdateSettingsCard
import org.dev.template.shared.database.AppLocalDatabase
import org.koin.compose.koinInject

@Composable
fun SettingsView() {
    val syncManager = koinInject<SyncManager>()
    val db = koinInject<AppLocalDatabase>()
    val screenModel = remember { SettingsScreenModel(syncManager, db) }

    val isSyncing by screenModel.isSyncing.collectAsState()
    val syncStatus by screenModel.syncStatus.collectAsState()
    val lastSync by screenModel.lastSyncTime.collectAsState()
    val pendingCount by screenModel.pendingCount.collectAsState()
    val statusMessage by screenModel.statusMessage.collectAsState()

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(3200)
            screenModel.clearMessage()
        }
    }

    ResponsiveLayout { windowSize ->
        val isCompact = windowSize == WindowSize.COMPACT
        val monoFont = LocalMonoFontFamily.current

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(if (isCompact) 12.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GlassCard(
                cornerRadius = 14.dp,
                strong = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isCompact) 14.dp else 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = FeatherIcons.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Configuración del Sistema",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sincronización, actualizaciones y mantenimiento",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            statusMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF10B981).copy(alpha = 0.14f))
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF10B981)
                    )
                }
            }

            SyncSettingsCard(
                syncStatus = syncStatus,
                lastSync = lastSync,
                pendingCount = pendingCount,
                isSyncing = isSyncing,
                onForceSync = { screenModel.forceSync() }
            )

            UpdateSettingsCard()

            MaintenanceSettingsCard(
                pendingCount = pendingCount,
                isSyncing = isSyncing,
                onConfirmFullResync = { screenModel.fullResyncFromScratch() }
            )

            Text(
                text = "AppTemplate v${AppVersionInfo.VERSION_NAME} • Arquitectura Offline-First",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = monoFont,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 6.dp)
            )
        }
    }
}