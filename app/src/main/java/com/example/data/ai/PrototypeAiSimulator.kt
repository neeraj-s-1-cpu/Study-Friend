package com.example.data.ai

import com.example.model.ConceptDefinition
import com.example.model.Difficulty
import com.example.model.NoteAnalysisResult
import com.example.model.QuestionType
import com.example.model.QuizEvaluationItem
import com.example.model.QuizQuestion
import com.example.model.StudyNote
import com.example.model.TutorMessage
import kotlinx.coroutines.delay

/**
 * Fully local, deterministic simulation engine for prototype demos.
 * Generates grounded questions, semantic-style feedback, and streamed tutor replies
 * directly from the user's selected study notes without requiring any live backend call.
 */
class PrototypeAiSimulator {

    suspend fun analyzeTextNotes(rawText: String, suggestedTitle: String): NoteAnalysisResult {
        delay(700L)
        val clean = rawText.trim()
        val sentences = clean.split(Regex("(?<=[.!?])\\s+|\\n+"))
            .map { it.trim() }
            .filter { it.length >= 16 }

        val concepts = sentences.take(5).mapIndexedNotNull { idx, sentence ->
            val words = sentence.split(Regex("\\s+"))
            if (words.size >= 4) {
                val term = if (sentence.contains(" is ")) {
                    sentence.substringBefore(" is ").trim().take(36)
                } else if (sentence.contains(":")) {
                    sentence.substringBefore(":").trim().take(36)
                } else {
                    words.take(2).joinToString(" ").trim(',', '.', ';', ':').ifBlank { "Concept ${idx + 1}" }
                }
                ConceptDefinition(term = term, definition = sentence)
            } else null
        }

        val topics = concepts.map { it.term.replaceFirstChar(Char::uppercaseChar) }
            .distinct()
            .take(4)
            .ifEmpty { listOf(suggestedTitle.ifBlank { "Core Concepts" }, "Key Facts") }

        val summary = sentences.take(2).joinToString(" ")
            .ifBlank { clean.take(200) }

        return NoteAnalysisResult(
            title = suggestedTitle.ifBlank { "My Study Notes" },
            extractedText = clean,
            summary = summary,
            topics = topics,
            concepts = concepts,
            keyFacts = sentences.take(5),
            sufficientContent = clean.length >= 30,
            warningMessage = if (clean.length < 30) "Add a bit more text for richer quiz questions." else null
        )
    }

    suspend fun analyzePdfPlaceholder(fileName: String): NoteAnalysisResult {
        delay(850L)
        val baseTitle = fileName.removeSuffix(".pdf").replace('_', ' ').replace('-', ' ').trim()
            .ifBlank { "Uploaded PDF Notes" }
        val extracted = """
            [Simulated PDF Preview for "$fileName"]
            $baseTitle outlines fundamental definitions, structured processes, and exam-ready principles.
            Active recall reinforces memory pathways more effectively than passive re-reading.
            Spaced repetition schedules reviews at expanding intervals to slow down the forgetting curve.
            Self-testing identifies weak subtopics early so revision time focuses where it matters most.
            Summarizing complex ideas in your own words reveals genuine conceptual understanding.
        """.trimIndent()
        return analyzeTextNotes(extracted, baseTitle)
    }

    suspend fun generateQuiz(
        note: StudyNote,
        questionCount: Int,
        difficulty: Difficulty,
        questionTypes: Set<QuestionType>
    ): Pair<List<QuizQuestion>, String?> {
        delay(850L)
        val pool = buildQuestionPool(note).ifEmpty { buildFallbackPool(note) }
        val filteredByType = pool.filter { it.questionType in questionTypes }
        val sourcePool = if (filteredByType.isNotEmpty()) filteredByType else pool

        val selected = mutableListOf<QuizQuestion>()
        var idx = 0
        while (selected.size < questionCount) {
            val base = sourcePool[idx % sourcePool.size]
            val pass = idx / sourcePool.size
            val diffLabel = if (difficulty == Difficulty.MIXED) {
                listOf("Easy", "Medium", "Hard")[idx % 3]
            } else {
                difficulty.label
            }
            selected.add(
                base.copy(
                    questionId = "sim_q_${idx + 1}",
                    difficulty = diffLabel,
                    question = if (pass == 0) base.question else "[Review] ${base.question}"
                )
            )
            idx++
        }
        return selected to null
    }

