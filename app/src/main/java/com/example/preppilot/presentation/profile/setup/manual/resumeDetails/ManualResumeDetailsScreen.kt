package com.example.preppilot.presentation.profile.setup.manual.resumeDetails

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel
import com.example.preppilot.presentation.profile.setup.ProjectExperienceForm
import com.example.preppilot.presentation.profile.setup.ProjectExperienceType
import com.example.preppilot.presentation.profile.setup.ResumeMimeTypes
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileTitleBlock
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileTopBar
import com.example.preppilot.presentation.profile.setup.rememberResumePickerLauncher

@Composable
fun ManualResumeDetailsRoute(
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: ProfileSetupViewModel = hiltViewModel()
){

    val uiState by viewModel.uiState.collectAsState()
    val formState = uiState.formState

    val resumePickerLauncher = rememberResumePickerLauncher(
        onResumeSelected = {
            viewModel.onResumeSelected(
                uri = it.uri,
                fileName = it.fileName
            )
        }
    )

    ManualResumeDetailsScreen(
        selectedResumeFileName = formState.selectedResumeFileName,
        onChooseFileClick = {
            resumePickerLauncher.launch(ResumeMimeTypes)
        },
        onRemoveFileClick = viewModel::clearSelectedResume,
        resumeText = formState.resumeText,
        onResumeTextChange = viewModel::updateResumeText,
        resumeDetailsError = uiState.resumeDetailsError,
        projectExperiences = formState.projectExperiences,
        onAddProjectExperience = viewModel::addOrUpdateProjectExperience,
        onRemoveProjectExperience = viewModel::removeProjectExperience,
        onBackClick = onBackClick,
        onNextClick = {
            if (viewModel.validateResumeDetails()) {
                onNextClick()
            }
        }
    )

}
@Composable
internal fun ManualResumeDetailsScreen(
    selectedResumeFileName: String?,
    onChooseFileClick: () -> Unit,
    onRemoveFileClick: () -> Unit,
    resumeText: String,
    onResumeTextChange: (String) -> Unit,
    resumeDetailsError: String?,
    projectExperiences: List<ProjectExperienceForm>,
    onAddProjectExperience: (ProjectExperienceForm) -> Unit,
    onRemoveProjectExperience: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
){
    var showProjectExperienceForm by remember { mutableStateOf(false) }
    var entryType by remember { mutableStateOf(ProjectExperienceType.Project) }

    var title by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var roleOrTechStack by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var achievements by remember { mutableStateOf("") }

    fun clearEntryForm(){
        entryType = ProjectExperienceType.Project
        title = ""
        organization = ""
        roleOrTechStack = ""
        startDate = ""
        endDate = ""
        description = ""
        achievements = ""
    }


    fun addEntry() {
        if (title.isBlank()) return

        onAddProjectExperience(
            ProjectExperienceForm(
                id = "entry_${System.currentTimeMillis()}",
                type = entryType,
                title = title.trim(),
                organization = organization.trim(),
                roleOrTechStack = roleOrTechStack.trim(),
                startDate = startDate,
                endDate = endDate,
                description = description.trim(),
                achievements = achievements.trim()
            )
        )
        clearEntryForm()
        showProjectExperienceForm = false
    }

    val projects = projectExperiences.filter { it.type == ProjectExperienceType.Project }
    val experiences = projectExperiences.filter { it.type == ProjectExperienceType.Experience }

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
            currentStep = 5,
            totalSteps = 6,
            onBackClick = onBackClick
        )
        Spacer(modifier = Modifier.height(24.dp))

        ManualProfileTitleBlock(
            title = "Upload your resume",
            subtitle = "Upload or review your resume details before continuing"
        )

        Spacer(modifier = Modifier.height(22.dp))

        ManualResumeUploadBox(
            selectedResumeFileName = selectedResumeFileName,
            onChooseFileClick = onChooseFileClick,
            onRemoveFileClick = onRemoveFileClick
        )

        Spacer(modifier = Modifier.height(18.dp))

        ManualResumeTextArea(
            value = resumeText,
            onValueChange = onResumeTextChange,
            isError = resumeDetailsError != null,
            supportingText = resumeDetailsError
        )

        Spacer(modifier = Modifier.height(18.dp))

        ManualProjectExperienceHeader()

        Spacer(modifier = Modifier.height(10.dp))

        ManualAddProjectExperienceButton(
            expanded = showProjectExperienceForm,
            onClick = { showProjectExperienceForm = !showProjectExperienceForm }
        )

        if (showProjectExperienceForm){
            Spacer(modifier = Modifier.height(14.dp))

            ManualProjectExperienceForm(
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
                onAddClick = ::addEntry
            )

        }

        if (projects.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            ManualProjectExperienceListSection(
                title = "Projects",
                items = projects,
                onRemoveClick = onRemoveProjectExperience
            )
        }

        if (experiences.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            ManualProjectExperienceListSection(
                title = "Experience",
                items = experiences,
                onRemoveClick = onRemoveProjectExperience
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        ManualResumeNextButton(
            onClick = onNextClick
        )
    }
}
