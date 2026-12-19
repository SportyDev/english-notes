package org.dev.template.core.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import org.dev.template.core.preferences.AppBackgroundStyle
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.presentation.theme.LocalAppGlassColors

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    strong: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalAppGlassColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = if (strong) glass.glassSurfaceStrong else glass.glassSurface

    val appSettings = koinInject<AppSettings>()
    val bgStyle by appSettings.backgroundStyle.collectAsState()
    val isSolidGlass = bgStyle == AppBackgroundStyle.SOLID_GLASS
    val isMatte = bgStyle == AppBackgroundStyle.MATTE

    val cardModifier = if (isMatte) {
        // --- MODO COLOR MATE (Sólido limpio sin reflejos) ---
        modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                shape = shape
            )
    } else {
        // --- MODO LIQUID GLASS ---
        val shift = if (isSolidGlass) {
            val infiniteTransition = rememberInfiniteTransition(label = "card_glass")
            val animatedShift by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 8000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "card_shift"
            )
            animatedShift
        } else {
            0f
        }

        modifier
            .clip(shape)
            .background(bgColor)
            // Reflejo especular diagonal tipo cristal líquido
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.03f),
                        Color.Transparent,
                        Color.White.copy(alpha = 0.06f)
                    )
                )
            )
            .drawBehind {
                if (isSolidGlass) {
                    val center = Offset(
                        x = size.width * (0.15f + 0.7f * shift),
                        y = size.height * (0.2f + 0.5f * (1f - shift))
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glass.orbPrimary.copy(alpha = 0.28f),
                                glass.orbSecondary.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.maxDimension * 0.85f
                        )
                    )
                }
            }
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glass.glassBorderTop,
                        glass.glassBorderBottom,
                        glass.glassBorderTop.copy(alpha = 0.18f)
                    )
                ),
                shape = shape
            )
    }

    Box(
        modifier = cardModifier,
        content = content
    )
}