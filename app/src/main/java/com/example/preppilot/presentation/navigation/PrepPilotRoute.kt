package com.example.preppilot.presentation.navigation

sealed class PrepPilotRoute(val route: String) {
    data object Onboarding: PrepPilotRoute("onboarding")

    data object Login : PrepPilotRoute("login")
    data object Signup : PrepPilotRoute("signup")
    data object Dashboard : PrepPilotRoute("dashboard")
}