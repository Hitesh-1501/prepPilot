package com.example.preppilot.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.preppilot.presentation.auth.AuthDestination
import com.example.preppilot.presentation.auth.SignupRoute
import com.example.preppilot.presentation.dashboard.DashboardRoute
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import com.example.preppilot.presentation.onboarding.OnboardingRoute
import com.example.preppilot.presentation.auth.LoginRoute
import com.example.preppilot.presentation.profile.setup.ProfileSetupRoute
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel
import com.example.preppilot.presentation.profile.setup.manual.info.ManualBasicInfoRoute
import com.example.preppilot.presentation.profile.setup.manual.resumeDetails.ManualResumeDetailsRoute
import com.example.preppilot.presentation.profile.setup.manual.review.ReviewConfirmationRoute
import com.example.preppilot.presentation.profile.setup.manual.skill.ManualSkillsRoute
import com.example.preppilot.presentation.profile.setup.manual.target.ManualTargetRoleRoute
import com.example.preppilot.presentation.session.SessionUiState
import com.example.preppilot.presentation.session.SessionViewModel

@Composable
fun PrepPilotApp(
    sessionViewModel: SessionViewModel = hiltViewModel()
) {
    val sessionUiState by sessionViewModel.uiState.collectAsState()

    when(sessionUiState) {
        SessionUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        SessionUiState.ProfileCompleted -> {
            PrepPilotNavGraph(
                startDestination = PrepPilotRoute.Dashboard.route,
                onLogout = sessionViewModel::logout,
                onProfileSaved = sessionViewModel::refreshSession

            )
        }

        SessionUiState.ProfileIncomplete -> {
            PrepPilotNavGraph(
                startDestination = PrepPilotRoute.ProfileSetupGraph.route,
                onLogout = sessionViewModel::logout,
                onProfileSaved = sessionViewModel::refreshSession
            )
        }

        SessionUiState.Unauthenticated -> {
            PrepPilotNavGraph(
                startDestination = PrepPilotRoute.Onboarding.route,
                onLogout = sessionViewModel::logout,
                onProfileSaved = sessionViewModel::refreshSession
            )
        }
    }
}

@Composable
private fun PrepPilotNavGraph(
    startDestination: String,
    onLogout: () -> Unit,
    onProfileSaved: () -> Unit
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = startDestination
    ){
        composable(PrepPilotRoute.Onboarding.route){
            OnboardingRoute(
                onCreateAccount = {
                    navController.navigate(PrepPilotRoute.Signup.route) {
                        popUpTo(PrepPilotRoute.Onboarding.route){
                            inclusive = true
                        }
                    }
                },
                onLoginClick = {
                    navController.navigate(PrepPilotRoute.Login.route) {
                        popUpTo(PrepPilotRoute.Onboarding.route){
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(PrepPilotRoute.Login.route) {
            LoginRoute(
                onLoginSuccess = { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(PrepPilotRoute.Login.route) {
                            inclusive = true
                        }
                    }
                },
                onSignupClick = {
                    navController.navigate(PrepPilotRoute.Signup.route)
                }
            )
        }
        composable(PrepPilotRoute.Signup.route) {
            SignupRoute(
                onSignupSuccess = { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(PrepPilotRoute.Signup.route) {
                            inclusive = true
                        }
                    }
                },
                onLoginClick = {
                    navController.navigate(PrepPilotRoute.Login.route){
                        popUpTo(PrepPilotRoute.Signup.route){
                            inclusive = true
                        }
                    }
                }
            )
        }



        composable(PrepPilotRoute.Dashboard.route){
            DashboardRoute(
                onLogout = onLogout
            )
        }

        navigation(
            route = PrepPilotRoute.ProfileSetupGraph.route,
            startDestination = PrepPilotRoute.ProfileSetup.route
        ){
            composable(PrepPilotRoute.ProfileSetup.route) {backStackEntry ->

                val parentEntry = remember(backStackEntry){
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

            composable(PrepPilotRoute.ProfileSetupManualBasicInfo.route){backStackEntry ->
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

private val AuthDestination.route: String
    get() = when(this) {
        AuthDestination.Dashboard -> PrepPilotRoute.Dashboard.route
        AuthDestination.ProfileSetup -> PrepPilotRoute.ProfileSetupGraph.route
    }