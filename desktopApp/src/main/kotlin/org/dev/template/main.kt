package org.dev.template

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.dev.template.core.App
import org.dev.template.core.database.JvmDatabaseDriverFactory
import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import javax.swing.JOptionPane
import kotlin.system.exitProcess

fun main() {
    if (!SingleInstanceLock.acquire()) {
        JOptionPane.showMessageDialog(
            null,
            "La aplicación ya está abierta en esta computadora.",
            "AppTemplate",
            JOptionPane.INFORMATION_MESSAGE
        )
        exitProcess(0)
    }

    application {
        val windowState = rememberWindowState(placement = WindowPlacement.Maximized)

        Window(
            onCloseRequest = {
                SingleInstanceLock.release()
                exitApplication()
            },
            state = windowState,
            title = "AppTemplate"
        ) {
            val databaseFactory = JvmDatabaseDriverFactory()
            App(factory = databaseFactory)
        }
    }
}

private object SingleInstanceLock {
    private var channel: FileChannel? = null
    private var lock: FileLock? = null

    fun acquire(): Boolean {
        return try {
            val lockFile = File(System.getProperty("java.io.tmpdir"), "app_template.lock")
            val ch = RandomAccessFile(lockFile, "rw").channel
            val fileLock = ch.tryLock()

            if (fileLock == null) {
                ch.close()
                false
            } else {
                channel = ch
                lock = fileLock
                Runtime.getRuntime().addShutdownHook(Thread { release() })
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    fun release() {
        runCatching { lock?.release() }
        runCatching { channel?.close() }
        lock = null
        channel = null
    }
}