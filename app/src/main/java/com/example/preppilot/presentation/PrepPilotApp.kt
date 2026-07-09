package com.example.preppilot.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.preppilot.presentation.auth.SignupRoute
import com.example.preppilot.presentation.dashboard.DashboardRoute
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import com.example.preppilot.presentation.onboarding.OnboardingRoute
import com.example.preppilot.presentation.auth.LoginRoute
import com.example.preppilot.presentation.profile.setup.ProfileSetupRoute
import com.example.preppilot.presentation.profile.setup.manual.ManualBasicInfoRoute
import com.example.preppilot.presentation.profile.setup.manual.ManualResumeDetailsRoute
import com.example.preppilot.presentation.profile.setup.manual.ManualSkillsRoute
import com.example.preppilot.presentation.profile.setup.manual.ManualTargetRoleRoute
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
        SessionUiState.Authenticated -> {
            PrepPilotNavGraph(
                startDestination = PrepPilotRoute.Dashboard.route,
                onLogout = sessionViewModel::logout
            )
        }
        SessionUiState.Unauthenticated -> {
            PrepPilotNavGraph(
                startDestination = PrepPilotRoute.Onboarding.route,
                onLogout = sessionViewModel::logout
            )
        }
    }
}

@Composable
private fun PrepPilotNavGraph(
    startDestination: String,
    onLogout: () -> Unit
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
                onLoginSuccess = {
                    navController.navigate(PrepPilotRoute.ProfileSetup.route) {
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
                onSignupSuccess = {
                    navController.navigate(PrepPilotRoute.ProfileSetup.route) {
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

        composable(PrepPilotRoute.ProfileSetup.route) {
            ProfileSetupRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onEnterManuallyClick = {
                    navController.navigate(PrepPilotRoute.ProfileSetupManualBasicInfo.route)
                },
                onResumeAnalyzed = {
                    navController.navigate(PrepPilotRoute.ProfileSetupManualBasicInfo.route)
                }
            )
        }


        composable(PrepPilotRoute.ProfileSetupUploadResume.route) {
            ProfileSetupPlaceholderScreen(
                title = "Upload Resume",
                subtitle = "Next step: we will design the AI auto-fill resume upload flow."
            )
        }

        composable(PrepPilotRoute.ProfileSetupManualBasicInfo.route) {
            ManualBasicInfoRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onNextClick = {
                    navController.navigate(PrepPilotRoute.ProfileSetupManualSkills.route)
                }
            )
        }
        composable(PrepPilotRoute.ProfileSetupManualSkills.route) {
            ManualSkillsRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onNextClick = {
                    navController.navigate(PrepPilotRoute.ProfileSetupManualTargetRole.route)
                }
            )
        }
        composable(PrepPilotRoute.ProfileSetupManualTargetRole.route) {
            ManualTargetRoleRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onNextClick = {
                    navController.navigate(PrepPilotRoute.ProfileSetupManualResumeDetails.route)
                }
            )
        }

        composable(PrepPilotRoute.ProfileSetupManualResumeDetails.route) {
            ManualResumeDetailsRoute(
                onBackClick = {
                  navController.popBackStack()
                },
                onSkipClick = {
                    navController.navigate(PrepPilotRoute.Dashboard.route){
                        popUpTo(PrepPilotRoute.ProfileSetup.route){
                            inclusive = true
                        }
                    }
                },
                onFinishClick = {
                    navController.navigate(PrepPilotRoute.Dashboard.route){
                        popUpTo(PrepPilotRoute.ProfileSetup.route){
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileSetupPlaceholderScreen(
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}