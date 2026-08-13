package com.example.preppilot.presentation.navigation

sealed class PrepPilotRoute(val route: String) {
    data object Onboarding: PrepPilotRoute("onboarding")

    data object Login : PrepPilotRoute("login")
    data object Signup : PrepPilotRoute("signup")
    data object Dashboard : PrepPilotRoute("dashboard")

    data object Practice : PrepPilotRoute("practice")
    data object Interview : PrepPilotRoute("interview")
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