package com.example.preppilot.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.preppilot.presentation.dashboard.DashboardRoute
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import com.example.preppilot.presentation.onboarding.OnboardingRoute

@Composable
fun PrepPilotApp() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = PrepPilotRoute.Onboarding.route
    ){
        composable(PrepPilotRoute.Onboarding.route){
            OnboardingRoute(
                onGetStarted = {
                    navController.navigate(PrepPilotRoute.Dashboard.route) {
                        popUpTo(PrepPilotRoute.Onboarding.route){
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable(PrepPilotRoute.Dashboard.route){
            DashboardRoute()
        }
    }
}

@Composable
private fun PlaceholderRoute(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}