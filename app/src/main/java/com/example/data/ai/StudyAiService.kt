package com.example.data.ai

import android.util.Log
import com.example.model.ConceptDefinition
import com.example.model.Difficulty
import com.example.model.NoteAnalysisResult
import com.example.model.QuestionType
import com.example.model.QuizEvaluationItem
import com.example.model.QuizQuestion
import com.example.model.StudyNote
import com.example.model.TutorMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "StudyAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class ShortAnswerGrade(
    val questionId: String,
    val isCorrect: Boolean,
    val scoreCredit: Double,
    val mistakeExplanation: String
)

class StudyAiService {

    // --- Schemas ---
    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Concise descriptive title for these study notes"),
            "extracted_text" to Schema.string(description = "Clean readable extracted text from the material (for PDFs, preserve full key study content verbatim; for text input, keep concise cleaned copy)"),
            "summary" to Schema.string(description = "2-4 sentence factual summary strictly grounded in the provided material"),
            "topics" to Schema.array(
                items = Schema.string(),
                description = "Main topics and subtopics explicitly present in the notes"
            ),
            "concepts" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "term" to Schema.string(),
                        "definition" to Schema.string()
                    )
                ),
                description = "Important concepts and definitions found strictly in the notes"
            ),
            "key_facts" to Schema.array(
                items = Schema.string(),
                description = "Important factual points directly stated in the notes"
            ),
            "sufficient_content" to Schema.boolean(description = "True if the notes contain enough factual content to generate meaningful quiz questions"),
            "warning_message" to Schema.string(description = "If insufficient content, explain clearly why")
        ),
        optionalProperties = listOf("warning_message")
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "sufficient_content" to Schema.boolean(description = "True if enough facts exist in the notes to generate the requested questions"),
            "warning_message" to Schema.string(description = "Reason if insufficient content"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question_id" to Schema.string(),
                        "topic" to Schema.string(),
                        "difficulty" to Schema.enumeration(listOf("Easy", "Medium", "Hard")),
                        "question_type" to Schema.enumeration(
                            listOf("MCQ", "TRUE_FALSE", "FILL_BLANK", "SHORT_ANSWER")
                        ),
                        "question" to Schema.string(),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 options for MCQ, ['True', 'False'] for TRUE_FALSE, empty array for FILL_BLANK and SHORT_ANSWER"
                        ),
                        "correct_answer" to Schema.string(description = "Exact matching option text for MCQ/TRUE_FALSE, exact missing phrase for FILL_BLANK, ideal concise answer for SHORT_ANSWER"),
                        "explanation" to Schema.string(description = "Clear explanation of why the correct answer is right based strictly on the notes"),
                        "source_reference" to Schema.string(description = "Brief direct excerpt or section reference from the uploaded notes supporting this answer")
                    )
                )
            )
        ),
        optionalProperties = listOf("warning_message")
    )

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "evaluations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question_id" to Schema.string(),
                        "is_correct" to Schema.boolean(),
                        "score_credit" to Schema.double(description = "1.0 for fully correct, 0.5 for partially correct, 0.0 for incorrect"),
                        "mistake_explanation" to Schema.string(description = "Simple, encouraging explanation comparing the student's answer to the correct answer from the notes")
                    )
                )
            )
        )
    )

    // --- Lazy Primary & Fallback Models ---
    private fun jsonModel(modelName: String, level: ThinkingLevel, schema: Schema, maxTokens: Int): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "You are AI Study Buddy, a rigorous academic tutor. " +
                        "STRICT RULE: Use ONLY facts explicitly present in the student's provided study notes. " +
                        "Never invent facts, never use outside knowledge, and never claim information is in the notes when it is not."
                )
            }
        )

    private fun textModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = content {
                text(
                    "You are AI Study Buddy, a supportive and crystal-clear tutor. " +
                        "Answer strictly using the student's provided study notes. " +
                        "If a question cannot be answered from the notes, politely state that the notes do not cover it."
                )
            }
        )

    private val primaryAnalysisModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, analysisSchema, 8192) }
    private val fallbackAnalysisModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, analysisSchema, 8192) }

    private val primaryQuizModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, quizSchema, 8192) }
    private val fallbackQuizModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, quizSchema, 8192) }

    private val primaryEvalModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, evaluationSchema, 4096) }
    private val fallbackEvalModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, evaluationSchema, 4096) }

    private val primaryChatModel by lazy { textModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChatModel by lazy { textModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // --- Failover Runner ---
    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: Content
    ): String = runWithFallback(primary, fallback) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        buffer.toString()
    }

    // --- Public AI Operations ---

    suspend fun analyzeTextNotes(rawText: String, suggestedTitle: String): NoteAnalysisResult {
        val trimmed = rawText.trim().take(28_000)
        val prompt = content {
            text(
                """
                Analyze the following student study notes and extract ONLY information explicitly present in them.
                Suggested title: "$suggestedTitle"
                Keep `extracted_text` concise (up to 400 chars summary preview) OR preserve core text since we already store the raw text separately.
                Determine whether `sufficient_content` is true (at least 2-3 factual statements or definitions suitable for quiz questions).

                STUDY NOTES:
                $trimmed
                """.trimIndent()
            )
        }
        val json = streamJson(primaryAnalysisModel, fallbackAnalysisModel, prompt)
        return parseAnalysisJson(json, fallbackTitle = suggestedTitle, rawTextOverride = rawText.trim())
    }

    suspend fun analyzePdfNotes(pdfBytes: ByteArray, fileName: String): NoteAnalysisResult {
        val prompt = content {
            text(
                """
                Extract the study text from this PDF document ("$fileName") into `extracted_text` faithfully (do NOT invent anything not in the PDF).
                Then identify the main topics, concepts with definitions, key facts, and a concise summary strictly from this PDF.
                Set `sufficient_content` to true if there is enough study material to create quiz questions.
                """.trimIndent()
            )
            inlineData(pdfBytes, "application/pdf")
        }
        val json = streamJson(primaryAnalysisModel, fallbackAnalysisModel, prompt)
        return parseAnalysisJson(json, fallbackTitle = fileName.removeSuffix(".pdf"), rawTextOverride = null)
    }

    suspend fun generateQuiz(
        note: StudyNote,
        questionCount: Int,
        difficulty: Difficulty,
        questionTypes: Set<QuestionType>,
        previousQuestions: List<String> = emptyList()
    ): Pair<List<QuizQuestion>, String?> {
        val typeList = questionTypes.joinToString(", ") { it.apiValue }
        val avoidBlock = if (previousQuestions.isNotEmpty()) {
            "\nAvoid repeating these previously asked questions:\n" +
                previousQuestions.takeLast(15).joinToString("\n") { "- $it" }
        } else ""

        val prompt = content {
            text(
                """
                Generate exactly $questionCount quiz questions based STRICTLY on the study notes below.
                - Difficulty: ${difficulty.label}
                - Allowed question types: $typeList (distribute fairly across the selected types)
                - For MCQ: provide exactly 4 distinct options; `correct_answer` MUST match one option verbatim.
                - For TRUE_FALSE: `options` must be ["True", "False"]; `correct_answer` must be "True" or "False".
                - For FILL_BLANK: write a sentence with a single blank shown as `____`; `options` must be empty []; `correct_answer` is the exact word or short phrase.
                - For SHORT_ANSWER: `options` must be empty []; `correct_answer` is a concise ideal answer drawn strictly from the notes.
                - Every question MUST include `topic`, `explanation`, and `source_reference` (short verbatim snippet from the notes).
                - If the notes do NOT contain enough information for $questionCount distinct grounded questions, set `sufficient_content` to false and explain in `warning_message`.
                $avoidBlock

                STUDY NOTES TITLE: ${note.title}
                STUDY NOTES CONTENT:
                ${note.contentText.take(26_000)}
                """.trimIndent()
            )
        }

        val rawJson = streamJson(primaryQuizModel, fallbackQuizModel, prompt)
        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty quiz response. Please try again.")
        }

        val root = JSONObject(rawJson)
        val sufficient = root.optBoolean("sufficient_content", true)
        val warning = root.optString("warning_message").trim().takeIf { it.isNotEmpty() }
        val arr = root.optJSONArray("questions") ?: JSONArray()

        val validated = mutableListOf<QuizQuestion>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val qText = obj.optString("question").trim()
            val correct = obj.optString("correct_answer").trim()
            if (qText.isEmpty() || correct.isEmpty()) continue

            val type = QuestionType.fromApi(obj.optString("question_type", "MCQ"))
            val optArr = obj.optJSONArray("options") ?: JSONArray()
            val options = (0 until optArr.length()).mapNotNull { optArr.optString(it).trim().takeIf(String::isNotEmpty) }

            val normalizedOptions = when (type) {
                QuestionType.TRUE_FALSE -> listOf("True", "False")
                QuestionType.MCQ -> if (options.size >= 2) options.take(4) else continue
                else -> emptyList()
            }

            validated.add(
                QuizQuestion(
                    questionId = obj.optString("question_id", "q_${i + 1}").ifBlank { "q_${i + 1}" },
                    topic = obj.optString("topic", "General").ifBlank { "General" },
                    difficulty = obj.optString("difficulty", difficulty.label).ifBlank { difficulty.label },
                    questionType = type,
                    question = qText,
                    options = normalizedOptions,
                    correctAnswer = correct,
                    explanation = obj.optString("explanation", "Grounded directly in your notes.").ifBlank {
                        "Grounded directly in your notes."
                    },
                    sourceReference = obj.optString("source_reference", note.title).ifBlank { note.title }
                )
            )
        }

        if (!sufficient && validated.isEmpty()) {
            return emptyList<QuizQuestion>() to (warning ?: "Your notes do not contain enough detail to generate this quiz.")
        }
        if (validated.isEmpty()) {
            throw IllegalStateException(warning ?: "Could not validate generated quiz questions. Please add more detailed notes and retry.")
        }
        return validated to warning
    }

    suspend fun evaluateOpenAnswers(
        note: StudyNote,
        items: List<Pair<QuizQuestion, String>>
    ): Map<String, ShortAnswerGrade> {
        if (items.isEmpty()) return emptyMap()
        val payload = JSONArray().apply {
            items.forEach { (q, userAns) ->
                put(JSONObject().apply {
                    put("question_id", q.questionId)
                    put("question_type", q.questionType.apiValue)
                    put("question", q.question)
                    put("expected_answer", q.correctAnswer)
                    put("student_answer", userAns)
                })
            }
        }
        val prompt = content {
            text(
                """
                Semantically evaluate each student answer strictly against the expected answer and the study notes below.
                Do NOT require exact wording for SHORT_ANSWER questions — judge meaning and accuracy.
                For FILL_BLANK questions, accept clear synonyms or minor capitalization/punctuation differences.
                Give a brief, friendly `mistake_explanation` (even if correct, confirm why in 1 sentence; if wrong, explain the gap simply).

                ANSWERS TO GRADE:
                $payload

                STUDY NOTES:
                ${note.contentText.take(18_000)}
                """.trimIndent()
            )
        }
        val rawJson = streamJson(primaryEvalModel, fallbackEvalModel, prompt)
        if (rawJson.isBlank()) return emptyMap()
        val arr = JSONObject(rawJson).optJSONArray("evaluations") ?: return emptyMap()
        val map = mutableMapOf<String, ShortAnswerGrade>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("question_id").trim()
            if (id.isEmpty()) continue
            map[id] = ShortAnswerGrade(
                questionId = id,
                isCorrect = obj.optBoolean("is_correct", false),
                scoreCredit = obj.optDouble("score_credit", if (obj.optBoolean("is_correct")) 1.0 else 0.0),
                mistakeExplanation = obj.optString("mistake_explanation").trim()
            )
        }
        return map
    }

    suspend fun askTutorStream(
        note: StudyNote,
        history: List<TutorMessage>,
        userQuestion: String,
        onChunk: (String) -> Unit
    ): String {
        val chatHistory = mutableListOf<Content>().apply {
            add(
                content("user") {
                    text(
                        "Here are my study notes titled \"${note.title}\". " +
                            "Answer ALL my questions strictly using only these notes.\n\n${note.contentText.take(24_000)}"
                    )
                }
            )
            add(
                content("model") {
                    text("Got it! I will answer your questions using only your notes on \"${note.title}\".")
                }
            )
            history.takeLast(8).forEach { msg ->
                add(content(if (msg.isUser) "user" else "model") { text(msg.text) })
            }
        }
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userQuestion).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun explainTopicStream(
        note: StudyNote,
        topic: String,
        onChunk: (String) -> Unit
    ): String {
        val prompt = content {
            text(
                """
                Explain the topic "$topic" in beginner-friendly, easy-to-remember language using simple analogies ONLY where they clarify facts from the notes.
                Stay strictly faithful to the student's notes below. Do not add unsupported facts.

                Structure your explanation cleanly with short sections:
                1. Simple Meaning
                2. Key Points From Your Notes
                3. Quick Memory Tip

                STUDY NOTES:
                ${note.contentText.take(22_000)}
                """.trimIndent()
            )
        }
        return streamText(prompt, onChunk)
    }

    suspend fun generateSmartRevisionStream(
        note: StudyNote,
        weakTopics: List<String>,
        wrongItems: List<QuizEvaluationItem>,
        onChunk: (String) -> Unit
    ): String {
        val mistakesText = wrongItems.take(8).joinToString("\n") { item ->
            "- Topic: ${item.question.topic} | Q: ${item.question.question} | Correct: ${item.question.correctAnswer}"
        }
        val prompt = content {
            text(
                """
                Create a crisp, high-impact Smart Revision sheet for a student preparing to retake a quiz on "${note.title}".
                Focus on these weak topics: ${weakTopics.joinToString(", ").ifBlank { "All key concepts" }}.
                Missed questions to reinforce:
                $mistakesText

                Use ONLY facts present in the notes below. Keep it concise, scannable, and motivating.

                STUDY NOTES:
                ${note.contentText.take(22_000)}
                """.trimIndent()
            )
        }
        return streamText(prompt, onChunk)
    }

    private suspend fun streamText(prompt: Content, onChunk: (String) -> Unit): String =
        runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }

    private fun parseAnalysisJson(
        rawJson: String,
        fallbackTitle: String,
        rawTextOverride: String?
    ): NoteAnalysisResult {
        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty analysis response.")
        }
        val obj = JSONObject(rawJson)
        val title = obj.optString("title", fallbackTitle).trim().ifBlank { fallbackTitle }
        val extracted = rawTextOverride ?: obj.optString("extracted_text").trim()
        val summary = obj.optString("summary").trim()
        val topics = parseStringArray(obj.optJSONArray("topics"))
        val facts = parseStringArray(obj.optJSONArray("key_facts"))
        val conceptsArr = obj.optJSONArray("concepts") ?: JSONArray()
        val concepts = (0 until conceptsArr.length()).mapNotNull { idx ->
            val c = conceptsArr.optJSONObject(idx) ?: return@mapNotNull null
            val term = c.optString("term").trim()
            val def = c.optString("definition").trim()
            if (term.isNotEmpty() && def.isNotEmpty()) ConceptDefinition(term, def) else null
        }
        val sufficient = obj.optBoolean("sufficient_content", extracted.length >= 40)
        val warning = obj.optString("warning_message").trim().takeIf { it.isNotEmpty() }

        return NoteAnalysisResult(
            title = title,
            extractedText = extracted,
            summary = summary,
            topics = topics,
            concepts = concepts,
            keyFacts = facts,
            sufficientContent = sufficient,
            warningMessage = warning
        )
    }

    private fun parseStringArray(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf(String::isNotEmpty) }
    }
}
