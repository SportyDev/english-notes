package org.dev.template.feature_plan.domain

enum class ActivityType(val label: String) {
    READING("Reading"),
    LISTENING("Listening"),
    SHADOWING("Shadowing"),
    GRAMMAR("Gramática"),
    WRITING("Writing"),
    SPEAKING_AI("Speaking con IA"),
    VOCABULARY("Vocabulario");

    companion object {
        fun fromCode(code: String): ActivityType =
            entries.firstOrNull { it.name.equals(code, ignoreCase = true) } ?: READING
    }
}

enum class HabitViewMode(val label: String) {
    DAYS("Días"),
    WEEKS("Semanas"),
    MONTHS("Meses")
}

enum class DailyHabitType(val label: String) {
    READING("Reading"),
    LISTENING("Listening"),
    VOCABULARY("Vocabulario"),
    SPEAKING("Speaking")
}

data class PlanMonthItem(
    val id: Long,
    val name: String,
    val levelBadge: String,
    val activeWeek: Int
)

data class StudyActivityItem(
    val id: Long,
    val planMonthId: Long,
    val weekNumber: Int,
    val dayOfWeek: Int, // 1 = Lunes .. 7 = Domingo
    val type: ActivityType,
    val title: String,
    val durationMinutes: Int,
    val topicId: Long?,
    val aiPrompt: String,
    val isCompleted: Boolean
)

data class DailyHabitItem(
    val dateIso: String, // YYYY-MM-DD
    val reading: Boolean,
    val listening: Boolean,
    val vocabulary: Boolean,
    val speaking: Boolean,
    val activitiesCompleted: Int,
    val totalMinutes: Int
) {
    /** Nivel de intensidad 0..4 para el heatmap estilo GitHub */
    val intensityLevel: Int
        get() {
            val habitsCount = listOf(reading, listening, vocabulary, speaking).count { it }
            val score = habitsCount + activitiesCompleted
            return when {
                score == 0 -> 0
                score == 1 -> 1
                score in 2..3 -> 2
                score in 4..5 -> 3
                else -> 4
            }
        }
}
