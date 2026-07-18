package com.example.preppilot.presentation.profile.setup.manual.target

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileDropDownField
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfilePrimaryButton
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileTextField
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileTitleBlock
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileTopBar


@Composable
fun ManualTargetRoleRoute(
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: ProfileSetupViewModel
){
    val uiState by viewModel.uiState.collectAsState()
    val formState = uiState.formState

    ManualTargetRoleScreen(
        targetRole = formState.targetRole,
        onTargetRoleChange = viewModel::updateTargetRole,
        targetRoleError = uiState.targetRoleError,
        preferredDomain = formState.preferredDomain,
        onPreferredDomainChange = viewModel::updatePreferredDomain,
        selectedCompanies = formState.preferredCompanies,
        onCompanyClick = viewModel::togglePreferredCompany,
        onBackClick = onBackClick,
        onNextClick = {
            if (viewModel.validTargetRole()) {
                onNextClick()
            }
        }
    )

}

@Composable
private fun ManualTargetRoleScreen(
    targetRole: String,
    onTargetRoleChange: (String) -> Unit,
    targetRoleError: String?,
    preferredDomain: String,
    onPreferredDomainChange: (String) -> Unit,
    selectedCompanies: List<String>,
    onCompanyClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        ManualProfileTopBar(
            currentStep = 4,
            totalSteps = 6,
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        ManualProfileTitleBlock(
            title = "What's your target role?",
            subtitle = "Help us personalize your interview experience"
        )

        Spacer(modifier = Modifier.height(30.dp))

        ManualProfileDropDownField(
            value = targetRole,
            onValueChange = onTargetRoleChange,
            label = "Target Job Role",
            placeholder = "Select your target role",
            leadingIcon = Icons.Rounded.PersonSearch,
            options = targetRoleOptions,
            isError = targetRoleError != null,
            supportingText = targetRoleError
        )

        ManualProfileTextField(
            value = preferredDomain,
            onValueChange = onPreferredDomainChange,
            label = "Preferred Domain (Optional)",
            placeholder = "Full Stack Development",
            leadingIcon = Icons.Rounded.Business
        )

        ManualCompanySelectionField(
            selectedCompanies = selectedCompanies,
            onCompanyClick = onCompanyClick
        )

        Spacer(modifier = Modifier.height(14.dp))

        ManualRoleInfoCard()

        Spacer(modifier = Modifier.height(58.dp))

        ManualProfilePrimaryButton(
            text = "Next",
            onClick = onNextClick
        )
    }
}

private val targetRoleOptions = listOf(
    "Software Engineer",
    "Android Developer",
    "Frontend Developer",
    "Backend Developer",
    "Full Stack Developer",
    "Data Analyst",
    "Data Scientist",
    "Machine Learning Engineer",
    "AI Engineer",
    "DevOps Engineer",
    "Cloud Engineer",
    "QA Engineer",
    "UI/UX Designer",
    "Product Manager",
    "Cybersecurity Analyst",
    "Other"
)