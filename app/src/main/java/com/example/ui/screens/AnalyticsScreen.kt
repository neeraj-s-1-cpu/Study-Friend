package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.QuizAttempt
import com.example.model.TopicStat
import com.example.ui.components.EmptyStudyIllustration
import com.example.ui.components.IconBadgeBox
import com.example.ui.components.PillBadge
import com.example.ui.components.StudyCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreakText
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSoftSurface
import com.example.viewmodel.DashboardMetrics
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalyticsScreen(
    metrics: DashboardMetrics,
    attempts: List<QuizAttempt>,
    onOpenAttempt: (QuizAttempt) -> Unit,
    onRetryWeak: (QuizAttempt) -> Unit,
    onGenerateRevision: () -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Learning Analytics",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Real performance metrics computed strictly from your quiz attempts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (attempts.isEmpty()) {
            item {
                StudyCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EmptyStudyIllustration()
                        Text(
                            text = "No quiz history yet",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Complete your first quiz to unlock accuracy charts, strong & weak topic detection, and personalized revision tips.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onStartQuiz,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("analytics_start_quiz_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                        ) {
                            Text("Start a Quiz")
                        }
                    }
                }
            }
            return@LazyColumn
        }

        // Summary 2x2 KPIs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnalyticsStatCard("Attempted", "${metrics.totalQuestionsAttempted}", IndigoPrimary, Modifier.weight(1f))
                    AnalyticsStatCard("Accuracy", "${metrics.accuracyPercent}%", EmeraldTeal, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnalyticsStatCard("Correct", "${metrics.totalCorrect}", EmeraldTeal, Modifier.weight(1f))
                    AnalyticsStatCard("Incorrect", "${metrics.totalWrong}", CoralError, Modifier.weight(1f))
                }
            }
        }

        // Recommended Topics to Revise
        if (metrics.recommendedTopics.isNotEmpty()) {
            item {
                StudyCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recommended to Revise",
                                style = MaterialTheme.typography.titleMedium
                            )
                            PillBadge(
                                text = "AI Ready",
                                backgroundColor = IndigoContainer,
                                contentColor = IndigoPrimary
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            metrics.recommendedTopics.forEach { topic ->
                                PillBadge(
                                    text = topic,
                                    backgroundColor = AmberContainer,
                                    contentColor = AmberStreakText
                                )
                            }
                        }
                        Button(
                            onClick = onGenerateRevision,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("analytics_revision_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Weak-Topic Revision")
                        }
                    }
                }
            }
        }

        // Strong & Weak Topics
        if (metrics.strongTopics.isNotEmpty()) {
            item {
                TopicListCard(
                    title = "Strong Topics",
                    topics = metrics.strongTopics,
                    isStrong = true
                )
            }
        }

        if (metrics.weakTopics.isNotEmpty()) {
            item {
                TopicListCard(
                    title = "Weak Topics",
                    topics = metrics.weakTopics,
                    isStrong = false
                )
            }
        }

        // Recent Quiz Attempts
        item {
            Text(
                text = "Recent Quiz Attempts",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(attempts, key = { it.id }) { attempt ->
            val dateStr = SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()).format(Date(attempt.completedAt))
            val badgeColor = when {
                attempt.accuracyPercent >= 75 -> EmeraldTeal
                attempt.accuracyPercent >= 50 -> AmberStreakText
                else -> CoralError
            }
            val badgeBg = when {
                attempt.accuracyPercent >= 75 -> EmeraldContainer
                attempt.accuracyPercent >= 50 -> AmberContainer
                else -> CoralContainer
            }

            StudyCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("attempt_card_${attempt.id}"),
                onClick = { onOpenAttempt(attempt) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconBadgeBox(
                            icon = Icons.Rounded.History,
                            backgroundColor = IndigoSoftSurface,
                            iconTint = IndigoPrimary,
                            size = 40.dp,
                            cornerRadius = 12.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.noteTitle,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$dateStr • ${attempt.correctCount}/${attempt.totalQuestions} correct • ${attempt.difficulty}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        PillBadge(
                            text = "${attempt.accuracyPercent}%",
                            backgroundColor = badgeBg,
                            contentColor = badgeColor
                        )
                    }
                    if (attempt.wrongCount > 0) {
                        Surface(
                            onClick = { onRetryWeak(attempt) },
                            shape = RoundedCornerShape(10.dp),
                            color = IndigoSoftSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Retry ${attempt.wrongCount} weak ${if (attempt.wrongCount == 1) "question" else "questions"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IndigoPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun AnalyticsStatCard(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    StudyCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = valueColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TopicListCard(
    title: String,
    topics: List<TopicStat>,
    isStrong: Boolean
) {
    val barColor = if (isStrong) EmeraldTeal else CoralError
    val icon = if (isStrong) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown
    val iconBg = if (isStrong) EmeraldContainer else CoralContainer

    StudyCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconBadgeBox(
                    icon = icon,
                    backgroundColor = iconBg,
                    iconTint = barColor,
                    size = 36.dp,
                    cornerRadius = 10.dp,
                    iconSize = 18.dp
                )
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            topics.forEach { stat ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stat.topic,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${stat.accuracyPercent}% (${stat.correct}/${stat.attempted})",
                            style = MaterialTheme.typography.labelSmall,
                            color = barColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { stat.accuracyPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
