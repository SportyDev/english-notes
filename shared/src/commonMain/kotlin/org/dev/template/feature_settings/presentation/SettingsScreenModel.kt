package org.dev.template.feature_settings.presentation

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.dev.template.core.sync.SyncManager
import org.dev.template.core.sync.SyncStatus
import org.dev.template.shared.database.AppLocalDatabase

class SettingsScreenModel(
    private val syncManager: SyncManager,
    private val db: AppLocalDatabase
) : ScreenModel {
    private val queries = db.appLocalDatabaseQueries

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage = _statusMessage.asStateFlow()

    val syncStatus: StateFlow<SyncStatus> = syncManager.syncStatus

    val lastSyncTime: StateFlow<String> = queries.getLastSyncTime()
        .asFlow()
        .mapToOneOrNull(Dispatchers.IO)
        .map { formatSyncDate(it) }
        .stateIn(screenModelScope, SharingStarted.WhileSubscribed(5000), "Aún no sincronizado")

    val pendingCount: StateFlow<Int> = queries.selectAllSyncEvents()
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { it.size }
        .stateIn(screenModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun forceSync() {
        if (_isSyncing.value) return
        screenModelScope.launch {
            _isSyncing.value = true
            try {
                syncManager.syncAll(isManual = true)
                _statusMessage.value = "Sincronización completada."
            } catch (e: Exception) {
                e.printStackTrace()
                _statusMessage.value = "No se pudo conectar con la nube. Revisa tu internet."
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun fullResyncFromScratch() {
        if (_isSyncing.value) return
        screenModelScope.launch {
            _isSyncing.value = true
            try {
                withContext(Dispatchers.IO) {
                    queries.updateLastSyncTime("1970-01-01T00:00:00Z")
                }
                syncManager.syncAll(isManual = true)
                _statusMessage.value = "Base de datos re-sincronizada por completo."
            } catch (e: Exception) {
                e.printStackTrace()
                _statusMessage.value = "Error al re-sincronizar. Verifica tu conexión."
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun clearMessage() {
        _statusMessage.value = null
    }

    private fun formatSyncDate(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "Aún no sincronizado"
        return try {
            val local = Instant.parse(isoString).toLocalDateTime(TimeZone.currentSystemDefault())
            val day = local.dayOfMonth.toString().padStart(2, '0')
            val month = local.monthNumber.toString().padStart(2, '0')
            val year = local.year
            val hour = local.hour.toString().padStart(2, '0')
            val minute = local.minute.toString().padStart(2, '0')
            val second = local.second.toString().padStart(2, '0')
            "$day/$month/$year $hour:$minute:$second"
        } catch (_: Exception) {
            isoString
        }
    }
}