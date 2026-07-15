package com.example.preppilot.presentation.profile.setup.manual

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel

@Composable
fun ManualResumeDetailsRoute(
    onBackClick: () -> Unit,
    onSkipClick: () -> Unit,
    onFinishClick: () -> Unit,
    viewModel: ProfileSetupViewModel
){
    var resumeText by remember { mutableStateOf("") }
    var showProjectExperienceForm by remember { mutableStateOf(false) }
    var entryType by remember { mutableStateOf("Project") }
    var title by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var roleOrTechStack by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var achievements by remember { mutableStateOf("") }

    ManualResumeDetailsScreen(
        resumeText = resumeText,
        onResumeTextChange = {resumeText = it},
        showProjectExperienceForm = showProjectExperienceForm,
        onAddProjectExperienceClick = {
            showProjectExperienceForm = !showProjectExperienceForm
        },
        entryType = entryType,
        onEntryTypeChange = { entryType = it },
        title = title,
        onTitleChange = { title = it },
        organization = organization,
        onOrganizationChange = { organization = it },
        roleOrTechStack = roleOrTechStack,
        onRoleOrTechStackChange = { roleOrTechStack = it },
        startDate = startDate,
        onStartDateChange = { startDate = it },
        endDate = endDate,
        onEndDateChange = { endDate = it },
        description = description,
        onDescriptionChange = { description = it },
        achievements = achievements,
        onAchievementsChange = { achievements = it },
        onBackClick = onBackClick,
        onSkipClick = onSkipClick,
        onFinishClick = onFinishClick

    )
}
@Composable
private fun ManualResumeDetailsScreen(
    resumeText: String,
    onResumeTextChange: (String) -> Unit,
    showProjectExperienceForm: Boolean,
    onAddProjectExperienceClick: () -> Unit,
    entryType: String,
    onEntryTypeChange: (String) -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    organization: String,
    onOrganizationChange: (String) -> Unit,
    roleOrTechStack: String,
    onRoleOrTechStackChange: (String) -> Unit,
    startDate: String,
    onStartDateChange: (String) -> Unit,
    endDate: String,
    onEndDateChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    achievements: String,
    onAchievementsChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onSkipClick: () -> Unit,
    onFinishClick: () -> Unit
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
            currentStep = 5,
            totalSteps = 6,
            onBackClick = onBackClick
        )
        Spacer(modifier = Modifier.height(28.dp))

        ManualProfileTitleBlock(
            title = "Upload your resume",
            subtitle = "Upload your resume to help us generate better questions for you"
        )

        Spacer(modifier = Modifier.height(22.dp))

        ManualResumeUploadBox(
            onChooseFileClick = {
                // File picker will be connected in a later data/logic step.
            }
        )

        Spacer(modifier = Modifier.height(18.dp))

        ManualResumeTextArea(
            value = resumeText,
            onValueChange = onResumeTextChange
        )

        Spacer(modifier = Modifier.height(18.dp))

        ManualProjectExperienceHeader()

        Spacer(modifier = Modifier.height(10.dp))

        ManualAddProjectExperienceButton(
            expanded = showProjectExperienceForm,
            onClick = onAddProjectExperienceClick
        )

        if (showProjectExperienceForm){
            Spacer(modifier = Modifier.height(14.dp))

            ManualProjectExperienceForm(
                entryType = entryType,
                onEntryTypeChange = onEntryTypeChange,
                title = title,
                onTitleChange = onTitleChange,
                organization = organization,
                onOrganizationChange = onOrganizationChange,
                roleOrTechStack = roleOrTechStack,
                onRoleOrTechStackChange = onRoleOrTechStackChange,
                startDate = startDate,
                onStartDateChange = onStartDateChange,
                endDate = endDate,
                onEndDateChange = onEndDateChange,
                description = description,
                onDescriptionChange = onDescriptionChange,
                achievements = achievements,
                onAchievementsChange = onAchievementsChange
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        ManualResumeActionButtons(
            onSkipClick = onSkipClick,
            onFinishClick = onFinishClick
        )
    }
}
