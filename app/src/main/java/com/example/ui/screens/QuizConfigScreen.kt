package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Difficulty
import com.example.model.QuestionType
import com.example.model.QuizConfig
import com.example.model.StudyNote
import com.example.ui.components.EmptyStudyIllustration
import com.example.ui.components.ErrorBanner
import com.example.ui.components.IconBadgeBox
import com.example.ui.components.StudyCard
import com.example.ui.theme.AcademicBlueContainer
import com.example.ui.theme.AcademicBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSoftSurface
import com.example.viewmodel.AsyncStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizConfigScreen(
    notes: List<StudyNote>,
    config: QuizConfig,
    quizStatus: AsyncStatus,
    accuracyPercent: Int,
    totalAttempted: Int,
    onSelectNote: (Long) -> Unit,
    onSelectCount: (Int) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onToggleQuestionType: (QuestionType) -> Unit,
    onToggleTimer: (Boolean) -> Unit,
    onToggleAdaptive: (Boolean) -> Unit,
    onOpenUpload: () -> Unit,
    onDismissError: () -> Unit,
    onGenerateQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeNoteId = config.noteId.takeIf { id -> notes.any { it.id == id } } ?: notes.firstOrNull()?.id
    val isGenerating = quizStatus is AsyncStatus.Loading

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Smart Quiz Generator",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Configure your session. Questions come strictly from the study notes you select.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (notes.isEmpty()) {
            item {
                StudyCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EmptyStudyIllustration()
                        Text(
                            text = "Upload notes first",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "To prevent made-up questions, AI Study Buddy generates quizzes exclusively from your uploaded or pasted notes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onOpenUpload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("quiz_config_upload_cta"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                        ) {
                            Text("Upload or Paste Notes")
                        }
                    }
                }
            }
            return@LazyColumn
        }

        if (quizStatus is AsyncStatus.Error) {
            item {
                ErrorBanner(message = quizStatus.message, onDismiss = onDismissError)
            }
        }

        // Study Material Selector
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Study Material",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    notes.forEach { note ->
                        val selected = note.id == activeNoteId
                        Surface(
                            onClick = { onSelectNote(note.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_note_${note.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) IndigoSoftSurface else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) IndigoPrimary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                IconBadgeBox(
                                    icon = Icons.Rounded.Description,
                                    backgroundColor = if (selected) IndigoContainer else AcademicBlueContainer,
                                    iconTint = if (selected) IndigoPrimary else AcademicBlue,
                                    size = 36.dp,
                                    cornerRadius = 10.dp,
                                    iconSize = 18.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${note.fileType} • ${note.topics.size.coerceAtLeast(1)} topics",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (selected) "Selected" else "Not selected",
                                    tint = if (selected) IndigoPrimary else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }
        }

        // Number of Questions + Difficulty
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Number of Questions",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 20).forEach { count ->
                            val selected = config.questionCount == count
                            Surface(
                                onClick = { onSelectCount(count) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("count_chip_$count"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) IndigoPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Difficulty Level",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Difficulty.entries.forEach { diff ->
                            val selected = config.difficulty == diff
                            Surface(
                                onClick = { onSelectDifficulty(diff) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("difficulty_chip_${diff.name.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) IndigoPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = diff.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Question Types
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Question Types",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuestionType.entries.forEach { type ->
                            val selected = config.questionTypes.contains(type)
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleQuestionType(type) },
                                label = { Text(type.label) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("qtype_chip_${type.apiValue.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = IndigoContainer,
                                    selectedLabelColor = IndigoPrimary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Timer & Adaptive Difficulty
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconBadgeBox(
                            icon = Icons.Rounded.Timer,
                            backgroundColor = EmeraldContainer,
                            iconTint = EmeraldTeal,
                            size = 40.dp,
                            cornerRadius = 12.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Countdown Timer", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${config.questionCount * 45 / 60}m ${(config.questionCount * 45) % 60}s exam pacing",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.enableTimer,
                            onCheckedChange = onToggleTimer,
                            modifier = Modifier.testTag("timer_switch"),
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldTeal)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconBadgeBox(
                            icon = Icons.Rounded.TrendingUp,
                            backgroundColor = IndigoContainer,
                            iconTint = IndigoPrimary,
                            size = 40.dp,
                            cornerRadius = 12.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Adaptive Difficulty", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (totalAttempted < 5) {
                                    "Unlocks automatically after 5 questions"
                                } else {
                                    "Using your $accuracyPercent% accuracy to calibrate"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.adaptiveDifficulty,
                            onCheckedChange = onToggleAdaptive,
                            modifier = Modifier.testTag("adaptive_switch"),
                            colors = SwitchDefaults.colors(checkedTrackColor = IndigoPrimary)
                        )
                    }
                }
            }
        }

        // Generate CTA
        item {
            Button(
                onClick = onGenerateQuiz,
                enabled = !isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("generate_quiz_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = (quizStatus as AsyncStatus.Loading).message,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Generate Quiz",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
