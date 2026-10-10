package com.example.preppilot.presentation

import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.preppilot.R
import com.example.preppilot.presentation.auth.AuthDestination
import com.example.preppilot.presentation.auth.AuthViewModel
import com.example.preppilot.presentation.auth.LoginRoute
import com.example.preppilot.presentation.auth.PhoneAuthRoute
import com.example.preppilot.presentation.auth.PhoneOtpRoute
import com.example.preppilot.presentation.auth.SignupRoute
import com.example.preppilot.presentation.components.PrepPilotBottomBar
import com.example.preppilot.presentation.dashboard.DashboardRoute
import com.example.preppilot.domain.model.dashboard.DashboardTab
import com.example.preppilot.presentation.explore.ExploreRoute
import com.example.preppilot.presentation.interview.InterviewAnalysisRoute
import com.example.preppilot.presentation.interview.InterviewReadyRoute
import com.example.preppilot.presentation.interview.InterviewRedirectRoute
import com.example.preppilot.presentation.interview.InterviewRoute
import com.example.preppilot.presentation.interview.InterviewSetupRoute
import com.example.preppilot.presentation.interview.InterviewSummaryRoute
import com.example.preppilot.presentation.interview.LiveTextInterviewRoute
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import com.example.preppilot.presentation.onboarding.OnboardingRoute
import com.example.preppilot.presentation.practice.AnswerEvaluationRoute
import com.example.preppilot.presentation.practice.PracticeCategoryOverviewRoute
import com.example.preppilot.presentation.practice.PracticeFeedbackRoute
import com.example.preppilot.presentation.practice.PracticeRoute
import com.example.preppilot.presentation.practice.PracticeSessionSummaryRoute
import com.example.preppilot.presentation.practice.QuestionDetailRoute
import com.example.preppilot.presentation.practice.TopicQuestionsListRoute
import com.example.preppilot.presentation.profile.ProfileRoute
import com.example.preppilot.presentation.profile.setup.ProfileSetupRoute
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel
import com.example.preppilot.presentation.profile.setup.manual.info.ManualBasicInfoRoute
import com.example.preppilot.presentation.profile.setup.manual.resumeDetails.ManualResumeDetailsRoute
import com.example.preppilot.presentation.profile.setup.manual.review.ReviewConfirmationRoute
import com.example.preppilot.presentation.profile.setup.manual.skill.ManualSkillsRoute
import com.example.preppilot.presentation.profile.setup.manual.target.ManualTargetRoleRoute
import com.example.preppilot.presentation.reports.ReportsRoute
import com.example.preppilot.presentation.session.SessionUiState
import com.example.preppilot.presentation.session.SessionViewModel

@Composable
fun PrepPilotApp(
    sessionViewModel: SessionViewModel = hiltViewModel()
) {
    val sessionUiState by sessionViewModel.uiState.collectAsState()

    when (sessionUiState) {
        SessionUiState.Loading -> {
            PrepPilotSplashScreen()
        }
        SessionUiState.ProfileCompleted -> {
            PrepPilotNavGraph(
                startDestination = PrepPilotRoute.Dashboard.route,
                onLogout = sessionViewModel::logout,
                onProfileSaved = sessionViewModel::refreshSession,
                onAuthSuccess = sessionViewModel::refreshSession
            )
        }
        SessionUiState.ProfileIncomplete -> {
            PrepPilotNavGraph(
                startDestination = PrepPilotRoute.ProfileSetupGraph.route,
                onLogout = sessionViewModel::logout,
                onProfileSaved = sessionViewModel::refreshSession,
                onAuthSuccess = sessionViewModel::refreshSession
            )
        }
        SessionUiState.Unauthenticated -> {
            PrepPilotNavGraph(
                startDestination = PrepPilotRoute.Onboarding.route,
                onLogout = sessionViewModel::logout,
                onProfileSaved = sessionViewModel::refreshSession,
                onAuthSuccess = sessionViewModel::refreshSession
            )
        }
    }
}

