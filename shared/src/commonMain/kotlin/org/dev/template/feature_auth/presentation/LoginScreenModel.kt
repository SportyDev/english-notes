package org.dev.template.feature_auth.presentation

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.dev.template.core.auth.SessionManager

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginScreenModel(
    private val supabase: SupabaseClient,
    private val sessionManager: SessionManager
) : ScreenModel {

    private val _uiState = MutableStateFlow<LoginState>(LoginState.Idle)
    val uiState = _uiState.asStateFlow()

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = LoginState.Error("Por favor, llena todos los campos.")
            return
        }

        _uiState.value = LoginState.Loading

        screenModelScope.launch(Dispatchers.IO) {
            try {
                supabase.auth.signInWith(Email) {
                    this.email = email
                    password = pass
                }

                val userId = supabase.auth.currentUserOrNull()?.id

                if (userId != null) {
                    @Serializable data class UserCheck(val role: String = "USER", val deleted_at: String? = null)

                    // Si la tabla 'users' aún no existe en el proyecto de Supabase, entra con rol USER
                    val userRecord = runCatching {
                        supabase.postgrest["users"]
                            .select { filter { eq("id", userId) } }
                            .decodeSingleOrNull<UserCheck>()
                    }.getOrNull()

                    if (userRecord?.deleted_at != null) {
                        supabase.auth.signOut()
                        _uiState.value = LoginState.Error("Acceso denegado: tu cuenta ha sido revocada.")
                        return@launch
                    }

                    sessionManager.saveSession(userId, userRecord?.role ?: "USER")
                }

                _uiState.value = LoginState.Success
            } catch (e: Exception) {
                val raw = e.message.orEmpty().lowercase()
                val friendlyMessage = when {
                    raw.contains("unknownhost") ||
                            raw.contains("unresolvedaddress") ||
                            raw.contains("connect") ||
                            raw.contains("timeout") ||
                            raw.contains("http request") ||
                            raw.contains("network") ||
                            raw.contains("socket") -> "Sin conexión a internet. Revisa tu red e intenta de nuevo."

                    raw.contains("invalid login credentials") ||
                            raw.contains("invalid_credentials") -> "Correo o contraseña incorrectos."

                    raw.contains("email not confirmed") -> "Tu correo aún no ha sido confirmado."

                    else -> "No se pudo iniciar sesión. Intenta de nuevo."
                }
                _uiState.value = LoginState.Error(friendlyMessage)
            }
        }
    }
}