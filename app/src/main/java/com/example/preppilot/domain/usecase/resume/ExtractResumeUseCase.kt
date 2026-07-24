package com.example.preppilot.domain.usecase.resume

import com.example.preppilot.domain.model.resume.ResumeExtraction
import com.example.preppilot.domain.repository.resume.ResumeExtractionRepository
import javax.inject.Inject

class ExtractResumeUseCase @Inject constructor(
    private val resumeExtractionRepository: ResumeExtractionRepository
) {
    suspend operator fun invoke(resumeText: String): Result<ResumeExtraction>{
        val normalizedText = resumeText.trim()
        if (normalizedText.isBlank()) {
            return Result.failure(IllegalArgumentException("Resume text is required for extraction."))
        }
        return resumeExtractionRepository.extractResume(normalizedText)
    }
}