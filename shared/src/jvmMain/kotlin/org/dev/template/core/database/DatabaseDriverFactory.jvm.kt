package org.dev.template.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import org.dev.template.shared.database.AppLocalDatabase
import java.io.File

class JvmDatabaseDriverFactory : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver {
        val appDir = File(System.getProperty("user.home"), ".app_template")
        if (!appDir.exists()) {
            appDir.mkdirs()
        }

        val databaseFile = File(appDir, "app_local.db")
        val dbExists = databaseFile.exists()

        val driver = JdbcSqliteDriver("jdbc:sqlite:${databaseFile.absolutePath}")

        if (!dbExists) {
            AppLocalDatabase.Schema.create(driver)
        }

        return driver
    }
}