@Composable
private fun PrepPilotSplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.preppilot_logo),
                contentDescription = "PrepPilot Logo",
                modifier = Modifier.size(120.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Preparing your journey...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PrepPilotNavGraph(
    startDestination: String,
    onLogout: () -> Unit,
    onProfileSaved: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val selectedTab = currentRoute.toTopLevelDashboardTab()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            selectedTab?.let { tab ->
                PrepPilotBottomBar(
                    selectedTab = tab,
                    onTabClick = { selectedTab ->
                        navController.navigateDashboardTab(selectedTab)
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(250, easing = EaseOut)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(250, easing = EaseOut)
                )
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(250, easing = EaseOut)
                )
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(250, easing = EaseOut)
                )
            }
        ) {
            composable(PrepPilotRoute.Onboarding.route) {
                OnboardingRoute(
                    onCreateAccount = {
                        navController.navigate(PrepPilotRoute.Signup.route) {
                            popUpTo(PrepPilotRoute.Onboarding.route) {
                                inclusive = true
                            }
                        }
                    },
                    onLoginClick = {
                        navController.navigate(PrepPilotRoute.Login.route) {
                            popUpTo(PrepPilotRoute.Onboarding.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(PrepPilotRoute.Login.route) {
                LoginRoute(
                    onLoginSuccess = { destination ->
                        onAuthSuccess()
                        navController.navigateAfterAuthSuccess(
                            destination = destination,
                            popUpRoute = PrepPilotRoute.Login.route
                        )
                    },
                    onSignupClick = {
                        navController.navigate(PrepPilotRoute.Signup.route)
                    },
                    onPhoneClick = {
                        navController.navigate(PrepPilotRoute.PhoneAuth.route)
                    }
                )
            }

            composable(PrepPilotRoute.Signup.route) {
                SignupRoute(
                    onSignupSuccess = { destination ->
                        onAuthSuccess()
                        navController.navigateAfterAuthSuccess(
                            destination = destination,
                            popUpRoute = PrepPilotRoute.Signup.route
                        )
                    },
                    onLoginClick = {
                        navController.navigate(PrepPilotRoute.Login.route) {
                            popUpTo(PrepPilotRoute.Signup.route) {
                                inclusive = true
                            }
                        }
                    },
                    onPhoneClick = {
                        navController.navigate(PrepPilotRoute.PhoneAuth.route)
                    }
                )
            }

            composable(PrepPilotRoute.PhoneAuth.route) {
                PhoneAuthRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onOtpSent = { verificationId, phoneNumber ->
                        navController.navigate(
                            PrepPilotRoute.PhoneOtp.createRoute(
                                verificationId = verificationId,
                                phoneNumber = phoneNumber
                            )
                        )
                    },
                    onEmailClick = {
                        navController.navigate(PrepPilotRoute.Login.route) {
                            launchSingleTop = true
                        }
                    },
                    onSignupClick = {
                        navController.navigate(PrepPilotRoute.Signup.route) {
                            launchSingleTop = true
                        }
                    },
                    onVerificationSuccess = { destination ->
                        onAuthSuccess()
                        navController.navigateAfterAuthSuccess(
                            destination = destination,
                            popUpRoute = PrepPilotRoute.PhoneAuth.route
                        )
                    }
                )
            }

            composable(
                route = PrepPilotRoute.PhoneOtp.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.PhoneOtp.VERIFICATION_ID_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PhoneOtp.PHONE_NUMBER_ARG) {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val verificationId = backStackEntry.arguments
                    ?.getString(PrepPilotRoute.PhoneOtp.VERIFICATION_ID_ARG)
                    .orEmpty()
                val phoneNumber = backStackEntry.arguments
                    ?.getString(PrepPilotRoute.PhoneOtp.PHONE_NUMBER_ARG)
                    .orEmpty()
                val phoneAuthEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(PrepPilotRoute.PhoneAuth.route)
                }

                val authViewModel: AuthViewModel = hiltViewModel(phoneAuthEntry)

                PhoneOtpRoute(
                    verificationId = verificationId,
                    phoneNumber = phoneNumber,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onEditPhoneClick =  {
                       navController.popBackStack(PrepPilotRoute.PhoneAuth.route, inclusive = false)
                    },
                    onVerificationSuccess = { destination ->
                        onAuthSuccess()
                        navController.navigateAfterAuthSuccess(
                            destination = destination,
                            popUpRoute = PrepPilotRoute.PhoneAuth.route
                        )
                    },
                    viewModel = authViewModel
                )
            }

            composable(PrepPilotRoute.Dashboard.route) {
                DashboardRoute(
                    onStartInterviewClick = {
                        navController.navigateDashboardDestination(PrepPilotRoute.Interview.route)
                    },
                    onExplorePracticeClick = {
                        navController.navigateDashboardDestination(PrepPilotRoute.Practice.route)
                    },
                    onViewAllProgressClick = {
                        navController.navigateDashboardDestination(PrepPilotRoute.Reports.route)
                    },
                    onViewAllTipsClick = {
                        navController.navigateDashboardDestination(PrepPilotRoute.Explore.route)
                    },
                    onViewAllReportsClick = {
                        navController.navigateDashboardDestination(PrepPilotRoute.Reports.route)
                    },
                    onViewSkillDetailsClick = {
                        navController.navigateDashboardDestination(PrepPilotRoute.Reports.route)
                    },
                    onViewWeakTopicsClick = {
                        navController.navigateDashboardDestination(PrepPilotRoute.Reports.route)
                    },
                    onNotificationClick = {
                        // Notifications module will be added after dashboard core flows.
                    },
                    onProfileClick = {
                        navController.navigateDashboardDestination(PrepPilotRoute.Profile.route)
                    },
                    onLogoutClick = onLogout
                )
            }

            composable(PrepPilotRoute.Practice.route) {
                PracticeRoute(
                    onRecommendationClick = { recommendation ->
                        navController.navigate(
                            PrepPilotRoute.PracticeCategoryOverview.createRoute(
                                categoryId = recommendation.id,
                                categoryTitle = recommendation.title,
                                categoryDescription = recommendation.subtitle,
                                priority = recommendation.priority.name,
                                recommendationReason = recommendation.recommendationReason,
                                isAiRecommendation = recommendation.isAiRecommendation
                            )
                        )
                    },
                    onPracticeModeClick = { mode ->
                        navController.navigate(
                            PrepPilotRoute.PracticeCategoryOverview.createRoute(
                                categoryId = mode.id,
                                categoryTitle = mode.title
                            )
                        )
                    },
                    onExploreInterviewsClick = {
                        navController.navigate(PrepPilotRoute.Interview.route)
                    },
                )
            }

            composable(
                route = PrepPilotRoute.PracticeCategoryOverview.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.PracticeCategoryOverview.CATEGORY_ID_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeCategoryOverview.CATEGORY_TITLE_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeCategoryOverview.CATEGORY_DESCRIPTION_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeCategoryOverview.PRIORITY_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeCategoryOverview.RECOMMENDATION_REASON_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeCategoryOverview.IS_AI_RECOMMENDATION_ARG) {
                        type = NavType.BoolType
                    }
                )
            ) {
                PracticeCategoryOverviewRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onTopicClick = { topic ->
                        navController.navigate(
                            PrepPilotRoute.PracticeTopicQuestions.createRoute(
                                topicId = topic.id,
                                topicTitle = topic.title
                            )
                        )
                    }
                )
            }

            composable(
                route = PrepPilotRoute.PracticeTopicQuestions.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.PracticeTopicQuestions.TOPIC_ID_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeTopicQuestions.TOPIC_TITLE_ARG) {
                        type = NavType.StringType
                    }
                )
            ) {
                TopicQuestionsListRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onQuestionClick = { question ->
                        navController.navigate(
                            PrepPilotRoute.PracticeQuestionDetail.createRoute(
                                topicId = question.topicId,
                                questionId = question.id
                            )
                        )
                    }
                )
            }
            composable(
                route = PrepPilotRoute.PracticeQuestionDetail.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.PracticeQuestionDetail.TOPIC_ID_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeQuestionDetail.QUESTION_ID_ARG) {
                        type = NavType.StringType
                    }
                )
            ) {
                QuestionDetailRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAnswerSubmitted = { question, _ ->
                        navController.navigate(
                            PrepPilotRoute.PracticeAnswerEvaluation.createRoute(
                                topicId = question.topicId,
                                questionId = question.id
                            )
                        )
                    }
                )
            }

            composable(
                route = PrepPilotRoute.PracticeAnswerEvaluation.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.PracticeAnswerEvaluation.TOPIC_ID_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeAnswerEvaluation.QUESTION_ID_ARG) {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val topicId = backStackEntry.arguments
                    ?.getString(PrepPilotRoute.PracticeAnswerEvaluation.TOPIC_ID_ARG)
                    .orEmpty()

                val questionId = backStackEntry.arguments
                    ?.getString(PrepPilotRoute.PracticeAnswerEvaluation.QUESTION_ID_ARG)
                    .orEmpty()

                AnswerEvaluationRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onFeedbackClick = {
                        navController.navigate(
                            PrepPilotRoute.PracticeAnswerFeedback.createRoute(
                                topicId = topicId,
                                questionId = questionId
                            )
                        )
                    }
                )
            }

            composable(
                route = PrepPilotRoute.PracticeAnswerFeedback.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.PracticeAnswerFeedback.TOPIC_ID_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.PracticeAnswerFeedback.QUESTION_ID_ARG) {
                        type = NavType.StringType
                    }
                )
            ) {
                PracticeFeedbackRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNextQuestionClick = { feedback ->
                        val nextQuestionId = feedback.nextQuestionId

                        if (nextQuestionId != null) {
                            navController.navigate(
                                PrepPilotRoute.PracticeQuestionDetail.createRoute(
                                    topicId = feedback.topicId,
                                    questionId = nextQuestionId
                                )
                            ) {
                                popUpTo(PrepPilotRoute.PracticeTopicQuestions.route) {
                                    inclusive = false
                                }
                            }
                        } else {
                            navController.navigate(
                                PrepPilotRoute.PracticeSessionSummary.createRoute(
                                    topicId = feedback.topicId
                                )
                            ) {
                                popUpTo(PrepPilotRoute.PracticeTopicQuestions.route) {
                                    inclusive = false
                                }
                            }
                        }
                    },
                    onViewNotesClick = {
                        // Notes feature will be added later.
                    }
                )
            }

            composable(
                route = PrepPilotRoute.PracticeSessionSummary.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.PracticeSessionSummary.TOPIC_ID_ARG) {
                        type = NavType.StringType
                    }
                )
            ) {
                PracticeSessionSummaryRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onBackToPracticeClick = {
                        navController.navigate(PrepPilotRoute.Practice.route) {
                            popUpTo(PrepPilotRoute.Practice.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(PrepPilotRoute.Interview.route) {
                InterviewRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onTypeSelected = { type ->
                        navController.navigate(
                            PrepPilotRoute.InterviewSetup.createRoute(type.name)
                        )
                    }
                )
            }

            composable(
                route = PrepPilotRoute.InterviewSetup.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.InterviewSetup.INTERVIEW_TYPE_ARG) {
                        type = NavType.StringType
                    }
                )
            ) {
                InterviewSetupRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onContinueClick = { setup ->
                        navController.navigate(
                            PrepPilotRoute.InterviewReady.createRoute(setup)
                        )
                    }
                )
            }

            composable(
                route = PrepPilotRoute.InterviewReady.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.InterviewReady.INTERVIEW_TYPE_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.InterviewReady.TARGET_ROLE_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.InterviewReady.DIFFICULTY_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.InterviewReady.QUESTION_COUNT_ARG) {
                        type = NavType.IntType
                    },
                    navArgument(PrepPilotRoute.InterviewReady.FOCUS_AREAS_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.InterviewReady.ANSWER_MODE_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.InterviewReady.DURATION_ARG) {
                        type = NavType.IntType
                    },
                    navArgument(PrepPilotRoute.InterviewReady.SAVE_SESSION_ARG) {
                        type = NavType.BoolType
                    }
                )
            ) {
                InterviewReadyRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onStartInterviewClick = { readyState ->
                        navController.navigate(
                            PrepPilotRoute.InterviewLive.createRoute(readyState)
                        )
                    }
                )
            }

            composable(
                route = PrepPilotRoute.InterviewLive.route,
                arguments = listOf(
                    navArgument(PrepPilotRoute.InterviewLive.INTERVIEW_TYPE_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.InterviewLive.TARGET_ROLE_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.InterviewLive.QUESTION_COUNT_ARG) {
                        type = NavType.IntType
                    },
                    navArgument(PrepPilotRoute.InterviewLive.ANSWER_MODE_ARG) {
                        type = NavType.StringType
                    },
                    navArgument(PrepPilotRoute.InterviewLive.DURATION_ARG) {
                        type = NavType.IntType
                    }
                )
            ) {
                LiveTextInterviewRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onInterviewComplete = {
                        navController.navigate(PrepPilotRoute.InterviewAnalysis.route) {
                            popUpTo(PrepPilotRoute.InterviewLive.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(PrepPilotRoute.InterviewAnalysis.route) {
                InterviewAnalysisRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAnalysisComplete = {
                        navController.navigate(PrepPilotRoute.InterviewRedirect.route) {
                            popUpTo(PrepPilotRoute.InterviewAnalysis.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(PrepPilotRoute.InterviewRedirect.route) {
                InterviewRedirectRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onRedirectComplete = {
                        navController.navigate(PrepPilotRoute.InterviewSummary.route) {
                            popUpTo(PrepPilotRoute.InterviewRedirect.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(PrepPilotRoute.InterviewSummary.route) {
                InterviewSummaryRoute(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onDetailedFeedbackClick = {
                        // Detailed feedback UI will be added in a later step.
                    },
                    onBackToDashboardClick = {
                        navController.navigateDashboardDestination(
                            PrepPilotRoute.Dashboard.route
                        )
                    }
                )
            }

            composable(PrepPilotRoute.Reports.route) {
                ReportsRoute(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(PrepPilotRoute.Explore.route) {
                ExploreRoute(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(PrepPilotRoute.Profile.route) {
                ProfileRoute(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            navigation(
                route = PrepPilotRoute.ProfileSetupGraph.route,
                startDestination = PrepPilotRoute.ProfileSetup.route
            ) {
                composable(PrepPilotRoute.ProfileSetup.route) { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(PrepPilotRoute.ProfileSetupGraph.route)
                    }

                    val profileSetupViewModel: ProfileSetupViewModel = hiltViewModel(parentEntry)

                    ProfileSetupRoute(
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onEnterManuallyClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualBasicInfo.route)
                        },
                        onResumeAnalyzed = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualBasicInfo.route)
                        },
                        viewModel = profileSetupViewModel
                    )
                }

                composable(PrepPilotRoute.ProfileSetupManualBasicInfo.route) { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(PrepPilotRoute.ProfileSetupGraph.route)
                    }
                    val profileSetupViewModel: ProfileSetupViewModel = hiltViewModel(parentEntry)

                    ManualBasicInfoRoute(
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onNextClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualSkills.route)
                        },
                        viewModel = profileSetupViewModel
                    )
                }

                composable(PrepPilotRoute.ProfileSetupManualSkills.route) { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(PrepPilotRoute.ProfileSetupGraph.route)
                    }
                    val profileSetupViewModel: ProfileSetupViewModel = hiltViewModel(parentEntry)

                    ManualSkillsRoute(
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onNextClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualTargetRole.route)
                        },
                        viewModel = profileSetupViewModel
                    )
                }

                composable(PrepPilotRoute.ProfileSetupManualTargetRole.route) { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(PrepPilotRoute.ProfileSetupGraph.route)
                    }
                    val profileSetupViewModel: ProfileSetupViewModel = hiltViewModel(parentEntry)

                    ManualTargetRoleRoute(
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onNextClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualResumeDetails.route)
                        },
                        viewModel = profileSetupViewModel
                    )
                }

                composable(PrepPilotRoute.ProfileSetupManualResumeDetails.route) { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(PrepPilotRoute.ProfileSetupGraph.route)
                    }
                    val profileSetupViewModel: ProfileSetupViewModel = hiltViewModel(parentEntry)

                    ManualResumeDetailsRoute(
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onNextClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupReviewConfirmation.route)
                        },
                        viewModel = profileSetupViewModel
                    )
                }

                composable(PrepPilotRoute.ProfileSetupReviewConfirmation.route) { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry(PrepPilotRoute.ProfileSetupGraph.route)
                    }
                    val profileSetupViewModel: ProfileSetupViewModel = hiltViewModel(parentEntry)

                    ReviewConfirmationRoute(
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onEditBasicInfoClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualBasicInfo.route) {
                                launchSingleTop = true
                            }
                        },
                        onEditSkillsClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualSkills.route) {
                                launchSingleTop = true
                            }
                        },
                        onEditTargetRoleClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualTargetRole.route) {
                                launchSingleTop = true
                            }
                        },
                        onEditResumeDetailsClick = {
                            navController.navigate(PrepPilotRoute.ProfileSetupManualResumeDetails.route) {
                                launchSingleTop = true
                            }
                        },
                        onProfileSaved = {
                            onProfileSaved()
                            navController.navigate(PrepPilotRoute.Dashboard.route) {
                                popUpTo(PrepPilotRoute.ProfileSetupGraph.route) {
                                    inclusive = true
                                }
                            }
                        },
                        viewModel = profileSetupViewModel
                    )
                }
            }
        }
    }
}

