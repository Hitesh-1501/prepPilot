package com.example.preppilot.presentation.profile.setup.manual.skill

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schema
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfilePrimaryButton
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileTitleBlock
import com.example.preppilot.presentation.profile.setup.manual.info.ManualProfileTopBar


@Composable
fun ManualSkillsRoute(
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: ProfileSetupViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val formState = uiState.formState

    ManualSkillsScreen(
        selectedTechnicalSkills = formState.technicalSkills,
        selectedSoftSkills = formState.softSkills,
        onTechnicalSkillClick = viewModel::toggleTechnicalSkill,
        onSoftSkillClick = viewModel::toggleSoftSkill,
        customSkills = formState.customSkills,
        skillsError = uiState.skillsError,
        onAddCustomSkill = viewModel::addCustomSkill,
        onRemoveSelectedSkill = { skill ->
            when {
                formState.technicalSkills.contains(skill) ->
                    viewModel.toggleTechnicalSkill(skill)
                formState.softSkills.contains(skill) ->
                    viewModel.toggleSoftSkill(skill)
                formState.customSkills.contains(skill) ->
                    viewModel.removeCustomSkill(skill)
            }
        },
        onBackClick = onBackClick,
        onNextClick = {
            if (viewModel.validateSkills()) {
                onNextClick()
            }
        }
    )
}


@Composable
private fun ManualSkillsScreen(
    selectedTechnicalSkills: List<String>,
    selectedSoftSkills: List<String>,
    customSkills: List<String>,
    skillsError: String?,
    onTechnicalSkillClick: (String) -> Unit,
    onSoftSkillClick: (String) -> Unit,
    onAddCustomSkill: (String) -> Unit,
    onRemoveSelectedSkill: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {

    var customSkillText by remember { mutableStateOf("") }
    val selectedSkills = selectedTechnicalSkills + selectedSoftSkills + customSkills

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
            currentStep = 3,
            totalSteps = 6,
            onBackClick = onBackClick
        )
        Spacer(modifier = Modifier.height(24.dp))

        ManualProfileTitleBlock(
            title = "Select your skills",
            subtitle = "Choose the skills you are comfortable with"
        )

        Spacer(modifier = Modifier.height(28.dp))

        ManualSkillsSelectionTitle(title = "Technical Skills")

        FlowRow(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ){
            technicalSkillItems.forEach { item ->
                ManualSkillChip(
                    text = item.title,
                    icon = item.icon,
                    selected = selectedTechnicalSkills.contains(item.title),
                    onClick = { onTechnicalSkillClick(item.title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        ManualSkillsSelectionTitle(title = "Soft Skills")

        FlowRow(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            softSkillItems.forEach { item ->
                ManualSkillChip(
                    text = item.title,
                    icon = item.icon,
                    selected = selectedSoftSkills.contains(item.title),
                    onClick = { onSoftSkillClick(item.title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        ManualAddCustomSkillSection(
            value = customSkillText,
            onValueChange = {customSkillText = it},
            onAddClick = {
                val skill = customSkillText.trim()
                if (skill.isNotEmpty()){
                    onAddCustomSkill(skill)
                    customSkillText = ""
                }
            }
        )
        Spacer(modifier = Modifier.height(18.dp))
        ManualSkillsErrorMessage(message = skillsError)

        if (selectedSkills.isNotEmpty()){
            Spacer(modifier = Modifier.height(24.dp))

            ManualSelectedSkillsSection(
                selectedSkills = selectedSkills,
                onRemoveClick = onRemoveSelectedSkill
            )
        }

        Spacer(modifier = Modifier.height(42.dp))

        ManualProfilePrimaryButton(
            text = "Next",
            onClick = onNextClick
        )
    }
}

private data class ManualSkillItem(
    val title: String,
    val icon: ImageVector
)

private val technicalSkillItems = listOf(
    ManualSkillItem("Data Structures", Icons.Rounded.Schema),
    ManualSkillItem("Algorithms", Icons.Rounded.Hub),
    ManualSkillItem("System Design", Icons.Rounded.DataObject),
    ManualSkillItem("DBMS", Icons.Rounded.Storage),
    ManualSkillItem("Operating Systems", Icons.Rounded.Memory),
    ManualSkillItem("OOPS", Icons.Rounded.Code),
    ManualSkillItem("Computer Networks", Icons.Rounded.WifiTethering),
    ManualSkillItem("Web Development", Icons.Rounded.Terminal),
    ManualSkillItem("Machine Learning", Icons.Rounded.Psychology),
    ManualSkillItem("AI / Deep Learning", Icons.Rounded.Verified)
)

private val softSkillItems = listOf(
    ManualSkillItem("Problem Solving", Icons.Rounded.Psychology),
    ManualSkillItem("Communication", Icons.Rounded.Groups),
    ManualSkillItem("Leadership", Icons.Rounded.Security),
    ManualSkillItem("Teamwork", Icons.Rounded.Hub)
)