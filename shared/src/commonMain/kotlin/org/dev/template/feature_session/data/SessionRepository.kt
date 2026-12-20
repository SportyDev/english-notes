package org.dev.template.feature_session.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.dev.template.feature_plan.data.PlanRepository
import org.dev.template.feature_plan.domain.StudyActivityItem
import org.dev.template.feature_session.domain.QuickVocabType
import org.dev.template.shared.database.AppLocalDatabase

class SessionRepository(
    private val database: AppLocalDatabase,
    private val planRepository: PlanRepository
) {
    private val queries get() = database.appLocalDatabaseQueries

    suspend fun completeActivity(activity: StudyActivityItem) {
        val todayIso = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date.toString()

        planRepository.toggleActivityCompleted(
            activityId = activity.id,
            completed = true,
            durationMinutes = activity.durationMinutes,
            todayIso = todayIso
        )
    }

    suspend fun saveNotesToTopic(
        activity: StudyActivityItem,
        notesMarkdown: String
    ) = withContext(Dispatchers.IO) {
        val cleanNotes = notesMarkdown.trim()
        if (cleanNotes.isBlank()) return@withContext

        val now = Clock.System.now().toEpochMilliseconds()
        val existingTopics = queries.selectAllTopics().executeAsList()
        val match = existingTopics.firstOrNull {
            it.title.equals(activity.title, ignoreCase = true)
        }

        if (match != null) {
            queries.updateTopic(
                title = match.title,
                level = match.level,
                status = match.status,
                notes = cleanNotes,
                ai_prompt = match.ai_prompt.ifBlank { activity.aiPrompt },
                updated_at = now,
                id = match.id
            )
        } else {
            queries.insertTopic(
                title = activity.title,
                level = "B1-B2",
                status = "IN_PROGRESS",
                notes = cleanNotes,
                ai_prompt = activity.aiPrompt,
                created_at = now,
                updated_at = now
            )
        }
    }

    suspend fun saveQuickVocabulary(
        term: String,
        meaning: String,
        type: QuickVocabType,
        example: String = ""
    ) = withContext(Dispatchers.IO) {
        val cleanTerm = term.trim()
        if (cleanTerm.isBlank()) return@withContext

        val now = Clock.System.now().toEpochMilliseconds()
        val formattedTerm = if (type == QuickVocabType.PHRASAL_VERB) "$cleanTerm (phrasal verb)" else cleanTerm

        queries.insertVocabulary(
            expression = formattedTerm,
            meaning = meaning.trim(),
            example = example.trim(),
            status = "NEW",
            topic_id = null,
            created_at = now
        )
    }
}
