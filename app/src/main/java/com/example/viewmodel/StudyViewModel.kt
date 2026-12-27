package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DocumentExtractor
import com.example.data.ExtractedDocument
import com.example.data.PrototypeData
import com.example.data.ai.PrototypeAiSimulator
import com.example.data.ai.StudyAiService
import com.example.data.local.StudyDatabase
import com.example.data.local.StudyRepository
import com.example.model.Difficulty
import com.example.model.QuestionType
import com.example.model.QuizAttempt
import com.example.model.QuizConfig
import com.example.model.QuizEvaluationItem
import com.example.model.QuizQuestion
import com.example.model.StudyNote
import com.example.model.TopicStat
import com.example.model.TutorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

private const val TAG = "StudyViewModel"

sealed interface AsyncStatus {
    data object Idle : AsyncStatus
    data class Loading(val message: String) : AsyncStatus
    data class Error(val message: String) : AsyncStatus
}

data class DashboardMetrics(
    val totalNotes: Int = 0,
    val totalQuestionsAttempted: Int = 0,
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    val accuracyPercent: Int = 0,
    val streakDays: Int = 0,
    val strongTopics: List<TopicStat> = emptyList(),
    val weakTopics: List<TopicStat> = emptyList(),
    val recommendedTopics: List<String> = emptyList()
)

data class ActiveQuizState(
    val note: StudyNote? = null,
    val difficultyLabel: String = "Mixed",
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val answers: Map<String, String> = emptyMap(),
    val bookmarkedIds: Set<String> = emptySet(),
    val timerEnabled: Boolean = true,
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val isSubmitting: Boolean = false,
    val status: AsyncStatus = AsyncStatus.Idle,
    val warningBanner: String? = null
)

