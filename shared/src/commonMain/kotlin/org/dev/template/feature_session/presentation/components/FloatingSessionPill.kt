package org.dev.template.feature_session.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import compose.icons.FeatherIcons
import compose.icons.feathericons.Pause
import compose.icons.feathericons.Play
import org.dev.template.feature_session.domain.SessionStatus
import org.dev.template.feature_session.domain.StudySessionState

@Composable
fun FloatingSessionPill(
    state: StudySessionState,
    onResumeWorkspace: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentActivity = state.currentActivity ?: return
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val isPaused = state.status == SessionStatus.PAUSED
    val isFinished = state.status == SessionStatus.ACTIVITY_FINISHED

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF091922).copy(alpha = 0.90f))
            .border(
                width = 1.2.dp,
                color = if (isFinished) tertiary else secondary.copy(alpha = 0.75f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onResumeWorkspace)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Indicador de estado
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(if (isFinished) tertiary else secondary)
        )

        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = if (isFinished) "00:00 · Listo" else "${state.formattedTime} · ${currentActivity.type.label}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = currentActivity.title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        if (!isFinished) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .clickable(onClick = onTogglePause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPaused) FeatherIcons.Play else FeatherIcons.Pause,
                    contentDescription = if (isPaused) "Reanudar" else "Pausar",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .clickable(onClick = onResumeWorkspace)
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = "Volver",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0E2A35)
            )
        }
    }
}
