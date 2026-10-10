package com.example.preppilot.presentation.navigation

import android.net.Uri
import com.example.preppilot.presentation.interview.InterviewReadyUiState
import com.example.preppilot.presentation.interview.InterviewSetupUiState

sealed class PrepPilotRoute(val route: String) {
    data object Onboarding: PrepPilotRoute("onboarding")

    data object Login : PrepPilotRoute("login")
    data object Signup : PrepPilotRoute("signup")

    data object PhoneAuth : PrepPilotRoute("phone_auth")

    data object PhoneOtp: PrepPilotRoute("phone_otp/{verificationId}/{phoneNumber}"){
        const val VERIFICATION_ID_ARG = "verificationId"
        const val PHONE_NUMBER_ARG = "phoneNumber"

        fun createRoute(
            verificationId: String,
            phoneNumber: String
        ): String {
            return "phone_otp/${Uri.encode(verificationId)}/${Uri.encode(phoneNumber)}"
        }
    }
    data object Dashboard : PrepPilotRoute("dashboard")

    data object Practice : PrepPilotRoute("practice")
    data object PracticeCategoryOverview : PrepPilotRoute(
        "practice_category/{categoryId}/{categoryTitle}/{categoryDescription}/" +
                "{priority}/{recommendationReason}/{isAiRecommendation}"
    ) {
        const val CATEGORY_ID_ARG = "categoryId"
        const val CATEGORY_TITLE_ARG = "categoryTitle"
        const val CATEGORY_DESCRIPTION_ARG = "categoryDescription"
        const val PRIORITY_ARG = "priority"
        const val RECOMMENDATION_REASON_ARG = "recommendationReason"
        const val IS_AI_RECOMMENDATION_ARG = "isAiRecommendation"

        fun createRoute(
            categoryId: String,
            categoryTitle: String,
            categoryDescription: String = "",
            priority: String = "Medium",
            recommendationReason: String = "",
            isAiRecommendation: Boolean = false
        ): String {
            return "practice_category/" +
                    "${Uri.encode(categoryId)}/" +
                    "${Uri.encode(categoryTitle)}/" +
                    "${Uri.encode(categoryDescription)}/" +
                    "${Uri.encode(priority)}/" +
                    "${Uri.encode(recommendationReason)}/" +
                    isAiRecommendation
        }
    }

    data object PracticeSessionSummary :
        PrepPilotRoute("practice_session_summary/{topicId}") {

        const val TOPIC_ID_ARG = "topicId"

        fun createRoute(topicId: String): String {
            return "practice_session_summary/${Uri.encode(topicId)}"
        }
    }
    data object PracticeTopicQuestions :
        PrepPilotRoute("practice_topic_questions/{topicId}/{topicTitle}") {

        const val TOPIC_ID_ARG = "topicId"
        const val TOPIC_TITLE_ARG = "topicTitle"

        fun createRoute(
            topicId: String,
            topicTitle: String
        ): String {
            return "practice_topic_questions/${Uri.encode(topicId)}/${Uri.encode(topicTitle)}"
        }
    }

    data object PracticeQuestionDetail :
        PrepPilotRoute("practice_question_detail/{topicId}/{questionId}") {

        const val TOPIC_ID_ARG = "topicId"
        const val QUESTION_ID_ARG = "questionId"

        fun createRoute(
            topicId: String,
            questionId: String
        ): String {
            return "practice_question_detail/${Uri.encode(topicId)}/${Uri.encode(questionId)}"
        }
    }

    data object PracticeAnswerEvaluation :
        PrepPilotRoute("practice_answer_evaluation/{topicId}/{questionId}") {

        const val TOPIC_ID_ARG = "topicId"
        const val QUESTION_ID_ARG = "questionId"

        fun createRoute(
            topicId: String,
            questionId: String
        ): String {
            return "practice_answer_evaluation/${Uri.encode(topicId)}/${Uri.encode(questionId)}"
        }
    }

