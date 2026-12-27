package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.StudyNote
import com.example.ui.components.AiTutorAvatar
import com.example.ui.components.EmptyStudyIllustration
import com.example.ui.components.IconBadgeBox
import com.example.ui.components.PillBadge
import com.example.ui.components.StudyCard
import com.example.ui.theme.AcademicBlue
import com.example.ui.theme.AcademicBlueContainer
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.AmberStreakText
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSoftSurface
import com.example.viewmodel.DashboardMetrics
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    notes: List<StudyNote>,
    metrics: DashboardMetrics,
    onOpenUpload: () -> Unit,
    onOpenQuizConfig: (Long?) -> Unit,
    onOpenTutor: () -> Unit,
    onExplainTopic: (StudyNote, String) -> Unit,
    onOpenRevision: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header + Streak Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(IndigoPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = "AI Study Buddy",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "AI Study Buddy",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Prototype Simulation",
                                style = MaterialTheme.typography.labelSmall,
                                color = IndigoPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                PillBadge(
                    text = if (metrics.streakDays == 1) "1 Day Streak" else "${metrics.streakDays} Day Streak",
                    backgroundColor = AmberContainer,
                    contentColor = AmberStreakText,
                    leadingIcon = Icons.Rounded.LocalFireDepartment
                )
            }
        }

        // Welcome Headline
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Welcome back!",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (metrics.totalNotes == 0) {
                        "Upload your notes to turn them into smart quizzes."
                    } else {
                        "You have ${metrics.totalNotes} study ${if (metrics.totalNotes == 1) "deck" else "decks"} ready to master."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 2-column KPI Cards (inspired by EduFlow)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricProgressCard(
                    label = "Questions Done",
                    value = "${metrics.totalQuestionsAttempted}",
                    caption = "${metrics.totalNotes} Notes",
                    progress = (metrics.totalQuestionsAttempted / 50f).coerceIn(0f, 1f),
                    icon = Icons.Rounded.TaskAlt,
                    iconBg = IndigoContainer,
                    iconTint = IndigoPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricProgressCard(
                    label = "Mastery Level",
                    value = if (metrics.totalQuestionsAttempted == 0) "—" else "${metrics.accuracyPercent}%",
                    caption = "Accuracy",
                    progress = if (metrics.totalQuestionsAttempted == 0) 0f else metrics.accuracyPercent / 100f,
                    icon = Icons.Rounded.Star,
                    iconBg = EmeraldContainer,
                    iconTint = EmeraldTeal,
                    barColor = EmeraldTeal,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Featured AI Tutor Card
        item {
            val weakTopic = metrics.weakTopics.firstOrNull()?.topic
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AiTutorAvatar(size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Your AI Study Tutor",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Grounded strictly in your notes",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldTeal
                            )
                        }
                    }
                    Text(
                        text = when {
                            weakTopic != null ->
                                "I noticed you missed questions on \"$weakTopic\". Want a quick plain-English refresher from your notes?"
                            notes.isNotEmpty() ->
                                "Ready to quiz yourself on \"${notes.first().title}\" or ask questions strictly from your notes?"
                            else ->
                                "Paste or upload your PDF, TXT, or DOCX notes. I'll extract key concepts and generate custom quizzes."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            if (notes.isEmpty()) onOpenUpload() else onOpenTutor()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dashboard_ai_tutor_cta"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                    ) {
                        Text(
                            text = if (notes.isEmpty()) "Upload Your First Notes" else "Start AI Session",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Quick Actions 2x2 Grid inside Soft Lavender container (matches EduFlow Quick Links)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = IndigoContainer.copy(alpha = 0.72f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickActionTile(
                            label = "Upload Notes",
                            icon = Icons.Rounded.UploadFile,
                            tint = IndigoPrimary,
                            onClick = onOpenUpload,
                            testTag = "quick_action_upload",
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            label = "Quiz Gen",
                            icon = Icons.Rounded.Quiz,
                            tint = AcademicBlue,
                            onClick = { onOpenQuizConfig(notes.firstOrNull()?.id) },
                            testTag = "quick_action_quiz",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickActionTile(
                            label = "Explain Topic",
                            icon = Icons.Rounded.Lightbulb,
                            tint = AmberStreak,
                            onClick = {
                                val firstNote = notes.firstOrNull()
                                if (firstNote != null) {
                                    val topic = firstNote.topics.firstOrNull() ?: firstNote.title
                                    onExplainTopic(firstNote, topic)
                                } else {
                                    onOpenUpload()
                                }
                            },
                            testTag = "quick_action_explain",
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            label = "Revision",
                            icon = Icons.Rounded.AutoAwesome,
                            tint = EmeraldTeal,
                            onClick = {
                                if (notes.isNotEmpty()) onOpenRevision() else onOpenUpload()
                            },
                            testTag = "quick_action_revision",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Recent Study Notes section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Study Notes",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (notes.isNotEmpty()) {
                    TextButton(
                        onClick = onOpenUpload,
                        modifier = Modifier.testTag("dashboard_view_all_notes")
                    ) {
                        Text("View All", color = IndigoPrimary)
                    }
                }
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
                            text = "No study notes yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Upload a PDF, TXT, or DOCX file—or paste lecture notes to create your first personalized AI quiz.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onOpenUpload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("empty_state_add_notes_cta"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                        ) {
                            Text("Add Study Notes")
                        }
                    }
                }
            }
        } else {
            items(notes.take(4), key = { it.id }) { note ->
                RecentNoteCard(
                    note = note,
                    onClick = { onOpenQuizConfig(note.id) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetricProgressCard(
    label: String,
    value: String,
    caption: String,
    progress: Float,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    barColor: Color = IndigoPrimary,
    modifier: Modifier = Modifier
) {
    StudyCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadgeBox(
                    icon = icon,
                    backgroundColor = iconBg,
                    iconTint = iconTint,
                    size = 38.dp,
                    cornerRadius = 12.dp,
                    iconSize = 20.dp
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            LinearProgressIndicator(
                progress = { progress },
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

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(82.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentNoteCard(
    note: StudyNote,
    onClick: () -> Unit
) {
    val (badgeBg, badgeTint, icon) = when (note.fileType.uppercase()) {
        "PDF" -> Triple(AcademicBlueContainer, AcademicBlue, Icons.Rounded.PictureAsPdf)
        "DOCX" -> Triple(IndigoContainer, IndigoPrimary, Icons.Rounded.Description)
        else -> Triple(EmeraldContainer, EmeraldTeal, Icons.Rounded.MenuBook)
    }
    val dateStr = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(note.createdAt))

    StudyCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_note_card_${note.id}"),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadgeBox(
                icon = icon,
                backgroundColor = badgeBg,
                iconTint = badgeTint,
                size = 44.dp,
                cornerRadius = 12.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${note.fileType} • $dateStr • ${note.topics.size.coerceAtLeast(1)} topics",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            PillBadge(
                text = "Quiz",
                backgroundColor = IndigoSoftSurface,
                contentColor = IndigoPrimary
            )
        }
    }
}
