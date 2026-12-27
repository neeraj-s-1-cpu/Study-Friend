package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.QuestionType
import com.example.ui.components.CircularGauge
import com.example.ui.components.ErrorBanner
import com.example.ui.components.PillBadge
import com.example.ui.components.StudyCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreakText
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSoftSurface
import com.example.viewmodel.ActiveQuizState
import com.example.viewmodel.AsyncStatus

@Composable
fun ActiveQuizScreen(
    state: ActiveQuizState,
    onSelectAnswer: (String, String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onSubmitConfirmed: () -> Unit,
    onExitQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, BOOKMARKED, UNANSWERED

    BackHandler {
        if (!state.isSubmitting) showExitDialog = true
    }

    val questions = state.questions
    if (questions.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (state.status is AsyncStatus.Error) {
                ErrorBanner(message = state.status.message)
            } else {
                CircularProgressIndicator(color = IndigoPrimary)
            }
        }
        return
    }

    val currentIndex = state.currentIndex.coerceIn(0, questions.lastIndex)
    val currentQuestion = questions[currentIndex]
    val answeredCount = state.answers.count { it.value.isNotBlank() }
    val completionFraction = answeredCount.toFloat() / questions.size.toFloat()
    val isBookmarked = state.bookmarkedIds.contains(currentQuestion.questionId)
    val selectedAnswer = state.answers[currentQuestion.questionId].orEmpty()

    val minutes = state.remainingSeconds / 60
    val secs = state.remainingSeconds % 60
    val timerText = "%d:%02d".format(minutes, secs)
    val timerFraction = if (state.totalSeconds > 0) {
        state.remainingSeconds.toFloat() / state.totalSeconds.toFloat()
    } else 1f
    val timerColor = when {
        state.remainingSeconds <= 20 -> CoralError
        state.remainingSeconds <= 60 -> AmberStreakText
        else -> EmeraldTeal
    }

    if (showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("Submit Quiz?") },
            text = {
                Text(
                    "You have answered $answeredCount of ${questions.size} questions. " +
                        "Once submitted, AI will evaluate your answers and reveal explanations."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        onSubmitConfirmed()
                    },
                    enabled = !state.isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal),
                    modifier = Modifier.testTag("confirm_submit_quiz_button")
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text("Keep Working")
                }
            }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Leave Quiz?") },
            text = { Text("Your current quiz progress will be lost if you exit before submitting.") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExitQuiz()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralError)
                ) {
                    Text("Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Stay")
                }
            }
        )
    }

    if (state.isSubmitting) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = IndigoPrimary,
                    strokeWidth = 4.dp
                )
                Text(
                    text = "Evaluating your answers…",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Semantically grading open answers and gathering explanations from your notes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Exam Bar Card (inspired by Screenshot 3)
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = { showExitDialog = true },
                                modifier = Modifier.testTag("quiz_exit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Exit quiz"
                                )
                            }
                            Column {
                                Text(
                                    text = state.note?.title ?: "Study Quiz",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.difficultyLabel} • Completed ($answeredCount/${questions.size})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = { showSubmitDialog = true },
                            enabled = !state.isSubmitting,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("submit_quiz_button"),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal),
                            contentPadding = PaddingValues(horizontal = 18.dp)
                        ) {
                            Text(
                                text = "Submit",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { completionFraction },
                            modifier = Modifier
                                .weight(1f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = EmeraldTeal,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            text = "${(completionFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldTeal
                        )
                    }
                }
            }
        }

        if (state.status is AsyncStatus.Error) {
            item { ErrorBanner(message = state.status.message) }
        }

        if (!state.warningBanner.isNullOrBlank()) {
            item {
                PillBadge(
                    text = state.warningBanner,
                    backgroundColor = AmberContainer,
                    contentColor = AmberStreakText,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Compact Timer + Navigator Card (mirrors Screenshot 3 right sidebar adapted cleanly for mobile!)
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (state.timerEnabled) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularGauge(
                                    progress = timerFraction,
                                    valueText = timerText,
                                    activeColor = timerColor,
                                    size = 64.dp,
                                    strokeWidth = 6.dp
                                )
                                Column {
                                    Text(
                                        text = "Timer Remaining",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Auto-submits at 0:00",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Untimed Practice",
                                style = MaterialTheme.typography.labelLarge,
                                color = IndigoPrimary
                            )
                        }
                        PillBadge(
                            text = "${state.bookmarkedIds.size} Saved",
                            backgroundColor = IndigoSoftSurface,
                            contentColor = IndigoPrimary,
                            leadingIcon = Icons.Rounded.Bookmark
                        )
                    }

                    // Filter chips
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "All", "BOOKMARKED" to "Bookmarked", "UNANSWERED" to "Unanswered")
                            .forEach { (key, label) ->
                                val selected = filterMode == key
                                Surface(
                                    onClick = { filterMode = key },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) IndigoPrimary else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                    }

                    // Numbered Question Navigator
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(questions) { index, q ->
                            val isAns = !state.answers[q.questionId].isNullOrBlank()
                            val isBm = state.bookmarkedIds.contains(q.questionId)
                            val showItem = when (filterMode) {
                                "BOOKMARKED" -> isBm
                                "UNANSWERED" -> !isAns
                                else -> true
                            }
                            if (showItem) {
                                val isCurrent = index == currentIndex
                                Surface(
                                    onClick = { onGoToQuestion(index) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("nav_q_${index + 1}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isCurrent -> IndigoPrimary
                                        isAns -> EmeraldContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isCurrent -> IndigoPrimary
                                            isAns -> EmeraldTeal.copy(alpha = 0.4f)
                                            else -> MaterialTheme.colorScheme.outline
                                        }
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isCurrent -> Color.White
                                                isAns -> EmeraldTeal
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Main Question Card (matches Screenshot 3 Question layout)
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PillBadge(
                                text = "Question ${currentIndex + 1}",
                                backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                            PillBadge(
                                text = currentQuestion.questionType.shortLabel,
                                backgroundColor = IndigoContainer,
                                contentColor = IndigoPrimary
                            )
                            PillBadge(
                                text = currentQuestion.difficulty,
                                backgroundColor = AmberContainer,
                                contentColor = AmberStreakText
                            )
                        }
                        Surface(
                            onClick = { onToggleBookmark(currentQuestion.questionId) },
                            shape = CircleShape,
                            color = if (isBookmarked) IndigoPrimary else IndigoContainer,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bookmark_question_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark question",
                                    tint = if (isBookmarked) Color.White else IndigoPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = currentQuestion.question,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    when (currentQuestion.questionType) {
                        QuestionType.MCQ, QuestionType.TRUE_FALSE -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                currentQuestion.options.forEachIndexed { idx, optionText ->
                                    val badgeLabel = if (currentQuestion.questionType == QuestionType.TRUE_FALSE) {
                                        if (idx == 0) "T" else "F"
                                    } else {
                                        ('A' + idx).toString()
                                    }
                                    val isSelected = selectedAnswer == optionText
                                    Surface(
                                        onClick = { onSelectAnswer(currentQuestion.questionId, optionText) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("option_${idx}"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) IndigoPrimary else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) IndigoPrimary else MaterialTheme.colorScheme.outline
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(
                                                        if (isSelected) Color.White
                                                        else MaterialTheme.colorScheme.surfaceVariant
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = badgeLabel,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) IndigoPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = optionText,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected option",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        QuestionType.FILL_BLANK, QuestionType.SHORT_ANSWER -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = selectedAnswer,
                                    onValueChange = { onSelectAnswer(currentQuestion.questionId, it) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("open_answer_input"),
                                    minLines = if (currentQuestion.questionType == QuestionType.SHORT_ANSWER) 3 else 1,
                                    label = {
                                        Text(
                                            if (currentQuestion.questionType == QuestionType.FILL_BLANK)
                                                "Missing word or phrase"
                                            else "Your answer"
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            if (currentQuestion.questionType == QuestionType.FILL_BLANK)
                                                "Enter the missing term…"
                                            else "Explain in your own words — AI grades semantically…"
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = IndigoPrimary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    )
                                )
                                Text(
                                    text = "AI evaluates meaning against your notes — exact wording is not required.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Bottom Prev / Counter / Next Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onGoToQuestion(currentIndex - 1) },
                            enabled = currentIndex > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("prev_question_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Previous")
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = IndigoContainer,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${currentIndex + 1} / ${questions.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IndigoPrimary
                                )
                            }
                        }
                        if (currentIndex < questions.lastIndex) {
                            Button(
                                onClick = { onGoToQuestion(currentIndex + 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("next_question_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                            ) {
                                Text("Next")
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        } else {
                            Button(
                                onClick = { showSubmitDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("finish_quiz_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldTeal)
                            ) {
                                Text("Submit")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}
