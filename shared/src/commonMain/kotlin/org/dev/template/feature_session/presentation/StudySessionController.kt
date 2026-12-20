package org.dev.template.feature_session.presentation

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.Clock
import org.dev.template.feature_plan.domain.StudyActivityItem
import org.dev.template.feature_session.data.SessionRepository
import org.dev.template.feature_session.domain.QuickVocabType
import org.dev.template.feature_session.domain.SessionStatus
import org.dev.template.feature_session.domain.StudySessionState

class StudySessionController(
    private val repository: SessionRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickerJob: Job? = null
    private var endTimeMillis: Long = 0L

    private val _state = MutableStateFlow(StudySessionState())
    val state: StateFlow<StudySessionState> = _state.asStateFlow()

    fun startSession(dayName: String, activities: List<StudyActivityItem>) {
        if (activities.isEmpty()) return
        val firstPendingIndex = activities.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 } ?: 0
        val firstActivity = activities[firstPendingIndex]
        val totalSec = (firstActivity.durationMinutes * 60).coerceAtLeast(60)

        _state.value = StudySessionState(
            dayName = dayName,
            activities = activities,
            currentIndex = firstPendingIndex,
            status = SessionStatus.RUNNING,
            remainingSeconds = totalSec,
            totalActivitySeconds = totalSec,
            isWorkspaceVisible = true
        )
        startTicker(totalSec)
    }

    fun openWorkspace() {
        if (_state.value.isActive) {
            _state.update { it.copy(isWorkspaceVisible = true) }
        }
    }

    fun minimizeWorkspace() {
        _state.update { it.copy(isWorkspaceVisible = false) }
    }

    fun togglePauseResume() {
        val current = _state.value
        when (current.status) {
            SessionStatus.RUNNING -> {
                tickerJob?.cancel()
                val left = ((endTimeMillis - nowMillis()) / 1000L).toInt().coerceAtLeast(0)
                _state.update { it.copy(status = SessionStatus.PAUSED, remainingSeconds = left) }
            }

            SessionStatus.PAUSED -> {
                _state.update { it.copy(status = SessionStatus.RUNNING) }
                startTicker(current.remainingSeconds)
            }

            else -> Unit
        }
    }

    fun updateCurrentNotes(text: String) {
        val activity = _state.value.currentActivity ?: return
        _state.update { state ->
            state.copy(notesByActivityId = state.notesByActivityId + (activity.id to text))
        }
    }

    fun saveCurrentNotesNow() {
        val current = _state.value
        val activity = current.currentActivity ?: return
        val notes = current.notesByActivityId[activity.id].orEmpty()
        if (notes.isNotBlank()) {
            scope.launch {
                repository.saveNotesToTopic(activity, notes)
            }
        }
    }

    fun saveQuickVocab(term: String, meaning: String, type: QuickVocabType, example: String) {
        scope.launch {
            repository.saveQuickVocabulary(term, meaning, type, example)
            _state.update { it.copy(savedVocabCount = it.savedVocabCount + 1) }
        }
    }

    fun advanceToNextActivity() {
        val current = _state.value
        val finishedActivity = current.currentActivity ?: return
        val notes = current.notesByActivityId[finishedActivity.id].orEmpty()

        tickerJob?.cancel()

        scope.launch {
            repository.completeActivity(finishedActivity)
            if (notes.isNotBlank()) {
                repository.saveNotesToTopic(finishedActivity, notes)
            }
        }

        if (current.hasNextActivity) {
            val nextIdx = current.currentIndex + 1
            val nextActivity = current.activities[nextIdx]
            val nextSec = (nextActivity.durationMinutes * 60).coerceAtLeast(60)
            _state.update {
                it.copy(
                    currentIndex = nextIdx,
                    status = SessionStatus.RUNNING,
                    remainingSeconds = nextSec,
                    totalActivitySeconds = nextSec
                )
            }
            startTicker(nextSec)
        } else {
            _state.update {
                it.copy(
                    status = SessionStatus.SESSION_COMPLETED,
                    remainingSeconds = 0,
                    isWorkspaceVisible = false
                )
            }
        }
    }

    fun endSessionEarly() {
        saveCurrentNotesNow()
        tickerJob?.cancel()
        _state.value = StudySessionState()
    }

    private fun startTicker(secondsFromNow: Int) {
        tickerJob?.cancel()
        endTimeMillis = nowMillis() + secondsFromNow * 1000L

        tickerJob = scope.launch {
            while (isActive) {
                val left = ((endTimeMillis - nowMillis()) / 1000L).toInt()
                if (left <= 0) {
                    _state.update {
                        it.copy(
                            remainingSeconds = 0,
                            status = SessionStatus.ACTIVITY_FINISHED
                        )
                    }
                    break
                } else {
                    _state.update { it.copy(remainingSeconds = left) }
                }
                delay(500L)
            }
        }
    }

    private fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
}