private fun String?.toTopLevelDashboardTab(): DashboardTab? {
    return when (this) {
        PrepPilotRoute.Dashboard.route -> DashboardTab.Home
        PrepPilotRoute.Practice.route -> DashboardTab.Practice
        PrepPilotRoute.Reports.route -> DashboardTab.Reports
        PrepPilotRoute.Explore.route -> DashboardTab.Explore
        PrepPilotRoute.Profile.route -> DashboardTab.Profile
        else -> null
    }
}

private fun DashboardTab.toRoute(): String {
    return when (this) {
        DashboardTab.Home -> PrepPilotRoute.Dashboard.route
        DashboardTab.Practice -> PrepPilotRoute.Practice.route
        DashboardTab.Reports -> PrepPilotRoute.Reports.route
        DashboardTab.Explore -> PrepPilotRoute.Explore.route
        DashboardTab.Profile -> PrepPilotRoute.Profile.route
    }
}

private fun NavHostController.navigateDashboardTab(tab: DashboardTab) {
    navigateDashboardDestination(tab.toRoute())
}

private fun NavHostController.navigateDashboardDestination(route: String) {
    if (currentDestination?.route == route) return

    navigate(route) {
        launchSingleTop = true
        restoreState = true
        popUpTo(PrepPilotRoute.Dashboard.route) {
            saveState = true
        }
    }
}

private fun NavHostController.navigateAfterAuthSuccess(
    destination: AuthDestination,
    popUpRoute: String
) {
    navigate(destination.route) {
        launchSingleTop = true
        popUpTo(popUpRoute) {
            inclusive = true
        }
    }
}


private val AuthDestination.route: String
    get() = when (this) {
        AuthDestination.Dashboard -> PrepPilotRoute.Dashboard.route
        AuthDestination.ProfileSetup -> PrepPilotRoute.ProfileSetupGraph.route
    }
