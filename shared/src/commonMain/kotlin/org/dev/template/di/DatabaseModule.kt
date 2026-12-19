package org.dev.template.di

import org.koin.dsl.module
import org.dev.template.core.database.DatabaseDriverFactory
import org.dev.template.shared.database.AppLocalDatabase

fun databaseModule(factory: DatabaseDriverFactory) = module {
    single<AppLocalDatabase> {
        val driver = factory.createDriver()
        AppLocalDatabase(driver)
    }
}