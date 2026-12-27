package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ai.configureAppCheck
import com.example.ui.components.AssistantBottomSheet
import com.example.ui.screens.ActiveQuizScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.QuizConfigScreen
import com.example.ui.screens.QuizResultsScreen
import com.example.ui.screens.TutorChatScreen
import com.example.ui.screens.UploadNotesScreen
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.StudyViewModel

private object Routes {
    const val DASHBOARD = "dashboard"
    const val NOTES = "notes"
    const val QUIZ_CONFIG = "quiz_config"
    const val ACTIVE_QUIZ = "active_quiz"
    const val QUIZ_RESULTS = "quiz_results"
    const val ANALYTICS = "analytics"
    const val TUTOR = "tutor"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryTabs = listOf(
    NavTab(Routes.DASHBOARD, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTab(Routes.NOTES, "Notes", Icons.Rounded.Description, Icons.Outlined.Description, "nav_notes"),
    NavTab(Routes.QUIZ_CONFIG, "Quiz", Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_quiz"),
    NavTab(Routes.ANALYTICS, "Stats", Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_analytics"),
    NavTab(Routes.TUTOR, "Tutor", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_tutor")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                StudyBuddyApp()
            }
        }
    }
}

@Composable
fun StudyBuddyApp(viewModel: StudyViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.DASHBOARD

    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val attempts by viewModel.attempts.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val selectedNoteId by viewModel.selectedNoteId.collectAsStateWithLifecycle()

    val stagedFileName by viewModel.stagedFileName.collectAsStateWithLifecycle()
    val stagedFileType by viewModel.stagedFileType.collectAsStateWithLifecycle()
    val stagedTitle by viewModel.stagedTitle.collectAsStateWithLifecycle()
    val stagedText by viewModel.stagedText.collectAsStateWithLifecycle()
    val uploadStatus by viewModel.uploadStatus.collectAsStateWithLifecycle()
    val uploadSuccessNoteId by viewModel.uploadSuccessNoteId.collectAsStateWithLifecycle()

    val quizConfig by viewModel.quizConfig.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val currentAttempt by viewModel.currentAttempt.collectAsStateWithLifecycle()
    val quizEvaluatedEvent by viewModel.quizEvaluatedEvent.collectAsStateWithLifecycle()

    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val tutorStreaming by viewModel.tutorStreaming.collectAsStateWithLifecycle()
    val tutorError by viewModel.tutorError.collectAsStateWithLifecycle()

    val assistantSheet by viewModel.assistantSheet.collectAsStateWithLifecycle()

    // Navigate smoothly to Results on both manual and timer auto-submit completion
    LaunchedEffect(quizEvaluatedEvent) {
        if (quizEvaluatedEvent > 0L && currentRoute == Routes.ACTIVE_QUIZ) {
            navController.navigate(Routes.QUIZ_RESULTS) {
                popUpTo(Routes.ACTIVE_QUIZ) { inclusive = true }
            }
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showChromeNav = currentRoute != Routes.ACTIVE_QUIZ && currentRoute != Routes.QUIZ_RESULTS

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showChromeNav && !isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = IndigoPrimary,
                                    selectedTextColor = IndigoPrimary,
                                    indicatorColor = IndigoContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChromeNav && isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = IndigoPrimary,
                                    selectedTextColor = IndigoPrimary,
                                    indicatorColor = IndigoContainer
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.DASHBOARD,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(Routes.DASHBOARD) {
                            DashboardScreen(
                                notes = notes,
                                metrics = metrics,
                                onOpenUpload = { navigateToTab(Routes.NOTES) },
                                onOpenQuizConfig = { noteId ->
                                    if (noteId != null) viewModel.setConfigNote(noteId)
                                    navigateToTab(Routes.QUIZ_CONFIG)
                                },
                                onOpenTutor = { navigateToTab(Routes.TUTOR) },
                                onExplainTopic = { note, topic -> viewModel.explainTopic(note, topic) },
                                onOpenRevision = { viewModel.generateSmartRevisionForWeakTopics() }
                            )
                        }

                        composable(Routes.NOTES) {
                            UploadNotesScreen(
                                notes = notes,
                                stagedFileName = stagedFileName,
                                stagedFileType = stagedFileType,
                                stagedTitle = stagedTitle,
                                stagedText = stagedText,
                                uploadStatus = uploadStatus,
                                uploadSuccessNoteId = uploadSuccessNoteId,
                                onDocumentPicked = viewModel::onDocumentPicked,
                                onTitleChanged = viewModel::updateStagedTitle,
                                onTextChanged = viewModel::updateStagedText,
                                onAnalyzeAndSave = viewModel::analyzeAndSaveCurrentMaterial,
                                onDismissStatus = viewModel::clearUploadStatus,
                                onConfigureQuiz = { noteId ->
                                    viewModel.setConfigNote(noteId)
                                    navigateToTab(Routes.QUIZ_CONFIG)
                                },
                                onExplainTopic = { note, topic -> viewModel.explainTopic(note, topic) },
                                onDeleteNote = viewModel::deleteNote,
                                onLoadSample = viewModel::loadSampleNoteIntoEditor
                            )
                        }

                        composable(Routes.QUIZ_CONFIG) {
                            QuizConfigScreen(
                                notes = notes,
                                config = quizConfig,
                                quizStatus = activeQuiz.status,
                                accuracyPercent = metrics.accuracyPercent,
                                totalAttempted = metrics.totalQuestionsAttempted,
                                onSelectNote = viewModel::setConfigNote,
                                onSelectCount = viewModel::setQuestionCount,
                                onSelectDifficulty = viewModel::setDifficulty,
                                onToggleQuestionType = viewModel::toggleQuestionType,
                                onToggleTimer = viewModel::setTimerEnabled,
                                onToggleAdaptive = viewModel::setAdaptiveDifficulty,
                                onOpenUpload = { navigateToTab(Routes.NOTES) },
                                onDismissError = viewModel::dismissQuizError,
                                onGenerateQuiz = {
                                    viewModel.generateQuiz {
                                        navController.navigate(Routes.ACTIVE_QUIZ)
                                    }
                                }
                            )
                        }

                        composable(Routes.ACTIVE_QUIZ) {
                            ActiveQuizScreen(
                                state = activeQuiz,
                                onSelectAnswer = viewModel::setAnswer,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onGoToQuestion = viewModel::goToQuestion,
                                onSubmitConfirmed = {
                                    viewModel.submitQuiz { }
                                },
                                onExitQuiz = {
                                    viewModel.stopTimer()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Routes.QUIZ_RESULTS) {
                            QuizResultsScreen(
                                attempt = currentAttempt,
                                onBack = { navigateToTab(Routes.ANALYTICS) },
                                onRetryWeak = { attempt ->
                                    viewModel.retryWeakQuestionsFromAttempt(attempt) {
                                        navController.navigate(Routes.ACTIVE_QUIZ)
                                    }
                                },
                                onNewQuiz = { noteId ->
                                    if (noteId > 0L) viewModel.setConfigNote(noteId)
                                    navigateToTab(Routes.QUIZ_CONFIG)
                                },
                                onSmartRevision = { attempt -> viewModel.generateSmartRevision(attempt) },
                                onExplainWeakTopic = { attempt ->
                                    val note = notes.firstOrNull { it.id == attempt.noteId } ?: notes.firstOrNull()
                                    val topic = attempt.results.firstOrNull { !it.isCorrect }?.question?.topic
                                        ?: attempt.results.firstOrNull()?.question?.topic
                                        ?: attempt.noteTitle
                                    if (note != null) {
                                        viewModel.explainTopic(note, topic)
                                    }
                                },
                                onOpenTutor = { navigateToTab(Routes.TUTOR) },
                                onOpenAnalytics = { navigateToTab(Routes.ANALYTICS) }
                            )
                        }

                        composable(Routes.ANALYTICS) {
                            AnalyticsScreen(
                                metrics = metrics,
                                attempts = attempts,
                                onOpenAttempt = { attempt ->
                                    viewModel.openAttemptResult(attempt)
                                    navController.navigate(Routes.QUIZ_RESULTS)
                                },
                                onRetryWeak = { attempt ->
                                    viewModel.retryWeakQuestionsFromAttempt(attempt) {
                                        navController.navigate(Routes.ACTIVE_QUIZ)
                                    }
                                },
                                onGenerateRevision = { viewModel.generateSmartRevisionForWeakTopics() },
                                onStartQuiz = { navigateToTab(Routes.QUIZ_CONFIG) }
                            )
                        }

                        composable(Routes.TUTOR) {
                            TutorChatScreen(
                                notes = notes,
                                selectedNoteId = selectedNoteId,
                                messages = tutorMessages,
                                isStreaming = tutorStreaming,
                                errorMessage = tutorError,
                                onSelectNote = viewModel::selectNote,
                                onSendMessage = viewModel::sendTutorMessage,
                                onOpenUpload = { navigateToTab(Routes.NOTES) }
                            )
                        }
                    }
                }
            }
        }
    }

    AssistantBottomSheet(
        state = assistantSheet,
        onDismiss = viewModel::closeAssistantSheet
    )
}
