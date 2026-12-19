package org.dev.template

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.koin.dsl.module
import org.dev.template.core.App
import org.dev.template.core.database.AndroidDatabaseDriverFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val databaseFactory = AndroidDatabaseDriverFactory(applicationContext)
        val androidContextModule = module {
            single<Context> { applicationContext }
        }

        setContent {
            App(
                factory = databaseFactory,
                extraModules = listOf(androidContextModule)
            )
        }
    }
}