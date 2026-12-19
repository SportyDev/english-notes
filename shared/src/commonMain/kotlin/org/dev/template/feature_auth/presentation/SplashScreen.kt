package org.dev.template.feature_auth.presentation

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import compose.icons.FeatherIcons
import compose.icons.feathericons.Layers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import org.dev.template.core.auth.AuthState
import org.dev.template.core.auth.SessionManager
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.preferences.AppThemeMode
import org.dev.template.core.presentation.components.AuroraBackground
import org.dev.template.core.presentation.theme.LocalMonoFontFamily
import org.dev.template.navigation.MainScreen
import org.koin.compose.koinInject

class SplashScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val sessionManager = koinInject<SessionManager>()
        val appSettings = koinInject<AppSettings>()
        val themeMode by appSettings.themeMode.collectAsState()
        val monoFont = LocalMonoFontFamily.current

        val isDark = themeMode != AppThemeMode.LIGHT
        val alphaAnim = remember { Animatable(0f) }
        val scaleAnim = remember { Animatable(0.86f) }
        val progressAnim = remember { Animatable(0f) }

        val statusText = when {
            progressAnim.value < 0.35f -> "INICIANDO APLICACIÓN..."
            progressAnim.value < 0.72f -> "CARGANDO BASE DE DATOS LOCAL..."
            else -> "VERIFICANDO SESIÓN..."
        }

        val infiniteTransition = rememberInfiniteTransition(label = "splash_rings")
        val outerRotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "outer_rot"
        )
        val innerRotation by infiniteTransition.animateFloat(
            initialValue = 360f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "inner_rot"
        )
        val pulse by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse_wave"
        )

        LaunchedEffect(Unit) {
            val animJob = async {
                alphaAnim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            }
            val scaleJob = async {
                scaleAnim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            }
            val progressJob = async {
                progressAnim.animateTo(1f, tween(2600, easing = FastOutSlowInEasing))
            }
            val sessionJob = async {
                sessionManager.checkExistingSession()
            }
            val minTimeJob = async {
                delay(2700)
            }

            animJob.await()
            scaleJob.await()
            progressJob.await()
            sessionJob.await()
            minTimeJob.await()

            when (sessionManager.authState.value) {
                AuthState.AUTHENTICATED -> navigator.replace(MainScreen())
                else -> navigator.replace(LoginScreen())
            }
        }

        val primary = MaterialTheme.colorScheme.primary
        val secondary = MaterialTheme.colorScheme.secondary
        val logoTint = if (isDark) Color.White else Color(0xFF0F172A)

        AuroraBackground {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp)
            ) {
                // 1. Centro: Anillos animados + Logo genérico
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(320.dp)
                        .alpha(alphaAnim.value)
                        .scale(scaleAnim.value),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = size.minDimension / 2f

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    primary.copy(alpha = 0.22f),
                                    secondary.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = maxRadius
                            ),
                            radius = maxRadius,
                            center = center
                        )

                        val waveRadius = maxRadius * (0.48f + 0.48f * pulse)
                        drawCircle(
                            color = primary.copy(alpha = (1f - pulse) * 0.35f),
                            radius = waveRadius,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )

                        val outerSize = maxRadius * 1.72f
                        val outerTopLeft = Offset(center.x - outerSize / 2f, center.y - outerSize / 2f)
                        drawArc(
                            color = primary.copy(alpha = 0.65f),
                            startAngle = outerRotation,
                            sweepAngle = 78f,
                            useCenter = false,
                            topLeft = outerTopLeft,
                            size = Size(outerSize, outerSize),
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primary.copy(alpha = 0.25f),
                            startAngle = outerRotation + 180f,
                            sweepAngle = 78f,
                            useCenter = false,
                            topLeft = outerTopLeft,
                            size = Size(outerSize, outerSize),
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        val innerSize = maxRadius * 1.46f
                        val innerTopLeft = Offset(center.x - innerSize / 2f, center.y - innerSize / 2f)
                        drawArc(
                            color = secondary.copy(alpha = 0.55f),
                            startAngle = innerRotation,
                            sweepAngle = 60f,
                            useCenter = false,
                            topLeft = innerTopLeft,
                            size = Size(innerSize, innerSize),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = secondary.copy(alpha = 0.22f),
                            startAngle = innerRotation + 140f,
                            sweepAngle = 95f,
                            useCenter = false,
                            topLeft = innerTopLeft,
                            size = Size(innerSize, innerSize),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = FeatherIcons.Layers,
                            contentDescription = "App Logo",
                            tint = primary,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "AppTemplate",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = logoTint
                        )
                    }
                }

                // 2. Barra de carga + texto de estado
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 52.dp)
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .alpha(alphaAnim.value),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressAnim.value.coerceIn(0.03f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(primary, secondary)
                                    )
                                )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = monoFont,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                        )
                        Text(
                            text = "${(progressAnim.value * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = monoFont,
                            fontWeight = FontWeight.Bold,
                            color = primary
                        )
                    }
                }
            }
        }
    }
}