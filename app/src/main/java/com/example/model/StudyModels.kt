package com.example.model

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
    MIXED("Mixed")
}

enum class QuestionType(val apiValue: String, val label: String, val shortLabel: String) {
    MCQ("MCQ", "Multiple Choice", "MCQ"),
    TRUE_FALSE("TRUE_FALSE", "True or False", "T/F"),
    FILL_BLANK("FILL_BLANK", "Fill in the Blanks", "Blank"),
    SHORT_ANSWER("SHORT_ANSWER", "Short Answer", "Short");

    companion object {
        fun fromApi(raw: String): QuestionType = when (raw.trim().uppercase()) {
            "TRUE_FALSE", "TRUE/FALSE", "BOOLEAN" -> TRUE_FALSE
            "FILL_BLANK", "FILL_IN_THE_BLANK", "FILL_IN_THE_BLANKS" -> FILL_BLANK
            "SHORT_ANSWER", "SHORT" -> SHORT_ANSWER
            else -> MCQ
        }
    }
}

data class ConceptDefinition(
    val term: String,
    val definition: String
)

data class StudyNote(
    val id: Long = 0,
    val title: String,
    val fileName: String,
    val fileType: String, // "PDF", "TXT", "DOCX", "PASTE"
    val contentText: String,
    val summary: String = "",
    val topics: List<String> = emptyList(),
    val concepts: List<ConceptDefinition> = emptyList(),
    val keyFacts: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class NoteAnalysisResult(
    val title: String,
    val extractedText: String,
    val summary: String,
    val topics: List<String>,
    val concepts: List<ConceptDefinition>,
    val keyFacts: List<String>,
    val sufficientContent: Boolean,
    val warningMessage: String? = null
)

data class QuizQuestion(
    val questionId: String,
    val topic: String,
    val difficulty: String,
    val questionType: QuestionType,
    val question: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val explanation: String,
    val sourceReference: String
)

data class QuizEvaluationItem(
    val question: QuizQuestion,
    val userAnswer: String,
    val isCorrect: Boolean,
    val mistakeExplanation: String,
    val scoreCredit: Double = if (isCorrect) 1.0 else 0.0
)

data class QuizAttempt(
    val id: Long = 0,
    val noteId: Long,
    val noteTitle: String,
    val difficulty: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val accuracyPercent: Int,
    val durationSeconds: Int,
    val results: List<QuizEvaluationItem>,
    val completedAt: Long = System.currentTimeMillis()
)

data class TopicStat(
    val topic: String,
    val attempted: Int,
    val correct: Int,
    val lastPracticedAt: Long
) {
    val accuracyPercent: Int
        get() = if (attempted == 0) 0 else ((correct * 100.0) / attempted).toInt()
}

data class TutorMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class QuizConfig(
    val noteId: Long,
    val questionCount: Int = 5,
    val difficulty: Difficulty = Difficulty.MIXED,
    val questionTypes: Set<QuestionType> = setOf(
        QuestionType.MCQ,
        QuestionType.TRUE_FALSE,
        QuestionType.FILL_BLANK,
        QuestionType.SHORT_ANSWER
    ),
    val enableTimer: Boolean = true,
    val adaptiveDifficulty: Boolean = true
)
