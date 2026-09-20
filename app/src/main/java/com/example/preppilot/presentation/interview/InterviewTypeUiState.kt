package com.example.preppilot.presentation.interview

enum class InterviewType(
    val title: String,
    val description: String
) {
    Hr(
        title = "HR Interview",
        description = "Behavioral questions to evaluate soft skills and communication."
    ),
    Technical(
        title = "Technical Interview",
        description = "Technical questions based on your skills and experience."
    ),
    ResumeBased(
        title = "Resume-Based Interview",
        description = "Questions generated from your resume and projects."
    ),
    MixedMock(
        title = "Mixed Mock Interview",
        description = "A balanced mix of HR, technical, and role-based questions."
    )
}

data class InterviewTypeUiState(
    val selectedType: InterviewType? = null
)