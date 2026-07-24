package com.example.preppilot.domain.repository.resume

import com.example.preppilot.domain.model.resume.ResumeExtraction

interface ResumeExtractionRepository {
    suspend fun extractResume(resumeText: String): Result<ResumeExtraction>
}