package org.dev.template.feature_plan.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Check
import compose.icons.feathericons.Copy
import compose.icons.feathericons.X
import org.dev.template.core.presentation.components.GlassDialog
import org.dev.template.feature_plan.domain.ActivityType
import org.dev.template.feature_plan.domain.StudyActivityItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityEditorDialog(
    initialDayOfWeek: Int,
    editingActivity: StudyActivityItem? = null,
    onDismiss: () -> Unit,
    onConfirm: (dayOfWeek: Int, type: ActivityType, title: String, minutes: Int, aiPrompt: String) -> Unit
) {
    val days = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    val quickDurations = listOf(10, 15, 20, 30, 45)
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    var selectedDay by remember { mutableStateOf((editingActivity?.dayOfWeek ?: initialDayOfWeek).coerceIn(1, 7)) }
    var selectedType by remember { mutableStateOf(editingActivity?.type ?: ActivityType.GRAMMAR) }
    var title by remember { mutableStateOf(editingActivity?.title ?: "") }
    var minutesText by remember { mutableStateOf((editingActivity?.durationMinutes ?: 15).toString()) }
    var aiPrompt by remember { mutableStateOf(editingActivity?.aiPrompt ?: "") }

    val isEditing = editingActivity != null
    val isSpeaking = selectedType == ActivityType.SPEAKING_AI

    GlassDialog(onDismissRequest = onDismiss, maxWidth = 520.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF091922).copy(alpha = 0.92f))
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = if (isEditing) "Editar actividad" else "Nueva actividad",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Personaliza el enfoque, duración y guía IA de tu bloque.",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FeatherIcons.X,
                        contentDescription = "Cerrar",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Selector de día
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                days.forEachIndexed { index, label ->
                    val dayNum = index + 1
                    val selected = dayNum == selectedDay
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) Color.White else Color(0xFF061219).copy(alpha = 0.65f))
                            .border(
                                1.dp,
                                if (selected) Color.White else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(50)
                            )
                            .clickable { selectedDay = dayNum }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color(0xFF0E2A35) else Color.White
                        )
                    }
                }
            }

            // Tipo de actividad
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ActivityType.entries.forEach { type ->
                    val selected = type == selectedType
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) secondary else Color(0xFF061219).copy(alpha = 0.65f))
                            .border(
                                1.dp,
                                if (selected) secondary else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(50)
                            )
                            .clickable { selectedType = type }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color(0xFF0E2A35) else Color.White
                        )
                    }
                }
            }

            // Título / Tema
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título / Tema") },
                placeholder = { Text("Ej. Present Simple vs Continuous") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Duración: chips rápidos + campo numérico
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    quickDurations.forEach { min ->
                        val selected = minutesText == min.toString()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) secondary else Color(0xFF061219).copy(alpha = 0.65f))
                                .border(
                                    1.dp,
                                    if (selected) secondary else Color.White.copy(alpha = 0.16f),
                                    RoundedCornerShape(50)
                                )
                                .clickable { minutesText = min.toString() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${min}m",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color(0xFF0E2A35) else Color.White
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Min") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.width(80.dp)
                )
            }

            // Prompt para IA (borde durazno)
            OutlinedTextField(
                value = aiPrompt,
                onValueChange = { aiPrompt = it },
                label = {
                    Text(
                        text = if (isSpeaking) "Prompt para IA (Activo en Speaking)" else "Prompt para IA (opcional)",
                        color = tertiary
                    )
                },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tertiary,
                    unfocusedBorderColor = tertiary.copy(alpha = if (isSpeaking) 0.75f else 0.38f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text("Cancelar", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onConfirm(
                                selectedDay,
                                selectedType,
                                title,
                                minutesText.toIntOrNull()?.coerceAtLeast(5) ?: 15,
                                aiPrompt
                            )
                        }
                    },
                    enabled = title.isNotBlank(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0E2A35)
                    )
                ) {
                    Text(
                        text = if (isEditing) "Guardar cambios" else "Guardar",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun PromptPreviewDialog(
    activity: StudyActivityItem,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var editablePrompt by remember(activity.id) {
        mutableStateOf(
            activity.aiPrompt.ifBlank {
                "Act as a friendly English tutor. Let's practice '${activity.title}' for ${activity.durationMinutes} minutes. Correct my mistakes gently at the end."
            }
        )
    }
    var copied by remember { mutableStateOf(false) }

    GlassDialog(onDismissRequest = onDismiss, maxWidth = 520.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF091922).copy(alpha = 0.92f))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Prompt para IA Externa",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Icon(
                    imageVector = FeatherIcons.X,
                    contentDescription = "Cerrar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp).clickable(onClick = onDismiss)
                )
            }

            Text(
                text = activity.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = editablePrompt,
                onValueChange = {
                    editablePrompt = it
                    copied = false
                },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(editablePrompt))
                        copied = true
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0E2A35)
                    )
                ) {
                    Icon(
                        imageVector = if (copied) FeatherIcons.Check else FeatherIcons.Copy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (copied) "Copiado" else "Copiar Prompt", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
