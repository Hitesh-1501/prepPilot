package com.example.preppilot.data.repository

import com.example.preppilot.domain.model.practice.PracticeDifficulty
import com.example.preppilot.domain.model.practice.PracticeQuestion
import com.example.preppilot.domain.model.practice.PracticeQuestionCacheBundle
import com.example.preppilot.domain.model.practice.PracticeQuestionProgress
import com.example.preppilot.domain.model.practice.PracticeQuestionStatus
import com.example.preppilot.domain.model.practice.PracticeQuestionType
import com.example.preppilot.domain.repository.practice.PracticeQuestionCacheRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebasePracticeQuestionCacheRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : PracticeQuestionCacheRepository {

    override suspend fun getQuestionBundle(
        userId: String,
        topicId: String
    ): Result<PracticeQuestionCacheBundle?> = runCatching {

        val document = questionDocument(
            userId = userId,
            topicId = topicId
        ).get().await()

        if (!document.exists()) {
            return@runCatching null
        }

        if (document.getBoolean(REFRESH_REQUIRED_FIELD) == true) {
            return@runCatching null
        }

        document.toPracticeQuestionCacheBundle()
    }

    override suspend fun saveQuestionBundle(bundle: PracticeQuestionCacheBundle):
            Result<Unit> = runCatching{
        require(bundle.userId.isNotBlank()) {
            "User session not found."
        }

        require(bundle.topicId.isNotBlank()) {
            "Topic ID is required."
        }

        require(bundle.questions.isNotEmpty()) {
            "At least one practice question is required."
        }
        val currentTime = System.currentTimeMillis()

        val questionsWithTimestamps = bundle.questions.map { question ->
            question.copy(
                createdAt = question.createdAt
                    .takeIf { it > 0L }
                    ?:currentTime,
                updatedAt = currentTime
            )
        }

        val bundleToSave = bundle.copy(
            questions = questionsWithTimestamps,
            generatedAt = bundle.generatedAt
                .takeIf { it > 0L }
                ?: currentTime,
            updatedAt = currentTime,
            refreshRequired = false
        )
        questionDocument(
            userId = bundleToSave.userId,
            topicId = bundleToSave.topicId
        )
            .set(
                bundleToSave.toFirestoreMap(),
                SetOptions.merge()
            )
            .await()
    }

    override suspend fun updateQuestions(
        userId: String,
        topicId: String,
        questions: List<PracticeQuestion>
    ): Result<Unit>  = runCatching{

        require(userId.isNotBlank()) {
            "User session not found."
        }

        require(topicId.isNotBlank()) {
            "Topic ID is required."
        }
        val currentTime = System.currentTimeMillis()
        questionDocument(
            userId = userId,
            topicId = topicId
        )
            .set(
                mapOf(
                    QUESTIONS_FIELD to questions.map { question ->
                        question.copy(updatedAt = currentTime)
                            .toFirestoreMap()
                    },
                    UPDATED_AT_FIELD to currentTime
                ),
                SetOptions.merge()
            )
            .await()

    }

    override suspend fun invalidateQuestionBundle(
        userId: String,
        topicId: String
    ): Result<Unit> = runCatching {
        questionDocument(
            userId = userId,
            topicId = topicId
        )
            .set(
                mapOf(REFRESH_REQUIRED_FIELD to true),
                SetOptions.merge()
            )
            .await()
    }

    private fun Any?.toStringList(): List<String> {
        return (this as? List<*>)
            ?.mapNotNull { it as? String }
            .orEmpty()
    }

    private fun questionDocument(
        userId: String,
        topicId: String
    ) = firestore
        .collection(USERS_COLLECTION)
        .document(userId)
        .collection(PRACTICE_QUESTIONS_COLLECTION)
        .document(topicId)

    private fun PracticeQuestionCacheBundle.toFirestoreMap():
            Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "topicId" to topicId,
            "topicTitle" to topicTitle,
            "topicDifficulty" to topicDifficulty.name,
            QUESTIONS_FIELD to questions.map {
                it.toFirestoreMap()
            },
            "generatedAt" to generatedAt,
            UPDATED_AT_FIELD to updatedAt,
            REFRESH_REQUIRED_FIELD to refreshRequired
        )
    }

    private fun PracticeQuestion.toFirestoreMap():
            Map<String, Any> {
        val questionMap = mutableMapOf<String, Any>(
            "id" to id,
            "topicId" to topicId,
            "categoryId" to categoryId,
            "question" to question,
            "questionType" to questionType.name,
            "difficulty" to difficulty.name,
            "expectedAnswer" to expectedAnswer,
            "options" to options,
            "hints" to hints,
            "tags" to tags,
            "status" to status.name,
            "createdAt" to createdAt,
            "updatedAt" to updatedAt
        )

        progress?.let { questionProgress ->
            questionMap["progress"] =
                questionProgress.toFirestoreMap()
        }

        return questionMap
    }

    private fun PracticeQuestionProgress.toFirestoreMap():
            Map<String, Any> {
        return mapOf(
            "questionId" to questionId,
            "status" to status.name,
            "selectedOption" to selectedOption,
            "answerText" to answerText,
            "score" to score,
            "feedback" to feedback,
            "answeredAt" to (answeredAt ?: 0L)
        )
    }

    private fun DocumentSnapshot.toPracticeQuestionCacheBundle():
            PracticeQuestionCacheBundle {
        return PracticeQuestionCacheBundle(
            userId = getString("userId").orEmpty(),
            topicId = getString("topicId").orEmpty(),
            topicTitle = getString("topicTitle").orEmpty(),
            topicDifficulty = getString("topicDifficulty")
                .toPracticeDifficulty(),
            questions = get(QUESTIONS_FIELD).toPracticeQuestions(),
            generatedAt = getLong("generatedAt") ?: 0L,
            updatedAt = getLong(UPDATED_AT_FIELD) ?: 0L,
            refreshRequired = getBoolean(
                REFRESH_REQUIRED_FIELD
            ) ?: false
        )
    }

    private fun Any?.toPracticeQuestions():
            List<PracticeQuestion> {
        return (this as? List<*>)
            ?.mapNotNull { it as? Map<*, *> }
            ?.mapNotNull { item ->
                val id = item["id"] as? String
                    ?: return@mapNotNull null

                PracticeQuestion(
                    id = id,
                    topicId = item["topicId"] as? String ?: "",
                    categoryId = item["categoryId"] as? String ?: "",
                    question = item["question"] as? String ?: "",
                    questionType = (
                            item["questionType"] as? String
                            ).toPracticeQuestionType(),
                    difficulty = (
                            item["difficulty"] as? String
                            ).toPracticeDifficulty(),
                    expectedAnswer = item[
                        "expectedAnswer"
                    ] as? String ?: "",
                    options = item["options"].toStringList(),
                    hints = item["hints"].toStringList(),
                    tags = item["tags"].toStringList(),
                    status = (
                            item["status"] as? String
                            ).toPracticeQuestionStatus(),
                    progress = (
                            item["progress"] as? Map<*, *>
                            )?.toPracticeQuestionProgress(),
                    createdAt = (item["createdAt"] as? Number)
                        ?.toLong()
                        ?: 0L,
                    updatedAt = (item["updatedAt"] as? Number)
                        ?.toLong()
                        ?: 0L
                )
            }
            .orEmpty()
    }

    private fun Map<*,*>.toPracticeQuestionProgress():
            PracticeQuestionProgress {

        return PracticeQuestionProgress(
            questionId = this["questionId"] as? String?: "",
            status = (
                    this["status"] as? String
                    ).toPracticeQuestionStatus(),
            selectedOption = this[
                "selectedOption"
            ] as? String ?: "",
            answerText = this[
                "answerText"
            ] as? String ?: "",
            score = (this["score"] as? Number)
                ?.toInt()
                ?: 0,
            feedback = this[
                "feedback"
            ] as? String ?: "",
            answeredAt = (this["answeredAt"] as? Number)
                ?.toLong()
                ?.takeIf { it > 0L }
        )
    }


    private fun String?.toPracticeDifficulty():
            PracticeDifficulty {
        return when (this) {
            PracticeDifficulty.Intermediate.name ->
                PracticeDifficulty.Intermediate

            PracticeDifficulty.Advanced.name ->
                PracticeDifficulty.Advanced

            else -> PracticeDifficulty.Beginner
        }
    }


    private fun String?.toPracticeQuestionType():
            PracticeQuestionType {
        return when (this) {
            PracticeQuestionType.MultipleChoice.name ->
                PracticeQuestionType.MultipleChoice

            PracticeQuestionType.Coding.name ->
                PracticeQuestionType.Coding

            PracticeQuestionType.ScenarioBased.name ->
                PracticeQuestionType.ScenarioBased

            else -> PracticeQuestionType.Text
        }
    }


    private fun String?.toPracticeQuestionStatus(): PracticeQuestionStatus {
        return when (this) {
            PracticeQuestionStatus.InProgress.name ->
                PracticeQuestionStatus.InProgress

            PracticeQuestionStatus.Correct.name ->
                PracticeQuestionStatus.Correct

            PracticeQuestionStatus.Incorrect.name ->
                PracticeQuestionStatus.Incorrect

            else -> PracticeQuestionStatus.Unattempted
        }
    }

    private companion object {
        const val USERS_COLLECTION = "users"
        const val PRACTICE_QUESTIONS_COLLECTION =
            "practiceQuestions"
        const val QUESTIONS_FIELD = "questions"
        const val UPDATED_AT_FIELD = "updatedAt"
        const val REFRESH_REQUIRED_FIELD = "refreshRequired"
    }

}