package org.dev.template.feature_session.domain

import org.dev.template.feature_plan.domain.StudyActivityItem

enum class SessionStatus {
    IDLE, RUNNING, PAUSED, ACTIVITY_FINISHED, // Llegó a 00:00, esperando que el usuario pulse "Siguiente"
    SESSION_COMPLETED
}

enum class QuickVocabType(val label: String) {
    WORD("Palabra"), PHRASAL_VERB("Phrasal Verb"), EXPRESSION("Expresión")
}

data class StudySessionState(
    val dayName: String = "",
    val activities: List<StudyActivityItem> = emptyList(),
    val currentIndex: Int = 0,
    val status: SessionStatus = SessionStatus.IDLE,
    val remainingSeconds: Int = 0,
    val totalActivitySeconds: Int = 0,
    val notesByActivityId: Map<Long, String> = emptyMap(),
    val isWorkspaceVisible: Boolean = false,
    val savedVocabCount: Int = 0
) {
    val isActive: Boolean
        get() = status != SessionStatus.IDLE && status != SessionStatus.SESSION_COMPLETED

    val currentActivity: StudyActivityItem?
        get() = activities.getOrNull(currentIndex)

    val hasNextActivity: Boolean
        get() = currentIndex < activities.lastIndex

    val progressFraction: Float
        get() = if (activities.isEmpty()) 0f else (currentIndex + 1).toFloat() / activities.size

    val formattedTime: String
        get() {
            val mins = (remainingSeconds / 60).coerceAtLeast(0)
            val secs = (remainingSeconds % 60).coerceAtLeast(0)
            return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
        }
}