    suspend fun evaluateOpenAnswers(
        note: StudyNote,
        items: List<Pair<QuizQuestion, String>>
    ): Map<String, ShortAnswerGrade> {
        delay(650L)
        val result = mutableMapOf<String, ShortAnswerGrade>()
        for ((q, rawAnswer) in items) {
            val student = normalize(rawAnswer)
            val target = normalize(q.correctAnswer)
            val targetTokens = target.split(" ").filter { it.length >= 2 }.toSet()
            val studentTokens = student.split(" ").filter { it.length >= 2 }.toSet()
            val overlap = if (targetTokens.isEmpty()) 0.0 else {
                targetTokens.count { t -> studentTokens.any { s -> s == t || s.contains(t) || t.contains(s) } }
                    .toDouble() / targetTokens.size.toDouble()
            }
            val isCorrect = student == target || (target.isNotEmpty() && student.contains(target)) || overlap >= 0.45
            val credit = when {
                isCorrect -> 1.0
                overlap >= 0.2 -> 0.5
                else -> 0.0
            }
            val explanation = when {
                isCorrect -> "Great answer! Your response captures the key meaning from \"${note.title}\"."
                credit >= 0.5 -> "Partially right—you got part of the idea, though your notes highlight: \"${q.correctAnswer}\"."
                else -> "Good attempt! In your notes, the expected idea is \"${q.correctAnswer}\". ${q.explanation}"
            }
            result[q.questionId] = ShortAnswerGrade(
                questionId = q.questionId,
                isCorrect = isCorrect,
                scoreCredit = credit,
                mistakeExplanation = explanation
            )
        }
        return result
    }

    suspend fun askTutorStream(
        note: StudyNote,
        @Suppress("UNUSED_PARAMETER") history: List<TutorMessage>,
        userQuestion: String,
        onChunk: (String) -> Unit
    ): String {
        val qLower = userQuestion.lowercase()
        val fullReply = when {
            "summar" in qLower || "definition" in qLower || "overview" in qLower -> {
                val defs = note.concepts.take(4).joinToString("\n") { "• **${it.term}**: ${it.definition}" }
                "Based on your notes for **${note.title}**:\n\n${note.summary}\n\nKey definitions:\n$defs"
            }
            "memory" in qLower || "tip" in qLower || "remember" in qLower -> {
                val bullets = note.keyFacts.take(3).mapIndexed { i, fact -> "${i + 1}. $fact" }.joinToString("\n")
                "Here are 3 quick memory anchors from **${note.title}**:\n\n$bullets\n\nTip: Try switching to a 5-question mixed quiz right after reviewing these!"
            }
            "quiz" in qLower || "test" in qLower -> {
                val firstTopic = note.topics.firstOrNull() ?: note.title
                val sample = note.keyFacts.firstOrNull() ?: note.summary
                "Quick verbal check from **${note.title}** ($firstTopic):\n\nHow would you explain this fact in your own words?\n\"$sample\"\n\nReply with your answer or tap the Quiz tab for a graded simulation!"
            }
            else -> {
                val matchedConcept = note.concepts.firstOrNull {
                    qLower.contains(it.term.lowercase().substringBefore(" "))
                }
                if (matchedConcept != null) {
                    "From your notes on **${note.title}**:\n\n**${matchedConcept.term}** — ${matchedConcept.definition}\n\nRelated topics in this deck: ${note.topics.joinToString(", ")}."
                } else {
                    "Here's what your notes on **${note.title}** cover around your question:\n\n${note.summary}\n\nCore topics available: ${note.topics.joinToString(", ")}. Ask me about any of these terms for a breakdown!"
                }
            }
        }
        return streamWordByWord(fullReply, onChunk)
    }

