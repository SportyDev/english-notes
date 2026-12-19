package org.dev.template.core.sync

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import org.dev.template.core.auth.SessionManager
import org.dev.template.shared.database.AppLocalDatabase
import kotlin.time.Duration.Companion.seconds

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "USER",
    val created_at: String? = null,
    val updated_at: String? = null,
    val deleted_at: String? = null
)

@Serializable
data class ExampleItemDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
    val deleted_at: String? = null
)

enum class SyncStatus {
    SYNCING,
    ONLINE,
    OFFLINE
}

class SyncManager(
    private val db: AppLocalDatabase,
    private val supabase: SupabaseClient,
    private val sessionManager: SessionManager
) {
    // =========================================================================
    // 1. ESTADO Y EVENTOS PARA LA UI
    // =========================================================================
    private val _syncStatus = MutableStateFlow(SyncStatus.ONLINE)
    val syncStatus = _syncStatus.asStateFlow()

    private val _syncEvents = MutableSharedFlow<String>(extraBufferCapacity = 5)
    val syncEvents = _syncEvents.asSharedFlow()

    // =========================================================================
    // 2. DEPENDENCIAS Y JOBS EN SEGUNDO PLANO
    // =========================================================================
    private val queries = db.appLocalDatabaseQueries
    private var syncJob: Job? = null
    private var realtimeJob: Job? = null
    private var autoPushJob: Job? = null
    private var realtimeChannel: RealtimeChannel? = null
    private var debounceSyncJob: Job? = null

    val pendingCount = queries.selectAllSyncEvents()
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { it.size }
        .distinctUntilChanged()

    // =========================================================================
    // 3. ORQUESTACIÓN PRINCIPAL (CICLO DE VIDA)
    // =========================================================================

    fun startBackgroundSync(scope: CoroutineScope) {
        if (realtimeJob?.isActive == true) return

        syncJob = scope.launch(Dispatchers.IO) {
            syncAll(isInitialSync = true)
        }

        realtimeJob = scope.launch(Dispatchers.IO) {
            launch { observeRealtimeConnection() }
            subscribeToDatabaseChanges(this)
        }

        autoPushJob = scope.launch(Dispatchers.IO) {
            pendingCount.collect { count ->
                if (count > 0 && _syncStatus.value == SyncStatus.ONLINE) {
                    delay(2000)
                    syncAll()
                }
            }
        }
    }

    fun stopBackgroundSync() {
        syncJob?.cancel()
        autoPushJob?.cancel()
        debounceSyncJob?.cancel()
        realtimeJob?.cancel()

        val channelToClose = realtimeChannel
        realtimeChannel = null

        if (channelToClose != null) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    channelToClose.unsubscribe()
                } catch (_: Exception) {
                }
            }
        }
    }

    suspend fun syncAll(isInitialSync: Boolean = false, isManual: Boolean = false) {
        _syncStatus.value = SyncStatus.SYNCING
        try {
            val sessionReady = ensureValidSession()
            if (!sessionReady) {
                _syncStatus.value = SyncStatus.OFFLINE
                if (isManual) {
                    _syncEvents.tryEmit("Sin conexión para validar sesión. Trabajando en modo local.")
                }
                return
            }

            val isStillActive = verifyCurrentUserAccess()
            if (!isStillActive) {
                stopBackgroundSync()
                _syncStatus.value = SyncStatus.OFFLINE
                _syncEvents.tryEmit("Tu acceso ha sido revocado por un administrador.")
                sessionManager.signOut()
                return
            }

            val uploaded = pushPendingChanges()
            val downloaded = pullRemoteChanges()
            _syncStatus.value = SyncStatus.ONLINE

            when {
                isInitialSync -> _syncEvents.tryEmit("Sincronización inicial completada")
                isManual -> _syncEvents.tryEmit("Sincronización completa ($uploaded subidos, $downloaded recibidos)")
                downloaded > 0 -> _syncEvents.tryEmit("Se recibieron $downloaded cambios nuevos")
                uploaded > 0 -> _syncEvents.tryEmit("Se subieron $uploaded cambios a la nube")
            }
        } catch (e: CancellationException) {
            _syncStatus.value = SyncStatus.OFFLINE
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            _syncStatus.value = SyncStatus.OFFLINE
            if (isManual) {
                _syncEvents.tryEmit("Sin conexión a internet. Trabajando en modo local.")
            }
        }
    }

    private suspend fun ensureValidSession(): Boolean = withContext(Dispatchers.IO) {
        val session = supabase.auth.currentSessionOrNull() ?: return@withContext false
        val needsRefresh = session.expiresAt <= (Clock.System.now() + 60.seconds)
        if (needsRefresh) {
            return@withContext runCatching {
                supabase.auth.refreshCurrentSession()
                true
            }.getOrDefault(false)
        }
        true
    }

    private suspend fun verifyCurrentUserAccess(): Boolean = withContext(Dispatchers.IO) {
        val currentId = sessionManager.userId.value
            ?: supabase.auth.currentUserOrNull()?.id
            ?: return@withContext true

        // runCatching permite que la plantilla funcione aunque la tabla 'users' aún no exista en Supabase
        val remoteUser = runCatching {
            supabase.postgrest["users"]
                .select { filter { eq("id", currentId) } }
                .decodeSingleOrNull<UserDto>()
        }.getOrNull() ?: return@withContext true

        if (remoteUser.deleted_at != null) {
            return@withContext false
        }

        if (sessionManager.userRole.value != remoteUser.role) {
            sessionManager.setRole(remoteUser.role)
        }

        true
    }

    // =========================================================================
    // 4. REALTIME Y DETECCIÓN DE CONEXIÓN
    // =========================================================================

    private suspend fun observeRealtimeConnection() {
        var wasDisconnected = false
        supabase.realtime.status.collect { status ->
            when (status) {
                Realtime.Status.CONNECTED -> {
                    if (wasDisconnected) {
                        wasDisconnected = false
                        syncAll()
                    } else if (_syncStatus.value != SyncStatus.SYNCING) {
                        _syncStatus.value = SyncStatus.ONLINE
                    }
                }
                Realtime.Status.DISCONNECTED -> {
                    wasDisconnected = true
                    _syncStatus.value = SyncStatus.OFFLINE
                }
                Realtime.Status.CONNECTING -> Unit
            }
        }
    }

    private suspend fun subscribeToDatabaseChanges(scope: CoroutineScope) {
        try {
            val channel = supabase.realtime.channel("app-realtime")
            realtimeChannel = channel

            val changesFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public")

            scope.launch {
                changesFlow.collect {
                    debounceSyncJob?.cancel()
                    debounceSyncJob = launch {
                        delay(1500)
                        syncAll()
                    }
                }
            }

            channel.subscribe()
        } catch (e: Exception) {
            e.printStackTrace()
            _syncStatus.value = SyncStatus.OFFLINE
        }
    }

    // =========================================================================
    // 5. SUBIDA DE CAMBIOS LOCALES (PUSH)
    // =========================================================================

    private fun tablePriority(tableName: String): Int = when (tableName) {
        "users" -> 1
        "example_items" -> 2
        else -> 99
    }

    suspend fun pushPendingChanges(): Int = withContext(Dispatchers.IO) {
        val pendingEvents = queries.selectAllSyncEvents()
            .executeAsList()
            .sortedWith(compareBy({ tablePriority(it.table_name) }, { it.created_at }))

        var uploadedCount = 0

        for (event in pendingEvents) {
            try {
                val handled = pushSingleEvent(event.table_name, event.record_id)
                if (!handled) continue

                queries.deleteSyncEvent(event.id)
                uploadedCount++
            } catch (e: Exception) {
                e.printStackTrace()
                _syncStatus.value = SyncStatus.OFFLINE
                throw e
            }
        }

        uploadedCount
    }

    private suspend fun pushSingleEvent(tableName: String, recordId: String): Boolean {
        when (tableName) {
            "users" -> {
                queries.getUserByIdForSync(recordId).executeAsOneOrNull()?.let { e ->
                    supabase.postgrest["users"].upsert(
                        UserDto(e.id, e.name, e.email, e.role, e.created_at, e.updated_at, e.deleted_at)
                    )
                }
            }
            "example_items" -> {
                queries.getExampleItemByIdForSync(recordId).executeAsOneOrNull()?.let { e ->
                    supabase.postgrest["example_items"].upsert(
                        ExampleItemDto(e.id, e.title, e.description, e.created_at, e.updated_at, e.deleted_at)
                    )
                }
            }
            else -> return false
        }
        return true
    }

    // =========================================================================
    // 6. DESCARGA INCREMENTAL DE LA NUBE (PULL)
    // =========================================================================

    suspend fun pullRemoteChanges(): Int = withContext(Dispatchers.IO) {
        val lastSyncStr = queries.getLastSyncTime().executeAsOneOrNull() ?: "1970-01-01T00:00:00Z"
        val fallbackNow = Clock.System.now().toString()

        var downloadedCount = 0
        // Descomenta cuando tus tablas existan en Supabase:
        // downloadedCount += pullUsers(lastSyncStr, fallbackNow)
        // downloadedCount += pullExampleItems(lastSyncStr, fallbackNow)

        queries.updateLastSyncTime(Clock.System.now().toString())
        downloadedCount
    }

    private suspend fun pullUsers(lastSyncStr: String, fallbackNow: String): Int {
        val list = supabase.postgrest["users"]
            .select { filter { gte("updated_at", lastSyncStr) } }
            .decodeList<UserDto>()

        db.transaction {
            list.forEach { u ->
                queries.insertUser(
                    u.id, u.name, u.email, u.role,
                    u.created_at ?: fallbackNow,
                    u.updated_at ?: fallbackNow,
                    u.deleted_at
                )
            }
        }
        return list.size
    }

    private suspend fun pullExampleItems(lastSyncStr: String, fallbackNow: String): Int {
        val list = supabase.postgrest["example_items"]
            .select { filter { gte("updated_at", lastSyncStr) } }
            .decodeList<ExampleItemDto>()

        db.transaction {
            list.forEach { item ->
                queries.insertExampleItem(
                    item.id, item.title, item.description,
                    item.created_at ?: fallbackNow,
                    item.updated_at ?: fallbackNow,
                    item.deleted_at
                )
            }
        }
        return list.size
    }
}