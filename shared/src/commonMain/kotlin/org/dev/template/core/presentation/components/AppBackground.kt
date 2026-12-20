package org.dev.template.core.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import org.koin.compose.koinInject
import org.dev.template.core.preferences.AppBackgroundStyle
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.presentation.theme.LocalAppGlassColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val STAR_COORDS = listOf(
    0.08f to 0.14f, 0.19f to 0.32f, 0.27f to 0.11f, 0.36f to 0.24f,
    0.48f to 0.09f, 0.57f to 0.28f, 0.68f to 0.16f, 0.79f to 0.22f,
    0.88f to 0.12f, 0.93f to 0.34f, 0.12f to 0.68f, 0.24f to 0.82f,
    0.41f to 0.74f, 0.62f to 0.85f, 0.76f to 0.71f, 0.89f to 0.79f,
    0.53f to 0.52f, 0.15f to 0.48f, 0.84f to 0.49f, 0.33f to 0.59f
)

@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalAppGlassColors.current
    val appSettings = koinInject<AppSettings>()
    val style by appSettings.backgroundStyle.collectAsState()

    val isAnimated = style != AppBackgroundStyle.SOLID_GLASS && style != AppBackgroundStyle.MATTE

    val phase = if (isAnimated) {
        val animatedPhase by key(style) {
            val duration = when (style) {
                AppBackgroundStyle.ATMOSPHERIC_MESH -> 20000
                AppBackgroundStyle.NEON -> 9000
                AppBackgroundStyle.NEBULA -> 14000
                AppBackgroundStyle.AURORA -> 12000
                AppBackgroundStyle.MIST -> 18000
                else -> 10000
            }
            val infiniteTransition = rememberInfiniteTransition(label = "bg_anim_$style")
            infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = duration, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "bg_phase_$style"
            )
        }
        animatedPhase
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.canvasBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (style) {
                AppBackgroundStyle.ATMOSPHERIC_MESH -> drawAtmosphericMeshScene(
                    phase, glass.canvasBackground, glass.orbPrimary, glass.orbSecondary, glass.orbTertiary
                )

                AppBackgroundStyle.AURORA -> drawAuroraScene(
                    phase,
                    glass.orbPrimary,
                    glass.orbSecondary,
                    glass.orbTertiary
                )

                AppBackgroundStyle.NEBULA -> drawNebulaScene(
                    phase,
                    glass.orbPrimary,
                    glass.orbSecondary,
                    glass.orbTertiary
                )

                AppBackgroundStyle.NEON -> drawNeonScene(phase, glass.orbPrimary, glass.orbSecondary)
                AppBackgroundStyle.MIST -> drawMistScene(phase, glass.orbPrimary, glass.orbSecondary)
                AppBackgroundStyle.MATTE -> drawMatteScene(glass.orbPrimary, glass.orbSecondary)
                AppBackgroundStyle.SOLID_GLASS -> drawSolidGlassScene(glass.orbPrimary, glass.orbSecondary)
            }
        }

        content()
    }
}


