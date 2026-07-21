package com.example.preppilot.presentation.profile.setup.manual.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.preppilot.presentation.profile.setup.ProfileSetupFormState
import com.example.preppilot.presentation.profile.setup.ProjectExperienceType


data class ReviewConfirmationUiState(
    val fullName: String,
    val branch: String,
    val graduationYear: String,
    val highestQualification: String,
    val technicalSkills: String,
    val softSkills: String,
    val customSkills: String,
    val targetRole: String,
    val preferredDomain: String,
    val preferredCompanies: String,
    val resumeName: String,
    val projects: String,
    val experience: String
)

object ReviewConfirmationUiMapper{
    fun from(formState: ProfileSetupFormState): ReviewConfirmationUiState {
        val projects = formState.projectExperiences
            .filter { it.type == ProjectExperienceType.Project }
            .map { it.title.ifBlank { "Untitled Project" } }

        val experiences = formState.projectExperiences
            .filter { it.type == ProjectExperienceType.Experience }
            .map { it.title.ifBlank { "Untitled Experience" } }

        return ReviewConfirmationUiState(
            fullName = formState.fullName.ifBlank { "Arjun Sharma" },
            branch = formState.branch.ifBlank { "Computer Science Engineering" },
            graduationYear = formState.graduationYear.ifBlank { "2027" },
            highestQualification = formState.highestQualification.ifBlank { "B.Tech" },
            technicalSkills = formState.technicalSkills.readableList("Data Structures, Kotlin, Jetpack Compose"),
            softSkills = formState.softSkills.readableList("Problem Solving, Communication"),
            customSkills = formState.customSkills.readableList("Firebase, Gemini API"),
            targetRole = formState.targetRole.ifBlank { "Android Developer" },
            preferredDomain = formState.preferredDomain.ifBlank { "Mobile App Development" },
            preferredCompanies = formState.preferredCompanies.readableList("Google, Microsoft"),
            resumeName = formState.selectedResumeFileName
                ?: if (formState.resumeText.isNotBlank()) "Resume text added" else "resume.pdf",
            projects = projects.readableList("PrepPilot"),
            experience = experiences.readableList("No experience added")
        )
    }

    private fun List<String>.readableList(fallback: String): String {
        return if(isEmpty()) fallback else joinToString(", ")
    }
}


@Composable
fun ReviewTitleBlock(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            lineHeight = 32.sp
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 21.sp
        )
    }
}

@Composable
fun ReviewInfoSection(
    title: String,
    rows: List<Pair<String, String>>,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 3.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ){
        Column(
            modifier = Modifier.padding(16.dp)
        ){
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = onEditClick,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = "Edit",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)){
                rows.forEach { (label,value) ->
                    ReviewInfoRow(
                        label = label,
                        value = value
                    )
                }
            }
        }
    }
}



@Composable
private fun ReviewInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.9f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            modifier = Modifier.weight(1.25f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 18.sp
        )
    }
}



@Composable
fun ReviewFinishButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.size(24.dp))

            if(isLoading){
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp
                )

                Text(
                    text = "Saving...",
                    modifier = Modifier.weight(1f),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.size(24.dp))

            } else {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
