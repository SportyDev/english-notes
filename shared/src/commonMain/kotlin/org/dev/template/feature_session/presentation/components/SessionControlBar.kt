package org.dev.template.feature_session.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.FeatherIcons
import compose.icons.feathericons.ArrowLeft
import compose.icons.feathericons.ArrowRight
import compose.icons.feathericons.Check
import compose.icons.feathericons.Pause
import compose.icons.feathericons.Play
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.core.presentation.theme.LocalMonoFontFamily
import org.dev.template.feature_session.domain.SessionStatus
import org.dev.template.feature_session.domain.StudySessionState

@Composable
fun SessionControlBar(
    state: StudySessionState,
    isCompact: Boolean,
    onMinimize: () -> Unit,
    onTogglePause: () -> Unit,
    onNextActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monoFont = LocalMonoFontFamily.current
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val currentActivity = state.currentActivity ?: return

    val isPaused = state.status == SessionStatus.PAUSED
    val isFinished = state.status == SessionStatus.ACTIVITY_FINISHED
    val nextLabel = if (state.hasNextActivity) "Siguiente" else "Finalizar"

    GlassCard(
        cornerRadius = 18.dp,
        strong = false,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isCompact) 14.dp else 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isCompact) {
                // Móvil: fila superior (← Plan + Paso) y fila inferior (Reloj + Controles)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackToPlanButton(onClick = onMinimize)
                    Text(
                        text = "${state.currentIndex + 1}/${state.activities.size} · ${currentActivity.type.label}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFinished) "00:00" else state.formattedTime,
                        fontFamily = monoFont,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFinished) tertiary else Color.White
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isFinished) {
                            PauseResumeButton(isPaused = isPaused, onClick = onTogglePause)
                        }
                        NextActivityButton(
                            label = nextLabel,
                            highlighted = isFinished,
                            isLast = !state.hasNextActivity,
                            onClick = onNextActivity
                        )
                    }
                }
            } else {
                // Escritorio: una sola fila limpia y equilibrada
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BackToPlanButton(onClick = onMinimize)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Actividad ${state.currentIndex + 1} de ${state.activities.size} · ${currentActivity.type.label}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = if (isFinished) "Tiempo completado · Avanza cuando estés listo" else state.dayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isFinished) tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isFinished) "00:00" else state.formattedTime,
                            fontFamily = monoFont,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFinished) tertiary else Color.White
                        )
                        if (!isFinished) {
                            PauseResumeButton(isPaused = isPaused, onClick = onTogglePause)
                        }
                        NextActivityButton(
                            label = nextLabel,
                            highlighted = isFinished,
                            isLast = !state.hasNextActivity,
                            onClick = onNextActivity
                        )
                    }
                }
            }

            // Barra de progreso delgada de la sesión
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(state.progressFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(secondary)
                )
            }
        }
    }
}

@Composable
private fun BackToPlanButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF061219).copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = FeatherIcons.ArrowLeft,
            contentDescription = "Volver al Plan",
            tint = Color.White,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = "Plan",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

@Composable
private fun PauseResumeButton(isPaused: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF061219).copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isPaused) FeatherIcons.Play else FeatherIcons.Pause,
            contentDescription = if (isPaused) "Reanudar" else "Pausar",
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun NextActivityButton(
    label: String,
    highlighted: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (highlighted) MaterialTheme.colorScheme.tertiary else Color.White
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0E2A35)
        )
        Icon(
            imageVector = if (isLast) FeatherIcons.Check else FeatherIcons.ArrowRight,
            contentDescription = null,
            tint = Color(0xFF0E2A35),
            modifier = Modifier.size(15.dp)
        )
    }
}
