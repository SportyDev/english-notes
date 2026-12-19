package org.dev.template.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.dev.template.core.presentation.theme.LocalAppGlassColors

@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    maxWidth: Dp = 460.dp,
    cornerRadius: Dp = 24.dp,
    content: @Composable () -> Unit
) {
    val glass = LocalAppGlassColors.current
    val shape = RoundedCornerShape(cornerRadius)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth(0.92f)
                .shadow(elevation = 24.dp, shape = shape, clip = false)
                .clip(shape)
                // Superficie casi sólida (96%) para máxima legibilidad en modo Día y Noche
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(glass.glassBorderTop, glass.glassBorderBottom)
                    ),
                    shape = shape
                )
        ) {
            content()
        }
    }
}