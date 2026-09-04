package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.PracticeTopic
import com.example.preppilot.domain.repository.practice.PracticeRepository
import javax.inject.Inject

class GetPracticeTopicsUseCase @Inject constructor(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(categoryId: String): Result<List<PracticeTopic>> {
        if (categoryId.isBlank()) {
            return Result.failure(IllegalArgumentException("Category id is required"))
        }

        return practiceRepository.getTopicsByCategory(categoryId)
    }
}