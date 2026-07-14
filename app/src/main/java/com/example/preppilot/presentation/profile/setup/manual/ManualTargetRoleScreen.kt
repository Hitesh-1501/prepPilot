package com.example.preppilot.presentation.profile.setup.manual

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel


@Composable
fun ManualTargetRoleRoute(
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: ProfileSetupViewModel
){
    var targetRole by remember { mutableStateOf("") }
    var preferredDomain by remember { mutableStateOf("") }
    val selectedCompanies = remember { mutableStateListOf<String>() }

    ManualTargetRoleScreen(
        targetRole = targetRole,
        onTargetRoleChange = {targetRole = it},
        preferredDomain = preferredDomain,
        onPreferredDomainChange = {preferredDomain = it},
        selectedCompanies = selectedCompanies,
        onCompanyClick = {company ->
            if (selectedCompanies.contains(company)){
                selectedCompanies.remove(company)
            } else {
                selectedCompanies.add(company)
            }
        },
        onBackClick = onBackClick,
        onNextClick = onNextClick
    )

}

@Composable
private fun ManualTargetRoleScreen(
    targetRole: String,
    onTargetRoleChange: (String) -> Unit,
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
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        ManualProfileTopBar(
            currentStep = 4,
            totalSteps = 5,
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(28.dp))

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
            options = targetRoleOptions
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
    "Machine Learning Engineer",
    "DevOps Engineer",
    "QA Engineer",
    "Other"
)