package org.dev.template.core.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import kotlin.system.exitProcess

actual class AppUpdateInstaller actual constructor() {
    actual fun getDownloadUrl(manifest: UpdateManifest): String = manifest.windowsUrl

    actual suspend fun downloadAndInstall(
        url: String,
        version: String,
        onProgress: (Float) -> Unit
    ) {
        withContext(Dispatchers.IO) {
            val tempFile = File(System.getProperty("java.io.tmpdir"), "AppTemplate-Setup-$version.exe")
            val connection = URI(url).toURL().openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = true
            connection.connect()

            val totalBytes = connection.contentLengthLong.coerceAtLeast(1L)
            connection.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var downloaded = 0L
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress((downloaded.toFloat() / totalBytes).coerceIn(0f, 1f))
                    }
                }
            }

            ProcessBuilder(tempFile.absolutePath, "/SILENT").start()
            exitProcess(0)
        }
    }
}