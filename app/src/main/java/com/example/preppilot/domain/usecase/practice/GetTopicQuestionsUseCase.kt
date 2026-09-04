package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.PracticeQuestion
import com.example.preppilot.domain.repository.practice.PracticeRepository
import javax.inject.Inject

class GetTopicQuestionsUseCase @Inject constructor(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(topicId: String): Result<List<PracticeQuestion>> {
        if (topicId.isBlank()) {
            return Result.failure(IllegalArgumentException("Topic id is required"))
        }

        return practiceRepository.getQuestionsByTopic(topicId)
    }
}