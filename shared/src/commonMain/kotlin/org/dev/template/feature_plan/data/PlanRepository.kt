package org.dev.template.feature_plan.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import org.dev.template.feature_plan.domain.*
import org.dev.template.feature_plan.presentation.components.ImportedActivityDraft
import org.dev.template.shared.database.AppLocalDatabase

class PlanRepository(
    private val db: AppLocalDatabase
) {
    private val queries = db.appLocalDatabaseQueries

    fun observeActivePlan(): Flow<PlanMonthItem?> =
        queries.selectActivePlanMonth()
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { row ->
                row?.let {
                    PlanMonthItem(
                        id = it.id,
                        name = it.name,
                        levelBadge = it.level_badge,
                        activeWeek = it.active_week.toInt().coerceIn(1, 4)
                    )
                }
            }

    fun observeActivitiesForWeek(planMonthId: Long, weekNumber: Int): Flow<List<StudyActivityItem>> =
        queries.selectActivitiesByWeek(planMonthId, weekNumber.toLong())
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { rows ->
                rows.map { row ->
                    StudyActivityItem(
                        id = row.id,
                        planMonthId = row.plan_month_id,
                        weekNumber = row.week_number.toInt(),
                        dayOfWeek = row.day_of_week.toInt(),
                        type = ActivityType.fromCode(row.activity_type),
                        title = row.title,
                        durationMinutes = row.duration_minutes.toInt(),
                        topicId = row.topic_id,
                        aiPrompt = row.ai_prompt,
                        isCompleted = row.is_completed == 1L
                    )
                }
            }

    fun observeHabitLogs(): Flow<List<DailyHabitItem>> =
        queries.selectAllHabitLogs()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { rows ->
                rows.map { row ->
                    DailyHabitItem(
                        dateIso = row.date_iso,
                        reading = row.reading == 1L,
                        listening = row.listening == 1L,
                        vocabulary = row.vocabulary == 1L,
                        speaking = row.speaking == 1L,
                        activitiesCompleted = row.activities_completed.toInt(),
                        totalMinutes = row.total_minutes.toInt()
                    )
                }
            }

    suspend fun ensureDefaultPlanExists() = withContext(Dispatchers.IO) {
        val current = queries.selectActivePlanMonth().executeAsOneOrNull()
        if (current == null) {
            val now = Clock.System.now().toEpochMilliseconds()
            queries.insertPlanMonth(
                name = "Plan Mensual",
                level_badge = "B1 / Intermedio",
                active_week = 1L,
                created_at = now
            )
        }
    }

    suspend fun setActiveWeek(planId: Long, week: Int) = withContext(Dispatchers.IO) {
        queries.updatePlanActiveWeek(week.coerceIn(1, 4).toLong(), planId)
    }

    suspend fun addActivity(
        planMonthId: Long,
        weekNumber: Int,
        dayOfWeek: Int,
        type: ActivityType,
        title: String,
        durationMinutes: Int,
        aiPrompt: String = ""
    ) = withContext(Dispatchers.IO) {
        queries.insertActivity(
            plan_month_id = planMonthId,
            week_number = weekNumber.toLong(),
            day_of_week = dayOfWeek.toLong(),
            activity_type = type.name,
            title = title,
            content = "",
            resource_url = "",
            duration_minutes = durationMinutes.toLong(),
            topic_id = null,
            ai_prompt = aiPrompt,
            sort_order = 0L
        )
    }

    suspend fun updateActivityDuration(activityId: Long, minutes: Int) = withContext(Dispatchers.IO) {
        queries.updateActivityDuration(minutes.coerceAtLeast(5).toLong(), activityId)
    }

    suspend fun toggleActivityCompleted(
        activityId: Long,
        completed: Boolean,
        durationMinutes: Int,
        todayIso: String
    ) = withContext(Dispatchers.IO) {
        queries.toggleActivityCompleted(if (completed) 1L else 0L, activityId)

        val current = queries.selectHabitLogByDate(todayIso).executeAsOneOrNull()
        val deltaCount = if (completed) 1L else -1L
        val deltaMin = if (completed) durationMinutes.toLong() else -durationMinutes.toLong()

        queries.upsertHabitLog(
            date_iso = todayIso,
            reading = current?.reading ?: 0L,
            listening = current?.listening ?: 0L,
            vocabulary = current?.vocabulary ?: 0L,
            speaking = current?.speaking ?: 0L,
            activities_completed = ((current?.activities_completed ?: 0L) + deltaCount).coerceAtLeast(0L),
            total_minutes = ((current?.total_minutes ?: 0L) + deltaMin).coerceAtLeast(0L)
        )
    }

    suspend fun deleteActivity(activityId: Long) = withContext(Dispatchers.IO) {
        queries.deleteActivity(activityId)
    }


    suspend fun updateActivity(
        activityId: Long,
        dayOfWeek: Int,
        type: ActivityType,
        title: String,
        durationMinutes: Int,
        aiPrompt: String
    ) = withContext(Dispatchers.IO) {
        queries.updateActivity(
            day_of_week = dayOfWeek.toLong(),
            activity_type = type.name,
            title = title,
            duration_minutes = durationMinutes.toLong(),
            topic_id = null,
            ai_prompt = aiPrompt,
            id = activityId
        )
    }

    suspend fun importMonthlyPlan(
        monthName: String,
        levelBadge: String,
        activities: List<ImportedActivityDraft>
    ) = withContext(Dispatchers.IO) {
        val now = Clock.System.now().toEpochMilliseconds()
        queries.transaction {
            queries.deactivateAllPlanMonths()
            queries.insertPlanMonth(monthName, levelBadge, 1L, now)
            val newPlanId = queries.selectActivePlanMonth().executeAsOne().id
            activities.forEachIndexed { idx, act ->
                queries.insertActivity(
                    plan_month_id = newPlanId,
                    week_number = act.weekNumber.toLong(),
                    day_of_week = act.dayOfWeek.toLong(),
                    activity_type = act.type.name,
                    title = act.title,
                    content = act.content,
                    resource_url = act.resourceUrl,
                    duration_minutes = act.durationMinutes.toLong(),
                    topic_id = null,
                    ai_prompt = act.aiPrompt,
                    sort_order = idx.toLong()
                )

            }
        }
    }

    suspend fun toggleDailyHabit(dateIso: String, habit: DailyHabitType) = withContext(Dispatchers.IO) {
        val current = queries.selectHabitLogByDate(dateIso).executeAsOneOrNull()
        val r = current?.reading ?: 0L
        val l = current?.listening ?: 0L
        val v = current?.vocabulary ?: 0L
        val s = current?.speaking ?: 0L

        queries.upsertHabitLog(
            date_iso = dateIso,
            reading = if (habit == DailyHabitType.READING) 1L - r else r,
            listening = if (habit == DailyHabitType.LISTENING) 1L - l else l,
            vocabulary = if (habit == DailyHabitType.VOCABULARY) 1L - v else v,
            speaking = if (habit == DailyHabitType.SPEAKING) 1L - s else s,
            activities_completed = current?.activities_completed ?: 0L,
            total_minutes = current?.total_minutes ?: 0L
        )
    }


}