    suspend fun explainTopicStream(
        note: StudyNote,
        topic: String,
        onChunk: (String) -> Unit
    ): String {
        val matchingConcept = note.concepts.firstOrNull {
            it.term.contains(topic, ignoreCase = true) || topic.contains(it.term, ignoreCase = true)
        }
        val facts = note.keyFacts.take(3).joinToString("\n") { "• $it" }
        val text = buildString {
            appendLine("1. Simple Meaning")
            if (matchingConcept != null) {
                appendLine("${matchingConcept.term}: ${matchingConcept.definition}")
            } else {
                appendLine("$topic is one of the core ideas in \"${note.title}\". ${note.summary}")
            }
            appendLine()
            appendLine("2. Key Points From Your Notes")
            appendLine(facts.ifBlank { "• Review the summary card inside your saved note preview." })
            appendLine()
            appendLine("3. Quick Memory Tip")
            append("Try explaining \"$topic\" out loud in one sentence, then test yourself with a quick 5-question quiz in Simulation Mode.")
        }
        return streamWordByWord(text, onChunk)
    }

    suspend fun generateSmartRevisionStream(
        note: StudyNote,
        weakTopics: List<String>,
        wrongItems: List<QuizEvaluationItem>,
        onChunk: (String) -> Unit
    ): String {
        val focusList = weakTopics.ifEmpty { note.topics.take(3) }.joinToString(", ")
        val text = buildString {
            appendLine("Smart Revision Sheet — ${note.title}")
            appendLine("Focus Topics: $focusList")
            appendLine()
            if (wrongItems.isNotEmpty()) {
                appendLine("Questions to Reinforce:")
                wrongItems.take(5).forEach { item ->
                    appendLine("• [${item.question.topic}] Correct answer: ${item.question.correctAnswer}")
                    appendLine("  Why: ${item.question.explanation}")
                }
                appendLine()
            }
            appendLine("Core Takeaways:")
            note.keyFacts.take(4).forEach { appendLine("• $it") }
            appendLine()
            append("Next step: Tap \"Retry Weak Questions\" to lock these concepts in.")
        }
        return streamWordByWord(text, onChunk)
    }

    private suspend fun streamWordByWord(fullText: String, onChunk: (String) -> Unit): String {
        val words = fullText.split(" ")
        val buffer = StringBuilder()
        for (i in words.indices) {
            if (i > 0) buffer.append(' ')
            buffer.append(words[i])
            if (i % 3 == 0 || i == words.lastIndex) {
                onChunk(buffer.toString())
                delay(28L)
            }
        }
        return fullText
    }

