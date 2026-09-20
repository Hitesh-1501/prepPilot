package com.example.preppilot.presentation.interview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.KeyboardVoice
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private val focusAreas = listOf(
    "Communication",
    "Leadership",
    "Teamwork",
    "Problem Solving",
    "Confidence"
)

@Composable
fun InterviewSetupRoute(
    onBackClick: () -> Unit,
    onContinueClick: (InterviewSetupUiState) -> Unit,
    viewModel: InterviewSetupViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    InterviewSetupScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRoleChange = viewModel::updateTargetRole,
        onDifficultyClick = viewModel::selectDifficulty,
        onIncreaseQuestions = viewModel::increaseQuestionCount,
        onDecreaseQuestions = viewModel::decreaseQuestionCount,
        onFocusAreaClick = viewModel::toggleFocusArea,
        onAnswerModeClick = viewModel::selectAnswerMode,
        onSaveSessionClick = viewModel::toggleSaveSession,
        onContinueClick = { onContinueClick(uiState) }
    )
}

@Composable
private fun InterviewSetupScreen(
    uiState: InterviewSetupUiState,
    onBackClick: () -> Unit,
    onRoleChange: (String) -> Unit,
    onDifficultyClick: (InterviewDifficulty) -> Unit,
    onIncreaseQuestions: () -> Unit,
    onDecreaseQuestions: () -> Unit,
    onFocusAreaClick: (String) -> Unit,
    onAnswerModeClick: (InterviewAnswerMode) -> Unit,
    onSaveSessionClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = "Interview Setup",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Customize your interview experience",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SetupSection(title = "Interview Type") {
                SelectedInterviewTypeCard(type = uiState.interviewType)
            }

            SetupSection(title = "Target Job Role") {
                OutlinedTextField(
                    value = uiState.targetJobRole,
                    onValueChange = onRoleChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("e.g. Android Developer") },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            SetupSection(title = "Difficulty Level") {
                DifficultySelector(
                    selectedDifficulty = uiState.difficulty,
                    onDifficultyClick = onDifficultyClick
                )
            }

            SetupSection(title = "Number of Questions") {
                QuestionCountSelector(
                    questionCount = uiState.questionCount,
                    onIncreaseClick = onIncreaseQuestions,
                    onDecreaseClick = onDecreaseQuestions
                )
            }

            SetupSection(title = "Focus Areas (Optional)") {
                FocusAreaSelector(
                    selectedAreas = uiState.selectedFocusAreas,
                    onAreaClick = onFocusAreaClick
                )
            }

            SetupSection(title = "Answer Mode") {
                AnswerModeSelector(
                    selectedMode = uiState.answerMode,
                    onModeClick = onAnswerModeClick
                )
            }

            SaveSessionRow(
                isEnabled = uiState.saveSession,
                onClick = onSaveSessionClick
            )

            Spacer(modifier = Modifier.height(6.dp))
        }

        Button(
            onClick = onContinueClick,
            enabled = uiState.targetJobRole.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Continue",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SetupSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun SelectedInterviewTypeCard(type: InterviewType) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ChatBubbleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = type.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = type.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DifficultySelector(
    selectedDifficulty: InterviewDifficulty,
    onDifficultyClick: (InterviewDifficulty) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InterviewDifficulty.entries.forEach { difficulty ->
            val selected = difficulty == selectedDifficulty

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clickable { onDifficultyClick(difficulty) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                    }
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = difficulty.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionCountSelector(
    questionCount: Int,
    onIncreaseClick: () -> Unit,
    onDecreaseClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onDecreaseClick) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Remove questions"
                )
            }

            Text(
                text = "$questionCount Questions",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = onIncreaseClick) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add questions",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FocusAreaSelector(
    selectedAreas: Set<String>,
    onAreaClick: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        focusAreas.forEach { area ->
            val selected = area in selectedAreas

            Surface(
                modifier = Modifier.clickable { onAreaClick(area) },
                shape = RoundedCornerShape(8.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                    }
                )
            ) {
                Text(
                    text = area,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AnswerModeSelector(
    selectedMode: InterviewAnswerMode,
    onModeClick: (InterviewAnswerMode) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AnswerModeOption(
            modifier = Modifier.weight(1f),
            label = "Text",
            icon = Icons.Rounded.TextFields,
            selected = selectedMode == InterviewAnswerMode.Text,
            onClick = { onModeClick(InterviewAnswerMode.Text) }
        )
        AnswerModeOption(
            modifier = Modifier.weight(1f),
            label = "Voice",
            icon = Icons.Rounded.KeyboardVoice,
            selected = selectedMode == InterviewAnswerMode.Voice,
            onClick = { onModeClick(InterviewAnswerMode.Voice) }
        )
        AnswerModeOption(
            modifier = Modifier.weight(1f),
            label = "Calling",
            icon = Icons.Rounded.Phone,
            selected = selectedMode == InterviewAnswerMode.Calling,
            onClick = { onModeClick(InterviewAnswerMode.Calling) }
        )
    }
}

@Composable
private fun AnswerModeOption(
    modifier: Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(46.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
            }
        )
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            Spacer(modifier = Modifier.width(5.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun SaveSessionRow(
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Save,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Save Session",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Resume later from where you left off",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = isEnabled,
                onCheckedChange = { onClick() }
            )
        }
    }
}