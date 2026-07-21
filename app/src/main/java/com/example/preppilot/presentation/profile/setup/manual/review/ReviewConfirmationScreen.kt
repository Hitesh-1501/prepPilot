package com.example.preppilot.presentation.profile.setup.manual.review

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.presentation.profile.setup.ProfileSetupErrorMessage
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileTopBar

@Composable
fun ReviewConfirmationRoute(
    onBackClick: () -> Unit,
    onEditBasicInfoClick: () -> Unit,
    onEditSkillsClick: () -> Unit,
    onEditTargetRoleClick: () -> Unit,
    onEditResumeDetailsClick: () -> Unit,
    onProfileSaved: () -> Unit,
    viewModel: ProfileSetupViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isProfileSaved) {
        if (uiState.isProfileSaved) {
            onProfileSaved()
            viewModel.resetProfileSavedState()
        }
    }

    ReviewConfirmationScreen(
        state = ReviewConfirmationUiMapper.from(uiState.formState),
        onBackClick = onBackClick,
        onEditBasicInfoClick = onEditBasicInfoClick,
        isSavingProfile = uiState.isSavingProfile,
        errorMessage = uiState.errorMessage,
        onEditSkillsClick = onEditSkillsClick,
        onEditTargetRoleClick = onEditTargetRoleClick,
        onEditResumeDetailsClick = onEditResumeDetailsClick,
        onFinishClick = viewModel::saveProfile
    )
}


@Composable
private fun ReviewConfirmationScreen(
    state: ReviewConfirmationUiState,
    isSavingProfile: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onEditBasicInfoClick: () -> Unit,
    onEditSkillsClick: () -> Unit,
    onEditTargetRoleClick: () -> Unit,
    onEditResumeDetailsClick: () -> Unit,
    onFinishClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        ManualProfileTopBar(
            currentStep = 6,
            totalSteps = 6,
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        ReviewTitleBlock(
            title = "Review & Confirm",
            subtitle = "Please review your profile information and make changes if needed"
        )
        Spacer(modifier = Modifier.height(20.dp))

        ReviewInfoSection(
            title = "Personal Info",
            onEditClick = onEditBasicInfoClick,
            rows = listOf(
                "Full Name" to state.fullName,
                "Branch" to state.branch,
                "Graduation Year" to state.graduationYear,
                "Highest Qualification" to state.highestQualification
            )
        )
        ReviewInfoSection(
            title = "Skills",
            onEditClick = onEditSkillsClick,
            rows = listOf(
                "Technical Skills" to state.technicalSkills,
                "Soft Skills" to state.softSkills,
                "Custom Skills" to state.customSkills
            )
        )

        ReviewInfoSection(
            title = "Target Role",
            onEditClick = onEditTargetRoleClick,
            rows = listOf(
                "Job Role" to state.targetRole,
                "Preferred Domain" to state.preferredDomain,
                "Preferred Companies" to state.preferredCompanies
            )
        )

        ReviewInfoSection(
            title = "Resume & Work",
            onEditClick = onEditResumeDetailsClick,
            rows = listOf(
                "Resume" to state.resumeName,
                "Projects" to state.projects,
                "Experience" to state.experience
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (errorMessage != null) {
            ProfileSetupErrorMessage(
                message = errorMessage
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        ReviewFinishButton(
            text = "Finish",
            isLoading = isSavingProfile,
            onClick = onFinishClick
        )
    }
}