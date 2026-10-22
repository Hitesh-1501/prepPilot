package com.example.preppilot.domain.model.practice


data class PracticeCategory(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val iconName: String = "",
    val priority: PracticePriority = PracticePriority.Medium,
    val progressPercent: Int = 0,
    val topics: List<PracticeTopic> = emptyList(),
    val isAiRecommendation: Boolean = false,
    val recommendationReason: String = ""
)

data class PracticeTopic(
    val id: String = "",
    val categoryId: String = "",
    val title: String = "",
    val description: String = "",
    val difficulty: PracticeDifficulty = PracticeDifficulty.Beginner,
    val estimatedMinutes: Int = 0,
    val questionCount: Int = 0,
    val completedQuestionCount: Int = 0
)

data class PracticeQuestion(
    val id: String = "",
    val topicId: String = "",
    val categoryId: String = "",
    val question: String = "",
    val questionType: PracticeQuestionType = PracticeQuestionType.Text,
    val difficulty: PracticeDifficulty = PracticeDifficulty.Beginner,
    val expectedAnswer: String = "",
    val options: List<String> = emptyList(),
    val hints: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val status: PracticeQuestionStatus =
        PracticeQuestionStatus.Unattempted,
    val progress: PracticeQuestionProgress? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class PracticeSession(
    val id: String = "",
    val userId: String = "",
    val categoryId: String = "",
    val topicId: String = "",
    val status: PracticeSessionStatus = PracticeSessionStatus.NotStarted,
    val startedAt: Long = 0L,
    val completedAt: Long? = null,
    val totalQuestions: Int = 0,
    val answeredQuestions: Int = 0,
    val answers: List<PracticeAnswer> = emptyList(),
    val result: PracticeResult? = null
)

data class PracticeAnswer(
    val questionId: String = "",
    val question: String = "",
    val userAnswer: String = "",
    val submittedAt: Long = 0L,
    val feedback: PracticeFeedback? = null
)

data class PracticeFeedback(
    val score: Int = 0,
    val strengths: List<String> = emptyList(),
    val weaknesses: List<String> = emptyList(),
    val improvedAnswer: String = "",
    val explanation: String = "",
    val tips: List<String> = emptyList()
)

data class PracticeResult(
    val sessionId: String = "",
    val overallScore: Int = 0,
    val completedQuestions: Int = 0,
    val totalQuestions: Int = 0,
    val strongTopics: List<String> = emptyList(),
    val weakTopics: List<String> = emptyList(),
    val recommendedNextTopics: List<String> = emptyList(),
    val completedAt: Long = 0L
)

enum class PracticePriority {
    High,
    Medium,
    Low
}

enum class PracticeDifficulty {
    Beginner,
    Intermediate,
    Advanced
}

enum class PracticeQuestionType {
    Text,
    MultipleChoice,
    Coding,
    ScenarioBased
}

enum class PracticeSessionStatus {
    NotStarted,
    InProgress,
    Completed
}