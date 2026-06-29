package com.example.preppilot.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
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
                    navController.navigate(PrepPilotRoute.Dashboard.route) {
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
                    navController.navigate(PrepPilotRoute.Dashboard.route) {
                        popUpTo(PrepPilotRoute.Login.route) {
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
    }
}