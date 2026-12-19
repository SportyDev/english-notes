package org.dev.template.core.database // Asegúrate de incluir .core

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import org.dev.template.shared.database.AppLocalDatabase

class AndroidDatabaseDriverFactory(private val context: Context) : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = AppLocalDatabase.Schema,
            context = context,
            name = "gymdesk.db"
        )
    }
}