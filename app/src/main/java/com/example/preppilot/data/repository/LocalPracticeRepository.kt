package com.example.preppilot.data.repository

import com.example.preppilot.domain.model.practice.PracticeAnswer
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.practice.PracticeDifficulty
import com.example.preppilot.domain.model.practice.PracticeFeedback
import com.example.preppilot.domain.model.practice.PracticePriority
import com.example.preppilot.domain.model.practice.PracticeQuestion
import com.example.preppilot.domain.model.practice.PracticeQuestionType
import com.example.preppilot.domain.model.practice.PracticeRecommendationRanking
import com.example.preppilot.domain.model.practice.PracticeResult
import com.example.preppilot.domain.model.practice.PracticeSession
import com.example.preppilot.domain.model.practice.PracticeSessionStatus
import com.example.preppilot.domain.model.practice.PracticeTopic
import com.example.preppilot.domain.model.user.UserProfile
import com.example.preppilot.domain.repository.practice.PracticeRecommendationRepository
import com.example.preppilot.domain.repository.practice.PracticeRepository
import com.example.preppilot.domain.repository.profilesetup.ProfileRepository
import java.util.UUID
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalPracticeRepository @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val practiceRecommendationRepository: PracticeRecommendationRepository
): PracticeRepository{

    private val sessions = mutableMapOf<String, PracticeSession>()

    override suspend fun getRecommendedCategories(userId: String): Result<List<PracticeCategory>> {
       val profileResult = profileRepository.getProfile(userId)
        return profileResult.fold(
            onSuccess = { profile ->
                val availableCategories = recommendationCandidates()
                if (profile == null) {
                    Result.success(
                        fallbackRecommendations(
                            profile = null,
                            availableCategories = availableCategories
                        )
                    )
                } else {
                    practiceRecommendationRepository.rankRecommendations(
                        profile = profile,
                        allowedCategories = availableCategories,
                        maxRecommendations = MAX_RECOMMENDATIONS
                    ).fold(

                        onSuccess = { rankings ->
                            Log.d(
                                TAG,
                                "Gemini recommendations: ${
                                    rankings.joinToString { "${it.categoryId} (${it.priority})" }
                                }"
                            )
                            Result.success(
                                mergedAiRecommendations(
                                    rankings = rankings,
                                    profile = profile,
                                    availableCategories = availableCategories
                                )
                            )
                        },
                        onFailure =  {exception ->
                            Log.e(
                                TAG,
                                "Gemini recommendation failed. Using profile fallback.",
                                exception
                            )
                            Result.success(
                                fallbackRecommendations(
                                    profile = profile,
                                    availableCategories = availableCategories
                                )
                            )
                        }
                    )
                }
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }

    override suspend fun getExploreCategories(): Result<List<PracticeCategory>> {
        return Result.success(exploreCategories)
    }

    override suspend fun getTopicsByCategory(categoryId: String): Result<List<PracticeTopic>> {
        return Result.success(topicMap[categoryId].orEmpty())
    }

    override suspend fun getQuestionsByTopic(topicId: String): Result<List<PracticeQuestion>> {
        return Result.success(questionMap[topicId].orEmpty())
    }

    override suspend fun startPracticeSession(
        userId: String,
        categoryId: String,
        topicId: String
    ): Result<PracticeSession> {
        val questions = questionMap[topicId].orEmpty()

        val session = PracticeSession(
            id = UUID.randomUUID().toString(),
            userId = userId,
            categoryId = categoryId,
            topicId = topicId,
            status = PracticeSessionStatus.InProgress,
            startedAt = System.currentTimeMillis(),
            totalQuestions = questions.size,
            answeredQuestions = 0
        )

        sessions[session.id] = session
        return Result.success(session)
    }

    override suspend fun submitPracticeAnswer(
        sessionId: String,
        answer: PracticeAnswer
    ): Result<PracticeFeedback> {
        val feedback = PracticeFeedback(
            score = 78,
            strengths = listOf("Clear understanding", "Good keyword usage"),
            weaknesses = listOf("Add more depth", "Use one practical example"),
            improvedAnswer = "A stronger answer should explain the concept, mention when it is used, and include a short example.",
            explanation = "Your answer is on the right track, but it can become stronger with more structure.",
            tips = listOf("Start with a definition", "Add one real-world use case", "End with a concise summary")
        )

        val currentSession = sessions[sessionId] ?: return Result.failure(
            IllegalArgumentException("Practice session not found")
        )

        val updatedAnswer = answer.copy(feedback = feedback)
        val updatedAnswers = currentSession.answers + updatedAnswer

        sessions[sessionId] = currentSession.copy(
            answers = updatedAnswers,
            answeredQuestions = updatedAnswers.size
        )

        return Result.success(feedback)
    }

    override suspend fun completePracticeSession(sessionId: String): Result<PracticeResult> {
        val session = sessions[sessionId] ?: return Result.failure(
            IllegalArgumentException("Practice session not found")
        )

        val score = session.answers
            .mapNotNull { it.feedback?.score }
            .ifEmpty { listOf(0) }
            .average()
            .toInt()

        val result = PracticeResult(
            sessionId = sessionId,
            overallScore = score,
            completedQuestions = session.answers.size,
            totalQuestions = session.totalQuestions,
            strongTopics = listOf("Kotlin Basics", "Problem Solving"),
            weakTopics = listOf("System Design", "Coroutines"),
            recommendedNextTopics = listOf("Kotlin Coroutines", "Android Architecture"),
            completedAt = System.currentTimeMillis()
        )

        sessions[sessionId] = session.copy(
            status = PracticeSessionStatus.Completed,
            completedAt = result.completedAt,
            result = result
        )

        return Result.success(result)
    }

    override suspend fun getPracticeSession(sessionId: String): Result<PracticeSession?> {
        return Result.success(sessions[sessionId])
    }

    override suspend fun getUserPracticeHistory(userId: String): Result<List<PracticeSession>> {
        return Result.success(
            sessions.values.filter { it.userId == userId }
        )
    }

    private fun recommendationCandidates(): List<PracticeCategory> {
        return recommendationCatalog.filter { category ->
            topicMap[category.id].orEmpty().isNotEmpty()
        }
    }

    private fun mergedAiRecommendations(
        rankings: List<PracticeRecommendationRanking>,
        profile: UserProfile,
        availableCategories: List<PracticeCategory>
    ): List<PracticeCategory> {
        val categoriesById = availableCategories.associateBy { it.id }
        val aiRecommendations = rankings.mapNotNull { ranking ->
            categoriesById[ranking.categoryId]?.copy(
                priority = ranking.priority,
                progressPercent = INITIAL_PROGRESS_PERCENT
            )
        }

        val remainingFallbackRecommendations = fallbackRecommendations(
            profile = profile,
            availableCategories = availableCategories
        ).filterNot { fallback ->
            aiRecommendations.any { it.id == fallback.id }
        }
        return (aiRecommendations + remainingFallbackRecommendations)
            .distinctBy { it.id }
            .take(MAX_RECOMMENDATIONS)
    }

    private fun fallbackRecommendations(
        profile: UserProfile?,
        availableCategories: List<PracticeCategory>
    ): List<PracticeCategory> {
        val availableCategoryIds = availableCategories.map { it.id }.toSet()
        return buildRecommendations(profile)
            .filter { it.id in availableCategoryIds}
            .distinctBy { it.id }
            .map { category ->
                category.copy(progressPercent = INITIAL_PROGRESS_PERCENT)
            }
            .take(MAX_RECOMMENDATIONS)
    }
    private fun buildRecommendations(profile: UserProfile?): List<PracticeCategory> {
        if (profile == null) return defaultRecommendedCategories

        val skills = (profile.technicalSkills + profile.customSkills)
            .map { it.lowercase() }
        val recommendations = mutableListOf<PracticeCategory>()

        if ("kotlin" in skills || profile.targetRole.contains("android", ignoreCase = true)) {
            recommendations += kotlinCategory
        }

        if (
            "jetpack compose" in skills ||
            "compose" in skills ||
            profile.preferredDomain.contains("android", ignoreCase = true)
        ) {
            recommendations += composeCategory
        }

        if ("firebase" in skills) {
            recommendations += firebaseCategory
        }

        if (
            "data structures" in skills ||
            "algorithms" in skills ||
            profile.targetRole.contains("software", ignoreCase = true)
        ) {
            recommendations += dsaCategory
        }

        if (profile.targetRole.contains("backend", ignoreCase = true)) {
            recommendations += databaseCategory
        }

        if (profile.softSkills.isNotEmpty()) {
            recommendations += behavioralCategory
        }

        return (recommendations + defaultRecommendedCategories)
            .distinctBy { it.id }

    }

    private companion object {

        const val MAX_RECOMMENDATIONS = 10
        const val INITIAL_PROGRESS_PERCENT = 0
        const val TAG = "PracticeRecommendations"

        val kotlinCategory = PracticeCategory(
            id = "kotlin",
            title = "Kotlin Interview Questions",
            description = "Syntax, collections, OOPs, null safety, and more",
            iconName = "kotlin",
            priority = PracticePriority.High,
            progressPercent = 65
        )

        val composeCategory = PracticeCategory(
            id = "jetpack_compose",
            title = "Jetpack Compose",
            description = "UI, state, navigation, layouts, and theming",
            iconName = "compose",
            priority = PracticePriority.Medium,
            progressPercent = 35
        )

        val firebaseCategory = PracticeCategory(
            id = "firebase",
            title = "Firebase",
            description = "Auth, Firestore, storage, rules, and app backend",
            iconName = "firebase",
            priority = PracticePriority.Medium,
            progressPercent = 45
        )

        val dsaCategory = PracticeCategory(
            id = "dsa",
            title = "DSA Questions",
            description = "Arrays, strings, recursion, trees, graphs, and DP",
            iconName = "dsa",
            priority = PracticePriority.High,
            progressPercent = 30
        )

        val databaseCategory = PracticeCategory(
            id = "database",
            title = "Database",
            description = "SQL, normalization, indexing, transactions, and queries",
            iconName = "database",
            priority = PracticePriority.Medium,
            progressPercent = 25
        )

        val behavioralCategory = PracticeCategory(
            id = "behavioral",
            title = "Behavioral",
            description = "Communication, teamwork, leadership, and HR answers",
            iconName = "behavioral",
            priority = PracticePriority.Low,
            progressPercent = 20
        )

        val defaultRecommendedCategories = listOf(
            kotlinCategory,
            composeCategory,
            dsaCategory,
            behavioralCategory
        )

        val recommendationCatalog = listOf(
            kotlinCategory,
            composeCategory,
            firebaseCategory,
            dsaCategory,
            databaseCategory,
            behavioralCategory
        )

        val exploreCategories = listOf(
            dsaCategory,
            PracticeCategory("system_design", "System Design", "Scalable systems, APIs, caching, and architecture", "system_design"),
            PracticeCategory("os", "Operating System", "Processes, threads, memory, scheduling, and deadlocks", "os"),
            databaseCategory,
            PracticeCategory("networking", "Networking", "HTTP, TCP/IP, DNS, REST, and security basics", "networking"),
            PracticeCategory("oops", "OOP", "Classes, inheritance, polymorphism, abstraction, and SOLID", "oops"),
            PracticeCategory("git", "Git", "Version control, branching, merging, rebasing, and GitHub", "git"),
            behavioralCategory
        )

        val topicMap = mapOf(
            "kotlin" to listOf(
                PracticeTopic("kotlin_basics", "kotlin", "Kotlin Basics", "Core Kotlin interview questions", PracticeDifficulty.Beginner, 20, 20, 13),
                PracticeTopic("kotlin_oops", "kotlin", "OOPs in Kotlin", "Classes, objects, inheritance, and interfaces", PracticeDifficulty.Intermediate, 25, 25, 15),
                PracticeTopic("kotlin_coroutines", "kotlin", "Kotlin Coroutines", "Suspend, scopes, flows, and dispatchers", PracticeDifficulty.Advanced, 30, 20, 11)
            ),
            "jetpack_compose" to listOf(
                PracticeTopic("compose_state", "jetpack_compose", "Compose State", "State, recomposition, and state hoisting", PracticeDifficulty.Intermediate, 25, 18, 6),
                PracticeTopic("compose_navigation", "jetpack_compose", "Compose Navigation", "Routes, arguments, back stack, and nested graphs", PracticeDifficulty.Intermediate, 20, 15, 5)
            ),
            "dsa" to listOf(
                PracticeTopic("arrays", "dsa", "Arrays and Strings", "Common DSA interview patterns", PracticeDifficulty.Beginner, 25, 30, 8),
                PracticeTopic("trees", "dsa", "Trees and Graphs", "Traversal and graph problem solving", PracticeDifficulty.Advanced, 35, 24, 4)
            )
        )

        val questionMap = mapOf(
            "kotlin_basics" to listOf(
                PracticeQuestion(
                    id = "kotlin_q1",
                    topicId = "kotlin_basics",
                    categoryId = "kotlin",
                    question = "What is the main difference between var and val in Kotlin?",
                    questionType = PracticeQuestionType.MultipleChoice,
                    difficulty = PracticeDifficulty.Beginner,
                    expectedAnswer = "val is read-only after assignment, while var can be reassigned.",
                    options = listOf(
                        "var is used for functions and val is used for variables.",
                        "var can be reassigned while val is read-only.",
                        "val is used for inheritance and var is used for polymorphism.",
                        "There is no difference between var and val."
                    ),
                    hints = listOf("Think about mutability", "One keyword allows reassignment"),
                    tags = listOf("kotlin", "basics")
                ),
                PracticeQuestion(
                    id = "kotlin_q2",
                    topicId = "kotlin_basics",
                    categoryId = "kotlin",
                    question = "What is null safety in Kotlin?",
                    questionType = PracticeQuestionType.Text,
                    difficulty = PracticeDifficulty.Beginner,
                    expectedAnswer = "Null safety helps prevent null pointer exceptions using nullable and non-nullable types.",
                    hints = listOf("Think about ? and !! operators"),
                    tags = listOf("kotlin", "null-safety")
                )
            ),
            "compose_state" to listOf(
                PracticeQuestion(
                    id = "compose_q1",
                    topicId = "compose_state",
                    categoryId = "jetpack_compose",
                    question = "What is state hoisting in Jetpack Compose?",
                    questionType = PracticeQuestionType.Text,
                    difficulty = PracticeDifficulty.Intermediate,
                    expectedAnswer = "State hoisting means moving state to a caller composable so child composables become reusable and stateless.",
                    hints = listOf("Think about value and onValueChange"),
                    tags = listOf("compose", "state")
                )
            )
        )
    }
}