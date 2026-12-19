import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties
import java.io.FileInputStream
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    id("com.android.library") // Plugin estable de Android
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.buildkonfig)
}

kotlin {
    jvm()

    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    sourceSets {
        commonMain.dependencies {
            // UI y Navegación
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.materialIconsExtended)
            implementation(libs.voyager.navigator)
            implementation(libs.voyager.screenmodel)
            implementation(libs.voyager.transitions)
            implementation(libs.voyager.tabNavigator) // <--- Nueva

            implementation("br.com.devsrsouza.compose.icons:feather:1.1.1")

            implementation(libs.sqldelight.coroutines)
            implementation("io.github.jan-tennert.supabase:realtime-kt:3.0.3")
            api("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")

            implementation("io.github.jan-tennert.supabase:storage-kt:3.0.3")


            // Backend (Supabase y red)
            implementation(libs.supabase.postgrest)
            implementation(libs.supabase.auth)
            implementation(libs.ktor.client.core)


            implementation(libs.ktor.serialization.kotlinx.json)
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

            // Preferencias
            implementation(libs.datastore.preferences)
            implementation(libs.multiplatform.settings)

            api(libs.koin.core)
            implementation(libs.koin.compose)

        }

        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.sqldelight.android)
            implementation("androidx.activity:activity-compose:1.9.3")
        }

        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.sqldelight.desktop)
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
        }
    }
}

android {
    namespace = "org.dev.template.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}

sqldelight {
    databases {
        create("AppLocalDatabase") {
            packageName.set("org.dev.template.shared.database")
        }
    }
}

buildkonfig {
    packageName = "org.dev.template.shared.config"
    val properties = Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) load(FileInputStream(file))
    }
    defaultConfigs {
        buildConfigField(STRING, "SUPABASE_URL", properties.getProperty("SUPABASE_URL", ""))
        buildConfigField(STRING, "SUPABASE_KEY", properties.getProperty("SUPABASE_KEY", ""))
    }
}