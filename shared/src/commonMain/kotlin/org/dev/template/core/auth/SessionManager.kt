package org.dev.template.core.auth

import com.russhwolf.settings.Settings
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import org.dev.template.shared.database.AppLocalDatabase

enum class AuthState { LOADING, AUTHENTICATED, UNAUTHENTICATED }

class SessionManager(
    private val supabase: SupabaseClient,
    private val db: AppLocalDatabase,
    private val settings: Settings
) {
    private val queries = db.appLocalDatabaseQueries

    private val _authState = MutableStateFlow(AuthState.LOADING)
    val authState = _authState.asStateFlow()

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole = _userRole.asStateFlow()

    val userId = MutableStateFlow<String?>(null)

    companion object {
        private const val KEY_USER_ID = "offline_session_user_id"
        private const val KEY_USER_ROLE = "offline_session_user_role"
    }

    suspend fun checkExistingSession() {
        try {
            supabase.auth.awaitInitialization()
            val session = supabase.auth.currentSessionOrNull()

            if (session != null) {
                val currentUserId = session.user?.id ?: supabase.auth.currentUserOrNull()?.id
                if (currentUserId.isNullOrBlank()) {
                    tryOfflineSession()
                    return
                }

                val localUser = queries.getUserByIdForSync(currentUserId).executeAsOneOrNull()

                if (localUser != null) {
                    if (localUser.deleted_at != null) {
                        signOut()
                        return
                    }
                    saveSession(currentUserId, localUser.role)
                } else {
                    @Serializable data class UserCheck(val role: String = "USER", val deleted_at: String? = null)

                    val remoteUser = runCatching {
                        supabase.postgrest["users"]
                            .select { filter { eq("id", currentUserId) } }
                            .decodeSingleOrNull<UserCheck>()
                    }.getOrNull()

                    if (remoteUser != null && remoteUser.deleted_at != null) {
                        signOut()
                    } else {
                        saveSession(currentUserId, remoteUser?.role ?: "USER")
                    }
                }
            } else {
                tryOfflineSession()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            tryOfflineSession()
        }
    }

    private fun tryOfflineSession() {
        val savedId = settings.getStringOrNull(KEY_USER_ID)
        val savedRole = settings.getStringOrNull(KEY_USER_ROLE)

        if (savedId.isNullOrBlank() || savedRole.isNullOrBlank()) {
            _authState.value = AuthState.UNAUTHENTICATED
            return
        }

        val localUser = queries.getUserByIdForSync(savedId).executeAsOneOrNull()
        if (localUser != null && localUser.deleted_at != null) {
            clearLocalSession()
            _authState.value = AuthState.UNAUTHENTICATED
            return
        }

        userId.value = savedId
        _userRole.value = localUser?.role ?: savedRole
        _authState.value = AuthState.AUTHENTICATED
    }

    fun saveSession(id: String, role: String) {
        settings.putString(KEY_USER_ID, id)
        settings.putString(KEY_USER_ROLE, role)
        userId.value = id
        _userRole.value = role
        _authState.value = AuthState.AUTHENTICATED
    }

    suspend fun signOut() {
        runCatching { supabase.auth.signOut() }
        clearLocalSession()
        _userRole.value = null
        userId.value = null
        _authState.value = AuthState.UNAUTHENTICATED
    }

    private fun clearLocalSession() {
        settings.remove(KEY_USER_ID)
        settings.remove(KEY_USER_ROLE)
    }

    fun setRole(role: String) {
        val currentId = supabase.auth.currentUserOrNull()?.id ?: userId.value
        if (!currentId.isNullOrBlank()) {
            saveSession(currentId, role)
        } else {
            _userRole.value = role
        }
    }
}