package com.example.preppilot.presentation.interview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel

class InterviewSetupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): ViewModel() {
    private val typeName = savedStateHandle.get<String>(
        PrepPilotRoute.InterviewSetup.INTERVIEW_TYPE_ARG
    ).orEmpty()

    private val interviewType = runCatching {
        InterviewType.valueOf(typeName)
    }.getOrDefault(InterviewType.Hr)

    private val _uiState = MutableStateFlow(
        InterviewSetupUiState(interviewType = interviewType)
    )

    val uiState: StateFlow<InterviewSetupUiState> = _uiState.asStateFlow()


    fun updateTargetRole(role: String) {
        _uiState.value = _uiState.value.copy(targetJobRole = role)
    }
    fun selectDifficulty(difficulty: InterviewDifficulty) {
        _uiState.value = _uiState.value.copy(difficulty = difficulty)
    }
    fun increaseQuestionCount() {
        _uiState.value = _uiState.value.copy(
            questionCount = (_uiState.value.questionCount + 5).coerceAtMost(30)
        )
    }
    fun decreaseQuestionCount() {
        _uiState.value = _uiState.value.copy(
            questionCount = (_uiState.value.questionCount - 5).coerceAtLeast(5)
        )
    }

    fun increaseDuration() {
        _uiState.value = _uiState.value.copy(
            durationMinutes = (_uiState.value.durationMinutes + 5).coerceAtMost(60)
        )
    }
    fun decreaseDuration() {
        _uiState.value = _uiState.value.copy(
            durationMinutes = (_uiState.value.durationMinutes - 5).coerceAtLeast(5)
        )
    }

    fun startAddingFocusArea() {
        _uiState.value = _uiState.value.copy(
            isAddingFocusArea = true,
            focusAreaDraft = ""
        )
    }

    fun updateFocusAreaDraft(value: String) {
        _uiState.value = _uiState.value.copy(focusAreaDraft = value)
    }

    fun addFocusArea() {
        val topic = _uiState.value.focusAreaDraft.trim()
        if (topic.isBlank()) return
        val updatedAddress = _uiState.value.selectedFocusAreas.toMutableSet()
        updatedAddress.add(topic)
        _uiState.value = _uiState.value.copy(
            selectedFocusAreas = updatedAddress,
            isAddingFocusArea = false,
            focusAreaDraft = ""
        )
    }
    fun removeFocusArea(area: String) {
        _uiState.value = _uiState.value.copy(
            selectedFocusAreas = _uiState.value.selectedFocusAreas - area
        )
    }

    fun cancelAddingFocusArea() {
        _uiState.value = _uiState.value.copy(
            isAddingFocusArea = false,
            focusAreaDraft = ""
        )
    }

    fun selectAnswerMode(mode: InterviewAnswerMode) {
        _uiState.value = _uiState.value.copy(answerMode = mode)
    }

    fun toggleSaveSession() {
        _uiState.value = _uiState.value.copy(
            saveSession = !_uiState.value.saveSession
        )
    }

}