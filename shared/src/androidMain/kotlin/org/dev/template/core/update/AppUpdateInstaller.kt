package org.dev.template.core.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File
import java.net.HttpURLConnection
import java.net.URI

actual class AppUpdateInstaller actual constructor() : KoinComponent {
    private val context: Context by inject()

    actual fun getDownloadUrl(manifest: UpdateManifest): String = manifest.androidUrl

    actual suspend fun downloadAndInstall(
        url: String,
        version: String,
        onProgress: (Float) -> Unit
    ) = withContext(Dispatchers.IO) {
        val apkFile = File(context.cacheDir, "AppTemplate-$version.apk")
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = true
        connection.connect()

        val totalBytes = connection.contentLengthLong.coerceAtLeast(1L)
        connection.inputStream.use { input ->
            apkFile.outputStream().use { output ->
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

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}