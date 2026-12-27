package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.QuizAttempt
import com.example.model.QuizEvaluationItem
import com.example.ui.components.CircularGauge
import com.example.ui.components.IconBadgeBox
import com.example.ui.components.PillBadge
import com.example.ui.components.StudyCard
import com.example.ui.theme.AcademicBlue
import com.example.ui.theme.AcademicBlueContainer
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.AmberStreakText
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSoftSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuizResultsScreen(
    attempt: QuizAttempt?,
    onBack: () -> Unit,
    onRetryWeak: (QuizAttempt) -> Unit,
    onNewQuiz: (Long) -> Unit,
    onSmartRevision: (QuizAttempt) -> Unit,
    onExplainWeakTopic: (QuizAttempt) -> Unit,
    onOpenTutor: () -> Unit,
    onOpenAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    if (attempt == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No quiz results available yet.", style = MaterialTheme.typography.titleMedium)
        }
        return
    }

    val scoreColor = when {
        attempt.accuracyPercent >= 80 -> EmeraldTeal
        attempt.accuracyPercent >= 50 -> AmberStreak
        else -> CoralError
    }
    val statusHeadline = when {
        attempt.accuracyPercent >= 85 -> "Outstanding Mastery!"
        attempt.accuracyPercent >= 65 -> "Great Progress!"
        attempt.accuracyPercent >= 45 -> "Good Effort!"
        else -> "Keep Practicing!"
    }
    val dateStr = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(attempt.completedAt))
    val avgPerQ = (attempt.durationSeconds / attempt.totalQuestions.coerceAtLeast(1)).coerceAtLeast(1)
    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Score Card (mirrors Screenshot 4 left column)
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("results_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            text = "YOUR SCORE",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.width(48.dp))
                    }

                    CircularGauge(
                        progress = attempt.accuracyPercent / 100f,
                        valueText = "${attempt.accuracyPercent}",
                        subtitle = "/ 100",
                        activeColor = scoreColor,
                        size = 138.dp,
                        strokeWidth = 12.dp
                    )

                    Text(
                        text = statusHeadline,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${attempt.noteTitle} • $dateStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    // 2x3 Metric Tiles (mirrors Screenshot 4)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultMetricTile("QUESTIONS", "${attempt.totalQuestions}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                            ResultMetricTile("TIME", "${attempt.durationSeconds}s", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultMetricTile("CORRECT", "${attempt.correctCount}", EmeraldTeal, Modifier.weight(1f))
                            ResultMetricTile("WRONG", "${attempt.wrongCount}", CoralError, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultMetricTile("ACCURACY", "${attempt.accuracyPercent}%", scoreColor, Modifier.weight(1f))
                            ResultMetricTile("AVG / Q", "${avgPerQ}s", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        }
                    }

                    if (attempt.wrongCount > 0) {
                        Button(
                            onClick = { onRetryWeak(attempt) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("retry_weak_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Retry ${attempt.wrongCount} Weak Questions")
                        }
                    }

                    OutlinedButton(
                        onClick = { onNewQuiz(attempt.noteId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("new_quiz_from_results_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("New Quiz From Notes")
                    }
                }
            }
        }

        // Learning Hub 2x2 Grid (mirrors Screenshot 4 right panel!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Learning Hub",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Use AI tools grounded in your notes to master weak spots.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubActionCard(
                        title = "Smart Revision",
                        subtitle = "Focused notes summary",
                        tag = "RECOMMENDED",
                        tagBg = AmberContainer,
                        tagColor = AmberStreakText,
                        icon = Icons.Rounded.AutoAwesome,
                        iconBg = IndigoContainer,
                        iconTint = IndigoPrimary,
                        onClick = { onSmartRevision(attempt) },
                        testTag = "hub_smart_revision",
                        modifier = Modifier.weight(1f)
                    )
                    HubActionCard(
                        title = "Explain Simply",
                        subtitle = "Break down missed topic",
                        tag = "RECOMMENDED",
                        tagBg = EmeraldContainer,
                        tagColor = EmeraldTeal,
                        icon = Icons.Rounded.Lightbulb,
                        iconBg = EmeraldContainer,
                        iconTint = EmeraldTeal,
                        onClick = { onExplainWeakTopic(attempt) },
                        testTag = "hub_explain_topic",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubActionCard(
                        title = "Ask AI Tutor",
                        subtitle = "Chat with your notes",
                        tag = "POPULAR",
                        tagBg = AcademicBlueContainer,
                        tagColor = AcademicBlue,
                        icon = Icons.Rounded.ChatBubbleOutline,
                        iconBg = AcademicBlueContainer,
                        iconTint = AcademicBlue,
                        onClick = onOpenTutor,
                        testTag = "hub_ask_tutor",
                        modifier = Modifier.weight(1f)
                    )
                    HubActionCard(
                        title = "Analytics",
                        subtitle = "Strong & weak topics",
                        tag = "POPULAR",
                        tagBg = AmberContainer,
                        tagColor = AmberStreakText,
                        icon = Icons.Rounded.Analytics,
                        iconBg = AmberContainer,
                        iconTint = AmberStreakText,
                        onClick = onOpenAnalytics,
                        testTag = "hub_analytics",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Answer Review & Explanations
        item {
            Text(
                text = "Answer Review & Explanations",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        itemsIndexed(attempt.results) { idx, item ->
            ReviewItemCard(
                index = idx + 1,
                item = item,
                expanded = expandedIndex == idx,
                onToggle = { expandedIndex = if (expandedIndex == idx) null else idx }
            )
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun ResultMetricTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = valueColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HubActionCard(
    title: String,
    subtitle: String,
    tag: String,
    tagBg: Color,
    tagColor: Color,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    StudyCard(
        modifier = modifier.testTag(testTag),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                IconBadgeBox(
                    icon = icon,
                    backgroundColor = iconBg,
                    iconTint = iconTint,
                    size = 38.dp,
                    cornerRadius = 11.dp,
                    iconSize = 20.dp
                )
            }
            PillBadge(text = tag, backgroundColor = tagBg, contentColor = tagColor)
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReviewItemCard(
    index: Int,
    item: QuizEvaluationItem,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val statusBg = if (item.isCorrect) EmeraldContainer else CoralContainer
    val statusColor = if (item.isCorrect) EmeraldTeal else CoralError

    StudyCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("review_item_$index"),
        onClick = onToggle,
        borderColor = statusColor.copy(alpha = 0.25f)
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (item.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                    contentDescription = if (item.isCorrect) "Correct" else "Incorrect",
                    tint = statusColor,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Q$index. ${item.question.question}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PillBadge(
                    text = if (item.isCorrect) "Correct" else "Incorrect",
                    backgroundColor = statusBg,
                    contentColor = statusColor
                )
                PillBadge(
                    text = item.question.topic,
                    backgroundColor = IndigoSoftSurface,
                    contentColor = IndigoPrimary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = statusBg.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Your answer",
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor
                            )
                            Text(
                                text = item.userAnswer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (!item.isCorrect) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Correct answer",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldTeal
                                )
                                Text(
                                    text = item.question.correctAnswer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Text(
                        text = item.mistakeExplanation.ifBlank { item.question.explanation },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!item.isCorrect && item.question.explanation.isNotBlank() &&
                        item.question.explanation != item.mistakeExplanation
                    ) {
                        Text(
                            text = "Why it's right: ${item.question.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "From your notes: \"${item.question.sourceReference}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
