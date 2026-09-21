package com.example.preppilot.presentation.interview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class InterviewReadyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val uiState = InterviewReadyUiState(
        interviewType = savedStateHandle.enumArgument(
            PrepPilotRoute.InterviewReady.INTERVIEW_TYPE_ARG,
            InterviewType.Hr
        ),
        targetJobRole = savedStateHandle.get<String>(
            PrepPilotRoute.InterviewReady.TARGET_ROLE_ARG
        ).orEmpty(),

        difficulty = savedStateHandle.enumArgument(
            PrepPilotRoute.InterviewReady.DIFFICULTY_ARG,
            InterviewDifficulty.Intermediate
        ),
        questionCount = savedStateHandle.get<Int>(
            PrepPilotRoute.InterviewReady.QUESTION_COUNT_ARG
        ) ?: 10,
        focusAreas = savedStateHandle.get<String>(
            PrepPilotRoute.InterviewReady.FOCUS_AREAS_ARG
        )
            .orEmpty()
            .split("|")
            .filter { it.isNotBlank() },
        answerMode = savedStateHandle.enumArgument(
            PrepPilotRoute.InterviewReady.ANSWER_MODE_ARG,
            InterviewAnswerMode.Text
        ),
        durationMinutes = savedStateHandle.get<Int>(
            PrepPilotRoute.InterviewReady.DURATION_ARG
        ) ?: 15,
        saveSession = savedStateHandle.get<Boolean>(
            PrepPilotRoute.InterviewReady.SAVE_SESSION_ARG
        ) ?: true
    )

    private inline fun <reified T : Enum<T>> SavedStateHandle.enumArgument(
        key: String,
        defaultValue: T
    ): T {
        val value = get<String>(key).orEmpty()
        return enumValues<T>().firstOrNull { it.name == value } ?: defaultValue
    }
}