private fun DrawScope.drawGlow(center: Offset, radius: Float, color: Color) {
    if (radius <= 0f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = color.alpha * 0.38f), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawAuroraScene(
    phase: Float,
    primary: Color,
    secondary: Color,
    tertiary: Color
) {
    val w = size.width
    val h = size.height
    val maxDim = maxOf(w, h)

    // Cortina superior ondulada (Aurora boreal)
    val band1 = Path().apply {
        moveTo(0f, h * 0.18f)
        cubicTo(
            w * 0.30f, h * (0.04f + 0.08f * sin(phase)),
            w * 0.65f, h * (0.34f + 0.08f * cos(phase)),
            w, h * 0.14f
        )
        lineTo(w, h * 0.56f)
        cubicTo(
            w * 0.68f, h * (0.64f + 0.06f * sin(phase)),
            w * 0.32f, h * (0.32f + 0.06f * cos(phase)),
            0f, h * 0.50f
        )
        close()
    }
    drawPath(
        path = band1,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                primary.copy(alpha = (primary.alpha * 0.85f).coerceAtMost(0.45f)),
                secondary.copy(alpha = (secondary.alpha * 0.75f).coerceAtMost(0.38f)),
                Color.Transparent
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h * 0.65f)
        )
    )

    // Segunda cortina inferior cruzada
    val band2 = Path().apply {
        moveTo(0f, h * 0.62f)
        cubicTo(
            w * 0.35f, h * (0.82f + 0.06f * cos(phase)),
            w * 0.70f, h * (0.48f + 0.07f * sin(phase)),
            w, h * 0.68f
        )
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = band2,
        brush = Brush.verticalGradient(
            colors = listOf(
                secondary.copy(alpha = (secondary.alpha * 0.55f).coerceAtMost(0.30f)),
                tertiary.copy(alpha = (tertiary.alpha * 0.50f).coerceAtMost(0.22f)),
                Color.Transparent
            ),
            startY = h * 0.45f,
            endY = h
        )
    )

    // Foco suave que respira
    drawGlow(
        center = Offset(w * 0.22f + cos(phase) * (w * 0.10f), h * 0.20f),
        radius = maxDim * 0.46f,
        color = primary.copy(alpha = (primary.alpha * 0.55f).coerceAtMost(0.32f))
    )
}

private fun DrawScope.drawNebulaScene(
    phase: Float,
    primary: Color,
    secondary: Color,
    tertiary: Color
) {
    val w = size.width
    val h = size.height
    val maxDim = maxOf(w, h)

    // Nubes cósmicas profundas
    drawGlow(
        center = Offset(w * 0.32f + cos(phase) * (w * 0.14f), h * 0.36f + sin(phase * 0.7f) * (h * 0.10f)),
        radius = maxDim * 0.56f,
        color = primary.copy(alpha = (primary.alpha * 0.75f).coerceAtMost(0.40f))
    )
    drawGlow(
        center = Offset(w * 0.70f - cos(phase) * (w * 0.14f), h * 0.64f - sin(phase) * (h * 0.10f)),
        radius = maxDim * 0.54f,
        color = secondary.copy(alpha = (secondary.alpha * 0.75f).coerceAtMost(0.38f))
    )
    drawGlow(
        center = Offset(w * 0.52f + sin(phase * 1.2f) * (w * 0.12f), h * 0.48f + cos(phase) * (h * 0.08f)),
        radius = maxDim * 0.38f,
        color = tertiary.copy(alpha = (tertiary.alpha * 0.85f).coerceAtMost(0.28f))
    )

    // Polvo estelar con parpadeo lento
    STAR_COORDS.forEachIndexed { idx, (sx, sy) ->
        val twinkle = 0.20f + 0.55f * ((sin(phase * 2f + idx * 1.3f) + 1f) / 2f)
        val starRadius = if (idx % 3 == 0) 2.2f else 1.3f
        drawCircle(
            color = Color.White.copy(alpha = twinkle * 0.55f),
            radius = starRadius,
            center = Offset(w * sx, h * sy)
        )
    }
}

private fun DrawScope.drawNeonScene(
    phase: Float,
    primary: Color,
    secondary: Color
) {
    val w = size.width
    val h = size.height
    val maxDim = maxOf(w, h)
    val pulse = 0.88f + 0.16f * sin(phase * 2f)

    // Rejilla futurista sutil (cyber-grid)
    val step = (maxDim / 22f).coerceIn(42f, 76f)
    val gridColor = primary.copy(alpha = 0.06f)
    var x = 0f
    while (x <= w) {
        drawLine(color = gridColor, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 1f)
        x += step
    }
    var y = 0f
    while (y <= h) {
        drawLine(color = gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1f)
        y += step
    }

    // Haces de neón en esquinas opuestas
    drawGlow(
        center = Offset(w * 0.14f + cos(phase) * (w * 0.06f), h * 0.16f),
        radius = maxDim * 0.46f * pulse,
        color = primary.copy(alpha = (primary.alpha * 0.95f).coerceAtMost(0.48f))
    )
    drawGlow(
        center = Offset(w * 0.86f - cos(phase) * (w * 0.06f), h * 0.84f),
        radius = maxDim * 0.46f * (1.85f - pulse),
        color = secondary.copy(alpha = (secondary.alpha * 0.95f).coerceAtMost(0.45f))
    )
}

