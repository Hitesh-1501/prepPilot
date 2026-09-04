package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.repository.practice.PracticeRepository
import javax.inject.Inject

class GetExplorePracticeCategoriesUseCase @Inject constructor(
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(): Result<List<PracticeCategory>> {
        return practiceRepository.getExploreCategories()
    }
}