    private fun buildQuestionPool(note: StudyNote): List<QuizQuestion> = when {
        note.title.contains("Biology", ignoreCase = true) -> listOf(
            QuizQuestion("b1", "Mitosis Phases", "Easy", QuestionType.MCQ,
                "Which acronym represents the correct sequence of mitosis phases?",
                listOf("PMAT", "PAMT", "MPAT", "TAMG"), "PMAT",
                "Mitosis proceeds through Prophase, Metaphase, Anaphase, and Telophase.",
                "The phases of mitosis follow the order Prophase, Metaphase, Anaphase, and Telophase (PMAT)."),
            QuizQuestion("b2", "Mitosis Phases", "Medium", QuestionType.TRUE_FALSE,
                "Mitosis creates four genetically unique haploid cells.",
                listOf("True", "False"), "False",
                "Mitosis creates two genetically identical diploid cells; meiosis creates four unique haploid gametes.",
                "Mitosis produces two genetically identical diploid daughter cells used for growth and tissue repair."),
            QuizQuestion("b3", "Interphase", "Easy", QuestionType.FILL_BLANK,
                "During Interphase, DNA replication happens in the ____ phase.",
                emptyList(), "S",
                "G1 is growth, S is DNA replication, and G2 is preparation for division.",
                "Interphase precedes division and includes G1 (growth), S (DNA replication), and G2 (preparation)."),
            QuizQuestion("b4", "Cytokinesis", "Medium", QuestionType.SHORT_ANSWER,
                "What does cytokinesis divide to finish cell separation?",
                emptyList(), "The cytoplasm",
                "Cytokinesis splits the cytoplasm after nuclear division wraps up.",
                "Cytokinesis divides the cytoplasm to complete cell separation."),
            QuizQuestion("b5", "Meiosis & Variation", "Hard", QuestionType.MCQ,
                "When does crossing over occur to increase genetic variation?",
                listOf("Prophase I of meiosis", "Metaphase of mitosis", "Anaphase", "G1 phase"),
                "Prophase I of meiosis",
                "Homologous chromosomes exchange segments during Prophase I of meiosis.",
                "Crossing over occurs during Prophase I of meiosis and increases genetic variation.")
        )
        note.title.contains("Calculus", ignoreCase = true) -> listOf(
            QuizQuestion("c1", "Fundamental Theorem", "Easy", QuestionType.MCQ,
                "What is the integral of 1/x dx?",
                listOf("ln|x| + C", "x^0 + C", "1/x^2 + C", "e^x + C"), "ln|x| + C",
                "When n = -1, the Power Rule fails and the antiderivative is ln|x| + C.",
                "When n = -1, the integral of 1/x dx equals ln|x| + C."),
            QuizQuestion("c2", "U-Substitution", "Medium", QuestionType.TRUE_FALSE,
                "U-substitution reverses the Chain Rule.",
                listOf("True", "False"), "True",
                "Substituting an inner composite function with u undoes the Chain Rule.",
                "U-substitution reverses the Chain Rule by replacing a composite inner function with a variable u."),
            QuizQuestion("c3", "Integration by Parts", "Medium", QuestionType.FILL_BLANK,
                "The mnemonic used to choose u in Integration by Parts is ____.",
                emptyList(), "LIATE",
                "LIATE stands for Logarithmic, Inverse trig, Algebraic, Trigonometric, Exponential.",
                "A helpful guide for choosing u in Integration by Parts is LIATE."),
            QuizQuestion("c4", "Fundamental Theorem", "Easy", QuestionType.SHORT_ANSWER,
                "Why do indefinite integrals include a constant C?",
                emptyList(), "Because the derivative of any constant is zero",
                "Adding any constant doesn't change the derivative of an antiderivative.",
                "An indefinite integral includes a constant of integration C because the derivative of any constant is zero."),
            QuizQuestion("c5", "Integration by Parts", "Hard", QuestionType.MCQ,
                "Which differentiation rule is reversed by Integration by Parts?",
                listOf("Product Rule", "Chain Rule", "Quotient Rule", "Power Rule"),
                "Product Rule",
                "Integrating both sides of the Product Rule produces uv - integral(v du).",
                "Integration by Parts reverses the Product Rule using the formula integral(u dv) = uv - integral(v du).")
        )
        note.title.contains("Renaissance", ignoreCase = true) -> listOf(
            QuizQuestion("r1", "Humanism & Patronage", "Easy", QuestionType.MCQ,
                "Which wealthy Florentine banking family famously sponsored Renaissance artists?",
                listOf("The Medici", "The Tudors", "The Bourbons", "The Habsburgs"), "The Medici",
                "Medici patronage funded major painters, sculptors, and architects in Florence.",
                "Wealthy banking families like the Medici sponsored painters, sculptors, and architects through patronage."),
            QuizQuestion("r2", "Art Techniques", "Medium", QuestionType.TRUE_FALSE,
                "Sfumato uses sharp, high-contrast black outlines around figures.",
                listOf("True", "False"), "False",
                "Sfumato is a soft, smoky blending technique without harsh outlines.",
                "Leonardo da Vinci mastered sfumato, a soft smoky blending technique seen in the Mona Lisa."),
            QuizQuestion("r3", "Art Techniques", "Medium", QuestionType.FILL_BLANK,
                "Filippo Brunelleschi pioneered linear ____ to create realistic depth.",
                emptyList(), "perspective",
                "Linear perspective uses a vanishing point to portray three-dimensional space.",
                "Filippo Brunelleschi pioneered linear perspective, creating realistic depth using a vanishing point."),
            QuizQuestion("r4", "Printing Press", "Easy", QuestionType.SHORT_ANSWER,
                "Who introduced the printing press around 1440 to spread Renaissance ideas?",
                emptyList(), "Johannes Gutenberg",
                "Gutenberg's printing press made books far easier to copy and distribute across Europe.",
                "The printing press, introduced by Johannes Gutenberg around 1440, accelerated the spread of Renaissance ideas across Europe."),
            QuizQuestion("r5", "Renaissance Masters", "Medium", QuestionType.MCQ,
                "Which artist painted the ceiling frescoes of the Sistine Chapel?",
                listOf("Michelangelo", "Raphael", "Brunelleschi", "Gutenberg"),
                "Michelangelo",
                "Michelangelo created both the statue of David and the Sistine Chapel ceiling.",
                "Michelangelo sculpted David and painted the ceiling frescoes of the Sistine Chapel in Vatican City.")
        )
        else -> emptyList()
    }

