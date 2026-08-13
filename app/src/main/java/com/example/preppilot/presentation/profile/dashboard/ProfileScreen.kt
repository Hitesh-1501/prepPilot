package com.example.preppilot.presentation.profile

import androidx.compose.runtime.Composable
import com.example.preppilot.presentation.dashboard.DashboardPlaceholderRoute

@Composable
fun ProfileRoute(
    onBackClick: () -> Unit
) {
    DashboardPlaceholderRoute(
        title = "Profile",
        subtitle = "Profile information, resume details, skills, and target role will be editable here.",
        onBackClick = onBackClick
    )
}