data class AssistantSheetState(
    val isOpen: Boolean = false,
    val title: String = "",
    val topic: String = "",
    val content: String = "",
    val isStreaming: Boolean = false,
    val error: String? = null
)

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudyRepository(StudyDatabase.getInstance(application).studyDao())
    private val aiSimulator = PrototypeAiSimulator()
    private val aiService = StudyAiService()

    val isSimulationMode: Boolean = true

    init {
        seedPrototypeDataIfEmpty()
    }

    private fun seedPrototypeDataIfEmpty() {
        viewModelScope.launch {
            val prefs = getApplication<Application>().getSharedPreferences("study_buddy_proto", android.content.Context.MODE_PRIVATE)
            if (prefs.getBoolean("seeded_v1", false)) return@launch
            val existingNotes = repository.notes.first()
            if (existingNotes.isEmpty()) {
                val insertedNotes = PrototypeData.sampleNotes().map { note ->
                    val id = repository.saveNote(note)
                    note.copy(id = id)
                }
                PrototypeData.sampleAttempts(insertedNotes).forEach { attempt ->
                    repository.saveQuizAttempt(attempt)
                }
                insertedNotes.firstOrNull()?.id?.let { firstId ->
                    _selectedNoteId.value = firstId
                    _quizConfig.update { it.copy(noteId = firstId) }
                }
            }
            prefs.edit().putBoolean("seeded_v1", true).apply()
        }
    }

    fun loadSampleNoteIntoEditor() {
        _pendingPdfBytes.value = null
        _stagedFileName.value = "newton_laws_demo.txt"
        _stagedFileType.value = "TXT"
        _stagedTitle.value = "Physics: Newton's Laws of Motion"
        _stagedText.value = """
            Newton's First Law (Inertia) states that an object remains at rest or in uniform motion unless acted on by an external net force.
            Inertia is directly proportional to an object's mass: heavier objects resist changes in motion more strongly.
            Newton's Second Law states that force equals mass times acceleration (F = ma).
            Acceleration increases when net force increases and decreases when mass increases.
            Newton's Third Law states that for every action force there is an equal and opposite reaction force.
            Action and reaction forces act on two different interacting objects simultaneously.
        """.trimIndent()
        _uploadStatus.value = AsyncStatus.Idle
    }

    val notes: StateFlow<List<StudyNote>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attempts: StateFlow<List<QuizAttempt>> = repository.attempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topicStats: StateFlow<List<TopicStat>> = repository.topicStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(notes, attempts, topicStats) { n, a, t ->
        val totalAttempted = a.sumOf { it.totalQuestions }
        val totalCorrect = a.sumOf { it.correctCount }
        val totalWrong = a.sumOf { it.wrongCount }
        val accuracy = if (totalAttempted == 0) 0 else ((totalCorrect * 100.0) / totalAttempted).toInt()
        val strong = t.filter { it.accuracyPercent >= 70 }.sortedByDescending { it.accuracyPercent }
        val weak = t.filter { it.accuracyPercent < 70 }.sortedBy { it.accuracyPercent }
        val recommended = weak.take(4).map { it.topic }.ifEmpty {
            n.flatMap { it.topics }.distinct().take(3)
        }
        val streak = calculateStreakDays(a.map { it.completedAt } + n.map { it.createdAt })

        DashboardMetrics(
            totalNotes = n.size,
            totalQuestionsAttempted = totalAttempted,
            totalCorrect = totalCorrect,
            totalWrong = totalWrong,
            accuracyPercent = accuracy,
            streakDays = streak,
            strongTopics = strong,
            weakTopics = weak,
            recommendedTopics = recommended
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    // Selected note across Upload/Config/Tutor
    private val _selectedNoteId = MutableStateFlow<Long?>(null)
    val selectedNoteId: StateFlow<Long?> = _selectedNoteId.asStateFlow()

    // Upload / Paste state
    private val _uploadStatus = MutableStateFlow<AsyncStatus>(AsyncStatus.Idle)
    val uploadStatus: StateFlow<AsyncStatus> = _uploadStatus.asStateFlow()

    private val _stagedFileName = MutableStateFlow<String?>(null)
    val stagedFileName: StateFlow<String?> = _stagedFileName.asStateFlow()

    private val _stagedFileType = MutableStateFlow("PASTE")
    val stagedFileType: StateFlow<String> = _stagedFileType.asStateFlow()

    private val _stagedTitle = MutableStateFlow("")
    val stagedTitle: StateFlow<String> = _stagedTitle.asStateFlow()

    private val _stagedText = MutableStateFlow("")
    val stagedText: StateFlow<String> = _stagedText.asStateFlow()

    private val _pendingPdfBytes = MutableStateFlow<ByteArray?>(null)

    private val _uploadSuccessNoteId = MutableStateFlow<Long?>(null)
    val uploadSuccessNoteId: StateFlow<Long?> = _uploadSuccessNoteId.asStateFlow()

    // Quiz config state
    private val _quizConfig = MutableStateFlow(QuizConfig(noteId = 0L))
    val quizConfig: StateFlow<QuizConfig> = _quizConfig.asStateFlow()

    // Active Quiz state
    private val _activeQuiz = MutableStateFlow(ActiveQuizState())
    val activeQuiz: StateFlow<ActiveQuizState> = _activeQuiz.asStateFlow()

    // Latest evaluated attempt for Results screen
    private val _currentAttempt = MutableStateFlow<QuizAttempt?>(null)
    val currentAttempt: StateFlow<QuizAttempt?> = _currentAttempt.asStateFlow()

    private val _quizEvaluatedEvent = MutableStateFlow(0L)
    val quizEvaluatedEvent: StateFlow<Long> = _quizEvaluatedEvent.asStateFlow()

    // AI Tutor chat
    private val _tutorMessages = MutableStateFlow<List<TutorMessage>>(emptyList())
    val tutorMessages: StateFlow<List<TutorMessage>> = _tutorMessages.asStateFlow()

    private val _tutorStreaming = MutableStateFlow(false)
    val tutorStreaming: StateFlow<Boolean> = _tutorStreaming.asStateFlow()

    private val _tutorError = MutableStateFlow<String?>(null)
    val tutorError: StateFlow<String?> = _tutorError.asStateFlow()

    // Explain / Smart Revision bottom sheet
    private val _assistantSheet = MutableStateFlow(AssistantSheetState())
    val assistantSheet: StateFlow<AssistantSheetState> = _assistantSheet.asStateFlow()

    private var timerJob: Job? = null
    private var quizSubmissionInFlight = false
    private val askedQuestionsByNote = mutableMapOf<Long, MutableList<String>>()

    fun selectNote(noteId: Long) {
        _selectedNoteId.value = noteId
        _quizConfig.update { it.copy(noteId = noteId) }
        _tutorMessages.value = emptyList()
        _tutorError.value = null
    }

    fun updateStagedTitle(value: String) {
        _stagedTitle.value = value
    }

    fun updateStagedText(value: String) {
        _stagedText.value = value
        if (_pendingPdfBytes.value != null) {
            _pendingPdfBytes.value = null
            _stagedFileType.value = "PASTE"
            _stagedFileName.value = null
        }
    }

    fun clearUploadStatus() {
        _uploadStatus.value = AsyncStatus.Idle
        _uploadSuccessNoteId.value = null
    }

    fun onDocumentPicked(uri: Uri) {
        viewModelScope.launch {
            _uploadStatus.value = AsyncStatus.Loading("Reading document…")
            when (val result = DocumentExtractor.extract(getApplication(), uri)) {
                is ExtractedDocument.TextContent -> {
                    _pendingPdfBytes.value = null
                    _stagedFileName.value = result.fileName
                    _stagedFileType.value = result.fileType
                    _stagedTitle.value = result.fileName.substringBeforeLast('.')
                        .replace('_', ' ')
                        .replace('-', ' ')
                        .trim()
                        .ifBlank { "Study Notes" }
                    _stagedText.value = result.text
                    _uploadStatus.value = AsyncStatus.Idle
                }
                is ExtractedDocument.PdfContent -> {
                    _stagedFileName.value = result.fileName
                    _stagedFileType.value = "PDF"
                    _stagedTitle.value = result.fileName.removeSuffix(".pdf")
                        .replace('_', ' ')
                        .replace('-', ' ')
                        .trim()
                        .ifBlank { "PDF Study Notes" }
                    if (result.localExtractedText.length >= 40) {
                        // Real text extracted locally — immediately ready to preview, edit, and analyze!
                        _pendingPdfBytes.value = null
                        _stagedText.value = result.localExtractedText
                        _uploadStatus.value = AsyncStatus.Idle
                    } else {
                        // Try Gemini multimodal PDF extraction for compressed/scanned PDFs
                        _pendingPdfBytes.value = result.bytes
                        _stagedText.value = ""
                        analyzeAndSaveCurrentMaterial()
                    }
                }
                is ExtractedDocument.Error -> {
                    _uploadStatus.value = AsyncStatus.Error(result.message)
                }
            }
        }
    }

    fun analyzeAndSaveCurrentMaterial() {
        val pdfBytes = _pendingPdfBytes.value
        val pastedText = _stagedText.value.trim()
        val titleInput = _stagedTitle.value.trim().ifBlank { "My Study Notes" }
        val fileName = _stagedFileName.value ?: "$titleInput.txt"
        val fileType = _stagedFileType.value

        if (pdfBytes == null && pastedText.length < 25) {
            _uploadStatus.value = AsyncStatus.Error(
                "Please upload a document or paste at least a couple sentences of study notes."
            )
            return
        }

        viewModelScope.launch {
            _uploadStatus.value = AsyncStatus.Loading(
                if (pdfBytes != null) "Extracting real text from PDF with Gemini AI…"
                else "Analyzing your notes…"
            )
            try {
                val analysis = if (pdfBytes != null) {
                    aiService.analyzePdfNotes(pdfBytes, fileName)
                } else {
                    aiSimulator.analyzeTextNotes(pastedText, titleInput)
                }

                val savedNote = StudyNote(
                    title = titleInput.takeIf { it.isNotBlank() && it != "My Study Notes" } ?: analysis.title,
                    fileName = fileName,
                    fileType = if (pdfBytes != null) "PDF" else fileType,
                    contentText = analysis.extractedText.ifBlank { pastedText },
                    summary = analysis.summary,
                    topics = analysis.topics,
                    concepts = analysis.concepts,
                    keyFacts = analysis.keyFacts
                )
                val newId = repository.saveNote(savedNote)
                _pendingPdfBytes.value = null
                _stagedText.value = ""
                _stagedTitle.value = ""
                _stagedFileName.value = null
                _stagedFileType.value = "PASTE"
                _selectedNoteId.value = newId
                _quizConfig.update { it.copy(noteId = newId) }
                _uploadStatus.value = AsyncStatus.Idle
                _uploadSuccessNoteId.value = newId
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Notes analysis timed out", e)
                _uploadStatus.value = AsyncStatus.Error("AI analysis timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Notes analysis failed", e)
                _uploadStatus.value = AsyncStatus.Error(
                    e.localizedMessage ?: "Failed to analyze your notes. Please try again."
                )
            }
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            repository.deleteNote(id)
            if (_selectedNoteId.value == id) {
                _selectedNoteId.value = null
            }
        }
    }

    // --- Quiz Config ---
    fun setConfigNote(noteId: Long) {
        _selectedNoteId.value = noteId
        _quizConfig.update { it.copy(noteId = noteId) }
    }

    fun setQuestionCount(count: Int) {
        _quizConfig.update { it.copy(questionCount = count) }
    }

    fun setDifficulty(difficulty: Difficulty) {
        _quizConfig.update { it.copy(difficulty = difficulty) }
    }

    fun toggleQuestionType(type: QuestionType) {
        _quizConfig.update { cfg ->
            val current = cfg.questionTypes.toMutableSet()
            if (current.contains(type)) {
                if (current.size > 1) current.remove(type)
            } else {
                current.add(type)
            }
            cfg.copy(questionTypes = current)
        }
    }

    fun setTimerEnabled(enabled: Boolean) {
        _quizConfig.update { it.copy(enableTimer = enabled) }
    }

    fun setAdaptiveDifficulty(enabled: Boolean) {
        _quizConfig.update { it.copy(adaptiveDifficulty = enabled) }
    }

    // --- Quiz Generation & Gameplay ---
    fun generateQuiz(onReady: () -> Unit) {
        val cfg = _quizConfig.value
        val targetNoteId = cfg.noteId.takeIf { it > 0L } ?: _selectedNoteId.value ?: notes.value.firstOrNull()?.id
        if (targetNoteId == null) {
            _activeQuiz.value = ActiveQuizState(
                status = AsyncStatus.Error("Please upload or select study notes first.")
            )
            return
        }

        val resolvedDifficulty = if (cfg.adaptiveDifficulty) {
            computeAdaptiveDifficulty(cfg.difficulty, dashboardMetrics.value)
        } else {
            cfg.difficulty
        }

        viewModelScope.launch {
            stopTimer()
            quizSubmissionInFlight = false
            _activeQuiz.value = ActiveQuizState(
                status = AsyncStatus.Loading("Crafting ${cfg.questionCount} questions from your notes…")
            )
            try {
                val note = repository.getNoteById(targetNoteId)
                    ?: throw IllegalStateException("Selected study note was not found.")
                val (questions, warning) = aiSimulator.generateQuiz(
                    note = note,
                    questionCount = cfg.questionCount,
                    difficulty = resolvedDifficulty,
                    questionTypes = cfg.questionTypes
                )
                if (questions.isEmpty()) {
                    _activeQuiz.value = ActiveQuizState(
                        note = note,
                        status = AsyncStatus.Error(
                            warning ?: "Your notes do not contain enough information to generate a quiz."
                        )
                    )
                    return@launch
                }

                askedQuestionsByNote.getOrPut(note.id) { mutableListOf() }
                    .addAll(questions.map { it.question })

                val totalSeconds = questions.size * 45
                _activeQuiz.value = ActiveQuizState(
                    note = note,
                    difficultyLabel = resolvedDifficulty.label,
                    questions = questions,
                    currentIndex = 0,
                    answers = emptyMap(),
                    bookmarkedIds = emptySet(),
                    timerEnabled = cfg.enableTimer,
                    totalSeconds = totalSeconds,
                    remainingSeconds = totalSeconds,
                    elapsedSeconds = 0,
                    isSubmitting = false,
                    status = AsyncStatus.Idle,
                    warningBanner = warning
                )
                startTimer(cfg.enableTimer)
                onReady()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _activeQuiz.value = ActiveQuizState(
                    status = AsyncStatus.Error("Quiz generation timed out. Please try again.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _activeQuiz.value = ActiveQuizState(
                    status = AsyncStatus.Error(
                        e.localizedMessage ?: "Failed to generate quiz. Please try again."
                    )
                )
            }
        }
    }

    fun retryWeakQuestionsFromAttempt(attempt: QuizAttempt, onReady: () -> Unit) {
        val weakQuestions = attempt.results.filter { !it.isCorrect }.map { it.question }
        if (weakQuestions.isEmpty()) return
        viewModelScope.launch {
            val note = repository.getNoteById(attempt.noteId)
            stopTimer()
            quizSubmissionInFlight = false
            val totalSeconds = weakQuestions.size * 45
            _activeQuiz.value = ActiveQuizState(
                note = note,
                difficultyLabel = "Weak Focus",
                questions = weakQuestions,
                currentIndex = 0,
                answers = emptyMap(),
                bookmarkedIds = emptySet(),
                timerEnabled = true,
                totalSeconds = totalSeconds,
                remainingSeconds = totalSeconds,
                elapsedSeconds = 0,
                isSubmitting = false,
                status = AsyncStatus.Idle
            )
            startTimer(true)
            onReady()
        }
    }

    fun setAnswer(questionId: String, answer: String) {
        _activeQuiz.update { state ->
            state.copy(answers = state.answers + (questionId to answer))
        }
    }

    fun toggleBookmark(questionId: String) {
        _activeQuiz.update { state ->
            val updated = state.bookmarkedIds.toMutableSet()
            if (!updated.add(questionId)) updated.remove(questionId)
            state.copy(bookmarkedIds = updated)
        }
    }

    fun goToQuestion(index: Int) {
        _activeQuiz.update { state ->
            val safe = index.coerceIn(0, (state.questions.size - 1).coerceAtLeast(0))
            state.copy(currentIndex = safe)
        }
    }

    fun submitQuiz(onEvaluated: () -> Unit) {
        // Strict double-submission guard
        if (quizSubmissionInFlight) return
        val snapshot = _activeQuiz.value
        if (snapshot.questions.isEmpty() || snapshot.isSubmitting) return

        quizSubmissionInFlight = true
        stopTimer()
        _activeQuiz.update {
            it.copy(
                isSubmitting = true,
                status = AsyncStatus.Loading("Evaluating your answers with AI…")
            )
        }

        viewModelScope.launch {
            try {
                val note = snapshot.note
                val openEndedToGrade = snapshot.questions.filter { q ->
                    (q.questionType == QuestionType.SHORT_ANSWER || q.questionType == QuestionType.FILL_BLANK) &&
                        snapshot.answers[q.questionId].orEmpty().isNotBlank()
                }.map { q -> q to snapshot.answers[q.questionId].orEmpty().trim() }

                val aiGrades = if (note != null && openEndedToGrade.isNotEmpty()) {
                    aiSimulator.evaluateOpenAnswers(note, openEndedToGrade)
                } else emptyMap()

                val evaluatedItems = snapshot.questions.map { q ->
                    val userAnswer = snapshot.answers[q.questionId].orEmpty().trim()
                    if (userAnswer.isBlank()) {
                        QuizEvaluationItem(
                            question = q,
                            userAnswer = "Not answered",
                            isCorrect = false,
                            mistakeExplanation = "You skipped this question. Review the explanation from your notes below.",
                            scoreCredit = 0.0
                        )
                    } else if (aiGrades.containsKey(q.questionId)) {
                        val g = aiGrades.getValue(q.questionId)
                        QuizEvaluationItem(
                            question = q,
                            userAnswer = userAnswer,
                            isCorrect = g.isCorrect,
                            mistakeExplanation = g.mistakeExplanation.ifBlank { q.explanation },
                            scoreCredit = g.scoreCredit
                        )
                    } else {
                        val matches = normalizeAnswer(userAnswer) == normalizeAnswer(q.correctAnswer)
                        QuizEvaluationItem(
                            question = q,
                            userAnswer = userAnswer,
                            isCorrect = matches,
                            mistakeExplanation = if (matches) {
                                "Spot on! Your answer matches your study notes."
                            } else {
                                "You picked \"$userAnswer\", while your notes support \"${q.correctAnswer}\"."
                            },
                            scoreCredit = if (matches) 1.0 else 0.0
                        )
                    }
                }

                val correctCount = evaluatedItems.count { it.isCorrect }
                val wrongCount = evaluatedItems.size - correctCount
                val accuracy = if (evaluatedItems.isEmpty()) 0 else ((correctCount * 100.0) / evaluatedItems.size).toInt()

                val attempt = QuizAttempt(
                    noteId = note?.id ?: 0L,
                    noteTitle = note?.title ?: "Study Quiz",
                    difficulty = snapshot.difficultyLabel,
                    totalQuestions = evaluatedItems.size,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    accuracyPercent = accuracy,
                    durationSeconds = snapshot.elapsedSeconds.coerceAtLeast(1),
                    results = evaluatedItems
                )
                val id = repository.saveQuizAttempt(attempt)
                _currentAttempt.value = attempt.copy(id = id)
                _activeQuiz.update { it.copy(isSubmitting = false, status = AsyncStatus.Idle) }
                _quizEvaluatedEvent.value = System.currentTimeMillis()
                quizSubmissionInFlight = false
                onEvaluated()
            } catch (e: CancellationException) {
                quizSubmissionInFlight = false
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz evaluation failed", e)
                quizSubmissionInFlight = false
                _activeQuiz.update {
                    it.copy(
                        isSubmitting = false,
                        status = AsyncStatus.Error(e.localizedMessage ?: "Failed to evaluate quiz.")
                    )
                }
            }
        }
    }

    fun openAttemptResult(attempt: QuizAttempt) {
        _currentAttempt.value = attempt
    }

    fun dismissQuizError() {
        _activeQuiz.update { it.copy(status = AsyncStatus.Idle) }
    }

    // --- AI Tutor Chat ---
    fun sendTutorMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _tutorStreaming.value) return
        val noteId = _selectedNoteId.value ?: notes.value.firstOrNull()?.id
        val note = notes.value.firstOrNull { it.id == noteId }
        if (note == null) {
            _tutorError.value = "Please upload and select study notes first so I can answer from them."
            return
        }

        val userMsg = TutorMessage(id = UUID.randomUUID().toString(), isUser = true, text = trimmed)
        val placeholderId = UUID.randomUUID().toString()
        val historySnapshot = _tutorMessages.value.toList()

        _tutorError.value = null
        _tutorStreaming.value = true
        _tutorMessages.update {
            it + userMsg + TutorMessage(id = placeholderId, isUser = false, text = "")
        }

        viewModelScope.launch {
            try {
                val finalReply = aiSimulator.askTutorStream(
                    note = note,
                    history = historySnapshot,
                    userQuestion = trimmed
                ) { partial ->
                    _tutorMessages.update { list ->
                        list.map { msg -> if (msg.id == placeholderId) msg.copy(text = partial) else msg }
                    }
                }
                if (finalReply.isBlank()) {
                    _tutorError.value = "AI Tutor returned an empty response."
                    _tutorMessages.update { list -> list.filterNot { it.id == placeholderId } }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor timed out", e)
                _tutorError.value = "AI Tutor timed out. Please try again."
                _tutorMessages.update { list -> list.filterNot { it.id == placeholderId } }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor failed", e)
                _tutorError.value = e.localizedMessage ?: "Unable to reach AI Tutor."
                _tutorMessages.update { list -> list.filterNot { it.id == placeholderId } }
            } finally {
                _tutorStreaming.value = false
            }
        }
    }

    // --- Explain Topic & Smart Revision Sheet ---
    fun explainTopic(note: StudyNote, topic: String) {
        _assistantSheet.value = AssistantSheetState(
            isOpen = true,
            title = "Explain Simply",
            topic = topic,
            content = "",
            isStreaming = true
        )
        viewModelScope.launch {
            try {
                aiSimulator.explainTopicStream(note, topic) { partial ->
                    _assistantSheet.update { it.copy(content = partial) }
                }
                _assistantSheet.update { it.copy(isStreaming = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Explain topic failed", e)
                _assistantSheet.update {
                    it.copy(
                        isStreaming = false,
                        error = e.localizedMessage ?: "Failed to generate explanation."
                    )
                }
            }
        }
    }

    fun generateSmartRevision(attempt: QuizAttempt) {
        viewModelScope.launch {
            val note = repository.getNoteById(attempt.noteId) ?: notes.value.firstOrNull()
            if (note == null) return@launch
            val wrongItems = attempt.results.filter { !it.isCorrect }
            val weakTopics = wrongItems.map { it.question.topic }.distinct().ifEmpty { note.topics.take(3) }

            _assistantSheet.value = AssistantSheetState(
                isOpen = true,
                title = "Smart Revision Summary",
                topic = weakTopics.joinToString(", ").ifBlank { note.title },
                content = "",
                isStreaming = true
            )
            try {
                aiSimulator.generateSmartRevisionStream(note, weakTopics, wrongItems) { partial ->
                    _assistantSheet.update { it.copy(content = partial) }
                }
                _assistantSheet.update { it.copy(isStreaming = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Smart revision failed", e)
                _assistantSheet.update {
                    it.copy(
                        isStreaming = false,
                        error = e.localizedMessage ?: "Failed to generate revision summary."
                    )
                }
            }
        }
    }

    fun generateSmartRevisionForWeakTopics() {
        viewModelScope.launch {
            val note = notes.value.firstOrNull { it.id == _selectedNoteId.value } ?: notes.value.firstOrNull() ?: return@launch
            val weak = dashboardMetrics.value.weakTopics.map { it.topic }.ifEmpty { note.topics.take(3) }
            _assistantSheet.value = AssistantSheetState(
                isOpen = true,
                title = "Smart Revision Summary",
                topic = weak.joinToString(", ").ifBlank { note.title },
                content = "",
                isStreaming = true
            )
            try {
                aiSimulator.generateSmartRevisionStream(note, weak, emptyList()) { partial ->
                    _assistantSheet.update { it.copy(content = partial) }
                }
                _assistantSheet.update { it.copy(isStreaming = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Smart revision failed", e)
                _assistantSheet.update {
                    it.copy(
                        isStreaming = false,
                        error = e.localizedMessage ?: "Failed to generate revision summary."
                    )
                }
            }
        }
    }

    fun closeAssistantSheet() {
        _assistantSheet.update { it.copy(isOpen = false) }
    }

    // --- Helpers ---
    private fun startTimer(countdown: Boolean) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val curr = _activeQuiz.value
                if (curr.isSubmitting || curr.questions.isEmpty()) break
                val nextElapsed = curr.elapsedSeconds + 1
                val nextRemaining = (curr.remainingSeconds - 1).coerceAtLeast(0)
                _activeQuiz.update {
                    it.copy(elapsedSeconds = nextElapsed, remainingSeconds = nextRemaining)
                }
                if (countdown && nextRemaining == 0) {
                    // Auto-submit once when timer reaches 0 (guarded by quizSubmissionInFlight)
                    submitQuiz { }
                    break
                }
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }

    private fun normalizeAnswer(value: String): String =
        value.trim().lowercase().replace(Regex("[^a-z0-9 ]"), "").replace(Regex("\\s+"), " ")

    private fun computeAdaptiveDifficulty(requested: Difficulty, metrics: DashboardMetrics): Difficulty {
        if (metrics.totalQuestionsAttempted < 5) return requested
        return when {
            metrics.accuracyPercent >= 85 -> Difficulty.HARD
            metrics.accuracyPercent >= 60 -> Difficulty.MEDIUM
            else -> Difficulty.EASY
        }
    }

    private fun calculateStreakDays(timestamps: List<Long>): Int {
        if (timestamps.isEmpty()) return 0
        val dayKeys = timestamps.map { toDayKey(it) }.toSortedSet(compareByDescending { it })
        val today = toDayKey(System.currentTimeMillis())
        val yesterday = toDayKey(System.currentTimeMillis() - 86_400_000L)
        if (!dayKeys.contains(today) && !dayKeys.contains(yesterday)) return 0

        var streak = 0
        var cursorCal = Calendar.getInstance().apply {
            if (!dayKeys.contains(today)) add(Calendar.DAY_OF_YEAR, -1)
        }
        while (dayKeys.contains(toDayKey(cursorCal.timeInMillis))) {
            streak++
            cursorCal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    private fun toDayKey(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }
}
