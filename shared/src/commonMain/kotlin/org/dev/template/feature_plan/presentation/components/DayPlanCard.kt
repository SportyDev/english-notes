package org.dev.template.feature_plan.presentation.components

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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Check
import compose.icons.feathericons.Edit2
import compose.icons.feathericons.MessageSquare
import compose.icons.feathericons.Play
import compose.icons.feathericons.Plus
import compose.icons.feathericons.Trash2
import org.dev.template.core.presentation.components.GlassCard
import org.dev.template.feature_plan.domain.ActivityType
import org.dev.template.feature_plan.domain.StudyActivityItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayPlanCard(
    dayName: String,
    isToday: Boolean,
    activities: List<StudyActivityItem>,
    onStartSession: () -> Unit,
    onAddClick: () -> Unit,
    onToggleCompleted: (StudyActivityItem) -> Unit,
    onCycleDuration: (StudyActivityItem) -> Unit,
    onEditActivity: (StudyActivityItem) -> Unit,
    onDeleteActivity: (Long) -> Unit,
    onOpenPrompt: (StudyActivityItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalMinutes = activities.sumOf { it.durationMinutes }
    val canStart = activities.isNotEmpty()
    val tertiary = MaterialTheme.colorScheme.tertiary

    GlassCard(
        cornerRadius = 22.dp,
        strong = false,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado del día + acciones (+ Añadir y ▶ Iniciar sesión)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (isToday) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(tertiary.copy(alpha = 0.20f))
                                .border(1.dp, tertiary.copy(alpha = 0.55f), RoundedCornerShape(50))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Hoy",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = "$totalMinutes min",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botón sutil + Añadir
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF091922).copy(alpha = 0.42f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .clickable(onClick = onAddClick)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = FeatherIcons.Plus,
                            contentDescription = "Añadir actividad",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Añadir",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }

                    // Botón elegante ▶ Iniciar sesión
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (canStart) Color.White else Color.White.copy(alpha = 0.10f)
                            )
                            .clickable(enabled = canStart, onClick = onStartSession)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = FeatherIcons.Play,
                            contentDescription = null,
                            tint = if (canStart) Color(0xFF0E2A35) else Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Iniciar sesión de estudio",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (canStart) Color(0xFF0E2A35) else Color.White.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            // Lista de bloques o estado vacío
            if (activities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF091922).copy(alpha = 0.30f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onAddClick)
                        .padding(vertical = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sin actividades para $dayName · Toca para añadir",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    activities.forEach { activity ->
                        ActivityRowItem(
                            activity = activity,
                            onToggleCompleted = { onToggleCompleted(activity) },
                            onCycleDuration = { onCycleDuration(activity) },
                            onEdit = { onEditActivity(activity) },
                            onDelete = { onDeleteActivity(activity.id) },
                            onOpenPrompt = { onOpenPrompt(activity) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivityRowItem(
    activity: StudyActivityItem,
    onToggleCompleted: () -> Unit,
    onCycleDuration: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenPrompt: () -> Unit
) {
    val hasPrompt = activity.type == ActivityType.SPEAKING_AI || activity.aiPrompt.isNotBlank()
    val tertiary = MaterialTheme.colorScheme.tertiary

    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF091922).copy(alpha = 0.38f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Izquierda: Checkbox circular + Tipo + Duración + Título
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (activity.isCompleted) Color.White else Color.Transparent)
                    .border(
                        width = 1.4.dp,
                        color = if (activity.isCompleted) Color.White else Color.White.copy(alpha = 0.65f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggleCompleted),
                contentAlignment = Alignment.Center
            ) {
                if (activity.isCompleted) {
                    Icon(
                        imageVector = FeatherIcons.Check,
                        contentDescription = "Completado",
                        tint = Color(0xFF0E2A35),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = activity.type.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(50))
                            .clickable(onClick = onCycleDuration)
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${activity.durationMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (activity.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textDecoration = if (activity.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
            }
        }

        // Derecha: Ver Prompt IA (si aplica) + Editar + Eliminar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (hasPrompt) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF091922).copy(alpha = 0.48f))
                        .border(1.dp, tertiary.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clickable(onClick = onOpenPrompt)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = FeatherIcons.MessageSquare,
                        contentDescription = null,
                        tint = tertiary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Ver Prompt IA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }

            Icon(
                imageVector = FeatherIcons.Edit2,
                contentDescription = "Editar actividad",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onEdit)
            )

            Icon(
                imageVector = FeatherIcons.Trash2,
                contentDescription = "Eliminar actividad",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f),
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onDelete)
            )
        }
    }
}
