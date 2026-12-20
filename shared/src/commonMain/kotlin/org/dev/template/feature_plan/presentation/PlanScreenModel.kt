package org.dev.template.feature_plan.presentation

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import org.dev.template.feature_plan.data.PlanRepository
import org.dev.template.feature_plan.domain.*
import org.dev.template.feature_plan.presentation.components.ImportedActivityDraft

data class PlanUiState(
    val activePlan: PlanMonthItem? = null,
    val activitiesByDay: Map<Int, List<StudyActivityItem>> = emptyMap(),
    val habitLogs: Map<String, DailyHabitItem> = emptyMap(),
    val habitViewMode: HabitViewMode = HabitViewMode.DAYS,
    val currentStreakDays: Int = 0,
    val totalWeekMinutes: Int = 0,
    val todayIso: String = "",
    val todayDayOfWeek: Int = 1 // 1 = Lunes .. 7 = Domingo
)

@OptIn(ExperimentalCoroutinesApi::class)
class PlanScreenModel(
    private val repository: PlanRepository
) : ScreenModel {

    private val _habitViewMode = MutableStateFlow(HabitViewMode.DAYS)

    private val todayDate: LocalDate
        get() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    private val activePlanFlow = repository.observeActivePlan()

    private val activitiesFlow: Flow<List<StudyActivityItem>> = activePlanFlow
        .flatMapLatest { plan ->
            if (plan == null) flowOf(emptyList())
            else repository.observeActivitiesForWeek(plan.id, plan.activeWeek)
        }

    val uiState: StateFlow<PlanUiState> = combine(
        activePlanFlow,
        activitiesFlow,
        repository.observeHabitLogs(),
        _habitViewMode
    ) { plan, activities, logs, viewMode ->
        val today = todayDate
        val todayIso = today.toString() // YYYY-MM-DD
        val logsMap = logs.associateBy { it.dateIso }

        PlanUiState(
            activePlan = plan,
            activitiesByDay = activities.groupBy { it.dayOfWeek },
            habitLogs = logsMap,
            habitViewMode = viewMode,
            currentStreakDays = calculateStreak(logsMap, today),
            totalWeekMinutes = activities.filter { it.isCompleted }.sumOf { it.durationMinutes },
            todayIso = todayIso,
            todayDayOfWeek = today.dayOfWeek.isoDayNumber
        )
    }.stateIn(
        scope = screenModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlanUiState(
            todayIso = todayDate.toString(),
            todayDayOfWeek = todayDate.dayOfWeek.isoDayNumber
        )
    )

    init {
        screenModelScope.launch {
            repository.ensureDefaultPlanExists()
        }
    }

    fun setHabitViewMode(mode: HabitViewMode) {
        _habitViewMode.value = mode
    }

    fun changeWeek(delta: Int) {
        val plan = uiState.value.activePlan ?: return
        val nextWeek = when {
            plan.activeWeek + delta < 1 -> 4
            plan.activeWeek + delta > 4 -> 1
            else -> plan.activeWeek + delta
        }
        screenModelScope.launch {
            repository.setActiveWeek(plan.id, nextWeek)
        }
    }

    fun toggleHabit(habit: DailyHabitType) {
        val todayIso = todayDate.toString()
        screenModelScope.launch {
            repository.toggleDailyHabit(todayIso, habit)
        }
    }

    fun toggleActivityCompleted(activity: StudyActivityItem) {
        val todayIso = todayDate.toString()
        screenModelScope.launch {
            repository.toggleActivityCompleted(
                activityId = activity.id,
                completed = !activity.isCompleted,
                durationMinutes = activity.durationMinutes,
                todayIso = todayIso
            )
        }
    }

    fun cycleActivityDuration(activity: StudyActivityItem) {
        val steps = listOf(10, 15, 20, 25, 30, 45, 60)
        val idx = steps.indexOf(activity.durationMinutes)
        val nextMinutes = if (idx == -1) 15 else steps[(idx + 1) % steps.size]
        screenModelScope.launch {
            repository.updateActivityDuration(activity.id, nextMinutes)
        }
    }

    fun deleteActivity(activityId: Long) {
        screenModelScope.launch {
            repository.deleteActivity(activityId)
        }
    }

    fun addActivity(
        dayOfWeek: Int,
        type: ActivityType,
        title: String,
        durationMinutes: Int,
        aiPrompt: String
    ) {
        val plan = uiState.value.activePlan ?: return
        screenModelScope.launch {
            repository.addActivity(
                planMonthId = plan.id,
                weekNumber = plan.activeWeek,
                dayOfWeek = dayOfWeek,
                type = type,
                title = title.trim(),
                durationMinutes = durationMinutes,
                aiPrompt = aiPrompt.trim()
            )
        }
    }

    private fun calculateStreak(logs: Map<String, DailyHabitItem>, today: LocalDate): Int {
        var streak = 0
        var cursor = today

        // Si hoy aún no hay actividad, empezamos a contar desde ayer para no romper la racha en curso
        val todayLog = logs[today.toString()]
        if (todayLog == null || todayLog.intensityLevel == 0) {
            cursor = today.minus(1, DateTimeUnit.DAY)
        }

        while (true) {
            val log = logs[cursor.toString()]
            if (log != null && log.intensityLevel > 0) {
                streak++
                cursor = cursor.minus(1, DateTimeUnit.DAY)
            } else {
                break
            }
        }
        return streak
    }

    fun updateActivity(
        activityId: Long,
        dayOfWeek: Int,
        type: ActivityType,
        title: String,
        durationMinutes: Int,
        aiPrompt: String
    ) {
        screenModelScope.launch {
            repository.updateActivity(activityId, dayOfWeek, type, title.trim(), durationMinutes, aiPrompt.trim())
        }
    }

    fun importMonthlyPlan(monthName: String, level: String, activities: List<ImportedActivityDraft>) {
        screenModelScope.launch {
            repository.importMonthlyPlan(monthName, level, activities)
        }
    }

}
