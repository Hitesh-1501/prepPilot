package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.PracticeResult
import com.example.preppilot.domain.repository.practice.PracticeRepository
import javax.inject.Inject

class CompletePracticeSessionUseCase @Inject constructor(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(sessionId: String): Result<PracticeResult> {
        if (sessionId.isBlank()) {
            return Result.failure(IllegalArgumentException("Practice session id is required"))
        }

        return practiceRepository.completePracticeSession(sessionId)
    }
}