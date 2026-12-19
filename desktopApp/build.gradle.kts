import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
    implementation("org.jetbrains.kotlinx:kotlinx-datetime-jvm:0.6.1")
}

configurations.configureEach {
    resolutionStrategy.force(
        "org.jetbrains.kotlinx:kotlinx-datetime:0.6.1",
        "org.jetbrains.kotlinx:kotlinx-datetime-jvm:0.6.1"
    )
}
compose.desktop {
    application {
        mainClass = "org.dev.template.MainKt"

        nativeDistributions {
            includeAllModules = true
            targetFormats(TargetFormat.Exe, TargetFormat.Msi)
            packageName = "TemplateApp"
            packageVersion = "1.0.0"
            vendor = "DevTemplate"
            windows {
                // Renombra el archivo físico a app_icon.ico o comenta esta línea si aún no tienes ícono genérico
//                iconFile.set(project.file("src/main/resources/app_icon.ico"))
                menuGroup = "TemplateApp"
                shortcut = true
            }
        }
    }
}

tasks.withType<Copy> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}