package org.dev.template.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import compose.icons.FeatherIcons
import compose.icons.feathericons.AlertCircle
import compose.icons.feathericons.BookOpen
import compose.icons.feathericons.Bookmark
import compose.icons.feathericons.Calendar
import compose.icons.feathericons.Settings
import org.dev.template.feature_plan.presentation.PlanScreen
import org.dev.template.feature_settings.presentation.SettingsView

fun Tab.subtitle(): String = when (this) {
    PlanTab -> "Plan mensual, racha y hábitos diarios"
    TopicsTab -> "Ruta de temas, apuntes y prompts de IA"
    VocabularyTab -> "Banco personal de palabras y expresiones"
    ErrorsTab -> "Registro y repaso de errores"
    SettingsTab -> "Apariencia, respaldo local y actualizaciones"
    else -> ""
}

object PlanTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(FeatherIcons.Calendar)
            return remember { TabOptions(index = 0u, title = "Plan y Progreso", icon = icon) }
        }

    @Composable
    override fun Content() {
        PlanScreen()
    }
}


object TopicsTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(FeatherIcons.BookOpen)
            return remember { TabOptions(index = 1u, title = "Temas y Notas", icon = icon) }
        }

    @Composable
    override fun Content() {
        PlaceholderTabContent("Temas y Notas")
    }
}

object VocabularyTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(FeatherIcons.Bookmark)
            return remember { TabOptions(index = 2u, title = "Vocabulario", icon = icon) }
        }

    @Composable
    override fun Content() {
        PlaceholderTabContent("Banco de Vocabulario")
    }
}

object ErrorsTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(FeatherIcons.AlertCircle)
            return remember { TabOptions(index = 3u, title = "Errores", icon = icon) }
        }

    @Composable
    override fun Content() {
        PlaceholderTabContent("Registro de Errores")
    }
}

object SettingsTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(FeatherIcons.Settings)
            return remember { TabOptions(index = 4u, title = "Ajustes", icon = icon) }
        }

    @Composable
    override fun Content() {
        SettingsView()
    }
}

@Composable
private fun PlaceholderTabContent(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "$title (En construcción)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
        )
    }
}
