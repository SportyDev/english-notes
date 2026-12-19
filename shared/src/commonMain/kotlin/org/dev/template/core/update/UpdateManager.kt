package org.dev.template.core.update

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object AppVersionInfo {
    const val VERSION_NAME = "1.0.0"
    const val VERSION_CODE = 1
    // Configura aquí la URL de tu version.json en cada proyecto nuevo
    const val MANIFEST_URL = ""
}

@Serializable
data class UpdateManifest(
    val latestVersion: String,
    val versionCode: Int,
    val releaseNotes: String = "",
    val windowsUrl: String = "",
    val androidUrl: String = ""
)

sealed class UpdateState {
    data object Idle : UpdateState()
    data object Checking : UpdateState()
    data object UpToDate : UpdateState()
    data class Available(val manifest: UpdateManifest) : UpdateState()
    data class Downloading(val manifest: UpdateManifest, val progress: Float) : UpdateState()
    data class Error(val message: String) : UpdateState()
}

expect class AppUpdateInstaller() {
    fun getDownloadUrl(manifest: UpdateManifest): String
    suspend fun downloadAndInstall(
        url: String,
        version: String,
        onProgress: (Float) -> Unit
    )
}

class UpdateManager(
    private val installer: AppUpdateInstaller = AppUpdateInstaller()
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = HttpClient()

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state = _state.asStateFlow()

    suspend fun checkForUpdates(silent: Boolean = false) {
        if (_state.value is UpdateState.Downloading) return
        if (AppVersionInfo.MANIFEST_URL.isBlank()) {
            if (!silent) _state.value = UpdateState.UpToDate
            return
        }
        if (!silent) _state.value = UpdateState.Checking

        try {
            val rawJson = withContext(Dispatchers.IO) {
                client.get(AppVersionInfo.MANIFEST_URL).bodyAsText()
            }
            val manifest = json.decodeFromString<UpdateManifest>(rawJson)

            if (manifest.versionCode > AppVersionInfo.VERSION_CODE) {
                _state.value = UpdateState.Available(manifest)
            } else if (!silent) {
                _state.value = UpdateState.UpToDate
            }
        } catch (_: Exception) {
            if (!silent) {
                _state.value = UpdateState.Error("No se pudo comprobar actualizaciones. Revisa tu conexión.")
            }
        }
    }

    suspend fun startDownloadAndInstall(manifest: UpdateManifest) {
        if (_state.value is UpdateState.Downloading) return
        val url = installer.getDownloadUrl(manifest)
        if (url.isBlank()) {
            _state.value = UpdateState.Error("No hay instalador configurado para esta plataforma.")
            return
        }

        _state.value = UpdateState.Downloading(manifest, 0f)
        try {
            installer.downloadAndInstall(url, manifest.latestVersion) { progress ->
                _state.value = UpdateState.Downloading(manifest, progress)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _state.value = UpdateState.Error("Error al descargar o iniciar el instalador.")
        }
    }
}