    private fun buildFallbackPool(note: StudyNote): List<QuizQuestion> {
        val list = mutableListOf<QuizQuestion>()
        val topics = note.topics.ifEmpty { listOf("Core Concept") }
        val otherTerms = note.concepts.map { it.term }.distinct()

        note.concepts.forEachIndexed { idx, c ->
            val distractors = otherTerms.filter { it != c.term }.take(3).toMutableList()
            while (distractors.size < 3) {
                distractors.add(listOf("Unrelated Principle", "Passive Re-reading", "Secondary Hypothesis")[distractors.size])
            }
            val options = (listOf(c.term) + distractors).shuffled()
            list.add(
                QuizQuestion(
                    questionId = "gen_mcq_${idx + 1}",
                    topic = topics[idx % topics.size],
                    difficulty = "Medium",
                    questionType = QuestionType.MCQ,
                    question = "Which term from your notes matches: \"${c.definition.take(110)}\"?",
                    options = options,
                    correctAnswer = c.term,
                    explanation = c.definition,
                    sourceReference = c.definition
                )
            )
            list.add(
                QuizQuestion(
                    questionId = "gen_tf_${idx + 1}",
                    topic = topics[idx % topics.size],
                    difficulty = "Easy",
                    questionType = QuestionType.TRUE_FALSE,
                    question = "True or False: ${c.definition}",
                    options = listOf("True", "False"),
                    correctAnswer = "True",
                    explanation = "This statement comes directly from your uploaded study notes.",
                    sourceReference = c.definition
                )
            )
            list.add(
                QuizQuestion(
                    questionId = "gen_fb_${idx + 1}",
                    topic = topics[idx % topics.size],
                    difficulty = "Medium",
                    questionType = QuestionType.FILL_BLANK,
                    question = "The concept defined in your notes as \"${c.definition.take(90)}\" is ____.",
                    options = emptyList(),
                    correctAnswer = c.term,
                    explanation = "${c.term}: ${c.definition}",
                    sourceReference = c.definition
                )
            )
            list.add(
                QuizQuestion(
                    questionId = "gen_sa_${idx + 1}",
                    topic = topics[idx % topics.size],
                    difficulty = "Hard",
                    questionType = QuestionType.SHORT_ANSWER,
                    question = "Briefly define \"${c.term}\" based on your study notes.",
                    options = emptyList(),
                    correctAnswer = c.definition,
                    explanation = "Key idea from your notes: ${c.definition}",
                    sourceReference = c.definition
                )
            )
        }
        return list.ifEmpty {
            listOf(
                QuizQuestion(
                    questionId = "gen_default_1",
                    topic = note.title,
                    difficulty = "Easy",
                    questionType = QuestionType.TRUE_FALSE,
                    question = "This study deck is titled \"${note.title}\".",
                    options = listOf("True", "False"),
                    correctAnswer = "True",
                    explanation = "Matches your saved study material.",
                    sourceReference = note.summary.ifBlank { note.title }
                )
            )
        }
    }

    private fun normalize(value: String): String =
        value.trim().lowercase().replace(Regex("[^a-z0-9 ]"), "").replace(Regex("\\s+"), " ")
}