    data object PracticeAnswerFeedback :
        PrepPilotRoute("practice_answer_feedback/{topicId}/{questionId}") {

        const val TOPIC_ID_ARG = "topicId"
        const val QUESTION_ID_ARG = "questionId"

        fun createRoute(
            topicId: String,
            questionId: String
        ): String {
            return "practice_answer_feedback/${Uri.encode(topicId)}/${Uri.encode(questionId)}"
        }
    }

    data object Interview : PrepPilotRoute("interview")
    data object InterviewSetup: PrepPilotRoute("interview_setup/{interviewType}"){
        const val INTERVIEW_TYPE_ARG = "interviewType"
        fun createRoute(interviewType: String): String {
            return "interview_setup/${Uri.encode(interviewType)}"
        }
    }
    data object InterviewReady :
        PrepPilotRoute(
            "interview_ready/{interviewType}/{targetRole}/{difficulty}/" +
                    "{questionCount}/{focusAreas}/{answerMode}/{duration}/{saveSession}"
        ){

        const val INTERVIEW_TYPE_ARG = "interviewType"
        const val TARGET_ROLE_ARG = "targetRole"
        const val DIFFICULTY_ARG = "difficulty"
        const val QUESTION_COUNT_ARG = "questionCount"
        const val FOCUS_AREAS_ARG = "focusAreas"
        const val ANSWER_MODE_ARG = "answerMode"
        const val DURATION_ARG = "duration"
        const val SAVE_SESSION_ARG = "saveSession"

        fun createRoute(setup: InterviewSetupUiState): String {
            return "interview_ready/" +
                    "${Uri.encode(setup.interviewType.name)}/" +
                    "${Uri.encode(setup.targetJobRole)}/" +
                    "${Uri.encode(setup.difficulty.name)}/" +
                    "${setup.questionCount}/" +
                    "${Uri.encode(setup.selectedFocusAreas.joinToString("|"))}/" +
                    "${Uri.encode(setup.answerMode.name)}/" +
                    "${setup.durationMinutes}/" +
                    "${setup.saveSession}"
        }
    }

    data object InterviewLive:
        PrepPilotRoute(
            "interview_live/{interviewType}/{targetRole}/" +
                    "{questionCount}/{answerMode}/{duration}"
        ) {

        const val INTERVIEW_TYPE_ARG = "interviewType"
        const val TARGET_ROLE_ARG = "targetRole"
        const val QUESTION_COUNT_ARG = "questionCount"
        const val ANSWER_MODE_ARG = "answerMode"
        const val DURATION_ARG = "duration"

        fun createRoute(readyState: InterviewReadyUiState): String {
            return "interview_live/" +
                    "${Uri.encode(readyState.interviewType.name)}/" +
                    "${Uri.encode(readyState.targetJobRole)}/" +
                    "${readyState.questionCount}/" +
                    "${Uri.encode(readyState.answerMode.name)}/" +
                    "${readyState.durationMinutes}"
        }
    }
    data object InterviewAnalysis : PrepPilotRoute("interview_analysis")

    data object InterviewRedirect : PrepPilotRoute("interview_redirect")
    data object InterviewSummary : PrepPilotRoute("interview_summary")
    data object Reports : PrepPilotRoute("reports")
    data object Explore : PrepPilotRoute("explore")
    data object Profile : PrepPilotRoute("profile")

    data object ProfileSetupGraph : PrepPilotRoute("profile_setup_graph")

    data object ProfileSetup : PrepPilotRoute("profile_setup")
    data object ProfileSetupManualBasicInfo : PrepPilotRoute("profile_setup_manual_basic_info")
    data object ProfileSetupManualSkills : PrepPilotRoute("profile_setup_manual_skills")
    data object ProfileSetupManualTargetRole : PrepPilotRoute("profile_setup_manual_target_role")
    data object ProfileSetupManualResumeDetails : PrepPilotRoute("profile_setup_manual_resume_details")

    data object ProfileSetupReviewConfirmation : PrepPilotRoute("profile_setup_review_confirmation")


}