package com.example.preppilot.domain.usecase.resume

import com.example.preppilot.domain.model.resume.ResumeExtraction
import com.example.preppilot.domain.repository.resume.ResumeExtractionRepository
import com.example.preppilot.domain.repository.resume.ResumeFilePayload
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

    suspend operator fun invoke(filePayload: ResumeFilePayload): Result<ResumeExtraction>{
        if (filePayload.bytes.size > MAX_RESUME_FILE_BYTES) {
            return Result.failure(IllegalArgumentException("Resume file must be 20 MB or smaller."))
        }
        return resumeExtractionRepository.extractResume(filePayload)
    }

    private companion object {
        const val MAX_RESUME_FILE_BYTES = 20 * 1024 * 1024
    }
}