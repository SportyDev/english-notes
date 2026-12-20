package org.dev.template.feature_session.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.dev.template.core.presentation.layout.ResponsiveLayout
import org.dev.template.core.presentation.layout.WindowSize
import org.dev.template.feature_session.presentation.components.SessionControlBar
import org.dev.template.feature_session.presentation.components.SessionMaterialPanel
import org.dev.template.feature_session.presentation.components.SessionNotesPanel
import org.koin.compose.koinInject

@Composable
fun SessionWorkspaceScreen(
    controller: StudySessionController = koinInject()
) {
    val state by controller.state.collectAsState()
    val currentActivity = state.currentActivity ?: return
    val currentNotes = state.notesByActivityId[currentActivity.id].orEmpty()

    var mobileTab by remember { mutableStateOf(0) } // 0 = Material, 1 = Mis Apuntes

    ResponsiveLayout { windowSize ->
        val isCompact = windowSize == WindowSize.COMPACT

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isCompact) 14.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Barra de control con cronómetro
            SessionControlBar(
                state = state,
                isCompact = isCompact,
                onMinimize = { controller.minimizeWorkspace() },
                onTogglePause = { controller.togglePauseResume() },
                onNextActivity = { controller.advanceToNextActivity() }
            )

            // 2. Contenido principal
            if (isCompact) {
                // Pestañas compactas en teléfono: Material | Mis Apuntes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF091922).copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Material", "Mis Apuntes").forEachIndexed { idx, label ->
                        val active = mobileTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) Color.White else Color.Transparent)
                                .clickable { mobileTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Color(0xFF0E2A35) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (mobileTab == 0) {
                        SessionMaterialPanel(
                            activity = currentActivity,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        SessionNotesPanel(
                            activityTitle = currentActivity.title,
                            notes = currentNotes,
                            onNotesChange = { controller.updateCurrentNotes(it) },
                            onSaveNotes = { controller.saveCurrentNotesNow() },
                            onSaveQuickVocab = { term, meaning, type, example ->
                                controller.saveQuickVocab(term, meaning, type, example)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else {
                // Escritorio: 50% Material / 50% Mis Apuntes
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    SessionMaterialPanel(
                        activity = currentActivity,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    SessionNotesPanel(
                        activityTitle = currentActivity.title,
                        notes = currentNotes,
                        onNotesChange = { controller.updateCurrentNotes(it) },
                        onSaveNotes = { controller.saveCurrentNotesNow() },
                        onSaveQuickVocab = { term, meaning, type, example ->
                            controller.saveQuickVocab(term, meaning, type, example)
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}
