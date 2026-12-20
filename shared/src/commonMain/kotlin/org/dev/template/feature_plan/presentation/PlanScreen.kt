package org.dev.template.feature_plan.presentation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.dev.template.core.presentation.layout.ResponsiveLayout
import org.dev.template.core.presentation.layout.WindowSize
import org.dev.template.feature_plan.data.PlanRepository
import org.dev.template.feature_plan.domain.StudyActivityItem
import org.dev.template.feature_plan.presentation.components.*
import org.dev.template.feature_session.presentation.StudySessionController
import org.koin.compose.koinInject

private val DAY_FULL_NAMES = mapOf(
    1 to "Lunes",
    2 to "Martes",
    3 to "Miércoles",
    4 to "Jueves",
    5 to "Viernes",
    6 to "Sábado",
    7 to "Domingo"
)

@Composable
fun PlanScreen() {
    val repository = koinInject<PlanRepository>()
    val screenModel = remember { PlanScreenModel(repository) }
    val state by screenModel.uiState.collectAsState()

    var selectedDay by remember(state.todayDayOfWeek) { mutableStateOf(state.todayDayOfWeek) }
    var addDialogDay by remember { mutableStateOf<Int?>(null) }
    var editingActivity by remember { mutableStateOf<StudyActivityItem?>(null) }
    var promptActivity by remember { mutableStateOf<StudyActivityItem?>(null) }
    var showImportModal by remember { mutableStateOf(false) }

    val sessionController = koinInject<StudySessionController>()

    ResponsiveLayout { windowSize ->
        val isCompact = windowSize == WindowSize.COMPACT

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(if (isCompact) 14.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Controles superiores (Semana X de 4 + Importar Plan IA)
            PlanTopControls(
                activeWeek = state.activePlan?.activeWeek ?: 1,
                isCompact = isCompact,
                onPreviousWeek = { screenModel.changeWeek(-1) },
                onNextWeek = { screenModel.changeWeek(1) },
                onOpenImportModal = { showImportModal = true }
            )

            // 2. Card de Progreso anual estilo GitHub
            HabitTrackerCard(
                streakDays = state.currentStreakDays,
                totalWeekMinutes = state.totalWeekMinutes,
                todayIso = state.todayIso,
                habitLogs = state.habitLogs,
                isCompact = isCompact
            )

            // 3. Tira deslizante de 7 días
            DaySlidingTabStrip(
                selectedDay = selectedDay,
                todayDayOfWeek = state.todayDayOfWeek,
                isCompact = isCompact,
                onSelectDay = { selectedDay = it }
            )

            // 4. Card del día seleccionado con transición lateral
            AnimatedContent(
                targetState = selectedDay,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(220)) { it / 4 * direction } + fadeIn(tween(180)))
                        .togetherWith(slideOutHorizontally(tween(180)) { -it / 4 * direction } + fadeOut(tween(140)))
                },
                label = "day_content_slide"
            ) { dayNum ->
                DayPlanCard(
                    dayName = DAY_FULL_NAMES[dayNum] ?: "Lunes",
                    isToday = dayNum == state.todayDayOfWeek,
                    activities = state.activitiesByDay[dayNum].orEmpty(),
                    onStartSession = {
                        val dayName = DAY_FULL_NAMES[dayNum] ?: "Hoy"
                        val dayActivities = state.activitiesByDay[dayNum].orEmpty()
                        sessionController.startSession(dayName, dayActivities)
                    },
                    onAddClick = { addDialogDay = dayNum },
                    onToggleCompleted = { screenModel.toggleActivityCompleted(it) },
                    onCycleDuration = { screenModel.cycleActivityDuration(it) },
                    onEditActivity = { editingActivity = it },
                    onDeleteActivity = { screenModel.deleteActivity(it) },
                    onOpenPrompt = { promptActivity = it }
                )
            }
        }

        if (addDialogDay != null || editingActivity != null) {
            ActivityEditorDialog(
                initialDayOfWeek = addDialogDay ?: editingActivity?.dayOfWeek ?: state.todayDayOfWeek,
                editingActivity = editingActivity,
                onDismiss = {
                    addDialogDay = null
                    editingActivity = null
                },
                onConfirm = { day, type, title, minutes, prompt ->
                    val currentEditing = editingActivity
                    if (currentEditing != null) {
                        screenModel.updateActivity(currentEditing.id, day, type, title, minutes, prompt)
                    } else {
                        screenModel.addActivity(day, type, title, minutes, prompt)
                    }
                    addDialogDay = null
                    editingActivity = null
                }
            )
        }

        promptActivity?.let { activity ->
            PromptPreviewDialog(
                activity = activity,
                onDismiss = { promptActivity = null }
            )
        }

        if (showImportModal) {
            ImportPlanDialog(
                isCompact = isCompact,
                onDismiss = { showImportModal = false },
                onApplyPlan = { monthName, level, drafts ->
                    screenModel.importMonthlyPlan(monthName, level, drafts)
                    showImportModal = false
                }
            )
        }
    }
}
