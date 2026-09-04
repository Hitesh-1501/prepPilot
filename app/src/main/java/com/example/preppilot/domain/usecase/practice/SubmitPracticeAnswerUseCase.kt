package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.PracticeAnswer
import com.example.preppilot.domain.model.practice.PracticeFeedback
import com.example.preppilot.domain.repository.practice.PracticeRepository
import javax.inject.Inject

class SubmitPracticeAnswerUseCase @Inject constructor(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(
        sessionId: String,
        answer: PracticeAnswer
    ): Result<PracticeFeedback> {
        if (sessionId.isBlank()) {
            return Result.failure(IllegalArgumentException("Practice session id is required"))
        }

        if (answer.questionId.isBlank()) {
            return Result.failure(IllegalArgumentException("Question id is required"))
        }

        if (answer.userAnswer.isBlank()) {
            return Result.failure(IllegalArgumentException("Answer is required"))
        }

        return practiceRepository.submitPracticeAnswer(
            sessionId = sessionId,
            answer = answer
        )
    }
}