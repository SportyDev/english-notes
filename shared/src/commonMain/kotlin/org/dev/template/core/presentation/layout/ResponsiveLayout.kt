package org.dev.template.core.presentation.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class WindowSize {
    COMPACT,  // Teléfonos
    MEDIUM,   // Tablets pequeñas
    EXPANDED  // Escritorio / Tablets grandes
}

@Composable
fun ResponsiveLayout(
    modifier: Modifier = Modifier,
    content: @Composable (WindowSize) -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val windowSize = when {
            maxWidth < 600.dp -> WindowSize.COMPACT
            maxWidth < 840.dp -> WindowSize.MEDIUM
            else -> WindowSize.EXPANDED
        }

        // Pasamos el tamaño actual a las pantallas hijas
        content(windowSize)
    }
}