private fun DrawScope.drawMistScene(
    phase: Float,
    primary: Color,
    secondary: Color
) {
    val w = size.width
    val h = size.height

    // Capa de bruma superior suave
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                primary.copy(alpha = (primary.alpha * 0.35f).coerceAtMost(0.20f)),
                Color.Transparent
            ),
            startY = 0f,
            endY = h * 0.52f
        )
    )

    // Nubes horizontales de niebla en deriva lenta
    drawGlow(
        center = Offset(w * (0.28f + 0.22f * sin(phase)), h * 0.88f),
        radius = w * 0.55f,
        color = secondary.copy(alpha = (secondary.alpha * 0.48f).coerceAtMost(0.26f))
    )
    drawGlow(
        center = Offset(w * (0.72f - 0.22f * sin(phase)), h * 0.92f),
        radius = w * 0.52f,
        color = primary.copy(alpha = (primary.alpha * 0.42f).coerceAtMost(0.24f))
    )
}

private fun DrawScope.drawMatteScene(
    primary: Color,
    secondary: Color
) {
    val w = size.width
    val h = size.height

    // Degradado arquitectónico sutil (volumen sin distracciones)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                primary.copy(alpha = (primary.alpha * 0.20f).coerceAtMost(0.11f)),
                Color.Transparent,
                secondary.copy(alpha = (secondary.alpha * 0.16f).coerceAtMost(0.09f))
            ),
            startY = 0f,
            endY = h
        )
    )
}

private fun DrawScope.drawSolidGlassScene(
    primary: Color,
    secondary: Color
) {
    val w = size.width
    val h = size.height
    val maxDim = maxOf(w, h)

    // Halo ambiental estático para dar reflejo real al modo cristal
    drawGlow(
        center = Offset(w * 0.50f, -h * 0.08f),
        radius = maxDim * 0.55f,
        color = primary.copy(alpha = (primary.alpha * 0.36f).coerceAtMost(0.20f))
    )
    drawGlow(
        center = Offset(w * 0.92f, h * 0.95f),
        radius = maxDim * 0.42f,
        color = secondary.copy(alpha = (secondary.alpha * 0.28f).coerceAtMost(0.16f))
    )
}

private fun DrawScope.drawAtmosphericMeshScene(
    phase: Float,
    baseBg: Color,
    mistCyan: Color,
    warmPeach: Color,
    twilightBlue: Color
) {
    val w = size.width
    val h = size.height
    val maxDim = maxOf(w, h)

    // Degradado luminoso principal (petróleo -> cian brillante -> rosa durazno -> azul crepuscular)
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF0E2A35),
                0.28f to Color(0xFF285867),
                0.56f to Color(0xFF8EC1CB),
                0.76f to Color(0xFFEAB6BE),
                0.90f to Color(0xFF6C7696),
                1.00f to Color(0xFF24344D)
            ),
            startY = 0f,
            endY = h
        )
    )

    // Brillo difuso cian luminoso en el centro
    drawGlow(
        center = Offset(
            x = w * (0.48f + 0.06f * cos(phase)),
            y = h * (0.50f + 0.03f * sin(phase))
        ),
        radius = maxDim * 0.58f,
        color = Color(0xFFB8DFE6).copy(alpha = 0.42f)
    )

    // Resplandor cálido rosa/durazno en el horizonte inferior
    drawGlow(
        center = Offset(
            x = w * (0.55f - 0.07f * sin(phase)),
            y = h * (0.78f + 0.03f * cos(phase))
        ),
        radius = maxDim * 0.62f,
        color = Color(0xFFF2BAC2).copy(alpha = 0.48f)
    )
}

